package fr.gouv.lf.www.shared.dto;

import java.util.List;
import java.util.stream.Collectors;

import com.google.common.collect.Lists;

import fr.gouv.lf.commons.core.enums.facet.AccoFacet;
import fr.gouv.lf.commons.core.enums.facet.CetatFacet;
import fr.gouv.lf.commons.core.enums.facet.CircFacet;
import fr.gouv.lf.commons.core.enums.facet.CodeFacet;
import fr.gouv.lf.commons.core.enums.facet.ConstitFacet;
import fr.gouv.lf.commons.core.enums.facet.JorfFacet;
import fr.gouv.lf.commons.core.enums.facet.JufiFacet;
import fr.gouv.lf.commons.core.enums.facet.CnilFacet;
import fr.gouv.lf.commons.core.enums.facet.JuriFacet;
import fr.gouv.lf.commons.core.enums.facet.KaliFacet;
import fr.gouv.lf.commons.core.enums.facet.LawDecreeFacet;
import fr.gouv.lf.commons.core.search.enums.TargetType;

public enum SearchConfig {
  CODE_CONFIG(
        SearchBase.CODE,
        Lists.newArrayList(TargetType.ALL, TargetType.TITLE, TargetType.ARTICLE, TargetType.TABLE,
              TargetType.NUM_ARTICLE),
        Lists.newArrayList(TargetType.ALL, TargetType.TITLE, TargetType.TABLE, TargetType.ARTICLE),
        TargetType.ALL,
        Lists.newArrayList(new FacetDefinition(CodeFacet.NOM_CODE.getName(), "codeFacetteNom",
              "codeNomFacet", "list")),
        true),
  LODA_CONFIG(
        SearchBase.LODA,
        Lists.newArrayList(TargetType.ALL, TargetType.TITLE, TargetType.NUM_ARTICLE,
              TargetType.ARTICLE, TargetType.VISA_NOTICE, TargetType.NUM, TargetType.NOR,
              TargetType.SIGNATURE),
        Lists.newArrayList(TargetType.ALL, TargetType.TITLE, TargetType.ARTICLE, TargetType.VISA,
              TargetType.NOTICE, TargetType.VISA_NOTICE, TargetType.NOTA, TargetType.TRAVAUX_PREP,
              TargetType.SIGNATURE),
        TargetType.ALL,
        Lists.newArrayList(
              new FacetDefinition(LawDecreeFacet.NATURE.getName(), "lodaFacetteNature",
                    "lodaNatureFacet", "list"),
              new FacetDefinition(LawDecreeFacet.DATE_SIGNATURE.getName(), "lodaDateSignature",
                    LawDecreeFacet.DATE_SIGNATURE.getName(), "date", "ds-unique"),
              new FacetDefinition(LawDecreeFacet.DATE_PUBLICATION.getName(), "lodaDatePublication",
                    LawDecreeFacet.DATE_PUBLICATION.getName(), "date", "ds-unique")),
        true),
  JORF_CONFIG(
        SearchBase.JORF,
        Lists.newArrayList(TargetType.ALL, TargetType.TITLE, TargetType.NOR, TargetType.NUM,
              TargetType.NUM_ARTICLE, TargetType.ARTICLE, TargetType.VISA_NOTICE,
              TargetType.SIGNATURE),
        Lists.newArrayList(TargetType.ALL, TargetType.TITLE, TargetType.ARTICLE, TargetType.VISA,
              TargetType.NOTICE, TargetType.VISA_NOTICE, TargetType.NOTA, TargetType.TRAVAUX_PREP,
              TargetType.SIGNATURE),
        TargetType.ALL,
        Lists.newArrayList(
              new FacetDefinition(JorfFacet.NATURE.getName(), "jorfFacetteNature", "jorfTypoFacet",
                    "list"),
              new FacetDefinition(JorfFacet.DATE_SIGNATURE.getName(), "jorfDateSignature",
                    JorfFacet.DATE_SIGNATURE.getName(), "date", "ds-unique"),
              new FacetDefinition(JorfFacet.DATE_PUBLICATION.getName(), "jorfDatePublication",
                    JorfFacet.DATE_PUBLICATION.getName(), "date", "ds-unique")),
        true),
  CIRC_CONFIG(
        SearchBase.CIRC,
        Lists.newArrayList(TargetType.ALL, TargetType.TITLE, TargetType.NOR),
        Lists.newArrayList(TargetType.ALL, TargetType.TITLE, TargetType.RESUME_CIRC,
              TargetType.TEXTE_REF),
        TargetType.ALL,
        Lists.newArrayList(new FacetDefinition(CircFacet.DATE_SIGNATURE.getName(),
              "circDateSignature", CircFacet.DATE_SIGNATURE.getName(), "date", "ds-unique")),
        true),
  ACCO_CONFIG(
        SearchBase.ACCO,
        Lists.newArrayList(TargetType.ALL, TargetType.RAISON_SOCIALE, TargetType.IDCC,
              TargetType.TITLE),
        Lists.newArrayList(TargetType.ALL, TargetType.RAISON_SOCIALE, TargetType.TITLE),
        TargetType.ALL,
        Lists.newArrayList(new FacetDefinition(AccoFacet.DATE_SIGNATURE.getName(),
              "accoDateSignature", AccoFacet.DATE_SIGNATURE.getName(), "date", "ds-unique")),
        true),
  CONSTIT_CONFIG(
        SearchBase.CONSTIT,
        Lists.newArrayList(TargetType.ALL, TargetType.TITLE, TargetType.NUM_DEC, TargetType.TEXTE),
        Lists.newArrayList(TargetType.ALL, TargetType.TITLE, TargetType.TEXTE),
        TargetType.ALL,
        Lists.newArrayList(new FacetDefinition(ConstitFacet.DATE_DECISION.getName(),
              "constitDateDecision", ConstitFacet.DATE_DECISION.getName(), "date", "ds-unique")),
        true),
  CETAT_CONFIG(
        SearchBase.CETAT,
        Lists.newArrayList(TargetType.ALL, TargetType.TITLE, TargetType.NUM_DEC,
              TargetType.ABSTRATS, TargetType.TEXTE),
        Lists.newArrayList(TargetType.ALL, TargetType.TITLE, TargetType.TEXTE, TargetType.ABSTRATS,
              TargetType.RESUMES),
        TargetType.ALL,
        Lists.newArrayList(
              new FacetDefinition(CetatFacet.JURIDICTION_NATURE.getName(), "cetatNomJurisFacet",
                    "nomJurisFacet", "list"),
              new FacetDefinition(CetatFacet.PUBLICATION_RECUEIL.getName(),
                    "cetatPublicationFacet", "publicationFacet", "list"),
              new FacetDefinition(CetatFacet.DATE_DECISION.getName(), "cetatDateDecision",
                    CetatFacet.DATE_DECISION.getName(), "date", "ds-unique")),
        true),
  JURI_CONFIG(
        SearchBase.JURI,
        Lists.newArrayList(TargetType.ALL, TargetType.TITLE, TargetType.NUM_AFFAIRE,
              TargetType.ABSTRATS, TargetType.TEXTE),
        Lists.newArrayList(TargetType.ALL, TargetType.TITLE, TargetType.TEXTE, TargetType.ABSTRATS,
              TargetType.RESUMES),
        TargetType.ALL,
        Lists.newArrayList(
              new FacetDefinition(JuriFacet.JURIDICTION_JUDICIAIRE.getName(),
                    "facetJuridictionJudiciaire", "facetteJuridiction", "list"),
              new FacetDefinition(JuriFacet.DATE_DECISION.getName(), "juriDateDecision",
                    JuriFacet.DATE_DECISION.getName(), "date", "ds-unique")),
        true),
  JUFI_CONFIG(
    SearchBase.JUFI,
    Lists.newArrayList(TargetType.ALL, TargetType.TITLE, TargetType.NUM_DEC, TargetType.ABSTRATS, TargetType.TEXTE),
    Lists.newArrayList(TargetType.ALL, TargetType.TITLE, TargetType.NUM_DEC, TargetType.ABSTRATS, TargetType.TEXTE),
    TargetType.ALL,
    Lists.newArrayList(
      new FacetDefinition(JufiFacet.JURIDICTION_NATURE.getName(), "jufiNomJurisFacet", "nomJurisFacet", "list"),
      new FacetDefinition(JufiFacet.PUBLICATION_RECUEIL.getName(), "jufiPublicationFacet", "publicationFacet", "list"),
      new FacetDefinition(JufiFacet.DATE_DECISION.getName(), "jufiDateDecision", JufiFacet.DATE_DECISION.getName(), "date", "ds-unique")),
    true),
  KALI_CONFIG(
        SearchBase.KALI,
        Lists.newArrayList(TargetType.ALL, TargetType.TITLE, TargetType.ARTICLE, TargetType.IDCC),
        Lists.newArrayList(TargetType.ALL, TargetType.TITLE, TargetType.ARTICLE,
              TargetType.MOTS_CLES),
        TargetType.ALL,
        Lists.newArrayList(
              new FacetDefinition(KaliFacet.DATE_SIGNATURE.getName(), "kaliDateSignature",
                    KaliFacet.DATE_SIGNATURE.getName(), "date", "ds-unique"),
              new FacetDefinition(KaliFacet.DATE_PUBLICATION.getName(), "kaliDatePublication",
                    KaliFacet.DATE_PUBLICATION.getName(), "date", "ds-unique")),
        true),
  CNIL_CONFIG(
        SearchBase.CNIL,
        Lists.newArrayList(TargetType.ALL, TargetType.TITLE, TargetType.NOR, TargetType.NUM_DELIB),
        Lists.newArrayList(TargetType.ALL, TargetType.TITLE, TargetType.TEXTE),
        TargetType.ALL,
    Lists.newArrayList(
        new FacetDefinition(CnilFacet.NATURE_DELIB.getName(), "cnilFacetteNatureDelib", CnilFacet.NATURE_DELIB.getName(), "list"),
        new FacetDefinition(CnilFacet.DATE_DELIB.getName(), "cnilTimeInterval", CnilFacet.DATE_DELIB.getName(), "date", "ds-range2")),
      true),
  ALL_CONFIG(
        SearchBase.ALL,
        Lists.newArrayList(TargetType.ALL, TargetType.TITLE),
        Lists.newArrayList(TargetType.ALL, TargetType.TITLE),
        TargetType.ALL,
        Lists.newArrayList(),
        false);

  private SearchBase base;
  private List<TargetType> lstTargetField;
  private List<TargetType> lstAdvancedTargetField;
  private List<FacetDefinition> allFacets;
  private TargetType defaultTarget;
  private boolean facetted;

  private SearchConfig(SearchBase base, List<TargetType> lstTargetField,
        List<TargetType> lstAdvancedTargetField, TargetType defaultTarget,
        List<FacetDefinition> allFacets, boolean facetted) {
      this.base = base;
      this.lstTargetField = lstTargetField;
      this.lstAdvancedTargetField = lstAdvancedTargetField;
      this.defaultTarget = defaultTarget;
      this.facetted = facetted;
      this.allFacets = allFacets;

  }

  public SearchBase getBase() {
      return base;
  }

  public List<TargetType> getLstTargetField() {
      return lstTargetField;
  }

  public TargetType getDefaultTarget() {
      return defaultTarget;
  }

  public static SearchConfig findConfigByBase(SearchBase base) {
      SearchConfig config = null;

      for (SearchConfig sConfig : SearchConfig.values()) {
        if (sConfig.getBase().equals(base)) {
            config = sConfig;
        }

      }

      return config;
  }

  public boolean isFacetted() {
      return facetted;
  }

  public String stringifyTarget() {

      return lstTargetField.stream().map(TargetType::toString).collect(Collectors.joining(","));

  }

  public String stringifyAdvancedTarget() {

      return lstAdvancedTargetField.stream().map(TargetType::toString)
            .collect(Collectors.joining(","));

  }

  public List<FacetDefinition> getAllFacets() {
      return allFacets;
  }

  public List<TargetType> getLstAdvancedTargetField() {
      return lstAdvancedTargetField;
  }

}
