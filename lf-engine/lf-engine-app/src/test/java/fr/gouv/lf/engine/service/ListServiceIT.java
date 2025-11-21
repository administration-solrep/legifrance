package fr.gouv.lf.engine.service;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import org.apache.commons.lang3.StringUtils;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import fr.gouv.lf.commons.impl.enums.sort.QuestionParlementaireSort;
import fr.gouv.lf.commons.impl.model.questionsecrites.EsQuestionsEcritesParlementaires;
import fr.gouv.lf.engine.Application;
import fr.gouv.lf.engine.api.model.request.list.QuestionsEcritesParlementairesListRequest;
import fr.gouv.lf.engine.api.model.response.list.QuestionsEcritesParlementairesListResponse;

/**
 * Classe de tests pour {@link ListService}.
 *
 * @author Sopra-Steria.
 *
 */
@RunWith(SpringRunner.class)
@SpringBootTest(classes = Application.class)
@Ignore("Mise en ignore du test le temps que l'index soit bien crée sur les envs projets.")
public class ListServiceIT {

  @Autowired
  private ListService listService;

  @Test
  public void testListQuestionsEcrites() {
    QuestionsEcritesParlementairesListRequest request = new QuestionsEcritesParlementairesListRequest();
    request.setSortValue(QuestionParlementaireSort.QUESTION_ECRITE_PARLEMENTAIRE_ASC.name());
    QuestionsEcritesParlementairesListResponse response = this.listService.listQuestionsEcrites(request);
    assertNotNull("Reponse nulle.", response);
    for (EsQuestionsEcritesParlementaires result : response.getResults()) {
      assertTrue("La question écrite ne dispose pas de fichier PDF associé.", StringUtils.isNotEmpty(result.getPdfName()));
      assertTrue("La question écrite ne dispose pas de dateJO.", result.getDateParution() != null);
      assertTrue("La question écrite ne dispose pas de numJO.", StringUtils.isNotEmpty(result.getNumeroParution()));
      assertTrue("La question écrite ne dispose pas de source.", StringUtils.isNotEmpty(result.getEmetteur()));
      assertTrue("La question écrite ne dispose pas de chemin vers le fichier PDF associé.", StringUtils.isNotEmpty(result.getPathToFile()));
    }
  }

}
