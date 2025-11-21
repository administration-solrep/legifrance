package fr.gouv.lf.pipeline.injector.core.reader.transformer;

import java.util.List;

import fr.gouv.lf.commons.impl.model.conteneur.LienTxt;
import fr.gouv.lf.commons.impl.model.conteneur.StructureTxt;
import fr.gouv.lf.commons.impl.model.conteneur.Tms;
import fr.gouv.lf.commons.impl.model.kali.KaliCont;
import fr.gouv.lf.pipeline.injector.model.conteneur.ConteneurLienTexteXml;
import fr.gouv.lf.pipeline.injector.model.conteneur.StructureTxtXml;
import fr.gouv.lf.pipeline.injector.model.conteneur.TmXml;
import fr.gouv.lf.pipeline.injector.model.kali.KaliContXml;

public class KaliContTransformer implements XmlToEsTransformer<KaliContXml, KaliCont> {

  private KaliContTransformer() {
  }

  private static class KaliContTransformerHolder {
      private static final KaliContTransformer INSTANCE = new KaliContTransformer();

      private KaliContTransformerHolder() {
      }
  }

  public static KaliContTransformer getInstance() {
      return KaliContTransformerHolder.INSTANCE;
  }

  @Override
  public KaliCont transform(KaliContXml xml) {
      if (xml == null) {
        return null;
      }

      KaliCont es = new KaliCont();

      es.setId(xml.getId());
      es.setAncienId(xml.getAncienId());
      es.setDatePubli(xml.getDatePubli());
      es.setEtat(xml.getEtat());
      es.getMotsCles().addAll(xml.getMotsCles());
      es.getNumsBroch().addAll(xml.getNumsBroch());
      es.setTitre(xml.getTitre());
      es.getActivitePro().addAll(xml.getActivitePro());
      es.setNature(xml.getNature());
      es.setNum(xml.getNum());
      es.setNumero(xml.getNumero());
      es.setOrigine(xml.getOrigine());

      if (xml.getStructureTxt() != null) {
        es.setStructure(transform(xml.getStructureTxt()));
      }
      es.setDescriptionFusion(xml.getDescriptionFusion());
      es.setDescriptionFusionHtml(transformHtml(xml.getDescriptionFusionHtml()));

      return es;
  }

  private StructureTxt transform(StructureTxtXml xml) {
      StructureTxt es = new StructureTxt();
      if (!xml.getLiens().isEmpty()) {
        xml.getLiens().stream().forEach(lien -> es.getLiens().add(transformLien(lien)));
      }

      if (!xml.getTms().isEmpty()) {
        xml.getTms().stream().forEach(tm -> es.getTms().add(transform(tm)));
      }

      return es;
  }

  private Tms transform(TmXml tm) {
      Tms esTm = new Tms();
      List<TmXml> tms = tm.getTms();
      if (!tms.isEmpty()) {
        tms.stream().forEach(tmChild -> esTm.getTms().add(transform(tmChild)));
      }
      esTm.setNiv(Integer.valueOf(tm.getNiv()));
      esTm.setOrdre(Integer.valueOf(tm.getOrdre()));
      esTm.setTitre(tm.getTitre());
      List<ConteneurLienTexteXml> liens = tm.getLiensTxt();
      if (!liens.isEmpty()) {
        liens.stream().forEach(lien -> esTm.getLiensTxt().add(transformLien(lien)));
      }
      return esTm;
  }

  /*
   * [ALM-1621] Augmenter le contraste pour les gris trop clair
   *
   */
  private String transformHtml(String html) {
      if(html == null) {
        return null;
      }
      return html.replaceAll("color='#808080'", "color='black'");

  }

  private LienTxt transformLien(ConteneurLienTexteXml lien) {
      LienTxt lienTxt = new LienTxt();
      lienTxt.setId(lien.getId());
      lienTxt.setOrdre(lien.getOrdre());
      lienTxt.setNumSequence(lien.getNumSequence());
      lienTxt.setTitre(lien.getTitre());
      lienTxt.setMinistere(lien.getMinistere());
      lienTxt.setNature(lien.getNature());
      lienTxt.setAutorite(lien.getAutorite());
      lienTxt.setEmetteur(lien.getEmetteur());
      lienTxt.setEtat(lien.getEtat());
      lienTxt.setDateModif(lien.getDateModif());
      return lienTxt;
  }

}
