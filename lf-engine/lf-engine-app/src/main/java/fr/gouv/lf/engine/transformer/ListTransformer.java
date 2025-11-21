package fr.gouv.lf.engine.transformer;

import co.elastic.clients.elasticsearch.core.search.Hit;
import co.elastic.clients.json.JsonData;
import com.google.common.base.Function;
import com.google.common.base.Supplier;
import fr.gouv.lf.commons.core.enums.DebatTypePublication;
import fr.gouv.lf.commons.impl.model.debat.Debat;
import fr.gouv.lf.commons.impl.model.dl.Dossier;
import fr.gouv.lf.commons.impl.model.dl.DossierLegislatif;
import fr.gouv.lf.commons.impl.model.dl.Legislature;
import fr.gouv.lf.commons.impl.model.questionsecrites.EsQuestionsEcritesParlementaires;
import fr.gouv.lf.commons.impl.model.texte.FlatTexte;
import fr.gouv.lf.engine.api.model.response.list.*;
import fr.gouv.lf.engine.util.ElasticsearchFieldsConversionsUtils;
import fr.gouv.lf.engine.util.TransformUtils;
import fr.gouv.lf.search.enums.EsField;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

public class ListTransformer {

  private static final Logger LOGGER = LoggerFactory.getLogger(ListTransformer.class);

  private ListTransformer() {

  }

  public static CodeListResult transformCode(Hit<CodeListResult> sh) {

    CodeListResult result = new CodeListResult();

    result.setId(getStringIfPresent(sh, "id"));
    result.setCid(getStringIfPresent(sh, "cid"));
    result.setTitre(getStringIfPresent(sh, EsField.TITRE_LONG.getEsFieldName()));
    result.setEtat(getStringIfPresent(sh, "etat"));
    result.setDateDebut(ElasticsearchFieldsConversionsUtils
      .getDateFromDocumentFieldIfPresent(sh.fields().get("dateDebut"))
      .orElse(null));
    result.setDateFin(ElasticsearchFieldsConversionsUtils
      .getDateFromDocumentFieldIfPresent(sh.fields().get("dateFin"))
      .orElse(null));
    result.setLastUpdate(ElasticsearchFieldsConversionsUtils
      .getDateFromDocumentFieldIfPresent(sh.fields().get("dateDerniereModif"))
      .orElse(null));
    return result;
  }

  private static String getStringIfPresent(Hit<?> sh, String fieldName) {
    JsonData field = sh.fields().get(fieldName);
    if (field != null) {
      return field.toJson().asJsonArray().getJsonString(0).getString();
    }
    return null;
  }

  public static <T> Collection<T> getCollectionIfPresent(Hit<T> sh,
                                                         String fieldName, Supplier<? extends Collection<T>> collectionSupplier,
                                                         Function<Object, T> dataFunction) {
    JsonData field = sh.fields().get(fieldName);

    Collection<T> collection = collectionSupplier.get();

    if (field == null) {
      return collection;
    }

    List<Object> values = field.to(List.class);

    if (values == null) {
      return collection;
    }

    for (Object value : values) {
      collection.add(dataFunction.apply(value));
    }

    return collection;
  }

  public static ConventionsListResult transformConvention(Hit<ConventionsListResponse> sh) {
    ConventionsListResult result = new ConventionsListResult();

    List<String> listIDCC = sh.fields().get("conteneurs.numero").to(List.class);
    StringBuilder idccs = new StringBuilder();

    if(!(listIDCC.isEmpty())){
      idccs = new StringBuilder(listIDCC.getFirst());
    }
    if(listIDCC.size() > 1){
      for(int i = 1; i < listIDCC.size(); i++) {
        idccs.append(" ").append(listIDCC.get(i));
      }
    }

    result.setId(getStringIfPresent(sh, "id"));
    result.setEtat(getStringIfPresent(sh, "etat"));
    result.setCid(getStringIfPresent(sh, "cid"));
    result.setIdcc(idccs.toString());
    result.setTitre(getStringIfPresent(sh, EsField.TITRE_LONG.getEsFieldName()));
    result.setCidConteneur(getStringIfPresent(sh, "conteneurs.cid"));

    String descriptionFusionHtml = getStringIfPresent(sh, EsField.DESCRIPTION_FUSION_HTML.getEsFieldName());
    if (StringUtils.isNotBlank(descriptionFusionHtml)) {
      result.setDescriptionFusionHtml(TransformUtils.truncateHTML(descriptionFusionHtml, 500, true));
    }

    return result;
  }

  public static Legislature transformLegislature(Hit<?> searchHit) {
    Legislature es = new Legislature();

    es.setId(getStringIfPresent(searchHit, "legislature.id"));
    es.setLibelle(getStringIfPresent(searchHit, "legislature.libelle"));
    es.setDateDebut(ElasticsearchFieldsConversionsUtils
      .getDateFromDocumentFieldIfPresent(searchHit.fields().get("legislature.dateDebut"))
      .orElse(null));
    es.setDateFin(ElasticsearchFieldsConversionsUtils
      .getDateFromDocumentFieldIfPresent(searchHit.fields().get("legislature.dateFin"))
      .orElse(null));
    return es;
  }

  public static DossierLegislatif transforDossierLegislatif(Hit<DossierLegislatif> searchHit) {
    try {
      return searchHit.source();
    } catch (Exception e) {
      throw new RuntimeException(e);
    }
  }

  public static DossierLegislatifResult transformDossierLegislatifResult(
    DossierLegislatif dossierLegislatif) {
    DossierLegislatifResult result = new DossierLegislatifResult();
    result.setId(dossierLegislatif.getId());
    result.setTitre(dossierLegislatif.getTitre());
    result.setType(dossierLegislatif.getType());
    result.setDateCreation(dossierLegislatif.getDateCreation());
    result.setDateDerniereModification(dossierLegislatif.getDateDerniereModification());

    for (Dossier dossier : dossierLegislatif.getDossiers()) {
      DossierResult dossierResult = new DossierResult();

      dossierResult.setIdTexte(dossier.getIdTexte());
      dossierResult.setLibelleTexte(dossier.getLibelleTexte());

      result.getDossiers().add(dossierResult);
    }

    return result;
  }

  /**
   * Methode permettant de transformer un hit issu d'une recherche pour les debats parlementaires.
   *
   * @param sh Hit issu de la reponse ElasticSearch.
   * @return Reponse mappee en objet {@code Debat}.
   */
  public static Debat transformDebatParlementaireResult(Hit<Debat> sh) {
    Debat mappedDebat = new Debat();
    SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd", Locale.FRANCE);
    mappedDebat.setId(getStringIfPresent(sh, "id"));
    mappedDebat.setAttachmentUrl(getStringIfPresent(sh, "attachmentUrl"));
    try {
      String dateParutionStr = getStringIfPresent(sh, "dateParution");
      if (StringUtils.isNotEmpty(dateParutionStr)) {
        mappedDebat.setDateParution(formatter.parse(dateParutionStr));
      }
      String dateSeanceStr = getStringIfPresent(sh, "dateSeance");

      if (StringUtils.isNotEmpty(dateSeanceStr)) {
        mappedDebat.setDateSeance(formatter.parse(dateSeanceStr));
      }
    } catch (ParseException e) {
      LOGGER.error("Une erreur est survenue lors de la transformation de la réponse : ", e);
    }
    mappedDebat.setOrigine(getStringIfPresent(sh, "origine"));

    String typeAssemblee = getStringIfPresent(sh, "typeAssemblee");
    if(StringUtils.isNotEmpty(typeAssemblee)) {
      String typePublication = StringUtils.EMPTY;
      switch (typeAssemblee) {
        case "AN":
          typePublication = DebatTypePublication.AN.getTypePublication();
          break;
        case "SN":
          typePublication = DebatTypePublication.SN.getTypePublication();
          break;
        case "AN_BIS":
          typePublication = DebatTypePublication.AN_BIS.getTypePublication();
          break;
        case "CG":
          typePublication = DebatTypePublication.CG.getTypePublication();
          break;
        default:
          break;
      }
      mappedDebat.setTypeAssemblee(typePublication);
    }
    return mappedDebat;
  }

  /**
   * Methode permettant de transformer un hit issu d'une recherche pour les questions ecrites parlementaires.
   *
   * @param sh Hit issu de la reponse ElasticSearch.
   * @return Reponse mappee en objet {@code EsQuestionsEcritesParlementaires}.
   */
  public static EsQuestionsEcritesParlementaires transformQuestionEcriteResult(Hit<EsQuestionsEcritesParlementaires> sh) {
    EsQuestionsEcritesParlementaires esQE = new EsQuestionsEcritesParlementaires();
    esQE.setDateParution(ElasticsearchFieldsConversionsUtils
      .getDateFromDocumentFieldIfPresent(sh.fields().get("dateParution"))
      .orElse(null));
    esQE.setId(getStringIfPresent(sh, "id"));
    esQE.setIdTechInjection(getStringIfPresent(sh, "idTechInjection"));
    esQE.setRefInjection(getStringIfPresent(sh, "refInjection"));
    esQE.setEmetteur(getStringIfPresent(sh, "emetteur"));
    esQE.setNumeroParution(getStringIfPresent(sh, "numeroParution"));
    esQE.setPdfName(getStringIfPresent(sh, "pdfName"));
    return esQE;
  }

}
