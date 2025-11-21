package fr.gouv.lf.www.search.dto;

import com.google.common.collect.Lists;
import fr.gouv.lf.commons.core.DatePeriod;
import fr.gouv.lf.commons.core.EnumFacet;
import fr.gouv.lf.commons.core.EnumWithValue;
import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.enums.Formation;
import fr.gouv.lf.commons.core.enums.TypeDecision;
import fr.gouv.lf.commons.core.enums.facet.*;
import fr.gouv.lf.commons.core.search.dto.AdvancedSearchDTO;
import fr.gouv.lf.commons.core.search.dto.ChampDTO;
import fr.gouv.lf.commons.core.search.dto.CritereDTO;
import fr.gouv.lf.commons.core.search.dto.FiltreDTO;
import fr.gouv.lf.commons.core.search.dto.RechercheSpecifiqueDTO;
import fr.gouv.lf.commons.core.search.dto.SearchRequestDTO;
import fr.gouv.lf.commons.core.search.dto.SearchRulesDTO;
import fr.gouv.lf.commons.core.search.dto.SearchRulesGroupDTO;
import fr.gouv.lf.commons.core.search.enums.FondRecherche;
import fr.gouv.lf.commons.core.search.enums.GroupOperator;
import fr.gouv.lf.commons.core.search.enums.TypeRechercheFormat;
import fr.gouv.lf.commons.core.util.AdvancedSearchUtil;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.core.util.validation.StringValidator;
import fr.gouv.lf.engine.api.model.request.search.CodeSearchRequest;
import fr.gouv.lf.engine.api.model.request.search.PaginatedSearchRequest;
import fr.gouv.lf.engine.api.model.request.search.RestrictedSearchRequest;
import fr.gouv.lf.engine.api.model.request.search.SearchRequest;
import fr.gouv.lf.engine.api.model.response.Facet;
import fr.gouv.lf.engine.api.model.response.search.SearchExtract;
import fr.gouv.lf.engine.api.model.response.search.SearchResponseDTO;
import fr.gouv.lf.engine.api.model.response.search.SearchResult;
import fr.gouv.lf.engine.api.model.response.search.SearchSection;
import fr.gouv.lf.engine.api.model.response.search.SearchTitle;
import fr.gouv.lf.www.form.*;
import fr.gouv.lf.www.form.jufi.SearchJufiForm;
import fr.gouv.lf.www.search.base.BannerResponse;
import fr.gouv.lf.www.shared.dto.Base;
import fr.gouv.lf.www.shared.dto.DetailFacetteDTO;
import fr.gouv.lf.www.shared.dto.FacetDTO;
import fr.gouv.lf.www.shared.dto.URLBuilder;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.support.ReloadableResourceBundleMessageSource;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.Map.Entry;

/**
 * Classe permettant de convertir un objet de la couche engine en objet de présentation
 *
 * @author user
 *
 */
public class SearchFactory {

  private static Logger logger = LoggerFactory.getLogger(SearchFactory.class);

  private SearchFactory() {
  }

  public static FacetDTO buildFacetForView(Facet facet, String[] checkedFacet,
        EnumFacet enumMapper) {
      return buildFacetForView(facet, checkedFacet, enumMapper, true);

  }

  public static FacetDTO buildFacetForView(Facet facet, String[] checkedFacet,
        EnumFacet enumMapper, boolean showNbElement) {
      FacetDTO dto = new FacetDTO();

      dto.setTypeField("check");

      Map<String, Integer> facettesSimples = facet.getValues();
      Map<Object, DetailFacetteDTO> facettesEnrichies = new TreeMap<>();


      if (checkedFacet != null) {
        Set<String> facettesSimplesExistingKeys = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        facettesSimplesExistingKeys.addAll(facettesSimples.keySet());
        for (String checked : checkedFacet) {
            if (!facettesSimplesExistingKeys.contains(checked)) {
              facettesSimples.put(checked, 0);
              if(facettesSimples.size()>1 && enumMapper.getName().equals("pdcRestreindreArret")){
                  facettesSimples.replace("T",
                          facettesSimples.get("Restreindre les résultats aux arrêts présents dans le plan de classement"));
              }
            }
        }
      }

      Map<String, Facet> listeEnfants = facet.getChilds();
      for (Entry<String, Integer> elem : facettesSimples.entrySet()) {
        DetailFacetteDTO facetteCourante = new DetailFacetteDTO();

        facetteCourante.setNombre(showNbElement ? elem.getValue() : -1);
        facetteCourante.setCocheeEnFonctionListeFacettes(elem.getKey(), checkedFacet,
              elem.getValue());
        // Par défaut on met le label = la clé mais si les facettes sont gérées par des enums, on
        // ira surcharger l'information
        facetteCourante.setLabel(elem.getKey());

        // Ici on vérifie qu'on n'a pas une enum avec laquelle surcharger l'information
        if (enumMapper != null && StringUtils.isNotBlank(elem.getKey())) {

            try {
              EnumWithValue enumData = enumMapper.getEnumFromData(elem.getKey());

              if (enumData != null) {
                  facetteCourante.setLabel(enumData.getValue());

                  try {
                    facettesEnrichies.put(enumData, facetteCourante);
                  }catch (Exception e){
                    facettesEnrichies.put(enumData.toString(), facetteCourante);
                  }
              } else {
                  facettesEnrichies.put(elem.getKey(), facetteCourante);
              }
            } catch (Exception e) {
              logger.warn("Attention, la valeur de l'énum " + elem.getKey() + " n'est pas connue");
            }
        } else if (StringUtils.isNotBlank(elem.getKey())) {

            facettesEnrichies.put(elem.getKey(), facetteCourante);
        }

        if (listeEnfants != null && listeEnfants.containsKey(elem.getKey())) {
            Facet enfant = listeEnfants.get(elem.getKey());
            facetteCourante.setEnfants(loadChild(enfant, checkedFacet));
        }

      }

      if (facet != null && StringUtils.isNotBlank(facet.getFacetElem()) && facet.getFacetElem().equals("CASSATION_FORMATION")) {
        DetailFacetteDTO facetteCourante = new DetailFacetteDTO();

        if(facettesEnrichies != null && facettesEnrichies.get(Formation.CHAMBRE_CIVILE) != null &&
          facettesEnrichies.get(Formation.CHAMBRE_CIVILE_1) != null &&
            facettesEnrichies.get(Formation.CHAMBRE_CIVILE_2) != null &&
            facettesEnrichies.get(Formation.CHAMBRE_CIVILE_3) != null &&
            facettesEnrichies.get(Formation.CHAMBRE_COMMERCIALE) != null &&
            facettesEnrichies.get(Formation.CHAMBRE_SOCIALE) != null) {
          Integer TousChambreCivile = facettesEnrichies.get(Formation.CHAMBRE_CIVILE).getNombre() +
                facettesEnrichies.get(Formation.CHAMBRE_CIVILE_1).getNombre() +
                facettesEnrichies.get(Formation.CHAMBRE_CIVILE_2).getNombre() +
                facettesEnrichies.get(Formation.CHAMBRE_CIVILE_3).getNombre() +
                facettesEnrichies.get(Formation.CHAMBRE_COMMERCIALE).getNombre() +
                facettesEnrichies.get(Formation.CHAMBRE_SOCIALE).getNombre();

            facetteCourante.setLabel(Formation.CHAMBRE_CIVILE_TOUS.getValue());
            facetteCourante.setNombre(TousChambreCivile);
            facettesEnrichies.put(Formation.CHAMBRE_CIVILE_TOUS, facetteCourante);
        }


      }

      dto.setValues(facettesEnrichies);

      return dto;

  }

  public static ResultContainerDTO buildResponseForView(SearchResponseDTO response,
                                                        Date dateVersion, String typeRecherche, DateFormat dateFormat) {
      ResultContainerDTO dto = new ResultContainerDTO();

      dto.setTotalResultNumber(response.getTotalResultNumber());
      dto.setResults(buildListResultsForView(response.getResults(), dateVersion, typeRecherche, dateFormat));
      dto.setTypePagination(response.getTypePagination());

      return dto;
  }

  public static AccoResultContainerDTO buildAccoResponseForView(SearchResponseDTO response,
        Date dateVersion) {
      AccoResultContainerDTO dto = new AccoResultContainerDTO();

      dto.setTotalResultNumber(response.getTotalResultNumber());
      dto.setResults(buildListAccoResultsForView(response.getResults(), dateVersion, ((DateFormat) new SimpleDateFormat(LegifranceDateUtils.DEFAULT_FORMAT))));
      dto.setTypePagination(response.getTypePagination());

      return dto;
  }

  public static Map<String, DetailFacetteDTO> loadChild(Facet facetEnfant, String[] facettes) {
      Map<String, DetailFacetteDTO> enfants = new TreeMap<>();
      for (Entry<String, Integer> itemEnfant : facetEnfant.getValues().entrySet()) {
        DetailFacetteDTO enfant = new DetailFacetteDTO();
        enfant.setLabel(itemEnfant.getKey());
        enfant.setNombre(itemEnfant.getValue());
        enfant.setCocheeEnFonctionListeFacettes(enfant.generateKeyFromLabel(), facettes,
              itemEnfant.getValue());
        enfants.put(enfant.generateKeyFromLabel(), enfant);
      }
      return enfants;
  }

  public static TitleDTO chooseBestTitle(List<SearchTitle> lstTitles) {
      TitleDTO dto = new TitleDTO();
      SearchTitle best = null;
      Comparator<SearchTitle> compTitle = (SearchTitle o1, SearchTitle o2) -> {
        String strStatut1 = o1 == null ? "" : o1.getLegalStatus();
        String strStatut2 = o2 == null ? "" : o2.getLegalStatus();

        EtatJuridique etat1 = EtatJuridique.getEnumFromString(strStatut1);
        EtatJuridique etat2 = EtatJuridique.getEnumFromString(strStatut2);

        if (etat1 == null && etat2 == null) {
            return 0;
        } else if (etat1 != null && etat2 != null) {
            return etat1.compareTo(etat2);
        } else if (etat1 != null && etat2 == null) {
            return 1;
        } else {
            return -1;
        }

      };

      // On tente de récupérer le meilleur titre selon le critère défini plus haut (état
      // juridique d'abord puis date de version)
      Optional<SearchTitle> optTitle = lstTitles.stream().sorted(compTitle).findFirst();
      // on devrait toujours trouver un élément à ce niveau mais on prévoit un fallback au cas où
      if (lstTitles.size() > 1 && optTitle.isPresent()) {
        best = optTitle.get();

      } else {
        best = lstTitles.get(0);

      }

      dto.setEndDate(best.getEndDate());
      dto.setStartDate(best.getStartDate());
      dto.setLegalStatus(best.getLegalStatus());
      dto.setId(best.getId());
      dto.setCid(best.getCid());
      dto.setTitle(best.getTitle());

      return dto;
  }

  private static void mapUrls(Date dateVersion, ResultDTO dto, DateFormat dateFormat) {
      String idTitle = dto.getTitles().get(0).getId();

      if (Base.LEGI.equals(dto.getOrigin())) {
        if (!"CODE".equalsIgnoreCase(dto.getNature())
              && StringUtils.isNotEmpty(dto.getTitles().get(0).getCid()) && dto.getTitles().get(0).getCid().startsWith("JORF")) {

            dto.setUrlInitVersion(URLBuilder.defineTextUrlForVersion(
                  dto.getTitles().get(0).getCid(), Base.JORF, null, new Date(), dateFormat));
        } else {
            dto.setUrlInitVersion(null);
        }

        dto.setUrlCurVersion(URLBuilder.defineTextUrlForVersion(dto.getTitles().get(0).getCid(),
              dto.getOrigin(), dto.getNature(), new Date(), dateFormat));

      }
      if (Base.LEGI.equals(dto.getOrigin()) || Base.JORF.equals(dto.getOrigin())) {
        idTitle = dto.getTitles().get(0).getCid();
      }

      // Si on a une date en paramètre on l'utilise, sinon on force la date du texte
      if (dateVersion != null) {
        dto.setUrl(URLBuilder.defineTextUrlForVersion(idTitle, dto.getOrigin(), dto.getNature(),
              dateVersion, dateFormat));
      } else {
        EtatJuridique etat = EtatJuridique
              .getEnumFromString(dto.getTitles().get(0).getLegalStatus());
        Calendar dateConsult = Calendar.getInstance();

        if (etat.isEtatFin()) {
            dateConsult = LegifranceDateUtils.asCalendar(dto.getTitles().get(0).getEndDate());
            dateConsult.add(Calendar.DAY_OF_MONTH, -1);
        } else if (EtatJuridique.VIGUEUR_DIFF.equals(etat)) {
            dateConsult = LegifranceDateUtils.asCalendar(dto.getTitles().get(0).getStartDate());
        }

        dto.setUrl(URLBuilder.defineTextUrlForVersion(idTitle, dto.getOrigin(), dto.getNature(),
              dateConsult.getTime(), dateFormat));

        if (Base.JORF.equals(dto.getOrigin())) {
          dto.setUrlInitVersion(dto.getUrl());
            dto.setUrlCurVersion(URLBuilder.defineTextUrlForVersion(
                    dto.getTitles().get(0).getCid(), Base.LEGI, null, new Date(), dateFormat));
        }
      }
  }

  public static ResultDTO buildResultForView(SearchResult res, Date dateVersion, String typeRecherche, DateFormat dateFormat) {

      ResultDTO dto = new ResultDTO();

      if (res.getTitles() != null && !res.getTitles().isEmpty()) {
        TitleDTO title = chooseBestTitle(res.getTitles());
        dto.getTitles().add(title);

        if (res.getType() != null && res.getType().contains("circulaire")) {
            dto.setOrigin(Base.CIRC, dateFormat);
        } else {
            dto.setOrigin(Base.getBaseFromString(res.getOrigin(), title.getId()), dateFormat);
        }
      }
      dto.setAdditionalResult(res.getAdditionalResult());

      dto.setNature(res.getNature());
      dto.setType(res.getType());

      dto.setText(res.getText());

      dto.setContent(buildListContainer(res.getSections(), dto, dateVersion, typeRecherche, dateFormat));
      dto.setNum(res.getNum());
      dto.setNor(res.getNor());

      dto.setDateTexte(res.getDate());
      dto.setDatePublication(res.getDatePublication());
      dto.getKeywords().addAll(res.getMotsCles());
      dto.getAppellations().addAll(res.getAppellations());
      dto.setAttachmentId(res.getIdAttachment());
      dto.setAttachmentSize(res.getSizeAttachment());
      dto.setHasMoreArticle(res.isMoreArticle());

      dto.getResumePrincipal().addAll(res.getResumePrincipal());
      dto.getAutreResume().addAll(res.getAutreResume());

      //Kali
      if (Base.KALI.equals(dto.getOrigin()) && res.getDescriptionFusionHtml()!=null) {
        dto.setDescriptionFusionHtml(res.getDescriptionFusionHtml());
      }

      if (Base.JORF.equals(dto.getOrigin())) {
        dto.setJorfText(res.getJorfText());
        if (StringUtils.isNotBlank(res.getNumParution()) && res.getDatePublication() != null) {
            String datePubli = LegifranceDateUtils.getDate(res.getDatePublication(), "yyyy/MM/dd");
            dto.setJorfUrl("/jorf/jo/" + datePubli + "/" + res.getNumParution());
        } else {
            dto.setJorfUrl("");
        }
      }

      if (!dto.getTitles().isEmpty()) {
        mapUrls(dateVersion, dto, dateFormat);
      }

      if (res.getDossiersLegislatifs() != null) {
        dto.getDossiersLegislatifs().addAll(res.getDossiersLegislatifs());
      }

      return dto;
  }

  public static List<ContainerDTO> buildListContainer(Set<SearchSection> lstSec, ResultDTO parent,
                                                      Date dateVersion, String typeRecherche, DateFormat dateFormat) {
      List<ContainerDTO> lstContent = new ArrayList<>();
      for (SearchSection s : lstSec) {
        lstContent.add(buildContainer(s, parent, dateVersion, typeRecherche, dateFormat));
      }

      return lstContent;

  }

  public static ContainerDTO buildContainer(SearchSection s, ResultDTO r, Date dateVersion, String typeRecherche, DateFormat dateFormat) {
      ContainerDTO dto = new ContainerDTO();
      Date dateSection;

      dto.setId(s.getId());
      dto.setTitle(s.getTitle());
      dto.setNature(r.getNature());
      dto.setOrigin(r.getOrigin());

      if(StringValidator.isVersionVigueurOrInit(s.getLegalStatus()) && LegifranceDateUtils.isDateOfTheDay(dateVersion)
          && (StringUtils.isEmpty(typeRecherche) || typeRecherche.equals(TypeRechercheFormat.DATE.getType()))) {
        dateSection = null;
      }else {
        if (dateVersion != null) {
            dateSection = dateVersion;
          }else {
            dateSection = s.getDateVersion();
          }
      }

      if (!r.getTitles().isEmpty()) {
        dto.setUrl(URLBuilder.defineSectionUrl(dto.getId(), dto.getOrigin(), r.getNature(),
              r.getTitles().get(0).getCid(), dateSection, dateFormat));
      }
      dto.setSnippet(buildListSnippet(s.getExtracts(), r, s.getId(), dateVersion, typeRecherche, dateFormat));

      return dto;

  }

  public static SnippetDTO buildSnippet(SearchExtract e, ResultDTO r, String sectionCid,
                                        Date dateVersion, String typeRecherche, DateFormat dateFormat) {
      SnippetDTO dto = new SnippetDTO();
      dto.setId(e.getId());
      dto.setNature(r.getNature());
      dto.setOrigin(r.getOrigin());
      dto.setTitle(computeArticleName(e));
      dto.setType(e.getType());
      dto.setValues(e.getValues());
      dto.setSearchFieldName(e.getSearchFieldName());

      if (r.getTitles() != null && !r.getTitles().isEmpty()) {
        if (dateVersion != null) {
          if(!StringValidator.isVersionVigueurOrInit(e.getLegalStatus()) || !LegifranceDateUtils.isDateOfTheDay(dateVersion)) {
            dto.setUrl(URLBuilder.defineArticleUrl(dto.getId(), dto.getOrigin(), r.getNature(),
                        r.getTitles().get(0).getCid(), sectionCid, dateVersion, dateFormat));
          }else {
            dto.setUrl(URLBuilder.defineArticleUrl(dto.getId(), dto.getOrigin(), r.getNature(),
                        r.getTitles().get(0).getCid(), sectionCid, null, dateFormat));
          }

        } else {

            if (e.getLegalStatus() != null && e.getLegalStatus().isEtatFin()
                  && e.getDateVersion() != null) {
              Calendar cal = Calendar.getInstance();
              cal.setTime(e.getDateVersion());
              cal.add(Calendar.DAY_OF_MONTH, -1);

              dto.setUrl(URLBuilder.defineArticleUrl(dto.getId(), dto.getOrigin(), r.getNature(),
                    r.getTitles().get(0).getCid(), sectionCid, cal.getTime(), dateFormat));
            } else if ("CODE".equals(r.getNature()) && e.getDateDebut() != null
                  && e.getDateFin() != null && e.getDateDebut().compareTo(new Date()) <= 0
                  && e.getDateFin().compareTo(new Date()) > 0) {

              if(StringUtils.isNotEmpty(typeRecherche) && typeRecherche.equals(TypeRechercheFormat.ETAT.getType()) && !LegifranceDateUtils.isDateOfTheDay(e.getDateVersion())) {
                dto.setUrl(URLBuilder.defineArticleUrl(dto.getId(), dto.getOrigin(), r.getNature(),
                    r.getTitles().get(0).getCid(), sectionCid, e.getDateVersion(), dateFormat));
              }else {
                dto.setUrl(URLBuilder.defineArticleUrl(dto.getId(), dto.getOrigin(), r.getNature(),
                    r.getTitles().get(0).getCid(), sectionCid, null, dateFormat));
              }
            } else if ("CODE".equals(r.getNature()) && e.getDateFin() != null
                  && EtatJuridique.DISJOINT.equals(e.getLegalStatus())) {
              Calendar cal = Calendar.getInstance();
              cal.setTime(e.getDateFin());
              cal.add(Calendar.DAY_OF_MONTH, -1);

              dto.setUrl(URLBuilder.defineArticleUrl(dto.getId(), dto.getOrigin(), r.getNature(),
                    r.getTitles().get(0).getCid(), sectionCid, cal.getTime(), dateFormat));
            } else if(dto.getOrigin() != null && e.getLegalStatus() != null && Base.LEGI.equals(dto.getOrigin())
                && EtatJuridique.VIGUEUR.equals(e.getLegalStatus())) {

              if(StringUtils.isNotEmpty(typeRecherche) && typeRecherche.equals(TypeRechercheFormat.ALL.getType())){
                dto.setUrl(URLBuilder.defineArticleUrl(dto.getId()));
              }else {
                if(e.getDateVersion()!=null && !LegifranceDateUtils.isDateOfTheDay(e.getDateVersion())){
                  dto.setUrl(URLBuilder.defineArticleUrl(dto.getId(), e.getDateVersion(), dateFormat));
                } else {
                  dto.setUrl(URLBuilder.defineArticleUrl(dto.getId()));
                }
              }
            } else {
              if(!StringValidator.isVersionVigueurOrInit(e.getLegalStatus()) || !LegifranceDateUtils.isDateOfTheDay(e.getDateVersion())) {
                  dto.setUrl(URLBuilder.defineArticleUrl(dto.getId(), dto.getOrigin(), r.getNature(),
                          r.getTitles().get(0).getCid(), sectionCid, e.getDateDebut(), dateFormat));

                  //[ALM-1172] à ne pas traiter pour le moment
                  /*if (!EtatJuridique.MODIFIE_MORT_NE.equals(e.getLegalStatus()) && e.getDateDebut() != null) {
                      dto.setUrl(URLBuilder.defineArticleUrl(dto.getId(), dto.getOrigin(), r.getNature(),
                              r.getTitles().get(0).getCid(), sectionCid, e.getDateDebut(), dateFormat));
                  }else {
                      if(EtatJuridique.MODIFIE_MORT_NE.equals(e.getLegalStatus()) && e.getDateDebut() != null) {
                        dto.setUrl(URLBuilder.defineArticleUrlMortNe(dto.getId(), dto.getOrigin(), r.getNature(), e.getDateDebut(), dateFormat));
                      } else {
                      dto.setUrl(URLBuilder.defineArticleUrl(dto.getId(), dto.getOrigin(), r.getNature(),
                              r.getTitles().get(0).getCid(), sectionCid, null, dateFormat));
                    }
                  }*/
                } else {
                  dto.setUrl(URLBuilder.defineArticleUrl(dto.getId(), dto.getOrigin(), r.getNature(),
                          r.getTitles().get(0).getCid(), sectionCid, null, dateFormat));
                }
            }
        }
      }

      if (e.getLegalStatus() != EtatJuridique.INITIALE
            && e.getLegalStatus() != EtatJuridique.SANS_ETAT) {

        dto.setJurisState(buildJurisState(e.getDateDebut(), e.getDateFin(), e.getLegalStatus()));
      }

      return dto;

  }

  public static String buildJurisState(Date dateDebut, Date dateFin, EtatJuridique eState) {
      StringBuilder state = new StringBuilder();
      StringBuilder action = new StringBuilder();
      SimpleDateFormat sdf = new SimpleDateFormat("dd MMMM yyyy", Locale.FRANCE);
      ReloadableResourceBundleMessageSource resourceBundle = new ReloadableResourceBundleMessageSource();

      resourceBundle.setBasename("messages/search");
      resourceBundle.setDefaultEncoding("UTF-8");
      if (dateDebut != null) {
        if (dateFin == null || LegifranceDateUtils.getNullValue().equals(dateFin)) {

            state.append(EtatJuridique.VIGUEUR.getPreposition());
            if (LegifranceDateUtils.getUndefinedValue().equals(dateDebut)) {
              state.append(resourceBundle.getMessage("result.jurisstate.futurdebut", null, null));
            } else if (!LegifranceDateUtils.getNullValue().equals(dateDebut)) {
              if (dateDebut.compareTo(new Date()) > 0) {
                  state.append(resourceBundle.getMessage("result.jurisstate.futur", null, null));
              } else {
                  state.append(resourceBundle.getMessage("result.jurisstate.date", null, null));
              }
              state.append(" ");
              state.append(sdf.format(dateDebut));
            }
        } else {
            state.append(EtatJuridique.VIGUEUR.getPreposition());
            state.append(
                  resourceBundle.getMessage("result.jurisstate.datebetween.start", null, null));
            state.append(" ");
            state.append(sdf.format(dateDebut));
            state.append(" ");
            if (LegifranceDateUtils.getUndefinedValue().equals(dateFin)) {
              state.append(resourceBundle.getMessage("result.jurisstate.datebetween.endNotDefined",
                    null, null));
            } else {
              state.append(
                    resourceBundle.getMessage("result.jurisstate.datebetween.end", null, null));
              state.append(" ");
              state.append(sdf.format(dateFin));
              if (eState.isEtatFin()) {
                  action.append(" (");
                  action.append(eState.getActionFinale());
                  action.append(")");
              }
            }
        }
      }

      return StringUtils.capitalize(state.toString().toLowerCase() + action.toString());
  }

  public static List<SnippetDTO> buildListSnippet(List<SearchExtract> lstExs, ResultDTO parent,
                                                  String sectionCid, Date dateVersion, String typeRecherche, DateFormat dateFormat) {
      List<SnippetDTO> lstSnippet = new ArrayList<>();
      for (SearchExtract e : lstExs) {
        lstSnippet.add(buildSnippet(e, parent, sectionCid, dateVersion, typeRecherche, dateFormat));
      }

      return lstSnippet;

  }

  public static List<ResultDTO> buildListResultsForView(List<SearchResult> lstResults,
                                                        Date dateVersion, String typeRecherche, DateFormat dateFormat) {
      List<ResultDTO> lstDTOs = new ArrayList<>();

      if (lstResults != null && !lstResults.isEmpty()) {
        for (SearchResult res : lstResults) {
            lstDTOs.add(buildResultForView(res, dateVersion, typeRecherche, dateFormat));
        }
      }

      return lstDTOs;
  }

  public static List<AccoResultDTO> buildListAccoResultsForView(List<SearchResult> lstResults,
                                                                Date dateVersion, DateFormat dateFormat) {
      List<AccoResultDTO> lstDTOs = new ArrayList<>();

      if (lstResults != null && !lstResults.isEmpty()) {
        for (SearchResult res : lstResults) {
            AccoResultDTO result = new AccoResultDTO(buildResultForView(res, dateVersion, null, dateFormat));

            if (result.getTitles() != null && !result.getTitles().isEmpty()) {
              if (!res.isConforme()) {
              result.getTitles().get(0).setTitle(
                    StringUtils.stripToEmpty(result.getTitles().get(0).getTitle()) + " (extrait)");
              } else {
                result.getTitles().get(0).setTitle(
                            StringUtils.stripToEmpty(result.getTitles().get(0).getTitle()) + " (texte intégral)");
              }
            }

            result.setConforme(res.isConforme());
            result.setRaisonSociale(res.getRaisonSociale());
            result.setDateSignature(res.getDateSignature());
            result.setDatePublication(res.getDateDiffusion());
            result.setReference(res.getReference());
            result.setThemes(res.getThemes());
            result.setText(res.getText());
            result.setIdcc(res.getIdcc());

            result.setContent(buildListContainer(res.getSections(), result, dateVersion, null, dateFormat));

            lstDTOs.add(result);
        }
      }

      return lstDTOs;
  }

  public static BannerResponse buildBannerForView(Map<String, Integer> bannerData) {
      BannerResponse dto = new BannerResponse();
      dto.setAll(bannerData.get("ALL"));
      dto.setCode(bannerData.get("CODE"));
      dto.setJorf(bannerData.get("JORF"));
      dto.setLawArticleDecree(bannerData.get("LAW_ARTICLE_DECREE"));
      dto.setCetat(bannerData.get("CETAT"));
      dto.setCnil(bannerData.get("CNIL"));
      dto.setConstit(bannerData.get("CONSTIT"));
      dto.setJufi(bannerData.get("JUFI"));
      dto.setJuri(bannerData.get("JURI"));
      dto.setKali(bannerData.get("KALI"));
      dto.setAcco(bannerData.get("ACCO"));

      return dto;
  }

  public static SearchRequestDTO buildAllSearch(SearchAllForm form,
        Map<String, String[]> facettes) {
      SearchRequestDTO request = new SearchRequestDTO();

      RechercheSpecifiqueDTO recherche = buildFondSearch(form);

      request.setRecherche(recherche);

      request.setFond(FondRecherche.ALL);

      if (facettes.get(AllFacet.FOND.getField()) != null) {
        FiltreDTO filtreFond = new FiltreDTO();
        filtreFond.setFacette(AllFacet.FOND.toString());
        filtreFond.setValeurs(Lists.newArrayList(facettes.get(AllFacet.FOND.getField())));
        request.getRecherche().getFiltres().add(filtreFond);
      }

      return request;

  }

  public static PaginatedSearchRequest buildPaginatedSearch(SearchForm form) {
      PaginatedSearchRequest search = new PaginatedSearchRequest();

      search.setPageNumber(form.getPage());
      search.setPageSize(form.getPageSize());

      if (form.getQuery() != null) {
        String query = AdvancedSearchUtil.getInstance()
              .generateStringFromGroupDto(form.getQuery().getGroup(), true);
        search.setSearchText(query);
      }
      return search;
  }

  public static RechercheSpecifiqueDTO buildFondSearch(SearchForm form) {
      RechercheSpecifiqueDTO search = new RechercheSpecifiqueDTO();
      search.setPageNumber(form.getPage());
      search.setPageSize(form.getPageSize());
      search.setFromAdvancedRecherche(form.getAdvancedSearch());
      if (StringUtils.isNoneBlank(form.getSortValue())) {
        search.setSort(form.getSortValue());
      }
      if (StringUtils.isNoneBlank(form.getSecondSortValue())) {
          search.setSecondSort(form.getSecondSortValue());
      }
      if (form.getQuery() != null && form.getQuery().getGroup() != null) {
        search.setChamps(generateDTOFromQuery(form.getQuery()));
        search.setOperateur(form.getQuery().getGroup().getOperator().getOperator());
      }

      return search;
  }

  /**
   * Methode permettant de construire la requete de recherche pour un fonds CNIL.
   *
   * @param form Formulaire de recherche pour le fonds CNIL.
   * @param facettes Facettes pour le fonds CNIL.
   * @return La requete de recherche pour un fonds CNIL.
   */
  public static SearchRequestDTO buildCNILSearch(SearchCnilForm form, Map<String, String[]> facettes) {
    RechercheSpecifiqueDTO search = buildFondSearch(form);
    SearchRequestDTO request = new SearchRequestDTO();
    List<FiltreDTO> filters = new ArrayList<>();
    if (StringUtils.isNotBlank(form.getTimeInterval())) {
      FiltreDTO filter = new FiltreDTO();
      filter.setFacette(CnilFacet.DATE_DELIB.toString());
      filter.setDates(new DatePeriod(form.getTimeInterval()));
      filters.add(filter);
    }
    // Ajout des possibles valeurs selectionnees dans les facettes de type
    // et nature de deliberation.
    if (facettes.get(CnilFacet.TYPE.getField()) != null) {
          FiltreDTO filter = new FiltreDTO();
          filter.setFacette(CnilFacet.TYPE.toString());
          filter.setValeurs(Lists.newArrayList(facettes.get(CnilFacet.TYPE.getField())));
          filters.add(filter);
        }
    if (facettes.get(CnilFacet.NATURE_DELIB.getField()) != null) {
          FiltreDTO filter = new FiltreDTO();
          filter.setFacette(CnilFacet.NATURE_DELIB.toString());
          filter.setValeurs(Lists.newArrayList(facettes.get(CnilFacet.NATURE_DELIB.getField())));
          filters.add(filter);
        }
    if (StringUtils.isNotEmpty(form.getNor())) {
      FiltreDTO filter = new FiltreDTO();
      filter.setFacette(CnilFacet.NOR.toString());
      filter.setValeurs(Lists.newArrayList(form.getNor()));
      filters.add(filter);
    }
    if (StringUtils.isNotEmpty(form.getNumeroDelib())) {
      FiltreDTO filter = new FiltreDTO();
      filter.setFacette(CnilFacet.NUMERO_DELIB.toString());
      filter.setValeurs(Lists.newArrayList(form.getNumeroDelib()));
      filters.add(filter);

    }
    search.setFiltres(filters);
    request.setRecherche(search);
    request.setFond(FondRecherche.CNIL);
    return request;
  }

  public static SearchRequestDTO buildJuriSearch(SearchJuriForm form,
        Map<String, String[]> facettes) {
      SearchRequestDTO request = new SearchRequestDTO();
      List<FiltreDTO> listFiltres = new ArrayList<>();
      RechercheSpecifiqueDTO search = buildFondSearch(form);

      // On envoie les infos de dates de decision
      if (StringUtils.isNotBlank(form.getDateDecision())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(JuriFacet.DATE_DECISION.toString());
        filtre.setDates(new DatePeriod(form.getDateDecision()));
        listFiltres.add(filtre);
      }

      if (StringUtils.isNotBlank(form.getAnneeBulletin())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(JuriFacet.ANNEE_BULLETIN.toString());
        filtre.setValeurs(Lists.newArrayList(form.getAnneeBulletin()));
        listFiltres.add(filtre);
      }

      if (StringUtils.isNotBlank(form.getNumeroBulletin())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(JuriFacet.NUM_BULLETIN.toString());
        filtre.setValeurs(Lists.newArrayList(form.getNumeroBulletin()));
        listFiltres.add(filtre);
      }

      if (StringUtils.isNotBlank(form.getEcli())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(JuriFacet.ECLI.toString());
        filtre.setValeurs(Lists.newArrayList(form.getEcli()));
        listFiltres.add(filtre);
      }

      if (StringUtils.isNotBlank(form.getNumeroAffaire())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(JuriFacet.NUM_AFFAIRE.toString());
        filtre.setValeurs(Lists.newArrayList(form.getNumeroAffaire()));
        listFiltres.add(filtre);
      }

      if (StringUtils.isNotBlank(form.getDateDecisionAttaquee())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(JuriFacet.DATE_DECISION_ATTAQUEE.toString());
        filtre.setDates(new DatePeriod(form.getDateDecisionAttaquee()));
        listFiltres.add(filtre);
      }

      if (StringUtils.isNotBlank(form.getLieuDecisionAttaquee())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(JuriFacet.LIEU_DECISION.toString());
        filtre.setValeurs(Lists.newArrayList(form.getLieuDecisionAttaquee()));
        listFiltres.add(filtre);
      }

      if (StringUtils.isNotBlank(form.getSiegeJuridiction())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(JuriFacet.PREMIER_DEGRE_SIEGE.toString());
        filtre.setValeurs(Lists.newArrayList(form.getSiegeJuridiction()));
        listFiltres.add(filtre);
      }

      if (facettes.get(JuriFacet.CASSATION_NATURE_DECISION.getField()) != null) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(JuriFacet.CASSATION_NATURE_DECISION.toString());
        filtre.setValeurs(
              Lists.newArrayList(facettes.get(JuriFacet.CASSATION_NATURE_DECISION.getField())));
        listFiltres.add(filtre);
      }

      if (facettes.get(JuriFacet.CASSATION_FORMATION.getField()) != null) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(JuriFacet.CASSATION_FORMATION.toString());
        filtre.setValeurs(
              Lists.newArrayList(facettes.get(JuriFacet.CASSATION_FORMATION.getField())));
        listFiltres.add(filtre);
      }

      if (facettes.get(JuriFacet.CASSATION_DECISION_ATTAQUEE.getField()) != null) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(JuriFacet.CASSATION_DECISION_ATTAQUEE.toString());
        filtre.setValeurs(
              Lists.newArrayList(facettes.get(JuriFacet.CASSATION_DECISION_ATTAQUEE.getField())));
        listFiltres.add(filtre);
      }

      if (facettes.get(JuriFacet.CASSATION_TYPE_PUBLICATION_BULLETIN.getField()) != null) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(JuriFacet.CASSATION_TYPE_PUBLICATION_BULLETIN.toString());
        filtre.setValeurs(Lists.newArrayList(
              facettes.get(JuriFacet.CASSATION_TYPE_PUBLICATION_BULLETIN.getField())));
        listFiltres.add(filtre);
      }

      if (facettes.get(JuriFacet.APPEL_SIEGE_APPEL.getField()) != null) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(JuriFacet.APPEL_SIEGE_APPEL.toString());
        filtre.setValeurs(
              Lists.newArrayList(facettes.get(JuriFacet.APPEL_SIEGE_APPEL.getField())));
        listFiltres.add(filtre);
      }

      if (facettes.get(JuriFacet.PREMIER_DEGRE_TYPE_JURIDICTION.getField()) != null) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(JuriFacet.PREMIER_DEGRE_TYPE_JURIDICTION.toString());
        filtre.setValeurs(Lists
              .newArrayList(facettes.get(JuriFacet.PREMIER_DEGRE_TYPE_JURIDICTION.getField())));
        listFiltres.add(filtre);
      }

      if (facettes.get(JuriFacet.JURIDICTION_JUDICIAIRE.getField()) != null) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(JuriFacet.JURIDICTION_JUDICIAIRE.toString());
        filtre.setValeurs(
              Lists.newArrayList(facettes.get(JuriFacet.JURIDICTION_JUDICIAIRE.getField())));
        listFiltres.add(filtre);
      }

      if (facettes.get(JuriFacet.PDC_CHECKBOX_RESTREINDRE_ARRET.getField()) != null) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(JuriFacet.PDC_CHECKBOX_RESTREINDRE_ARRET.toString());
        filtre.setValeurs(
                Lists.newArrayList(facettes.get(JuriFacet.PDC_CHECKBOX_RESTREINDRE_ARRET.getField())));
        listFiltres.add(filtre);
      }

      // On envoie les infos de pdc arbo
      if (StringUtils.isNotBlank(form.getPdcArbo())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(JuriFacet.PDC_SEARCH_IN_ARBRO.toString());
        filtre.setValeurs(Lists.newArrayList(form.getPdcArbo()));
        listFiltres.add(filtre);
      }

      // On envoie les infos de pdc arbo
      if (StringUtils.isNotBlank(form.getPdcArboId())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(JuriFacet.PDC_SEARCH_IN_ARBRO_BY_ID.toString());
        filtre.setValeurs(Lists.newArrayList(form.getPdcArboId()));
        listFiltres.add(filtre);
      }

      search.setFiltres(listFiltres);
      request.setRecherche(search);
      request.setFond(FondRecherche.JURI);

      return request;
  }

  public static SearchRequestDTO buildConstitSearch(SearchConstitForm form,
        Map<String, String[]> facettes) {
      SearchRequestDTO request = new SearchRequestDTO();
      request.setRecherche(buildFondSearch(form));

      request.setFond(FondRecherche.CONSTIT);

      List<FiltreDTO> listFiltres = new ArrayList<>();

      if (StringUtils.isNotBlank(form.getDateDecision())) {
        FiltreDTO filtreDateDecision = new FiltreDTO();
        filtreDateDecision.setFacette(ConstitFacet.DATE_DECISION.toString());
        filtreDateDecision.setDates(new DatePeriod(form.getDateDecision()));
        listFiltres.add(filtreDateDecision);
      }

      if (StringUtils.isNotBlank(form.getDateLoiDef())) {
        FiltreDTO filtreDateDecision = new FiltreDTO();
        filtreDateDecision.setFacette(ConstitFacet.DATE_LOI.toString());
        filtreDateDecision.setDates(new DatePeriod(form.getDateLoiDef()));
        listFiltres.add(filtreDateDecision);
      }

      if (StringUtils.isNotBlank(form.getNumLoiDef())) {
        FiltreDTO filtreDateDecision = new FiltreDTO();
        filtreDateDecision.setFacette(ConstitFacet.NUM_LOI.toString());
        filtreDateDecision.setValeurs(Lists.newArrayList(form.getNumLoiDef()));
        listFiltres.add(filtreDateDecision);
      }

      if (StringUtils.isNotBlank(form.getNumeroDecision())) {
        FiltreDTO filtreNumeroDecision = new FiltreDTO();
        filtreNumeroDecision.setFacette(ConstitFacet.NUMERO_DECISION.toString());
        filtreNumeroDecision.setValeurs(Lists.newArrayList(form.getNumeroDecision()));
        listFiltres.add(filtreNumeroDecision);
      }

      if (StringUtils.isNotBlank(form.getNor())) {
        FiltreDTO filtreNor = new FiltreDTO();
        filtreNor.setFacette(ConstitFacet.NOR.toString());
        filtreNor.setValeurs(Lists.newArrayList(form.getNor()));
        listFiltres.add(filtreNor);
      }

      if (StringUtils.isNotBlank(form.getTitre())) {
        FiltreDTO filtreTitre = new FiltreDTO();
        filtreTitre.setFacette(ConstitFacet.TITRE.toString());
        filtreTitre.setValeurs(Lists.newArrayList(form.getTitre()));
        listFiltres.add(filtreTitre);
      }

      if (StringUtils.isNotBlank(form.getTitreDeferee())) {
        FiltreDTO filtreTitreDeferee = new FiltreDTO();
        filtreTitreDeferee.setFacette(ConstitFacet.TITRE_DEFEREE.toString());
        filtreTitreDeferee.setValeurs(Lists.newArrayList(form.getTitreDeferee()));
        listFiltres.add(filtreTitreDeferee);
      }

      if (StringUtils.isNotBlank(form.getDateLoiDef())) {
        FiltreDTO filtreDateLoiDef = new FiltreDTO();
        filtreDateLoiDef.setFacette(ConstitFacet.DATE_LOI.toString());
        filtreDateLoiDef.setValeurs(Lists.newArrayList(form.getDateLoiDef()));
        listFiltres.add(filtreDateLoiDef);
      }

      if (StringUtils.isNotBlank(form.getNumLoiDef())) {
        FiltreDTO filtreNumLoiDef = new FiltreDTO();
        filtreNumLoiDef.setFacette(ConstitFacet.NUM_LOI.toString());
        filtreNumLoiDef.setValeurs(Lists.newArrayList(form.getNumLoiDef()));
        listFiltres.add(filtreNumLoiDef);
      }

      if (facettes.get(ConstitFacet.NATURE_AUTRE.getName()) != null
            && facettes.get(ConstitFacet.NATURE_AUTRE.getName()).length > 0) {
        FiltreDTO filtreNature = new FiltreDTO();
        filtreNature.setFacette(ConstitFacet.NATURE_AUTRE.toString());
        filtreNature
              .setValeurs(Lists.newArrayList(facettes.get(ConstitFacet.NATURE_AUTRE.getName())));
        listFiltres.add(filtreNature);

        FiltreDTO filtreTypeDecision = new FiltreDTO();
        filtreTypeDecision.setFacette(ConstitFacet.TYPE_DECISION.toString());
        filtreTypeDecision.setValeurs(Lists.newArrayList(TypeDecision.AUTRE.getLabel()));
        listFiltres.add(filtreTypeDecision);
      }

      if (facettes.get(ConstitFacet.NATURE_CONSTIT.getName()) != null
            && facettes.get(ConstitFacet.NATURE_CONSTIT.getName()).length > 0) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(ConstitFacet.NATURE_CONSTIT.toString());
        filtre.setValeurs(Lists.newArrayList(facettes.get(ConstitFacet.NATURE_CONSTIT.getName())));
        listFiltres.add(filtre);

        FiltreDTO filtreTypeDecision = new FiltreDTO();
        filtreTypeDecision.setFacette(ConstitFacet.TYPE_DECISION.toString());
        filtreTypeDecision.setValeurs(Lists.newArrayList(TypeDecision.NORME.getLabel()));
        listFiltres.add(filtreTypeDecision);
      }

      if (facettes.get(ConstitFacet.NATURE_ELCT.getName()) != null
            && facettes.get(ConstitFacet.NATURE_ELCT.getName()).length > 0) {
        FiltreDTO filtreNature = new FiltreDTO();
        filtreNature.setFacette(ConstitFacet.NATURE_ELCT.toString());
        filtreNature
              .setValeurs(Lists.newArrayList(facettes.get(ConstitFacet.NATURE_ELCT.getName())));
        listFiltres.add(filtreNature);

        FiltreDTO filtreTypeDecision = new FiltreDTO();
        filtreTypeDecision.setFacette(ConstitFacet.TYPE_DECISION.toString());
        filtreTypeDecision
              .setValeurs(Lists.newArrayList(TypeDecision.CONTENTIEUX_ELECT.getLabel()));
        listFiltres.add(filtreTypeDecision);
      }

      if (facettes.get(ConstitFacet.NATURE_NORME_AUTRE.getName()) != null
            && facettes.get(ConstitFacet.NATURE_NORME_AUTRE.getName()).length > 0) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(ConstitFacet.NATURE_NORME_AUTRE.toString());
        filtre.setValeurs(
              Lists.newArrayList(facettes.get(ConstitFacet.NATURE_NORME_AUTRE.getName())));
        listFiltres.add(filtre);
      }

      if (facettes.get(ConstitFacet.SOLUTION_CONSTIT.getName()) != null
            && facettes.get(ConstitFacet.SOLUTION_CONSTIT.getName()).length > 0) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(ConstitFacet.SOLUTION_CONSTIT.toString());
        filtre.setValeurs(
              Lists.newArrayList(facettes.get(ConstitFacet.SOLUTION_CONSTIT.getName())));
        listFiltres.add(filtre);

        FiltreDTO filtreTypeDecision = new FiltreDTO();
        filtreTypeDecision.setFacette(ConstitFacet.TYPE_DECISION.toString());
        filtreTypeDecision.setValeurs(Lists.newArrayList(TypeDecision.NORME.getLabel()));
        listFiltres.add(filtreTypeDecision);
      }

      if (facettes.get(ConstitFacet.SOLUTION_ELECT.getName()) != null
            && facettes.get(ConstitFacet.SOLUTION_ELECT.getName()).length > 0) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(ConstitFacet.SOLUTION_ELECT.toString());
        filtre.setValeurs(Lists.newArrayList(facettes.get(ConstitFacet.SOLUTION_ELECT.getName())));
        listFiltres.add(filtre);

        FiltreDTO filtreTypeDecision = new FiltreDTO();
        filtreTypeDecision.setFacette(ConstitFacet.TYPE_DECISION.toString());
        filtreTypeDecision
              .setValeurs(Lists.newArrayList(TypeDecision.CONTENTIEUX_ELECT.getLabel()));
        listFiltres.add(filtreTypeDecision);
      }

      if (facettes.get(ConstitFacet.SOLUTION_AUTRE.getName()) != null
            && facettes.get(ConstitFacet.SOLUTION_AUTRE.getName()).length > 0) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(ConstitFacet.SOLUTION_AUTRE.toString());
        filtre.setValeurs(Lists.newArrayList(facettes.get(ConstitFacet.SOLUTION_AUTRE.getName())));
        listFiltres.add(filtre);

        FiltreDTO filtreTypeDecision = new FiltreDTO();
        filtreTypeDecision.setFacette(ConstitFacet.TYPE_DECISION.toString());
        filtreTypeDecision.setValeurs(Lists.newArrayList(TypeDecision.AUTRE.getLabel()));
        listFiltres.add(filtreTypeDecision);
      }
      request.getRecherche().getFiltres().addAll(listFiltres);

      return request;
  }

  public static SearchRequestDTO buildKaliSearch(SearchKaliForm form,
        Map<String, String[]> facettes) {
      SearchRequestDTO request = new SearchRequestDTO();
      List<FiltreDTO> listFiltres = new ArrayList<>();

      RechercheSpecifiqueDTO search = buildFondSearch(form);

      request.setFond(FondRecherche.KALI);

      if (StringUtils.isNotBlank(form.getDateSignature())) {
        FiltreDTO filtreDateSig = new FiltreDTO();
        filtreDateSig.setFacette(KaliFacet.DATE_SIGNATURE.toString());
        filtreDateSig.setDates(new DatePeriod(form.getDateSignature()));
        listFiltres.add(filtreDateSig);
      }

      if (StringUtils.isNotBlank(form.getDatePublication())) {
        FiltreDTO filtreDateSig = new FiltreDTO();
        filtreDateSig.setFacette(KaliFacet.DATE_PUBLICATION.toString());
        filtreDateSig.setDates(new DatePeriod(form.getDatePublication()));
        listFiltres.add(filtreDateSig);
      }

      if (StringUtils.isNotBlank(form.getDatePublicationTexteCite())) {
        FiltreDTO filtreDateSig = new FiltreDTO();
        filtreDateSig.setFacette(KaliFacet.DATE_PUBLI_TEXTE_CITE.toString());
        filtreDateSig.setDates(new DatePeriod(form.getDatePublicationTexteCite()));
        listFiltres.add(filtreDateSig);
      }

      if (facettes.get(KaliFacet.LEGAL_STATUS.getName()) != null) {
        FiltreDTO filtreEtat = new FiltreDTO();
        filtreEtat.setFacette(KaliFacet.LEGAL_STATUS.toString());
        filtreEtat.setValeurs(Lists.newArrayList(facettes.get(KaliFacet.LEGAL_STATUS.getName())));
        listFiltres.add(filtreEtat);
      }

      if (facettes.get(KaliFacet.ARTICLE_LEGAL_STATUS.getName()) != null) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(KaliFacet.ARTICLE_LEGAL_STATUS.toString());
        filtre.setValeurs(
              Lists.newArrayList(facettes.get(KaliFacet.ARTICLE_LEGAL_STATUS.getName())));
        listFiltres.add(filtre);
      }


      if (facettes.get(KaliFacet.TEXTE_BASE.getName()) != null) {
          FiltreDTO filtre = new FiltreDTO();
          filtre.setFacette(KaliFacet.TEXTE_BASE.toString());
          filtre.setValeurs(Lists.newArrayList(facettes.get(KaliFacet.TEXTE_BASE.getName())));
          listFiltres.add(filtre);
      }

      if (facettes.get(KaliFacet.ACTIVITE.getName()) != null) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(KaliFacet.ACTIVITE.toString());
        filtre.setValeurs(Lists.newArrayList(facettes.get(KaliFacet.ACTIVITE.getName())));
        listFiltres.add(filtre);
      }

      if (facettes.get(KaliFacet.ARTICLE_QUESTION_USUELLE.getName()) != null) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(KaliFacet.ARTICLE_QUESTION_USUELLE.toString());
        filtre.setValeurs(
              Lists.newArrayList(facettes.get(KaliFacet.ARTICLE_QUESTION_USUELLE.getName())));
        listFiltres.add(filtre);
      }

      if (facettes.get(KaliFacet.NOM_CODE_CITE.getName()) != null) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(KaliFacet.NOM_CODE_CITE.toString());
        filtre.setValeurs(Lists.newArrayList(facettes.get(KaliFacet.NOM_CODE_CITE.getName())));
        listFiltres.add(filtre);
      }

      if (facettes.get(KaliFacet.NATURE_TEXTE_CITE.getName()) != null) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(KaliFacet.NATURE_TEXTE_CITE.toString());
        filtre.setValeurs(Lists.newArrayList(facettes.get(KaliFacet.NATURE_TEXTE_CITE.getName())));
        listFiltres.add(filtre);
      }

      if (StringUtils.isNotBlank(form.getNor())) {
        FiltreDTO filtreNor = new FiltreDTO();
        filtreNor.setFacette(KaliFacet.NOR.toString());
        filtreNor.setValeurs(Lists.newArrayList(form.getNor()));
        listFiltres.add(filtreNor);
      }

      if (StringUtils.isNotBlank(form.getAdvancedTexteId())) {
        FiltreDTO filtreAdvancedTexteId = new FiltreDTO();
        filtreAdvancedTexteId.setFacette(KaliFacet.ADVANCED_TEXTE_ID.toString());
        filtreAdvancedTexteId.setValeurs(Lists.newArrayList(form.getAdvancedTexteId()));
        listFiltres.add(filtreAdvancedTexteId);
      }

      if (StringUtils.isNotBlank(form.getNumArticleCodeCite())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(KaliFacet.NUM_ARTICLE_CODE_CITE.toString());
        filtre.setValeurs(Lists.newArrayList(form.getNumArticleCodeCite()));
        listFiltres.add(filtre);
      }

      if (StringUtils.isNotBlank(form.getNumArticle())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(KaliFacet.ARTICLE_NUMERO.toString());
        filtre.setValeurs(Lists.newArrayList(form.getNumArticle()));
        listFiltres.add(filtre);
      }

      if (StringUtils.isNotBlank(form.getNumBo())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(KaliFacet.NUMERO_BO.toString());
        filtre.setValeurs(Lists.newArrayList(form.getNumBo()));
        listFiltres.add(filtre);
      }

      if (StringUtils.isNotBlank(form.getIdcc())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(KaliFacet.IDCC.toString());
        filtre.setValeurs(Lists.newArrayList(form.getIdcc()));
        listFiltres.add(filtre);
      }

      if (StringUtils.isNotBlank(form.getCodeNaf())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(KaliFacet.CODE_NAF_OU_APE.toString());
        filtre.setValeurs(Lists.newArrayList(form.getCodeNaf()));
        listFiltres.add(filtre);
      }

      if (StringUtils.isNotBlank(form.getNumTexte())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(KaliFacet.NUM_TEXTE_CITE.toString());
        filtre.setValeurs(Lists.newArrayList(form.getNumTexte()));
        listFiltres.add(filtre);
      }

      if (StringUtils.isNotBlank(form.getIdKaliCont())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(KaliFacet.IDCONTENEUR.toString());
        filtre.setValeurs(Lists.newArrayList(form.getIdKaliCont()));
        listFiltres.add(filtre);
      }

      search.setFiltres(listFiltres);
      search.setTypePagination(form.getTypePagination());

      request.setRecherche(search);

      return request;
  }

  public static SearchRequestDTO buildJorfSearch(SearchJorfForm form,
        Map<String, String[]> facettes) {
      SearchRequestDTO request = new SearchRequestDTO();

      RechercheSpecifiqueDTO search = buildFondSearch(form);

      List<FiltreDTO> listFiltres = new ArrayList<>();

      if (StringUtils.isNotBlank(form.getDatePublication())) {
        FiltreDTO filtreDatePub = new FiltreDTO();
        filtreDatePub.setFacette(JorfFacet.DATE_PUBLICATION.toString());
        filtreDatePub.setDates(new DatePeriod(form.getDatePublication()));
        listFiltres.add(filtreDatePub);
      }

      if (StringUtils.isNotBlank(form.getDateSignature())) {
        FiltreDTO filtreDateSig = new FiltreDTO();
        filtreDateSig.setFacette(JorfFacet.DATE_SIGNATURE.toString());
        filtreDateSig.setDates(new DatePeriod(form.getDateSignature()));
        listFiltres.add(filtreDateSig);
      }

      if (facettes.get(JorfFacet.NATURE.getField()) != null) {
        FiltreDTO filtreNature = new FiltreDTO();
        filtreNature.setFacette(JorfFacet.NATURE.toString());
        filtreNature.setValeurs(Lists.newArrayList(facettes.get(JorfFacet.NATURE.getField())));
        listFiltres.add(filtreNature);
      }

      if (facettes.get(JorfFacet.EMETTEUR.getField()) != null) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(JorfFacet.EMETTEUR.toString());
        filtre.setValeurs(Lists.newArrayList(facettes.get(JorfFacet.EMETTEUR.getField())));
        listFiltres.add(filtre);
      }

      if (facettes.get(JorfFacet.DELEGATION.getField()) != null) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(JorfFacet.DELEGATION.toString());
        filtre.setValeurs(Lists.newArrayList(facettes.get(JorfFacet.DELEGATION.getField())));
        listFiltres.add(filtre);
      }

      if (facettes.get(JorfFacet.DECORATION.getField()) != null) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(JorfFacet.DECORATION.toString());
        filtre.setValeurs(Lists.newArrayList(facettes.get(JorfFacet.DECORATION.getField())));
        listFiltres.add(filtre);
      }

      if (facettes.get(JorfFacet.AUTORITE.getField()) != null) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(JorfFacet.AUTORITE.toString());
        filtre.setValeurs(Lists.newArrayList(facettes.get(JorfFacet.AUTORITE.getField())));
        listFiltres.add(filtre);
      }

      if (StringUtils.isNotBlank(form.getNor())) {
        FiltreDTO filtreNor = new FiltreDTO();
        filtreNor.setFacette(JorfFacet.NOR.toString());
        filtreNor.setValeurs(Lists.newArrayList(form.getNor()));
        listFiltres.add(filtreNor);
      }

      if (StringUtils.isNotBlank(form.getAdvancedTexteId())) {
        FiltreDTO filtreAdvancedTexteId = new FiltreDTO();
        filtreAdvancedTexteId.setFacette(JorfFacet.ADVANCED_TEXTE_ID.toString());
        filtreAdvancedTexteId.setValeurs(Lists.newArrayList(form.getAdvancedTexteId()));
        listFiltres.add(filtreAdvancedTexteId);
      }

      if (StringUtils.isNotBlank(form.getNumArticle())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(JorfFacet.NUM_ARTICLE.toString());
        filtre.setValeurs(Lists.newArrayList(form.getNumArticle()));
        listFiltres.add(filtre);
      }

      if (StringUtils.isNotBlank(form.getNumTexte())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(JorfFacet.NUM_TEXTE.toString());
        filtre.setValeurs(Lists.newArrayList(form.getNumTexte()));
        listFiltres.add(filtre);
      }

      if (StringUtils.isNotBlank(form.getMinistere())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(JorfFacet.MINISTERE.toString());
        filtre.setValeurs(Lists.newArrayList(form.getMinistere()));
        listFiltres.add(filtre);
      }

      if (facettes.get(JorfFacet.ARTICLE_LEGAL_STATUS.getField()) != null) {
          FiltreDTO filtre = new FiltreDTO();
          filtre.setFacette(JorfFacet.ARTICLE_LEGAL_STATUS.toString());
          filtre.setValeurs(
                  Lists.newArrayList(facettes.get(JorfFacet.ARTICLE_LEGAL_STATUS.getField())));
          listFiltres.add(filtre);
      }

      search.setFiltres(listFiltres);

      search.setTypePagination(form.getTypePagination());
      request.setRecherche(search);
      request.setFond(FondRecherche.JORF);
      return request;

  }

  public static SearchRequestDTO buildLawDecreeLegalStatusSearch(SearchLawForm form,
        Map<String, String[]> facettes) {

      SearchRequestDTO request = new SearchRequestDTO();

      RechercheSpecifiqueDTO search = buildFondSearch(form);

      List<FiltreDTO> listFiltres = new ArrayList<>();

      if (StringUtils.isNotBlank(form.getDatePublication())) {
        FiltreDTO filtreDatePub = new FiltreDTO();
        filtreDatePub.setFacette(LawDecreeFacet.TEXT_DATE_PUBLICATION.toString());
        filtreDatePub.setDates(new DatePeriod(form.getDatePublication()));
        listFiltres.add(filtreDatePub);
      }

      if (StringUtils.isNotBlank(form.getDateSignature())) {
        FiltreDTO filtreDateSig = new FiltreDTO();
        filtreDateSig.setFacette(LawDecreeFacet.TEXT_DATE_SIGNATURE.toString());
        filtreDateSig.setDates(new DatePeriod(form.getDateSignature()));
        listFiltres.add(filtreDateSig);
      }

      if (facettes.get(LawDecreeFacet.TEXT_NATURE.getField()) != null) {
        FiltreDTO filtreNature = new FiltreDTO();
        filtreNature.setFacette(LawDecreeFacet.TEXT_NATURE.toString());
        filtreNature
              .setValeurs(Lists.newArrayList(facettes.get(LawDecreeFacet.TEXT_NATURE.getField())));
        listFiltres.add(filtreNature);
      }

      if (StringUtils.isNotBlank(form.getNor())) {
        FiltreDTO filtreNor = new FiltreDTO();
        filtreNor.setFacette(LawDecreeFacet.NOR.toString());
        filtreNor.setValeurs(Lists.newArrayList(form.getNor()));
        listFiltres.add(filtreNor);
      }

      if (StringUtils.isNotBlank(form.getAdvancedTexteId())) {
        FiltreDTO filtreAdvancedTexteId = new FiltreDTO();
        filtreAdvancedTexteId.setFacette(LawDecreeFacet.ADVANCED_TEXTE_ID.toString());
        filtreAdvancedTexteId.setValeurs(Lists.newArrayList(form.getAdvancedTexteId()));
        listFiltres.add(filtreAdvancedTexteId);
      }

      if (StringUtils.isNotBlank(form.getNumArticle())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(LawDecreeFacet.NUM_ARTICLE.toString());
        filtre.setValeurs(Lists.newArrayList(form.getNumArticle()));
        listFiltres.add(filtre);
      }

      if (StringUtils.isNotBlank(form.getNumTexte())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(LawDecreeFacet.NUM_TEXTE.toString());
        filtre.setValeurs(Lists.newArrayList(form.getNumTexte()));
        listFiltres.add(filtre);
      }

      if (facettes.get(LawDecreeFacet.TEXT_LEGAL_STATUS.getField()) != null) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(LawDecreeFacet.TEXT_LEGAL_STATUS.toString());
        filtre.setValeurs(
              Lists.newArrayList(facettes.get(LawDecreeFacet.TEXT_LEGAL_STATUS.getField())));
        listFiltres.add(filtre);
      }

      if (facettes.get(LawDecreeFacet.ARTICLE_LEGAL_STATUS.getField()) != null) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(LawDecreeFacet.ARTICLE_LEGAL_STATUS.toString());
        filtre.setValeurs(
              Lists.newArrayList(facettes.get(LawDecreeFacet.ARTICLE_LEGAL_STATUS.getField())));
        listFiltres.add(filtre);
      }

      search.setFiltres(listFiltres);

      request.setRecherche(search);
      search.setTypePagination(form.getTypePagination());
      request.setFond(FondRecherche.LODA_ETAT);

      return request;

  }

  public static SearchRequestDTO buildLawDecreeReleaseDateSearch(SearchLawForm searchLawForm,
        Map<String, String[]> facettes) {

      SearchRequestDTO request = new SearchRequestDTO();

      RechercheSpecifiqueDTO search = buildFondSearch(searchLawForm);

      List<FiltreDTO> listFiltres = new ArrayList<>();

      if (StringUtils.isNotBlank(searchLawForm.getDatePublication())) {
        FiltreDTO filtreDatePub = new FiltreDTO();
        filtreDatePub.setFacette(LawDecreeFacet.DATE_PUBLICATION.toString());
        filtreDatePub.setDates(new DatePeriod(searchLawForm.getDatePublication()));
        listFiltres.add(filtreDatePub);
      }

      if (StringUtils.isNotBlank(searchLawForm.getDateSignature())) {
        FiltreDTO filtreDateSig = new FiltreDTO();
        filtreDateSig.setFacette(LawDecreeFacet.DATE_SIGNATURE.toString());
        filtreDateSig.setDates(new DatePeriod(searchLawForm.getDateSignature()));
        listFiltres.add(filtreDateSig);
      }

      if (facettes.get(LawDecreeFacet.NATURE.getField()) != null) {
        FiltreDTO filtreNature = new FiltreDTO();
        filtreNature.setFacette(LawDecreeFacet.NATURE.toString());
        filtreNature
              .setValeurs(Lists.newArrayList(facettes.get(LawDecreeFacet.NATURE.getField())));
        listFiltres.add(filtreNature);
      }

      if (StringUtils.isNotBlank(searchLawForm.getNor())) {
        FiltreDTO filtreNor = new FiltreDTO();
        filtreNor.setFacette(LawDecreeFacet.NOR.toString());
        filtreNor.setValeurs(Lists.newArrayList(searchLawForm.getNor()));
        listFiltres.add(filtreNor);
      }

      if (StringUtils.isNotBlank(searchLawForm.getAdvancedTexteId())) {
        FiltreDTO filtreAdvancedTexteId = new FiltreDTO();
        filtreAdvancedTexteId.setFacette(LawDecreeFacet.ADVANCED_TEXTE_ID.toString());
        filtreAdvancedTexteId.setValeurs(Lists.newArrayList(searchLawForm.getAdvancedTexteId()));
        listFiltres.add(filtreAdvancedTexteId);
      }

      if (StringUtils.isNotBlank(searchLawForm.getNumArticle())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(LawDecreeFacet.NUM_ARTICLE.toString());
        filtre.setValeurs(Lists.newArrayList(searchLawForm.getNumArticle()));
        listFiltres.add(filtre);
      }

      if (StringUtils.isNotBlank(searchLawForm.getNumTexte())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(LawDecreeFacet.NUM_TEXTE.toString());
        filtre.setValeurs(Lists.newArrayList(searchLawForm.getNumTexte()));
        listFiltres.add(filtre);
      }

      if (searchLawForm.getDateVersionFormatted() != null) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(LawDecreeFacet.DATE_VERSION.toString());
        filtre.setSingleDate(searchLawForm.getDateVersionFormatted());

        listFiltres.add(filtre);
      }

      search.setFiltres(listFiltres);

      request.setRecherche(search);
      request.setFond(FondRecherche.LODA_DATE);
      search.setTypePagination(searchLawForm.getTypePagination());

      return request;

  }

  public static SearchRequestDTO buildCetatSearch(SearchCetatForm searchCetatForm,
        Map<String, String[]> facettes) {

      SearchRequestDTO request = new SearchRequestDTO();
      RechercheSpecifiqueDTO search = buildFondSearch(searchCetatForm);

      List<FiltreDTO> listFiltres = new ArrayList<>();

      // On envoie les infos de dates de decision et versement
      if (StringUtils.isNotBlank(searchCetatForm.getDateDecision())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(CetatFacet.DATE_DECISION.toString());
        filtre.setDates(new DatePeriod(searchCetatForm.getDateDecision()));
        listFiltres.add(filtre);
      }

      if (StringUtils.isNotBlank(searchCetatForm.getDateVersement())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(CetatFacet.DATE_VERSEMENT.toString());
        filtre.setDates(new DatePeriod(searchCetatForm.getDateVersement()));
        listFiltres.add(filtre);
      }

      if (StringUtils.isNotBlank(searchCetatForm.getEcli())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(CetatFacet.ECLI.toString());
        filtre.setValeurs(Lists.newArrayList(searchCetatForm.getEcli()));
        listFiltres.add(filtre);
      }

      if (StringUtils.isNotBlank(searchCetatForm.getNumeroDecision())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(CetatFacet.NUMERO_DECISION.toString());
        filtre.setValeurs(Lists.newArrayList(searchCetatForm.getNumeroDecision()));
        listFiltres.add(filtre);
      }

      if (facettes.get(CetatFacet.PUBLICATION_RECUEIL.getField()) != null) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(CetatFacet.PUBLICATION_RECUEIL.toString());
        filtre.setValeurs(
              Lists.newArrayList(facettes.get(CetatFacet.PUBLICATION_RECUEIL.getField())));
        listFiltres.add(filtre);
      }

      if (facettes.get(CetatFacet.JURIDICTION_NATURE.getField()) != null) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(CetatFacet.JURIDICTION_NATURE.toString());
        filtre.setMultiValeurs(
              facettesChargeurWithChild(CetatFacet.JURIDICTION_NATURE.getField(), facettes));
        listFiltres.add(filtre);
      }

      if (facettes.get(CetatFacet.PDC_CHECKBOX_RESTREINDRE_ARRET.getField()) != null) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(CetatFacet.PDC_CHECKBOX_RESTREINDRE_ARRET.toString());
        filtre.setValeurs(
                Lists.newArrayList(facettes.get(CetatFacet.PDC_CHECKBOX_RESTREINDRE_ARRET.getField())));
        listFiltres.add(filtre);
      }

      // On envoie les infos de pdc arbo
      if (StringUtils.isNotBlank(searchCetatForm.getPdcArbo())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(CetatFacet.PDC_SEARCH_IN_ARBRO.toString());
        filtre.setValeurs(Lists.newArrayList(searchCetatForm.getPdcArbo()));
        listFiltres.add(filtre);
      }

      // On envoie les infos de pdc arbo
      if (StringUtils.isNotBlank(searchCetatForm.getPdcArboId())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(CetatFacet.PDC_SEARCH_IN_ARBRO_BY_ID.toString());
        filtre.setValeurs(Lists.newArrayList(searchCetatForm.getPdcArboId()));
        listFiltres.add(filtre);
      }

      search.setFiltres(listFiltres);
      request.setRecherche(search);
      request.setFond(FondRecherche.CETAT);
      return request;

  }

  private static void facettesChargeur(List<String> listeACharger, String[] tableauSource) {
      if (tableauSource != null) {
        for (int i = 0; i < tableauSource.length; i++) {
            listeACharger.add(tableauSource[i]);
        }
      }
  }

  private static Map<String, List<String>> facettesChargeurWithChild(String source,
        Map<String, String[]> facettes) {
      Map<String, List<String>> facette = new HashMap<String, List<String>>();
      if (source != null && facettes.get(source) != null) {
        String[] listValue = facettes.get(source);
        for (int i = 0; i < listValue.length; i++) {
            List<String> listEnfant = new ArrayList<>();

            String[] enfantSelect = facettes.get(listValue[i]);
            if (enfantSelect != null) {
              for (String enfant : enfantSelect) {
                  listEnfant.add(enfant);
              }
            }
            facette.put(listValue[i], listEnfant);
        }
      }
      return facette;
  }

  public static CodeSearchRequest buildCodeSearch(CodeSearchRequest search, SearchCodeForm form,
        String[] facetteCode) {

      search.setDate(form.getDefaultDateRequest());
      search.setPageNumber(form.getPage());
      search.setPageSize(form.getPageSize());
      search.setNumArticle(form.getNumArticle());

      if (form.getQuery() != null) {
        String query = AdvancedSearchUtil.getInstance()
              .generateStringFromGroupDto(form.getQuery().getGroup(), true);
        search.setSearchText(query);
      }

      facettesChargeur(search.getNomsCode(), facetteCode);

      return search;

  }

  public static RestrictedSearchRequest buildRestrictedSearch(String query, Date versionDate,
        String... docCollections) {
      RestrictedSearchRequest search = buildRestrictedSearch(query, versionDate);

      if (docCollections != null && docCollections.length > 0) {
        search.getDocCollections().addAll(Arrays.asList(docCollections));
      }

      return search;

  }

  public static RestrictedSearchRequest buildRestrictedSearch(String query, Date versionDate) {
      RestrictedSearchRequest search = new RestrictedSearchRequest();
      search.setDate(versionDate);
      search.setSearchText(query);
      return search;

  }

  public static SearchRequest buildSimpleSearch(String query, Date versionDate) {
      SearchRequest search = new SearchRequest();

      search.setDate(versionDate);
      search.setSearchText(query);

      return search;

  }

  public static SearchRequestDTO buildCodeReleaseDate(SearchCodeForm form,
        Map<String, String[]> facettes) {

      SearchRequestDTO request = new SearchRequestDTO();

      RechercheSpecifiqueDTO search = buildFondSearch(form);

      List<FiltreDTO> listFiltres = new ArrayList<>();

      if (facettes.get(CodeFacet.NOM_CODE.getField()) != null) {
        FiltreDTO filtreNature = new FiltreDTO();
        filtreNature.setFacette(CodeFacet.NOM_CODE.toString());
        filtreNature.setValeurs(Lists.newArrayList(facettes.get(CodeFacet.NOM_CODE.getField())));
        listFiltres.add(filtreNature);
      }

      if (StringUtils.isNotBlank(form.getNumArticle())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(CodeFacet.NUM_ARTICLE.toString());
        filtre.setValeurs(Lists.newArrayList(form.getNumArticle()));
        listFiltres.add(filtre);
      }

      if (form.getDateVersionFormatted() != null) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(CodeFacet.DATE_VERSION.toString());
        filtre.setSingleDate(form.getDateVersionFormatted());

        listFiltres.add(filtre);
      }

      search.setFiltres(listFiltres);
      search.setTypePagination(form.getTypePagination());

      request.setRecherche(search);
      request.setFond(FondRecherche.CODE_DATE);

      return request;
  }

  public static SearchRequestDTO buildCodeLegalStatus(SearchCodeForm form,
        Map<String, String[]> facettes) {
      SearchRequestDTO request = new SearchRequestDTO();

      RechercheSpecifiqueDTO search = buildFondSearch(form);

      List<FiltreDTO> listFiltres = new ArrayList<>();

      if (facettes.get(CodeFacet.TEXT_NOM_CODE.getField()) != null) {
        FiltreDTO filtreNature = new FiltreDTO();
        filtreNature.setFacette(CodeFacet.TEXT_NOM_CODE.toString());
        filtreNature
              .setValeurs(Lists.newArrayList(facettes.get(CodeFacet.TEXT_NOM_CODE.getField())));
        listFiltres.add(filtreNature);
      }

      if (StringUtils.isNotBlank(form.getNumArticle())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(CodeFacet.NUM_ARTICLE.toString());
        filtre.setValeurs(Lists.newArrayList(form.getNumArticle()));
        listFiltres.add(filtre);
      }

      if (facettes.get(CodeFacet.TEXT_LEGAL_STATUS.getField()) != null) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(CodeFacet.TEXT_LEGAL_STATUS.toString());
        filtre.setValeurs(
              Lists.newArrayList(facettes.get(CodeFacet.TEXT_LEGAL_STATUS.getField())));
        listFiltres.add(filtre);
      }

      if (facettes.get(CodeFacet.ARTICLE_LEGAL_STATUS.getField()) != null) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(CodeFacet.ARTICLE_LEGAL_STATUS.toString());
        filtre.setValeurs(
              Lists.newArrayList(facettes.get(CodeFacet.ARTICLE_LEGAL_STATUS.getField())));
        listFiltres.add(filtre);
      }

      search.setFiltres(listFiltres);
      search.setTypePagination(form.getTypePagination());

      request.setRecherche(search);
      request.setFond(FondRecherche.CODE_ETAT);

      return request;
  }

  private static List<ChampDTO> generateDTOFromQuery(AdvancedSearchDTO query) {
      List<ChampDTO> generatedList = new ArrayList<>();
      if (query.getGroup() != null) {
        if (query.getGroup().getGroups() != null) {
            for (SearchRulesGroupDTO group : query.getGroup().getGroups()) {
              ChampDTO newChamp = new ChampDTO();
              newChamp.setOperateur(group.getOperator().getOperator());
              newChamp.setTypeChamp(group.getRules().get(0).getRuleTarget());
              List<CritereDTO> listCritere = new ArrayList<>();
              if (group.getGroups() != null) {
                  for (SearchRulesGroupDTO groupCritere : group.getGroups()) {
                    CritereDTO critere = generateCritereFromGroup(groupCritere);
                    listCritere.add(critere);
                  }
              }
              if (group.getRules() != null) {
                  for (SearchRulesDTO rule : group.getRules()) {
                    listCritere.add(generateCritereFromRule(rule, group.getOperator()));
                  }
              }
              newChamp.setCriteres(listCritere);
              generatedList.add(newChamp);
            }
        }
        if (query.getGroup().getRules() != null) {
            for (SearchRulesDTO rule : query.getGroup().getRules()) {
              ChampDTO newChamp = new ChampDTO();
              newChamp.setOperateur(query.getGroup().getOperator().getOperator());
              newChamp.setTypeChamp(rule.getRuleTarget());
              List<CritereDTO> listCritere = new ArrayList<>();
              listCritere.add(generateCritereFromRule(rule, query.getGroup().getOperator()));
              newChamp.setCriteres(listCritere);
              generatedList.add(newChamp);
            }
        }
      }
      return generatedList;
  }

  private static CritereDTO generateCritereFromGroup(SearchRulesGroupDTO group) {
      CritereDTO critere = new CritereDTO();
      critere.setOperateur(group.getOperator().getOperator());
      List<CritereDTO> listeCriteres = new ArrayList<>();
      if (group.getGroups() != null) {
        for (SearchRulesGroupDTO groupCritere : group.getGroups()) {
            listeCriteres.add(generateCritereFromGroup(groupCritere));
        }
      }
      if (CollectionUtils.isNotEmpty(group.getRules())) {
        List<SearchRulesDTO> rules = group.getRules();

        critere.setProximite(rules.get(0).getProximity());
        critere.setTypeRecherche(rules.get(0).getType().getTypeAPI());
        critere.setValeur(rules.get(0).getTerm());

        if (rules.size() > 1) {
            for (int i = 1; i < rules.size(); i++) {
              SearchRulesDTO rule = rules.get(i);
              listeCriteres.add(generateCritereFromRule(rule, group.getOperator()));
            }
        }
      }
      critere.setCriteres(listeCriteres);
      return critere;
  }

  private static CritereDTO generateCritereFromRule(SearchRulesDTO rule, GroupOperator operator) {
      CritereDTO critere = new CritereDTO();
      critere.setProximite(rule.getProximity());
      critere.setTypeRecherche(rule.getType().getTypeAPI());
      critere.setValeur(rule.getTerm());
      critere.setOperateur(operator.getOperator());
      return critere;
  }

  public static SearchRequestDTO buildCircSearch(SearchCircForm form,
        Map<String, String[]> facettes) {
      SearchRequestDTO request = new SearchRequestDTO();
      List<FiltreDTO> listFiltres = new ArrayList<>();
      RechercheSpecifiqueDTO search = buildFondSearch(form);

      if (StringUtils.isNotBlank(form.getDateSignature())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(CircFacet.DATE_SIGNATURE.toString());
        filtre.setDates(new DatePeriod(form.getDateSignature()));
        listFiltres.add(filtre);
      }

      if (StringUtils.isNotBlank(form.getDateMEL())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(CircFacet.DATE_MEL.toString());
        filtre.setDates(new DatePeriod(form.getDateMEL()));
        listFiltres.add(filtre);
      }

      if (StringUtils.isNotBlank(form.getDateMEA())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(CircFacet.DATE_MEA.toString());
        filtre.setDates(new DatePeriod(form.getDateMEA()));
        listFiltres.add(filtre);
      }

      if (facettes.get(CircFacet.DOMAINE.getField()) != null) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(CircFacet.DOMAINE.toString());
        filtre.setValeurs(Lists.newArrayList(facettes.get(CircFacet.DOMAINE.getField())));
        listFiltres.add(filtre);
      }

      if (facettes.get(CircFacet.MIN_DEPOSANT.getField()) != null) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(CircFacet.MIN_DEPOSANT.toString());
        filtre.setValeurs(Lists.newArrayList(facettes.get(CircFacet.MIN_DEPOSANT.getField())));
        listFiltres.add(filtre);
      }

      if (facettes.get(CircFacet.MIN_CONCERNE.getField()) != null) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(CircFacet.MIN_CONCERNE.toString());
        filtre.setValeurs(Lists.newArrayList(facettes.get(CircFacet.MIN_CONCERNE.getField())));
        listFiltres.add(filtre);
      }

      if (facettes.get(CircFacet.MOTS_CLEFS.getField()) != null) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(CircFacet.MOTS_CLEFS.toString());
        filtre.setValeurs(Lists.newArrayList(facettes.get(CircFacet.MOTS_CLEFS.getField())));
        listFiltres.add(filtre);
      }

      if (facettes.get(CircFacet.OPPOSABILITE.getField()) != null) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(CircFacet.OPPOSABILITE.toString());
        filtre.setValeurs(Lists.newArrayList(facettes.get(CircFacet.OPPOSABILITE.getField())));
        listFiltres.add(filtre);
      }

      if (StringUtils.isNotBlank(form.getNor())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(CircFacet.NOR.toString());
        filtre.setValeurs(Lists.newArrayList(form.getNor()));
        listFiltres.add(filtre);
      }

      if (StringUtils.isNotBlank(form.getNumInterne())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(CircFacet.NUMERO_INTERNE.toString());
        filtre.setValeurs(Lists.newArrayList(form.getNumInterne()));
        listFiltres.add(filtre);
      }

      if (StringUtils.isNotBlank(form.getRefPubli())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(CircFacet.REF_PUBLI.toString());
        filtre.setValeurs(Lists.newArrayList(form.getRefPubli()));
        listFiltres.add(filtre);
      }

      if (StringUtils.isNotBlank(form.getTexteRef())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(CircFacet.TEXTE_REF.toString());
        filtre.setValeurs(Lists.newArrayList(form.getTexteRef()));
        listFiltres.add(filtre);
      }

      if (StringUtils.isNotBlank(form.getResume())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(CircFacet.RESUME.toString());
        filtre.setValeurs(Lists.newArrayList(form.getResume()));
        listFiltres.add(filtre);
      }

      search.setFiltres(listFiltres);

      request.setRecherche(search);
      request.setFond(FondRecherche.CIRC);
      return request;
  }

  public static SearchRequestDTO buildAccoSearch(SearchAccoForm form,
        Map<String, String[]> facettes) {
      SearchRequestDTO request = new SearchRequestDTO();
      List<FiltreDTO> listFiltres = new ArrayList<>();
      RechercheSpecifiqueDTO search = buildFondSearch(form);

      if (StringUtils.isNotBlank(form.getDateSignature())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(AccoFacet.DATE_SIGNATURE.toString());
        filtre.setDates(new DatePeriod(form.getDateSignature()));
        listFiltres.add(filtre);
      }

      if (StringUtils.isNotBlank(form.getDateDiffusion())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(AccoFacet.DATE_DIFFUSION.toString());
        filtre.setDates(new DatePeriod(form.getDateDiffusion()));
        listFiltres.add(filtre);
      }

      if (StringUtils.isNotBlank(form.getSiret())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(AccoFacet.SIRET_RAISON_SOCIALE.toString());
        filtre.setValeurs(Lists.newArrayList(form.getSiret()));
        listFiltres.add(filtre);
      }

      if (StringUtils.isNotBlank(form.getActivitePrincipale())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(AccoFacet.ACTIVITE_PRINCIPALE.toString());
        filtre.setValeurs(Lists.newArrayList(form.getActivitePrincipale()));
        listFiltres.add(filtre);
      }

      if (StringUtils.isNotBlank(form.getCodeAPE())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(AccoFacet.CODE_APE.toString());
        filtre.setValeurs(Lists.newArrayList(form.getCodeAPE()));
        listFiltres.add(filtre);
      }

      if (StringUtils.isNotBlank(form.getIdcc())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(AccoFacet.IDCC.toString());
        filtre.setValeurs(Lists.newArrayList(form.getIdcc()));
        listFiltres.add(filtre);
      }

      if (StringUtils.isNotBlank(form.getVille())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(AccoFacet.VILLE.toString());
        filtre.setValeurs(Lists.newArrayList(form.getVille()));
        listFiltres.add(filtre);
      }

      if (StringUtils.isNotBlank(form.getCodePostal())) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(AccoFacet.CODE_POSTAL.toString());
        filtre.setValeurs(Lists.newArrayList(form.getCodePostal()));
        listFiltres.add(filtre);
      }

      if (facettes.get(AccoFacet.THEME.getField()) != null) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(AccoFacet.THEME.toString());
        filtre.setValeurs(Lists.newArrayList(facettes.get(AccoFacet.THEME.getField())));
        listFiltres.add(filtre);
      }

      if (facettes.get(AccoFacet.SIGNATAIRE.getField()) != null) {
        FiltreDTO filtre = new FiltreDTO();
        filtre.setFacette(AccoFacet.SIGNATAIRE.toString());
        filtre.setValeurs(Lists.newArrayList(facettes.get(AccoFacet.SIGNATAIRE.getField())));
        listFiltres.add(filtre);
      }

      search.setFiltres(listFiltres);

      request.setRecherche(search);
      request.setFond(FondRecherche.ACCO);
      return request;
  }

  /**
   * Methode permettant de constituer la requete pour la recherche de documents issus de la jurisprudence
   * financiere, avec ajout de parametres de filtrage.
   *
   * @param form Formulaire de recherche contenant les parametres de filtrage.
   * @param facettes Facettes contenant certaines valeurs filtrees.
   * @return Un DTO contenant une liste de resultats.
   */
  public static SearchRequestDTO buildJufiSearch(SearchJufiForm form, Map<String, String[]> facettes) {
        SearchRequestDTO request = new SearchRequestDTO();
        RechercheSpecifiqueDTO search = buildFondSearch(form);
        List<FiltreDTO> filters = new ArrayList<>();
        // Ajout de la date de decision.
        if (StringUtils.isNotBlank(form.getDateDecision())) {
          FiltreDTO filter = new FiltreDTO();
          filter.setFacette(JufiFacet.DATE_DECISION.toString());
          filter.setDates(new DatePeriod(form.getDateDecision()));
          filters.add(filter);
        }
        // Ajout du numero de decision.
        if (StringUtils.isNotBlank(form.getNumeroDecision())) {
          FiltreDTO filter = new FiltreDTO();
          filter.setFacette(JufiFacet.NUMERO_DECISION.toString());
          filter.setValeurs(Lists.newArrayList(form.getNumeroDecision()));
          filters.add(filter);
        }
        // Ajout du ou des valeurs de publication.
        if (facettes.get(JufiFacet.PUBLICATION_RECUEIL.getField()) != null) {
          FiltreDTO filter = new FiltreDTO();
          filter.setFacette(JufiFacet.PUBLICATION_RECUEIL.toString());
          filter.setValeurs(
                Lists.newArrayList(facettes.get(JufiFacet.PUBLICATION_RECUEIL.getField())));
          filters.add(filter);
        }
        // Ajout du ou des valeurs de juridiction.
        if (facettes.get(JufiFacet.JURIDICTION_NATURE.getField()) != null) {
          FiltreDTO filter = new FiltreDTO();
          filter.setFacette(JufiFacet.JURIDICTION_NATURE.toString());
          filter.setMultiValeurs(
                facettesChargeurWithChild(JufiFacet.JURIDICTION_NATURE.getField(), facettes));
          filters.add(filter);
        }
        search.setFiltres(filters);
        request.setRecherche(search);
        request.setFond(FondRecherche.JUFI);
        return request;
    }

  private static String computeArticleName(SearchExtract searchExtract) {
    StringBuilder articleName = new StringBuilder("Article ");
    if(!"Article".equals(searchExtract.getTitle())){
      if(StringUtils.isNotEmpty(searchExtract.getNum())) {
        articleName.append(searchExtract.getNum());
      }
    }
    return articleName.toString();
  }
}
