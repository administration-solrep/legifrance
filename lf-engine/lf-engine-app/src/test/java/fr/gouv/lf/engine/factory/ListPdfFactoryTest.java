package fr.gouv.lf.engine.factory;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import co.elastic.clients.json.JsonpUtils;
import co.elastic.clients.json.SimpleJsonpMapper;
import org.apache.commons.lang.StringUtils;
import co.elastic.clients.elasticsearch.core.SearchRequest;
import org.junit.Before;
import org.junit.Test;
import org.springframework.test.util.ReflectionTestUtils;

import fr.gouv.lf.commons.impl.model.PdfMetadata;
import fr.gouv.lf.commons.impl.model.bocc.EsGlobalBocc;
import fr.gouv.lf.commons.impl.model.bocc.EsParutionBocc;
import fr.gouv.lf.commons.impl.model.bocc.EsTextBocc;
import fr.gouv.lf.commons.impl.model.debat.Debat;
import fr.gouv.lf.commons.impl.model.questionsecrites.EsQuestionsEcritesParlementaires;
import fr.gouv.lf.engine.api.model.response.list.CodeListResponse;
import fr.gouv.lf.engine.api.model.response.list.CodeListResult;
import fr.gouv.lf.engine.api.model.response.list.ConventionsListResponse;
import fr.gouv.lf.engine.api.model.response.list.ConventionsListResult;
import fr.gouv.lf.engine.api.model.response.list.DebatsParlementairesListResponse;
import fr.gouv.lf.engine.api.model.response.list.QuestionsEcritesParlementairesListResponse;
import fr.gouv.lf.engine.api.model.response.list.bocc.BoccGlobalListResponse;
import fr.gouv.lf.engine.api.model.response.list.bocc.BoccTextsListResponse;
import fr.gouv.lf.engine.factory.list.ListPdfFactory;
import fr.gouv.lf.search.util.ProcessingConfiguration;

/**
 * Classe de tests associée a {@link ListPdfFactory}.
 *
 * @author Sopra-Steria.
 */
public class ListPdfFactoryTest {

  private static final List<String> PDF_CODES_FILE_NAMES = Arrays.asList("LEGITEXT000006074230.pdf",
      "LEGITEXT000006074231.pdf");
  private static final List<String> PDF_KALI_FILE_NAMES = Arrays.asList("KALITEXT000006074230.pdf",
      "KALITEXT000006074231.pdf");
  private static final List<String> PDF_QEP_FILE_NAMES = Arrays.asList("seq_20200025_0001_p000.pdf",
      "seq_20200025_0001_p001.pdf");
  private static final List<String> PDF_BOCC_TEXTS_FILE_NAMES = Arrays.asList("boc_20200032_0000_000.pdf",
      "boc_20200032_0000_001.pdf");
  private static final List<String> PDF_BOCC_GLOBALS_FILE_NAMES = Arrays.asList("boc_20200032_0001_p000.pdf",
      "boc_20200032_0002_p000.pdf");
  private static final List<String> PDF_DEBAT_FILE_NAMES = Arrays.asList("AN_2020-090.pdf", "AN_2020-091.pdf");
  private static final String NULL_RESPONSE_MSG = "La réponse générée est nulle.";
  private static final String NULL_PATH_PDF_MSG = "Le document ne comporte pas de chemin pour le PDF associé";
  private static final String NULL_SIZE_PDF_MSG = "Le document ne comporte pas de taille pour le PDF associé";

  private ListPdfFactory listPdfFactory;

  @Before
  public void init() {
    listPdfFactory = new ListPdfFactory();
    ReflectionTestUtils.setField(listPdfFactory, "objectMapper", (new ProcessingConfiguration()).objectMapper());
  }

  @Test
  public void testBuild() {
    SearchRequest searchRequest = listPdfFactory.build(PDF_CODES_FILE_NAMES, 2);
    assertNotNull("La SearchRequest générée est nulle.", searchRequest);
    assertEquals("data_next_pdf_metadata", searchRequest.index().getFirst());
    assertNotNull(searchRequest.query());
    assertEquals("{\"query\":{\"terms\":{\"fileName\":[\"LEGITEXT000006074230.pdf\",\"LEGITEXT000006074231.pdf\"]}},\"size\":2}",
      JsonpUtils.toJsonString(searchRequest, SimpleJsonpMapper.INSTANCE_REJECT_UNKNOWN_FIELDS)
    );
  }

  @Test
  public void testAssociateCodesListAndPdfs() {
    CodeListResponse result = listPdfFactory.associateCodesListAndPdfs(buildCodeListResponse(),
        buildPdfMetadatas(PDF_CODES_FILE_NAMES));
    assertNotNull(NULL_RESPONSE_MSG, result);
    assertEquals(2, result.getResults().size());
    result.getResults().forEach(clr -> {
      assertTrue("Le clr ne comporte pas de nom de PDF associé.", StringUtils.isNotEmpty(clr.getPdfFileName()));
      assertTrue("Le clr ne comporte pas de chemin de PDF associé.",
          StringUtils.isNotEmpty(clr.getPdfFilePath()));
      assertTrue("Le clr ne comporte pas de taille de PDF associé.",
          StringUtils.isNotEmpty(clr.getPdfFileSize()));
      assertEquals(clr.getPdfFileName(), clr.getId() + ".pdf");
    });

  }

  @Test
  public void testAssociateKaliListAndPdfs() {
    ConventionsListResponse result = listPdfFactory.associateKaliListAndPdfs(buildKaliListResponse(),
        buildPdfMetadatas(PDF_KALI_FILE_NAMES));
    assertNotNull(NULL_RESPONSE_MSG, result);
    assertEquals(2, result.getResults().size());
    result.getResults().forEach(clr -> {
      assertTrue("Le clr ne comporte pas de nom de PDF associé.", StringUtils.isNotEmpty(clr.getPdfFileName()));
      assertTrue("Le clr ne comporte pas de chemin de PDF associé.",
          StringUtils.isNotEmpty(clr.getPdfFilePath()));
      assertTrue("Le clr ne comporte pas de taille de PDF associé.",
          StringUtils.isNotEmpty(clr.getPdfFileSize()));
      assertEquals(clr.getPdfFileName(), clr.getId() + ".pdf");
    });
  }

  @Test
  public void testAssociateQuestionsEcritesListAndPdfs() {
    QuestionsEcritesParlementairesListResponse result = listPdfFactory
        .associateQuestionsEcritesListAndPdfs(buildQuestionsEcritesParlementairesListResponse(),
            buildPdfMetadatas(PDF_QEP_FILE_NAMES));
    assertNotNull(NULL_RESPONSE_MSG, result);
    assertEquals(2, result.getResults().size());
    result.getResults().forEach(qep -> {
      assertTrue("Le clr ne comporte pas de chemin de PDF associé.", StringUtils.isNotEmpty(qep.getPathToFile()));
      assertTrue("Le clr ne comporte pas de taille de PDF associé.",
          StringUtils.isNotEmpty(qep.getDisplaySize()));
    });
  }

  @Test
  public void testAssociateBoccTextsAndPdfs() {
    BoccTextsListResponse result = listPdfFactory
        .associateBoccTextsAndPdfs(buildBoccTextsListResponse(), buildPdfMetadatas(PDF_BOCC_TEXTS_FILE_NAMES));
    assertNotNull(NULL_RESPONSE_MSG, result);
    assertEquals(2, result.getTexts().size());
    result.getTexts().forEach(boccText -> {
      assertTrue(NULL_PATH_PDF_MSG, StringUtils.isNotEmpty(boccText.getPathFile()));
      assertTrue(NULL_SIZE_PDF_MSG, StringUtils.isNotEmpty(boccText.getDisplaySize()));
    });
  }

  @Test
  public void testAsssociateBoccsGlobalAndPdfs() {
    BoccGlobalListResponse result = listPdfFactory
        .associateBoccsGlobalAndPdfs(buildBoccGlobalListResponse(), buildPdfMetadatas(PDF_BOCC_GLOBALS_FILE_NAMES));
    assertNotNull(NULL_RESPONSE_MSG, result);
    assertEquals(2, result.getResults().size());
    result.getResults().forEach(parutionBocc -> {
      assertTrue(NULL_PATH_PDF_MSG, StringUtils.isNotEmpty(parutionBocc.getGlobalBocc().getPathFile()));
      assertTrue(NULL_SIZE_PDF_MSG, StringUtils.isNotEmpty(parutionBocc.getGlobalBocc().getDisplaySize()));
    });
  }

  @Test
  public void testAssociateDebatsAndPdfs() {
    DebatsParlementairesListResponse result = listPdfFactory.associateDebatsListAndPdfs(
        buildDebatsParlementairesListResponse(), buildPdfMetadatas(PDF_DEBAT_FILE_NAMES));
    assertNotNull(NULL_RESPONSE_MSG, result);
    assertEquals(2, result.getResults().size());
    result.getResults().forEach(debat -> {
      assertTrue(NULL_PATH_PDF_MSG, StringUtils.isNotEmpty(debat.getPathToFile()));
      assertTrue(NULL_SIZE_PDF_MSG, StringUtils.isNotEmpty(debat.getDisplaySize()));
    });
  }

  private List<PdfMetadata> buildPdfMetadatas(List<String> pdfFileNames) {
    List<PdfMetadata> pdfMetadatas = new ArrayList<>();
    pdfFileNames.forEach(pdfFileName -> pdfMetadatas.add(buildPdfMetadata(pdfFileName)));
    return pdfMetadatas;
  }

  private PdfMetadata buildPdfMetadata(String pdfFileName) {
    PdfMetadata pmd = new PdfMetadata();
    pmd.setFileName(pdfFileName);
    pmd.setDisplaySize("1 Mo");
    pmd.setPathToFile("/LEGI/TEXT/00/00/06/07/42/34/LEGITEXT000006074234/" + pdfFileName);
    return pmd;
  }

  private CodeListResponse buildCodeListResponse() {
    CodeListResponse clr = new CodeListResponse();
    List<CodeListResult> results = new ArrayList<>();
    for (int i = 0; i < 2; i++) {
      CodeListResult clRslt = new CodeListResult();
      clRslt.setId("LEGITEXT00000607423" + i);
      results.add(clRslt);
    }
    clr.setResults(results);
    return clr;
  }

  private ConventionsListResponse buildKaliListResponse() {
    ConventionsListResponse clr = new ConventionsListResponse();
    List<ConventionsListResult> results = new ArrayList<>();
    for (int i = 0; i < 2; i++) {
      ConventionsListResult clRslt = new ConventionsListResult();
      clRslt.setId("KALITEXT00000607423" + i);
      results.add(clRslt);
    }
    clr.getResults().addAll(results);
    return clr;
  }

  private QuestionsEcritesParlementairesListResponse buildQuestionsEcritesParlementairesListResponse() {
    QuestionsEcritesParlementairesListResponse qepResponse = new QuestionsEcritesParlementairesListResponse();
    List<EsQuestionsEcritesParlementaires> results = new ArrayList<>();
    for (int i = 0; i < 2; i++) {
      EsQuestionsEcritesParlementaires esQep = new EsQuestionsEcritesParlementaires();
      esQep.setId("QRASTEXT00004203846" + i + ".xml");
      esQep.setPdfName("seq_20200025_0001_p00" + i + ".pdf");
      results.add(esQep);
    }
    qepResponse.getResults().addAll(results);
    return qepResponse;
  }

  private BoccTextsListResponse buildBoccTextsListResponse() {
    BoccTextsListResponse response = new BoccTextsListResponse();
    List<EsTextBocc> results = new ArrayList<>();
    for (int i = 0; i < 2; i++) {
      EsTextBocc esTextBocc = new EsTextBocc();
      esTextBocc.setFileName("boc_20200032_0000_00" + i + ".pdf");
      results.add(esTextBocc);
    }
    response.getTexts().addAll(results);
    return response;
  }

  private BoccGlobalListResponse buildBoccGlobalListResponse() {
    BoccGlobalListResponse response = new BoccGlobalListResponse();
    List<EsParutionBocc> results = new ArrayList<>();
    for (int i = 1; i < 3; i++) {
      EsParutionBocc esParutionBocc = new EsParutionBocc();
      EsGlobalBocc esGlobalBocc = new EsGlobalBocc();
      esGlobalBocc.setFileName("boc_20200032_000"+i+"_p000.pdf");
      esParutionBocc.setGlobalBocc(esGlobalBocc);
      results.add(esParutionBocc);
    }
    response.getResults().addAll(results);
    return response;
  }

  private DebatsParlementairesListResponse buildDebatsParlementairesListResponse() {
    DebatsParlementairesListResponse response = new DebatsParlementairesListResponse();
    List<Debat> results = new ArrayList<>();
    for (int i = 0; i < 2; i++) {
      Debat debat = new Debat();
      debat.setAttachmentUrl("AN_2020-09" + i + ".pdf");
      results.add(debat);
    }
    response.getResults().addAll(results);
    return response;
  }
}
