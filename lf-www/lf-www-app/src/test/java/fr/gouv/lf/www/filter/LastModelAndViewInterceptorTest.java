package fr.gouv.lf.www.filter;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;

import java.io.IOException;

import jakarta.annotation.Resource;
import org.junit.Before;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.servlet.HandlerExecutionChain;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import fr.gouv.lf.www.config.WebMVCConfiguration;
import fr.gouv.lf.www.consult.url.eli.service.EliService;
import fr.gouv.lf.www.consult.url.waspad.service.WaspadRedirectService;

/**
 * Classe de tests pour l'interceptor {@link LastModelAndViewInterceptor}.
 *
 * @author Sopra Steria.
 *
 */
@Ignore("Temporaire, le temps de corriger le chargement du context Spring")
@RunWith(SpringRunner.class)
@SpringBootTest
@Import(WebMVCConfiguration.class)
public class LastModelAndViewInterceptorTest {

  private static final String ID_ELI_JORF_ARTICLE = "eli/loi/2015/8/6/EINX1426821L/jo/article_269";
  private static final String WASDAP_JORF = "/WAspad/UnTexteDeJorf?numjo=MAEJ9830052D";

  @Autowired
  private RequestMappingHandlerMapping handlerMapping;

  @Mock
  private EliService eliService;

  @Mock
  private WaspadRedirectService waspadService;

  @InjectMocks
  @Resource
  private LastModelAndViewInterceptor interceptor;

  private MockHttpServletResponse response;

  @Before
  public void setUp() throws IOException {
    MockitoAnnotations.initMocks(this);
    Mockito.when(this.eliService.redirect(any(), any())).thenReturn(Boolean.FALSE);
    Mockito.when(this.waspadService.redirect(any(), any())).thenReturn(Boolean.FALSE);
    assertNotNull("L'interceptor n'est pas correctement chargé.", this.interceptor);
    assertNotNull("L'handlerMapping n'est pas correctement chargé.", this.handlerMapping);
    this.response = new MockHttpServletResponse();
  }

  @Test
  public void testPreHandleForEliTextJoRequest() throws Exception {
    MockHttpServletRequest request = buildRequest(RequestMethod.POST.name(), ID_ELI_JORF_ARTICLE);
    boolean preHandleResult = this.interceptor.preHandle(request, this.response, null);
    assertFalse(preHandleResult);
  }

  @Test
  public void testPreHandleForJoEliRequest() throws Exception {
    MockHttpServletRequest request = buildRequest(RequestMethod.POST.name(), "eli/jo/2018/9/13/0211");
    boolean preHandleResult = this.interceptor.preHandle(request, this.response, null);
    assertTrue(preHandleResult);
  }

  @Test
  public void testPreHandleForClassicRequest() throws Exception {
    MockHttpServletRequest request = buildRequest(RequestMethod.GET.name(), "/");
    boolean preHandleResult = this.interceptor.preHandle(request, this.response, null);
    assertTrue(preHandleResult);
  }

  @Test
  public void testPostHandleForGetRequest() throws Exception {
    MockHttpServletRequest request = buildRequest(RequestMethod.GET.name(), "/");
    HandlerExecutionChain handlerExecutionChain = handlerMapping.getHandler(request);
    this.interceptor.postHandle(request, this.response, handlerExecutionChain.getHandler(), null);
    assertNotNull(request.getSession(true).getAttribute("legiRequest"));

  }

  @Test
  public void testPostHandleForPostRequest() throws Exception {
    MockHttpServletRequest request = buildRequest(RequestMethod.POST.name(), "/");
    HandlerExecutionChain handlerExecutionChain = this.handlerMapping.getHandler(request);
    this.interceptor.postHandle(request, this.response, handlerExecutionChain.getHandler(), null);
  }

  @Test
  public void testAfterCompletion() throws Exception {
    MockHttpServletRequest request = buildRequest(RequestMethod.GET.name(), "/");
    HandlerExecutionChain handlerExecutionChain = this.handlerMapping.getHandler(request);
    this.interceptor.afterCompletion(request, this.response, handlerExecutionChain.getHandler(), null);
    assertNull(request.getSession(true).getAttribute("legiRequest"));
  }

  @Test
  public void testPreHandleForJoWasdapRequest() throws Exception {
    MockHttpServletRequest request = buildRequest(RequestMethod.POST.name(), WASDAP_JORF);
    boolean preHandleResult = this.interceptor.preHandle(request, this.response, null);
    assertFalse(preHandleResult);
  }

  /**
   * <p>
   * Methode permettant de creer une "fake" requete.
   * </p>
   *
   * @param httpVerb Verbe HTTP (GET, POST...).
   * @param uri      URI de la requete.
   * @return "Fake" requete HTTP.
   */
  private MockHttpServletRequest buildRequest(String httpVerb, String uri) {
    return new MockHttpServletRequest(httpVerb, uri);
  }

}
