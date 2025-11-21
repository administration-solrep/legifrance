package fr.gouv.lf.search.fond;

import static fr.gouv.lf.search.enums.EsField.*;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.ImmutableSet;

import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.enums.facet.CodeFacet;
import fr.gouv.lf.commons.core.enums.facet.KaliFacet;
import fr.gouv.lf.commons.core.enums.facet.LawDecreeFacet;
import fr.gouv.lf.search.enums.EsField;

public class ResultConfiguration {
  private static final int TAILLE_FRAGMENT = 100;

  public static final ResultConfiguration ARTICLES_LEGI = new ResultConfiguration(
        ImmutableSet.of("data_next_article"),
        ImmutableSet.of(CONTENU_SEARCH, PATH_TITLE_SEARCH, TITRE_SEARCH, TEXTE_SEARCH,
              SECTION_PARENT_TITRE_SEARCH, FULL_SECTIONS_TITRE, PATH, PATH_CID, ETAT, ID, ORIGINE,
              SECTION_PARENT_ID, SECTION_PARENT_CID, TITRE_TM, DATE_DEBUT, DATE_FIN, NUM, TEXT_TITLES),
        ImmutableSet.of(
              HighlightFieldConfiguration.creerInstancePourChampTexteParDefaut(TEXTE_SEARCH),
              HighlightFieldConfiguration
                    .creerInstancePourChampTitreParDefaut(SECTION_PARENT_TITRE_SEARCH),
              new HighlightFieldConfiguration(EsField.FULL_SECTIONS_TITRE, 1, 400),
              HighlightFieldConfiguration
                    .creerInstancePourChampTitreParDefaut(TEXT_TITLE_TITRE_LONG_SEARCH)),
        TEXT_TITLE_ID, 3, ImmutableMap.of(ORIGINE, ImmutableList.of("LEGI")),
        CodeFacet.NUM_ARTICLE, NUM, CodeFacet.ARTICLE_LEGAL_STATUS, ETAT,
        LawDecreeFacet.ARTICLE_LEGAL_STATUS, ETAT);

  public static final ResultConfiguration ARTICLES_KALI = new ResultConfiguration(
        ImmutableSet.of("data_next_article"),
        ImmutableSet.of(CONTENU_SEARCH, PATH_TITLE_SEARCH, TITRE_SEARCH,
              SECTION_PARENT_TITRE_SEARCH, TEXTE_SEARCH, PATH, PATH_CID, ETAT, ID, ORIGINE,
              SECTION_PARENT_ID, SECTION_PARENT_CID, TITRE_TM, DATE_DEBUT, DATE_FIN, NUM),
        ImmutableSet
              .of(HighlightFieldConfiguration.creerInstancePourChampTexteParDefaut(TEXTE_SEARCH)),
        TEXT_TITLE_ID, 3, ImmutableMap.of(ORIGINE, ImmutableList.of("KALI")),
        KaliFacet.ARTICLE_NUMERO, NUM, KaliFacet.ARTICLE_LEGAL_STATUS, ETAT,
        KaliFacet.ARTICLE_LEGAL_STATUS, ETAT, KaliFacet.ARTICLE_QUESTION_USUELLE, CALIPSOS,
        KaliFacet.DATE_PUBLI_TEXTE_CITE, LIENCITATION_DATE_PUBLI, KaliFacet.NUM_TEXTE_CITE,
        LIENCITATION_NUM_TEXTE, KaliFacet.NATURE_TEXTE_CITE, LIENCITATION_NATURE,
        KaliFacet.NOM_CODE_CITE, LIENCITATION_TITRE_SEARCH, KaliFacet.NUM_ARTICLE_CODE_CITE,
        LIENCITATION_NUM_ARTICLE);

  public static final ResultConfiguration ARTICLES_KALI_ALL_FOND = new ResultConfiguration(
      ImmutableSet.of("data_next_article"),
      ImmutableSet.of(CONTENU_SEARCH, PATH_TITLE_SEARCH, TITRE_SEARCH,
            SECTION_PARENT_TITRE_SEARCH, TEXTE_SEARCH, PATH, PATH_CID, ETAT, ID, ORIGINE,
            SECTION_PARENT_ID, SECTION_PARENT_CID, TITRE_TM, DATE_DEBUT, DATE_FIN, NUM),
      ImmutableSet
            .of(HighlightFieldConfiguration.creerInstancePourChampTexteParDefaut(TEXTE_SEARCH)),
      TEXT_TITLE_ID, 3,
      ImmutableMap.of(ORIGINE, ImmutableList.of("KALI"), ETAT,
            ImmutableList.of(EtatJuridique.VIGUEUR.toString(),
                  EtatJuridique.VIGUEUR_ETEN.toString(),
                  EtatJuridique.VIGUEUR_NON_ETEN.toString())));

  public static final ResultConfiguration ARTICLES_JORF = new ResultConfiguration(
        ImmutableSet.of("data_next_article"),
        ImmutableSet.of(CONTENU_SEARCH, PATH_TITLE_SEARCH, TITRE_SEARCH,
              SECTION_PARENT_TITRE_SEARCH, TEXTE_SEARCH, PATH, PATH_CID, ETAT, ID, ORIGINE,
              SECTION_PARENT_ID, SECTION_PARENT_CID, TITRE_TM, DATE_DEBUT, DATE_FIN, NUM),
        ImmutableSet
              .of(HighlightFieldConfiguration.creerInstancePourChampTexteParDefaut(TEXTE_SEARCH)),
        TEXT_TITLE_ID, 3, ImmutableMap.of(ORIGINE, ImmutableList.of("JORF")),
        CodeFacet.NUM_ARTICLE, NUM, CodeFacet.ARTICLE_LEGAL_STATUS, ETAT,
        LawDecreeFacet.ARTICLE_LEGAL_STATUS, ETAT);

  public static final ResultConfiguration ARTICLES_COMPUTED = new ResultConfiguration(
        ImmutableSet.of("data_next_article_computed"),
        ImmutableSet.of(CONTENU_SEARCH, PATH_TITLE_SEARCH, TITRE_SEARCH, TEXTE_SEARCH,
              SECTION_PARENT_TITRE_SEARCH, FULL_SECTIONS_TITRE, PATH, PATH_CID, ETAT, ID, ORIGINE,
              SECTION_PARENT_ID, SECTION_PARENT_CID, TITRE_TM, DATE_DEBUT, DATE_FIN, NUM),
        ImmutableSet.of(
              HighlightFieldConfiguration.creerInstancePourChampTexteParDefaut(TEXTE_SEARCH),
              HighlightFieldConfiguration
                    .creerInstancePourChampTitreParDefaut(SECTION_PARENT_TITRE_SEARCH),
              new HighlightFieldConfiguration(EsField.FULL_SECTIONS_TITRE, 1, 400)),
        CID_TEXTE, 3, null);

  public static final ResultConfiguration LEGI = new ResultConfiguration(
        ImmutableSet.of("data_next_legi"),
        ImmutableSet.of(ID, CID, ETAT, NATURE, TITRE_LONG, DATE_FIN, DATE_DEBUT, DATE_PUBLI,
              NUM_PARUTION, ORIGINE_PUBLI, NUM, NOR, DOSSIERS_LEGISLATIFS),
        ImmutableSet.of(), CID, 1, null, CodeFacet.TEXT_NOM_CODE, TITRE_LONG,
        CodeFacet.TEXT_LEGAL_STATUS, ETAT, LawDecreeFacet.TEXT_NATURE, NATURE,
        LawDecreeFacet.TEXT_LEGAL_STATUS, ETAT, LawDecreeFacet.DATE_SIGNATURE, DATE_TEXTE,
        LawDecreeFacet.DATE_PUBLICATION, DATE_PUBLI, LawDecreeFacet.NATURE, NATURE);

  public static final ResultConfiguration LEGI_HIGHLIGHT = new ResultConfiguration(
        ImmutableSet.of("data_next_legi"), ImmutableSet.of(),
        ImmutableSet.of(
              HighlightFieldConfiguration
                    .creerInstancePourChampTitreParDefaut(EsField.TITRE_LONG_SEARCH),
              new HighlightFieldConfiguration(EsField.NOTICE_SEARCH, 1, TAILLE_FRAGMENT),
              new HighlightFieldConfiguration(EsField.VISAS_SEARCH, 1, TAILLE_FRAGMENT),
              new HighlightFieldConfiguration(EsField.NOTA_SEARCH, 1, TAILLE_FRAGMENT),
              new HighlightFieldConfiguration(EsField.NOR, 1, TAILLE_FRAGMENT),
              new HighlightFieldConfiguration(EsField.TRAVAUX_SEARCH, 1, TAILLE_FRAGMENT),
              new HighlightFieldConfiguration(EsField.NUM, 1, TAILLE_FRAGMENT),
              new HighlightFieldConfiguration(EsField.LEGI_SIGNATAIRE_SEARCH, 1, TAILLE_FRAGMENT),
              new HighlightFieldConfiguration(EsField.APPELLATIONS_SUGGEST, 1, TAILLE_FRAGMENT)),
        CID, 1, null);

  public static final ResultConfiguration TEXT_COMPUTED_HIGHLIGHT = new ResultConfiguration(
        ImmutableSet.of("data_next_text_only_computed"),
        ImmutableSet.of(),
        ImmutableSet.of(
              HighlightFieldConfiguration
                    .creerInstancePourChampTitreParDefaut(EsField.TITRE_LONG_SEARCH),
              new HighlightFieldConfiguration(EsField.NOTICE_SEARCH, 1, TAILLE_FRAGMENT),
              new HighlightFieldConfiguration(EsField.VISAS_SEARCH, 1, TAILLE_FRAGMENT),
              new HighlightFieldConfiguration(EsField.NOTA_SEARCH, 1, TAILLE_FRAGMENT),
              new HighlightFieldConfiguration(EsField.NOR_SEARCH, 1, TAILLE_FRAGMENT),
              new HighlightFieldConfiguration(EsField.NOR, 1, TAILLE_FRAGMENT),
              new HighlightFieldConfiguration(EsField.TRAVAUX_SEARCH, 1, TAILLE_FRAGMENT),
              new HighlightFieldConfiguration(EsField.NUM, 1, TAILLE_FRAGMENT),
              new HighlightFieldConfiguration(EsField.LEGI_SIGNATAIRE_SEARCH, 1, TAILLE_FRAGMENT),
              new HighlightFieldConfiguration(DESCRIPTION_FUSION_HTML_SEARCH, 1, TAILLE_FRAGMENT)),
        ID, 1, null);

  private final ImmutableSet<String> indices;
  private final ImmutableSet<EsField> includeSourceField;
  private final ImmutableSet<HighlightFieldConfiguration> highlightFields;
  private final EsField idField;
  private final int size;
  private final Map<EnumFacet, EsField> facetToField;
  private final Map<EsField, List<String>> mustFilter;

  private ResultConfiguration(ImmutableSet<String> indices,
        ImmutableSet<EsField> includeSourceFields,
        ImmutableSet<HighlightFieldConfiguration> highlightFields, EsField idField, int size,
        Map<EsField, List<String>> mustFilter, Object... facetsAndFields) {
      this.indices = indices;
      this.includeSourceField = includeSourceFields;
      this.highlightFields = highlightFields;
      this.idField = idField;
      this.size = size;
      this.facetToField = buildFacetToFieldMap(facetsAndFields);
      this.mustFilter = mustFilter;
  }

  private Map<EnumFacet, EsField> buildFacetToFieldMap(Object... objs) {
      HashMap<EnumFacet, EsField> result = new HashMap<>();
      for (int i = 0; i < objs.length; ++i) {
        result.put((EnumFacet) objs[i], (EsField) objs[++i]);
      }
      return Collections.unmodifiableMap(result);
  }

  public ImmutableSet<String> getIndices() {
      return indices;
  }

  public ImmutableSet<HighlightFieldConfiguration> getHighlightFields() {
      return highlightFields;
  }

  public EsField getIdField() {
      return idField;
  }

  public int getSize() {
      return size;
  }

  public Map<EnumFacet, EsField> getFacetToField() {
      return facetToField;
  }

  public EsField getFieldFromFacet(EnumFacet facette) {
      return facetToField.get(facette);
  }

  public Map<EsField, List<String>> getMustFilter() {
      return mustFilter;
  }

  public ImmutableSet<EsField> getIncludeSourceField() {
      return includeSourceField;
  }

}
