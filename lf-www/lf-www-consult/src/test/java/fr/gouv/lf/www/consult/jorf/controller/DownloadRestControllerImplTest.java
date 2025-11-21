package fr.gouv.lf.www.consult.jorf.controller;

import fr.gouv.lf.www.security.captcha.CaptchaAttemptsStatus;
import fr.gouv.lf.www.security.captcha.CaptchaService;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.Before;
import org.junit.Test;
import org.mockito.*;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.templateresolver.StringTemplateResolver;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

/**
 * Classe de tests unitaires de la classe DownloadRestControllerImpl
 */

public class DownloadRestControllerImplTest {

    @InjectMocks
    DownloadRestControllerImpl downloadRestController;

    @Mock
    HttpServletResponse response;

    @Mock
    CaptchaService captchaService;

    @Captor
    ArgumentCaptor<WebContext> webContextArgumentCaptor;

    private MockHttpServletRequest request = new MockHttpServletRequest();

    @Before
    public void before(){
        downloadRestController = new DownloadRestControllerImpl();

        downloadRestController.captchaService = captchaService;

        MockitoAnnotations.initMocks(this);
        response = Mockito.mock(HttpServletResponse.class);
    }

    @Test
    public void displayLinkTest(){
        String id = "id.pdf";
        String captcha = "captcha";
        String pagePdf = "6";

        Mockito.when(captchaService.getStatus(response,request, id)).thenReturn(CaptchaAttemptsStatus.ALLOWED);
        Mockito.when(captchaService.setFileTokenForId(id, request, response)).thenReturn("token");

        // Injection du SpringTemplateEngine car le Mock provoque une NPE
        SpringTemplateEngine templateEngine = new SpringTemplateEngine();
        templateEngine.setTemplateResolver(new StringTemplateResolver());
        ReflectionTestUtils.setField(downloadRestController, "templateEngine", templateEngine);

        String result = downloadRestController.displayLink(id, captcha, pagePdf, request, response);

        assertNotNull(result);
        assertEquals("fragments/secureDownload", result);

    }
}
