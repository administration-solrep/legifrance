package fr.gouv.lf.commons.impl.model.article;

import java.util.Date;
import java.util.List;

import fr.gouv.lf.commons.impl.model.chrono.LienModification;

public class DetailLectureChrono {
  private String id;
  private Date dateDebut;
  private Date dateFin;
  private Context context;
  private String num;
  private String cid;
  private String versionPrecedente;
  private List<LienModification> lienModifications;
  private String etatJuridique;
  private long numeroOrdre;
  private boolean premiereVersion=false;

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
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

  public Context getContext() {
      return context;
  }

  public void setContext(Context context) {
      this.context = context;
  }

  public String getNum() {
      return num;
  }

  public void setNum(String num) {
      this.num = num;
  }

  public String getCid() {
      return cid;
  }

  public void setCid(String cid) {
      this.cid = cid;
  }

  public List<LienModification> getLienModifications() {
      return lienModifications;
  }

  public void setLienModifications(List<LienModification> lienModifications) {
      this.lienModifications = lienModifications;
  }

  public String getVersionPrecedente() {
      return versionPrecedente;
  }

  public void setVersionPrecedente(String versionPrecedente) {
      this.versionPrecedente = versionPrecedente;
  }

  public String getEtatJuridique() {
      return etatJuridique;
  }

  public void setEtatJuridique(String etatJuridique) {
      this.etatJuridique = etatJuridique;
  }

  public long getNumeroOrdre() {
      return numeroOrdre;
  }

  public void setNumeroOrdre(long numeroOrdre) {
      this.numeroOrdre = numeroOrdre;
  }

  public boolean isPremiereVersion() {
      return premiereVersion;
  }

  public void setPremiereVersion(boolean premiereVersion) {
      this.premiereVersion = premiereVersion;
  }

}
