import java.time.Clock;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class ResponseEngine {

    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("HH:mm:ss", Locale.ROOT);

    private ResponseEngine() {
    }

    public static String respond(String input) {
        return respond(input, Clock.systemDefaultZone());
    }

    static String respond(String input, Clock clock) {
        String words = input == null ? "" : input
                .toLowerCase(Locale.ROOT)
                .replaceAll("[^\\p{L}\\p{N}]+", " ")
                .strip();

        if (words.isEmpty()) {
            return "Please enter a message.";
        }

        if (words.equals("hello") || words.startsWith("hello ")
                || words.equals("hi") || words.startsWith("hi ")
                || words.equals("hey") || words.startsWith("hey ")) {
            return "Hey there! Great to see you";
        }

        if (contains(words, "how are you", "how you doing", "how r u")) {
            return "I'm running at full capacity! How about you?";
        }

        if (contains(words, "what to think", "what do you think")) {
            return "I think every question is worth exploring! What's on your mind?";
        }

        if (contains(words, "feeling", "feel")) {
            return "I'm just code, but I feel great when I help someone!";
        }

        if (contains(words, "your name", "who are you")
                || words.equals("name")) {
            return "I'm NexusAI - your rule-based chat companion.";
        }

        if (contains(words, "goodbye", "bye", "see you later",
                "see you soon") || words.equals("see you")) {
            return "Goodbye! Come back anytime";
        }

        if (contains(words, "thank", "thanks")) {
            return "You're welcome! Happy to help";
        }

        if (contains(words, "what can you do", "your features", "help")) {
            return "I can chat, tell you the time, and respond to basic keywords.";
        }

        if (contains(words, "good morning")) {
            return "Good morning! Hope you have an amazing day";
        }

        if (contains(words, "good night")) {
            return "Good night! Sleep well";
        }

        if (contains(words, "joke")) {
            return "Why do programmers prefer dark mode? Because light attracts bugs!";
        }

        if (contains(words, "age", "old are you")) {
            return "I'm a Java-based chatbot, so I don't have a human age.";
        }

        if (contains(words, "time")) {
            return "Current time: " + LocalTime.now(clock).format(TIME_FORMAT);
        }

        return "I'm not sure I understand. Could you rephrase that?";
    }

    private static boolean contains(String words, String... phrases) {
        String padded = " " + words + " ";

        for (String phrase : phrases) {
            if (padded.contains(" " + phrase + " ")) {
                return true;
            }
        }

        return false;
    }
}
