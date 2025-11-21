package fr.gouv.lf.www.security.captcha;

import java.text.ParseException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.util.WebUtils;

import com.nimbusds.jose.EncryptionMethod;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWEAlgorithm;
import com.nimbusds.jose.JWEHeader;
import com.nimbusds.jose.JWEObject;
import com.nimbusds.jose.Payload;
import com.nimbusds.jose.crypto.DirectEncrypter;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.BadJOSEException;
import com.nimbusds.jose.proc.JWEDecryptionKeySelector;
import com.nimbusds.jose.proc.JWEKeySelector;
import com.nimbusds.jose.proc.SimpleSecurityContext;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.JWTClaimsSet.Builder;
import com.nimbusds.jwt.proc.ConfigurableJWTProcessor;
import com.nimbusds.jwt.proc.DefaultJWTProcessor;

@Service
public class CaptchaServiceImpl implements CaptchaService {

  private final static Logger LOGGER = LoggerFactory.getLogger(CaptchaServiceImpl.class);

  private static ConfigurableJWTProcessor<SimpleSecurityContext> jwtProcessor;

  private final static int JWT_CAPTCHA_EXPIRATION_MINUTES = 5;

  private final static String JWT_CAPTCHA_COOKIE_PREFIX = "jwt-captcha-";

  private final static String JWT_COOKIE_PATH = "/download";

  private final static String JWT_TOKENS_COOKIE_NAME = "jwt-tokens";

  private final static String JWT_CLAIM_REMAINING_ATTEMPTS = "lfattempts";

  private final static String JWT_CLAIM_ID = "lfidfile";

  private final static String JWT_CLAIM_ALLOWED = "lfallowed";

  private final static String JWT_CLAIM_TOKEN_PREFIX = "lftoken_";

  private byte[] secretKey;

  @Autowired
  CaptchaGeneratorService captchaGeneratorService;

  @Autowired
  SecretKeyProvider secretKeyProvider;

  @PostConstruct
  public void init() throws KeyNotFoundException{
    // on recupère la clé de cryptage
    secretKey = secretKeyProvider.get256BitsAESKey();

    // on créé le processeur de jwt crypté pour ne pas le recréer à chaque appel
    jwtProcessor = new DefaultJWTProcessor<>();
    JWKSource<SimpleSecurityContext> jweKeySource = new ImmutableSecret<>(secretKey);
    JWEKeySelector<SimpleSecurityContext> jweKeySelector =
        new JWEDecryptionKeySelector<SimpleSecurityContext>(JWEAlgorithm.DIR, EncryptionMethod.A128CBC_HS256, jweKeySource);
    jwtProcessor.setJWEKeySelector(jweKeySelector);
  }

  @Override
  public CaptchaModel generateNewCaptcha(HttpServletResponse response, HttpServletRequest request, String id) {
    nullCheckId(id);
    try {
      // on génère aléatoirement un nouveau captcha initialisé au nombre de tentatives max
      CaptchaModel captcha = captchaGeneratorService.generateRandomCaptcha();

      // on construit le JWT à partir du captcha généré
      Map<String, Object> claimsMap = captcha.getSolutionMap();
      claimsMap.put(JWT_CLAIM_REMAINING_ATTEMPTS, captcha.getRemainingAttempts());
      claimsMap.put(JWT_CLAIM_ID, id);
      String jwt = buildJWEWithClaims(claimsMap);

      // on positionne le JWT dans la réponse et on retourne le captcha
      setJWTCookie(jwt, JWT_CAPTCHA_COOKIE_PREFIX+id, response, request);
      return captcha;
    } catch(JOSEException e) {
      throw new RuntimeException("impossible de générer le token du captcha",e);
    }
  }

  @Override
  public Optional<CaptchaModel> generateNewAttemptOrFail(HttpServletRequest request, HttpServletResponse response, String id) throws InvalidJWTCaptchaException {
    nullCheckId(id);
    try {
      // on récupère le nombre de tentative restantes depuis le cookie transmis
      Map<String, Object> claims = getJWTClaimsAsMap(request, JWT_CAPTCHA_COOKIE_PREFIX+id);
      if(!claims.containsKey(JWT_CLAIM_REMAINING_ATTEMPTS)) {
        LOGGER.error("claim " + JWT_CLAIM_REMAINING_ATTEMPTS + " non trouvée dans le jwt du captcha");
        setFailedJWTCookie(response, request, id);
        return Optional.empty();
      }
      int remainingAttempts = Integer.parseInt(claims.get(JWT_CLAIM_REMAINING_ATTEMPTS).toString());

      if(remainingAttempts>1) {
        // si  il reste des tentatives, on génère un nouveau captcha et on le place dans la réponse
        CaptchaModel captcha = captchaGeneratorService.generateRandomCaptcha();
        captcha.setRemainingAttempts(remainingAttempts - 1);
        Map<String, Object> claimsMap = captcha.getSolutionMap();
        claimsMap.put(JWT_CLAIM_REMAINING_ATTEMPTS, remainingAttempts - 1);
        claimsMap.put(JWT_CLAIM_ID, id);
        setJWTCookie(buildJWEWithClaims(claimsMap), JWT_CAPTCHA_COOKIE_PREFIX+id, response, request);
        return Optional.of(captcha);
      }else{
        // si c'était la dernière tentative, on place le cookie d'échec et on ne retourne pas de nouveau captcha
        setFailedJWTCookie(response, request, id);
        return Optional.empty();
      }
    }catch(NumberFormatException | JOSEException e) {
      throw new InvalidJWTCaptchaException("Impossible de parser le jwt de captcha",e);
    }
  }

  @Override
  public boolean isChallengeSuccess(HttpServletRequest request, CaptchaAnswer submittedAnswer, String id) throws InvalidJWTCaptchaException {
    nullCheckId(id);
    try {
      // on récupère la solution attendue dans le jwt transmis
      Map<String, Object> claims = getJWTClaimsAsMap(request, JWT_CAPTCHA_COOKIE_PREFIX+id);
      checkTokenId(id, claims);
      CaptchaAnswer solution = CaptchaAnswer.fromMap(claims);
      // on compare la solution attendue avec la solution soumise
      return solution.equals(submittedAnswer);
    } catch (ParseCaptchaException e) {
      throw new InvalidJWTCaptchaException("Impossible de parser le jwt de captcha",e);
    }
  }

  @Override
  public void generateSuccessToken(HttpServletResponse response, HttpServletRequest request, String id){
    nullCheckId(id);
    // on crée le JWT de passage du captcha qui autorise le téléchargement et on le place dans la réponse
    try {
      Map<String, Object> claims = new HashMap<>();
      claims.put(JWT_CLAIM_ALLOWED, true);
      claims.put(JWT_CLAIM_ID, id);
      String jwt = buildJWEWithClaims(claims);
      setJWTCookie(jwt, JWT_CAPTCHA_COOKIE_PREFIX+id, response, request);
    } catch (JOSEException e) {
      throw new RuntimeException("Le token de succés du captcha n'a pas pu être créé",e);
    }
  }

  @Override
  public CaptchaAttemptsStatus getStatus(HttpServletResponse response, HttpServletRequest request, String id) {
    if(id==null) {
      return CaptchaAttemptsStatus.FAILED;
    }
    try {
      Cookie jwtCookie = WebUtils.getCookie(request, JWT_CAPTCHA_COOKIE_PREFIX+id);
      if(jwtCookie==null) {
        // si il n'y a encore aucun cookie, le captcha n'a aps encore été généré
        return CaptchaAttemptsStatus.NO_ATTEMPT;
      }
      if(jwtCookie.getValue().equals(CaptchaAttemptsStatus.EXPIRED.name())) {
        // si le cookie a expiré, et que sa valeur a été réinitialisé
        return CaptchaAttemptsStatus.EXPIRED;
      }
      Map<String, Object> claims = getJWTClaimsAsMap(request, JWT_CAPTCHA_COOKIE_PREFIX+id);
      checkTokenId(id, claims);
      // si la claim de succés est présente dans le jwt et vaut true alors l'utilisateur est autorisé à télécharger
      if(claims.get(JWT_CLAIM_ALLOWED)!=null && Boolean.parseBoolean(claims.get(JWT_CLAIM_ALLOWED).toString())) {
        return CaptchaAttemptsStatus.ALLOWED;
      }
      // si la claim de succés est présente dans le jwt et vaut false alors l'utilisateur est bloqué
      if(claims.get(JWT_CLAIM_ALLOWED)!=null && !Boolean.parseBoolean(claims.get(JWT_CLAIM_ALLOWED).toString())) {
        return CaptchaAttemptsStatus.FAILED;
      }
      // si la claim du nombre de tentative est présente, un captcha est en cours
      if(claims.get(JWT_CLAIM_REMAINING_ATTEMPTS)!=null){
        return CaptchaAttemptsStatus.ATTEMPT_IN_PROGRESS;
      }
      throw new IllegalStateException("Impossible de déduire l'état de passage du captcha à partir du cookie du captcha");
    }catch(ExpiredJWTCaptchaException e) {
      // si le jwt n'a pas pu être lu car expiré, on renvoit le statut d'expiration
      return CaptchaAttemptsStatus.EXPIRED;
    }catch(InvalidJWTCaptchaException e) {
      throw new IllegalStateException("Impossible de déduire l'état de passage du captcha car le cookie du captcha n'a pas pu etre lu",e);
    }finally {
      //[ALM-1225][Mantis-14071] vide le contenu des cookies qui ont expiré afin de reduire la taille du header
      cleanExpiredJwtCookies(response, request, JWT_CAPTCHA_COOKIE_PREFIX, id);
    }
  }


  @Override
  public String setFileTokenForId(String id, HttpServletRequest request, HttpServletResponse response){
    if(id==null) {
      throw new IllegalArgumentException("id obligatoire pour positionner le token du fichier. null donné.");
    }
    // on créé le claims du jwt renvoyé et on y ajoute le nouveau token généré
    Map<String, Object> newClaims = new HashMap<>();
    String token = TokenUtils.getToken(20);
    newClaims.put(JWT_CLAIM_TOKEN_PREFIX+token, id);

    // Si des tokens étaient déjà présents avant, on ajoute la liste des tokens existants à la liste des tokens renvoyés
    if(request!=null) {
      Cookie jwtCookie = WebUtils.getCookie(request, JWT_TOKENS_COOKIE_NAME);
      if(jwtCookie!=null) {
        try {
          // on transfere tous les tokens existants dans le nouveau cookie
          newClaims.putAll(getJWTClaimsAsMap(request, JWT_TOKENS_COOKIE_NAME));
        } catch (InvalidJWTCaptchaException e) {
          // on ne gere pas cette erreur, donc le jwt est reinitialisé car il était invalide
          LOGGER.error("JWT de token invalide lors de l'ajout d'un nouveau token");
        }
      }
    }

    // on construit et on positionne le nouveau cookie de liste des tokens
    try {
      String newTokenJwt = buildJWEWithClaims(newClaims);
      setJWTCookie(newTokenJwt, JWT_TOKENS_COOKIE_NAME, response, request);
    }catch(JOSEException e) {
      throw new RuntimeException("impossible de construire le JWE de la liste de token", e);
    }

    return token;
  }

  @Override
  public Optional<String> getIdForToken(String token, HttpServletRequest request) {
    try {
      // on récupère dans le cookie des tokens le token concerné
      Object id = getJWTClaimsAsMap(request, JWT_TOKENS_COOKIE_NAME).get(JWT_CLAIM_TOKEN_PREFIX+token);
      return id == null ? Optional.empty() : Optional.of(id.toString());
    } catch (InvalidJWTCaptchaException e) {
      LOGGER.error("JWT de token invalide lors de la récupération d'un token de fichier", e);
      return Optional.empty();
    }
  }

  private String buildJWEWithClaims(Map<String, Object> claimsMap) throws JOSEException {

    Builder claimBuilder = new JWTClaimsSet.Builder();

    // on ajoute au jwt une claim par entrée de la map donnée
    claimsMap.forEach( (k,v) -> claimBuilder.claim(k, v) );

    // on positionne les claims publiques comme l'expiration
    Date now = new Date();
    claimBuilder
      // la pratique a montré que le token n'est pas considéré expiré avant le temps donné + 1min.
      // ici comme on veut un temps d'expiration précis, on retire 1minute pour fixer le temps voulu
      .expirationTime(new Date(now.getTime() + 1000*60*(JWT_CAPTCHA_EXPIRATION_MINUTES-1)))
        .issueTime(now);

    // on construit le payload et le header du JWT
    JWTClaimsSet claims = claimBuilder.build();
    Payload jwtPayload = new Payload(claims.toJSONObject());
    JWEHeader header = new JWEHeader(JWEAlgorithm.DIR, EncryptionMethod.A128CBC_HS256);

    // on créé le JWE a partir du header et payload et on le crypte avec la clé de cryptage
    DirectEncrypter encrypter = new DirectEncrypter(secretKey);
    JWEObject jweObject = new JWEObject(header, jwtPayload);
    jweObject.encrypt(encrypter);

    return jweObject.serialize();
  }

  private Map<String, Object> getJWTClaimsAsMap(HttpServletRequest request, String jwtKey) throws InvalidJWTCaptchaException{

    // on récupère le JWE avec la gestion d'erreur
    Cookie jwtCookie = WebUtils.getCookie(request, jwtKey);
    if(jwtCookie==null) {
      throw new InvalidJWTCaptchaException("Cookie "+jwtKey+" non trouvé lors de la vérification du captcha.");
    }
    String jwt = jwtCookie.getValue();

    try {
      // on parse la liste des claims et on les renvoit sous forme de Map modifiable
      JWTClaimsSet claims = jwtProcessor.process(jwt, null);
      return new HashMap<>(claims.getClaims());
    } catch (BadJOSEException e){
      throw new ExpiredJWTCaptchaException("captcha jwt expiré");
    } catch (ParseException | JOSEException e) {
      throw new InvalidJWTCaptchaException("Impossible de parser le jwt de captcha",e);
    }
  }

  private void setJWTCookie(String jwt, String cookieName, HttpServletResponse response, HttpServletRequest request) {
    // nouveau cookie si il n'existe pas
    Cookie jwtCookie = new Cookie(cookieName,jwt);

    // si il existe dans la réponse, on le remplace
        Cookie cookie = WebUtils.getCookie(request, cookieName);
        if(cookie!=null) {
          cookie.setHttpOnly(true);
            jwtCookie = cookie;
            jwtCookie.setValue(jwt);
        }

    jwtCookie.setPath(JWT_COOKIE_PATH);

        // si le cookie est expiré, on le supprime en initialisant sa durée à 0
        if(StringUtils.isNotEmpty(jwt) && jwt.equals(CaptchaAttemptsStatus.EXPIRED.name()))
          jwtCookie.setMaxAge(0);
    else
      jwtCookie.setMaxAge(-1);

    jwtCookie.setHttpOnly(true);
    response.addCookie(jwtCookie);
  }

  private void setFailedJWTCookie(HttpServletResponse response, HttpServletRequest request, String id) {
    try {
      // on créé le jwt qui indique l'échec du captcha
      Map<String, Object> claims = new HashMap<>();
      claims.put(JWT_CLAIM_ALLOWED, false);
      claims.put(JWT_CLAIM_ID, id);
      String jwt = buildJWEWithClaims(claims);
      setJWTCookie(jwt, JWT_CAPTCHA_COOKIE_PREFIX+id, response, request);
    } catch (JOSEException e) {
      LOGGER.error("Erreur lors du positionnement du token du captcha en echec. Cela peut causer un nombre illimité de tentative de passage de captcha dans une même session", e);
    }
  }

  private void nullCheckId(String id) {
    if(id==null) {
      throw new IllegalArgumentException("l'id du fichier concerné par le captcha ne doit pas être null");
    }
  }

  private void checkTokenId(String id, Map<String, Object> claims) throws InvalidJWTCaptchaException{
    // on verifie que le token concerne le bon fichier
    if(claims.get(JWT_CLAIM_ID)==null || !claims.get(JWT_CLAIM_ID).equals(id)) {
      // mauvais id
      throw new InvalidJWTCaptchaException("Le captcha récupéré n'a pas le bon id");
    }
  }

  /**
   * [ALM-1225][Mantis-14071] Cette methode permet de supprimer tous les cookies captcha qui sont expirés
   * @param response
   * @param request
   * @param jwtPrefix
   * @param id
   */
  private void cleanExpiredJwtCookies(HttpServletResponse response, HttpServletRequest request, String jwtPrefix, String id){
    try {
      Cookie[] cookies = request.getCookies();
      for(Cookie jwtCookie: cookies){
        String cookieName = jwtCookie.getName();
        if(jwtCookie!=null && cookieName.startsWith(jwtPrefix) && !cookieName.equals(jwtPrefix+id) && !jwtCookie.getValue().equals(CaptchaAttemptsStatus.EXPIRED.name())) {
          try {
            Map<String, Object> claims = getJWTClaimsAsMap(request, cookieName);
            checkTokenId(cookieName, claims);
          }catch(ExpiredJWTCaptchaException e) {
            // si le jwt n'a pas pu être lu car expiré, on vide son contenu
            setJWTCookie(CaptchaAttemptsStatus.EXPIRED.name(), cookieName, response, request);
          }catch(InvalidJWTCaptchaException e) {
            //setJWTCookie(CaptchaAttemptsStatus.EXPIRED.name(), cookieName, response, request);
          }
        }
      }

    }catch(Exception e) {}
  }


}
