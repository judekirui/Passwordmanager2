package utils;

/**
 * PasswordStrengthChecker - Scores a password on length and
 * character-class variety and returns a simple strength label.
 *
 * --- SOLID PRINCIPLES DEMONSTRATED ---
 *
 * SRP: Only responsible for evaluating strength.
 *      Generation logic lives in PasswordGenerator (separate class).
 *
 * LSP: Can replace any other IPasswordStrengthChecker anywhere in
 *      the application without breaking callers.
 *
 * --- JAVA 6 STYLE ---
 * No lambdas, no streams — plain imperative scoring logic.
 */
public class PasswordStrengthChecker implements IPasswordStrengthChecker {

    @Override
    public String getStrength(String password) {
        int score = 0;

        // Award points for length
        if (password.length() >= 8)  score++;
        if (password.length() >= 12) score++;

        // Award points for character-class variety
        if (password.matches(".*[A-Z].*"))        score++;   // uppercase
        if (password.matches(".*[a-z].*"))        score++;   // lowercase
        if (password.matches(".*\\d.*"))          score++;   // digit
        if (password.matches(".*[!@#$%^&*()].*")) score++;   // special

        if (score <= 2) return "Weak";
        if (score <= 4) return "Medium";
        return "Strong";
    }
}
