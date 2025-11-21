package fr.gouv.lf.commons.impl.model.chrono.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.SortedMap;
import java.util.TreeMap;

@Schema(description = "Objet définissant une version d'un texte")
public class VersionDTO implements ChronoArbre {

  @Schema(description="Date de début de la version", example="1538352000000")
  private Date dateDebut;

  @Schema(description="Détermine s'il s'agit de la dernière version.")
  private Boolean isEndVersion = false;

  @Schema(description="Map listant les articles ayant apportés des modifications pour cette version."
        + " La clé correspond à la date de la version au format AAAA-MM-JJ.")
  private SortedMap<String, ArticleModificateurDTO> articlesModificateurs = new TreeMap<>();

  public Date getDateDebut() {
      return dateDebut;
  }

  public void setDateDebut(Date dateDebut) {
      this.dateDebut = dateDebut;
  }

  public SortedMap<String, ArticleModificateurDTO> getArticlesModificateurs() {
      return articlesModificateurs;
  }

  public void setArticlesModificateurs(
        SortedMap<String, ArticleModificateurDTO> articlesModificateurs) {
      this.articlesModificateurs = articlesModificateurs;
  }

  public Boolean getIsEndVersion() {
      return isEndVersion;
  }

  public void setIsEndVersion(Boolean isEndVersion) {
      this.isEndVersion = isEndVersion;
  }

  @Override
  public boolean clefExiste(String clef) {
      return articlesModificateurs.containsKey(clef);
  }

  @Override
  public ChronoArbre getElementByClef(String clef) {
      return articlesModificateurs.get(clef);
  }

  @Override
  public void ajouteElementVide(String clef) {
      articlesModificateurs.put(clef, new ArticleModificateurDTO());
  }

  public String calculDateDebutPourURL() {
      DateFormat df = new SimpleDateFormat("yyyy-MM-dd");
      LocalDateTime localDateTime = dateDebut.toInstant().atZone(ZoneId.systemDefault())
            .toLocalDateTime();
      localDateTime = localDateTime.plusDays(1);
      return df.format(Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant()));
  }
}
