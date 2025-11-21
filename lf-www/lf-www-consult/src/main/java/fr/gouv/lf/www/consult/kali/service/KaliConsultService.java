/**
 *
 */
package fr.gouv.lf.www.consult.kali.service;

import fr.gouv.lf.commons.impl.model.article.Article;
import fr.gouv.lf.engine.api.model.request.consult.KaliContConsultRequest;
import fr.gouv.lf.engine.api.model.request.consult.KaliTextConsultRequest;
import fr.gouv.lf.www.consult.kali.dto.KaliContDTO;
import fr.gouv.lf.www.consult.kali.dto.KaliSectionDTO;
import fr.gouv.lf.www.consult.kali.dto.KaliTextDTO;
import fr.gouv.lf.www.consult.legi.dto.LienModificationDTO;

import java.util.List;


public interface KaliConsultService {

  KaliContDTO displayConteneur(KaliContConsultRequest request);

  KaliContDTO displayConteneurByIdcc(KaliContConsultRequest request);

  KaliTextDTO displayTextById(KaliTextConsultRequest request);

  KaliTextDTO displayTextBySectionId(KaliTextConsultRequest request);

  KaliTextDTO displayTextByArticleId(KaliTextConsultRequest request);

  KaliSectionDTO getSectionFromKaliAndMarqueNoeuds(KaliContDTO contDto, String id, boolean isAbrogated, String numRenvoi);

  List<Article> getArticleByCid(String articleCid);

  Article getArticleDetail(String articleId);

  List<LienModificationDTO> setLibelleOfModifyLink(List<LienModificationDTO> lienModificationsPar);

}
