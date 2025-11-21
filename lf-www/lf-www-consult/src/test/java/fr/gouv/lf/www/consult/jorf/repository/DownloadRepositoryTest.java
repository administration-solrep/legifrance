package fr.gouv.lf.www.consult.jorf.repository;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import fr.gouv.lf.engine.api.file.proxy.FileProxy;

public class DownloadRepositoryTest {

  private FileProxy fileProxy = Mockito.mock(FileProxy.class);
  private DownloadRepositoryImpl repo = new DownloadRepositoryImpl();

  @Before
  public void init() {

      repo.controllerProxy = fileProxy;
      Mockito.when(fileProxy.checkFileValidity("123456")).thenReturn("00");
  }

  @Test
  public void testCheckFileValidityNullValue() {
      assertNull(repo.checkFileValidity(" "));
      assertNull(repo.checkFileValidity(""));
      assertNull(repo.checkFileValidity(null));
  }

  @Test
  public void testCheckFileValidity() {
      String response = repo.checkFileValidity("123456");
      assertNotNull(response);
      assertEquals("00", response);
  }

  @Test
  public void testCachedFileValidity() {

      String cachedResponse = repo.checkFileValidity("123456");
      assertNotNull(cachedResponse);
      assertEquals("00", cachedResponse);

      // On vérifie qu'on ne passe pas par le proxy après un appel sans erreur
      Mockito.when(fileProxy.checkFileValidity("123456")).thenReturn("01");
      String ignoredResponse = repo.checkFileValidity("123456");
      assertNotNull(ignoredResponse);
      assertEquals("00", ignoredResponse);

      // On vérifie qu'on est bien passé par le proxy qd on a une erreur
      Mockito.when(fileProxy.checkFileValidity("666")).thenReturn("016384");
      String errorResponse = repo.checkFileValidity("666");
      assertNotNull(errorResponse);
      assertEquals("016384", errorResponse);

      Mockito.when(fileProxy.checkFileValidity("666")).thenReturn("00");
      String validResponse = repo.checkFileValidity("666");
      assertNotNull(validResponse);
      assertEquals("00", validResponse);
  }

}
