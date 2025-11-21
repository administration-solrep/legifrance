package fr.gouv.lf.engine.factory.list;

import co.elastic.clients.elasticsearch.core.SearchRequest;
import co.elastic.clients.elasticsearch.core.SearchResponse;
import co.elastic.clients.elasticsearch.core.search.Hit;
import fr.gouv.lf.commons.impl.enums.filter.SupplyFilter;
import fr.gouv.lf.commons.impl.model.PdfMetadata;
import fr.gouv.lf.engine.api.model.response.list.*;
import fr.gouv.lf.engine.api.model.response.list.bocc.BoccGlobalListResponse;
import fr.gouv.lf.engine.api.model.response.list.bocc.BoccTextsListResponse;
import fr.gouv.lf.engine.service.QueryUtil;
import fr.gouv.lf.engine.util.FundUtils;
import fr.gouv.lf.search.util.QueryBuilderUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Classe utilitaire pour la recuperation des metadonnees des PDF et leur
 * association avec les documents ES.
 *
 * @author Sopra-Steria.
 */

@Component
public class ListPdfFactory {

  private final static SupplyFilter SUPPLY = SupplyFilter.PDF;

  public ListPdfFactory() {
    // Constructeur prive.
  }

  /**
   * Methode permettant de construire la termsQuery afin de recuperer toutes les
   * metadonnees des PDFs.
   *
   * @param pdfFileNames    Noms des fichiers PDF dont les metadonnees sont a
   *                        extraire.
   * @param numberOfResults Nombre de documents ES pouvant etre associes a des
   *                        PDFs.
   * @return La termsQuery permettant de recuperer les metadonnees.
   */
  public SearchRequest build(List<String> pdfFileNames, int numberOfResults) {
    SearchRequest.Builder searchRequest = QueryUtil.getInstance().init(SUPPLY.getIndexes());
    if (!pdfFileNames.isEmpty()) {
      searchRequest.query(QueryBuilderUtils.buildTermsCriteria(pdfFileNames, "fileName"));
    }
    searchRequest.size(numberOfResults);
    return searchRequest.build();
  }

  /**
   * Methode permettant de transformer la reponse issue de la term query en une
   * liste de metadonnees.
   *
   * @param searchResponsePdf Reponse ES suite a requete dans l'index
   *                          {@code data_pdf_metadata}.
   * @return Liste de metadonnes correspondants aux PDFs cibles.
   */
  public List<PdfMetadata> transform(SearchResponse<PdfMetadata> searchResponsePdf) {
    List<PdfMetadata> pdfMetadatas = new ArrayList<>();
    if (FundUtils.hasResults(searchResponsePdf)) {
      for (Hit<PdfMetadata> sh : searchResponsePdf.hits().hits()) {
        PdfMetadata pdfMetadata = sh.source();
        if (FundUtils.isValidPdfMetadata(pdfMetadata)) {
          pdfMetadatas.add(pdfMetadata);
        }
      }
    }
    return pdfMetadatas;
  }

  /**
   * Methode permettant d'associer les codes (documents ES) avec les metadonnees
   * des PDFs associes.
   *
   * @param codeListResponse Liste de codes recuperes depuis ES et traites par
   *                         l'engine.
   * @param pdfMetadatas     Liste de metadonnes associees.
   * @return Reponse globale contenant les codes associees aux metadonnees des
   *         PDFs respectifs.
   */
  public CodeListResponse associateCodesListAndPdfs(CodeListResponse codeListResponse,
                                                    List<PdfMetadata> pdfMetadatas) {
    if (codeListResponse != null && !codeListResponse.getResults().isEmpty() && !pdfMetadatas.isEmpty()) {
      codeListResponse.getResults().forEach(clr -> {
        pdfMetadatas.stream().filter(
            pmd -> clr.getId().equals(pmd.getFileName().substring(0, pmd.getFileName().lastIndexOf('.'))))
          .forEach(pmd -> {
            clr.setPdfFileName(pmd.getFileName());
            clr.setPdfFilePath(pmd.getPathToFile());
            clr.setPdfFileSize(pmd.getDisplaySize());
          });
      });
    }
    return codeListResponse;
  }

  /**
   * Methode permettant d'associer les debats (documents ES) avec les metadonnees
   * des PDFs associes.
   *
   * @param debatListResponse Liste de debats recuperees depuis ES et traites par
   *                          l'engine.
   * @param pdfMetadatas      Liste de metadonnes associees.
   * @return Reponse globale contenant les debats associees aux metadonnees des
   *         PDFs respectifs.
   */
  public DebatsParlementairesListResponse associateDebatsListAndPdfs(
    DebatsParlementairesListResponse debatListResponse, List<PdfMetadata> pdfMetadatas) {
    if (debatListResponse != null && !debatListResponse.getResults().isEmpty() && !pdfMetadatas.isEmpty()) {
      debatListResponse.getResults().forEach(debat -> {
        pdfMetadatas.stream().filter(pmd -> debat.getAttachmentUrl().equals(pmd.getFileName())).forEach(pmd -> {
          debat.setPathToFile(pmd.getPathToFile());
          debat.setDisplaySize(pmd.getDisplaySize());
        });
      });
    }
    return debatListResponse;
  }

  /**
   * Methode permettant d'associer les BOCC globaux (documents ES) avec les
   * metadonnees des PDFs associes.
   *
   * @param boccGlobalListResponse Liste de BOCC globaux recuperes depuis ES et
   *                               traites par l'engine.
   * @param pdfMetadatas           Liste de metadonnes associees.
   * @return Reponse globale contenant les BOCC globaux associees aux metadonnees
   *         des PDFs respectifs.
   */
  public BoccGlobalListResponse associateBoccsGlobalAndPdfs(BoccGlobalListResponse boccGlobalListResponse,
                                                            List<PdfMetadata> pdfMetadatas) {
    if (boccGlobalListResponse != null && !boccGlobalListResponse.getResults().isEmpty()
      && !pdfMetadatas.isEmpty()) {
      boccGlobalListResponse.getResults().forEach(esParution -> {
        pdfMetadatas.stream()
          .filter(pmd -> esParution.getGlobalBocc() != null
            && StringUtils.isNotEmpty(esParution.getGlobalBocc().getFileName())
            && esParution.getGlobalBocc().getFileName().equals(pmd.getFileName()))
          .forEach(pmd -> {
            esParution.getGlobalBocc().setPathFile(pmd.getPathToFile());
            esParution.getGlobalBocc().setDisplaySize(pmd.getDisplaySize());
          });
      });
    }
    return boccGlobalListResponse;
  }

  /**
   * Methode permettant d'associer les BOCC globaux (documents ES) ainsi que leurs textes unitaires avec les
   * metadonnees des PDFs associes.
   *
   * @param boccGlobalListResponse Liste de BOCC globaux recuperes depuis ES et
   *                               traites par l'engine.
   * @param boccPdfMetadatas           Liste de metadonnes associees aux boccs.
   * @param textsPdfMetadatas           Liste de metadonnes associees aux textes unitaires.
   * @return Reponse globale contenant les BOCC globaux associees aux metadonnees
   *         des PDFs respectifs.
   */
  public BoccGlobalListResponse associatePdfsToBoccAndTexts(BoccGlobalListResponse boccGlobalListResponse,
                                                            List<PdfMetadata> boccPdfMetadatas, List<PdfMetadata> textsPdfMetadatas) {
    if (boccGlobalListResponse != null && !boccGlobalListResponse.getResults().isEmpty()
      && boccPdfMetadatas != null && textsPdfMetadatas !=null) {
      boccGlobalListResponse.getResults().forEach(esParution -> {
        // traitement des pdfs pour bocc
        boccPdfMetadatas.stream()
          .filter(pmd -> esParution.getGlobalBocc() != null
            && StringUtils.isNotEmpty(esParution.getGlobalBocc().getFileName())
            && esParution.getGlobalBocc().getFileName().equals(pmd.getFileName()))
          .forEach(pmd -> {
            esParution.getGlobalBocc().setPathFile(pmd.getPathToFile());
            esParution.getGlobalBocc().setDisplaySize(pmd.getDisplaySize());

          });
        // traitement des pdfs pour texts du bocc en cours de traitement
        esParution.getTexts().forEach(esTextBocc -> {
          if(!textsPdfMetadatas.isEmpty()) {
            textsPdfMetadatas.stream().filter(tpmd -> StringUtils.isNotEmpty(esTextBocc.getFileName())
              && esTextBocc.getFileName().equals(tpmd.getFileName())).forEach(tpmd -> {
              esTextBocc.setDisplaySize(tpmd.getDisplaySize());
              esTextBocc.setPathFile(tpmd.getPathToFile());
            });
          }
        });
      });
    }
    return boccGlobalListResponse;
  }

  /**
   * Methode permettant d'associer les textes unitaires de BOCC (documents ES)
   * avec les metadonnees des PDFs associes.
   *
   * @param boccTextsListResponse Liste de textes unitaires de BOCC recuperees
   *                              depuis ES et traites par l'engine.
   * @param pdfMetadatas          Liste de metadonnes associees.
   * @return Reponse globale contenant les textes unitaires de BOCC associees aux
   *         metadonnees des PDFs respectifs.
   */
  public BoccTextsListResponse associateBoccTextsAndPdfs(BoccTextsListResponse boccTextsListResponse,
                                                         List<PdfMetadata> pdfMetadatas) {
    if (boccTextsListResponse != null && !boccTextsListResponse.getTexts().isEmpty() && !pdfMetadatas.isEmpty()) {
      boccTextsListResponse.getTexts().forEach(esTextBocc -> {
        pdfMetadatas.stream().filter(pmd -> StringUtils.isNotEmpty(esTextBocc.getFileName())
          && esTextBocc.getFileName().equals(pmd.getFileName())).forEach(pmd -> {
          esTextBocc.setDisplaySize(pmd.getDisplaySize());
          esTextBocc.setPathFile(pmd.getPathToFile());
        });
      });
    }
    return boccTextsListResponse;
  }

  /**
   * Methode permettant d'associer les questions ecrites parlementaires (documents
   * ES) avec les metadonnees des PDFs associes.
   *
   * @param questionsEcritesListResponse Liste de questions ecrites parlementaires
   *                                     recuperees depuis ES et traites par
   *                                     l'engine.
   * @param pdfMetadatas                 Liste de metadonnes associees.
   * @return Reponse globale contenant les questions ecrites parlementaires
   *         associees aux metadonnees des PDFs respectifs.
   */
  public QuestionsEcritesParlementairesListResponse associateQuestionsEcritesListAndPdfs(
    QuestionsEcritesParlementairesListResponse questionsEcritesListResponse, List<PdfMetadata> pdfMetadatas) {
    if (questionsEcritesListResponse != null && !questionsEcritesListResponse.getResults().isEmpty()
      && !pdfMetadatas.isEmpty()) {
      questionsEcritesListResponse.getResults().forEach(qep -> {
        pdfMetadatas.stream().filter(pmd -> qep.getPdfName().equals(pmd.getFileName())).forEach(pmd -> {
          qep.setPathToFile(pmd.getPathToFile());
          qep.setDisplaySize(pmd.getDisplaySize());
        });
      });
    }
    return questionsEcritesListResponse;
  }

  /**
   * Methode permettant d'associer les KALI (documents ES) avec les metadonnees
   * des PDFs associes.
   *
   * @param conventionsListResponse Liste de conventions collectives recuperes
   *                                depuis ES et traites par l'engine.
   * @param pdfMetadatas            Liste de metadonnes associees.
   * @return Reponse globale contenant les KALI associees aux metadonnees des PDFs
   *         respectifs.
   */
  public ConventionsListResponse associateKaliListAndPdfs(ConventionsListResponse conventionsListResponse,
                                                          List<PdfMetadata> pdfMetadatas) {
    if (conventionsListResponse != null && !conventionsListResponse.getResults().isEmpty()
      && !pdfMetadatas.isEmpty()) {
      conventionsListResponse.getResults().forEach(clr -> {
        pdfMetadatas.stream().filter(
            pmd -> clr.getId().equals(pmd.getFileName().substring(0, pmd.getFileName().lastIndexOf('.'))))
          .forEach(pmd -> {
            clr.setPdfFileName(pmd.getFileName());
            clr.setPdfFilePath(pmd.getPathToFile());
            clr.setPdfFileSize(pmd.getDisplaySize());
          });
      });
    }
    return conventionsListResponse;
  }

  /**
   * Methode permettant d'associer les bodmr (documents
   * ES) avec les metadonnees des PDFs associes.
   *
   * @param BodmrListResponse Liste de BODMR
   *                                     recuperes depuis ES et traites par
   *                                     l'engine.
   * @param pdfMetadatas                 Liste de metadonnes associees.
   * @return Reponse globale contenant les BODMR
   *         associees aux metadonnees des PDFs respectifs.
   */
  public BodmrListResponse associateBodmrListAndPdfs(
    BodmrListResponse BodmrListResponse, List<PdfMetadata> pdfMetadatas) {
    if (BodmrListResponse != null && !BodmrListResponse.getResults().isEmpty()
      && !pdfMetadatas.isEmpty()) {
      BodmrListResponse.getResults().forEach(bodmr -> {
        pdfMetadatas.stream().filter(pmd -> bodmr.getTexts().getPdfName().equals(pmd.getFileName())).forEach(pmd -> {
          bodmr.getTexts().setPathToFile(pmd.getPathToFile());
          bodmr.getTexts().setDisplaySize(pmd.getDisplaySize());
        });
      });
    }
    return BodmrListResponse;
  }

}
