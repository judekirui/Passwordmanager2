package utils;

import java.util.Random;

/**
 * PasswordGenerator - Generates random passwords that contain
 * at least one character from every character class.
 *
 * --- SOLID PRINCIPLES DEMONSTRATED ---
 *
 * SRP: Only responsible for GENERATING passwords.
 *      Strength evaluation was extracted to PasswordStrengthChecker
 *      (and its IPasswordStrengthChecker interface) so each class
 *      has exactly one reason to change.
 *
 * --- JAVA 6 STYLE ---
 * No lambdas, no streams, no diamond operator.
 */
public class PasswordGenerator {

    private static final String LOWERCASE = "abcdefghijklmnopqrstuvwxyz";
    private static final String UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String DIGITS    = "0123456789";
    private static final String SPECIAL   = "!@#$%^&*()";
    private static final String ALL_CHARS = LOWERCASE + UPPERCASE + DIGITS + SPECIAL;

    private static final Random RANDOM = new Random();

    /** Private constructor – this is a stateless utility class. */
    private PasswordGenerator() { }

    /**
     * Generates a random password of the requested length (clamped to 6-30).
     * The result is guaranteed to contain at least one lowercase letter,
     * one uppercase letter, one digit, and one special character.
     */
    public static String generate(int length) {
        if (length < 6)  length = 6;
        if (length > 30) length = 30;

        StringBuilder password = new StringBuilder();

        // Guarantee one character from every category
        password.append(LOWERCASE.charAt(RANDOM.nextInt(LOWERCASE.length())));
        password.append(UPPERCASE.charAt(RANDOM.nextInt(UPPERCASE.length())));
        password.append(DIGITS.charAt(RANDOM.nextInt(DIGITS.length())));
        password.append(SPECIAL.charAt(RANDOM.nextInt(SPECIAL.length())));

        // Fill remaining positions
        for (int i = 4; i < length; i++) {
            password.append(ALL_CHARS.charAt(RANDOM.nextInt(ALL_CHARS.length())));
        }

        // Shuffle so the forced characters aren't always at the start
        return shuffleString(password.toString());
    }

    // Fisher-Yates shuffle (Java 6 compatible)
    private static String shuffleString(String input) {
        char[] chars = input.toCharArray();
        for (int i = 0; i < chars.length; i++) {
            int j = RANDOM.nextInt(chars.length);
            char temp  = chars[i];
            chars[i]   = chars[j];
            chars[j]   = temp;
        }
        return new String(chars);
    }
}
