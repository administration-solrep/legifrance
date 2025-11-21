package fr.gouv.lf.pipeline.injector.model.kali;

import java.util.ArrayList;
import java.util.List;

import fr.gouv.lf.pipeline.injector.model.ConteneurXml;

public class KaliContXml extends ConteneurXml {

  private List<String> motsCles = new ArrayList<>();
  private List<String> numsBroch = new ArrayList<>();
  private List<String> activitePro = new ArrayList<>();

  public List<String> getMotsCles() {
      return motsCles;
  }

  public List<String> getNumsBroch() {
      return numsBroch;
  }

  public List<String> getActivitePro() {
      return activitePro;
  }

}
