package fr.gouv.lf.www.consult.legi.service;

import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;

import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;

import fr.gouv.lf.engine.api.model.request.consult.ArticleIdEliOrAliasRequest;
import fr.gouv.lf.engine.api.model.response.consult.GetArticleResponse;
import fr.gouv.lf.www.consult.eli.AbstractEliTest;
import fr.gouv.lf.www.consult.legi.repository.ConsultRepository;

/**
 * Classe de tests pour {@link ConsultServiceImpl}.
 *
 * @author Sopra Steria.
 *
 */
public class ConsultServiceImplTest extends AbstractEliTest {

  private static final String ID_ELI_ALIAS_ARTICLE = "eli/loi/2015/8/6/EINX1426821L/jo/article_269";

  @Mock
  private ConsultRepository consultRepo;
  @InjectMocks
  private ConsultServiceImpl service;

  private ArticleIdEliOrAliasRequest requestArticle;

  @Before
  public void setUp() {
    this.requestArticle = new ArticleIdEliOrAliasRequest();
    requestArticle.setIdEliOrAlias(ID_ELI_ALIAS_ARTICLE);

    this.service = new ConsultServiceImpl();
    MockitoAnnotations.initMocks(this);
    Mockito.when(this.consultRepo.getArticleWithIdEliOrAlias(any())).thenReturn(buildGenericArticleResponse());

  }

  @Test
  public void testGetArticleWithIdEliOrAlias() {
    GetArticleResponse articleResponse = this.service.getArticleWithIdEliOrAlias(ID_ELI_ALIAS_ARTICLE);
    assertNotNull("La réponse contenant l'article est nulle.", articleResponse);
  }
}
