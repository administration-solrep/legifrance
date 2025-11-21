package fr.gouv.lf.www.menu;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.StringUtils;

import fr.gouv.lf.commons.core.enums.facet.CodeFacet;
import fr.gouv.lf.commons.core.enums.facet.LawDecreeFacet;
import fr.gouv.lf.commons.core.enums.facet.ListConventionsFacet;

public enum Menu {
  /**
   * Permet de mapper l'énum avec le libellé de la bannière La classe @MenuController permet de
   * gérer la redirection
   */
  DROIT_NAT(
        "Droit national<br/>en vigueur",
        null,
        "Droit français",
        " expanded"),
  CONSTITUTION(
        "Constitution",
        "DROIT_NAT",
        "Informations relatives à la constitution française",
        " expanded"),
  CONSTITUTION_2(
        "Constitution",
        "CONSTITUTION",
        "Constitution française",
        ""),
  PREAMBULE("Préambule", "CONSTITUTION", "Préambule de la constitution", ""),
  DECLARATION(
        "Déclaration",
        "CONSTITUTION",
        "Déclaration de la constitution",
        ""),
  CODES("Codes", "DROIT_NAT", "Différents codes législatifs", ""),
  LOIS(
        "Textes consolidés",
        "DROIT_NAT",
        "Lois présentes dans le droit français",
        ""),
  JURISPRUDENCE(
        "Jurisprudence",
        "DROIT_NAT",
        "Jurisprudences prononcées en tribunal",
        " expanded"),
  CONSTIT(
        "Jurisprudence constitutionnelle",
        "JURISPRUDENCE",
        "Jurisprudence constitutionnelle",
        ""),
  ADMIN("Jurisprudence administrative", "JURISPRUDENCE", "Jurisprudence administrative", ""),
  JUDI("Jurisprudence judiciaire", "JURISPRUDENCE", "Jurisprudence judiciaire", ""),
  JUFI("Jurisprudence financière", "JURISPRUDENCE", "Jurisprudence financière", ""),
  CIRCULAIRES(
        "Circulaires et instructions",
        "DROIT_NAT",
        "Circulaires établies par les différentes institutions",
        ""),
  ACCORDS(
        "Accords collectifs",
        "DROIT_NAT",
        "Accords votés au sein de collectivités (entreprises, branches, associations...)",
        " expanded"),
  ACCORDS_COLLECTIF(
        "Accords de branche et conventions collectives",
        "ACCORDS",
        "Acords de branche",
        ""),
  ACCORDS_ENTREPRISE(
        "Accords d'entreprise",
        "ACCORDS",
        "Accords d'entreprise",
        ""),
  PUBLIS(
        "Publications<br/>officielles",
        null,
        "Publications faites par les différentes institutions",
        " expanded"),
  BO("Bulletins officiels", "PUBLIS", "Bulletins officiels", ""),
  BOCC(
        "Bulletins officiels des conventions collectives",
        "PUBLIS",
        "Bulletins officiels des conventions collectives",
        "expanded"),
  BOCC_TEXTS(
      "",
      "PUBLIS",
      "Bulletins officiels des conventions collectives",
      ""),
  JO("Journal officiel", "PUBLIS", "Journal officiel", ""),
  ABO_JO("Abonnement", "JO", "Abonnement", ""),
  DEABO_JO("Désabonnement", "JO", "Désabonnement", ""),
  DEBATS("Débats parlementaires", "PUBLIS", "Débats parlementaires", ""),
  QE("Questions écrites parlementaires", "PUBLIS", "Questions écrites parlementaires", ""),
  DOC_ADMIN("Documents administratifs", "PUBLIS", "Documents administratifs", ""),
  BODMR("Bulletin officiel des décorations, médailles et récompenses", "BO", "Bulletin officiel des décorations, médailles et récompenses", ""),
  AUTOUR(
        "Autour<br/>de la loi",
        null,
        "Informations qui sont liées à la loi",
        " expanded"),
  CODIF("Codification", "AUTOUR", "Codification", " expanded"),
  TABLE_CORRES(
        "Tables de concordance et dossiers des codes récents",
        "CODIF",
        "Tables de concordance et dossiers des codes récents",
        ""),
  RAPPORT_CODIF(
        "Rapport annuels de la Commission supérieure de codification",
        "CODIF",
        "Rapport annuels de la Commission supérieure de codification",
        ""),
  LEGI_REG("Législatif et réglementaire", "AUTOUR", "Législatif et réglementaire", " expanded"),
  DOSS_LEG("Dossiers législatifs", "LEGI_REG", "Dossiers législatifs", ""),
  IMPACT("Etudes d'impacts", "LEGI_REG", "Etudes d'impacts", ""),
  AVIS_CE(
        "Les avis du conseil d'Etat rendus sur les projets de loi",
        "LEGI_REG",
        "Les avis du conseil d'Etat rendus sur les projets de loi",
        ""),
  FICHES_IMPACT("Fiches d'impacts", "LEGI_REG", "Fiches d'impacts", ""),
  AUTORITE("Autorités", "AUTOUR", "Autorités", " expanded"),
  ADMIN_INDE(
        "Autorités administratives indépendantes",
        "AUTORITE",
        "Autorités administratives indépendantes",
        ""),
  PUBLIC_INDE(
        "Autorités publiques indépendantes",
        "AUTORITE",
        "Autorités publiques indépendantes",
        ""),
  ENTREPRISES("Entreprises", "AUTOUR", "Entreprises", " expanded"),
  VIGUEUR(
        "Tableau et chronologie des dates communes d'entrée en vigueur",
        "ENTREPRISES",
        "Tableau et chronologie des dates communes d'entrée en vigueur",
        ""),
  AFNOR(
        "Norme AFNOR d'application obligatoire",
        "ENTREPRISES",
        "Norme AFNOR d'application obligatoire",
        ""),
  LEGISTIQUE("Guide de légistique", "AUTOUR", "Guide de légistique", ""),
  SVA("SVA \"Silence vaut accord\"", "AUTOUR", "SVA \"Silence vaut accord\"", ""),
  DROIT_EURO(
        "Droit et jurisprudence<br/>de l'Union Européenne",
        null,
        "Droit européen",
        " small-menu expanded"),
  JOUE(
        "Journal officiel Union européenne",
        "DROIT_EURO",
        "Journal officiel de l'union européenne",
        ""),
  JURI_UE("Jurisprudence Union européenne", "DROIT_EURO", "Jurisprudence Union européenne", ""),
  MESURES_NAT(
        "Mesures nationales d'exécution",
        "DROIT_EURO",
        "Mesures nationales d'exécution",
        ""),
  DOSS_LEG_UE(
        "Dossiers législatifs Union européenne",
        "DROIT_EURO",
        "Dossiers législatifs Union européenne",
        ""),
  DROIT_INTER(
        "Droit<br/>international",
        null,
        "Droit international",
        " small-menu expanded"),
  TRAITES("Traités", "DROIT_INTER", "Traités", ""),
  JURI_CEDH("Jurisprudence CEDH", "DROIT_INTER", "Jurisprudence CEDH", ""),
  JURI_INTER("Juridictions internationales", "DROIT_INTER", "Juridictions internationales", ""),
  NOUS_CONTACTER("Nous contacter",null,null,"");
  private String resourceLabel;
  private String parentMenuCode;
  private String altText;
  private String classStyle;
  private boolean active;

  private static final String MENU_CLASS = "menu-item";
  private static final String VIGUEUR_LIBELLE_FACETTE = "VIGUEUR";

  Menu(String label, String parentCode, String altText, String style) {
      this.resourceLabel = label;
      this.parentMenuCode = parentCode;
      this.altText = altText;
      this.classStyle = MENU_CLASS + style;
      this.active = false;
  }

  public String getResourceLabel() {
      return resourceLabel;
  }

  public String getUrlAcces() {
      String url;
      switch (this) {
      case JO:
        url = "/jorf/jo";
        break;
      case CODES:
        url = "/liste/code?" + CodeFacet.TEXT_LEGAL_STATUS.getName() + "="+VIGUEUR_LIBELLE_FACETTE+"&"
              + CodeFacet.TEXT_LEGAL_STATUS.getName() + "=VIGUEUR_DIFF";
        break;
      case LOIS:
        url = "/liste/lois?" + LawDecreeFacet.TEXT_LEGAL_STATUS.getName() + "="+VIGUEUR_LIBELLE_FACETTE+"&"
              + LawDecreeFacet.TEXT_LEGAL_STATUS.getName() + "=ABROGE_DIFF";
        break;
      case ACCORDS_COLLECTIF:
        url = "/liste/idcc?init=true&" + ListConventionsFacet.LEGAL_STATUS.getName() + "="+VIGUEUR_LIBELLE_FACETTE+"&"
            + ListConventionsFacet.LEGAL_STATUS.getName() + "=VIGUEUR_ETEN&"
            + ListConventionsFacet.LEGAL_STATUS.getName() + "=VIGUEUR_NON_ETEN"+
            "&" +ListConventionsFacet.TEXTE_BASE.getName() + "="+ListConventionsFacet.TEXTE_BASE.name();
        break;
      case ACCORDS_ENTREPRISE:
        url = "/liste/acco";
        break;
      case DEBATS:
        url="/liste/debatsParlementaires";
        break;
      case DOSS_LEG:
        url = "/liste/legislatures";
        break;
      case DOC_ADMIN:
        url = "/liste/docAdmin";
        break;
      case ADMIN:
        url = "/search/cetat?tab_selection=cetat&searchField=ALL&query=&page=1&init=true";
        break;
      case JUFI:
        url = "/search/jufi?tab_selection=jufi&searchField=ALL&query=&page=1&init=true";
        break;
      case CONSTIT:
        url = "/search/constit?tab_selection=constit&searchField=ALL&query=&page=1&init=true";
        break;
      case JUDI:
        url = "/search/juri?tab_selection=juri&searchField=ALL&query=&page=1&init=true";
        break;
      case CIRCULAIRES:
        url = "/liste/circ";
        break;
      case DROIT_NAT:
        url ="/contenu/menu/droit-national-en-vigueur";
        break;
      case PUBLIS:
        url ="/contenu/menu/publications-officielles";
        break;
      case DROIT_INTER:
        url="/contenu/menu/droit-international";
        break;
      case AUTOUR:
        url="/contenu/menu/autour-de-la-loi";
        break;
      case DROIT_EURO:
        url="/contenu/menu/droit-et-jurisprudence-de-l-union-europeenne";
        break;
      case ACCORDS:
        url="/contenu/menu/droit-national-en-vigueur/accords-collectifs";
        break;
      case LEGI_REG:
        url="/contenu/menu/autour-de-la-loi/legislatif-et-reglementaire";
        break;
      case JURISPRUDENCE:
        url="/contenu/menu/droit-national-en-vigueur/jurisprudence";
        break;
      case BOCC:
        url = "/liste/bocc";
        break;
      case BOCC_TEXTS:
        url = "/liste/boccTexts";
        break;
      case QE:
        url = "/liste/questionsEcritesParlementaires";
        break;
      case BODMR:
        url = "/liste/bodmr";
        break;
      case BO:
        url = "/contenu/menu/publications-officielles/bulletins-officiels";
        break;
      default:
        url = "javascript:void(0);";
        break;

      }
      return url;
  }

  public String getParentMenuCode() {
      return parentMenuCode;
  }

  public boolean hasChildren() {
      return !getAllChildren().isEmpty();

  }

  /**
   * Retourne l'ensemble des éléments de menus dont le code du parent est celui du menu en cours,
   * retourne vide si rien n'a été trouvé
   *
   * @return
   */
  public List<Menu> getAllChildren() {
      List<Menu> lstChildren = new ArrayList<>();

      for (Menu menu : Menu.values()) {
        if (StringUtils.isNotBlank(menu.getParentMenuCode())
              && menu.getParentMenuCode().equalsIgnoreCase(this.toString())) {

            lstChildren.add(menu);

        }
      }

      return lstChildren;
  }

  /**
   *
   * @return Les menus n'ayant pas de parents une liste vide si aucun d'a été trouvé
   */
  public static List<Menu> getFirstAncestors() {
      List<Menu> lstAncestor = new ArrayList<>();
      for (Menu menu : Menu.values()) {
        if (menu.getParentMenuCode() == null &&  !Menu.NOUS_CONTACTER.equals(menu)) {

            lstAncestor.add(menu);
        }
      }
      return lstAncestor;
  }

  public String getAltText() {
      return altText;
  }

  public String getClassStyle() {
      return classStyle;
  }

  public boolean isActive() {
      return active;
  }

  public void changeActive(boolean active) {
      this.active = active;
  }

  public static List<Breadcrumb> manageBreadCrumb(String page) {

      List<Breadcrumb> breadcrumbList = new ArrayList<>();

      if (StringUtils.isNotBlank(page)) {
        Menu menuPage = Menu.valueOf(page);
        getBreadCrumbs(breadcrumbList, menuPage, true);
      }

      return breadcrumbList;

  }

  private static void getBreadCrumbs(List<Breadcrumb> breadcrumbs, Menu menuPage, boolean first) {

      // Si la page courrante est nulle => Rien a faire
      // On garde la liste des breadcrumbs telle que déjà construites
      if (menuPage == null) {
        return;
      }

      // Appel à la récursivité
      if (menuPage.getParentMenuCode() != null) {
        menuPage.changeActive(true);
        getBreadCrumbs(breadcrumbs, Menu.valueOf(menuPage.parentMenuCode), false);
      }

      // Traitement post recursivité.
      // Ajout du breadcrumb dans la liste
      breadcrumbs.add(new Breadcrumb(menuPage.getResourceLabel().replaceAll("<br/>", " "),
            menuPage.getUrlAcces(), first));

  }

  public static Menu getSelectedElement() {
      Menu selectedMenu = null;
      for (Menu elem : Menu.values()) {
        if (elem.isActive()) {
            selectedMenu = elem;
        }
      }

      return selectedMenu;
  }

}
