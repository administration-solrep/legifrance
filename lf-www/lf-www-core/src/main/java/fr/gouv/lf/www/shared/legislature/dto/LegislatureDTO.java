package fr.gouv.lf.www.shared.legislature.dto;

import java.beans.Transient;
import java.io.Serializable;
import java.util.Date;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.google.common.collect.ComparisonChain;

public class LegislatureDTO implements Comparable<LegislatureDTO>, Serializable {

  private static final long serialVersionUID = 6036300217868956384L;

  private static final Pattern LEGISLATURE_ORDINAL_PATTERN = Pattern.compile("^([MDCLXVI]+)(er|ère|nd|nde|ème)( .*)$");

  private String id;

  private String libelle;

  private Date dateDebut;

  private Date dateFin;

  public LegislatureDTO() {
      // nothing to do
  }

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getLibelle() {
      return libelle;
  }

  public void setLibelle(String libelle) {
      this.libelle = libelle;
  }

  @Transient
  public String getLibelleToDisplay() {
      Matcher matcher = LEGISLATURE_ORDINAL_PATTERN.matcher(getLibelle());
      return matcher.matches() ? matcher.group(1) + "<sup>" + matcher.group(2) + "</sup>" + matcher.group(3) : getLibelle();
  }

  public Date getDateDebut() {
      return dateDebut;
  }

  public void setDateDebut(Date dateDebut) {
      this.dateDebut = dateDebut;
  }

  public Date getDateFin() {
      return dateFin;
  }

  public void setDateFin(Date dateFin) {
      this.dateFin = dateFin;
  }

  @Override
  public int compareTo(LegislatureDTO o) {
      return ComparisonChain.start()
            .compare(id, o.id)
            .result();
  }

  @Override
  public boolean equals(Object obj) {
      return super.equals(obj);
  }

  @Override
  public int hashCode() {
      return super.hashCode();
  }

}
