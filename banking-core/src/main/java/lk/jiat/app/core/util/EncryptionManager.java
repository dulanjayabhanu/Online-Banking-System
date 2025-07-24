package lk.jiat.app.core.util;

import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class EncryptionManager {
    public static String encrypt(String password){
        try{
            MessageDigest messageDigest = MessageDigest.getInstance("MD5");
            messageDigest.update(password.getBytes(), 0, password.length());
            BigInteger bigIntegerValue = new BigInteger(1, messageDigest.digest());

            return bigIntegerValue.toString(16);

        }catch (NoSuchAlgorithmException e){
            throw new RuntimeException(e);
        }
    }
}
