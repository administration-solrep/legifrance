package fr.gouv.lf.commons.impl.model.chrono.transformer;

import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.impl.model.chrono.*;
import fr.gouv.lf.commons.impl.model.chrono.dto.*;

import java.util.*;
import java.util.Map.Entry;

public class ChronoTransformer {

  private ChronoTransformer() {
  }

  private static class ChronoLegiTransformerHolder {
      private static final ChronoTransformer INSTANCE = new ChronoTransformer();

      private ChronoLegiTransformerHolder() {
      }
  }

  public static ChronoTransformer getInstance() {
      return ChronoLegiTransformerHolder.INSTANCE;
  }

  private static final String YYYY_MM_DD = "yyyy-MM-dd";

  public Chrono dtoToEs(ChronoDTO dto) {
      Chrono es = new Chrono();

      es.setId(dto.getCidTexte());
      es.setCidTexte(dto.getCidTexte());
      es.setDatePublication(dto.getDatePublication());
      es.setDateIndexation(dto.getDateIndexation());

      List<Regroupement> regroupements = getEsListFromDtoMap(dto.getChronoLEGI());
      es.getChronoLEGI().addAll(regroupements);

      return es;
  }

  private <E, D> List<E> getEsListFromDtoMap(SortedMap<String, D> sortedMap) {
      List<E> list = new ArrayList<>();

      for (Entry<String, D> item : sortedMap.entrySet()) {
        E es = getEsFromDto(item.getValue());
        if (es != null) {
            list.add(es);
        }
      }

      return list;
  }

  private <E, D> E getEsFromDto(D dto) {
      E es = null;

      if (dto != null) {
        if (dto instanceof RegroupementDTO) {
            es = (E) getRegroupement((RegroupementDTO) dto);
        } else if (dto instanceof VersionDTO) {
            es = (E) getVersion((VersionDTO) dto);
        } else if (dto instanceof ArticleModificateurDTO) {
            es = (E) getArticleModificateur((ArticleModificateurDTO) dto);
        } else if (dto instanceof ActionChronoDTO) {
            es = (E) getActionChrono((ActionChronoDTO) dto);
        } else if (dto instanceof ParentChronoDTO) {
            es = (E) getParentChrono((ParentChronoDTO) dto);
        } else if (dto instanceof CibleChronoDTO) {
            es = (E) getCibleChrono((CibleChronoDTO) dto);
        }
      }

      return es;
  }

  private Regroupement getRegroupement(RegroupementDTO dto) {
      Regroupement es = null;

      if (dto != null) {
        es = new Regroupement();

        es.setTitle(dto.getTitle());

        List<Version> versions = getEsListFromDtoMap(dto.getVersions());
        es.getVersions().addAll(versions);
      }
      return es;
  }

  private Version getVersion(VersionDTO dto) {
      Version es = null;

      if (dto != null) {
        es = new Version();

        es.setDateDebut(dto.getDateDebut());

        List<ArticleModificateur> articlesModificateurs = getEsListFromDtoMap(
              dto.getArticlesModificateurs());
        es.getArticlesModificateurs().addAll(articlesModificateurs);
      }
      return es;
  }

  private ArticleModificateur getArticleModificateur(ArticleModificateurDTO dto) {
      ArticleModificateur es = null;

      if (dto != null) {
        es = new ArticleModificateur();

        es.setId(dto.getId());
        es.setNature(dto.getNature());
        es.setTitle(dto.getTitle());
        es.setDateDebutCible(dto.getDateDebutCible());

        List<ActionChrono> actions = getEsListFromDtoMap(dto.getActions());
        es.getActions().addAll(actions);
      }
      return es;
  }

  private ActionChrono getActionChrono(ActionChronoDTO dto) {
      ActionChrono es = null;

      if (dto != null) {
        es = new ActionChrono();

        es.setAction(dto.getAction());

        List<ParentChrono> parents = getEsListFromDtoMap(dto.getParents());
        es.getParents().addAll(parents);
      }
      return es;
  }

  private ParentChrono getParentChrono(ParentChronoDTO dto) {
      ParentChrono es = null;

      if (dto != null) {
        es = new ParentChrono();

        es.setId(dto.getId());
        es.setCid(dto.getCid());
        es.setCidText(dto.getCidText());
        es.setName(dto.getName());
        es.setNature(dto.getNature());
        es.setDateDebut(dto.getDateDebut());
        es.setTexteCible(getEsFromDto(dto.getTexteCible()));

        List<CibleChrono> articles = getEsListFromDtoMap(dto.getArticlesCibles());
        es.getArticlesCibles().addAll(articles);

        List<CibleChrono> sections = getEsListFromDtoMap(dto.getSectionsCibles());
        es.getSectionsCibles().addAll(sections);
      }
      return es;
  }

  private CibleChrono getCibleChrono(CibleChronoDTO dto) {
      CibleChrono es = null;

      if (dto != null) {
        es = new CibleChrono();

        es.setId(dto.getId());
        es.setCid(dto.getCid());
        es.setIdParent(dto.getIdParent());
        es.setCidParent(dto.getCidParent());
        es.setCidText(dto.getCidText());
        es.setName(dto.getName());
        es.setNature(dto.getNature());
        es.setSens(dto.getSens());
        es.setPath(dto.getPath());
        es.setDateDebut(dto.getDateDebut());
        es.setDateFin(dto.getDateFin());
      }
      return es;
  }

  public ChronoDTO esToDto(Chrono es) {
      ChronoDTO dto = new ChronoDTO();

      dto.setCidTexte(es.getCidTexte());
      dto.setDatePublication(es.getDatePublication());
      dto.setDateIndexation(es.getDateIndexation());

      SortedMap<String, RegroupementDTO> regroupementsDTO = getDtoMapFromEsList(es.getChronoLEGI(), true);
      dto.getChronoLEGI().putAll(regroupementsDTO);

      return dto;
  }

  private <E, D> SortedMap<String, D> getDtoMapFromEsList(List<E> list, boolean reverseOrder) {
      SortedMap<String, D> sortedMap = null;
      if (reverseOrder) {
        sortedMap = new TreeMap<>(Collections.reverseOrder());
      } else {
        sortedMap = new TreeMap<>();
      }

      for (E es : list) {
        D dto = getDtoFromEs(es);
        if (dto != null) {
            String key = null;
            if (dto instanceof RegroupementDTO) {
              key = ((RegroupementDTO) dto).getTitle();
            } else if (dto instanceof VersionDTO) {
              key = LegifranceDateUtils.getDate(((VersionDTO) dto).getDateDebut(), YYYY_MM_DD);
            } else if (dto instanceof ArticleModificateurDTO) {
              key = ((ArticleModificateurDTO) dto).getId();
            } else if (dto instanceof ActionChronoDTO) {
              key = ((ActionChronoDTO) dto).getAction().getType();
            } else if (dto instanceof ParentChronoDTO) {
              key = ((ParentChronoDTO) dto).getId();
            } else if (dto instanceof CibleChronoDTO) {
              key = ((CibleChronoDTO) dto).getId();
            }
            sortedMap.put(key, dto);
        }
      }

      return sortedMap;
  }

  private <D, E> D getDtoFromEs(E es) {
      D dto = null;

      if (es != null) {
        if (es instanceof Regroupement) {
            dto = (D) getRegroupementDto((Regroupement) es);
        } else if (es instanceof Version) {
            dto = (D) getVersionDto((Version) es);
        } else if (es instanceof ArticleModificateur) {
            dto = (D) getArticleModificateurDto((ArticleModificateur) es);
        } else if (es instanceof ActionChrono) {
            dto = (D) getActionChronoDto((ActionChrono) es);
        } else if (es instanceof ParentChrono) {
            dto = (D) getParentChronoDto((ParentChrono) es);
        } else if (es instanceof CibleChrono) {
            dto = (D) getCibleChronoDto((CibleChrono) es);
        }
      }

      return dto;
  }

  public RegroupementDTO getRegroupementDto(Regroupement es) {
      RegroupementDTO dto = null;

      if (es != null) {
        dto = new RegroupementDTO();

        dto.setTitle(es.getTitle());

        SortedMap<String, VersionDTO> versions = getDtoMapFromEsList(es.getVersions(), true);
        dto.getVersions().putAll(versions);
      }
      return dto;
  }

  private VersionDTO getVersionDto(Version es) {
      VersionDTO dto = null;

      if (es != null) {
        dto = new VersionDTO();

        dto.setDateDebut(es.getDateDebut());

        SortedMap<String, ArticleModificateurDTO> articlesModificateurs = getDtoMapFromEsList(
              es.getArticlesModificateurs(), false);
        dto.getArticlesModificateurs().putAll(articlesModificateurs);
      }
      return dto;
  }

  private ArticleModificateurDTO getArticleModificateurDto(ArticleModificateur es) {
      ArticleModificateurDTO dto = null;

      if (es != null) {
        dto = new ArticleModificateurDTO();

        dto.setId(es.getId());
        dto.setNature(es.getNature());
        dto.setTitle(es.getTitle());
        dto.setDateDebutCible(es.getDateDebutCible());

        SortedMap<String, ActionChronoDTO> actions = getDtoMapFromEsList(es.getActions(), false);
        dto.getActions().putAll(actions);
      }
      return dto;
  }

  private ActionChronoDTO getActionChronoDto(ActionChrono es) {
      ActionChronoDTO dto = null;

      if (es != null) {
        dto = new ActionChronoDTO();

        dto.setAction(es.getAction());

        SortedMap<String, ParentChronoDTO> parents = getDtoMapFromEsList(es.getParents(), false);
        dto.getParents().putAll(parents);
      }
      return dto;
  }

  private ParentChronoDTO getParentChronoDto(ParentChrono es) {
      ParentChronoDTO dto = null;

      if (es != null) {
        dto = new ParentChronoDTO();

        dto.setId(es.getId());
        dto.setCid(es.getCid());
        dto.setCidText(es.getCidText());
        dto.setName(es.getName());
        dto.setNature(es.getNature());
        dto.setDateDebut(es.getDateDebut());
        dto.setTexteCible(getCibleChronoDto(es.getTexteCible()));

        SortedMap<String, CibleChronoDTO> articles = getDtoMapFromEsList(es.getArticlesCibles(),
              false);
        dto.getArticlesCibles().putAll(articles);

        SortedMap<String, CibleChronoDTO> sections = getDtoMapFromEsList(es.getSectionsCibles(),
              false);
        dto.getSectionsCibles().putAll(sections);
      }
      return dto;
  }

  private CibleChronoDTO getCibleChronoDto(CibleChrono es) {
      CibleChronoDTO dto = null;

      if (es != null) {
        dto = new CibleChronoDTO();

        dto.setId(es.getId());
        dto.setCid(es.getCid());
        dto.setIdParent(es.getIdParent());
        dto.setCidParent(es.getCidParent());
        dto.setCidText(es.getCidText());
        dto.setName(es.getName());
        dto.setNature(es.getNature());
        dto.setSens(es.getSens());
        dto.setPath(es.getPath());
        dto.setDateDebut(es.getDateDebut());
        dto.setDateFin(es.getDateFin());
      }
      return dto;
  }

}
