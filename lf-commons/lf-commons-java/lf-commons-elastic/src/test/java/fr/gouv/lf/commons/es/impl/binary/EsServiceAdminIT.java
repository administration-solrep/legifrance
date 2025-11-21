package fr.gouv.lf.commons.es.impl.binary;

import java.io.IOException;
import java.util.Properties;

import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.junit.Test;

import fr.gouv.lf.commons.core.util.CommonsTestsUtil;
import fr.gouv.lf.commons.es.context.DefaultEsContext;
import fr.gouv.lf.commons.es.impl.enums.EsIndexTestEnum;
import fr.gouv.lf.commons.impl.enums.EsClusterEnum;

import static org.junit.Assert.*;

public class EsServiceAdminIT {

	private static String scheme;
	private static String host;
	private static int port;

	private static EsServiceAdmin serviceAdmin;

	@BeforeClass
	public static void setUp() throws IOException {
		Properties properties = CommonsTestsUtil.getProperties("elastic.properties", EsServiceGeneralIT.class);
		assertNotNull("L'objet properties généré est nul.", properties);
		assertFalse("L'objet properties généré est vide.", properties.isEmpty());
		host = properties.getProperty("elastic.host");
		assertNotNull("L'host récupéré est nul.", host);
		port = Integer.parseInt(properties.getProperty("elastic.port"));
		assertNotNull("Le port récupéré est nul.", port);
		scheme = properties.getProperty("elastic.scheme");
		assertNotNull("Le protocole récupéré est nul.", scheme);

		DefaultEsContext.instance().createReadCluster(EsClusterEnum.LEGIFRANCE, scheme, port, host);
		DefaultEsContext.instance().setDefaultCluster(EsClusterEnum.LEGIFRANCE);

		serviceAdmin = new EsServiceAdmin();

		// Création de l'index de test
		serviceAdmin.createIndex(EsIndexTestEnum.TEST);
    assertTrue(serviceAdmin.indexExists(EsIndexTestEnum.TEST));
	}

	@AfterClass
	public static void tearDown() {
		// Suppression de l'index de test
		serviceAdmin.deleteIndex(EsIndexTestEnum.TEST);
    assertFalse(serviceAdmin.indexExists(EsIndexTestEnum.TEST));
	}

	@Test
	public void checkIndexExists() {
		// Vérification de l'existence de l'index de test
    assertTrue(serviceAdmin.indexExists(EsIndexTestEnum.TEST));
	}

	@Test
	public void checkAliasesMethods() {
		try {
			serviceAdmin.addIndexAlias(EsIndexTestEnum.TEST, "addAliasTest1");
			serviceAdmin.removeIndexAlias(EsIndexTestEnum.TEST, "addAliasTest1");
			serviceAdmin.modifyAlias("addAliasTest2", new EsIndexTestEnum[] {}, new EsIndexTestEnum[] {EsIndexTestEnum.TEST});
			serviceAdmin.modifyAlias("addAliasTest2", new EsIndexTestEnum[] {EsIndexTestEnum.TEST}, new EsIndexTestEnum[] {});
		} catch (Exception e) {
			// TODO GST reparer getindex et ajouter des assert sur l'assignation des alias
			fail("La gestion des alias de l'index de test a échoué : " + e.getMessage());
		}
	}

}
