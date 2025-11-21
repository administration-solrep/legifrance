package fr.gouv.lf.commons.impl.enums.filter;

import fr.gouv.lf.commons.core.enums.nature.LODANature;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;

public enum SupplyFilter {

  ALL(
        new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_CNIL, EsIndexEnum.DATA_NEXT_JORF_COMPUTED,
              EsIndexEnum.DATA_NEXT_JURI, EsIndexEnum.DATA_NEXT_KALI_CONT,
              EsIndexEnum.DATA_NEXT_LEGI_COMPUTED },
        new String[] {},
        new String[] {}),
  ALL_SUGGEST(
        new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_CNIL, EsIndexEnum.DATA_NEXT_JORF_COMPUTED,
              EsIndexEnum.DATA_NEXT_JURI, EsIndexEnum.DATA_NEXT_KALI_TEXT,
              EsIndexEnum.DATA_NEXT_LEGI_COMPUTED, EsIndexEnum.DATA_NEXT_ARTICLE },
        new String[] {},
        new String[] {}),
  LODA_LIST(
        new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_LEGI_COMPUTED },
        new String[] { "LOI", "LOI_CONSTIT", "LOI_ORGANIQUE", "LOI_PROGRAMME", "ORDONNANCE",
              "DECRET_LOI", "DECRET", "ARRETE", "CONSTITUTION", "DECISION", "CONVENTION",
              "DECLARATION" },
        new String[] { "LEGI" }),
  CODE_LIST(
        new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_LEGI_COMPUTED },
        new String[] { "CODE" },
        new String[] { "LEGI" }),
  CODE_RELEASE_DATE(
        new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_LEGI },
        new String[] { "CODE" },
        new String[] { "JORF", "LEGI" }),
  CODE_RELEASE_DATE_SUGGEST(
        new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_LEGI_COMPUTED,
              EsIndexEnum.DATA_NEXT_JORF_COMPUTED, EsIndexEnum.DATA_NEXT_ARTICLE },
        new String[] { "CODE" },
        new String[] { "JORF", "LEGI" }),
  CODE_LEGAL_STATUS(
        new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_TEXT_ARTI },
        new String[] { "CODE" },
        new String[] { "LEGI" }),
  LODA_RELEASE_DATE(
        new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_LEGI },
        new String[] { "LOI", "LOI_CONSTIT", "LOI_ORGANIQUE", "LOI_PROGRAMME", "ORDONNANCE",
              "DECRET_LOI", "DECRET", "ARRETE", "CONSTITUTION", "DECISION", "CONVENTION",
              "DECLARATION",
              LODANature.DELIBERATION.name() },
        new String[] { "JORF", "LEGI" }),
  LODA_RELEASE_DATE_SUGGEST(
        new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_LEGI_COMPUTED,
              EsIndexEnum.DATA_NEXT_ARTICLE },
        new String[] { "LOI", "LOI_CONSTIT", "LOI_ORGANIQUE", "LOI_PROGRAMME", "ORDONNANCE",
              "DECRET_LOI", "DECRET", "ARRETE", "CONSTITUTION", "DECISION", "CONVENTION",
              "DECLARATION",
              LODANature.DELIBERATION.name() },
        new String[] { "JORF", "LEGI" }),
  LODA_LEGAL_STATUS(
        new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_TEXT_ARTI },
        new String[] { "LOI", "LOI_CONSTIT", "LOI_ORGANIQUE", "LOI_PROGRAMME", "ORDONNANCE",
              "DECRET_LOI", "DECRET", "ARRETE", "CONSTITUTION", "DECISION", "CONVENTION",
              "DECLARATION",
              LODANature.DELIBERATION.name() },
        new String[] { "LEGI" }),
  KALI(
        new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_KALI_CONT },
        new String[] {},
        new String[] { "KALI" }),
  KALI_TEXT(
        new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_KALI_TEXT },
        new String[] {},
        new String[] { "KALI" }),
  CONSTIT(
        new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_JURI },
        new String[] {},
        new String[] { "CONSTIT" }),
  CETAT(
        new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_JURI },
        new String[] {},
        new String[] { "CETAT", "JUFI" }),
  JUFI(
          new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_JURI },
          new String[] {},
          new String[] { "JUFI" }),
  JURI(
        new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_JURI },
        new String[] {},
        new String[] { "JURI" }),
  JORF(
        new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_JORF },
        new String[] { "ABROGATION", "ACCORD", "ACTE", "ADDITIF", "ANNEXE", "ANNONCES",
              "ARRANGEMENT", "ARRET", "ARRETE", "ARRETEAVIS", "ARRETEEURO", "ARRETEURO",
              "ATTESTATION", "AVENANT", "AVIS", "AVISEURO", "Accord multilatéral", "CANDIDAT",
              "CHARTE", "CIRCULAIRE", "CITATION", "CODE", "COMMUNIQUE", "COMPLEMENT",
              "COMPOSITION", "CONSTITUTION", "CONTRAT", "CONVENTION", "DATE", "DECISION",
              "DECISION_CC", "DECISION_EURO", "DECLARATION", "DECLARATIONEURO", "DECRET",
              "DECRET_LOI", "DELEGATION", "DELIBERATION", "DELIBERATIONEURO", "DEUXIEME",
              "DIRECTIVE", "DIRECTIVE_EURO", "DISPOSITIONS", "ELECTION",
              "ELECTIONDUPRESIDENTDELAREPUBLIQU", "EXEQUATUR", "INFORMATION", "INFORMATIONEURO",
              "INFORMATIONS_CESE", "INFORMATIONS_DIVERSES", "INFORMATIONS_PARLEMENTAIRES",
              "INSTRUCTION", "INSTRUCTIONEURO", "LETTRE", "LETTREEURO", "LISTE", "LOI",
              "LOI_CONSTIT", "LOI_ORGANIQUE", "LOI_PROGRAMME", "MEMOIRE", "MESSAGE",
              "MODIFICATION", "NOTE", "OBSERVATION", "ORDONNANCE", "PREMIER", "PROCLAMATION",
              "PROJET", "PROPOSITION", "PROTOCOLE", "PUBLICATION", "RAPPORT", "RECOMMANDATION",
              "RECTIFICATIF", "REGLEMENT", "REGLEMENTEUROPEEN", "RELEVE", "REMISE", "RESULTATS",
              "SAISINE", "SENATUS", "SUSPENSION", "TABLEAU", "TRAITE", "TRAITEEURO", "TROISIEME",
              "VOCABULAIRE" },
        new String[] { "JORF" }),
  JORF_SUGGEST(
        new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_JORF, EsIndexEnum.DATA_NEXT_ARTICLE },
        new String[] { "ABROGATION", "ACCORD", "ACTE", "ADDITIF", "ANNEXE", "ANNONCES",
              "ARRANGEMENT", "ARRET", "ARRETE", "ARRETEAVIS", "ARRETEEURO", "ARRETEURO",
              "ATTESTATION", "AVENANT", "AVIS", "AVISEURO", "Accord multilatéral", "CANDIDAT",
              "CHARTE", "CIRCULAIRE", "CITATION", "CODE", "COMMUNIQUE", "COMPLEMENT",
              "COMPOSITION", "CONSTITUTION", "CONTRAT", "CONVENTION", "DATE", "DECISION",
              "DECISION_CC", "DECISION_EURO", "DECLARATION", "DECLARATIONEURO", "DECRET",
              "DECRET_LOI", "DELEGATION", "DELIBERATION", "DELIBERATIONEURO", "DEUXIEME",
              "DIRECTIVE", "DIRECTIVE_EURO", "DISPOSITIONS", "ELECTION",
              "ELECTIONDUPRESIDENTDELAREPUBLIQU", "EXEQUATUR", "INFORMATION", "INFORMATIONEURO",
              "INFORMATIONS_CESE", "INFORMATIONS_DIVERSES", "INFORMATIONS_PARLEMENTAIRES",
              "INSTRUCTION", "INSTRUCTIONEURO", "LETTRE", "LETTREEURO", "LISTE", "LOI",
              "LOI_CONSTIT", "LOI_ORGANIQUE", "LOI_PROGRAMME", "MEMOIRE", "MESSAGE",
              "MODIFICATION", "NOTE", "OBSERVATION", "ORDONNANCE", "PREMIER", "PROCLAMATION",
              "PROJET", "PROPOSITION", "PROTOCOLE", "PUBLICATION", "RAPPORT", "RECOMMANDATION",
              "RECTIFICATIF", "REGLEMENT", "REGLEMENTEUROPEEN", "RELEVE", "REMISE", "RESULTATS",
              "SAISINE", "SENATUS", "SUSPENSION", "TABLEAU", "TRAITE", "TRAITEEURO", "TROISIEME",
              "VOCABULAIRE" },
        new String[] { "JORF" }),
  CNIL(
        new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_CNIL },
        new String[] {},
        new String[] { "CNIL" }),
  ARTICLE(
        new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_ARTICLE },
        new String[] {},
        new String[] {}),
  CIRC(
        new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_CIRCULAIRE },
        new String[] {},
        new String[] {}),
  ACCO(new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_ACCORD }, new String[] {}, new String[] {}),
  PDF(new EsIndexEnum[] { EsIndexEnum.DATA_NEXT_PDF_METADATA}, new String[] {}, new String[] {});

  private SupplyFilter(EsIndexEnum[] indexes, String[] natures, String[] origins) {
      this.indexes = indexes;
      this.natures = natures;
      this.origins = origins;
  }

  private EsIndexEnum[] indexes;
  private String[] natures;
  private String[] origins;

  public EsIndexEnum[] getIndexes() {
      return indexes;
  }

  public String[] getNatures() {
      return natures;
  }

  public String[] getOrigins() {
      return origins;
  }

}
