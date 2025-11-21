package fr.gouv.lf.www.consult.debat.dto;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import java.util.HashMap;
import java.util.Map;

import org.junit.Before;
import org.junit.Test;

import fr.gouv.lf.commons.impl.model.debat.Debat;
import fr.gouv.lf.engine.api.model.response.consult.ConsultDebatResponse;

/**
 * Classe de tests liee a {@link DebatFactory}.
 *
 * @author SOpra-Steria.
 *
 */
public class DebatFactoryTest {

  private Map<String, String> values = new HashMap<>();

  @Before
  public void setUp() {
    this.values = buildMapOfValues();
  }

  @Test
  public void testBuildDebatDTO() {
    values.forEach((key,value)->{
      DebatDTO debatDto = DebatFactory.buildDebatDTO(buildDebatResponse(key, value));
      assertNotNull("Le DTO généré est nul.", debatDto);
      assertEquals(value, debatDto.getAttachmentUrl());
      assertEquals(key, debatDto.getOrigine());
      assertNotNull(debatDto.getTitle());
      assertNotNull(debatDto.getId());
    });

  }

  /**
   * Methode permettant de construire un objet {@code Debat}.
   *
   * @param origine Origine du débat.
   * @param fileName Nom du PDF associe au debat.
   * @return Objet {@code Debat}.
   */
  private ConsultDebatResponse buildDebatResponse(String origine, String fileName) {
    ConsultDebatResponse response = new ConsultDebatResponse();
    Debat debat = new Debat();
    debat.setOrigine(origine);
    debat.setAttachmentUrl(fileName);
    debat.setDateSeance(null);
    debat.setId(debat.getAttachmentUrl());
    response.setDebat(debat);
    return response;
  }

  /**
   * Methode permettant de generer une map de cles/valeurs liee aux differents lieux de debats.
   *
   * @return Une map de cles/valeurs liee aux differents lieux de debats.
   */
  private Map<String, String> buildMapOfValues(){
    Map<String, String> m = new HashMap<>();
    m.put("Assemblée nationale", "AN_2019-12-11.pdf");
    m.put("Sénat", "SN_2019-12-11.pdf");
    m.put("Congrès", "CG_2019-12-11.pdf");
    return m;
  }
}
