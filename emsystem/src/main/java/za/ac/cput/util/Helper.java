package za.ac.cput.util;

import java.time.LocalDate;

public class Helper {

    public static boolean isNullOrEmpty(String s) {
        if (s == null || s.isBlank())
            return true;
        return false;
    }

    public static boolean isIntNotValid(int i) {    //checks int
        if (i < 0)
            return true;
        return false;
    }

    public static boolean isDoubleNotValid(double d) {    //checks double
        if (!Double.isFinite(d) || d < 0)
            return true;
        return false;
    }
    public static boolean isValidUserId(String userId) {
        if (userId == null || userId.isEmpty()) {
            return false;
        }
        String userIdRegex = "^\\d{13}$";
        return userId.matches(userIdRegex);
    }

    public static boolean isValidEmail(String email){
        if (email == null || email.isEmpty()) {
            return false;
        }
        String emailRegex = "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$";
        return email.matches(emailRegex);
    }

    // Password must be at least 8 characters and contain a letter and a number
    public static boolean isValidPassword(String password) {
        if (password == null || password.length() < 8) {
            return false;
        }
        return password.matches(".*[A-Za-z].*") && password.matches(".*\\d.*");
    }

    // South African postal codes are four digits
    public static boolean isValidPostalCode(String postalCode) {
        if (postalCode == null) {
            return false;
        }
        return postalCode.matches("\\d{4}");
    }

    public static boolean isValidDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            return false;
        }
        return !endDate.isBefore(startDate);
    }
}
