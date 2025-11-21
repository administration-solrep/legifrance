package fr.gouv.lf.commons.core.enums;

import java.util.ArrayList;
import java.util.List;

import fr.gouv.lf.commons.core.EnumWithValue;

public enum Formation implements EnumWithValue {


  ASSEMBLEE_PLENIERE("Assemblée plénière"),
  CHAMBRE_MIXTE("Chambre mixte"),
  CHAMBRES_REUNIES("Chambres réunies"),
  CHAMBRE_CIVILE("Chambre civile"),
  CHAMBRE_CIVILE_1("Chambre civile 1"),
  CHAMBRE_CIVILE_2("Chambre civile 2"),
  CHAMBRE_CIVILE_3("Chambre civile 3"),
  CHAMBRE_COMMERCIALE("Chambre commerciale"),
  CHAMBRE_SOCIALE("Chambre sociale"),
  CHAMBRE_CIVILE_TOUS("Toutes chambres civiles"),
  CHAMBRE_CRIMINELLE("Chambre criminelle"),
  COMMISSION_REEXAMEN("Commission de réexamen"),
  COMMISSION_REPARATION_DETENTION("Commission de réparation des détentions"),
  COMMISSION_REVISION("Commission de révision"),
  AVIS("Cour de cassation saisie pour avis"),
  COUR_REVISION("Cour de révision"),
  JURIDICTION_NATIONALE_LIBERTE_CONDITIONNELLE("Juridiction nationale de la libération conditionnelle"),
  ORDONNANCE_PREMIER_PRESIDENT("Premier président"),
  TRIBUNAL_CONFLIT("Tribunal des conflits");

  private final String value;

  private Formation(String value) {
      this.value = value;
  }

  @Override
  public String getValue() {
      return value;
  }

  @Override
  public List<String> getAllValues() {
      List<String> lstAllValues = new ArrayList<>();

      for (Formation enumElem : Formation.values()) {
        lstAllValues.add(enumElem.getValue());
      }

      return lstAllValues;
  }

}
