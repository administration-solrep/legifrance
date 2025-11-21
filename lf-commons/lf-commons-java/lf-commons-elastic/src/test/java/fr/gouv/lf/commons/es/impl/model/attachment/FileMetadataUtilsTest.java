package fr.gouv.lf.commons.es.impl.model.attachment;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.apache.commons.lang3.StringUtils;
import org.junit.Test;

import fr.gouv.lf.commons.core.enums.PdfOrigin;
import fr.gouv.lf.commons.impl.model.article.FileMetadata;
import fr.gouv.lf.commons.impl.model.attachment.FileMetadataUtils;

/**
 * Classe de tests pour {@link FileMetadataUtils}.
 *
 * @author Sopra-Steria.
 *
 */
public class FileMetadataUtilsTest {

  @Test
  public void testCreateFileMetadateFromFileName_ForTB() {
    String fileName = "TB_2015_ANA.pdf";
    String filePath = StringUtils.EMPTY;
    FileMetadata fmd = FileMetadataUtils.createFileMetadateFromFileName(fileName, filePath);
    assertNotNull("Le fileMetadata généré est nul.", fmd);
    assertNotNull("La date est nulle.", fmd.getDatePubli());
    assertEquals("ANA", fmd.getType());
    assertEquals(PdfOrigin.TB.name(), fmd.getOrigine());
  }

  @Test
  public void testCreateFileMetadateFromFileName_ForJONA() {
    String fileName = "JO_NA_20080411_257_1.pdf";
    String filePath = StringUtils.EMPTY;
    FileMetadata fmd = FileMetadataUtils.createFileMetadateFromFileName(fileName, filePath);
    assertNotNull("Le fileMetadata généré est nul.", fmd);
    assertNotNull("La date est nulle.", fmd.getDatePubli());
    assertEquals("JO_NA", fmd.getType());
    assertEquals("0257", fmd.getNum());
    assertEquals("0001", fmd.getComplementNumber());
    assertEquals(PdfOrigin.JO_PAT.name(), fmd.getOrigine());
  }

  @Test
  public void testCreateFileMetadateFromFileName_ForJOEA() {
    String fileName = "joe_20190108_0006_0029.pdf.sig";
    String filePath = StringUtils.EMPTY;
    FileMetadata fmd = FileMetadataUtils.createFileMetadateFromFileName(fileName, filePath);
    assertNotNull("Le fileMetadata généré est nul.", fmd);
    assertNotNull("La date est nulle.", fmd.getDatePubli());
    assertEquals("joe", fmd.getType());
    assertEquals("0006", fmd.getNum());
    assertEquals("0029", fmd.getComplementNumber());
    assertEquals(PdfOrigin.JOE_TEXTE.name(), fmd.getOrigine());
  }

  @Test
  public void testCreateFileMetadateFromFileName_ForDAE() {
    String fileName = "dae_20180801_0003_0001.pdf.sig";
    String filePath = StringUtils.EMPTY;
    FileMetadata fmd = FileMetadataUtils.createFileMetadateFromFileName(fileName, filePath);
    assertNotNull("Le fileMetadata généré est nul.", fmd);
    assertNotNull("La date est nulle.", fmd.getDatePubli());
    assertEquals("dae", fmd.getType());
    assertEquals("0003", fmd.getNum());
    assertEquals("0001", fmd.getComplementNumber());
    assertEquals(PdfOrigin.DAE.name(), fmd.getOrigine());
  }

  @Test
  public void testCreateFileMetadateFromFileName_ForCIRC() {
    String fileName = "cir_29546.pdf";
    String filePath = StringUtils.EMPTY;
    FileMetadata fmd = FileMetadataUtils.createFileMetadateFromFileName(fileName, filePath);
    assertNotNull("Le fileMetadata généré est nul.", fmd);
    assertEquals("cir", fmd.getType());
    assertEquals(PdfOrigin.CIRC.name(), fmd.getOrigine());
  }

  @Test
  public void testCreateFileMetadateFromFileName_ForJOPAT() {
    String fileName = "JORF_NC_19801228_302.pdf";
    String filePath = "/platform/nfs/files/PDF/JO_PAT/JORF_NC_19801228_302.pdf";
    FileMetadata fmd = FileMetadataUtils.createFileMetadateFromFileName(fileName, filePath);
    assertNotNull("Le fileMetadata généré est nul.", fmd);
    assertNotNull("La date est nulle.", fmd.getDatePubli());
    assertEquals("JORF_NC", fmd.getType());
    assertEquals("0302", fmd.getNum());
    assertEquals(PdfOrigin.JO_PAT.name(), fmd.getOrigine());
  }

  @Test
  public void testCreateFileMetadateFromFileName_ForDebat() {
    String fileName = "AN_2018-159.pdf";
    String filePath = StringUtils.EMPTY;
    FileMetadata fmd = FileMetadataUtils.createFileMetadateFromFileName(fileName, filePath);
    assertNotNull("Le fileMetadata généré est nul.", fmd);
    assertEquals("AN", fmd.getType());
    assertEquals(PdfOrigin.DEBAT.name(), fmd.getOrigine());
  }

  @Test
  public void testCreateFileMetadateFromFileName_ForQE() {
    String fileName = "anq_20180022_0001_p000.pdf";
    String filePath = StringUtils.EMPTY;
    FileMetadata fmd = FileMetadataUtils.createFileMetadateFromFileName(fileName, filePath);
    assertNotNull("Le fileMetadata généré est nul.", fmd);
    assertEquals("anq", fmd.getType());
    assertEquals(PdfOrigin.QE.name(), fmd.getOrigine());
  }

  @Test
  public void testCreateFileMetadataFromFileName_ForLEGI() {
    String fileName = "LEGITEXT000006070667.pdf";
    String filePath = StringUtils.EMPTY;
    FileMetadata fmd = FileMetadataUtils.createFileMetadateFromFileName(fileName, filePath);
    assertNotNull("Le fileMetadata généré est nul.", fmd);
    assertEquals("/LEGI/TEXT/00/00/06/07/06/67/LEGITEXT000006070667/"+fileName, fmd.getPathToFile());
    assertEquals(PdfOrigin.LEGI.name(), fmd.getOrigine());
  }

  @Test
  public void testCreateFileMetadataFromFileName_ForKALI() {
    String fileName = "KALITEXT000006070667.pdf";
    String filePath = StringUtils.EMPTY;
    FileMetadata fmd = FileMetadataUtils.createFileMetadateFromFileName(fileName, filePath);
    assertNotNull("Le fileMetadata généré est nul.", fmd);
    assertEquals("/KALI/TEXT/00/00/06/07/06/67/KALITEXT000006070667/"+fileName, fmd.getPathToFile());
    assertEquals(PdfOrigin.KALI.name(), fmd.getOrigine());
  }

  @Test
  public void testCreateTreePath() {
    String treePath = FileMetadataUtils.createTreePath("LEGITEXT000006070239.pdf");
    assertTrue("Le chemin calculé est vide/nul.", StringUtils.isNotEmpty(treePath));
    assertEquals("/LEGI/TEXT/00/00/06/07/02/39/LEGITEXT000006070239/LEGITEXT000006070239.pdf", treePath);
  }

  @Test
  public void testCreateFileMetadataFromFileName_ForBOCC() {
    String fileName = "boc_20170028_0000_0017.pdf";
    String filePath = StringUtils.EMPTY;
    FileMetadata fmd = FileMetadataUtils.createFileMetadateFromFileName(fileName, filePath);
    assertNotNull("Le fileMetadata généré est nul.", fmd);
    assertEquals("/BOCC/2017/0028/bocc/"+fileName, fmd.getPathToFile());
    assertEquals(PdfOrigin.BOCC.name(), fmd.getOrigine());
  }
}
