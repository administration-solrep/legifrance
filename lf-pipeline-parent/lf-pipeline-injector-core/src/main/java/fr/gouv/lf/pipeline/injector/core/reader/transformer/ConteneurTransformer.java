package fr.gouv.lf.pipeline.injector.core.reader.transformer;

import java.util.ArrayList;
import java.util.List;

import fr.gouv.lf.commons.impl.model.conteneur.FlatConteneur;
import fr.gouv.lf.commons.impl.model.conteneur.FullConteneur;
import fr.gouv.lf.commons.impl.model.conteneur.LienTxt;
import fr.gouv.lf.commons.impl.model.conteneur.Tms;
import fr.gouv.lf.commons.impl.model.texte.FlatTexte;
import fr.gouv.lf.pipeline.injector.model.ConteneurXml;
import fr.gouv.lf.pipeline.injector.model.conteneur.ConteneurLienTexteXml;
import fr.gouv.lf.pipeline.injector.model.conteneur.TmXml;

public class ConteneurTransformer implements XmlToEsTransformer<ConteneurXml, FlatConteneur> {

  /**
   * Constructeur privé
   */
  private ConteneurTransformer() {
      // NOP
  }

  private static class ConteneurTransformerHolder {
      private ConteneurTransformerHolder() {
        // NOP
      }

      private static final ConteneurTransformer instance = new ConteneurTransformer();
  }

  public static ConteneurTransformer getInstance() {
      return ConteneurTransformerHolder.instance;
  }

  public FlatConteneur transform(ConteneurXml xml) {
      if (xml == null) {
        return null;
      }

      FlatConteneur es = new FlatConteneur();

      es.setId(xml.getId());
      es.setAncienId(xml.getAncienId());
      es.setIdEli(xml.getIdEli());
      es.setOrigine(xml.getOrigine());
      es.setUrl(xml.getUrl());
      es.setNature(xml.getNature());
      es.setTitre(xml.getTitre());
      es.setEtat(xml.getEtat());
      es.setNum(xml.getNum());
      es.setNumero(xml.getNumero());
      es.setDatePubli(xml.getDatePubli());

      List<FlatTexte> textes = new ArrayList<>();
      if (!xml.getStructureTxt().getTms().isEmpty()) {
        xml.getStructureTxt().getTms().stream().forEach(tm -> {
            tm.getLiensTxt().forEach(lien -> textes.add(transform(lien)));
        });
      }
      es.getTextes().addAll(textes);

      es.setRelevantDate(xml.getDatePubli());

      return es;
  }

  public FullConteneur transformJorf(ConteneurXml xml) {
      if (xml == null) {
        return null;
      }

      FullConteneur es = new FullConteneur();

      es.setId(xml.getId());
      es.setAncienId(xml.getAncienId());
      es.setIdEli(xml.getIdEli());
      es.setOrigine(xml.getOrigine());
      es.setUrl(xml.getUrl());
      es.setNature(xml.getNature());
      es.setTitre(xml.getTitre());
      es.setEtat(xml.getEtat());
      es.setNum(xml.getNum());
      es.setNumero(xml.getNumero());
      es.setDatePubli(xml.getDatePubli());

      List<TmXml> tms = xml.getStructureTxt().getTms();
      if (!tms.isEmpty()) {
        tms.stream().forEach(tm -> es.getStructure().getTms().add(transform(tm)));
      }
      xml.getStructureTxt().getLiens().stream()
            .forEach(lien -> es.getStructure().getLiens().add(transformLien(lien)));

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

  private FlatTexte transform(ConteneurLienTexteXml xmlTexte) {
      FlatTexte texte = new FlatTexte();

      texte.setId(xmlTexte.getId());
      texte.setTitre(xmlTexte.getTitre());

      return texte;
  }
}
