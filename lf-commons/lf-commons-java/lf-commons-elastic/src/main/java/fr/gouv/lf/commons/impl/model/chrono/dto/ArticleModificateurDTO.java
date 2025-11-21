package fr.gouv.lf.commons.impl.model.chrono.dto;

import fr.gouv.lf.commons.core.enums.nature.TextNature;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.StringUtils;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.SortedMap;
import java.util.TreeMap;

@Schema(description = "Objet définissant un article ayant modifié un texte")
public class ArticleModificateurDTO implements ChronoArbre {

  @Schema(description="Titre de l'article modificateur (titre du texte + numéro article)", example="LOI n°2018-287 du 20 avril 2018 - art. 6")
  private String title;

  @Schema(description="ID de l'article", example="LEGIARTI000036828112")
  private String id;

  @Schema(description="Nature/type de l'article", example="CODE")
  private TextNature nature;

  @Schema(description="Date de début de l'article", example="1538352000000")
  private Date dateDebutCible;

  @Schema(description="Map listant les actions effectuées par cet article sur le texte."
        + " La clé correspond au type d'action.")
  private SortedMap<String, ActionChronoDTO> actions = new TreeMap<>();

  public String getTitle() {
      return title;
  }

  public void setTitle(String title) {
      this.title = title;
  }

  public String getId() {
      return id;
  }

  public void setId(String id) {
      this.id = id;
  }

  public TextNature getNature() {
      return nature;
  }

  public void setNature(TextNature nature) {
      this.nature = nature;
  }

  public void setNature(String natureTexte) {
      if ("CODE".equalsIgnoreCase(natureTexte)) {
        this.nature = TextNature.CODE;
      } else {
        if (StringUtils.isNotBlank(getId()) && getId().startsWith("KALI")) {
            this.nature = TextNature.KALI;
        } else {
            this.nature = TextNature.LODA;
        }
      }

  }

  public SortedMap<String, ActionChronoDTO> getActions() {
      return actions;
  }

  public void setActions(SortedMap<String, ActionChronoDTO> actions) {
      this.actions = actions;
  }

  @Override
  public boolean clefExiste(String clef) {
      return actions.containsKey(clef);
  }

  @Override
  public ChronoArbre getElementByClef(String clef) {
      return actions.get(clef);
  }

  @Override
  public void ajouteElementVide(String clef) {
      actions.put(clef, new ActionChronoDTO());
  }

  public Date getDateDebutCible() {
      return dateDebutCible;
  }

  public void setDateDebutCible(Date dateDebutCible) {
      this.dateDebutCible = dateDebutCible;
  }

  public String transformeDateDebutCiblePourUR() {
      DateFormat df = new SimpleDateFormat("yyyy-MM-dd");
      if (dateDebutCible == null) {
        return null;
      }
      LocalDateTime localDateTime = dateDebutCible.toInstant().atZone(ZoneId.systemDefault())
            .toLocalDateTime();
      return df.format(Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant()));
  }

  public String calculTitlePourID() {
      return Character.toLowerCase(title.charAt(0)) + title.substring(1);
  }

  public String calculLienPourChrono() {
      if (id == null) {
        return "";
      }

      if (id.startsWith("JORF")) {
        return "/jorf/id/" + id;
      } else if (id.startsWith("KALI")) {
        return "/conv_coll/id/" + id;
      } else {
        return "/loda/id/" + id + "/" + transformeDateDebutCiblePourUR() + "#" + id;
      }
  }

  public boolean determineSiLienDefiniPourURL() {
      if (id == null) {
        return false;
      }
      return id.length() == 20;
  }

}
