package fr.gouv.lf.www.consult.jorf.dto;

import java.beans.Transient;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import fr.gouv.lf.commons.core.enums.PdfOrigin;
import fr.gouv.lf.commons.impl.model.texte.TexteLien;
import fr.gouv.lf.commons.core.search.dto.FileDTO;
import fr.gouv.lf.www.consult.legi.dto.TextDTO;

public class JorfTextDTO extends TextDTO {

  private List<FileDTO> jorfFile = new ArrayList<>();

  private String resume;
  private String rectificatif;
  private String observations;
  private List<String> motsClefs = new ArrayList<>();
  private List<String> appellations = new ArrayList<>();
  private List<TexteLien> textesTransposition = new ArrayList<>();
  private List<TexteLien> appliques = new ArrayList<>();
  private List<TexteLien> liensPosterieurs = new ArrayList<>();
  private List<TexteLien> liensAnterieurs = new ArrayList<>();
  private Date dateTexte;
  private Boolean hasLoda;
  private Boolean hasSinglePdf;

  public JorfTextDTO(TextDTO text) {
      setDereferenced(text.getDereferenced());
      setAlias(text.getAlias());
      setCid(text.getCid());
      setEli(text.getEli());
      setId(text.getId());
      setJorfText(text.getJorfText());
      setJorfUrl(text.getJorfUrl());
      setJurisDate(text.getJurisDate());
      setJurisState(text.getJurisState());
      setModifDate(text.getModifDate());
      setNor(text.getNor());
      setNota(text.getNota());
      setNotice(text.getNotice());
      setPrepWork(text.getPrepWork());
      setPubDate(text.getPubDate());
      setSigners(text.getSigners());
      setTextNumber(text.getTextNumber());
      setTitle(text.getTitle());
      setVisa(text.getVisa());
      setInap(text.getInap());
      getLstSubParts().addAll(text.getLstSubParts());
      getDossiersLegislatifs().addAll(text.getDossiersLegislatifs());
      setNature(text.getNature());
      setPagePdf(text.getPagePdf());
  }

  public List<FileDTO> getJorfFile() {
      return jorfFile;
  }

  @Transient
  public boolean isJorfFileJoPat() {
      boolean isJoPat = false;

      if (jorfFile != null) {
        for (FileDTO file : jorfFile) {
            if (file != null && PdfOrigin.JO_PAT.name().equals(file.getOrigine())) {
              isJoPat = true;
            }
        }
      }

      return isJoPat;
  }

  @Transient
  public boolean isJorfFileJoPatAndTB() {
      boolean isJoPat = false;
      boolean isTb = false;

      if (jorfFile != null) {
        for (FileDTO file : jorfFile) {
            if (file != null && PdfOrigin.JO_PAT.name().equals(file.getOrigine())) {
              isJoPat = true;
            }else if (file != null && PdfOrigin.TB.name().equals(file.getOrigine())) {
              isTb = true;
            }
        }
      }

      return isJoPat && isTb;
  }

  public String getResume() {
      return resume;
  }

  public void setResume(String resume) {
      this.resume = resume;
  }

  public String getRectificatif() {
      return rectificatif;
  }

  public void setRectificatif(String rectificatif) {
      this.rectificatif = rectificatif;
  }

  public List<String> getMotsClefs() {
      return motsClefs;
  }

  public void setMotsClefs(List<String> motsClefs) {
      this.motsClefs = motsClefs;
  }

  public List<String> getAppellations() {
      return appellations;
  }

  public void setAppellations(List<String> appellations) {
      this.appellations = appellations;
  }

  public List<TexteLien> getTextesTransposition() {
      return textesTransposition;
  }

  public void setTextesTransposition(List<TexteLien> textesTransposition) {
      this.textesTransposition = textesTransposition;
  }

  public List<TexteLien> getAppliques() {
      return appliques;
  }

  public void setAppliques(List<TexteLien> appliques) {
      this.appliques = appliques;
  }

  public List<TexteLien> getLiensPosterieurs() {
      return liensPosterieurs;
  }

  public void setLiensPosterieurs(List<TexteLien> liensPosterieurs) {
      this.liensPosterieurs = liensPosterieurs;
  }

  public List<TexteLien> getLiensAnterieurs() {
      return liensAnterieurs;
  }

  public void setLiensAnterieurs(List<TexteLien> liensAnterieurs) {
      this.liensAnterieurs = liensAnterieurs;
  }

  public String getObservations() {
      return observations;
  }

  public void setObservations(String observations) {
      this.observations = observations;
  }

  public Date getDateTexte() {
      return dateTexte;
  }

  public void setDateTexte(Date dateTexte) {
      this.dateTexte = dateTexte;
  }

  public Boolean getHasLoda() {
      return hasLoda;
  }

  public void setHasLoda(Boolean hasLoda) {
      this.hasLoda = hasLoda;
  }

  public Boolean getHasSinglePdf() { return hasSinglePdf; }

  public void setHasSinglePdf(Boolean hasSinglePdf) { this.hasSinglePdf = hasSinglePdf; }

  @Override
public String toString() {
  return "JorfTextDTO [jorfFile=" + jorfFile + ", resume=" + resume + ", rectificatif=" + rectificatif
      + ", observations=" + observations + ", motsClefs=" + motsClefs + ", appellations=" + appellations
            + ", textesTransposition=" + textesTransposition + ", appliques=" + appliques + ", liensPosterieurs="
            + liensPosterieurs + ", liensAnterieurs=" + liensAnterieurs + ", dateTexte=" + dateTexte + super.toString()+"]";
}



}
