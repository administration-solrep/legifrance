package fr.gouv.lf.www.security.captcha;

import java.util.Map;

/**
 * Représente un captcha. Contient les informations de l'épreuve de captcha, de sa solution associée et du combre de tentatives restantes.
 * Immutable
 */
public class CaptchaModel {

  public static final int MAX_ATTEMPS = 3;

  private final CaptchaChallenge challenge;

  private final CaptchaAnswer solution;

  private int remainingAttempts;

  /**
   * Construit une instance de CaptchaModel initialisée avec le nombre de tentative donné.
   * @param challenge l'epreuve du captcha. Non null.
   * @param solution la solution associées à l'epreuve donnée. Non null.
   * @param le nombre de tentatives restantes pour passer le captcha.
   * @throws IllegalArgumentException si le challenge ou la solution est null.
   */
  public CaptchaModel(CaptchaChallenge challenge, CaptchaAnswer solution, int remainingAttempts) {
    this(challenge, solution);
    this.remainingAttempts = remainingAttempts;
  }

  /**
   * Construit une instance de CaptchaModel initialisée avec le nombre de tentative maximum.
   * @param challenge l'epreuve du captcha. Non null.
   * @param solution la solution associées à l'epreuve donnée. Non null.
   * @throws IllegalArgumentException si le challenge ou la solution est null.
   */
  public CaptchaModel(CaptchaChallenge challenge, CaptchaAnswer solution) {
    if(challenge==null || solution==null) {
      throw new IllegalArgumentException("La captcha doit être construit avec une epreuve et une solution");
    }
    this.challenge = challenge;
    this.solution = solution;
    this.remainingAttempts = MAX_ATTEMPS;
  }

  public CaptchaChallenge getChallenge() {
    return challenge;
  }

  public CaptchaAnswer getSolution() {
    return solution;
  }

  public int getRemainingAttempts() {
    return remainingAttempts;
  }

  public void setRemainingAttempts(int remainingAttempts) {
    this.remainingAttempts = remainingAttempts;
  }

  /**
   * @return la solution du captcha sous forme de Map, afin de transmettre plus facilement cette information
   * La réponse du captcha retournée est reconstituable en utilisant <code>CaptchaAnswer.fromMap(map)</code>
   */
  public Map<String, Object> getSolutionMap(){
    return solution.toMap();
  }

}
