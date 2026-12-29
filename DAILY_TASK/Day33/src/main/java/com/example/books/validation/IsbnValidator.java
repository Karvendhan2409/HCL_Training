package com.example.books.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class IsbnValidator implements ConstraintValidator<ValidIsbn, String> {
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true;
        }

        String isbn = value.replace("-", "").replace(" ", "");
        return isbn.length() == 10 ? isValidIsbn10(isbn)
                : isbn.length() == 13 && isValidIsbn13(isbn);
    }

    private static boolean isValidIsbn10(String isbn) {
        int sum = 0;
        for (int index = 0; index < 10; index++) {
            char digit = Character.toUpperCase(isbn.charAt(index));
            int value = digit == 'X' && index == 9 ? 10
                    : digit >= '0' && digit <= '9' ? digit - '0' : -1;
            if (value < 0) {
                return false;
            }
            sum += value * (10 - index);
        }
        return sum % 11 == 0;
    }

    private static boolean isValidIsbn13(String isbn) {
        int sum = 0;
        for (int index = 0; index < 13; index++) {
            char digit = isbn.charAt(index);
            if (digit < '0' || digit > '9') {
                return false;
            }
            sum += (digit - '0') * (index % 2 == 0 ? 1 : 3);
        }
        return sum % 10 == 0;
    }
}
