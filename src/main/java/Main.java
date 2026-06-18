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
            } else if (input.startsWith("type ")) {
                String cmd = input.substring(5);

                if (cmd.equals("echo") || cmd.equals("type") || cmd.equals("pwd") || cmd.equals("exit") || cmd.equals("cd")) {
                    System.out.println(cmd + " is a shell builtin");
                } else {
                    String path = findExecutable(cmd);
                    if (path != null) {
                        System.out.println(cmd + " is " + path);
                    } else {
                        System.out.println(cmd + ": not found");
                    }
                }
            } else {
                String[] parts = input.split(" ");

                try {
                    Process process = new ProcessBuilder(parts)
                            .directory(currentDirectory)
                            .redirectErrorStream(true)
                            .start();

                    BufferedReader reader = new BufferedReader(
                            new InputStreamReader(process.getInputStream()));

                    String line;
                    while ((line = reader.readLine()) != null) {
                        System.out.println(line);
                    }

                    process.waitFor();
                } catch (IOException e) {
                    System.out.println(parts[0] + ": command not found");
                }
            }
        }
    }
}