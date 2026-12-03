package Day12;

final class Validation {
    private Validation() {
    }

    static String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value.trim();
    }

    static String requireEmail(String value) {
        String email = requireText(value, "Email");
        int atIndex = email.indexOf('@');
        int dotIndex = email.lastIndexOf('.');
        if (atIndex <= 0 || atIndex != email.lastIndexOf('@')
                || dotIndex <= atIndex + 1 || dotIndex == email.length() - 1
                || email.chars().anyMatch(Character::isWhitespace)) {
            throw new IllegalArgumentException("Email address is invalid");
        }
        return email;
    }
}
