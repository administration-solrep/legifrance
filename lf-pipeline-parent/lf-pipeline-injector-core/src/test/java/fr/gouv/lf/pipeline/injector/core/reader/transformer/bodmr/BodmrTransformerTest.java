package fr.gouv.lf.pipeline.injector.core.reader.transformer.bodmr;

import fr.gouv.lf.commons.impl.model.bodmr.EsBodmrText;
import fr.gouv.lf.commons.impl.model.bodmr.EsGlobalBodmr;
import fr.gouv.lf.pipeline.injector.core.generated.bodmr.BDMRTextes;
import fr.gouv.lf.pipeline.injector.core.reader.bodmr.BodmrReader;
import org.apache.commons.io.FileUtils;
import org.junit.Test;

import java.io.File;
import java.io.IOException;

import static org.junit.Assert.*;

/**
 * The type Bodmr transformer test.
 */
public class BodmrTransformerTest {

    private static final String PATH_TO_BODMR_XML="src/test/resources/bodmr/bdmr_20210319_0002_0001.xml";

    private BodmrReader bodmrReader;

    /**
     * Test transform.
     * @throws IOException
     */
    @Test
    public void testTransform() throws IOException {
        BDMRTextes bdmrTextes = doReadFileXMLAndConvert(PATH_TO_BODMR_XML);
        assertNotNull("l'object bdmrTextes est null",bdmrTextes);
        EsGlobalBodmr esGlobalBodmr = BodmrTransformer.getInstance().transform(bdmrTextes);
        assertNotNull("L'objet esGlobalBodmr est null ",esGlobalBodmr);
        EsBodmrText bodmrTexts = esGlobalBodmr.getBodmrTexts();
        assertNotNull("L'objet bodmrTexts est null ",bodmrTexts);
        assertEquals("bdmr_20210319_0002_0001.pdf", bodmrTexts.getPdfName());
        assertEquals("BDMR", bodmrTexts.getTypeOfBodmr());
        assertEquals("2", bodmrTexts.getNumber());
        assertNotNull("La Date du bodmr est null ",bodmrTexts.getDateBodmr());
    }

    /**
     * doReadFileXMLAndConvert method that prepare a BDMRTextes for us by passing a filePath and converting it throw BodmrReader.
     *
     * @param filePath the mapped xml
     * @return BDMRTextes
     * @throws IOException
     */
    private BDMRTextes doReadFileXMLAndConvert(String filePath) throws IOException {
        this.bodmrReader = new BodmrReader();
        File xmlFile = new File(filePath);
        assertTrue("Le fichier XML cible n'existe pas.", xmlFile.exists());
        return this.bodmrReader.unmarshaller(FileUtils.readFileToString(xmlFile, "UTF-8"));
    }
}
