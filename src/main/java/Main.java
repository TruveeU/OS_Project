import java.io.File;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);

        while (scanner.hasNextLine()) {
            String input = scanner.nextLine();

            if (input.equals("pwd")) {
                System.out.println(System.getProperty("user.dir"));
            } else if (input.equals("type pwd")) {
                System.out.println("pwd is a shell builtin");
            }
        }
    }
}