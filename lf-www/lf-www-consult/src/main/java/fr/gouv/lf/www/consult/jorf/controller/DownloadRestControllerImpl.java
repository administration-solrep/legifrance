package fr.gouv.lf.www.consult.jorf.controller;

import fr.gouv.lf.commons.core.enums.PdfOrigin;
import fr.gouv.lf.commons.core.exceptions.LegiFileNotFoundExcpetion;
import fr.gouv.lf.commons.core.exceptions.LegiFileUnauthorizedExcpetion;
import fr.gouv.lf.commons.core.exceptions.TechnicalException;
import fr.gouv.lf.commons.core.search.dto.FileDTO;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.impl.model.article.FileMetadata;
import fr.gouv.lf.commons.impl.model.attachment.FileMetadataUtils;
import fr.gouv.lf.www.consult.jorf.dto.ProtectedLinkDTO;
import fr.gouv.lf.www.consult.jorf.service.DownloadService;
import fr.gouv.lf.www.security.captcha.*;
import fr.gouv.lf.www.utils.CryptUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.web.servlet.IServletWebExchange;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import java.util.Locale;
import java.util.Optional;

@RestController
public class DownloadRestControllerImpl implements DownloadRestController {
  private static Logger logger = LoggerFactory.getLogger(DownloadRestControllerImpl.class);
  private static final String LINK_SECURE_DOWNLOAD = "/download/securePrint?token=";


  @Autowired
  protected SpringTemplateEngine templateEngine;

  @Autowired
  DownloadService downloadService;

  @Autowired
  CaptchaService captchaService;

  @Override
  public String displayLink(String id, String captcha, String pagePdf,
                            HttpServletRequest request, HttpServletResponse response) {
    response.setHeader("Content-Disposition", "attachment; filename=link.html");
    IServletWebExchange webExchange = JakartaServletWebApplication.buildApplication(request.getServletContext()).buildExchange(request, response);
    WebContext thymeleafContext = new WebContext(webExchange, Locale.FRANCE);

    id = DataValidationUtil.validateText(id, Action.TEXT,
          "L'identifiant de la requête");

    // etat par defaut de la resolution = échoué
    ProtectedLinkDTO link = ProtectedLinkDTO.forFailedCaptcha();
    String state = "";

    try {
      CaptchaAttemptsStatus status = captchaService.getStatus(response, request, id);
      switch (status) {
        case NO_ATTEMPT:
          // si il n'y encore aucun captcha, on en créé un nouveau
          CaptchaModel captchaObject = captchaService.generateNewCaptcha(response, request, id);
          thymeleafContext.setVariable("captchaChallenge", captchaObject.getChallenge());
          link = ProtectedLinkDTO.forCaptchaAttempt(captchaObject.getRemainingAttempts());
          break;
        case EXPIRED:
          // si il n'y encore aucun captcha ou si celui existant est expiré, on en créé un nouveau
          CaptchaModel captchaObject2 = captchaService.generateNewCaptcha(response, request, id);
          thymeleafContext.setVariable("captchaChallenge", captchaObject2.getChallenge());
          state = "EXPIRED";
          link = ProtectedLinkDTO.forCaptchaAttempt(captchaObject2.getRemainingAttempts());
          break;
        case ATTEMPT_IN_PROGRESS:
          if(captcha!=null) {
            // si un chaptcha est en cours et qu'une réponse a été soumise,
            // il s'agit d'une tentative de passage
            // test de passage
            if(captchaService.isChallengeSuccess(request, new CaptchaAnswer(captcha), id)) {
              // captcha passé avec succés
              captchaService.generateSuccessToken(response, request, id);
              // on crée le lien de téléchargement du fichier en générant un token de téléchargement
              String token = captchaService.setFileTokenForId(id, request, response);
              //[ALM-1146][Mantis-13430] Ouverture du PDF du JO à la bonne page
              link = gestionLinkByPagePdf(pagePdf, token, id);
            }else {
              // échec de la tentative de passage du captcha
              Optional<CaptchaModel> captchaOpt;
              captchaOpt = captchaService.generateNewAttemptOrFail(request, response, id);
              if(captchaOpt.isPresent()) {
                // nouvelle tentative
                link = ProtectedLinkDTO.forCaptchaAttemptWithError(captchaOpt.get().getRemainingAttempts());
                thymeleafContext.setVariable("captchaChallenge", captchaOpt.get().getChallenge());
              }else {
                // pas de nouvelle tentative : echec du passage du captcha
                link = ProtectedLinkDTO.forFailedCaptcha();
              }
            }
          }else {
            // un captcha est en cours de résolution mais il ne s'agit d'une tentative : on affiche un nouveau captcha
            CaptchaModel newCaptchaObject = captchaService.generateNewCaptcha(response, request, id);
            thymeleafContext.setVariable("captchaChallenge", newCaptchaObject.getChallenge());
            link = ProtectedLinkDTO.forCaptchaAttempt(newCaptchaObject.getRemainingAttempts());
          }
          break;
        case FAILED:
          link = ProtectedLinkDTO.forFailedCaptcha();
          break;
        case ALLOWED:
          // on génère et on affiche le lien de téléchargement
          String token = captchaService.setFileTokenForId(id, request, response);
          link = gestionLinkByPagePdf(pagePdf, token, id);
          break;
        default:
          throw new UnsupportedOperationException("Statut " + status + " non supporté pour le traitement du captcha.");
      }
    } catch (ExpiredJWTCaptchaException e) {
      // l'expiration est déjà géree donc cette exception ne devrait pas etre catch
      // par sécurité, on gère aussi ici le cas d'expiration
      CaptchaModel captchaObject = captchaService.generateNewCaptcha(response, request, id);
      thymeleafContext.setVariable("captchaChallenge", captchaObject.getChallenge());
      link = ProtectedLinkDTO.forCaptchaAttempt(captchaObject.getRemainingAttempts());;
    } catch (InvalidJWTCaptchaException e) {
      logger.error("Erreur lors du traitement du captcha",e);
    }
    thymeleafContext.setVariable("id", id);
    thymeleafContext.setVariable("protectedLink", link);
    thymeleafContext.setVariable("state", state);

    if(id.startsWith("bdmr")) {
      thymeleafContext.setVariable("isBodmr", true);
    } else {
      thymeleafContext.setVariable("isBodmr", false);
    }

    return templateEngine.process("fragments/secureDownload", thymeleafContext);
  }

  /**
   * Gestion de la génération du lien en fonction de la valeur de pagePdf
   * @param pagePdf	le numéro de la page du PDF à ouvrir
   * @param token		le token
   * @return	le {@link ProtectedLinkDTO} généré
   */
  private ProtectedLinkDTO gestionLinkByPagePdf(String pagePdf, String token, String id) {
    ProtectedLinkDTO link;
    if(StringUtils.isNotBlank(pagePdf) && !id.startsWith("JORF_NA") && !id.startsWith("JORF_NC")){
      link = ProtectedLinkDTO.forLinkDisplay(LINK_SECURE_DOWNLOAD+ token +"&pagePdf="+ pagePdf);
    }
    else{
      link = ProtectedLinkDTO.forLinkDisplay(LINK_SECURE_DOWNLOAD+ token);
    }
    return link;
  }

  @Override
  public void displayFile(@PathVariable(value = "fileHash") String fileHash,
        @PathVariable(value = "fileOrigin") String fileOrigin, HttpServletResponse response) {

      String decodedFileId = CryptUtils.decryptSimple(fileHash);
      FileMetadata meta = FileMetadataUtils.createFileMetadateFromFileName(decodedFileId,
            fileOrigin);

      if (StringUtils.isNotBlank(decodedFileId)
            && !PdfOrigin.JO_PAT.name().equals(meta.getOrigine())
            && !PdfOrigin.JOE_INAP.name().equals(meta.getOrigine())) {
        createResponse(response, decodedFileId);

      } else {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
      }

  }

  @Override
  public void displayPDFFile(@PathVariable(value = "fileName") String fileName,
        @PathVariable(value = "fileOrigin") String fileOrigin, HttpServletResponse response) {

      String decodedFileId = fileName + ".pdf";
      FileMetadata meta = FileMetadataUtils.createFileMetadateFromFileName(decodedFileId,
            fileOrigin);

      if (StringUtils.isNotBlank(decodedFileId)
            && EnumUtils.isValidEnum(PdfOrigin.class, fileOrigin)
            && !PdfOrigin.JO_PAT.name().equals(meta.getOrigine())
            && !PdfOrigin.JOE_INAP.name().equals(meta.getOrigine())) {
        createResponse(response, decodedFileId);

      } else {
        throw new LegiFileUnauthorizedExcpetion("Origine invalide");
      }

  }

  @Override
  public void displaySecureFile(@PathVariable(value = "token") String token,
        HttpServletResponse response, HttpServletRequest request, HttpSession session) {
      if (StringUtils.isNotBlank(token)) {

      Optional<String> realIdOpt = captchaService.getIdForToken(token, request);
      if(!realIdOpt.isPresent()) {
        logger.error("id du fichier non trouvé a partir du token du fichier");
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        return;
      }
      // action protégée par captcha, on vérifie que le captcha a été passé
        if(captchaService.getStatus(response, request, realIdOpt.get())!=CaptchaAttemptsStatus.ALLOWED) {
          // token de captcha invalide
          response.setStatus(HttpStatus.UNAUTHORIZED.value());
          return;
        }
        FileDTO fileDTO = (FileDTO) session.getAttribute(realIdOpt.get());
        if(fileDTO==null) {
          logger.error("Fichier à télécharger non trouvé en session pour id = {}",realIdOpt.get());
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
        return;
        }
        String fileHash = fileDTO.getId();

        if (StringUtils.isNotBlank(fileHash)) {
          try {
        if (fileDTO.isSecuredByCaptcha()) {
          createResponse(response, CryptUtils.decrypt(fileHash), fileDTO.getFileName());
        } else {
          createResponse(response, CryptUtils.decryptSimple(fileHash), fileDTO.getFileName());
        }
      } catch(Exception e){
              logger.error("Impossible de décrypter ce fichier id = {}" + fileHash);
      }
        } else {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
        }

      } else {
        response.setStatus(HttpStatus.UNAUTHORIZED.value());
      }

  }

  private void createResponse(HttpServletResponse response, final String fileId){
      createResponse(response, fileId, fileId);
  }

  private void createResponse(HttpServletResponse response, final String fileId, final String fileName) {

      ResponseEntity<StreamingResponseBody> joFile = downloadService.downloadJOFile(fileId);
      if (!joFile.getStatusCode().isError()) {
          try {
              response.setContentType("application/pdf");
              response.setHeader("Content-Disposition", "inline;filename=\"" + StringUtils.removeEnd(fileName, ".sig").replace(".pdf.pdf",".pdf") + "\"");

              joFile.getBody().writeTo(response.getOutputStream());
          } catch (Exception e) {
              logger.error("Une erreur est survenue lors de la récupération du fichier", e);
              throw new TechnicalException("Une erreur est survenue lors de la récupération du fichier", e);
          }
      } else {
          throw new LegiFileNotFoundExcpetion("Fichier non trouvé");
      }
  }

}
