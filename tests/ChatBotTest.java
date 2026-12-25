import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Scanner;

public class ChatBotTest {

    private static int passed = 0;

    private static final Clock CLOCK = Clock.fixed(
        Instant.parse("2026-01-15T12:34:56Z"),
        ZoneOffset.UTC
    );

    private static final String FALLBACK =
        "I'm not sure I understand. Could you rephrase that?";

    private static void check(String name, boolean condition) {
        if (!condition) {
            throw new AssertionError("FAIL: " + name);
        }

        passed++;
        System.out.println("PASS: " + name);
    }

    private static String reply(String input) {
        return ResponseEngine.respond(input, CLOCK);
    }

    private static String runConsole(String input) {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();

        try (
            Scanner scanner = new Scanner(input);
            PrintStream out = new PrintStream(
                buffer, true, StandardCharsets.UTF_8
            )
        ) {
            ChatBot.run(scanner, out);
        }

        return buffer.toString(StandardCharsets.UTF_8);
    }

    public static void main(String[] args) {
        check("Basic greeting", reply("hello").startsWith("Hey there"));
        check("Uppercase greeting", reply("HI!").startsWith("Hey there"));
        check("Greeting with punctuation", reply("Hey, there!").startsWith("Hey there"));
        check("Bot introduction", reply("What is your name?").contains("NexusAI"));
        check("Status response", reply("How are you?").contains("full capacity"));
        check("Deterministic time", reply("time").equals("Current time: 12:34:56"));
        check("Joke response", reply("Tell me a joke").contains("bugs"));
        check("Thank-you response", reply("thanks").contains("welcome"));
        check("Help response", reply("help").contains("basic keywords"));
        check("Farewell response", reply("goodbye").startsWith("Goodbye"));

        check("No false greeting in this", reply("this").equals(FALLBACK));
        check("No false time in sometimes", reply("sometimes").equals(FALLBACK));
        check("No false age in message", reply("message").equals(FALLBACK));
        check("No false help in helpful", reply("helpful").equals(FALLBACK));

        check("Empty input", reply("").equals("Please enter a message."));
        check("Whitespace input", reply("   ").equals("Please enter a message."));
        check("Null input", reply(null).equals("Please enter a message."));
        check("Punctuation-only input", reply("?!").equals("Please enter a message."));

        check("Console greeting", runConsole("hello\n").contains("Hey there"));
        check("Console handles empty stream", runConsole("").contains("You:"));
        check("Console handles blank message",
            runConsole("\n").contains("Please enter a message."));

        String session = runConsole("hello\n EXIT \n time\n");

        check("Console case-insensitive exit", session.contains("Bot: Goodbye!"));
        check("Console stops after exit", !session.contains("Current time:"));


        check("HTML tags displayed literally",
            ChatBotGUI.escapeHtml("<b>hello</b>")
                .equals("&lt;b&gt;hello&lt;/b&gt;"));

        check("Ampersand escaping",
            ChatBotGUI.escapeHtml("A & B").equals("A &amp; B"));

        check("Quote escaping",
            ChatBotGUI.escapeHtml("\"'").equals("&quot;&#39;"));

        check("Plain message preserved",
            ChatBotGUI.escapeHtml("Hello 123").equals("Hello 123"));

        System.out.println("\nAll " + passed + " regression tests passed.");
    }
}
