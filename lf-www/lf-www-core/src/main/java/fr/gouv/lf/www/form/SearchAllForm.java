package fr.gouv.lf.www.form;

import java.io.Serializable;
import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import fr.gouv.lf.commons.core.enums.Fond;
import fr.gouv.lf.commons.core.enums.facet.AllFacet;
import fr.gouv.lf.commons.core.search.enums.RuleType;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.impl.enums.sort.AllSort;
import fr.gouv.lf.www.shared.dto.DetailFacetteDTO;
import fr.gouv.lf.www.shared.dto.FacetDTO;

@Component
@SessionScope
public class SearchAllForm extends SearchForm implements Serializable {

  /**
   *
   */
  private static final long serialVersionUID = -8187903138843768274L;

  public SearchAllForm() {
      super();
      initMapFacet();

  }

  public SearchAllForm(SearchAllForm clone) {
      this.page = clone.getPage();
      this.pageSize = clone.getPageSize();
      this.query = clone.getQuery();
      this.sortOptions = clone.getSortOptions();
      this.sortValue = clone.getSortValue();
      this.secondSortValue = clone.getSecondSortValue();
      this.init = clone.isInit();
      this.mapFacets = clone.getMapFacets();

  }

  public SearchAllForm(HttpServletRequest req) {

      sortValue = AllSort.PERTINENCE.toString();

      // [ALM-901][Mantis-13129] Ajout d'un second critere de trie lors de la recherche
      if (this.sortValue.equals(AllSort.PERTINENCE.toString())) {
        this.secondSortValue = AllSort.ID_DESC.toString();
      }

      super.initCommonFields(req);
      initMapFacet();

      this.init = DataValidationUtil.validateBool(req.getParameter("init"));

      if (StringUtils.isNotBlank(req.getParameter("searchField")) && init) {
        query.getGroup().getRules().get(0).setType(RuleType.ALL);
      }

      getFacetteFonds().updateFacets(DataValidationUtil
            .validateText(req.getParameterValues(AllFacet.FOND.getName()), Action.TEXT));
  }

  private void initMapFacet() {
      FacetDTO facettes = new FacetDTO();
      facettes.setTypeField(CHECK_TYPE);
      Map<Object, DetailFacetteDTO> mapDetailFacetPublicationRecueil = new LinkedHashMap<>();
      for (Fond fond : Fond.values()) {

        DetailFacetteDTO detail = new DetailFacetteDTO();
        detail.setCochee(false);
        detail.setNombre(-1);
        detail.setLabel(fond.getValue());

        mapDetailFacetPublicationRecueil.put(fond, detail);

      }
      facettes.setValues(mapDetailFacetPublicationRecueil);
      mapFacets.put(AllFacet.FOND.getName(), facettes);
  }

  public FacetDTO getFacetteFonds() {
      return mapFacets.get(AllFacet.FOND.getName());
  }

  public String[] getSelectedFacetFond() {

      return getSelectedFacet(AllFacet.FOND.getName());
  }

  public void updateFacetFond(FacetDTO facette) {
      if (mapFacets.get(AllFacet.FOND.getName()) != null && facette != null) {
        updateFullFacet(facette, AllFacet.FOND.getName());
      }
  }

}
