package fr.gouv.lf.commons.impl.model.chrono.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Collections;
import java.util.SortedMap;
import java.util.TreeMap;

@Schema(description = "Objet définissant le regroupement de plusieurs versions")
public class RegroupementDTO implements ChronoArbre {

  @Schema(description="Titre du regroupement", example="2015")
  private String title;

  @Schema(description="Détermine si le détail du regroupement est chargé", example="true")
  private boolean isDetailLoaded = false;

  @Schema(description="Map listant les versions dans l'ordre antéchronologique. "
        + " La clé correspond à la date de la version")
  private SortedMap<String, VersionDTO> versions = new TreeMap<>(Collections.reverseOrder());

  public String getTitle() {
      return title;
  }

  public void setTitle(String title) {
      this.title = title;
  }

  public boolean isDetailLoaded() {
      return isDetailLoaded;
  }

  public void setDetailLoaded(boolean isDetailLoaded) {
      this.isDetailLoaded = isDetailLoaded;
  }

  public SortedMap<String, VersionDTO> getVersions() {
      return versions;
  }

  public void setVersions(SortedMap<String, VersionDTO> versions) {
      this.versions = versions;
  }

  @Override
  public boolean clefExiste(String clef) {
      return versions.containsKey(clef);
  }

  @Override
  public ChronoArbre getElementByClef(String clef) {
      return versions.get(clef);
  }

  @Override
  public void ajouteElementVide(String clef) {
      versions.put(clef, new VersionDTO());
  }

}
