package fr.gouv.lf.pipeline.injector.model.dl;

import java.util.ArrayList;
import java.util.List;

public class ArborescenceXml {

  private List<NiveauXml> niveaux = new ArrayList<>();
  private List<LienXml> liens = new ArrayList<>();

  public List<NiveauXml> getNiveaux() {
      return niveaux;
  }

  public List<LienXml> getLiens() {
      return liens;
  }

}
