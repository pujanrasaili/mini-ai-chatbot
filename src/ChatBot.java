import java.io.PrintStream;
import java.util.Scanner;

public class ChatBot {

    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            run(scanner, System.out);
        }
    }

    static void run(Scanner scanner, PrintStream out) {
        out.println("NexusAI Chatbot Started!");
        out.println("Type 'exit' to quit.");

        while (true) {
            out.print("You: ");

            if (!scanner.hasNextLine()) {
                out.println();
                return;
            }

            String input = scanner.nextLine();

            if (input.strip().equalsIgnoreCase("exit")) {
                out.println("Bot: Goodbye!");
                return;
            }

            out.println("Bot: " + getResponse(input));
        }
    }

    public static String getResponse(String input) {
        return ResponseEngine.respond(input);
    }
}
