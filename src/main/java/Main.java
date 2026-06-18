import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.print("$ ");
            String command = scanner.nextLine();

            if (command.equals("exit")) {
                break;
            }
            else if (command.startsWith("echo ")) {
                System.out.println(command.substring(5));
            }
            else if (command.startsWith("type ")) {
                String cmd = command.substring(5);

                if (cmd.equals("echo") || cmd.equals("exit") || cmd.equals("type")) {
                    System.out.println(cmd + " is a shell builtin");
                } else {
                    String pathEnv = System.getenv("PATH");
                    String[] paths = pathEnv.split(File.pathSeparator);

                    boolean found = false;

                    for (String path : paths) {
                        File file = new File(path, cmd);

                        if (file.exists() && file.canExecute()) {
                            System.out.println(cmd + " is " + file.getAbsolutePath());
                            found = true;
                            break;
                        }
                    }

                    if (!found) {
                        System.out.println(cmd + ": not found");
                    }
                }
            }
            else {
                String[] parts = command.split(" ");

                String executablePath = null;

                String pathEnv = System.getenv("PATH");
                String[] paths = pathEnv.split(File.pathSeparator);

                for (String path : paths) {
                    File file = new File(path, parts[0]);

                    if (file.exists() && file.canExecute()) {
                        executablePath = file.getAbsolutePath();
                        break;
                    }
                }

                if (executablePath != null) {
                    List<String> cmd = new ArrayList<>();
                    cmd.add(parts[0]); // argv[0]

                    for (int i = 1; i < parts.length; i++) {
                        cmd.add(parts[i]);
                    }

                    ProcessBuilder pb = new ProcessBuilder(cmd);
                    pb.environment().put("_", executablePath);
                    pb.command().set(0, executablePath);

                    pb.inheritIO();

                    Process process = pb.start();
                    process.waitFor();
                } else {
                    System.out.println(command + ": command not found");
                }
            }
        }
    }
}