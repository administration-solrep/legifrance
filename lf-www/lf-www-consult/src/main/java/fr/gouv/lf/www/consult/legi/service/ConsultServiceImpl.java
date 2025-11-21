/**
 *
 */
package fr.gouv.lf.www.consult.legi.service;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.model.chrono.dto.LienServicePublicDTO;
import fr.gouv.lf.engine.api.model.request.consult.*;
import fr.gouv.lf.www.consult.legi.dto.*;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.google.common.collect.ImmutableList;

import fr.gouv.lf.commons.core.enums.ModificationType;
import fr.gouv.lf.commons.impl.model.article.Article;
import fr.gouv.lf.commons.impl.model.article.ArticleVersion;
import fr.gouv.lf.commons.impl.model.article.Section;
import fr.gouv.lf.engine.api.model.request.chrono.ChronoLegiArticleRequest;
import fr.gouv.lf.engine.api.model.request.chrono.ChronoLegiTextRequest;
import fr.gouv.lf.engine.api.model.request.search.SearchCanonicalVersionRequest;
import fr.gouv.lf.engine.api.model.request.search.SearchNearestVersionRequest;
import fr.gouv.lf.engine.api.model.response.chrono.ChronolegiResponse;
import fr.gouv.lf.engine.api.model.response.chrono.HasChronolegiResponse;
import fr.gouv.lf.engine.api.model.response.consult.ConsultArticle;
import fr.gouv.lf.engine.api.model.response.consult.ConsultTextResponse;
import fr.gouv.lf.engine.api.model.response.consult.GetArticleResponse;
import fr.gouv.lf.engine.api.model.response.consult.GetListArticleResponse;
import fr.gouv.lf.engine.api.model.response.consult.GetListSectionResponse;
import fr.gouv.lf.engine.api.model.response.consult.RelatedLinksArticleResponse;
import fr.gouv.lf.engine.api.model.response.consult.ServicePublicLinksArticleResponse;
import fr.gouv.lf.engine.api.model.response.consult.SectionsRevisionArticleResponse;
import fr.gouv.lf.engine.api.model.response.search.SearchCanonicalArticleVersionResponse;
import fr.gouv.lf.engine.api.model.response.search.SearchCanonicalVersionResponse;
import fr.gouv.lf.engine.api.model.response.search.SearchNearestVersionResponse;
import fr.gouv.lf.www.consult.legi.repository.ConsultRepository;

@Service
public class ConsultServiceImpl implements ConsultService {

  @Autowired
  private ConsultRepository consultRepo;

  @Autowired
  private ChronoLegiFactory chronoFactory;

  @Value("${server.externalUrl:http://localhost:8080}")
  private String externalUrl;

  @Override
  public TextDTO displayLawDecree(LawDecreeConsultRequest request) {
      ConsultTextResponse engineText = consultRepo.displayLawDecree(request);

      return LODAFactory.buildTextDTO(engineText, externalUrl);
  }

  @Override
  public TextDTO displayCode(CodeConsultRequest codeConsultRequest) {
      ConsultTextResponse engineText = consultRepo.displayCode(codeConsultRequest);

      return LODAFactory.buildTextDTO(engineText, externalUrl);
  }

    @Override
    public Optional<TextDTO> displayTextTableOfContents(LegiSommaireConsultRequest legiSommaireConsultRequest){
        try {
            ConsultTextResponse engineText = consultRepo.displayTextTableOfContents(legiSommaireConsultRequest);
            return Optional.of(LODAFactory.buildTextDTO(engineText, externalUrl));
        }catch (RuntimeException e){
            return Optional.empty();
        }
    }

    @Override
  public SectionDTO getSectionFromCodesAndMarqueNoeudsChemin(TextDTO code, String sctId) {
      return getSectionFromSubPartById(code.getLstSubParts(), sctId, new LinkedHashSet<String>(Collections.singleton(code.getCid())));

  }

  @Override
  public SectionDTO getActiveSectionFromCodesAndMarqueNoeudsChemin(TextDTO code) {
      return marqueCheminSommaireForActiveNode(code.getLstSubParts(), new LinkedHashSet<String>(Collections.singleton(code.getCid())));
  }

  public SectionDTO getNextSectionFromCodesAndMarqueNoeudsChemin(TextDTO code, SectionDTO currentSection) {
    List<SubPartDTO> listSections = code.getLstSubParts();
    SectionDTO nextSection = listSections.indexOf(currentSection) != listSections.size() - 1 ? (SectionDTO) listSections.get(listSections.indexOf(currentSection) + 1) : null;

    return nextSection;
  }

  public SectionDTO getPrevSectionFromCodesAndMarqueNoeudsChemin(TextDTO code, SectionDTO currentSection) {
    List<SubPartDTO> listSections = code.getLstSubParts();
    SectionDTO prevSection = listSections.indexOf(currentSection) > 0 ? (SectionDTO) listSections.get(listSections.indexOf(currentSection) - 1) : null;

    return prevSection;
  }

  private SectionDTO getSectionFromSubPartById(List<SubPartDTO> lstSubParts, String id, Set<String> lstCids) {

      for (SubPartDTO elementCourant : lstSubParts) {
        if (isSubPartSection(elementCourant)) {
            Set<String> newList = new LinkedHashSet<>();
            newList.addAll(lstCids);
            newList.add(elementCourant.getCid());
            SectionDTO sectionCourante = (SectionDTO) elementCourant;
            sectionCourante.getCidsArboSection().addAll(newList);
            if (id.equals(sectionCourante.getId())
                  || findArticleIdInSubPart(sectionCourante.getLstSubParts(), id)) {
              sectionCourante.setNoeudCheminSommaire(true);
              sectionCourante.setCurrentlySelected(true);
              return sectionCourante;
            }
            SectionDTO section = getSectionFromSubPartById(sectionCourante.getLstSubParts(), id, newList);
            if (section != null) {
              sectionCourante.setNoeudCheminSommaire(true);
              return section;
            }
        }
      }

      return null;
  }

  private SectionDTO marqueCheminSommaireForActiveNode(List<SubPartDTO> lstSubParts, Set<String> lstCids) {
      for (SubPartDTO elementCourant : lstSubParts) {
        if (isSubPartSection(elementCourant)) {
            Set<String> newList = new LinkedHashSet<>();
            newList.addAll(lstCids);
            newList.add(elementCourant.getCid());
            SectionDTO sectionCourante = (SectionDTO) elementCourant;
            sectionCourante.getCidsArboSection().addAll(newList);
            if(sectionCourante.isCurrentlySelected()) {
              sectionCourante.setNoeudCheminSommaire(true);
              return sectionCourante;
            }
            SectionDTO section = marqueCheminSommaireForActiveNode(sectionCourante.getLstSubParts(), newList);
            if (section != null) {
              sectionCourante.setNoeudCheminSommaire(true);
              return section;
            }
        }
      }
      return null;
  }

  private Boolean findArticleIdInSubPart(List<SubPartDTO> lstSubParts, String id) {

      for (SubPartDTO elementCourant : lstSubParts) {
        if ((elementCourant instanceof ArticleDTO) && elementCourant.getId().equals(id)) {
            return true;
        }
      }

      return false;
  }

  private Boolean findArticleCidInSubPart(List<SubPartDTO> lstSubParts, String cid) {

      for (SubPartDTO elementCourant : lstSubParts) {
        if ((elementCourant instanceof ArticleDTO) && elementCourant.getCid().equals(cid)) {
            return true;
        }
      }

      return false;
  }

  private boolean isSubPartSection(SubPartDTO subPart) {
      return ((subPart.getCid() != null) && ("SCTA".equals(subPart.getCid().substring(4, 8))));
  }

  @Override
  public ChronolegiDTO getChronoLegiText(String txtCid) {
      ChronoLegiTextRequest request = new ChronoLegiTextRequest(txtCid);
      ChronolegiResponse response = consultRepo.getChronolegiText(request);

      return chronoFactory.buildChronoElaguePrTexteDTO(response);
  }

  @Override
  public ChronolegiDTO getChronoLegiText(String txtCid, Integer startYear, Integer endYear,
        Date dateConsult) {
      ChronoLegiTextRequest request = new ChronoLegiTextRequest(txtCid, startYear, endYear,
            dateConsult);
      ChronolegiResponse response = consultRepo.getChronolegiText(request);

      return chronoFactory.buildChronoElaguePrTexteDTO(response);
  }

  @Override
  public boolean hasChronoLegiText(String txtCid) {
      HasChronolegiResponse response = consultRepo.hasChronolegiText(txtCid);

      return response.isChronolegiExists();
  }

  @Override
  public ChronolegiDTO getChronoLegiArticle(String txtCid, String elementCid) {
      ChronoLegiArticleRequest request = new ChronoLegiArticleRequest(txtCid, elementCid);

      ChronolegiResponse response = consultRepo.getChronolegiArticle(request);

      return chronoFactory.buildChronoDTOWithoutRegroupement(response);
  }

  @Override
  public ChronolegiDTO getChronoLegiSection(String txtCid, String elementCid) {
      ChronoLegiArticleRequest request = new ChronoLegiArticleRequest(txtCid, elementCid);

      ChronolegiResponse response = consultRepo.getChronolegiArticle(request);

      return chronoFactory.buildChronoDTO(response);
  }

  @Override
  public RevisionsArticleDTO getRevisionsArticle(String txtCid, String articleCid,
        String articleId, String articleNum, Date date, Boolean loadAll) {

      ChronoLegiFactory factory = chronoFactory;
      RevisionsArticleDTO revisions = new RevisionsArticleDTO();

      ChronoLegiArticleRequest request = new ChronoLegiArticleRequest(txtCid, articleCid);
      ChronolegiResponse response = consultRepo.getChronolegiArticle(request);
      revisions.setChronolegi(factory.buildChronoDTOWithoutRegroupement(response));
      revisions.gererCodification();

      ArticleRequest articleRequest = new ArticleRequest();
      articleRequest.setId(articleId);

      GetArticleResponse articleResponse = consultRepo.getArticle(articleRequest);
      Article article = articleResponse != null ? articleResponse.getArticle() : null;

      if (article != null) {

        revisions.setEtatArticleVersion(article.getArticleVersionEtat(articleId));
        revisions.setTextesNonConsultables(article.getLienModifications().stream()
              .filter(lien -> StringUtils.isEmpty(lien.getArticleId())).map(lien -> {
                  ArticleTexteNonConsultableDTO lienModificationDTO = new ArticleTexteNonConsultableDTO();
                  lienModificationDTO
                        .setAction(ModificationType.getTypePeuImporteSens(lien.getLinkType()));
                  lienModificationDTO.setTitle(lien.getTextTitle());
                  return lienModificationDTO;
              }).collect(ImmutableList.toImmutableList()));

        if(articleCid.startsWith("JORFARTI")) {
            addVersionInitiale(article, revisions);
        }
      }

      if (Boolean.TRUE.equals(loadAll) && (!articleNum.isEmpty() && !articleCid.isEmpty() && !txtCid.isEmpty())) {
        ConcordanceLinksRequest concordanceRequest = new ConcordanceLinksRequest(articleId);
        SectionsRevisionArticleResponse oldAndNewTextResponse = consultRepo
              .getOldAndNewTexts(concordanceRequest);
        revisions.setAnciensTextes(factory.buildSections(oldAndNewTextResponse.getOldTexts()));
        revisions.setNouveauxTextes(factory.buildSections(oldAndNewTextResponse.getNewTexts()));

        SameNumArticleRequest sameNumRequest = new SameNumArticleRequest(txtCid, articleCid,
              articleNum, date);
        SectionsRevisionArticleResponse sameNumResponse = consultRepo
              .getArticleSameNum(sameNumRequest);

        revisions.setArticlesAvecNumeroIdentiqueAncien(
              factory.buildSections(sameNumResponse.getOldTexts()));
        revisions.setArticlesAvecNumeroIdentiqueNouveau(
              factory.buildSections(sameNumResponse.getNewTexts()));
      }

      return revisions;
  }

    private void addVersionInitiale(Article article, RevisionsArticleDTO revisions) {
        for (ArticleVersion version : article.getArticleVersions()) {
            if (version.getVersion().equals("INITIALE")) {
                revisions.setIdArticleInitiale(version.getId());
            }
        }
    }

    @Override
  public LiensRelatifsArticleDTO getRelatedLinksArticle(String articleId) {

      RelatedLinksArticleRequest request = new RelatedLinksArticleRequest(articleId);

      RelatedLinksArticleResponse response = consultRepo.getRelatedLinks(request);

      return chronoFactory.buildRelatedLinks(response);
  }

    @Override
    public LiensServicePublicArticleDTO getServicePublicLinksArticle(String cid, String fond) {

        LiensServicePublicArticleDTO liensSP = new LiensServicePublicArticleDTO();

        ServicePublicLinksArticleRequest requestSP = new ServicePublicLinksArticleRequest(cid, fond);

        ServicePublicLinksArticleResponse responseSP = consultRepo.getServicePublicLinks(requestSP);
        responseSP.getLiensSP().forEach((k, v) -> {
            liensSP.getLiensSP().add(new LienServicePublicDTO(k, v));
        });
        liensSP.setCid(cid);

        return liensSP;
    }

    @Override
    public List<String> hasServicePublicLinksArticle(List<String> articleCid) {
        return consultRepo.hasServicePublicLinks(articleCid);
    }

    @Override
    public List<String> getArboCidsFromActiveNode(List<SubPartDTO> lstSubParts, List<String> lstCids) {
        for (SubPartDTO elementCourant : lstSubParts) {
            lstCids.add(elementCourant.getCid());
            if (isSubPartSection(elementCourant)) {
                SectionDTO sectionCourante = (SectionDTO) elementCourant;
                getArboCidsFromActiveNode(sectionCourante.getLstSubParts(), lstCids);
            }
        }
        return lstCids;
    }

    @Override
    public HashMap<String, List<String>> getArboChildsFromActiveNode(List<SubPartDTO> lstSubParts, List<String> lstCids, HashMap<String, List<String>> mapChilds) {
        for (SubPartDTO elementCourant : lstSubParts) {
            List<String> newList = new ArrayList<>();
            newList.addAll(lstCids);
            if (isSubPartSection(elementCourant)) {
                newList.add(elementCourant.getCid());
                SectionDTO sectionCourante = (SectionDTO) elementCourant;
                getArboChildsFromActiveNode(sectionCourante.getLstSubParts(), newList, mapChilds);
            }else {
                mapChilds.put(elementCourant.getCid(), newList);
            }
        }
        return mapChilds;
    }

    @Override
    public SectionDTO setComporteLiensServicePublic(SectionDTO elementCourant, List<String> response, boolean isFullMatchArticles) {
        if (isFullMatchArticles) {
            elementCourant.getLstSubParts().stream().filter(article -> (article instanceof ArticleDTO))
                    .map(article -> (ArticleDTO) article).collect(Collectors.toList()).forEach((a) -> {
                        a.setComporteLiensSP(true);
                    });

            elementCourant.getLstSubParts().stream().filter(section -> (section instanceof SectionDTO))
                .map(section -> (SectionDTO) section).collect(Collectors.toList()).forEach((s) -> {
                    if (s.getLstSubParts() != null) {
                        setComporteLiensServicePublic(s, response, true);
                    }
                });
        }else {
            for (SubPartDTO lstSubParts : elementCourant.getLstSubParts()) {
                if (isSubPartSection(lstSubParts)) {
                    SectionDTO sectionCourante = (SectionDTO) lstSubParts;
                    setComporteLiensServicePublic(sectionCourante, response, false);
                }else {
                    ArticleDTO articleCourant = (ArticleDTO) lstSubParts;
                    if(response.contains(articleCourant.getCid())) {
                        articleCourant.setComporteLiensSP(true);
                    }
                }
            }
        }
        return elementCourant;
    }

  @Override
  public SectionDTO getSectionByIdElement(TextDTO code, String elementId) {
      return getSectionFromSubPartById(code.getLstSubParts(), elementId, new LinkedHashSet<String>(Collections.singleton(code.getCid())));
  }

  @Override
  public TextDTO displayTextById(LegiConsultRequest request) {
      ConsultTextResponse engineText = consultRepo.displayTextById(request);

      return LODAFactory.buildTextDTO(engineText, externalUrl);
  }

  @Override
  public int getNombreVersionsArticle(String idArticle) {
      ArticleRequest articleRequest = new ArticleRequest();
      articleRequest.setId(idArticle);

      GetArticleResponse articleResponse = consultRepo.getArticle(articleRequest);
      if (articleResponse.getArticle() == null) {
        return 0;
      }
      return articleResponse.getArticle().getArticleVersions().size();
  }

  @Override
  public NearestVersionDTO getNearestVersion(String txtCid, String sctId, Date date) {
      NearestVersionDTO dto = null;
      SearchNearestVersionRequest request = new SearchNearestVersionRequest();
      request.setDate(date);
      request.setCidText(txtCid);
      request.setCidSection(sctId);
      SearchNearestVersionResponse response = consultRepo.getNearestVersion(request);
      if (response != null) {
        dto = new NearestVersionDTO();
        dto.setTextTitle(response.getTitle().getTitle());
        dto.setSctTitle(response.getSectionTitle());
        dto.setNature(response.getTitle().getNature());
      }
      return dto;
  }

  @Override
  public CanonicalVersionDTO getCanonicalVersion(String txtCid, String sctId, Date date) {
    CanonicalVersionDTO dto = null;
    SearchCanonicalVersionRequest request = new SearchCanonicalVersionRequest();
    request.setDate(date);
    request.setCidText(txtCid);
    request.setCidSection(sctId);
    SearchCanonicalVersionResponse response = consultRepo.getCanonicalVersion(request);
    if (response != null) {
      dto = new CanonicalVersionDTO();
      dto.setCid(response.getCid());
      dto.setDateDebut(response.getDateDebut());
      dto.setDateFin(response.getDateFin());
    }
    return dto;
  }

  @Override
  public List<ArticleVersion> getCanonicalArticleVersion(String articleId) {
    ArticleRequest articleRequest = new ArticleRequest();
    articleRequest.setId(articleId);
    SearchCanonicalArticleVersionResponse response = consultRepo.getCanonicalArticleVersion(articleRequest);
    if (response != null) {
      return response.getArticleVersions();
    }
    return new ArrayList<>();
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

  public List<Section> getSectionByCid(String sectionCid){
    SectionCidRequest request = new SectionCidRequest();
        request.setCid(sectionCid);
        GetListSectionResponse response = consultRepo.getSectionByCid(request);
        return response.getListSection();
  }

  @Override
  public GetArticleResponse getArticleWithIdEliOrAlias(String idEliOrAlias) {
    ArticleIdEliOrAliasRequest request = new ArticleIdEliOrAliasRequest();
    request.setIdEliOrAlias(idEliOrAlias);
    return this.consultRepo.getArticleWithIdEliOrAlias(request);
  }

  @Override
  public TextDTO getCodeByAncienId(String ancienId) {
    CodeConsultWithAncienId request = new CodeConsultWithAncienId(ancienId);
    return LODAFactory.buildTextDTO(this.consultRepo.getCodeWithAncienId(request), this.externalUrl);
  }

  @Override
  public ArticleDTO getArticleByIdAndNum(String Id, String num) {
    ArticleConsultWithIdAndNum request = new ArticleConsultWithIdAndNum(Id,num);
    GetArticleResponse getArticleResponse = this.consultRepo.getArticleWithIdAndNum(request);
    ConsultArticle consultArticle = new ConsultArticle();
    if(getArticleResponse != null && getArticleResponse.getArticle() != null) {
      consultArticle.setId(getArticleResponse.getArticle().getId());
      consultArticle.setNum(getArticleResponse.getArticle().getNum());
    }
    return LODAFactory.buildArticleDTO(consultArticle, 0, (DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT));
  }

  @Override
  public SectionDTO getSectionByCidElement(TextDTO code, String elementId) {
    return getSectionFromSubPartByCid(code.getLstSubParts(), elementId);
  }

    /**
     * Methode permettant de parcourir le textDTO de maniere recursive a partir
     * de ces sections et d'en extraire la section dont le cid correspond a celui
     * fourni en entree.
     *
     * @param lstSubParts Liste de sections (contenant des sections qui contiennent des sections...).
     * @param cid Chronological ID de la section cible a extraire.
     * @return La section cible si correspondance trouvee avec le cid fourni, {@code null} sinon.
     */
  private SectionDTO getSectionFromSubPartByCid(List<SubPartDTO> lstSubParts, String cid) {
        for (SubPartDTO subPart : lstSubParts) {
          if (isSubPartSection(subPart)) {
              SectionDTO currentSection = (SectionDTO) subPart;
              if (cid.equals(currentSection.getCid()) || findArticleCidInSubPart(currentSection.getLstSubParts(), cid)) {
                    currentSection.setNoeudCheminSommaire(true);
                    currentSection.setCurrentlySelected(true);
                return currentSection;
              }
              // Examen recursif de chaque section contenu dans une section.
              SectionDTO section = getSectionFromSubPartByCid(currentSection.getLstSubParts(), cid);
              if (section != null) {
                    currentSection.setNoeudCheminSommaire(true);
                return section;
              }
          }
        }
        return null;
  }

}
