package fr.gouv.lf.pipeline.nifi.injector.processor;

import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.pipeline.injector.core.utils.VersionUtils;
import fr.gouv.lf.pipeline.injector.model.TexteStructure;
import fr.gouv.lf.pipeline.nifi.injector.processor.model.TraceProcesseurs;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.nifi.util.MockFlowFile;
import org.apache.nifi.util.TestRunner;
import org.apache.nifi.util.TestRunners;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.powermock.api.mockito.PowerMockito;
import org.powermock.core.classloader.annotations.PrepareForTest;
import org.powermock.modules.junit4.PowerMockRunner;

import java.util.*;

import static org.mockito.ArgumentMatchers.any;

@RunWith(PowerMockRunner.class)
@PrepareForTest({ VersionUtils.class })
public class DateProcessorTest {

  private static final String FLOW_FILE_CONTENT = "{\"id\":\"LEGITEXT000006074075\",\"cid\":\"LEGITEXT000006074075\",\"url\":\"texte/struct/LEGI/TEXT/00/00/06/07/40/LEGITEXT000006074075.xml\",\"origine\":\"LEGI\",\"nature\":\"CODE\",\"versions\":[{\"etat\":\"VIGUEUR\",\"id\":\"LEGITEXT000006074075\",\"version\":\"1.0\",\"dateDebut\":\"1973-01-03T00:00:00.000+0000\",\"dateFin\":\"2999-01-01T00:00:00.000+0000\"}]}";

  private static final String EXPECTED_ID_ATTRIBUTE = "LEGITEXT000006074075";

  private static final String EXPECTED_NOUVELLES_VERSIONS_CODE_ATTRIBUTE = "[{\"start\":\"2018-01-01T00:00:00.000+0100\",\"end\":\"2018-06-01T00:00:00.000+0200\"},{\"start\":\"2018-06-01T00:00:00.000+0200\",\"end\":\"2018-06-15T00:00:00.000+0200\"},{\"start\":\"2018-12-15T00:00:00.000+0100\",\"end\":\"2019-01-15T00:00:00.000+0100\"}]";

  private static final String EXPECTED_NOUVELLES_VERSIONS_CODE_ATTRIBUTE_FILTERED_BY_PERIODES_IMPACTEES = "[{\"start\":\"2018-01-01T00:00:00.000+0100\",\"end\":\"2018-06-01T00:00:00.000+0200\"}]";

  private static final List<String> EXPECTED_FLOW_FILES_SUCCESSES_CONTENT = new ArrayList<>();

  static {
    EXPECTED_FLOW_FILES_SUCCESSES_CONTENT.add(
      "{\"texte\":{\"id\":\"LEGITEXT000006074075\",\"cid\":\"LEGITEXT000006074075\",\"url\":\"texte/struct/LEGI/TEXT/00/00/06/07/40/LEGITEXT000006074075.xml\",\"origine\":\"LEGI\",\"nature\":\"CODE\",\"liensTextes\":[],\"versions\":[{\"etat\":\"VIGUEUR\",\"id\":\"LEGITEXT000006074075\",\"version\":\"1.0\",\"dateDebut\":\"1973-01-03T01:00:00.000+0100\",\"dateFin\":\"2999-01-01T01:00:00.000+0100\"}]},\"dateDebutVersion\":\"2018-01-01T00:00:00.000+0100\",\"dateFinVersion\":\"2018-06-01T00:00:00.000+0200\",\"refInjection\":\"null\",\"idTechInjection\":\"20180101\"}");
    EXPECTED_FLOW_FILES_SUCCESSES_CONTENT.add(
      "{\"texte\":{\"id\":\"LEGITEXT000006074075\",\"cid\":\"LEGITEXT000006074075\",\"url\":\"texte/struct/LEGI/TEXT/00/00/06/07/40/LEGITEXT000006074075.xml\",\"origine\":\"LEGI\",\"nature\":\"CODE\",\"liensTextes\":[],\"versions\":[{\"etat\":\"VIGUEUR\",\"id\":\"LEGITEXT000006074075\",\"version\":\"1.0\",\"dateDebut\":\"1973-01-03T01:00:00.000+0100\",\"dateFin\":\"2999-01-01T01:00:00.000+0100\"}]},\"dateDebutVersion\":\"2018-06-01T00:00:00.000+0200\",\"dateFinVersion\":\"2018-06-15T00:00:00.000+0200\",\"refInjection\":\"null\",\"idTechInjection\":\"20180601\"}");
    EXPECTED_FLOW_FILES_SUCCESSES_CONTENT.add(
      "{\"texte\":{\"id\":\"LEGITEXT000006074075\",\"cid\":\"LEGITEXT000006074075\",\"url\":\"texte/struct/LEGI/TEXT/00/00/06/07/40/LEGITEXT000006074075.xml\",\"origine\":\"LEGI\",\"nature\":\"CODE\",\"liensTextes\":[],\"versions\":[{\"etat\":\"VIGUEUR\",\"id\":\"LEGITEXT000006074075\",\"version\":\"1.0\",\"dateDebut\":\"1973-01-03T01:00:00.000+0100\",\"dateFin\":\"2999-01-01T01:00:00.000+0100\"}]},\"dateDebutVersion\":\"2018-12-15T00:00:00.000+0100\",\"dateFinVersion\":\"2019-01-15T00:00:00.000+0100\",\"refInjection\":\"null\",\"idTechInjection\":\"20181215\"}");
  }

  @Before
  public void init() {
    List<Pair<Date, Date>> versionUtilsReturn = new ArrayList<>();
    Pair<Date, Date> firstPair = new ImmutablePair<>(LegifranceDateUtils.asDate("2018-01-01"),
      LegifranceDateUtils.asDate("2018-06-01"));
    Pair<Date, Date> secondPair = new ImmutablePair<>(LegifranceDateUtils.asDate("2018-06-01"),
      LegifranceDateUtils.asDate("2018-06-15"));
    Pair<Date, Date> thirdPair = new ImmutablePair<>(LegifranceDateUtils.asDate("2018-12-15"),
      LegifranceDateUtils.asDate("2019-01-15"));
    versionUtilsReturn.add(firstPair);
    versionUtilsReturn.add(secondPair);
    versionUtilsReturn.add(thirdPair);
    PowerMockito.mockStatic(VersionUtils.class);
    PowerMockito
      .when(VersionUtils.processDate(any(TexteStructure.class), any(String.class), any()))
      .thenReturn(versionUtilsReturn);
  }

  @Test
  public void should_get_error_when_flow_is_invalid() {
    TestRunner runner = runWithFlowContentAndAttribute("", new HashMap<>());
    runner.assertAllFlowFilesTransferred(DateProcessor.ERROR);
    runner.assertTransferCount(DateProcessor.ERROR, 1);
  }

  @Test
  public void should_get_three_successes_one_success_parent_and_zero_to_deletion_when_is_code_and_not_in_delta_mode() {
    TestRunner runner = runWithFlowContentAndAttribute(FLOW_FILE_CONTENT, new HashMap<>());
    runner.assertTransferCount(DateProcessor.SUCCESS_PARENT, 1);
    runner.assertTransferCount(DateProcessor.SUCCESS, 3);
    runner.assertTransferCount(DateProcessor.TO_DELETION_PROCESSOR, 0);
    runner.assertTransferCount(DateProcessor.ERROR, 0);
    assertFlowFilesTransferredToSuccessAreValid(runner.getFlowFilesForRelationship(DateProcessor.SUCCESS));
  }

  @Test
  public void should_get_three_successes_one_success_parent_and_one_to_deletion_when_is_code_and_in_delta_mode() {
    Map<String, String> attributes = new HashMap<>();
    attributes.put(AbstractSimpleProcessor.MODE_DELTA_ATTRIBUTE, "true");
    TestRunner runner = runWithFlowContentAndAttribute(FLOW_FILE_CONTENT, attributes);
    runner.assertTransferCount(DateProcessor.SUCCESS_PARENT, 1);
    runner.assertTransferCount(DateProcessor.SUCCESS, 3);
    runner.assertTransferCount(DateProcessor.TO_DELETION_PROCESSOR, 1);
    runner.assertTransferCount(DateProcessor.ERROR, 0);
    assertFlowFilesTransferredToSuccessAreValid(runner.getFlowFilesForRelationship(DateProcessor.SUCCESS));
    MockFlowFile flowFile = runner.getFlowFilesForRelationship(DateProcessor.TO_DELETION_PROCESSOR).get(0);
    assertFlowFileTransferredToDeletionIsValid(flowFile);
    flowFile.assertAttributeEquals(
      AbstractSimpleProcessor.NOUVELLES_VERSIONS_CODE_MODE_DELTA_ATTRIBUTE,
      EXPECTED_NOUVELLES_VERSIONS_CODE_ATTRIBUTE);
  }

  @Test
  public void should_get_one_success_one_success_parent_and_one_to_deletion_when_is_code_and_in_delta_mode_and_periodes_impactees_attribute() {
    Map<String, String> attributes = new HashMap<>();
    attributes.put(AbstractSimpleProcessor.MODE_DELTA_ATTRIBUTE, "true");
    attributes.put(AbstractSimpleProcessor.LISTE_PERIODES_MODE_DELTA_ATTRIBUTE,
      "[{\"start\":\"2018-01-01T00:00:00.000+0200\",\"end\":\"2018-01-31T00:00:00.000+0100\"}]");
    TestRunner runner = runWithFlowContentAndAttribute(FLOW_FILE_CONTENT, attributes);
    runner.assertTransferCount(DateProcessor.SUCCESS_PARENT, 1);
    runner.assertTransferCount(DateProcessor.SUCCESS, 1);
    runner.assertTransferCount(DateProcessor.TO_DELETION_PROCESSOR, 1);
    runner.assertTransferCount(DateProcessor.ERROR, 0);
    assertFlowFilesTransferredToSuccessAreValid(
      runner.getFlowFilesForRelationship(DateProcessor.SUCCESS));
    MockFlowFile flowFile = runner
      .getFlowFilesForRelationship(DateProcessor.TO_DELETION_PROCESSOR).get(0);
    assertFlowFileTransferredToDeletionIsValid(flowFile);
    flowFile.assertAttributeEquals(
      AbstractSimpleProcessor.NOUVELLES_VERSIONS_CODE_MODE_DELTA_ATTRIBUTE,
      EXPECTED_NOUVELLES_VERSIONS_CODE_ATTRIBUTE_FILTERED_BY_PERIODES_IMPACTEES);
  }

  private void assertFlowFilesTransferredToSuccessAreValid(List<MockFlowFile> flowFiles) {
    flowFiles.forEach(flowFile -> {
      flowFile.assertAttributeExists(TraceProcesseurs.FLOW_OBJECT_ID_ATTRIBUTE);
      flowFile.assertContentEquals(EXPECTED_FLOW_FILES_SUCCESSES_CONTENT.get(flowFiles.indexOf(flowFile)));
    });
  }

  private void assertFlowFileTransferredToDeletionIsValid(MockFlowFile flowFile) {
    flowFile.assertAttributeExists(AbstractSimpleProcessor.NOUVELLES_VERSIONS_CODE_MODE_DELTA_ATTRIBUTE);
    flowFile.assertAttributeExists(AbstractSimpleProcessor.ID_ATTRIBUTE);
    flowFile.assertAttributeExists(TraceProcesseurs.FLOW_OBJECT_ID_ATTRIBUTE);
    flowFile.assertAttributeEquals(AbstractSimpleProcessor.ID_ATTRIBUTE, EXPECTED_ID_ATTRIBUTE);
  }

  private TestRunner runWithFlowContentAndAttribute(String flowContent,
                                                    Map<String, String> attributes) {
    TestRunner runner = TestRunners.newTestRunner(DateProcessor.class);
    runner.setAllowSynchronousSessionCommits(true);
    runner.setProperty(DateProcessor.ROOT_DIR, "test");
    runner.setProperty(DateProcessor.USE_CACHE, "true");
    runner.setAllowSynchronousSessionCommits(true);
    runner.enqueue(flowContent, attributes);
    runner.run();
    return runner;
  }

}
