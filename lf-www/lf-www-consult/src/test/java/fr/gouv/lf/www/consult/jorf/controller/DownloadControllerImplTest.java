package fr.gouv.lf.www.consult.jorf.controller;

import fr.gouv.lf.commons.core.search.dto.FileDTO;
import fr.gouv.lf.www.consult.debat.dto.DebatDTO;
import fr.gouv.lf.www.consult.debat.services.DebatConsultService;
import fr.gouv.lf.www.consult.jorf.dto.ProtectedLinkDTO;
import fr.gouv.lf.www.consult.jorf.service.DownloadService;
import fr.gouv.lf.www.security.captcha.CaptchaAttemptsStatus;
import fr.gouv.lf.www.security.captcha.CaptchaService;
import fr.gouv.lf.www.utils.CryptUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.apache.commons.lang3.StringUtils;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.ui.ModelMap;
import org.springframework.web.servlet.ModelAndView;

import java.text.ParseException;
import java.util.Optional;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;

public class DownloadControllerImplTest {

  @InjectMocks
  DownloadControllerImpl controller;

  @Mock
  HttpSession session;

  @Mock
  HttpServletRequest request;

  @Mock
  HttpServletResponse response;

  @Mock
  DownloadService dlService;

  @Mock
  CaptchaService captchaService;

  @Mock
  DebatConsultService debatConsultService;

  ModelAndView mav = new ModelAndView("displayJorfPDF");

  private final String TOKEN_NULL = "aaaaaa";
  private final String TOKEN_NOT_NULL = "bbbbbb";
  private final FileDTO CRYPTED_FILENAME = new FileDTO();
  private final String REAL_ID_NOT_NULL = "id_not_null";
  private ProtectedLinkDTO protectedLinkValid;

  @Before
  public void before() {
    CRYPTED_FILENAME.setId(CryptUtils.encryptSimple("joe_20161231_0304_p000.pdf.sig"));

    controller = new DownloadControllerImpl();

    controller.captchaService = captchaService;

    MockitoAnnotations.initMocks(this);

    session = Mockito.mock(HttpSession.class);
    Mockito.when(session.getAttribute(TOKEN_NULL)).thenReturn(null);
    Mockito.when(session.getAttribute(TOKEN_NOT_NULL)).thenReturn(REAL_ID_NOT_NULL);
    Mockito.when(session.getAttribute("secureObject" + REAL_ID_NOT_NULL)).thenReturn(protectedLinkValid);

    request = Mockito.mock(HttpServletRequest.class);
    Mockito.when(request.getSession(true)).thenReturn(session);

    response = Mockito.mock(HttpServletResponse.class);

  }

  @Test
  public void testDisplayDocument() throws ParseException {
    Mockito.when(request.getParameter("token")).thenReturn(TOKEN_NOT_NULL);
    Mockito.when(session.getAttribute(TOKEN_NOT_NULL)).thenReturn(REAL_ID_NOT_NULL);
    Mockito.when(session.getAttribute(REAL_ID_NOT_NULL)).thenReturn(CRYPTED_FILENAME);
    Mockito.when(captchaService.getStatus(response, request, REAL_ID_NOT_NULL)).thenReturn(CaptchaAttemptsStatus.ALLOWED);
    Mockito.when(captchaService.getIdForToken(TOKEN_NOT_NULL, request)).thenReturn(Optional.of(REAL_ID_NOT_NULL));
    ModelAndView model = controller.displayDocument(request, response);
    assertEquals("", model.getModel().get("errorStr"));

    Mockito.when(request.getParameter("token")).thenReturn(null);
    model = controller.displayDocument(request, response);
    assertNotEquals("", model.getModel().get("errorStr"));

    Mockito.when(request.getParameter("token")).thenReturn(TOKEN_NULL);
    model = controller.displayDocument(request, response);
    assertNotEquals("", model.getModel().get("errorStr"));

  }

  @Test
  public void testDisplayDebatPdf() {
    // Init des parametres du mock.
    String pathToFile = "/ANQUE_SENQUE/SENQUE/seq_20180028_0001_p000.pdf";
    String id = "seq_20180028_0001_p000.pdf";
    String size = "995,4 Ko";
    DebatDTO dto = new DebatDTO();
    dto.setId(id);
    dto.setDisplaySize(size);
    dto.setAttachmentUrl(pathToFile);
    Mockito.when(request.getParameter("id")).thenReturn(id);
    Mockito.when(request.getParameter("size")).thenReturn(size);
    Mockito.when(request.getParameter("pathToFile")).thenReturn(pathToFile);
    Mockito.when(this.debatConsultService.displayDebat(any())).thenReturn(dto);

    // Generation du mav.
    ModelAndView mav = this.controller.displayDebatPdf(this.request, this.response);

    // Verifications.
    assertNotNull("Le modelAndView généré est nul.", mav);
    ModelMap modelMap = mav.getModelMap();
    assertNotNull("Le modelMap généré est nul.", modelMap);
  }

  @Test
  public void testDisplayQuestionEcritePdf() {
    // Init des parametres du mock.
    Mockito.when(request.getParameter("title")).thenReturn("Année 2018 - N° 28 - Jeudi 12 Juillet 2018");
    Mockito.when(request.getParameter("id")).thenReturn("seq_20180028_0001_p000.pdf");
    Mockito.when(request.getParameter("size")).thenReturn("995,4 Ko");
    Mockito.when(request.getParameter("pathToFile")).thenReturn("/ANQUE_SENQUE/SENQUE/seq_20180028_0001_p000.pdf");

    // Generation du mav.
    ModelAndView mav = this.controller.displayQuestionEcritePdf(this.request, this.response);

    // Verifications.
    assertNotNull("Le modelAndView généré est nul.", mav);
    ModelMap modelMap = mav.getModelMap();
    assertNotNull("Le modelMap généré est nul.", modelMap);
    assertNotNull("Le modelMap généré ne contient pas de fileDTO.", modelMap.get("file"));
    assertEquals(StringUtils.EMPTY, modelMap.get("sigError"));
    assertEquals(StringUtils.EMPTY, modelMap.get("errorStr"));
  }

  @Test
  public void gestionPagePdfTest() throws ParseException {
    // Cas passant
    Mockito.when(request.getParameter("token")).thenReturn(TOKEN_NOT_NULL);
    Mockito.when(request.getParameter("pagePdf")).thenReturn("5");
    Mockito.when(session.getAttribute(TOKEN_NOT_NULL)).thenReturn(REAL_ID_NOT_NULL);
    Mockito.when(session.getAttribute(REAL_ID_NOT_NULL)).thenReturn(CRYPTED_FILENAME);
    Mockito.when(captchaService.getStatus(response,request, REAL_ID_NOT_NULL)).thenReturn(CaptchaAttemptsStatus.ALLOWED);
    Mockito.when(captchaService.getIdForToken(TOKEN_NOT_NULL, request)).thenReturn(Optional.of(REAL_ID_NOT_NULL));
    Mockito.when(request.getParameter("token")).thenReturn(TOKEN_NOT_NULL);

    ModelAndView model = controller.displayDocument(request, response);

    assertNotNull(model);
    ModelMap modelMap = model.getModelMap();
    assertNotNull(modelMap);
    assertNotNull(modelMap.get("pagePdf"));
    assertEquals("5", modelMap.get("pagePdf"));

    // Cas non passant : pagePdf null
    Mockito.when(request.getParameter("pagePdf")).thenReturn(null);

    model = controller.displayDocument(request, response);
    assertNotNull(model);
    modelMap = model.getModelMap();
    assertNotNull(modelMap);
    assertNotNull(modelMap.get("pagePdf"));
    assertEquals("1", modelMap.get("pagePdf"));

  }

}
