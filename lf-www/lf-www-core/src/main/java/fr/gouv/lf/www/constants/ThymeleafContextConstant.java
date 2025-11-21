package fr.gouv.lf.www.constants;

import fr.gouv.lf.commons.core.enums.facet.*;
import fr.gouv.lf.commons.core.search.enums.GroupOperator;
import fr.gouv.lf.commons.core.search.enums.RuleType;
import fr.gouv.lf.commons.core.search.enums.TargetType;
import fr.gouv.lf.www.shared.dto.SearchBase;
import fr.gouv.lf.www.shared.dto.SearchConfig;

/**
 * Définit les variables de contexte globales utilisées spécifiquement dans les templates Thymeleaf,
 * et gère directement la récupération de leur valeur si elles proviennent d'Enums ou de constantes statiques.
 */
public enum ThymeleafContextConstant {

  TARGET_TYPES("targetTypes",TargetType.values()),
  SEARCH_BASES("searchBases", SearchBase.values()),
  SEARCH_CONFIGS("searchConfigs", SearchConfig.values()),
  RULE_TYPES("ruleTypes", RuleType.values()),

  // Entrées pour Acco Facets :
  ACCO_FACET_ACTIVITE_PRINCIPALE_NAME("accoFacetActivitePrincipaleName", AccoFacet.ACTIVITE_PRINCIPALE.getName()),
  ACCO_FACET_CODE_APE_NAME("accoFacetCodeApeName", AccoFacet.CODE_APE.getName()),
  ACCO_FACET_CODE_POSTAL_NAME("accoFacetCodePostalName", AccoFacet.CODE_POSTAL.getName()),
  ACCO_FACET_DATE_DIFFUSION_NAME("accoFacetDateDiffusionName", AccoFacet.DATE_DIFFUSION.getName()),
  ACCO_FACET_DATE_SIGNATURE_NAME("accoFacetDateSignatureName", AccoFacet.DATE_SIGNATURE.getName()),
  ACCO_FACET_IDCC_NAME("accoFacetIdccName", AccoFacet.IDCC.getName()),
  ACCO_FACET_SIGNATAIRE_NAME("accoFacetSignataireName", AccoFacet.SIGNATAIRE.getName()),
  ACCO_FACET_SIRET_NAME("accoFacetSiretName", AccoFacet.SIRET_RAISON_SOCIALE.getName()), // Attention ici, ta clé est SIRET_RAISON_SOCIALE
  ACCO_FACET_THEME_NAME("accoFacetThemeName", AccoFacet.THEME.getName()),
  ACCO_FACET_VILLE_NAME("accoFacetVilleName", AccoFacet.VILLE.getName()),
  ALL_FACETS_FOND_NAME("allFacetsFondName", AllFacet.FOND.getName()),

  // Entrées pour Cetat Facets :
  CETAT_FACET_DATE_DECISION_NAME("cetatFacetDateDecisionName", CetatFacet.DATE_DECISION.getName()),
  CETAT_FACET_DATE_VERSEMENT_NAME("cetatFacetDateVersementName", CetatFacet.DATE_VERSEMENT.getName()),
  CETAT_FACET_ECLI_NAME("cetatFacetEcliName", CetatFacet.ECLI.getName()),
  CETAT_FACET_JURIDICTION_NATURE_NAME("cetatFacetJuridictionNatureName", CetatFacet.JURIDICTION_NATURE.getName()),
  CETAT_FACET_NUMERO_DECISION_NAME("cetatFacetNumeroDecisionName", CetatFacet.NUMERO_DECISION.getName()),
  CETAT_FACET_PDC_CHECKBOX_RESTREINDRE_ARRET_NAME("cetatFacetPdcCheckboxRestreindreArretName", CetatFacet.PDC_CHECKBOX_RESTREINDRE_ARRET.getName()),
  CETAT_FACET_PDC_SEARCH_ARBRO_NAME("cetatFacetPdcSearchArbroName", CetatFacet.PDC_SEARCH_IN_ARBRO.getName()),
  CETAT_FACET_PDC_SEARCH_ARBRO_BY_ID_NAME("cetatFacetPdcSearchArbroByIdName", CetatFacet.PDC_SEARCH_IN_ARBRO_BY_ID.getName()),
  CETAT_FACET_PLAN_CLASSEMENT_NAME("cetatFacetPlanClassementName", CetatFacet.PLAN_DE_CLASSEMENT.getName()),
  CETAT_FACET_PUBLICATION_RECUEIL_NAME("cetatFacetPublicationRecueilName", CetatFacet.PUBLICATION_RECUEIL.getName()),

  // Entrées pour Circ Facets :
  CIRC_FACET_DATE_MEA_NAME("circFacetDateMeaName",CircFacet.DATE_MEA.getName()),
  CIRC_FACET_DATE_MEL_NAME("circFacetDateMelName", CircFacet.DATE_MEL.getName()),
  CIRC_FACET_DATE_SIGNATURE_NAME("circFacetDateSignatureName", CircFacet.DATE_SIGNATURE.getName()),
  CIRC_FACET_DOMAINE_NAME("circFacetDomaineName", CircFacet.DOMAINE.getName()),
  CIRC_FACET_MIN_CONCERNE_NAME("circFacetMinConcerneName", CircFacet.MIN_CONCERNE.getName()),
  CIRC_FACET_MIN_DEPOSANT_NAME("circFacetMinDeposantName", CircFacet.MIN_DEPOSANT.getName()),
  CIRC_FACET_MOTS_CLEFS_NAME("circFacetMotsClefsName", CircFacet.MOTS_CLEFS.getName()),
  CIRC_FACET_NOR_NAME("circFacetNorName", CircFacet.NOR.getName()),
  CIRC_FACET_NUMERO_INTERNE_NAME("circFacetNumeroInterneName", CircFacet.NUMERO_INTERNE.getName()),
  CIRC_FACET_OPPOSABILITE_NAME("circFacetOpposabiliteName", CircFacet.OPPOSABILITE.getName()),
  CIRC_FACET_REF_PUBLI_NAME("circFacetRefPubliName", CircFacet.REF_PUBLI.getName()),

  // Entrées pour cnil Facets :
  CNIL_FACET_DATE_DELIB_NAME("cnilFacetDateDelibName", CnilFacet.DATE_DELIB.getName()),
  CNIL_FACET_NATURE_DELIB_NAME("cnilFacetNatureDelibName", CnilFacet.NATURE_DELIB.getName()),
  CNIL_FACET_NOR_NAME("cnilFacetNorName", CnilFacet.NOR.getName()),
  CNIL_FACET_NUM_DELIB_NAME("cnilFacetNumDelibName", CnilFacet.NUMERO_DELIB.getName()),
  CNIL_FACET_TYPE_NAME("cnilFacetTypeName", CnilFacet.TYPE.getName()),

  // Entrées pour code Facets :
  CODE_FACET_ARTICLE_LEGAL_STATUS_NAME("codeFacetArticleLegalStatusName", CodeFacet.ARTICLE_LEGAL_STATUS.getName()),
  CODE_FACET_DATE_VERSION_NAME("codeFacetDateVersionName", CodeFacet.DATE_VERSION.getName()),
  CODE_FACET_NUM_ARTICLE_NAME("codeFacetNumArticleName", CodeFacet.NUM_ARTICLE.getName()),
  CODE_FACET_TEXT_NOM_CODE_NAME("codeFacetTextNomCodeName", CodeFacet.TEXT_NOM_CODE.getName()),
  CODE_FACET_TEXT_LEGAL_STATUS_NAME("codeFacetTextLegalStatusName", CodeFacet.TEXT_LEGAL_STATUS.getName()),

  // Entrées pour constit Facets :
  CONSTIT_FACET_DATE_DECISION_NAME("constitFacetDateDecisionName", ConstitFacet.DATE_DECISION.getName()),
  CONSTIT_FACET_DATE_LOI_NAME("constitFacetDateLoiName", ConstitFacet.DATE_LOI.getName()),
  CONSTIT_FACET_NATURE_AUTRE_NAME("constitFacetNatureAutreName", ConstitFacet.NATURE_AUTRE.getName()),
  CONSTIT_FACET_NATURE_CONSTIT_NAME("constitFacetNatureConstitName", ConstitFacet.NATURE_CONSTIT.getName()),
  CONSTIT_FACET_NATURE_ELCT_NAME("constitFacetNatureElctName", ConstitFacet.NATURE_ELCT.getName()),
  CONSTIT_FACET_NATURE_NORME_AUTRE_NAME("constitFacetNatureNormeAutreName", ConstitFacet.NATURE_NORME_AUTRE.getName()),
  CONSTIT_FACET_NOR_NAME("constitFacetNorName", ConstitFacet.NOR.getName()),
  CONSTIT_FACET_NUMERO_DECISION_NAME("constitFacetNumeroDecisionName", ConstitFacet.NUMERO_DECISION.getName()),
  CONSTIT_FACET_NUM_LOI_NAME("constitFacetNumLoiName", ConstitFacet.NUM_LOI.getName()),
  CONSTIT_FACET_SOLUTION_AUTRE_NAME("constitFacetSolutionAutreName", ConstitFacet.SOLUTION_AUTRE.getName()),
  CONSTIT_FACET_SOLUTION_CONSTIT_NAME("constitFacetSolutionConstitName", ConstitFacet.SOLUTION_CONSTIT.getName()),
  CONSTIT_FACET_SOLUTION_ELCT_NAME("constitFacetSolutionElctName", ConstitFacet.SOLUTION_ELECT.getName()),
  CONSTIT_FACET_TITRE_DEFEREE_NAME("constitFacetTitreDefereeName", ConstitFacet.TITRE_DEFEREE.getName()),

  // Entrées pour jorf Facets :
  JORF_FACET_DATE_PUBLICATION_NAME("jorfFacetDatePublicationName", JorfFacet.DATE_PUBLICATION.getName()),
  JORF_FACET_DATE_SIGNATURE_NAME("jorfFacetDateSignatureName", JorfFacet.DATE_SIGNATURE.getName()),
  JORF_FACET_DECORATION_NAME("jorfFacetDecorationName", JorfFacet.DECORATION.getName()),
  JORF_FACET_DELEGATION_NAME("jorfFacetDelegationName", JorfFacet.DELEGATION.getName()),
  JORF_FACET_EMETTEUR_NAME("jorfFacetEmetteurName", JorfFacet.EMETTEUR.getName()),
  JORF_FACET_MINISTERE_NAME("jorfFacetMinistereName", JorfFacet.MINISTERE.getName()),
  JORF_FACET_NATURE_NAME("jorfFacetNatureName", JorfFacet.NATURE.getName()),
  JORF_FACET_NOR_NAME("jorfFacetNorName", JorfFacet.NOR.getName()),
  JORF_FACET_NUM_ARTICLE_NAME("jorfFacetNumArticleName", JorfFacet.NUM_ARTICLE.getName()),
  JORF_FACET_NUM_TEXTE_NAME("jorfFacetNumTexteName", JorfFacet.NUM_TEXTE.getName()),

  // Entrées pour jufi Facets :
  JUFI_FACET_DATE_DECISION_NAME("jufiFacetDateDecisionName", JufiFacet.DATE_DECISION.getName()),
  JUFI_FACET_JURIDICTION_NATURE_NAME("jufiFacetJuridictionNatureName", JufiFacet.JURIDICTION_NATURE.getName()),
  JUFI_FACET_NUMERO_DECISION_NAME("jufiFacetNumeroDecisionName", JufiFacet.NUMERO_DECISION.getName()),
  JUFI_FACET_PUBLICATION_RECUEIL_NAME("jufiFacetPublicationRecueilName", JufiFacet.PUBLICATION_RECUEIL.getName()),

  // Entrées pour juri Facets :
  JURI_FACET_ANNEE_BULLETIN_NAME("juriFacetAnneeBulletinName", JuriFacet.ANNEE_BULLETIN.getName()),
  JURI_FACET_APPEL_SIEGE_APPEL_NAME("juriFacetAppelSiegeAppelName", JuriFacet.APPEL_SIEGE_APPEL.getName()),
  JURI_FACET_CASSATION_DECISION_ATTAQUEE_NAME("juriFacetCassationDecisionAttaqueeName", JuriFacet.CASSATION_DECISION_ATTAQUEE.getName()),
  JURI_FACET_CASSATION_FORMATION_NAME("juriFacetCassationFormationName", JuriFacet.CASSATION_FORMATION.getName()),
  JURI_FACET_CASSATION_NATURE_DECISION_NAME("juriFacetCassationNatureDecisionName", JuriFacet.CASSATION_NATURE_DECISION.getName()),
  JURI_FACET_CASSATION_TYPE_PUBLICATION_NAME("juriFacetCassationTypePublicationName", JuriFacet.CASSATION_TYPE_PUBLICATION_BULLETIN.getName()),
  JURI_FACET_DATE_DECISION_NAME("juriFacetDateDecisionName", JuriFacet.DATE_DECISION.getName()),
  JURI_FACET_DATE_DECISION_ATTAQUEE_NAME("juriFacetDateDecisionAttaqueeName", JuriFacet.DATE_DECISION_ATTAQUEE.getName()),
  JURI_FACET_ECLI_NAME("juriFacetEcliName", JuriFacet.ECLI.getName()),
  JURI_FACET_JURIDICTION_JUDICIAIRE_NAME("juriFacetJuridictionJudiciaireName", JuriFacet.JURIDICTION_JUDICIAIRE.getName()),
  JURI_FACET_LIEU_DECISION_NAME("juriFacetLieuDecisionName", JuriFacet.LIEU_DECISION.getName()),
  JURI_FACET_NUM_AFFAIRE_NAME("juriFacetNumAffaireName", JuriFacet.NUM_AFFAIRE.getName()),
  JURI_FACET_NUM_BULLETIN_NAME("juriFacetNumBulletinName", JuriFacet.NUM_BULLETIN.getName()),
  JURI_FACET_PDC_CHECKBOX_RESTREINDRE_ARRET_NAME("juriFacetPdcCheckboxRestreindreArretName", JuriFacet.PDC_CHECKBOX_RESTREINDRE_ARRET.getName()),
  JURI_FACET_PDC_SEARCH_ARBRO_NAME("juriFacetPdcSearchArbroName", JuriFacet.PDC_SEARCH_IN_ARBRO.getName()),
  JURI_FACET_PDC_SEARCH_ARBRO_BY_ID_NAME("juriFacetPdcSearchArbroByIdName", JuriFacet.PDC_SEARCH_IN_ARBRO_BY_ID.getName()),
  JURI_FACET_PLAN_CLASSEMENT_NAME("juriFacetPlanClassementName", JuriFacet.PLAN_DE_CLASSEMENT.getName()),
  JURI_FACET_PREMIER_DEGRE_SIEGE_NAME("juriFacetPremierDegreSiegeName", JuriFacet.PREMIER_DEGRE_SIEGE.getName()),
  JURI_FACET_PREMIER_DEGRE_TYPE_JURIDICTION_NAME("juriFacetPremierDegreTypeJuridictionName", JuriFacet.PREMIER_DEGRE_TYPE_JURIDICTION.getName()),

  // Entrées pour kali Facets :
  KALI_FACET_ACTIVITE_NAME("kaliFacetActiviteName", KaliFacet.ACTIVITE.getName()),
  KALI_FACET_ARTICLE_LEGAL_STATUS_NAME("kaliFacetArticleLegalStatusName", KaliFacet.ARTICLE_LEGAL_STATUS.getName()),
  KALI_FACET_ARTICLE_NUMERO_NAME("kaliFacetArticleNumeroName", KaliFacet.ARTICLE_NUMERO.getName()),
  KALI_FACET_ARTICLE_QUESTION_USUELLE_NAME("kaliFacetArticleQuestionUsuelleName", KaliFacet.ARTICLE_QUESTION_USUELLE.getName()),
  KALI_FACET_CODE_NAF_APE_NAME("kaliFacetCodeNafApeName", KaliFacet.CODE_NAF_OU_APE.getName()),
  KALI_FACET_DATE_PUBLICATION_NAME("kaliFacetDatePublicationName", KaliFacet.DATE_PUBLICATION.getName()),
  KALI_FACET_DATE_PUBLI_TEXTE_CITE_NAME("kaliFacetDatePubliTexteCiteName", KaliFacet.DATE_PUBLI_TEXTE_CITE.getName()),
  KALI_FACET_DATE_SIGNATURE_NAME("kaliFacetDateSignatureName", KaliFacet.DATE_SIGNATURE.getName()),
  KALI_FACET_IDCC_NAME("kaliFacetIdccName", KaliFacet.IDCC.getName()),
  KALI_FACET_LEGAL_STATUS_NAME("kaliFacetLegalStatusName", KaliFacet.LEGAL_STATUS.getName()),
  KALI_FACET_NATURE_TEXTE_CITE_NAME("kaliFacetNatureTexteCiteName", KaliFacet.NATURE_TEXTE_CITE.getName()),
  KALI_FACET_NOM_CODE_CITE_NAME("kaliFacetNomCodeCiteName", KaliFacet.NOM_CODE_CITE.getName()),
  KALI_FACET_NOR_NAME("kaliFacetNorName", KaliFacet.NOR.getName()),
  KALI_FACET_NUMERO_BO_NAME("kaliFacetNumeroBoName", KaliFacet.NUMERO_BO.getName()),
  KALI_FACET_NUM_ARTICLE_CODE_CITE_NAME("kaliFacetNumArticleCodeCiteName", KaliFacet.NUM_ARTICLE_CODE_CITE.getName()),
  KALI_FACET_NUM_TEXTE_CITE_NAME("kaliFacetNumTexteCiteName", KaliFacet.NUM_TEXTE_CITE.getName()),
  KALI_FACET_TEXTE_BASE_NAME("kaliFacetTexteBaseName", KaliFacet.TEXTE_BASE.getName()),

  // Entrées pour law decree Facets :
  LAW_DECREE_FACET_ARTICLE_LEGAL_STATUS_NAME("lawDecreeFacetArticleLegalStatusName", LawDecreeFacet.ARTICLE_LEGAL_STATUS.getName()),
  LAW_DECREE_FACET_DATE_PUBLICATION_NAME("lawDecreeFacetDatePublicationName", LawDecreeFacet.DATE_PUBLICATION.getName()),
  LAW_DECREE_FACET_DATE_SIGNATURE_NAME("lawDecreeFacetDateSignatureName", LawDecreeFacet.DATE_SIGNATURE.getName()),
  LAW_DECREE_FACET_DATE_VERSION_NAME("lawDecreeFacetDateVersionName", LawDecreeFacet.DATE_VERSION.getName()),
  LAW_DECREE_FACET_NATURE_NAME("lawDecreeFacetNatureName", LawDecreeFacet.NATURE.getName()),
  LAW_DECREE_FACET_NOR_NAME("lawDecreeFacetNorName", LawDecreeFacet.NOR.getName()),
  LAW_DECREE_FACET_NUM_ARTICLE_NAME("lawDecreeFacetNumArticleName", LawDecreeFacet.NUM_ARTICLE.getName()),
  LAW_DECREE_FACET_NUM_TEXTE_NAME("lawDecreeFacetNumTexteName", LawDecreeFacet.NUM_TEXTE.getName()),
  LAW_DECREE_FACET_TEXT_LEGAL_STATUS_NAME("lawDecreeFacetTextLegalStatusName", LawDecreeFacet.TEXT_LEGAL_STATUS.getName()),
  LAW_DECREE_FACET_TEXT_NATURE_NAME("lawDecreeFacetTextNatureName", LawDecreeFacet.TEXT_NATURE.getName()),

  // Entrées pour Bocc Facets:
  LIST_BOCC_FACET_INTERVAL_PUBLICATION_NAME("listBoccFacetIntervalPublicationName", ListBoccFacet.INTERVAL_PUBLICATION.getName()),

  // Entrées pour BODMR Facets:
  LIST_BODMR_FACET_YEARS_NAME("listBodmrFacetYearsName", ListBodmrFacet.YEARS.getName()),

  // Entrées pour Convention Facets:
  LIST_CONVENTION_FACET_LEGAL_STATUS_NAME("listConventionFacetLegalStatusName", ListConventionsFacet.LEGAL_STATUS.getName()),
  LIST_CONVENTION_FACET_TEXT_BASE_NAME("listConventionFacetTextBaseName", ListConventionsFacet.TEXTE_BASE.getName()),

  // Entrées pour Debat Parlementaires Facets:
  LIST_DEBATS_PARLEMENTAIRES_FACET_DATE_PUBLICATION_NAME("listDebatsParlementairesFacetDatePublicationName", ListDebatsParlementairesFacet.DATE_PUBLICATION.getName()),
  LIST_DEBATS_PARLEMENTAIRES_FACET_TYPE_PUBLICATION_NAME("listDebatsParlementairesFacetTypePublicationName", ListDebatsParlementairesFacet.TYPE_DE_PUBLICATION.getName()),

  // Entrées pour Documents Administratifs Facets:
  LIST_DOCS_ADMINS_FACET_YEARS_NAME("listDocsAdminsFacetYearsName", ListDocsAdminsFacet.YEARS.getName()),

  // Entrées pour Question Ecrite Parlementaire Facets:
  LIST_QUESTION_ECRITE_PARLEMENTAIRE_FACET_DATE_PUBLICATION_NAME("listQuestionEcriteParlementaireFacetDatePublicationName", ListQuestionEcriteParlementaireFacet.DATE_PUBLICATION.getName()),
  LIST_QUESTION_ECRITE_PARLEMENTAIRE_FACET_TYPE_PARLEMENT_NAME("listQuestionEcriteParlementaireFacetTypeParlementName", ListQuestionEcriteParlementaireFacet.TYPE_PARLEMENT.getName()),

  RULE_TYPE_ALL("RuleTypeAll", RuleType.ALL),
  GROUP_OPERATOR_AND("GroupOperatorAnd", GroupOperator.AND),
  GROUP_OPERATOR_OR("GroupOperatorOr", GroupOperator.OR);

  private final String keyName;
  private final Object value;

  ThymeleafContextConstant(String keyName, Object value) {
    this.keyName = keyName;
    this.value = value;
  }

  public String getKeyName() {
    return keyName;
  }

  public Object getValue() {
    return value;
  }
}
