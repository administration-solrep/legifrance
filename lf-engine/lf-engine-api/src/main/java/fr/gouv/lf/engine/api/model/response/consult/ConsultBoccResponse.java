package fr.gouv.lf.engine.api.model.response.consult;

import com.fasterxml.jackson.annotation.JsonFormat;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.model.bocc.EsParutionBocc;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Date;

public class ConsultBoccResponse {

  private EsParutionBocc bocc;
  private boolean isForGlobalBocc;
  private String displaySize;
  private String pathToFile;
  private String title;
  private String numParution;
  private String fileName;

  @JsonFormat(
      shape = JsonFormat.Shape.STRING,
      pattern = LegifranceDateUtils.DEFAULT_FORMAT,
      timezone = LegifranceDateUtils.DATES_TIMEZONE)
  @Schema(example="2021-04-15",description="Date de parution")
  private Date dateParution;

  public EsParutionBocc getBocc() {
    return bocc;
  }

  public void setBocc(EsParutionBocc bocc) {
    this.bocc = bocc;
  }

  public boolean isForGlobalBocc() {
    return isForGlobalBocc;
  }

  public void setForGlobalBocc(boolean isForGlobalBocc) {
    this.isForGlobalBocc = isForGlobalBocc;
  }

  public String getDisplaySize() {
    return displaySize;
  }

  public void setDisplaySize(String displaySize) {
    this.displaySize = displaySize;
  }

  public String getPathToFile() {
    return pathToFile;
  }

  public void setPathToFile(String pathToFile) {
    this.pathToFile = pathToFile;
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public String getNumParution() {
    return numParution;
  }

  public void setNumParution(String numParution) {
    this.numParution = numParution;
  }

  public Date getDateParution() {
    return dateParution;
  }

  public void setDateParution(Date dateParution) {
    this.dateParution = dateParution;
  }

  public String getFileName() {
    return fileName;
  }

  public void setFileName(String fileName) {
    this.fileName = fileName;
  }

}
