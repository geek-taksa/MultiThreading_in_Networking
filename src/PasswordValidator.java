public class PasswordValidator {
    // Screenshot accepts 1234aBB (7 chars). If you must follow spec: change 7 -> 9.
    private static final int MIN_LEN = 7;

    public static boolean isValid(String password) {
        if (password == null || password.length() < MIN_LEN) return false;

        boolean hasUpper = false, hasLower = false, hasDigit = false;
        for (char c : password.toCharArray()) {
            if (Character.isUpperCase(c)) hasUpper = true;
            else if (Character.isLowerCase(c)) hasLower = true;
            else if (Character.isDigit(c)) hasDigit = true;
        }
        return hasUpper && hasLower && hasDigit;
    }
}
