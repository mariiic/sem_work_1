package org.example.helpers;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.UUID;

public class PasswordEncoder {
    private final Base64.Encoder base64Encoder;

    public PasswordEncoder() {
        this.base64Encoder = Base64.getEncoder();
    }

    public String getRandomSalt(){
        return UUID.randomUUID().toString();
    }

    public String getSaltedPasswordHash(String password, String salt){
        try {
            String saltedPassword = password + salt;
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] passwordHashBytes = digest.digest(saltedPassword.getBytes(StandardCharsets.UTF_8));
            return base64Encoder.encodeToString(passwordHashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }
}
