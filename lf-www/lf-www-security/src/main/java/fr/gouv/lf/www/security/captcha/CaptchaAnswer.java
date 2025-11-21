package fr.gouv.lf.www.security.captcha;

import java.util.HashMap;
import java.util.Map;

/**
 * Représente la réponse pour un captcha donné.<br>
 * A une instance de <code>CaptchaChallenge </code>est associée une bonne réponse.
 * Les réponses sont comparées en utilisant equals(). 2 bonnes réponses à un challenge doivent vérifier equals().
 */
public class CaptchaAnswer {

  /**
   * Clé de l'attribut answer lors de la conversion de l'instance en Map
   */
  private final static String MAP_KEY_ANSWER = "lfanswer";

  private final String answer;

  public CaptchaAnswer(String answer) {
    this.answer = answer;
  }

  /**
   *  dans le captcha equation, représente l'inconnu de l'equation sous forme de String
   */
  public String getAnswer() {
    return answer;
  }

  /**
   *  Convertit une Map en instance de CaptchaAnswer.
   *  La composition de toMap et fromMap est l'identité. Cela signifie que
   *  <code>fromMap(instance.toMap()).equals(instance)</code> est vrai pour toute instance non null
   *  @param une map qui doit contenir toutes les clés nécéssaires pour construire les attributs de l'instance
   *  @return une nouvelle instance de CaptchaAnswer construite a partir de la Map
   *  @throws ParseCaptchaException si une clé pour construire l'instance est manqaunte
   */
  public static CaptchaAnswer fromMap(Map<String, Object> map) throws ParseCaptchaException {
    if(!map.containsKey(MAP_KEY_ANSWER)) {
      throw new ParseCaptchaException("Clé " + MAP_KEY_ANSWER + " non trouvée lors de la lecture du captcha");
    }
    String answer = map.get(MAP_KEY_ANSWER)==null ? null : map.get(MAP_KEY_ANSWER).toString();
    return new CaptchaAnswer(answer);
  }

  /**
   *  Convertit l'instance de CaptchaAnswer en Map.
   *  La composition de toMap et fromMap est l'identité. Cela signifie que
   *  <code>fromMap(instance.toMap()).equals(instance)</code> est vrai pour toute instance non null
   *  @return une nouvelle Map contenant les entrées nécéssaires pour reconstruire une instance de CaptchaAnswer.
   */
  public Map<String, Object> toMap() {
    Map<String, Object> map = new HashMap<>();
    map.put(MAP_KEY_ANSWER, answer);
    return map;
  }

  @Override
  public int hashCode() {
    try {
      // on essaie de hasher sur la valeur numérique
      return Integer.parseInt(answer.trim());
    }catch(NumberFormatException | NullPointerException e) {
      // on ignore l'erreur et on applique le hashcode sur le string
    }
    final int prime = 31;
    int result = 1;
    return prime * result + ((answer == null) ? 0 : answer.hashCode());
  }

  @Override
  public boolean equals(Object obj) {
    if (this == obj)
      return true;
    if (obj == null)
      return false;
    if (getClass() != obj.getClass())
      return false;
    CaptchaAnswer other = (CaptchaAnswer) obj;
    if (answer == null) {
      if (other.answer != null)
        return false;
    } else {
      try {
        // on essaie de tester l'égalité sur la valeur numérique
        int number = Integer.parseInt(answer.trim());
        int numberOther = Integer.parseInt(other.answer.trim());
        return number==numberOther;
      }catch(NumberFormatException | NullPointerException e) {
        // si échec on teste l'égalité sur les strings
        return answer.equals(other.answer);
      }
    }
    return true;
  }
}
