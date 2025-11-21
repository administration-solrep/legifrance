package fr.gouv.lf.www.list.dto.bocc;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import fr.gouv.lf.www.list.dto.ListResultDTO;

/**
 * DTO utilise pour la restitution des resultats d'une recherche paginee de
 * BOCC (globaux et unitaires).
 *
 * @author Sopra-Steria.
 */
public class BoccDTO extends ListResultDTO {

  private String title;
  private String enteteTitle;
  private String displaySize;
  private String displayTitle;
  private String department;
  private String type;
  private String downloadFileOption;
  private String pdfName;
  private String pdfPath;
  private List<String> idccs;
  private boolean isSearchForGlobalBocc;
  private boolean isSearchForGlobalAndTextsBocc;
  private boolean isAGlobalBocc;

  private static SimpleDateFormat formater = new SimpleDateFormat("dd/MM/yyyy");
  /**
   *
   * @return
   */
  public boolean hasPdf() {
    return StringUtils.isNotEmpty(this.displaySize);
  }

  public String getTitle() {
    return title;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public void setTitle(String numParution, String dateParution, Date dateReformeBocc) {
    Date dateParutionParsed = null;
    try {
      dateParutionParsed = formater.parse(dateParution);
    } catch (ParseException e) {}
    this.title = "Bulletin officiel des conventions collectives n° "+ numParution + (dateReformeBocc != null && dateReformeBocc.before(dateParutionParsed) ? " mis en ligne au " : " du ") + dateParution;
  }

  public String getDisplaySize() {
    return displaySize;
  }

  public void setDisplaySize(String displaySize) {
    this.displaySize = displaySize;
  }

  public String getDisplayTitle() {
    return displayTitle;
  }

  public void setDisplayTitle(String displayTitle) {
    this.displayTitle = displayTitle;
  }

  public void setDisplayTitle(String numParution, String dateParution, Date dateReformeBocc) {
    Date dateParutionParsed = null;
    try {
      dateParutionParsed = formater.parse(dateParution);
    } catch (ParseException e) {}
    this.displayTitle = "BOCC n° " + numParution + (dateReformeBocc != null && dateReformeBocc.before(dateParutionParsed) ? " mis en ligne au " : " du ") + dateParution;
  }

  public String getDepartment() {
    return department;
  }

  public void setDepartment(String department) {
    this.department = department;
  }

  public List<String> getIdccs() {
    return idccs;
  }

  public void setIdccs(List<String> idccs) {
    this.idccs = idccs;
  }

  public String getType() {
    return type;
  }

  public void setType(String type) {
    this.type = type;
  }

  public boolean isSearchForGlobalBocc() {
    return isSearchForGlobalBocc;
  }

  public void setSearchForGlobalBocc(boolean isSearchForGlobalBocc) {
    this.isSearchForGlobalBocc = isSearchForGlobalBocc;
  }

  public boolean isSearchForGlobalAndTextsBocc() {
    return isSearchForGlobalAndTextsBocc;
  }

  public void setSearchForGlobalAndTextsBocc(boolean isSearchForGlobalAndTextsBocc) {
    this.isSearchForGlobalAndTextsBocc = isSearchForGlobalAndTextsBocc;
  }

  public String getDownloadFileOption() {
    return downloadFileOption;
  }

  public void setDownloadFileOption(String downloadFileOption) {
    this.downloadFileOption = downloadFileOption;
  }

  public String getPdfPath() {
    return pdfPath;
  }

  public void setPdfPath(String pdfPath) {
    this.pdfPath = pdfPath;
  }

  public String getPdfName() {
    return pdfName;
  }

  public void setPdfName(String pdfName) {
    this.pdfName = pdfName;
  }

  public boolean isAGlobalBocc() {
    return isAGlobalBocc;
  }

  public void setAGlobalBocc(boolean isAGlobalBocc) {
    this.isAGlobalBocc = isAGlobalBocc;
  }

  public String getEnteteTitle() {
    return enteteTitle;
  }

  public void setEnteteTitle(String enteteTitle) {
    this.enteteTitle = enteteTitle;
  }

}
