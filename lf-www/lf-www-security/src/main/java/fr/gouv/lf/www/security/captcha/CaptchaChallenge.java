package fr.gouv.lf.www.security.captcha;

/**
 * Représente l'epreuve du captcha à passer
 * A une instance de <code>CaptchaChallenge</code> est associée une bonne réponse représentée par <code>CaptchaAnswer</code>.
 */
public class CaptchaChallenge {

  private final String firstTerm;

  private final String secondTerm;

  private final String sum;

  public CaptchaChallenge(String firstTerm, String secondTerm, String sum) {
    this.firstTerm = firstTerm;
    this.secondTerm = secondTerm;
    this.sum = sum;
  }

  /**
   *  dans le captcha equation, représente le premier terme de la somme, ou '?' s'il s'agit de l'inconnu de l'équation
   */
  public String getFirstTerm() {
    return firstTerm;
  }

  /**
   *  dans le captcha equation, représente le second terme de la somme, ou '?' s'il s'agit de l'inconnu de l'équation
   */
  public String getSecondTerm() {
    return secondTerm;
  }

  /**
   *  dans le captcha equation, représente le résutat de la somme, ou '?' s'il s'agit de l'inconnu de l'équation
   */
  public String getSum() {
    return sum;
  }

}
