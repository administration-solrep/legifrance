package fr.gouv.lf.www.list.service;

import com.google.common.collect.Lists;
import com.google.common.primitives.Ints;
import fr.gouv.lf.commons.core.DatePeriod;
import fr.gouv.lf.commons.core.enums.DossierLegislatifType;
import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.enums.TextesBase;
import fr.gouv.lf.commons.core.enums.facet.ListBodmrFacet;
import fr.gouv.lf.commons.core.enums.facet.ListDocsAdminsFacet;
import fr.gouv.lf.commons.core.enums.nature.LODANature;
import fr.gouv.lf.commons.core.search.dto.FileDTO;
import fr.gouv.lf.commons.impl.enums.sort.*;
import fr.gouv.lf.commons.impl.model.PdfMetadata;
import fr.gouv.lf.engine.api.model.request.list.*;
import fr.gouv.lf.engine.api.model.request.list.bocc.BoccAndTextListRequest;
import fr.gouv.lf.engine.api.model.request.list.bocc.BoccListRequest;
import fr.gouv.lf.engine.api.model.request.list.bocc.GlobalBoccListRequest;
import fr.gouv.lf.engine.api.model.response.list.BodmrListResponse;
import fr.gouv.lf.engine.api.model.response.list.DebatsParlementairesListResponse;
import fr.gouv.lf.engine.api.model.response.list.DocsAdminsListResponse;
import fr.gouv.lf.engine.api.model.response.list.QuestionsEcritesParlementairesListResponse;
import fr.gouv.lf.engine.api.model.response.list.bocc.BoccGlobalListResponse;
import fr.gouv.lf.engine.api.model.response.list.bocc.BoccTextsListResponse;
import fr.gouv.lf.www.form.*;
import fr.gouv.lf.www.form.bocc.SearchBoccTextsForm;
import fr.gouv.lf.www.form.bocc.SearchMainBoccForm;
import fr.gouv.lf.www.list.dto.ListFactory;
import fr.gouv.lf.www.list.dto.ResultContainerBodmrDTO;
import fr.gouv.lf.www.list.dto.ResultContainerDTO;
import fr.gouv.lf.www.list.dto.dl.ListLegislatureDossiersLegislatifsDTO;
import fr.gouv.lf.www.list.factory.bocc.ListBoccFactory;
import fr.gouv.lf.www.list.factory.bodmr.BodmrFactory;
import fr.gouv.lf.www.list.repository.ListRepository;
import fr.gouv.lf.www.shared.dto.DetailFacetteDTO;
import fr.gouv.lf.www.shared.dto.FacetDTO;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.Map.Entry;

@Service
public class ListServiceImpl implements ListService {

  @Autowired
  private ListRepository repository;

  @Override
  public ResultContainerDTO listCode(SearchCodeForm form) {
      CodeListRequest request = new CodeListRequest();
      request.setSort(CodeListSort.TITLE_ASC);
      request.setCodeName(form.getSearchCodeTitle());
      request.setPageSize(form.getPageSize());
      request.setPageNumber(form.getPage());
      if (form.getFacettesEtatTextes() != null) {
        for (Entry<Object, DetailFacetteDTO> entry : form.getFacettesEtatTextes().getValues()
              .entrySet()) {
            if (entry.getValue().getCochee()) {
              request.getStates().add(EtatJuridique.getEnumFromString(entry.getKey().toString()));
            }
        }
      }
      return ListFactory.constructCodeResult(repository.listCode(request), form);
  }

  @Override
  public ResultContainerDTO listLoda(SearchLawForm form) {
      LODAListRequest request = new LODAListRequest();
      request.setSort(LODAListSort.valueOf(form.getSortValue()));

      // [ALM-901][Mantis-13129] Ajout d'un second critere de trie lors de la recherche
      if (request.getSort()!=null
              && (request.getSort().equals(LODAListSort.PUBLICATION_DATE_ASC) || request.getSort().equals(LODAListSort.SIGNATURE_DATE_ASC))) {
          request.setSecondSort(LODAListSort.ID_ASC);
      }else {
          request.setSecondSort(LODAListSort.ID_DESC);
      }

      request.setPageSize(form.getPageSize());
      request.setPageNumber(form.getPage());
      request.setPublicationDate(new DatePeriod(form.getDatePublication()));
      request.setSignatureDate(new DatePeriod(form.getDateSignature()));

      if (form.getFacettesEtatTextes() != null) {
        for (Entry<Object, DetailFacetteDTO> entry : form.getFacettesEtatTextes().getValues()
              .entrySet()) {
            if (entry.getValue().getCochee()) {
              request.getLegalStatus()
                    .add(EtatJuridique.getEnumFromString(entry.getKey().toString()));
            }
        }
      }

      if (form.getFacettesNatures() != null) {
        for (Entry<Object, DetailFacetteDTO> entry : form.getFacettesNatures().getValues()
              .entrySet()) {
            if (entry.getValue().getCochee()) {
              request.getNatures().add(LODANature.valueOfIgnoreCase(entry.getKey().toString()));
            }
        }
      }

      return ListFactory.constructLodaResult(repository.listLoda(request), form);
  }

  @Override
  public ResultContainerDTO listIDCC(SearchIDCCForm form) {
      ConventionsListRequest request = new ConventionsListRequest();
      request.setPageSize(form.getPageSize());
      request.setPageNumber(form.getPage());
      request.setSort(ConventionsListSort.valueOf(form.getSortValue()));

      // [ALM-901][Mantis-13129] Ajout d'un second critere de trie lors de la recherche
      if (request.getSort()!=null
              && (request.getSort().equals(ConventionsListSort.DATE_PUBLI_ASC) || request.getSort().equals(ConventionsListSort.SIGNATURE_DATE_ASC))) {
          request.setSecondSort(ConventionsListSort.ID_ASC);
      }else {
          request.setSecondSort(ConventionsListSort.ID_DESC);
      }

      if (form.getFacettesEtatTextes() != null) {
        for (Entry<Object, DetailFacetteDTO> entry : form.getFacettesEtatTextes().getValues()
              .entrySet()) {
            if (entry.getValue().getCochee()) {
              request.getLegalStatus()
                    .add(EtatJuridique.getEnumFromString(entry.getKey().toString()));
          }
        }
      }

      if (form.getFacettesMotsCles() != null) {
        for (Entry<Object, DetailFacetteDTO> entry : form.getFacettesMotsCles().getValues()
              .entrySet()) {
            request.getKeyWords().add(entry.getKey().toString());
        }
      }

      if (form.getFacetteTexteBase() != null) {
          for (Entry<Object, DetailFacetteDTO> entry : form.getFacetteTexteBase().getValues()
                .entrySet()) {
            if (entry.getValue().getCochee()) {
                request.getTextesBase()
                      .add(TextesBase.valueOfIgnoreCase(entry.getKey().toString()));
              }
          }
      }

      request.setIdcc(form.getIdcc());
      request.setTitre(form.getTitre());

      return ListFactory.constructIDCCResult(repository.listIDCC(request), form);
  }

  @Override
  public ListLegislatureDossiersLegislatifsDTO listDossiersLegislatifs(String legislatureId,
        DossierLegislatifType type) {
      DossiersLegislatifsRequest request = new DossiersLegislatifsRequest();
      request.setLegislatureId(Ints.tryParse(legislatureId));
      request.setType(type);

      return ListFactory
            .constructDossiersLegislatifsResult(repository.listDossiersLegislatifs(request), type);
  }

  @Override
  public ResultContainerDTO listDocAdmin(SearchDocAdminForm searchDocAdminForm) {
      DocsAdminsListRequest request = new DocsAdminsListRequest();
      request.getYears().addAll(Lists.newArrayList(searchDocAdminForm.getSelectedFacetYearPubli()));

      DocsAdminsListResponse response = repository.listDocAdmin(request);
      ResultContainerDTO container = ListFactory.constructDocAdminResult(response);

      Map<String, FacetDTO> mapFacet = new HashMap<>();
      Map<Object, DetailFacetteDTO> mapYears = new TreeMap<>(Collections.reverseOrder());

      FacetDTO yearPubliFacet = new FacetDTO();
      yearPubliFacet.setTypeField("check");

      List<String> selectedYears = Lists
            .newArrayList(searchDocAdminForm.getSelectedFacetYearPubli());

      for (Entry<String, Integer> entry : response.getYears().getValues().entrySet()) {
        DetailFacetteDTO detail = new DetailFacetteDTO();
        detail.setLabel(entry.getKey());
        detail.setNombre(entry.getValue());
        detail.setCochee(selectedYears.contains(entry.getKey()));
        mapYears.put(entry.getKey(), detail);
      }

      yearPubliFacet.checkIfThereAreSelectedValues();
      yearPubliFacet.setValues(mapYears);

      mapFacet.put(ListDocsAdminsFacet.YEARS.getName(), yearPubliFacet);

      container.setFacets(mapFacet);

      return container;
  }

    @Override
    public ResultContainerDTO listDebatsParlementaires(SearchDebatsParlementairesForm form, Map<String, String[]> facets) {
        DebatsParlementairesListRequest request = new DebatsParlementairesListRequest();
        if(StringUtils.isNotEmpty(form.getDateParution())) {
            request.setDateParution(form.getDateParution());
        }
        if(form.getTypesPublication() != null && !form.getTypesPublication().isEmpty()) {
            request.setTypesPublication(form.getTypesPublication());
        }
        if(StringUtils.isNotEmpty(form.getSortValue())) {
            request.setSortValue(form.getSortValue());
        }
        // [ALM-901][Mantis-13129] Ajout d'un second critere de trie lors de la recherche
        if (request.getSortValue()!=null
              && request.getSortValue().equals(DebatParlementaireSort.DEBAT_PARLEMENTAIRE_ASC.toString())) {
            request.setSecondSortValue(DebatParlementaireSort.ID_ASC.toString());
        }else {
              request.setSecondSortValue(DebatParlementaireSort.ID_DESC.toString());
        }
        if(form.getPageSize() != null && form.getPageSize() != 0) {
            request.setPageSize(form.getPageSize());
        }
        if(form.getPage() != null && form.getPage() != 0) {
            request.setPageNumber(form.getPage());
        }
        DebatsParlementairesListResponse response = this.repository.listDebatsParlementaires(request);
        return ListFactory.constructDebatsParlementairesResult(response, form);
    }

    @Override
    public ResultContainerDTO listQuestionsEcritesParlementaires(SearchQuestionsEcritesParlementairesForm form, Map<String, String[]> facets) {
        QuestionsEcritesParlementairesListRequest request = new QuestionsEcritesParlementairesListRequest();
        // Construction de la requete.
        request.setPeriodePublication(form.getPeriodePublication());
        request.setPageSize(form.getPageSize());
        request.setSortValue(form.getSortValue());
        // [ALM-901][Mantis-13129] Ajout d'un second critere de trie lors de la recherche
        if (request.getSortValue()!=null
              && request.getSortValue().equals(QuestionParlementaireSort.QUESTION_ECRITE_PARLEMENTAIRE_ASC.toString())) {
            request.setSecondSortValue(QuestionParlementaireSort.ID_ASC.toString());
        }else {
              request.setSecondSortValue(QuestionParlementaireSort.ID_DESC.toString());
        }
        if(form.getTypesParlement() != null && !form.getTypesParlement().isEmpty()) {
            request.setParlementTypes(form.getTypesParlement());
        }
        if(form.getPage() != null && form.getPage() != 0) {
            request.setPageNumber(form.getPage());
        }
        // Recuperation de la reponse.
        QuestionsEcritesParlementairesListResponse response = this.repository.listQuestionsEcritesParlementaires(request);
        //Transformation de la reponse.
        return ListFactory.constructQuestionsParlementairesResult(response, form, facets);
    }

    @Override
    public ResultContainerDTO listBocc(Object form, Map<String, String[]> facets, Date dateReformeBocc) {
//        BoccListRequest request = new BoccListRequest();
        GlobalBoccListRequest request = new GlobalBoccListRequest();
        // Ajout des criteres pour la recherche de BOCCs globaux.
        if (form instanceof SearchMainBoccForm) {
            SearchMainBoccForm mainBoccForm = (SearchMainBoccForm) form;
            request.setIntervalPublication(mainBoccForm.getIntervalPublication());
            request.setSortValue(mainBoccForm.getSortValue());
            request.setPageSize(mainBoccForm.getPageSize());
            if (mainBoccForm.getPage() != null && mainBoccForm.getPage() != 0) {
                request.setPageNumber(mainBoccForm.getPage());
            }
//            request.setSearchForGlobalBocc(Boolean.TRUE);
        }
        else if (form instanceof SearchBoccTextsForm) {
            SearchBoccTextsForm textsBoccForm = (SearchBoccTextsForm) form;
//            // Ajout des criteres pour la recherche de BOCCs unitaires.
            request.setIdGlobalBocc(textsBoccForm.getIdMainBocc());
            request.setSortValue(textsBoccForm.getSortValue());
            request.setPageSize(textsBoccForm.getPageSize());
            if (textsBoccForm.getPage() != null && textsBoccForm.getPage() != 0) {
                request.setPageNumber(textsBoccForm.getPage());
            }
//            request.setDepartments(textsBoccForm.getDepartments());
//            request.setIdccs(textsBoccForm.getIdccs());
//            request.setSearchForTextsBocc(Boolean.TRUE);
        }
        BoccGlobalListResponse responseGlobalBocc = this.repository.listBocc(request);
        return ListBoccFactory.constructListBoccResults(responseGlobalBocc, form, facets, dateReformeBocc);
    }


    @Override
    public ResultContainerDTO listBoccsAndTexts(SearchMainBoccForm form, Map<String, String[]> facets, Date dateReformeBocc) {

        // instanciation de l'objet BoccAndTextListRequest
        BoccAndTextListRequest request = new BoccAndTextListRequest();

        if(StringUtils.isNotBlank(form.getIdcc())) {
            request.setIdcc(form.getIdcc());
        }
        if(StringUtils.isNotBlank(form.getTitre())) {
            request.setTitre(form.getTitre());
        }

        request.setIntervalPublication(form.getIntervalPublication());
        request.setSortValue(form.getSortValue());
        request.setPageSize(form.getPageSize());
        if (form.getPage() != null && form.getPage() != 0) {
            request.setPageNumber(form.getPage());
        }
        BoccGlobalListResponse responseGlobalBocc = this.repository.listBoccsAndTexts(request);
        ResultContainerDTO boccResults = ListBoccFactory.constructListBoccResults(responseGlobalBocc, form, facets, dateReformeBocc);
        return ListBoccFactory.convertResultContainerDTOToBoccAndTextsResultContainerDTO(boccResults, responseGlobalBocc);
    }

    @Override
    public ResultContainerDTO listBoccTexts(SearchBoccTextsForm form, Map<String, String[]> facets, Date dateReformeBocc) {
        BoccListRequest request = new BoccListRequest();
        request.setDepartments(form.getDepartments());
        request.setIdccs(form.getIdccs());
        request.setIdMainBocc(form.getIdMainBocc());
        request.setSortValue(form.getSortValue());
        request.setPageSize(form.getPageSize());
        request.setTitre(form.getTitre());
        if (form.getPage() != null && form.getPage() != 0) {
            request.setPageNumber(form.getPage());
        }
        request.setSearchForTextsBocc(Boolean.TRUE);
        BoccTextsListResponse response = this.repository.listTextsBocc(request);
        return ListBoccFactory.constructListTextsBoccResults(response, form, facets, dateReformeBocc);
    }

    @Override
    public ResultContainerBodmrDTO listBodmr(SearchBodmrForm form) {
      BodmrListRequest request = new BodmrListRequest();

      request.setSort(form.getSortValue());
      request.getYears().addAll(Lists.newArrayList(form.getSelectedFacetYearPubli()));
      request.setPageSize(form.getPageSize());
      request.setPageNumber(form.getPage());

      BodmrListResponse response = repository.listBodmr(request);
        ResultContainerBodmrDTO container = ListFactory.constructBodmrResult(response);

      Map<String, FacetDTO> mapFacet = new HashMap<>();
      Map<Object, DetailFacetteDTO> mapYears = new TreeMap<>(Collections.reverseOrder());

      FacetDTO yearPubliFacet = new FacetDTO();
      yearPubliFacet.setTypeField("check");

      List<String> selectedYears = Lists
          .newArrayList(form.getSelectedFacetYearPubli());

      for (Entry<String, Integer> entry : response.getYears().getValues().entrySet()) {
        DetailFacetteDTO detail = new DetailFacetteDTO();
        detail.setLabel(entry.getKey());
        detail.setNombre(entry.getValue());
        detail.setCochee(selectedYears.contains(entry.getKey()));
        mapYears.put(entry.getKey(), detail);
      }

      yearPubliFacet.checkIfThereAreSelectedValues();
      yearPubliFacet.setValues(mapYears);

      mapFacet.put(ListBodmrFacet.YEARS.getName(), yearPubliFacet);

      container.setFacets(mapFacet);

        List<FileDTO> fileDtos = new ArrayList<>();
        //add metadatapdf to fileDTO
        for (PdfMetadata metadata: response.getPdfMetadatas()) {
            fileDtos.add(BodmrFactory.buildData(metadata,true));
        }

        container.setFileDTO(fileDtos);
      return container;

    }

}
