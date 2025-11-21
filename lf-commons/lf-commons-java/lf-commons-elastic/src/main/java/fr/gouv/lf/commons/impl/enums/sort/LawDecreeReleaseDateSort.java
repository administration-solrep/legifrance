package fr.gouv.lf.commons.impl.enums.sort;

public enum LawDecreeReleaseDateSort {
  // Pertinence (Par défaut) (descendant)
  PERTINENCE,
  // Date de publication antéchronologique
  PUBLICATION_DATE_DESC,
  // Date de publication chronologique
  PUBLICATION_DATE_ASC,
  // Date de signature antéchronologique
  SIGNATURE_DATE_DESC,
  // Date de signature chronologique
  SIGNATURE_DATE_ASC,
  // ID : second critere antéchronologique
  ID_DESC,
  // ID : second critere chronologique
  ID_ASC;
}
