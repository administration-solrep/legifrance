package fr.gouv.lf.engine.controller;

import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.model.article.Section;
import fr.gouv.lf.engine.api.controller.ConsultController;
import fr.gouv.lf.engine.api.model.request.consult.*;
import fr.gouv.lf.engine.api.model.response.consult.*;
import fr.gouv.lf.engine.api.model.response.misc.DatesWithNoJoResponse;
import fr.gouv.lf.engine.api.util.LegifranceVersionUtil;
import fr.gouv.lf.engine.service.GetService;
import fr.gouv.lf.engine.service.MiscService;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * Implémentation du service de consultation
 *
 * @author asooga
 */
@RestController
public class ConsultControllerImpl implements ConsultController {

  private static final Logger logger = LoggerFactory.getLogger(ConsultControllerImpl.class);

  @Autowired
  GetService getService;

  @Autowired
  MiscService miscService;

  @Override
  public ConsultTextResponse displayLegiPart(@RequestBody LegiConsultRequest legiConsultRequest) {
    logger.debug("Consulting legi part : {} at date {} with suggest condition {}", legiConsultRequest.getTextId(),
      legiConsultRequest.getDate(), legiConsultRequest.isFromSuggest());
    ConsultTextResponse text = getService.getLegiPartText(legiConsultRequest);

    text.setDereferenced(getService.shouldBeDereferenced(text.getCid()));

    logger.debug("ConsultTextResponse d'id {} extrait", text.getId());

    return text;
  }

  @Override
  public ConsultTextResponse displayLawDecree(
    @RequestBody LawDecreeConsultRequest lawDecreeConsultRequest) {
    logger.debug("Consulting lawDecree text : {} at date {}", lawDecreeConsultRequest.getTextId(),
      lawDecreeConsultRequest.getDate());

    ConsultTextResponse text = getService.getLawDecreeText(lawDecreeConsultRequest);
    text.setDereferenced(getService.shouldBeDereferenced(text.getCid()));

    return text;
  }

  @Override
  public ConsultJorfResponse displayJorf(@RequestBody JorfConsultRequest jorfConsultRequest) {
    logger.debug("Consulting jorf text : {}", jorfConsultRequest.getTextCid());
    ConsultJorfResponse response = getService.getJorf(jorfConsultRequest);
    response.setDereferenced(getService.shouldBeDereferenced(response.getCid()));
    response.setHasLoda(getService.getLodaForJorf(jorfConsultRequest));
    logger.debug("response : "+response);
    return response;
  }

  @Override
  public ConsultTextResponse displayCode(@RequestBody CodeConsultRequest codeConsultRequest) {
    logger.debug("Consulting code text : {} at date {}", codeConsultRequest.getTextId(), codeConsultRequest.getDate());
    ConsultTextResponse text = getService.getCode(codeConsultRequest);
    text.setDereferenced(getService.shouldBeDereferenced(text.getCid()));

    return text;
  }

  @Override
  @Deprecated
  public ConsultTextResponse displayCodeTableOfContents(
    @RequestBody CodeConsultRequest codeConsultRequest) {
    logger.debug("Consulting code table of contents : {} at date {}", codeConsultRequest.getTextId(), codeConsultRequest.getDate());
    LegiSommaireConsultRequest legiSommaireConsultRequest = new LegiSommaireConsultRequest(
      codeConsultRequest.getTextId(),
      codeConsultRequest.getDate(),
      "CODE"
    );
    return displayTextTableOfContents(legiSommaireConsultRequest);
  }

  @Override
  public ConsultTextResponse displayTextTableOfContents(
    @RequestBody LegiSommaireConsultRequest sommaireRequest) {
    logger.debug("Consulting text table of contents : {} at date {}", sommaireRequest.getTextId(), sommaireRequest.getDate());
    ConsultTextResponse text = getService.getTextTableOfContents(sommaireRequest);
    text.setDereferenced(getService.shouldBeDereferenced(text.getCid()));
    return text;
  }

  @Override
  public RelatedLinksArticleResponse displayRelatedLinksArticle(
    @RequestBody RelatedLinksArticleRequest relatedLinksArticleRequest) {
    logger.debug("Consulting article related links : {}", relatedLinksArticleRequest.getArticleId());
    return getService.getRelatedLinksArticle(relatedLinksArticleRequest);
  }

  @Override
  public ServicePublicLinksArticleResponse displayServicePublicLinksArticle(
    @RequestBody ServicePublicLinksArticleRequest servicePublicLinksArticleRequest) {
    logger.debug("Consulting article's service public links for : {}", servicePublicLinksArticleRequest.getArticleCid());
    return getService.getServicePublicLinksArticle(servicePublicLinksArticleRequest);
  }

  @Override
  public List<String> hasServicePublicLinksArticle(@RequestBody List<String> articleListRequest) {
    logger.debug("determine if has service public links for article(s) : {}", articleListRequest);
    return getService.hasServicePublicLinksArticle(articleListRequest);
  }

  @Override
  public SectionsRevisionArticleResponse displayConcordanceLinksArticle(@RequestBody ConcordanceLinksRequest concordanceLinksRequest) {
    logger.debug("Consulting article concordance links : {} ",
      concordanceLinksRequest.getArticleId());
    return getService.getConcordanceLinksArticle(concordanceLinksRequest);
  }

  @Override
  public SectionsRevisionArticleResponse displaySameNumArticle(@RequestBody SameNumArticleRequest sameNumArticleRequest) {
    logger.debug("Consulting same num articles : {} {} for text {}",
      sameNumArticleRequest.getArticleCid(), sameNumArticleRequest.getArticleNum(),
      sameNumArticleRequest.getTextCid());
    return getService.getSameNumArticle(sameNumArticleRequest);
  }

  @Override
  public ConsultJorfResponse displayJorfPart(@RequestBody JorfConsultRequest request) {
    logger.debug("Consulting jorf part : {} ", request.getTextCid());
    ConsultJorfResponse response = getService.getJorfPart(request);
    response.setDereferenced(getService.shouldBeDereferenced(response.getCid()));
    return response;
  }

  @Override
  public GetJosResponse displayJorfCont(@RequestBody JorfContConsultRequest request) {
    // TODO - code métier à reporter dans les services
    logger.debug("Consulting jorf cont part : start {} > end {} - num {} - id {}",
      request.getStart(), request.getEnd(), request.getNum(), request.getId());
    GetJosResponse response;
    if (request.hasAtrtibuteNonNull()) {
      Date startDate = LegifranceDateUtils.asDate("1869-01-01");
      Date endDate;
      if (request.getStart() != null) {
        request.getStart().checkValidity();
        Integer year = request.getStart().getYear() != null ? request.getStart().getYear() : 0;
        Integer month = request.getStart().getMonth() != null ? request.getStart().getMonth()
          : 1;
        Integer day = request.getStart().getDayOfMonth() != null
          ? request.getStart().getDayOfMonth()
          : 1;
        startDate = LegifranceDateUtils.asDate(year + "-" + month + "-" + day);
      }
      if (request.getEnd() != null) {
        request.getEnd().checkValidity();
        Integer year = request.getEnd().getYear() != null ? request.getEnd().getYear() : 2999;
        Integer month = request.getEnd().getMonth() != null ? request.getEnd().getMonth() : 12;
        Integer day = request.getEnd().getDayOfMonth() != null
          ? request.getEnd().getDayOfMonth()
          : 0;

        if (day == 0) {
          endDate = LegifranceDateUtils.asDate(year + "-" + month, "yyyy-MM");
          Calendar cal = Calendar.getInstance();
          cal.setTime(endDate);
          day = cal.getActualMaximum(Calendar.DAY_OF_MONTH);
        }
        endDate = LegifranceDateUtils.asDate(year + "-" + month + "-" + day);

      }
      response = getService.getJos(request);

      List<Date> lstDatesWithoutJo = new ArrayList<>();
      if (response.getTotalNbResult() > 0) {
        //TODO  WIP JLE => cette fonction permet d'utiliser le cache, cela évitera le calcul systématique s'il n'y a de nouveaux JOs.
        lstDatesWithoutJo = ((DatesWithNoJoResponse) miscService.getDatesWithoutJo()).getLstDateDisabled();
        // lstDatesWithoutJo = ((DatesWithNoJoResponse) miscService.getDatesWithoutJo(startDate,
        //         endDate, Boolean.FALSE)).getLstDateDisabled();
      }
      LocalDateTime start = request.computeStartDate();
      LocalDateTime end = request.computeEndDate().isAfter(LocalDateTime.now())
        ? LocalDateTime.now()
        : request.computeEndDate();

      long nbDays = Duration.between(start, end.plusDays(1)).toDays();

      //[Mantis-12845] Recherche de JO : incohérences en fonction du nombre de résultats demandés
      if(nbDays>1 && nbDays<response.getItems().size()) {
        nbDays = response.getItems().size();
      }

      if (nbDays > 1) {
        // Pour chaque jour où on sait qu'on n'a pas de JO on retire un jour
        for (Date dateNoJo : lstDatesWithoutJo) {
          LocalDateTime dateTimeNoJo = dateNoJo.toInstant().atZone(ZoneId.systemDefault())
            .toLocalDateTime();
          if ((start.isBefore(dateTimeNoJo) || start.equals(dateTimeNoJo))
            && end.isAfter(dateTimeNoJo)) {
            nbDays--;
          }
        }
      }

      if (response.getItems().isEmpty()) {
        response.setTotalNbResult(0);
      } else {
        response.setTotalNbResult(nbDays);
      }
    } else {
      response = getService.getLastJorfCont();
    }

    return response;
  }

  @Override
  public GetJorfContResponse getLastNJo(@RequestBody LastNElementRequest request) {
    return getService.getLastNJorfCont(request);
  }

  @Override
  public ConsultJuriTextResponse displayJuri(@RequestBody JuriConsultRequest request) {
    logger.debug("Consulting juri text : {}", request.getTextId());
    ConsultJuriTextResponse text = getService.getJuriText(request);
    text.setDereferenced(getService.shouldBeDereferenced(text.getText().getId()));

    return text;
  }

  @Override
  public GetListPlanClassementJuriResponse displayJuriPlanClassement(@RequestBody JuriPlanClassementRequest request) {
    logger.debug("Consulting juri Plan de classement : {}", request);
    GetListPlanClassementJuriResponse planClassement = getService.getPlanDeClassement(request);

    return planClassement;
  }

  @Override
  public ConsultCnilTextResponse displayCnil(@RequestBody CnilConsultRequest request) {
    logger.debug("Consulting cnil text : {}", request.getTextId());
    ConsultCnilTextResponse text = getService.getCnilText(request);
    text.setDereferenced(getService.shouldBeDereferenced(text.getText().getId()));

    return text;
  }

  @Override
  public GetArticleResponse getArticle(@RequestBody ArticleRequest articleRequest) {
    logger.debug("Get article : {}", articleRequest.getId());
    GetArticleResponse response = getService.getArticle(articleRequest.getId());

    if (response.getArticle() != null && response.getArticle().getTextTitles() != null
      && !response.getArticle().getTextTitles().isEmpty()) {
      response.setDereferenced(getService.shouldBeDereferenced(response.getArticle().getTextTitles().getFirst().getCid()));
    }

    return response;
  }

  @Override
  public GetTableResponse getTables(@RequestBody TableRequest request) {
    logger.debug("Get tables for year {}-{}", request.getStartYear(), request.getEndYear());
    return getService.getTables(request.getStartYear(), request.getEndYear());
  }

  @Override

  public ConsultDossierLegislatifResponse displayDossierLegislatif(
    @RequestBody DossierLegislatifRequest request) {
    logger.debug("Get dossier legislatif : {}", request.getId());
    ConsultDossierLegislatifResponse text = getService.getDossierLegislatif(request.getId());

    if(text.getDossierLegislatif()!=null) {
      text.setDereferenced(getService.shouldBeDereferenced(text.getDossierLegislatif().getId()));
    }


    return text;
  }

  @Override
  public GetListArticleResponse getArticleByCid(@RequestBody ArticleCidRequest request) {
    logger.debug("Get article by cid : {}", request.getCid());
    return getService.getArticlByCid(request.getCid());
  }

  @Override
  public GetListSectionResponse getSectionByCid(@RequestBody SectionCidRequest request) {
    logger.debug("Get section by cid : {}", request.getCid());
    return getService.getSectionByCid(request.getCid());
  }

  @Override
  public ConsultCirculaireResponse displayCirculaire(
    @RequestBody CirculaireConsultRequest request) {
    logger.debug("Consulting circulaire : {}", request.getId());
    ConsultCirculaireResponse text = getService.getCirculaire(request);
    text.setDereferenced(getService.shouldBeDereferenced(text.getCirculaire().getId()));

    return text;
  }

  @Override
  public ConsultKaliContResponse displayKaliCont(@RequestBody KaliContConsultRequest request) {

    return getService.getKaliContById(request.getId(),request.getSearchedString());
  }

  @Override
  public ConsultKaliTextResponse displayKaliText(@RequestBody KaliTextConsultRequest request) {

    ConsultKaliTextResponse text = getService.getKaliTextById(request.getId(),request.getSearchedString());
    text.setDereferenced(getService.shouldBeDereferenced(text.getId()));

    return text;
  }

  @Override
  public ConsultKaliContResponse displayKaliContByIdcc(
    @RequestBody KaliContConsultRequest request) {

    return getService.getKaliContByIdcc(request.getId());
  }

  @Override
  public ConsultKaliTextResponse displayKaliArticle(@RequestBody KaliTextConsultRequest request) {

    ConsultKaliTextResponse text = getService.getKaliTextByArticleId(request.getId(),request.getSearchedString());
    text.setDereferenced(getService.shouldBeDereferenced(text.getId()));

    return text;
  }

  @Override
  public ConsultKaliTextResponse displayKaliSection(@RequestBody KaliTextConsultRequest request) {

    ConsultKaliTextResponse text = null;
    try {
      text = getService.getKaliTextBySectionId(request.getId(),request.getSearchedString());
      if (text == null || StringUtils.isEmpty(text.getCid())) {
        //Si on ne trouve pas la section par ID on recherche par cid
        text = getService.getKaliTextBySectionCid(request.getId());
        if (text == null || StringUtils.isEmpty(text.getCid())) {
          //L'ID renseigné n'est pas forcement renseigné dans CID, donc faut récuperer le CID de la section
          Section sectionVersion =getVersionSection(null, request.getId());
          text = getService.getKaliTextBySectionCid(sectionVersion.getCid());
        }
      }

      if(text!=null) {
        text.setDereferenced(getService.shouldBeDereferenced(text.getId()));
      }
    }catch(Exception e){}

    return text;
  }

  @Override
  public ConsultAccoResponse displayAcco(@RequestBody AccoConsultRequest request) {
    logger.debug("Consulting accord : {}", request.getId());
    ConsultAccoResponse text = getService.getAcco(request);
    text.setDereferenced(getService.shouldBeDereferenced(text.getAcco().getId()));

    return text;
  }

  @Override
  public ConsultJorfResponse getJoCidWithEliOrAlias(@RequestBody JorfConsultWithIdEliAliasRequest jorfConsultWithIdEliAliasRequest) {
    logger.debug("Consulting JO with idEli or idEdiAlias : {}", jorfConsultWithIdEliAliasRequest.getIdEliOrAlias());
    ConsultJorfResponse response = getService.getJoWithEliOrAlias(jorfConsultWithIdEliAliasRequest);
    response.setDereferenced(getService.shouldBeDereferenced(response.getCid()));
    return response;
  }

  @Override
  public GetArticleResponse getArticleWithIdEliOrAlias(@RequestBody ArticleIdEliOrAliasRequest request) {
    logger.debug("Consulting an article with idEli or idEdiAlias : {}", request.getIdEliOrAlias());
    return this.getService.getArticleWithIdEliOrAlias(request);
  }

  @Override
  public ConsultDebatResponse displayDebat(@RequestBody DebatParlementaireConsultRequest request) {
    logger.debug("Consultation du débat parlementaire nommé {}.", request.getId());
    ConsultDebatResponse text = getService.getDebat(request);
    text.setDereferenced(getService.shouldBeDereferenced(text.getDebat().getId()));
    return text;
  }

  @Override
  public ConsultJorfResponse getJoWithNor(@RequestBody JorfConsultWithNorRequest request) {
    logger.debug("Consultation d'un JO ayant un nor de valeur {}", request.getNor());
    ConsultJorfResponse response = this.getService.getJoWithNor(request);
    return response;
  }

  @Override
  public ConsultTextResponse getCodeWithAncienId(@RequestBody CodeConsultWithAncienId request) {
    logger.debug("Consultation d'un Code ayant un ancien ID de valeur {}", request.getAncienId());
    ConsultTextResponse response = this.getService.getCodeWithAncienId(request);
    return response;
  }

  @Override
  public ConsultJuriTextResponse getJuriWithAncienId(@RequestBody JuriConsultWithAncienId request) {
    logger.debug("Consultation d'un texte du fond juri ayant un ancien ID de valeur {}", request.getAncienId());
    ConsultJuriTextResponse response = this.getService.getJuriWithAncienId(request);
    return response;
  }

  @Override
  public ConsultCnilTextResponse getCnilWithAncienId(@RequestBody CnilConsultWithAncienId request) {
    logger.debug("Consultation d'un texte du fond CNIL ayant un ancien ID de valeur {}", request.getAncienId());
    ConsultCnilTextResponse response = this.getService.getCnilWithAncienId(request);
    return response;
  }

  @Override
  public GetArticleResponse getArticleWithIdAndNum(@RequestBody ArticleConsultWithIdAndNum request) {
    logger.debug("Consultation d'un article avec l'id {} et le numéro {}.", request.getId(), request.getNum());
    GetArticleResponse response = this.getService.getArticleWithIdAndNum(request);
    return response;
  }

  @Override
  public ConsultBoccResponse getBoccTextPdfMetadata(@RequestBody BoccConsultRequest request) {
    logger.debug("Récupération des métadonnées relatives au PDF lié au BOCC d'id {}", request.getId());
    return this.getService.getBoccTextPdfMetadata(request);
  }

  /**
   * Cette methode permet de recuperer les informations d'une section
   * @param dateTexte
   * @param idArticle
   * @return
   */
  private Section getVersionSection(String dateTexte, String idArticle) {
    GetListSectionResponse listSection = getService.getSectionByCid(idArticle);
    Section sectionVersion = (listSection!=null && !listSection.getListSection().isEmpty())? LegifranceVersionUtil.getSectionVersion(listSection.getListSection(), dateTexte, idArticle):null;
    return sectionVersion;
  }

}
