package fr.gouv.lf.engine.controller;

import fr.gouv.lf.commons.core.enums.DownloadMime;
import fr.gouv.lf.commons.impl.model.article.FileMetadata;
import fr.gouv.lf.engine.api.controller.FileController;
import fr.gouv.lf.engine.service.GetService;
import fr.gouv.lf.engine.util.DecodeUtil;
import fr.gouv.lf.engine.ws.dvs.WSPdfSignature;
import io.swagger.v3.oas.annotations.Parameter;
import org.apache.commons.codec.binary.Base64InputStream;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;

@RestController
public class FileControllerImpl implements FileController {

  private static Logger logger = LoggerFactory.getLogger(FileControllerImpl.class);

  private static final List<String> availablesTypes = Arrays.asList("pdf", "sig", "docx", "odt");

  @Value("${file.pdf.basePath}")
  private String basePath;

  @Autowired
  GetService getService;

  @Autowired
  private WSPdfSignature wsSignature;

  /**
   * Télécharge un fichier JO.
   *
   * @param type
   * @param id
   * @return le fichier sous forme de stream
   */
  @Override
  @ResponseBody
  public ResponseEntity<StreamingResponseBody> getJo (
      @Parameter(description = "Type du binaire : 'pdf' ou 'sig' ou ''", required = true) @PathVariable String type,
      @Parameter(description = "Identifiant technique du journal officiel", required = true) @PathVariable String id) throws Exception{

    if (!availablesTypes.contains(type)) {
      logger.error("Mauvais type de fichier : {}", type);
      return ResponseEntity.badRequest().build();
    }
    String computedId = "";
    if ("pdf".equalsIgnoreCase(type)) {
      computedId = id + ".pdf";
    } else if ("sig".equals(type)) {
      computedId = id + ".pdf.sig";
    } else {
      computedId = id + "." + type;
    }

    FileMetadata jo = getService.getJoById(computedId);
    if (jo == null) {
      logger.error("Fichier introuvable : {}", computedId);
      return ResponseEntity.notFound().build();
    }

    String path = basePath + jo.getPathToFile();

    String fileName = jo.getFileName();

    File file = new File(path);
    FileInputStream fis = null;

    try {
      fis = new FileInputStream(file);
      if (file.exists()) {
        logger.debug("Le fichier {} existe bien dans {}", fileName, path);

        if (!StringUtils.endsWith(fileName, ".sig") && !StringUtils.endsWith(fileName, ".pdf")) {
          logger.error("Type de fichier non géré (extension différente de .pdf ou .sig) : {}", fileName);
          return ResponseEntity.badRequest().build();
        }

        StreamingResponseBody responseBody;
        InputStream bodyInputStream;

        if (StringUtils.endsWith(fileName, ".sig")) {
          DecodeUtil.getInstance().seekToFileStart(fis);
          bodyInputStream = new Base64InputStream(fis);
          fileName = StringUtils.removeEnd(fileName, ".sig");
        } else {
          bodyInputStream = fis;
        }

        responseBody = outputStream -> IOUtils.copy(bodyInputStream, outputStream);

        HttpHeaders responseHeaders = new HttpHeaders();
        responseHeaders.add("content-disposition", "attachment; filename=" + fileName);
        responseHeaders.add("Content-Type", "application/pdf");

        return ResponseEntity.ok().headers(responseHeaders).contentType(MediaType.APPLICATION_OCTET_STREAM)
            .body(responseBody);
      } else {
        logger.error("Le fichier {} n'existe pas dans {}", fileName, path);
        return ResponseEntity.notFound().build();
      }
    } catch (Exception e) {
      logger.error("Erreur lors de la récupération du fichier {}", computedId, e);
      if (fis != null) {
        fis.close();
      }
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }

  }

  /**
   * Télécharge un fichier.
   *
   * @param type
   * @param id
   * @return le fichier sous forme de stream
   */
  @Override
  @ResponseBody
  public ResponseEntity<StreamingResponseBody> getFile(
      @Parameter(description = "Type du binaire : 'pdf' ou 'sig' ou 'doc' ou 'docx' ou 'odt'", required = true) @PathVariable String type,
      @Parameter(description = "Identifiant technique du fichier", required = true) @PathVariable String id) throws Exception{

    if (!availablesTypes.contains(type)) {
      logger.error("Mauvais type de fichier : {}", type);
      return ResponseEntity.badRequest().build();
    }
    String computedId = "";
    if ("pdf".equalsIgnoreCase(type)) {
      computedId = id + ".pdf";
    } else if ("sig".equals(type)) {
      computedId = id + ".pdf.sig";
    } else {
      computedId = id + "." + type;
    }

    FileMetadata fileData = getService.getJoById(computedId);
    if (fileData == null) {
      logger.error("Fichier introuvable : {}", computedId);
      return ResponseEntity.notFound().build();
    }

    String path = basePath + fileData.getPathToFile();

    String fileName = fileData.getFileName();

    File file = new File(path);
    FileInputStream fis = null;

    try {
      fis = new FileInputStream(file);
      if (file.exists()) {
        logger.debug("Le fichier {} existe bien dans {}", fileName, path);

        if (!StringUtils.endsWith(fileName, ".sig") && !StringUtils.endsWith(fileName, ".pdf")
            && !StringUtils.endsWith(fileName, ".docx") && !StringUtils.endsWith(fileName, ".doc")
            && !StringUtils.endsWith(fileName, ".odt")) {
          logger.error(
              "Type de fichier non géré (extension différente de .pdf ou .sig ou .docx ou .doc ou .odt) : {}",
              fileName);
          return ResponseEntity.badRequest().build();
        }

        StreamingResponseBody responseBody;
        InputStream bodyInputStream;

        if (StringUtils.endsWith(fileName, ".sig")) {
          DecodeUtil.getInstance().seekToFileStart(fis);
          bodyInputStream = new Base64InputStream(fis);
          fileName = StringUtils.removeEnd(fileName, ".sig");
        } else {
          bodyInputStream = fis;
        }

        responseBody = outputStream -> {
          IOUtils.copy(bodyInputStream, outputStream);
        };

        HttpHeaders responseHeaders = new HttpHeaders();
        responseHeaders.add("content-disposition", "attachment; filename=" + fileName);
        String[] splitName = fileName.split("\\.");
        responseHeaders.add("Content-Type",
            DownloadMime.valueOf(splitName[splitName.length - 1].toUpperCase()).getValue());

        return ResponseEntity.ok().headers(responseHeaders).contentType(MediaType.APPLICATION_OCTET_STREAM)
            .body(responseBody);

      } else {
        logger.error("Le fichier {} n'existe pas dans {}", fileName, path);
        return ResponseEntity.notFound().build();
      }

    } catch (Exception e) {
      logger.error("Erreur lors de la récupération du fichier {}", computedId, e);
      if (fis != null) {
        fis.close();
      }
      return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
    }
  }

  @Override
  public String checkFileValidity(
      @Parameter(description = "Identifiant technique du fichier", required = true) @RequestParam(name = "fileId") String id) {
    FileMetadata jo = getService.getJoById(id);
    String trustedFile = null;

    if (StringUtils.isNotBlank(jo.getFileName()) && jo.getFileName().endsWith(".sig")) {
      trustedFile = wsSignature.checkSignature(basePath + jo.getPathToFile());
    }

    return trustedFile;
  }

  @Override
  public FileMetadata getFileMetadata(
      @Parameter(description = "Identifiant technique du fichier", required = true) @RequestParam(name = "fileId") String id) {
    return getService.getJoById(id);
  }
}
