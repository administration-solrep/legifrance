package fr.gouv.lf.www.consult.jorf.repository;

import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

import jakarta.annotation.PostConstruct;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Repository;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;

import fr.gouv.lf.commons.impl.model.article.FileMetadata;
import fr.gouv.lf.engine.api.controller.FileController;
import fr.gouv.lf.engine.api.file.proxy.FileProxy;

@Repository
@Configuration
@PropertySource(value = "classpath:/application.properties")
public class DownloadRepositoryImpl implements DownloadRepository {

  private final Logger logger = LoggerFactory.getLogger(DownloadRepositoryImpl.class);

  @Value("${server.engine.url}")
  private String baseEngineURL;

  @Value("${server.pdf.dir:}")
  private String pdfDir;

  protected FileController controllerProxy;
  private LoadingCache<String, String> cachedData = CacheBuilder.newBuilder().maximumSize(20000)
        .refreshAfterWrite(1, TimeUnit.DAYS).build(new CacheLoader<String, String>() {
            public String load(String key) {

              return getRealFileValidity(key);
            }

        });

  @PostConstruct
  protected void createProxy() {
      controllerProxy = new FileProxy(baseEngineURL);
  }

  @Override
  public ResponseEntity<StreamingResponseBody> downloadJOFile(String id) {

      // On découpe l'identifiant original du pdf pour le transmettre au REST service
      // joe_20161231_0305_0159.pdf --> id joe_20161231_0305_0159 / type pdf
      // joe_20161231_0305_0159.pdf.sig --> id joe_20161231_0305_0159 / type sig
      String splittedId = StringUtils.substringBefore(id, ".");
      String splittedType = StringUtils.substringAfterLast(id, ".");
      ResponseEntity<StreamingResponseBody> data = null;

      try {
        data = controllerProxy.getJo(splittedType, splittedId);
      } catch (Exception e) {
        logger.error("Une erreur est survenue lors de la récupération du pdf " + id
              + " avec les paramètres " + splittedId + " et " + splittedType, e);
      }
      return data;
  }

  /**
   * Téléchargement de fichier
   */
  @Override
  public ResponseEntity<StreamingResponseBody> downloadFile(String id) {

    // On découpe l'identifiant original du pdf pour le transmettre au REST service
    // joe_20161231_0305_0159.pdf --> id joe_20161231_0305_0159 / type pdf
    // joe_20161231_0305_0159.pdf.sig --> id joe_20161231_0305_0159 / type sig
    String splittedId = StringUtils.substringBefore(id, ".");
    String splittedType = StringUtils.substringAfterLast(id, ".");

    try {
      return controllerProxy.getFile(splittedType, splittedId);
    } catch (Exception e) {
      logger.error("Une erreur est survenue lors de la récupération du pdf " + id + " avec les paramètres "
          + splittedId + " et " + splittedType, e);
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }
  }

  @Override
  public String checkFileValidity(String id) {
      String cachedValidity = null;

      if(StringUtils.isBlank(id)) {
          return null;
      }

      try {

        cachedValidity = cachedData.get(id);

        // Si la valeur retournée n'est pas le code de retour 00 (valide) alors on invalide le
        // cache et on force la récupération des vrais données
        if (!"00".equals(cachedValidity)) {
            cachedData.invalidate(id);
            cachedValidity = getRealFileValidity(id);
            // Alimentation du cache avec le statut de verification de signature.
            cachedData.put(id, cachedValidity);
        }

      } catch (ExecutionException e) {

        logger.error(
              "Impossible de récupérer la vérification de signature en cache, on va chercher la vrai donnée",
              e);
        cachedValidity = getRealFileValidity(id);
        // Alimentation du cache avec le statut de verification de signature.
        cachedData.put(id, cachedValidity);
      }

      return cachedValidity;
  }

  private String getRealFileValidity(String id) {
      return controllerProxy.checkFileValidity(id);
  }

  @Override
  public FileMetadata getFileMetadata(String id) {
      return controllerProxy.getFileMetadata(id);
  }

}
