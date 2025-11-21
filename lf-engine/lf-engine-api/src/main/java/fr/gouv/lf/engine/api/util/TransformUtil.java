package fr.gouv.lf.engine.api.util;

import static java.util.stream.Collectors.collectingAndThen;
import static java.util.stream.Collectors.toList;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import fr.gouv.lf.commons.impl.model.texte.TexteLien;
import org.apache.commons.lang3.StringUtils;

import fr.gouv.lf.commons.impl.model.accord.Syndicat;
import fr.gouv.lf.commons.impl.model.accord.Theme;
import fr.gouv.lf.commons.impl.model.circulaire.TexteReference;
import fr.gouv.lf.commons.impl.model.texte.SignataireKali;
import fr.gouv.lf.commons.impl.model.texte.TexteSommaire;

public class TransformUtil {

  private static final String PRETAG_HIGHLIGHT = "<mark>";
  private static final String POSTTAG_HIGHLIGHT = "</mark>";

  public static List<String> arrayFieldTreatment(List<String> fieldValues, String value) {
    String sanitizedValue = sanitizeHtmlTag(value);

    return fieldValues.stream()
      .map(fieldValue -> fieldValue.equals(sanitizedValue) ? value : fieldValue )
      .collect(collectingAndThen(toList(),Collections::unmodifiableList));
  }

  public static List<String> arrayFieldListTreatment(List<String> fieldValues, String value) {
    String sanitizedValue = sanitizeHtmlTag(value);
    if(value.contains("</p>, ")) {
      //retourner value en format ArrayList
      List<String> myList = new ArrayList<String>(Arrays.asList(value.split("</p>, ")));
      for (int i = 0; i < myList.size(); i++) {
        myList.set(i, myList.get(i).replace("[", "").replace("</p>]", "") + "</p>");
      }
      return myList;
    }
    return fieldValues;
  }

  public static String oneFieldTreatment(String fieldValue, String value) {
    String sanitizedValue = sanitizeHtmlTag(value);

    return StringUtils.isNotEmpty(fieldValue) && sanitizedValue.equals(fieldValue) ? value : fieldValue;


  }

  /*to treat TexteReference
   *
   * */
  public static void textReferenceTreatment(String value, List<TexteReference> categories) {
    String sanitizedValue = sanitizeHtmlTag(value);

        categories.stream()
      .forEach(categorie -> {
        if(sanitizedValue.equals(categorie.getTexteReference())){
        categorie.setTexteReference(value);
        }
      });

  }

  /*to treat TexteReference
   *
   * */
  public static void sommaireTreatment(String field,String value, List<TexteSommaire> sommaires) {
    String sanitizedValue = sanitizeHtmlTag(value);

    if("sommaire.abstrats.searchwithstopwords".equals(field)) {
    sommaires.stream()
      .forEach(sommaire -> {
        if(sanitizedValue.equals(sommaire.getAbstrats())){
          sommaire.setAbstrats(value);
        }
      });
    }

    if("sommaire.resumePrincipal.searchwithstopwords".equals(field)) {
      sommaires.stream()
        .forEach(sommaire -> {
          if(sanitizedValue.equals(sommaire.getResumePrincipal())){
            sommaire.setResumePrincipal(value);
          }
        });
      }

    if ("sommaire.autreResume.searchwithstopwords".equals(field)) {
      sommaires.stream()
          .forEach(sommaire -> {
            if(sanitizedValue.equals(sommaire.getAutreResume())){
              sommaire.setAutreResume(value);
            }
          });
    }

  }


  /*to treat signatairesKali
   *
   * */
  public static void signaitairesKaliTreatment(String field,String value, SignataireKali signataireKali) {
    String sanitizedValue = sanitizeHtmlTag(value);

    if("signataireKali.faitA.searchwithstopwords".equals(field)) {
        if(sanitizedValue.equals(signataireKali.getFaitA())){
          signataireKali.setFaitA(value);
        }
    }
    if("signataireKali.patron.searchwithstopwords".equals(field)) {
        if(sanitizedValue.equals(signataireKali.getPatron())){
          signataireKali.setPatron(value);
        }
    }
    if("signataireKali.syndic.searchwithstopwords".equals(field)) {
        if(sanitizedValue.equals(signataireKali.getSyndic())){
          signataireKali.setSyndic(value);
        }
    }
    if("signataireKali.adhesion.searchwithstopwords".equals(field)) {
        if(sanitizedValue.equals(signataireKali.getAdhesion())){
          signataireKali.setAdhesion(value);
        }
    }
    if("signataireKali.denonciation.searchwithstopwords".equals(field)) {
        if(sanitizedValue.equals(signataireKali.getDenonciation())){
          signataireKali.setDenonciation(value);
        }
    }
    if("signataireKali.signExt.searchwithstopwords".equals(field)) {
        if(sanitizedValue.equals(signataireKali.getSignExt())){
          signataireKali.setSignExt(value);
        }
    }
    if("signataireKali.execution.searchwithstopwords".equals(field)) {
        if(sanitizedValue.equals(signataireKali.getExecution())){
          signataireKali.setExecution(value);
        }
    }

  }

  private static String sanitizeHtmlTag(String value) {
      if(StringUtils.isNotEmpty(value)) {
            if(value.contains(PRETAG_HIGHLIGHT)) {
              value = replaceHtmlTag(PRETAG_HIGHLIGHT,value);
            }
            if(value.contains(POSTTAG_HIGHLIGHT)){
              value = replaceHtmlTag(POSTTAG_HIGHLIGHT,value);
            }
      }
    return value;
  }

  private static String replaceHtmlTag(final String tag,String value) {
    value = value.replace(tag, StringUtils.EMPTY);
    return value;
  }

  public static void themesTreatment(List<Theme> themes,String field, String value) {

    String sanitizedValue = sanitizeHtmlTag(value);

    if("themes.libelle.searchwithstopwords".equals(field)) {
      themes.stream()
        .forEach(theme -> {
          if(sanitizedValue.equals(theme.getLibelle())){
            theme.setLibelle(value);
          }
        });
      }

  }

  public static void syndicatsTreatment(List<Syndicat> syndicats, String field, String value) {
String sanitizedValue = sanitizeHtmlTag(value);

    if("syndicats.libelle".equals(field)) {
      syndicats.stream()
        .forEach(syndicat -> {
          if(sanitizedValue.equals(syndicat.getLibelle())){
            syndicat.setLibelle(value);
          }
        });
      }

  }
  /**
   * Treatment for liensTitle
   * @param field field to transform
   * @param value title
   * @param liens list
   */
  public static void liensTitleTreatment(String field,String value, List<TexteLien> liens) {
    String sanitizedValue = sanitizeHtmlTag(value);

    if("liens.title.search".equals(field)) {
      liens.stream()
          .forEach(lien -> {
            if(sanitizedValue.equals(lien.getTitle())){
              lien.setTitle(value);
            }
          });
    }
    else if("liens.title.searchwithstopwords".equals(field)) {
      liens.stream()
          .forEach(lien -> {
            if(sanitizedValue.equals(lien.getTitle().trim())){
              lien.setTitle(value);
            }
          });
    }

  }

}
