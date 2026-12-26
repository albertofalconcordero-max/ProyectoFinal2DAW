package util;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Hash de contraseñas con PBKDF2 (viene con Java, no hace falta ninguna librería).
 *
 * Idea:
 *  1. Generamos una "sal": 16 bytes aleatorios distintos para cada usuario.
 *     Así dos usuarios con la misma contraseña tienen hashes distintos.
 *  2. Aplicamos PBKDF2-HMAC-SHA256 muchas veces (ITERACIONES) a contraseña + sal.
 *     Repetirlo tantas veces lo hace lento a propósito: a un atacante que robe
 *     la base de datos le costaría muchísimo probar contraseñas.
 *  3. Guardamos todo en un solo texto: algoritmo$iteraciones$sal$hash
 *
 * Para comprobar un login repetimos el cálculo con la sal guardada y
 * comparamos el resultado. La contraseña original nunca se puede recuperar.
 *
 * @author alber
 */
public final class Contrasenas {

    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";
    private static final String PREFIJO = "pbkdf2_sha256";
    /** Valor recomendado por OWASP para PBKDF2-HMAC-SHA256. */
    private static final int ITERACIONES = 600_000;
    private static final int BYTES_SAL = 16;
    private static final int BITS_HASH = 256;

    private static final SecureRandom ALEATORIO = new SecureRandom();

    private Contrasenas() {
        // Clase de utilidades: no se crean objetos de ella
    }

    /** Devuelve el texto que se guarda en la columna password_hash. */
    public static String generarHash(String contrasena) {
        byte[] sal = new byte[BYTES_SAL];
        ALEATORIO.nextBytes(sal);
        byte[] hash = pbkdf2(contrasena.toCharArray(), sal, ITERACIONES);
        Base64.Encoder b64 = Base64.getEncoder();
        return PREFIJO + "$" + ITERACIONES + "$" + b64.encodeToString(sal) + "$" + b64.encodeToString(hash);
    }

    /** true si la contraseña escrita corresponde al hash guardado. */
    public static boolean comprobar(String contrasena, String hashGuardado) {
        if (contrasena == null || hashGuardado == null) {
            return false;
        }
        String[] partes = hashGuardado.split("\\$");
        if (partes.length != 4 || !PREFIJO.equals(partes[0])) {
            return false;
        }
        int iteraciones = Integer.parseInt(partes[1]);
        byte[] sal = Base64.getDecoder().decode(partes[2]);
        byte[] esperado = Base64.getDecoder().decode(partes[3]);
        byte[] calculado = pbkdf2(contrasena.toCharArray(), sal, iteraciones);
        // isEqual tarda lo mismo acierte o falle, así no da pistas por el tiempo de respuesta
        return MessageDigest.isEqual(esperado, calculado);
    }

    private static byte[] pbkdf2(char[] contrasena, byte[] sal, int iteraciones) {
        PBEKeySpec spec = new PBEKeySpec(contrasena, sal, iteraciones, BITS_HASH);
        try {
            return SecretKeyFactory.getInstance(ALGORITMO).generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("PBKDF2 no disponible en esta JVM", e);
        } finally {
            spec.clearPassword();
        }
    }
}
