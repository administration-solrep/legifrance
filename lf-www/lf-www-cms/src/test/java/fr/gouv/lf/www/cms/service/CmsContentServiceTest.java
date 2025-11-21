package fr.gouv.lf.www.cms.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.endsWith;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import fr.gouv.lf.www.cms.domain.CmsContent;
import fr.gouv.lf.www.cms.domain.CmsContentType;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ CmsContentService.class, LoggerFactory.class })
public class CmsContentServiceTest {

  private static final String CMS_CONTENT_DIR = "/contenu";
  private static final List<String> CORRECT_RESOURCES = new ArrayList<>();
  private static final List<String> INCORRECT_RESOURCES = new ArrayList<>();
  private static final String NOT_EXISTS_PDF = "test/ressource/not_exists.pdf";
  private static final String EMPTY_PDF = "test/ressource/empty.pdf";
  private static final String NOT_EMPTY_PDF = "test/ressource/not_empty.pdf";
  private static final String RESOURCE_WITHOUT_EXTENSION = "test/ressource/no_extension";
  private static final String NOT_A_CHILD_OF_CMS_CONTENT_DIR = "../../../../test.pdf";
  private static final String GENERATE_IOEXCEPTION = "ioexception.doc";
  private static final String IOEXCEPTION_MESSAGE = "fichier illisible";

  private static Logger logger = Mockito.mock(Logger.class);

  private CmsContentService service;

  static {
      CORRECT_RESOURCES.add("menu.html");
      CORRECT_RESOURCES.add("/folder/file.pdf");
      CORRECT_RESOURCES.add("folder/file.pdf");
      CORRECT_RESOURCES.add("/etc/folder/file.pdf");

      INCORRECT_RESOURCES.add("../file.pdf");
      INCORRECT_RESOURCES.add("/../file.pdf");
      INCORRECT_RESOURCES.add("/folder/../../../file.pdf");
      INCORRECT_RESOURCES.add("folder/../../../file.pdf");
  }

  public CmsContentServiceTest() throws IOException {
      PowerMockito.mockStatic(LoggerFactory.class);
      // Fix https://stackoverflow.com/questions/62742777/org-mockito-exceptions-misusing-notamockexception-argument-should-be-a-mock-bu
      //      PowerMockito.when(LoggerFactory.getLogger(any(Class.class))).thenReturn(logger);
      when(LoggerFactory.getLogger(any(Class.class))).thenAnswer((Answer<Logger>) invocation -> logger);

      PowerMockito.mockStatic(Files.class);

      when(Files.isRegularFile(getPathForResource(NOT_EXISTS_PDF), LinkOption.NOFOLLOW_LINKS))
              .thenAnswer((Answer<Boolean>) invocation -> false);
      PowerMockito.when(Files.exists(getPathForResource(EMPTY_PDF))).thenAnswer((Answer<Boolean>) invocation -> true);
      when(Files.isRegularFile(getPathForResource(EMPTY_PDF), LinkOption.NOFOLLOW_LINKS))
              .thenAnswer((Answer<Boolean>) invocation -> true);
      when(Files.size(getPathForResource(EMPTY_PDF))).thenAnswer((Answer<Long>) invocation -> 0L);
      when(Files.isRegularFile(getPathForResource(NOT_EMPTY_PDF), LinkOption.NOFOLLOW_LINKS))
              .thenAnswer((Answer<Boolean>) invocation -> true);
      when(Files.exists(getPathForResource(NOT_EMPTY_PDF))).thenAnswer((Answer<Boolean>) invocation -> true);
      when(Files.size(getPathForResource(NOT_EMPTY_PDF))).thenAnswer((Answer<Long>) invocation -> 1L);
      when(Files.isRegularFile(getPathForResource(RESOURCE_WITHOUT_EXTENSION + ".html"), LinkOption.NOFOLLOW_LINKS))
              .thenAnswer((Answer<Boolean>) invocation -> true);
      when(Files.exists(getPathForResource(RESOURCE_WITHOUT_EXTENSION + ".html")))
              .thenAnswer((Answer<Boolean>) invocation -> true);
      when(Files.size(getPathForResource(RESOURCE_WITHOUT_EXTENSION + ".html")))
              .thenAnswer((Answer<Long>) invocation -> 1L);

      when(Files.exists(getPathForResource(GENERATE_IOEXCEPTION))).thenAnswer((Answer<Boolean>) invocation -> true);
      when(Files.size(getPathForResource(GENERATE_IOEXCEPTION))).thenThrow(new IOException(IOEXCEPTION_MESSAGE));

      service = new CmsContentService(CMS_CONTENT_DIR);
  }

  @Test
  public void should_getPathForCmsContent_return_correct_path_when_resource_is_in_cmsdir() {
      CORRECT_RESOURCES.forEach(resource -> {
        Path generatedPath = service.getPathForCmsContent(resource);
        assertTrue(generatedPath.startsWith(CMS_CONTENT_DIR));
        assertTrue(generatedPath.endsWith(resource.replaceFirst("^/", "")));
      });
  }

  @Test
  public void should_getPathForCmsContent_throws_exception_when_resource_not_in_cmsdir() {
      INCORRECT_RESOURCES.forEach(resource -> {
        try {
            service.getPathForCmsContent(resource);
            fail(String.format("La ressource %s aurait dû lever une exception", resource));
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains(resource));
        }
      });
  }

  @Test
  public void should_getCmsRootPath_return_absolute_path_when_cmsContentDir_is_relative() {
      CmsContentService cmsService = new CmsContentService("test/path/relatif");
      Path absolutePath = cmsService.getCmsRootPath();
      assertEquals("Le chemin vers le contenu CMS n'est pas absolu", "/test/path/relatif",
            absolutePath.toString());
  }

  @Test
  public void should_getCmsRootPath_return_cmsDir_path_when_cmsContentDir_is_absolute() {
      CmsContentService cmsService = new CmsContentService("/test/path/relatif");
      Path absolutePath = cmsService.getCmsRootPath();
      assertEquals("Le chemin vers le contenu CMS n'est pas absolu", "/test/path/relatif",
            absolutePath.toString());
  }

  @Test
  public void should_relativizePathFromCmsContent_return_relative_path_is_child_of_cmsContentDir() {
      String relatifPath = "test/path";
      final Path path = service
            .relativizePathFromCmsContent(Paths.get(CMS_CONTENT_DIR, relatifPath));
      assertEquals("Le chemin relatif aurait dû être trouvé", relatifPath, path.toString());
  }

  @Test
  public void should_relativizePathFromCmsContent_relative_path_is_child_of_cmsContentDir() {
      String relatifPath = "/incorrect/test/path";
      try {
        service.relativizePathFromCmsContent(Paths.get(relatifPath));
        fail("La création d'un chemin relatif aurait dû être refusée");
      } catch (IllegalArgumentException e) {
        assertTrue(e.getMessage().contains(relatifPath));
      }
  }

  @Test
  public void should_getCmsContent_empty_and_log_error_when_file_not_exists() {
      final Optional<CmsContent> cmsContent = service.getCmsContent(NOT_EXISTS_PDF);
      assertFalse(cmsContent.isPresent());
      verify(logger).warn("Le fichier {} n'est pas un fichier normal",
            getPathForResource(NOT_EXISTS_PDF));
  }

  @Test
  public void should_getCmsContent_empty_and_log_info_when_file_is_empty() {
      final Optional<CmsContent> cmsContent = service.getCmsContent(EMPTY_PDF);
      assertFalse(cmsContent.isPresent());
      verify(logger).info("Le fichier {} est vide ou n'existe pas", getPathForResource(EMPTY_PDF));
  }

  @Test
  public void should_getCmsContent_returned_when_file_is_not_empty() {
      final Optional<CmsContent> cmsContent = service.getCmsContent(NOT_EMPTY_PDF);
      assertTrue(cmsContent.isPresent());
      assertTrue(cmsContent.get().getPath().endsWith(NOT_EMPTY_PDF));
      assertEquals(CmsContentType.DOWNLOAD, cmsContent.get().getCmsContentType());
  }

  @Test
  public void should_getCmsContent_return_html_resource_when_file_has_no_extension() {
      final Optional<CmsContent> cmsContent = service.getCmsContent(RESOURCE_WITHOUT_EXTENSION);
      assertTrue(cmsContent.isPresent());
      assertTrue(cmsContent.get().getPath().endsWith(RESOURCE_WITHOUT_EXTENSION + ".html"));
      assertEquals(CmsContentType.PAGE, cmsContent.get().getCmsContentType());
  }

  @Test
  public void should_getCmsContent_return_empty_and_log_warn_when_resource_is_not_a_child_of_cms_root_content() {
      final Optional<CmsContent> cmsContent = service.getCmsContent(NOT_A_CHILD_OF_CMS_CONTENT_DIR);
      assertFalse(cmsContent.isPresent());
      verify(logger).warn(eq("Resource incorrecte : {}"),
            endsWith("car elle n'est pas un enfant de " + CMS_CONTENT_DIR));
  }

  @Test
  public void should_getCmsContent_return_empty_and_log_error_when_resource_is_unreadable() {
      final Optional<CmsContent> cmsContent = service.getCmsContent(GENERATE_IOEXCEPTION);
      assertFalse(cmsContent.isPresent());
      verify(logger).error("Impossible d'accéder au contenu {} du dossier {} : {}",
            GENERATE_IOEXCEPTION, CMS_CONTENT_DIR, IOEXCEPTION_MESSAGE);
  }

  private Path getPathForResource(String resource) {
      return Paths.get(CMS_CONTENT_DIR, resource);
  }

}
