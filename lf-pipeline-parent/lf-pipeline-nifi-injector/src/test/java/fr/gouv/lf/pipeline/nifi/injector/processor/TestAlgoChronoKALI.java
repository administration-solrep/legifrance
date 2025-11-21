package fr.gouv.lf.pipeline.nifi.injector.processor;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.io.FileInputStream;
import java.io.InputStream;

import org.junit.FixMethodOrder;
import org.junit.Test;
import org.junit.runners.MethodSorters;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import fr.gouv.lf.commons.impl.model.chrono.dto.ChronoDTO;
import fr.gouv.lf.commons.impl.model.chrono.dto.RegroupementDTO;
import fr.gouv.lf.commons.impl.model.chrono.dto.VersionDTO;
import fr.gouv.lf.pipeline.injector.core.coherence.GestionnaireCoherence;
import fr.gouv.lf.pipeline.injector.model.StructureLienXml;
import fr.gouv.lf.pipeline.nifi.injector.processor.model.LienAdapter;

@FixMethodOrder(MethodSorters.NAME_ASCENDING)
public class TestAlgoChronoKALI extends AbstractProcessorTestIT {
  private static Logger logger = LoggerFactory.getLogger(TestAlgoChronoKALI.class);

  private static final String FILE_PATH_STRUCT = "texte/struct/KALI/TEXT/00/00/33/08/42/KALITEXT000033084215.xml";

  @Test
  public void test_DATA_NEXT_CHRONO_KALI() throws InterruptedException {

      test_DATA_NEXT_CHRONO_KALI(FILE_PATH_STRUCT,
          FILE_BASE_PATH);
  }

  public void test_DATA_NEXT_CHRONO_KALI(String texteSource, String racine)
        throws InterruptedException {
      ChronoDTO dto = null;
      try {
        InputStream inputStream = new FileInputStream(racine + "/" + texteSource);
        GestionnaireCoherence gestionnaireCoherence = new GestionnaireCoherence();
        CalculChronoKALI cck = new CalculChronoKALI();
        cck.rootDir = racine;
        cck.gson = buildGson(true);
        dto = cck.calculChronoKALI(inputStream, gestionnaireCoherence);

      } catch (Exception e) {
        logger.error("Une erreur est survenue", e);
      }

      assertNotNull(dto);
      assertTrue(dto.getChronoLEGI().size()>0);

      // pour notre Cas 2016 => KALITEXT000033084215
      RegroupementDTO regroupement = dto.getChronoLEGI().get("2016");
    assertNotNull(regroupement);
    assertTrue(regroupement.getTitle().equals("2016"));

    // pour la version 2016, il y'a 2 evenements (creation=UNKNOWN et l'extension=JORFARTI000033368096)
    VersionDTO version = regroupement.getVersions().get("2016-11-11");
    assertNotNull(version);
    assertTrue(version.getArticlesModificateurs().size()>1);
    assertTrue(version.getArticlesModificateurs().containsKey("JORFARTI000033368096")
        && version.getArticlesModificateurs().containsKey("UNKNOWN"));
  }

  private Gson buildGson(boolean prettyPrint) {
      GsonBuilder gsonBuilder = new GsonBuilder();
      if (prettyPrint) {
        gsonBuilder.setPrettyPrinting();
      }
      return gsonBuilder.registerTypeAdapter(StructureLienXml.class, new LienAdapter()).create();
  }

}
