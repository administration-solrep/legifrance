package fr.gouv.lf.pipeline.injector.core.reader.transformer;

import org.apache.commons.lang3.StringUtils;

import fr.gouv.lf.commons.core.util.XmlToHtmlUtil;
import fr.gouv.lf.commons.impl.model.dl.Arborescence;
import fr.gouv.lf.commons.impl.model.dl.Dossier;
import fr.gouv.lf.commons.impl.model.dl.DossierLegislatif;
import fr.gouv.lf.commons.impl.model.dl.Legislature;
import fr.gouv.lf.commons.impl.model.dl.Lien;
import fr.gouv.lf.commons.impl.model.dl.Niveau;
import fr.gouv.lf.pipeline.injector.model.dl.ArborescenceXml;
import fr.gouv.lf.pipeline.injector.model.dl.DossierLegislatifXml;
import fr.gouv.lf.pipeline.injector.model.dl.LegislatureXml;
import fr.gouv.lf.pipeline.injector.model.dl.LienXml;
import fr.gouv.lf.pipeline.injector.model.dl.NiveauXml;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class DossierLegislatifTransformer
      implements XmlToEsTransformer<DossierLegislatifXml, DossierLegislatif> {

  private DossierLegislatifTransformer() {
  }

  private static class DossierLegislatifTransformerHolder {
      private static final DossierLegislatifTransformer INSTANCE = new DossierLegislatifTransformer();

      private DossierLegislatifTransformerHolder() {
      }
  }

  public static DossierLegislatifTransformer getInstance() {
      return DossierLegislatifTransformerHolder.INSTANCE;
  }

  @Override
  public DossierLegislatif transform(DossierLegislatifXml xml) {
      if (xml == null) {
        return null;
      }

      DossierLegislatif es = new DossierLegislatif();
      SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");

      es.setId(xml.getId());
      es.setAncienId(xml.getAncienId());
      es.setOrigine(xml.getOrigine());
      es.setUrl(xml.getUrl());
      es.setNature(xml.getNature());

      es.setTitre(xml.getTitre());
      es.setType(xml.getType());
      es.setDateCreation(xml.getDateCreation());
      es.setDateDerniereModification(xml.getDateDerniereModification());

    if (xml.getEcheancier() != null && StringUtils.isNotBlank(xml.getEcheancier())) {
        String echeancier = xml.getEcheancier().replaceAll("< br/ >", "");
        es.setEcheancier(XmlToHtmlUtil.convertXMLtoHTML("<ECHEANCIER>" + echeancier + "</ECHEANCIER>", "/echeancier.xsl"));
    } else {
        es.setEcheancier(StringUtils.EMPTY);
    }

    if(xml.getDateMajEcheancier() != null) {
        String dateMaj = xml.getDateMajEcheancier();
        try {
            Date date = formatter.parse(dateMaj);
            es.setDateMajEcheancier(date);
        } catch (ParseException e){};
    }

      es.setExposeMotif(xml.getExposeMotif());

      if (xml.getLegislature() != null) {
        es.setLegislature(transform(xml.getLegislature()));
      }

      if (xml.getArborescence() != null) {
        es.setArborescence(transform(xml.getArborescence()));
      }

      Dossier dossier1 = transform(xml.getIdTexte1(), xml.getLibelleTexte1(),
            xml.getContenuDossier1());
      if (dossier1 != null) {
        es.getDossiers().add(dossier1);
      }
      Dossier dossier2 = transform(xml.getIdTexte2(), xml.getLibelleTexte2(),
            xml.getContenuDossier2());
      if (dossier2 != null) {
        es.getDossiers().add(dossier2);
      }
      Dossier dossier3 = transform(xml.getIdTexte3(), xml.getLibelleTexte3(),
            xml.getContenuDossier3());
      if (dossier3 != null) {
        es.getDossiers().add(dossier3);
      }
      Dossier dossier4 = transform(xml.getIdTexte4(), xml.getLibelleTexte4(),
            xml.getContenuDossier4());
      if (dossier4 != null) {
        es.getDossiers().add(dossier4);
      }
      Dossier dossier5 = transform(xml.getIdTexte5(), xml.getLibelleTexte5(),
            xml.getContenuDossier5());
      if (dossier5 != null) {
        es.getDossiers().add(dossier5);
      }

      return es;
  }

  private Dossier transform(String idTexte, String libelleTexte, String contenuDossier) {
      if (StringUtils.isBlank(idTexte) && StringUtils.isBlank(libelleTexte)
            && StringUtils.isBlank(contenuDossier)) {
        return null;
      }

      Dossier es = new Dossier();
      es.setIdTexte(idTexte);
      es.setLibelleTexte(libelleTexte);
      es.setContenuDossier(contenuDossier);

      return es;
  }

  private Arborescence transform(ArborescenceXml xml) {
      Arborescence es = new Arborescence();

      if (!xml.getLiens().isEmpty()) {
        for (LienXml lien : xml.getLiens()) {
            es.getLiens().add(transform(lien));
        }

      }
      if (!xml.getNiveaux().isEmpty()) {
        for (NiveauXml niveau : xml.getNiveaux()) {
            es.getNiveaux().add(transform(niveau));
        }

      }

      return es;
  }

  private Niveau transform(NiveauXml xml) {
      Niveau es = new Niveau();

      es.setId(xml.getId());
      es.setLibelle(xml.getLibelle());

      if (!xml.getLiens().isEmpty()) {
        for (LienXml lien : xml.getLiens()) {
            es.getLiens().add(transform(lien));
        }

      }
      if (!xml.getNiveaux().isEmpty()) {
        for (NiveauXml niveau : xml.getNiveaux()) {
            es.getNiveaux().add(transform(niveau));
        }
      }

      return es;
  }

  private Lien transform(LienXml xml) {
      Lien es = new Lien();

      es.setId(xml.getId());
      es.setLibelle(xml.getLibelle());
      es.setLien(xml.getLien());
      es.setData(xml.getData());

      return es;
  }

  private Legislature transform(LegislatureXml xml) {
      Legislature es = new Legislature();

      es.setId(xml.getId());
      es.setLibelle(xml.getLibelle());
      es.setDateDebut(xml.getDateDebut());
      es.setDateFin(xml.getDateFin());

      return es;
  }

}
