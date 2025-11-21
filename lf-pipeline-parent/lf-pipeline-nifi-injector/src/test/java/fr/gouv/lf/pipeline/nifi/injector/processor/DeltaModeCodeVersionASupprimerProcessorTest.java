package fr.gouv.lf.pipeline.nifi.injector.processor;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import fr.gouv.lf.commons.core.DatePeriod;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.commons.impl.model.structure.StructureLien;
import fr.gouv.lf.pipeline.nifi.injector.processor.model.LienAdapter;
import org.apache.nifi.util.MockFlowFile;
import org.apache.nifi.util.TestRunner;
import org.apache.nifi.util.TestRunners;
import org.junit.Test;

import java.util.*;

public class DeltaModeCodeVersionASupprimerProcessorTest {

  private final Gson gson;

  private static final String IDENTIFIANT_TEXTE = "LEGITEXT000000000000";
  private static final String MODE_DELTA_VALUE = "true";

  public DeltaModeCodeVersionASupprimerProcessorTest() {
      this.gson = new GsonBuilder().registerTypeAdapter(StructureLien.class, new LienAdapter())
            .setDateFormat(LegifranceDateUtils.EXTENDED_FORMAT).create();
  }

  @Test
  public void should_get_an_error_when_not_in_delta_mode() {
      HashMap<String, String> attributes = new HashMap<>();
      attributes.put(AbstractSimpleProcessor.ID_ATTRIBUTE, IDENTIFIANT_TEXTE);
      attributes.put(AbstractSimpleProcessor.LISTE_PERIODES_MODE_DELTA_ATTRIBUTE, getListePeriodeModeDeltaAttribute());
      attributes.put(AbstractSimpleProcessor.NOUVELLES_VERSIONS_CODE_MODE_DELTA_ATTRIBUTE, getNouvelleVersionCode());
      TestRunner runner = runWithAttribute(attributes);
      runner.assertAllFlowFilesTransferred(DeltaModeCodeVersionASupprimerProcessor.ERROR);
      runner.assertTransferCount(DeltaModeCodeVersionASupprimerProcessor.ERROR, 1);
  }

  @Test
  public void should_get_an_error_when_text_id_empty() {
      HashMap<String, String> attributes = new HashMap<>();
      attributes.put(AbstractSimpleProcessor.MODE_DELTA_ATTRIBUTE, MODE_DELTA_VALUE);
      attributes.put(AbstractSimpleProcessor.ID_ATTRIBUTE, "");
      attributes.put(AbstractSimpleProcessor.LISTE_PERIODES_MODE_DELTA_ATTRIBUTE,
            getListePeriodeModeDeltaAttribute());
      attributes.put(AbstractSimpleProcessor.NOUVELLES_VERSIONS_CODE_MODE_DELTA_ATTRIBUTE,
            getNouvelleVersionCode());
      TestRunner runner = runWithAttribute(attributes);
      runner.assertAllFlowFilesTransferred(DeltaModeCodeVersionASupprimerProcessor.ERROR);
      runner.assertTransferCount(DeltaModeCodeVersionASupprimerProcessor.ERROR, 2);
  }

  @Test
  public void should_get_an_error_when_delta_mode_period_set_empty() {
      HashMap<String, String> attributes = new HashMap<>();
      attributes.put(AbstractSimpleProcessor.MODE_DELTA_ATTRIBUTE, MODE_DELTA_VALUE);
      attributes.put(AbstractSimpleProcessor.ID_ATTRIBUTE, IDENTIFIANT_TEXTE);
      attributes.put(AbstractSimpleProcessor.LISTE_PERIODES_MODE_DELTA_ATTRIBUTE, "");
      attributes.put(AbstractSimpleProcessor.NOUVELLES_VERSIONS_CODE_MODE_DELTA_ATTRIBUTE,
            getNouvelleVersionCode());
      TestRunner runner = runWithAttribute(attributes);
      runner.assertAllFlowFilesTransferred(DeltaModeCodeVersionASupprimerProcessor.ERROR);
      runner.assertTransferCount(DeltaModeCodeVersionASupprimerProcessor.ERROR, 2);
  }

  @Test
  public void should_get_an_error_when_period_set_is_not_valid_json() {
      HashMap<String, String> attributes = new HashMap<>();
      attributes.put(AbstractSimpleProcessor.MODE_DELTA_ATTRIBUTE, MODE_DELTA_VALUE);
      attributes.put(AbstractSimpleProcessor.ID_ATTRIBUTE, IDENTIFIANT_TEXTE);
      attributes.put(AbstractSimpleProcessor.LISTE_PERIODES_MODE_DELTA_ATTRIBUTE, "invalid string");
      attributes.put(AbstractSimpleProcessor.NOUVELLES_VERSIONS_CODE_MODE_DELTA_ATTRIBUTE,
            getNouvelleVersionCode());
      TestRunner runner = runWithAttribute(attributes);
      runner.assertAllFlowFilesTransferred(DeltaModeCodeVersionASupprimerProcessor.ERROR);
      runner.assertTransferCount(DeltaModeCodeVersionASupprimerProcessor.ERROR, 2);
  }

  @Test
  public void should_get_an_error_when_liste_periodes_mode_delta_contains_null() {
      HashMap<String, String> attributes = new HashMap<>();
      attributes.put(AbstractSimpleProcessor.MODE_DELTA_ATTRIBUTE, MODE_DELTA_VALUE);
      attributes.put(AbstractSimpleProcessor.ID_ATTRIBUTE, IDENTIFIANT_TEXTE);
      SortedSet<DatePeriod> listePeriodeModeDeltaAttribute = new TreeSet<>();
      DatePeriod periode = new DatePeriod();
      periode.setStart(new Date());
      listePeriodeModeDeltaAttribute.add(periode);
      listePeriodeModeDeltaAttribute.add(createPeriod("2018-07-20", "2019-03-05"));
      attributes.put(AbstractSimpleProcessor.LISTE_PERIODES_MODE_DELTA_ATTRIBUTE,
            gson.toJson(listePeriodeModeDeltaAttribute));
      attributes.put(AbstractSimpleProcessor.NOUVELLES_VERSIONS_CODE_MODE_DELTA_ATTRIBUTE,
            getNouvelleVersionCode());
      TestRunner runner = runWithAttribute(attributes);
      runner.assertAllFlowFilesTransferred(DeltaModeCodeVersionASupprimerProcessor.ERROR);
      runner.assertTransferCount(DeltaModeCodeVersionASupprimerProcessor.ERROR, 2);
      periode.setEnd(periode.getStart());
      periode.setStart(null);
      attributes.put(AbstractSimpleProcessor.LISTE_PERIODES_MODE_DELTA_ATTRIBUTE,
            gson.toJson(listePeriodeModeDeltaAttribute));
      runner = runWithAttribute(attributes);
      runner.assertAllFlowFilesTransferred(DeltaModeCodeVersionASupprimerProcessor.ERROR);
      runner.assertTransferCount(DeltaModeCodeVersionASupprimerProcessor.ERROR, 2);
  }

  @Test
  public void should_get_a_valid_elasticsearch_request_when_all_attributes_are_correct_and_not_empty() {
      final String expectedElasticQuery = "{\"query\": {\"bool\":{\"filter\":[{\"wildcard\":{\"id\":{\"value\":\"LEGITEXT000000000000*\"}}}],\"minimum_should_match\":\"1\",\"must_not\":[{\"ids\":{\"values\":[\"LEGITEXT000000000000_01-01-1970\",\"LEGITEXT000000000000_01-01-1971\",\"LEGITEXT000000000000_20-07-2018\"]}}],\"should\":[{\"bool\":{\"filter\":[{\"range\":{\"dateDebutVersion\":{\"lt\":\"1971-12-31T23:00:00.000Z\"}}},{\"range\":{\"dateFinVersion\":{\"gte\":\"1969-12-31T23:00:00.000Z\"}}}]}},{\"bool\":{\"filter\":[{\"range\":{\"dateDebutVersion\":{\"lt\":\"2019-03-04T23:00:00.000Z\"}}},{\"range\":{\"dateFinVersion\":{\"gte\":\"2018-07-19T22:00:00.000Z\"}}}]}}]}} }";
      HashMap<String, String> attributes = new HashMap<>();
      attributes.put(AbstractSimpleProcessor.MODE_DELTA_ATTRIBUTE, MODE_DELTA_VALUE);
      attributes.put(AbstractSimpleProcessor.ID_ATTRIBUTE, IDENTIFIANT_TEXTE);
      attributes.put(AbstractSimpleProcessor.LISTE_PERIODES_MODE_DELTA_ATTRIBUTE, getListePeriodeModeDeltaAttribute());
      attributes.put(AbstractSimpleProcessor.NOUVELLES_VERSIONS_CODE_MODE_DELTA_ATTRIBUTE, getNouvelleVersionCode());
      TestRunner runner = runWithAttribute(attributes);
      runner.assertAllFlowFilesTransferred(DeltaModeCodeVersionASupprimerProcessor.SUCCESS);
      runner.assertTransferCount(DeltaModeCodeVersionASupprimerProcessor.SUCCESS, 2);
      testAllAttributesPresentOnSuccessTransfer(runner);
      MockFlowFile mockFlowFile = runner.getFlowFilesForRelationship(DeltaModeCodeVersionASupprimerProcessor.SUCCESS).get(0);
      mockFlowFile.assertAttributeEquals(AbstractSimpleProcessor.INDEX_TYPE_ATTRIBUTE, EsIndexEnum.DATA_NEXT_LEGI.toString());
      mockFlowFile.assertAttributeEquals(AbstractSimpleProcessor.ELASTIC_QUERY, expectedElasticQuery);
  }

  @Test
  public void should_get_a_valid_elasticsearch_request_when_all_attributes_are_correct_and_new_version_code_empty() {
      final String expectedElasticQuery = "{\"query\": {\"bool\":{\"filter\":[{\"wildcard\":{\"id\":{\"value\":\"LEGITEXT000000000000*\"}}}],\"minimum_should_match\":\"1\",\"should\":[{\"bool\":{\"filter\":[{\"range\":{\"dateDebutVersion\":{\"lt\":\"1971-12-31T23:00:00.000Z\"}}},{\"range\":{\"dateFinVersion\":{\"gte\":\"1969-12-31T23:00:00.000Z\"}}}]}},{\"bool\":{\"filter\":[{\"range\":{\"dateDebutVersion\":{\"lt\":\"2019-03-04T23:00:00.000Z\"}}},{\"range\":{\"dateFinVersion\":{\"gte\":\"2018-07-19T22:00:00.000Z\"}}}]}}]}} }";
      HashMap<String, String> attributes = new HashMap<>();
      attributes.put(AbstractSimpleProcessor.MODE_DELTA_ATTRIBUTE, MODE_DELTA_VALUE);
      attributes.put(AbstractSimpleProcessor.ID_ATTRIBUTE, IDENTIFIANT_TEXTE);
      attributes.put(AbstractSimpleProcessor.LISTE_PERIODES_MODE_DELTA_ATTRIBUTE, getListePeriodeModeDeltaAttribute());
      TestRunner runner = runWithAttribute(attributes);
      runner.assertAllFlowFilesTransferred(DeltaModeCodeVersionASupprimerProcessor.SUCCESS);
      runner.assertTransferCount(DeltaModeCodeVersionASupprimerProcessor.SUCCESS, 2);
      testAllAttributesPresentOnSuccessTransfer(runner);
      MockFlowFile mockFlowFile = runner.getFlowFilesForRelationship(DeltaModeCodeVersionASupprimerProcessor.SUCCESS).get(0);
      mockFlowFile.assertAttributeEquals(AbstractSimpleProcessor.INDEX_TYPE_ATTRIBUTE, EsIndexEnum.DATA_NEXT_LEGI.toString());
      mockFlowFile.assertAttributeEquals(AbstractSimpleProcessor.ELASTIC_QUERY, expectedElasticQuery);
  }

  private TestRunner runWithAttribute(Map<String, String> attributes) {
      TestRunner runner = TestRunners.newTestRunner(DeltaModeCodeVersionASupprimerProcessor.class);
      runner.setAllowSynchronousSessionCommits(true);
      runner.enqueue("", attributes);
      runner.run();
      return runner;
  }

  public String getListePeriodeModeDeltaAttribute() {
      SortedSet<DatePeriod> periodes = new TreeSet<>();
      periodes.add(createPeriod("1970-01-01", "1972-01-01"));
      periodes.add(createPeriod("2018-07-20", "2019-03-05"));
      return gson.toJson(periodes);
  }

  public String getNouvelleVersionCode() {
      SortedSet<DatePeriod> periodes = new TreeSet<>();
      periodes.add(createPeriod("1970-01-01", "1971-01-01"));
      periodes.add(createPeriod("1971-01-01", "1972-01-01"));
      periodes.add(createPeriod("2018-07-20", "2019-03-05"));
      return gson.toJson(periodes);
  }

  private DatePeriod createPeriod(String dateDebut, String dateFin) {
      return new DatePeriod(LegifranceDateUtils.asDate(dateDebut),
            LegifranceDateUtils.asDate(dateFin));
  }

  private void testAllAttributesPresentOnSuccessTransfer(TestRunner runner) {
      runner.assertAllFlowFilesContainAttribute(DeltaModeCodeVersionASupprimerProcessor.SUCCESS,
            AbstractSimpleProcessor.ELASTIC_QUERY);
      runner.assertAllFlowFilesContainAttribute(DeltaModeCodeVersionASupprimerProcessor.SUCCESS,
            AbstractSimpleProcessor.INDEX_TYPE_ATTRIBUTE);
  }

}
