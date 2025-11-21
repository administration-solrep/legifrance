/**
 *
 */
package fr.gouv.lf.www.consult.legi.service;

import java.util.*;

import fr.gouv.lf.commons.impl.model.article.Article;
import fr.gouv.lf.commons.impl.model.article.ArticleVersion;
import fr.gouv.lf.commons.impl.model.article.Section;
import fr.gouv.lf.engine.api.model.request.consult.CodeConsultRequest;
import fr.gouv.lf.engine.api.model.request.consult.LawDecreeConsultRequest;
import fr.gouv.lf.engine.api.model.request.consult.LegiConsultRequest;
import fr.gouv.lf.engine.api.model.request.consult.LegiSommaireConsultRequest;
import fr.gouv.lf.engine.api.model.response.consult.GetArticleResponse;
import fr.gouv.lf.www.consult.legi.dto.*;

public interface ConsultService {

  TextDTO displayLawDecree(LawDecreeConsultRequest request);

  TextDTO displayCode(CodeConsultRequest codeConsultRequest);

  Optional<TextDTO> displayTextTableOfContents(LegiSommaireConsultRequest legiSommaireConsultRequest);

  TextDTO displayTextById(LegiConsultRequest request);

  SectionDTO getSectionFromCodesAndMarqueNoeudsChemin(TextDTO code, String sctId);

  SectionDTO getSectionByIdElement(TextDTO code, String elementId);

  SectionDTO getSectionByCidElement(TextDTO code, String elementId);

  ChronolegiDTO getChronoLegiText(String txtCid);

  ChronolegiDTO getChronoLegiText(String txtCid, Integer startYear, Integer endYear, Date dateConsult);

  boolean hasChronoLegiText(String txtCid);

  ChronolegiDTO getChronoLegiArticle(String txtCid, String elementCid);

  ChronolegiDTO getChronoLegiSection(String txtCid, String elementCid);

  RevisionsArticleDTO getRevisionsArticle(String txtCid, String articleCid, String articleId,
        String articleNum, Date date, Boolean loadAll);

  LiensRelatifsArticleDTO getRelatedLinksArticle(String articleId);

  LiensServicePublicArticleDTO getServicePublicLinksArticle(String cid, String fond);

  List<String> hasServicePublicLinksArticle(List<String> articleCid);

  List<String> getArboCidsFromActiveNode(List<SubPartDTO> lstSubParts, List<String> lstCids);

  HashMap<String, List<String>> getArboChildsFromActiveNode(List<SubPartDTO> lstSubParts, List<String> lstCids, HashMap<String, List<String>> mapChilds);

  SectionDTO setComporteLiensServicePublic(SectionDTO elementCourant, List<String> response, boolean isFullMatchArticles);

  NearestVersionDTO getNearestVersion(String txtCid, String sctId, Date date);

  int getNombreVersionsArticle(String idArticle);

  Article getArticleDetail(String articleId);

  List<Article> getArticleByCid(String articleCid);

  List<Section> getSectionByCid(String sectionCid);

  SectionDTO getActiveSectionFromCodesAndMarqueNoeudsChemin(TextDTO code);

  /***
   * Permet de récupérer la section suivante à la currentSection dans la liste de section contenue dans code
   * @param code
   * @param currentSection
   * @return
   */
  SectionDTO getNextSectionFromCodesAndMarqueNoeudsChemin(TextDTO code, SectionDTO currentSection);

  /***
   * Permet de récupérer la section précédente à la currentSection dans la liste de section contenue dans code
   * @param code
   * @param currentSection
   * @return
   */
  SectionDTO getPrevSectionFromCodesAndMarqueNoeudsChemin(TextDTO code, SectionDTO currentSection);

  GetArticleResponse getArticleWithIdEliOrAlias(String idEliOrAlias);


  /**
   * Méthode qui retourne un textDTO code à partir de son ancien ID
   * @param ancienId
   * @return
   */
  public TextDTO getCodeByAncienId(String ancienId);

  /**
   * Méthode qui retourne un Article DTO à partir de l'id de son code et son num
   * @param id
   * @param num
   * @return
   */
  public ArticleDTO getArticleByIdAndNum(String id, String num);

  public List<ArticleVersion> getCanonicalArticleVersion(String articleId);

  public CanonicalVersionDTO getCanonicalVersion(String txtCid, String sctId, Date date);
}
