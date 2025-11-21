package fr.gouv.lf.pipeline.nifi.injector;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;
import org.junit.Assert;
import org.junit.Test;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.model.structure.StructureLien;
import fr.gouv.lf.commons.impl.model.structure.StructureLienArticle;
import fr.gouv.lf.commons.impl.model.structure.StructureLienSection;
import fr.gouv.lf.pipeline.injector.model.StructureLienXml;
import fr.gouv.lf.pipeline.injector.model.TexteStructure;
import fr.gouv.lf.pipeline.nifi.injector.processor.model.LienAdapter;

public class GsonTest {

  @Test
  public void testSerialize() {
      TexteStructure ts = createSampleTexteStructure();

      Gson gson = new GsonBuilder().registerTypeAdapter(StructureLienXml.class, new LienAdapter())
            .setDateFormat(LegifranceDateUtils.EXTENDED_FORMAT).create();
      String json = gson.toJson(ts);

      Assert.assertNotNull("La sérialisation a échoué : null", json);
      Assert.assertFalse("La sérialisation a échoué : vide", StringUtils.isBlank(json));
  }

  @Test
  public void testDeserialize() {
      TexteStructure original = createSampleTexteStructure();

      Gson gson = new GsonBuilder().registerTypeAdapter(StructureLien.class, new LienAdapter())
            .setDateFormat(LegifranceDateUtils.EXTENDED_FORMAT).create();
      String json = gson.toJson(original);

      TexteStructure deserialized = gson.fromJson(json, TexteStructure.class);
      Assert.assertNotNull("La désérialisation a échoué : null", deserialized);
      Assert.assertEquals("La désérialisation a échoué : id", original.getId(),
            deserialized.getId());
      Assert.assertEquals("La désérialisation a échoué : cid", original.getCid(),
            deserialized.getCid());
      Assert.assertEquals("La désérialisation a échoué : origine", original.getOrigine(),
            deserialized.getOrigine());
      Assert.assertEquals("La désérialisation a échoué : url", original.getUrl(),
            deserialized.getUrl());
      Assert.assertEquals("La désérialisation a échoué : taille liste article",
            original.getLiensArticles().size(), deserialized.getLiensArticles().size());
      Assert.assertEquals("La désérialisation a échoué : taille liste section",
            original.getLiensSections().size(), deserialized.getLiensSections().size());
  }

  private TexteStructure createSampleTexteStructure() {
      TexteStructure ts = new TexteStructure();
      ts.setId("ID");
      ts.setCid("CID");
      ts.setOrigine("ORIGINE");
      ts.setUrl("URL");
      List<StructureLien> lts = new ArrayList<>();

      StructureLienArticle article1 = new StructureLienArticle();
      article1.setId("id");
      article1.setUrl("url");
      article1.setDateDebut(new Date());
      article1.setDateFin(new Date());

      StructureLienSection section1 = new StructureLienSection();
      section1.setId("id");
      section1.setUrl("url");
      section1.setDateDebut(new Date());
      section1.setDateFin(new Date());
      section1.setCid("cid");
      section1.setEtat("etat");
      section1.setOrdre(1l);
      section1.setTitre("titre");
      section1.setCommentaire("commentaire");

      lts.add(article1);
      lts.add(section1);

      ts.getLiensTextes().addAll(lts);
      return ts;
  }

}
