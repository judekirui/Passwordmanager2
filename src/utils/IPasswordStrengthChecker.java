package utils;

/**
 * IPasswordStrengthChecker - Defines the contract for evaluating
 * password strength.
 *
 * --- SOLID PRINCIPLES DEMONSTRATED ---
 *
 * ISP (Interface Segregation):
 *   AddEditView only needs to CHECK strength; it should NOT be forced
 *   to depend on the full PasswordGenerator class just because both
 *   deal with passwords.  This narrow interface solves that.
 *
 * OCP (Open/Closed):
 *   A more sophisticated checker (entropy-based, dictionary-aware,
 *   zxcvbn-style) can be added by implementing this interface
 *   without modifying any existing class.
 *
 * DIP (Dependency Inversion):
 *   AddEditView (high-level) depends on this abstraction, not on
 *   the concrete PasswordStrengthChecker.
 */
public interface IPasswordStrengthChecker {

    /**
     * Evaluates the given password and returns a human-readable label.
     *
     * @return "Weak", "Medium", or "Strong"
     */
    String getStrength(String password);
}
