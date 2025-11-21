package fr.gouv.lf.www.consult.legi.dto;

import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.exceptions.TechnicalException;
import fr.gouv.lf.commons.impl.model.dl.DossierLegislatif;
import jakarta.validation.constraints.NotNull;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.springframework.beans.BeanUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class TextDTO  {

  private String id;
  private String cid;
  private String nor;
  private String eli;
  private String alias;
  private String jorfText;
  private String jorfUrl;
  private String urlInitVersion;
  private String title;
  private String titleHash;
  private String jurisState;
  private String modifDate;
  private String jurisDate;
  private String visa;
  private List<String> appellations = new ArrayList<>();
  private List<SubPartDTO> lstSubParts = new ArrayList<>();
  private String signers;
  private String prepWork;
  private String notice;
  private String textNumber;
  private Date pubDate;
  private String nota;
  private Boolean textAbroge;
  private Boolean dereferenced;
  private Boolean inap;
  private List<DossierLegislatif> dossiersLegislatifs = new ArrayList<>();
  private String nature;
  private Date dateDebutVersion;
  private Date dateFinVersion;
  private String attachmentName;
  private String attachmentPath;
  private String attachmentSize;
  private String pagePdf;
  private String infosComplementairesHtml;
  private String infosRestructurationBrancheHtml;
  private boolean comporteLiensSP = false;

  public String getId() {
    return id;
  }

  public void setId(String id) {
    this.id = id;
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

  public void setTitle(String title) {
    this.title = title;
  }

  public String getJurisState() {
    return jurisState;
  }

  public void setJurisState(String jurisState) {
    this.jurisState = jurisState;
  }

  public String getModifDate() {
    return modifDate;
  }

  public void setModifDate(String modifDate) {
    this.modifDate = modifDate;
  }

  public String getJurisDate() {
    return jurisDate;
  }

  public void setJurisDate(String jurisDate) {
    this.jurisDate = jurisDate;
  }

  public List<SubPartDTO> getLstSubParts() {
    return lstSubParts;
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

  public String getJorfText() {
    return jorfText;
  }

  public void setJorfText(String jorfText) {
    this.jorfText = jorfText;
  }

  public String getJorfUrl() {
    return jorfUrl;
  }

  public void setJorfUrl(String jorfUrl) {
    this.jorfUrl = jorfUrl;
  }

  public String getAlias() {
    return alias;
  }

  public void setAlias(String alias) {
    this.alias = alias;
  }

  public String getVisa() {
    return visa;
  }

  public void setVisa(String visa) {
    this.visa = visa;
  }

  public List<String> getAppellations() {
    return appellations;
  }

  public void setAppellations(List<String> appellations) {
    this.appellations = appellations;
  }

  public String getIdDonnees() {
    if ((id != null) && (id.length() >= 20)) {
      return id.substring(0, 20);
    }
    return id;
  }

  public String getSigners() {
    return signers;
  }

  public void setSigners(String signers) {
    this.signers = signers;
  }

  public String getPrepWork() {
    return prepWork;
  }

  public void setPrepWork(String prepWork) {
    this.prepWork = prepWork;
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

  public Date getPubDate() {
    return pubDate;
  }

  public void setPubDate(Date pubDate) {
    this.pubDate = pubDate;
  }

  public String getNota() {
    return nota;
  }

  public void setNota(String nota) {
    this.nota = nota;
  }

  public Boolean isTextAbroge() {
    return textAbroge;
  }

  public void setTextAbroge(Boolean textAbroge) {
    this.textAbroge = textAbroge;
  }

  public List<DossierLegislatif> getDossiersLegislatifs() {
    return dossiersLegislatifs;
  }

  public void setDossiersLegislatifs(List<DossierLegislatif> dossiersLegislatifs) {
    this.dossiersLegislatifs = dossiersLegislatifs;
  }

  public Boolean getInap() {
    return inap;
  }

  public void setInap(Boolean inap) {
    this.inap = inap;
  }

  public Boolean getDereferenced() {
    return dereferenced;
  }

  public void setDereferenced(Boolean dereferenced) {
    this.dereferenced = dereferenced;
  }

  public String getTitleHash() {
    return titleHash;
  }

  public void setTitleHash(String titleHash) {
    this.titleHash = titleHash;
  }

  public String getNature() {
    return nature;
  }

  public void setNature(String nature) {
    this.nature = nature;
  }

  public String getUrlInitVersion() {
    return urlInitVersion;
  }

  public void setUrlInitVersion(String urlInitVersion) {
    this.urlInitVersion = urlInitVersion;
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

  public String getPagePdf() {
    return pagePdf;
  }

  public void setPagePdf(String pagePdf) {
    this.pagePdf = pagePdf;
  }

  /**
   * Recherche récursive d'un article dans toutes les sections du texte
   *
   * @param idArticle l'id de l'article à rechercher
   * @return l'objet Article contenant quelque part dans le texte et dont l'ID (et
   *         non le cid) correspond à l'argument
   * @throws TechnicalException si l'article n'est pas trouvé
   */
  @NotNull
  public ArticleDTO getArticleById(String idArticle) {
    // recherche d'un subPartDTO dont l'id correspond
    SubPartDTO subPart = lstSubParts.stream().flatMap(this::getArticleStream)
        .filter(a -> idArticle.equals(a.getId())).findAny()
        .orElseThrow(() -> new TechnicalException(
            "Erreur de traitement lors de la tentative de récupération de l'article " + idArticle
                + " dans le texte" + getCid()));
    // vérification du type attendu
    if (!(subPart instanceof ArticleDTO)) {
      throw new TechnicalException("Type ArticleDTO attendu pour la SubPartDTO " + subPart.getId() + ". "
          + subPart.getClass().getSimpleName() + " trouvé.");
    }
    return (ArticleDTO) subPart;
  }

  /**
   * Recherche l'article suivant par rapport à l'article en paramètre dans toutes
   * les sections du texte
   *
   * @param articleId Identifiant de l'article part rapport auquel on effectue la recherche
   * @return l'objet Article contenant quelque part dans le texte et dont l'ID (et
   *         non le cid) correspond à l'article suivant l'article de l'argument
   * @throws TechnicalException si l'article n'est pas trouvé
   */

  public ImmutablePair<Optional<String>, Optional<String>> getPreviousAndNextArticle(String articleId) {

    // on met a plat le texte pour récupérer une liste des tous les ID des articles dans l'ordre
    // en excluant les articles abrogés
    List<String> listArticlesId = lstSubParts.stream()
        .flatMap(this::getArticleStream)
        .filter(element -> !element.isAbrogated())
        .map(SubPartDTO::getId)
        .collect(Collectors.toList());

        int articlePosition = listArticlesId.indexOf(articleId);
    String idPreviousArticle = null;
    String idNextArticle = null;
    if(articlePosition<0){
      // article non trouvé dans le texte
      return new ImmutablePair<>(Optional.empty(), Optional.empty());
    }
    if(articlePosition != listArticlesId.size()-1){
      // pas le dernier article
      idNextArticle = listArticlesId.get(articlePosition + 1);
    }
    if(articlePosition != 0){
      // pas le premier article
      idPreviousArticle = listArticlesId.get(articlePosition - 1);
    }

    return new ImmutablePair<>(Optional.ofNullable(idPreviousArticle), Optional.ofNullable(idNextArticle));
  }

  /**
   * Recherche l'article suivant par rapport à l'article en paramètre dans toutes
   * les sections du texte
   *
   * @param article article part rapport auquel on effectue la recherche
   * @return l'objet Article contenant quelque part dans le texte et dont l'ID (et
   *         non le cid) correspond à l'article suivant l'article de l'argument
   * @throws TechnicalException si l'article n'est pas trouvé
   */

  public ArticleDTO getNextArticle(ArticleDTO article) {
    List<SubPartDTO> listArticles = lstSubParts.stream().flatMap(this::getArticleStream)
        .filter(element -> !element.isAbrogated()).collect(Collectors.toList());

    // Si l'article en cours de consultation est le dernier de la liste, on renvoie
    // null pour next article
    ArticleDTO nextArticle = listArticles.indexOf(article) != (listArticles.size() - 1)
        ? (ArticleDTO) listArticles.get(listArticles.indexOf(article) + 1)
        : null;

    // [ALM-512][Mantis-12742] : si le next article à le meme id que le current,
    // cela veut dire qu'il ya 2 versions (etendu et aborogé)
    if (nextArticle != null && nextArticle.getId().equals(article.getId())) {
      nextArticle = null;
      boolean found = false;
      int i = 2;
      // on parcourt le next article qui n'est pas aborogé
      while (!found && (listArticles.indexOf(article) + i) <= (listArticles.size() - 1)) {
        nextArticle = (ArticleDTO) listArticles.get(listArticles.indexOf(article) + i);
        if (nextArticle != null && !nextArticle.isAbrogated() && !nextArticle.getId().equals(article.getId()))
          found = true;
        else
          nextArticle = null;
        i++;
      }
    }

    return nextArticle;
  }

  /**
   * Recherche l'article précédent par rapport à l'article en paramètre dans
   * toutes les sections du texte
   *
   * @param article article part rapport auquel on effectue la recherche
   * @return l'objet Article contenant quelque part dans le texte et dont l'ID (et
   *         non le cid) correspond à l'article précédent l'article de l'argument
   * @throws TechnicalException si l'article n'est pas trouvé
   */

  public ArticleDTO getPrevArticle(ArticleDTO article) {
    List<SubPartDTO> listArticles = lstSubParts.stream().flatMap(this::getArticleStream)
        .filter(element -> !element.isAbrogated()).collect(Collectors.toList());

    // Si l'article en cours de consultation est le premier de la liste, on renvoie
    // null pour previous article
    ArticleDTO prevArticle = listArticles.indexOf(article) > 0
        ? (ArticleDTO) listArticles.get(listArticles.indexOf(article) - 1)
        : null;

    return prevArticle;
  }

  /**
   * Recherche de la section suivante à la section en cours
   *
   * @param section
   * @return
   */
  public SectionDTO getNextSection(SectionDTO section, String idSectionParent) {
        List<SectionDTO> listSections = getListSiblingsSections(section, idSectionParent);
    int indexOfSection = indexOfSection(listSections, section);

    SectionDTO nextSection = listSections != null && indexOfSection != listSections.size() - 1
        && indexOfSection != -1 ? (SectionDTO) listSections.get(indexOfSection + 1) : null;
    return nextSection;
  }

  /**
   * Recherche de la section de type ARTI précédente à la section en cours. Cela
   * correspond au premier article contenu dans la section (qui doit contenir un
   * article) précédente à celle en paramètre
   *
   * @param article
   * @return
   */
  public ArticleDTO getPrevARTI(ArticleDTO article) {
    Optional<SectionDTO> sectionParent = getSectionContainingArticle(article.getId());
    // Si l'article est racine, on ne renvoie pas d'élement suivant / prévédent
    if (sectionParent.isPresent()) {
      // On récupère la liste des sections ordonnées de la même manière que sur la
      // page de l'utilisateur
      List<SectionDTO> listSections = lstSubParts.stream().flatMap(this::getSectionStream)
          .filter(element -> !element.getJurisState().equals(EtatJuridique.ABROGE.name()))
          .collect(Collectors.toList());

      // On récupère l'index de la section en cours dans la liste ci dessus
      int indexOfSection = indexOfSection(listSections, sectionParent.get());

      // On parcours la liste des section à partir de la section en cours pour
      // retrouver la section contenant un article précédente
      for (int i = indexOfSection - 1; i >= 0; i--) {
        Optional<ArticleDTO> firstArticleOfNextSection = getFirstArticle(listSections.get(i));
        if (firstArticleOfNextSection.isPresent() && listSections.get(indexOfSection) != null) {
          if (getFirstArticle(listSections.get(indexOfSection)).get() != null) {
            if (firstArticleOfNextSection.isPresent()
                && !firstArticleOfNextSection.get().getId()
                    .equals(getFirstArticle(listSections.get(indexOfSection)).get().getId())
                && !firstArticleOfNextSection.get().isAbrogated()) {
              return firstArticleOfNextSection.get();
            }
          }
        }
      }
    }
    return null;
  }

  /**
   * Recherche de la section de type ARTI précédente à l'article en cours. Cela
   * correspond au premier article contenu dans la section (qui doit contenir un
   * article) suivante à l'article en paramètre
   *
   * @param article
   * @return
   */
  public ArticleDTO getNextARTI(ArticleDTO article) {
    Optional<SectionDTO> sectionParent = getSectionContainingArticle(article.getId());
    // Si l'article est racine, on ne renvoie pas d'élement suivant / prévédent
    if (sectionParent.isPresent()) {
      // On récupère la liste des sections ordonnées de la même manière que sur la
      // page de l'utilisateur
      List<SectionDTO> listSections = lstSubParts.stream().flatMap(this::getSectionStream)
          .filter(element -> !element.getJurisState().equals(EtatJuridique.ABROGE.name()))
          .collect(Collectors.toList());

      // On récupère l'index de la section en cours dans la liste ci dessus
      int indexOfSection = indexOfSection(listSections, sectionParent.get());

      // On parcours la liste des section à partir de la section en cours pour
      // retrouver la section contenant un article suivante
      for (int i = indexOfSection + 1; i < listSections.size(); i++) {
        Optional<ArticleDTO> firstArticleOfNextSection = getFirstArticle(listSections.get(i));
        if (listSections.get(indexOfSection) != null) {
          Optional<ArticleDTO> firstArticleOnCurrentSection = getFirstArticle(
              listSections.get(indexOfSection));
          if (firstArticleOnCurrentSection.isPresent() && firstArticleOnCurrentSection.get() != null
              && firstArticleOfNextSection.isPresent() && firstArticleOfNextSection.get() != null
              && !firstArticleOfNextSection.get().getId()
                  .equals(firstArticleOnCurrentSection.get().getId())
              && Boolean.FALSE.equals(firstArticleOfNextSection.get().isAbrogated())) {
            return firstArticleOfNextSection.get();
          }
        }
      }
    }
    return null;
  }

  /**
   * Recherche de la section précédente à la section en cours
   *
   * @param section
   * @return
   */
  public SectionDTO getPrevSection(SectionDTO section, String idSectionParent) {
        List<SectionDTO> listSections = getListSiblingsSections(section, idSectionParent);
    int indexOfSection = indexOfSection(listSections, section);

    SectionDTO prevSection = listSections != null && indexOfSection > 0
        ? (SectionDTO) listSections.get(indexOfSection - 1)
        : null;
    return prevSection;
  }

  /**
   * Récupère la liste des sections "soeurs" non abrogées à la section en cours,
   * c'est à dire les sections ayant la même section parente
   *
   * @param section
   * @return
   */
  private List<SectionDTO> getListSiblingsSections(SectionDTO section, String idSectionParent) {
    List<SubPartDTO> listSubParts = null;
    List<SectionDTO> listSections = null;
    Optional<SectionDTO> sectionParent = StringUtils.isEmpty(idSectionParent)?getSectionContainingArticle(section.getId()):
        getSectionContainingArticle(section.getId(), idSectionParent);

    // Si on ne trouve pas de section parente, c'est que la section en cours en une
    // section "racine", on récupère alors la list de subpart directement associée
    // au code
    if (sectionParent.isPresent()) {
      listSubParts = sectionParent.get().getLstSubParts();

    } else {
      listSubParts = this.getLstSubParts();
    }
      listSections = listSubParts.stream().filter(element -> (element instanceof SectionDTO))
        .map(element -> (SectionDTO) element).filter(element -> !element.isAbrogated())
        .collect(Collectors.toList());
    return listSections;
  }

  /***
   * Les fonctions equals et hashcode ayant été override pour comparer uniquement
   * sur le cid, cette méthode permet de contourner cela pour comparer sur l'id ET
   * le cid afin d'éviter des anomalies sur le prevSection et le nextSection
   * lorsque deux sections avec le même cid font partie des sections affichées
   *
   * @param listSections
   * @param section
   * @return
   */
  private int indexOfSection(List<SectionDTO> listSections, SectionDTO section) {
    for (int i = 0; i < listSections.size(); i++) {
      SectionDTO currentSection = listSections.get(i);
      if (currentSection.getCid().equals(section.getCid()) && currentSection.getId().equals(section.getId())) {
        return i;
      }
    }
    return -1;
  }

  /**
   * Recherche récursive d'une section dans le texte contenant dans ses
   * sous-parties un article donné
   *
   * @param idArticle l'id de l'article que la section recherchée doit contenir
   * @return un Optional contenant la section si le texte contient une section qui
   *         vérifie la condition, un Optional vide si ce n'est pas le cas
   */
  public Optional<SectionDTO> getSectionContainingArticle(String idArticle) {
    return lstSubParts.stream().flatMap(this::getSectionStream).filter(s -> s.containsSubPart(idArticle)).findFirst();
  }

  /**
   * Recherche récursive d'une section dans le texte contenant dans ses
   * sous-parties un article donné
   *
   * @param idArticle l'id de l'article que la section recherchée doit contenir
   * @param idSectionParent l'id de la section Parente de l'article recherché (car parfois l'article peut etre present plusieurs fois si section abrogée)
   * @return un Optional contenant la section si le texte contient une section qui
   *         vérifie la condition, un Optional vide si ce n'est pas le cas
   */

  public Optional<SectionDTO> getSectionContainingArticle(String idArticle, String idSectionParent) {
        return lstSubParts.stream().flatMap(this::getSectionStream).filter(s -> (s.getId().equals(idSectionParent) && s.containsSubPart(idArticle))).findAny();
    }

  public Optional<TextDTO> getArticlePrunedTree(String idArticle) {

    Optional<SubPartDTO> subTreePruned = lstSubParts.stream().map(part -> part.getArticlePrunedTree(idArticle))
        .filter(part -> part.isPresent()).map(part -> part.get()).findAny();

    if (!subTreePruned.isPresent()) {
      return Optional.empty();
    }

    TextDTO mockSubPart = new TextDTO();
    BeanUtils.copyProperties(this, mockSubPart, "lstSubParts");
    mockSubPart.getLstSubParts().add(subTreePruned.get());

    return Optional.of(mockSubPart);

  }

  public void setNoeudCheminSommaireDownToArticle(String idArticle) {

    List<SubPartDTO> parents = new ArrayList<>();
    lstSubParts.forEach(s -> s.setNoeudCheminSommaireDownToArticle(parents, idArticle));
  }

  /***
   * Retourne le premier article d'une section en paramètre parmi ses enfants
   * directs
   *
   * @param section
   * @return
   */
  private Optional<ArticleDTO> getFirstArticle(SectionDTO section) {
    return section.getLstSubParts().stream().filter(element -> element instanceof ArticleDTO)
        .filter(element -> !element.getJurisState().equals(EtatJuridique.ABROGE.name()))
        .map(article -> (ArticleDTO) article).findFirst();
  }

  private Stream<SubPartDTO> getArticleStream(SubPartDTO elem) {
    if (elem.isArticle()) {
      return Stream.of(elem);
    }
    if (elem instanceof SectionDTO) {
      // recherche récursive dans les sous-parties
      return ((SectionDTO) elem).getLstSubParts().stream().flatMap(this::getArticleStream);
    }
    // Si l'élément n'est ni un article ni une instance de SectionDTO,
    // c'est un nouveau type qu'il faut gérer ici
    throw new TechnicalException("Type inconnu pour la SubpartDTO " + elem.getId() + ". Type trouvé : "
        + elem.getClass().getSimpleName());
  }

  private Stream<SectionDTO> getSectionStream(SubPartDTO elem) {
    if (elem.isArticle()) {
      return Stream.empty();
    }
    if (elem instanceof SectionDTO) {
      // recherche récursive dans les sous-parties
      Stream<SectionDTO> stream = ((SectionDTO) elem).getLstSubParts().stream().flatMap(this::getSectionStream);
      // Ticket 12359 - paramètres inversés pour obtenir un stream de sections
      // ordonnés de la même manière que sur la page de l'utilisateur
      return Stream.concat(Stream.of((SectionDTO) elem), stream);
    }
    // Si l'élément n'est ni un article ni une instance de SectionDTO,
    // c'est un nouveau type qu'il faut gérer ici
    throw new TechnicalException("Type inconnu pour la SubpartDTO " + elem.getId() + ". Type trouvé : "
        + elem.getClass().getSimpleName());
  }


  /**
   * Fonction permet de récupérer le premier bloc avec des articles
   *
   *
   * @param section :
   * @return SectionDTO
   */
  public SectionDTO getFirstNextBloc(SectionDTO section) {
    SectionDTO nextBloc = null;
    List<SubPartDTO> listSections = null;
    // récupérer la liste des sections du bloc
    listSections = section.getLstSubParts().stream().map(element -> element)
        .filter(element -> !element.isAbrogated()).collect(Collectors.toList());
    if(listSections.size() > 0  && listSections.get(0) instanceof ArticleDTO){
      return section;
    }
    // récupérer la liste des sections du bloc
    listSections = section.getLstSubParts().stream().filter(element -> (element instanceof SectionDTO))
        .map(element -> element).filter(element -> !element.isAbrogated()).collect(Collectors.toList());
    // récuperer le dernier élement
    if(listSections.size() > 0  ){
      nextBloc = (SectionDTO) listSections.get(0);
    }
    // si le dernier élement est de type article donc pas de section imbriquer
    if(nextBloc == null) {
      return section;
    }else {
      return getFirstNextBloc(nextBloc);
    }
  }

  /**
   * 	Permet de récuperer le prochain bloc avec des articles a partir du parent
   *
   *
   * @param section ; SectionDTO
   * @return SectionDTO
   */
  public SectionDTO getNextBlocFromParent(SectionDTO section) {
    SectionDTO nextBloc = null;

    // récupérer le bloc suivant du mm niveau
    nextBloc = this.getNextSection(section, null);

    if (nextBloc != null) {
      nextBloc =  this.getFirstNextBloc(nextBloc);
    }else {
      // récupérer la liste des parents
      Optional<SectionDTO> listSectionParent = getSectionContainingArticle(section.getId());
      //Si la liste des parents existe
      if(listSectionParent.isPresent()) {
      //on récupére le frére du parent
        SectionDTO nextParentSection = this.getNextSection(listSectionParent.get(), null);
        // s'il exist
        if(nextParentSection != null){
          nextBloc =  this.getFirstNextBloc(nextParentSection);
        }else {
          nextBloc = this.getNextBlocFromParent(listSectionParent.get());
        }
      }
    }
  return nextBloc;
  }

    /**
     * Permet de récupérer la prochaine section imbriqué a partir d'une section
     *
     * @param section
     * @return SectionDTO
     */

    public SectionDTO getNextInsideSection(SectionDTO section) {
          SectionDTO nextBloc = null;
          List<SubPartDTO> listSections = null;
          // récupérer la liste des sections du bloc sans les articles
          listSections = section.getLstSubParts().stream().filter(element -> (element instanceof SectionDTO))
                  .map(element -> element).filter(element -> !element.isAbrogated()).collect(Collectors.toList());
          // récuperer le premier élement
          if(listSections.size() > 0  ){
              nextBloc = (SectionDTO) listSections.get(0);
          }
          return nextBloc;

      }
  /**
   * Les boutons « bloc précédent » / « bloc suivant » permet de consulter la totalité d’un code comme
   * s’il s’agissait d’un livre dont on feuillète les pages.
   *
   * @param section
   * @return SectionDTO
   */
  public SectionDTO getNextBloc(SectionDTO section, String idSectionParent) {
    SectionDTO nextBloc = null;

      if(StringUtils.isNotEmpty(section.getIdSectionParent())){
          idSectionParent = getSectionContainingArticle(section.getId(), section.getIdSectionParent()).get().getId();
        }

    // récupérer le bloc suivant de la section actuelle
      nextBloc = this.getNextInsideSection(section);
      if(nextBloc == null) {
          nextBloc = this.getNextSection(section, idSectionParent);
      }

    if (nextBloc != null) {
      nextBloc =  this.getFirstNextBloc(nextBloc);
    }else {
      // récupérer la liste des parents
      Optional<SectionDTO> listSectionParent = StringUtils.isEmpty(idSectionParent)?getSectionContainingArticle(section.getId()):
                getSectionContainingArticle(section.getId(), idSectionParent);
      //Si la liste des parents existe
      if(listSectionParent.isPresent()) {
        //on récupére le frére du parent
        SectionDTO nextParentSection = this.getNextSection(listSectionParent.get(), null);
        // s'il exist
        if(nextParentSection != null){
          nextBloc =  this.getFirstNextBloc(nextParentSection);
        }else {
          nextBloc = this.getNextBlocFromParent(listSectionParent.get());
        }
      }
    }
  return nextBloc;
}
  /**
   * Les boutons « bloc précédent » / « bloc suivant » permet de consulter la totalité d’un code comme
   * s’il s’agissait d’un livre dont on feuillète les pages.
   *
   * @param section
   * @return SectionDTO
   */
  public SectionDTO getLastPrevBloc(SectionDTO section) {
    SectionDTO prevbloc = null;
    List<SubPartDTO> listSections = null;
    // récupérer la liste des sections du bloc
    listSections = section.getLstSubParts().stream().filter(element -> (element instanceof SectionDTO))
        .map(element -> element).filter(element -> !element.isAbrogated()).collect(Collectors.toList());
    // récuperer le dernier élement
    if(listSections.size() > 0  && !(listSections.get(listSections.size() - 1) instanceof ArticleDTO) ){
      prevbloc = (SectionDTO) listSections.get(listSections.size() - 1);
    }
    // si le dernier élement est de type article donc pas de section imbriquée
    if(prevbloc == null) {
      return section;
    }else {
      return getLastPrevBloc(prevbloc);
    }
  }
  /**
   * Les boutons « bloc précédent » / « bloc suivant » permet de consulter la totalité d’un code comme
   * s’il s’agissait d’un livre dont on feuillète les pages.
   *
   * @param section : SectionDTO
   * @return SectionDTO
   */
  public SectionDTO getPrevBloc(SectionDTO section, String idSectionParent) {
    SectionDTO prevbloc = null;
    List<SubPartDTO> listSections = null;

      if(StringUtils.isNotEmpty(section.getIdSectionParent())){
          idSectionParent = getSectionContainingArticle(section.getId(), section.getIdSectionParent()).get().getId();
        }
    // récupérer le bloc précedent du mm niveau
    prevbloc = this.getPrevSection(section, idSectionParent);

    if (prevbloc != null) {
      // si le bloc existe, on récupére le bloc concernée
      prevbloc =  this.getLastPrevBloc(prevbloc);
    }else {
      // Sinon, on récupére la liste des parents
      Optional<SectionDTO> listSectionParent = StringUtils.isEmpty(idSectionParent)?getSectionContainingArticle(section.getId()):
              getSectionContainingArticle(section.getId(), idSectionParent);
      //Si la liste des parents existe
      if(listSectionParent.isPresent()) {
        // récupérer la liste des sections du bloc du parent
        listSections = listSectionParent.get().getLstSubParts().stream().map(element -> element)
            .filter(element -> !element.isAbrogated()).collect(Collectors.toList());
        // si le premier élement du parent est de type ArticleDTO
        if(listSections.get(0) instanceof ArticleDTO) {
          // on le retourne
          prevbloc = listSectionParent.get();
        }else {
          //on récupére le frére du parent
          SectionDTO prevParentSection = this.getPrevSection(listSectionParent.get(), null);
          // si le  parent exist
          if(prevParentSection != null){
            // si le bloc existe, on récupére le bloc concernée
            prevbloc =  this.getLastPrevBloc(prevParentSection);
          }else {
            prevbloc = this.getPrevBloc(listSectionParent.get(), null);
          }
        }
      }
    }
    return prevbloc;
}


  /**
   * Méthode permettant d'indiquer si une lsSubParts contient ou non des articles
   * en premiers elements.
   *
   * @return {@code true} si tous les éléments de lstSubParts sont des articles,
   *         {@code false} sinon.
   */
  public boolean subPartsContainsOnlyArticle() {
    return this.lstSubParts.stream().allMatch(elem -> elem.isArticle());
  }

  @Override
  public String toString() {
    return "TextDTO [id=" + id + ", cid=" + cid + ", nor=" + nor + ", eli=" + eli + ", alias=" + alias
        + ", jorfText=" + jorfText + ", jorfUrl=" + jorfUrl + ", title=" + title + ", titleHash=" + titleHash
        + ", jurisState=" + jurisState + ", modifDate=" + modifDate + ", jurisDate=" + jurisDate + ", visa="
        + visa + ", lstSubParts=" + lstSubParts + ", signers=" + signers + ", prepWork=" + prepWork
        + ", notice=" + notice + ", textNumber=" + textNumber + ", pubDate=" + pubDate + ", nota=" + nota
        + ", textAbroge=" + textAbroge + ", dereferenced=" + dereferenced + ", inap=" + inap
        + ", dossiersLegislatifs=" + dossiersLegislatifs + ", nature=" + nature + "]";
  }

  public String getAttachmentName() {
    return attachmentName;
  }

  public void setAttachmentName(String attachmentName) {
    this.attachmentName = attachmentName;
  }

  public String getAttachmentPath() {
    return attachmentPath;
  }

  public void setAttachmentPath(String attachmentPath) {
    this.attachmentPath = attachmentPath;
  }

  public String getAttachmentSize() {
    return attachmentSize;
  }

  public void setAttachmentSize(String attachmentSize) {
    this.attachmentSize = attachmentSize;
  }

  public String getInfosComplementairesHtml() {
    return infosComplementairesHtml;
  }

  public void setInfosComplementairesHtml(String infosComplementairesHtml) {
    this.infosComplementairesHtml = infosComplementairesHtml;
  }

  public String getInfosRestructurationBrancheHtml() {
    return infosRestructurationBrancheHtml;
  }

  public void setInfosRestructurationBrancheHtml(String infosRestructurationBrancheHtml) {
    this.infosRestructurationBrancheHtml = infosRestructurationBrancheHtml;
  }

  public boolean isComporteLiensSP() { return comporteLiensSP; }

  public void setComporteLiensSP(boolean comporteLiensSP) { this.comporteLiensSP = comporteLiensSP; }
}
