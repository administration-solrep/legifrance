package fr.gouv.lf.www.cms.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

import jakarta.annotation.PostConstruct;
import org.apache.commons.io.FilenameUtils;
import org.apache.commons.lang3.StringUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.google.common.base.Charsets;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;

import fr.gouv.lf.www.cms.domain.CmsContent;
import fr.gouv.lf.www.cms.domain.CmsContentType;

@Service
public class CmsContentService {

  private static final Logger logger = LoggerFactory.getLogger(CmsContentService.class);

  private LoadingCache<Path, Optional<String>> cmsContentHeadingCache;

  private final String cmsContentDir;

  public CmsContentService(@Value("${cms.content.dir}") String cmsContentDir) {
      this.cmsContentDir = cmsContentDir;
  }

  @PostConstruct
  public void init() {
    logger.debug("initialisation du cache des titres CMS");
    CacheLoader<Path, Optional<String>> loader = new CacheLoader<>() {
        @Override
        public Optional<String> load(Path key) {
          logger.debug("Cache reload pour l'entrée {}",key);
          return getHeadingForCMSContentNoCaching(key);
        }
    };
    cmsContentHeadingCache = CacheBuilder.newBuilder()
        .expireAfterWrite(1, TimeUnit.HOURS)
        .build(loader);
  }

  /**
   * <h1>Retourne les informations sur une ressource provenant du CMS si elle existe.</h1>
   * <p>
   * La ressource doit obligatoirement être un enfant du dossier racine {@code cmsCOntentDir}. Si
   * la ressource demandée ne contient pas d'extension, il est ajouté l'extension html. Dans ce
   * cas, la ressource sera marquée comme étant une page sinon elle sera marquée comme étant un
   * fichier à télécharger.
   * </p>
   * <p>
   * Si la ressource est un fichier existant mais vide (0 octet) alors elle est considérée
   * inexistante
   * </p>
   *
   * @param resource
   *           chemin relatif de la ressource demandée
   * @return un {@link Optional} avec les informations de la ressource si elle existe ou un
   *         {@link Optional} vide sinon.
   */
  public Optional<CmsContent> getCmsContent(String resource) {
      try {
          CmsContent cmsContent = new CmsContent();
          String extension = FilenameUtils.getExtension(resource);
          if (StringUtils.isEmpty(extension)) {
              resource += ".html";
              cmsContent.setCmsContentType(CmsContentType.PAGE);
          } else {
              cmsContent.setCmsContentType(CmsContentType.DOWNLOAD);
          }
          Path resourcePath = getPathForCmsContent(resource);
          if (!Files.exists(resourcePath) || Files.size(resourcePath) <= 0
                  || !Files.isRegularFile(resourcePath, LinkOption.NOFOLLOW_LINKS)) {
              if (!Files.isRegularFile(resourcePath, LinkOption.NOFOLLOW_LINKS)) {
                  logger.warn("Le fichier {} n'est pas un fichier normal", resourcePath);
              } else {
                  logger.info("Le fichier {} est vide ou n'existe pas", resourcePath);
              }
          } else {
              cmsContent.setMimeType(Files.probeContentType(resourcePath));
              cmsContent.setPath(resourcePath);
              return Optional.of(cmsContent);
          }

      } catch (IllegalArgumentException e) {
          logger.warn("Resource incorrecte : {}", e.getMessage());
      } catch (IOException e) {
          logger.error("Impossible d'accéder au contenu {} du dossier {} : {}", resource, cmsContentDir,
                  e.getMessage());
      }
      return Optional.empty();
  }

  /**
   * Construit le chemin absolu d'une ressource du CMS sur le système de fichiers et s'assure que
   * la ressource est bien un enfant du dossier racine des ressources du CMS {@code cmsContentDir}.
   *
   * @param resource
   *           chemin relatif de la ressource demandée
   * @return le chemin absolu vers la ressource sur le système de fichier
   * @throws IllegalArgumentException
   *            si le path absolu ne pointe pas sur un enfant du dossier racine du CMS
   *            {@code cmsContentDir}
   */
  public Path getPathForCmsContent(String resource) {
      Path path = Paths.get(cmsContentDir, resource).normalize();
      if (!path.startsWith(cmsContentDir)) {
        throw new IllegalArgumentException(String.format(
              "La ressource %s n'est pas un chemin autorisé car elle n'est pas un enfant de %s",
              resource, cmsContentDir));
      }
      return path;
  }

  /**
   * Récupère le chemin relatif d'une ressource CMS par rapport au dossier racune des ressources du
   * CMS {@code cmsContentDir}.
   *
   * @param resource
   *           chemin absolu de la ressource demandée
   * @return le chemin relatif depuis {@code cmsContentDir}
   * @throws IllegalArgumentException
   *            si le path fournit n'est pas un enfant du dossier CMS
   */
  public Path relativizePathFromCmsContent(Path resource) {
      final Path cmsRootPath = getCmsRootPath();
      if (!resource.startsWith(cmsRootPath)) {
        throw new IllegalArgumentException(String.format(
              "La ressource %s n'est pas un chemin autorisé car elle n'est pas un enfant de %s",
              resource, cmsContentDir));
      }
      return cmsRootPath.relativize(resource);
  }

  /**
   * Permet de récupérer le dossier contenant les éléments du CMS en étant sûr que le chemin est
   * absolu
   */
  public Path getCmsRootPath() {
      return Paths.get("/", cmsContentDir);
  }

  /**
   * Retourne le titre de la resource CMS donnée en lisant son contenu sur le disque
   * @param cmsContent le chemin de la resource à lire pour rechercher un titre
   * @return un Optional contenant le contenu des balises h1.main-title puis h1 si non trouvé. Le texte renvoyé est trim.
   * Optional vide si les balises n'ont pas été trouvées dans le document
   * ou qu'une erreur est survenue par exemple à cause d'un fichier qui n'existe pas.
   */
  public Optional<String> getHeadingForCMSContent(Path cmsContent){
    try {
      // lookup dans le cache
      return cmsContentHeadingCache.get(cmsContent);
    } catch (ExecutionException | RuntimeException e) {
      logger.error("Erreur de chargement du titre CMS depuis le cache : {}", e.getMessage());
      return getHeadingForCMSContentNoCaching(cmsContent);
    }
  }

  private Optional<String> getHeadingForCMSContentNoCaching(Path cmsContent) {
    try {
      // on lit le html dans le stock et on le parse
      String fileContent = com.google.common.io.Files.asCharSource(cmsContent.toFile(), Charsets.UTF_8).read();
      Document htmlContent = Jsoup.parseBodyFragment(fileContent);

      // on récupère le texte dans les balises recherchées par ordre de priorité
      return Arrays.asList("h1.main-title","h1").stream()
        .map(selector -> htmlContent.selectFirst(selector))
        .filter(Objects::nonNull)
        .map(elem -> elem.text().trim())
        .findFirst();
    } catch (IOException | RuntimeException e) {
      logger.error("Erreur de lecture du titre dans le contenu CMS",e);
      return Optional.empty();
    }
  }

}
