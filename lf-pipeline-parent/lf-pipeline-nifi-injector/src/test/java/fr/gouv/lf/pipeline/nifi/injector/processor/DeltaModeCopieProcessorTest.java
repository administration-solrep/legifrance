package fr.gouv.lf.pipeline.nifi.injector.processor;

import static org.junit.Assert.assertEquals;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;

import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Classe de tests de la methode de detection de la copie, implementee dans
 * {@link DeltaModeCopieStockProcessor}.
 *
 * @author Sopra-Steria.
 */
public class DeltaModeCopieProcessorTest {

  private static Logger logger = LoggerFactory.getLogger(DeltaModeCopieProcessorTest.class);
  private static final String WORK_DIR = "src/test/resources/deltaMode/gestionStock/";
  private static final String WORK_DIR_BDJQUOT_20200804_095349_697_BDJQUOT = WORK_DIR + "20200804_095349_697_BDJQUOT";
  private static final String WORK_DIR_BDJQUOT_20200805_082025_120_BDJQUOT = WORK_DIR + "20200805_082025_120_BDJQUOT";
  private static final String WORK_DIR_BDJQUOT_20200805_193102_540_BDJQUOT = WORK_DIR + "20200805_193102_540_BDJQUOT";
  private static final String WORK_DIR_BDJQUOT_20200806_093359_920_BDJQUOT = WORK_DIR + "20200806_093359_920_BDJQUOT";
  private static final String WORK_DIR_BDJQUOT_20200807_090739_030_BDJQUOT = WORK_DIR + "20200807_090739_030_BDJQUOT";
  private static final String WORK_DIR_BDJQUOT_20200810_212051_497_BDJQUOT = WORK_DIR + "20200810_212051_497_BDJQUOT";
  private static final String WORK_DIR_JOQUOT_20200810_225355_060_JOQUOT = WORK_DIR + "20200810_225355_060_JOQUOT";

  @Test
  public void testVerifyFiles_ShouldAllowCopy() {
    checkOnVerifyFiles(WORK_DIR_BDJQUOT_20200806_093359_920_BDJQUOT, Boolean.TRUE, "QLF");
    checkOnVerifyFiles(WORK_DIR_BDJQUOT_20200810_212051_497_BDJQUOT, Boolean.TRUE, "QLF");
    checkOnVerifyFiles(WORK_DIR_JOQUOT_20200810_225355_060_JOQUOT, Boolean.TRUE, "QLF");
  }

  @Test
  public void testVerifyFiles_ShouldNotAllowCopy() {
    checkOnVerifyFiles(WORK_DIR_BDJQUOT_20200804_095349_697_BDJQUOT, Boolean.FALSE, "QLF");
    checkOnVerifyFiles(WORK_DIR_BDJQUOT_20200805_082025_120_BDJQUOT, Boolean.FALSE, "QLF");
    checkOnVerifyFiles(WORK_DIR_BDJQUOT_20200805_193102_540_BDJQUOT, Boolean.FALSE, "QLF");
    checkOnVerifyFiles(WORK_DIR_BDJQUOT_20200807_090739_030_BDJQUOT, Boolean.FALSE, "PPRD");
  }

  private void checkOnVerifyFiles(String workDir, boolean expectedValue, String env) {
    Path resourceDirectoryQuot = Paths.get(workDir, "resultats.csv");
    String resultsCsvQuot = resourceDirectoryQuot.toFile().getAbsolutePath();
    DeltaModeCopieStockProcessor deltaModeCopieProcessor = new DeltaModeCopieStockProcessor();
    if (deltaModeCopieProcessor != null) {
      try {
        Method method;
        method = deltaModeCopieProcessor.getClass().getDeclaredMethod("verifyFiles", String.class, List.class,
            List.class, String.class);
        if (method != null) {
          method.setAccessible(true);
          assertEquals("Le booléen de copie n'est pas " + expectedValue, expectedValue,
              (boolean) method.invoke(deltaModeCopieProcessor, workDir,
                  Arrays.asList(getVm(env) + "_sys_meshcore_net_resultats_succes.csv"),
                  Arrays.asList(getVm(env) + "_sys_meshcore_net_resultats_erreur.csv"),
                  resultsCsvQuot));
        }
      } catch (IllegalAccessException | IllegalArgumentException | InvocationTargetException
          | NoSuchMethodException | SecurityException e) {
        logger.error("Erreur survenue lors de la vérification du statut de copie : {}", e);
      }
    }
  }

  private String getVm(String env) {
    if ("QLF".equals(env)) {
      return "oqlegi02s";
    } else if ("PPRD".equals(env)) {
      return "ollegi01s";
    }
    return null;
  }

}
