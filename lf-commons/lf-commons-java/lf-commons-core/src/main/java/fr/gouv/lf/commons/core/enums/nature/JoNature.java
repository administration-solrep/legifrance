package fr.gouv.lf.commons.core.enums.nature;

import java.util.ArrayList;
import java.util.List;

import fr.gouv.lf.commons.core.EnumWithValue;
import org.apache.commons.lang3.StringUtils;

public enum JoNature implements EnumWithValue {
  LOI("Loi"),
  ORDONNANCE("Ordonnance"),
  DECRET_LOI("Décret-loi"),
  DECRET("Décret"),
  ARRETE("Arrêté"),
  DECISION("Décision"),
  DELIBERATION("Délibération"),
  DECLARATION("Déclaration"),
  CIRCULAIRE("Circulaire"),
  INSTRUCTION("Instruction"),
  AVIS("Avis"),
  RAPPORT("Rapport"),
  INFORMATIONS_PARLEMENTAIRES("Informations parlementaires"),
  INFORMATIONS_CESE("Informations relatives au Conseil économique, social et environnemental"),
  ELECTIONDUPRESIDENTDELAREPUBLIQU("Élection du Président de la République"),
  OBSERVATION("Observation"),
  SAISINE("Saisine"),
  ACCORD_FONCTION_PUBLIQUE("Accord collectif dans la fonction publique"),
  ABROGATION("ABROGATION"),ACCORD("ACCORD"),ACCORD_MULTILATERAL("ACCORD MULTILATERAL"),ACTE("ACTE"),
  ADDITIF("ADDITIF"),ANNEXE("ANNEXE"),ANNONCES("ANNONCES"),ARRANGEMENT("ARRANGEMENT"),
  ARRET("ARRET"),ARRETEEURO("ARRETEEURO"),ARRETEURO("ARRETEURO"),ATTESTATION("ATTESTATION"),
  AVENANT("AVENANT"),AVISEURO("AVISEURO"),CANDIDAT("CANDIDAT"),CHARTE("CHARTE"),
  CITATION("CITATION"),CODE("CODE"),COMMUNIQUE("COMMUNIQUE"),COMPLEMENT("COMPLEMENT"),
  COMPOSITION("COMPOSITION"),CONSTITUTION("CONSTITUTION"),CONTRAT("CONTRAT"),CONVENTION("CONVENTION"),
  DATE("DATE"),DECISION_CC("DECISION_CC"),DECISION_EURO("DECISION_EURO"),DECLARATIONEURO("DECLARATIONEURO"),
  DELEGATION("DELEGATION"),DELIBERATIONEURO("DELIBERATIONEURO"),DEUXIEME("DEUXIEME"),DIRECTIVE("DIRECTIVE"),
  DIRECTIVE_EURO("DIRECTIVE_EURO"),DISPOSITIONS("DISPOSITIONS"),ELECTION("ELECTION"),EXEQUATUR("EXEQUATUR"),
  INFORMATION("INFORMATION"),INFORMATIONS_DIVERSES("INFORMATIONS_DIVERSES"),INSTRUCTIONEURO("INSTRUCTIONEURO"),
  LETTRE("LETTRE"),LETTREEURO("LETTREEURO"),LISTE("LISTE"),LOI_CONSTIT("LOI_CONSTIT"),
  LOI_ORGANIQUE("LOI_ORGANIQUE"),LOI_PROGRAMME("LOI_PROGRAMME"),MEMOIRE("MEMOIRE"),MESSAGE("MESSAGE"),
  MODIFICATION("MODIFICATION"),NOTE("NOTE"),PREMIER("PREMIER"),PROCLAMATION("PROCLAMATION"),
  PROJET("PROJET"),PROPOSITION("PROPOSITION"),PROTOCOLE("PROTOCOLE"),PUBLICATION("PUBLICATION"),
  RECOMMANDATION("RECOMMANDATION"),RECTIFICATIF("RECTIFICATIF"),REGLEMENT("REGLEMENT"),REGLEMENTEUROPEEN("REGLEMENTEUROPEEN"),
  RELEVE("RELEVE"),REMISE("REMISE"),RESULTATS("RESULTATS"),SENATUS("SENATUS"),SUSPENSION("SUSPENSION"),
  TABLEAU("TABLEAU"),TRAITE("TRAITE"),TROISIEME("TROISIEME"),VOCABULAIRE("VOCABULAIRE")
  ;

  private final String value;

  private JoNature(String value) {
      this.value = value;
  }

  public String getValue() {
      return value;
  }

  public static String getValueFromString(String strEnum) {
      String value = strEnum;
      for (JoNature nature : JoNature.values()) {
        if (nature.toString().equals(strEnum)) {
            value = nature.getValue();
        }
      }

      return value;
  }

  public static JoNature getEnumFromString(String strEnum) {
      JoNature foundNature = null;
      for (JoNature nature : JoNature.values()) {
        if (nature.toString().equals(strEnum)) {
            foundNature = nature;
        }
      }

      return foundNature;
  }

  @Override
  public List<String> getAllValues() {

      List<String> lstAllValues = new ArrayList<>();

      for (JoNature enumElem : JoNature.values()) {
        lstAllValues.add(enumElem.getValue());
      }

      return lstAllValues;
  }

  public static JoNature valueOfIgnoreCase(String strValue) {
      JoNature nature = null;

      if (StringUtils.isNotBlank(strValue)) {
        for (JoNature enumValue : JoNature.values()) {
            if (strValue.equalsIgnoreCase(enumValue.toString())) {
              nature = enumValue;
            }
        }
      }

      return nature;
  }
}
