package fr.gouv.lf.www.security.captcha;

import java.security.SecureRandom;

public final class TokenUtils {

  private TokenUtils() {
  }

  /**
   * Génère un token aléatoire sous forme d'un String de la longueur donnée
   * @param length la longueur du token retourné
   * @return un String aléatoire de la longueur donnée
   */
  public static String getToken(int length) {
      SecureRandom random = new SecureRandom();
      String charsStr = "avwxbcBLC$DEFdefMoSTgqrhkm4560n79pNO@PQRstuy8zGUAVijWXYZ2HJK3!";

      StringBuilder token = new StringBuilder(length);
      for (int i = 0; i < length; i++) {
        token.append(charsStr.charAt(random.nextInt(charsStr.length())));
      }
      return token.toString();
  }

}
