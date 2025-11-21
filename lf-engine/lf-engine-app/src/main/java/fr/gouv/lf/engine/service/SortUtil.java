package fr.gouv.lf.engine.service;

import co.elastic.clients.elasticsearch._types.*;
import co.elastic.clients.json.JsonData;
import fr.gouv.lf.commons.impl.enums.sort.*;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SortUtil {

  private static final String TEXT_TITLES_NATURE_FIELD = "textTitles.nature";
  private static final String TEXT_TITLES_DATE_TEXTE_COMPUTED_FIELD = "textTitles.dateTexteComputed";
  private static final String DATE_TEXTE_COMPUTED_FIELD = "dateTexteComputed";
  private static final String DATE_PUBLI_FIELD = "datePubli";
  private static final String DATE_PUBLI_COMPUTED_FIELD = "datePubliComputed";
  private static final String DATE_DERNIERE_MODIF_FIELD = "dateDerniereModif";
  private static final String SORT_ID = "id";
  private static final String TITRE_LONG_SORT_FIELD = "titreLong.sort";
  private static final String NATURE_FIELD = "nature";
  private static final String DATE_PUBLI_BODMR = "texts.dateBodmr";
  private static final String NUM_PARUTION_BOCC = "globalBocc.numParution";

  private static final String _LAST_MISSING_SORT_VALUE = "_last";

  private static final String PAINLESS_SCRIPT_LANG = "painless";
  private static final ScriptSortType NUMBER_SCRIPT_SORT_TYPE = ScriptSortType.Number;
  private static final String NATURE_ORDER_PARAMETER_NAME = "nature";
  private static final List<String> NATURE_ORDER = Arrays.asList("autre", "avis", "instruction", "circulaire",
    "deliberation", "decision", "arrete", "decret", "decret-loi", "ordonnance", "loi");

  private SortUtil() {
  }

  private static class SortUtilHolder {
    private static final SortUtil INSTANCE = new SortUtil();

    private SortUtilHolder() {
    }
  }

  public static SortUtil getInstance() {
    return SortUtilHolder.INSTANCE;
  }

  public SortOptions[] buildSort(Object sort) {
    if (sort instanceof JurisprudenceSort) {
      return buildSort((JurisprudenceSort) sort);
    } else if (sort instanceof CodeListSort) {
      return buildSort((CodeListSort) sort);
    } else if (sort instanceof ConventionsListSort) {
      return buildSort((ConventionsListSort) sort);
    } else if (sort instanceof JorfSort) {
      return buildSort((JorfSort) sort);
    } else if (sort instanceof LawDecreeLegalStatusSort) {
      return buildSort((LawDecreeLegalStatusSort) sort);
    } else if (sort instanceof LawDecreeReleaseDateSort) {
      return buildSort((LawDecreeReleaseDateSort) sort);
    } else if (sort instanceof LODAListSort) {
      return buildSort((LODAListSort) sort);
    } else if (sort instanceof BoccSort) {
      return buildSort((BoccSort) sort);
    } else if (sort instanceof BodmrSort) {
      return buildSort((BodmrSort) sort);
    }

    return new SortOptions[0];
  }

  public SortOptions[] buildSort(JurisprudenceSort sort) {
    final FieldSort.Builder fieldSort;
    ScriptSort.Builder natureSort = getNatureOrderSort(NATURE_FIELD, SortOrder.Asc);

    if (sort != null) {
      switch (sort) {
        case DATE_DESC:
          fieldSort = getFieldSort(DATE_TEXTE_COMPUTED_FIELD, SortOrder.Desc)
            .missing(_LAST_MISSING_SORT_VALUE);
          break;
        case DATE_ASC:
          fieldSort = getFieldSort(DATE_TEXTE_COMPUTED_FIELD, SortOrder.Asc)
            .missing(_LAST_MISSING_SORT_VALUE);
          break;
        default:
          fieldSort = null;
          break;
      }
    } else {
      fieldSort = null;
    }

    if (fieldSort != null) {
      return new SortOptions[] {
        SortOptions.of(so -> so.field(fieldSort.build())),
        SortOptions.of(so -> so.script(natureSort.build()))
      };
    }

    return new SortOptions[0];
  }

  public SortOptions[] buildSort(CodeListSort sort) {
    final FieldSort.Builder fieldSort;

    if (sort != null) {
      switch (sort) {
        case TITLE_ASC:
          fieldSort = getFieldSort(TITRE_LONG_SORT_FIELD, SortOrder.Asc, false);
          break;
        default:
          fieldSort = null;
          break;
      }
    } else {
      fieldSort = null;
    }

    if (fieldSort != null) {
      return new SortOptions[] { SortOptions.of(so -> so.field(fieldSort.build())) };
    }

    return new SortOptions[0];
  }

  public SortOptions[] buildSort(ConventionsListSort sort) {
    final FieldSort.Builder fieldSort;

    if (sort != null) {
      switch (sort) {
        case SIGNATURE_DATE_ASC:
          fieldSort = getFieldSort(DATE_TEXTE_COMPUTED_FIELD, SortOrder.Asc);
          break;
        case SIGNATURE_DATE_DESC:
          fieldSort = getFieldSort(DATE_TEXTE_COMPUTED_FIELD, SortOrder.Desc);
          break;
        case DATE_UPDATE:
          fieldSort = getFieldSort(DATE_DERNIERE_MODIF_FIELD, SortOrder.Desc);
          break;
        case ID_DESC:
          fieldSort = getFieldSort(SORT_ID, SortOrder.Desc);
          break;
        case ID_ASC:
          fieldSort = getFieldSort(SORT_ID, SortOrder.Asc);
          break;
        default:
          fieldSort = null;
          break;
      }
    } else {
      fieldSort = null;
    }

    if (fieldSort != null) {
      return new SortOptions[] { SortOptions.of(so -> so.field(fieldSort.build())) };
    }

    return new SortOptions[0];
  }

  public SortOptions[] buildSort(JorfSort sort) {
    final FieldSort.Builder fieldSort;
    ScriptSort.Builder natureSort = getNatureOrderSort(NATURE_FIELD, SortOrder.Asc);

    if (sort != null) {
      switch (sort) {
        case SIGNATURE_DATE_DESC:
          fieldSort = getFieldSort(DATE_TEXTE_COMPUTED_FIELD, SortOrder.Desc)
            .missing(_LAST_MISSING_SORT_VALUE);
          break;
        case SIGNATURE_DATE_ASC:
          fieldSort = getFieldSort(DATE_TEXTE_COMPUTED_FIELD, SortOrder.Asc)
            .missing(_LAST_MISSING_SORT_VALUE);
          break;
        case PUBLICATION_DATE_DESC:
          fieldSort = getFieldSort(DATE_PUBLI_COMPUTED_FIELD, SortOrder.Desc)
            .missing(_LAST_MISSING_SORT_VALUE);
          break;
        case PUBLICATION_DATE_ASC:
          fieldSort = getFieldSort(DATE_PUBLI_COMPUTED_FIELD, SortOrder.Asc)
            .missing(_LAST_MISSING_SORT_VALUE);
          break;
        default:
          fieldSort = null;
          break;
      }
    } else {
      fieldSort = null;
    }

    if (fieldSort != null) {
      return new SortOptions[] { SortOptions.of(so -> so.field(fieldSort.build())), SortOptions.of(so -> so.script(natureSort.build())) };
    }

    return new SortOptions[0];
  }

  public SortOptions[] buildSort(LawDecreeLegalStatusSort sort) {
    final FieldSort.Builder fieldSort;
    ScriptSort.Builder natureSort = getNatureOrderSort(TEXT_TITLES_NATURE_FIELD, SortOrder.Asc,
      true);

    if (sort != null) {
      switch (sort) {
        case SIGNATURE_DATE_DESC:
          fieldSort = getFieldSort(TEXT_TITLES_DATE_TEXTE_COMPUTED_FIELD, SortOrder.Desc, true)
            .missing(_LAST_MISSING_SORT_VALUE);
          break;
        case SIGNATURE_DATE_ASC:
          fieldSort = getFieldSort(TEXT_TITLES_DATE_TEXTE_COMPUTED_FIELD, SortOrder.Asc, true)
            .missing(_LAST_MISSING_SORT_VALUE);
          break;
        default:
          fieldSort = null;
          break;
      }
    } else {
      fieldSort = null;
    }

    if (fieldSort != null) {
      return new SortOptions[] { SortOptions.of(so -> so.field(fieldSort.build())), SortOptions.of(so -> so.script(natureSort.build())) };
    }

    return new SortOptions[0];
  }

  public SortOptions[] buildSort(LawDecreeReleaseDateSort sort) {
    final FieldSort.Builder fieldSort;
    ScriptSort.Builder natureSort = getNatureOrderSort(NATURE_FIELD, SortOrder.Asc);

    if (sort != null) {
      switch (sort) {
        case SIGNATURE_DATE_DESC:
          fieldSort = getFieldSort(DATE_TEXTE_COMPUTED_FIELD, SortOrder.Desc)
            .missing(_LAST_MISSING_SORT_VALUE);
          break;
        case SIGNATURE_DATE_ASC:
          fieldSort = getFieldSort(DATE_TEXTE_COMPUTED_FIELD, SortOrder.Asc)
            .missing(_LAST_MISSING_SORT_VALUE);
          break;
        default:
          fieldSort = null;
          break;
      }
    } else {
      fieldSort = null;
    }

    if (fieldSort != null) {
      return new SortOptions[] { SortOptions.of(so -> so.field(fieldSort.build())), SortOptions.of(so -> so.script(natureSort.build())) };
    }

    return new SortOptions[0];
  }

  public SortOptions[] buildSort(LODAListSort sort) {
    final FieldSort.Builder fieldSort;
    final FieldSort.Builder signatureSort;
    final ScriptSort.Builder natureSort = getNatureOrderSort(NATURE_FIELD, SortOrder.Asc);

    if (sort != null) {
      switch (sort) {
        case PUBLICATION_DATE_ASC:
          fieldSort = getFieldSort(DATE_PUBLI_COMPUTED_FIELD, SortOrder.Asc)
            .missing(_LAST_MISSING_SORT_VALUE);
          signatureSort = getFieldSort(DATE_TEXTE_COMPUTED_FIELD, SortOrder.Asc)
            .missing(_LAST_MISSING_SORT_VALUE);
          break;
        case PUBLICATION_DATE_DESC:
          fieldSort = getFieldSort(DATE_PUBLI_COMPUTED_FIELD, SortOrder.Desc)
            .missing(_LAST_MISSING_SORT_VALUE);
          signatureSort = getFieldSort(DATE_TEXTE_COMPUTED_FIELD, SortOrder.Desc)
            .missing(_LAST_MISSING_SORT_VALUE);
          break;
        case SIGNATURE_DATE_DESC:
          fieldSort = getFieldSort(DATE_TEXTE_COMPUTED_FIELD, SortOrder.Desc)
            .missing(_LAST_MISSING_SORT_VALUE);
          signatureSort = null;
          break;
        case SIGNATURE_DATE_ASC:
          fieldSort = getFieldSort(DATE_TEXTE_COMPUTED_FIELD, SortOrder.Asc)
            .missing(_LAST_MISSING_SORT_VALUE);
          signatureSort = null;
          break;
        case ID_DESC:
          fieldSort = getFieldSort(SORT_ID, SortOrder.Desc).missing(_LAST_MISSING_SORT_VALUE);
          signatureSort = null;
          break;
        case ID_ASC:
          fieldSort = getFieldSort(SORT_ID, SortOrder.Asc).missing(_LAST_MISSING_SORT_VALUE);
          signatureSort = null;
          break;
        default:
          fieldSort = null;
          signatureSort = null;
          break;
      }
    } else {
      fieldSort = null;
      signatureSort = null;
    }

    if (fieldSort != null && (sort.equals(LODAListSort.ID_ASC) || sort.equals(LODAListSort.ID_DESC))) {
      return new SortOptions[] { SortOptions.of(so -> so.field(fieldSort.build()))};
    }else if (fieldSort != null) {
      return new SortOptions[] {
        SortOptions.of(so -> so.field(fieldSort.build())),
        SortOptions.of(so -> so.field(signatureSort.build())),
        SortOptions.of(so -> so.script(natureSort.build()))
      };
    }

    return new SortOptions[0];
  }

  private FieldSort.Builder getFieldSort(String field, SortOrder order) {
    return getFieldSort(field, order, false);
  }

  private FieldSort.Builder getFieldSort(String field, SortOrder order, boolean isNested) {
    FieldSort.Builder sort = new FieldSort.Builder();
    sort.field(field);

    if (order != null) {
      sort.order(order);
    }

    if (field.contains(".") && isNested) {
      String[] path = field.split("\\.");

      sort.nested(buildNestedSort(path, 0).build());
    }

    return sort;
  }

  private ScriptSort.Builder getNatureOrderSort(String field, SortOrder order) {
    return getNatureOrderSort(field, order, false);
  }

  private ScriptSort.Builder getNatureOrderSort(String field, SortOrder order, boolean isNested) {
    Map<String, JsonData> params = new HashMap<>();
    params.put(NATURE_ORDER_PARAMETER_NAME, JsonData.of(NATURE_ORDER));

    String scriptCode = "if (doc['" + field + "'].size() == 0) {return -1} " +
      "else if (params." + NATURE_ORDER_PARAMETER_NAME + ".indexOf(doc['" + field + "'].value)) > 0) { " +
      "return  params." + NATURE_ORDER_PARAMETER_NAME + ".indexOf(doc['" + field + "'].value) } " +
      "else {return -1}";
    Script script = Script.of(s -> s
      .source(scriptCode)
      .params(params)
      .lang(PAINLESS_SCRIPT_LANG)
    );

    ScriptSort.Builder sort = new ScriptSort.Builder().script(script).type(NUMBER_SCRIPT_SORT_TYPE);
    if (order != null) {
      sort.order(order);
    }

    if (field.contains(".") && isNested) {
      String[] path = field.split("\\.");

      sort.nested(buildNestedSort(path, 0).build());
    }

    return sort;
  }

  private NestedSortValue.Builder buildNestedSort(String[] path, int iteration) {
    NestedSortValue.Builder sort = new NestedSortValue.Builder().path(path[iteration]);
    if (iteration < path.length - 2) {
      sort.nested(buildNestedSort(path, iteration + 1).build());
    }

    return sort;
  }

  /**
   * Methode permettant de determiner le critere de tri pour le listing des debats parlementaires.
   *
   * @param sort Parametre de tri (ordre croissant ou decroissant).
   * @return L'ordre de tri calcule.
   */
  public SortOptions[] buildSort(DebatParlementaireSort sort) {
    final FieldSort.Builder fieldSort;
    if (sort != null) {
      switch (sort) {
        case DEBAT_PARLEMENTAIRE_ASC:
          fieldSort = getFieldSort("dateSeance", SortOrder.Asc).missing(_LAST_MISSING_SORT_VALUE);
          break;
        case DEBAT_PARLEMENTAIRE_DESC:
          fieldSort = getFieldSort("dateSeance", SortOrder.Desc).missing(_LAST_MISSING_SORT_VALUE);
          break;
        case ID_DESC:
          fieldSort = getFieldSort(SORT_ID, SortOrder.Desc).missing(_LAST_MISSING_SORT_VALUE);
          break;
        case ID_ASC:
          fieldSort = getFieldSort(SORT_ID, SortOrder.Asc).missing(_LAST_MISSING_SORT_VALUE);
          break;
        default:
          fieldSort = null;
          break;
      }
    } else {
      fieldSort = null;
    }

    if (fieldSort != null) {
      return new SortOptions[] { SortOptions.of(so -> so.field(fieldSort.build())) };
    }
    return new SortOptions[0];
  }

  /**
   * Methode permettant de classer les questions ecrites parlementaires selon un ordre croissant/decroissant.
   *
   * @param sort Classement antechronologique ou chronologique.
   * @return Le classement choisi.
   */
  public SortOptions[] buildSort(QuestionParlementaireSort sort) {
    final FieldSort.Builder fieldSort;
    if (sort != null) {
      switch (sort) {
        case QUESTION_ECRITE_PARLEMENTAIRE_ASC:
          fieldSort = getFieldSort("dateParution", SortOrder.Asc).missing(_LAST_MISSING_SORT_VALUE);
          break;
        case QUESTION_ECRITE_PARLEMENTAIRE_DESC:
          fieldSort = getFieldSort("dateParution", SortOrder.Desc).missing(_LAST_MISSING_SORT_VALUE);
          break;
        case ID_DESC:
          fieldSort = getFieldSort(SORT_ID, SortOrder.Desc).missing(_LAST_MISSING_SORT_VALUE);
          break;
        case ID_ASC:
          fieldSort = getFieldSort(SORT_ID, SortOrder.Asc).missing(_LAST_MISSING_SORT_VALUE);
          break;
        default:
          fieldSort = null;
          break;
      }
    } else {
      fieldSort = null;
    }

    if (fieldSort != null) {
      return new SortOptions[] { SortOptions.of(so -> so.field(fieldSort.build())) };
    }
    return new SortOptions[0];
  }

  /**
   * Methode permettant de classer les BOCC (Bulletins officiels des conventions collectives) selon un ordre croissant/decroissant.
   *
   * @param sort Classement antechronologique ou chronologique.
   * @param isFirstSearch true si premier recherche
   * @return
   */
  public SortOptions[] buildSort(BoccSort sort, boolean isFirstSearch) {
    final FieldSort.Builder fieldSort;
    final FieldSort.Builder numSort;

    final String timeField = isFirstSearch ? "globalBocc.dateParution" : (sort != null && sort.equals(BoccSort.BOCC_SORT_NUM_ASC)) ? "texts.numAnn" : "texts.texteDate";
    if (sort != null) {
      switch (sort) {
        case BOCC_SORT_ASC:
          fieldSort = getFieldSort(timeField, SortOrder.Asc).missing(_LAST_MISSING_SORT_VALUE);
          numSort = getFieldSort(NUM_PARUTION_BOCC, SortOrder.Asc).missing(_LAST_MISSING_SORT_VALUE);
          break;
        case BOCC_SORT_DESC:
          fieldSort = getFieldSort(timeField, SortOrder.Desc).missing(_LAST_MISSING_SORT_VALUE);
          numSort = getFieldSort(NUM_PARUTION_BOCC, SortOrder.Desc).missing(_LAST_MISSING_SORT_VALUE);
          break;
        case BOCC_SORT_NUM_ASC:
          fieldSort = getFieldSort(timeField, SortOrder.Asc).missing(_LAST_MISSING_SORT_VALUE);
          numSort = null;
          break;
        default:
          fieldSort = null;
          numSort = null;
          break;
      }
    } else {
      fieldSort = null;
      numSort = null;
    }

    if (fieldSort != null && numSort != null) {
      return new SortOptions[] { SortOptions.of(so -> so.field(fieldSort.build())), SortOptions.of(so -> so.field(numSort.build())) };
    }
    if (fieldSort != null && numSort == null) {
      return new SortOptions[] { SortOptions.of(so -> so.field(fieldSort.build())) };
    }
    return new SortOptions[0];
  }

  /**
   * Methode permettant de classer les bulletins officiels des décorations, médailles et récompenses selon un ordre croissant/decroissant.
   *
   * @param sort Classement antechronologique ou chronologique.
   * @return Le classement choisi.
   */
  public SortOptions[] buildSort(BodmrSort sort) {
    final FieldSort.Builder fieldSort;
    if (sort != null) {
      switch (sort) {
        case PUBLICATION_DATE_ASC:
          fieldSort = getFieldSort(DATE_PUBLI_BODMR, SortOrder.Asc).missing(_LAST_MISSING_SORT_VALUE);
          break;
        case PUBLICATION_DATE_DESC:
          fieldSort = getFieldSort(DATE_PUBLI_BODMR, SortOrder.Desc).missing(_LAST_MISSING_SORT_VALUE);
          break;
        default:
          fieldSort = null;
          break;
      }
    } else {
      fieldSort = null;
    }

    if (fieldSort != null) {
      return new SortOptions[] { SortOptions.of(so -> so.field(fieldSort.build())) };
    }
    return new SortOptions[0];
  }

  /**
   * Methode permettant d'ajouter sort pour les JO.
   *
   * @param sort Classement antechronologique ou chronologique.
   * @param field champ a trier
   * @return Le classement choisi.
   */

  public SortOptions[] buildSort(SortOrder sort,String field) {
    final FieldSort.Builder fieldSort;
    if (sort != null) {
      fieldSort = getFieldSort(field, sort);
    } else {
      fieldSort = null;
    }

    if (fieldSort != null) {
      return new SortOptions[] { SortOptions.of(so -> so.field(fieldSort.build())) };
    }

    return new SortOptions[0];
  }

}
