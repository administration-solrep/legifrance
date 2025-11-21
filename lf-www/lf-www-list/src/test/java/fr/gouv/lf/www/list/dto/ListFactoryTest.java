package fr.gouv.lf.www.list.dto;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.StringUtils;
import org.junit.Test;

import fr.gouv.lf.commons.impl.enums.sort.DebatParlementaireSort;
import fr.gouv.lf.commons.impl.enums.sort.QuestionParlementaireSort;
import fr.gouv.lf.commons.impl.model.debat.Debat;
import fr.gouv.lf.commons.impl.model.questionsecrites.EsQuestionsEcritesParlementaires;
import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.list.DebatsParlementairesListResponse;
import fr.gouv.lf.engine.api.model.response.list.QuestionsEcritesParlementairesListResponse;
import fr.gouv.lf.www.form.SearchDebatsParlementairesForm;
import fr.gouv.lf.www.form.SearchQuestionsEcritesParlementairesForm;
import fr.gouv.lf.www.list.controller.debatsparlementaires.ListDebatsParlementairesUtils;
import fr.gouv.lf.www.list.dto.qe.ListQuestionsEcritesParlementairesDTO;
import fr.gouv.lf.www.list.utils.questionsecritesparlementaires.ListQuestionsEcritesParlementairesUtils;

import static org.junit.Assert.*;

/**
 * Classe de tests pour {@link ListFactory}.
 *
 * @author Sopra-Steria.
 *
 */
public class ListFactoryTest {
  private static final String MSG_NULL_CONTAINER = "Le container DTO est nul.";

  @Test
  public void testConstructDebatsParlementairesResult() {
    // Creation du formulaire.
    SearchDebatsParlementairesForm form = new SearchDebatsParlementairesForm();
    form.setDateParution("12/12/2019");
    form.setSortValue(DebatParlementaireSort.DEBAT_PARLEMENTAIRE_ASC.name());
    form.setSortOptions(ListDebatsParlementairesUtils.generateSortOptions());
    form.setPage(1);
    form.setPageSize(25);

    // Creation de la reponse.
    DebatsParlementairesListResponse response = new DebatsParlementairesListResponse();
    List<Debat> results = new ArrayList<>();

    Debat debatSN = new Debat();
    debatSN.setOrigine("Sénat");
    debatSN.setDateSeance(new Date());
    debatSN.setDisplaySize("112 Ko");
    debatSN.setAttachmentUrl("SENAT_03122019.pdf");
    debatSN.setTypeAssemblee("SN");
    debatSN.setPathToFile("/debat/senat");
    results.add(debatSN);
    Debat debatCG = new Debat();
    debatCG.setOrigine("Congrès");
    debatCG.setDateSeance(new Date());
    debatCG.setDisplaySize("112 Ko");
    debatCG.setAttachmentUrl("CONGRES_03122019.pdf");
    debatCG.setTypeAssemblee("CG");
    debatCG.setPathToFile("/debat/congres");
    results.add(debatCG);
    Debat debatAN = new Debat();
    debatAN.setOrigine("Assemblée nationale");
    debatAN.setDateSeance(new Date());
    debatAN.setDisplaySize("112 Ko");
    debatAN.setAttachmentUrl("AN_03122019.pdf");
    debatAN.setTypeAssemblee("AN");
    debatAN.setPathToFile("/debat/assemblee");
    results.add(debatAN);

    Facet facet = new Facet();
    Map<String, Integer> mapCount = new HashMap<>();
    mapCount.put("SN", 1);
    mapCount.put("AN", 1);
    mapCount.put("CG", 1);
    facet.setValues(mapCount);

    response.setTypePublicationFacet(facet);
    response.setResults(results);
    response.setTotalResultNumber(results.size());

    // Generation du DTO et verifications.
    ResultContainerDTO resultContainerDTO = ListFactory.constructDebatsParlementairesResult(response, form);
    assertNotNull(MSG_NULL_CONTAINER, resultContainerDTO);
    for(ListResultDTO subDto : resultContainerDTO.getResults()) {
      assertFalse("Le titre du débat est vide", StringUtils.isEmpty(subDto.getTitre()));
      assertFalse("Le nom du débat est vide", StringUtils.isEmpty(subDto.getFileName()));
      assertFalse("La taille du débat est vide", StringUtils.isEmpty(subDto.getFileSize()));
    }
    assertEquals(3, resultContainerDTO.getTotalResultNumber());
  }

  @Test
  public void testConstructQuestionsParlementairesResul() throws ParseException {
    // Creation du formulaire.
    SearchQuestionsEcritesParlementairesForm form = new SearchQuestionsEcritesParlementairesForm();
    form.setPeriodePublication("2018-06-07T00:00:00.000+0000");
    form.setSortValue(QuestionParlementaireSort.QUESTION_ECRITE_PARLEMENTAIRE_ASC.name());
    form.setSortOptions(ListQuestionsEcritesParlementairesUtils.generateSortOptions());
    form.setPage(1);
    form.setPageSize(10);

    // Creation de la reponse.
    QuestionsEcritesParlementairesListResponse response = new QuestionsEcritesParlementairesListResponse();
    List<EsQuestionsEcritesParlementaires> results = new ArrayList<>();
    EsQuestionsEcritesParlementaires esQep = new EsQuestionsEcritesParlementaires();
    esQep.setEmetteur("SENAT");
    esQep.setDateParution(new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSZ").parse("2018-06-07T00:00:00.000+0000"));
    esQep.setId("REDIF_20180028");
    esQep.setRefInjection("REDIF_20180028");
    esQep.setIdTechInjection("REDIF_20180028");
    esQep.setNumeroParution("20180028");
    results.add(esQep);
    response.setResults(results);
    response.setTotalResultNumber(results.size());

    // Generation du DTO et verifications.
    ResultContainerDTO resultContainerDTO = ListFactory.constructQuestionsParlementairesResult(response, form, new HashMap<>());
    assertNotNull(MSG_NULL_CONTAINER, resultContainerDTO);
    assertEquals(1, resultContainerDTO.getTotalResultNumber());
    ListQuestionsEcritesParlementairesDTO subDto = (ListQuestionsEcritesParlementairesDTO) resultContainerDTO.getResults().get(0);
    assertEquals("Sénat", subDto.getTypeParlement());
    assertEquals("Année 2018 - N° 28 - Jeudi 07 juin 2018", subDto.getTitre());
  }

}
