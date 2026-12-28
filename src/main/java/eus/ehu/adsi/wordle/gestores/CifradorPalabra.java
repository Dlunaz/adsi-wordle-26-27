package eus.ehu.adsi.wordle.gestores;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

// Cifra la palabra de los retos para que no se pueda leer abriendo la base de datos.
// Se usa AES (y no un hash) porque hay que recuperar la palabra para poder jugar.
class CifradorPalabra {

    // La clave está en el código: protege la base de datos, no frente a quien tenga el programa
    private static final String CLAVE = "wordle-adsi-retos";
    private static final String ALGORITMO = "AES/GCM/NoPadding";
    private static final int TAMANO_IV = 12;

    private CifradorPalabra() {
    }

    static String cifrar(String palabra) {
        try {
            // Valor aleatorio: la misma palabra queda cifrada distinta en cada reto
            byte[] iv = new byte[TAMANO_IV];
            new SecureRandom().nextBytes(iv);

            byte[] cifrada = crearCipher(Cipher.ENCRYPT_MODE, iv)
                    .doFinal(palabra.getBytes(StandardCharsets.UTF_8));

            // Se guardan juntos el valor aleatorio y la palabra cifrada, en forma de texto
            byte[] todo = ByteBuffer.allocate(iv.length + cifrada.length).put(iv).put(cifrada).array();
            return Base64.getEncoder().encodeToString(todo);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No se ha podido cifrar la palabra", e);
        }
    }

    static String descifrar(String texto) {
        try {
            // Se separan las dos partes que se juntaron al cifrar
            ByteBuffer todo = ByteBuffer.wrap(Base64.getDecoder().decode(texto));
            byte[] iv = new byte[TAMANO_IV];
            todo.get(iv);
            byte[] cifrada = new byte[todo.remaining()];
            todo.get(cifrada);

            return new String(crearCipher(Cipher.DECRYPT_MODE, iv).doFinal(cifrada), StandardCharsets.UTF_8);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No se ha podido descifrar la palabra", e);
        }
    }

    private static Cipher crearCipher(int modo, byte[] iv) throws GeneralSecurityException {
        // SHA-256 convierte la clave en los 32 bytes que necesita AES
        byte[] clave = MessageDigest.getInstance("SHA-256").digest(CLAVE.getBytes(StandardCharsets.UTF_8));
        Cipher cipher = Cipher.getInstance(ALGORITMO);
        cipher.init(modo, new SecretKeySpec(clave, "AES"), new GCMParameterSpec(128, iv));
        return cipher;
    }
}
