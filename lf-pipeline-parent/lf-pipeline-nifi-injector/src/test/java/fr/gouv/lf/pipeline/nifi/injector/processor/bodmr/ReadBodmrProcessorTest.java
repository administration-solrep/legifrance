package fr.gouv.lf.pipeline.nifi.injector.processor.bodmr;

import com.google.gson.JsonParser;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.pipeline.nifi.injector.processor.AbstractReadProcessor;
import org.apache.commons.io.FileUtils;
import org.apache.nifi.util.MockFlowFile;
import org.apache.nifi.util.TestRunner;
import org.apache.nifi.util.TestRunners;
import org.junit.Assert;
import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The type Read bodmr processor test.
 */
public class ReadBodmrProcessorTest {

    private static final String PATH_TO_BODMR_XML="src/test/resources/bodmr/bdmr_20210319_0002_0001.xml";
    private static final String PATH_TO_BODMR_RESULT_JSON="src/test/resources/bodmr/result/bdmr_20210319_0002_0001.json";

    /**
     * Test on trigger.
     *
     * @throws IOException the io exception
     */
    @Test
    public void testOnTrigger() throws IOException {
        //Set flowfile attributes
        Map<String,String> attributes = new HashMap<>();
        String fileName = "bdmr_20210319_0002_0001";
        attributes.put(AbstractReadProcessor.FILE_NAME_ATTRIBUTE, fileName);

        //Prepare the InputStream
        InputStream inputStream = readFile(PATH_TO_BODMR_XML);
        Assert.assertNotNull("L'inputStream est null",inputStream);

        //Creation of a TestRunner by passing an instance of the processor that we would like to test.
        TestRunner runner = TestRunners.newTestRunner(new ReadBodmrProcessor());
        runner.setAllowSynchronousSessionCommits(true);

        //Add inputStream (the xml file) , and attributes to the processor's queue
        runner.enqueue(inputStream,attributes);

        //Run the test processor
        runner.run(1);
        //Verify that the queue is empty after running the processor , that means that the processor did consume the flowfile
        runner.assertQueueEmpty();
        //Retrieve the flowfiles in the success relationship
        List<MockFlowFile> flowFilesForRelationship = runner.getFlowFilesForRelationship(ReadBodmrProcessor.SUCCESS);
        Assert.assertNotNull("La liste des flowfile de la relation SUCCESS du processor est null",flowFilesForRelationship);
        //There is only one flowfile as output in the SUCCESS relationship
        MockFlowFile mockFlowFile = flowFilesForRelationship.get(0);
        //Asset that the values in the flowfile are the ones we configured for bodmr
        Assert.assertEquals(fileName,mockFlowFile.getAttribute(AbstractReadProcessor.FILE_NAME_ATTRIBUTE));
        Assert.assertEquals(EsIndexEnum.DATA_NEXT_BODMR.name(),mockFlowFile.getAttribute(AbstractReadProcessor.INDEX_TYPE_ATTRIBUTE));
        byte[] contentAsByteArray = runner.getContentAsByteArray(mockFlowFile);

        //Compare the expected result , and the result retrieved from the processor , we are doing a deep json comparison
        compareJson(retrieveJsonFromRessources(PATH_TO_BODMR_RESULT_JSON),new String(contentAsByteArray));
    }

    private void compareJson(String jsonOutPut, String resultJson) {
        JsonParser parser = new JsonParser();
        Assert.assertEquals(parser.parse(resultJson),parser.parse(jsonOutPut));
    }

    private String retrieveJsonFromRessources(String pathToBodmrResultJson) throws IOException {
        File file = new File(pathToBodmrResultJson);
        String resultJson = FileUtils.readFileToString(file, StandardCharsets.UTF_8);
        Assert.assertNotNull("le fichier de resultat json est null",resultJson);
        return resultJson;
    }

    private InputStream readFile(String filePath) throws IOException {
        File file = new File(filePath);
        return FileUtils.openInputStream(file);
    }

}
