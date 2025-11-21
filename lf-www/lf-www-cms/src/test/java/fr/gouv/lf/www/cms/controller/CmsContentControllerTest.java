package fr.gouv.lf.www.cms.controller;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintWriter;
import java.io.UnsupportedEncodingException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;

import jakarta.servlet.http.HttpServletResponse;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.invocation.InvocationOnMock;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.servlet.HandlerMapping;
import org.thymeleaf.ITemplateEngine;
import org.thymeleaf.context.IContext;

import fr.gouv.lf.www.cms.domain.CmsContent;
import fr.gouv.lf.www.cms.domain.CmsContentType;
import fr.gouv.lf.www.cms.domain.CmsLayoutResources;
import fr.gouv.lf.www.cms.service.CmsContentService;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ CmsContentController.class, LoggerFactory.class })
public class CmsContentControllerTest {

  private static final String RESOURCE_HTML_WITHOUT_EXTENSION_EXISTS = "/contenu/resource/exists";
  private static final String RESOURCE_HTML_EXISTS = "/contenu/resource/exists.html";
  private static final String RESOURCE_PDF_EXISTS = "/contenu/resource/exists.pdf";
  private static final String RESOURCE_NOT_EXISTS = "/contenu/resource/not_exists.html";
  private static final String RESOURCE_UNREADABLE = "/contenu/resource/unreadable.pdf";
  private static final String RESOURCE_PATH_INCORRECT = "/incorrect/resource/resource.pdf";

  @InjectMocks
  private CmsContentController controller;

  @Mock
  private CmsContentService service;

  @Mock
  private ITemplateEngine engine;

  private static Logger logger = mock(Logger.class);

  private MockHttpServletRequest request;

  private MockHttpServletResponse response;

  public CmsContentControllerTest() {
      // init logger must be in a constructor because logger is static in the service
      PowerMockito.mockStatic(LoggerFactory.class);
      // Fix https://stackoverflow.com/questions/62742777/org-mockito-exceptions-misusing-notamockexception-argument-should-be-a-mock-bu
      //      PowerMockito.when(LoggerFactory.getLogger(any(Class.class))).thenReturn(logger);
      when(LoggerFactory.getLogger(any(Class.class))).thenAnswer((Answer<Logger>) invocation -> logger);
  }

  @Before
  public void init() throws IOException {
      // init Files.class static mock
      PowerMockito.mockStatic(Files.class);
      PowerMockito.when(Files.copy(any(Path.class), any(OutputStream.class)))
            .then(new Answer<Long>() {
              public Long answer(InvocationOnMock invocation) throws IOException {
                  Path path = invocation.getArgument(0);
                  OutputStream stream = invocation.getArgument(1);
                  stream.write(path.toString().getBytes());
                  return (long) path.toString().getBytes().length;
              }
            });
      PowerMockito.when(Files.copy(eq(Paths.get(RESOURCE_UNREADABLE)), any()))
            .thenThrow(new IOException());
      // configure differents returns for CmsContentService
      CmsContent cmsContentHtml = createCmsContent(RESOURCE_HTML_EXISTS, MediaType.TEXT_HTML_VALUE,
            CmsContentType.DOWNLOAD);
      CmsContent cmsContentHtmlWithoutExtension = createCmsContent(
            RESOURCE_HTML_WITHOUT_EXTENSION_EXISTS + ".html", MediaType.TEXT_HTML_VALUE,
            CmsContentType.PAGE);
      CmsContent cmsContentPdf = createCmsContent(RESOURCE_PDF_EXISTS,
            MediaType.APPLICATION_PDF_VALUE, CmsContentType.DOWNLOAD);
      CmsContent unreadableContentPdf = createCmsContent(RESOURCE_UNREADABLE,
            MediaType.APPLICATION_PDF_VALUE, CmsContentType.DOWNLOAD);
      when(service.getCmsContent(RESOURCE_HTML_WITHOUT_EXTENSION_EXISTS))
            .thenReturn(Optional.of(cmsContentHtmlWithoutExtension));
      when(service.getCmsContent(RESOURCE_HTML_EXISTS)).thenReturn(Optional.of(cmsContentHtml));
      when(service.getCmsContent(RESOURCE_PDF_EXISTS)).thenReturn(Optional.of(cmsContentPdf));
      when(service.getCmsContent(RESOURCE_NOT_EXISTS)).thenReturn(Optional.empty());
      when(service.getCmsContent(RESOURCE_UNREADABLE))
            .thenReturn(Optional.of(unreadableContentPdf));
      // initialize response and request with mock instance
      response = new MockHttpServletResponse();
      request = new MockHttpServletRequest();
  }

  @Test
  public void should_return_default_menu_when_cms_menu_doesnt_exist() {
      testReturnDefaultLayoutElement(CmsLayoutResources.MENU_STANDARD,
            "fragments/menu-default-content", () -> controller.getMenu(request, response));
  }

  @Test
  public void should_return_default_header_when_cms_header_doesnt_exist() {
      testReturnDefaultLayoutElement(CmsLayoutResources.ENTETE_STANDARD, "fragments/header",
            () -> controller.getHeader(request, response));
  }

  @Test
  public void should_return_default_footer_when_cms_footer_doesnt_exist() {
      testReturnDefaultLayoutElement(CmsLayoutResources.FOOTER_STANDARD, "fragments/footer",
            () -> controller.getFooter(request, response));
  }

  @Test
  public void should_return_default_menu_when_cms_menu_mobile_doesnt_exist() {
      testReturnDefaultLayoutElement(CmsLayoutResources.MENU_MOBILE,
            "fragments/menu-default-content", () -> controller.getMenuMobile(request, response));
  }

  @Test
  public void should_return_default_header_when_cms_header_mobile_doesnt_exist() {
      testReturnDefaultLayoutElement(CmsLayoutResources.ENTETE_MOBILE, "fragments/header",
            () -> controller.getHeaderMobile(request, response));
  }


  @Test
  public void should_return_cms_menu_when_exists() {
      testReturnDownloadedResource(CmsLayoutResources.MENU_STANDARD,
            () -> controller.getMenu(request, response));
  }

  @Test
  public void should_return_cms_header_when_exists() {
      testReturnDownloadedResource(CmsLayoutResources.ENTETE_STANDARD,
            () -> controller.getHeader(request, response));
  }

  @Test
  public void should_return_cms_footer_when_exists() {
      testReturnDownloadedResource(CmsLayoutResources.FOOTER_STANDARD,
            () -> controller.getFooter(request, response));
  }

  @Test
  public void should_return_cms_menu_mobile_when_exists() {
      testReturnDownloadedResource(CmsLayoutResources.MENU_MOBILE,
            () -> controller.getMenuMobile(request, response));
  }

  @Test
  public void should_return_cms_header_mobile_when_exists() {
      testReturnDownloadedResource(CmsLayoutResources.ENTETE_MOBILE,
            () -> controller.getHeaderMobile(request, response));
  }


  @Test
  public void should_redirect_to_logo_when_cms_logo_doesnt_exist() {
      testRedirectToElement(CmsLayoutResources.LOGO_STANDARD, "/resources/images/logo.svg",
            () -> controller.getLogo(request, response));
  }

  @Test
  public void should_redirect_to_logo_simplifie_when_cms_logo_simplifie_doesnt_exist() {
      testRedirectToElement(CmsLayoutResources.LOGO_SIMPLIFIE,
            "/resources/images/logo-simplifie.svg",
            () -> controller.getLogoSimplifie(request, response));
  }

  @Test
  public void should_return_cms_logo_when_exists() {
      testReturnDownloadedResource(CmsLayoutResources.LOGO_STANDARD,
            () -> controller.getLogo(request, response));
  }

  @Test
  public void should_return_cms_logo_simplifie_when_exists() {
      testReturnDownloadedResource(CmsLayoutResources.LOGO_SIMPLIFIE,
            () -> controller.getLogoSimplifie(request, response));
  }

  @Test
  public void should_return_error_500_page_when_resource_unreadable() {
      testReturnErrorPage(RESOURCE_UNREADABLE, HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
            "error/500");
  }

  @Test
  public void should_trace_error_when_impossible_to_send_error_500_page() throws IOException {
      HttpServletResponse responseMock = mock(HttpServletResponse.class);
      doThrow(new IOException("trace ioexception")).when(responseMock).sendError(eq(500), any());
      request.setAttribute(HandlerMapping.PATH_WITHIN_HANDLER_MAPPING_ATTRIBUTE,
            RESOURCE_UNREADABLE);
      controller.getOtherResource(request, responseMock);
      verify(logger).error(
            "Impossible d'envoyer une réponse au client, une erreur est survenue : {}",
            "trace ioexception");
      verify(logger).error(
            "Impossible d'envoyer une réponse au client, une erreur est survenue : {}",
            "trace ioexception");
  }

  @Test
  public void should_return_error_404_page_when_request_path_incorrect() {
      testReturnErrorPage(RESOURCE_PATH_INCORRECT, HttpServletResponse.SC_NOT_FOUND, "error/404");
  }

  @Test
  public void should_return_error_404_page_when_resource_doesnt_exist() {
      testReturnErrorPage(RESOURCE_NOT_EXISTS, HttpServletResponse.SC_NOT_FOUND, "error/404");
  }

  @Test
  public void should_return_resource_when_exists_and_has_extension_pdf() {
      testReturnDownloadedResource(RESOURCE_PDF_EXISTS, MediaType.APPLICATION_PDF_VALUE);
  }

  @Test
  public void should_return_resource_when_exists_and_has_extension_html() {
      testReturnDownloadedResource(RESOURCE_HTML_EXISTS, MediaType.TEXT_HTML_VALUE);
  }

  @Test
  public void should_return_template_when_resource_exists_without_extension() {
      request.setAttribute(HandlerMapping.PATH_WITHIN_HANDLER_MAPPING_ATTRIBUTE,
            RESOURCE_HTML_WITHOUT_EXTENSION_EXISTS);
      controller.getOtherResource(request, response);
      assertEquals(HttpServletResponse.SC_OK, response.getStatus());
      ArgumentCaptor<IContext> argument = ArgumentCaptor.forClass(IContext.class);
      verify(engine).process(eq("fragments/cms_page_content"), argument.capture(),
            any(PrintWriter.class));
      assertTrue(argument.getValue().containsVariable("noTopButton"));
      assertEquals(true, argument.getValue().getVariable("noTopButton"));
      assertTrue(argument.getValue().containsVariable("isCMS"));
      assertEquals(true, argument.getValue().getVariable("isCMS"));
      assertTrue(argument.getValue().containsVariable("pathCMS"));
      assertEquals(RESOURCE_HTML_WITHOUT_EXTENSION_EXISTS,
            argument.getValue().getVariable("pathCMS"));
  }

  private void testReturnDefaultLayoutElement(CmsLayoutResources cmsLayoutResource,
        String fragment, Runnable controllerMethod) {
      when(service.getCmsContent(cmsLayoutResource.getRelativePathToFile()))
            .thenReturn(Optional.empty());
      controllerMethod.run();
      assertEquals(HttpServletResponse.SC_OK, response.getStatus());
      verify(engine).process(eq(fragment), any(), any(PrintWriter.class));
  }

  private void testReturnDownloadedResource(CmsLayoutResources cmsLayoutResource,
        Runnable controllerMethod) {
      final CmsContent cmsContent = getCmsLayoutCmsContent(cmsLayoutResource);
      when(service.getCmsContent(cmsLayoutResource.getRelativePathToFile()))
            .thenReturn(Optional.of(cmsContent));
      controllerMethod.run();
      assertCorrectDownloadResponse(cmsContent.getMimeType(),
            cmsLayoutResource.getRelativePathToFile());
  }

  private void testReturnDownloadedResource(String resource, String mediaType) {
      request.setAttribute(HandlerMapping.PATH_WITHIN_HANDLER_MAPPING_ATTRIBUTE, resource);
      controller.getOtherResource(request, response);
      assertCorrectDownloadResponse(mediaType, resource);
  }

  private void assertCorrectDownloadResponse(String mediaType, String resource) {
      assertEquals(HttpServletResponse.SC_OK, response.getStatus());
      assertEquals(mediaType, response.getContentType());
      try {
        assertEquals(resource, response.getContentAsString());
      } catch (UnsupportedEncodingException e) {
        fail("Nous n'aurions pas dû recevoir une exception " + e.getMessage());
      }
  }

  private void testRedirectToElement(CmsLayoutResources cmsLayoutResource, String location,
        Runnable controllerMethod) {
      when(service.getCmsContent(cmsLayoutResource.getRelativePathToFile()))
            .thenReturn(Optional.empty());
      controllerMethod.run();
      assertEquals(302, response.getStatus());
      assertEquals(location, response.getHeader("Location"));
  }

  private void testReturnErrorPage(String resource, int status, String fragment) {
      request.setAttribute(HandlerMapping.PATH_WITHIN_HANDLER_MAPPING_ATTRIBUTE, resource);
      controller.getOtherResource(request, response);
      assertEquals(status, response.getStatus());
      verify(engine).process(eq(fragment), any());
  }

  private CmsContent getCmsLayoutCmsContent(CmsLayoutResources resource) {
      CmsContent cmsContent = new CmsContent();
      cmsContent.setMimeType(MediaType.TEXT_HTML_VALUE);
      if (CmsLayoutResources.LOGO_STANDARD.equals(resource)
            || CmsLayoutResources.LOGO_SIMPLIFIE.equals(resource)) {
        cmsContent.setMimeType(MediaType.IMAGE_PNG_VALUE);
      }
      cmsContent.setCmsContentType(CmsContentType.PAGE);
      cmsContent.setPath(Paths.get(resource.getRelativePathToFile()));
      return cmsContent;
  }

  private CmsContent createCmsContent(String resource, String mimeType, CmsContentType type) {
      CmsContent cmsContent = new CmsContent();
      cmsContent.setPath(Paths.get(resource));
      cmsContent.setMimeType(mimeType);
      cmsContent.setCmsContentType(type);
      return cmsContent;
  }

}
