package fr.gouv.lf.commons.core.enums;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Properties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.common.base.Charsets;

import fr.gouv.lf.commons.core.EnumWithValue;

public enum Juridictions implements EnumWithValue {
  // @formatter:off
  TRIBUNAL_CONFLIT("Tribunal des conflits", new String[] { "Tribunal des conflits" }, false),
  CONSEIL_ETAT("Conseil d'État", new String[] { "Conseil d'Etat", "Conseil d'État" }, false),
  COURS_APPEL("Cours administratives d'appel", new String[] { "Cour administrative d'appel", "Caa" }, true),
  TRIBUNAL_ADMINISTATIF("Tribunaux administratifs", new String[] { "Tribunal administratif" }, true),
  COURS_COMPTES("Cour des comptes", new String[] { "Cour des comptes" }, false),
  CHAMBRES_COMPTES("Chambres régionales ou territoriales des comptes", new String[] { "Chambres régionales ou territoriales des comptes" }, false),
  COURS_DE_DISCIPLINE("Cour de discipline budgétaire et financière", new String[] { "Cour de discipline budgétaire et financière" }, false),
  COURS_APPEL_FINANCIERE("Cour d'appel financière", new String[] { "Cour d'appel financière","Cour d'appel financiere" }, false);
  // @formatter:on

  private static final String PATH = "/properties/juridictions.properties";
  private static final Logger logger = LoggerFactory.getLogger(Juridictions.class);
  private static Properties properties;

  private final String value;
  private final String[] authorizedValues;

  private final Boolean hasChild;
  private List<String> listeDetail;

  private Juridictions(String value, String[] authorizedValues, Boolean hasChild) {
      loadProperties();
      this.value = value;
      this.authorizedValues = authorizedValues;
      this.hasChild = hasChild;
      if (hasChild) {
        this.listeDetail = loadChild();
      }
  }

  public String[] getAuthorizedValues() {
      return authorizedValues;
  }

  public String getValue() {
      return value;
  }

  public Boolean hasChild() {
      return hasChild;
  }

  public List<String> getListeDetail() {
      return listeDetail;
  }

  private static void loadProperties() {
      if (properties == null) {
        properties = new Properties();
        try (InputStream is = Juridictions.class.getResourceAsStream(PATH);
              Reader reader = new InputStreamReader(is, Charsets.UTF_8);) {
            properties.load(reader);
        } catch (Exception e) {
            logger.error("Unable to load " + PATH + " file from classpath.", e);
        }
      }
  }

  private List<String> loadChild() {
      String values = properties.getProperty(this.toString());
      if (values != null) {
        return Arrays.asList(values.split(","));
      } else {
        return new ArrayList<>();
      }

  }

  @Override
  public List<String> getAllValues() {

      List<String> lstAllValues = new ArrayList<>();

      for (Juridictions enumElem : Juridictions.values()) {
        lstAllValues.add(enumElem.getValue());
      }

      return lstAllValues;
  }

}
