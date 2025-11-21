package fr.gouv.lf.www.search.dto;

import com.google.common.base.Charsets;
import fr.gouv.lf.commons.core.enums.facet.CodeFacet;
import fr.gouv.lf.commons.core.enums.facet.JorfFacet;
import fr.gouv.lf.commons.core.enums.facet.KaliFacet;
import fr.gouv.lf.commons.core.enums.facet.LawDecreeFacet;
import fr.gouv.lf.commons.core.util.HashUtil;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.model.dl.DossierLegislatif;
import fr.gouv.lf.engine.api.model.response.search.SearchAdditionalResult;
import fr.gouv.lf.www.shared.dto.Base;
import fr.gouv.lf.www.shared.dto.URLBuilder;
import org.apache.commons.lang3.StringUtils;

import java.net.URLEncoder;
import java.text.DateFormat;
import java.text.Normalizer;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

public class ResultDTO {

  private List<TitleDTO> titles = new ArrayList<>();
  private String text;
  private String num;
  private String nor;
  private String attachmentId;
  private String attachmentSize;
  private Date dateTexte;
  private Date dateOfTheday = new Date();
  private Date datePublication;
  private Base origin;
  private String nature;
  private String type;
  private String url;
  private String urlInitVersion;
  private String urlCurVersion;
  private String jorfText;
  private String jorfUrl;
  private List<String> resumePrincipal = new ArrayList<>();
  private List<String> autreResume = new ArrayList<>();
  private List<ContainerDTO> content = new ArrayList<>();
  private List<SnippetDTO> lstSnipTitles = new ArrayList<>();
  private List<DossierLegislatif> dossiersLegislatifs = new ArrayList<>();
  private Map<String, SearchAdditionalResult> additionalResult = new HashMap<String, SearchAdditionalResult>();

  private List<String> keywords = new ArrayList<>();
  private List<String> appellations = new ArrayList<>();
  private boolean hasMoreArticle;

  //kali
  private String descriptionFusionHtml;

  public ResultDTO() {
      this("", "", "", new ArrayList<>(), new ArrayList<>());
  }

  public ResultDTO(String origin, String nature, String type, List<ContainerDTO> lstSections,
        List<TitleDTO> titles) {
      super();
      this.titles = titles;
      this.nature = nature;

      if (titles != null && !titles.isEmpty()) {
        this.origin = Base.getBaseFromString(origin, titles.get(0).getCid());
      }
      this.type = type;
      this.content = lstSections;
  }

  public List<TitleDTO> getTitles() {
      return titles;
  }

  public void setTitles(List<TitleDTO> titles) {
      this.titles = titles;
  }

  public Base getOrigin() {
      return origin;
  }

  public void setOrigin(Base origin, DateFormat dateFormat) {
      this.origin = origin;
      url = URLBuilder.defineTextUrlForVersion(titles.get(0).getCid(), origin, nature,
            titles.get(0).getStartDate(), dateFormat);
  }

  public void setOrigin(String origin) {
      if (titles != null && !titles.isEmpty()) {
        this.origin = Base.getBaseFromString(origin, titles.get(0).getCid());
      }
  }

  public String getNature() {
      return nature;
  }

  public void setNature(String nature) {
      this.nature = nature;
  }

  public String getType() {
      return type;
  }

  public void setType(String type) {
      this.type = type;
  }

  public String getUrl() {
      return url;
  }

  public void setUrl(String url) {
      this.url = url;
  }

  public boolean hasUrl() {
      return StringUtils.isNotBlank(url);
  }

  public List<ContainerDTO> getContent() {
      return content;
  }

  public void setContent(List<ContainerDTO> lstContent) {
      this.content = lstContent;
  }

  public String getText() {
      return text;
  }

  public void setText(String text) {
      this.text = text;
  }

  public String getUrlInitVersion() {
      return urlInitVersion;
  }

  public void setUrlInitVersion(String urlVersionInit) {
      this.urlInitVersion = urlVersionInit;
  }

  public String getUrlCurVersion() {
      return urlCurVersion;
  }

  public void setUrlCurVersion(String urlCurVersion) {
      this.urlCurVersion = urlCurVersion;
  }

  public boolean displayTextTitleForAllResult() {
      return "CODE".equalsIgnoreCase(nature) || "LOI".equalsIgnoreCase(nature)
            || "ORDONNANCE".equalsIgnoreCase(nature) || "DECRET".equalsIgnoreCase(nature)
            || "ARRETE".equalsIgnoreCase(nature) || origin == Base.KALI || origin == Base.JORF;
  }

  public String getDisplayTitleForAllResult() {
      String title = titles.get(0).getTitle();
      switch (origin) {
      case CONSTIT:
        title = "Jurisprudence constitutionnelle";
        break;
      case JURI:
        title = "Jurisprudence judiciaire";
        break;
      case JUFI:
        title = "Jurisprudence financière";
        break;
      case CETAT:
        title = "Jurisprudence administrative";
        break;
      case CNIL:
        title = "CNIL";
        break;
      case ACCO:
        title = "Accord d'entreprise";
        break;
      case KALI:
        title = StringUtils.isNotBlank(title) ? title : nature;
        break;
      default:
        break;

      }

      return title;
  }

  public boolean containsArticle() {
      switch (origin) {
      case ACCO:
      case KALI:
      case LEGI:
      case JORF:
        return true;
      default:
        return false;
      }
  }

  public List<SnippetDTO> getDisplaySnippetForAllResult() {

      if (lstSnipTitles.isEmpty()) {
        switch (origin) {
        case JURI:
        case JUFI:
        case CONSTIT:
        case CETAT:
        case CNIL:
        case ACCO:

            SnippetDTO snip = new SnippetDTO();
            snip.setId(this.titles.get(0).getId());
            snip.setTitle(this.titles.get(0).getTitle());
            snip.setUrl(URLBuilder.defineTextUrlForVersion(titles.get(0).getId(), origin, nature,
                  titles.get(0).getStartDate(), ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT))));
            if (text != null) {
              snip.getValues().add(text);
            }
            lstSnipTitles.add(snip);
            for (ContainerDTO title : content) {
              for (SnippetDTO snippet : title.getSnippet()) {

                  if (StringUtils.isNotBlank(snippet.getSearchFieldName())) {
                    lstSnipTitles.add(snippet);
                  }
              }
            }
            break;
        case CIRC:
            SnippetDTO snipCirc = new SnippetDTO();
            if (text != null) {
              snipCirc.getValues().add(text);

              lstSnipTitles.add(snipCirc);

              for (ContainerDTO title : content) {
                  for (SnippetDTO snippet : title.getSnippet()) {

                    if (StringUtils.isNotBlank(snippet.getSearchFieldName())) {
                        lstSnipTitles.add(snippet);
                    }
                  }
              }

            }
            break;
        default:
            for (ContainerDTO title : content) {
              for (SnippetDTO snippet : title.getSnippet()) {

                  lstSnipTitles.add(snippet);
              }
            }
            break;

        }
      }

      return lstSnipTitles;
  }

  public String getIconClass() {
      String icClass;

      switch (origin) {
      case CNIL:
        icClass = "title-icon icon-cnil";
        break;
      case CONSTIT:
      case JURI:
      case CETAT:
      case JUFI:
        icClass = "title-icon icon-jurisprudence";
        break;
      case KALI:
        icClass = "title-icon icon-accord";
        break;
      case LEGI:
        if ("CODE".equalsIgnoreCase(nature)) {

            icClass = "title-icon icon-code";
        } else {
            icClass = "title-icon icon-loi";
        }
        break;
      case JORF:
        icClass = "title-icon icon-jo";
        break;
      case CIRC:
        icClass = "title-icon icon-circulaire";
        break;
      case ACCO:
        icClass = "title-icon icon-accord";
        break;
      default:
        icClass = "";
        break;
      }

      return icClass;
  }

  public String getNum() {
      return num;
  }

  public void setNum(String num) {
      this.num = num;
  }

  public String getJorfText() {
      return jorfText;
  }

  public void setJorfText(String jorfText) {
      this.jorfText = jorfText;
  }

  public String getJorfUrl() {
      return jorfUrl;
  }

  public void setJorfUrl(String jorfUrl) {
      this.jorfUrl = jorfUrl;
  }

  public List<DossierLegislatif> getDossiersLegislatifs() {
      return dossiersLegislatifs;
  }

  public void setDossiersLegislatifs(List<DossierLegislatif> dossiersLegislatifs) {
      this.dossiersLegislatifs = dossiersLegislatifs;
  }



  public Map<String, SearchAdditionalResult> getAdditionalResult() {
  return additionalResult;
}

  public void setAdditionalResult(Map<String, SearchAdditionalResult> additionalResult) {
    this.additionalResult = additionalResult;
  }

  public String getDescriptionFusionHtml() { return descriptionFusionHtml; }

  public void setDescriptionFusionHtml(String descriptionFusionHtml) { this.descriptionFusionHtml = descriptionFusionHtml; }

  public String getNor() {
    return nor;
  }

  public void setNor(String nor) {
      this.nor = nor;
  }

  public Date getDateTexte() {
      return dateTexte;
  }

  public void setDateTexte(Date dateTexte) {
      this.dateTexte = dateTexte;
  }

  public Date getDatePublication() {
      return datePublication;
  }

  public void setDatePublication(Date datePublication) {
      this.datePublication = datePublication;
  }

  public List<String> getKeywords() {
      return keywords;
  }

  public List<String> getAppellations() {
      return appellations;
  }

  public String getAttachmentId() {
      return attachmentId;
  }

  public void setAttachmentId(String attachmentId) {
      this.attachmentId = attachmentId;
  }

  public String getAttachmentSize() {
      return attachmentSize;
  }

  public void setAttachmentSize(String attachmentSize) {
      this.attachmentSize = attachmentSize;
  }

  public String displayedDateTexte() {

      return LegifranceDateUtils.getDate(dateTexte);
  }

  public String displayedDatePublication() {

      return LegifranceDateUtils.getDate(datePublication);
  }

  public boolean hasMoreArticle() {
      return hasMoreArticle && getArticleCount() == 3
            && StringUtils.isNotBlank(this.getTextIdParamName())
            && StringUtils.isNotBlank(this.getTextIdParamValue(null));
  }

  public void setHasMoreArticle(boolean hasMoreArticle) {
      this.hasMoreArticle = hasMoreArticle;
  }

  public String getTextIdParamName() {
      String parameter;
      switch (origin) {
      case LEGI:
        if ("CODE".equalsIgnoreCase(nature)) {
            if (!titles.isEmpty() && !StringUtils.isBlank(titles.get(0).getTitle())) {
              parameter = CodeFacet.NOM_CODE.getName();
            } else {
              parameter = "";
            }
        } else {
            if(StringUtils.isEmpty(getStringWhithoutHighlightMarks(nor)) && !titles.isEmpty() && StringUtils.isNotBlank(titles.get(0).getId())){
              parameter = LawDecreeFacet.ADVANCED_TEXTE_ID.getName();
            }
            else{
              parameter = LawDecreeFacet.NOR.getName();
            }
        }
        break;
      case JORF:
        if(StringUtils.isEmpty(getStringWhithoutHighlightMarks(nor)) && !titles.isEmpty() && StringUtils.isNotBlank(titles.get(0).getId())) {
            parameter = JorfFacet.ADVANCED_TEXTE_ID.getName();
        }else {
            parameter = JorfFacet.NOR.getName();
        }
        break;
      case KALI:
        if(StringUtils.isEmpty(getStringWhithoutHighlightMarks(nor)) && !titles.isEmpty() && StringUtils.isNotBlank(titles.get(0).getId())) {
            parameter = KaliFacet.ADVANCED_TEXTE_ID.getName();
        }else {
            parameter = KaliFacet.NOR.getName();
        }
        break;
      default:
        parameter = "";
        break;
      }
      return parameter;
  }

  public String getTextIdParamValue(String searchParameter) {
      String parameter;
      switch (origin) {
      case LEGI:
        if ("CODE".equalsIgnoreCase(nature)) {
            if (!titles.isEmpty() && !StringUtils.isBlank(titles.get(0).getTitle())) {
              String title = getStringWhithoutHighlightMarks(titles.get(0).getTitle());
              parameter = HashUtil.hashString(CodeFacet.NOM_CODE.getName(), title);
            } else {
              parameter = "";
            }
        } else {
            parameter = getStringWhithoutHighlightMarks(nor).toUpperCase();
            if(StringUtils.isEmpty(parameter) && !titles.isEmpty() && (StringUtils.isNotBlank(titles.get(0).getId()) || StringUtils.isNotBlank(titles.get(0).getCid()))){
              if (searchParameter != null) {
                  if (searchParameter.contains("typeRecherche=date")) {
                    parameter = titles.get(0).getId();
                  } else if (searchParameter.contains("typeRecherche=etat")) {
                    parameter = titles.get(0).getCid();
                  }
              } else {
                  parameter = titles.get(0).getId();
              }
            }
        }
        break;
      case KALI:
      case JORF:
        parameter = getStringWhithoutHighlightMarks(nor).toUpperCase();
        if(StringUtils.isEmpty(parameter) && !titles.isEmpty() && StringUtils.isNotBlank(titles.get(0).getId())){
            parameter = titles.get(0).getId();
        }
        break;
      default:
        parameter = "";
        break;
      }
      return parameter;
  }

  /**
   * Affichage du lien puls d'articles recherche dans tous les contenus
   * @param pageSize
   * @param query
   * @param searchParameter
   * @return
   */
  public String moreArticleUrlForAllFonds(String pageSize, String query, String searchParameter) {
    if(origin.equals(Base.LEGI)){
      // Si on est sur une recherche de type ALL, on affiche la date du jour car la recherche par default se fait sur les textes en vigueurs;
          return moreArticleUrl(pageSize, query, LegifranceDateUtils.getDate(dateOfTheday), searchParameter);
    }
    return moreArticleUrl(pageSize, query, "", searchParameter);
  }

  public String moreArticleUrl(String pageSize, String query, String paramDateText, String searchParameter) {
      StringBuilder seeMoreArticleurl = new StringBuilder();
      String paramName = getTextIdParamName();
      String paramValue = getTextIdParamValue(searchParameter);

      if (StringUtils.isNotBlank(paramName) && StringUtils.isNotBlank(paramValue)) {
        switch (origin) {
        case LEGI:
            if ("CODE".equalsIgnoreCase(nature)) {
              seeMoreArticleurl.append("/search/code?page=1&tab_selection=code");
            } else {
              seeMoreArticleurl.append("/search/lois?page=1&tab_selection=lawarticledecree");
            }
            if (StringUtils.isNotBlank(paramDateText) && !"null".equals(paramDateText)) {
              seeMoreArticleurl.append("&typeRecherche=date&" + CodeFacet.DATE_VERSION.getName()
                    + "=" + URLEncoder.encode(paramDateText, Charsets.UTF_8));
            } else {

              seeMoreArticleurl
                    .append("&typeRecherche=etat&" + CodeFacet.TEXT_LEGAL_STATUS.getName() + "="
                          + titles.get(0).getLegalStatus());

            }
            break;
        case KALI:
            seeMoreArticleurl.append("/search/kali?page=1&tab_selection=kali");
            break;
        case JORF:
            seeMoreArticleurl.append("/search/jorf?page=1&tab_selection=jorf");
            break;
        default:
            break;
        }

        if (StringUtils.isNotBlank(seeMoreArticleurl.toString())) {
            seeMoreArticleurl.append("&" + paramName);
            seeMoreArticleurl.append("=" + paramValue);
            seeMoreArticleurl.append("&query=" + URLEncoder.encode(query, Charsets.UTF_8));
            seeMoreArticleurl.append("&pageSize=" + pageSize);
            seeMoreArticleurl.append("&typePagination=ARTICLE");
        }

        //[ALM-1509][Mantis-14840] ajouter le parametre isAdvancedResult au niveau du lien si Query est issue de la recherche avancée
        if(StringUtils.isNotEmpty(searchParameter) && searchParameter.contains("isAdvancedResult=true")) {
            seeMoreArticleurl.append("&isAdvancedResult=true");
        }

      }

      return seeMoreArticleurl.toString();
  }

  public int getArticleCount() {
      int articleCount = 0;
      for (ContainerDTO elem : this.content) {
        for (SnippetDTO snip : elem.getSnippet()) {
            if (StringUtils.isBlank(snip.getSearchFieldName())) {
              articleCount++;
            }
        }
      }
      return articleCount;
  }

  public List<SnippetDTO> getArticleList() {
    List<SnippetDTO> lstSnippet = this.getContent().stream()
        .flatMap(content -> content.getSnippet().stream()
            .filter(snippet -> StringUtils.isBlank(snippet.getSearchFieldName())))
        .distinct()
        .collect(Collectors.toList());
    return lstSnippet;
  }

  public String getStringWhithoutHighlightMarks(String value) {
      if (StringUtils.isNotBlank(value)) {
        return value.replaceAll("</?mark>", "");
      }

      return "";
  }

  public List<String> getResumePrincipal() {
      return resumePrincipal;
  }

  public void setResumePrincipal(List<String> resumePrincipal) {
      this.resumePrincipal = resumePrincipal;
  }

  public List<String> getAutreResume() {
      return autreResume;
  }

  public void setAutreResume(List<String> autreResume) {
      this.autreResume = autreResume;
  }

  public boolean checkIfElementContainsValue(String elem, String value){
      if(StringUtils.isBlank(elem) || StringUtils.isBlank(value)) {
        return false;
      }else {
        elem = Normalizer.normalize(elem, Normalizer.Form.NFD).replaceAll("[^\\p{ASCII}]", StringUtils.EMPTY).toLowerCase();
        value = Normalizer.normalize(value, Normalizer.Form.NFD).replaceAll("[^\\p{ASCII}]", StringUtils.EMPTY).toLowerCase();
        return elem.contains(value);
      }
  }

  public boolean checkIfElementMatchValue(String value){
      boolean isContain;
      if(StringUtils.isBlank(value) || (this.getResumePrincipal().isEmpty() && this.getAutreResume().isEmpty())) {
        return false;
      }else {
        for(String elem: this.getResumePrincipal()){
            elem = Normalizer.normalize(elem, Normalizer.Form.NFD).replaceAll("[^\\p{ASCII}]", StringUtils.EMPTY).toLowerCase();
            value = Normalizer.normalize(value, Normalizer.Form.NFD).replaceAll("[^\\p{ASCII}]", StringUtils.EMPTY).toLowerCase();
            isContain = elem.contains(value);
            if(isContain) return true;
        }
        for(String elem: this.getAutreResume()){
            elem = Normalizer.normalize(elem, Normalizer.Form.NFD).replaceAll("[^\\p{ASCII}]", StringUtils.EMPTY).toLowerCase();
            value = Normalizer.normalize(value, Normalizer.Form.NFD).replaceAll("[^\\p{ASCII}]", StringUtils.EMPTY).toLowerCase();
            isContain = elem.contains(value);
            if(isContain) return true;
        }
      }
      return false;
  }
}
