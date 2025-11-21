package fr.gouv.lf.www.security.captcha;

public interface CaptchaGeneratorService {

  /**
   * @return une instance de CaptchaModel avec le challenge et la bonne réponse associée.
   * Le nombre de tentative est initialisé au nombre de tentatives maximum.
   * Il doit être changé dans le cas où il ne s'agit pas de la première tentative.
   */
  CaptchaModel generateRandomCaptcha();

}
