package fr.gouv.lf.www.form;

import java.io.Serializable;
import java.net.URLDecoder;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import com.google.common.collect.Lists;

import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.exceptions.DataValidationException;
import fr.gouv.lf.commons.core.search.dto.AdvancedSearchDTO;
import fr.gouv.lf.commons.core.search.dto.SearchRulesDTO;
import fr.gouv.lf.commons.core.search.dto.SearchRulesGroupDTO;
import fr.gouv.lf.commons.core.search.enums.RuleType;
import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.commons.core.util.QueryParserUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.www.shared.dto.DetailFacetteDTO;
import fr.gouv.lf.www.shared.dto.FacetDTO;

@Component("selectedTabForm")
@Scope("session")

public class SearchForm implements Serializable {

  private static final long serialVersionUID = 1L;

  protected AdvancedSearchDTO query = null;
  protected boolean init = false;
  protected Integer page = null;
  protected Integer pageSize = 10;
  protected String sortValue;
  protected boolean isAdvancedSearch=false;
  protected String secondSortValue;
  protected Date defaultDateRequest = null;
  protected Map<Object, String> sortOptions = new HashMap<>();
  protected Map<String, FacetDTO> mapFacets = new LinkedHashMap<>();
  protected static final String CHECK_TYPE = "check";
  protected static final Integer DEFAULT_PROXIMITY = null;
  protected List<FacetDTO> advancedFilter = new ArrayList<>();

  protected static EtatJuridique[] etatArticlesAffiches = { EtatJuridique.VIGUEUR,
        EtatJuridique.ABROGE_DIFF, EtatJuridique.VIGUEUR_DIFF, EtatJuridique.ABROGE,
        EtatJuridique.ANNULE, EtatJuridique.DISJOINT, EtatJuridique.MODIFIE, EtatJuridique.PERIME,
        EtatJuridique.SUBSTITUE, EtatJuridique.TRANSFERE, EtatJuridique.MODIFIE_MORT_NE };

  protected static List<EtatJuridique> defaultSelectedEtat = Lists
        .newArrayList(EtatJuridique.VIGUEUR, EtatJuridique.ABROGE_DIFF);

  public SearchForm() {
      query = null;
      init = false;
      page = 1;
      pageSize = 10;
      sortValue = "";
      secondSortValue = "";
      defaultDateRequest = new Date();
      isAdvancedSearch=false;
  }

  public SearchForm(HttpServletRequest request) {
      initCommonFields(request);

  }

  protected void initCommonFields(HttpServletRequest request) {

      // XXX : Data validation
      String pageParam = DataValidationUtil.validateText(request.getParameter("page"), Action.TEXT,
            "numéro de page");

      this.isAdvancedSearch = DataValidationUtil.validateBool(request.getParameter("isAdvancedResult"));

      if (pageParam != null && pageParam.matches("^[0-9]+$")) {
        this.page = Integer.parseInt(pageParam);
      } else {
        this.page = 1;
      }
      // XXX : Data validation
      String pageSizeParam = DataValidationUtil.validateText(request.getParameter("pageSize"),
            Action.TEXT, "nombre d'élément par page");
      if (pageSizeParam != null) {
        this.pageSize = Integer.parseInt(pageSizeParam);
      }
      // XXX : Data validation
      String strQuery = DataValidationUtil.validateText(request.getParameter("query"), Action.TEXT,
            "requête");

      String field = DataValidationUtil.validateText(request.getParameter("searchField"),
            Action.TEXT, "champ de recherche");
      String proximity = DataValidationUtil.validateText(request.getParameter("searchProximity"),
            Action.TEXT, "recherche de proximité");
      String searchType = DataValidationUtil.validateText(request.getParameter("searchType"),
            Action.TEXT, "type de recherche");

      if (StringUtils.isNotBlank(strQuery)) {

        try {
            strQuery = URLDecoder.decode(strQuery, "UTF-8");
        } catch (Exception e) {
            /// Rien à faire
        }
      } else {
        strQuery = "*";
      }

      if (StringUtils.isNotBlank(strQuery)) {
        strQuery = StringUtils.normalizeSpace(strQuery);
      }

      if (StringUtils.isNotBlank(field) && StringUtils.isNotBlank(strQuery)) {
        TargetType targetField = TargetType.valueOf(field);
        SearchRulesDTO rule = new SearchRulesDTO();
        rule.setRuleTarget(targetField);
        rule.setTerm(strQuery);
        if (StringUtils.isNotBlank(proximity)) {
            rule.setProximity(Integer.parseInt(proximity));
        } else {
            rule.setProximity(DEFAULT_PROXIMITY);
        }
        if (("PERTINENCE".equals(sortValue) || StringUtils.isBlank(sortValue))
              && targetField == TargetType.ALL && searchType == null) {

            rule.setType(RuleType.ALL);

        } else {

            if (!"*".equals(strQuery) || searchType != null) {
              if (searchType == null) {
                  rule.setType(targetField.getDefaultRule());
              } else {
                  rule.setType(RuleType.valueOf(searchType));
              }

            } else {
              rule.setType(RuleType.ONE);
            }

        }
        AdvancedSearchDTO dto = new AdvancedSearchDTO();
        SearchRulesGroupDTO group = new SearchRulesGroupDTO();
        group.getRules().add(rule);
        dto.setGroup(group);
        this.query = dto;
      } else {

        if (!"*".equals(strQuery)) {
              this.query = QueryParserUtil.getInstance().generateSearchDtoFromString(strQuery);
          } else if (StringUtils.isNotBlank(request.getParameter("dateSignature"))){
            SearchRulesDTO rule = new SearchRulesDTO();
              rule.setRuleTarget(TargetType.ALL);
              rule.setTerm(strQuery);
              rule.setProximity(DEFAULT_PROXIMITY);
              rule.setType(RuleType.ONE);
              AdvancedSearchDTO dto = new AdvancedSearchDTO();
              SearchRulesGroupDTO group = new SearchRulesGroupDTO();
              group.getRules().add(rule);
              dto.setGroup(group);
              this.query = dto;
          }else {
            this.query = new AdvancedSearchDTO();
          }
      }

      defaultDateRequest = new Date();

      if (query.toStringValue().length() > 500) {
        throw new DataValidationException(
              "La requête saisie est trop longue, veuillez la simplifier");
      }
  }

  public AdvancedSearchDTO getQuery() {
      return query;
  }

  public void setQuery(AdvancedSearchDTO query) {
      this.query = query;
  }

  public boolean isInit() {
      return init;
  }

  public void setInit(boolean init) {
      this.init = init;
  }

  public Integer getPage() {
      return page > 0 ? page : 1;
  }

  public void setPage(Integer page) {
      this.page = page;
  }

  public Integer getPageSize() {
      return pageSize;
  }

  public void setPageSize(Integer pageSize) {
      this.pageSize = pageSize;
  }

  public FacetDTO findFacetForValue(String source) {
      if (mapFacets.containsKey(source)) {
        return mapFacets.get(source);
      } else {
        return null;
      }
  }

  public String getSortValue() {
      return sortValue;
  }

  public void setSortValue(String sortValue) {
      this.sortValue = sortValue;
  }

  public String getSecondSortValue() {
      return secondSortValue;
  }

  public void setSecondSortValue(String secondSortValue) {
      this.secondSortValue = secondSortValue;
  }

  public Map<Object, String> getSortOptions() {
      return sortOptions;
  }

  public void setSortOptions(Map<Object, String> sortOptions) {
      this.sortOptions = sortOptions;
  }

  public boolean hasNoSortingOptions() {

      return sortOptions == null || sortOptions.isEmpty();

  }

  public boolean hasSortingOptions() {

      return sortOptions != null && !sortOptions.isEmpty();

  }

  public Date getDefaultDateRequest() {
      return defaultDateRequest;
  }

  public void setDefaultDateRequest(Date defaultDateRequest) {
      this.defaultDateRequest = defaultDateRequest;
  }

  protected String[] getSelectedFacets(FacetDTO lstFacet) {
      List<String> lstSelected = new ArrayList<>();

      if (lstFacet != null && lstFacet.getValues() != null
            && lstFacet.getValues().entrySet() != null) {
        for (Entry<Object, DetailFacetteDTO> facette : lstFacet.getValues().entrySet()) {
            if (facette.getValue().getCochee()) {
              lstSelected.add(facette.getKey().toString());
            }
        }
      }

      return lstSelected.stream().toArray(String[]::new);
  }

  public String[] getSelectedFacet(String field) {

      return getSelectedFacets(mapFacets.get(field));
  }

  public Map<String, FacetDTO> getMapFacets() {
      return mapFacets;
  }

  public void setMapFacets(Map<String, FacetDTO> mapFacets) {
      this.mapFacets = mapFacets;
  }

  public static EtatJuridique[] getEtatArticlesAffiches() {
      return etatArticlesAffiches;
  }

  public static List<EtatJuridique> getDefaultSelectedEtat() {
      return defaultSelectedEtat;
  }

  public List<FacetDTO> getAdvancedFilter() {
      return advancedFilter;
  }

  public void updateFullFacet(FacetDTO newValues, String key) {
      if (mapFacets.get(key) != null && newValues != null) {
        newValues.setTypeField(CHECK_TYPE);
        mapFacets.remove(key);
        mapFacets.put(key, newValues);
      }
  }

  public Map<String, String[]> getAllSelectedFacetWithNameKey() {
      Map<String, String[]> selectedFacets = new HashMap<>();
      for (Entry<String, FacetDTO> entry : mapFacets.entrySet()) {
        selectedFacets.put(entry.getKey(), getSelectedFacets(entry.getValue()));
      }

      return selectedFacets;
  }

  protected void addAdvancedFacetSingleData(EnumFacet facet, String value) {
      FacetDTO advancedFacet = new FacetDTO();

      advancedFacet.setTypeField(facet.getName());
      DetailFacetteDTO detail = new DetailFacetteDTO();
      detail.setLabel(value);
      advancedFacet.getValues().put(value, detail);
      advancedFilter.add(advancedFacet);
  }

  protected void addAdvancedFacetMultiData(EnumFacet facet, String[] values) {
      FacetDTO advancedFacet = new FacetDTO();

      advancedFacet.setTypeField(facet.getName());
      for (String value : values) {
        DetailFacetteDTO detail = new DetailFacetteDTO();
        if (facet.getEnumFromData(value) != null) {
            detail.setLabel(facet.getEnumFromData(value).getValue());
        } else {
            detail.setLabel(value);
        }
        advancedFacet.getValues().put(value, detail);
      }

      advancedFilter.add(advancedFacet);
  }

  public boolean getAdvancedSearch() {
      return isAdvancedSearch;
  }

}
