
package com.shelfiq.util;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtil {

    // HASH PASSWORD
    public static String hashPassword(String password) {

        return BCrypt.hashpw(
            password,
            BCrypt.gensalt(12)
        );
    }

    // VERIFY PASSWORD
    public static boolean checkPassword(
            String password,
            String hashedPassword) {

        if (password == null || hashedPassword == null) {
            return false;
        }

        try {
            return BCrypt.checkpw(password, hashedPassword);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
