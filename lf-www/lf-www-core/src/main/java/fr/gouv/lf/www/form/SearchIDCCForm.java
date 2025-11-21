package fr.gouv.lf.www.form;

import java.io.Serializable;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TreeMap;

import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.collections.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import com.google.common.collect.Lists;

import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.enums.TextesBase;
import fr.gouv.lf.commons.core.enums.facet.ListConventionsFacet;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil;
import fr.gouv.lf.commons.core.util.validation.DataValidationUtil.Action;
import fr.gouv.lf.commons.impl.enums.sort.ConventionsListSort;
import fr.gouv.lf.commons.impl.enums.sort.LawDecreeReleaseDateSort;
import fr.gouv.lf.www.shared.dto.DetailFacetteDTO;
import fr.gouv.lf.www.shared.dto.FacetDTO;

@Component
@SessionScope
public class SearchIDCCForm extends SearchForm implements Serializable {

  /**
   *
   */
  private static final long serialVersionUID = 1L;
  private String typeRecherche = null;
  private String origineFacet = null;
  private String dateSignature = null;
  private String datePublication = null;
  private String dateVersion = null;
  private String idcc = null;
  private String titre = null;



  protected static EtatJuridique[] etatTextesAffiches = { EtatJuridique.VIGUEUR,
        EtatJuridique.VIGUEUR_ETEN, EtatJuridique.VIGUEUR_NON_ETEN, EtatJuridique.VIGUEUR_DIFF,
        EtatJuridique.ABROGE, EtatJuridique.MODIFIE, EtatJuridique.PERIME, EtatJuridique.DENONCE,
        EtatJuridique.REMPLACE };

  protected static EtatJuridique[] defaultUrlChoicesLegalStatus = {
    EtatJuridique.VIGUEUR, EtatJuridique.VIGUEUR_ETEN, EtatJuridique.VIGUEUR_NON_ETEN,
    EtatJuridique.ABROGE, EtatJuridique.MODIFIE, EtatJuridique.PERIME, EtatJuridique.DENONCE,
    EtatJuridique.REMPLACE
  };

  protected static List<EtatJuridique> defaultSelectedEtat = Lists.newArrayList(
        EtatJuridique.VIGUEUR, EtatJuridique.VIGUEUR_NON_ETEN, EtatJuridique.VIGUEUR_ETEN);

  protected static List<String> defaultSelectedTypeTexte = Lists.newArrayList(
          ListConventionsFacet.TEXTE_BASE.name());


  public SearchIDCCForm(SearchIDCCForm clone) {
      this.datePublication = clone.getDatePublication();
      this.dateSignature = clone.getDateSignature();
      this.dateVersion = clone.getDateVersion();
      this.mapFacets = clone.getMapFacets();
      this.page = clone.getPage();
      this.pageSize = clone.getPageSize();
      this.query = clone.getQuery();
      this.sortOptions = clone.getSortOptions();
      this.sortValue = clone.getSortValue();
      this.secondSortValue = clone.getSecondSortValue();
      this.typeRecherche = clone.getTypeRecherche();
      this.origineFacet = clone.getOrigineFacet();
      this.init = clone.isInit();
  }

  public SearchIDCCForm(HttpServletRequest req) {

      this();

      // XXX : Data validation
      this.datePublication = DataValidationUtil.validatePeriod(req.getParameter("datePublication"),
            "date de publication");
      this.dateSignature = DataValidationUtil.validatePeriod(req.getParameter("dateSignature"),
            "date de signature");
      this.dateVersion = DataValidationUtil.validatePeriod(req.getParameter("dateVersion"),
            "date de version");
      this.origineFacet = DataValidationUtil.validateText(req.getParameter("origineFacet"),
            Action.TEXT, "origine de la facette");
      this.idcc = DataValidationUtil.validateText(req.getParameter("idcc_suggest"),
            Action.TEXT, "idcc");
      this.titre = DataValidationUtil.validateText(req.getParameter("titre_suggest"),
              Action.TEXT, "titre du texte");
      this.init = DataValidationUtil.validateBool(req.getParameter("init"));


      // XXX : Data validation
      this.sortValue = DataValidationUtil.validateText(req.getParameter("sortValue"), Action.TEXT,
            "valeur de tri");

      if (this.sortValue == null) {
        this.sortValue = LawDecreeReleaseDateSort.SIGNATURE_DATE_DESC.toString();
      }

      // [ALM-901][Mantis-13129] Ajout d'un second critere de trie lors de la recherche
      if (this.sortValue.equals(LawDecreeReleaseDateSort.SIGNATURE_DATE_ASC.toString())) {
        this.secondSortValue = LawDecreeReleaseDateSort.ID_ASC.toString();
      }else {
        this.secondSortValue = LawDecreeReleaseDateSort.ID_DESC.toString();
      }

      // XXX : Data validation
      this.typeRecherche = DataValidationUtil.validateText(req.getParameter("typeRecherche"),
            Action.TEXT, "type de recherche");
      if (StringUtils.isBlank(typeRecherche)) {
        typeRecherche = "etat";
      }

      String[] texteBase = DataValidationUtil.validateText(
              req.getParameterValues(ListConventionsFacet.TEXTE_BASE.getName()), Action.TEXT);

      if (texteBase != null ) {
              getFacetteTexteBase().updateFacets(texteBase);
      } else if (init) {
              getFacetteTexteBase().updateFacets(
                  defaultSelectedTypeTexte.stream().toArray(String[]::new));
      }

      String[] legalStatus = DataValidationUtil.validateText(
            req.getParameterValues(ListConventionsFacet.LEGAL_STATUS.getName()), Action.TEXT);
      if (init) {
          getFacettesEtatTextes().updateFacets(
                defaultSelectedEtat.stream().map(EtatJuridique::toString).toArray(String[]::new));
      }
      else if (legalStatus != null && !init) {
        // Chargement de la facette en tenant compte des valeurs presentes par defaut (dans l'URL).
        loadFacetAndUpdateContent(legalStatus, ListConventionsFacet.LEGAL_STATUS.getName(), texteBase.length > 0);
        // Les nouveaux elements sont coches si selectionnes cotes IHM.
        getFacettesEtatTextes().updateFacets(legalStatus);
      }

      chargeFacettesMotsCles(DataValidationUtil.validateText(
            req.getParameterValues(ListConventionsFacet.MOTS_CLES.getName()), Action.TEXT));

      super.initCommonFields(req);
  }

    private void loadFacetAndUpdateContent(String[] extractedValues, String facetName, boolean isTextBaseSelected) {
        // Recuperation du contenu initial de la facette cible.
        FacetDTO originalContentFacetDTO = this.mapFacets.get(facetName);
        if (originalContentFacetDTO != null) {
            // Recuperation des valeurs pouvant etre presentes dans le facetDTO.
            Map<Object, DetailFacetteDTO> detailsMap = MapUtils.isNotEmpty(originalContentFacetDTO.getValues())
                    ? originalContentFacetDTO.getValues()
                    : new HashMap<>();
            for (String extractedValue : extractedValues) {
                if (isNotOneOfSelectedTexteState(extractedValue)) {
                    detailsMap.put(extractedValue, createDetailFacetteDTO(extractedValue));
                }
            }
            // Workaround : si la facette de textes de base est cochee, on affiche par defautl MODIFIE, valorise a 1
            // et fixe a 0 si pas de document de ce type dans ES.
            if (isTextBaseSelected) {
                detailsMap.put(EtatJuridique.MODIFIE, createDetailFacetteDTO(EtatJuridique.MODIFIE.getValue()));
            }
            originalContentFacetDTO.setValues(detailsMap);
            // Mise a jour de la map avec toutes les valeurs de facettes.
            this.mapFacets.put(facetName, originalContentFacetDTO);
        }
    }

    private DetailFacetteDTO createDetailFacetteDTO(String textState) {
        DetailFacetteDTO facetDetails = new DetailFacetteDTO();
        facetDetails.setLabel(textState);
        facetDetails.setNombre(1);
        facetDetails.setCochee(false);
        return facetDetails;
    }

    private boolean isNotOneOfSelectedTexteState(String textState) {
        return StringUtils.isNotEmpty(textState) && !Arrays.asList(defaultUrlChoicesLegalStatus).contains(EtatJuridique.getEnumFromString(textState));
    }

  private void chargeFacettesMotsCles(String[] selectList) {
      if ((selectList != null) && (selectList.length > 0)) {
        Map<Object, DetailFacetteDTO> motsClefs = new HashMap<>();
        for (String element : selectList) {
            DetailFacetteDTO facette = new DetailFacetteDTO();
            facette.setLabel(element);
            facette.setNombre(1);
            facette.setCochee(true);
            motsClefs.put(element, facette);
        }
        getFacettesMotsCles().setValues(motsClefs);
      }
  }

  public SearchIDCCForm() {
      super();
      if (defaultDateRequest == null) {
        defaultDateRequest = new Date();
      }

      typeRecherche = "etat";

      sortOptions = new TreeMap<>();

      sortOptions.put(ConventionsListSort.DATE_UPDATE, "result.sort.derniereMAJ");
      sortOptions.put(ConventionsListSort.SIGNATURE_DATE_ASC, "result.sort.sigchrono");
      sortOptions.put(ConventionsListSort.SIGNATURE_DATE_DESC, "result.sort.siganteChrono");

      FacetDTO facettesNatures = new FacetDTO();
      facettesNatures.setTypeField(CHECK_TYPE);

      FacetDTO facettesEtatTextes = new FacetDTO();
      facettesEtatTextes.setTypeField(CHECK_TYPE);
      Map<Object, DetailFacetteDTO> mapDetailFacetEtatTextes = new LinkedHashMap<>();
        for(EtatJuridique etat: defaultUrlChoicesLegalStatus) {
        DetailFacetteDTO detail = new DetailFacetteDTO();
        detail.setCochee(false);
        detail.setNombre(1);
        detail.setLabel(etat.getValue());
        mapDetailFacetEtatTextes.put(etat, detail);

      }
      facettesEtatTextes.setValues(mapDetailFacetEtatTextes);
      mapFacets.put(ListConventionsFacet.LEGAL_STATUS.getName(), facettesEtatTextes);


      FacetDTO facetteTexteBase = new FacetDTO();
      facetteTexteBase.setTypeField(CHECK_TYPE);
      Map<Object, DetailFacetteDTO> mapFacetteTexteBase = new LinkedHashMap<>();
      DetailFacetteDTO detail = new DetailFacetteDTO();
      detail.setCochee(true);
      detail.setNombre(0);
      detail.setLabel(TextesBase.TEXTE_BASE.getValue());
      mapFacetteTexteBase.put(TextesBase.TEXTE_BASE.name(), detail);

      facetteTexteBase.setValues(mapFacetteTexteBase);
      mapFacets.put(ListConventionsFacet.TEXTE_BASE.getName(), facetteTexteBase);

      FacetDTO facettesMotsCles = new FacetDTO();
      facettesMotsCles.setTypeField(CHECK_TYPE);

      mapFacets.put(ListConventionsFacet.MOTS_CLES.getName(), facettesMotsCles);

  }

  public String getTypeRecherche() {
      return typeRecherche;
  }

  public void setTypeRecherche(String typeRecherche) {
      this.typeRecherche = typeRecherche;
  }

  public String getDateSignature() {
      return dateSignature;
  }

  public void setDateSignature(String dateSignature) {
      this.dateSignature = dateSignature;
  }

  public String getDatePublication() {
      return datePublication;
  }

  public void setDatePublication(String datePublication) {
      this.datePublication = datePublication;
  }

  public String getDateVersion() {
      return dateVersion;
  }

  public void setDateVersion(String dateVersion) {
      this.dateVersion = dateVersion;
  }

  public String[] getSelectedFacetEtatTexte() {

      return getSelectedFacets(mapFacets.get(ListConventionsFacet.LEGAL_STATUS.getName()));
  }

  public FacetDTO getFacettesEtatTextes() {
      return mapFacets.get(ListConventionsFacet.LEGAL_STATUS.getName());
  }

  public FacetDTO getFacettesMotsCles() {
      return mapFacets.get(ListConventionsFacet.MOTS_CLES.getName());
  }

  public String[] getSelectedFacetteTexteBase() {
      return getSelectedFacet(ListConventionsFacet.TEXTE_BASE.getName());
  }

  public FacetDTO getFacetteTexteBase() {
      return mapFacets.get(ListConventionsFacet.TEXTE_BASE.getName());
  }



  public void updateFacetEtatTexte(FacetDTO texte) {
      if (mapFacets.get(ListConventionsFacet.LEGAL_STATUS.getName()) != null && texte != null) {
        for (Entry<Object, DetailFacetteDTO> elem : mapFacets
              .get(ListConventionsFacet.LEGAL_STATUS.getName()).getValues().entrySet()) {
            elem.getValue().setNombre(texte.getValues().get(elem.getKey()).getNombre());
        }
      }
  }


  public void updateFacetTexteBase(FacetDTO texte) {
          if (mapFacets.get(ListConventionsFacet.LEGAL_STATUS.getName()) != null && texte != null) {
            for (Entry<Object, DetailFacetteDTO> elem : mapFacets
                  .get(ListConventionsFacet.LEGAL_STATUS.getName()).getValues().entrySet()) {
                elem.getValue().setNombre(texte.getValues().get(elem.getKey()).getNombre());
            }
          }
      }

  @Override
  public boolean hasNoSortingOptions() {
      return false;
  }

  public String getOrigineFacet() {
      return origineFacet;
  }

  public void setOrigineFacet(String origineFacet) {
      this.origineFacet = origineFacet;
  }

  public Date getDateVersionFormatted() {
      Date date = new Date();
      SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
      if (this.dateVersion != null) {
        try {
            date = sdf.parse(this.dateVersion);

        } catch (ParseException e) {
            date = new Date();
        }
      }

      return date;
  }

  @Override
  public Date getDefaultDateRequest() {

      return getDateVersionFormatted();
  }

  public String getIdcc() {
      return idcc;
  }

  public void setIdcc(String idcc) {
      this.idcc = idcc;
  }

  public String getTitre() {
      return titre;
  }

  public void setTitre(String titre) {
      this.titre = titre;
  }
}
