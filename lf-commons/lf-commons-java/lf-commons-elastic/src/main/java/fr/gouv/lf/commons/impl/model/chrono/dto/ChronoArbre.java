package fr.gouv.lf.commons.impl.model.chrono.dto;

public interface ChronoArbre {
  public boolean clefExiste(String clef);

  public ChronoArbre getElementByClef(String clef);

  public void ajouteElementVide(String clef);
}
