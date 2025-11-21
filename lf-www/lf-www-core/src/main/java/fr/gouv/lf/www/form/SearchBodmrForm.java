package fr.gouv.lf.www.form;

import java.io.Serializable;
import java.util.Collections;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

import fr.gouv.lf.commons.core.enums.facet.ListBodmrFacet;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.impl.enums.sort.BodmrSort;
import fr.gouv.lf.www.shared.dto.DetailFacetteDTO;
import fr.gouv.lf.www.shared.dto.FacetDTO;
import jakarta.servlet.http.HttpServletRequest;

public class SearchBodmrForm extends SearchForm implements Serializable{

  /**
   *
   */
  private static final long serialVersionUID = -5355011746040848162L;

  public SearchBodmrForm(SearchBodmrForm clone) {
        Map<Object, DetailFacetteDTO> mapYears = new TreeMap<>(Collections.reverseOrder());
        mapYears.putAll(clone.getFacettesYearPubli().getValues());
        FacetDTO facetYears = new FacetDTO();
        facetYears.setTypeField("check");
        facetYears.checkIfThereAreSelectedValues();
        facetYears.setValues(mapYears);
        facetYears.setReverseOrder(true);

        mapFacets.put(ListBodmrFacet.YEARS.getName(), facetYears);
        this.page = clone.getPage();
        this.pageSize = clone.getPageSize();
        this.query = clone.getQuery();
        this.sortOptions = clone.getSortOptions();
        this.sortValue = clone.getSortValue();
        this.init = clone.isInit();
    }


  public SearchBodmrForm(HttpServletRequest req) {

    super(req);

    initMapFacet();

    initSortOptions();

    String pageParam = DataValidationUtil.validateText(req.getParameter("page"), Action.TEXT,
              "numéro de page");

        if (pageParam != null && pageParam.matches("^[0-9]+$")) {
          this.page = Integer.parseInt(pageParam);
        } else {
          this.page = 1;
        }
        // XXX : Data validation
        String pageSizeParam = DataValidationUtil.validateText(req.getParameter("pageSize"),
              Action.TEXT, "nombre d'élément par page");
        if (pageSizeParam != null) {
          this.pageSize = Integer.parseInt(pageSizeParam);
        }

    this.sortValue = DataValidationUtil.validateText(req.getParameter("sortValue"), Action.TEXT,
        "valeur de tri");
    if (this.sortValue == null) {
      this.sortValue = BodmrSort.PUBLICATION_DATE_DESC.toString();
    }

    // XXX : Data validation
    String[] years = DataValidationUtil
        .validateText(req.getParameterValues(ListBodmrFacet.YEARS.getName()), Action.TEXT);
    if (years != null) {
      for (String year : years) {
        DetailFacetteDTO detailYear = new DetailFacetteDTO();
        detailYear.setCochee(true);
        detailYear.setLabel(year);
        detailYear.setNombre(-1);
        mapFacets.get(ListBodmrFacet.YEARS.getName()).getValues()
        .put(detailYear.getLabel(), detailYear);
      }
      mapFacets.get(ListBodmrFacet.YEARS.getName()).checkIfThereAreSelectedValues();
    }

  }

    private void initMapFacet() {

        Map<Object, DetailFacetteDTO> mapYears = new TreeMap<>(Collections.reverseOrder());
        FacetDTO facetYears = new FacetDTO();
        facetYears.setTypeField("check");
        facetYears.checkIfThereAreSelectedValues();
        facetYears.setValues(mapYears);
        facetYears.setReverseOrder(true);

        mapFacets.put(ListBodmrFacet.YEARS.getName(), facetYears);
    }

    private void initSortOptions() {

      sortOptions.put(BodmrSort.PUBLICATION_DATE_DESC, "result.sort.publicationanteChrono");
      sortOptions.put(BodmrSort.PUBLICATION_DATE_ASC, "result.sort.publicationchrono");
    }

    public SearchBodmrForm() {
      super();
      // Initialisation des parametres de tri (par dates).
      initSortOptions();
      // Initialisation des facettes (année).
      initMapFacet();
    }

    public String[] getSelectedFacetYearPubli() {

        return getSelectedFacets(mapFacets.get(ListBodmrFacet.YEARS.getName()));
    }

    public FacetDTO getFacettesYearPubli() {
        return mapFacets.get(ListBodmrFacet.YEARS.getName());
    }

    public void updateFacetYearPubli(FacetDTO year) {
        if (mapFacets.get(ListBodmrFacet.YEARS.getName()) != null && year != null) {

          for (Entry<Object, DetailFacetteDTO> elem : mapFacets
                .get(ListBodmrFacet.YEARS.getName()).getValues().entrySet()) {
              DetailFacetteDTO detailYear = new DetailFacetteDTO();
              detailYear.setLabel(elem.getValue().getLabel());
              detailYear.setNombre(elem.getValue().getNombre());
              mapFacets.get(ListBodmrFacet.YEARS.getName()).getValues()
                    .put(detailYear.getLabel(), detailYear);
          }

          mapFacets.get(ListBodmrFacet.YEARS.getName()).checkIfThereAreSelectedValues();
        }
    }

}
