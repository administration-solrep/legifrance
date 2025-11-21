package fr.gouv.lf.www.consult.jorf.controller;

import fr.gouv.lf.commons.core.enums.DownloadMime;
import fr.gouv.lf.commons.core.enums.PdfOrigin;
import fr.gouv.lf.commons.core.exceptions.LegiFileNotFoundExcpetion;
import fr.gouv.lf.commons.core.exceptions.TechnicalException;
import fr.gouv.lf.commons.core.search.dto.FileDTO;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.impl.model.article.FileMetadata;
import fr.gouv.lf.commons.impl.model.attachment.FileMetadataUtils;
import fr.gouv.lf.engine.api.model.request.consult.AccoConsultRequest;
import fr.gouv.lf.engine.api.model.request.consult.CirculaireConsultRequest;
import fr.gouv.lf.engine.api.model.request.consult.DebatParlementaireConsultRequest;
import fr.gouv.lf.www.consult.acco.dto.AccoDTO;
import fr.gouv.lf.www.consult.acco.service.AccoConsultService;
import fr.gouv.lf.www.consult.bocc.dto.BoccDTO;
import fr.gouv.lf.www.consult.bocc.service.IBoccConsultService;
import fr.gouv.lf.www.consult.circulaire.dto.CirculaireDTO;
import fr.gouv.lf.www.consult.circulaire.service.CirculaireConsultService;
import fr.gouv.lf.www.consult.debat.dto.DebatDTO;
import fr.gouv.lf.www.consult.debat.services.DebatConsultService;
import fr.gouv.lf.www.consult.jorf.dto.JorfFactory;
import fr.gouv.lf.www.consult.jorf.service.DownloadService;
import fr.gouv.lf.www.menu.Breadcrumb;
import fr.gouv.lf.www.menu.Menu;
import fr.gouv.lf.www.security.captcha.CaptchaAttemptsStatus;
import fr.gouv.lf.www.security.captcha.CaptchaService;
import fr.gouv.lf.www.utils.CryptUtils;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.method.annotation.StreamingResponseBody;

import java.text.ParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
public class DownloadControllerImpl implements DownloadController {

  private static Logger logger = LoggerFactory.getLogger(DownloadControllerImpl.class);

  private static final String TOKEN_FIELD_NAME = "token";
  private static final String SIG_ERROR = "sigError";
  private static final String STR_ERROR = "errorStr";

  @Autowired
  private DownloadService dlService;

  @Autowired
  private CirculaireConsultService circulaireService;

  @Autowired
  private DebatConsultService debatConsultService;

  @Autowired
  CaptchaService captchaService;

  @Autowired
  private AccoConsultService accoConsultService;

  @Autowired
  private IBoccConsultService boccConsultService;

  private ModelAndView errorMav = new ModelAndView("displayAucunContenuSansDate");

  @Override
  public ModelAndView displayDocument(HttpServletRequest request, HttpServletResponse response)
      throws ParseException {
    // XXX : Data validation
    String token = DataValidationUtil.validateText(request.getParameter(TOKEN_FIELD_NAME), Action.TEXT,
        TOKEN_FIELD_NAME);

    ModelAndView mav = new ModelAndView("displayJorfSecurePDF");
    String error = "";
    HttpSession session = request.getSession(true);
    if (StringUtils.isBlank(token)) {
      error = "captcha.error.no.token";
    } else {
      // Sinon on prépare les paramètres
      Optional<String> realId = captchaService.getIdForToken(token, request);
      if (!realId.isPresent()) {
        logger.error("Impossible de trouver l'id du fichier a telecharger a partir du token du fichier");
        error = "captcha.error.unknown.link";
      } else {
        // action protégée par captcha, on vérifie que le captcha a été passé
        if (captchaService.getStatus(response, request, realId.get()) != CaptchaAttemptsStatus.ALLOWED) {
          error = "captcha.error.expire";
        } else {
          FileDTO fileDTO = (FileDTO) session.getAttribute(realId.get());
          String pagePdf = request.getParameter("pagePdf");
          if (fileDTO == null) {
            error = "captcha.error.unknown.link";
            logger.error("[Session " + session.getId() + "] Le fichier (" + realId
                + ") indiqué par le token " + token + " n'est pas stocké en session");
          } else {
            gestionFileDto(mav, fileDTO, pagePdf);
          }
        }
      }
    }

    if (StringUtils.isNotBlank(error)) {
      // Récupération de l'erreur en fonction de sa clé
      ReloadableResourceBundleMessageSource resourceBundle = new ReloadableResourceBundleMessageSource();
      resourceBundle.setBasename("messages/consult");
      resourceBundle.setDefaultEncoding("UTF-8");
      error = resourceBundle.getMessage(error, null, null);
    }
    mav.addObject(STR_ERROR, error);
    mav.addObject(TOKEN_FIELD_NAME, token);
    return mav;
  }

  /**
   * Gestion de l'objet FileDto à afficher et alimentation du modelAndView
   * @param mav		le {@link ModelAndView}
   * @param fileDTO	l'objet DTO {@link FileDTO} associé
   * @param pagePdf   la page d'ouverture du PDF
   */
  private void gestionFileDto(ModelAndView mav, FileDTO fileDTO, String pagePdf) {
    //[ALM-1146][Mantis-13430] Ouverture des PDF des JO à la bonne page (pour les JO datés avant le 2 juin 2004)
    gestionPagePdf(mav, pagePdf);
    String fileHash = fileDTO.getId();
    String decryptedId = "";
    if (fileDTO.isSecuredByCaptcha()) {
      decryptedId = CryptUtils.decrypt(fileHash);
      addBreadcrumbData(CryptUtils.decrypt(fileHash), fileDTO.getOrigine(), mav,
          fileDTO.getTitle(), null);
    } else {
      decryptedId = CryptUtils.decryptSimple(fileHash);
      addBreadcrumbData(CryptUtils.decryptSimple(fileHash), fileDTO.getOrigine(), mav,
          fileDTO.getTitle(), null);
    }
    String trusted = dlService.checkFileValidity(decryptedId);

    if (decryptedId.endsWith(".sig")) {
      if (StringUtils.isNotBlank(trusted)) {
        mav.addObject("sig", "00".equals(trusted) ? "VALIDATED" : "ERROR");
      }

      mav.addObject(SIG_ERROR, trusted);
    }

    mav.addObject("file", fileDTO);
  }

  /**
   * Gestion du champ pagePdf qui s'occupe d'ouvrir le PDF à la bonne page
   * Ne concerne que les JO ayant une date de publication antérieure au 2 juin 2004
   * @param mav		le {@link} ModelAndView
   * @param pagePdf   la page d'ouverture du PDF
   */
  private void gestionPagePdf(ModelAndView mav, String pagePdf){
    // TODO Prevoir une regle de gestion dans le cas où le numéro de la page est erroné (pagePdf sup pageTotalPdf)
    if(StringUtils.isBlank(pagePdf)){
      // Si le champ pagePdf n'existe pas ou existe mais est vide, alors on ouvre le PDF à la première page
      pagePdf = "1";
    }
    // Si le champ pagePdf est rempli, alors on ouvre le PDF à la page renseignée

    mav.addObject("pagePdf", pagePdf);
  }
  @Override
  public ModelAndView displayPdfDocument(HttpServletRequest request, HttpServletResponse response)
      throws ParseException {
    ModelAndView mav = new ModelAndView("displayJorfPDF");
    String id = request.getParameter("id");
    String decryptedId = null;
    try {
      decryptedId = CryptUtils.decryptSimple(id);
    }catch(Exception e) {
      decryptedId = CryptUtils.decrypt(id);
    }
    String trusted = dlService.checkFileValidity(decryptedId);

    String pagePdf = request.getParameter("pagePdf");
    mav.addObject("pagePdf", pagePdf);

    try {
      FileDTO fileDTO = JorfFactory.buildData(dlService.getFileMetadata(decryptedId), false);

      addBreadcrumbData(decryptedId, fileDTO.getOrigine(), mav, fileDTO.getTitle(), null);

      mav.addObject("file", fileDTO);
      // Le PDF est valide si le service DVS a retourné une réponse, avec le code 00.
      boolean isValid = StringUtils.isNotBlank(trusted) && "00".equals(trusted);
      if (isValid) {
        mav.addObject("sig", "VALIDATED");
      } else if ("NON_TROUVE".equals(trusted)) {
        response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        mav.addObject("sig", "ERROR");
      } else {
        response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE); // Code 503
        mav.addObject("sig", "ERROR");
      }

      mav.addObject(SIG_ERROR, trusted);
      mav.addObject(STR_ERROR, "");

    } catch (Exception e) {
      logger.error("Erreur lors de la récupération du pdf du jorf id:" + id, e);
      response.setStatus(HttpServletResponse.SC_SERVICE_UNAVAILABLE); // Code 503
      mav = errorMav;
    }
    return mav;
  }

  @Override
  public ModelAndView displayCirculairePdf(HttpServletRequest request, HttpServletResponse response)
      throws ParseException {
    ModelAndView mav = new ModelAndView("displayPDF");
    String id = request.getParameter("id");
    // String title = request.getParameter("title");
    // String size = request.getParameter("size");
    // String decryptedId = name+".pdf";
    logger.info("element id {}", id);

    // XXX : Data validation
    DataValidationUtil.validateId(id);

    if (StringUtils.isNotBlank(id)) {
      CirculaireConsultRequest requestES = new CirculaireConsultRequest(id);
      try {
        CirculaireDTO circulaire = circulaireService.displayCirculaire(requestES);

        FileDTO fileDTO = new FileDTO();
        fileDTO.setId(circulaire.getFileId().split("\\.")[0]);
        fileDTO.setDisplaySize(circulaire.getDocumentInfos());
        fileDTO.setOrigine(PdfOrigin.CIRC.toString());
        fileDTO.setWithName(true);

        addBreadcrumbData(circulaire.getFileId(), PdfOrigin.CIRC.toString(), mav, fileDTO.getTitle(),
            circulaire.getTitle());

        mav.addObject("file", fileDTO);

        mav.addObject(SIG_ERROR, "");
        mav.addObject(STR_ERROR, "");
      } catch (Exception e) {
        logger.error("Erreur lors de la récupération du pdf de la circulaire id:" + id, e);
        mav = errorMav;
      }

    }

    return mav;
  }

  private void addBreadcrumbData(String fileId, String origin, ModelAndView mav, String fileTitle, String title) {

    String titleLong = title;
    FileMetadata metadata = FileMetadataUtils.createFileMetadateFromFileName(fileId, origin);

    ReloadableResourceBundleMessageSource resourceBundle = new ReloadableResourceBundleMessageSource();

    String prefix = "";
    String[] titleShortArgs;
    String[] titleLongArgs;

    List<Breadcrumb> lstCrumbs = new ArrayList<>();

    boolean isExtrait = !fileId.endsWith("_s000.pdf.sig") && !fileId.endsWith("_p000.pdf.sig")
        && !fileId.startsWith("dae");
    Breadcrumb parentCrumb;
    if (PdfOrigin.DAE.name().equals(metadata.getOrigine())) {
      parentCrumb = new Breadcrumb(Menu.PUBLIS.getResourceLabel().replaceAll("<br/>", " "),
          Menu.PUBLIS.getUrlAcces(), false);
      Breadcrumb docAdmin = new Breadcrumb(Menu.DOC_ADMIN.getResourceLabel().replaceAll("<br/>", " "),
          Menu.DOC_ADMIN.getUrlAcces(), false);
      lstCrumbs.add(parentCrumb);
      lstCrumbs.add(docAdmin);
    } else if (PdfOrigin.CIRC.name().equals(metadata.getOrigine())) {
      parentCrumb = new Breadcrumb(Menu.DROIT_NAT.getResourceLabel().replaceAll("<br/>", " "),
          Menu.PUBLIS.getUrlAcces(), false);
      Breadcrumb circulaire = new Breadcrumb(Menu.CIRCULAIRES.getResourceLabel().replaceAll("<br/>", " "),
          Menu.CIRCULAIRES.getUrlAcces(), false);
      lstCrumbs.add(parentCrumb);
      lstCrumbs.add(circulaire);
    } else if (PdfOrigin.DEBAT.name().equals(metadata.getOrigine())) {
      parentCrumb = new Breadcrumb(Menu.PUBLIS.getResourceLabel().replace("<br/>", " "),
          Menu.PUBLIS.getUrlAcces(), false);
      Breadcrumb debatParlementaire = new Breadcrumb(Menu.DEBATS.getResourceLabel().replace("<br/>", " "),
          Menu.DEBATS.getUrlAcces(), false);
      lstCrumbs.add(parentCrumb);
      lstCrumbs.add(debatParlementaire);
    } else if (PdfOrigin.QE.name().equals(metadata.getOrigine())) {
      parentCrumb = new Breadcrumb(Menu.PUBLIS.getResourceLabel().replace("<br/>", " "),
          Menu.PUBLIS.getUrlAcces(), false);
      Breadcrumb qe = new Breadcrumb(Menu.QE.getResourceLabel().replace("<br/>", " "), Menu.QE.getUrlAcces(),
          false);
      lstCrumbs.add(parentCrumb);
      lstCrumbs.add(qe);
    } else if (PdfOrigin.BOCC.name().equals(metadata.getOrigine())) {
      parentCrumb = new Breadcrumb(Menu.PUBLIS.getResourceLabel().replace("<br/>", " "),
          Menu.PUBLIS.getUrlAcces(), false);
      Breadcrumb mainBocc = new Breadcrumb(Menu.BOCC.getResourceLabel().replace("<br/>", " "),
          Menu.BOCC.getUrlAcces(), false);
      lstCrumbs.add(parentCrumb);
      lstCrumbs.add(mainBocc);
    } else if (PdfOrigin.KALI.name().equals(metadata.getOrigine())) {
      parentCrumb = new Breadcrumb(Menu.DROIT_NAT.getResourceLabel().replace("<br/>", " "),
          Menu.DROIT_NAT.getUrlAcces(), false);
      Breadcrumb accords = new Breadcrumb(Menu.ACCORDS.getResourceLabel().replace("<br/>", " "),
          Menu.ACCORDS.getUrlAcces(), false);
      Breadcrumb accordsCollectifs = new Breadcrumb(Menu.ACCORDS_COLLECTIF.getResourceLabel().replace("<br/>", " "),
          Menu.ACCORDS_COLLECTIF.getUrlAcces(), false);
      lstCrumbs.add(parentCrumb);
      lstCrumbs.add(accords);
      lstCrumbs.add(accordsCollectifs);
    } else if (PdfOrigin.LEGI.name().equals(metadata.getOrigine())) {
      parentCrumb = new Breadcrumb(Menu.DROIT_NAT.getResourceLabel().replace("<br/>", " "),
          Menu.DROIT_NAT.getUrlAcces(), false);
      Breadcrumb codes = new Breadcrumb(Menu.CODES.getResourceLabel().replace("<br/>", " "),
          Menu.CODES.getUrlAcces(), false);
      lstCrumbs.add(parentCrumb);
      lstCrumbs.add(codes);
    } else if (PdfOrigin.BODMR.name().equals(metadata.getOrigine())) {
      parentCrumb = new Breadcrumb(Menu.PUBLIS.getResourceLabel().replace("<br/>", " "),
          Menu.PUBLIS.getUrlAcces(), false);
      Breadcrumb middleCrumb = new Breadcrumb(Menu.BO.getResourceLabel().replace("<br/>", " "), Menu.BO.getUrlAcces(), false);
      Breadcrumb bodmr = new Breadcrumb(Menu.BODMR.getResourceLabel().replace("<br/>", " "),
          Menu.BODMR.getUrlAcces(), false);
      lstCrumbs.add(parentCrumb);
      lstCrumbs.add(middleCrumb);
      lstCrumbs.add(bodmr);
      // Permet de mettre le numero du bodmr au bon format, ex : 02
      String[] split = metadata.getNum().split("(?=[1-9])", 2);
      if(split.length == 2) {
        metadata.setNum(StringUtils.leftPad(split[1], 2, "0"));
      }
    } else {
      parentCrumb = new Breadcrumb(Menu.PUBLIS.getResourceLabel().replaceAll("<br/>", " "),
          Menu.PUBLIS.getUrlAcces(), false);
      Breadcrumb journalOff = new Breadcrumb(Menu.JO.getResourceLabel().replaceAll("<br/>", " "),
          Menu.JO.getUrlAcces(), false);
      lstCrumbs.add(parentCrumb);
      lstCrumbs.add(journalOff);
    }

    resourceBundle.setBasename("messages/consult");
    resourceBundle.setDefaultEncoding("UTF-8");

    if (PdfOrigin.JOE.name().equals(metadata.getOrigine())) {
      prefix = "jorf.titlePdf";
    } else if (PdfOrigin.JO_PAT.name().equals(metadata.getOrigine())) {
      prefix = "jorf.titleSecurePdf";
    } else if (PdfOrigin.TB.name().equals(metadata.getOrigine())) {
      prefix = "table.titlePdf";
    } else if (PdfOrigin.DAE.name().equals(metadata.getOrigine())) {
      prefix = "dae.titlePdf";
    } else if (PdfOrigin.BODMR.name().equals(metadata.getOrigine())) {
      prefix = "bdmr.titlePdf";
    } else if (PdfOrigin.JOE_INAP.name().equals(metadata.getOrigine())) {
      prefix = "jorf.titleInapPdf";
    } else {
      prefix = "jorf.titlePdf";
    }
    if (title == null) {
      if (PdfOrigin.TB.name().equals(metadata.getOrigine())) {
        String type;
        switch (metadata.getType()) {
        case "ANA":
          type = "analytique";
          break;
        case "CHRONO":
          type = "chronologique";
          break;
        case "CORRES":
          type = "de concordance";
          break;
        default:
          type = "inconnue";
          break;
        }

        titleShortArgs = ArrayUtils.toArray(LegifranceDateUtils.formatDate(metadata.getDatePubli(), "yyyy"));
        titleLongArgs = ArrayUtils.toArray(type,
            LegifranceDateUtils.formatDate(metadata.getDatePubli(), "yyyy"));
      } else {
        titleShortArgs = ArrayUtils.toArray(metadata.getNum(),
            LegifranceDateUtils.formatDate(metadata.getDatePubli(), "dd/MM/yyyy"));
        titleLongArgs = ArrayUtils.toArray(metadata.getNum(),
            LegifranceDateUtils.formatDate(metadata.getDatePubli(), "dd/MM/yyyy"), fileTitle);
      }
      title = resourceBundle.getMessage(prefix + ".abbr", titleShortArgs, null);
      titleLong = resourceBundle.getMessage(prefix + ".long" + (isExtrait ? ".extrait" : ""), titleLongArgs,
          null);
    }

    Breadcrumb curDoc = new Breadcrumb(title, null, true);
    lstCrumbs.add(curDoc);

    mav.addObject("breadcrumbList", lstCrumbs);

    String breadCrumbText = lstCrumbs.stream().map(Breadcrumb::getText).collect(Collectors.joining(" - "));
    mav.addObject("breadcrumbText", breadCrumbText);

    mav.addObject("joLongTitle", titleLong);

  }
  @Override
  public void downloadAcco(@PathVariable("id") String id, HttpServletResponse response) {

    String decodedFileId = CryptUtils.decryptSimple(id);
    ResponseEntity<StreamingResponseBody> file = dlService.downloadFile(decodedFileId);

    if (file != null) {
      try {
        String[] splitName = decodedFileId.split("\\.");
        response.setContentType(DownloadMime.valueOf(splitName[splitName.length - 1].toUpperCase()).getValue());
        response.setHeader("Content-Disposition", "inline;filename=\"" + decodedFileId + "\"");
        file.getBody().writeTo(response.getOutputStream());
      } catch (Exception e) {
              throw new TechnicalException("Une erreur est survenue lors de la récupération du fichier", e);
      }
    } else {
      throw new LegiFileNotFoundExcpetion("Fichier non trouvé");
    }
  }

  @Override
  public ModelAndView displayDebatPdf(HttpServletRequest request, HttpServletResponse response) {
    ModelAndView mav = new ModelAndView("displayPDF");
    String id = request.getParameter("id");
    String fileSize = request.getParameter("size");
    String pathToFile = request.getParameter("pathToFile");
    logger.debug("Le fichier {} est à récupérer dans  {} et a une taille de {}.", id, pathToFile, fileSize);
    if (StringUtils.isNotBlank(id) && StringUtils.isNotBlank(fileSize) && StringUtils.isNotBlank(pathToFile)) {
      DebatParlementaireConsultRequest requestEs = new DebatParlementaireConsultRequest(id);
      try {
        DebatDTO debat = this.debatConsultService.displayDebat(requestEs);
        FileDTO fileDTO = new FileDTO();
        fileDTO.setId(debat.getId());
        fileDTO.setTitle(debat.getTitle());
        fileDTO.setDisplaySize(fileSize);
        fileDTO.setOrigine(PdfOrigin.DEBAT.toString());
        fileDTO.setWithName(Boolean.TRUE);
        addBreadcrumbData(debat.getAttachmentUrl(), PdfOrigin.DEBAT.toString(), mav, debat.getAttachmentUrl(),
            fileDTO.getTitle());
        mav.addObject("file", fileDTO);
        mav.addObject(SIG_ERROR, StringUtils.EMPTY);
        mav.addObject(STR_ERROR, StringUtils.EMPTY);
      } catch (Exception e) {
        logger.error("Erreur lors de la récupération du pdf du débat parlementaire d'id {} : ", id, e);
        mav = errorMav;
      }

    }

    return mav;
  }

  @Override
  public ModelAndView displayQuestionEcritePdf(HttpServletRequest request, HttpServletResponse response) {
    ModelAndView mav = new ModelAndView("displayPDF");
    String id = request.getParameter("id");
    String fileSize = request.getParameter("size");
    String pathToFile = request.getParameter("pathToFile");
    String title = request.getParameter("title");
    logger.debug("Le fichier {} est à récupérer dans  {} et a une taille de {}.", id, pathToFile, fileSize);
    if (StringUtils.isNotBlank(id) && StringUtils.isNotBlank(fileSize) && StringUtils.isNotBlank(pathToFile)
        && StringUtils.isNotBlank(title)) {
      try {
        FileDTO fileDTO = new FileDTO();
        fileDTO.setId(id);
        fileDTO.setTitle(title);
        fileDTO.setDisplaySize(fileSize);
        fileDTO.setOrigine(PdfOrigin.QE.toString());
        fileDTO.setWithName(Boolean.TRUE);
        addBreadcrumbData(id, PdfOrigin.QE.toString(), mav, pathToFile, fileDTO.getTitle());
        mav.addObject("file", fileDTO);
        mav.addObject(SIG_ERROR, StringUtils.EMPTY);
        mav.addObject(STR_ERROR, StringUtils.EMPTY);
      } catch (Exception e) {
        logger.error("Erreur lors de la récupération du pdf de la question écrite parlementaire d'id {} : ", id, e);
        mav = errorMav;
      }
    }
    return mav;
  }

  public ModelAndView displayIdccPdf(HttpServletRequest request, HttpServletResponse response) {
    ModelAndView mav = new ModelAndView("displayPDF");
    String id = request.getParameter("id");
    String fileSize = request.getParameter("size");
    String pathToFile = request.getParameter("pathToFile");
    logger.debug("Le fichier {} est à récupérer dans  {} et a une taille de {}.", id, pathToFile, fileSize);
    if (StringUtils.isNotBlank(id) && StringUtils.isNotBlank(fileSize) && StringUtils.isNotBlank(pathToFile)) {
      AccoConsultRequest requestEs = new AccoConsultRequest(id);

      try {
        AccoDTO acco = accoConsultService.displayAcco(requestEs);
        FileDTO fileDTO = new FileDTO();
        fileDTO.setId(acco.getId());
        fileDTO.setTitle(acco.getTitle());
        fileDTO.setDisplaySize(fileSize);
        fileDTO.setOrigine(PdfOrigin.DEBAT.toString());
        fileDTO.setWithName(Boolean.TRUE);
        addBreadcrumbData(id, PdfOrigin.QE.toString(), mav, pathToFile, fileDTO.getTitle());
        mav.addObject("file", fileDTO);
        mav.addObject(SIG_ERROR, StringUtils.EMPTY);
        mav.addObject(STR_ERROR , StringUtils.EMPTY);
      } catch (Exception e) {
        logger.error("Erreur lors de la récupération du pdf du débat parlementaire d'id {} : ", id, e);
        mav = errorMav;
      }
    }

    return mav;
  }

  @Override
  public ModelAndView displayBoccPdf(HttpServletRequest request, HttpServletResponse response) {
    ModelAndView mav = new ModelAndView("displayPDF");
    // Recuperation de l'id du PDF a retourner.
    String id = request.getParameter("id");
    boolean isForGlobalBocc = Boolean.valueOf(request.getParameter("isForGlobalBocc"));
    logger.debug("id:{}, isForGlobalBocc:{}", id, isForGlobalBocc);
    if (StringUtils.isNotBlank(id)) {
      try {
        BoccDTO boccDto = this.boccConsultService.getBoccTextPdfMetadata(id, isForGlobalBocc);
        if(boccDto != null) {
          FileDTO fileDTO = new FileDTO();
          fileDTO.setId(boccDto.getId());
          fileDTO.setTitle(boccDto.getTitle());
          fileDTO.setDisplaySize(boccDto.getDisplaySize());fileDTO.setId(boccDto.getId());
          fileDTO.setOrigine(PdfOrigin.BOCC.toString());
          fileDTO.setWithName(Boolean.TRUE);
          addBreadcrumbData(id, PdfOrigin.BOCC.toString(), mav, boccDto.getPathToFile(), fileDTO.getTitle());
          mav.addObject("file", fileDTO);
          mav.addObject(SIG_ERROR , StringUtils.EMPTY);
          mav.addObject(STR_ERROR , StringUtils.EMPTY);
        }
      } catch (Exception e) {

        logger.error("Erreur lors de la récupération du pdf du BOCC d'id {} : ", id, e);
        mav = errorMav;
      }

    }

    return mav;
  }



  @Override
  public ModelAndView displayLegiOrKaliPdf(HttpServletRequest request, HttpServletResponse response) {
    ModelAndView mav = new ModelAndView("displayPDF");
    // Recuperation de l'id du PDF a retourner.
    String id = request.getParameter("id");
    String fileSize = request.getParameter("size");
    String title = request.getParameter("title");
    String pathToFile = request.getParameter("pathToFile");
    final boolean isKali = id.contains("KALI");
    final boolean isLegi = id.contains("LEGI");
    if (StringUtils.isNotBlank(id) && StringUtils.isNotBlank(fileSize)) {
      try {
        FileDTO fileDTO = new FileDTO();
        fileDTO.setId(id);
        fileDTO.setTitle(title);
        fileDTO.setDisplaySize(fileSize);
        if(isKali) {
          fileDTO.setOrigine(PdfOrigin.KALI.toString());
        } else if(isLegi) {
          fileDTO.setOrigine(PdfOrigin.LEGI.toString());
        }
        fileDTO.setWithName(Boolean.TRUE);
        addBreadcrumbData(id, fileDTO.getOrigine(), mav, pathToFile, fileDTO.getTitle());
        mav.addObject("file", fileDTO);
        mav.addObject(SIG_ERROR, StringUtils.EMPTY);
        mav.addObject(STR_ERROR, StringUtils.EMPTY);
      } catch (Exception e) {
        logger.error("Erreur lors de la récupération du pdf LEGI ou KALI d'id {} : ", id, e);
        mav = errorMav;
      }
    }
    return mav;
  }
}
