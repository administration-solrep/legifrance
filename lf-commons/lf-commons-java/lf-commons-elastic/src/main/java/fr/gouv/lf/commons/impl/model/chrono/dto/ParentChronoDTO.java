package fr.gouv.lf.commons.impl.model.chrono.dto;

import fr.gouv.lf.commons.core.enums.nature.TextNature;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.StringUtils;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.SortedMap;
import java.util.TreeMap;

@Schema(description = "Objet définissant le nœud parent, dans le chronolegi ou chronokali, sur lequel est appliquée une modification")
public class ParentChronoDTO implements ChronoArbre {

  @Schema(description = "Nom/titre du parent", example = "Paragraphe 1 : La capacité ")
  private String name;

  @Schema(description = "Identifiant unique de l'élément", example = "LEGISCTA000032008380")
  private String id;

  @Schema(description = "Chronical ID de l'élément", example = "LEGISCTA000032008380")
  private String cid;

  @Schema(description = "Chronical ID du texte", example = "LEGITEXT000006070721")
  private String cidText;

  @Schema(description = "Nature/type du texte", example = "CODE")
  private TextNature nature;

  @Schema(description = "Date de début de la version du noeud impactée", example = "1475280000000")
  private Date dateDebut;

  @Schema(description = "Map listant les articles ciblés par les modifications."
    + " La clé correspond à l'ID de l'article cible.")
  private SortedMap<String, CibleChronoDTO> articlesCibles = new TreeMap<>();

  @Schema(description = "Map listant les sections ciblées par les modifications."
    + " La clé correspond à l'ID de la section cible.")
  private SortedMap<String, CibleChronoDTO> sectionsCibles = new TreeMap<>();

  @Schema(description = "Identifiant du texte, si la modification s'applique directement au niveau du texte (modification du titre)")
  private CibleChronoDTO texteCible = null;

  public String getName() {
    return name;
  }

  public void setName(String name) {
    this.name = name;
  }

  public void setNature(TextNature nature) {
    this.nature = nature;
  }

  public String constructLink() {
    SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
    StringBuilder str = new StringBuilder();
    if (TextNature.CODE.equals(this.nature)) {

      if (cid != null) {
        str.append(TextNature.CODE.getUrlSection());
        str.append(cidText).append("/").append(cid);
      } else {
        str.append(TextNature.CODE.getUrl());
        str.append(cidText);
      }
      str.append("/").append(formatter.format(dateDebut));
    } else if (TextNature.LODA.equals(this.nature) || TextNature.JORF.equals(this.nature)) {
      str.append(TextNature.LODA.getUrl());
      str.append(cidText).append("/").append(formatter.format(dateDebut));
    } else if (TextNature.KALI.equals(this.nature) && StringUtils.isNotBlank(id)) {
      str.append(TextNature.KALI.getUrl());
      str.append(id);
    }
    return str.toString();
  }

  public String constructLink2(Date date) {
    SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
    StringBuilder str = new StringBuilder();
    String dateConvert = "";

    try {
      if (date != null) {
        dateConvert = formatter.format(date);
      } else {
        dateConvert = formatter.format(dateDebut);
      }

    } catch (Exception e) {
      dateConvert = formatter.format(dateDebut);
    }

    if (TextNature.CODE.equals(this.nature)) {

      if (cid != null) {
        str.append(TextNature.CODE.getUrlSection());
        str.append(cidText).append("/").append(cid);
      } else {
        str.append(TextNature.CODE.getUrl());
        str.append(cidText);
      }
      str.append("/").append(dateConvert);
    } else if (TextNature.LODA.equals(this.nature) || TextNature.JORF.equals(this.nature)) {
      str.append(TextNature.LODA.getUrl());
      str.append(cidText).append("/").append(dateConvert);
    } else if (TextNature.KALI.equals(this.nature) && StringUtils.isNotBlank(id)) {
      str.append(TextNature.KALI.getUrl());
      str.append(id);

    }
    return str.toString();
  }

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
  }

  public String getCidText() {
    return cidText;
  }

  public void setCidText(String cidText) {
    this.cidText = cidText;
  }

  public TextNature getNature() {
    return nature;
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

  public SortedMap<String, CibleChronoDTO> getArticlesCibles() {
    return articlesCibles;
  }

  public void setArticlesCibles(SortedMap<String, CibleChronoDTO> articlesCibles) {
    this.articlesCibles = articlesCibles;
  }

  public SortedMap<String, CibleChronoDTO> getSectionsCibles() {
    return sectionsCibles;
  }

  public void setSectionsCibles(SortedMap<String, CibleChronoDTO> sectionsCibles) {
    this.sectionsCibles = sectionsCibles;
  }

  @Override
  public boolean clefExiste(String clef) {
    return false;
  }

  @Override
  public ChronoArbre getElementByClef(String clef) {
    return null;
  }

  @Override
  public void ajouteElementVide(String clef) {
    // Pas utilisé
  }

  public Date getDateDebut() {
    return dateDebut;
  }

  public void setDateDebut(Date dateDebut) {
    this.dateDebut = dateDebut;
  }

  public String getCid() {
    return cid;
  }

  public void setCid(String cid) {
    this.cid = cid;
  }

  public CibleChronoDTO getTexteCible() {
    return texteCible;
  }

  public void setTexteCible(CibleChronoDTO texteCible) {
    this.texteCible = texteCible;
  }

}
