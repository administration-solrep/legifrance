package fr.gouv.lf.engine.api.model.response.consult;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.exceptions.BusinessException;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.model.article.FlatArticle;
import fr.gouv.lf.commons.impl.model.dl.DossierLegislatif;
import fr.gouv.lf.commons.impl.model.sommaire.SommaireTexte;
import fr.gouv.lf.commons.impl.model.texte.FlatTexteVersion;
import fr.gouv.lf.commons.impl.model.texte.TexteLien;
import io.swagger.v3.oas.annotations.media.Schema;
import org.apache.commons.lang3.StringUtils;

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Objet de transport pour les textes consultés
 */
@JsonIgnoreProperties(ignoreUnknown = true)
@Schema(description = "Réponse à une requête de consultation d'un texte")
public class ConsultTextResponse extends ConsultResponse  {

  private static final List<EtatJuridique> SHOW_START_DATE_STATES = Arrays.asList(
    EtatJuridique.VIGUEUR_DIFF, EtatJuridique.VIGUEUR, EtatJuridique.ABROGE_DIFF,
    EtatJuridique.MODIFIE);
  private static final List<EtatJuridique> SHOW_END_DATE_STATES = Arrays.asList(
    EtatJuridique.PERIME, EtatJuridique.ANNULE, EtatJuridique.ABROGE,
    EtatJuridique.MODIFIE_MORT_NE);

  private static final String DATES_TIMEZONE = "UTC";
  private static final String DAY_DATE_PATTERN = "yyyy-MM-dd";

  /**
   * Identifiant technique
   */
  @Schema(example="LEGITEXT000006070994_01-08-2016",description="Identifiant du texte")
  private String id;

  @Schema(description="Identifiant du conteneur du texte lorsqu'il en existe un.")
  private String idConteneur;

  @Schema(example="JORFTEXT000000882738",description="Chronical ID du texte")
  private String cid;

  /**
   * Titre du document
   */
  @Schema(example="Loi contenant organisation du notariat (loi 25 ventôse an XI)",description="Titre du texte")
  private String title;

  @Schema(example="NCCX8900064L",description="Numéro NOR")
  private String nor;

  @Schema(example="/eli/arrete/2019/1/18/TREK1901124A/jo/texte",description="identifiant européen de la législation ou European Legislation Identifier")
  private String eli;

  @Schema(description="Alias")
  private String alias;

  @Schema(description="Titre du texte correspondant")
  private String jorfText;

  @Schema(description="Etat juridique du texte")
  protected String jurisState;

  @Schema(description="Visas")
  private String visa;

  @JsonFormat(
    shape = JsonFormat.Shape.STRING,
    pattern = DAY_DATE_PATTERN,
    timezone = DATES_TIMEZONE)
  @Schema(description="Date de modification")
  private Date modifDate;

  @JsonFormat(
    shape = JsonFormat.Shape.STRING,
    pattern = DAY_DATE_PATTERN,
    timezone = DATES_TIMEZONE)
  @Schema(description="Date d'état juridique")
  private Date jurisDate;

  @JsonFormat(
    shape = JsonFormat.Shape.STRING,
    pattern = DAY_DATE_PATTERN,
    timezone = DATES_TIMEZONE)
  @Schema(description="Date de début de la version")
  private Date dateDebutVersion;

  @JsonFormat(
    shape = JsonFormat.Shape.STRING,
    pattern = DAY_DATE_PATTERN,
    timezone = DATES_TIMEZONE)
  @Schema(description="Date de fin de la version")
  private Date dateFinVersion;

  @Schema(description="Signataires")
  private String signers;

  @Schema(description="Travaux préparatoires")
  private String prepWork;

  @Schema(description="Date de parution")
  private Date dateParution;

  @Schema(description = "Date de signature")
  private Date dateTexte;

  @Schema(description="Numéro de parution")
  private String numParution;

  @Schema(description="Notice")
  private String notice;

  @Schema(description="Nota")
  private String nota;

  @Schema(description="INAP")
  private Boolean inap;

  @Schema(description="Numéro de texte")
  private String textNumber;

  @Schema(description="Indique si le texte est abrogé")
  private Boolean textAbroge;

  @Schema(description="Etat du texte")
  private String etat;

  @Schema(description="Liste des dossiers legislatifs")
  private List<DossierLegislatif> dossiersLegislatifs = new ArrayList<>();

  @Schema(description="Nature")
  private String nature;

  @Schema(description="Résumé")
  private String resume;

  @Schema(description="Rectificatif")
  private String rectificatif;

  @Schema(description="Mots-clés")
  private List<String> motsCles = new ArrayList<>();

  @Schema(description="Appellations")
  private List<String> appellations = new ArrayList<>();

  @Schema(description="Liens")
  private List<TexteLien> liens = new ArrayList<>();

  @Schema(description="Observations")
  private String observations;

  /**
   * Sous-élements du texte (articles et sections) triés dans l'ordre.
   */
  @JsonDeserialize(as = LinkedHashSet.class)
  @Schema(description="Liste des sections de premier niveau du texte. La liste est ordonnée")
  private Set<ConsultSection> sections = new LinkedHashSet<>();

  @JsonDeserialize(as = LinkedHashSet.class)
  @Schema(description="Liste des articles racine du texte. La liste est ordonnée")
  private Set<ConsultArticle> articles = new LinkedHashSet<>();

  @Schema(example = "14", description="Le numéro de la page de l'article dans le journal officiel")
  private String pagePdf;

  private String fileName;
  private String fileSize;
  private String filePath;

  /**
   * DO NOT USE ! Serialization purpose only.
   */
  public ConsultTextResponse() {
    // jackson
  }

  public ConsultTextResponse(long responseTime, FlatTexteVersion esText) {
    super();
    this.id = esText.getId();
    this.title = esText.getTitreLong();
    this.cid = esText.getCid();
    this.nor = esText.getNor();
    this.eli = esText.getIdEli();
    this.alias = esText.getIdEliAlias();
    this.jorfText = esText.getOriginePubli();
    EtatJuridique currentEtat = EtatJuridique.getEnumFromString(esText.getEtat());
    this.jurisState = currentEtat.getValue();
    this.textAbroge = EtatJuridique.ABROGE.equals(currentEtat);
    this.visa = esText.getVisasHtml();
    this.nota = esText.getNotaHtml();
    Date esDateDebut = esText.getDateDebut();
    Date esDateFin = esText.getDateFin();
    this.modifDate = esText.getDateDerniereModif();
    this.numParution = esText.getNumParution();
    this.dateParution = esText.getDatePubli();
    this.textNumber = esText.getNumsequence();
    this.idConteneur = esText.getIdConteneur();
    this.nature = esText.getNature();
    this.resume = esText.getResumeHtml();
    this.rectificatif = esText.getRectificatif();
    this.pagePdf = esText.getPagePdf();

    if (esText.getMotsCles() != null)
      this.motsCles = esText.getMotsCles();

    if (esText.getAppellations() != null)
      this.appellations = esText.getAppellations();

    this.observations = esText.getObservations();
    this.dateDebutVersion = esText.getDateDebutVersion();
    this.dateFinVersion = esText.getDateFinVersion();
    this.dateTexte = esText.getDateTexte();

    List<FlatArticle> esArticles = new ArrayList<>();
    esArticles.addAll(esText.getArticles());
    esArticles.addAll(esText.getArticlesConsultation());
    Set<ConsultSubPart> subparts = retrieveSubPartsFrom(esArticles);

    this.setExecutionTime(responseTime);

    this.setJurisDate(esDateDebut, esDateFin);

    this.setSubParts(subparts);
    this.signers = esText.getSignatairesHtml();
    this.prepWork = esText.getTravauxPreparatoiresHtml();
    this.inap = esText.getInap();

    this.notice = esText.getNoticeHtml();

    if (esText.getDossiersLegislatifs() != null)
      this.dossiersLegislatifs = esText.getDossiersLegislatifs();

    if (esText.getLiens() != null)
      this.liens = esText.getLiens();
  }

  public ConsultTextResponse(SommaireTexte esSommaire) {
    super();
    EtatJuridique etatJuridique = EtatJuridique.getEnumFromString(esSommaire.getEtat());
    this.setJurisState(etatJuridique.getValue());
    this.setTextAbroge(EtatJuridique.ABROGE.equals(etatJuridique));
    this.setJurisDate(esSommaire.getDateDebutVersion(), esSommaire.getDateFinVersion());
    this.id = esSommaire.getId();
    this.title = esSommaire.getTitle();
    this.cid = esSommaire.getCid();
    this.jorfText = esSommaire.getJorfText();
    this.numParution = esSommaire.getNumParution();
    this.dateDebutVersion = esSommaire.getDateDebutVersion();
    this.dateFinVersion = esSommaire.getDateFinVersion();
    this.modifDate = esSommaire.getModifDate();
    this.numParution = esSommaire.getNumParution();
    this.dateParution = esSommaire.getDateParution();
  }

  public String getId() {
    return id;
  }

  public String getCid() {
    return cid;
  }

  public void setCid(String cid) {
    this.cid = cid;
  }

  public String getTitle() {
    return title;
  }

  public String getNor() {
    return nor;
  }

  public void setNor(String nor) {
    this.nor = nor;
  }

  public String getEli() {
    return eli;
  }

  public void setEli(String eli) {
    this.eli = eli;
  }

  public String getAlias() {
    return alias;
  }

  public void setAlias(String alias) {
    this.alias = alias;
  }

  public String getJorfText() {
    return jorfText;
  }

  public void setJorfText(String jorfText) {
    this.jorfText = jorfText;
  }

  public String getJurisState() {
    return jurisState;
  }

  public void setJurisState(String jurisState) {
    this.jurisState = jurisState;
  }

  public Date getModifDate() {
    return modifDate;
  }

  public void setModifDate(Date modifDate) {
    this.modifDate = modifDate;
  }

  public Date getJurisDate() {
    return jurisDate;
  }

  @JsonIgnore
  public void setJurisDate(Date dateDebut, Date dateFin) {
    if (containsState(SHOW_START_DATE_STATES, jurisState)) {
      this.jurisDate = dateDebut;
    } else if (containsState(SHOW_END_DATE_STATES, jurisState)) {
      this.jurisDate = dateFin;
    }
  }

  private boolean containsState(List<EtatJuridique> states, String stateName) {
    Stream<String> stateNames = states.stream().map(EtatJuridique::getValue);
    return stateNames.anyMatch(aName -> aName.equals(stateName));
  }

  public Set<ConsultSection> getSections() {
    return sections;
  }

  public Set<ConsultArticle> getArticles() {
    return articles;
  }

  public String getVisa() {
    return visa;
  }

  public void setVisa(String visa) {
    this.visa = visa;
  }


  public String getPagePdf() {
    return pagePdf;
  }

  public void setPagePdf(String pagePdf) {
    this.pagePdf = pagePdf;
  }

  @JsonIgnore
  public SortedSet<ConsultSubPart> getSubParts() {
    SortedSet<ConsultSubPart> orderedSubParts = new TreeSet<>();
    orderedSubParts.addAll(getSections());
    orderedSubParts.addAll(getArticles());
    return orderedSubParts;
  }

  public void setSubParts(Set<ConsultSubPart> subparts) {
    if (subparts != null) {
      Set<ConsultArticle> setArticles = filterArticles(subparts);
      Set<ConsultArticle> orded = sortSectionArticleById(setArticles);
      this.articles.removeAll(this.articles);
      this.articles.addAll(orded);

      Set<ConsultSection> setSections = filterSections(subparts);
      this.sections.removeAll(this.sections);
      this.sections.addAll(setSections);
    }
  }

  private static Set<ConsultArticle> filterArticles(Set<ConsultSubPart> subparts) {
    return subparts.stream().filter(subpart -> subpart instanceof ConsultArticle)
      .map(subpart -> (ConsultArticle) subpart).collect(Collectors.toSet());
  }

  private static Set<ConsultSection> filterSections(Set<ConsultSubPart> subparts) {
    return subparts.stream().filter(subpart -> subpart instanceof ConsultSection)
      .map(subpart -> (ConsultSection) subpart).collect(Collectors.toSet());
  }

  protected Set<ConsultSubPart> retrieveSubPartsFrom(List<FlatArticle> esArticles) {
    Set<ConsultSubPart> subparts = new HashSet<>();
    for (FlatArticle article : esArticles) {
      updateSubPartsWith(subparts, article);
    }
    return subparts;
  }

  /**
   * WARNING : this method modifies <code>subparts</code> parameter
   */
  protected void updateSubPartsWith(Set<ConsultSubPart> subparts, FlatArticle article) {
    EsSections esSections = getEsSectionsFrom(article, false);
    if (esSections.isEmpty()) {
      // On traite un article qui se trouve à la racine du document
      subparts.add(ConsultArticle.fromFlatArticle(article));
    } else {
      // On traite un article qui se trouve dans une arborescence
      Iterator<EsSection> iteratorSections = esSections.iterator();

      final EsSection sectionParent = iteratorSections.next();
      // Si la section est déjà présente on la prend comme référence sinon on l'initialise
      ConsultSection parentSection = findSectionIn(sectionParent.getId(), subparts)
        .orElse(createSection(sectionParent.getId(), sectionParent.getTitle(),
          sectionParent.getOrder(), sectionParent.getCid(), sectionParent.getState(),sectionParent.getCommentaire()));
      subparts.add(parentSection);

      // Pour chaque élément de la liste d'identifiant et de titres de section qu'on a
      EsSection tmpSection;
      ConsultSection childSection;
      while (iteratorSections.hasNext()) {
        tmpSection = iteratorSections.next();
        childSection = findSectionIn(tmpSection.getId(), parentSection.getSections())
          .orElse(createSection(tmpSection.getId(), tmpSection.getTitle(),
            tmpSection.getOrder(), tmpSection.getCid(), tmpSection.getState(),tmpSection.getCommentaire()));
        parentSection.getSections().add(childSection);
        parentSection = childSection;
      }
      // On finit par rajouter l'article à la dernière section trouvée/crée
      parentSection.getArticles().add(ConsultArticle.fromFlatArticle(article));
    }
  }

  /**
   * Retrieve infos on all sections refered by <code>article</code>
   */
  @SuppressWarnings("unchecked")
  protected EsSections getEsSectionsFrom(FlatArticle article, boolean isKali) {
    String path = article.getPath();
    List<String> pathParts = Arrays.asList(StringUtils.split(path, "/"));
    EsSections esSections;
    try {
      if (isKali) {
        esSections = new EsSections(pathParts,
          article.getPathTitle()!= null ? article.getPathTitle() : new ArrayList<>(),
          article.getPathOrder()!= null ? article.getPathOrder() : new ArrayList<>(),
          article.getPathCid()!= null ? article.getPathCid() : new ArrayList<>(),
          article.getPathState() != null ? article.getPathState() : new ArrayList<>(),
          article.getPathRenvoi() != null ? article.getPathRenvoi() : new ArrayList<>(),
          article.getPathRenvoiNum()!= null ? article.getPathRenvoiNum() : new ArrayList<>(),
          article.getSectionsDateDebut()!= null ? article.getSectionsDateDebut() : new ArrayList<>(),
          article.getSectionsDateFin()!= null ? article.getSectionsDateFin() : new ArrayList<>(),
          article.getSectionsNotaHtml()!= null ? article.getSectionsNotaHtml() : new ArrayList<>(),
          article.getNotaSectionsAafficher()!= null ? article.getNotaSectionsAafficher() : new ArrayList<>()
        );
      } else{
        esSections = new EsSections(pathParts,
          article.getPathTitle() != null ? article.getPathTitle() : new ArrayList<>(),
          article.getPathOrder()!= null ? article.getPathOrder() : new ArrayList<>(),
          article.getPathCid()!= null ? article.getPathCid() : new ArrayList<>(),
          article.getPathState()!= null ? article.getPathState() : new ArrayList<>());
      }
    } catch (IllegalArgumentException ex) {
      throw new BusinessException("Impossible de construire les sections depuis l'article ES",
        ex);
    }
    return esSections;
  }

  protected Optional<ConsultSection> findSectionIn(String sectionId,
                                                   Set<? extends ConsultSubPart> subparts) {
    Stream<ConsultSection> filteredSections = subparts.stream()
      .filter(subpart -> subpart instanceof ConsultSection)
      .map(subpart -> (ConsultSection) subpart);
    Predicate<? super ConsultSection> hasSameId = subPart -> sectionId.equals(subPart.getId());
    return filteredSections.filter(hasSameId).findFirst();
  }

  protected ConsultSection createSection(final String id, String title, Integer order, String cid,
                                         String etat,String commentaire) {
    return ConsultSection.fromEs(id, title, order, cid, etat, commentaire);
  }

  protected ConsultSection createSectionKali(final String id, String title, Integer order, String cid,
                                             String etat,String commentaire, String renvoi, String renvoiNum, Date dateDebut, Date dateFin, String notaHtml, List<String> notaSectionsAafficher) {
    return ConsultSection.fromEsKali(id, title, order, cid, etat, commentaire, renvoi, renvoiNum, dateDebut, dateFin, notaHtml, notaSectionsAafficher);
  }

  private void fillDossierLegislatif(List<Object> dlsEs) {
    dlsEs.forEach(dlObj -> {
      DossierLegislatif dl = new DossierLegislatif();
      Map<String, Object> dlMap = (Map<String, Object>) dlObj;
      dl.setId((String) dlMap.get("id"));
      dl.setTitre((String) dlMap.get("titre"));
      dl.setEcheancier((String) dlMap.get("echeancier"));
      String date = (String) dlMap.get("dateDerniereModification");
      if (StringUtils.isNotEmpty(date)) {
        dl.setDateDerniereModification(LegifranceDateUtils.asDate(date));
      }

      dossiersLegislatifs.add(dl);
    });
    //[ALM-631][Mantis-12713] ne plus trier la liste de DL
    //Collections.sort(dossiersLegislatifs);
  }

  private void fillLien(List<Object> liensEs) {
    liensEs.forEach(lienObj -> {
      TexteLien lien = new TexteLien();
      Map<String, Object> lienMap = (Map<String, Object>) lienObj;
      lien.setId((String) lienMap.get("id"));
      lien.setCidTexte((String) lienMap.get("cidTexte"));
      lien.setNatureTexte((String) lienMap.get("natureTexte"));
      lien.setDatePubliTexte((String) lienMap.get("datePubliTexte"));
      lien.setDateSignaTexte((String) lienMap.get("dateSignaTexte"));
      lien.setNorTexte((String) lienMap.get("norTexte"));
      lien.setNum((String) lienMap.get("num"));
      lien.setNumTexte((String) lienMap.get("numTexte"));
      lien.setSens((String) lienMap.get("sens"));
      lien.setTypeLien((String) lienMap.get("typeLien"));
      lien.setTitle((String) lienMap.get("title"));

      liens.add(lien);
    });
  }

  public String getSigners() {
    return signers;
  }

  public String getPrepWork() {
    return prepWork;
  }

  public void setSigners(String signers) {
    this.signers = signers;
  }

  public void setPrepWork(String prepWork) {
    this.prepWork = prepWork;
  }

  public Date getDateParution() {
    return dateParution;
  }

  public String getNumParution() {
    return numParution;
  }

  public void setDateParution(Date dateParution) {
    this.dateParution = dateParution;
  }

  public void setNumParution(String numParution) {
    this.numParution = numParution;
  }

  public String getNotice() {
    return notice;
  }

  public void setNotice(String notice) {
    this.notice = notice;
  }

  public String getTextNumber() {
    return textNumber;
  }

  public void setTextNumber(String textNumber) {
    this.textNumber = textNumber;
  }

  public String getNota() {
    return nota;
  }

  public void setNota(String nota) {
    this.nota = nota;
  }

  public void setTitle(String title) {
    this.title = title;
  }

  public void setId(String id) {
    this.id = id;
  }

  public String getIdConteneur() {
    return idConteneur;
  }

  public void setIdConteneur(String idConteneur) {
    this.idConteneur = idConteneur;
  }

  public Boolean isTextAbroge() {
    return textAbroge;
  }

  public List<DossierLegislatif> getDossiersLegislatifs() {
    return dossiersLegislatifs;
  }

  public Boolean getInap() {
    return inap;
  }

  public void setInap(Boolean inap) {
    this.inap = inap;
  }

  public Date getDateDebutVersion() {
    return dateDebutVersion;
  }

  public void setDateDebutVersion(Date dateDebutVersion) {
    this.dateDebutVersion = dateDebutVersion;
  }

  public Date getDateFinVersion() {
    return dateFinVersion;
  }

  public void setDateFinVersion(Date dateFinVersion) {
    this.dateFinVersion = dateFinVersion;
  }

  public String getEtat() {
    return etat;
  }

  public void setEtat(String etat) {
    this.etat = etat;
  }

  public void setTextAbroge(Boolean textAbroge) {
    this.textAbroge = textAbroge;
  }

  public String getNature() {
    return nature;
  }

  public void setNature(String nature) {
    this.nature = nature;
  }

  public String getResume() {
    return resume;
  }

  public void setResume(String resume) {
    this.resume = resume;
  }

  public String getRectificatif() {
    return rectificatif;
  }

  public void setRectificatif(String rectificatif) {
    this.rectificatif = rectificatif;
  }

  public List<String> getMotsCles() {
    return motsCles;
  }

  public void setMotsCles(List<String> motsCles) {
    this.motsCles = motsCles;
  }

  public List<String> getAppellations() {
    return appellations;
  }

  public void setAppellations(List<String>  appellations) {
    this.appellations = appellations;
  }

  public Date getDateTexte() {
    return dateTexte;
  }

  public void setDateTexte(Date dateTexte) {
    this.dateTexte = dateTexte;
  }


  public List<TexteLien> getLiens() {
    return liens;
  }

  public void setLiens(List<TexteLien> liens) {
    this.liens = liens;
  }

  public String getObservations() {
    return observations;
  }

  public void setObservations(String observations) {
    this.observations = observations;
  }

  @Override
  public String toString() {
    return "ConsultTextResponse [id=" + id + ", idConteneur=" + idConteneur + ", cid=" + cid + ", title=" + title
      + ", nor=" + nor + ", eli=" + eli + ", alias=" + alias + ", jorfText=" + jorfText + ", jurisState="
      + jurisState + ", visa=" + visa + ", modifDate=" + modifDate + ", jurisDate=" + jurisDate
      + ", dateDebutVersion=" + dateDebutVersion + ", dateFinVersion=" + dateFinVersion + ", signers=" + signers
      + ", prepWork=" + prepWork + ", dateParution=" + dateParution + ", numParution=" + numParution + ", notice="
      + notice + ", nota=" + nota + ", inap=" + inap + ", textNumber=" + textNumber + ", textAbroge=" + textAbroge
      + ", etat=" + etat + ", dossiersLegislatifs=" + dossiersLegislatifs + ", nature=" + nature + ", resume="
      + resume + ", rectificatif=" + rectificatif + ", motsCles=" + motsCles + ", appelllations=" + appellations
      + ", liens=" + liens + ", observations=" + observations + ", sections=" + sections + ", articles=" + articles
      + ", dateTexte=" + dateTexte + "]";
  }

  @Override
  public void fieldSetter(String field, String value) {
    switch(field) {
      case "notaHtml":
        this.setNota(value);
        break;
      case "titreLong.searchwithstopwords" :
        this.setTitle(value);
        break;
      case "title.searchwithstopwords" :
        this.setTitle(value);
        break;
      case "visasHtml" :
        this.setVisa(value);
        break;
      case "signatairesHtml" :
        this.setSigners(value);
        break;
      case "nor.search" :
        this.setNor(value);
        break;
      case "appellations.suggest" :
        for(String a:this.getAppellations()){
          if(value.contains(a)){
            this.getAppellations().set(this.getAppellations().indexOf(a), value);
          }
        }
        break;
      default : break;
    }
  }

  public String getFileName() {
    return fileName;
  }

  public void setFileName(String fileName) {
    this.fileName = fileName;
  }

  public String getFileSize() {
    return fileSize;
  }

  public void setFileSize(String fileSize) {
    this.fileSize = fileSize;
  }

  public String getFilePath() {
    return filePath;
  }

  public void setFilePath(String filePath) {
    this.filePath = filePath;
  }
  private Set<ConsultArticle> sortSectionArticleById(Set<ConsultArticle> setArticles){
    try {
      if (setArticles != null) {
        if(!setArticles.isEmpty()){
          return setArticles.stream().sorted(Comparator.comparing(c->c.getId())).collect(Collectors.toCollection(LinkedHashSet::new));
        }
      }
    }catch(Exception ignored){return setArticles;}
    return setArticles;
  }
}
