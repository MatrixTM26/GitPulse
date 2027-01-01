package Com.Xtm26.GitPulse.Core;

import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;
import java.security.KeyStore;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

public final class Vault {
    private static SecretKey Key() throws Exception {
        KeyStore Store = KeyStore.getInstance("AndroidKeyStore");
        Store.load(null);
        if (!Store.containsAlias("GitPulse")) {
            KeyGenerator Maker = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
            Maker.init(new KeyGenParameterSpec.Builder("GitPulse", KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .build());
            Maker.generateKey();
        }
        return (SecretKey) Store.getKey("GitPulse", null);
    }

    public static String Seal(String Plain) {
        try {
            Cipher Engine = Cipher.getInstance("AES/GCM/NoPadding");
            Engine.init(Cipher.ENCRYPT_MODE, Key());
            byte[] Data = Engine.doFinal(Plain.getBytes("UTF-8"));
            return Base64.encodeToString(Engine.getIV(), Base64.NO_WRAP) + ":" + Base64.encodeToString(Data, Base64.NO_WRAP);
        } catch (Exception Problem) {
            return "";
        }
    }

    public static String Open(String Sealed) {
        if (Sealed.isEmpty()) return "";
        try {
            String[] Parts = Sealed.split(":");
            Cipher Engine = Cipher.getInstance("AES/GCM/NoPadding");
            Engine.init(Cipher.DECRYPT_MODE, Key(), new GCMParameterSpec(128, Base64.decode(Parts[0], Base64.NO_WRAP)));
            return new String(Engine.doFinal(Base64.decode(Parts[1], Base64.NO_WRAP)), "UTF-8");
        } catch (Exception Problem) {
            return "";
        }
    }
}
