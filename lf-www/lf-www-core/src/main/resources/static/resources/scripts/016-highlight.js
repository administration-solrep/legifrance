////////////////////////////////////////////////////////////////////
//---------------------------Hightlight.js-----------------------------//
////////////////////////////////////////////////////////////////////

// pager
// specific actions for pager

'use strict';

$(document).ready(function(){
  //initPager();
});


/** Permet de faire une requete ajax qui va afficher le resultat avec des highlight **/
function showHideHighlight(value){
  var windowLocation = window.location;
  var urlHref = windowLocation.href;
  var urlPathname = windowLocation.pathname;
  var urlAjax = "/highlight/ajax"+urlPathname;
  var fond = getFond(urlPathname);
  var highlightValue = getValueOfParmeter(urlHref, "query");

  // [ALM-1117][Mantis-13507] Save HighlightCookie for Juri
  saveHighlightCookie(fond, value);

  // [ALM-1145][MANTIS-13872] Ajout de l'ancre a la requete
  var anchor = getValueOfParmeter(window.location.search, "anchor");
  var regexField = /\[/g;

  /* [ALM-895][MANTIS-13104]: Suppression du code du fond ajouté a la liste des mots recherchés
    +[ALM-1107][MANTIS-13812]: Anomalie highlight - Lors de la recherche 'Voir tous les articles'*/
  if((urlHref.includes("isAdvancedResult") || highlightValue.includes("@ALL")) && (highlightValue.match(regexField) || []).length==1){
    if(highlightValue.includes("[t\"") && highlightValue.includes("\"]")){
      highlightValue = highlightValue.substring((highlightValue.indexOf("[t\"")+3),(highlightValue.indexOf("\"]")));
    }
    if(highlightValue.includes("[u\"") && highlightValue.includes("\"]")){
      highlightValue = highlightValue.substring((highlightValue.indexOf("[u\"")+3),(highlightValue.indexOf("\"]")));
    }
  }

  var dataToSend ={
      highlight : highlightValue,
      checked : value,
      anchor: anchor
      };

  // Ajout des varibables deja presentes afin d'eviter de les recalculer
  addAlreadyCalculatedVariable(dataToSend);

  getOverlayOn();

  $.ajax({
    beforeSend: function(request) {
          var token = $("meta[name='_csrf']").attr("content");
          var header = $("meta[name='_csrf_header']").attr("content");
          request.setRequestHeader(header, token);
      },
      headers: {
          Accept: "application/json",
          "Content-Type": "application/json"
      },
    url: urlAjax,
    type: 'GET',
    data: dataToSend,
    dataType: "json",
    success: function (result) {

      setMainColHighlighted(result);
      getOverlayOff();
    },
    error: function () {
      getOverlayOff();
    }
  });
}

// Acco / Ceta / Circulaire / cnil / Codes / Cons / Conv_coll / Jorf / Jufi / Juri / Loda
function setMainColHighlighted(result){

  if(!isEmpty(result.content)){
    $(".main-col").replaceWith(result.content);

    initDatepickers();
    initBtnActions();
    showHideElement();
  }
}


/** recupere la class du title **/
function getTitleClass(){
  var $mainTitle = $(".main-title");
  var isMainTitleExist = $mainTitle.length?true:false;

  if(isMainTitleExist)
    return ".main-title";
  else
    return ".main-title-light";
}

/** recupere la valeur d'un parametre se trouvant dans la barre d'adresse **/
function getValueOfParmeter(href, parameterName) {
  var value = "";
  if(href.includes(parameterName+"=")){
    href = href.split(parameterName+"=");
    value = href[1].split(/\&(.+)/)[0];
  }

  value = value.replace(/\+/g, " ");
  //value = encodeURIComponent(value);
  value = decodeURIComponent(value);

  return value;
}

/** Retrouve le fond sur lequel on est, à partir du href **/
function getFond(urlPathname){
  var fond = urlPathname;
  fond.toLowerCase();
  return fond.split("/")[1];
}

/** Gestion du overlay de chargement **/
function getOverlayOn() {
  var colWidth = $(".main-col").innerWidth();
  var lineHeight = $(".main-col").innerHeight();
  var pageTop = $(".main-col").position().top;
  $("#overlayContent").fadeIn("slow");
  $("#overlayContent").css('width',colWidth);
  $("#overlayContent").css('height',lineHeight);
  $("#overlayContent").css('top',pageTop);
};
function getOverlayOff() {
  $("#overlayContent").fadeOut("slow");
};

/** Fonction permettant de recuperer un ensemble de variables deja calculées **/
function addAlreadyCalculatedVariable(dataToSend){

  // vigor-title
  var isExistVigorTitle= $(".vigor-title").length?true:false;
  dataToSend["vigor_title"]=(isExistVigorTitle)?$(".vigor-title").html():"";
}


/** Redéfinition de la fonction startsWith qui ne fonction pas sous IE **/
String.prototype.startsWith = function(searchString, position){
    position = position || 0;
    return this.substr(position, searchString.length) === searchString;
};

/** Redéfinition de la fonction isEmpty qui vérifie si le String est empty/undefined/null **/
function isEmpty(value){
    switch (value) {
      case "":
      case "null":
    case null:
    case "undefined":
    case undefined:
    case typeof(value) == "undefined":
      case false:
      case "false":
        return true;
      default:
        return false;
    }
}

/** Permet de d'initialiser les actions sur les differents boutons des pages **/
function initBtnActions() {

  if ($("input[type='checkbox'][name='seeAbrogated']").length > 0) {
    var elemId =$("input[type='checkbox'][name='seeAbrogated']").data('id');
    if(!$("input[type='checkbox'][name='seeAbrogated']").is(':checked')) {
      $("input[type='checkbox'][name='seeAbrogated']").prop('checked', (Cookies.get('seeAbrogated-' + elemId) === "true"));
    }
    showHideAbrogated($("input[type='checkbox'][name='seeAbrogated']").is(':checked'), elemId);
  };

  var $liensServicePublicArticles = $('.ajax-load-tab-liens-service-public');

  $liensServicePublicArticles.each(function() {
    $(this).on('click keypress touch', {
        id: $(this).attr('id'),
        articleCid: $(this).data('articlecid'),
        texteCid: $(this).data('textecid'),
        date: $("#dateConsultation").val(),
        fond: location.pathname.split('/')[1],
        context: $(this).data('context')
    }, loadLienServicePublic);
  });
  var $liensUtilesArticles = $('.ajax-load-tab-liens');

  $liensUtilesArticles.each(function() {
  $(this).on('click keypress touch', {
    id: $(this).attr('id'),
    articleId: $(this).data('articleid'),
    date: $("#dateConsultation").val()
  }, loadLien);
  });

  var $revisionArticles = $('.ajax-load-tab-revision');

  $revisionArticles.each(function() {
  $(this).on('click keypress touch',
    {
    id: $(this).attr('id'),
    articleCid: $(this).data('articlecid'),
    articleId: $(this).data('articleid'),
    texteCid: $(this).data('textecid'),
    complement: $(this).data('complement'),
    abrogated: $(this).data('abrogated'),
    num: $(this).data('num'),
    date: $("#dateConsultation").val(),
    fond: $(this).data('fond')
    },
    loadRevision);
  });

  bindNavDateChronoLink();

  $('.search-chrono').on('click keypress touch', function(event) {
    if (a11yClick(event)) {
      navigationDate($('#datepicker').val());
    }
    if (event.keyCode !== 9) {
      event.preventDefault();
    }
  });

  $('.input-date-chrono').on('keypress', function(event) {
    if (event.which == 13) {
      navigationDate($('#datepicker').val());
    }
  });

  $('#recherche-noeud').on('click touch keypress', function(event) {
    if (a11yClick(event)) {
      rechercheNoeudCode();
    }
  });

  $('#small-search-noeud').on('keypress', function(event) {
    if (event.keyCode === 13) {
      rechercheNoeudCode();
    }
  });

  $('#reset-link-noeud').on('click touch keypress', function(event) {
    if (a11yClick(event)) {
      reinitSearchNoeud();
      $('#small-search-noeud').val('');
    }
  });

  $('.download-link-secure').each(function() {
    $(this).on('click touch keypress', {
      id: $(this).data('textid')
    }, captchaLink);
  });

  $('#btnAfficheChrono').on('click touch keypress', loadChronolegi);

}

//[ALM-1117][Mantis-13507] perennisation du cookie des highlights
function saveHighlightCookie(fond, value){
    try{
        switch(fond){
            case 'ceta':
            case 'cons':
            case 'jufi':
            case 'juri':
                setCookie("highlightCheckboxCookie", value, 13);
                break;
            default:
                break;
        }
    }catch (e) {}
}
