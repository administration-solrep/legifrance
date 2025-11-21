package fr.gouv.lf.www.consult.legi.dto;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.lang3.StringUtils;

import com.google.common.collect.Lists;

import fr.gouv.lf.commons.core.enums.ModificationType;
import fr.gouv.lf.commons.impl.model.chrono.dto.ActionChronoDTO;
import fr.gouv.lf.commons.impl.model.chrono.dto.ArticleModificateurDTO;
import fr.gouv.lf.commons.impl.model.chrono.dto.RegroupementDTO;
import fr.gouv.lf.commons.impl.model.chrono.dto.VersionDTO;

public class RevisionsArticleDTO {

  private ChronolegiDTO chronolegi;
  private String id;
  private List<ArticleTexteNonConsultableDTO> textesNonConsultables = Lists.newArrayList();
  private List<SectionRevisionDTO> anciensTextes = new ArrayList<>();
  private List<SectionRevisionDTO> nouveauxTextes = new ArrayList<>();
  private List<SectionRevisionDTO> articlesAvecNumeroIdentiqueAncien = new ArrayList<>();
  private List<SectionRevisionDTO> articlesAvecNumeroIdentiqueNouveau = new ArrayList<>();
  private String idArticle;
  private String etatArticleVersion;
  private String idArticleInitiale;
  private List<ArticleModificateurDTO> codification = new ArrayList<>();

  public String getEtatArticleVersion() {
    return etatArticleVersion;
  }

  public String getIdArticleInitiale() { return idArticleInitiale; }

  public void setIdArticleInitiale(String idArticleInitiale) { this.idArticleInitiale = idArticleInitiale; }

  public void setEtatArticleVersion(String etatArticleVersion) {
    this.etatArticleVersion = etatArticleVersion;
  }

  public ChronolegiDTO getChronolegi() {
      return chronolegi;
  }

  public void setChronolegi(ChronolegiDTO chronolegi) {
      this.chronolegi = chronolegi;
  }

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public List<ArticleTexteNonConsultableDTO> getTextesNonConsultables() {
      return textesNonConsultables;
  }

  public void setTextesNonConsultables(List<ArticleTexteNonConsultableDTO> textesNonConsultables) {
      this.textesNonConsultables = textesNonConsultables;
  }

  public List<SectionRevisionDTO> getAnciensTextes() {
      return anciensTextes;
  }

  public void setAnciensTextes(List<SectionRevisionDTO> anciensTextes) {
      this.anciensTextes = anciensTextes;
  }

  public List<SectionRevisionDTO> getNouveauxTextes() {
      return nouveauxTextes;
  }

  public void setNouveauxTextes(List<SectionRevisionDTO> nouveauxTextes) {
      this.nouveauxTextes = nouveauxTextes;
  }

  public List<SectionRevisionDTO> getArticlesAvecNumeroIdentiqueAncien() {
      return articlesAvecNumeroIdentiqueAncien;
  }

  public void setArticlesAvecNumeroIdentiqueAncien(
        List<SectionRevisionDTO> articlesAvecNumeroIdentiqueAncien) {
      this.articlesAvecNumeroIdentiqueAncien = articlesAvecNumeroIdentiqueAncien;
  }

  public List<SectionRevisionDTO> getArticlesAvecNumeroIdentiqueNouveau() {
      return articlesAvecNumeroIdentiqueNouveau;
  }

  public void setArticlesAvecNumeroIdentiqueNouveau(
        List<SectionRevisionDTO> articlesAvecNumeroIdentiqueNouveau) {
      this.articlesAvecNumeroIdentiqueNouveau = articlesAvecNumeroIdentiqueNouveau;
  }

  public String getIdArticle() {
      return idArticle;
  }

  public void setIdArticle(String idArticle) {
      this.idArticle = idArticle;
  }

  public boolean isKALI() {
      if (idArticle==null) {
        return false;
      }
      return idArticle.startsWith("KALI");
  }

  public boolean hasEtatArticleVersion() {
    return StringUtils.isNotEmpty(this.etatArticleVersion);
  }

  public void gererCodification() {
    Map<String,ArticleModificateurDTO> codificationMap = new HashMap<>();
    for (RegroupementDTO regroupement : this.chronolegi.getRegroupement()) {
      for (Entry<String, VersionDTO> version : regroupement.getVersions().entrySet()) {
        VersionDTO versionDTO = version.getValue();
        for (Entry<String, ArticleModificateurDTO> article : versionDTO.getArticlesModificateurs().entrySet()) {
          ArticleModificateurDTO articleDTO = article.getValue();
          for (Entry<String, ActionChronoDTO> action : articleDTO.getActions().entrySet()) {
            if (ModificationType.CODIFICATION.getType().equals(action.getKey())) {
              codificationMap.put(article.getKey(), article.getValue());
            }
          }

        }
      }
    }
    this.codification = new ArrayList<>(codificationMap.values());
  }

public List<ArticleModificateurDTO> getCodification() {
  return codification;
}

public void setCodification(List<ArticleModificateurDTO> codification) {
  this.codification = codification;
}

}
