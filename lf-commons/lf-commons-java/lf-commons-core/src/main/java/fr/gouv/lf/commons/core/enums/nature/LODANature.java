package fr.gouv.lf.commons.core.enums.nature;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import com.google.common.collect.Lists;

import fr.gouv.lf.commons.core.EnumWithValue;

public enum LODANature implements EnumWithValue {

  LOI("Lois"),
  ORDONNANCE("Ordonnances"),
  DECRET("Décrets"),
  DECRET_LOI("Décrets-loi"),
  ARRETE("Arrêtés"),
  CONSTITUTION("Constitution"),
  DECISION("Décision"),
  CONVENTION("Convention"),
  DECLARATION("Déclaration"),
  ACCORD_FONCTION_PUBLIQUE("Accord collectif dans la fonction publique"),
  DELIBERATION("Délibération");

  private final String value;

  private LODANature(String value) {
      this.value = value;
  }

  public String getValue() {
      return value;
  }

  @Override
  public List<String> getAllValues() {

      List<String> lstAllValues = new ArrayList<>();

      for (LODANature enumElem : LODANature.values()) {
        lstAllValues.add(enumElem.getValue());
      }

      return lstAllValues;
  }

  public static List<LODANature> getLODANature() {
      return Lists.newArrayList(LODANature.LOI, LODANature.ORDONNANCE, LODANature.DECRET,
            LODANature.ARRETE);
  }

  public static LODANature valueOfIgnoreCase(String strValue) {
      LODANature nature = null;

      if (StringUtils.isNotBlank(strValue)) {
        for (LODANature enumValue : LODANature.values()) {
            if (strValue.equalsIgnoreCase(enumValue.toString())) {
              nature = enumValue;
            }
        }
      }

      return nature;
  }
}
