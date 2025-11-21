package fr.gouv.lf.engine.api.model.response.consult;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.engine.api.util.TransformUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.apache.commons.lang3.tuple.Pair;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Schema(description = "Objet représentant une section lors d'une consultation")
public class ConsultSection extends ConsultSubPart {
  /**
   * Titre de la section
   */
  @Schema(example="Titre II : Régime du notariat",description="Titre de la section")
  private String title = "[Section sans titre]";

  @JsonFormat(
        shape = JsonFormat.Shape.STRING,
        pattern = DAY_DATE_PATTERN,
        timezone = DATES_TIMEZONE)
  @Schema(description="Date de dernière modification")
  private Date dateModif = null;

  @JsonFormat(
        shape = JsonFormat.Shape.STRING,
        pattern = DAY_DATE_PATTERN,
        timezone = DATES_TIMEZONE)
  @Schema(description="Date de début de la version de la section")
  private Date dateDebut = null;

  @JsonFormat(
        shape = JsonFormat.Shape.STRING,
        pattern = DAY_DATE_PATTERN,
        timezone = DATES_TIMEZONE)
  @Schema(description="Date de fin de la version de la section")
  private Date dateFin = null;

  @Schema(example = "true", description = "Indique si la section est celle demandée en consultation")
  private boolean sectionConsultee = false;

  @JsonDeserialize(as = LinkedHashSet.class)
  @Schema(description="Liste des sections enfants de la section (peut être un texte dans le cas des conventions collectives). "
        + "La liste est ordonnée")
  private Set<ConsultSection> sections = new LinkedHashSet<>();

  @JsonDeserialize(as = LinkedHashSet.class)
  @Schema(description="Liste des articles enfants de la section. La liste est ordonnée")
  private Set<ConsultArticle> articles = new LinkedHashSet<>();

  @Schema(example="Le présent chapitre ne comporte pas de dispositions réglementaires")
  private String commentaire = null;

  @Schema(example="Le présent chapitre contient un renvoi")
  private String renvoi = null;

  @Schema(example="Le présent chapitre contient un renvoi numerote")
  private String renvoiNum = null;

  @Schema(example="Nota html de la section")
  private String notaHtml = null;

  @Schema(example="Nota html de section pouvant être affichés")
  private List<String> notaSectionsAafficher = null;

  /**
   * Résultat du parcours de la section pour récupérer les numéros d'articles sous cette section. Retenir le
   * résultat dans cette variable permet d'éviter de parcourir plusieurs fois.
   * La liste contient les numéros d'articles, dans la liste de Pair, la gauche contient tous les articles,
   * la droite contient seulement les articles en vigueur (Optional vide quand l'article n'est pas en vigueur)
   */
  private List<Pair<Optional<String>, Optional<String>>> articlesNumsAllAndVigueurOnlyComputed;

  private TreeSet<ConsultSubPart> orderedSubParts = new TreeSet<>();

  public String getTitle() {
      return title;
  }

  public void setTitle(String title) {
      this.title = title;
  }

  public Date getDateDebut() {
      return dateDebut;
  }

  public void setDateDebut(Date dateDebut) {
      this.dateDebut = dateDebut;
  }

  public Date getDateFin() {
      return dateFin;
  }

  public void setDateFin(Date dateFin) {
      this.dateFin = dateFin;
  }

  public boolean isSectionConsultee() {
      return sectionConsultee;
  }

  public void setSectionConsultee(boolean sectionConsultee) {
      this.sectionConsultee = sectionConsultee;
  }

  public Set<ConsultSection> getSections() {
      return sections;
  }

  public Set<ConsultArticle> getArticles() {
      return articles;
  }

  /**
   * Méthode centrale de calcul récursif des numéros des articles d'une section. On retient le résultat pour éviter de refaire
   * l'algorithme quand on veut récupérer les numéros d'articles des sous-sections. On fait un seul parcours pour les articles en vigueur seulement*
   * et les articles en totalité.
   * @return
   */
  private List<Pair<Optional<String>, Optional<String>>> computeArticlesNumOnEverySubPart() {
      if(this.articlesNumsAllAndVigueurOnlyComputed!=null){
        // si l'algorithme a déjà été effectué, on renvoit le résultat calculé précédemment
        return this.articlesNumsAllAndVigueurOnlyComputed;
      }
      this.articlesNumsAllAndVigueurOnlyComputed = getSubParts().stream().flatMap(sp -> {
        if (sp instanceof ConsultSection) {
            // si la partie est une section, on appel récursivement le calcul sur cette section.
            // Lors de cet appel le résultat sera aussi retenu pour la sous section.
            return ((ConsultSection) sp).computeArticlesNumOnEverySubPart().stream();
        } else if (sp instanceof ConsultArticle && StringUtils.isNotBlank(((ConsultArticle) sp).getNum())) {
            // Si on est en bas de l'arbre => article. On ajoute à gauche l'article et à droite s'il est en vigueur seulement
          Optional<String> leftAnyArticle = Optional.of(((ConsultArticle) sp).getNum());
          Optional<String> rightOnlyVigueur = EtatJuridique.isEtatFin(sp.getEtat()) ? Optional.empty() : leftAnyArticle;
          return Stream.of(new ImmutablePair<>(leftAnyArticle, rightOnlyVigueur));
        }
        return Stream.empty();
      }).collect(Collectors.toList());
      return this.articlesNumsAllAndVigueurOnlyComputed;
  }

  @JsonIgnore
  public Set<String> getArticlesNums() {
      if(this.articlesNumsAllAndVigueurOnlyComputed==null){
        // si le parcours de l'arbre des sections n'a pas encore été effectué, on le fait ici
        computeArticlesNumOnEverySubPart();
      }
      return this.articlesNumsAllAndVigueurOnlyComputed.stream()
              .map(Pair::getLeft) // à gauche -> tous les articles
              .flatMap(Optional::stream)
              .collect(Collectors.toCollection(TreeSet::new));
  }

  @JsonIgnore
  public List<String> getArticlesEnVigueurNums() {
      if(this.articlesNumsAllAndVigueurOnlyComputed==null){
        computeArticlesNumOnEverySubPart();
      }
      return this.articlesNumsAllAndVigueurOnlyComputed.stream()
              .map(Pair::getRight) // à droite -> seulement les articles en vigueur sont des optionals non vides
              .flatMap(Optional::stream)
              .distinct()
              .collect(Collectors.toList());
  }

  @JsonIgnore
  public SortedSet<ConsultSubPart> getSubParts() {
      return this.orderedSubParts;
  }

  /**
   * Jackson purpose only
   */
  public void setSubParts(Set<ConsultSubPart> subparts) {
      Set<ConsultArticle> setArticles = subparts.stream()
            .filter(subpart -> subpart instanceof ConsultArticle)
            .map(subPartArticle -> (ConsultArticle) subPartArticle).collect(Collectors.toSet());
      this.articles.removeAll(this.articles);
      this.articles.addAll(setArticles);

      Set<ConsultSection> setSections = subparts.stream()
            .filter(subpart -> subpart instanceof ConsultSection)
            .map(subPartSection -> (ConsultSection) subPartSection).collect(Collectors.toSet());
      this.sections.removeAll(this.sections);
      this.sections.addAll(setSections);
      this.orderedSubParts = new TreeSet<>(subparts);
      this.articlesNumsAllAndVigueurOnlyComputed = null; // il faut recalculer les numéros d'articles car ils ont été MAJ
  }

  public static ConsultSection fromEs(String id, String title, Integer order, String cid,
        String etat,String commentaire) {
      ConsultSection res = new ConsultSection();
      res.setId(id);
      res.setTitle(title);
      res.setIntOrdre(order);
      res.setCid(cid);
      res.setEtat(etat);
      res.setCommentaire(commentaire);
      return res;
  }

  public static ConsultSection fromEsKali(String id, String title, Integer order, String cid,
        String etat,String commentaire, String renvoi, String renvoiNum, Date dateDebut, Date dateFin, String notaHtml, List<String> notaSectionsAafficher) {
      ConsultSection res = new ConsultSection();
      res.setId(id);
      res.setTitle(title);
      res.setIntOrdre(order);
      res.setCid(cid);
      res.setEtat(etat);
      res.setCommentaire(commentaire);
      res.setRenvoi(renvoi);
      res.setRenvoiNum(renvoiNum);
      res.setDateDebut(dateDebut);
      res.setDateFin(dateFin);
      res.setNotaHtml(notaHtml);
      res.setNotaSectionsAafficher(notaSectionsAafficher);

      return res;
  }

  public Date getDateModif() {
      return dateModif;
  }

  public void setDateModif(Date dateModif) {
      this.dateModif = dateModif;
  }



  public String getCommentaire() {
    return commentaire;
  }

  public void setCommentaire(String commentaire) {
    this.commentaire = commentaire;
  }

  public String getRenvoi() {
      return renvoi;
  }

  public void setRenvoi(String renvoi) {
      this.renvoi = renvoi;
  }

  public String getRenvoiNum() { return renvoiNum; }

  public void setRenvoiNum(String renvoiNum) { this.renvoiNum = renvoiNum; }

  public String getNotaHtml() {
      return notaHtml;
  }

  public void setNotaHtml(String notaHtml) {
      this.notaHtml = notaHtml;
  }

  public List<String> getNotaSectionsAafficher() {
      return notaSectionsAafficher;
  }

  public void setNotaSectionsAafficher(List<String> notaSectionsAafficher) {
      this.notaSectionsAafficher = notaSectionsAafficher;
  }

  public void setSections(Set<ConsultSection> sections) {
      this.sections = sections;
      this.articlesNumsAllAndVigueurOnlyComputed = null; // il faut recalculer les numéros d'articles car ils ont été MAJ
      this.orderedSubParts = new TreeSet<>(sections);
      if(this.articles!=null){
        this.orderedSubParts.addAll(this.articles);
      }
  }

  public void setArticles(Set<ConsultArticle> articles) {
      this.articles = articles;
      this.articlesNumsAllAndVigueurOnlyComputed = null; // il faut recalculer les numéros d'articles car ils ont été MAJ
      this.orderedSubParts = new TreeSet<>(articles);
      if(this.sections!=null){
        this.orderedSubParts.addAll(this.sections);
      }
  }

  @Override
  public void fieldSetter(String field, String value) {
      switch (field) {
        case "articles.pathTitle.searchwithstopwords":
            this.setTitle(TransformUtil.oneFieldTreatment(this.getTitle(), value));
            break;
        case "articles.sectionsNotaHtml":
            this.notaHtml = TransformUtil.oneFieldTreatment(this.getNotaHtml(), value);
            break;
        case "articles.notaSectionsAafficher":
            this.notaSectionsAafficher = TransformUtil.arrayFieldTreatment(this.getNotaSectionsAafficher(), value);
            break;
        default:
            break;
      }
  }
}
