package fr.gouv.lf.www.search.service;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.stream.Collectors;

import fr.gouv.lf.commons.core.search.enums.TypePagination;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import org.apache.commons.collections.MapUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.google.common.collect.Lists;

import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.enums.facet.AccoFacet;
import fr.gouv.lf.commons.core.enums.facet.AllFacet;
import fr.gouv.lf.commons.core.enums.facet.CetatFacet;
import fr.gouv.lf.commons.core.enums.facet.CircFacet;
import fr.gouv.lf.commons.core.enums.facet.CnilFacet;
import fr.gouv.lf.commons.core.enums.facet.CodeFacet;
import fr.gouv.lf.commons.core.enums.facet.ConstitFacet;
import fr.gouv.lf.commons.core.enums.facet.JorfFacet;
import fr.gouv.lf.commons.core.enums.facet.JufiFacet;
import fr.gouv.lf.commons.core.enums.facet.JuriFacet;
import fr.gouv.lf.commons.core.enums.facet.KaliFacet;
import fr.gouv.lf.commons.core.enums.facet.LawDecreeFacet;
import fr.gouv.lf.commons.core.enums.facet.LegiFacet;
import fr.gouv.lf.commons.core.search.dto.FiltreDTO;
import fr.gouv.lf.commons.core.search.dto.RechercheSpecifiqueDTO;
import fr.gouv.lf.commons.core.search.dto.SearchRequestDTO;
import fr.gouv.lf.commons.core.search.enums.FondRecherche;
import fr.gouv.lf.commons.core.search.enums.TypeRechercheFormat;
import fr.gouv.lf.commons.core.util.HashUtil;
import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.search.SearchResponseDTO;
import fr.gouv.lf.www.form.SearchAccoForm;
import fr.gouv.lf.www.form.SearchAllForm;
import fr.gouv.lf.www.form.SearchCetatForm;
import fr.gouv.lf.www.form.SearchCircForm;
import fr.gouv.lf.www.form.SearchCnilForm;
import fr.gouv.lf.www.form.SearchCodeForm;
import fr.gouv.lf.www.form.SearchConstitForm;
import fr.gouv.lf.www.form.SearchJorfForm;
import fr.gouv.lf.www.form.SearchJuriForm;
import fr.gouv.lf.www.form.SearchKaliForm;
import fr.gouv.lf.www.form.SearchLawForm;
import fr.gouv.lf.www.form.jufi.SearchJufiForm;
import fr.gouv.lf.www.search.dto.AccoResultContainerDTO;
import fr.gouv.lf.www.search.dto.HashFacetLoader;
import fr.gouv.lf.www.search.dto.ResultContainerDTO;
import fr.gouv.lf.www.search.dto.SearchFactory;
import fr.gouv.lf.www.search.repository.SearchRepository;
import fr.gouv.lf.www.shared.dto.DetailFacetteDTO;
import fr.gouv.lf.www.shared.dto.FacetDTO;

@Service
public class SearchServiceImpl implements SearchService {

  @Autowired
  private SearchRepository searchRepo;

  @Override
  public ResultContainerDTO searchAll(SearchAllForm form, Map<String, String[]> facettes) {

      SearchRequestDTO parameters = SearchFactory.buildAllSearch(form, facettes);

      SearchResponseDTO response = searchRepo.searchAll(parameters);
      ResultContainerDTO container = SearchFactory.buildResponseForView(response, null, TypeRechercheFormat.ALL.getType(), (DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT));
      for (Facet facet : response.getFacets()) {

        AllFacet mapper = AllFacet.valueOf(facet.getFacetElem());
        container.getFacets().put(mapper.getName(),
              SearchFactory.buildFacetForView(facet, form.getSelectedFacetFond(), mapper));

      }

      return container;

  }

  @Override
  public ResultContainerDTO searchCodeReleaseDate(SearchCodeForm form,
        Map<String, String[]> facettes) {
      List<EnumFacet> allFacetToConvert = Lists.newArrayList(CodeFacet.NOM_CODE);
      convertSelectedFacetValues(FondRecherche.CODE_DATE, allFacetToConvert, facettes);
      SearchRequestDTO parameters = SearchFactory.buildCodeReleaseDate(form, facettes);

      SearchResponseDTO response = searchRepo.searchCodeReleaseDate(parameters);
      ResultContainerDTO container = SearchFactory.buildResponseForView(response,
            form.getDateVersionFormatted(), form.getTypeRecherche(), (DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT));

      Facet allCodes = getAllCodes(CodeFacet.NOM_CODE, form.getDateVersionFormatted());
      FacetDTO codesFromRequest = null;

      for (Facet facet : response.getFacets()) {
        if (CodeFacet.NOM_CODE.getField().equals(facet.getField())) {
            CodeFacet nomCodeMapper = CodeFacet.NOM_CODE;
            codesFromRequest = SearchFactory.buildFacetForView(facet,
                  facettes.get(nomCodeMapper.getField()), nomCodeMapper);
        }else if (CodeFacet.ARTICLE_LEGAL_STATUS.getField().equals(facet.getField()) && response.getTypePagination().equals(TypePagination.ARTICLE) && response.getTotalResultNumber()==1) {
            container.setTotalArticleNumber(response.getTotalArticleResultNumber());
        }else if (CodeFacet.ARTICLE_LEGAL_STATUS.getField().equals(facet.getField())) {
            container.setTotalArticleNumber(facet.getTotalElement());
        }

      }

      if (codesFromRequest == null) {
        codesFromRequest = new FacetDTO();
      }
      List<String> selectedCodes = new ArrayList<>();

      if (facettes.get(CodeFacet.NOM_CODE.getField()) != null) {
        selectedCodes = Arrays.asList(facettes.get(CodeFacet.NOM_CODE.getField()));
      }

      container.getFacets().put(CodeFacet.NOM_CODE.getField(),
            mergeCodeData(codesFromRequest, allCodes, null, selectedCodes));

      convertSelectedFrontElemAsFacet(allFacetToConvert, parameters.getRecherche().getFiltres(),
            container.getFacets());
      shortenSelectedFacetKeys(allFacetToConvert, container.getFacets(), FondRecherche.CODE_DATE);
      return container;

  }

  private boolean isCodeAMerger(Facet allCodes, List<String> selectedEtat, String currentKey) {
      boolean aMerger = false;

      if (allCodes.getChilds().isEmpty() || selectedEtat == null || selectedEtat.isEmpty()
            || selectedEtat.contains(allCodes.getChilds().get(currentKey).getFacetElem())) {
        aMerger = true;
      }

      return aMerger;
  }

  private FacetDTO mergeCodeData(FacetDTO codesFromRequest, Facet allCodes,
        List<String> selectedEtat, List<String> selectedCodes) {
      FacetDTO mergedData = codesFromRequest;

      for (String key : allCodes.getValues().keySet()) {
        boolean isStateOk = isCodeAMerger(allCodes, selectedEtat, key);
        if (isStateOk) {
            if (!mergedData.getValues().containsKey(key)) {
              DetailFacetteDTO missingData = new DetailFacetteDTO();
              missingData.setLabel(key);
              missingData.setNombre(0);
              missingData.setCochee(selectedCodes.contains(key));
              mergedData.getValues().put(key, missingData);
            }

            if (mergedData.getValues().get(key) != null
                  && mergedData.getValues().get(key).getEnfants() != null
                  && !mergedData.getValues().get(key).getEnfants().isEmpty()) {
              mergedData.getValues().get(key).getEnfants().clear();
            }
        } else {
            mergedData.getValues().remove(key);
        }
      }

      return mergedData;
  }

  private Facet getAllCodes(CodeFacet typeRecherche, Date dateVersion) {
      SearchRequestDTO allCodeRequest = new SearchRequestDTO();
      SearchResponseDTO allCodeResponse = null;
      allCodeRequest.setRecherche(new RechercheSpecifiqueDTO());

      allCodeRequest.getRecherche().setPageSize(0);
      if (typeRecherche == CodeFacet.NOM_CODE) {
        allCodeRequest.setFond(FondRecherche.CODE_DATE);
        FiltreDTO filtreDate = new FiltreDTO();
        filtreDate.setSingleDate(dateVersion);
        filtreDate.setFacette(CodeFacet.DATE_VERSION.toString());

        allCodeRequest.getRecherche().getFiltres().add(filtreDate);
        allCodeResponse = searchRepo.searchCodeReleaseDate(allCodeRequest);
      } else {
        allCodeRequest.setFond(FondRecherche.CODE_ETAT);
        allCodeResponse = searchRepo.searchCodeLegalStatus(allCodeRequest);

      }

      Facet allCodes = null;

      for (Facet facet : allCodeResponse.getFacets()) {
        if (typeRecherche.getField().equals(facet.getField())) {
            allCodes = facet;
        }
      }

      return allCodes;
  }

  @Override
  public ResultContainerDTO searchCodeLegalStatus(SearchCodeForm form,
        Map<String, String[]> facettes) {
      List<EnumFacet> allFacetToConvert = Lists.newArrayList(CodeFacet.TEXT_NOM_CODE);
      convertSelectedFacetValues(FondRecherche.CODE_ETAT, allFacetToConvert, facettes);
      SearchRequestDTO parameters = SearchFactory.buildCodeLegalStatus(form, facettes);

      SearchResponseDTO response = searchRepo.searchCodeLegalStatus(parameters);
      ResultContainerDTO container = SearchFactory.buildResponseForView(response, null, form.getTypeRecherche(), (DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT));
      Facet allCodes = getAllCodes(CodeFacet.TEXT_NOM_CODE, null);
      FacetDTO codesFromRequest = null;

      for (Facet facet : response.getFacets()) {
        if (CodeFacet.TEXT_NOM_CODE.getField().equals(facet.getField())) {
            CodeFacet nomCodeMapper = CodeFacet.TEXT_NOM_CODE;
            codesFromRequest = SearchFactory.buildFacetForView(facet,
                  facettes.get(nomCodeMapper.getField()), nomCodeMapper, true);
        } else {
            LegiFacet statusMapper = LegiFacet.getFacetFromField(facet.getField());
            container.getFacets().put(statusMapper.getField(), SearchFactory.buildFacetForView(
                  facet, facettes.get(statusMapper.getField()), statusMapper, true));
            if (CodeFacet.ARTICLE_LEGAL_STATUS.getField().equals(facet.getField()) && response.getTypePagination().equals(TypePagination.ARTICLE) && response.getTotalResultNumber()==1) {
              container.setTotalArticleNumber(response.getTotalArticleResultNumber());
            }else if (CodeFacet.ARTICLE_LEGAL_STATUS.getField().equals(facet.getField())) {
                container.setTotalArticleNumber(facet.getTotalElement());
            }
        }
      }

      filterCodeDto(container, facettes);

      if (codesFromRequest == null) {
        codesFromRequest = new FacetDTO();
      }

      List<String> selectedCodes = new ArrayList<>();

      if (facettes.get(CodeFacet.TEXT_NOM_CODE.getField()) != null) {
        selectedCodes = Arrays.asList(facettes.get(CodeFacet.TEXT_NOM_CODE.getField()));
      }

      container.getFacets().put(CodeFacet.TEXT_NOM_CODE.getField(),
            mergeCodeData(codesFromRequest, allCodes,
                  Lists.newArrayList(EtatJuridique.VIGUEUR.toString(),
                        EtatJuridique.ABROGE_DIFF.toString(), EtatJuridique.VIGUEUR_DIFF.toString(),
                        EtatJuridique.ABROGE.toString()),
                  selectedCodes));

      convertSelectedFrontElemAsFacet(allFacetToConvert, parameters.getRecherche().getFiltres(),
            container.getFacets());
      shortenSelectedFacetKeys(allFacetToConvert, container.getFacets(), FondRecherche.CODE_ETAT);

      return container;

  }

  @Override
  public ResultContainerDTO searchLawLegalStatus(SearchLawForm form,
        Map<String, String[]> facettes) {
      SearchRequestDTO parameters = SearchFactory.buildLawDecreeLegalStatusSearch(form, facettes);

      SearchResponseDTO response = searchRepo.searchLawLegalStatus(parameters);
      ResultContainerDTO container = SearchFactory.buildResponseForView(response, null, form.getTypeRecherche(), (DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT));

      for (Facet facet : response.getFacets()) {
        if (LawDecreeFacet.TEXT_NATURE.getField().equals(facet.getField())) {
            LawDecreeFacet natureMapper = LawDecreeFacet.TEXT_NATURE;
            container.getFacets().put(natureMapper.getField(), SearchFactory.buildFacetForView(
                  facet, facettes.get(natureMapper.getField()), natureMapper, true));
        } else {
            LegiFacet statusMapper = LegiFacet.getFacetFromField(facet.getField());
            container.getFacets().put(statusMapper.getField(), SearchFactory.buildFacetForView(
                  facet, facettes.get(statusMapper.getField()), statusMapper, true));
            if (LawDecreeFacet.ARTICLE_LEGAL_STATUS.getField().equals(facet.getField()) && response.getTypePagination().equals(TypePagination.ARTICLE) && response.getTotalResultNumber()==1) {
              container.setTotalArticleNumber(response.getTotalArticleResultNumber());
            }else if (LawDecreeFacet.ARTICLE_LEGAL_STATUS.getField().equals(facet.getField())) {
                container.setTotalArticleNumber(facet.getTotalElement());
            }
        }
      }

      return container;
  }

  @Override
  public ResultContainerDTO searchLawReleaseDate(SearchLawForm form,
        Map<String, String[]> facettes) {

      SearchRequestDTO parameters = SearchFactory.buildLawDecreeReleaseDateSearch(form, facettes);

      SearchResponseDTO response = searchRepo.searchLawReleaseDate(parameters);
      ResultContainerDTO container = SearchFactory.buildResponseForView(response,
            form.getDateVersionFormatted(), form.getTypeRecherche(), (DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT));

      for (Facet facet : response.getFacets()) {
        if (LawDecreeFacet.NATURE.getField().equals(facet.getField())) {
            LawDecreeFacet natureMapper = LawDecreeFacet.NATURE;
            container.getFacets().put(natureMapper.getField(), SearchFactory
                  .buildFacetForView(facet, facettes.get(natureMapper.getField()), natureMapper));
        }else if (LawDecreeFacet.ARTICLE_LEGAL_STATUS.getField().equals(facet.getField()) && response.getTypePagination().equals(TypePagination.ARTICLE) && response.getTotalResultNumber()==1) {
            container.setTotalArticleNumber(response.getTotalArticleResultNumber());
        }else if(LawDecreeFacet.ARTICLE_LEGAL_STATUS.getField().equals(facet.getField())) {
            container.setTotalArticleNumber(facet.getTotalElement());
        }
      }

      return container;

  }

  @Override
  public ResultContainerDTO searchJO(SearchJorfForm form, Map<String, String[]> facettes) {
      List<EnumFacet> allFacetToConvert = Lists.newArrayList(JorfFacet.NATURE, JorfFacet.EMETTEUR);
      convertSelectedFacetValues(FondRecherche.JORF, allFacetToConvert, facettes);
      SearchRequestDTO parameters = SearchFactory.buildJorfSearch(form, facettes);

      SearchResponseDTO response = searchRepo.searchJO(parameters);
      ResultContainerDTO container = SearchFactory.buildResponseForView(response, null, null, (DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT));

      for (Facet facet : response.getFacets()) {
        JorfFacet mapper = JorfFacet.getFacetFromField(facet.getField());
        container.getFacets().put(mapper.getField(),
              SearchFactory.buildFacetForView(facet, facettes.get(mapper.getField()), mapper));

        if (JorfFacet.ARTICLE_LEGAL_STATUS.getField().equals(facet.getField()) && response.getTypePagination().equals(TypePagination.ARTICLE) && response.getTotalResultNumber()==1) {
            container.setTotalArticleNumber(response.getTotalArticleResultNumber());
        }else if (JorfFacet.ARTICLE_LEGAL_STATUS.getField().equals(facet.getField())) {
            container.setTotalArticleNumber(facet.getTotalElement());
        }

      }

      convertSelectedFrontElemAsFacet(allFacetToConvert, parameters.getRecherche().getFiltres(),
            container.getFacets());

      shortenSelectedFacetKeys(allFacetToConvert, container.getFacets(), FondRecherche.JORF);
      // Cas spécifique de l'autorité qu'on convertit en utilisant les données de l'émetteur (plus
      // nombreuses : Emetteur = autorite + ministere)
      shortenKeysForFacet(container.getFacets().get(JorfFacet.AUTORITE.getField()),
            JorfFacet.EMETTEUR, FondRecherche.JORF);

      return container;

  }

  @Override
  public ResultContainerDTO searchBranchAgreemt(SearchKaliForm form,
        Map<String, String[]> facettes) {
      List<EnumFacet> kaliFacetToConvert = Lists.newArrayList(KaliFacet.ACTIVITE);

      convertSelectedFacetValues(FondRecherche.KALI, kaliFacetToConvert, facettes);
      convertNomCodeFacetValues(facettes);

      SearchRequestDTO parameters = SearchFactory.buildKaliSearch(form, facettes);

      SearchResponseDTO response = searchRepo.searchBranchAgreemt(parameters);
      ResultContainerDTO container = SearchFactory.buildResponseForView(response, null, null, (DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT));
      for (Facet facet : response.getFacets()) {
        KaliFacet kaliMapper = KaliFacet.valueOf(facet.getFacetElem());
        container.getFacets().put(kaliMapper.getName(), SearchFactory.buildFacetForView(facet,
              facettes.get(kaliMapper.getName()), kaliMapper));
        if (KaliFacet.ARTICLE_LEGAL_STATUS.getField().equals(facet.getField()) && response.getTypePagination().equals(TypePagination.ARTICLE) && response.getTotalResultNumber()==1) {
            container.setTotalArticleNumber(response.getTotalArticleResultNumber());
        }else if (KaliFacet.ARTICLE_LEGAL_STATUS.getField().equals(facet.getField())) {
            container.setTotalArticleNumber(facet.getTotalElement());
        }

      }
      convertSelectedFrontElemAsFacet(
            Lists.newArrayList(KaliFacet.NOM_CODE_CITE, KaliFacet.ACTIVITE),
            parameters.getRecherche().getFiltres(), container.getFacets());

      shortenSelectedFacetKeys(kaliFacetToConvert, container.getFacets(), FondRecherche.KALI);

    // Cas particulier du nom de code cité qu'on dont on doit chercher la valeur hashée
    // dans le fond Code
      shortenKeysForFacet(container.getFacets().get(KaliFacet.NOM_CODE_CITE.getName()),
            CodeFacet.NOM_CODE, FondRecherche.CODE_DATE);

      return container;

  }

  @Override
  public ResultContainerDTO searchCNIL(SearchCnilForm form, Map<String, String[]> facettes) {
    SearchRequestDTO parameters = SearchFactory.buildCNILSearch(form, facettes);
//		List<EnumFacet> allFacetToConvert = Lists.newArrayList(CnilFacet.NATURE, CnilFacet.NATURE_DELIB);
//	    convertSelectedFacetValues(FondRecherche.CNIL, allFacetToConvert, facettes);
    SearchResponseDTO searchResponseDTO = this.searchRepo.searchCNIL(parameters);
    ResultContainerDTO resultContainerDTO = SearchFactory.buildResponseForView(searchResponseDTO, null, null, (DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT));
    for (Facet facet : searchResponseDTO.getFacets()) {
      CnilFacet cnilFacetMapper = CnilFacet.getFacetFromField(facet.getField());
      FacetDTO facetDTO = SearchFactory.buildFacetForView(facet, facettes.get(cnilFacetMapper.getField()), cnilFacetMapper);
      resultContainerDTO.getFacets().put(cnilFacetMapper.getField(), facetDTO);
    }
//	      convertSelectedFrontElemAsFacet(allFacetToConvert, parameters.getRecherche().getFiltres(),
//	    		  resultContainerDTO.getFacets());
//	        shortenSelectedFacetKeys(allFacetToConvert, resultContainerDTO.getFacets(), FondRecherche.CNIL);
    return resultContainerDTO;
  }

  @Override
  public ResultContainerDTO searchConstitJuris(SearchConstitForm form,
        Map<String, String[]> facettes) {
      List<EnumFacet> allFacetToConvert = Lists.newArrayList(ConstitFacet.SOLUTION_AUTRE,
            ConstitFacet.SOLUTION_CONSTIT, ConstitFacet.SOLUTION_ELECT);
      convertSelectedFacetValues(FondRecherche.CONSTIT, allFacetToConvert, facettes);
      SearchRequestDTO parameters = SearchFactory.buildConstitSearch(form, facettes);
      SearchResponseDTO response = searchRepo.searchConstitJuris(parameters);
      ResultContainerDTO container = SearchFactory.buildResponseForView(response, null, null, (DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT));

      for (Facet facet : response.getFacets()) {

        ConstitFacet constitMapper = ConstitFacet.valueOf(facet.getFacetElem());
        container.getFacets().put(constitMapper.getName(), SearchFactory.buildFacetForView(facet,
              facettes.get(constitMapper.getName()), constitMapper));

      }

      convertSelectedFrontElemAsFacet(allFacetToConvert, parameters.getRecherche().getFiltres(),
            container.getFacets());
      shortenSelectedFacetKeys(allFacetToConvert, container.getFacets(), FondRecherche.CONSTIT);

      return container;
  }

  @Override
  public ResultContainerDTO searchAdminJuris(SearchCetatForm form,
        Map<String, String[]> facettes) {
      SearchRequestDTO parameters = SearchFactory.buildCetatSearch(form, facettes);
      SearchResponseDTO response = searchRepo.searchAdminJuris(parameters);
      ResultContainerDTO container = SearchFactory.buildResponseForView(response, null, null, (DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT));

      for (Facet facet : response.getFacets()) {

        CetatFacet cetatMapper = CetatFacet.getFacetFromField(facet.getField());
        container.getFacets().put(cetatMapper.getField(), SearchFactory.buildFacetForView(facet,
              facettes.get(cetatMapper.getField()), cetatMapper));

      }

      return container;
  }

  @Override
  public ResultContainerDTO searchJuris(SearchJuriForm form, Map<String, String[]> facettes) {
      List<EnumFacet> allFacetToConvert = Lists
            .newArrayList(JuriFacet.PREMIER_DEGRE_TYPE_JURIDICTION);

      convertSelectedFacetValues(FondRecherche.JURI, allFacetToConvert, facettes);
      SearchRequestDTO parameters = SearchFactory.buildJuriSearch(form, facettes);
      SearchResponseDTO response = searchRepo.searchJuris(parameters);
      ResultContainerDTO container = SearchFactory.buildResponseForView(response, null, null, (DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT));

      for (Facet facet : response.getFacets()) {
        JuriFacet juriMapper = JuriFacet.getFacetFromField(facet.getField());

        container.getFacets().put(juriMapper.getField(), SearchFactory.buildFacetForView(facet,
              facettes.get(juriMapper.getField()), juriMapper));

      }

      convertSelectedFrontElemAsFacet(allFacetToConvert, parameters.getRecherche().getFiltres(),
            container.getFacets());
      shortenSelectedFacetKeys(allFacetToConvert, container.getFacets(), FondRecherche.JURI);

      return container;
  }

  private void shortenKeysForFacet(FacetDTO dto, EnumFacet facetEnum, FondRecherche fonds) {
      Map<Object, DetailFacetteDTO> values = dto.getValues().entrySet().stream()
            .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
      dto.getValues().clear();

      for (Entry<Object, DetailFacetteDTO> entry : values.entrySet()) {
        String hash = HashUtil.hashString(facetEnum.getName(), entry.getKey().toString());
        HashFacetLoader key = new HashFacetLoader(facetEnum, fonds);

        searchRepo.checkIfValueExist(key, hash, entry.getValue());

        dto.getValues().put(hash, entry.getValue());
      }

      dto.checkIfThereAreSelectedValues();
  }

  private void shortenSelectedFacetKeys(List<EnumFacet> facetEnum, Map<String, FacetDTO> facets,
        FondRecherche fonds) {
      for (EnumFacet facet : facetEnum) {

        String key = facet.getField();

        if (!facets.containsKey(key)) {
            key = facet.getName();
        }

        FacetDTO facetDto = facets.remove(key);

        if (facetDto != null) {
            shortenKeysForFacet(facetDto, facet, fonds);

            facets.put(key, facetDto);
        }

      }
  }

  private void convertSelectedFacetValues(FondRecherche fond, List<EnumFacet> facetEnum,
        Map<String, String[]> facettes) {
      for (EnumFacet facet : facetEnum) {
        if (facettes.containsKey(facet.getField())) {
            String[] translatedSelectedValues = findTrueLabelForFacet(fond, facet,
                  Lists.newArrayList(facettes.get(facet.getField())));
            facettes.replace(facet.getField(), translatedSelectedValues);
        } else if (facettes.containsKey(facet.getName())) {
            String[] translatedSelectedValues = findTrueLabelForFacet(fond, facet,
                  Lists.newArrayList(facettes.get(facet.getName())));
            facettes.replace(facet.getName(), translatedSelectedValues);
        }
      }
  }

  private void convertNomCodeFacetValues(Map<String, String[]> facettes) {

      if (facettes.containsKey(KaliFacet.NOM_CODE_CITE.getName())) {
        String[] translatedSelectedValues = findTrueLabelForFacet(FondRecherche.CODE_DATE,
              CodeFacet.NOM_CODE,
              Lists.newArrayList(facettes.get(KaliFacet.NOM_CODE_CITE.getName())));
        facettes.replace(KaliFacet.NOM_CODE_CITE.getName(), translatedSelectedValues);
      }

  }

  private void convertSelectedFrontElemAsFacet(List<EnumFacet> facetEnum,
        List<FiltreDTO> requestFilter, Map<String, FacetDTO> backFacets) {
      for (EnumFacet facet : facetEnum) {
        if ((!backFacets.containsKey(facet.getField())
              || backFacets.get(facet.getField()).getValues().isEmpty())
              && (!backFacets.containsKey(facet.getName())
                    || backFacets.get(facet.getName()).getValues().isEmpty())) {
            FacetDTO fakeFacet = new FacetDTO();
            fakeFacet.setTypeField(facet.getName());
            Optional<FiltreDTO> filtre = requestFilter.stream()
                  .filter(f -> f.getFacette().equals(facet.toString())).findFirst();

            if (filtre.isPresent()) {
              for (String selectedElem : filtre.get().getValeurs()) {
                  DetailFacetteDTO detail = new DetailFacetteDTO();
                  detail.setCochee(true);

                  // Si On ne contient pas du tout la facette on passe la valeur à 1 au cas où on
                  // veuille simuler une facette, sinon on passe la facette à 0 parce qu'on n'a pas
                  // eu de retour
                  detail.setNombre((!backFacets.containsKey(facet.getField())
                        && !backFacets.containsKey(facet.getName())) ? 1 : 0);
                  detail.setLabel(selectedElem);
                  fakeFacet.getValues().put(selectedElem, detail);
              }
              fakeFacet.checkIfThereAreSelectedValues();
            }

            if (backFacets.containsKey(facet.getField())
                  && backFacets.get(facet.getField()).getValues().isEmpty()) {

              backFacets.put(facet.getField(), fakeFacet);
            } else {

              backFacets.put(facet.getName(), fakeFacet);
            }
        }
      }
  }

  private String[] findTrueLabelForFacet(FondRecherche fond, EnumFacet facetEnum,
        List<String> keys) {
      HashFacetLoader hashKey = new HashFacetLoader(facetEnum, fond);
      Map<String, String> hashedTable = searchRepo.getHashMapForFacet(hashKey);

      if (keys != null && !keys.isEmpty()) {
        List<String> selectedValues = hashedTable.entrySet().stream()
              .filter(entry -> keys.contains(entry.getKey())).map(entry -> entry.getValue())
              .collect(Collectors.toList());

        return selectedValues.toArray(new String[0]);
      }
      return new String[0];
  }

  @Override
  public ResultContainerDTO searchCirc(SearchCircForm form, Map<String, String[]> facettes) {
      SearchRequestDTO parameters = SearchFactory.buildCircSearch(form, facettes);
      SearchResponseDTO response = searchRepo.searchCirc(parameters);
      ResultContainerDTO container = SearchFactory.buildResponseForView(response, null, null, (DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT));
      for (Facet facet : response.getFacets()) {
        CircFacet circMapper = CircFacet.getFacetFromField(facet.getField());
        container.getFacets().put(circMapper.getField(), SearchFactory.buildFacetForView(facet,
              facettes.get(circMapper.getField()), circMapper));
      }
      return container;
  }

  @Override
  public AccoResultContainerDTO searchAcco(SearchAccoForm form, Map<String, String[]> facettes) {
      List<EnumFacet> allFacetToConvert = Lists.newArrayList(AccoFacet.THEME, AccoFacet.SIGNATAIRE);
      convertSelectedFacetValues(FondRecherche.ACCO, allFacetToConvert, facettes);

      SearchRequestDTO parameters = SearchFactory.buildAccoSearch(form, facettes);
      SearchResponseDTO response = searchRepo.searchAcco(parameters);
      AccoResultContainerDTO container = SearchFactory.buildAccoResponseForView(response, null);
      for (Facet facet : response.getFacets()) {
        AccoFacet accoMapper = AccoFacet.getFacetFromField(facet.getField());
        container.getFacets().put(accoMapper.getField(), SearchFactory.buildFacetForView(facet,
              facettes.get(accoMapper.getField()), accoMapper));
      }

      convertSelectedFrontElemAsFacet(allFacetToConvert, parameters.getRecherche().getFiltres(),
            container.getFacets());
      shortenSelectedFacetKeys(allFacetToConvert, container.getFacets(), FondRecherche.ACCO);

      return container;
  }

  /**
   * <p>
   * <b>Quoi </b>: Filtre les codes sur les facettes et supprime les enfants
   * </p>
   * <p>
   * <b>Pourquoi </b>: La liste déroulante des codes dans la recherche simple proposait les codes
   * modifiés. Etant donné que le mapping <i>text_arti</i> met à plat le nom des codes et leur
   * status de leur état, on se retrouvait avec des codes modifie et en vigueur.
   * <p>
   * Il a fallu rajouter une aggrégation pour avoir l'état associé au nom du code. Cet aggrégation
   * est ajoutée en tant que facette fille dans AbstractSearchFactory.createFacetCode. Elle est
   * supprimée après utilisation pour filtre.
   * <p>
   * </p>
   *
   * @param codeDto
   *           Le retour d'ES avec des enfants pour le nom des codes
   * @param facettes
   *           Les facettes sur lesquelles on filtre les codes
   */
  private void filterCodeDto(ResultContainerDTO codeDto, Map<String, String[]> facettes) {

      if (codeDto.getFacets().get(CodeFacet.TEXT_NOM_CODE.getField()) != null) {

        FacetDTO codeFacet = codeDto.getFacets().get(CodeFacet.TEXT_NOM_CODE.getField());

        Map<Object, DetailFacetteDTO> mapValues = new LinkedHashMap<>();

        if (codeFacet.getValues() != null) {
            for (Entry<Object, DetailFacetteDTO> entry : codeFacet.getValues().entrySet()) {
              if (MapUtils.isNotEmpty(entry.getValue().getEnfants())) {
                  if (MapUtils.isNotEmpty(facettes)) {
                    for (String etat : facettes.get(LegiFacet.TEXT_LEGAL_STATUS.getField())) {
                        if (entry.getValue().getEnfants().get(etat) != null) {
                          // suppression des enfants : besoin uniquement pour filtre
                          entry.getValue().getEnfants().clear();
                          mapValues.put(entry.getKey(), entry.getValue());
                        }
                    }
                  } else {
                    entry.getValue().setEnfants(null);
                    mapValues.put(entry.getKey(), entry.getValue());
                  }
              } else {
                  entry.getValue().setEnfants(null);
                  mapValues.put(entry.getKey(), entry.getValue());
              }
            }

            codeFacet.setValues(mapValues);
        }

        codeDto.getFacets().put(CodeFacet.TEXT_NOM_CODE.getField(), codeFacet);
      }
  }

  @Override
  public ResultContainerDTO getStrictAllNomCodeWithStatus(SearchCodeForm form,
        Map<String, String[]> facettes) {
      List<EnumFacet> allFacetToConvert = Lists.newArrayList(CodeFacet.TEXT_NOM_CODE);
      convertSelectedFacetValues(FondRecherche.CODE_ETAT, allFacetToConvert, facettes);
      SearchRequestDTO parameters = SearchFactory.buildCodeLegalStatus(form, facettes);

      SearchResponseDTO response = searchRepo.searchCodeLegalStatus(parameters);
      ResultContainerDTO container = SearchFactory.buildResponseForView(response, null, null, (DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT));

      for (Facet facet : response.getFacets()) {
        if (CodeFacet.TEXT_NOM_CODE.getField().equals(facet.getField())) {
            CodeFacet nomCodeMapper = CodeFacet.TEXT_NOM_CODE;
            container.getFacets().put(nomCodeMapper.getField(), SearchFactory.buildFacetForView(
                  facet, facettes.get(nomCodeMapper.getField()), nomCodeMapper, true));
        } else {
            LegiFacet statusMapper = LegiFacet.getFacetFromField(facet.getField());
            container.getFacets().put(statusMapper.getField(), SearchFactory.buildFacetForView(
                  facet, facettes.get(statusMapper.getField()), statusMapper, true));
        }
      }

      filterCodeDto(container, facettes);
      shortenSelectedFacetKeys(allFacetToConvert, container.getFacets(), FondRecherche.CODE_ETAT);

      return container;
  }

  @Override
  public ResultContainerDTO searchJufi(SearchJufiForm form, Map<String, String[]> facettes) {
    SearchRequestDTO parameters = SearchFactory.buildJufiSearch(form, facettes);
    SearchResponseDTO response = this.searchRepo.searchJufi(parameters);
    ResultContainerDTO container = SearchFactory.buildResponseForView(response, null, null, (DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT));
    for (Facet facet : response.getFacets()) {
      JufiFacet jufiFacetMapper = JufiFacet.getFacetFromField(facet.getField());
      container.getFacets().put(jufiFacetMapper.getField(),
          SearchFactory.buildFacetForView(facet, facettes.get(jufiFacetMapper.getField()), jufiFacetMapper));
    }
    return container;
  }

}
