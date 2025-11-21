package fr.gouv.lf.www.consult.jorf.dto;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.core.search.dto.FileDTO;
import fr.gouv.lf.www.consult.jorf.utils.DisplayOrderedJoTypeEnum;

public class ContainerDTO {
  private String id;
  private String title;
  private Date publicationDate;
  private String num;
  private String eli;
  private FileDTO authentPDFFile;
  private FileDTO inapPDFFile;
  private List<FileDTO> josPatPDFFile = new ArrayList<>();
  private FileDTO joAnnexPDFFile;
  private List<SummaryTitleDTO> summary = new ArrayList<>();
  private Map<DisplayOrderedJoTypeEnum, List<FileDTO>> josPatPDFFileSummaryRepresentation;

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public String getTitle() {
      return title;
  }

  public void setTitle(String title) {
      this.title = title;
  }

  public Date getPublicationDate() {
      return publicationDate;
  }

  public String formattedPublicationDate() {
      SimpleDateFormat sdf = new SimpleDateFormat("d MMMM yyyy", Locale.FRENCH);
      if (publicationDate != null) {
        return sdf.format(publicationDate);
      }
      return "";
  }

  public void setPublicationDate(Date publicationDate) {
      this.publicationDate = publicationDate;
  }

  public String getNum() {
      return num;
  }

  public void setNum(String num) {
      this.num = num;
  }

  public String getEli() {
      return eli;
  }

  public void setEli(String eli) {
      this.eli = eli;
  }

  public String formattedPublicationYear() {
      return LegifranceDateUtils.getDate(publicationDate, "yyyy");
  }

  public String formattedPublicationMonth() {
      return LegifranceDateUtils.getDate(publicationDate, "MM");
  }

  public String formattedPublicationDay() {
      return LegifranceDateUtils.getDate(publicationDate, "dd");

  }

  public List<SummaryTitleDTO> getSummary() {
      return summary;
  }

  public FileDTO getAuthentPDFFile() {
      return authentPDFFile;
  }

  public void setAuthentPDFFile(FileDTO authentPDFFile) {
      this.authentPDFFile = authentPDFFile;
  }

  public FileDTO getInapPDFFile() {
      return inapPDFFile;
  }

  public void setInapPDFFile(FileDTO inapPDFFile) {
      this.inapPDFFile = inapPDFFile;
  }

  public List<FileDTO> getJosPatPDFFile() {
      return josPatPDFFile;
  }

  public FileDTO getJoAnnexPDFFile() {
      return joAnnexPDFFile;
  }

  public void setJoAnnexPDFFile(FileDTO joAnnexPDFFile) {
      this.joAnnexPDFFile = joAnnexPDFFile;
  }

  public Map<DisplayOrderedJoTypeEnum, List<FileDTO>> getJosPatPDFFileSummaryRepresentation() {
      return josPatPDFFileSummaryRepresentation;
  }

  public void setJosPatPDFFileSummaryRepresentation(
        Map<DisplayOrderedJoTypeEnum, List<FileDTO>> josPatPDFFileSummaryRepresentation) {
      this.josPatPDFFileSummaryRepresentation = josPatPDFFileSummaryRepresentation;
  }

}
