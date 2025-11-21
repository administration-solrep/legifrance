/**
 *
 */
package fr.gouv.lf.pipeline.nifi.injector.processor;

import fr.gouv.lf.commons.core.DatePeriod;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.pipeline.injector.core.utils.VersionUtils;
import fr.gouv.lf.pipeline.injector.model.TexteStructure;
import fr.gouv.lf.pipeline.injector.model.TexteStructureVersion;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.nifi.components.PropertyDescriptor;
import org.apache.nifi.flowfile.FlowFile;
import org.apache.nifi.processor.ProcessContext;
import org.apache.nifi.processor.ProcessSession;
import org.apache.nifi.processor.ProcessorInitializationContext;
import org.apache.nifi.processor.Relationship;
import org.apache.nifi.processor.exception.ProcessException;
import org.apache.nifi.processor.io.InputStreamCallback;
import org.apache.nifi.processor.util.StandardValidators;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.*;

public class DateProcessor extends AbstractReadProcessor {

  private static final Logger logger = LoggerFactory.getLogger(DateProcessor.class);

  public static final PropertyDescriptor ROOT_DIR = new PropertyDescriptor.Builder()
    .name("ROOT_DIR").description("root dir")
    .addValidator(StandardValidators.NON_BLANK_VALIDATOR).required(true).build();

  public static final PropertyDescriptor USE_CACHE = new PropertyDescriptor.Builder()
    .name("USE_CACHE").description("Use cache")
    .addValidator(StandardValidators.BOOLEAN_VALIDATOR).required(true).build();

  public static final Relationship SUCCESS_PARENT = new Relationship.Builder()
    .name("SUCCESS_PARENT").description("Succes relationship for parent flowfile").build();

  public static final Relationship TO_DELETION_PROCESSOR = new Relationship.Builder()
    .name("TO_DELETION_PROCESSOR")
    .description("Appelle du processeur de calcul de la requête de suppression des versions obsolètes")
    .build();

  private static final String TRACEUR_DELETION_CODE = "SUPPRESSION_VERSION_CODE";

  private String altPath = null;

  @Override
  public void init(ProcessorInitializationContext context) {
    super.init(context);

    List<PropertyDescriptor> properties = new ArrayList<>(this.properties);
    properties.add(ROOT_DIR);
    properties.add(USE_CACHE);
    this.properties = Collections.unmodifiableList(properties);

    Set<Relationship> relationships = new HashSet<>(this.relationships);
    relationships.add(SUCCESS_PARENT);
    relationships.add(TO_DELETION_PROCESSOR);
    this.relationships = Collections.unmodifiableSet(relationships);
  }

  @Override
  public void onTrigger(ProcessContext context, ProcessSession session) throws ProcessException {
    FlowFile flowFile = session.get();
    traceur.logMarqueurIn(this.getClass().getName(), flowFile);
    if (flowFile == null) {
      return;
    }

    if (isModeDelta(flowFile)) {
      altPath = flowFile.getAttribute(ARCHIVE_DIR_ATTRIBUTE);
    }

    rootDir = context.getProperty(ROOT_DIR).getValue();
    useCache = context.getProperty(USE_CACHE).asBoolean();

    final String fileName = flowFile.getAttribute(FILE_NAME_ATTRIBUTE);
    TexteStructureVersion version = new TexteStructureVersion();
    List<Pair<Date, Date>> dates = new ArrayList<>();
    try {
      // To write the results back out ot flow file
      session.read(flowFile, new InputStreamCallback() {

        @Override
        public void process(InputStream in) throws IOException {
          String json = IOUtils.toString(in, StandardCharsets.UTF_8);
          TexteStructure texteStructure = gson.fromJson(json, TexteStructure.class);

          if ("JORF".equals(texteStructure.getOrigine())) {
            dates.add(new ImmutablePair<>(LegifranceDateUtils.getNullValue(),
              LegifranceDateUtils.getNullValue()));
          } else {
            dates.addAll(VersionUtils.processDate(texteStructure, rootDir, altPath));
          }
          version.setTexte(texteStructure);
        }
      });

      if ("CODE".equals(version.getTexte().getNature()) && isModeDelta(flowFile)) {
        final SortedSet<DatePeriod> legiCodePeriodesImpactees = deserializePeriodesSet(flowFile, LISTE_PERIODES_MODE_DELTA_ATTRIBUTE);
        logger.debug("Liste des périodes à calculer pour ce texte {}", legiCodePeriodesImpactees);
        if (CollectionUtils.isNotEmpty(legiCodePeriodesImpactees)) {
          dates.removeIf(pairOfDates -> !hasDatePeriodIntersectionWithDatePeriodCollection(
            new DatePeriod(pairOfDates.getLeft(), pairOfDates.getRight()), legiCodePeriodesImpactees));
        }
        sendFlowFileToDeleteDeprecatedTextVersion(session, flowFile, version.getTexte().getId(), dates);
      }

      for (Pair<Date, Date> pair : dates) {
        version.setDateDebutVersion(pair.getKey());
        version.setDateFinVersion(pair.getValue());

        sendTexte(session, flowFile, version);
      }

      traceur.logMarqueurOut(this.getClass().getName(), flowFile);
      session.transfer(flowFile, SUCCESS_PARENT);

    } catch (Exception e) {
      logger.error("Erreur lors du traitement du fichier : {}", fileName, e);
      traceur.logErreur(this.getClass().getName(), flowFile);
      session.transfer(flowFile, ERROR);
    }
    session.commit();
  }

  private void sendTexte(ProcessSession session, FlowFile originalFlowFile,
                         TexteStructureVersion texteStructureVersion) {
    FlowFile flowFile = session.clone(originalFlowFile);
    String enrichissement = traceur.enrichieSurBifuraction(
      (new SimpleDateFormat("yyyyMMdd")).format(texteStructureVersion.getDateDebutVersion()),
      originalFlowFile, flowFile, session, this.getClass().getName());
    traceur.marqueObjetES(texteStructureVersion, enrichissement);
    flowFile = session.write(flowFile, out -> {
      String json = gson.toJson(texteStructureVersion);
      out.write(json.getBytes());
      out.flush();
    });

    session.transfer(flowFile, SUCCESS);
  }

  private boolean hasDatePeriodIntersectionWithDatePeriodCollection(DatePeriod testedDatePeriod,
                                                                    Collection<DatePeriod> datePeriodCollection) {
    return datePeriodCollection.stream().anyMatch(
      datePeriod -> LegifranceDateUtils.hasIntersection(datePeriod, testedDatePeriod));
  }

  private void sendFlowFileToDeleteDeprecatedTextVersion(ProcessSession session,
                                                         FlowFile originalFlowFile, String identifiantTexte,
                                                         List<Pair<Date, Date>> nouvellesVersionsTexte) {
    FlowFile flowFile = session.clone(originalFlowFile);
    traceur.enrichieSurBifuraction(TRACEUR_DELETION_CODE, originalFlowFile, flowFile, session, this.getClass().getName());
    session.putAttribute(flowFile, AbstractSimpleProcessor.ID_ATTRIBUTE, identifiantTexte);
    Set<DatePeriod> nouvellesPeriodes = new TreeSet<>();
    nouvellesVersionsTexte.forEach(
      paire -> nouvellesPeriodes.add(new DatePeriod(paire.getLeft(), paire.getRight())));
    session.putAttribute(flowFile, AbstractSimpleProcessor.NOUVELLES_VERSIONS_CODE_MODE_DELTA_ATTRIBUTE,
      gson.toJson(nouvellesPeriodes));
    session.transfer(flowFile, TO_DELETION_PROCESSOR);
  }

}
