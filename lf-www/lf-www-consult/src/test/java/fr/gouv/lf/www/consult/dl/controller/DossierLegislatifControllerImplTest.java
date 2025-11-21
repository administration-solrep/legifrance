package fr.gouv.lf.www.consult.dl.controller;

import fr.gouv.lf.commons.core.enums.DossierLegislatifType;
import fr.gouv.lf.www.consult.dl.dto.DossierLegislatifDTO;
import fr.gouv.lf.www.consult.dl.dto.DossierLegislatifDetailDTO;
import fr.gouv.lf.www.consult.dl.dto.DossierLegislatifEcheancierDTO;
import fr.gouv.lf.www.consult.dl.service.DossierLegislatifConsultService;
import fr.gouv.lf.www.consult.dl.util.DossierLegislatifDetailType;
import fr.gouv.lf.www.shared.legislature.dto.LegislatureDTO;
import fr.gouv.lf.www.shared.legislature.service.LegislatureService;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.Before;
import org.junit.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;

import java.util.ArrayList;
import java.util.Date;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class DossierLegislatifControllerImplTest {

    @InjectMocks
    private DossierLegislatifControllerImpl dossierLegislatifController;

    @Mock
    private DossierLegislatifConsultService consultService;

    @Mock
    private LegislatureService legislatureService;

    @Before
    public void setup() {
        dossierLegislatifController = new DossierLegislatifControllerImpl();

        MockitoAnnotations.initMocks(this);

        ReflectionTestUtils.setField(dossierLegislatifController, "consultService", consultService);
        ReflectionTestUtils.setField(dossierLegislatifController, "legislatureService", legislatureService);
    }

    @Test
    public void displayByIdTestNullValue() {

        String id = "test";
        HttpServletRequest httpServletRequest = new MockHttpServletRequest("GET", "/dossierlegislatif/"+id+"/");
        Model model = new ExtendedModelMap();

        Mockito.when(consultService.getDossierLegislatif(id)).thenReturn(null);

        String result = dossierLegislatifController.displayById(id, null, null, httpServletRequest, model);

        assertNotNull(result);
        assertEquals("error/404", result);
    }

    @Test
    public void displayByIdTestOKDisplayDossierLegislatif() {

        String id = "test";
        HttpServletRequest httpServletRequest = new MockHttpServletRequest("GET", "/dossierlegislatif/"+id+"/");
        Model model = new ExtendedModelMap();

        DossierLegislatifDTO dossierLegislatifDTO = generateDossierLegislatifDTO(id);

        Mockito.when(consultService.getDossierLegislatif(id)).thenReturn(dossierLegislatifDTO);

        String result = dossierLegislatifController.displayById(id, null, null, httpServletRequest, model);

        assertNotNull(result);
        assertEquals("displayDossierLegislatif", result);
    }

    @Test
    public void displayByIdTestOKDisplayAucunContenuSansDate() {

        String id = "test";
        HttpServletRequest httpServletRequest = new MockHttpServletRequest("GET", "/dossierlegislatif/"+id+"/");
        Model model = new ExtendedModelMap();

        DossierLegislatifDTO dossierLegislatifDTO = generateDossierLegislatifDTO(id);
        dossierLegislatifDTO.setEcheancier(null);

        Mockito.when(consultService.getDossierLegislatif(id)).thenReturn(dossierLegislatifDTO);

        String result = dossierLegislatifController.displayById(id, DossierLegislatifDetailType.ECHEANCIER.toString(), null, httpServletRequest, model);

        assertNotNull(result);
        assertEquals("displayAucunContenuSansDate", result);
    }

    @Test
    public void displayByIdTestOKEchancierDetailId() {

        String id = "test";
        HttpServletRequest httpServletRequest = new MockHttpServletRequest("GET", "/dossierlegislatif/"+id+"/");
        Model model = new ExtendedModelMap();

        DossierLegislatifDTO dossierLegislatifDTO = generateDossierLegislatifDTO(id);

        Mockito.when(consultService.getDossierLegislatif(id)).thenReturn(dossierLegislatifDTO);

        String result = dossierLegislatifController.displayById(id, DossierLegislatifDetailType.ECHEANCIER.toString(), "échéancier", httpServletRequest, model);

        assertNotNull(result);
        assertEquals("displayDossierLegislatifDetail", result);
        assertTrue(model.containsAttribute("detail"));
    }

    @Test
    public void displayByIdTestOKContenuDetailId() {

        String id = "test";
        HttpServletRequest httpServletRequest = new MockHttpServletRequest("GET", "/dossierlegislatif/"+id+"/");
        Model model = new ExtendedModelMap();

        DossierLegislatifDTO dossierLegislatifDTO = generateDossierLegislatifDTO(id);

        Mockito.when(consultService.getDossierLegislatif(id)).thenReturn(dossierLegislatifDTO);

        String result = dossierLegislatifController.displayById(id, DossierLegislatifDetailType.CONTENU.toString(), "contenu", httpServletRequest, model);

        assertNotNull(result);
        assertEquals("displayDossierLegislatifDetail", result);
        assertTrue(model.containsAttribute("detail"));
    }

    private DossierLegislatifDTO generateDossierLegislatifDTO(String id) {
        DossierLegislatifDTO dossierLegislatifDTO = new DossierLegislatifDTO();
        dossierLegislatifDTO.setId(id);
        dossierLegislatifDTO.setTitre(id);
        dossierLegislatifDTO.setType(DossierLegislatifType.PROPOSITION_LOI);
        LegislatureDTO legislatureDTO = new LegislatureDTO();
        legislatureDTO.setId("legislature");
        legislatureDTO.setLibelle("legislature");
        legislatureDTO.setDateDebut(new Date());
        dossierLegislatifDTO.setLegislature(legislatureDTO);

        DossierLegislatifEcheancierDTO dossierLegislatifEcheancierDTO = new DossierLegislatifEcheancierDTO();
        DossierLegislatifDetailDTO echancier = new DossierLegislatifDetailDTO();
        echancier.setId("échéancier");
        echancier.setLibelle("échéancier");
        echancier.setContenu("échéancier");
        echancier.setType(DossierLegislatifDetailType.ECHEANCIER);
        dossierLegislatifEcheancierDTO.setDetail(echancier);
        dossierLegislatifDTO.setEcheancier(dossierLegislatifEcheancierDTO);

        DossierLegislatifDetailDTO contenu = new DossierLegislatifDetailDTO();
        contenu.setContenu("contenu");
        contenu.setLibelle("contenu");
        contenu.setId("contenu");
        contenu.setType(DossierLegislatifDetailType.CONTENU);
        dossierLegislatifDTO.setDetails(new ArrayList<>());
        dossierLegislatifDTO.getDetails().add(contenu);
        return dossierLegislatifDTO;
    }

}
