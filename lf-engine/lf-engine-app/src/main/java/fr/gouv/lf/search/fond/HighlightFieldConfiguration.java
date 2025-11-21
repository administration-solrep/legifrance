package fr.gouv.lf.search.fond;

import java.util.ArrayList;
import java.util.List;

import co.elastic.clients.elasticsearch.core.search.HighlighterOrder;
import co.elastic.clients.elasticsearch.core.search.HighlighterType;
import fr.gouv.lf.search.enums.EsField;

public class HighlightFieldConfiguration {

  public static final int NOMBRE_FRAGMENTS_TEXTE_DEFAUT = 2;
  public static final int TAILLE_FRAGMENT_TEXTE_DEFAUT = 200;
  public static final int NOMBRE_FRAGMENTS_TITRE_DEFAUT = 0;
  public static final int TAILLE_FRAGMENT_TITRE_DEFAUT = 0;
  public static final int TAILLE_FRAGMENT_STANDARD = 100;
  public static final int NOMBRE_FRAGMENTS_STANDARD = 1;

  private final EsField field;
  private final int nombreFragments;
  private final int tailleFragment;
  private HighlighterType highlighterType;
  private HighlighterOrder highlighterOrder;

  public HighlightFieldConfiguration(final EsField field, final int nombreFragments, final int tailleFragment) {
    this.field = field;
    this.nombreFragments = nombreFragments;
    this.tailleFragment = tailleFragment;
  }

  public HighlightFieldConfiguration(final EsField field, final int nombreFragments, final int tailleFragment,
                                     final HighlighterType highlighterType, final HighlighterOrder highlighterOrder) {
    this.field = field;
    this.nombreFragments = nombreFragments;
    this.tailleFragment = tailleFragment;
    this.highlighterType = highlighterType;
    this.highlighterOrder = highlighterOrder;
  }

  public static HighlightFieldConfiguration creerInstancePourChampTexteParDefaut(EsField field) {
    return new HighlightFieldConfiguration(field, NOMBRE_FRAGMENTS_TEXTE_DEFAUT, TAILLE_FRAGMENT_TEXTE_DEFAUT);
  }

  public static HighlightFieldConfiguration creerInstancePourChampTitreParDefaut(EsField field) {
    return new HighlightFieldConfiguration(field, NOMBRE_FRAGMENTS_TITRE_DEFAUT, TAILLE_FRAGMENT_TITRE_DEFAUT);
  }

  /**
   * Crée une {@link HighlightFieldConfiguration} avec la taille et le nombre de fragments
   * standards.
   */
  public static List<HighlightFieldConfiguration> standardHighlight(EsField... esFields) {
    List<HighlightFieldConfiguration> configs = new ArrayList<>(esFields.length);
    for (EsField esField : esFields) {
      configs.add(new HighlightFieldConfiguration(esField, NOMBRE_FRAGMENTS_STANDARD, TAILLE_FRAGMENT_STANDARD));
    }
    return configs;
  }

  public static List<HighlightFieldConfiguration> standardHighlightWithCustomConfig(final int nombreFragments, final int tailleFragment, final EsField... esFields) {
    List<HighlightFieldConfiguration> configs = new ArrayList<>(esFields.length);
    for (EsField esField : esFields) {
      configs.add(new HighlightFieldConfiguration(esField, nombreFragments, tailleFragment));
    }
    return configs;
  }

  public static List<HighlightFieldConfiguration> standardHighlightWithCustomConfigAndType(final int nombreFragments, final int tailleFragment,
      final HighlighterType highlighterType, final HighlighterOrder highlighterOrder, final EsField... esFields) {
    List<HighlightFieldConfiguration> configs = new ArrayList<>(esFields.length);
    for (EsField esField : esFields) {
      configs.add(new HighlightFieldConfiguration(esField, nombreFragments, tailleFragment, highlighterType,
        highlighterOrder));
    }
    return configs;
  }

  public EsField getField() {
    return field;
  }

  public int getNombreFragments() {
    return nombreFragments;
  }

  public int getTailleFragment() {
    return tailleFragment;
  }

  public HighlighterType getHighlighterType() {
    return highlighterType;
  }

  public HighlighterOrder getHighlighterOrder() {
    return highlighterOrder;
  }
}
