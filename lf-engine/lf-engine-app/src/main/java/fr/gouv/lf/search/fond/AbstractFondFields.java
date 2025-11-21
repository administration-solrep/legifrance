package fr.gouv.lf.search.fond;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.search.enums.NestedField;

public abstract class AbstractFondFields implements FondFields {

  @Override
  public Function<TargetType, Map<String, Float>> getLambdaToGetFields(
        NestedField nestedField) {
      return ((typeChamp) -> getFieldsAggregation(typeChamp, nestedField));
  }

  @Override
  public Function<TargetType, Map<String, Float>> getLambdaToGetFields(
        ResultConfiguration rc) {
      return (typeChamp) -> getFields(typeChamp, rc);
  }

  @Override
  public Map<String, Float> getFieldsForExactSearch(TargetType typeChamp){
    // Retour par defaut.
    return new HashMap<>();
  }

}
