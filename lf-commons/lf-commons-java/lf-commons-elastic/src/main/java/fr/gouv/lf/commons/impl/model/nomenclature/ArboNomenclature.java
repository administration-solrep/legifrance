package fr.gouv.lf.commons.impl.model.nomenclature;

import fr.gouv.lf.commons.impl.model.nomenclature.error.NomenclatureErrorXML;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ArboNomenclature {
  private List<Nomenclature> nomenclatures = new ArrayList<>();

  private String cidTexte;
  private String titreTexte;
  private Date dateIndexation;
  private List<String> lstIdNomeSucces = new ArrayList<>();
  private List<NomenclatureErrorXML> lstIdNomeError = new ArrayList<>();

  public List<Nomenclature> getNomenclatures() {
      return nomenclatures;
  }

  public void setNomenclatures(List<Nomenclature> classementJURI) {
      this.nomenclatures = classementJURI;
  }

  public String getCidTexte() {
      return cidTexte;
  }

  public void setCidTexte(String cidTexte) {
      this.cidTexte = cidTexte;
  }

  public Date getDateIndexation() {
      return dateIndexation;
  }

  public void setDateIndexation(Date dateIndexation) {
      this.dateIndexation = dateIndexation;
  }

  public String getTitreTexte() {
      return titreTexte;
  }

  public void setTitreTexte(String titreTexte) {
      this.titreTexte = titreTexte;
  }

  public List<String> getLstIdNomeSucces() {
      return lstIdNomeSucces;
  }

  public void setLstIdNomeSucces(List<String> lstIdNomeSucces) {
      this.lstIdNomeSucces = lstIdNomeSucces;
  }

  public List<NomenclatureErrorXML> getLstIdNomeError() {
      return lstIdNomeError;
  }

  public void setLstIdNomeError(List<NomenclatureErrorXML> lstIdNomeError) {
      this.lstIdNomeError = lstIdNomeError;
  }
}
