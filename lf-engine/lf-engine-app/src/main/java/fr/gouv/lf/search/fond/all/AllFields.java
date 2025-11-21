package fr.gouv.lf.search.fond.all;

import java.util.HashMap;
import java.util.Map;

import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.search.enums.NestedField;
import fr.gouv.lf.search.fond.AbstractFondFields;
import fr.gouv.lf.search.fond.ResultConfiguration;
import fr.gouv.lf.search.fond.acco.AccoFields;
import fr.gouv.lf.search.fond.cetat.CetatFields;
import fr.gouv.lf.search.fond.circ.CircFields;
import fr.gouv.lf.search.fond.cnil.CnilFields;
import fr.gouv.lf.search.fond.constit.ConstitFields;
import fr.gouv.lf.search.fond.jorf.JorfFields;
import fr.gouv.lf.search.fond.juri.JuriFields;
import fr.gouv.lf.search.fond.kali.KaliFields;
import fr.gouv.lf.search.fond.loda.LodaDateFields;

public class AllFields extends AbstractFondFields {

  // On configure les champs pour aller chercher tous ceux des autres fonds
  // LODA et CODE sont configurés de la même manière donc pas besoin d'aller chercher code
  private LodaDateFields lodaFields = new LodaDateFields();
  private CircFields circFields = new CircFields();
  private AccoFields accoFields = new AccoFields();
  private JuriFields juriFields = new JuriFields();
  private CetatFields cetatFields = new CetatFields();
  private ConstitFields constitFields = new ConstitFields();
  private CnilFields cnilFields = new CnilFields();
  private JorfFields jorfFields = new JorfFields();
  private KaliFields kaliFields = new KaliFields();

  @Override
  public Map<String, Float> getFields(TargetType typeChamp) {
      Map<String, Float> map = new HashMap<>();

      switch (typeChamp) {
      case ALL:
      case TITLE:

        map.putAll(lodaFields.getFields(typeChamp));
        map.putAll(circFields.getFields(typeChamp));
        map.putAll(accoFields.getFields(typeChamp));
        map.putAll(cnilFields.getFields(typeChamp));
        map.putAll(juriFields.getFields(typeChamp));
        map.putAll(cetatFields.getFields(typeChamp));
        map.putAll(constitFields.getFields(typeChamp));
        map.putAll(kaliFields.getFields(typeChamp));
        map.putAll(jorfFields.getFields(typeChamp));
        break;
      default:
        break;
      }
      return map;
  }

  @Override
  public Map<String, Float> getFields(TargetType typeChamp, NestedField nestedField) {

      Map<String, Float> map = new HashMap<>();
      if (TargetType.ALL.equals(typeChamp)) {
        map.putAll(lodaFields.getFields(typeChamp, nestedField));
        map.putAll(circFields.getFields(typeChamp, nestedField));
        map.putAll(accoFields.getFields(typeChamp, nestedField));
        map.putAll(cnilFields.getFields(typeChamp, nestedField));
        map.putAll(juriFields.getFields(typeChamp, nestedField));
        map.putAll(cetatFields.getFields(typeChamp, nestedField));
        map.putAll(constitFields.getFields(typeChamp, nestedField));
        map.putAll(kaliFields.getFields(typeChamp, nestedField));
        map.putAll(jorfFields.getFields(typeChamp, nestedField));

      }
      return map;
  }

  @Override
  public Map<String, Float> getFields(TargetType typeChamp,
        ResultConfiguration resultConfiguration) {
      return new HashMap<>();
  }

  @Override
  public String getDateField() {
      return "relevantDate";
  }

  @Override
  public Map<String, Float> getFieldsAggregation(TargetType typeChamp, NestedField nestedField) {
    return getFields(typeChamp, nestedField);
  }
}
