package fr.gouv.lf.www.security.captcha;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.util.Optional;

/**
 * Service gérant la sécurité relative au passage du captcha pour prévenir les indexations des documents protégés
 */
public interface CaptchaService {

  /**
   * Créé aléatoirement un nouveau captcha et positionne ce captcha dans la réponse HTTP
   * @param response l'objet dans lequel positionner ce captcha
   * @param request la requete dans laquelle il existe potentiellement un cookie à remplacer
   * @param l'id du fichier protégé par le captcha généré
   * @return le captcha avec le challenge, la réponse associée, initialisé avec le nombre de tentative maximum.
   * @throws RuntimeException si un problème a été rencontré lors du positionnement du captcha dans la réponse.
   * @throws NullPointerException si la response donnée est null
   */
  CaptchaModel generateNewCaptcha(HttpServletResponse response, HttpServletRequest request, String id);

  /**
   * Créé aléatoirement un nouveau captcha a partir du captcha courant et positionne ce captcha dans la réponse HTTP
   * @param response l'objet dans lequel positionner ce nouveau captcha
   * @param l'id du fichier protégé par le captcha
   * @return le captcha avec le challenge, la réponse associée, et un nombre de tentative décrémenté à partir du captcha de la requete.
   * Si le nombre de tentative maximum est atteint, alors un Optional vide est retourné et l'échec est indiqué dans la response.
   * @throws ExpiredJWTCaptchaException si le captcha présent dans la requete n'a pas pu etre lu car expiré
   * @throws InvalidJWTCaptchaException si le captcha présent dans la requete n'a pas pu etre lu
   * @throws NullPointerException si la response ou la request donnée est null
   */
  Optional<CaptchaModel> generateNewAttemptOrFail(HttpServletRequest request, HttpServletResponse response, String id) throws InvalidJWTCaptchaException;

  /**
   * Vérifie si la réponse donnée correspond à la réponse attendue (la réponse attendue doit être positionnée dans la requete). Ne modifie pas les paramétres données.
   * @param request l'objet a partir duquel récupérer la réponse attendue
   * @param submittedAnswer la réponse soumise à vérifier. null renverra toujours false.
   * @param l'id du fichier pour lequel vérifier le captcha
   * @return true si les deux réponses à comparer sont égales (succés du captcha), false sinon
   * @throws ExpiredJWTCaptchaException si le captcha présent dans la requete n'a pas pu etre lu car expiré
   * @throws InvalidJWTCaptchaException si le captcha présent dans la requete n'a pas pu etre lu
   * @throws NullPointerException si la request donnée est null
   */
  boolean isChallengeSuccess(HttpServletRequest  request, CaptchaAnswer submittedAnswer, String id) throws InvalidJWTCaptchaException;

  /**
   * Positionne dans la réponse l'indication de succés du passage du captcha.
   * @param response la response dans laquelle positionner le token
   * @param request la requete dans laquelle il existe potentiellement un cookie à remplacer
   * @param l'id du fichier sur lequel positionner le succés du captcha
   * @throws RuntimeException si le token n'a pas pu être créé
   * @throws NullPointerException si la response donnée est null
   */
  void generateSuccessToken(HttpServletResponse response, HttpServletRequest request, String id);

  /**
   * Teste le statut actuel de l'utilisateur sur le passage du captcha. Ne modifie pas la request.
   * @param request la requete contenant l'information sur le captcha
   * @param l'id de fichier sur lequel vérifier le statut du captcha ou null si il s'agit simplement de vérifier l'expiration
   * @return le statut du passage du captcha sur le fichier donné par id (cf documentation de CaptchaAttemptsStatus). Seulement FAILED ou EXPIRED si l'id donné est null
   * @throws IllegalStateException si le captcha présent dans la requete n'a pas pu etre lu
   * @throws NullPointerException si la request donnée est null
   */
  CaptchaAttemptsStatus getStatus(HttpServletResponse response, HttpServletRequest request, String id);


  /**
   * Gestion des tokens des liens de téléchargement :
   * génère un nouveau token de fichier à télécharger et ajoute ce token à la liste des tokens de l'utilisateur
   * @param id l'id métier du fichier à télécharger
   * @param request la requete dans laquelle sont présents les tokens existants (les tokens existants sont conservés en les ajoutant à la réponse). aucun token transféré si null.
   * @param response la réponse dans laquelle positionner les tokens existants + le nouveau token généré
   * @return le Token qui a été ajouté. Ce token doit être utilisé pour identifier un fichier à télécharger par un utilisateur au lieu de positionner directement l'id du texte.
   * @throws RuntimeException si le token n'a pas pu etre positionné dans la response
   * @throws NullPointerException si la response donnée est null
   * @throws IllegalArgumentException si l'id donné est null
   */
  String setFileTokenForId(String id, HttpServletRequest request, HttpServletResponse response);

  /**
   * Récupère l'id métier du texte à partir du token généré et de la requete contenant l'information sur le token
   * @param token le token qui avait été généré pour l'id à récupérer
   * @param request la requete contenant les tokens (via cookie)
   * @return l'id métier du fichier correspondant au token si le token existe. Un Optional vide si la liste de tokens n'a pas pu être lu ou si le token n'existe pas dans la requete.
   */
  Optional<String> getIdForToken(String token, HttpServletRequest request);

}
