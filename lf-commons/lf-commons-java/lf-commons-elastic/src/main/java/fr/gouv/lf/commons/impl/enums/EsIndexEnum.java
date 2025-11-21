package fr.gouv.lf.commons.impl.enums;

import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.enums.intf.IEsIndexEnum;

/**
 * Liste des index "Legifrance"
 *
 * @author gsimonet
 *
 */
public enum EsIndexEnum implements IEsIndexEnum {

  // @formatter:off
  /**
   * Index stable : pour la recherche
   */
  DATA("data_current"),
  /**
   * Index de test : pour l'indexation des données
   */
//   DATA_NEXT("data_next"),

  DATA_NEXT_LEGI("data_next_legi"),
  DATA_NEXT_JORF("data_next_jorf"),
  DATA_NEXT_KALI_CONT("data_next_kali_cont"),
  DATA_NEXT_KALI_TEXT("data_next_kali_text"),
  DATA_NEXT_JURI("data_next_juri"),
  DATA_NEXT_CNIL("data_next_cnil"),
  DATA_NEXT_LEGI_COMPUTED("data_next_legi_computed"),
  DATA_NEXT_JORF_COMPUTED("data_next_jorf_computed"),
  DATA_NEXT_TEXT_ARTI("data_next_text_arti"),
  DATA_NEXT_TEXT_ONLY_COMPUTED("data_next_text_only_computed"),
  DATA_NEXT_CHRONO_LEGI("data_next_chrono_legi"),
  DATA_NEXT_CHRONO_KALI("data_next_chrono_kali"),
  DATA_NEXT_ARTICLE("data_next_article"),
  DATA_NEXT_ARTICLE_COMPUTED("data_next_article_computed"),
  DATA_NEXT_SECTION("data_next_section"),
  DATA_NEXT_JORF_CONT("data_next_jorf_cont"),
  DATA_NEXT_PDF_METADATA("data_next_pdf_metadata"),
  DATA_NEXT_ACCORD("data_next_accord"),
  DATA_NEXT_CIRCULAIRE("data_next_circulaire"),
  DATA_NEXT_DEBAT("data_next_debat"),
  DATA_NEXT_QUESTION_REPONSE("data_next_question_reponse"),
  DATA_NEXT_USER("data_next_user"),
  DATA_NEXT_DOSSIER_LEGISLATIF("data_next_dossier_legislatif"),
  DATA_NEXT_SPECIFICITES_INJECTION("data_next_specificites_injection"),
  DATA_NEXT_SPECIFICITES_IGNORE("data_next_specificites_ignore"),
  DATA_NEXT_NOTIFICATION("data_next_notification"),
  DATA_NEXT_DOCUMENT_ADMINISTRATIF("data_next_document_administratif"),
  DATA_NEXT_DEREFERENCEMENT("data_next_dereferencement"),
  DATA_NEXT_SOMMAIRE("data_next_sommaire"),
  DATA_NEXT_QUESTIONS_ECRITES("data_next_questions_ecrites"),
  DATA_NEXT_BOCC("data_next_bocc"),
  DATA_NEXT_BODMR("data_next_bodmr"),
  DATA_NOMENCLATURE_CETA("data_next_nomenclature_ceta"),
  DATA_NOMENCLATURE_JURI("data_next_nomenclature_juri"),
  DATA_LIEN_SP("data_next_lien_sp"),

  INDEXES_METADATA("indexes_metadata"),

  /**
   * Configuration pour création automatique de l'index data
   */
  CREATE_NEW_INDEX_DATA_LEGI("data_legi_" + LegifranceDateUtils.getCurrentDate(LegifranceDateUtils.INDEX_FORMAT)),
  CREATE_NEW_INDEX_DATA_JORF("data_jorf_" + LegifranceDateUtils.getCurrentDate(LegifranceDateUtils.INDEX_FORMAT)),
  CREATE_NEW_INDEX_DATA_KALI_CONT("data_kali_cont_" + LegifranceDateUtils.getCurrentDate(LegifranceDateUtils.INDEX_FORMAT)),
  CREATE_NEW_INDEX_DATA_KALI_TEXT("data_kali_text_" + LegifranceDateUtils.getCurrentDate(LegifranceDateUtils.INDEX_FORMAT)),
  CREATE_NEW_INDEX_DATA_JURI("data_juri_" + LegifranceDateUtils.getCurrentDate(LegifranceDateUtils.INDEX_FORMAT)),
  CREATE_NEW_INDEX_DATA_CNIL("data_cnil_" + LegifranceDateUtils.getCurrentDate(LegifranceDateUtils.INDEX_FORMAT)),
  CREATE_NEW_INDEX_DATA_LEGI_COMPUTED("data_legi_computed_" + LegifranceDateUtils.getCurrentDate(LegifranceDateUtils.INDEX_FORMAT)),
  CREATE_NEW_INDEX_DATA_JORF_COMPUTED("data_jorf_computed_" + LegifranceDateUtils.getCurrentDate(LegifranceDateUtils.INDEX_FORMAT)),
  CREATE_NEW_INDEX_DATA_TEXT_ARTI("data_text_arti_" + LegifranceDateUtils.getCurrentDate(LegifranceDateUtils.INDEX_FORMAT)),
  CREATE_NEW_INDEX_DATA_CHRONO_LEGI("data_chrono_legi_" + LegifranceDateUtils.getCurrentDate(LegifranceDateUtils.INDEX_FORMAT)),
  CREATE_NEW_INDEX_DATA_ARTICLE("data_article_" + LegifranceDateUtils.getCurrentDate(LegifranceDateUtils.INDEX_FORMAT)),
  CREATE_NEW_INDEX_DATA_SECTION("data_section_" + LegifranceDateUtils.getCurrentDate(LegifranceDateUtils.INDEX_FORMAT)),
  CREATE_NEW_INDEX_DATA_JORF_CONT("data_jorf_cont_" + LegifranceDateUtils.getCurrentDate(LegifranceDateUtils.INDEX_FORMAT)),
  CREATE_NEW_INDEX_DATA_JO_PATR("data_pdf_metadata_" + LegifranceDateUtils.getCurrentDate(LegifranceDateUtils.INDEX_FORMAT)),
  CREATE_NEW_INDEX_DATA_ACCORD("data_accord_" + LegifranceDateUtils.getCurrentDate(LegifranceDateUtils.INDEX_FORMAT)),
  CREATE_NEW_INDEX_DATA_CIRCULAIRE("data_circulaire_" + LegifranceDateUtils.getCurrentDate(LegifranceDateUtils.INDEX_FORMAT)),
  CREATE_NEW_INDEX_DATA_DEBAT("data_debat_" + LegifranceDateUtils.getCurrentDate(LegifranceDateUtils.INDEX_FORMAT)),
  CREATE_NEW_INDEX_DATA_QUESTION_REPONSE("data_question_reponse_" + LegifranceDateUtils.getCurrentDate(LegifranceDateUtils.INDEX_FORMAT)),
  CREATE_NEW_INDEX_DATA_USER("data_user_" + LegifranceDateUtils.getCurrentDate(LegifranceDateUtils.INDEX_FORMAT)),
  CREATE_NEW_INDEX_DATA_DOSSIER_LEGISLATIF("data_dossier_legislatif_" + LegifranceDateUtils.getCurrentDate(LegifranceDateUtils.INDEX_FORMAT)),
  CREATE_NEW_INDEX_DATA_SPECIFICITES_INJECTION("data_specificites_injection_" + LegifranceDateUtils.getCurrentDate(LegifranceDateUtils.INDEX_FORMAT)),
  CREATE_NEW_INDEX_DATA_SPECIFICITES_IGNORE("data_specificites_ignore_" + LegifranceDateUtils.getCurrentDate(LegifranceDateUtils.INDEX_FORMAT)),
  CREATE_NEW_INDEX_DATA_NOTIFICATION("data_notification_" + LegifranceDateUtils.getCurrentDate(LegifranceDateUtils.INDEX_FORMAT)),
  CREATE_NEW_INDEX_DATA_DOCUMENT_ADMINISTRATIF("data_document_administratif_" + LegifranceDateUtils.getCurrentDate(LegifranceDateUtils.INDEX_FORMAT)),
  CREATE_NEW_INDEX_DATA_SOMMAIRE("data_sommaire_" + LegifranceDateUtils.getCurrentDate(LegifranceDateUtils.INDEX_FORMAT)),
  CREATE_NEW_INDEX_DATA_QUESTIONS_ECRITES("data_questions_ecrites" + LegifranceDateUtils.getCurrentDate(LegifranceDateUtils.INDEX_FORMAT)),
  CREATE_NEW_INDEX_DATA_BOCC("data_bocc_" + LegifranceDateUtils.getCurrentDate(LegifranceDateUtils.INDEX_FORMAT)),
  CREATE_NEW_INDEX_DATA_BODMR("data_bodmr_" + LegifranceDateUtils.getCurrentDate(LegifranceDateUtils.INDEX_FORMAT)),
  CREATE_NEW_INDEX_DATA_NOMENCLATURE_CETA("data_nomenclature_ceta_" + LegifranceDateUtils.getCurrentDate(LegifranceDateUtils.INDEX_FORMAT)),
  CREATE_NEW_INDEX_DATA_NOMENCLATURE_JURI("data_nomenclature_juri_" + LegifranceDateUtils.getCurrentDate(LegifranceDateUtils.INDEX_FORMAT)),
  CREATE_NEW_INDEX_DATA_LIEN_SP("data_lien_sp_" + LegifranceDateUtils.getCurrentDate(LegifranceDateUtils.INDEX_FORMAT)),
  CREATE_NEW_INDEX_INDEXES_METADATA("indexes_metadata_" + LegifranceDateUtils.getCurrentDate(LegifranceDateUtils.INDEX_FORMAT)),
  ;
  // @formatter:on

  private String name;

  private EsIndexEnum(String name) {
      this.name = name;
  }

  @Override
  public String getName() {
      return name;
  }

  public String getShortName() {
    return name.replace("data_", "").replace("next_", "");
  }

}
