package fr.gouv.lf.commons.impl.model.article;

import fr.gouv.lf.commons.es.intf.IIdentifiable;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Date;

@Schema(description = "Objet représentant les métadonnées d'un fichier")
public class FileMetadata implements IIdentifiable {

  @Schema(description="Identifiant du fichier dans la base de données", example="joe_20161230_0303_c000.pdf.sig")
  private String id;

  @Schema(description="Nom du fichier", example="joe_20161230_0303_c000.pdf.sig")
  private String fileName;

  @Schema(description="Chemin relatif vers le fichier", example="/JOEA/2016/1230/joe_20161230_0303_c000.pdf.sig")
  private String pathToFile;

  @Schema(description="Date de publication", example="1483056000000")
  private Date datePubli;

  @Schema(description="Numéro du JO pour le fonds JORF", example="0303")
  private String num;

  @Schema(description="Numéro complémentaire pour le fonds JORF", example="")
  private String complementNumber;

  @Schema(description="Type de fichier", example="joe")
  private String type;

  @Schema(description="Taille du fichier en octets", example="600055")
  private long size;

  @Schema(description="Taille du fichier avec son unité", example="586 Ko")
  private String displaySize;

  @Schema(description="Origine du fichier", example="JOE_INAP")
  private String origine;

  public String getFileName() {
      return fileName;
  }

  public void setFileName(String fileName) {
      this.fileName = fileName;
  }

  public String getPathToFile() {
      return pathToFile;
  }

  public void setPathToFile(String pathToFile) {
      this.pathToFile = pathToFile;
  }

  public Date getDatePubli() {
      return datePubli;
  }

  public void setDatePubli(Date datePubli) {
      this.datePubli = datePubli;
  }

  public String getNum() {
      return num;
  }

  public void setNum(String num) {
      this.num = num;
  }

  public String getComplementNumber() {
      return complementNumber;
  }

  public void setComplementNumber(String complementNumber) {
      this.complementNumber = complementNumber;
  }

  public String getType() {
      return type;
  }

  public void setType(String type) {
      this.type = type;
  }

  public long getSize() {
      return size;
  }

  public void setSize(long size) {
      this.size = size;
  }

  public String getDisplaySize() {
      return displaySize;
  }

  public void setDisplaySize(String displaySize) {
      this.displaySize = displaySize;
  }

  public String getOrigine() {
      return origine;
  }

  public void setOrigine(String origine) {
      this.origine = origine;
  }

  @Override
  public String getId() {
      return this.id;
  }

  @Override
  public void setId(String id) {
      this.id = id;
  }

}
