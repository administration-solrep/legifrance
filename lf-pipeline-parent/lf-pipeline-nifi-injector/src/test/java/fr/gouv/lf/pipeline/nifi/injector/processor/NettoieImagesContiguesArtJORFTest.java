package fr.gouv.lf.pipeline.nifi.injector.processor;

import org.junit.Assert;
import org.junit.Test;

import fr.gouv.lf.pipeline.injector.core.tools.nettoieImages.NettoieImages;

public class NettoieImagesContiguesArtJORFTest {

  @Test
  public void testContenuSansNettoyage() {
      String contenuATester="<p><br/> Les rapporteurs, le rapporteur général adjoint, la rapporteure générale, le commissaire du Gouvernement, et les représentants du ministère de la justice entendus lors de la séance du 27 septembre 2016 ;<br/> Le vice-président et le président de la section du contentieux du Conseil d'Etat, le premier président et le procureur général près la Cour de cassation, le premier président honoraire près cette même cour, la présidente et les représentants de l'Ordre des avocats au Conseil d'Etat et à la Cour de cassation, le président et les représentants du Conseil national des barreaux (CNB), les représentants de l'Association des jeunes avocats aux Conseils (AJAC), de l'association Consommation, logement et cadre de vie (CLCV), ainsi que plusieurs autres personnalités qualifiées, auditionnés au titre de témoins au cours de la même séance,<br/> Est d'avis :</p><p><br/> - de recommander la création d'offices d'avocats au Conseil d'Etat et à la Cour de cassation ;<br/> - d'établir un bilan sur l'accès aux offices, et de formuler des recommandations au garde des sceaux, ministre de la justice, afin d'améliorer cet accès ;</p><p><br/> Sur la base des observations suivantes :</p>";
      NettoieImages ni = new NettoieImages(contenuATester,"");
      Assert.assertFalse("Le contenu a été nettoyé à tort",
            ni.isImageNettoyee());
  }

  @Test
  public void testContenuANettoyer() {
      String contenuATester="<p class='cliche'><br/><br/> Vous pouvez consulter l'intégralité du texte avec ses images à partir de l'extrait du Journal officiel électronique authentifié accessible en bas de page</p><p class='cliche'><br/><br/> Vous pouvez consulter l'intégralité du texte avec ses images à partir de l'extrait du Journal officiel électronique authentifié accessible en bas de page</p>";
      NettoieImages ni = new NettoieImages(contenuATester,"");
      Assert.assertTrue("Le contenu a été nettoyé à tort",
            ni.isNettoyageSucces());
  }

}
