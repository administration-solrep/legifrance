package fr.gouv.lf.pipeline.nifi.injector.processor;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;

import org.apache.commons.lang3.StringUtils;
import org.apache.nifi.components.PropertyDescriptor;
import org.apache.nifi.flowfile.FlowFile;
import org.apache.nifi.processor.AbstractProcessor;
import org.apache.nifi.processor.ProcessorInitializationContext;
import org.apache.nifi.processor.Relationship;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;

import fr.gouv.lf.commons.core.DatePeriod;
import fr.gouv.lf.commons.core.exceptions.TechnicalException;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.model.structure.StructureLien;
import fr.gouv.lf.pipeline.nifi.injector.processor.model.LienAdapter;
import fr.gouv.lf.pipeline.nifi.injector.processor.model.TraceProcesseurs;

public abstract class AbstractSimpleProcessor extends AbstractProcessor {

  public static final String INDEX_TYPE_ATTRIBUTE = "indexType";
  public static final String ID_ATTRIBUTE = "id";
  public static final String FILE_NAME_ATTRIBUTE = "fileName";
  public static final String ABSOLUTE_PATH_ATTRIBUTE = "absolute.path";
  public static final String FILE_SIZE_ATTRIBUTE = "filesize";
  public static final String MODE_DELTA_ATTRIBUTE = "MODE_DELTA";
  public static final String LIST_SEPARATOR = ",";
  public static final String IGNORED_DIRS_SEPARATOR = ",";
  public static final String ARCHIVE_DIRS_SEPARATOR = ",";
  public static final String ELEMENT_STATUS_ATTRIBUTE = "ELEMENT_STATUS";
  public static final String ARCHIVE_DIR_ATTRIBUTE = "ARCHIVE_DIR";
  public static final String SOMMAIRE_FILE_ATTRIBUTE = "SOMMAIRE_FILE";
  public static final String ELEMENT_ID_ATTRIBUTE = "ELEMENT_ID";
  public static final String PARENT_ELEMENT_ID_ATTRIBUTE = "PARENT_ELEMENT_ID";
  public static final String WORK_DIR_ATTRIBUTE = "WORK_DIRECTORY";
  public static final String ERROR_DIR_ATTRIBUTE = "ERROR_DIRECTORY";
  public static final String ARCHIVE_IDENTIFIER_ATTRIBUTE = "ARCHIVE_IDENTIFIER";
  public static final String RESULTS_FILENAME = "resultats.csv";
  public static final String HASH_FILENAME = "hash.csv";
  public static final String DELTA_FLOW_NAME_ATTRIBUTE = "DELTA_FLOW_NAME_ATTRIBUTE";
  public static final String BUREAUTIQUE_DIR_ATTRIBUTE = "BUREAUTIQUE_DIR_ATTRIBUTE";
  public static final String CIRCULAIRE_DIR_ATTRIBUTE = "CIRCULAIRE_DIR_ATTRIBUTE";
  public static final String KEEPED_FILES_ATTRIBUTE = "KEEPED_FILES_ATTRIBUTE";
  public static final String LISTE_PERIODES_MODE_DELTA_ATTRIBUTE = "LISTE_PERIODES_MODE_DELTA";
  public static final String NOUVELLES_VERSIONS_CODE_MODE_DELTA_ATTRIBUTE = "NOUVELLES_VERSIONS_CODE_MODE_DELTA";
  public static final String ELASTIC_QUERY = "ELASTIC_QUERY";
  public static final String REGEX_PATTERNS_LIST_SEPARATOR = "##,##";
  public static final String LIEN_SP_ONLY_DELETION_ATTRIBUTE = "LIEN_SP_ONLY_DELETION";

  public static final String STATUS_OK = "SUCCES";
  public static final String STATUS_KO = "ERREUR";

  protected List<PropertyDescriptor> properties;
  protected Set<Relationship> relationships;

  protected Gson gson;

  protected String rootDirTempo;

  public static final Relationship SUCCESS = new Relationship.Builder().name("SUCCESS")
        .description("Succes relationship").build();

  protected static final Relationship ERROR = new Relationship.Builder().name("ERROR")
        .description("Error relationship").build();

  protected TraceProcesseurs traceur = new TraceProcesseurs(MODE_DELTA_ATTRIBUTE);

  @Override
  public void init(final ProcessorInitializationContext context) {
      properties = new ArrayList<>();
      this.properties = Collections.unmodifiableList(properties);

      relationships = new HashSet<>();
      relationships.add(SUCCESS);
      relationships.add(ERROR);
      this.relationships = Collections.unmodifiableSet(relationships);

      this.gson = new GsonBuilder().registerTypeAdapter(StructureLien.class, new LienAdapter())
            .setDateFormat(LegifranceDateUtils.EXTENDED_FORMAT).create();
  }

  @Override
  public Set<Relationship> getRelationships() {
      return relationships;
  }

  @Override
  public List<PropertyDescriptor> getSupportedPropertyDescriptors() {
      return properties;
  }

  protected SortedSet<DatePeriod> deserializePeriodesSet(FlowFile flowFile, String attribute) {
      Type datePeriodSetType = new TypeToken<TreeSet<DatePeriod>>() {}.getType();

      try {
        String setJson = flowFile.getAttribute(attribute);
        if (StringUtils.isNotBlank(setJson)) {
            return gson.fromJson(setJson, datePeriodSetType);
        }
      } catch (JsonSyntaxException e) {
        throw new TechnicalException(String.format(
              "impossible de désérialiser la collection de périodes %s contenant %s, l'erreur est %s.",
              attribute, flowFile.getAttribute(attribute), e.getMessage()));
      }
      return Collections.emptySortedSet();
  }

}
