package fr.gouv.lf.commons.impl.model.attachment;

import io.swagger.v3.oas.annotations.media.Schema;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/**
 *
 * @author user
 *
 *         IMPORTANT : les noms des champs sont dictés par le plugin attachment. Ils ne doivent pas
 *         être modifiés
 */
@Schema(description = "Objet représentant un fichier joint à un texte")
@JsonIgnoreProperties(ignoreUnknown = true)
public class Attachment {

  @Schema(description="Contenu du fichier textuel")
  private String content;

  @Schema(description="Titre")
  private String title;

  @Schema(description="Nom")
  private String name;

  @Schema(description="Auteur")
  private String author;

  @Schema(description="Modificateur")
  private String modifier;

  @Schema(description="Date de modification")
  private Date modified;

  @Schema(description="Mots clés")
  private String keywords;

  @Schema(description="Date", example="1540986060000")
  private Date date;

  @Schema(description="Type de fichier", example="application/vnd.openxmlformats-officedocument.wordprocessingml.document")
  private String content_type; // NOSONAR

  @Schema(description="Taille du contenu", example="5503")
  private long content_length; // NOSONAR

  @Schema(description="Langue", example="fr")
  private String language;

  public String getContent() {
      return content;
  }

  public void setContent(String content) {
      this.content = content;
  }

  public String getTitle() {
      return title;
  }

  public void setTitle(String title) {
      this.title = title;
  }

  public String getName() {
      return name;
  }

  public void setName(String name) {
      this.name = name;
  }

  public String getAuthor() {
      return author;
  }

  public void setAuthor(String author) {
      this.author = author;
  }

  public String getModifier() {
    return modifier;
  }

  public void setModifier(String modifier) {
    this.modifier = modifier;
  }

  public Date getModified() {
    return modified;
  }

  public void setModified(Date modified) {
    this.modified = modified;
  }

  public String getKeywords() {
      return keywords;
  }

  public void setKeywords(String keywords) {
      this.keywords = keywords;
  }

  public Date getDate() {
      return date;
  }

  public void setDate(Date date) {
      this.date = date;
  }

  public String getContent_type() { // NOSONAR
      return content_type;
  }

  public void setContent_type(String content_type) { // NOSONAR
      this.content_type = content_type;
  }

  public long getContent_length() { // NOSONAR
      return content_length;
  }

  public void setContent_length(long content_length) { // NOSONAR
      this.content_length = content_length;
  }

  public String getLanguage() {
      return language;
  }

  public void setLanguage(String language) {
      this.language = language;
  }

}
