package fr.gouv.lf.pipeline.injector.core.reader.transformer;

import java.util.ArrayList;
import java.util.List;

import fr.gouv.lf.commons.impl.model.accord.Accord;
import fr.gouv.lf.commons.impl.model.accord.AdressePostale;
import fr.gouv.lf.commons.impl.model.accord.Syndicat;
import fr.gouv.lf.commons.impl.model.accord.Theme;
import fr.gouv.lf.pipeline.injector.model.accord.AccordXml;
import fr.gouv.lf.pipeline.injector.model.accord.AdressePostaleXml;
import fr.gouv.lf.pipeline.injector.model.accord.SyndicatXml;
import fr.gouv.lf.pipeline.injector.model.accord.ThemeXml;

public class AccordTransformer implements XmlToEsTransformer<AccordXml, Accord> {

  private AccordTransformer() {
  }

  private static class AccordTransformerHolder {
      private static final AccordTransformer INSTANCE = new AccordTransformer();

      private AccordTransformerHolder() {
      }
  }

  public static AccordTransformer getInstance() {
      return AccordTransformerHolder.INSTANCE;
  }

  @Override
  public Accord transform(AccordXml xml) {
      if (xml == null) {
        return null;
      }

      Accord es = new Accord();

      es.setId(xml.getId());
      es.setOrigine(xml.getOrigine());
      es.setUrl(xml.getUrl());
      es.setNature(xml.getNature());
      es.setTitreTexte(xml.getTitreTexte());
      es.setAttachementUrl(xml.getAttachementUrl());
      es.setNumero(xml.getNumero());
      es.setSiret(xml.getSiret());
      es.setCodeUniteSignataire(xml.getCodeUniteSignataire());
      es.setDateMaj(xml.getDateMaj());
      es.setDateDepot(xml.getDateDepot());
      es.setDateTexte(xml.getDateTexte());
      es.setRelevantDate(xml.getDateTexte());
      es.setDateEffet(xml.getDateEffet());
      es.setDateFin(xml.getDateFin());
      es.setDateDiffusion(xml.getDateDiffusion());
      es.setCodeApe(xml.getCodeApe());
      es.setCodeIdcc(xml.getCodeIdcc());
      es.setRaisonSociale(xml.getRaisonSociale());
      es.setConformeVersionIntegrale(xml.isConformeVersionIntegrale());
      es.setSecteur(xml.getSecteur());
      es.getSignataires().addAll(xml.getSignataires());

      List<Theme> themes = new ArrayList<>();
      if (!xml.getThemes().isEmpty()) {
        for (ThemeXml xmlTheme : xml.getThemes()) {
            themes.add(transform(xmlTheme));
        }
      }
      es.getThemes().addAll(themes);

      List<Syndicat> syndicats = new ArrayList<>();
      if (!xml.getSyndicats().isEmpty()) {
        for (SyndicatXml xmlSyndicat : xml.getSyndicats()) {
            syndicats.add(transform(xmlSyndicat));
        }
      }
      es.getSyndicats().addAll(syndicats);

      List<AdressePostale> adressesPostales = new ArrayList<>();
      if (!xml.getAdressesPostales().isEmpty()) {
        for (AdressePostaleXml xmlAdressePostale : xml.getAdressesPostales()) {
            adressesPostales.add(transform(xmlAdressePostale));
        }
      }
      es.getAdressesPostales().addAll(adressesPostales);

      return es;
  }

  private Theme transform(ThemeXml xml) {
      Theme es = new Theme();

      es.setCode(xml.getCode());
      es.setLibelle(xml.getLibelle());
      es.setGroupe(xml.getGroupe());

      return es;
  }

  private Syndicat transform(SyndicatXml xml) {
      Syndicat es = new Syndicat();

      es.setCode(xml.getCode());
      es.setLibelle(xml.getLibelle());

      return es;
  }

  private AdressePostale transform(AdressePostaleXml xml) {
      AdressePostale es = new AdressePostale();

      es.setCodePostal(xml.getCodePostal());
      es.setVille(xml.getVille());

      return es;
  }

}
