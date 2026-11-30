
import java.util.Scanner;

public class MyApplication {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        // using as a UI Layer
        System.out.println("Enter file: ");
        String file = sc.nextLine();

        System.out.println("Enter file extention (pdf, word): ");
        String type = sc.nextLine();

        MessageConverter m = new MessageConverter();
        String result = m.convertMessage(file, type);

        if (!result.equalsIgnoreCase("null")) {
            System.out.println("Successfully converted...!!");
            System.out.println(result);
        } else {
            System.out.println("Not converted...\n try again");
        }

    }
}
