package fr.gouv.lf.search.enums;

import com.google.common.collect.ImmutableSet;

import fr.gouv.lf.search.fond.HighlightFieldConfiguration;

public enum NestedField {

  ARTICLES(
        "articles",
        ImmutableSet.of("contenu", "pathTitle", "path", "pathCid",
              EsField.NUM_SEARCH.getEsFieldName(), EsField.TITRE_SEARCH.getEsFieldName(), "id",
              "dateDebut", "dateFin", EsField.SECTION_PARENT_ID.getEsFieldName(),
              EsField.SECTION_PARENT_CID.getEsFieldName(),
              EsField.SECTION_PARENT_TITRE_SEARCH.getEsFieldName(),
              EsField.TEXTE_SEARCH.getEsFieldName()),
        ImmutableSet.of("path", "pathCid", "etat", "id", "origine"),
        ImmutableSet.of(new HighlightFieldConfiguration(EsField.CONTENU_SEARCH, 1, 100),
              new HighlightFieldConfiguration(EsField.TEXTE_SEARCH, 1, 100))),
  TEXTES(
        "textes",
        ImmutableSet.of("texte", EsField.TITRE_SEARCH.getEsFieldName(), "id"),
        ImmutableSet.of("id"),
        ImmutableSet.of(new HighlightFieldConfiguration(EsField.TEXTE_SEARCH, 1, 100))),
  TEXTESTITLES(
        "textTitles",
        ImmutableSet.of("id", "cid", EsField.TITRE_LONG.getEsFieldName(), "etat", "dateFin",
              "dateDebut", "nature", "datePubli", EsField.NUM_SEARCH.getEsFieldName(),
              "numParution", "originePubli"),
        ImmutableSet.of("cid", "etat", "nature"),
        ImmutableSet.of()),
  CONTEXT_TEXTES(
        "context.titreTxt",
        ImmutableSet.of("id", "cid", "debut", "etat", "fin",
              EsField.TITRE_SEARCH.getEsFieldName()),
        ImmutableSet.of(),
        ImmutableSet.of(HighlightFieldConfiguration
              .creerInstancePourChampTitreParDefaut(EsField.TITRE_SEARCH))),
  TEXTES_ARTICLES(
        "textes.articles",
        ImmutableSet.of("contenu", "pathTitle", "path", EsField.NUM_SEARCH.getEsFieldName(),
              EsField.TITRE_SEARCH.getEsFieldName(), "id"),
        ImmutableSet.of("path"),
        ImmutableSet.of(new HighlightFieldConfiguration(EsField.CONTENU_SEARCH, 1, 100),
              new HighlightFieldConfiguration(EsField.PATH_TITLE_SEARCH, 1, 100),
              new HighlightFieldConfiguration(EsField.NUM_SEARCH, 1, 100)));

  private final String value;
  private final ImmutableSet<String> storedFields;
  private final ImmutableSet<String> docValueFields;
  private final ImmutableSet<HighlightFieldConfiguration> highlightFields;

  private NestedField(String value, ImmutableSet<String> storedFields,
        ImmutableSet<String> docValueFields,
        ImmutableSet<HighlightFieldConfiguration> highlightFields) {
      this.value = value;
      this.storedFields = storedFields;
      this.docValueFields = docValueFields;
      this.highlightFields = highlightFields;
  }

  public String getValue() {
      return value;
  }

  public ImmutableSet<String> getStoredFields() {
      return storedFields;
  }

  public ImmutableSet<String> getDocValueFields() {
      return docValueFields;
  }

  public ImmutableSet<HighlightFieldConfiguration> getHighlightFields() {
      return highlightFields;
  }

}
