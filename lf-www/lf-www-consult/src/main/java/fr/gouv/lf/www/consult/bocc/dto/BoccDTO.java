package fr.gouv.lf.www.consult.bocc.dto;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class BoccDTO {
  private String id;
  private String title;
  private String displaySize;
  private String pathToFile;

  private static SimpleDateFormat formater = new SimpleDateFormat("dd/MM/yyyy");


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

  public String getPathToFile() {
    return pathToFile;
  }

  public void setPathToFile(String pathToFile) {
    this.pathToFile = pathToFile;
  }

  @Override
  public String toString() {
    return "BoccDTO [id=" + id + ", title=" + title + ", displaySize=" + displaySize + ", pathToFile=" + pathToFile
        + "]";
  }

}
