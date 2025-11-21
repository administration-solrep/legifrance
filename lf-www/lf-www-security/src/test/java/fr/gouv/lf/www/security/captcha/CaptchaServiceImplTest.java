package fr.gouv.lf.www.security.captcha;

import static org.junit.Assert.*;

import java.util.Optional;

import jakarta.annotation.Resource;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.powermock.core.classloader.annotations.PowerMockIgnore;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

@RunWith(PowerMockRunner.class)
@PrepareForTest({CaptchaServiceImpl.class})
@PowerMockIgnore({"com.sun.org.apache.xerces.*", "javax.xml.*", "org.xml.*","javax.crypto.*"})
public class CaptchaServiceImplTest {

  String testCryptKey = "A%D*G-KaPdSgVkYp3s6v9y/B?E(H+MbQ";

  CaptchaModel testCaptcha = new CaptchaModel(new CaptchaChallenge("4", "?", "onze"), new CaptchaAnswer("7"));

  @Mock
  CaptchaGeneratorService captchaGeneratorService;

  @Mock
  SecretKeyProvider secretKeyProvider;

  @Mock
  HttpServletRequest request;

  @Mock
  HttpServletResponse response;

  @InjectMocks
  @Resource
  CaptchaServiceImpl service;

  @Before
  public void before() throws KeyNotFoundException{
    // instantiation du service testé
    service = new CaptchaServiceImpl();
    // injection des deps
    service.captchaGeneratorService = captchaGeneratorService;
    service.secretKeyProvider = secretKeyProvider;

    MockitoAnnotations.initMocks(this);

    // construction des mocks des deps
    Mockito.when(secretKeyProvider.get256BitsAESKey()).thenReturn(testCryptKey.getBytes());
    Mockito.when(captchaGeneratorService.generateRandomCaptcha()).thenReturn(testCaptcha);

    // init du service
    service.init();

    // par défault le premier appel se fait sans cookies
    Cookie[] cookiesFirstReq = {};
    Mockito.when(request.getCookies()).thenReturn(cookiesFirstReq);

  }

  @Test
  public void testGenerateNewCaptcha_noCookie() {

    // creation de l'objet response à vérifier
    HttpServletResponseTestWrapper responseWrapper = new HttpServletResponseTestWrapper(response);
    // génération d'un nouveau captcha
    CaptchaModel captcha = service.generateNewCaptcha(responseWrapper, request, "id1");

    assertEquals(CaptchaModel.MAX_ATTEMPS, captcha.getRemainingAttempts());
  }

  @Test
  public void testIsChallengeSuccess() throws InvalidJWTCaptchaException {


    // creation de l'objet response à vérifier
    HttpServletResponseTestWrapper responseWrapper = new HttpServletResponseTestWrapper(response);
    // génération d'un captcha
    service.generateNewCaptcha(responseWrapper, request, "id1");
    transferCookiesFromResponseToNextRequest(responseWrapper);

    // retour de ce captcha
    assertTrue(service.isChallengeSuccess(request, new CaptchaAnswer("7"), "id1"));
    assertTrue(service.isChallengeSuccess(request, new CaptchaAnswer("7 "), "id1"));
    assertTrue(service.isChallengeSuccess(request, new CaptchaAnswer(" 7 "), "id1"));
    assertFalse(service.isChallengeSuccess(request, new CaptchaAnswer("sept"), "id1"));
    assertFalse(service.isChallengeSuccess(request, new CaptchaAnswer("-7"), "id1"));
    assertFalse(service.isChallengeSuccess(request, new CaptchaAnswer("8"), "id1"));
    assertFalse(service.isChallengeSuccess(request, new CaptchaAnswer("77"), "id1"));
    assertFalse(service.isChallengeSuccess(request, new CaptchaAnswer("coucou"), "id1"));
    assertFalse(service.isChallengeSuccess(request, new CaptchaAnswer("5+2"), "id1"));
    assertFalse(service.isChallengeSuccess(request, new CaptchaAnswer(null), "id1"));
    assertFalse(service.isChallengeSuccess(request, new CaptchaAnswer(""), "id1"));
    assertFalse(service.isChallengeSuccess(request, new CaptchaAnswer(" "), "id1"));
    assertFalse(service.isChallengeSuccess(request, new CaptchaAnswer("!*>@]eâ7²e"), "id1"));
  }

  @Test
  public void testMaxAttempts() throws InvalidJWTCaptchaException{

    // 1ere requete sans cookies
    HttpServletResponseTestWrapper responseWrapper = new HttpServletResponseTestWrapper(response);
    service.generateNewCaptcha(responseWrapper, request, "id1");
    transferCookiesFromResponseToNextRequest(responseWrapper);

    for(int i = CaptchaModel.MAX_ATTEMPS - 1; i>-10; i--) {
      responseWrapper = new HttpServletResponseTestWrapper(response);
      Optional<CaptchaModel> captcha = service.generateNewAttemptOrFail(request, responseWrapper, "id1");
      assertEquals(responseWrapper.getCookies().size(),1);
      transferCookiesFromResponseToNextRequest(responseWrapper);
      if(i>0) {
        // si il reste des essais, un nouveau captcha doit etre généré avec le bon nombre d'essai restant
        assertTrue(captcha.isPresent());
        assertEquals(i, captcha.get().getRemainingAttempts());
      }else {
        // si le nombre maximum d'essai est dépassé, l'appel ne renvoit plus de captcha
        assertFalse(captcha.isPresent());
      }
    }

    // aprés ces nombreux essai, le token d'échec doit etre positionné
    assertEquals(CaptchaAttemptsStatus.FAILED, service.getStatus(response, request, "id1"));


  }

  @Test
  public void testStatus() throws InvalidJWTCaptchaException{

    // sans cookie, statut no attempt
    assertEquals(CaptchaAttemptsStatus.NO_ATTEMPT, service.getStatus(response, request, "id1"));

    // on génère le premier captcha et on le place dans le requete suivante
    HttpServletResponseTestWrapper responseWrapper = new HttpServletResponseTestWrapper(response);
    service.generateNewCaptcha(responseWrapper, request, "id1");
    transferCookiesFromResponseToNextRequest(responseWrapper);

    // dans ce cas une tentative est en cours
    assertEquals(CaptchaAttemptsStatus.ATTEMPT_IN_PROGRESS, service.getStatus(response, request, "id1"));

    // on simule un echec et on recommence
    responseWrapper = new HttpServletResponseTestWrapper(response);
    service.generateNewAttemptOrFail(request, responseWrapper, "id1");
    transferCookiesFromResponseToNextRequest(responseWrapper);

    // toujours tentative en cours
    assertEquals(CaptchaAttemptsStatus.ATTEMPT_IN_PROGRESS, service.getStatus(response, request, "id1"));

    // on simule un succés
    responseWrapper = new HttpServletResponseTestWrapper(response);
    service.generateSuccessToken(responseWrapper, request, "id1");
    transferCookiesFromResponseToNextRequest(responseWrapper);

    // l'utilisateur est maintenant autorisé
    assertEquals(CaptchaAttemptsStatus.ALLOWED, service.getStatus(response, request, "id1"));
  }

  @Test
  public void testTokenGeneration(){
    String fileId1 = "jorf20200311";
    HttpServletResponseTestWrapper responseWrapper = new HttpServletResponseTestWrapper(response);
    // on positionne un id de telechargement dans le cookie et on genere le token associé
    String token1 = service.setFileTokenForId(fileId1, request, responseWrapper);
    transferCookiesFromResponseToNextRequest(responseWrapper);

    // on fait la meme chose une deuxième fois
    String fileId2 = "jorf20200218";
    responseWrapper = new HttpServletResponseTestWrapper(response);
    String token2 = service.setFileTokenForId(fileId2, request, responseWrapper);
    transferCookiesFromResponseToNextRequest(responseWrapper);

    // on teste que les 2 tokens sont bien positionnés
    assertTrue(service.getIdForToken(token1, request).isPresent());
    assertTrue(service.getIdForToken(token2, request).isPresent());
    assertEquals(fileId1, service.getIdForToken(token1, request).get());
    assertEquals(fileId2, service.getIdForToken(token2, request).get());
  }

  @Test
  public void testTokenDoubleGeneration(){
    String fileId1 = "jorf20200311";
    HttpServletResponseTestWrapper responseWrapper = new HttpServletResponseTestWrapper(response);
    // on positionne un id de telechargement dans le cookie et on genere le token associé
    String token1 = service.setFileTokenForId(fileId1, request, responseWrapper);
    transferCookiesFromResponseToNextRequest(responseWrapper);

    // on fait la meme chose une deuxième fois avec le meme fichier
    responseWrapper = new HttpServletResponseTestWrapper(response);
    String token2 = service.setFileTokenForId(fileId1, request, responseWrapper);
    transferCookiesFromResponseToNextRequest(responseWrapper);

    // on teste que les 2 tokens sont bien positionnés
    assertTrue(service.getIdForToken(token1, request).isPresent());
    assertTrue(service.getIdForToken(token2, request).isPresent());
    assertEquals(fileId1, service.getIdForToken(token1, request).get());
    assertEquals(fileId1, service.getIdForToken(token2, request).get());
  }

  @Test
  public void testNoFileToken(){
    String fileId1 = "jorf20200311";
    HttpServletResponseTestWrapper responseWrapper = new HttpServletResponseTestWrapper(response);
    // on positionne un id de telechargement dans le cookie et on genere le token associé
    String token1 = service.setFileTokenForId(fileId1, request, responseWrapper);
    transferCookiesFromResponseToNextRequest(responseWrapper);

    // on teste que les autres token n'existent pas
    assertFalse(service.getIdForToken("fakeToken", request).isPresent());
    assertFalse(service.getIdForToken(token1+"!", request).isPresent());
    assertFalse(service.getIdForToken("*", request).isPresent());
    assertFalse(service.getIdForToken(".*", request).isPresent());
    assertFalse(service.getIdForToken("?", request).isPresent());
    assertFalse(service.getIdForToken(fileId1, request).isPresent());
  }

  private void transferCookiesFromResponseToNextRequest(HttpServletResponseTestWrapper responseWrapper) {
    Cookie[] cookies = responseWrapper.getCookies().toArray(new Cookie[0]);
    Mockito.when(request.getCookies()).thenReturn(cookies);
  }

}
