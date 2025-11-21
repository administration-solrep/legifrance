package fr.gouv.lf.pipeline.nifi.injector.processor;

import org.apache.commons.lang3.StringUtils;
import org.junit.Assert;
import org.junit.Test;

import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.model.article.FileMetadata;
import fr.gouv.lf.commons.impl.model.attachment.FileMetadataUtils;

public class ReadPdfProcessorTest {

  @Test
  public void readJoPatTest() {
      FileMetadata fileMetaData = FileMetadataUtils
            .createFileMetadateFromFileName("BOFFL_1940815_1.pdf", StringUtils.EMPTY);
      Assert.assertNull(fileMetaData.getDatePubli());

      FileMetadata fileMetaData2 = FileMetadataUtils
            .createFileMetadateFromFileName("JO_NA_20080411_257_1.pdf", StringUtils.EMPTY);
      Assert.assertEquals(LegifranceDateUtils.asDate("2008-04-11"), fileMetaData2.getDatePubli());
      Assert.assertEquals("0257", fileMetaData2.getNum());
      Assert.assertEquals("0001", fileMetaData2.getComplementNumber());
      Assert.assertEquals("JO_NA", fileMetaData2.getType());

      FileMetadata fileMetaData3 = FileMetadataUtils
            .createFileMetadateFromFileName("TB_1951_CHRONO.pdf", StringUtils.EMPTY);
      Assert.assertEquals(LegifranceDateUtils.asDate("1951-01-01"), fileMetaData3.getDatePubli());
      Assert.assertEquals("CHRONO", fileMetaData3.getType());

      FileMetadata fileMetaData4 = FileMetadataUtils.createFileMetadateFromFileName(
            "JODEF_19430101_1.pdf", "/PDF/JO_PAT/JODEF_19430101_1.pdf");
      Assert.assertEquals(LegifranceDateUtils.asDate("1943-01-01"), fileMetaData4.getDatePubli());
      Assert.assertEquals("0001", fileMetaData4.getNum());
      Assert.assertEquals("JODEF", fileMetaData4.getType());
  }

  @Test
  public void readDaeTest() {
      FileMetadata fileMetaData = FileMetadataUtils
            .createFileMetadateFromFileName("dae_20060413_0100_0001.pdf.sig", StringUtils.EMPTY);
      Assert.assertEquals(LegifranceDateUtils.asDate("2006-04-13"), fileMetaData.getDatePubli());
      Assert.assertEquals("0100", fileMetaData.getNum());
      Assert.assertEquals("0001", fileMetaData.getComplementNumber());
      Assert.assertEquals("dae", fileMetaData.getType());
      Assert.assertEquals("DAE", fileMetaData.getOrigine());
  }

}
