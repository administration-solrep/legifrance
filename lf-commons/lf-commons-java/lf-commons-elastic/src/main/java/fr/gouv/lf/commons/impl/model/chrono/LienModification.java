package fr.gouv.lf.commons.impl.model.chrono;

import com.fasterxml.jackson.annotation.JsonFormat;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.model.article.Lien;
import io.swagger.v3.oas.annotations.media.Schema;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Map;

@Schema(description = "Objet représentant un lien de modification")
public class LienModification extends Lien {
  private static final String DATES_TIMEZONE = "UTC";
  private static final String DAY_DATE_PATTERN = "yyyy-MM-dd";

  @JsonFormat(
    shape = JsonFormat.Shape.STRING,
    pattern = DAY_DATE_PATTERN,
    timezone = DATES_TIMEZONE)
  @Schema(example="2015-08-07",description="Date de publication du texte lié")
  private Date datePubliTexte;

  @JsonFormat(
    shape = JsonFormat.Shape.STRING,
    pattern = DAY_DATE_PATTERN,
    timezone = DATES_TIMEZONE)
  @Schema(example="2015-08-06",description="Date de signature du texte lié")
  private Date dateSignaTexte;

  @JsonFormat(
    shape = JsonFormat.Shape.STRING,
    pattern = DAY_DATE_PATTERN,
    timezone = DATES_TIMEZONE)
  @Schema(example="2016-07-24",description="Date de début de la cible")
  private Date dateDebutCible;

  public LienModification() {
    super();
  }

  public LienModification(String textCid, String textTitle, String linkType,
                          String linkOrientation, String articleNum, String articleId, String natureText) {
    super(textCid, textTitle, linkType, linkOrientation, articleNum, articleId, natureText);
  }

  public Date getDatePubliTexte() {
    return datePubliTexte;
  }

  public void setDatePubliTexte(Date datePubliTexte) {
    this.datePubliTexte = datePubliTexte;
  }

  public Date getDateSignaTexte() {
    return dateSignaTexte;
  }

  public void setDateSignaTexte(Date dateSignaTexte) {
    this.dateSignaTexte = dateSignaTexte;
  }

  public static LienModification fromLienModification(LienModification lienModification) {
    LienModification lien = new LienModification();
    lien.setDatePubliTexte(lienModification.getDatePubliTexte());
    lien.setDateSignaTexte(lienModification.getDateSignaTexte());
    lien.setDateDebutCible(lienModification.getDateDebutCible());
    lien.setArticleId(lienModification.getArticleId());
    lien.setArticleNum(lienModification.getArticleNum());
    lien.setLinkOrientation(lienModification.getLinkOrientation());
    lien.setLinkType(lienModification.getLinkType());
    lien.setNatureText(lienModification.getNatureText());
    lien.setTextCid(lienModification.getTextCid());
    lien.setTextTitle(lienModification.getTextTitle());

    return lien;
  }

  public static LienModification fromEs(Map<String, Object> esProperties) {
    LienModification lien = new LienModification();
    SimpleDateFormat formatter = new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT);

      Object datePubliTexte = esProperties.get("datePubliTexte");
      Object dateSignaTexte = esProperties.get("dateSignaTexte");
      Object dateDebutCible = esProperties.get("dateDebutCible");

      if (datePubliTexte != null) {
        lien.setDatePubliTexte(LegifranceDateUtils.asDate(formatter,(String) datePubliTexte));
      }
      if (dateSignaTexte != null) {
        lien.setDateSignaTexte(LegifranceDateUtils.asDate(formatter,(String) dateSignaTexte));
      }
      if (dateDebutCible != null) {
        lien.setDateDebutCible(LegifranceDateUtils.asDate(formatter,(String) dateDebutCible));
      }

      lien.setArticleId((String) esProperties.get("articleId"));
      lien.setArticleNum((String) esProperties.get("articleNum"));
      lien.setLinkOrientation((String) esProperties.get("linkOrientation"));
      lien.setLinkType((String) esProperties.get("linkType"));
      lien.setNatureText((String) esProperties.get("natureText"));
      lien.setTextCid((String) esProperties.get("textCid"));
      lien.setTextTitle((String) esProperties.get("textTitle"));

    return lien;
  }

  public Date getDateDebutCible() {
    return dateDebutCible;
  }

  public void setDateDebutCible(Date dateDebutCible) {
    this.dateDebutCible = dateDebutCible;

  }

}
