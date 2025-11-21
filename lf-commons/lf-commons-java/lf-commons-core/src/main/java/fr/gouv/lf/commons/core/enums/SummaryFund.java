package fr.gouv.lf.commons.core.enums;

import org.apache.commons.lang3.StringUtils;

/**
 * Enumeration indiquant les fonds cibles pour le
 * chargement a la demande du sommaire.
 *
 * @author Sopra-Steria.
 */
public enum SummaryFund {
  SECTION_CODE("section de code"),
  LODA_TEXT("texte consolide"),
  JORF_TEXT("texte JORF"),
  KALI_TEXT("texte KALI"),
  ARTICLE_PAGE_CODE("page article code"),
  ARTICLE_PAGE_LODA("page article loda"),
  ARTICLE_PAGE_KALI("page article kali"),
  ARTICLE_PAGE_JORF("page article jorf");

  private String label;

  private SummaryFund(String label) {
    this.label = label;
  }

  public String getLabel() {
    return label;
  }

  /**
   * Methode peremettant de retourner la valeur de l'enumeration
   * retrouvee a partir de son label.
   *
   * @param label Label de l'enumere cible.
   * @return Enumere {@code SummaryFund} correspondant au libellé.
   */
  public static SummaryFund getSummaryFundFromLabel(String label) {
    if(StringUtils.isNotEmpty(label)) {
      for (SummaryFund summaryFund : SummaryFund.values()) {
        if (summaryFund.name().equals(label)) {
          return summaryFund;
        }
      }
    }
    return null;
  }

}
