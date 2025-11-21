package fr.gouv.lf.www.form;

import java.io.Serializable;
import java.util.Collections;
import java.util.Date;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import fr.gouv.lf.commons.core.enums.facet.ListDocsAdminsFacet;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.www.shared.dto.DetailFacetteDTO;
import fr.gouv.lf.www.shared.dto.FacetDTO;

@Component
@SessionScope
public class SearchDocAdminForm extends SearchForm implements Serializable {

  /**
   *
   */
  private static final long serialVersionUID = 1L;

  public SearchDocAdminForm(SearchDocAdminForm clone) {
      Map<Object, DetailFacetteDTO> mapYears = new TreeMap<>(Collections.reverseOrder());
      mapYears.putAll(clone.getFacettesYearPubli().getValues());
      FacetDTO facetYears = new FacetDTO();
      facetYears.setTypeField("check");
      facetYears.checkIfThereAreSelectedValues();
      facetYears.setValues(mapYears);
      facetYears.setReverseOrder(true);

      mapFacets.put(ListDocsAdminsFacet.YEARS.getName(), facetYears);
      this.page = clone.getPage();
      this.pageSize = clone.getPageSize();
      this.query = clone.getQuery();
      this.sortOptions = clone.getSortOptions();
      this.sortValue = clone.getSortValue();
      this.init = clone.isInit();
  }

  public SearchDocAdminForm(HttpServletRequest req) {

      super(req);
      initMapFacet();

      // XXX : Data validation
      String[] years = DataValidationUtil
            .validateText(req.getParameterValues(ListDocsAdminsFacet.YEARS.getName()), Action.TEXT);
      if (years != null) {
        for (String year : years) {
            DetailFacetteDTO detailYear = new DetailFacetteDTO();
            detailYear.setCochee(true);
            detailYear.setLabel(year);
            detailYear.setNombre(-1);
            mapFacets.get(ListDocsAdminsFacet.YEARS.getName()).getValues()
                  .put(detailYear.getLabel(), detailYear);
        }
        mapFacets.get(ListDocsAdminsFacet.YEARS.getName()).checkIfThereAreSelectedValues();
      }

  }

  private void initMapFacet() {

      Map<Object, DetailFacetteDTO> mapYears = new TreeMap<>(Collections.reverseOrder());
      FacetDTO facetYears = new FacetDTO();
      facetYears.setTypeField("check");
      facetYears.checkIfThereAreSelectedValues();
      facetYears.setValues(mapYears);
      facetYears.setReverseOrder(true);

      mapFacets.put(ListDocsAdminsFacet.YEARS.getName(), facetYears);
  }

  public SearchDocAdminForm() {
      super();
      if (defaultDateRequest == null) {
        defaultDateRequest = new Date();
      }

      sortOptions = new TreeMap<>();
      initMapFacet();

  }

  public String[] getSelectedFacetYearPubli() {

      return getSelectedFacets(mapFacets.get(ListDocsAdminsFacet.YEARS.getName()));
  }

  public FacetDTO getFacettesYearPubli() {
      return mapFacets.get(ListDocsAdminsFacet.YEARS.getName());
  }

  public void updateFacetYearPubli(FacetDTO year) {
      if (mapFacets.get(ListDocsAdminsFacet.YEARS.getName()) != null && year != null) {

        for (Entry<Object, DetailFacetteDTO> elem : mapFacets
              .get(ListDocsAdminsFacet.YEARS.getName()).getValues().entrySet()) {
            DetailFacetteDTO detailYear = new DetailFacetteDTO();
            detailYear.setLabel(elem.getValue().getLabel());
            detailYear.setNombre(elem.getValue().getNombre());
            mapFacets.get(ListDocsAdminsFacet.YEARS.getName()).getValues()
                  .put(detailYear.getLabel(), detailYear);
        }

        mapFacets.get(ListDocsAdminsFacet.YEARS.getName()).checkIfThereAreSelectedValues();
      }
  }

}
