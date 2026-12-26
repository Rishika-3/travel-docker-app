package com.travel;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;

/** Password hashing and a signed login cookie (works across several app replicas). */
final class Security {
    private static final Base64.Encoder ENC = Base64.getUrlEncoder().withoutPadding();
    private static final Base64.Decoder DEC = Base64.getUrlDecoder();

    static String hash(String password) throws GeneralSecurityException {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return ENC.encodeToString(salt) + ":" + ENC.encodeToString(pbkdf2(password, salt));
    }

    static boolean matches(String password, String stored) throws GeneralSecurityException {
        String[] p = stored.split(":");
        return MessageDigest.isEqual(pbkdf2(password, DEC.decode(p[0])), DEC.decode(p[1]));
    }

    private static byte[] pbkdf2(String password, byte[] salt) throws GeneralSecurityException {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 120_000, 256);
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
    }

    static String token(String username) throws GeneralSecurityException {
        String data = ENC.encodeToString(username.getBytes(StandardCharsets.UTF_8))
                + "." + (System.currentTimeMillis() + 3_600_000);
        return data + "." + sign(data);
    }

    /** Returns the username, or null if the cookie is missing, forged or expired. */
    static String verify(String token) throws GeneralSecurityException {
        if (token == null) return null;
        String[] p = token.split("\\.");
        if (p.length != 3) return null;
        boolean ok = MessageDigest.isEqual(sign(p[0] + "." + p[1]).getBytes(), p[2].getBytes());
        if (!ok || Long.parseLong(p[1]) < System.currentTimeMillis()) return null;
        return new String(DEC.decode(p[0]), StandardCharsets.UTF_8);
    }

    private static String sign(String data) throws GeneralSecurityException {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(System.getenv("APP_SECRET").getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        return ENC.encodeToString(mac.doFinal(data.getBytes(StandardCharsets.UTF_8)));
    }
}
