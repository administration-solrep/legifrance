package fr.gouv.lf.commons.impl.model.chrono.dto;

import java.util.Collections;
import java.util.Date;
import java.util.SortedMap;
import java.util.TreeMap;

public class ChronoDTO implements ChronoArbre {
  private SortedMap<String, RegroupementDTO> chronoLEGI = new TreeMap<>(
        Collections.reverseOrder());

  private String cidTexte;
  private Date datePublication;
  private Date dateIndexation;

  @Override
  public boolean clefExiste(String clef) {
      return chronoLEGI.containsKey(clef);
  }

  @Override
  public ChronoArbre getElementByClef(String clef) {
      return chronoLEGI.get(clef);
  }

  @Override
  public void ajouteElementVide(String clef) {
      chronoLEGI.put(clef, new RegroupementDTO());
  }

  public SortedMap<String, RegroupementDTO> getChronoLEGI() {
      return chronoLEGI;
  }

  public void setChronoLEGI(SortedMap<String, RegroupementDTO> chronoLEGI) {
      this.chronoLEGI = chronoLEGI;
  }

  public String getCidTexte() {
      return cidTexte;
  }

  public void setCidTexte(String cidTexte) {
      this.cidTexte = cidTexte;
  }

  public Date getDatePublication() {
      return datePublication;
  }

  public void setDatePublication(Date datePublication) {
      this.datePublication = datePublication;
  }

  public Date getDateIndexation() {
      return dateIndexation;
  }

  public void setDateIndexation(Date dateIndexation) {
      this.dateIndexation = dateIndexation;
  }

}
