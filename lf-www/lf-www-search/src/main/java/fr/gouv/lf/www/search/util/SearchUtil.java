package fr.gouv.lf.www.search.util;

import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.enums.facet.AccoFacet;
import fr.gouv.lf.commons.core.enums.facet.LawDecreeFacet;
import fr.gouv.lf.commons.core.enums.nature.LODANature;
import fr.gouv.lf.commons.core.search.dto.AdvancedSearchDTO;
import fr.gouv.lf.commons.core.search.dto.SearchRulesDTO;
import fr.gouv.lf.commons.core.search.dto.SearchRulesGroupDTO;
import fr.gouv.lf.commons.core.search.enums.GroupOperator;
import fr.gouv.lf.commons.core.search.enums.RuleType;
import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.www.search.dto.ResultContainerDTO;
import fr.gouv.lf.www.shared.dto.DetailFacetteDTO;
import org.apache.commons.lang3.StringUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class SearchUtil {

  private SearchUtil() {
  }

  public static void countNbArticles(String[] articleLegalStatus, ResultContainerDTO lstResults, String field){
      if(articleLegalStatus.length>0 && lstResults!=null){
        try {
            int cpt = 0;
            for (String legalStatus : articleLegalStatus) {
              DetailFacetteDTO detailFacet = lstResults.getFacets().get(field).getValues().get(EtatJuridique.valueOf(legalStatus));
              if (detailFacet != null) {
                  cpt += detailFacet.getNombre();
              }
            }
            if(cpt>0){
              lstResults.setTotalArticleNumber(cpt);
            }
        }catch(Exception e){}
      }
  }

  // Setter la valeur du nombre total de textes lorsque des etats par nature sont selectionnés au prealable
  public static void countNbTextesByNature(String[] texteTitleNature, ResultContainerDTO lstResults, String field){
      int cpt = 0;
      if(texteTitleNature.length>0 && lstResults!=null){
        try {
            for (String legalStatus : texteTitleNature) {
              DetailFacetteDTO detailFacet = lstResults.getFacets().get(field).getValues().get(LODANature.valueOf(legalStatus));
              if (detailFacet != null) {
                  cpt += detailFacet.getNombre();
              }
            }
        }catch(Exception e){}
      }
      else if(lstResults!=null){
        try {
            for (Entry<Object, DetailFacetteDTO> elem : lstResults.getFacets().get(field).getValues().entrySet()) {
              cpt += elem.getValue().getNombre();
            }
        }catch(Exception e){}
      }

      if(cpt>0){
        lstResults.setTotalResultNumber(cpt);
      }
  }

  // Setter la valeur du nombre total de textes lorsque des etats par etatTexte sont selectionnés au prealable
  public static void countNbTextesByEtatJuridique(String[] texteTitleNature, ResultContainerDTO lstResults, String field){
      int cpt = 0;
      if(texteTitleNature.length>0 && lstResults!=null){
        try {
            for (String legalStatus : texteTitleNature) {
              DetailFacetteDTO detailFacet = lstResults.getFacets().get(field).getValues().get(EtatJuridique.valueOf(legalStatus));
              if (detailFacet != null) {
                  cpt += detailFacet.getNombre();
              }
            }
        }catch(Exception e){}
      }
      else if(lstResults!=null){
        try {
            for (Entry<Object, DetailFacetteDTO> elem : lstResults.getFacets().get(field).getValues().entrySet()) {
              cpt += elem.getValue().getNombre();
            }
        }catch(Exception e){}
      }

      if(cpt>0){
        lstResults.setTotalResultNumber(cpt);
      }
  }
}
