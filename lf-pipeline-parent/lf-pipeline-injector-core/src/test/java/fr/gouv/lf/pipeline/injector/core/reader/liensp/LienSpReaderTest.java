package fr.gouv.lf.pipeline.injector.core.reader.liensp;

import fr.gouv.lf.pipeline.injector.model.liensp.FicheSpXml;
import org.junit.Assert;
import org.junit.Test;

public class LienSpReaderTest {

    private static final String FILE_BASE_PATH = "src/test/resources/image_stock/platform/data/files/XML";

    @Test
    public void readLienSp() {
        String filePath = FILE_BASE_PATH
                + "/lienSp/F1.xml";
        LienSpReader reader = new LienSpReader();
        FicheSpXml dl = reader.process(filePath);

        Assert.assertNotNull("La fiche lien SP ne devrait pas être null", dl);
    }
}
