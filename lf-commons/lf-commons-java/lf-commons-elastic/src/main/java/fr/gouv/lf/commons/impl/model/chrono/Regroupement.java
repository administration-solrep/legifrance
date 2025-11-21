package fr.gouv.lf.commons.impl.model.chrono;

import java.util.ArrayList;
import java.util.List;

public class Regroupement {

  private String title;
  private List<Version> versions = new ArrayList<Version>();

  public String getTitle() {
      return title;
  }

  public void setTitle(String title) {
      this.title = title;
  }

  public List<Version> getVersions() {
      return versions;
  }

}
