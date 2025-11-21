package fr.gouv.lf.pipeline.injector.core.reader.transformer;

import fr.gouv.lf.commons.impl.model.debat.Debat;
import fr.gouv.lf.pipeline.injector.model.debat.DebatXml;

public class DebatTransformer implements XmlToEsTransformer<DebatXml, Debat> {

  private DebatTransformer() {
  }

  private static class DebatTransformerHolder {
      private static final DebatTransformer INSTANCE = new DebatTransformer();

      private DebatTransformerHolder() {
      }
  }

  public static DebatTransformer getInstance() {
      return DebatTransformerHolder.INSTANCE;
  }

  @Override
  public Debat transform(DebatXml xml) {
      if (xml == null) {
        return null;
      }

      Debat es = new Debat();

      es.setId(xml.getId());
      es.setIdEli(xml.getIdEli());
      es.setOrigine(xml.getOrigine());
      es.setDateSeance(xml.getDateSeance());
      es.setDateParution(xml.getDateParution());
      es.setAnneeParution(xml.getAnneeParution());
      es.setTypeAssemblee(xml.getTypeAssemblee());
      es.setLegislature(xml.getLegislature());
      es.setNumeroParution(xml.getNumeroParution());
      es.setNomSession(xml.getNomSession());
      es.setSession(xml.getSession());
      es.setAttachmentUrl(xml.getAttachmentUrl());

      return es;
  }

}
