package fr.gouv.lf.pipeline.nifi.injector.context;

import java.util.Date;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.SortedSet;
import java.util.TreeSet;

import org.apache.nifi.flowfile.FlowFile;

import fr.gouv.lf.commons.core.DatePeriod;
import fr.gouv.lf.commons.impl.enums.EsIndexEnum;
import fr.gouv.lf.pipeline.injector.core.reader.delta_mode.FileReader;
import fr.gouv.lf.pipeline.injector.enums.ElasticDeletionQueryType;
import fr.gouv.lf.pipeline.injector.enums.FondsEnum;
import fr.gouv.lf.pipeline.injector.model.delta_mode.ElasticDeletionQuery;

public class DeltaModeAnalyseArchiveIndexContext {

  /**
   * Map contenant les entrées des index à mettre à jour <br />
   * 1° niveau : FONDS (jorf, legi, ...) <br />
   * 2° niveau : CID TEXTE <br />
   * 3° niveau : INDEX (article, chrono_legi, ...) <br />
   * 4° niveau : IDENTIFIANT (JORFTEXT..., LEGIARTI..., ...)
   */
  private EnumMap<FondsEnum, HashMap<String, HashMap<EsIndexEnum, HashSet<String>>>> entrees = new EnumMap<>(
        FondsEnum.class);

  /**
   * Contient les éléments qui ne sont pas envoyés aux index mais qui doivent être traité par la
   * gestion du stock. <br />
   * 1° niveau : FONDS (jorf, legi, ...) <br />
   * 2° niveau : STATUT (SUCCES/ERREUR)<br />
   * 3° niveau : CID_TEXTE/PARENT <br />
   * 4° niveau : IDENTIFIANT (JORFTEXT..., LEGIARTI..., ...)
   */
  private EnumMap<FondsEnum, HashMap<String, HashMap<String, HashSet<String>>>> unsentElements = new EnumMap<>(
        FondsEnum.class);

  /**
   * Contient les entrées d'index à supprimer manuellement <br />
   *
   * 1° niveau : INDEX <br />
   * 2° niveau : ID INDEX <br />
   */
  private EnumMap<EsIndexEnum, HashSet<String>> deletedEntries = new EnumMap<>(
        EsIndexEnum.class);

  /**
   * Contient les requêtes de suppression <br/>
   * ES 1° niveau : INDEX <br/>
   * 2° niveau : TYPE REQUETE SUPPRESSION (TERM/WILDCARD) <br/>
   * 3° niveau : CID_TEXTE/PARENT <br/>
   * 4° niveau : IDENTIFIANT <br/>
   * 5° niveau : REQUÊTE DE SUPPRESSION
   */
  private EnumMap<EsIndexEnum, EnumMap<ElasticDeletionQueryType, HashMap<String, HashMap<String, ElasticDeletionQuery>>>> elasticDeletionsQueries = new EnumMap<>(
        EsIndexEnum.class);

  /**
   * Chemin vers l'archive analysée
   */
  private String cheminArchive = null;

  /**
   * Chemin vers le stock
   */
  private String cheminStock = null;

  /**
   * Chemin vers le répertoire de travail du module de mise à jour du stock
   */
  private String cheminTravail = null;

  /**
   * Chemin vers le répertoire où stocker les fichiers en erreur
   */
  private String cheminErreur = null;

  /**
   * Mode standalone (les index sont considérés comme mis à jour avec succès)
   */
  private boolean standaloneMode = false;

  /**
   * Valeur simulée renvoyée par les index
   */
  private String indexReturnValue = null;

  /**
   * Chemin relatif vers les documents bureautiques
   */
  private String cheminRelatifBureautique = null;

  /**
   * Chemin absolu vers les documents bureautiques (stock)
   */
  private String cheminAbsoluBureautique = null;

  /**
   * Chemin absolu vers les documents bureautiques (archive)
   */
  private String cheminAbsoluBureautiqueArchive = null;

  /**
   * Classe permettant la lecture d'un fichier
   */
  private FileReader fileReader = new FileReader();

  /**
   * Dossiers ignorés
   */
  private HashSet<String> ignoredDirs = new HashSet<>();

  /**
   * Chemin absolu vers les documents JOPDF
   */
  private String cheminAbsoluJopdf = null;

  /**
   * Chemin absolu vers les documents PDF des débats
   */
  private String cheminAbsoluDebatPdf = null;

  /**
   * Chemin relatif vers les documents PDF des circulaires
   */
  private String cheminRelatifCirculairePdf = null;

  /**
   * Chemin absolu vers les documents PDF des circulaires (archive)
   */
  private String cheminAbsoluCirculairePdfArchive = null;

  /**
   * Chemin absolu vers les documents PDF des circulaires (stock)
   */
  private String cheminAbsoluCirculairePdf = null;

  /**
   * Chemin absolu vers les documents XML des circulaires (stock)
   */
  private String cheminAbsoluCirculaireXml = null;

  /**
   * Chemin absolu vers les PDFs des BOCC.
   */
  private String cheminAbsoluBoccPdf;

  /**
   * Chemin absolu vers les PDFs des BODMR.
   */
  private String cheminAbsoluBodmrPdf;

  /**
   * Chemin absolu vers les fiches XML liens du service public (stock)
   */
  private String cheminAbsoluLienSpXml;

/**
 * Correspondances entre les ids des fichiers XML et leur répertoire de stockage
 */
  private HashMap<String, String> xmlPaths = new HashMap<>();

  /**
   * <p>
   * Liste des périodes des éléments modifiés pour un texte LEGI.
   * </p>
   * <p>
   * Cette liste permettra de cibler les versions à recalculer pour ce texte. Elle contient pour un
   * texte LEGI et pour chaque élément de ce texte (texte, section et article) reçu dans le
   * BDJQUOT, les dates de début et de fin dans le nouveau fichier XML du BDJQUOT et celles dans
   * son XML du stock.
   * </p>
   */
  private Map<String, SortedSet<DatePeriod>> legiPeriodesImpacteesParTexte = new HashMap<>();

  private String cheminAbsoluQuestionEcritePdf = null;

  /**
   * Flux courant
   */
  private FlowFile currentFlow = null;

  public EnumMap<FondsEnum, HashMap<String, HashMap<EsIndexEnum, HashSet<String>>>> getEntrees() {
      return entrees;
  }

  public EnumMap<FondsEnum, HashMap<String, HashMap<String, HashSet<String>>>> getUnsentElements() {
      return unsentElements;
  }

  public EnumMap<EsIndexEnum, HashSet<String>> getDeletedEntries() {
      return deletedEntries;
  }

  public String getCheminArchive() {
      return cheminArchive;
  }

  public void setCheminArchive(String cheminArchive) {
      this.cheminArchive = cheminArchive;
  }

  public String getCheminStock() {
      return cheminStock;
  }

  public void setCheminStock(String cheminStock) {
      this.cheminStock = cheminStock;
  }

  public String getCheminTravail() {
      return cheminTravail;
  }

  public void setCheminTravail(String cheminTravail) {
      this.cheminTravail = cheminTravail;
  }

  public String getCheminErreur() {
      return cheminErreur;
  }

  public void setCheminErreur(String cheminErreur) {
      this.cheminErreur = cheminErreur;
  }

  public boolean isStandaloneMode() {
      return standaloneMode;
  }

  public void setStandaloneMode(boolean standaloneMode) {
      this.standaloneMode = standaloneMode;
  }

  public String getIndexReturnValue() {
      return indexReturnValue;
  }

  public void setIndexReturnValue(String indexReturnValue) {
      this.indexReturnValue = indexReturnValue;
  }

  public String getCheminRelatifBureautique() {
      return cheminRelatifBureautique;
  }

  public void setCheminRelatifBureautique(String cheminRelatifBureautique) {
      this.cheminRelatifBureautique = cheminRelatifBureautique;
  }

  public String getCheminAbsoluBureautique() {
      return cheminAbsoluBureautique;
  }

  public void setCheminAbsoluBureautique(String cheminAbsoluBureautique) {
      this.cheminAbsoluBureautique = cheminAbsoluBureautique;
  }

  public String getCheminAbsoluBureautiqueArchive() {
      return cheminAbsoluBureautiqueArchive;
  }

  public void setCheminAbsoluBureautiqueArchive(String cheminAbsoluBureautiqueArchive) {
      this.cheminAbsoluBureautiqueArchive = cheminAbsoluBureautiqueArchive;
  }

  public FileReader getFileReader() {
      return fileReader;
  }

  public HashSet<String> getIgnoredDirs() {
      return ignoredDirs;
  }

  public String getCheminAbsoluJopdf() {
      return cheminAbsoluJopdf;
  }

  public void setCheminAbsoluJopdf(String cheminAbsoluJopdf) {
      this.cheminAbsoluJopdf = cheminAbsoluJopdf;
  }

  public String getCheminAbsoluDebatPdf() {
      return cheminAbsoluDebatPdf;
  }

  public void setCheminAbsoluDebatPdf(String cheminAbsoluDebatPdf) {
      this.cheminAbsoluDebatPdf = cheminAbsoluDebatPdf;
  }

  public String getCheminRelatifCirculairePdf() {
      return cheminRelatifCirculairePdf;
  }

  public void setCheminRelatifCirculairePdf(String cheminRelatifCirculairePdf) {
      this.cheminRelatifCirculairePdf = cheminRelatifCirculairePdf;
  }

  public String getCheminAbsoluCirculairePdfArchive() {
      return cheminAbsoluCirculairePdfArchive;
  }

  public void setCheminAbsoluCirculairePdfArchive(String cheminAbsoluCirculairePdfArchive) {
      this.cheminAbsoluCirculairePdfArchive = cheminAbsoluCirculairePdfArchive;
  }

  public String getCheminAbsoluCirculairePdf() {
      return cheminAbsoluCirculairePdf;
  }

  public void setCheminAbsoluCirculairePdf(String cheminAbsoluCirculairePdf) {
      this.cheminAbsoluCirculairePdf = cheminAbsoluCirculairePdf;
  }

  public String getCheminAbsoluCirculaireXml() {
      return cheminAbsoluCirculaireXml;
  }

  public void setCheminAbsoluCirculaireXml(String cheminAbsoluCirculaireXml) {
      this.cheminAbsoluCirculaireXml = cheminAbsoluCirculaireXml;
  }

  public Map<String, String> getXmlPaths() {
      return xmlPaths;
  }

  public Map<String, SortedSet<DatePeriod>> getLegiPeriodesImpacteesParTexte() {
      return legiPeriodesImpacteesParTexte;
  }

  public void addLegiPeriodesImpacteesParTexte(String idTexte, Date dateDebut, Date dateFin) {
      if (dateDebut != null && dateFin != null) {
        legiPeriodesImpacteesParTexte.putIfAbsent(idTexte, new TreeSet<DatePeriod>());
        legiPeriodesImpacteesParTexte.get(idTexte).add(new DatePeriod(dateDebut, dateFin));
      }
  }

  public FlowFile getCurrentFlow() {
      return currentFlow;
  }

  public void setCurrentFlow(FlowFile currentFlow) {
      this.currentFlow = currentFlow;
  }

  /**
   * @return the elasticDeletionsQueries
   */
  public Map<EsIndexEnum, EnumMap<ElasticDeletionQueryType, HashMap<String, HashMap<String, ElasticDeletionQuery>>>> getElasticDeletionsQueries() {
      return elasticDeletionsQueries;
  }

  /**
   * @param elasticDeletionsQueries
   *           the elasticDeletionsQueries to set
   */
  public void setElasticDeletionsQueries(
        Map<EsIndexEnum, EnumMap<ElasticDeletionQueryType, HashMap<String, HashMap<String, ElasticDeletionQuery>>>> elasticDeletionsQueries) {
      this.elasticDeletionsQueries = (EnumMap<EsIndexEnum, EnumMap<ElasticDeletionQueryType, HashMap<String, HashMap<String, ElasticDeletionQuery>>>>) elasticDeletionsQueries;
  }

  /**
   * Ajout une requête de suppression
   *
   * @param deletionQuery
   *           la requête de suppression
   */
  public void addElasticDeletionQuery(ElasticDeletionQuery deletionQuery) {
      if (deletionQuery == null || deletionQuery.getIndex() == null
            || deletionQuery.getIdentifier() == null || deletionQuery.getParentIdentifier() == null
            || deletionQuery.getDeletionType() == null) {
        throw new IllegalArgumentException("deletionQuery ne doit pas être null");
      }

      EsIndexEnum index = deletionQuery.getIndex();
      ElasticDeletionQueryType deletionType = deletionQuery.getDeletionType();
      String parentIdentifier = deletionQuery.getParentIdentifier();
      String identifier = deletionQuery.getIdentifier();

      // 2ème niveau
      if (!this.elasticDeletionsQueries.containsKey(index)) {
        this.elasticDeletionsQueries.put(index,
              new EnumMap<ElasticDeletionQueryType, HashMap<String, HashMap<String, ElasticDeletionQuery>>>(
                    ElasticDeletionQueryType.class));
      }
      // 3ème niveau
      if (!this.elasticDeletionsQueries.get(index).containsKey(deletionType)) {
        this.elasticDeletionsQueries.get(index).put(deletionType,
              new HashMap<String, HashMap<String, ElasticDeletionQuery>>());
      }
      // 4ème niveau
      if (!this.elasticDeletionsQueries.get(index).get(deletionType)
            .containsKey(parentIdentifier)) {
        this.elasticDeletionsQueries.get(index).get(deletionType).put(parentIdentifier,
              new HashMap<String, ElasticDeletionQuery>());
      }

      this.elasticDeletionsQueries.get(index).get(deletionType).get(parentIdentifier)
            .put(identifier, deletionQuery);
  }

  public String getCheminAbsoluQuestionEcritePdf() {
    return cheminAbsoluQuestionEcritePdf;
  }

  public void setCheminAbsoluQuestionEcritePdf(String cheminAbsoluQuestionEcritePdf) {
    this.cheminAbsoluQuestionEcritePdf = cheminAbsoluQuestionEcritePdf;
  }

  public String getCheminAbsoluBoccPdf() {
    return cheminAbsoluBoccPdf;
  }

  public void setCheminAbsoluBoccPdf(String cheminAbsoluBoccPdf) {
    this.cheminAbsoluBoccPdf = cheminAbsoluBoccPdf;
  }

  public String getCheminAbsoluBodmrPdf() {
    return cheminAbsoluBodmrPdf;
  }

  public void setCheminAbsoluBodmrPdf(String cheminAbsoluBodmrPdf) {
    this.cheminAbsoluBodmrPdf = cheminAbsoluBodmrPdf;
  }

  public String getCheminAbsoluLienSpXml() {
      return cheminAbsoluLienSpXml;
  }

  public void setCheminAbsoluLienSpXml(String cheminAbsoluLienSpXml) {
      this.cheminAbsoluLienSpXml = cheminAbsoluLienSpXml;
  }
}
