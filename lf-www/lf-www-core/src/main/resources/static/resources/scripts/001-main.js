////////////////////////////////////////////////////////////////////
//---------------------------main.js------------------------------//
////////////////////////////////////////////////////////////////////

// Breakpoints
var breakpoints = {
  zero:   0,
  tiny:   320,
  small:  544,
  medium: 768,
  large:  960,
  wide:   1280,
  mobileMaxWidth:  767,
  tabletMinWidth:  768,
  tabletMaxWidth:  1024,
  desktopMinWidth: 1025,
  siteMaxWidth:    1200,
  maxScrollBarWidth : 17
};

// Définition du nombre de jours dans chacun des mois de l'année
var DAYS_PER_MONTH = function(year) {
  return [ 31, ((year % 4 == 0 && year % 100 != 0) || year % 400 == 0) ? 29 : 28,	31, 30, 31, 30, 31, 31, 30, 31, 30, 31 ];
}

// Définition des type d'affichage des erreurs de champ de formulaire
var VALIDATION_DISPLAY_MODES = ['TOOLTIP', 'BLOCK'];

// Date JO min
var JO_DATE_MIN = new Date('1869', '0', '1');


// scroll icon retour en haut de page

$(document).scroll(function() {
  scrollHautPage();
});

function scrollHautPage() {
  if($(window).scrollTop() > 200){
    $('.back-top').css('display','flex');
    if($('.back-top').offset() != null || $('.back-top').offset() != undefined){
      if($('.back-top').offset().top + $('.back-top').height() >= $('.footer').offset().top - 500){
        $('.back-top').css('position', 'absolute');
        $('.stickyBarFormPreference').css('position', 'static');
        $('.stickyBarFormPreference').css('bottom', '94px');
        if(document.documentElement.getElementsByClassName('page-content').length === 0 || document.querySelector("main.main div.content div.main-col")  === 0){
          $('.back-top').css('bottom', '94px');
          }
          else{
            $('.back-top').css('bottom',  '65px');
          }
          $('.back-top').css('right', '7px');
        }

      if($(document).scrollTop() + window.innerHeight < $('.footer').offset().top - 80){
          $('.back-top').css('position', 'fixed');
          $('.back-top').css('bottom', '40px');
          $('.stickyBarFormPreference').css('position', 'fixed');
          $('.stickyBarFormPreference').css('bottom', '30px');
          if( (document.querySelector("div.layout-colonne div[class^='main']") === null && document.querySelector('main.main div.main-col') === null) || (document.querySelector("div.layout-colonne div[class^='main']") === undefined && document.querySelector('main.main div.main-col') === undefined )){
            $('.back-top').css('right', ($(window).width() - document.documentElement.getElementsByClassName('page-content')[0].clientWidth)/2 + 7 + 'px');
          }
          if( (document.querySelector("div.layout-colonne div[class^='main']") === null && document.querySelector('main.main div.main-col') != null) || (document.querySelector("div.layout-colonne div[class^='main']") === undefined && document.querySelector('main.main div.main-col') != undefined )){
            $('.back-top').css('right', ($(window).width() - document.querySelector('main.main div.main-col').clientWidth)/2 + + 7 + 'px');
          }
          else{
            $('.back-top').css('right', ($(window).width() - document.querySelector("div.layout-colonne div[class^='main']").clientWidth - document.querySelector("div.layout-colonne div[id^='col']").clientWidth)/2 + + 7 + 'px');
          }
        }
    }
  }else{
    $('.back-top').css('display','none');
  }
}

// Validateurs (triés par ordre alphabétique)
var formValidators = {
  utils : {
    isValidDate : function(val, format) {
      format = (typeof format == 'string') ? format : DEFAULT_DATE_FORMAT;
      var dateParts = val.match(/(\d+)/g),
        i = 0,
        formatParts = {};
      format.replace(/(yyyy|dd|mm)/g, function(part) {
        formatParts[part] = i++;
      });

      return (DAYS_PER_MONTH(dateParts[formatParts['yyyy']])[dateParts[formatParts['mm']] - 1]
        && dateParts[formatParts['dd']] <= DAYS_PER_MONTH(dateParts[formatParts['yyyy']])[dateParts[formatParts['mm']] - 1]
        && dateParts[formatParts['dd']] > 0);
    }
  },
  alpha : {
    validationFunction : function(val, params) {
      return new RegExp(/^[a-zA-Z]+$/).test(val);
    },
    message : function(params) {
      return 'Le champ doit contenir uniquement des lettres.';
    }
  },
  alpha_num : {
    validationFunction : function(val, params) {
      return new RegExp(/^[a-zA-Z0-9]+$/).test(val);
    },
    message : function(params) {
      return 'Le champ doit contenir uniquement des lettres et des chiffres.';
    }
  },
  alpha_num_dash : {
    validationFunction : function(val, params) {
      return new RegExp(/^[a-zA-Z0-9-]+$/).test(val);
    },
    message : function(params) {
      return 'Le champ doit contenir uniquement des lettres, des chiffres et des tirets.';
    }
  },
  between : {
    validationFunction : function(val, params) {
      // params doit être au format [min, max], e.g. ["30", "50"]
      return (new RegExp(/^[0-9]+.?[0-9]*$/).test(val)
          && val >= parseFloat(params[0])
          && val <= parseFloat(params[1])
        );
    },
    message : function(params) {
      return 'Le champ doit être un nombre entier compris entre ' + params[0] + ' et ' + params[1] + '.';
    }
  },
  checkbox_required : {
    validationFunction : function(val, params) {
      return val;
    },
    message : function(params) {
      return 'Veuillez cocher cette case si vous souhaitez continuer.';
    }
  },
  date_unique_format : {
    validationFunction : function(val, params) {
      // Si c'est vide c'est forcément valide
      if(val.length<=0){
        return true;
      }
      // params doit être au format [dateFormat], e.g. ["dd/mm/yyyy"]
      switch(params[0]) {
        case 'yyyy-mm-dd':
          return (new RegExp(/^[0-9]{4}-[0-9]{2}-[0-9]{2}$/).test(val)
            && formValidators.utils.isValidDate(val, params[0]));
          break;
                case DEFAULT_DATE_FORMAT:
                case 'mm/dd/yyyy':
        default:
          return (new RegExp(/^[0-9]{2}\/[0-9]{2}\/[0-9]{4}$/).test(val)
            && formValidators.utils.isValidDate(val, params[0]));
      }

    },
    message : function(params) {
      return 'Le champ doit être une date valide au format ' + params[0].replace(/d/g, 'j').replace(/y/g, 'a') + ', par exemple 31/12/2018.';
    }
  },
  date_range_format : {
    validationFunction : function(val, params) {
      // Si c'est vide c'est forcément valide
      if(val.length<=0){
        return true;
      }

      // params doit être au format [dateFormat, datesSeparator], e.g.
      // ["dd/mm/yyyy", ">"]
      if (val.indexOf(params[1].trim()) !== -1) {
        var dates = val.split(params[1].trim()),
          date1 = dates[0].trim(),
          date2 = dates[1].trim();
      } else {
        return false;
      }

      switch(params[0]) {
        case 'yyyy-mm-dd':
          return (new RegExp(/^[0-9]{4}-[0-9]{2}-[0-9]{2}$/).test(date1)
            && new RegExp(/^[0-9]{4}-[0-9]{2}-[0-9]{2}$/).test(date2)
            && formValidators.utils.isValidDate(date1, params[0])
            && formValidators.utils.isValidDate(date2, params[0]));
          break;
                case DEFAULT_DATE_FORMAT:
                case 'mm/dd/yyyy':
        default:
          return (new RegExp(/^[0-9]{2}\/[0-9]{2}\/[0-9]{4}$/).test(date1)
            && new RegExp(/^[0-9]{2}\/[0-9]{2}\/[0-9]{4}$/).test(date2)
            && formValidators.utils.isValidDate(date1, params[0])
            && formValidators.utils.isValidDate(date2, params[0]));
        }

    },
    message : function(params) {
      return 'Le champ doit être une période de dates valide au format ' + params[0] + ' ' + params[1] + ' ' + params[0] + '.';
    }
  },
  date_multiple_formats : {
    validationFunction : function(val, params) {
      // Si c'est vide c'est forcément valide
      if(val.length<=0){
        return true;
      }

      // params doit être au format [dateFormat, dateFormat,
      // dateFormat...], e.g. ["dd/mm/yyyy", "mm/yyyy", "yyyy"]
      var countValid = 0;
      for (var i in params) {
        if (params.hasOwnProperty(i)) {
          var dateFormat = params[i];
          switch(dateFormat) {
            case DEFAULT_YEAR_FORMAT:
            case 'yyyy':
              if (new RegExp(/^[0-9]{4}$/).test(val)) {
                countValid++;
              }
              break;
            case DEFAULT_MONTH_FORMAT:
            case 'mm/yyyy':
              if (new RegExp(/^[0-9]{2}\/[0-9]{4}$/).test(val)) {
                countValid++;
              }
            case 'yyyy-mm-dd':
              if (new RegExp(/^[0-9]{4}-[0-9]{2}-[0-9]{2}$/).test(val)
                && formValidators.utils.isValidDate(val, dateFormat)) {
                countValid++;
              }
              break;
            case DEFAULT_DATE_FORMAT:
            case 'mm/dd/yyyy':
            default:
              if (new RegExp(/^[0-9]{2}\/[0-9]{2}\/[0-9]{4}$/).test(val)
                && formValidators.utils.isValidDate(val, dateFormat)) {
                countValid++;
              }
              break;
          }
        }
      }

      if (countValid === 1) {
        return true;
      } else {
        return false;
      }
    },
    message : function(params) {
      return 'Le champ doit être une période de dates valide au format ' + params.join(' ou ').replace(/d/g, 'j').replace(/y/g, 'a') + ', par exemple 31/12/2018, 2018, ou 12/2018.';
    }
  },
  date_year_format : {
    validationFunction : function(val, params) {
      // params doit être au format [dateFormat], e.g. ["yyyy"]

      var dateFormat = params[0];
      switch(dateFormat) {
        case DEFAULT_YEAR_FORMAT:
        case 'yyyy':
        default:
          return (new RegExp(/^[0-9]{4}$/).test(val));
      }

    },
    message : function(params) {
      return 'Le champ doit être une date valide au format ' + params[0] + '.';
    }
  },
  date_month_format : {
    validationFunction : function(val, params) {
      // params doit être au format [dateFormat], e.g. ["mm/yyyy"]

      var dateFormat = params[0];
      switch(dateFormat) {
        case DEFAULT_MONTH_FORMAT:
        case 'mm/yyyy':
        default:
          return (new RegExp(/^[0-9]{2}\/[0-9]{4}$/).test(val));
      }

    },
    message : function(params) {
      return 'Le champ doit être une date valide au format ' + params[0] + '.';
    }
  },
  date_min_jo : {
    validationFunction : function(val, params) {
      if (!val) {
        return true;
      }

      var dateAsString;
      if (val.indexOf(DEFAULT_DATE_RANGE_SEPARATOR_TRIM) !== -1) {
        dateAsString = val.split(DEFAULT_DATE_RANGE_SEPARATOR_TRIM)[0].trim();
      } else {
        dateAsString = val;
      }

      if (!new RegExp(/^[0-9]{2}\/[0-9]{2}\/[0-9]{4}$/).test(dateAsString) || !formValidators.utils.isValidDate(dateAsString, DEFAULT_DATE_FORMAT)) {
        return true;
      }

      var dateParts = dateAsString.split(DEFAULT_DATE_FORMAT_SEPARATOR);
      var date = new Date(dateParts[2], dateParts[1] - 1, dateParts[0]);

      return date >= JO_DATE_MIN;
    },
    message : function(params) {
      return "Il n'y a pas de contenu disponible à la date indiquée. Veuillez indiquer une date à partir du 01/01/1869.";
    }
  },
  email : {
    validationFunction : function(val, params) {
      return new RegExp(/^(([^<>()\[\]\\.,;:\s@"]+(\.[^<>()\[\]\\.,;:\s@"]+)*)|(".+"))@((\[[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\.[0-9]{1,3}\])|(([a-zA-Z\-0-9]+\.)+[a-zA-Z]{2,}))$/).test(val);
    },
    message : function(params) {
      return 'Veuillez saisir une adresse email valide (ex. : prenom.nom@exemple.fr)';
    }
  },
  integer : {
    validationFunction : function(val, params) {
      return new RegExp(/^[0-9]+$/).test(val.toString());
    },
    message : function(params) {
      return 'Le champ doit être un nombre entier positif.';
    }
  },
  max : {
    validationFunction : function(val, params) {
      // params doit être au format [max], e.g. ["50"]
      return (new RegExp(/^[0-9]+.?[0-9]*$/).test(val)
          && val <= parseFloat(params[0])
        );
    },
    message : function(params) {
      return 'Le champ doit être un nombre entier inférieur à ' + params[0] + '.';
    }
  },
  min : {
    validationFunction : function(val, params) {
      // params doit être au format [min], e.g. ["30"]
      return (new RegExp(/^[0-9]+.?[0-9]*$/).test(val)
          && val >= parseFloat(params[0])
        );
    },
    message : function(params) {
      return 'Le champ doit être un nombre entier supérieur à ' + params[0] + '.';
    }
  },
  numeric : {
    validationFunction : function(val, params) {
      return new RegExp(/^-?[0-9]+.?[0-9]*$/).test(val);
    },
    message : function(params) {
      return 'Le champ doit être un nombre valide.';
    }
  },
  not_empty : {
    validationFunction : function(val, params) {
      return new RegExp(/([^\s])/).test(val);
    },
    message : function(params) {
      return 'Le champ ne doit pas être vide.';
    }
  },
  password : {
    validationFunction : function(val, params) {
      var result = zxcvbn(val);
      console.log("Password score : " + result.score)
      return result.score >= 2;
    },
    message : function(params) {
      return 'Le mot de passe saisi n\'est pas valide';
    }
  },
  phone_number : {
    validationFunction : function(val, params) {
      return new RegExp(/^(?:(?:\+|00)33|0)\s*[1-9](?:[\s\.-]*\d{2}){4}$/).test(val);
    },
    message : function(params) {
      return 'Le champ doit être un numéro de téléphone français valide.';
    }
  },
  required : {
    validationFunction : function(val, params) {
      return new RegExp(/([^\s])/).test(val);
    },
    message : function(params) {
      return 'Ce champ ne peut pas être vide';
    }
  },
}

// ################### Polyfill #################\\

// polyfill for Array.find() (not supported by Internet Explorer)
// https://developer.mozilla.org/en-US/docs/Web/JavaScript/Reference/Global_Objects/Array/find
if (!Array.prototype.find) {
  Object.defineProperty(Array.prototype, 'find', {
    value: function(predicate) {
      if (this == null) {
        throw TypeError('"this" is null or not defined');
      }
      var o = Object(this);
      var len = o.length >>> 0;
      if (typeof predicate !== 'function') {
        throw TypeError('predicate must be a function');
      }
      var thisArg = arguments[1];
      var k = 0;
      while (k < len) {
        var kValue = o[k];
        if (predicate.call(thisArg, kValue, k, o)) {
          return kValue;
        }
        k++;
      }
      return undefined;
    },
    configurable: true,
    writable: true
  });
}

// Lorsque le DOM est prêt
$(document).ready(function() {

  fixAnchorFocus();

  // Initialisations des régions dépliantes
  initCollapsibleRegions();

  // Initialisation de la colonne des facettes
  initFacettesToggleButton();
  initFacettesToggleButtonMobile();

  // autres éléments afficher cacher
  showHideElement();

  // Initialisation de la barre d'onglets
  initTabs();

  // Initialisation des cases à cocher graphiques
  initGraphicCheckboxes();

  // Initialisation des boutons radios graphiques
  initGraphicRadiosButtons();

  // Initialisation des modales
  initModals();

  // Initialisation du cookie disclaimer
  // [ALM - 329] refonte bandeau acceptation cookies
  // initCookieDisclaimer();
  // Initialisation du panel de Gestion des Cookies
  initPanelGestionDesCookies();

  // Initialisation de la validation
  initFormValidation();

    // Initialisation du Echap pour élements survolés
    initEscTooltips();

  // Initialisation des liens d'évitement
  initSkipLinks();

  // Initialisation de la fermeture du menu fonds pour navigation clavier et souris
  initCloseMenu();

  // Initialisation des tables du contenu mobile
  initContentTables();

  // Formatage des titres des articles
  initSectionClasses();

  //
  initTips();

  // Initialisation du titre de page pour l'accueil et les résultats de
  // recherche
  managePageTitle();

  if ($("input[type='checkbox'][name='seeAbrogated']").length > 0) {
    var elemId =$("input[type='checkbox'][name='seeAbrogated']").data('id');
    if(!$("input[type='checkbox'][name='seeAbrogated']").is(':checked')) {
      $("input[type='checkbox'][name='seeAbrogated']").prop('checked', (Cookies.get('seeAbrogated-' + elemId) === "true"));
    }
    var path = window.location.href;
    var splitPath = path.split('/');
    // Si baseUrl contient "conv_coll" : méthode specifique pour ce fond.
    if(path.includes("conv_coll")){
      showHideAbrogatedKali($("input[type='checkbox'][name='seeAbrogated']").is(':checked'), elemId);
    }else{
      showHideAbrogated($("input[type='checkbox'][name='seeAbrogated']").is(':checked'), elemId);
    }
  };

  /*
    Ajoute dynamiquement une ancre (#id...) à l’URL avant de rediriger vers le lien,
    pour permettre un retour précis à l’endroit cliqué depuis la page suivante.
  */
  $('a.jorfLink').on('click', function (event) {
    event.preventDefault(); // Bloque la navigation immédiate

    const cssId = $(this).attr("id"); // par exemple idJORFTEXT000052229429
    if (cssId) {
      const currentUrl = window.location.href.split("#")[0]; // URL sans ancre
      const newUrl = `${currentUrl}#${cssId}`; // Ajoute l’ancre
      window.history.replaceState(null, "", newUrl); // Met à jour l’URL sans recharger

      const href = $(this).attr("href"); // Redirige ensuite vers le lien réel
      if (href) {
        window.location.href = href;
      }
    }
  });

  // Initialisation de l'effet grisé sur la page résultats de recherche lors
  // d'un rechargement de la page/modif des critères de recherche
  getOverlay();

  // Effet grisé responsive
  resizeOverlay();

  copyFunction();

});

/*******************************************************************************
 * Fonction
 ******************************************************************************/
function fixAnchorFocus() {
  // Fixes anchor focus in Chrome/Safari/IE by setting the tabindex of the
  // target container to -1 on click/enter
  // see ->
  // http://stackoverflow.com/questions/3572843/skip-navigation-link-not-working-in-google-chrome/6188217#6188217
  $('body').on('click', 'a[href^="#"]:not([href="#"])', function(event){
    event.preventDefault();
      var anchortarget = $(this).attr("href");

      $('html, body').animate({
      scrollTop: $(anchortarget).offset().top
    }, 0, function() {
            focusTarget(anchortarget);
    });

  });

  if (window.location.hash) {
        focusTarget(window.location.hash);
  }
}

function focusTarget(id) {
    var $target = $(id);

    $target.focus();

    // if the target doesn't get the focus by itself (= it isn't an interactive
  // element), force it with a tabindex -1
    if (!$target.is(':focus')) {
        $target.attr("tabindex", -1);
        $target.focus();
        // remove tabindex so it doesn't interfere with focus events (ex :
    // collapsible)
        $target.removeAttr("tabindex");
    }
}

function sortNumber(a, b) {
  return a - b;
}

function findNextIndex(){
  var indexToCreate = "0";


  var buttons= $( "button[id^='label_expand_']");
  if(buttons!= null && buttons.length>0){
    var ids = [];
    buttons.each(function(){
      ids.push(parseInt($(this).attr('id').split("label_expand_")[1]));
    });
    ids.sort(sortNumber);
    var lastIndex = ids[ids.length-1];
    indexToCreate = lastIndex+1;
  }


  return indexToCreate;
}

// Pour le marquage Eulerian, un format sans accents, caractères spéciaux, sans
// espaces et en minuscule est fortement recommandé.
// Cette fonction nettoie entre autre les titres qui sont les éléments les plus
// succeptibles de posséder toutes ces particularités.
function cleanTitleForEulerian( title ){

  if (title === null){

    return "";

  } else {

    var accent = [
      'À', 'à', 'Á', 'á', 'Â', 'â', 'Ã', 'ã', 'Ä', 'ä',
      'Å', 'å', 'Æ', 'æ', 'Ç', 'ç', 'Ð', 'ð', 'È', 'è',
      'É', 'é', 'Ê', 'ê', 'Ë', 'ë', 'Ì', 'ì', 'Í', 'í',
      'Î', 'î', 'Ï', 'ï', 'Ñ', 'ñ', 'Ò', 'ò', 'Ó', 'ó',
      'Ô', 'ô', 'Õ', 'õ', 'Ö', 'ö', 'œ', 'Œ', 'Ø', 'ø',
      'ß', 'Ù', 'ù', 'Ú', 'ú', 'Û', 'û', 'Ü', 'ü', 'Ý',
      'ý', 'Þ', 'þ', 'Ÿ', 'ÿ'
          ];
        var noAccent = [
      'A', 'a', 'A', 'a', 'A', 'a', 'A', 'a', 'A', 'a',
      'A', 'a', 'AE','ae','C', 'c', 'D', 'o', 'E', 'e',
      'E', 'e', 'E', 'e', 'E', 'e', 'I', 'i', 'I', 'i',
      'I', 'i', 'I', 'i', 'N', 'n', 'O', 'o', 'O', 'o',
      'O', 'o', 'O', 'o', 'O', 'o', 'oe','OE','O', 'o',
      'B', 'U', 'u', 'U', 'u', 'U', 'u', 'U', 'u', 'Y',
      'y', 'P', 'p', 'Y', 'y'];

    // Remplacement des caractères accentués par leur version "nu"
    for(var i = 0; i < accent.length; i++){
              title = title.split(accent[i]).join(noAccent[i]);
          }

    // Remplacement des sauts de ligne et des tabulations par du vide
    title = title.replace("\\n", "").replace("\\t", "");
    // Remplacement des espaces par des "_" qui est le seul spécial char
    // accepté
    title = title.split(" ").join("_");

    // Retrait de l'ensemble des spécial char (cette méthode conserve : "_",
    // ".", "~", "/", "-")
    var regex = new RegExp('[^\\w\.~\/-]');

    return title.split(regex).join("").substr(0,230).toLowerCase();

  }
}

function eulerianClick(element, reference){

    var action = [];

  var pathName = window.location.pathname;
  var pageName = cleanTitleForEulerian(document.title);
  var nameSetUp = (reference != null) ? reference : element.closest("li").id;
  var actionName = "";
  var interaction = "";
  var pName = "heading_hierarchy";
  var pValue = "";
  var global_context = "";
  var local_context = "";
  var freeSlot = "";
  var category = "custom_event";
  var actionLabel = [];

  // On adapte le nom et le type du marquage de clic
  switch (nameSetUp) {

      // Marquage du clic :
      // // d'impression :
    // de page
        case 'print-page-button':
            actionName = "(imprimer)_page";
            interaction = "imprimer";
            global_context = "page";
            local_context = "button";
            pValue = "page";
            freeSlot = pageName;
            break;

    // de copie de texte
        case 'text-copy-button':
            actionName = "(copier)_texte";
            interaction = "copier";
            global_context = "page";
            local_context = "button";
            pValue = "texte";
            freeSlot = pageName;
            break;
    // de chronoLegi
      case 'ImprimerChrono':
          actionName = "(imprimer)_page";
            interaction = "imprimer";
            global_context = "page";
            local_context = "button";
            pValue = "page";
            freeSlot = pageName;
        break;
    // de comparaison
      case 'ImprimerComparaison':
        actionName = "(imprimer)_page";
            interaction = "imprimer";
            global_context = "page";
            local_context = "button";
            pValue = "page";
            freeSlot = pageName;
        break;
      // // dans les articles
    // sur "Versions"
      case 'Versions':
        nomArticle = cleanTitleForEulerian(element.getAttribute("data-num"));
        actionName = "(click_contenu)_version_"+nomArticle;
            interaction = "click_contenu";
            global_context = "page";
            local_context = "button";
            pValue = "version_"+nomArticle;
            freeSlot = pageName.replace("_-_legifrance", "");
        break;
    // sur "Liens relatifs"
      case 'LiensRelatifs':
        nomArticle = cleanTitleForEulerian(element.getAttribute("data-articleid"));
            actionName = "(click_contenu)_liens_relatifs_"+nomArticle;
            interaction = "click_contenu";
            global_context = "page";
            local_context = "button";
            pValue = "liens_relatifs_"+nomArticle;
            freeSlot = pageName.replace("_-_legifrance", "");
        break;
    // sur "Informations"
      case 'Informations':
        nomArticle = cleanTitleForEulerian(element.getAttribute("data-articleid"));
            actionName = "(click_contenu)_informations_"+nomArticle;
            interaction = "click_contenu";
            global_context = "page";
            local_context = "button";
            pValue = "informations_"+nomArticle;
            freeSlot = pageName.replace("_-_legifrance", "");
            break;
        // sur "Informations pratiques"
        case 'InformationsPratiques':
            nomElement = element.getAttribute("data-context") == 'article' ? cleanTitleForEulerian(element.getAttribute("data-articleid")):cleanTitleForEulerian(element.getAttribute("aria-describedby"));
            actionName = "(click_contenu)_informations_pratiques_"+nomElement;
            interaction = "click_contenu";
            global_context = "page";
            local_context = "button";
            pValue = "informations_pratiques_"+nomElement;
            freeSlot = pageName.replace("_-_legifrance", "");
            break;

      // // sur Version :
    // Initiale
      case 'RechTCVI':
            actionName = "(selection_version)_initiale";
            interaction = "selection_version";
            global_context = "page";
            local_context = "button";
            pValue = "initiale";
            freeSlot = cleanTitleForEulerian(element.closest("article").firstChild.textContent);
            break;
    // Consolidée
        case 'RechTCVC':
            actionName = "(selection_version)_consolidee";
            interaction = "selection_version";
            global_context = "page";
            local_context = "button";
            pValue = "consolidee";
            freeSlot = cleanTitleForEulerian(element.closest("article").firstChild.textContent);
            actionLabel = [interaction,global_context,local_context,nomTexte,category];
            break;
        case 'resultatRecherche':
            actionName = "(selection_resultat)_num_resultat";
            interaction = "selection_resultat";
            global_context = "page";
            local_context = "button";
            pValue = "num_resultat";
            freeSlot = cleanTitleForEulerian(element.textContent);
            break;

        case 'select-filter-content-codes':
            actionName = document.location.pathname == '/recherche' ? "(recherche_avancee)_fond": "(recherche)_fond";
            interaction = document.location.pathname == '/recherche' ? "recherche_avancee": "recherche";
            global_context = "page";
            local_context = "button";
            pValue = "fond";
            freeSlot = "code";
            break;

        case 'select-filter-content-lois':
            actionName = document.location.pathname == '/recherche' ? "(recherche_avancee)_fond":"(recherche)_fond";
            interaction = document.location.pathname == '/recherche' ? "recherche_avancee":"recherche";
            global_context = "page";
            local_context = "button";
            pValue = "fond";
            freeSlot = "lawarticledecree";
            break;

        case 'select-filter-content-JORF':
            actionName = document.location.pathname == '/recherche' ? "(recherche_avancee)_fond":"(recherche)_fond";
            interaction = document.location.pathname == '/recherche' ? "recherche_avancee":"recherche";
            global_context = "page";
            local_context = "button";
            pValue = "fond";
            freeSlot = "jorf";
            break;

        case 'select-filter-content-CIRC':
            actionName = document.location.pathname == '/recherche' ? "(recherche_avancee)_fond":"(recherche)_fond";
            interaction = document.location.pathname == '/recherche' ? "recherche_avancee":"recherche";
            global_context = "page";
            local_context = "button";
            pValue = "fond";
            freeSlot = "circ";
            break;

        case 'select-filter-content-jurisprudence-constitutionnelle':
            actionName = document.location.pathname == '/recherche' ? "(recherche_avancee)_fond":"(recherche)_fond";
            interaction = document.location.pathname == '/recherche' ? "recherche_avancee":"recherche";
            global_context = "page";
            local_context = "button";
            pValue = "fond";
            freeSlot = "constit";
            break;

        case 'select-filter-content-jurisprudence-administrative':
            actionName = document.location.pathname == '/recherche' ? "(recherche_avancee)_fond":"(recherche)_fond";
            interaction = document.location.pathname == '/recherche' ? "recherche_avancee":"recherche";
            global_context = "page";
            local_context = "button";
            pValue = "fond";
            freeSlot = "cetat";
            break;

        case 'select-filter-content-jurisprudence-judiciaire':
            actionName = document.location.pathname == '/recherche' ? "(recherche_avancee)_fond":"(recherche)_fond";
            interaction = document.location.pathname == '/recherche' ? "recherche_avancee":"recherche";
            global_context = "page";
            local_context = "button";
            pValue = "fond";
            freeSlot = "juri";
            break;

        case 'select-filter-content-jurisprudence-financiere':
            actionName = document.location.pathname == '/recherche' ? "(recherche_avancee)_fond":"(recherche)_fond";
            interaction = document.location.pathname == '/recherche' ? "recherche_avancee":"recherche";
            global_context = "page";
            local_context = "button";
            pValue = "fond";
            freeSlot = "jufi";
            break;

        case 'select-filter-content-accords':
            actionName = document.location.pathname == '/recherche' ? "(recherche_avancee)_fond":"(recherche)_fond";
            interaction = document.location.pathname == '/recherche' ? "recherche_avancee":"recherche";
            global_context = "page";
            local_context = "button";
            pValue = "fond";
            freeSlot = "kali";
            break;

        case 'select-filter-content-ACCO':
            actionName = document.location.pathname == '/recherche' ? "(recherche_avancee)_fond":"(recherche)_fond";
            interaction = document.location.pathname == '/recherche' ? "recherche_avancee":"recherche";
            global_context = "page";
            local_context = "button";
            pValue = "fond";
            freeSlot = "acco";
            break;

        case 'select-filter-content-CNIL':
            actionName = document.location.pathname == '/recherche' ? "(recherche_avancee)_fond":"(recherche)_fond";
            interaction = document.location.pathname == '/recherche' ? "recherche_avancee": "recherche";
            global_context = "page";
            local_context = "button";
            pValue = "fond";
            freeSlot = "cnil";
            break;

        case 'select-filter-content-all':
            actionName = document.location.pathname == '/recherche' ? "(recherche_avancee)_fond":"(recherche)_fond";
            interaction = document.location.pathname == '/recherche' ? "recherche_avancee":"recherche";
            global_context = "page";
            local_context = "button";
            pValue = "fond";
            freeSlot = "all";
            break;

        case 'form-check-label':
            actionName = document.location.pathname == '/recherche' ? "(recherche_avancee)_champ":"(recherche)_champ";
            interaction = document.location.pathname == '/recherche' ? "recherche_avancee":"recherche";
            global_context = "page";
            local_context = "button";
            pValue = "champ";
            freeSlot = cleanTitleForEulerian(element.textContent);
            break;

        // sur l'ouverture des détail d'une date
        case 'ChronoTexteVersion':
            actionName = "(click_chronolegi)_version";
            interaction = "click_chronolegi";
            global_context = "page";
            local_context = "button";
            pValue = "version";
            freeSlot = cleanTitleForEulerian(element.textContent);
            break;

        // Clic sur le bouton d'aujourd'hui
        case 'datepicker-today-button':
            actionName = "(click_chronolegi)_aujourdhui";
            interaction = "click_chronolegi";
            global_context = "page";
            local_context = "button";
            pValue = "aujourdhui";
            break;

        // // d'ouverture du sommaire
        case 'NaviguerDansLeSommaire':
            actionName = "(click_contenu)_navigation_sommaire";
            interaction = "click_contenu";
            global_context = "page";
            local_context = "button";
            pValue = "navigation_sommaire";
            freeSlot = pageName.replace("_-_legifrance", "");
            break;

        // // des boutons de navigations
        case 'next-article':
        case 'next-article-sticky':
            actionName = "(click_bouton_article)_suivant";
            interaction = "click_bouton_article";
            global_context = "page";
            local_context = "button";
            pValue = "suivant";
            freeSlot = cleanTitleForEulerian(document.getElementsByClassName('name-article')[0].id);
            break;
        case 'previous-article':
        case 'previous-article-sticky':
            actionName = "(click_bouton_article)_precedent";
            interaction = "click_bouton_article";
            global_context = "page";
            local_context = "button";
            pValue = "precedent";
            freeSlot = cleanTitleForEulerian(document.getElementsByClassName('name-article')[0].id);
            break;
        case 'next-section':
        case 'next-section-sticky':
            actionName = "(click_bouton_block)_suivant";
            interaction = "click_bouton_block";
            global_context = "page";
            local_context = "button";
            pValue = "suivant";
            freeSlot = pageName.replace("_-_legifrance", "");
            break;
        case 'previous-section':
        case 'previous-section-sticky':
            actionName = "(click_bouton_block)_precedent";
            interaction = "click_bouton_block";
            global_context = "page";
            local_context = "button";
            pValue = "precedent";
            freeSlot = pageName.replace("_-_legifrance", "");
            break;

        // // d'ouverture d'abstract pour les jurisprudences administratives
        case 'abstractButton':
            actionName = "(click_contenu)_abstrats";
            interaction = "click_contenu";
            global_context = "page";
            local_context = "button";
            pValue = "abstrats";
            freeSlot = pageName.replace("_-_legifrance", "");
            break;

        case 'accesRapide':
          actionName = "(click_accueil)_acces_rapide";
          interaction = "click_accueil";
          pValue = "acces_rapide";
          freeSlot = cleanTitleForEulerian(element.title);
          break;

        case 'dernierJo':
            actionName = "(click_accueil)_jorf";
            interaction = "click_accueil";
            pValue = "jorf";
            freeSlot = cleanTitleForEulerian(element);
            break;

        case 'rechercheAvancee':
          actionName = "(click_accueil)_recherche_avancee";
          interaction = "click_accueil";
          pValue = "recherche_avancee";
          break;

        case 'dateJorfHome':
          actionName = "(click_accueil)_jorf_par_date";
          interaction = "click_accueil";
          pValue = "jorf_par_date";
          break;

        // de téléchargement de pdf
        case 'JOE_INAP':
          var nomDocument = cleanTitleForEulerian(document.querySelector("h1.pdf-title").innerText)
          actionName = "(telechargement)_" + nomDocument;
          interaction = "telechargement";
          global_context = "pdfinap";
          local_context = "button";
          pValue = nomDocument;
          break;
        case 'JOE_TEXTE':
        case 'JOE':
        case 'JO_PAT':
          var nomDocument = cleanTitleForEulerian(document.querySelector("h1.pdf-title").innerText)
          actionName = "(telechargement)_" + nomDocument;
          interaction = "telechargement";
          global_context = "pdfjo";
          local_context = "button";
          pValue = nomDocument;
          break;
        case 'DAE':
          var nomDocument = cleanTitleForEulerian(document.querySelector("h1.pdf-title").innerText)
          actionName = "(telechargement)_" + nomDocument;
          interaction = "telechargement";
          global_context = "pdfdae";
          local_context = "button";
          pValue = nomDocument;
          break;
        case 'CIRC':
          var nomDocument = cleanTitleForEulerian(document.querySelector("h1.pdf-title").innerText)
          actionName = "(telechargement)_" + nomDocument;
          interaction = "telechargement";
          global_context = "pdfcirc";
          local_context = "button";
          pValue = nomDocument;
          break;
        case 'DEBAT':
          var nomDocument = cleanTitleForEulerian(document.querySelector("h1.pdf-title").innerText)
          actionName = "(telechargement)_" + nomDocument;
          interaction = "telechargement";
          global_context = "pdfdebats";
          local_context = "button";
          pValue = nomDocument;
          break;
        case 'QE':
          var nomDocument = cleanTitleForEulerian(document.querySelector("h1.pdf-title").innerText)
          actionName = "(telechargement)_" + nomDocument;
          interaction = "telechargement";
          global_context = "pdfqr";
          local_context = "button";
          pValue = nomDocument;
          break;
        case 'BOCC':
          if (document.location.search.split("isForGlobalBocc=")[1].substring(0,4) == "true"){
              global_context = "pdfbocc";
          } else {
            global_context = "pdfbocctexte";
          }
          var nomDocument = cleanTitleForEulerian(document.querySelector("h1.pdf-title").innerText)
            actionName = "(telechargement)_" + nomDocument;
            interaction = "telechargement";
            local_context = "button";
            pValue = nomDocument;
            break;
        case 'KALI':
          var nomDocument = cleanTitleForEulerian(document.querySelector("h1.pdf-title").innerText)
          actionName = "(telechargement)_" + nomDocument;
          interaction = "telechargement";
          global_context = "pdfcc";
          local_context = "button";
          pValue = nomDocument;
          break;
        case 'DOCACCO':
          var nomDocument = cleanTitleForEulerian(document.querySelector("h1.pdf-title").innerText)
          actionName = "(telechargement)_" + nomDocument;
          interaction = "telechargement";
          global_context = "docacco";
          local_context = "button";
          pValue = nomDocument;
          break;
        case 'BODMR':
          var nomDocument = cleanTitleForEulerian(document.querySelector("h1.pdf-title").innerText)
          actionName = "(telechargement)_" + nomDocument;
          interaction = "telechargement";
          global_context = "pdfbodmr";
          local_context = "button";
          pValue = nomDocument;
          break;
  };

    actionLabel = [interaction,global_context,local_context,freeSlot,category];

    action.push('actionname', actionName);
    action.push('actionlabel', actionLabel.join(","));
    action.push('actionpname', pName);
    action.push('actionpvalue', pValue);

    if (action.length > 0) {
        window.EA_push('action', action);
    }
}

// Marquage pour le menu "Accès rapide" de la page accueil
function accesRapideEulerian() {
    components = document.querySelectorAll(".home-blocks .block-home_blocks_acces_rapides .acces_rapide > ul > li.content-item > p > span.name > a");
    for (let i = 0; i < components.length; i++) {
        components[i].addEventListener("click", function() {
            eulerianClick(this, 'accesRapide')
        })
    }
}

function eulerianClickLienSp(element, lienFiche) {

    var action = [];
  var actionName = "";
  var interaction = "";
  var pName = "heading_hierarchy";
  var pValue = "";
  var global_context = "";
  var local_context = "";
  var freeSlot = "";
  var category = "custom_event";
  var actionLabel = [];

    var lien = cleanTitleForEulerian(element.getAttribute("data-titrelien"));

    const regex = /F[0-9]+/;
    var nomFiche = lienFiche.match(regex)[0];

    actionName = "(click_lien_fiche_service-public.fr)_informations_pratiques_"+lien;
    interaction = "click_lien_fiche_service-public.fr";
    global_context = "content";
    local_context = "link";
    pValue = "informations_pratiques_"+lien;
    freeSlot = nomFiche.toLowerCase();

    actionLabel = [interaction,global_context,local_context,freeSlot,category];

    action.push('actionname', actionName);
    action.push('actionlabel', actionLabel.join(","));
    action.push('actionpname', pName);
    action.push('actionpvalue', pValue);

    window.EA_push('action', action);
}

function getPageGroup(pathname, reference) {

  var fond = pathname;
  fond = fond.toLowerCase();
  if(fond.includes("/search/") || fond.includes("/liste/")) {
    fond = fond.split("/")[2];
  }else if(fond.includes("/download/")){
    fond = fond.split("/")[3];
  }else {
    fond = fond.split("/")[1];
  }
  if(fond==undefined){
    fond = reference.toLowerCase();
  }

  switch(fond) {

    case 'code':
    case 'codes':
    case 'lois':
    case 'loda':
    case 'kali':
    case 'idcc':
    case 'conv_coll':
  case 'jufi':
  case 'juri':
  case 'cetat':
  case 'ceta':
  case 'constit':
  case 'cons':
  case 'acco':
  case 'circ':
  case 'circulaire':
    pageGroup = 'droit_national';
    break;
  case 'jorf':
  case 'joe_inap':
    case 'bocc':
  case 'bocctexts':
  case 'debatsParlementaires':
  case 'debat':
  case 'questionsEcritesParlementaires':
  case 'questionEcrite':
  case 'docadmin':
    pageGroup = 'publications_officielles';
    break;
  case 'legislatures':
    case 'dossierslegislatifs':
      pageGroup = 'autour_de_la_loi';
      break;
  case 'cnil':
    pageGroup = 'autres';
    break;
  case 'all':
  case 'recherche':
    pageGroup = 'recherche';
    break
  default:
    pageGroup = '';
  }
  return pageGroup;
}

/*******************************************************************************
 * Fonction
 ******************************************************************************/
function initCollapsibleRegions() {
  /*
  * jQuery simple and accessible hide-show system (collapsible regions),
  * using ARIA
  *
  * version v1.7.0 Website: https://a11y.nicolas-hoffmann.net/hide-show/
  * License MIT:
  * https://github.com/nico3333fr/jquery-accessible-hide-show-aria/blob/master/LICENSE
  */
  // loading expand paragraphs
  // these are recommended settings by a11y experts. You may
  // update to fulfill
  // your needs, but be sure of what you’re doing.
  var attr_control = 'data-controls',
    attr_expanded = 'aria-expanded',
    attr_labelledby = 'data-labelledby',
    attr_hidden = 'data-hidden',
    $expandmore = $('.js-expandmore'),
    $body = $('body'),
    delay = 1500,
    hash = window.location.hash.replace("#", ""),
    multiexpandable = true,
    expand_all_text = 'Tout déplier',
    collapse_all_text = 'Tout replier';

  // S'il y a au moins une zone à développer
  if ($expandmore.length) {
    // Pour chaque zone à développer
    $expandmore.each(function(index_to_expand) {
      var $this = $(this),
        index_lisible = findNextIndex(),
        options = $this.data(),
        $hideshow_prefix_classes = typeof options.hideshowPrefixClass !== 'undefined' ? options.hideshowPrefixClass + '-' : '',
        $to_expand = $this.next(".js-to_expand"),
        $expandmore_text = $this.html();

      var $button = $this.children('.js-expandmore-button');
      if ($button.length === 0) {

        // Ajout d'un button
        $this.html('<button type="button" class="'
          + $hideshow_prefix_classes
          + 'expandmore__button js-expandmore-button"><span class="expand-sign" aria-hidden="true"></span>'
          + $expandmore_text
          + '</button>');
        $button = $this.children('.js-expandmore-button');


        // Ajout
        $to_expand
          .addClass($hideshow_prefix_classes + 'expandmore__to_expand')
          .stop()
          .delay(delay)
          .queue(
            function() {
              var $this = $(this);
              if ($this.hasClass('js-first_load')) {
                $this.removeClass('js-first_load');
              }
            });

        // Modification des attributs du button
        $button.attr('id', 'label_expand_' + index_lisible);
        $button.attr(attr_control, 'expand_' + index_lisible);
        $button.attr(attr_expanded, 'false');

        // Modification des attributs de la zone à développer
        $to_expand.attr('id', 'expand_'	+ index_lisible);
        $to_expand.attr(attr_hidden, 'true');
        $to_expand.attr(attr_labelledby, 'label_expand_' + index_lisible);

        // quick tip to open (if it has class is-opened or if hash is in
        // expand)
        if ($to_expand.hasClass('is-opened') || (hash !== "" && $to_expand.find($("#" + hash)).length)) {
          $button.addClass('is-opened').attr(attr_expanded, 'true');
          $to_expand.removeClass('is-opened').removeAttr(attr_hidden);
        }

        // Si le bouton radio est sélectionné, ajout d'une classe
        // is-checked pour coloration du bouton expandmore
        if ($this.prev('.option-radio').find('input[type=radio]').not(':checked').length) {
          $this.find('.expandmore__button').addClass('not-checked');
        }
      }
    });
  }

  $body.on('click', '.js-expandmore-button', function(event) {
    var $this = $(this),
      $destination = $('#' + $this.attr(attr_control));

    if ($this.attr(attr_expanded) === 'false') {

      if (multiexpandable === false) {
        $('.js-expandmore-button')
          .removeClass('is-opened')
          .attr(attr_expanded, 'false');
        $('.js-to_expand').attr(attr_hidden, 'true');
      }

      $this.addClass('is-opened').attr(attr_expanded,	'true');
      $destination.removeAttr(attr_hidden);
    } else {
      $this.removeClass('is-opened').attr(attr_expanded, 'false');
      $destination.attr(attr_hidden, 'true');
    }

    event.preventDefault();
    event.stopImmediatePropagation();
  });

  $body.on('click keydown', '.js-expandmore', function(event) {
    var $this = $(this),
      $target = $(event.target),
      $button_in = $this.find('.js-expandmore-button');

    if (!$target.is($button_in)	&& !$target.closest($button_in).length) {

      if (event.type === 'click') {
        $button_in.trigger('click');
        return false;
      }
      if (event.type === 'keydown' && (event.keyCode === 13 || event.keyCode === 32)) {
        $button_in.trigger('click');
        return false;
      }

    }
  });

  $body.on('click keydown', '.js-expandmore-all', function(event) {
      var $this = $(this),
          is_expanded = $this.attr('data-expand'),
          $all_buttons = $('.js-expandmore-button'),
          $all_destinations = $('.js-to_expand');

      if (event.type === 'click' || (event.type === 'keydown' && (event.keyCode === 13 || event.keyCode === 32))) {
          if (is_expanded === 'true') {
              $all_buttons.addClass('is-opened').attr(attr_expanded, 'true');
              $all_destinations.removeAttr(attr_hidden);
              $this.attr('data-expand', 'false').html(collapse_all_text);
          } else {
              $all_buttons.removeClass('is-opened').attr(attr_expanded, 'false');
              $all_destinations.attr(attr_hidden, 'true');
              $this.attr('data-expand', 'true').html(expand_all_text);
          }

      }
  });

  // Lors du clic sur une facette option radio
  $body.on('click', '.option-radio', function(event) {
    var $this = $(this),
      $radioButton = $this.find('input[type=radio]'),
      $expandMoreButton = $this.next().find('.expandmore__button');
    // Si le bouton radio est sélectionné
    if ($radioButton.is(':checked')) {
      // Ajout de la classe not-checked au bouton expandmore
      $expandMoreButton.removeClass('not-checked');

      // Suppression de toutes les classes not-checked des autres boutons
      // expandmore,
      // sauf ceux des boutons radios désélectionnées (dans les autres
      // onglets)
      $('.facette-radio .option-radio ').each(function(index, radioOption) {
        var $radioButton = $(radioOption).find('input[type=radio]'),
          $expandMoreButton = $(radioOption).next().find('.expandmore__button');;
        if ($radioButton.is(':checked')) {
          $expandMoreButton.removeClass('not-checked');
        } else {
          $expandMoreButton.addClass('not-checked');
        }
      });
    }
  });
}

/*******************************************************************************
 * Fonction de binding des formulaires à la validation de leurs champs
 ******************************************************************************/
function initFormValidation() {
  var $formsToValidate = $(document).find("button[type='submit']").parents('form');

  // Pour chacun des formulaires à valider
  $formsToValidate.each(function(index, form) {
    var $form = $(form);
    $form.on('submit', function(event) {
      return isValidForm($form);
    });
  });
}

/*******************************************************************************
 * Fonction de contrôle frontend des champs de formulaire. Les champs à valider
 * doivent comporter un attribut 'data-validation' avec pour valeur la liste des
 * contrôles à effectuer. Les champs à valider doivent aussi comporter un
 * attribut 'data-validation-mode' avec pour valeur 'tooltip' ou 'block'.
 ******************************************************************************/
function isValidForm($form, isMultiple = true) {
  // Récupération de tous les inputs à valider
  var $inputsToValidate = $form.find('input[data-validation]');

  // Récupération de tous les inputs à valider
  var $textAreaToValidate = $form.find('textarea[data-validation]');

  // Déclaration d'un tableau comportant les inputs non valides
  var notValidInputs = [];

  // Déclaration de toutes les erreurs du formulaire
  var formErrors = [];

  // Suppression de toutes les erreurs existantes avant affichage des
  // éventuelles nouvelles
  $('.block-input-errors').remove();
  // Suppression de toutes les erreurs existantes avant affichage des
  // éventuelles nouvelles
  $('.tooltip-input-errors').remove();
  if(isMultiple){
    // Pour chacun des inputs à valider
    $inputsToValidate.each(function(index, input) {
      var $input = $(this);

      // Contrôle de tous les validateurs de l'input
      var inputErrors = checkAllValidators($input);

        // S'il y a des erreurs pour l'input
      if (inputErrors.length) {
        // Ajout de l'input non valide au tableau des inputs non valides
        notValidInputs.push($input);

        // Ajout des erreurs du champs à toutes les erreurs du formulaires
        formErrors = formErrors.concat(inputErrors);
      }
    });
    // Pour chacun des textarea à valider
    $textAreaToValidate.each(function(index, input) {
      var $input = $(this);

      // Contrôle de tous les validateurs de l'input
      var inputErrors = checkAllValidators($input);

        // S'il y a des erreurs pour l'input
      if (inputErrors.length) {
        // Ajout de l'input non valide au tableau des inputs non valides
        notValidInputs.push($input);

        // Ajout des erreurs du champs à toutes les erreurs du formulaires
        formErrors = formErrors.concat(inputErrors);
      }
    });
    $('*[id*=block-rule-]').each(function() {
      $(this).addClass('advanced-search-error');
    });
    // Si il y a au moins une erreur dans le formulaire
    if (formErrors.length) {
      notValidInputs[0].focus();
      return false;
    } else {
      return true;
    }
  }
}


/*******************************************************************************
 * Fonction de validation d'un champ par rapport à tous ses validateurs
 ******************************************************************************/
function checkAllValidators($input) {
  // Récupération de la valeur du champ
  var inputValue = $input.val();
  if($input.attr('type') === 'checkbox') {
    inputValue = $input.prop('checked');
  }
  // Récupération de la liste des validateurs à appliquer pour ce champ
  var validators = $input.data('validation').split(',');
  // Récupération du mode d'affichage des erreurs (s'il y en a)
  var validationDisplayMode = $input.data('validationDisplayMode');
  if (VALIDATION_DISPLAY_MODES.indexOf(validationDisplayMode.toUpperCase()) == -1) {
    validationDisplayMode = VALIDATION_DISPLAY_MODES[0];
  }

  // Définition des erreurs pour ce champ
  var inputErrors = [];

  // Pour chaque validateur
  $(validators).each(function(index, validator) {
    validator = validator.trim();
    error = checkValidator(inputValue, validator);

    if (error != null) {
      inputErrors.push(error);
    }
  });

  return showErrors(inputErrors, $input, validationDisplayMode);
}


function showErrors(errors, inputElement, displayMode) {
  if(errors.length === 0) {
    inputElement.css('border', '');
    return errors
  }

  return constructErrors(errors, inputElement, displayMode);
}


function constructErrors(errors, inputElement, displayMode) {
  var errorDiv = initializeAlert(errors.length, inputElement.attr('data-label'), displayMode, inputElement.attr('id'));

  var contentDiv = $(errorDiv).find('.alert-content');

  if(errors.length === 1) {
    contentDiv.text(errors[0]);
    contentDiv.prepend(
      $('<strong></strong>')
        .text('Erreur : ')
    )
  } else {
    contentDiv.append(buildErrorList(errors));
  }

  if (inputElement.is('[type="checkbox"]') || inputElement.is('[type="radio"]')) {
        errorDiv.insertBefore(inputElement);
  } else {
        errorDiv.insertAfter(inputElement);
  }

  inputElement.css('border', '2px solid red');

  var errorId = inputElement.attr('id') + '-error';
  inputElement.attr('aria-describedby', errorId);
  return errors;
}

function initializeAlert(nbError, dataLabelValue, displayMode, inputId) {
  var errorDiv = $('<div></div>')
    .addClass('alert alert-danger')
    .addClass(displayMode + '-input-errors');

  errorDiv.append(
    $('<span></span>')
      .attr('aria-hidden', 'true')
      .addClass('icon')
  );

  errorDiv.append(
    $('<div id="' + inputId + '-error"></div>')
      .addClass('alert-content')
  );

  if(nbError > 1) {
    errorDiv.addClass('alert-bloc');

    var contentDiv = $(errorDiv).find('.alert-content');

    contentDiv.append(
      $('<p></p>')
        .append(
          $('<strong></strong>')
          .text('Erreurs : ')
        )
    );

    if(displayMode.toUpperCase() !== VALIDATION_DISPLAY_MODES[0]) {
      contentDiv.append(
          $('<p></p>')
            .text('Le champ ' + dataLabelValue + ' contient ' + nbError + ' erreur(s)')
      );
    }
  }

  // if it's a tooltip, add a close button
  if (displayMode.toUpperCase() === VALIDATION_DISPLAY_MODES[0]) {
        errorDiv.append(
            $('<div class="alert-close"></div>')
                .append(
                    $('<button type="button" onclick="changeCSSDate(\'#' + inputId + '\');" class="alert-close-cta" title="Fermer le message"></button>')
                        .text('Fermer')
            .prepend(
                          $('<span aria-hidden="true" class="icon"></span>')
            )
                )
        );
  }

  return errorDiv;
}

function changeCSSDate(idInput){
  $(idInput).css('border', '');
}

function buildErrorList(errors) {

  var errorList = $('<ul></ul>')

  $(errors).each(
    function(index, element) {
      errorList.append($('<li></li>').text(element));
    }
  );

  return errorList;
}



/*******************************************************************************
 * Fonction de validation d'un champ par rapport à un validateur
 ******************************************************************************/
function checkValidator(value, validator) {
  var params = [];
  var bracketIndex = validator.indexOf('(');
  if (bracketIndex != -1) {
    params = validator.substring(bracketIndex + 1, validator.length - 1).split(';');
    validator = validator.substring(0, bracketIndex);
  }
  if ( !formValidators[validator].validationFunction(value, params) ) {
    return formValidators[validator].message(params);
  } else {
    return null;
  }
}

/*******************************************************************************
 * Fonction de vérification du device utilisé pour naviguer
 ******************************************************************************/
function isDeviceMobile() {
  var userAgent = window.navigator.userAgent.toLowerCase();
  var find = function(needle) {
    return userAgent.indexOf(needle.toLowerCase()) !== -1;
  }
  return (
    (!find('windows') && find('android') && find('mobile')) || // Android
                                  // mobile
    (!find('windows') && find('iphone')) || // iPhone
    (find('ipod')) || // iPod
    (find('windows') && find('phone')) || // Windows phone
    ((find('blackberry') || find('bb10') || find('rim')) && !find('tablet')) || // BlackberryPhone
    ((find('(mobile') || find('(tablet')) && find(' rv:')) || // FirefoxOS
                                  // phone
    (find('meego')) // Meego mobile
  );
}

/*******************************************************************************
 * Fonction de gestion de l'affichage du cookie disclaimer
 ******************************************************************************/
function initCookieDisclaimer() {
  var areCookiesAcceptedByUser = false,
    cookieName = 'lfCookieDisclaimer',
    cookieExpirationDays = 30;

  var setCookie = function() {
    Cookies.set(cookieName, '1', { expires: cookieExpirationDays,secure:true});
  }

  // Récupération de l'acceptation ou non des cookies par l'utilisateur
  areCookiesAcceptedByUser = Cookies.get(cookieName);

  // Si les cookies ont déjà été acceptés, renouvellement du cookie pour
  // cookieExpirationDays jours
  // sinon, affichage du cookie disclaimer
  if (areCookiesAcceptedByUser) {
    setCookie();
  } else {
    var cookieDisclaimerTemplate =
      "<div class='cookies' role='alert'>" +
        "<div class='container'>" +
          "<p>En poursuivant votre navigation sans modifier vos paramètres de témoins de connexion, vous acceptez l'utilisation des cookies." +
          "<a href='/contenu/pied-de-page/mentions-legales'>Voir notre politique de confidentialité</a></p>" +
          "<button id='close-cookie-disclaimer' class='btn btn-link btn-close' title='Fermer le bandeau cookie'>Fermer</button>" +
        "</div>" +
      "</div>";
    $('header').prepend(cookieDisclaimerTemplate);
    var cookieDiscalimerHeight = $('.cookies').outerHeight();
    $('header').css('margin-top', cookieDiscalimerHeight);
    $('.cookies').css('margin-top', '-' + cookieDiscalimerHeight + 'px');
    $('#close-cookie-disclaimer').on( 'click touch', function(event) {
      setCookie();
      $('.cookies').hide();
      $('header').css('margin-top', 0);
    });
  }

}

/*******************************************************************************
 * [ALM-329] : Debut
 ******************************************************************************/

// panel de Gestion des Cookies
function initPanelGestionDesCookies(){
  // lors de la premiere connexion, initialiser les cookies tarteaucitron à
  // false
  var ckTarteaucitron = getCookie("tarteaucitron");
  if((!ckTarteaucitron || getCookieID("tarteaucitron")==null) ||
      (!isEmpty(ckTarteaucitron) && (ckTarteaucitron.includes("wait") || !ckTarteaucitron.includes("eulerian")))){
    var id = uuidv4();

    var dateCreation = new Date();
    var dateFin = new Date();
    dateFin.setTime(dateCreation.getTime() + (365 * 24 * 60 * 60 * 1000));
    var expires = "expires="+dateFin.toUTCString();
    document.cookie = "tarteaucitron" + "=!id="+id+"!eulerian=false;" + expires + ";path=/;secure";
    // Cookies.set("tarteaucitron",
    // "!id="+id+"!hotjar=false", { expires: 365 });
  }

  // lorsqu'on click sur le btn Gestion des cookies
  $(".btnGestionCookies").on('click keypress', function(event) {
    event.preventDefault();
    tarteaucitron.userInterface.openPanel();
  });

    // jquery : gestion des click sur les btn du cookie desactive
    btnCookiesModal();

  /*
  * $("#_hj_feedback_container").ready(function(){ console.log("default = "
  * +$("#_hj_feedback_container").css("bottom")); console.log("local = "
  * +$("#hotjar_local").css("bottom")); });
  */

}

// affiche le panel de cookies desactive (en entée, le nom du cookies)
function panelAllowCookies(cookiesName){
  $("#cookiesModalName").html(cookiesName);
  $("#idCookiesModal").css("display","block");
}

// gestion des click sur les btn du cookies modal
function btnCookiesModal(){
  // click sur le bouton fermer du modal des cookies
  $(".cookiesModalBtnClose").on('click keypress', function(event) {
    $("#idCookiesModal").css("display","none");
  });

  // click sur le bouton personnaliser du modal des cookies
  $(".cookiesPersonaliseBtn").on('click keypress', function(event) {
    tarteaucitron.userInterface.openPanel();
    $("#idCookiesModal").css("display","none");
  });

  // click sur le bouton Accepter du modal des cookies
  $(".cookiesAcceptBtn").on('click keypress', function(event) {
    var cookiesName = $("#cookiesModalName").html();
    $("#idCookiesModal").css("display","none");
    // location.reload(true);
  });

  var cookiesModal = document.getElementById('idCookiesModal');
  // When the user clicks anywhere outside of the cookiesModal, close it
  window.onclick = function(event) {
    if (event.target == cookiesModal) {
      cookiesModal.style.display = "none";
    }
  }
}

function uuidv4() {
  // ex: c1ef7348-cda5-4054-9745-a6c9af89aa94
  function chr4(){
    return Math.random(dateTmp()).toString(16).slice(-4) + Math.random().toString(16).slice(-4);
  }
  function dateTmp(){
    return Date.now().toString(36).substr(4, 4);
  }
  return chr4() + chr4() +
    '-' + chr4() +
    '-' + chr4() +
    '-' + chr4() + chr4() + chr4();
}

function getCookieID(name){
  var ckTarteaucitron = getCookie(name);
  if(ckTarteaucitron){
    var id = ckTarteaucitron.split("id=");
    if(typeof id[1] !=='undefined' && id[1] !== null && id[1] !=="") return id[1].split("!")[0];
  }
  return null;
}
function getCookieElement(cookieName, elementName){
  var cookieValue = getCookie(cookieName);
  if(cookieValue){
    var key = cookieValue.split(elementName+"=");
    if(!isEmpty(key[1])) return key[1].split("!")[0];
  }
  return null;
}

/*******************************************************************************
 * [ALM-329] : Fin
 ******************************************************************************/


/*******************************************************************************
 * Fonction
 ******************************************************************************/
function initFacettesToggleButton() {

  /* ---- Afficher / cacher la colonne de gauche ---- */
  var $showHideColumn = $('.js-hide-col');

  $showHideColumn.on('click keypress', function(event) {
    if (a11yClick(event) === true) {
      event.preventDefault();

      var $this = $(this), $txtLink = $this.find('.text'), $titleLink = $txtLink
          .text(), $textOn = $this.attr('data-on'), $textOff = $this
          .attr('data-off'), $parent = $this
          .parents('.layout-colonne'), $colLeft = $parent
          .find('.col-left-content'), $colLeftHeader = $parent
          .find('.col-left-header');

      if ($titleLink == $textOn) {

        $colLeft.hide();
        $colLeftHeader.hide();
        $this.attr('aria-expanded','false');
        $this.parents('.layout-colonne').addClass('column-hidden');
        $txtLink.text($textOff);
        $this.attr('title', $textOff);

      } else {

        $colLeft.show();
        $colLeftHeader.show();
        $this.attr('aria-expanded','true');
        $this.parents('.layout-colonne').removeClass('column-hidden');
        $txtLink.text($textOn);
        $this.attr('title', $textOn);
      }
    }
  });

  var $showHideColumnIn = $('.js-hide-col-in');

  $showHideColumnIn.on('click keypress', function(event) {
    if (a11yClick(event) === true) {
      event.preventDefault();

      var $this = $(this), $parent = $this
          .parents('.layout-colonne'), $colLeft = $parent
          .find('.col-left-content'), $otherBtnHide = $parent
          .find('.hide-col'), $otherTxtLink = $otherBtnHide
          .find('.text'), $textOff = $otherBtnHide
          .attr('data-off');

      $colLeft.hide();
      $this.attr('aria-expanded','false');
      $this.parents('.layout-colonne').addClass('column-hidden');

      // mise à jour du 1er bouton
      $otherBtnHide.attr('aria-expanded','false');
      $otherBtnHide.attr('title', $textOff);
      $otherTxtLink.text($textOff);
    }
  });
}

/*******************************************************************************
 * Fonction
 ******************************************************************************/
function initFacettesToggleButtonMobile() {
  var $colLeft = $('.col-left-content'),
    $btnShowHideCol = $('.layout-colonne .js-hide-col'),
    $btnTxtLink = $btnShowHideCol.find('.text'),
    $textOff = $btnShowHideCol.attr('data-off'),
    $textOn = $btnShowHideCol.attr('data-on');

  if ($(window).width() < breakpoints.tabletMinWidth) {

    $colLeft.hide();
    $btnShowHideCol.attr('aria-expanded','false');
    $btnShowHideCol.parents('.layout-colonne').addClass('column-hidden');
    $btnShowHideCol.attr('title', $textOff);
    $btnTxtLink.text($textOff);

  } else {

    $colLeft.show();
    $btnShowHideCol.attr('aria-expanded','true');
    $btnShowHideCol.parents('.layout-colonne').removeClass('column-hidden');
    $btnTxtLink.text($textOn);
    $btnShowHideCol.attr('title', $textOn);
  }
}

function bindChronoDetailButton(){
  $('.detail-timeline button').click(function(e) {
        e.preventDefault();

        var $content = $(this).parents('.detail-timeline').siblings(
            '.content-detail-timeline').find(
            '.content-tip-timeline');

        toggleTip($(this), $content);
    });
}

/*******************************************************************************
 * Fonction
 ******************************************************************************/
function showHideElement() {
    /* ---- afficher/cacher liste hiérarchique - code consommation ---- */
    var $link_list = $('.js-list-expanded');

    $link_list
        .find('button.expanded')
        .click(function(e) {
            e.preventDefault();

            var $this = $(this),
                $titleButton = $this.find('span'),
                $parent = $this
                .parent(),
                $ulChild = $parent
                .find('> .js-child'),
                $textOn = $this.parents(
                    '.js-list-expanded').attr('data-on'),
                $textOff = $this
                .parents('.js-list-expanded').attr('data-off');

      if ($ulChild.is(':visible') || ($ulChild.is(':visible')==false && $ulChild.length === 0 && $parent.hasClass("opened")) ) {
                $(this).removeClass('opened').attr('aria-expanded',
                    'false');
                $parent.removeClass('opened');
                $titleButton.text($textOff);
            } else {
                $(this).addClass('opened').attr('aria-expanded',
                    'true');
                $parent.addClass('opened');
                $titleButton.text($textOn);
            }
        });

    /*
  * ---- gestion spécifique du bouton dans un titre - consultation convention
  * ----
  */
    $link_list.find('button.expanded-button-title').click(function(e) {
      e.preventDefault();

      var $this = $(this),
          $titleButton = $this.find('span'),
          $parent = $this.parents('li'),
          $ulChild = $parent.find('> .js-child'),
          $textOn = $this.parents('.js-list-expanded').attr('data-on'),
          $textOff = $this.parents('.js-list-expanded').attr('data-off');

      if( $ulChild.is(':visible') ){
        $(this).removeClass('opened').attr('aria-expanded', 'false');
        $parent.removeClass('opened');
        $titleButton.text($textOff);
      } else {
        $(this).addClass('opened').attr('aria-expanded', 'true');
        $parent.addClass('opened');
        $titleButton.text($textOn);
      }
    });

    /* ---- afficher/cacher texte - consultation jurisprudence ---- */
    var buttonsExpandedTexte = $('.button-expand button');

    buttonsExpandedTexte.click(function(e) {
        var $parent = $(this).parents('li');

        if ($parent.hasClass('opened')) {
            $parent.removeClass('opened');
            $(this).attr('aria-expanded', 'false');
        } else {
            $parent.addClass('opened');
            $(this).attr('aria-expanded', 'true');
        }
    });

    // bouton tout plier / déplier - code consommation
    $('.js-toggle-sommary').click(function(e) {
        e.preventDefault();

        var $this = $(this),
            $titleButton = $this.text(),
            $buttonsExpanded = $('.code-consommation-list button.expanded'),
            $parent = $buttonsExpanded
            .parent(),
            $textOn = $this.attr('data-on'),
            $textOff = $this
            .attr('data-off');

        if ($titleButton == $textOn) {
            $buttonsExpanded.removeClass('opened').attr(
                'aria-expanded', 'false');
            $parent.removeClass('opened');
            $this.text($textOff);
          $this.attr('aria-expanded', 'false');


        } else {
            $buttonsExpanded.addClass('opened').attr(
                'aria-expanded', 'true');
            $parent.addClass('opened');
            $this.text($textOn);
          $this.attr('aria-expanded', 'true');
        }
    });

    /*
  * -- afficher/cacher option -- partage / paramètre -- options recherche --
  * cases à cocher
  */

    bindChronoDetailButton();

    /* -- afficher/cacher option -- dossier - sous dossier -- */
    var $contentsFolder = $('.content-tip-folder');

    $contentsFolder.attr('aria-hidden', true);

    $('[class^="link-folder-option"]').click(function(e) {
        e.preventDefault();
        var $contentFolder = $(this).siblings('.content-tip-folder');
        toggleTip($(this), $contentFolder);
    });

    $contentsFolder.find('li:last-child > a').focusout(function() {
        toggleTip(
          $(this).parents('.folder-option').find('.link-folder-option'),
          $(this).parents('.content-tip-folder')
        );
    });

    /* -- afficher/cacher contenu onglet convention */
    var $contentTabSecondary = $('.tabs-secondary-content');

    $contentTabSecondary.attr('aria-hidden', true);

    $('.js-tab-secondary')
        .click(
            function(e) {
                e.preventDefault();

                // var idContent = "#" +
                // $(this).attr('aria-describedby'),
                var idContent = "#" + $(this).attr('data-tip'),
                    $contentTabSecondary = $(idContent),
                    $firstElement = $contentTabSecondary
                    .find('.js-first');

                $(this).siblings('.js-tab-secondary').attr(
                    'aria-expanded', 'false').removeClass('opened');
                $(this).siblings('.tabs-secondary-content').attr(
                    'aria-hidden', 'true');

                toggleTip($(this), $contentTabSecondary);
                $firstElement.focus();
            });

    /* ---- afficher/cacher info formulaire ---- */
    var $infoButton = $('.picto-info'),
        $infoContent = $infoButton
        .siblings('.content-tip-info');

    $infoContent.attr('aria-hidden', true);

    $infoButton.hover(function() {
        $(this).attr('aria-expanded', 'true').addClass('opened');
        $(this).siblings('.content-tip-info').attr('aria-hidden', 'false');
    }, function() {
        $(this).attr('aria-expanded', 'false').removeClass('opened');
        $(this).siblings('.content-tip-info').attr('aria-hidden', 'true');
    });

    $infoButton.focus(function() {
        $(this).attr('aria-expanded', 'true').addClass('opened');
        $(this).siblings('.content-tip-info').attr('aria-hidden', 'false');
    }).blur(function() {
        $(this).attr('aria-expanded', 'false').removeClass('opened');
        $(this).siblings('.content-tip-info').attr('aria-hidden', 'true');
    });
}

function initTips() {
  // touche échap, fermeture éléments tip
  $(document).on('keydown', function(e) {
    if (e.keyCode == 27) {
      closeToggleTip();
    }
  });
}

function closeToggleTip() {
  var $buttons = $('.share-link, .parameter-link, [class^="link-folder-option"]'),
    $contents = $('#tip-share, #tip-parameter, .content-tip-folder');

  $buttons.each(function() {
    $(this).attr('aria-expanded', 'false').removeClass('opened');
  });

  $contents.each(function() {
    $(this).attr('aria-hidden', 'true');
  });
}


/*******************************************************************************
 * Fonction d'affichage d'un tip
 ******************************************************************************/
function showTip($button, $content) {
  $button.attr('aria-expanded', 'true').addClass('opened');
  $content.attr('aria-hidden', 'false');
}

/*******************************************************************************
 * Fonction de masquage d'un tip
 ******************************************************************************/
function hideTip($button, $content) {
  $button.attr('aria-expanded', 'false').removeClass('opened');
  $content.attr('aria-hidden', 'true');
}

/*******************************************************************************
 * Fonction d'affichage ou masquage d'un tip
 ******************************************************************************/
function toggleTip($button, $content) {
    if ($button.hasClass('opened')) {
        hideTip($button, $content);
    } else {
        showTip($button, $content);
    }
}

/*******************************************************************************
 * Fonction d'initialisation de la barre d'onglets et notamment le comportement
 * de défilement horizontal
 ******************************************************************************/
function initTabs() {

  // Si la page ne comporte pas de barre d'onglets, retour
  if ($('#tabs').length == 0)
    return;

  var $items = $('.tabs__item a'),
    totalWidth = 0,
    $parentTabs = $('.tabs__list'),
    $button_nav_prev = $('#tabs .prev-tab'),
    $button_nav_next = $('#tabs .next-tab'),
    isFirstFocus = true;

  // Pour chacun des onglets de la barre d'onglets
  $items.each(function(index, item) {
    var $item = $(item);
    totalWidth = totalWidth + $item.parent('li').width();

    // Lors du focus sur un onglet de la barre d'onglets
    $item.on('focus', function(e) {

      var elementWidth = $(this).innerWidth(),
        elementPosition = $(this).position(),
        elementRightBorder = elementWidth + elementPosition.left,
        parentTabsPosition = $parentTabs.position(),
        parentTabsContainerWidth = $parentTabs.parent().width();

      // Si l'élément (onglet) est masqué à sa gauche
      // déplacement de l'élément vers la droite pour le révéler
      // complètement
      // ou si l'élément (onglet) est masqué à sa droite
      // déplacement de l'élément vers la gauche pour le révéler
      // complètement
      if (elementPosition.left < 0) {

        $parentTabs.parent().animate({
          scrollLeft : -parentTabsPosition.left - 200
        }, 250);

      } else if (elementRightBorder > parentTabsContainerWidth) {

        $parentTabs.parent().animate({
          scrollLeft : -parentTabsPosition.left + 200
        }, 250);

      }
    });

  });

  /***************************************************************************
  * Fonction d'affichage ou masquage des boutons de navigation
  **************************************************************************/
  var toggleTabsNavButtonsVisibility = function() {
    // Affichage/masquage du bouton >
    if ($parentTabs.length && -$parentTabs.position().left >= $parentTabs.width()
      - $parentTabs.parent().width()) {
      $button_nav_next.hide();
    } else if (!isDeviceMobile() || isFirstFocus) {
      $button_nav_next.show();
    } else {
      $button_nav_next.hide();
    }

    // Affichage/masquage du bouton <
    if ($parentTabs.parent().scrollLeft() == 0) {
      $button_nav_prev.hide();
    } else if (!isDeviceMobile() || isFirstFocus) {
      $button_nav_prev.show();
    } else {
      $button_nav_prev.hide();
    }
  }

  // Lors du clic sur le bouton de navigation <
  $(".prev-tab").on('click', function() {
    var parentTabsPosition = $parentTabs.position();
    $parentTabs.parent().animate({
      scrollLeft : -parentTabsPosition.left - 200
    }, {
      duration : 250,
    });
  });

  // Lors du clic sur le bouton de navigation >
  $(".next-tab").on('click', function() {
    var parentTabsPosition = $parentTabs.position();
    $parentTabs.parent().animate({
      scrollLeft : -parentTabsPosition.left + 200
    }, {
      duration : 250,
    });
  });

  // Lors d'un scroll sur la barre d'onglets
  var scrollDelay = 50;
  var scrollTimer = null;
  $parentTabs.parent().on('scroll', function() {
    if (scrollTimer !== null) {
      clearTimeout(scrollTimer);
    }
    scrollTimer = setTimeout(function() {
      toggleTabsNavButtonsVisibility();
      isFirstFocus = false;
    }, scrollDelay);
  });

  // Lors d'un resize de la fenêtre de navigation
  var resizeDelay = 50;
  var resizeTimer = null;
  $(window).on('resize', function() {
    if (resizeTimer !== null) {
      clearTimeout(resizeTimer);
    }
    resizeTimer = setTimeout(function() {
      setTabsWidth(totalWidth);
      toggleTabsNavButtonsVisibility();
    }, resizeDelay);
  });

  // Ajustement de la largeur de la barre d'onglets
  setTabsWidth(totalWidth);

  // Focus sur l'onglet actuellement sélectionné
  $('#tabs .tabs__item a[aria-selected=true]').focus();
  $parentTabs.parent().scroll();
}

/*******************************************************************************
 * Fonction d'attribution d'une largeur à la barre d'onglets ainsi que son
 * conteneur en fonction de la largeur de l'écran
 ******************************************************************************/
function setTabsWidth(totalWidth) {
  $('.tabs__list').css('width', totalWidth);
  if ($('.tabs').width() >= breakpoints.siteMaxWidth) {
    $('.tabs').css('overflow', 'hidden');
  }
}

/*******************************************************************************
 * Fonction
 ******************************************************************************/


function selectCheckboxe(event, $this) {
  if (a11yClick(event) === true) {
    var $btnChild = $(this).siblings('.js-child').find('span[role="button"]:not([disabled])'),
    $btnParent = $(this).parents('li').find('> span[role="button"]:not([disabled])').not($(this));

    if ($($this).attr('aria-pressed') == 'true') {
      $($this).attr('aria-pressed', 'false');
      $($this).children('img').attr('src', '/resources/images/checkbox_empty.svg');
    } else {
      $($this).attr('aria-pressed', 'true');
      $($this).children('img').attr('src', '/resources/images/checkbox_check.svg');
    }
    if ($btnChild.length != 0) {
      if ($(this).attr('aria-pressed') == 'true') {
        $btnChild.each(function() {
          $(this).attr('aria-pressed', 'true');
          $(this).children('img').attr('src',	'/resources/images/checkbox_check.svg');
        });
      } else {
        $btnChild.each(function() {
          $(this).attr('aria-pressed', 'false');
          $(this).children('img').attr('src',	'/resources/images/checkbox_empty.svg');
        });
      }
    }

    // si on coche un enfant on met à jour le parent
    if ($btnParent.length > 0) {
      var countCheckboxState = countChildCheckboxes($(this))

      if (countCheckboxState == 0) {
        // 0 : tous cochés
        $btnParent.attr('aria-pressed', 'true');
        $btnParent.children('img').attr('src',
          '/resources/images/checkbox_check.svg');
      } else if (countCheckboxState == 1) {
        // 1 : tous décochés
        $btnParent.attr('aria-pressed', 'false');
        $btnParent.children('img').attr('src',
          '/resources/images/checkbox_empty.svg');
      } else if (countCheckboxState == 2) {
        // 2 : mixte des deux
        $btnParent.attr('aria-pressed', 'false');
        $btnParent.children('img').attr('src',
          '/resources/images/checkbox_full.svg');
      }
    }
    var form = $this.closest('form');
    var name = form.attr('id');
    if(name!=="form_sommaire_jo"){
      if(form.hasClass('form-liste')){
        facetteSoumission("/liste");
      }else{
        facetteSoumission("/search");
      }

    } else {
      facetteJorfSoumission($this);
    }
  }
}


/*******************************************************************************
 * Fonction
 ******************************************************************************/
function initGraphicCheckboxes() {
  /* ---- case à cocher - tout cocher / tout décocher ---- */
  var $resetLinkCheckbox = $('.js-reset-checkbox');

  $resetLinkCheckbox.click(function(e) {
    e.preventDefault();

    var $this = $(this),
      $titleLink = $this.text(),
      $textOn = $this.attr('data-on'),
      $textOff = $this.attr('data-off'),
      $parent = $this.parents('.checkboxes-container'),
      $checkboxes = $parent.find('input[type="checkbox"]:not([disabled])'),
      $btnCheckboxes = $parent.find('span[role="button"]:not([disabled])');

    if ($titleLink == $textOn) {

      $checkboxes.each(function() {
        $(this).prop({
          checked : false
        });
      })

      $btnCheckboxes.each(function() {
        $(this).attr('aria-pressed', 'false');
        $(this).find('img').attr('src',
          '/resources/images/checkbox_empty.svg');
      })

      $this.text($textOff);

    } else {

      $checkboxes.each(function() {
        $(this).prop({
          checked : true
        });
      })

      $btnCheckboxes.each(function() {
        $(this).attr('aria-pressed', 'true');
        $(this).find('img').attr('src',
          '/resources/images/checkbox_check.svg');
      })

      $this.text($textOn);
    }

    var form = $this.closest('form');
    var name = form.attr('id');
    if(name!=="form_sommaire_jo"){
      if(form.hasClass('form-liste')){
        facetteSoumission("/liste");
      }else{
        facetteSoumission("/search");
      }
    } else {
      facetteJorfSoumission($this);
    }
  });

  var $btnCheckboxes = $('.checkboxes-container.button-checkboxes span[role="button"]:not([disabled])');

  $btnCheckboxes.on('click keypress touch', function(event) {
    // Si on a été désactivé, on ne gère plus les évènements
    if(!$(this).attr('disabled') || $(this).attr('disabled')!='disabled'){

      selectCheckboxe(event, $(this));
    }
  });
}

/*******************************************************************************
 * Fonction
 ******************************************************************************/
function initModals() {
  // une fois que la modale est chargée
  // on change la valeur de l'attribut aria-hidden
  $('#modal-timeline, #modal-compare').on('shown.bs.modal', function(e) {
    $(this).attr('aria-hidden', 'false');
  });

  // une fois que la modale a fini de sefermer
  // on change la valeur de l'attribut aria-hidden
  $('#modal-timeline, #modal-compare').on('hidden.bs.modal', function(e) {
    $(this).attr('aria-hidden', 'true');
  });

  // une fois que la modale comparaison est chargée
  // on fait les calcules js de hauteur
  $('#modal-compare').on('shown.bs.modal',function(e) {

    // option comparaison - calcule hauteur espacement vide

    // gestion des suppression
    var $removedItems = $('.compare-content .col:first-child .removed'),
      $removedClearItems = $('.compare-content .col:last-child .removed-clear');

    $removedClearItems.each(function($index) {
      var $removedClearItem = $(this);
      $removedClearItem.data('data-removed-clear', $index);
    });

    $removedItems.each(function($index) {
      var $removedItem = $(this),
        $currentIndex = $index;

      $removedItem.data('data-removed', $index);

      $removedClearItems.each(function($index) {
        var $removedClearItem = $(this);

        if ($index == $currentIndex) {
          var height = $removedItem.height();
          $removedClearItem.height(height);
        }
      });

    });

    // gestion des ajouts
    var $addedItems = $('.compare-content .col:last-child .added'),
      $addedClearItems = $('.compare-content .col:first-child .added-clear');

    $addedClearItems.each(function($index) {
      var $addedClearItem = $(this);
      $addedClearItem.data('data-added-clear', $index);
    });

    $addedItems.each(function($index) {
      var $addedItem = $(this), $currentIndex = $index;

      $addedItem.data('data-added', $index);

      $addedClearItems.each(function($index) {
        var $addedClearItem = $(this);

        if ($index == $currentIndex) {
          var height = $addedItem.height();

          $addedClearItem.height(height);
        }
      });

    });
  });
}

/*******************************************************************************
 * Fonction
 ******************************************************************************/
function initEscTooltips() {
  $(document).keyup(function(e) {
      if (e.key === "Escape" ) { // escape key
          var activeElement = document.activeElement.getAttribute('class');
          var focusElement = document.activeElement;
          var isOpenTooltip = isTooltipOpen();
          var numberTooltip = howManyTooltipsAreOpen();
          var isOpenSelecteurFond = isSelecteurFondOpen();
          var isOpenSelecteurChamp = isSelecteurChampsOpen();
          //Aucun focus sur page
          if ($(focusElement).parents('#navigation').length == 0) {
                if (activeElement.includes("page-recherche")){
                    var focus = null;
                    closeElement("tooltip");
                //Focus sur fond ou champ
                }else if(activeElement == "form-check-label" ||
                        activeElement == "search-select-cta js-collapsible-cta" ||
                        activeElement == "search-select-cta js-collapsible-cta btn-cta btn-field-search" ||
                        activeElement == "form-check-input form-select-search radio-target" ||
                        activeElement == "form-check-input") {
                        closeElement("recherche");
                    var focus = "search-select-content js-collapsible-content";
                    $('span[role]').each(function() {
                        if($(this).attr('class') != focus){
                            $(this).mouseleave();
                        }
                    });
                //Focus sur la tooltip ⓘ
                }else if(activeElement == "js-simple-tooltip picto-info opened"){
                    if (isOpenSelecteurFond == false && isOpenSelecteurChamp == false && numberTooltip <= 1) {
                        closeElement("tooltip");
                    } else {
                        var focus = document.activeElement.nextElementSibling.getAttribute('class');
                        $('span[role]').each(function() {
                        $(this).mouseleave();
                        });
                        $(focusElement).focus();
                    }
                //Focus sur autre élément de la page
                }else {
                    $('div.js-collapsible-content').each(function() {
                        if($(this).attr('aria-hidden')=="false") {
                            $(this).mouseleave();
                        }
                    });
                    $('span[role]').each(function() {
                        if($(this).attr('aria-hidden')=="false"){
                            $(this).mouseleave();
                        }
                    });
                }
          }
      }
  });
}

/*******************************************************************************
 * Fonction
 ******************************************************************************/
function initSkipLinks() {
  $('.skip-link a')
    .on('focus', function() {
      $(this).parents('.container').addClass('skip-link-focus');
    })
    .on('blur',	function() {
      $(this).parents('.container').removeClass('skip-link-focus');
    });
}

/*******************************************************************************
 * Fonction
 ******************************************************************************/
function initCloseMenu() {
    $(document).keyup(function(e) {
      if ($('#search-select-tip-content').attr('aria-hidden') === 'false' && document.activeElement.getAttribute('name') !== 'tab_selection' && (e.keyCode != 13)) {
          $('#search-select-tip-content').attr('aria-hidden', true);
        } else if ($('#searchField-tip').attr('aria-hidden') === 'false' && document.activeElement.getAttribute('name') !== 'searchField' && (e.keyCode != 13)) {
            $('#searchField-tip').attr('aria-hidden', true);
        }
    });
    $(document).on("click", ".form-radio", function() {
        if (document.activeElement.getAttribute('name') !== 'tab_selection' &&
            $('#search-select-tip-content').attr('aria-hidden') === 'false') {
            $('#search-select-tip-content').attr('aria-hidden', true);
        }
    });
}

//[ALM-1625] Fonction qui permet de déterminer si l'élément doit se fermer quand on appui sur echap (il faut qu'aucun autre élément ne soit ouvert sur la page)
function closeElement(typeElement) {
    if (typeElement == "recherche") {
    var tooltipOpen = isTooltipOpen();
        if ($('#search-select-tip-content').attr('aria-hidden') === 'false' && ($('#searchField-tip').attr('aria-hidden') === 'true') && tooltipOpen == false) {
            $('#search-select-tip-content').attr('aria-hidden', true);
        } else if ($('#search-select-tip-content').attr('aria-hidden') === 'true' && ($('#searchField-tip').attr('aria-hidden') === 'false') && tooltipOpen == false) {
            $('#searchField-tip').attr('aria-hidden', true);
        }
    } else if (typeElement == "tooltip" && $('#search-select-tip-content').attr('aria-hidden') === 'true' && $('#searchField-tip').attr('aria-hidden') === 'true') {
        $('.js-simpletooltip.simpletooltip').each(function() {
            $(this).attr('aria-hidden', true);
        });
    }

}

// Permet de vérifier si un tooltip est ouvert
function isTooltipOpen() {
    var isOpen = false;
    $('.js-simpletooltip.simpletooltip').each(function() {
        if ($(this).attr('aria-hidden') === 'false') {
            isOpen = true;
        }
    });
    return isOpen;
}

// Permet de vérifier si le sélecteur de fond est ouvert
function isSelecteurFondOpen() {
    var isOpen = false;
    if($('#search-select-tip-content').attr('aria-hidden') === "false") {
        isOpen = true;
    }
    return isOpen;
}

// Permet de vérifier si le sélecteur de champs est ouvert
  function isSelecteurChampsOpen() {
    var isOpen = false;
    if($('#searchField-tip').attr('aria-hidden') === "false") {
        isOpen = true;
    }
    return isOpen;
  }

// Permet de savoir combien de tooltips sont ouverts
  function howManyTooltipsAreOpen() {
    var nb = 0;
    $('.js-simple-tooltip.picto-info').each(function() {
        if ($(this).attr('aria-expanded') === 'true') {
            nb += 1;
        }
    });
    return nb;
  }

/*******************************************************************************
 * Fonction
 ******************************************************************************/
function initSectionClasses() {
    $("label.title-link").next().find(".name-article:first").parent().addClass("noborder");
}

/*******************************************************************************
 * Fonction
 ******************************************************************************/
function initContentTables() {
    var textOn = "Cacher le tableau";
    var textOff = "Afficher le tableau";

    var tables = $(".page-content").find("table");
    tables.wrap("<div class='table-responsive'></div>");

    if(window.matchMedia("screen and (max-width: 47.938em)").matches) {
        var divs = $(".page-content").find(".table-responsive");
        $('<a href="javascript:;" class="displayTable">' + textOff + '</a>').insertBefore(divs);
        $('.displayTable').click(handleDisplayButton);
        divs.hide();
    }

    function handleDisplayButton(event) {
        var $this = $(this);

        $this.next(".table-responsive").toggle();
        if($this.text() == textOn) {
            $this.text(textOff);
        } else {
            $this.text(textOn);
        }
    }
}

/*******************************************************************************
 * Fonction
 ******************************************************************************/
function countChildCheckboxes(param) {
  var $siblings = param.parent().siblings().find('span[role="button"]:not([disabled])'),
    nbSiblings = $siblings.length + 1,
    countChecked = 0,
    countUnchecked = 0;

  if (param.attr('aria-pressed') == 'true') {
    countChecked = countChecked + 1;
  } else if (param.attr('aria-pressed') == 'false') {
    countUnchecked = countUnchecked + 1;
  }

  $siblings.each(function() {
    if ($(this).attr('aria-pressed') == 'true') {
      countChecked = countChecked + 1;
    } else if ($(this).attr('aria-pressed') == 'false') {
      countUnchecked = countUnchecked + 1;
    }
  });

  // 0 : tous cochés
  // 1 : tous décochés
  // 2 : mixte des deux

  if (nbSiblings == countChecked) {
    return "0";
  } else if (nbSiblings == countUnchecked) {
    return "1";
  } else {
    return "2";
  }
}

/*******************************************************************************
 * Fonction
 ******************************************************************************/
function initGraphicRadiosButtons() {
  /* ---- case à cocher bouton - modification image au clic ---- */
  var $btnRadios = $('.radios-container.button-radios span[role="button"]:not([disabled])');

  $btnRadios.on('click keypress', function(event) {
    var $btnRadiosSiblings = $(this).parents('li').siblings().find('span[role="button"]');

    if (a11yClick(event) === true) {
      if ($(this).attr('aria-pressed') == 'true') {
        $(this).attr('aria-pressed', 'false');
        $(this).children('img').attr('src', '/resources/images/radio_empty.svg');
      } else {
        $(this).attr('aria-pressed', 'true');
        $(this).children('img').attr('src', '/resources/images/radio_check.svg');
        $btnRadiosSiblings.attr('aria-pressed', 'false');
        $btnRadiosSiblings.children('img').attr('src', '/resources/images/radio_empty.svg');
      }
    }
  });
}

+function($) {
  'use strict';

  //
  // jQuery Focusable and tabable Selector from jQueryUi
  // ---------------------------------------------------------------------------

  /*
  * ! // selectors Courtesy:
  * https://github.com/jquery/jquery-ui/blob/master/ui/focusable.js and
  * tabbable.js
  *
  * Copyright jQuery Foundation and other contributors, https://jquery.org/
  * This software consists of voluntary contributions made by many
  * individuals. For exact contribution history, see the revision history
  * available at https://github.com/jquery/jquery-ui The following license
  * applies to all parts of this software except as documented below: ====
  * Permission is hereby granted, free of charge, to any person obtaining a
  * copy of this software and associated documentation files (the
  * "Software"), to deal in the Software without restriction, including
  * without limitation the rights to use, copy, modify, merge, publish,
  * distribute, sublicense, and/or sell copies of the Software, and to permit
  * persons to whom the Software is furnished to do so, subject to the
  * following conditions: The above copyright notice and this permission
  * notice shall be included in all copies or substantial portions of the
  * Software. THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND,
  * EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF
  * MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN
  * NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM,
  * DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR
  * OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE
  * USE OR OTHER DEALINGS IN THE SOFTWARE. ==== Copyright and related rights
  * for sample code are waived via CC0. Sample code is defined as all source
  * code contained within the demos directory. CC0:
  * http://creativecommons.org/publicdomain/zero/1.0/ ====
  */

  var focusable = function(element, isTabIndexNotNaN) {
    var map, mapName, img, nodeName = element.nodeName.toLowerCase();
    if ("area" === nodeName) {
      map = element.parentNode;
      mapName = map.name;
      if (!element.href || !mapName || map.nodeName.toLowerCase() !== "map") {
        return false;
      }
      img = $("img[usemap='#" + mapName + "']")[0];
      return !!img && visible(img);
    }
    return (/input|select|textarea|button|object/.test(nodeName) ? !element.disabled : "a" === nodeName ? element.href
      || isTabIndexNotNaN	: isTabIndexNotNaN) && visible(element); // the
                                      // element
                                      // and
                                      // all
                                      // of
                                      // its
                                      // ancestors
                                      // must
                                      // be
                                      // visible
  }

  var visible = function(element) {
    return $.expr.filters.visible(element)
      && !$(element).parents().addBack().filter(function() {
        return $.css(this, "visibility") === "hidden";
      }).length;
  }

  $.extend($.expr[":"], {
    data : $.expr.createPseudo ? $.expr.createPseudo(function(dataName) {
      return function(elem) {
        return !!$.data(elem, dataName);
      };
    }) :

    function(elem, i, match) {
      return !!$.data(elem, match[3]);
    },

    focusable : function(element) {
      return focusable(element, !isNaN($.attr(element, "tabindex")));
    },

    tabbable : function(element) {
      var tabIndex = $.attr(element, "tabindex"), isTabIndexNaN = isNaN(tabIndex);
      return (isTabIndexNaN || tabIndex >= 0)
        && focusable(element, !isTabIndexNaN);
    }
  });

  // Modal Extension
  // ===============================
  // base :
  // https://github.com/paypal/bootstrap-accessibility-plugin/blob/master/src/js/modal.js

  /*
  * !
  * https://github.com/paypal/bootstrap-accessibility-plugin/blob/master/LICENSE.md
  * Copyright (c) 2014, PayPal All rights reserved. Redistribution and use in
  * source and binary forms, with or without modification, are permitted
  * provided that the following conditions are met: Redistributions of source
  * code must retain the above copyright notice, this list of conditions and
  * the following disclaimer. Redistributions in binary form must reproduce
  * the above copyright notice, this list of conditions and the following
  * disclaimer in the documentation and/or other materials provided with the
  * distribution. Neither the name of the PayPal nor the names of its
  * contributors may be used to endorse or promote products derived from this
  * software without specific prior written permission.
  *
  * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS
  * IS" AND ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO,
  * THE IMPLIED WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR
  * PURPOSE ARE DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT HOLDER OR
  * CONTRIBUTORS BE LIABLE FOR ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL,
  * EXEMPLARY, OR CONSEQUENTIAL DAMAGES (INCLUDING, BUT NOT LIMITED TO,
  * PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES; LOSS OF USE, DATA, OR
  * PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND ON ANY THEORY OF
  * LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT (INCLUDING
  * NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
  * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
  */

  var modalFocus = $.fn.modal.Constructor.prototype.enforceFocus,
    modalHide = $.fn.modal.Constructor.prototype.hide,
    modalShow = $.fn.modal.Constructor.prototype.show;

  $('.modal-dialog').attr({
    'role' : 'document'
  });

  $.fn.modal.Constructor.prototype.hide = function() {
    modalHide.apply(this, arguments);
    $(document).off('keydown.bs.modal');
  };

  $.fn.modal.Constructor.prototype.show = function() {
    modalShow.apply(this, arguments);
    if(this.$element){
        var $tabbablesAndFocusables = this.$element.find(':tabbable').filter(
        ':focusable');
      if ($tabbablesAndFocusables.length > 0) {
        $tabbablesAndFocusables[0].focus();
      }
    }
  };

  $.fn.modal.Constructor.prototype.enforceFocus = function() {
    var focusElements = this.$element.find(':tabbable'),
      lastElement = focusElements[focusElements.length - 1],
      firstElement = focusElements[0];

    $(document).on(
      'keydown.bs.modal',
      $.proxy(
        function(event) {
          var tabEvent = event.keyCode === 9, backwardTabEvent = event.shiftKey
          && tabEvent, forwardTabEvent = !event.shiftKey
          && tabEvent, targetFirstElement = $(
            event.target).is(
            firstElement), targetLastElement = $(
            event.target).is(
            lastElement);

            if (targetFirstElement
              && backwardTabEvent) {
              lastElement.focus();
            event.preventDefault();
          } else if (targetLastElement
            && forwardTabEvent) {
            firstElement.focus();
            event.preventDefault();
          }
        }, this));

    modalFocus.apply(this, arguments)
  };

}(jQuery);

/**
 *  * [ALM-248] gestion du sticky quand on scroll  
 */
window.onresize = function() {stickyScrollFunction()};
window.onscroll = function() {stickyScrollFunction()};
function stickyScrollFunction() {
  var navbar = $(".options");
  var stickyscroll = document.getElementById('stickyScroll');
  if(stickyscroll != null && stickyscroll.querySelector('.print-page-button .text') != null){
    stickyscroll.querySelector('.print-page-button').classList.add('type-print-icon');
    stickyscroll.querySelector('.print-page-button .text').style.display = 'none';
  }
  if(document.getElementById('stickyScroll') != null && stickyscroll.querySelector('.text-copy-button .text') != null){
    stickyscroll.querySelector('.text-copy-button').classList.add('type-copy-icon');
    stickyscroll.querySelector('.text-copy-button .text').style.display = 'none';
  }
  // Suppression du bouton copier en haut de page plan de classement
    if(window.location.pathname.includes('planclassement')){
        $('.text-copy-button').remove();
    }
  if($("#stickyScrollDefault").length){
    var sticky = navbar.offset().top + navbar.height();

    // console.log("windows = " + window.pageYOffset + " , scroll = "+
    // (sticky));//+ ((1/3)*sticky)));
    if (window.pageYOffset >= sticky) {
      $("#stickyScroll").css("display","block");

      // recuperer la section de l'article du jorf
      recupSubTitleOfSection(".jorf-section-title");
      // recuperer la section de l'article de la kali
      recupSubTitleOfSection(".section-non-selectionne");


      // Si bloc chrono du head n'exite pas, on ne l'affiche pas non plus
      // dans le sticky
      var isPanelSearchExist = ($("#stickyScrollSearch").length?true:false);
      var headChronoBlock = document.querySelectorAll(".head-code-page .chronolegi-block")[0];
      if((typeof headChronoBlock === 'undefined') && isPanelSearchExist){
        $( "#stickyScrollSearch" ).remove();
        isPanelSearchExist=false;
      }
      // quand le panel de search n'exite pas, on affiche le titre en max
      if(!isPanelSearchExist){
        $("#stickyScrollTitre").css("width", "100%");
      }

      var titreHTML = document.querySelectorAll("#stickyScrollTitre .ssTitre")[0];
      var subTitreHTML = document.querySelectorAll("#stickyScrollTitre .ssSubTitre")[0];

      // quand on est en mode smartphone, on cache le panel de search date
      // augmenter le panel de search à 25% quand l'ecran fait moins de
      // 1200px, et reduire celui des tire à 75%
      if(isPanelSearchExist && (screen.width<700 || window.innerWidth<700)){
        $("#stickyScrollTitre").css("width", "100%");
        $("#stickyScrollSearch").css("display","none");
      }else if(isPanelSearchExist && screen.width>700 && window.innerWidth>700){
        $("#stickyScrollTitre").css("width", "calc(100% - 23em)");
        $("#stickyScrollSearch").css("width", "23em");
        $("#stickyScrollSearch").css("display","inline-block");
      }

      // recuperation du chapitre
      if(typeof subTitreHTML !== 'undefined'){
        if(screen.width>700 && window.innerWidth>700){
          var number = getSizeToShow(titreHTML, subTitreHTML, "subTitre", isPanelSearchExist);
          subTitreHTML.innerHTML = parseString(subTitreHTML.getAttribute("defaultValue"), number, "subTitre");
        }else{
          subTitreHTML.innerHTML = "";
        }

      }
      // recuperation du Titre
      if(typeof titreHTML !== 'undefined'){
        var number = getSizeToShow(titreHTML, subTitreHTML, "titre", isPanelSearchExist);
        titreHTML.innerHTML = parseString(titreHTML.getAttribute("defaultValue"), number, "titre");
      }

    } else {
      $("#stickyScroll").css("display","none");
    }
  }
}

function recupSubTitleOfSection(sectionClass){
  var isSectionArticle = ($(sectionClass).length?true:false);
  var isSubTitreExist = ($(".ssSubTitre").length?true:false);
  if(isSectionArticle && !isSubTitreExist){
    var titreAddHtml = "<label class='ssTitre' style='font-size:1.125em;color:#4a5e81;' defaultValue='"+$('.ssTitre').html().replace(/'/g, '&#039;')+"'>"+$(".ssTitre").html()+"</label>";
    var subTitreAddHtml = "<label class='ssSubTitre' style='font-size:0.9em;color:black;' defaultValue=' : <i>"+$(sectionClass).html().replace(/'/g, '&#039;')+"</i>'> : <i>"+ $(sectionClass).html() +"</i></label>";
    $("#stickyScrollTitre").html(titreAddHtml +" "+ subTitreAddHtml);
  }
}

function parseString(texte, number, titre){
  if(texte.length<number){
    return texte;
  }else{
    if(titre=="titre"){
      if(!texte.includes(" ...")){
        texte = texte.substring(0,number)+ " ...";
      }
    }else{
      if(texte.includes("(Article")){
        var startIndexOfArt = texte.indexOf("(Article");
        var textOfArt = texte.substring(startIndexOfArt,texte.length); 				// (Articles
                                              // .........)

        texte = texte.substring(0,startIndexOfArt);
        if(texte.length>(number - textOfArt.length)){
          texte = texte.substring(0,number);
        }

        if(!texte.includes(" ...")){
          texte = texte + " ...";
        }

        texte = texte + " "+textOfArt;
      } else if(texte.startsWith(" : <i>")) {
        texte = texte.replace( /(<([^>]+)>)/ig, '').substring(3,number);
        texte = " : <i>" + texte + "</i>";
      } else {
        texte = texte.substring(0,number);
      }
    }
    return texte;
  }
}

function getSizeToShow(txtTitre, txtSubTitre, type, isPanelSearchExist){
  var isTitreExist = (typeof txtTitre !== 'undefined')?true:false;
  var isSubTitreExist = (typeof txtSubTitre !== 'undefined')?true:false;
  var number = 50;
  var maxTitreSize = 140;
  var minTitreSize = 100;

  if(!isPanelSearchExist){
    maxTitreSize = 180;
    minTitreSize = 140;
  }

  if(type=="titre"){
    if(!isSubTitreExist){
      number = ((window.innerWidth * maxTitreSize)/1900).toFixed(0);
    }else{
      number = ((window.innerWidth * minTitreSize)/1900).toFixed(0);
    }
  }else{
    if(isTitreExist){
      if(txtTitre.getAttribute("defaultValue").length<((window.innerWidth * minTitreSize)/1900)){
        let subText = txtTitre.getAttribute("defaultValue");
        if(subText.startsWith(" : <i>")){
          subText = subText.replace( /(<([^>]+)>)/ig, '');
          number = ((window.innerWidth * maxTitreSize)/1900).toFixed(0) - subText.length - 10;
        } else {
          number = ((window.innerWidth * maxTitreSize)/1900).toFixed(0) - txtTitre.getAttribute("defaultValue").length - 10;
        }
      }else{
        number = ((window.innerWidth * maxTitreSize)/1900).toFixed(0) - ((window.innerWidth * minTitreSize)/1900) - 10;
      }
    }else{
      number = ((window.innerWidth * maxTitreSize)/1900).toFixed(0);
    }
  }
  return number;
}


function getOverlay() {

  $(document).ajaxSend(function() {
    if($("#pdcSearchArbo").length && $("#pdcSearchArbo").val().length>0 && $("#eac-container-pdcSearchArbo").find('ul:visible').length){
      //dans le cas de la mise à jour des suggestions de PdC côté facette on ne grise pas la page
      }else{
    var colWidth = $(".layout-colonne .main-col").innerWidth();
    $("#overlay").fadeIn("slow");
    $("#overlay").css('width',colWidth);
    }

  });

  $(document).ajaxComplete(function() {
    $("#overlay").fadeOut("slow");
  });

};

function resizeOverlay() {
  $(window).resize(function(){
    var colWidth = $(".layout-colonne .main-col").innerWidth();
    $("#overlay").css('width',colWidth);
  });

};


function removeLinks(string) {

  var regexA = /<a ([\s\S]*?)">/g;
  var regexB = /<\/a>/g;

  stringNoL = string.replace(regexA, "");
  stringNoL = stringNoL.replace(regexB, "");

  return stringNoL;
};

function copyTitle() {
  var listTitre = [];
  var isTitle = false;
  var headPage = document.getElementsByClassName("head-code-page");
  if (headPage.length != 0){
    headChild = headPage[0].children;
    for (let i  = 0; i < headChild.length; i++) {
      if (headChild[i].className == "main-title" || headChild[i].className == "main-title-light"){
        isTitle = true;
        listTitre.push("<h2>" + $(headChild[i]).text() + "</h2>");
      } else if (headChild[i].tagName == "SPAN" || headChild[i].tagName == "P"){
        listTitre.push(removeLinks(headChild[i].outerHTML));
      };
    };
  };

  if (isTitle == false) {
    var titre = document.getElementsByClassName("main-title");
    var titreLight = document.getElementsByClassName("main-title-light");
    if (titre.length != 0){
      listTitre.unshift("<h2>" + $(titre[0]).text() + "</h2>");
    } else if (titreLight != 0) {
      listTitre.unshift("<h2>" + $(titreLight[0]).text() + "</h2>");
    }
  };

  return listTitre.join("");
};

function copyTopPage() {
  var listTopPage = [];
  var headPage = document.getElementsByClassName("top-page-jo");
  if (headPage.length != 0){
    headChild = headPage[0].children;
    for (let i  = 0; i < headChild.length; i++) {
      if (headChild[i].className == "top-page-jo" || headChild[i].className == "top-page-jo-light"){
        listTopPage.push("<h3>" + $(headChild[i]).text() + "</h3>");
      } else if (headChild[i].tagName == "SPAN" || headChild[i].tagName == "P"){
        listTopPage.push(removeLinks(headChild[i].outerHTML));
      };
    };
  };

  return listTopPage.join("");
};

function copyMid() {
  var midList = [];
  var vigueur = document.getElementsByClassName("vigor-title");
  var frame = document.getElementsByClassName("frame-block");

  if (vigueur.length > 0) {
    for (let i = 0; i < vigueur.length; i++) {
      var vigeurClone = vigueur[i].cloneNode(true);
      var options = vigeurClone.getElementsByTagName("option");
      vigeurClone.style.display = "none";
      for(let j=0; j < options.length;j++){
        if(options[j].selected == true){
          midList.push("<h4>" + options[j].label + "</h4>");
        }
      }
    }
    return midList.join("");
  } else if (frame.length > 0) {
    var regexA = /<h2([\s\S]*?)>|<dt>/g;
    var regexB = /<\/h2>|<\/dt>/g;
    for (let i = 0; i < frame.length; i++) {
      if(!frame[i].classList.contains('abstract')){
        frameMin = frame[i].outerHTML.replace(regexA, "<h3>");
        frameMin = frameMin.replace(regexB, "</h3>");
        midList.push(removeLinks(frameMin));
      }
    }
    return midList.join("");
  };
  return midList.join("");
};

function getArticle(article) {
  list = [];

  titre = article.getElementsByClassName("name-article");
  if (titre.length > 0) {
    var idLevel = titre[0].id.split("-").length;
  }

  noTitre = article.getElementsByClassName("unnamed-article");
  if (titre.length == 0 && noTitre.length > 0) {
    var idLevel = noTitre[0].id.split("-").length;
  }

  if (idLevel > 0) {

    let indentation = (idLevel-1)*20+10

    if (titre.length > 0) {
      list.push("<h4 style=\"margin-left: "+ indentation +"px\">" + titre[0].textContent + "</h4>");
    } else if (titre.length == 0 && noTitre.length > 0) {
      list.push("");
    };

    date = article.getElementsByClassName("date");
    if (date.length > 0) {
      list.push("<p style=\"font-size: 16px;font-weight: bold;margin-left: "+ indentation +"px\">" + removeLinks(date[0].innerHTML) + "<\/p>");
    };

    content = article.getElementsByClassName("content");
    if (content.length > 0) {
      var recupContent = removeLinks(content[0].innerHTML);  // récup du contenu de l'artice
      var contentToPush = recupContent.replace(/<p><\/p>/g, "");  // remplace les '<p></p>' en '<br>'
      var styleContent = "<p style=\"margin-left: "+ indentation +"px\" id=\"content\">";
      contentToPush = contentToPush.replace(/<p align="left">|<p>/g, styleContent);

      list.push(styleContent + removeLinks(contentToPush) + "</p>");
    }

    nota = article.getElementsByClassName("nota");
    if (nota.length != 0){
      [].map.call(nota, function(elementNota) {
      var contentNOTA = getComputedStyle(elementNota,':before').content.replace(/\"/g, "");
      list.push("<p style=\"font-size: 12px;margin-left: "+ indentation +"px\">" + contentNOTA + "</br>" + elementNota.textContent + "</p>");
          });
    };

    return list.join("");
  }
};

function addElementsTolist(content, HtmlCollection){
  if (HtmlCollection.length > 0) {
    for(let i = 0; i < HtmlCollection.length ; i++) {
      if (HtmlCollection[i].style.display != "none") { // si élément
                                // visible (qui
                                // nous
                                // intéresse)
        subElements = HtmlCollection[i].children;
        for(let j = 0; j < subElements.length ; j++) {
          if (subElements[j].style.display != "none") {
            if (subElements[j].tagName == "ARTICLE") {
              content.push(articleIndentation(subElements[j]))
            } else if (subElements[j].tagName == "LABEL") {
              content.push(titleIndentation(subElements[j]));
            } else if (subElements[j].tagName == "H3" || subElements[j].tagName == "H2") {
              content.push(titleIndentation(subElements[j].getElementsByTagName("LABEL")[0]));
            } else if (subElements[j].tagName == "UL") {
              addElementsTolist(content, subElements[j].children);
            }
          };
        };
      };
    };
    return content.join("");
  };
};

function titleIndentation(titre) {
  var level = titre.id.split("-");
  if (level.length != 0) {
    if (level.length == 2) {
      return "<h3>" + titre.textContent + "<\/h3>"
    } else {
      var idLevel = level.length - 1;
      return "<h4 style=\"margin-left: "+ idLevel*20 +"px\">"+ titre.textContent +"<\/h4>"
    }
  }
  return titre;
}

function articleIndentation(article) {
  return getArticle(article);
}


function copyArticles() {
  var list = [];
  var copyListArticles = document.getElementsByClassName("page-content");
  var articleOutPage = document.getElementsByTagName("ARTICLE");
  if(copyListArticles.length == 0) {
    copyListArticles = document.getElementsByClassName("content-page");
  };
  var nbArticle = copyListArticles[0].getElementsByTagName("ARTICLE");
  if (nbArticle.length == 0 && articleOutPage.length == 0) {
    list.push(removeLinks(copyListArticles[0].innerHTML));
    return list.join("");
  } else if (nbArticle.length == 0 && articleOutPage.length != 0) {
    for (let j = 0; j < articleOutPage.length; j++){
      list.push(getArticle(articleOutPage[j]));
    };
    return list.join("");
  } else if (nbArticle.length == 1) {
    article = document.getElementsByTagName("ARTICLE")
    list.push(getArticle(article[0]));
    return list.join("");
  } else if (nbArticle.length > 1) {
    var pageChildren = copyListArticles[0].children; // div contenant
                              // tous les articles
    for (let i = 0; i < pageChildren.length; i++) {
      if (pageChildren[i].tagName == "UL") {

        var elements = pageChildren[i].children; // récup de
                              // l'article i
        var content = [];
        var listArticles = addElementsTolist(content, elements);
        list.push(listArticles);


      } else {
        if (pageChildren[i].className != "see-abrogated" && !pageChildren[i].className.match(/(.*?)doc-download(.*?)/) && !pageChildren[i].className.match(/(.*?)summary-recall(.*?)/) && pageChildren[i].id != "spTextButton" && pageChildren[i].id != "conteneurSommaire" && pageChildren[i].className != "summary-link closed" && pageChildren[i].className != "summary-box"){
          list.push("<p class=\"test\" style=\"font-size: 16px\">" + removeLinks(pageChildren[i].innerHTML) + "</p>");
        };

      };

    };
    return list.join("");

  };
};



function copyFunction_bis($button) {
  return function() {
    if ($button.getAttribute("isRunning")=="true") {
      $button.getAttribute("isRunning", false);
      header = copyTitle();
      topPage = copyTopPage();
      somm = copySommaire();
      mid = copyMid();
      underFrame = copyUnderFrame();
      list = copyArticles();
      frameAnalyse = copyFrame();
      copyToClipBoard(header, topPage, somm, underFrame, mid, list, frameAnalyse);
    };
  }
};

function copyFunction() {
  var button = $(".copy-cta");
  for (var i = 0; i < button.length; i++) {
    button[i].addEventListener('click', copyFunction_bis(button[i]));
  };
};

function copySommaire() {
  var frameList = [];
  var frame = document.getElementsByClassName("summary-recall");

  if (frame.length > 0) {
    var frame_prim = frame[0].cloneNode(true);
    var artcleCode = frame_prim.getElementsByClassName("articles-code js-child print-invisible");

    if(artcleCode.length > 0){
      frame_prim.getElementsByClassName("summary-header")[0].style.display = 'none';
      artcleCode[artcleCode.length-1].style.display = 'none';
    }
    artcleCode = frame_prim.getElementsByClassName("closed cacher-noeud");
    if(artcleCode.length > 0){
      if(frame_prim.getElementsByClassName("summary-header")[0] != undefined){
        frame_prim.getElementsByClassName("summary-header")[0].style.display = 'none';
      }
      for(var i =0; i<artcleCode.length;i++){
        artcleCode[i].style.display = 'none';

        if(artcleCode[i].getElementsByClassName("articles-code js-child")[0] != null){
          artcleCode[i].getElementsByClassName("articles-code js-child")[0].style.display = 'none';
        }
      }

      var isChildArticleCode = frame_prim.getElementsByClassName("item-current");
      if (isChildArticleCode.length > 0) {
        var childArticleCode = isChildArticleCode[0].getElementsByClassName("articles-code js-child")[0];
        if(childArticleCode!=null){
          childArticleCode.style.display = 'none';
        }
      }
    }
    artcleCode = frame_prim.getElementsByClassName("articles-code js-child cacher-noeud");
    if(artcleCode.length > 0){
      for(var i =0; i<artcleCode.length;i++){
        if(artcleCode[i] != null){
          artcleCode[i].style.display = 'none';
        }
      }
    }

    var regexA = /<h2([\s\S]*?)>|<dt>/g;
    var regexB = /<\/h2>|<\/dt>/g;
    var regexE = /<h3([\s\S]*?)>|<\/h3>|<dt>/g;
    var regxC = /Replier|Déplier|<dt>/g;
    var regxD = /<li>|<\/li>|<\/li><li>|<dt>/g;
    frameMin = frame_prim.outerHTML.replace(regexE, "");
    frameMin = frameMin.replace(regexA, "<h3>");
    frameMin = frameMin.replace(regexB, "</h3>");
    frameMin = frameMin.replace(regxC, "");
    frameMin = frameMin.replace(regxD, "");

    frameList.push(removeLinks(frameMin));

    return frameList.join("");
  };
  return frameList.join("");
};

function copyUnderFrame() {
  var list = [];
  var div = document.getElementsByClassName("under-frame");
  if (div.length > 0) {
    var regexA = /<h2([\s\S]*?)>|<dt>/g;
    var regexB = /<\/h2>|<\/dt>/g;
    var regexC = /<\/button>/g;
    var regexD = /<button([\s\S]*?)>|<dt>/g;
    var regexE = /<h3([\s\S]*?)>|<\/h3>|<dt>/g;
    for (let i = 0; i < div.length; i++) {
      divMin  = div[i].outerHTML.replace(regexE, "");
      divMin = divMin.replace(regexA, "<h3>");
      divMin = divMin.replace(regexB, "</h3>");
      divMin = divMin.replace(regexD, "<h4>");
      divMin = divMin.replace(regexC, "</h4>");
      list.push(removeLinks(divMin));
    }
  }
  return list.join("");
}

function copyFrame() {
  var frameList = [];
  var frame = document.getElementsByClassName("frame-block");

  if (frame.length > 0) {
    var regexA = /<h2([\s\S]*?)>|<dt>/g;
    var regexB = /<\/h2>|<\/dt>/g;
    var regexC = /<\/button>/g;
    var regexD = /<button([\s\S]*?)>|<dt>/g;
    var regexE = /<h3([\s\S]*?)>|<\/h3>|<dt>/g;
    for (let i = 0; i < frame.length; i++) {
      if(frame[i].classList.contains('abstract')){
        frameMin = frame[i].outerHTML.replace(regexE, "");
        frameMin = frameMin.replace(regexA, "<h3>");
        frameMin = frameMin.replace(regexB, "</h3>");
        frameMin = frameMin.replace(regexD, "<h4>");
        frameMin = frameMin.replace(regexC, "</h4>");
        frameList.push(removeLinks(frameMin));
      }
    }
    return frameList.join("");
  };
  return frameList.join("");
};

function copyToClipBoard(titre, topPage, somm, underFrame, mid, article, frameAnalyse)
{
  const el = document.createElement('div');
  el.innerHTML = titre + topPage + somm + mid + underFrame + article + frameAnalyse;
  el.style.position = 'fixed';
  el.style.pointerEvents = 'none';
  el.style.opacity = 0;
  var activeSheets = Array.prototype.slice.call(document.styleSheets).filter(function (sheet) {
    return !sheet.disabled
  })
  document.body.appendChild(el);
  window.getSelection().removeAllRanges();
  var range = document.createRange();
  range.selectNode(el);
  window.getSelection().addRange(range);
  for (var i = 0; i < activeSheets.length; i++){ activeSheets[i].disabled = true };
  document.execCommand('copy');
  for (var i = 0; i < activeSheets.length; i++) {activeSheets[i].disabled = false};
  document.body.removeChild(el);
  $(".copy-cta").attr("isRunning", true);

};

function generatePreciseQueryFonds(){
  var params = window.location.search;
  var tabSelect = "all";
  var $select = $("#fonds");
  var endUrl=window.location.pathname.split("/")[2];
    var $form = $('#form_' + endUrl);
    isValidForm($form);
    $('#page_' + endUrl).val(1);
    addCheckValueToForm($form);
    var dataToSend = $form.serialize();
    if (dataToSend.indexOf("typeRecherche=date") >= 0 && dataToSend.indexOf("&dateVersion=") <= 0){
        var dateVersion = encodeURIComponent($("#dateVersion").val());
        dataToSend += "&dateVersion="+dateVersion;
    }
    dataToSend = stripListFromEmptyParam(dataToSend);
  tabSelect = Array.prototype.slice.call(document.querySelectorAll(".search-choice,.result-search-field-base")[2].children)[Array.prototype.slice.call(document.querySelectorAll(".search-choice,.result-search-field-base")[2].children).map(c=>c.childNodes[0].checked).reduce((out, bool, index) => bool ? out.concat(index) : out,[])[0]].children[0].dataset.url.toLowerCase();
    params = params.replace(/tab_selection=[A-Za-z]+/g, "tab_selection="+Array.prototype.slice.call(document.querySelectorAll(".search-choice,.result-search-field-base")[2].children)[Array.prototype.slice.call(document.querySelectorAll(".search-choice,.result-search-field-base")[2].children).map(c=>c.childNodes[0].checked).reduce((out, bool, index) => bool ? out.concat(index) : out,[])[0]].children[0].defaultValue.toLowerCase());
    params = params.replace(/searchField=[A-Z_]*&/g, "searchField="+Array.prototype.slice.call(document.querySelectorAll(".search-choice,.result-search-field-base")[3].children).filter(c=>c.children[0].checked==true)[0].children[0].value+"&");
    var queryContent = dataToSend.split("&").filter(c=>c.startsWith("query"));
    var isQueryPresent = queryContent.length > 0 ? true : false;
    if(isQueryPresent) {
        params = params.replace(/query=[\s\S]*&/g, "query="+queryContent[0].split("=")[1]+"&");
    }

  var url = "/search/"+tabSelect;

  if(tabSelect === "kali"){
    params = params + "&init=true";
  }

  params = params.replace(/[?&]fonds=([^&#]*)/g, "");

  if(!params.startsWith('?')) {
    params = '?' + params;
  }
  window.location.href = url+params;
}

function validateTroncatureSearchAdvancesSltFondAndReloadChamps(value){
    document.querySelectorAll("#search-select-tip-field-01 > fieldset > div > div").forEach(c => c.removeAttribute("aria-hidden"))
    document.querySelectorAll("#search-select-tip-field-01 > fieldset > div > div").forEach(c => c.style.display='');
    validateTroncatureSearchAdvancesSltFond(value)
    var fieldList = $(".col-left-header").find(".result-search-field");
    if(fieldList.length){
        var baseSelected = Array.prototype.slice.call(document.querySelectorAll(".result-search-field-base")[0].children)[Array.prototype.slice.call(document.querySelectorAll(".result-search-field-base")[0].children).map(c=>c.childNodes[0].checked).reduce((out, bool, index) => bool ? out.concat(index) : out,[])[0]].children[0].value;
        var conf = getResultConfigFromBaseSelected(baseSelected);
        var targetsEnable=[];
        if(conf != null){
            targetsEnable = conf.targets.split(',');
            fieldList.find(".form-check-input").each(function(){
                if($.inArray(this.value,targetsEnable)<0){
                    this.disabled=true;
                    $(this).parent().hide();
                    $(this).parent().attr('aria-hidden','true');
                }else{
                    this.disabled=false;
                    $(this).parent().show();
                    $(this).parent().attr('aria-hidden','false');
                }
            });
            if(!(targetsEnable.includes(Array.prototype.slice.call(document.querySelectorAll(".search-choice,.result-search-field-base")[3].children)[Array.prototype.slice.call(document.querySelectorAll(".search-choice,.result-search-field-base")[3].children).map(c=>c.childNodes[0].checked).reduce((out, bool, index) => bool ? out.concat(index) : out,[])[0]].children[0].value))){
                Array.prototype.slice.call(document.querySelectorAll(".search-choice,.result-search-field-base")[3].children).filter(c=>c.children[0].checked==true)[0].children[0].checked=false
                Array.prototype.slice.call(document.querySelectorAll(".search-choice,.result-search-field-base")[3].children)[0].children[0].click();
            }
        }
    }
}
function changeSearchSelectLabelFond($select) {

    var selectedFilters = [];
    var filtersLabel = '';
    var icon = '';
    var value = '';

    var $cta = $select.find('.search-select-cta');

    // Pour chaque filtre sélectionnable
    $select.find('.form-check-input').each(function(index, filter) {
        if ( $(filter).is(':checked') ) {
            var filterLabel = $(filter).next('label.form-check-label').text().trim();
            selectedFilters.push(filterLabel);
            value = $(filter).val();

            var filterIcon = $(filter).attr('data-icon');
            if (filterIcon) {
                icon = filterIcon;
            }
        }
    });

    if (selectedFilters.length > 0)  {
        // Génération de la chaîne de caractères à afficher
        filtersLabel = selectedFilters.join(', ');
    } else {
        filtersLabel = $cta.attr('data-text');
    }

    // Affichage de la chaîne de caractères
    if ($select.find('.form-check-input').length > 0) {
        $cta.find('.text').text(filtersLabel);
        if($cta.attr('data-simpletooltip-text')!==filtersLabel){
          $select.find("span.js-simpletooltip[role='tooltip']").text($cta.attr('data-simpletooltip-text')+" : "+filtersLabel);
        }else{
          $select.find("span.js-simpletooltip[role='tooltip']").text(filtersLabel);
        }
        $cta.attr('data-icon', icon);
        $cta.val(value);
    }

}
/**
 * [ALM-340] - validation des troncatures => appelée dans le searchBase input
 * pour gérer le type de fond ... *
 */
function validateTroncatureSearchAdvancesSltFond(value){
  validateTroncatureSearchPrecise(value, "ALL");

  $("#select-tab").val(value);

  var $searchSselectCta = $(".item-advanced-search").find(".search-select").find(".btn-cta");
  $searchSselectCta.each(function() {
    var $this = $(this);
    var id = $this.attr("id").replace("-control", "");
    var champValue = $this.attr("value");
    validateTroncatureSearchAdvancesSltChmp("select-target-group", id, champValue,"true");
  });
}

/**
 * [ALM-340] - validation des troncatures => appelée dans le searchField input
 * pour gérer le type de champ "TITLE", "ALL" ... *
 */
function validateTroncatureSearchAdvancesSltChmp(champName, id, value, isSearchTransverse){
  if(isSearchTransverse == "false"){
    var $selectedChamp = value;
    validateTroncatureSearchPreciseQueryResult($selectedChamp);
  }
  else if(isSearchTransverse == "true"){
    validateTroncatureSearchPrecise("", value);

    if(champName == "select-target-group"){
      // On assure que l'id est bien défini
      if (id == null) {
        id = '';
      }

      id = id.replace("select-target-group-", "");

      if(value!=="") $("#"+champName+"-"+id+"-control").val(value);

      var splitId = id.split("-");
      if(splitId.length==3) {
        var $fieldset = $("#"+champName+"-"+id+"-control").closest("fieldset");
        var $inputs = $fieldset.find(".search-input").find("input");
        $inputs.each(function() {
          var $this = $(this);
          var idInput = $this.attr("id");
          idInput = idInput.replace("input-search-","");
          validateTroncatureSearchAdvance(idInput, "");
        });
      }else{
        validateTroncatureSearchAdvance(id, "");
      }
    }
    else if(champName == "select-refine"){
      $("#"+champName+"-"+id).val(value);
      validateTroncatureSearchAdvance(id, "");
    }
  }
}

/**
 * [ALM-340] - validation des troncatures => appelée dans le advancedSearch
 * input pour gérer le champ de saisi avec des regEx pour permettre la
 * validation de la condition 3 lettres avant (* ou ?) ou 3 lettres après *
 */
function validateTroncatureSearchAdvance(idElmtDflt, idElmtAdd){

  if(idElmtAdd.length>0) idElmtAdd = "-"+idElmtAdd;
  var idElmt = idElmtDflt+""+idElmtAdd;
  var idElmtSelectTargetGroup = idElmt;
  if(idElmtDflt.includes("block-block")){
    idElmtSelectTargetGroup = idElmtDflt.replace("block-block-","");
    var splitElm = idElmtSelectTargetGroup.split("-");
    if(splitElm.length==2) idElmtSelectTargetGroup=splitElm.join("-")+"-1";
    else if(splitElm.length>2) idElmtSelectTargetGroup=splitElm[0]+"-"+splitElm[1]+"-1";
  }
  else if(idElmtDflt.includes("block")){
    // idElmtSelectTargetGroup = idElmtDflt.replace("block-","")+"-1";
    idElmtSelectTargetGroup = idElmtDflt.replace("block-","");
    var splitElm = idElmtSelectTargetGroup.split("-");
    if(splitElm.length==2) idElmtSelectTargetGroup=splitElm.join("-")+"-1";
    else if(splitElm.length>2) idElmtSelectTargetGroup=splitElm[0]+"-"+splitElm[1]+"-1";
  }
  var troncateNonValid=false;
  // gestion du select champ tous les mots
  var $selectRefine = $("#select-refine-"+idElmt);
  var isSlctRefineExist = $selectRefine.length?true:false;
  if(isSlctRefineExist && $selectRefine.val()!=="EXACT"){
    // gestion du select champ
    var $selectChamp = $("#select-target-group-"+idElmtSelectTargetGroup+"-control");
    var isChampExist = $selectChamp.length?true:false;
    // récupération du select-tab type de fond
    var $selectFond = $("#select-tab");
    if(isChampExist && isConcernedWithValidation($selectChamp.val(),$selectFond.val())){
      // gestion du input
      var isInputExist = $("#input-search-"+idElmt).length?true:false;
      if(isInputExist){
        var value = $("#input-search-"+idElmt).val();
        var queryTrimmedValue = value.trim();
        if (isWildcardPresent(queryTrimmedValue)){
          if (document.getElementById("select-filter-word-"+idElmt+"-proximity").value !== ""){
            document.getElementById("select-filter-word-"+idElmt+"-proximity").value = "";
          }
          document.getElementById("select-filter-word-"+idElmt+"-proximity").disabled=true;
          document.getElementById("select-filter-word-"+idElmt+"-proximity").placeholder="";

        } else {
          document.getElementById("select-filter-word-"+idElmt+"-proximity").disabled=false;
          document.getElementById("select-filter-word-"+idElmt+"-proximity").placeholder="Ex:2";
        }
        if(!isRechercheExacte(queryTrimmedValue)){
          troncateNonValid = isTroncatureNonvalid(queryTrimmedValue, $selectChamp.val());
        }
      }
    }
  }

  if($("#input-search-"+idElmt).val() && $("#input-search-"+idElmt).val().length>0){
    $('#block-rule-' + idElmt).removeClass('advanced-search-error');
    $('#input-search-' + idElmt + '-error').parent().remove();
  }
  if(troncateNonValid) {
    $("#input-search-" + idElmt).css("border", "2px solid red");
    var $errorNum = $("#error-" + idElmt);
    var isErrorExist = $errorNum.length ? true : false;
    if (isErrorExist) {/* $errorNum.remove(); */
    } else {
      $("#input-search-" + idElmt).closest(".one-rule-wrapper").after('<div id="error-' + idElmt + '" class="alert alert-danger block-input-errors" style="margin-bottom: 0em;"><span aria-hidden="true" class="icon"></span><div id="courriel-error" class="alert-content"><strong>Erreur : </strong>La troncature (*) et/ou (?) doit suivre ou précéder au moins trois caractères consécutifs.</div></div>');
    }
  }else{
    $("#input-search-"+idElmt).css("border", "0");
    var $errorNum = $("#error-"+idElmt);
    var isErrorExist = $errorNum.length?true:false;
    if(isErrorExist){$errorNum.remove();}
  }
  $(".text-input").keyup(function(event) {
        if (event.keyCode === 13) {
            var textInput = $(".text-input");
            var getIdError = document.querySelectorAll('[id^="error-"]');
            for (var elementTag of textInput) {
                if (elementTag) {
                  var elementTagId = elementTag.id;
                  var extractIdElmt = elementTagId.indexOf("-", elementTagId.indexOf("-") + 1) + 1;
                  if ([].find.call(getIdError, link => link.id === "error-" + elementTagId.substr(extractIdElmt))) {
                        elementTag.style.border = "2px solid red";
                  }
                }
          }
        }
    });
  if(isWildcardPresent(queryTrimmedValue) && $selectRefine.val()=="ALL"){
    var $alertNum = $("#alert-"+idElmt);
    var isAlertExist = $alertNum.length?true:false;
    if(isAlertExist){/* $alertNum.remove(); */}
    else {
      $("#input-search-" + idElmt).closest(".one-rule-wrapper").after('<div id="alert-' + idElmt + '" class="alert alert-info-redirect" style="margin-bottom: 0em;"><span aria-hidden="true" class="icon"></span><div class="alert-content">La troncature (*) et/ou (?) ne peut pas être utilisée en même temps que le paramétrage de la proximité.</div></div>');
    }
  }else{
    var $alertNum = $("#alert-"+idElmt);
    var isAlertExist = $alertNum.length?true:false;
    if(isAlertExist){$alertNum.remove();}
  }
  //[ALM-1559] Si un message d'erreur apparait, il faut bloquer le clic du bouton lancer la recherche
  var isExistSelectTab = $("#select-tab").length?true:false;
  if(isExistSelectTab){
        var $fond = $("#select-tab")[0].value;
        if($fond == "lawarticledecree"){
            $fond = "lois";
        }
        var isExistBtnAdvancedSearch = $("#launch-search-btn-all").length?true:false;
        if(isExistBtnAdvancedSearch){
            var isExistAlerteMessage = $(".alert-danger").length?true:false;
            if(isExistAlerteMessage){
                document.getElementById("launch-search-btn-all").disabled = true;
            }else{
                document.getElementById("launch-search-btn-all").disabled = false;
            }
        }
    }
}


function checkOtherErrors($form, isMultiple = true) {
  // Récupération de tous les inputs à valider
  var $inputsToValidate = $form.find('input[data-validation]');

  // Récupération de tous les inputs à valider
  var $textAreaToValidate = $form.find('textarea[data-validation]');

  // Déclaration d'un tableau comportant les inputs non valides
  var notValidInputs = [];

  // Déclaration de toutes les erreurs du formulaire
  var formErrors = [];
  // Suppression de toutes les erreurs existantes avant affichage des
  // éventuelles nouvelles
  $('.block-input-errors').not(":has(#courriel-error)").remove();	// Suppression de toutes les erreurs existantes avant affichage des
  // éventuelles nouvelles
  $('.tooltip-input-errors').remove();
  if(isMultiple){
    // Pour chacun des inputs à valider
    $inputsToValidate.each(function(index, input) {
      var $input = $(this);

      // Contrôle de tous les validateurs de l'input
      var inputErrors = checkAllValidators($input);

      // S'il y a des erreurs pour l'input
      if (inputErrors.length) {
        // Ajout de l'input non valide au tableau des inputs non valides
        notValidInputs.push($input);

        // Ajout des erreurs du champs à toutes les erreurs du formulaires
        formErrors = formErrors.concat(inputErrors);
      }
    });
    // Pour chacun des textarea à valider
    $textAreaToValidate.each(function(index, input) {
      var $input = $(this);

      // Contrôle de tous les validateurs de l'input
      var inputErrors = checkAllValidators($input);

      // S'il y a des erreurs pour l'input
      if (inputErrors.length) {
        // Ajout de l'input non valide au tableau des inputs non valides
        notValidInputs.push($input);

        // Ajout des erreurs du champs à toutes les erreurs du formulaires
        formErrors = formErrors.concat(inputErrors);
      }
    });
    $('*[id*=block-rule-]').each(function() {
      $(this).addClass('advanced-search-error');
    });
    // Si il y a au moins une erreur dans le formulaire
    if (formErrors.length) {
      notValidInputs[0].focus();
      return false;
    } else {
      return true;
    }
  }
}

function isTroncatureNonvalid(stringValue, selectedChampValue){

  if(stringValue.includes("*") || stringValue.includes("?")){
    if(selectedChampValue == "ALL" && stringValue == "*") {
      return false
    }
    var splitTab = stringValue.split(" ");
    for(var i=0; i<splitTab.length; i++){
      // gestion des caracteres speciaux
      var isTxtContainsStar = (splitTab[i].includes("*") || splitTab[i].includes("?"));
      if(isTxtContainsStar){
        // var regEx =
        // /([a-zA-Z0-9_&\#\[\]\{\}\|\°\+\.\/\\\$\!\(\)]{3,}\*|\*[a-zA-Z0-9_&\#\[\]\{\}\|\°\+\.\/\\\$\!\(\)]{3,}|[a-zA-Z0-9_&\#\[\]\{\}\|\°\+\.\/\\\$\!\(\)]{3,}\?|\?[a-zA-Z0-9_&\#\[\]\{\}\|\°\+\.\/\\\$\!\(\)]{3,})/;
        var regEx = /([A-zÀ-ú0-9_&\#\[\]\{\}\|\°\+\.\/\\\$\!\(\)\-]{3,}\*|\*[A-zÀ-ú0-9_&\#\[\]\{\}\|\°\+\.\/\\\$\!\(\)\-]{3,}|[A-zÀ-ú0-9_&\#\[\]\{\}\|\°\+\.\/\\\$\!\(\)\-]{3,}\?|\?[A-zÀ-ú0-9_&\#\[\]\{\}\|\°\+\.\/\\\$\!\(\)\-]{3,})/;
        if(!regEx.test(splitTab[i])){
          return true;
        }
      }
    }
    return false;
  }
  return false;
}
function isWildcardPresent(stringValue){
  if(!isEmpty(stringValue) && (stringValue.includes("*") || stringValue.includes("?"))){
    return true;
  }
  return false;
}

// function who verified the number of quote mark in string
function isValidQuoteMark(str){
    var numberOfQuote = str.split('"').length - 1;
    return numberOfQuote % 2 == 0;
}

// function that apply or hide the quote mark error message
function applyOrHideQuoteMarkErrorMsg(validQuoteMark, idInput,closestDiv, buttonSearchId) {
    if(validQuoteMark){
        $("#"+idInput).css("border", "2px solid red");
        var $errorNum = $("#error-quote-"+idInput);
        var isErrorExist = $errorNum.length?true:false;
        document.getElementById(buttonSearchId).disabled = true;
        if(isErrorExist){}
        else{
          $("#"+idInput).closest("."+closestDiv).after('<div id="error-quote-'+idInput+'" class="alert alert-danger block-input-errors" style="margin-bottom: 0em;"><span aria-hidden="true" class="icon"></span><div id="courriel-error" class="alert-content"><strong>Erreur : </strong>La recherche comporte une erreur de guillemet, merci de la corriger.</div></div>');
        }
      }else{
        if ($('[id^="error"]').length == 0) {
            $("#"+idInput).css("border", "0");
        }
        var $errorNum = $("#error-quote-"+idInput);
        var isErrorExist = $errorNum.length?true:false;
        if(isErrorExist){
          $errorNum.remove();
          document.getElementById(buttonSearchId).disabled =false;
        }
      }
}

// function that applies or not the error message and blocks the execution
function validateQuoteMark(queryValue, idInput, closestDiv, buttonSearchId){
    var validQuoteMark = isValidQuoteMark(queryValue);
    if (!validQuoteMark) {
        applyOrHideQuoteMarkErrorMsg(!validQuoteMark, idInput, closestDiv, buttonSearchId);
        event.preventDefault();
    } else {
        applyOrHideQuoteMarkErrorMsg(false, idInput, closestDiv, buttonSearchId);
    }
}

// function that apply or hide the troncature error message
function applyOrHideErrorMsg(troncateNonValid, idInput,closestDiv, buttonSearchId, disableButton){
  if(troncateNonValid){
    $("#"+idInput).css("border", "2px solid red");
    var $errorNum = $("#error-"+idInput);
    var isErrorExist = $errorNum.length?true:false;
    if(isErrorExist){/* $errorNum.remove(); */}
    else{
      $("#"+idInput).closest("."+closestDiv).after('<div id="error-'+idInput+'" class="alert alert-danger block-input-errors" style="margin-bottom: 0em;"><span aria-hidden="true" class="icon"></span><div id="courriel-error" class="alert-content"><strong>Erreur : </strong>La troncature (*) et/ou (?) doit suivre ou précéder au moins trois caractères consécutifs.</div></div>');
        if(disableButton) {
          document.getElementById(buttonSearchId).disabled = true;
          }
    }

  }else{
    $("#"+idInput).css("border", "0");
    var $errorNum = $("#error-"+idInput);
    var isErrorExist = $errorNum.length?true:false;
    if(isErrorExist){
      $errorNum.remove();
      if(disableButton) {
        document.getElementById(buttonSearchId).disabled =false;
      }
    }
  }
}

// fonction that takes 2 parameters the selected champ and the selected fond and
// return a boolean to tell if we have to apply validation for certain cases
function isConcernedWithValidation(selectChamp, typeFond){
  // case selected TITLE or ALL are validated concerns all FOND
  if(selectChamp=="TITLE" || selectChamp=="ALL"){
    return true;
  }

  /* require validation for the following fields
    * Code: fields [ARTICLE, TABLE]
    * Convention collective: fields [ARTICLE, MOTS_CLES]
    * Accords d'entreprise: fields [RAISON_SOCIALE]
    * Jurisprudence constitutionnelle: fields [TEXTE]
    * Jurisprudence Judiciaire: fields [TEXTE, ABSTRATS, RESUMES]
    * Jurisprudence Financière: fields [ABSTRATS, TEXTE]
    * Jurisprudence Administrative: fields [ABSTRATS, TEXTE, RESUMES]
    * Texte consolidé && Journal officiel: fields [ARTICLE, SIGNATURE, VISA_NOTICE, VISA, NOTICE, NOTAS]
    * Circulaires et instructions: fields [RESUME_CIRC, TEXTE_REF]
    * Cnil: fields [TEXTE]
  */

  switch (typeFond) {
    case 'all':
      return selectChamp=="ALL";
    case 'kali':
      return selectChamp=="ARTICLE" || selectChamp=="MOTS_CLES";
    case 'constit':
      return selectChamp=="TEXTE";
    case 'acco':
      return selectChamp=="RAISON_SOCIALE";
    case 'code':
      return selectChamp=="ARTICLE" || selectChamp=="TABLE";
    case 'juri':
      return selectChamp=="TEXTE" || selectChamp=="ABSTRATS" || selectChamp=="RESUMES";
    case 'lawarticledecree':
    case 'jorf':
      return selectChamp=="ARTICLE" || selectChamp=="SIGNATURE" || selectChamp=="VISA_NOTICE" || selectChamp=="VISA" || selectChamp=="NOTICE" || selectChamp=="NOTA";
    case 'jufi':
        return selectChamp=="ABSTRATS" || selectChamp=="TEXTE";
    case 'cetat':
      return selectChamp=="ABSTRATS" || selectChamp=="TEXTE" || selectChamp=="RESUMES";
        case 'circ':
      return selectChamp=="RESUME_CIRC" || selectChamp=="TEXTE_REF"
        case 'cnil':
      return selectChamp=="TEXTE"
    default:
      return false;
  }
}


// function to treat the searchPrecise input
function validateTroncatureSearchPrecise(fondSearchValue, champSearchValue){

  var resultTroncatureValid=true;
  // récupération de la valeur de l'input de recherche précise
  var $query = $("#query");
  var queryValue = $query.val();
  // récupération de la valeur du bouton de selection du type de champ
  var $selectedChamp = $("#searchField-control");
  var selectedChampValue = "";
  if(champSearchValue == ""){
    selectedChampValue = $selectedChamp.val();
  }else{
    selectedChampValue = champSearchValue;
  }

  // récupération de la valeur du bouton de selection du type de fond
  var $selectedFond = $("#search-select-filter-content");
  var selectedFondValue = "";
  if(fondSearchValue == ""){
    selectedFondValue = $selectedFond.val();
  }else{
    selectedFondValue = fondSearchValue;
  }

  // gestion de la recherche exacte => commence et fini par double quote "
  if(queryValue!=undefined){
  var queryTrimmedValue = queryValue.trim();
  if(!isRechercheExacte(queryTrimmedValue)){
    // vérification si pour le fond et le champ choisi on doit appliquer la
    // validation des troncatures
    if(isConcernedWithValidation(selectedChampValue,selectedFondValue)){
      var troncatureNonValid = isTroncatureNonvalid(queryTrimmedValue, selectedChampValue);
      resultTroncatureValid= !troncatureNonValid;
      applyOrHideErrorMsg(troncatureNonValid, "query","search-base","submitPreciseSearch",true);
    } else{
      applyOrHideErrorMsg(false, "query","search-base","submitPreciseSearch",true);
    }
  }else{
    applyOrHideErrorMsg(false, "query","search-base","submitPreciseSearch",true);
  }
  }

  return resultTroncatureValid;
}

// function to treat the searchPrecise input query-result
function validateTroncatureSearchPreciseQueryResult(champSelected){
  var resultTroncatureValid=true;
  // récupération de la valeur de l'input de recherche précise
  var $queryResult = $("#query-result");
  var queryValue = $queryResult.val();
  // récupération de la valeur du bouton de selection du type de champ
  var $selectedChamp = $("#search-select-filter-field-01");
  var $selectedFond = $("#search-select-filter-field-00");
  var selectedChampValue = "";
    if(champSelected == ""){
      selectedChampValue = $selectedChamp.val();
    }else{
      selectedChampValue = champSelected;
    }

  // récupération de la valeur du bouton de selection du type de fond

  var selectedFondValue = $selectedFond.val();

  // gestion de la recherche exacte => commence et fini par double quote "
  var queryTrimmedValue = queryValue.trim();
  if(!isRechercheExacte(queryTrimmedValue)){
    // vérification si pour le fond et le champ choisi on doit appliquer la
    // validation des troncatures
    if(isConcernedWithValidation(selectedChampValue,selectedFondValue)){
      var troncatureNonValid = isTroncatureNonvalid(queryTrimmedValue, selectedChampValue);
      resultTroncatureValid= !troncatureNonValid;
      applyOrHideErrorMsg(troncatureNonValid, "query-result","search-input","reload-search-button-fond",true);
    }
    else{
      applyOrHideErrorMsg(false, "query-result","search-input","reload-search-button-fond",true);
    }
  }else{
    applyOrHideErrorMsg(false, "query-result","search-input","reload-search-button-fond",true);
  }
  return resultTroncatureValid;
}


function isRechercheExacte(value){
  var regexStartWithDoubleQuote = /^"/;
  var regexEndsWithDoubleQuote = /"$/;
  return (regexStartWithDoubleQuote.test(value) && regexEndsWithDoubleQuote.test(value));
}

/**
 * [ALM-1020] - Modification du libellé du bouton "Copier le texte" après le clic
 */
function copyButonChange(){
  const label = "Texte copié";
  let buttons = document.getElementsByClassName("copy-button-title");
  if(buttons){
    for(let i=0; i < buttons.length; i++){
      buttons[i].title = label;
      buttons[i].querySelector(".copy-button").innerHTML = label;
    }
  }
}
