package fr.gouv.lf.search.enums;

import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.apache.commons.lang3.StringUtils;

import fr.gouv.lf.search.util.BoostConfiguration;

public enum EsField {

  _ID("_id"),
  _SCORE("_score", 0f),
  ADRESSE_VILLE_SEARCH("adressesPostales.ville.search", 1f),
  APPELLATIONS("appellations", 0f, false),
  APPELLATIONS_SEARCH("appellations.search", 300f),
  APPELLATIONS_SUGGEST("appellations.suggest", 300f),
  ARTICLE_PATH_CID("articles.pathCid", 0f, false),
  ARTICLE_CONTENUHTML("articles.contenuHtml", false),
  ARTICLE_CONTENU("articles.contenu", false),
  ARTICLE_PATH_STATE("articles.pathState", 0f, false),
  ARTICLE_PATH_TITLE("articles.pathTitle", 0f, false),
  ARTICLE_PATH_TITLE_SEARCH_WITH_STOP_WORDS("articles.pathTitle.searchwithstopwords", 0f, false),
  ARTICLE_PATH_TITLE_AUTOCOMPLETION("articles.pathTitle.autocompletion", 0f, false),
  ARTICLE_SECTION_NOTA_HTML("articles.sectionsNotaHtml", 0f, false),
  ARTICLE_SECTION_NOTA_HTML_A_AFFICHER("articles.notaSectionsAafficher", 0f, false),
  ARTICLE_NUM("articles.num", 0f, false),
  ARTICLES_CONTENU_SEARCH("articlesContenu", 1f, false),
  ARTICLES_ETAT("articlesEtat", 0f, false),
  ARTICLES_ETAT_SEARCH("articlesEtat.search", 1f, false),
  ARTICLES_ETAT_NESTED("articles.etat", 0f, false),
  ARTICLES_NUM("articlesNum", 0f, false),
  ARTICLES_NUM_SEARCH("articlesNum.search", 50f, false),
  ARTICLES_ORIGINE("articlesOrigine", 0f, false),
  ARTICLES_PATH_TITLE_SEARCH("articlesPathTitle", 1.2f, false),
  ARTICLES_TEXTE_SEARCH("articlesTexte", 1f, false),
  ARTICLES_TEXTE_NESTED("articles.texte", 1f, false),
  ARTICLES_TITRE_TM_SEARCH("articlesContextTitresTMTitre", 1.2f, false),
  ARTICLES_CONTEXT_TITRE_TM_SEARCH("articles.context.titresTM.titre.search", 1.2f, false),
  ARTICLE_INFOS_RESTRUCTURATION_BRANCHE_HTML("articles.infosRestructurationBrancheHtml", false),
  ATTACHMENT_CONTENT_SEARCH("attachment.content", 1f),
  ATTACHMENT_CONTENT_LENGTH("attachment.content_length", 0f, false),
  ATTACHMENT_NAME("attachment.name", 0f, false),
  ATTACHEMENT_URL("attachementUrl", 0f, false),
  AUTEUR_SEARCH("auteur.search", 1f),
  AUTEUR_SEARCH_WITH_STOP_WORDS("auteur.searchwithstopwords", 1f),
  AUTRES_MOTS_CLES_SEARCH("motsClesLibres.search", 1f),
  AUTRES_MOTS_CLES_SEARCH_WITH_STOP_WORDS("motsClesLibres.searchwithstopwords", 1f),
  AVOCAT_GL_SEARCH("avocatGl.search", 1f),
  AVOCAT_GL_SEARCH_WITH_STOP_WORDS("avocatGl.searchwithstopwords", 1f),
  AVOCATS_SEARCH("avocats.search", 1f),
  AVOCATS_SEARCH_WITH_STOP_WORDS("avocats.searchwithstopwords", 1f),
  CATEGORIES_SEARCH("categories.search"),
  CATEGORIES_SEARCH_WITH_STOP_WORDS("categories.searchwithstopwords"),
  CALIPSOS("calipsos", 0f, false),
  CID("cid", 0f, false),
  CID_TEXTE("cidTexte", 0f, false),
  CODE_APE_SEARCH("codeApe.search", 1f),
  CODE_IDCC("codeIdcc", 0f, false),
  CODE_IDCC_SEARCH("codeIdcc.search", 0f, false),
  CODE_NAF_OU_APE("codesNomenclatures", 0f, false),
  CODE_POSTAL("adressesPostales.codePostal", 0f, false),
  COMPUTED_NUMS("computedNums", 0f, false),
  COMPUTED_NUMS_SEARCH("computedNums.search", 1f, false),
  CONFORME_VERSION_INTEGRALE("conformeVersionIntegrale", 0f, false),
  CONTENEURS_NUMERO_SEARCH("conteneurs.numero.search", 1f),
  CONTENEURS_NUMERO("conteneurs.numero", 1f, false),
  CONTENU_SEARCH("contenu", 1f, false),
  CONDITIONDIFFERE("conditionDiffere"),
  CONDITIONDIFFERE_SEARCH_WITH_STOP_WORDS("conditionDiffere.searchwithstopwords"),
  CONTEXT_TITRE_TEXTE_TITRE_SEARCH("context.titreTxt.titre.search", 20f, false),
  DATA("data", 0f, false),
  DATE_DEBUT("dateDebut", 0f, false),
  DATE_DEBUT_VERSION("dateDebutVersion", 0f, false),
  DATE_DEPO("dateDepot", 0f, false),
  DATE_FIN_VERSION("dateFinVersion", 0f, false),
  DATE_DEPOT("dateDepot", 0f, false),
  DATE_DERNIERE_MODIF("dateDerniereModif", 0f, false),
  DATE_DIFFUSION("dateDiffusion", 0f, false),
  DATE_EXPORT("dateExport", 0f, false),
  DATE_FIN("dateFin", 0f, false),
  DATE_LOI_DEF("dateLoiDef", 0f, false),
  DATE_PUBLI("datePubli", 0f, false),
  DATE_PUBLI_COMPUTED("datePubliComputed", 0f, false),
  DATE_SIGNATURE("dateSignature", 0f, false),
  DATE_TEXTE("dateTexte", 0f, false),
  DATE_TEXTE_COMPUTED("dateTexteComputed", 0f, false),
  DECISIONATTAQUEE_FORMATION_SEARCH("decisionAttaquee.formation.search"),
  DECISIONATTAQUEE_FORMATION_SEARCH_WITH_STOP_WORDS("decisionAttaquee.formation.searchwithstopwords"),
  DEMANDEUR("demandeur", 0f, false),
  DESCRIPTION_FUSION("descriptionFusion", 1f),
  DESCRIPTION_FUSION_SEARCH("descriptionFusion.search", 1f),
  DESCRIPTION_FUSION_HTML("descriptionFusionHtml", 1f),
  DESCRIPTION_FUSION_HTML_SEARCH("descriptionFusionHtml.search", 1f),
  DESTINATAIRES_SEARCH("destinataire.search", 1f),
  DESTINATAIRES_SEARCH_WITH_STOP_WORDS("destinataire.searchwithstopwords", 1f),
  DOMAINES("domaines", 0f, false),
  DOMAINES_SEARCH("domaines.search", 1f),
  DOMAINES_SEARCH_WITH_STOP_WORDS("domaines.searchwithstopwords", 1f),
  DOSSIERS_LEGISLATIFS("dossiersLegislatifs", 0f, false),
  DOSSIERS_LEGISLATIFS_TITRE("dossiersLegislatifs.titre", 0f, false),
  DOSSIERS_LEGISLATIFS_DATE_DERNIERE_MODIF("dossiersLegislatifs.dateDerniereModification", 0f, false),
  DOSSIERS_LEGISLATIFS_ID("dossiersLegislatifs.id", 0f, false),
  ECLI("ecli", 0f, false),
  ECLI_SEARCH("ecli.search", 1f),
  ETAT("etat", 0f, false),
  FORMATION("formation", 0f, false),
  ID("id", 0f, false),
  ID_JURITEXT("idJuritext", 0f, false),
  IDELI_SEARCH("idEli.search", 0f),
  IDELIALIAS_SEARCH("idEliAlias.search", 0f),
  INFOS_COMPLEMENTAIRES("infosComplementaires", 1f),
  INFOS_COMPLEMENTAIRES_SEARCH("infosComplementaires.search", 1f),
  INFOS_COMPLEMENTAIRES_HTML("infosComplementairesHtml", 1f),
  INFOS_COMPLEMENTAIRES_HTML_SEARCH("infosComplementairesHtml.search", 1f),
  INFOS_RESTRUCTURATION_BRANCHE("infosRestructurationBranche", 1f),
  INFOS_RESTRUCTURATION_BRANCHE_SEARCH("infosRestructurationBranche.search", 1f),
  INFOS_RESTRUCTURATION_BRANCHE_HTML("infosRestructurationBrancheHtml", 1f),
  INFOS_RESTRUCTURATION_BRANCHE_HTML_SEARCH("infosRestructurationBrancheHtml.search", 1f),
  JURIDICTION("juridiction", 0f, false),
  JURIDICTION_SEARCH("juridiction.search", 0f, false),
  JURIDICTION_JUDICIAIRE("juridictionJudiciaire", 0f, false),
  LIENCITATION_DATE_PUBLI("lienCitations.datePubli", 0f, false),
  LIENCITATION_NATURE("lienCitations.natureText", 0f, false),
  LIENCITATION_NUM_ARTICLE("lienCitations.articleNum", 0f, false),
  LIENCITATION_NUM_TEXTE("lienCitations.numTexte", 0f, false),
  LIENCITATION_TITRE("lienCitations.textTitle", 0f, false),
  LIENCITATION_TITRE_SEARCH("lienCitations.textTitle.search", 5f, false),
  MAGIC_NULL("magicNull", false),
  MINISTERE_SEARCH("ministere.search", 1f, false),
  MINISTERE_DEPOSANT("ministeresDeposants", 0f, false),
  MINISTERE_DEPOSANT_SEARCH("ministeresDeposants.search", 1f),
  MINISTERE_DEPOSANT_SEARCH_WITH_STOP_WORDS("ministeresDeposants.searchwithstopwords", 1f),
  MOTS_CLES("motsCles", 0f, false),
  MOTS_CLES_SEARCH("motsCles.search", 1f),
  MOTS_CLES_SEARCH_WITH_STOP_WORDS("motsCles.searchwithstopwords", 1f),
  NATURE("nature", 0f, false),
  NATURE_JURIDICTION("natureJuridiction", 0f, false),
  NATURE_NUMERO("natureNumero", 0f, false),
  NATURE_SEARCH("nature.search", 1f, false),
  NOR("nor", 0f, false),
  NOR_SEARCH("nor.search", 5f),
  NOTA_SEARCH("nota", 1f),
  NOTAHTML("notaHtml", 1f),
  NOTAHTML_SEARCH("notaHtml.search", 1f),
  NOTICE_SEARCH("notice", 1f),
  NOTICE_HTML("noticeHtml", 1f, false),
  NUM("num", 0f, false),
  NUM_SEARCH("num.search", 178f),
  NUM_SEARCH_WITH_STOP_WORDS("num.searchwithstopwords", 178f),
  NUM_LOI_DEF("numLoiDef", 0f, false),
  NUM_LOI_DEF_SEARCH("numLoiDef.search", 1f, false),
  NUM_PARUTION("numParution", 0f, false),
  NUMERO("numero", 0f, false),
  NUMERO_SEARCH("numero.search", 1f),
  NUMERO_AFFAIRE("numeroAffaire", 0f, false),
  NUMERO_AFFAIRE_SEARCH("numeroAffaire.search", 20f, false),
  NUMERO_BO("numeroBo", 0f, false),
  NUMERO_BO_SEARCH("numeroBo.search", 1f),
  NUMERO_INTERNE("numeroInterne", 0f, false),
  NUMERO_INTERNE_SEARCH("numeroInterne.search", 1f),
  NUMERO_CERFA("numeroCerfa"),
  ORIGINE("origine", 0f, false),
  ORIGINE_PUBLI("originePubli", 0f, false),
  PARENT("parent", 0f, false),
  PATH("path", 0f, false),
  PATH_CID("pathCid", 0f, false),
  PATH_TITLE_SEARCH("pathTitle", 1.2f, false),
  PRECEDENT_JURISPRUDENTIEL_SEARCH("citationJp.search", 1f),
  CITATIONJP_HTML("citationJpHtml.search", 1f),
  CITATIONJP_HTML_SEARCH_WITH_STOP_WORDS("citationJpHtml.searchwithstopwords", 1f),
  CITATIONJP_HTML_SEARCH_HTML_WITH_STOP_WORDS("citationJpHtml.searchhtmlwithstopwords", 1f),
  PDC_ARBO("arbo", 1f),
  PDC_CHECKBOX_RESTREINDRE_ARRET("restreindreArretPlanClassement",0f, false),
  PDC_FEUILLE("feuille",0f, false),
  PDC_LIBELLE_ARBO("libelleArbo", 1f),
  PDC_LIBELLE_ARBO_AUTOCOMPLETION("libelleArbo.autocompletion", 1f),
  PDC_LIBELLE_ARBO_SEARCH("libelleArbo.search", 1f),
  PDC_LIBELLE_ARBO_NORMALIZER("libelleArbo.sortWithNormalizer", 1f),
  PDC_LIBELLE_NIVEAU("libelleNiveau", 1f),
  PDC_LIBELLE_NIVEAU_AUTOCOMPLETION("libelleNiveau.autocompletion", 1f),
  PDC_LIBELLE_NIVEAU_SEARCH("libelleNiveau.search", 1f),
  PDC_LIBELLE_NIVEAU_NORMALIZER("libelleNiveau.sortWithNormalizer", 1f),
  PDC_NIVEAU("niveau", 1f),
  PRESIDENT_SEARCH("president.search", 1f),
  PRESIDENT_SEARCH_WITH_STOP_WORDS("president.searchwithstopwords", 1f),
  PROVENANCE("provenance", 0f, false),
  PUBLICATION_RECUEIL("publicationRecueil", 0f, false),
  RAISON_SOCIALE("raisonSociale", 0f, false),
  RAISON_SOCIALE_AUTOCOMPLETION("raisonSociale.autocompletion", 0f, false),
  RAISON_SOCIALE_SEARCH("raisonSociale.search", 1f),
  RAISON_SOCIALE_SEARCH_WITH_STOP_WORDS("raisonSociale.searchwithstopwords", 1f),
  RAPPORTEUR("rapporteur", 0f, false),
  RAPPORTEUR_SEARCH("rapporteur.search", 1f),
  RAPPORTEUR_SEARCH_WITH_STOP_WORDS("rapporteur.searchwithstopwords", 1f),
  RAPPORTEUR_PUBLIC_SEARCH("commissaire.search", 1f),
  RAPPORTEUR_PUBLIC_SEARCH_WITH_STOP_WORDS("commissaire.searchwithstopwords", 1f),
  REF_PUBLI("referencePublicationJoBo", 0f, false),
  REF_PUBLI_SEARCH("referencePublicationJoBo.search", 1f),
  REF_PUBLI_SEARCH_WITH_STOP_WORDS("referencePublicationJoBo.searchwithstopwords", 1f),
  RELEVANT_DATE("relevantDate", 0f, false),
  RESUME_SEARCH("resume", 1f),
  RESUME_SEARCH_WITH_STOP_WORDS("resume.searchwithstopwords", 1f),
  SECTION_PARENT_CID("sectionParentCid", false),
  SECTION_PARENT_ID("sectionParentId", false),
  SECTION_PARENT_TITRE_SEARCH("sectionParentTitre", 1f),
  REMPLACE_SEARCH_WITH_STOP_WORDS("remplace.searchwithstopwords",1f),
  SIEGE_APPEL("siegeAppel", 0f, false),
  SIGNATAIRE_SEARCH("signataire.search", 1f),
  SIGNATAIRE_SEARCH_WITH_STOP_WORDS("signataire.searchwithstopwords", 1f),
  SIGNATAIRES_HTML("signatairesHtml", 1f),
  SIGNATAIRES_KALI_FAITA("signataireKali.faitA", 1f),
  SIGNATAIRES_KALI_PATRON("signataireKali.patron", 1f),
  SIGNATAIRES_KALI_SYNDIC("signataireKali.syndic", 1f),
  SIGNATAIRES_KALI_ADHESION("signataireKali.adhesion", 1f),
  SIGNATAIRES_KALI_DENONCIATION("signataireKali.denonciation", 1f),
  SIGNATAIRES_KALI_SIGNEXT("signataireKali.signExt", 1f),
  SIGNATAIRES_KALI_EXECUTION("signataireKali.execution", 1f),
  SIGNATAIRES_KALI_FAITA_SEARCH_WITH_STOP_WORDS("signataireKali.faitA.searchwithstopwords", 1f),
  SIGNATAIRES_KALI_PATRON_SEARCH_WITH_STOP_WORDS("signataireKali.patron.searchwithstopwords", 1f),
  SIGNATAIRES_KALI_SYNDIC_SEARCH_WITH_STOP_WORDS("signataireKali.syndic.searchwithstopwords", 1f),
  SIGNATAIRES_KALI_ADHESION_SEARCH_WITH_STOP_WORDS("signataireKali.adhesion.searchwithstopwords", 1f),
  SIGNATAIRES_KALI_DENONCIATION_SEARCH_WITH_STOP_WORDS("signataireKali.denonciation.searchwithstopwords", 1f),
  SIGNATAIRES_KALI_SIGNEXT_SEARCH_WITH_STOP_WORDS("signataireKali.signExt.searchwithstopwords", 1f),
  SIGNATAIRES_KALI_EXECUTION_SEARCH_WITH_STOP_WORDS("signataireKali.execution.searchwithstopwords", 1f),
  LEGI_SIGNATAIRE_SEARCH("signataires", 1f),
  SIRET("siret", 0f, false),
  SIRET_AUTOCOMPLETION("siret.autocompletion", 0f, false),
  SIRET_SEARCH("siret.search"),
  SIZE_TO_DISPLAY("sizeToDisplay", 0f, false),
  SOLUTION("solution"),
  SOMMAIRE_ABSTRATS_SEARCH("sommaire.abstrats", 1f),
  SOMMAIRE_ABSTRATS_SEARCH_WITH_STOP_WORDS("sommaire.abstrats.searchwithstopwords", 1f),
  SOMMAIRE_AUTRE_RESUME_SEARCH("sommaire.autreResume", 1f),
  SOMMAIRE_AUTRE_RESUME_SEARCH_WITH_STOP_WORDS("sommaire.autreResume.searchwithstopwords", 1f),
  SOMMAIRE_RESUME_PRINCIPAL_SEARCH("sommaire.resumePrincipal", 1f),
  SOMMAIRE_RESUME_PRINCIPAL_SEARCH_WITH_STOP_WORDS("sommaire.resumePrincipal.searchwithstopwords", 1f),
  SYNDICATS_LIBELLE("syndicats.libelle"),
  TEXT_TITLES("textTitles", false),
  TEXT_TITLE_DATE_DEBUT("textTitles.dateDebut", 0f, false),
  TEXT_TITLE_DATE_FIN("textTitles.dateFin", 0f, false),
  TEXT_TITLE_ID("textTitles.id", 0f, false),
  TEXT_TITLE_NATURE("textTitles.nature", 0f, false),
  TEXT_TITLE_TITRE_AUTOCOMPLETION("textTitles.titre.autocompletion", 0f, false),
  TEXT_TITLE_TITRE_LONG("textTitles.titreLong", 0f, false),
  TEXT_TITLE_TITRE_LONG_SEARCH("textTitles.titreLong.search", 20f),
  TEXT_TITLES_ETAT("textTitlesEtat", 0f, false),
  TEXT_TITLES_ETAT_SEARCH("textTitlesEtat.search", 1f, false),
  TEXT_TITLES_NATURE("textTitlesNature", 0f, false),
  TEXT_TITLES_NATURE_SEARCH("textTitlesNature.search", 1f, false),
  TEXT_TITLES_NOR("textTitlesNor", 0f, false),
  TEXT_TITLES_NOR_SEARCH("textTitlesNor.search", 5f, false),
  TEXT_TITLES_NOTA_SEARCH("textTitlesNota", 1f, false),
  TEXT_TITLES_NOTICE_SEARCH("textTitlesNotice", 1f, false),
  TEXT_TITLES_NUM_SEARCH("textTitlesNum", 50f, false),
  TEXT_TITLES_TITRE_LONG("textTitlesTitreLong", 0f, false),
  TEXT_TITLES_TITRE_LONG_SEARCH("textTitlesTitreLong.search", 20f, false),
  TEXT_TITLES_TRAVAUX_SEARCH("textTitlesTravaux", false),
  TEXT_TITLES_SIGNATAIRES_SEARCH("textTitlesSignataires", false),
  TEXT_TITLES_VISAS_SEARCH("textTitlesVisas", 1f, false),
  TEXTE_APPLIQUE_SEARCH("liens.title.search", 1f),
  TEXTE_APPLIQUE_SEARCH_WITH_STOP_WORDS("liens.title.searchwithstopwords",1f),

  TEXTE_ARTICLE_PATH_CID("textes.articles.pathCid", 0f, false),
  TEXTE_ARTICLE_PATH_TITLE("textes.articles.pathTitle", 0f, false),
  TEXTE_ARTICLE_PATH_TITLE_AUTOCOMPLETION("textes.articles.pathTitle.autocompletion", 0f, false),
  TEXTE_NATURE_NUMERO("textes.natureNumero", 0f, false),
  TEXTE_REF("textesReferences.texteReference", 0f, false),
  TEXTE_REF_SEARCH("textesReferences.texteReference.search", 1f),
  TEXTE_REF_SEARCH_WITH_STOP_WORDS("textesReferences.texteReference.searchwithstopwords", 1f),
  TEXTE_SEARCH("texte", 1f, false),
  TEXTE_HTML("texteHtml", false),
  THEMES_LIBELLE("themes.libelle", 0f, false),
  THEMES_LIBELLE_SEARCH("themes.libelle.search", 1f),
  THEMES_LIBELLE_SEARCH_WITH_STOP_WORDS("themes.libelle.searchwithstopwords", 1f),
  TITRAGES_KEY_ID("titragesKey.id", 1f),
  TITRE("titre", 0f, false),
  TITLE_SEARCH_WITH_STOP_WORDS("title.searchwithstopwords", 0f, false),
  TITREJO("titreJo", 0f, false),
  TITREJO_SEARCH_WITH_STOP_WORDS("titreJo.searchwithstopwords", 0f, false),
  TITRE_JURITEXT("titreJuritext", 0f, false),
  TITRE_SEARCH("titre.search", 1f),
  TITRE_SEARCH_WITH_STOP_WORDS("titre.searchwithstopwords", 1f),
  TITRE_LOI_DEF("titreLoiDef", 0f, false),
  TITRE_LONG("titreLong", 0f, false),
  TITRE_LONG_AUTOCOMPLETION("titreLong.autocompletion", 20f, false),
  TITRE_LONG_SEARCH("titreLong.search", 20f, false),
  TITRE_LONG_SEARCH_WITH_STOP_WORDS("titreLong.searchwithstopwords", 20f),
  TITRE_LONG_TEXTE("titreLongTexte", 20f, false),
  TITRE_TEXTE("titreTexte", 0f, false),
  TITRE_TEXTE_SEARCH("titreTexte.search", 1f),
  TITRE_TEXTE_SEARCH_WITH_STOP_WORDS("titreTexte.searchwithstopwords", 1f),
  TITRE_TM("context.titresTM.titre", 0f, false),
  TITRE_TM_SEARCH("context.titresTM.titre.search", 1.2f, false),
  TRAVAUX_SEARCH("travauxPreparatoires", 1f),
  TYPE("type", 0f, false),
  TYPE_DECISION("typeDecision", 0f, false),
  TYPE_DECISION_SEARCH("typeDecision.search", 1f, false),
  TYPE_PUBLICATION_BULLETIN("typePublicationBulletin", 0f, false),
  TYPESERVICE("typeService"),
  TYPEGOUV("typeGouv"),
  VISAS_SEARCH("visas", 1f),
  VISAS_HTML("visasHtml", false),
  FULL_SECTIONS_TITRE("fullSectionsTitre", 0f),
  UTILISATEUR_MINISTERE_DEPOSANT_SEARCH("utilisateurDeposantMinistere.search"),
  UTILISATEUR_MINISTERE_DEPOSANT_SEARCH_WITH_STOP_WORDS("utilisateurDeposantMinistere.searchwithstopwords");

  private final String esFieldName;
  private final boolean withPositionOffset;

  private Float weight;
  private static Map<String, EsField> valuesToField;

  /**
   * <code>withPositionOffset = true</code> par défaut
   */
  private EsField(String esFieldName) {
      this.esFieldName = esFieldName;
      this.weight = null;
      this.withPositionOffset = true;
  }

  private EsField(String esFieldName, boolean withPositionOffset) {
      this.esFieldName = esFieldName;
      this.weight = null;
      this.withPositionOffset = withPositionOffset;
  }

  /**
   * <code>withPositionOffset = true</code> par défaut
   */
  private EsField(String esFieldName, float weight) {
      this.esFieldName = esFieldName;
      this.weight = weight;
      this.withPositionOffset = true;
  }

  private EsField(String esFieldName, float weight, boolean withPositionOffset) {
      this.esFieldName = esFieldName;
      this.weight = weight;
      this.withPositionOffset = withPositionOffset;
  }

  public static EsField fromEsFieldName(String esFieldName) {
      if (valuesToField == null) {
        initValues();
      }
      return valuesToField.getOrDefault(esFieldName, MAGIC_NULL);
  }

  private static synchronized void initValues() {
      valuesToField = new HashMap<>();
      for (EsField field : EsField.values()) {
        valuesToField.put(field.getEsFieldName(), field);
      }
  }

  public String getEsFieldName() {
      return esFieldName;
  }

  public String getEsFieldName(NestedField nestedField) {
      if (nestedField == null) {
        return getEsFieldName();
      }
      return joining(nestedField.getValue(), esFieldName);
  }

  private String joining(String nested, String esFieldName) {
      return Stream.of(nested, esFieldName).filter(StringUtils::isNotEmpty)
            .collect(Collectors.joining("."));
  }

  public float getWeight() {
      if (weight == null) {
        weight = BoostConfiguration.getWeight(this.name());
      }
      return weight;
  }

  /**
   * @return <code>true</code> si le mapping du champ est fait avec
   *         <code>"term_vector": "with_positions_offsets"</code>, permettant l'utilisation du fast
   *         vector highlighter
   */
  public boolean withPositionOffset() {
      return withPositionOffset;
  }

  /**
   * Crée une map contenant le nom du champ en clé et le poids de boost en valeur avec la liste de
   * définition de champs Elasticsearch fournit
   *
   * @param esFields
   * @return
   */
  public static Map<String, Float> createMapWithEsFieldsAndBoost(EsField... esFields) {
      Map<String, Float> mapOfEsFields = new HashMap<>();
      for (EsField esField : esFields) {
        mapOfEsFields.put(esField.getEsFieldName(), esField.getWeight());
      }
      return mapOfEsFields;
  }

}
