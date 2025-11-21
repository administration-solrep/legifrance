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

public enum CacheableData implements EnumWithValue {

  CHRONOLEGI("Chronolegi en cache", new ArrayList<String> ());

  private static final String PATH = "/properties/cacheable.properties";
  private static final Logger logger = LoggerFactory.getLogger(CacheableData.class);
  private static Properties properties;

  private final String value;
  private final List<String> chronolegiToCache;


  private CacheableData(String value, List<String> chronolegiToCache) {
      loadProperties();
      this.value = value;
      this.chronolegiToCache = loadChild();
  }

  public List<String>  getChronolegiToCache() {
      return chronolegiToCache;
  }

  public String getValue() {
      return value;
  }

  private static void loadProperties() {
      if (properties == null) {
        properties = new Properties();
        try (InputStream is = CacheableData.class.getResourceAsStream(PATH);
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

      for (CacheableData enumElem : CacheableData.values()) {
        lstAllValues.add(enumElem.getValue());
      }

      return lstAllValues;
  }

}
