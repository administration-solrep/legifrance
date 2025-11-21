/**
 *
 */
package fr.gouv.lf.www.consult.kali.service;

import java.util.List;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import fr.gouv.lf.commons.impl.model.article.Article;
import fr.gouv.lf.engine.api.model.request.consult.ArticleCidRequest;
import fr.gouv.lf.engine.api.model.request.consult.ArticleRequest;
import fr.gouv.lf.engine.api.model.request.consult.KaliContConsultRequest;
import fr.gouv.lf.engine.api.model.request.consult.KaliTextConsultRequest;
import fr.gouv.lf.engine.api.model.response.consult.ConsultKaliContResponse;
import fr.gouv.lf.engine.api.model.response.consult.ConsultKaliTextResponse;
import fr.gouv.lf.engine.api.model.response.consult.GetArticleResponse;
import fr.gouv.lf.engine.api.model.response.consult.GetListArticleResponse;
import fr.gouv.lf.www.consult.kali.dto.KaliArticleDTO;
import fr.gouv.lf.www.consult.kali.dto.KaliContDTO;
import fr.gouv.lf.www.consult.kali.dto.KaliFactory;
import fr.gouv.lf.www.consult.kali.dto.KaliSectionDTO;
import fr.gouv.lf.www.consult.kali.dto.KaliTextDTO;
import fr.gouv.lf.www.consult.kali.repository.KaliConsultRepository;
import fr.gouv.lf.www.consult.legi.dto.LienModificationDTO;
import fr.gouv.lf.www.consult.legi.dto.SectionDTO;
import fr.gouv.lf.www.consult.legi.dto.SubPartDTO;

@Service
public class KaliConsultServiceImpl implements KaliConsultService {

  private static final Logger LOGGER = LoggerFactory.getLogger(KaliConsultServiceImpl.class);

  @Autowired
  private KaliConsultRepository consultRepo;

  @Value("${server.externalUrl:http://localhost:8080}")
  private String externalUrl;
  @Value("${tomcat.vms.list}")
  private String tomcatVmsList;


  @Override
  public KaliContDTO displayConteneur(KaliContConsultRequest request) {
    ConsultKaliContResponse engineText = consultRepo.displayConteneur(request);

    return KaliFactory.buildContDtoFromResponse(engineText);
  }

  @Override
  public KaliTextDTO displayTextById(KaliTextConsultRequest request) {
    ConsultKaliTextResponse engineText = consultRepo.displayTextById(request);

    KaliTextDTO kaliText = KaliFactory.buildTextDTO(engineText);

    // [Mantis - 12294] Formatage du libellé des articles de kali
    // Update : [Mantis-13258] Ne plus afficher les liens de modifications des articles dans son contexte
    // setLibelleOfArticleKali(kaliText.getLstSubParts());

    return kaliText;
  }

  @Override
  public KaliContDTO displayConteneurByIdcc(KaliContConsultRequest request) {
    ConsultKaliContResponse engineText = consultRepo.displayConteneurByIdcc(request);

    return KaliFactory.buildContDtoFromResponse(engineText);
  }

  @Override
  public KaliTextDTO displayTextBySectionId(KaliTextConsultRequest request) {
    ConsultKaliTextResponse engineText = consultRepo.displayTextBySectionId(request);

    KaliTextDTO kaliText =  KaliFactory.buildTextDTO(engineText);

    // [Mantis - 12294] Formatage du libellé des articles de kali
    // Update : [Mantis-13258] Ne plus afficher les liens de modifications des articles dans son contexte
    // setLibelleOfArticleKali(kaliText.getLstSubParts());

    return kaliText;
  }

  @Override
  public KaliTextDTO displayTextByArticleId(KaliTextConsultRequest request) {
    ConsultKaliTextResponse engineText = consultRepo.displayTextByArticleId(request);

    KaliTextDTO kaliText =  KaliFactory.buildTextDTO(engineText);

    // [Mantis - 12294] Formatage du libellé des articles de kali
    // Update : [Mantis-13258] Ne plus afficher les liens de modifications des articles dans son contexte
    // setLibelleOfArticleKali(kaliText.getLstSubParts());

    return kaliText;
  }

  @Override
  public KaliSectionDTO getSectionFromKaliAndMarqueNoeuds(KaliContDTO contDto, String id, boolean isAbrogated, String numRenvoi) {

    return getSectionFromListSectionById(contDto.getSections(), id, isAbrogated, numRenvoi);
  }

  private KaliSectionDTO getSectionFromListSectionById(List<KaliSectionDTO> lstSection, String id, boolean isAbrogated, String numRenvoi) {
    int i =0;
    String renvoi = StringUtils.isNotEmpty(numRenvoi)?" "+numRenvoi:"";

    for (KaliSectionDTO sectionCourante : lstSection) {

      if (id.equals(sectionCourante.getId()) || findArticleIdInSubPart(sectionCourante.getArticles(), id)) {
        // [ALM-512][Mantis-12742] selectionner la bonne section au niveau du sommaire !
        if(sectionCourante.isAbrogated() && !isAbrogated) {
          if(lstSection.get(i+1)!=null && StringUtils.isNotEmpty(lstSection.get(i+1).getId())
              && (lstSection.get(i+1).getId().equals(id) || findArticleIdInSubPart(lstSection.get(i+1).getArticles(), id))) {
            lstSection.get(i+1).setNoeudCheminSommaire(true);
            lstSection.get(i+1).setCurrentlySelected(true);
            lstSection.get(i+1).setTitle(lstSection.get(i+1).getTitle() + renvoi);
            return lstSection.get(i+1);
          }
        }

        sectionCourante.setNoeudCheminSommaire(true);
        sectionCourante.setCurrentlySelected(true);
        sectionCourante.setTitle(sectionCourante.getTitle() + renvoi);

        return sectionCourante;
      }
      KaliSectionDTO section = getSectionFromListSectionById(sectionCourante.getSections(), id, isAbrogated, numRenvoi);
      if (section != null) {
        sectionCourante.setNoeudCheminSommaire(true);
        return section;
      }
      i++;
    }

    return null;
  }

  private Boolean findArticleIdInSubPart(List<KaliArticleDTO> lstSubParts, String id) {

    for (KaliArticleDTO elementCourant : lstSubParts) {
      if (elementCourant.getId().equals(id)) {
        return true;
      }
    }

    return false;
  }


  /**
   * [Mantis - 12294] Méthode qui Formate le libellé des articles de kali.
   *
   * @param kaliTextSubPart SubPartDTO
   * @return set les libelle
   * @throws
   */
  public void setLibelleOfArticleKali(List<SubPartDTO> kaliTextSubPart) {
        // On parcourt une seconde fois pour mapper les données
        for (SubPartDTO subPart : kaliTextSubPart) {
          if(subPart.isSection()) {
            setLibelleOfArticleKali(((SectionDTO) subPart).getLstSubParts());
          }else if(subPart.isArticle()) {
            KaliArticleDTO articleDTO = (KaliArticleDTO) subPart;

                for(LienModificationDTO lienModif: articleDTO.getLstLiensModifPar()) {
                  String idLien = lienModif.getArticleId();

                  // On filtre sur les articles qui ont un type modifie
                  if(StringUtils.isNotEmpty(idLien) && lienModif.getModifType().equalsIgnoreCase("Modifié par")) {
                    KaliTextConsultRequest request2 = new KaliTextConsultRequest(idLien);
                    KaliTextDTO kaliText2 = displayTextByArticleId(request2);
                    if(kaliText2!=null && StringUtils.isNotEmpty(kaliText2.getTitle())) {
                      String title = kaliText2.getTitle().split("relatif")[0];
                      title = title.split("portant")[0];
                      title = title.split("modifiant")[0];
                      String titreFormate =  title+ " - art. " + lienModif.getArticleNum();
                      lienModif.setLinkTitle(titreFormate);
                    }
                  }
                }
          }
        }
  }

  public List<LienModificationDTO> setLibelleOfModifyLink(List<LienModificationDTO> lienModificationsPar) {
    // On parcourt une seconde fois pour mapper les données
    if(!lienModificationsPar.isEmpty()) {
      for(LienModificationDTO lienModif: lienModificationsPar) {
        String idLien = lienModif.getArticleId();

        // On filtre sur les articles qui ont un type modifie
        if(StringUtils.isNotEmpty(idLien) && lienModif.getModifType().equalsIgnoreCase("Modifié par")) {
          KaliTextConsultRequest request2 = new KaliTextConsultRequest(idLien);
          KaliTextDTO kaliText2 = displayTextByArticleId(request2);
          if(kaliText2!=null && StringUtils.isNotEmpty(kaliText2.getTitle())) {
            String title = kaliText2.getTitle().split("relatif")[0];
            title = title.split("portant")[0];
            title = title.split("modifiant")[0];
            String titreFormate =  title+ " - art. " + lienModif.getArticleNum();
            lienModif.setLinkTitle(titreFormate);
          }
        }
      }
    }
    return null;
  }

  @Override
  public Article getArticleDetail(String articleId) {
      ArticleRequest request = new ArticleRequest();
      request.setId(articleId);
      GetArticleResponse response = consultRepo.getArticle(request);
      return response.getArticle();
  }

  @Override
  public List<Article> getArticleByCid(String articleCid) {
      ArticleCidRequest request = new ArticleCidRequest();
      request.setCid(articleCid);
      GetListArticleResponse response = consultRepo.getArticleByCid(request);
      return response.getListArticle();
  }

}
