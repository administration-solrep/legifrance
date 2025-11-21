package fr.gouv.lf.www.shared.controller;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.BiConsumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

import fr.gouv.lf.www.utils.ThymeleafConstantsInjector;
import jakarta.servlet.http.HttpServletRequest;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.servlet.ModelAndView;

import fr.gouv.lf.commons.core.enums.EtatJuridique;
import fr.gouv.lf.commons.core.util.LegifranceDateUtils;
import fr.gouv.lf.commons.core.util.validation.StringValidator;
import fr.gouv.lf.www.menu.Breadcrumb;
import fr.gouv.lf.www.menu.Menu;
import org.thymeleaf.context.WebContext;

public abstract class AbstractController {

  protected static final String BREADCRUMB_LIST = "breadcrumbList";
  protected static final String BREADCRUMB_TEXT = "breadcrumbText";
  protected static final String BREADCRUMB_LAST = "breadcrumbLast";
  private static final Pattern SPACES_PATTERN = Pattern.compile("\\s+|\\z");
  private static final String SUGGESTION_URL_PARAMETER = "isSuggest";

  @Autowired
  protected ThymeleafConstantsInjector thymeleafConstantsInjector;

  public String init(HttpServletRequest request, Model model) {
      return init(request, model::addAttribute);
  }

  public String init(HttpServletRequest request, ModelAndView mav) {
      return init(request, mav::addObject);
  }

  public String init(HttpServletRequest request, BiConsumer<String, Object> modelConsumer) {

      String page = getMyMenu();
      resetMenu(page);
      List<Breadcrumb> lstCrumbs = manageBreadCrumb(page);

      modelConsumer.accept(BREADCRUMB_LIST, lstCrumbs);

      modelConsumer.accept(BREADCRUMB_TEXT, getBreadCrumbText(lstCrumbs));
      modelConsumer.accept(BREADCRUMB_LAST, getBreadCrumbLast(lstCrumbs));
      modelConsumer.accept("metadescription", getMetaDescription(lstCrumbs));
      List<Menu> lstSelectedMenu = getSelectedMenu(page);

      modelConsumer.accept("menuList", lstSelectedMenu);

      return "";
  }

  protected void initConstants(WebContext thymeleafContext) {
      initConstants(thymeleafContext::setVariable);
  }
  protected void initConstants(ModelAndView mav){
      initConstants(mav::addObject);
  }
  protected void initConstants(BiConsumer<String, Object> modelConsumer){
      thymeleafConstantsInjector.enrich(modelConsumer);
  }

  protected void resetMenu(String page) {
      Menu selectedMenu = Menu.valueOf(page);
      for (Menu elem : Menu.values()) {
        if (elem == selectedMenu) {
            elem.changeActive(true);
        } else {
            elem.changeActive(false);
        }
      }

  }

  /**
   * Retrieve the bread crumb for the param page. This is default method, the sub class can
   * redefine this method
   *
   * @param page
   * @return The list of {@code Breadcrumb } corresponding of the param page
   */
  protected List<Breadcrumb> manageBreadCrumb(String page) {
      return Menu.manageBreadCrumb(page);
  }

  /**
   * récupère l'arbo initiale des menus avec le menu en haut de l'arbo sélectionné si besoin
   *
   * @param selectedPage
   * @return
   */
  protected List<Menu> getSelectedMenu(String selectedPage) {
      List<Menu> lstMenu = Menu.getFirstAncestors();
      Menu selectedMenu = Menu.valueOf(selectedPage);
      Menu selectedMenuTopParent = null;
      boolean foundTopParent = false;

      while (!foundTopParent) {
        // On a pas de parent donc on est en haut de l'arbo des menus
        if (selectedMenu.getParentMenuCode() == null) {
            foundTopParent = true;
            selectedMenuTopParent = selectedMenu;
        } else {
            selectedMenu = Menu.valueOf(selectedMenu.getParentMenuCode());
        }
      }

      for (Menu elem : lstMenu) {
        if (elem == selectedMenuTopParent) {
            if (!elem.isActive()) {
              elem.changeActive(true);
            }
        } else {
            // C'est alambiqué mais c'est pour l'instant la seule façon de resetter le style
            elem.changeActive(false);
        }

      }

      return lstMenu;
  }

  protected abstract String getMyMenu();

  protected void getMyConsultTitleMenu(Map<String, String> textTitles, ModelAndView mav) {
    getMyConsultTitleMenu(textTitles, mav, null);
  }

  protected void getMyMetaDescription(Map<String, String> textTitles, ModelAndView mav) {
    List<Breadcrumb> lstCrumbs = buildBreadcrumbs(textTitles);
    mav.addObject("metadescription", getMetaDescription(lstCrumbs));
  }

  protected void getMyMetaDescription(Map<String, String> textTitles, Model mav) {
    List<Breadcrumb> lstCrumbs = buildBreadcrumbs(textTitles);
    mav.addAttribute("metadescription", getMetaDescription(lstCrumbs));
  }

  protected void getMyConsultTitleMenu(Map<String, String> textTitles, ModelAndView mav, String title) {

    List<Breadcrumb> lstCrumbs = buildBreadcrumbs(textTitles);
    mav.addObject(BREADCRUMB_TEXT, getBreadCrumbText(lstCrumbs));
    if (StringUtils.isBlank(title)) {
      mav.addObject(BREADCRUMB_LAST, getBreadCrumbLast(lstCrumbs));
    }
    else {
      mav.addObject(BREADCRUMB_LAST, title);
    }
    truncateLastBreadcrumb(lstCrumbs);
    mav.addObject(BREADCRUMB_LIST, lstCrumbs);
  }

  protected void getMyConsultTitleMenu(Map<String, String> textTitles, Model mav) {
    getMyConsultTitleMenu(textTitles, mav, null);
  }

  protected void getMyConsultTitleMenu(Map<String, String> textTitles, Model mav,String title) {

      List<Breadcrumb> lstCrumbs = buildBreadcrumbs(textTitles);
      mav.addAttribute(BREADCRUMB_TEXT, getBreadCrumbText(lstCrumbs));
      if (StringUtils.isBlank(title)) {
      mav.addAttribute(BREADCRUMB_LAST, getBreadCrumbLast(lstCrumbs));
    }
    else {
      mav.addAttribute(BREADCRUMB_LAST, title);
    }
      truncateLastBreadcrumb(lstCrumbs);
      mav.addAttribute(BREADCRUMB_LIST, lstCrumbs);
  }

  private List<Breadcrumb> buildBreadcrumbs(Map<String, String> textTitles) {
      String page = getMyMenu();
      resetMenu(page);
      List<Breadcrumb> lstCrumbs = manageBreadCrumb(page);
      getSelectedMenu(page);

      if (textTitles != null && !textTitles.isEmpty()) {
        lstCrumbs.get(lstCrumbs.size() - 1).setLast(false);

        for (Entry<String, String> entry : textTitles.entrySet()) {
            if (StringUtils.isNotBlank(entry.getValue())) {
              lstCrumbs.add(new Breadcrumb(entry.getValue().replaceAll("<br/>", ""),
                    entry.getKey(), false));
            }
        }

        lstCrumbs.get(lstCrumbs.size() - 1).setLast(true);
      }

      return lstCrumbs;
  }

  private String getBreadCrumbText(List<Breadcrumb> lstCrumbs) {
      return lstCrumbs.stream().map(Breadcrumb::getText).collect(Collectors.joining(" - "));
  }

  protected Breadcrumb getLastBreadcrumb(List<Breadcrumb> lstCrumbs) {
    if (lstCrumbs.isEmpty()) return null;
    return lstCrumbs.get(lstCrumbs.size()-1);
  }

  protected String getBreadCrumbLast(List<Breadcrumb> lstCrumbs) {
    if (lstCrumbs.isEmpty()) return "";
    return getLastBreadcrumb(lstCrumbs).getText();
  }

  protected String getMetaDescription(List<Breadcrumb> lstCrumbs) {
    String metaDescription = StringUtils.EMPTY;
    if (lstCrumbs.isEmpty()) {
      metaDescription = "Légifrance";
    } else {
      int listSize = lstCrumbs.size();
      if (listSize < 4) {
        if (listSize == 3 && lstCrumbs.get(1) != null && lstCrumbs.get(1).getText().equals("Circulaires et instructions")) {
          metaDescription = getThirdLevelOfBreadCrumb(lstCrumbs.get(1));
          metaDescription = metaDescription + " > " + getThirdLevelOfBreadCrumb(lstCrumbs.get(2));
        } else {
          metaDescription = getThirdLevelOfBreadCrumb(lstCrumbs.get(lstCrumbs.size() - 1));
        }
      } else {
        int index = getIndex(lstCrumbs);
        if (lstCrumbs.get(2).getText().equals("Dossiers législatifs")) {
          metaDescription = getThirdLevelOfBreadCrumb(lstCrumbs.get(2));
        }
        for (int i = index; i < lstCrumbs.size(); i++) {
          if (StringUtils.isEmpty(metaDescription)) {
            metaDescription = getThirdLevelOfBreadCrumb(lstCrumbs.get(i));
          } else {
            metaDescription = metaDescription + " > " + getThirdLevelOfBreadCrumb(lstCrumbs.get(i));
          }
        }
      }
    }
    return metaDescription;

  }

  protected ModelAndView handleNoContentFound() {
      ModelAndView mavNotFound = new ModelAndView("displayAucunContenu");
      mavNotFound.setStatus(HttpStatus.NOT_FOUND);
      return mavNotFound;
    }

  private String getThirdLevelOfBreadCrumb(Breadcrumb breadCrumb) {
    return truncateIfNecessary(breadCrumb.getText(), 10, 3);
  }

  private int getIndex(List<Breadcrumb> lstCrumbs) {
    int index = 0;
    if ((lstCrumbs.get(2) != null && !lstCrumbs.get(2).getText().isEmpty()
        && lstCrumbs.get(2).getText().contains("Jurisprudence"))
        || (lstCrumbs.get(1) != null && !lstCrumbs.get(1).getText().isEmpty()
            && lstCrumbs.get(1).getText().contains("Accords collectifs"))
        || lstCrumbs.get(1) != null && !lstCrumbs.get(1).getText().isEmpty()
            && lstCrumbs.get(1).getText().contains("Législatif et réglementaire")) {
      index = 3;
    } else {
      index = 2;
    }
    return index;
  }

  private static String truncateIfNecessary(String sentence, int maxWordsFound,
        int minWordLength) {
      if (sentence == null) {
        return null;
      }
      Matcher matcher = SPACES_PATTERN.matcher(sentence);
      String result = sentence;
      int matchStartIndex = 0;
      int matchEndIndex = 0;
      int wordsFound = 0;
      int wordLength = 0;

      while (wordsFound < maxWordsFound && matchEndIndex < sentence.length()
            && matcher.find(matchEndIndex)) {
        matchStartIndex = matcher.start();
        wordLength = matchStartIndex - matchEndIndex;
        matchEndIndex = matchStartIndex + matcher.group().length();
        if (matchStartIndex != 0 && wordLength > minWordLength) {
            wordsFound++;
        }
      }
      if (matchEndIndex < sentence.length()) {
        result = sentence.substring(0, matchEndIndex) + "...";
      }
      return result;
  }

  private void truncateLastBreadcrumb(List<Breadcrumb> lstCrumbs) {
      Breadcrumb lastCrumb = lstCrumbs.get(lstCrumbs.size() - 1);
      // On raccourci le dernier élement du fil d'ariane s'il contient au moins 10 mots de plus
      // de 3 lettres
      lastCrumb.setText(truncateIfNecessary(lastCrumb.getText(), 10, 3));
  }

  /**
   * Methode permettant d'indiquer si la date de consultation d'un document correspond
   * ou non a la date courante. Deux conditions doivent etre reunies :
   * <li>La date de consultation cible doit correspondre a la date du jour.</li>
   * <li>La version du document cible doit etre INITIALE ou VIGUEUR</li>
   *
   * @param validDate Date de consultation du document cible.
   * @param state Etat juridique du document cible.
   * @return Si vaut {@code true}, pas d'ajout de date dans l'URL de consultation du document cible,
   * Si vaut {@code false}, ajout dans l'URL de consultation du document cible.
   */
  public  boolean computeIfCurrentDate(Date validDate, String state) {
    return validDate != null && StringUtils.isNotBlank(state) ? LegifranceDateUtils.isDateOfTheDay(validDate)
    && StringValidator.isVersionVigueurOrInit(EtatJuridique.getEnumFromValue(state)) : true;
  }

    /**
     * Methode permettant de recuperer le parametre {@code isSuggest} contenu dans l'URL si
     * une requete est envoyee depuis le controller dedie aux suggestions.
     *
     * @param httpServletRequest HTTP servlet.
     * @return {@code true} si la requete envoyee est envoyee par le controller de suggestion,
     * {@code false} sinon.
     */
  public boolean isFromSuggestion(HttpServletRequest httpServletRequest){
      return StringUtils.isNotBlank(httpServletRequest.getParameter(SUGGESTION_URL_PARAMETER))
              ? Boolean.valueOf(httpServletRequest.getParameter(SUGGESTION_URL_PARAMETER))
              : false;
  }
}
