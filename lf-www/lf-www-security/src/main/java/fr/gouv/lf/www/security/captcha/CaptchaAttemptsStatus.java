package fr.gouv.lf.www.security.captcha;

/**
 * Statut du passage du captcha pour l'utilisateur
 */
public enum CaptchaAttemptsStatus {

  /** aucun passage du captcha n'a encore été tenté */
  NO_ATTEMPT,

  /** un captcha a déjà été créé et est en cours de résolution */
  ATTEMPT_IN_PROGRESS,

  /** toutes les tentatives de passage du captcha ont échoué */
  FAILED,

  /** la dernière mise à jour de statut est trop ancienne et le captcha a expiré. Il faut repasser l'epreuve */
  EXPIRED,

  /** le captcha a été passé avec succés par l'utilisateur */
  ALLOWED;

}
