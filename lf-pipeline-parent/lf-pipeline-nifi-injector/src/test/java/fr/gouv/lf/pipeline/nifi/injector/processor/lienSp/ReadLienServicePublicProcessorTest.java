package fr.gouv.lf.pipeline.nifi.injector.processor.lienSp;

import fr.gouv.lf.pipeline.nifi.injector.processor.AbstractReadProcessor;
import fr.gouv.lf.pipeline.nifi.injector.processor.liensp.ReadLienServicePublicProcessor;

import org.apache.commons.io.FileUtils;
import org.apache.nifi.util.MockFlowFile;
import org.apache.nifi.util.TestRunner;
import org.apache.nifi.util.TestRunners;
import org.junit.Assert;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReadLienServicePublicProcessorTest {
    private static Logger logger = LoggerFactory.getLogger(ReadLienServicePublicProcessorTest.class);

    private static final String ROOT_DIR = "src/test/resources/image_stock/platform/data/files/XML";
    private static final String FILE_PATH = "/lienSp/F1.xml";

    @Test
    public void testLienSpTransfert() throws IOException {

        //Set flowfile attributes
        Map<String,String> attributes = new HashMap<>();
        String fileName = "F1.xml";
        attributes.put(AbstractReadProcessor.FILE_NAME_ATTRIBUTE, fileName);

        String filePath = ROOT_DIR + FILE_PATH;

        //Prepare the InputStream
        InputStream inputStream = readFile(filePath);
        Assert.assertNotNull("L'inputStream est null",inputStream);

        //Creation of a TestRunner by passing an instance of the processor that we would like to test.
        TestRunner runner = TestRunners.newTestRunner(new ReadLienServicePublicProcessor());
        runner.setAllowSynchronousSessionCommits(true);
        runner.setProperty(ReadLienServicePublicProcessor.ROOT_DIR, ROOT_DIR);

        //Add inputStream (the xml file) , and attributes to the processor's queue
        runner.enqueue(inputStream,attributes);

        //Run the test processor
        runner.run(1);
        //Verify that the queue is empty after running the processor , that means that the processor did consume the flowfile
        runner.assertQueueEmpty();
        //Retrieve the flowfiles in the success relationship
        List<MockFlowFile> flowFilesForRelationship = runner.getFlowFilesForRelationship(ReadLienServicePublicProcessor.SUCCESS);
        Assert.assertNotNull("La liste des flowfile de la relation SUCCESS du processor est null",flowFilesForRelationship);
    }

    private InputStream readFile(String filePath) throws IOException {
        File file = new File(filePath);
        return FileUtils.openInputStream(file);
    }
}
