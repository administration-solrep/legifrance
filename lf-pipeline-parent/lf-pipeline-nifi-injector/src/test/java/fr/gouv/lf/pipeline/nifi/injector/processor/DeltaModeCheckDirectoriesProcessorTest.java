package fr.gouv.lf.pipeline.nifi.injector.processor;

import com.google.common.io.Resources;
import org.junit.Assert;
import org.junit.Test;

import java.nio.file.Files;
import java.nio.file.Paths;

public class DeltaModeCheckDirectoriesProcessorTest extends DeltaModeCheckDirectoriesProcessor {

  @Test
  public void testExtractionArchive() {
    // On prépare l'arborescence
    String cheminArboTest = Paths.get(Resources.getResource("deltaMode/decompression").getPath().replaceAll(":", ""))
      .toFile().getAbsolutePath();
    String commande = "bash " + cheminArboTest + "/prepareTest.sh " + cheminArboTest;
    executeCommand(commande, "");

    // On extrait l'archive
    extractArchives(Paths.get(cheminArboTest + "/testDecompression/entree/BDJQuot"),
      Paths.get(cheminArboTest + "/testDecompression/sortie/BDJQuot"), "", "BDJQUOT");

    // On va vérifier le résultat
    Assert.assertFalse(Files.exists(Paths.get(cheminArboTest, "/testDecompression/entree/BDJQuot/archive1.tar.gz")));
    Assert.assertFalse(Files.exists(Paths.get(cheminArboTest, "/testDecompression/entree/BDJQuot/archive2.tar.gz")));
    Assert.assertTrue(Files.exists(Paths.get(cheminArboTest, "/testDecompression/entree/BDJQuot/archive1/test1.txt")));
    Assert.assertTrue(Files.exists(Paths.get(cheminArboTest, "/testDecompression/entree/BDJQuot/archive2/test2.txt")));
    Assert.assertTrue(Files.exists(Paths.get(cheminArboTest, "/testDecompression/sortie/BDJQuot/archive1.tar.gz")));
    Assert.assertTrue(Files.exists(Paths.get(cheminArboTest, "/testDecompression/sortie/BDJQuot/archive2.tar.gz")));
  }
}
