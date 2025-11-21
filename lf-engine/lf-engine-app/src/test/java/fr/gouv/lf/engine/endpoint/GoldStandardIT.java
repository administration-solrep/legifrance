package fr.gouv.lf.engine.endpoint;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFSheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.Assert;
import org.junit.BeforeClass;
import org.junit.Ignore;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

import com.google.common.collect.Lists;

import fr.gouv.lf.commons.core.search.dto.ChampDTO;
import fr.gouv.lf.commons.core.search.dto.CritereDTO;
import fr.gouv.lf.commons.core.search.dto.RechercheSpecifiqueDTO;
import fr.gouv.lf.commons.core.search.dto.SearchRequestDTO;
import fr.gouv.lf.commons.core.search.enums.FondRecherche;
import fr.gouv.lf.commons.core.search.enums.Operateur;
import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.commons.core.search.enums.TypeRecherche;
import fr.gouv.lf.engine.Application;
import fr.gouv.lf.engine.api.model.response.search.SearchResponseDTO;
import fr.gouv.lf.engine.api.model.response.search.SearchResult;
import fr.gouv.lf.engine.api.model.response.search.SearchTitle;
import fr.gouv.lf.engine.service.SearchService;

@RunWith(SpringRunner.class)
@SpringBootTest(classes = Application.class)
@Ignore("Jeu de données à jouer manuellement pour déterminer l'écart de l'implémentation de la recherche avec la cible")
public class GoldStandardIT {

  @Autowired
  private SearchService elasticService;

  private static List<GoldStandardTestModel> models = new ArrayList<>();

  @Test
  public void test0() {
    test(0);
  }

  @Test
  public void test1() {
    test(1);
  }

  @Test
  public void test2() {
    test(2);
  }

  @Test
  public void test3() {
    test(3);
  }

  @Test
  public void test4() {
    test(4);
  }

  @Test
  public void test5() {
    test(5);
  }

  @Test
  public void test6() {
    test(6);
  }

  @Test
  public void test7() {
    test(7);
  }

  @Test
  public void test8() {
    test(8);
  }

  @Test
  public void test9() {
    test(9);
  }

  @Test
  public void test10() {
    test(10);
  }

  @Test
  public void test11() {
    test(11);
  }

  @Test
  public void test12() {
    test(12);
  }

  @Test
  public void test13() {
    test(13);
  }

  @Test
  public void test14() {
    test(14);
  }

  private void test(int rowTestNumber) {
    GoldStandardTestModel goldStandardTestModel = models.get(rowTestNumber);

    SearchRequestDTO request = new SearchRequestDTO();
    request.setFond(FondRecherche.ALL);
    RechercheSpecifiqueDTO rechercheSpecifiqueDTO = new RechercheSpecifiqueDTO();
    rechercheSpecifiqueDTO.setPageNumber(1);
    rechercheSpecifiqueDTO.setPageSize(25);
    ChampDTO champDTO = new ChampDTO();
    champDTO.setOperateur(Operateur.ET);
    champDTO.setTypeChamp(TargetType.ALL);
    CritereDTO critereDTO = new CritereDTO();
    critereDTO.setTypeRecherche(TypeRecherche.TOUS_LES_MOTS_DANS_UN_CHAMP);
    critereDTO.setValeur(goldStandardTestModel.getSearchText());
    champDTO.setCriteres(Lists.newArrayList(critereDTO));
    rechercheSpecifiqueDTO.setChamps(Lists.newArrayList(champDTO));
    request.setRecherche(rechercheSpecifiqueDTO);
    SearchResponseDTO response = elasticService.search(request);

    if (goldStandardTestModel.getExpectedNbResult() != null) {
      Assert.assertEquals("Wrong expected number of result", response.getTotalResultNumber(),
        Long.valueOf(goldStandardTestModel.getExpectedNbResult()).longValue());
    }

    for (String id : goldStandardTestModel.getRequiredTextId()) {
      Assert.assertTrue("Required : Id " + id + " not found in result",
        responseContainsId(response, id));
    }

    for (String id : goldStandardTestModel.getForbiddenTextId()) {
      Assert.assertFalse("Forbidden : Id " + id + " found in result",
        responseContainsId(response, id));
    }
  }

  private boolean responseContainsId(SearchResponseDTO response, String id) {
    for (SearchResult result : response.getResults()) {
      if (result.getTitles() == null) {
        return false;
      }

      for (SearchTitle title : result.getTitles()) {
        if (title.getId().startsWith(id)) {
          return true;
        }
      }
    }
    return false;
  }

  @BeforeClass
  public static void loadGoldStandard() throws IOException {

    GoldStandardIT.class.getResource("/");

    // Finds the workbook instance for XLSX file
    XSSFWorkbook myWorkBook = new XSSFWorkbook(
      GoldStandardIT.class.getResourceAsStream("/GoldStandard.xlsx"));

    // Return first sheet from the XLSX workbook
    XSSFSheet mySheet = myWorkBook.getSheetAt(0);

    // Get iterator to all the rows in current sheet
    Iterator<Row> rowIterator = mySheet.iterator();

    // Traversing over each row of XLSX file
    int cpt = 0;
    while (rowIterator.hasNext()) {
      Row row = rowIterator.next();
      if (cpt == 0) {
        cpt++;
        continue;
      }

      // For each row, iterate through each columns
      Iterator<Cell> cellIterator = row.cellIterator();
      GoldStandardTestModel model = new GoldStandardTestModel();
      while (cellIterator.hasNext()) {
        Cell cell = cellIterator.next();

        String val = getCellValueAsString(cell);

        if (cell.getColumnIndex() == 0) {
          model.setId(val);
        } else if (cell.getColumnIndex() == 1) {
          model.setSearchText(val);
        } else if (cell.getColumnIndex() == 2) {
          if (StringUtils.isNotBlank(val)) {
            model.setExpectedNbResult(Double.valueOf(val).intValue());
          }

        } else if (cell.getColumnIndex() == 3) {
          if (StringUtils.isNotBlank(val)) {
            model.getRequiredTextId().addAll(Arrays.asList(val.split(",")));
          }
        } else if (cell.getColumnIndex() == 4) {
          if (StringUtils.isNotBlank(val)) {
            model.getForbiddenTextId().addAll(Arrays.asList(val.split(",")));
          }
        }

      }
      models.add(model);
      cpt++;
    }
  }

  private static String getCellValueAsString(Cell cell) {
    String val = null;
    switch (cell.getCellType()) {
      case STRING:
        val = cell.getStringCellValue();
        break;
      case NUMERIC:
        val = cell.getNumericCellValue() + "";
        break;
      case BOOLEAN:
        val = cell.getBooleanCellValue() + "";
        break;
      default:

    }

    return val;
  }
}
