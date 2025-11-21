package fr.gouv.lf.www.search.form;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNotNull;

import java.util.HashMap;
import java.util.Map;

import org.junit.Before;
import org.junit.Test;

import fr.gouv.lf.www.form.SearchCetatForm;
import fr.gouv.lf.www.shared.dto.DetailFacetteDTO;
import fr.gouv.lf.www.shared.dto.FacetDTO;

public class SearchCetatFormTest {

  Map<String, FacetDTO> mapFacetInitiale;
  DetailFacetteDTO detailInitial1;
  DetailFacetteDTO detailInitial2;

  private static final String nomDetail1 = "nom1";
  private static final String nomDetail2 = "nom2";
  private static final String nomFacet = "test";

  @Before
  public void init(){
      mapFacetInitiale = new HashMap<>();
      FacetDTO facetInitiale = new FacetDTO();
      Map<Object, DetailFacetteDTO> mapDetailleInitiale = new HashMap<>();

      detailInitial1 = new DetailFacetteDTO();
      detailInitial1.setCochee(true);
      detailInitial1.setLabel(nomDetail1);
      detailInitial1.setNombre(1);
      mapDetailleInitiale.put(detailInitial1.generateKeyFromLabel(), detailInitial1);

      detailInitial2 = new DetailFacetteDTO();
      detailInitial2.setCochee(false);
      detailInitial2.setLabel(nomDetail2);
      detailInitial2.setNombre(0);
      mapDetailleInitiale.put(detailInitial2.generateKeyFromLabel(), detailInitial2);

      facetInitiale.setValues(mapDetailleInitiale);
      mapFacetInitiale.put(nomFacet, facetInitiale);
  }

  @Test
  public void updateFacetTest(){


      SearchCetatForm form = new SearchCetatForm();
      form.setMapFacets(mapFacetInitiale);


      FacetDTO facetMaj = new FacetDTO();
      Map<Object, DetailFacetteDTO> detailleMaj = new HashMap<>();

      DetailFacetteDTO detailMaj1 = new DetailFacetteDTO();
      detailMaj1.setCochee(true);
      detailMaj1.setLabel(nomDetail1);
      detailMaj1.setNombre(15);
      detailleMaj.put(detailMaj1.generateKeyFromLabel(), detailMaj1);

      DetailFacetteDTO detailMaj2 = new DetailFacetteDTO();
      detailMaj2.setCochee(false);
      detailMaj2.setLabel(nomDetail2);
      detailMaj2.setNombre(3);
      detailleMaj.put(detailMaj2.generateKeyFromLabel(), detailMaj2);

      facetMaj.setValues(detailleMaj);

      //Methode qu'on veut tester
      form.updateFacet(nomFacet, facetMaj);

      Map<String, FacetDTO> facettes = form.getMapFacets();

      FacetDTO facette = facettes.get(nomFacet);
      assertNotNull(facette);

      Map<Object, DetailFacetteDTO> values = facette.getValues();
      DetailFacetteDTO detailTest1 = values.get(detailInitial1.generateKeyFromLabel());
      assertNotNull(detailTest1);

      assertEquals(detailTest1.getCochee(), detailInitial1.getCochee());
      assertEquals(detailTest1.getLabel(), detailInitial1.getLabel());
      assertNotEquals(Integer.valueOf(1), detailTest1.getNombre());
      assertEquals(Integer.valueOf(15), detailTest1.getNombre());

      DetailFacetteDTO detailTest2 = values.get(detailInitial2.generateKeyFromLabel());
      assertNotNull(detailTest2);

      assertEquals(detailTest2.getCochee(), detailInitial2.getCochee());
      assertEquals(detailTest2.getLabel(), detailInitial2.getLabel());
      assertNotEquals(Integer.valueOf(0), detailTest2.getNombre());
      assertEquals(Integer.valueOf(3), detailTest2.getNombre());
  }
}
