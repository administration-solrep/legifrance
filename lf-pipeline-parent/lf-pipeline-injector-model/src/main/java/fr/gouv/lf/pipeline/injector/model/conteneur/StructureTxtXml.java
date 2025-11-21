package fr.gouv.lf.pipeline.injector.model.conteneur;

import java.util.ArrayList;
import java.util.List;

public class StructureTxtXml {

  private List<TmXml> tms = new ArrayList<>();

  private List<ConteneurLienTexteXml> liens = new ArrayList<>();

  public List<TmXml> getTms() {
      return tms;
  }

  public List<ConteneurLienTexteXml> getLiens() {
      return liens;
  }

}
