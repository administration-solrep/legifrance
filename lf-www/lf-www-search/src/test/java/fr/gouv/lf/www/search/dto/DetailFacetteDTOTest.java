package fr.gouv.lf.www.search.dto;

import static org.junit.Assert.assertEquals;

import java.util.HashMap;
import java.util.Map;

import org.junit.Before;
import org.junit.Test;

import fr.gouv.lf.www.shared.dto.DetailFacetteDTO;

public class DetailFacetteDTOTest {


  DetailFacetteDTO detail;
  @Before
  public void init(){
      detail = new DetailFacetteDTO();
  }

  @Test
  public void generatKeyFromLabelTest1(){
      detail.setLabel("Test");
      assertEquals("TEST", detail.generateKeyFromLabel());
  }

  @Test
  public void generatKeyFromLabelTest2(){
      detail.setLabel("Test3");
      assertEquals("TEST3", detail.generateKeyFromLabel());
  }

  @Test
  public void generatKeyFromLabelTest3(){
      detail.setLabel("TeSt");
      assertEquals("TEST", detail.generateKeyFromLabel());
  }

  @Test
  public void generatKeyFromLabelTest4(){
      detail.setLabel("tést");
      assertEquals("TST", detail.generateKeyFromLabel());
  }

  @Test
  public void generatKeyFromLabelTest5(){
      detail.setLabel("Te st");
      assertEquals("TEST", detail.generateKeyFromLabel());
  }

  @Test
  public void generatKeyFromLabelTest6(){
      detail.setLabel("T'est");
      assertEquals("TEST", detail.generateKeyFromLabel());
  }

  @Test
  public void generatKeyFromLabelTest7(){
      detail.setLabel("Tes@t");
      assertEquals("TEST", detail.generateKeyFromLabel());
  }

  @Test
  public void generatKeyFromLabelTest8(){
      detail.setLabel("");
      assertEquals("", detail.generateKeyFromLabel());
  }

  @Test
  public void generatKeyFromLabelTest9(){
      assertEquals("UnknowLabel", detail.generateKeyFromLabel());
  }


  @Test
  public void nbChildTermWithoutZeroTest1(){
      Map<String, DetailFacetteDTO> mapEnfant = new HashMap<>();
      DetailFacetteDTO enfant = new DetailFacetteDTO();
      enfant.setNombre(0);
      mapEnfant.put("enfant1",enfant);
      DetailFacetteDTO enfant2 = new DetailFacetteDTO();
      enfant2.setNombre(1);
      mapEnfant.put("enfant2",enfant2);
      DetailFacetteDTO enfant3 = new DetailFacetteDTO();
      enfant3.setNombre(15);
      mapEnfant.put("enfant3",enfant3);
      detail.setEnfants(mapEnfant);

      assertEquals(Integer.valueOf(2), detail.nbChildTermWithoutZero());
  }

  @Test
  public void nbChildTermWithoutZeroTest2(){
      Map<String, DetailFacetteDTO> mapEnfant = new HashMap<>();
      DetailFacetteDTO enfant = new DetailFacetteDTO();
      enfant.setNombre(0);
      mapEnfant.put("enfant1",enfant);
      DetailFacetteDTO enfant2 = new DetailFacetteDTO();
      enfant2.setNombre(0);
      mapEnfant.put("enfant2",enfant2);
      DetailFacetteDTO enfant3 = new DetailFacetteDTO();
      enfant3.setNombre(0);
      mapEnfant.put("enfant3",enfant3);
      detail.setEnfants(mapEnfant);

      assertEquals(Integer.valueOf(0), detail.nbChildTermWithoutZero());
  }

  @Test
  public void nbChildTermWithoutZeroTest3(){
      Map<String, DetailFacetteDTO> mapEnfant = new HashMap<>();
      detail.setEnfants(mapEnfant);
      assertEquals(Integer.valueOf(0), detail.nbChildTermWithoutZero());
  }

  @Test
  public void nbChildTermWithoutZeroTest4(){
      assertEquals(Integer.valueOf(0), detail.nbChildTermWithoutZero());
  }

  @Test
  public void nbChildTermWithoutZeroTest5(){
      Map<String, DetailFacetteDTO> mapEnfant = new HashMap<>();
      DetailFacetteDTO enfant = new DetailFacetteDTO();
      enfant.setNombre(0);
      mapEnfant.put("enfant1",enfant);
      DetailFacetteDTO enfant2 = new DetailFacetteDTO();
      enfant2.setNombre(-1);
      mapEnfant.put("enfant2",enfant2);
      DetailFacetteDTO enfant3 = new DetailFacetteDTO();
      enfant3.setNombre(0);
      mapEnfant.put("enfant3",enfant3);
      detail.setEnfants(mapEnfant);

      assertEquals(Integer.valueOf(0), detail.nbChildTermWithoutZero());
  }

  @Test
  public void nbChildTermWithoutZeroTest6(){
      Map<String, DetailFacetteDTO> mapEnfant = new HashMap<>();
      DetailFacetteDTO enfant = new DetailFacetteDTO();
      enfant.setNombre(99999999);
      mapEnfant.put("enfant1",enfant);
      DetailFacetteDTO enfant2 = new DetailFacetteDTO();
      enfant2.setNombre(-1);
      mapEnfant.put("enfant2",enfant2);
      DetailFacetteDTO enfant3 = new DetailFacetteDTO();
      enfant3.setNombre(0);
      mapEnfant.put("enfant3",enfant3);
      detail.setEnfants(mapEnfant);

      assertEquals(Integer.valueOf(1), detail.nbChildTermWithoutZero());
  }

}
