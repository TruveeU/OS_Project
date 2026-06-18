import java.io.*;
import java.util.*;

public class Main {
    private static File currentDirectory = new File(System.getProperty("user.dir"));

    private static String findExecutable(String command) {
        String pathEnv = System.getenv("PATH");
        if (pathEnv == null) return null;

        for (String dir : pathEnv.split(File.pathSeparator)) {
            File file = new File(dir, command);
            if (file.exists() && file.canExecute()) {
                return file.getAbsolutePath();
            }
        }
        return null;
    }

    private static List<String> parseCommand(String input) {
        List<String> tokens = new ArrayList<>();
        StringBuilder current = new StringBuilder();

        boolean inSingle = false;
        boolean inDouble = false;

        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);

            // backslash in double quotes
            if (inDouble && c == '\\') {
                if (i + 1 < input.length()) {
                    char n = input.charAt(i + 1);
                    if (n == '"' || n == '\\') {
                        current.append(n);
                        i++;
                    } else {
                        current.append('\\');
                    }
                } else {
                    current.append('\\');
                }
            }
            // outside quotes escape
            else if (!inSingle && !inDouble && c == '\\') {
                if (i + 1 < input.length()) {
                    current.append(input.charAt(++i));
                }
            }
            else if (c == '\'' && !inDouble) {
                inSingle = !inSingle;
            }
            else if (c == '"' && !inSingle) {
                inDouble = !inDouble;
            }
            else if (Character.isWhitespace(c) && !inSingle && !inDouble) {
                if (current.length() > 0) {
                    tokens.add(current.toString());
                    current.setLength(0);
                }
            }
            else {
                current.append(c);
            }
        }

        if (current.length() > 0) tokens.add(current.toString());
        return tokens;
    }

    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.print("$ ");
            System.out.flush();

            if (!scanner.hasNextLine()) break;
            String input = scanner.nextLine();

            List<String> parsed = parseCommand(input);
            if (parsed.isEmpty()) continue;

            String cmd = parsed.get(0);

            // ================= EXIT =================
            if (cmd.equals("exit")) {
                System.exit(0);
            }

            // ================= PWD =================
            else if (cmd.equals("pwd")) {
                System.out.println(currentDirectory.getCanonicalPath());
            }

            // ================= CD =================
            else if (cmd.equals("cd")) {
                String path = parsed.get(1);

                File dir;
                if (path.equals("~")) {
                    dir = new File(System.getenv("HOME"));
                } else if (new File(path).isAbsolute()) {
                    dir = new File(path);
                } else {
                    dir = new File(currentDirectory, path);
                }

                if (dir.exists() && dir.isDirectory()) {
                    currentDirectory = dir.getCanonicalFile();
                } else {
                    System.out.println("cd: " + path + ": No such file or directory");
                }
            }

            // ================= TYPE =================
            else if (cmd.equals("type")) {
                String target = parsed.get(1);

                if (target.equals("echo") || target.equals("type") ||
                    target.equals("pwd") || target.equals("cd") || target.equals("exit")) {
                    System.out.println(target + " is a shell builtin");
                } else {
                    String path = findExecutable(target);
                    if (path != null) {
                        System.out.println(target + " is " + path);
                    } else {
                        System.out.println(target + ": not found");
                    }
                }
            }

            // ================= ECHO =================
            else if (cmd.equals("echo")) {
                String outputFile = null;

                List<String> argsList = new ArrayList<>(parsed);

                for (int i = 0; i < argsList.size(); i++) {
                    if (argsList.get(i).equals(">") || argsList.get(i).equals("1>")) {
                        outputFile = argsList.get(i + 1);
                        argsList = new ArrayList<>(argsList.subList(0, i));
                        break;
                    }
                }

                StringBuilder out = new StringBuilder();
                for (int i = 1; i < argsList.size(); i++) {
                    if (i > 1) out.append(" ");
                    out.append(argsList.get(i));
                }

                if (outputFile != null) {
                    try (PrintWriter pw = new PrintWriter(outputFile)) {
                        pw.print(out);
                    }
                } else {
                    System.out.println(out);
                }
            }

            // ================= EXTERNAL COMMANDS =================
            else {
                String outputFile = null;

                List<String> argsList = new ArrayList<>(parsed);

                for (int i = 0; i < argsList.size(); i++) {
                    if (argsList.get(i).equals(">") || argsList.get(i).equals("1>")) {
                        outputFile = argsList.get(i + 1);
                        argsList = new ArrayList<>(argsList.subList(0, i));
                        break;
                    }
                }

                ProcessBuilder pb = new ProcessBuilder(argsList)
                        .directory(currentDirectory);

                if (outputFile != null) {
                    pb.redirectOutput(new File(outputFile));
                }

                Process process = pb.start();

                if (outputFile == null) {
                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(process.getInputStream()));

                    String line;
                    while ((line = reader.readLine()) != null) {
                        System.out.println(line);
                    }
                }

                BufferedReader err = new BufferedReader(
                        new InputStreamReader(process.getErrorStream()));

                String line;
                while ((line = err.readLine()) != null) {
                    System.out.println(line);
                }

                process.waitFor();
            }
        }
    }
}