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

        boolean inSingleQuote = false;
        boolean inDoubleQuote = false;

        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);

            if (inDoubleQuote && c == '\\') {
                if (i + 1 < input.length()) {
                    char next = input.charAt(i + 1);
                    if (next == '"' || next == '\\') {
                        current.append(next);
                        i++;
                    } else {
                        current.append('\\');
                    }
                } else {
                    current.append('\\');
                }
            } else if (!inSingleQuote && !inDoubleQuote && c == '\\') {
                if (i + 1 < input.length()) {
                    current.append(input.charAt(++i));
                }
            } else if (c == '\'' && !inDoubleQuote) {
                inSingleQuote = !inSingleQuote;
            } else if (c == '"' && !inSingleQuote) {
                inDoubleQuote = !inDoubleQuote;
            } else if (Character.isWhitespace(c) && !inSingleQuote && !inDoubleQuote) {
                if (current.length() > 0) {
                    tokens.add(current.toString());
                    current.setLength(0);
                }
            } else {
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

            if (input.equals("exit") || input.equals("exit 0")) {
                System.exit(0);

            } else if (input.equals("pwd")) {
                System.out.println(currentDirectory.getCanonicalPath());

            } else if (input.startsWith("cd ")) {
                String path = input.substring(3);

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
                } else {
    List<String> parsed = parseCommand(input);
    if (parsed.isEmpty()) continue;

    String cmd = parsed.get(0);

    // -------- BUILTINS FIRST --------
    if (cmd.equals("echo")) {
        StringBuilder out = new StringBuilder();

        for (int i = 1; i < parsed.size(); i++) {
            if (i > 1) out.append(" ");
            out.append(parsed.get(i));
        }

        System.out.println(out);

    } else if (cmd.equals("pwd")) {
        System.out.println(currentDirectory.getCanonicalPath());

    } else if (cmd.equals("cd")) {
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

    } else if (cmd.equals("type")) {
        String target = parsed.get(1);

        if (target.equals("echo") || target.equals("type") || target.equals("pwd")
                || target.equals("cd") || target.equals("exit")) {
            System.out.println(target + " is a shell builtin");
        } else {
            String path = findExecutable(target);
            if (path != null) {
                System.out.println(target + " is " + path);
            } else {
                System.out.println(target + ": not found");
            }
        }

    } else if (cmd.equals("exit")) {
        System.exit(0);

    } else {
        // -------- EXTERNAL COMMANDS --------
        String outputFile = null;

        for (int i = 0; i < parsed.size(); i++) {
            if (parsed.get(i).equals(">") || parsed.get(i).equals("1>")) {
                outputFile = parsed.get(i + 1);
                parsed = new ArrayList<>(parsed.subList(0, i));
                break;
            }
        }

        ProcessBuilder pb = new ProcessBuilder(parsed)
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

        BufferedReader errReader = new BufferedReader(
                new InputStreamReader(process.getErrorStream()));

        String errLine;
        while ((errLine = errReader.readLine()) != null) {
            System.out.println(errLine);
        }

        process.waitFor();
    }
}
            }
        }
    
}