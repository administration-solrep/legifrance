package fr.gouv.lf.pipeline.injector.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import fr.gouv.lf.commons.impl.model.da.DocumentAdministratif;
import fr.gouv.lf.pipeline.injector.core.reader.DocumentAdministratifReader;
import fr.gouv.lf.pipeline.injector.core.reader.transformer.DocumentAdministratifTransformer;
import fr.gouv.lf.pipeline.injector.model.da.DocumentAdministratifXml;

public class DocumentAdministratifReaderTest {

  private static final String DATA_XML_PATH = "src/test/resources/document_administratif/";

  private String file = DATA_XML_PATH + "DOCATEXT000036570601.xml";

  @Test
  public void process() {
      DocumentAdministratifReader reader = new DocumentAdministratifReader();
      DocumentAdministratifXml xml = reader.process(file);
      DocumentAdministratif es = DocumentAdministratifTransformer.getInstance().transform(xml);

      assertNotNull(es);
      assertEquals("DOCATEXT000036570601", es.getId());
      assertEquals("INTB0600189A", es.getNor());
      assertNull(es.getNature());
  }
}
