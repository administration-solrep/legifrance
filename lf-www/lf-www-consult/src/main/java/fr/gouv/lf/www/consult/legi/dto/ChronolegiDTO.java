package fr.gouv.lf.www.consult.legi.dto;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.SortedMap;

import org.apache.commons.lang3.StringUtils;

import fr.gouv.lf.commons.core.enums.ModificationType;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.model.chrono.dto.ActionChronoDTO;
import fr.gouv.lf.commons.impl.model.chrono.dto.ArticleModificateurDTO;
import fr.gouv.lf.commons.impl.model.chrono.dto.CibleChronoDTO;
import fr.gouv.lf.commons.impl.model.chrono.dto.ParentChronoDTO;
import fr.gouv.lf.commons.impl.model.chrono.dto.RegroupementDTO;
import fr.gouv.lf.commons.impl.model.chrono.dto.VersionDTO;

public class ChronolegiDTO {

  private String title;
  private String subTitle;
  private String subTitleArticle;
  private Boolean showArticle=false;
  private String idToLoad;
  private String idToLoadSection;

  private Boolean isImpressionEnable;
  private Boolean isCompareEnable;
  private Boolean currentFind = false;
  private Boolean isAffichable = false;

  private String url = "";

  private List<RegroupementDTO> regroupement = new ArrayList<>();
  private List<ArticleModificateurDTO> codification = new ArrayList<>();

  public String getTitle() {
      return title;
  }

  public void setTitle(String title) {
      this.title = title;
  }

  public String encodedTitle() throws UnsupportedEncodingException {

      if (StringUtils.isNotBlank(title)) {
        return URLEncoder.encode(title, "UTF-8");
      }
      return null;
  }

  public String getSubTitle() {
      return subTitle;
  }

  public void setSubTitle(String subTitle) {
      this.subTitle = subTitle;
  }

  public String encodedSubTitle() throws UnsupportedEncodingException {
      if (StringUtils.isNotBlank(subTitle)) {
        return URLEncoder.encode(subTitle, "UTF-8");
      }
      return null;
  }

    public String getSubTitleArticle() {
        return subTitleArticle;
    }

    public void setSubTitleArticle(String subTitleArticle) {
        this.subTitleArticle = subTitleArticle;
    }

    public Boolean isShowArticle() {
        return showArticle;
    }

    public void setShowArticle(Boolean showArticle) {
        this.showArticle = showArticle;
    }

    public Boolean getIsImpressionEnable() {
      return isImpressionEnable;
  }

  public void setIsImpressionEnable(Boolean isImpressionEnable) {
      this.isImpressionEnable = isImpressionEnable;
  }

  public Boolean getIsCompareEnable() {
      return isCompareEnable;
  }

  public void setIsCompareEnable(Boolean isCompareEnable) {
      this.isCompareEnable = isCompareEnable;
  }

  public Boolean getIsAffichable() {
      return isAffichable;
  }

  public void setIsAffichable(Boolean isAffichable) {
      this.isAffichable = isAffichable;
  }

  public String getIdToLoad() {
      return idToLoad;
  }

  public void setIdToLoad(String idToLoad) {
      this.idToLoad = idToLoad;
  }

  public String getIdToLoadSection() {
      return idToLoadSection;
  }

  public void setIdToLoadSection(String idToLoadSection) {
      this.idToLoadSection = idToLoadSection;
  }

  public List<RegroupementDTO> getRegroupement() {
      return regroupement;
  }

  public void setRegroupement(List<RegroupementDTO> regroupement) {
      this.regroupement = regroupement;
  }

  public List<ArticleModificateurDTO> getCodification() {
      return codification;
  }

  public void setCodification(List<ArticleModificateurDTO> codification) {
      this.codification = codification;
  }

  public Boolean isCurrent(Date dateDebut, Date dateConsult) {
      if (currentFind) {
        return false;
      } else {
        if (dateDebut.compareTo(dateConsult) <= 0) {
            currentFind = true;
            return true;
        } else {
            return false;
        }
      }
  }

  public String getUrl() {
      return url;
  }

  public void setUrl(String url) {
      this.url = url;
  }

  /**
   * @param idArticle, l'ID de l'article dont on veut la version en vigueur
   * @return Le Texte de date de vigueur de l'article (pour la version courante).
   * Exemple de texte : 'Version en vigueur du 08 août 2015 au 01 juillet 2022'
   * Optional vide si le texte n'a pas pu être calculée (version courante non trouvée par exemple)
   */
  public Optional<String> getCurrentVersionText(String idArticle) {
    // iteration sur toutes les versions
    for( RegroupementDTO regroupement : getRegroupement()) {
      for (VersionDTO version : regroupement.getVersions().values()) {
        ArticleModificateurDTO firstArticleModif = firstValueOfSortedMap(version.getArticlesModificateurs());
        ActionChronoDTO firstAction = firstValueOfSortedMap(firstArticleModif.getActions());
        ParentChronoDTO firstParent = firstValueOfSortedMap(firstAction.getParents());
        CibleChronoDTO firstCible = firstValueOfSortedMap(firstParent.getArticlesCibles());
        if(firstCible.getId().equals(idArticle) && !firstAction.getAction().getIsEndEvent()) {
          // version courante trouvée
          if(!firstCible.isEndDateInfinite() && firstCible.isStarted()) {
            return Optional.of("Version en vigueur du " +
                  LegifranceDateUtils.formatWithFrLocale(firstCible.getDateDebut(),"dd MMMM yyyy") +
            " au " + LegifranceDateUtils.formatWithFrLocale(firstCible.getDateFin(),"dd MMMM yyyy"));
          }
          if(firstCible.isEndDateInfinite() && firstCible.isStarted()) {
            return Optional.of("Version en vigueur depuis le " +
                  LegifranceDateUtils.formatWithFrLocale(firstCible.getDateDebut(),"dd MMMM yyyy"));
          }
          if(!LegifranceDateUtils.is2222(version.getDateDebut()) && !firstCible.isStarted()) {
            return Optional.of("Version en vigueur à partir du " +
                  LegifranceDateUtils.formatWithFrLocale(firstCible.getDateDebut(),"dd MMMM yyyy"));
          }
          if(LegifranceDateUtils.is2222(version.getDateDebut()) && !firstCible.isStarted()) {
            return Optional.of("Version en vigueur différée à une date non précisée");
          }
        }
      }
    }
    return Optional.empty();
  }

  public void manageCodification() {
      Map<String,ArticleModificateurDTO> codificationMap = new HashMap<String,ArticleModificateurDTO>();
      for (RegroupementDTO regroupement : this.regroupement) {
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
      this.codification = new ArrayList<ArticleModificateurDTO>(codificationMap.values());
  }

  private <K,V> V firstValueOfSortedMap(SortedMap<K,V> map) {
    return map.get(map.firstKey());
  }

}
