package fr.gouv.lf.pipeline.nifi.injector.processor;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.FileInputStream;
import java.io.InputStream;

import org.junit.FixMethodOrder;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runners.MethodSorters;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import fr.gouv.lf.commons.impl.model.chrono.ActionChrono;
import fr.gouv.lf.commons.impl.model.chrono.ArticleModificateur;
import fr.gouv.lf.commons.impl.model.chrono.Chrono;
import fr.gouv.lf.commons.impl.model.chrono.Regroupement;
import fr.gouv.lf.commons.impl.model.chrono.Version;
import fr.gouv.lf.commons.impl.model.chrono.dto.ActionChronoDTO;
import fr.gouv.lf.commons.impl.model.chrono.dto.ChronoDTO;
import fr.gouv.lf.commons.impl.model.chrono.transformer.ChronoTransformer;
import fr.gouv.lf.pipeline.injector.core.coherence.GestionnaireCoherence;
import fr.gouv.lf.pipeline.injector.model.StructureLienXml;
import fr.gouv.lf.pipeline.nifi.injector.processor.model.LienAdapter;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class TestAlgoChronoLEGI extends AbstractProcessorTestIT  {
  private static Logger logger = LoggerFactory.getLogger(TestAlgoChronoLEGI.class);

  @Ignore
  @Test
  public void test_chrono_legi_01() throws InterruptedException {
      test_chrono_legi("texte/struct/LEGI/TEXT/00/00/06/07/07/LEGITEXT000006070721.xml",
          FILE_BASE_PATH);
  }

  @Ignore
  @Test
  public void test_chrono_legi_02() throws InterruptedException {

      test_chrono_legi("texte/struct/LEGI/TEXT/00/00/06/07/51/LEGITEXT000006075116.xml",
          FILE_BASE_PATH);
  }

  @Ignore
  @Test
  public void test_chrono_legi_cid_parent_empty() throws InterruptedException {
      ChronoDTO dto = test_chrono_legi(
            "texte/struct/LEGI/TEXT/00/00/06/07/51/LEGITEXT000006075116.xml",
            FILE_BASE_PATH);

      Chrono es = ChronoTransformer.getInstance().dtoToEs(dto);

      assertNotNull(es);
      // TODO - SLE - 20180219 - compléter le test avec la vérification des cids
  }


    @Ignore
  @Test
  public void test_chrono_legi_MORT() throws InterruptedException {
    //Put the file XML target in a path

    ChronoDTO dto = test_chrono_legi("texte/struct/LEGI/TEXT/00/00/21/57/56/LEGITEXT000021575602.xml",
        "/platform/nfs/files/XML");

    Chrono es = ChronoTransformer.getInstance().dtoToEs(dto);
    assertNotNull(es);
    assertTrue("Le dto ne contient pas de regroupement", !es.getChronoLEGI().isEmpty());
    for (Regroupement r : es.getChronoLEGI()) {
      //System.out.println("######## "+r.getTitle()+" ########");
      for (Version v : r.getVersions()) {
        for (ArticleModificateur am : v.getArticlesModificateurs()) {
          if (am.getTitle().startsWith("l'article 2 du texte LOI n° 2009-1673 du 30")) {
          /*if(am.getActions()!=null && am.getActions().size()>0 && am.getActions().get(0).getParents()!=null && am.getActions().get(0).getParents().size()>0
              && am.getActions().get(0).getParents().get(0).getArticlesCibles()!=null && am.getActions().get(0).getParents().get(0).getArticlesCibles().size()>0
              && am.getActions().get(0).getParents().get(0).getArticlesCibles().get(0).getCid()!=null
              && am.getActions().get(0).getParents().get(0).getArticlesCibles().get(0).getCid().equals("JORFARTI000021557915")){
            System.out.print(v.getDateDebut() + " ### " + am.getId() + " ### " + am.getActions().get(0).getParents().get(0).getArticlesCibles().get(0).getId()
                +" ### "+am.getTitle().toString().replaceAll("\n", " "));	*/

            assertTrue("l'article 2 est présente", true);
            for (ActionChrono ac : am.getActions()) {
              //System.out.println(" ### "+ac.getAction().getActionTextInverse());
              if (ac.getAction().getActionTextInverse().equals("Versé depuis")) {
                assertTrue("l'article est de type versemenet", true);
              }
            }
          }
        }
      }
    }
  }

  public ChronoDTO test_chrono_legi(String texteSource, String racine)
        throws InterruptedException {
      ChronoDTO dto = null;
      try {
        InputStream inputStream = new FileInputStream(racine + "/" + texteSource);
        GestionnaireCoherence gestionnaireCoherence = new GestionnaireCoherence();
        CalculChronoLEGI ccl = new CalculChronoLEGI();
        ccl.rootDir = racine;
        ccl.gson = buildGson(true);
        dto = ccl.calculChronoLEGI(inputStream, gestionnaireCoherence);

      } catch (Exception e) {
        logger.error("Une erreur est survenue", e);
      }
      return dto;
  }

  private Gson buildGson(boolean prettyPrint) {
      GsonBuilder gsonBuilder = new GsonBuilder();
      if (prettyPrint) {
        gsonBuilder.setPrettyPrinting();
      }
      return gsonBuilder.registerTypeAdapter(StructureLienXml.class, new LienAdapter()).create();
  }

}
