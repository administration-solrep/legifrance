////////////////////////////////////////////////////////////////////
//---------------------------lf.js--------------------------------//
////////////////////////////////////////////////////////////////////

//Liste des 'Plus de termes' ouverts
var openedFacetteChild = [];


//Liste des facettes avec second niveau ouvert
var openedFacetteLink = [];

var requestWaiting = [];

var lastRequestLoad = null;

var firstLoad = true;
var isSafari = /constructor/i.test(window.HTMLElement) || (function (p) { return p.toString() === "[object SafariRemoteNotification]"; })(!window['safari'] || (typeof safari !== 'undefined' && safari.pushNotification));

var idCaptcha;
var timeoutRefreshCaptcha;

var isScroll = false;

var listSafe = ["all","acco","cetat", "circ","cnil", "code","constit", "lois", "jorf","juri","kali", "docAdmin", "idcc", "debatsParlementaires", "questionsEcritesParlementaires", "bocc", "boccTexts", "jufi", "bodmr"];

function scrollToAnchor(dataAnchor){
  //$('[data-anchor="'+dataAnchor+'"]').get(0).scrollIntoView({behavior: "smooth"});

  // [ALM-930][Mantis-13232] Modifier le Positionnement de l'ancre sur les articles avec sticky
  var listElem = $('[data-anchor="'+dataAnchor+'"]');
  var isStickyScrollPresent = ($("#stickyScroll").length)?true:false;
  var adjustStickyTop = (isStickyScrollPresent && window.pageYOffset >= $("#stickyScroll").offset().top)?($("#stickyScroll").height()+15):0;

  if(listElem.length>0){
    var elem = $('[data-anchor="'+dataAnchor+'"]').first();
    $("html, body").animate({
      scrollTop: elem.offset().top - adjustStickyTop
      }, 'slow');
  }
}

    // click sur le bouton personnaliser du modal des cookies
function scrollToRenvoi(renvoiId){
    //var $renvoiId = $("#"+renvoi).attr("id");

    var listElem = $('[name="'+renvoiId+'"]');
        var isStickyScrollPresent = ($("#stickyScroll").length)?true:false;
        var adjustStickyTop = (isStickyScrollPresent && window.pageYOffset >= $("#stickyScroll").offset().top)?($("#stickyScroll").height()+15):0;

        if(listElem.length>0){
            var elem = $('[name="'+renvoiId+'"]').first();
            $("html, body").animate({
                scrollTop: elem.offset().top - adjustStickyTop
            }, 'slow');
        }
        var path = window.location.pathname;
        history.pushState(null, '', path + '#' + renvoiId);

  }

function getSafeName(name){
  var safeName = '';
  var index= jQuery.inArray(name,listSafe);
  if(index>=0){
    safeName = listSafe[index];
  }


  return safeName;
}

function updateSuggestFacette(facette, idChamp, baseUrl) {
  var choix = false;
  var baseUrlEffective = !baseUrl ? "/search" : baseUrl;
  var options = {
    data: facette.allLabels,
    requestDelay: 500,
    highlightPhrase: true,
    list: {

      match: {
        enabled: true
      },
      onKeyEnterEvent: function() {
        if (choix) {

          var key = $('#' + idChamp + '_suggest').getSelectedItemData();
          $('[id="' + key + "__" + idChamp + '"]').attr('aria-pressed', true);
          facetteSoumission(baseUrlEffective);
          $("#" + idChamp + "_suggest").val("");

        }

      },
      onClickEvent: function() {
        var key = $('#' + idChamp + '_suggest').getSelectedItemData();
        $('[id="' + key + "__" + idChamp + '"]').attr('aria-pressed', true);
        facetteSoumission(baseUrlEffective);
        $("#" + idChamp + "_suggest").val("");
      },
      onSelectItemEvent: function() {
        choix = true;
      },
      onHideListEvent: function() {
        choix = false;
      },
    }
  };

  $("#" + idChamp + "_suggest").easyAutocomplete(options);
}

/* ***
 *
 * Méthode permettant d'ajouter les valeurs des facettes sélectionnées dans le formulaire
 * Les valeurs sont ajoutées via des champs hidden
 * Elles seront ensuite transmises en tant que paramètre de la requête HTTP
 * Param : form (Formulaire de l'onglet à traiter)
 *
 * ****
 */
function addCheckValueToForm(form) {

  //On récupère les checkbox de niveau 1
  var $facettes = form.find('.checkboxes-container.button-checkboxes span[role="button"].option-parent ');
  $facettes.each(function() {
    //Récupération du nom de la facette
    var $nomDuGroupe = $(this).closest('fieldset');

    //On supprime l'input hidden si il existait
    if ($('[id="value_' + $(this).attr('id') + '"]').length) {
      $('[id="value_' + $(this).attr('id') + '"]').remove();
    }
    if ($(this).attr('aria-pressed') == "true") {
      //Ajout d'un input hidden avec la valeur de la checkbox sélectionnée
      $('<input>').attr({
        type: 'hidden',
        id: 'value_' + $(this).attr('id'),
        name: $nomDuGroupe.attr('id').split("__")[0],
        value: $(this).attr('id').split("__")[0]
      }).appendTo(form);
    }
  });

  //On récupère les checkbox de niveau 2
  var $facettesEnfants = form.find('.checkboxes-container.button-checkboxes span[role="button"].option-enfant');
  $facettesEnfants.each(function() {
    //Récupération du nom de la valeur de niveau 1 étant le parent
    var $nomDuParent = $(this).parent().parent().prev().prev().attr("id").split("__")[0];

    //On supprime l'input hidden si il existait
    if ($('[id="value_' + $(this).attr('id') + '"]').length) {
      $('[id="value_' + $(this).attr('id') + '"]').remove();
    }
    if ($(this).attr('aria-pressed') == "true") {
      //Ajout d'un input hidden avec la valeur de la checkbox sélectionnée
      $('<input>').attr({
        type: 'hidden',
        id: 'value_' + $(this).attr('id'),
        name: $nomDuParent,
        value: $(this).attr('id').split("__")[0]
      }).appendTo(form);
    }
  });

}

function formFacetteSoumissionValidation(container,idChamp){
    if (document.getElementById(idChamp).value.trim().length  == 0) {
        document.getElementById(idChamp).value = "";
    } else {
        formFacetteSoumission(container);
    }
}

function formFacetteSoumission(container) {
  if ($(container).closest('form').hasClass('form-liste')) {
    facetteSoumission("/liste");
  } else {
    facetteSoumission("/search");
  }
}

function facetteSoumission(baseUrl, callbackAjax) {
  removeDisabledAttribute();
  var path = window.location.pathname;
  var idGlobalBocc = "";
  var name = "";
  var splitPath = path.split('/');
  // Si baseUrl contient "bocc" : traitement specifique pour ce fond.
  if(path.includes("boccTexts")){
    const queryString = window.location.search;
//	  const urlParams = new URLSearchParams(queryString);
    idGlobalBocc = $.urlParam('id');
    name = "boccTexts";
  } else if (splitPath.length) {
      name = splitPath[splitPath.length - 1].split(";")[0];
      if (name==='' && splitPath.length>=2){
        name = splitPath[splitPath.length - 2].split(";")[0];
      }
  }

    //Si on n'a toujours pas de nom et que notre url le permet on va chercher le paramètre précédent
  name = sanitizeAlpha(name);
  var endUrl = getSafeName(name);

  if(endUrl !== ''){
    var $form = $('#form_' + endUrl);
    isValidForm($form);
    $('#page_' + endUrl).val(1);
    addCheckValueToForm($form);
    var dataToSend = $form.serialize();

    /* [ALM-630][MANTIS-12709]
    Si l'utilisateur sélectionne le bouton radio recherche par date, la recherche prend désormais correctement en compte
    la date renseignée dans l'input #dateVersion en la rajoutant dans l'URL
    */
      if (dataToSend.indexOf("typeRecherche=date") >= 0 && dataToSend.indexOf("&dateVersion=") <= 0){
          var dateVersion = encodeURIComponent($("#dateVersion").val());
          dataToSend += "&dateVersion="+dateVersion;
      }

    dataToSend = stripListFromEmptyParam(dataToSend);
    var computedDataToSend = computeDataToSend(name, idGlobalBocc, dataToSend);
    launchAjaxRequest(baseUrl + "/" + endUrl, baseUrl + endUrl.charAt(0).toUpperCase() + endUrl.slice(1).toLowerCase() + "/ajax", computedDataToSend, endUrl, "facette", true, callbackAjax)

  }
}

function computeDataToSend(name, idGlobalBocc, dataToSend){
  var computedDataToSend = dataToSend;
  if(new String(name).valueOf() == new String("boccTexts").valueOf()){
      computedDataToSend += "&id="+idGlobalBocc;
  }
  return computedDataToSend;
}


function sanitizeAlpha(value){
  var regex = /[a-zA-Z0-9]*/g;
  return sanitizeString(regex, value);
}

function sanitizeString(regex, value){
  var sanitizeValue = value.match(regex);
  if(sanitizeValue.length>0){
    if(sanitizeValue[0]!==value){
      return '';
    }else{
      return sanitizeValue[0];
    }
  }else{
    return '';
  }

}

function ouvrirElement(idChamp) {
  var $divZone = $('#' + idChamp);
  var $divAOuvriv = $divZone.children('div').last();
  var $buttonAOuvrir = $('#label_' + $divAOuvriv.attr('id'));

  $divAOuvriv.attr('data-hidden', 'false');
  $buttonAOuvrir.attr('aria-expanded', 'true');
  $buttonAOuvrir.removeClass('is-opened');
}

function videChampDate(idChamp) {
  reinitFacetteChamp(idChamp);
}

function reinitFacetteChamp(idChamp) {

      /* [ALM-630][MANTIS-12709]
      Le bouton réinitialiser de la facette date de version affiche désormais la date d'aujourd'hui dans l'input.
      */
    if(idChamp == "dateVersion"){
        var today = new Date();
        var dd = String(today.getDate()).padStart(2, '0');
        var mm = String(today.getMonth() + 1).padStart(2, '0');
        var yyyy = today.getFullYear();
        today = dd + '/' + mm + '/' + yyyy;
        document.getElementById(idChamp).value = today;
        document.getElementById(idChamp).placeholder = today;
    }
    else{
      document.getElementById(idChamp).value = "";
    }

  var path = window.location.pathname;
  var splitPath = path.split('/');
  var name = "";
  if (splitPath.length) {
    name = splitPath[splitPath.length - 1];
  }

  name = sanitizeAlpha(name);

  var endUrl = getSafeName(name);

  if(endUrl!==''){

    var form = $('#form_' + endUrl);
    addCheckValueToForm(form);
    var dataToSend = form.serialize();

    var baseUrl = "/search";
    if (form.hasClass('form-liste')) {
      baseUrl = "/liste";
    }


    launchAjaxRequest(baseUrl + "/" + endUrl, baseUrl + endUrl.charAt(0).toUpperCase() + endUrl.slice(1).toLowerCase() + "/ajax", dataToSend, endUrl, "facette", true);

  }
}


function clickParDate(page) {
  $('#etatChoice' + page).prop('checked', false);
  $('#dateChoice' + page).prop('checked', true);
  ouvrirElement('loiTypeRechercheDateVersion');
  facetteSoumission("/search");
}

function clickParEtat(page) {
  $('#etatChoice' + page).prop('checked', true);
  $('#dateChoice' + page).prop('checked', false);
  ouvrirElement('loiTypeRechercheEtatJuridique');
  facetteSoumission("/search");
}

function convertMapToArray(mapValues){
  var array=[];
  $.each(mapValues, function(key, value) {
    var data = {};
    data.key = key;
    data.value = value;
    array.push(data);
  });
  return array;
}

function constructFacette(facette, ul, nomGroup, baseUrl) {
  var indexFacette = 0;
  var isMoreTermeOpen = $.inArray("link_" + nomGroup, openedFacetteChild) > -1;


  if ($("#" + nomGroup + "_suggest").length) {
    //Si on a de la suggestion on met à jour les données
    updateSuggestFacette(facette, nomGroup, (!baseUrl ? "/search" : baseUrl));
  }

  var facetteArray = convertMapToArray(facette.values);
  if(facette.reverseOrder===true){
    facetteArray.reverse();
  }

  $(facetteArray).each(function() {
    indexFacette++;
    var classToAdd = indexFacette > 10 && !isMoreTermeOpen ? 'option-cachee' : '';
    var html = "<li class='" + classToAdd + "'>";
    var curElem = this;
    if (facette.hasSelectedValue) {

      if (curElem.value.nombre > 0 || curElem.value.nombre == -1) {
        if (curElem.value.cochee == false) {
          html += "<span id=\"" + curElem.key + "__" + nomGroup + "\" role='button' aria-pressed='false' class='option-parent' ";
          html += " tabindex='0'>";
          html += "<img aria-hidden='true' src='/resources/images/checkbox_empty.svg' alt='' height='16' width='16'></img>";
          if (curElem.value.nombre != -1) {
            html += "<i> " + curElem.value.label + " (" + curElem.value.nombre + ")</i>";
          } else {
            html += "<i> " + curElem.value.label + "</i>";
          }
        } else {
          html += "<span id=\"" + curElem.key + "__" + nomGroup + "\" role='button' aria-pressed='true' class='option-parent' tabindex='0'>";
          html += "<img aria-hidden='true' src='/resources/images/checkbox_check.svg' alt='' height='16' width='16'></img>";
          if (curElem.value.nombre != -1) {
            html += "<b> " + curElem.value.label + " <i>(" + curElem.value.nombre + ")</i></b>";
          } else {
            html += "<b> " + curElem.value.label + "</b>";
          }
        }
      } else {
        html += "<span id=\"" + curElem.key + "__" + nomGroup + "\" role='button' aria-pressed='false' class='option-parent' ";
        html += " tabindex='-1' disabled='' >"
        html += "<img aria-hidden='true' src='/resources/images/checkbox_null.svg' alt='' height='16' width='16'></img>";
        html += "<i> " + curElem.value.label + " (" + curElem.value.nombre + ")</i>";

      }
      html += "</span>";
    } else {
      html += "<span id=\"" + curElem.key + "__" + nomGroup + "\" role='button' aria-pressed='false' class='option-parent' ";
      if (curElem.value.nombre > 0 || curElem.value.nombre == -1) {
        html += " tabindex='0'>";
        html += "<img aria-hidden='true' src='/resources/images/checkbox_empty.svg' alt='' height='16' width='16'></img>";

        if (curElem.value.nombre != -1) {
          html += " " + curElem.value.label + " <i>(" + curElem.value.nombre + ")</i>";
        } else {
          html += " " + curElem.value.label;
        }
      } else {
        html += " tabindex='-1' disabled='' >"
        html += "<img aria-hidden='true' src='/resources/images/checkbox_null.svg' alt='' height='16' width='16'></img>";
        html += " " + curElem.value.label + " <i>(" + curElem.value.nombre + ")</i>";
      }
      html += "</span>";
    }
    var isMoreTermeOpenChild = $.inArray("link_" + this.key + "__" + nomGroup, openedFacetteChild) > -1;
    var isOpenChild = $.inArray(curElem.key + "__" + nomGroup, openedFacetteLink) > -1;
    if (curElem.value.enfants) {
      html += "<button tabindex='0' type='button' aria-describedby='" + curElem.key + "__" + nomGroup + "' class='openClose-options expanded";
      if (isOpenChild) {
        html += " opened' aria-expanded='true'><span class='hidden-element'>Déplier</span></button>";
      } else {
        html += "' aria-expanded='false'><span class='hidden-element'>Replier</span></button>";
      }
      html += "<ul aria-label=\"" + curElem.value.label + "\">";
      var index = 0;
      $.each(curElem.value.enfants, function(keyEnfant, valueEnfant) {
        if (valueEnfant.nombre > 0) {
          index++;
          var classToAdd = index > 10 && !isMoreTermeOpenChild ? 'option-cachee' : '';
          if (!isOpenChild) {
            classToAdd += ' list-option-cachee';
          }
          html += "<li class='" + classToAdd + "'>";
          if (valueEnfant.cochee == false) {
            html += "<span id=\"" + keyEnfant + "__" + curElem.key + "__" + nomGroup + "\" class='option-enfant' ";
            html += " tabindex='0' aria-pressed='false' role='button'>";
            html += "<img aria-hidden='true' src='/resources/images/checkbox_empty.svg' alt='' height='16' width='16'></img>";
            html += "<i> " + valueEnfant.label + " (" + valueEnfant.nombre + ")</i>";
            html += "</span>";
          } else {
            html += "<span id=\"" + keyEnfant + "__" + curElem.key + "__" + nomGroup + "\" class='option-enfant' ";
            html += " tabindex='0' aria-pressed='true' role='button'>";
            html += "<img aria-hidden='true' src='/resources/images/checkbox_check.svg' alt='' height='16' width='16'></img>";
            html += "<b> " + valueEnfant.label + " <i>(" + valueEnfant.nombre + ")</i></b>";
            html += "</span>";
          }
          html += "</li>";

        }
      });
      html += "</ul>";
      if (index > 10) {
        var classToAddLink = isMoreTermeOpenChild ? 'opened' : 'closed';
        if (!isOpenChild) {
          classToAddLink += ' list-option-cachee';
        }
        html += "<a href='#' role='button' class='see-more-link more-link-child " + classToAddLink + "' id='link_" + curElem.key + "__" + nomGroup + "'>Afficher plus de termes</a>";

      }

    }
    html += "</li>";
    $(ul).append(html);
  });

  if (indexFacette > 10) {
    $("#link_" + nomGroup).show();
  } else {
    $("#link_" + nomGroup).hide();
  }
}

function launchAjaxRequest(url, urlAjax, dataToSend, contentId, type, forceSurchargeFacette, callbackAjax) {
  var request = {
    id: contentId,
    data: dataToSend,
    time: Date.now()
  };
  url = encodeURI(url);
  if (!isRequestAlreadyLaunch(request)) {
    requestWaiting.push(request);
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
      dataType: 'json',
      success: function(result, statut) {
        requestWaiting.splice(getIndexRequest(request), 1);
        if (lastRequestLoad == null || lastRequestLoad.time < request.time) {
          lastRequestLoad = request;
          history.pushState(null, '', url + '?' + dataToSend + '#' + contentId);
          if (result.content) {
            $('#main_' + contentId).replaceWith(result.content);
            if (forceSurchargeFacette) {
              var listeFacette = result.formData.mapFacets;
              $.each(listeFacette, function(key, value) {
                if (value.typeField == 'check') {
                  $("#" + key).find('.filter-autocomplete').each(function() {
                    // Fix pour l'actualisation conjointe des facettes du fonds BOCC.
                    if(myFacetteNotReload==null || myFacetteNotReload.attr('data-name')!==$(this).attr('data-name') || 'facetteDepartment' == myFacetteNotReload.attr('data-name') || 'facetteIdcc' == myFacetteNotReload.attr('data-name') || 'juridiction' == myFacetteNotReload.attr('data-name')){
                      $(this).find('.filter-autocomplete-content').empty();
                          $(this).attr('data-autocomplete', value.jsonFormat)
                          instantiateFilterAutocomplete($(this));
                    }
                  });
                }
                else if (value.typeField == 'inputPdcArbo') {
                      var $pdcSearchArbo = $("#" + key);
                      var isPdcSearchArbo = $pdcSearchArbo.length?true:false;
                        if(isPdcSearchArbo){
                            $(this).val(value.values.label);
                        }
                    }
              });

              var $form = $("#form_" + contentId);
              $form.find("input[name='init']").remove();

            }

            $("#nbResults_" + contentId).text(result.nbResult);
            if ($("#default_" + contentId).val() == result.nbResult) {
              $("#filtre_" + contentId).hide();
              $("#filtre_" + contentId).attr('aria-hidden','true');
            } else {
              $("#filtre_" + contentId).show();
              $("#filtre_" + contentId).attr('aria-hidden','false');
            }

            addEventListCode();
          } else {
            $('#main_' + contentId).replaceWith('<p>Erreur de chargement</p>');
          }
          if (type == 'onglet') {
            $("#label_" + contentId).off("click");
            $("#label_" + contentId).off("touch");
            $("#label_" + contentId).on('click touch', function() {
              history.pushState(null, '', url + '?' + dataToSend + '#' + contentId);
            })
          }

          $('.download-link-secure').each(function() {
          $(this).on('click touch keypress', {
            id: $(this).data('textid')
          }, captchaLink);
        });
        }
        updateSearchLive();
        myFacetteNotReload=null;
        if (callbackAjax) {
          callbackAjax();
        }
        managePageTitle();
        initLinkSeeAllArticles();
        if (type === 'lien' || type === 'facette') {
          initPagerLinks();
        }
      },
      error: function() {
        requestWaiting.splice(getIndexRequest(request), 1);
      }
    });
  }

}

function changeFilter(id, idSelect) {
  $('#page_' + id).val(1);

  var callbackAjax = function() {
    focusTarget('#' + idSelect);
  };
  if ($('#form_' + id).hasClass('form-liste')) {
    facetteSoumission("/liste", callbackAjax);
  } else {
    facetteSoumission("/search", callbackAjax);
  }

}

function chargeComparaison(event) {
  $('#modaleComparaisonContenu').html('<div class="loader"></div>');
  chargeComparaisonGenerale('rien', $(this).data('article'));
}

function chargeComparaisonGenerale(gauche, droite) {
  gauche= sanitizeAlpha(gauche).replace(/\.\;/g,'');
  droite= sanitizeAlpha(droite).replace(/\.\;/g,'');
  var donnees = { 	articleGauche : encodeURIComponent(gauche),
            articleDroite : encodeURIComponent(droite)};
  $.ajax({
    beforeSend: function(request) {
      var token = $("meta[name='_csrf']").attr("content");
      var header = $("meta[name='_csrf_header']").attr("content");
      request.setRequestHeader(header, token);
    },
    headers: {
      Accept: "text/html, application/xhtml+xml",
      "Content-Type": "text/html, application/xhtml+xml"
    },
    url: '/articleComparaison',
    type: 'GET',
    data: donnees,
    dataType: 'html',
    success: function(result, statut) {
      $('#modaleComparaisonContenu').html(result);
      trapFocus($('#modaleComparaisonContenu'));
    },
    error: function(jqXHR, textStatus, errorThrown) {
      $('#' + idContent).replaceWith(
        "<div id='" + idContent + "'>Erreur de chargement</div>");
    }
  });
}

function loadRevision(event) {
  if (a11yClick(event)) {
    var myId = event.data.id;
    var url = "/articleRevision";
    var idContent = "";

    var idSplit = myId.split("-");
    var i;
  var href = window.location.href;
  if (href.includes("article_lc") || href.includes("article_jo")) {
      var isInContext = false;
  } else {
      var isInContext = true;
  }
    for (i = 0; i < idSplit.length - 1; i++) {
      idContent += idSplit[i] + "-";
    }
    idContent += "content";

    var dataToSend ={ 	articleCid : encodeURIComponent(sanitizeAlpha(event.data.articleCid)),
              articleId : encodeURIComponent(sanitizeAlpha(event.data.articleId)),
              texteCid : encodeURIComponent(sanitizeAlpha(event.data.texteCid)),
              num : event.data.num === undefined ? '' : encodeURIComponent(event.data.num),
              dateConsult : encodeURIComponent(event.data.date),
              idComplement : encodeURIComponent(event.data.complement),
              abrogated : encodeURIComponent(event.data.abrogated),
              isInContext : isInContext};


    if ("CODE" === event.data.fond) {
      dataToSend["loadAll"]= "true";
    }

    if ("LODA" === event.data.fond) {
          dataToSend["loadAll"]= "true";
        }

    ajaxRequestReloadContent(idContent, url, dataToSend);
    $("#" + myId)
      .off("click keypress touch", loadRevision);
  }
}

function loadLien(event) {
  if (a11yClick(event)) {
    var myId = event.data.id;
    var url = "/articleLiens";
    var idContent = "";

    var idSplit = myId.split("-");
    var i;
    for (i = 0; i < idSplit.length - 1; i++) {
      idContent += idSplit[i] + "-";
    }

    var dataToSend = { 	articleId : encodeURIComponent(sanitizeAlpha(event.data.articleId)) ,
              dateConsult : encodeURIComponent(event.data.date),
              idButton : encodeURIComponent(myId)};

    idContent += "content";
    ajaxRequestReloadContent(idContent, url, dataToSend);
    $("#" + myId)
      .off("click keypress touch", loadLien);
  }
}

function loadLienServicePublic(event) {
  if (a11yClick(event)) {
    var myId = event.data.id;
    var url = "/articleLiensServicePublic";
    var idContent = "";

    var idSplit = myId.split("-");
    var i;
    for (i = 0; i < idSplit.length - 1; i++) {
      idContent += idSplit[i] + "-";
    }

    var dataToSend ={ 	idButtonSP : encodeURIComponent(myId),
                        articleId : event.data.articleId === undefined ? '' : encodeURIComponent(sanitizeAlpha(event.data.articleId)),
                        articleCid : event.data.articleCid === undefined ? '' : encodeURIComponent(sanitizeAlpha(event.data.articleCid)),
                        texteCid : encodeURIComponent(sanitizeAlpha(event.data.texteCid)),
                        dateConsult : encodeURIComponent(event.data.date),
                        fond : encodeURIComponent(event.data.fond),
                        context : encodeURIComponent(event.data.context)
                        };

    idContent += "content";
    ajaxRequestReloadContent(idContent, url, dataToSend);
    $("#" + myId)
      .off("click keypress touch", loadLien);
  }
}

function ajaxRequestReloadContent(idContent, urlAjax, dataToSend) {
  $.ajax({
    beforeSend: function(request) {
        var token = $("meta[name='_csrf']").attr("content");
        var header = $("meta[name='_csrf_header']").attr("content");
        request.setRequestHeader(header, token);
      },
      headers: {
        Accept: "text/html, application/xhtml+xml",
        "Content-Type": "text/html, application/xhtml+xml"
      },
    url: urlAjax,
    type: 'GET',
    data: dataToSend,
    dataType: 'html',
    success: function(result, statut) {
      var idParent = $('#' + idContent).parent().attr("id");
      $('#' + idContent).replaceWith(result);

      openDefaultSection(idParent);
    },
    error: function(jqXHR, textStatus, errorThrown) {
      $('#' + idContent).replaceWith("<div>Erreur de chargement</div>");
    }
  });
}

function ajaxRequestReloadContentArticle(idContent, urlAjax, dataToSend) {
  $.ajax({
    beforeSend: function(request) {
        var token = $("meta[name='_csrf']").attr("content");
        var header = $("meta[name='_csrf_header']").attr("content");
        request.setRequestHeader(header, token);
      },
      headers: {
        Accept: "text/html, application/xhtml+xml",
        "Content-Type": "text/html, application/xhtml+xml"
      },
    url: urlAjax,
    type: 'GET',
    data: dataToSend,
    dataType: 'html',
    success: function(result, statut) {

      if (result.indexOf('modal-content') >= 0) {
        $('.modal-dialog.chronolegi.timeline-modal').html(result);
        bindChronoDetailButtonOfParent($('.modal-dialog.chronolegi.timeline-modal'));
        bindNavDateChronoLinkOfParent($('.modal-dialog.chronolegi.timeline-modal'));
        openDefaultSection('modal-timeline');
        trapFocus($('.modal-dialog.chronolegi.timeline-modal'));
        $("#btnAfficheChronoArticle")
          .off("click keypress touch", loadChronolegiArticle);
        /*$('.accordion-timeline-item:not(.version-init)').on('click touch keypress', function() {
          if($(this).attr('data-is-detail-loaded') === 'false') {
              updateChronoLegiYearDetails($(this));
          }
        });*/
      } else {
        $('.modal-dialog.chronolegi.timeline-modal').find('.modal-body').html(result);
      }
    },
    error: function(jqXHR, textStatus, errorThrown) {
      $('.modal-dialog.chronolegi.timeline-modal').find('.modal-body').html("<div>Erreur de chargement</div>");
    }
  });
}

function activeMoreLink(event, $this) {
  if (a11yClick(event)) {
    var $listeLi = $this.prev().children('li');
    $listeLi.each(function(index) {
      if ($this.hasClass('closed')) {
        $(this).removeClass('option-cachee');
      } else {
        if (index >= 10) {
          $(this).addClass('option-cachee');
        }
      }
    });
    var myName = $this.attr("id");
    if ($this.hasClass('closed')) {
      $this.removeClass('closed');
      $this.addClass('opened');
      $this.html('Afficher moins de termes');
      openedFacetteChild.push(myName);
    } else {
      $this.removeClass('opened');
      $this.addClass('closed');
      $this.html('Afficher plus de termes');
      openedFacetteChild.splice($.inArray(myName, openedFacetteChild), 1);
    }
  }
  event.preventDefault();
}

function openCloseLink(event, $this) {
  if (a11yClick(event)) {
    var brotherName = $this.prev().attr("id");
    if ($this.hasClass('opened')) {
      $this.next().children().addClass('list-option-cachee');
      $this.next().next().addClass('list-option-cachee');
      $this.removeClass('opened');
      $this.attr('aria-expanded', 'false');
      openedFacetteLink.splice($.inArray(brotherName, openedFacetteLink), 1);
    } else {
      $this.next().children().removeClass('list-option-cachee');
      $this.next().next().removeClass('list-option-cachee');
      $this.addClass('opened');
      $this.attr('aria-expanded', 'true');
      openedFacetteLink.push(brotherName);
    }


  }
  event.preventDefault();
}

function navigationRevision(event) {
  if (a11yClick(event)) {
    navigationDate(event.data.date);
  }

}

function navigationDate(date) {

  if(isValidForm($('.wrapper-datepicker'))) {
    var path = window.location.pathname;
    var splitPath = path.split('/');
    var url = "";
    var regex = /^[0-9]{4}\-[0-9]{2}\-[0-9]{2}$/;
    var urlNav = $(".urlNavigation").val();
    var cidSection = "";

    if(path.includes('article_lc')){
      var urlNavArticle = splitPath;
      urlNav = ''; urlNavArticle[2] = 'article_lc';

      for (let i = 0; i < 4; i++) { urlNav += urlNavArticle[i] + '/'; }

    }else if(path.includes('article_jo')){
      var urlNavArticle = splitPath;
      urlNav = ''; urlNavArticle[2] = 'article_jo';

      for (let i = 0; i < 4; i++) { urlNav += urlNavArticle[i] + '/'; }

    }else if(path.includes('id')){
      if(!path.includes("/jorf/id")){
                var urlNavArticle = splitPath;
                urlNav = ''; urlNavArticle[2] = 'id';
                for (let i = 0; i < 4; i++) { urlNav += urlNavArticle[i] + '/'; }
      }
    }else{
      if (urlNav.indexOf('cidSection=') >= 0) {
        cidSection = getUrlParameter('cidSection',urlNav);
        urlNav = removeUrlParam('cidSection',urlNav);
      }
    }

    if (splitPath.length) {
      if (urlNav !== undefined && urlNav !== "null" && urlNav !== "") {
          url = urlNav;
        } else {
          if (!regex.test(splitPath[splitPath.length - 2])) {
            if (splitPath[splitPath.length - 1].indexOf('TEXT') >= 0 || splitPath[splitPath.length - 1].indexOf('SCT') >= 0) {
              for (var i = 0; i < splitPath.length; i++) {
                url += splitPath[i] + "/";
              }
            } else {
              for (var i = 0; i < splitPath.length - 1; i++) {
                url += splitPath[i] + "/";
              }
            }

          } else {
            for (var i = 0; i < splitPath.length - 2; i++) {
              url += splitPath[i] + "/";
            }
          }
        }


        var splitDate = date.split('/');
        url += splitDate[2] + "-" + splitDate[1] + "-" + splitDate[0];

        if (cidSection.length > 0) {
          url += '?cidSection='+cidSection;
        }
        window.location.href = url;
    }
  }
}

function openDefaultSection(idParent) {
  var $currentChrono = $('#' + idParent).find('.current-version-opened');

  $currentChrono.each(function() {
    $(this).parents('div.js-to_expand').each(function() {
      var id = $(this).attr('id');
      var $buttonOppened = $('*[data-controls="' + id + '"]');
      $buttonOppened.each(function() {
        if (!$(this).hasClass('is-opened')) {
          var event = jQuery.Event("click");
          event.jQuery = true;
          $(this).trigger(event);
        }

      });
    });

  });

  var $comparaisonArticleDetail = $('.lancerComparaisonBouton');

  $comparaisonArticleDetail.each(function() {
    $(this).on('click keypress touch', {
      id: $(this).attr('id'),
      article: $(this).data('article'),
      num: $(this).data('num')
    }, chargeComparaison);
  });

}

$(function() {
  $(".init-arg-aware").one("click keypress touch", function(event) {
    if (a11yClick(event)) {
      $(this).closest("form").append('<input type="hidden" name="init" value="true" />');
    }
  });

  if ($('#etatChoice').is(":visible")) {
    if ($('#etatChoice').is(':checked')) {
      clickParEtat();
    } else {
      clickParDate();
    }
  }


  var $liensMore = $('.see-more-link');

  $liensMore.each(function() {
    $(this).on('click keypress touch', function(event) {
      activeMoreLink(event, $(this));
    });
  });

  var $liensOpenClose = $('.openClose-options');

  $liensOpenClose.each(function() {
    $(this).on('click keypress touch', function(event) {
      openCloseLink(event, $(this));
    });
  });

  var $liensServicePublicArticles = $('.ajax-load-tab-liens-service-public');

  $liensServicePublicArticles.each(function() {
    $(this).on('click keypress touch', {
        id: $(this).attr('id'),
        articleId: $(this).data('articleid'),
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

  $('#label_lois').on('click touch', function() {
  var form = $('#form_lois');
    if(!isErrorTemplate(form)){
      $('#page_lois').val(1);
        addCheckValueToForm(form);
        var dataToSend = form.serialize();
        launchAjaxRequest("/search/lois", "/searchLois/ajax", dataToSend, "lois", "onglet", true);
    }

  });
  $('#label_all').on('click touch', function() {
    var form = $('#form_all');
    if(!isErrorTemplate(form)){
    $('#page_all').val(1);
      var dataToSend = form.serialize();
      launchAjaxRequest("/search/all", "/searchAll/ajax", dataToSend, "all", "onglet", false);
  }

  });

  $('#label_code').on('click touch', function() {
  var form = $('#form_code');
  if(!isErrorTemplate(form)){
      $('#page_code').val(1);
      addCheckValueToForm(form);
      var dataToSend = form.serialize();
      launchAjaxRequest("/search/code", "/searchCode/ajax", dataToSend, "code", "onglet", true);
  }
  });

  $('#label_kali').on('click touch', function() {
  var form = $('#form_kali');
  if(!isErrorTemplate(form)){
      $('#page_kali').val(1);
      var dataToSend = form.serialize();
      launchAjaxRequest("/search/kali", "/searchKali/ajax", dataToSend, "kali", "onglet", true);
  }
  });

  $('#label_constit').on('click touch', function() {
  var form = $('#form_constit');
  if(!isErrorTemplate(form)){
    $('#page_constit').val(1);
    var dataToSend = form.serialize();
    launchAjaxRequest("/search/constit", "/searchConstit/ajax", dataToSend, "constit", "onglet", false);
  }
  });

  $('#label_cetat').on('click touch', function() {
  var form = $('#form_cetat');
  if(!isErrorTemplate(form)){
    $('#page_cetat').val(1);
      addCheckValueToForm(form);
      var dataToSend = form.serialize();
      launchAjaxRequest("/search/cetat", "/searchCetat/ajax", dataToSend, "cetat", "onglet", true);
  }
  });

  $('#label_juri').on('click touch', function() {
  var form = $('#form_juri');
  if(!isErrorTemplate(form)){
      $('#page_juri').val(1);
      var dataToSend = form.serialize();
      launchAjaxRequest("/search/juri", "/searchJuri/ajax", dataToSend, "juri", "onglet", false);
  }
  });

  $('#label_jorf').on('click touch', function() {
  var form = $('#form_jorf');
  if(!isErrorTemplate(form)){
      $('#page_jorf').val(1);
      addCheckValueToForm(form);
      var dataToSend = form.serialize();
      launchAjaxRequest("/search/jorf", "/searchJorf/ajax", dataToSend, "jorf", "onglet", true);
  }
  });

  $('#label_cnil').on('click touch', function() {
  var form = $('#form_cnil');
  if(!isErrorTemplate(form)){
      $('#page_cnil').val(1);
      var dataToSend = form.serialize();
      launchAjaxRequest("/search/cnil", "/searchCnil/ajax", dataToSend, "cnil", "onglet", false);
  }
  });

  $('#label_jufi').on('click touch', function() {
    var form = $('#form_jufi');
    if(!isErrorTemplate(form)){
      $('#page_jufi').val(1);
        addCheckValueToForm(form);
        var dataToSend = form.serialize();
        launchAjaxRequest("/search/jufi", "/searchJufi/ajax", dataToSend, "jufi", "onglet", true);
    }
  });

  $(window).on('popstate', function() {
    if(firstLoad===false || isSafari===false){
      location.reload(true);
    }

    firstLoad=false;
  });

  $('.search-filter-criterion-submit .input-date, .search-filter-criterion-submit .input-single').on('keypress', function(event) {
    if (event.which == 13) {
    formFacetteSoumission(this);
    }
  });

  $('.search-chrono').on('click keypress touch', function(event) {
    if (a11yClick(event)) {
      navigationDate($('#datepicker').val());
    }
    if (event.keyCode !== 9) {
      event.preventDefault();
    }
  });

  $('.search-chrono-sticky').on('click keypress touch', function(event) {
    if (a11yClick(event)) {
      navigationDate($('#datepicker2').val());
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

  $('.input-date-chrono2').on('keypress', function(event) {
      if (event.which == 13) {
        navigationDate($('#datepicker2').val());
      }
    });

  $('.search-facet .search-filter-criterion-title .form-check-input').on('change', function(event) {
    if ($(this).is(':checked')) {

      formFacetteSoumission(this);
      }
    });

  $('.js-tablist__link.tabs__link*[aria-selected=true]').each(function() {
    var needClickFire = false;
    var id = $(this).attr('id');
    $('*[aria-labelledby=' + id + ']').each(function() {
      if ($(this).find('.loader').length > 0) {
        needClickFire = true;
      }
    })

    if (needClickFire) {
      $(this).trigger("click");
    }
  })

  $('#recherche-sommaire').on('click touch keypress', function(event) {
    if (a11yClick(event)) {
      rechercheSommaireCode();
      getResultCount();
    }
  });

  $('#small-search').on('keypress', function(event) {
    if (event.keyCode === 13) {
      rechercheSommaireCode();
      getResultCount();
    }
  });

  $('#seeAbrogatedSummary').on('click touch keypress', function(event) {
    if ($(document).find(".nbResult").text() != "") {
    getResultCount();
    }

  });

  $('#reset-link-sommaire').on('click touch keypress', function(event) {
    if (a11yClick(event)) {
      reinitSearchSommaire();
      $('.js-toggle-sommary').click();
      $('#small-search').val('');
    }
  });

  $('#recherche-noeud').on('click touch keypress', function(event) {
    if (a11yClick(event)) {
      rechercheNoeudCode();
      getResultCount();
    }
  });

  $('#small-search-noeud').on('keypress', function(event) {
    if (event.keyCode === 13) {
      rechercheNoeudCode();
      getResultCount();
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
  $('#btnAfficheChronoArticle').on('click touch keypress', loadChronolegiArticle);

  addEventListCode();

  if( $('.facette-auto-suggest').length){
    updateSuggestFacette(facetteSuggestion,facetteSuggestionGroup);
  }

  if( $('.facette-liste-auto-suggest').length){
    updateSuggestFacette(facetteSuggestion, facetteSuggestionGroup, "/liste");
  }

  $('#recherche-dossiers-legislatifs').on('click touch keypress', function(event) {
    if (a11yClick(event)) {
      rechercheListeDossiersLegislatifs();
    }
  });

  $('#small-search-dossiers-legislatifs').on('keypress', function(event) {
    if (event.keyCode === 13) {
      rechercheListeDossiersLegislatifs();
    }
  });

  $('#reset-link-dossiers-legislatifs').on('click touch keypress', function(event) {
    if (a11yClick(event)) {
      reinitRechercherListeDossiersLegislatifs();
      $('#small-search-dossiers-legislatifs').val('');
      $('#liste-dossiers-legislatifs').find('.js-expandmore-button').first().click();
    }
  });

  /*
    Objectif :
    Sur la page du sommaire du Journal Officiel (JO), ce bloc permet de décider
    vers quel texte scroller automatiquement lorsque l’utilisateur revient sur la page.

    Logique :
    1. Si la priorité est activée (data-priority="true" sur #anchor-to-go) et qu’une ancre (#...) est présente dans l’URL :
       → Alors on privilégie cette ancre pour scroller vers le texte concerné (cas d’un retour depuis une fiche JO).

    2. Sinon, si #anchor-to-go contient une valeur définie côté serveur :
       → On scrolle vers cette valeur, sauf si l’URL contient une autre ancre différente (on la privilégie).

    3. Enfin, si aucune priorité n’est définie mais que l’URL contient une ancre :
       → On scrolle directement vers cette ancre.

    Cela permet à l’utilisateur de revenir automatiquement au bon endroit dans la page,
    que ce soit après un clic ou après un retour arrière.
  */
  const priority = !!document.querySelector('#anchor-to-go[data-priority="true"]');
  if (priority && window.location.hash) {
    goToAnchor(window.location.hash.substr(1));
  } else if ($('#anchor-to-go').length && $('#anchor-to-go').val() !== '') {
     let hash = window.location.hash.substr(1);
     (hash && hash !== $('#anchor-to-go').val()) ? goToAnchor(hash) : goToAnchor($('#anchor-to-go').val());
  } else if (window.location.hash) {
    goToAnchor(window.location.hash.substr(1));
  }

  $( window ).scroll( function(){
    isScroll=true;
  });

  $('#numLoiDef').on('keypress',function(event){
    if (a11yClick(event)) {
    formFacetteSoumission(this);
  }
  });

  $('.is-opened-desktop').each(function() {
    if(!isDeviceMobile()) {
      var id = $(this).get(0).id;
      $('#'+id).attr('data-hidden', 'false');
      $('#label_'+id).attr('aria-expanded', 'true');
    }
  });

  $('button.js-simple-tooltip').on('click touch',function(event){
    event.preventDefault();
  });

  // Si on souhaite utiliser le plugin datatable pour afficher des tableaux paginés/recherchables décommenter cette ligne
  //$('.DOLE-echeancier-table').DataTable();

});

function pliDepliSommaireNoeud(id) {
  var $this = $('#' + id),
  $titre = $this.text(),
  $textOn = $this.attr('data-on'),
  $textOff = $this.attr('data-off');

  if ($titre == $textOn) {
    $this.attr('aria-expanded', 'false');
    $this.attr('aria-pressed', 'false');
    $('.cacher-noeud').hide();
    $('.cacher-noeud .articles-code').children('.abrogated').hide();
    $this.addClass("closed");
    $this.removeClass("opened");
    $('.scroll-sommaire').css('max-height', '');
    $('.scroll-sommaire').css('overflow-y', '');
    $('.decalScrollBar').css('margin-left', '');
    if (!$("[name='seeAbrogated']").is(':checked')){
      $("a.articleLink.abrogated").show();
    } else {
      $("a.articleLink.abrogated").hide();
    }
    $this.text($textOff);
  } else {
    $this.attr('aria-expanded', 'true');
    $this.attr('aria-pressed', 'true');
    if (!$("[name='seeAbrogated']").is(':checked')){
      $(".cacher-noeud[data-sa='false'], .cacher-noeud:not(.abrogated)").show();
//			$(".cacher-noeud[data-sa='true'], .cacher-noeud.abrogated").hide();
//			$('.cacher-noeud .articles-code').children("[data-sa='true'], .abrogated").hide();
      $(".cacher-noeud[data-sa='true'], .cacher-noeud.abrogated").show();
      $('.cacher-noeud .articles-code').children("[data-sa='true'], .abrogated").show();
    } else {
      $('.cacher-noeud').show();
//			$('.cacher-noeud .articles-code').children("[data-sa='true'], .abrogated").show();
      $(".cacher-noeud[data-sa='true'], .cacher-noeud.abrogated").hide();
      // scénario contenu sommaire déjà construit mais replié avec checkbox 'afficher abrogé' coché et on lance l'ouverture du sommaire :
      var elemId =$("input[type='checkbox'][name='seeAbrogated']").data('id');
            if(window.location.href.includes("conv_coll")){
                showHideAbrogatedKali($("input[type='checkbox'][name='seeAbrogated']").is(':checked'), elemId);
            }else{
                showHideAbrogated($("input[type='checkbox'][name='seeAbrogated']").is(':checked'), elemId);
            }
    }
    $this.addClass("opened");
    $this.removeClass("closed");

    $('.scroll-sommaire').css('max-height', '300px');
    $('.scroll-sommaire').css('overflow-y', 'auto');
    $('.decalScrollBar').css('margin-left', '15px');
    $this.text($textOn);
  }

  updateSeeAbrogated();
}

function pliDepliSommaireNoeudLodaJorf(id) {
  var $this = $('#' + id),
  $titre = $this.text(),
  $textOn = $this.attr('data-on'),
  $textOff = $this.attr('data-off');

  if ($titre == $textOn) {
    $this.attr('aria-expanded', 'false');
    $('.cacher-noeud').show();
    if ($("[name='seeAbrogated']").is(':checked')){
      $("[data-sa='true']").hide();
      }
    $(".cacher-noeud[data-sa='false'], .cacher-noeud:not(.abrogated)").hide();
    $this.addClass("closed");
    $this.removeClass("opened");
    $('.scroll-sommaire').css('max-height', '150px');
    $('.scroll-sommaire').css('overflow-y', 'auto');
    $('.decalScrollBar').css('margin-left', '15px');
    $this.text($textOff);
  } else {
    $this.attr('aria-expanded', 'true');
    if (!$("[name='seeAbrogated']").is(':checked')){
      $(".cacher-noeud[data-sa='false'], .cacher-noeud:not(.abrogated)").show();
      $(".cacher-noeud[data-sa='true'], .cacher-noeud.abrogated").show();
      $('.cacher-noeud .articles-code').children("[data-sa='true'], .abrogated").show();
    } else {
      $('.cacher-noeud').show();
      $(".cacher-noeud[data-sa='true'], .cacher-noeud.abrogated").hide();
    }
    $this.addClass("opened");
    $this.removeClass("closed");

    $('.scroll-sommaire').css('max-height', '300px');
    $('.scroll-sommaire').css('overflow-y', 'auto');
    $('.decalScrollBar').css('margin-left', '15px');
    $this.text($textOn);
  }

  updateSeeAbrogated();
}

function isSommaireExists() {
  return $('#navigationSommaire').length === 1 ? true:false;
}

function isSommaireDeplie() {
  var $sommaire = $('#navigationSommaire');
  return $sommaire.text() === $sommaire.attr('data-on');
}

function isRequestAlreadyLaunch(request) {
  if (getIndexRequest(request) < 0) {
    return false;
  } else {
    return true;
  }
}

function getIndexRequest(request) {
  var index = -1;
  $.each(requestWaiting, function(i, item) {
    if (item.id === request.id && item.data === request.data) {
      index = i;
      return;
    }
  });
  return index;
}

function rechercheSommaireCode() {
  //Récupération de la valeur à recherché en supprimant les caractères spéciaux
  var search = removeSpecialCar($('#small-search').val());


  var principalList = $('#liste-sommaire');

  //Reinitialisation de la recherche précédente
  reinitSearchSommaire();

  //On vérifie si la recherche n'est pas vide
  if (search != null && $.trim(search) !== '') {

  //Si recherche dans tout le code
  if($('#searchInAllCode').is(':checked')){
    redirectSearchCode($('#small-search').val());
  }else if($('#searchInAllKali').is(':checked')){
    redirectSearchKali($('#small-search').val());
  }else{

    var splitPath  = window.location.href;
    if(splitPath.includes('article_lc')) {

      principalList = $('#liste-sommaire-noeud');

        //Recherche dans l'article
        $('article.list-article-consommation').each(function() {
          searchNodeArticle($(this).children('div'), search);
        });

    }else{

      //Appel de la recherche pour chacun de mes noeuds
        principalList.children('li').each(function() {
          searchNode($(this), search);
        });

        if(!splitPath.includes('conv_coll') && !splitPath.includes('codes/texte_lc')) {
          //Recherche dans les articles
          principalList.children('li').each(function() {
            searchNodeArticle($(this), search);
          });
        }
    }
    //Ouverture du sommaire si il est replier
    if (typeof $('#navigationSommaire').attr('class') !== typeof undefined && $('#navigationSommaire').attr('class').includes('closed')) {
      $('#navigationSommaire').trigger("click");
    };
      //Recherche dans le sommaire lorsque sommaire totalement déroulé
    markRecursif(null);
  }

  }
    $("html, body").animate({
              scrollTop: principalList.offset().top
            }, 800);
      $('#recherche-sommaire').focus();
}

function getResultCount() {

  var principalList = $('#liste-sommaire,#liste-sommaire-noeud,#liste-article-noeud');
  var nbHighlight = principalList.find('mark');
  var liste = [];
  if($("#seeAbrogatedSummary").is(":checked")) {
    showNbHighlight(nbHighlight.length)
  } else {
    nbHighlight.each(function(){
      if(!$(this).parent().hasClass('abrogated')) {
        liste.push($(this));
      }
    });
    showNbHighlight(liste.length)
  }

}

function showNbHighlight(nbHighlight) {
  var htmlNbResult = $(document).find(".nbResult");
  if (nbHighlight == 0) {
    htmlNbResult.text("Aucun résultat trouvé");
  }
  else if (nbHighlight == 1) {
    htmlNbResult.text("1 résultat trouvé");
  } else {
    htmlNbResult.text(nbHighlight + " résultats trouvés");
  };
}

function searchNode(node, search) {
  var find = false;
  node.children('.js-child').each(function() {
    $(this).children('li').each(function() {
      //Recherche dans les noeuds enfants avec mise à jour du find pour savoir si je dois être ouvert
      find = searchNode($(this), search) || find ;
    });
    $(this).children('ul.js-child').each(function() {
      $(this).children('li').each(function() {
        //Recherche dans les noeuds enfants avec mise à jour du find pour savoir si je dois être ouvert
        find = searchNode($(this), search) || find ;
      });
    });
  });

  //Recherche dans mon noeud
  var elem = node.children('a').first();
  if (elem.html() != null){
    find = highLight(elem, search) || find;
  }
  if(elem.html() == null){
    elem = node.children('span').children('a').first();
    find = highLight(elem, search) || find;
  }
  if(elem.html() == null){
    node.children('li').each(function() {
    var find1 = false;
    find1 = highLight($(this).children('a').last(), search) || find1;
    pliDepliNoeud($(this), find1);
    var currrentNode = $(this);
    $(this).children('ul.js-child').each(function() {
      $(this).children('li').each(function() {
      var find2 = false;
      find2 = highLight($(this).children('a').last(), search) || find2;
      pliDepliNoeud($(currrentNode), find2);
      if(find2 == true) {
        pliDepliNoeud($(currrentNode), true);
      }
    });
    });
  });
  }

//  find = highLight(elem, search) || find;

  //Recherche dans le noeud selectionné
  var titleSelect = node.children('a.section-non-selectionne').first();

  find = highLight(titleSelect, search) || find;

  //Recherche dans la liste des articles d'un noeud
  node.children('.js-child').first().children('p.articles-code').first().children('a').each(function() {
    find = highLight($(this), search) || find;
  });

  //Récupération de mon bouton associé
  var myButton = node.children('button').first();

  //Ouverture ou fermeture de la section en fonction de si le terme à été trouvé chez moi
  // Ou chez un de mes enfants
  if (find) {
    node.addClass('opened');
    myButton.addClass('opened');
    myButton.attr('aria-expanded', 'true');
  } else {
    node.removeClass('opened');
    myButton.removeClass('opened');
    myButton.attr('aria-expanded', 'false');
  }
  return find;
}

  function pliDepliNoeud(node, find) {
  var myButton = node.children('button').first();
  if (find) {
    node.addClass('opened');
    myButton.addClass('opened');
    myButton.attr('aria-expanded', 'true');
  } else {
    node.removeClass('opened');
    myButton.removeClass('opened');
    myButton.attr('aria-expanded', 'false');
  }
  }

function searchNodeArticle(node, search) {
  var find = false;
  node.children('.js-child').each(function() {
    //Recherche dans les noeuds enfants avec mise à jour du find pour savoir si je dois être ouvert
    $(this).children('li, div').each(function() {
      find = searchNodeArticle($(this), search) || find ;
    });

    $(this).children('ul.js-child, article.js-child').each(function() {
      $(this).children('li, div').each(function() {
        //Recherche dans les noeuds enfants avec mise à jour du find pour savoir si je dois être ouvert
        find = searchNodeArticle($(this), search) || find ;
      });
    });
  });

  //Recherche dans le titre de l'article
  var elem = node.children('h3').first();
  find = highLight(elem, search) || find;
  //Recherche dans le contenu de l'article
  var titleSelect = node.children('div.content').first();
  find = highLight(titleSelect, search) || find;

  //Récupération de mon bouton associé
  var myButton = node.children('button').first();

  //Ouverture ou fermeture de la section en fonction de si le terme à été trouvé chez moi
  // Ou chez un de mes enfants
  if (find) {
    node.addClass('opened');
    myButton.addClass('opened');
    myButton.attr('aria-expanded', 'true');
  } else {
    node.removeClass('opened');
    node.addClass('hidden-section');
    myButton.removeClass('opened');
    myButton.attr('aria-expanded', 'false');
  }
  return find;
}

function rechercheListeDossiersLegislatifs() {
  // Récupération de la valeur à recherché en supprimant les caractères spéciaux
  var search = removeSpecialCar($('#small-search-dossiers-legislatifs').val());

  var principalList = $('#liste-dossiers-legislatifs');

  // Reinitialisation de la recherche précédente
  reinitRechercherListeDossiersLegislatifs();

  // On vérifie si la recherche n'est pas vide
  if (search != null && $.trim(search) !== '') {
    //Appel de la recherche pour chacun de mes noeuds
    principalList.children('.expandmore__to_expand').each(function() {
      searchDossiersLegislatifsNode($(this), search);
    });
  }
}

function searchDossiersLegislatifsNode(node, search) {
  var find = false;

  node.find('.dossier-legislatif-item-link a').each(function() {
    find = highLight($(this), search) || find;
  })

  if (find) {
    var $button = node.children('.js-expandmore').children('.js-expandmore-button');
    if ($button.attr('aria-expanded') === 'false') {
      $button.click();
    }
  }

  return find;
}

function reinitRechercherListeDossiersLegislatifs() {
  var principalList = $('#liste-dossiers-legislatifs');

  //Suppression des mark dans le html
  principalList.find('mark').each(function() {
    $(this).replaceWith($(this).html());
  });

  principalList.find('.js-expandmore-button').each(function() {
    if ($(this).attr('aria-expanded') === 'true') {
      $(this).click();
    }
  })
}

function removeSpecialCar(s) {

  //Map de correspondance pour transformer les textes
  var map = [
    ["[àáâãäå]", "a"],
    ["ç", "c"],
    ["[èéêë]", "e"],
    ["[ìíîï]", "i"],
    ["ñ", "n"],
    ["[òóôõö]", "o"],
    ["[ùúûü]", "u"],
    ["[ýÿ]", "y"]
  ];

  //Transformation de ma string
  for (var i = 0; i < map.length; ++i) {
    s = s.replace(new RegExp(map[i][0], "gi"), function(match) {
      if (match.toUpperCase() === match) {
        return map[i][1].toUpperCase();
      } else {
        return map[i][1];
      }
    });
  }
  return s;
}

function reinitSearchSommaire() {

  //décocher checkbox "Surligner les termes recherchés"
  if ( $('#seeHighlightConsult').is(':checked') ) {
    $("#seeHighlightConsult").attr("checked", false);
  }

  var principalList = $('#liste-sommaire');

  //Suppression des mark dans le html
  principalList.find('mark').each(function() {
    $(this).replaceWith($(this).html());
  });

  //Suppression des mark dans le html pour /loda
  $('#conteneurSommaire #liste-sommaire-noeud').find('mark').each(function() {
    $(this).replaceWith($(this).html());
  });

  principalList.find('li').each(function() {
    //Réinitialisation de l'état d'ouverture de mes enfants
      reInitExpanded($(this), true, true);

  });

  //Réinitialisation de l'état d'ouverture de mes enfants pour /loda
  $('#conteneurSommaire #liste-sommaire-noeud').find('li').each(function() {
    reInitExpanded($(this), false, true);
  });
  //Réinit état des noeuds du sommaire comme à l'ouverture de la page de consultation
  $('#conteneurSommaire #liste-sommaire-noeud').find('li.montrer-noeud').each(function() {
    reInitExpanded($(this), true, false);
  });

  //Suppression des mark dans les articles
  principalList.find('mark').each(function() {
    $(this).replaceWith($(this).html());
  });

  //reinitialisation de l'ouverture des noeuds et articles de la consultation
  principalList.children('li, div').each(function() {
    reInitExpandedArticle($(this), true);
  });

  //reinitialisation pour page article unitaire loda
  var path  = window.location.href;
  if(path.includes('article_lc')) {
  $('.list-article-consommation').find('mark').each(function() {
    $(this).replaceWith($(this).html());
  });
  $('.list-article-consommation').children('li, div').each(function() {
      reInitExpandedArticle($(this), true);
  });
  }

  //Si le sommaire est déplier on le replie
  if ($('#navigationSommaire').attr('aria-expanded') === "true") {
    $('#navigationSommaire').trigger("click");
  }
}

function reInitExpanded(node, expanded, forceChildrenSameState) {

  var expandedChildren = false;
  node.children('.js-child').each(function() {
    $(this).children('li').each(function() {
      //On réinitialise l'ouverture/fermeture des enfants avec mise a jour de ma fermeture/ouverture
      //si un enfant force l'ouverture
    expandedChildren = reInitExpanded($(this), (expanded && forceChildrenSameState), forceChildrenSameState) || expandedChildren;
    });
  });
  expanded = expanded || expandedChildren;
  //récupération du bouton associé
  var myButton = node.children('button').first();

  //Ouverture ou fermeture en fonction de l'état de mon enfant et de ce qui m'est demandé
  if (expanded) {
    node.addClass('opened');
    myButton.addClass('opened');
    myButton.attr('aria-expanded', 'true');
  } else {
    node.removeClass('opened');
    myButton.removeClass('opened');
    myButton.attr('aria-expanded', 'false');
  }

  //Si je suis le noeud courant je force le fait de rester ouvert à mes parents
  if (node.attr('id') === 'listeSectionCourante') {
    expanded = true;
  }

  return expanded;
}

function reInitExpandedArticle(node, expanded) {

  node.children('.js-child').each(function() {
    $(this).children('li, div').each(function() {
      //On réinitialise l'ouverture/fermeture des enfants
      expanded = reInitExpandedArticle($(this), true);
    });
  });

  //récupération du bouton associé
  var myButton = node.children('button').first();

  //si je suis le noeud courant je force la fermeture des liens d'articles
  if(node.attr('id') === 'listeSectionCourante') {
    $('div.js-child').children('ul').each(function() {
      $(this).addClass('hidden-section');
    });
  }

  //Ouverture ou fermeture en fonction de l'état de ce qui m'est demandé
  if (expanded) {
    node.addClass('opened');
    myButton.addClass('opened');
    myButton.attr('aria-expanded', 'true');
    node.removeClass('hidden-section');
  } else {
    node.removeClass('opened');
    myButton.removeClass('opened');
    myButton.attr('aria-expanded', 'false');
  }

  return expanded;
}

function rechercheNoeudCode() {


  var search = removeSpecialCar($('#small-search-noeud').val());
  var principalList = $('#liste-sommaire-noeud');

  var listArticle = $('#liste-article-noeud');

  //Reinitialisation de la recherche sur un noeud
  reinitSearchNoeud();

  //On vérifie que la recherche n'est pas vide
  if (search != null && $.trim(search) !== '') {

  //Si recherche dans tout le code
  if($('#searchInAllCode').is(':checked')){
    redirectSearchCode($('#small-search-noeud').val());
  }else if($('#searchInAllKali').is(':checked')){
    redirectSearchKali($('#small-search-noeud').val());
  }else{

      var splitPath  = window.location.href;
    if(splitPath.includes('article_lc') || splitPath.includes('article_jo') || (splitPath.includes('loda') && splitPath.includes('id')) ) {

      listArticle = $('article.list-article-consommation');

        //Recherche dans l'article
      listArticle.each(function() {
          searchNodeArticle($(this).children('div'), search);
        });

    }else if(splitPath.includes('jorf') && splitPath.includes('id')) {

      listArticle = $('article.list-article-consommation');

        //Recherche dans l'article
      $('article').each(function() {
          searchNodeArticle($(this).children('div'), search);
        });

    }else{
        //Recherche dans les articles
      listArticle.children('li').each(function() {
        searchNodeArticle($(this), search);
      });
    }
    //Ouverture du sommaire si il est replier
      if ($('#navigationSommaire').attr('class').includes('closed')) {
      $('#navigationSommaire').trigger("click");
    }
      //Recherche dans le sommaire lorsque sommaire totalement déroulé
    markRecursif('-noeud');
  }

    $("html, body").animate({
        scrollTop: listArticle.offset().top
      }, 800, function(){$("#recherche-noeud").focus();});

  }

}

function markRecursif(noeud) {

  if($('#navigationSommaire').attr('aria-expanded') === "true"){
    var splitPath  = window.location.href;

    // if: pour rechercheNoeudCode()
    if(noeud != null){
      $('#conteneurSommaire #liste-sommaire-noeud').children('li').each(function() {
      searchNode($(this), removeSpecialCar($('#small-search-noeud').val()));
      });

    // else: pour rechercheSommaireCode()
    }else {
      if(splitPath.includes('loda/article_lc') ) {
        $('#conteneurSommaire #liste-sommaire-noeud').children('li').each(function() {
        searchNode($(this), removeSpecialCar($('#small-search').val()));
        });
      }else {
      $('#conteneurSommaire #liste-sommaire-noeud').each(function() {
        searchNode($(this), removeSpecialCar($('#small-search').val()));
      });
      }
    }

  }else {
    setTimeout(function(){ markRecursif(noeud);	}, 300);
  }

}

function reinitSearchNoeud() {

  //décocher checkbox "Surligner les termes recherchés"
  if ( $('#seeHighlightConsult').is(':checked') ) {
    $("#seeHighlightConsult").attr("checked", false);
  }

  var principalList = $('#liste-sommaire-noeud');
  var splitPath  = window.location.href;
  var sectionCourante = $('#listeSectionCourante');

  //Suppression des mark dans le sommaire
  principalList.find('mark').each(function() {
    $(this).replaceWith($(this).html());
  });

  //[pour /article_jo]
  if(splitPath.includes('/article_jo')) {
  //Suppression des mark dans le sommaire
  $('#conteneurSommaire #liste-sommaire-noeud').find('mark').each(function() {
    $(this).replaceWith($(this).html());
  });
  //reinitialisation de l'ouverture des noeuds du sommaire
  $('#conteneurSommaire #liste-sommaire-noeud').children('li').each(function() {
    reInitExpanded($(this), false, true);
  });
  }

  //reinitialisation de l'ouverture des noeuds du sommaire
  principalList.children('li').each(function() {
    reInitExpanded($(this), false, true);
  });

  //if : dans le cas où on se trouve dans un article unitaire
  if( splitPath.includes('article_lc') || splitPath.includes('article_jo') ||
      (splitPath.includes('loda')  && splitPath.includes('id')) ||
      (splitPath.includes('jorf')  && splitPath.includes('id')) ) {
    //Suppression des mark de l'article
    var listArticle = $('.list-article-consommation');
    listArticle.find('mark').each(function() {
      $(this).replaceWith($(this).html());
    });

    //reinitialisation de l'ouverture des noeuds et article de la consultation
    listArticle.each(function() {
      reInitExpandedArticle($(this), true);
    });

    //Suppression des mark des summary preface
    $('.summary-preface').find('mark').each(function() {
      $(this).replaceWith($(this).html());
    });

    //Suppression des mark des Titres
    $('h2').find('mark').each(function() {
    $(this).replaceWith($(this).html());
    });

    principalList.children('li, div').each(function() {
    reInitExpandedArticle($(this), true);
    });

    //fermeture de la section courante si elle est ouverte
    if (sectionCourante.attr('class') === "item-current opened") {
      sectionCourante.removeClass('opened');
    }
  }else {
    //Suppression des mark dans les articles
    var listArticle = $('#liste-article-noeud');
    listArticle.find('mark').each(function() {
      $(this).replaceWith($(this).html());
    });

  }
    //reinitialisation de l'ouverture des noeuds et articles de la consultation
    listArticle.children('li, div').each(function() {
      reInitExpandedArticle($(this), true);
    });

  //Si le sommaire est déplier on le replie
  if ($('#navigationSommaire').attr('aria-expanded') === "true") {
    $('#navigationSommaire').trigger("click");
  }

}

function highLight(elem, search) {
  var find = false;

  var children = false;
  //Crration de la regex avec case insensitive + recherche globale
  var searchOK = search.replace(/[-[\]{}()*+?.,\\^$|#]/g, '\\$&');
  var reg = new RegExp(searchOK, 'gi');

  var texte = elem.html();
  if (texte != null && texte !== '') {
    elem.children().each(function() {
      find = highLight($(this), search) || find;
      children = true;
    })
    texte = elem.html();
  } else {
    texte = elem.text();
  }

  if (texte !== '') {
    var title = removeSpecialCar(texte);
    if (children) {
      var regToTest = new RegExp('(<[^/][^>]*>)[^><]*(</[^>]*>)|(<(br|img)[^>]*>)', 'gi');

      while (title.match(regToTest)) {
        var matcharray;
        var regHtml = new RegExp('(<[^/][^>]*>)[^><]*(</[^>]*>)|(<(br|img)[^>]*>)', 'gi');

        while ((matcharray = regHtml.exec(title)) !== null) {
          var size = matcharray[0].length;
          var indexMatch = matcharray.index;
          var strReplace = "";
          for (var j = 0; j < size; j++) {
            strReplace += " ";
          }
          title = title.substr(0, indexMatch) + strReplace + title.substr(indexMatch + size);
        }

      }
    }


    var titleWithoutChange = texte;
    var arrayOfMatchIndex = [];

    //Vérification qu'il existe au moins un match
    if (title.match(reg)) {

      //Maj de la variable indiquant qu'on a trouvé une occurence
      find = true;
      var array;

      //Pour chaque match on sauvegarde l'index ou il se trouve
      while ((array = reg.exec(title)) !== null) {
        arrayOfMatchIndex.push(array.index);
      }

      //Recréation du nouveau html
      var newHtml = "";
      var indexDebut = 0;
      var i = 0;
      for (i = 0; i < arrayOfMatchIndex.length; i++) {
        //Calcul de la longueur de portion à récupérer
        var longueur = arrayOfMatchIndex[i] - indexDebut;

        //Récupération de la partie qui ne match pas du text jusqu'à notre match en cours
        var noHiglLight = titleWithoutChange.substr(indexDebut, longueur);
        newHtml += noHiglLight;

        //Ajout du mark sur la recherche en gardant le format initial du texte
        newHtml += "<mark>" + titleWithoutChange.substr(arrayOfMatchIndex[i], search.length) + "</mark>";

        //Maj de l'index pour le prochain match
        indexDebut += search.length + noHiglLight.length;
      }
      //Récupération de la partie restante après le dernier match
      var sizeToAdd = titleWithoutChange.length - indexDebut;
      newHtml += titleWithoutChange.substr(indexDebut, sizeToAdd);

      //Maj du html de l'élément
      elem.html(newHtml);
    }
  }


  return find ;
}

function redirectSearchCode(search){
  var url = "/search/code?";
  url += "query="+ encodeURIComponent(search);
  url += "&typeRecherche=date&dateVersion="+ encodeURIComponent($("#datepicker").val());
  url += "&nomCode="+ encodeURIComponent($("#codeTitleInput").val());
  url += "&searchField=ALL";
  url += "&tab_selection=code&page=1";
  url += "&typePagination=ARTICLE";
  url += "#code";
  window.location.href = url;
}

function redirectSearchKali(search){
  var url = "/search/kali?";
  url += "query="+ encodeURIComponent(search);
  url += "&cidKaliCont="+ encodeURIComponent($("#kaliIdContInput").val());
  url += "&searchField=ALL&searchProximity=&searchType=ALL";
  url += "&tab_selection=kali&page=1";
  url += "#kali";
  window.location.href = url;
}

function changementComparaison() {
  var artGauche = document.getElementById("selectGauche").value;
  var artDroit = document.getElementById("selectDroite").value;
  chargeComparaisonGenerale(artGauche, artDroit);
}

function loadChronolegi(event) {
  if (a11yClick(event)) {
    var dataToSend = "";
    dataToSend += "cidText=" + $('#btnAfficheChrono').data('chronoid');
    dataToSend += "&libText=" + $('#btnAfficheChrono').data('libtext');
    dataToSend += "&dateConsult=" + $('#btnAfficheChrono').data('dateconsult');
    dataToSend += "&type=" + $('#btnAfficheChrono').data('type');
    var navigation = $('#btnAfficheChrono').data('navigation');
    if (navigation) {
      dataToSend += "&navigation=" + navigation;
    } else {
      dataToSend += "&navigation=false";
    }

    var cidSection = $('#btnAfficheChrono').data('chronocidsection');
    if (cidSection != null && cidSection !== '' && cidSection !== 'undefined') {
      dataToSend += "&cidSection=" + cidSection;
      dataToSend += "&libSection=" + $('#btnAfficheChrono').data('libsection');
    }

    var idSection = $('#btnAfficheChrono').data('chronoidsection');
    if (idSection != null && idSection !== '' && idSection !== 'undefined') {
      dataToSend += "&idSection=" + idSection;
    }

    var yearToview = $('#btnAfficheChrono').data('dateconsult');
    if (yearToview) {
        dataToSend += "&startYear=" + yearToview;
        dataToSend += "&endYear=" + yearToview;
      }
    $.ajax({
      beforeSend: function(request) {
        var token = $("meta[name='_csrf']").attr("content");
        var header = $("meta[name='_csrf_header']").attr("content");
        request.setRequestHeader(header, token);
      },
      headers: {
          Accept: "text/html, application/xhtml+xml",
          "Content-Type": "text/html, application/xhtml+xml"
        },
      url: '/chronolegi',
      type: 'GET',
      data: dataToSend,
      dataType: 'html',
      success: function(result, statut) {
        //On vérifie que le retour est le contenu de la modal et non une erreur
        if (result.indexOf('modal-content') >= 0) {
          $('.modal-dialog.chronolegi.timeline-modal').html(result);
          bindChronoDetailButtonOfParent($('.modal-dialog.chronolegi.timeline-modal'));
          bindNavDateChronoLinkOfParent($('.modal-dialog.chronolegi.timeline-modal'));
          openDefaultSection('modal-timeline');
          trapFocus($('.modal-dialog.chronolegi.timeline-modal'));
          $("#btnAfficheChrono")
            .off("click keypress touch", loadChronolegi);
          $('.accordion-timeline-item:not(.version-init)').on('click touch keypress', function() {
          if($(this).attr('data-is-detail-loaded') === 'false') {
            updateChronoLegiYearDetails($(this));
          }
        });
        } else {
          $('.modal-dialog.chronolegi.timeline-modal').find('.modal-body').html(result);
        }

      },
      error: function(jqXHR, textStatus, errorThrown) {
        $('.modal-dialog.chronolegi.timeline-modal').find('.modal-body').html("<div>Erreur de chargement</div>");
      }
    });
  }
}

function loadChronolegiArticle(event) {
  if (a11yClick(event)) {
    var $version = $('.ajax-load-tab-revision');

    if($version.length != 0) {
        var url = "/articleRevision";
        var href = window.location.href;
        var isInContext = !href.includes("article");

          var dataToSend ={ 	articleCid : encodeURIComponent(sanitizeAlpha($version.data('articlecid'))),
                            articleId : encodeURIComponent(sanitizeAlpha($version.data('articleid'))),
                            texteCid : encodeURIComponent(sanitizeAlpha($version.data('textecid'))),
                            num : $version.data('num') === undefined ? '' : encodeURIComponent($version.data('num')),
                            dateConsult : encodeURIComponent($("#dateConsultation").val()),
                            idComplement : encodeURIComponent("-M"+$version.data('complement')),
                            abrogated : encodeURIComponent($version.data('abrogated')),
                            isInContext : isInContext,
                            showInModal: true};

        if ("CODE" === $version.data('fond')) {
          dataToSend["loadAll"]= "true";
        }

        if ("LODA" === $version.data('fond')) {
                  dataToSend["loadAll"]= "true";
                }

        ajaxRequestReloadContentArticle("", url, dataToSend);
    }
  }
}

function bindNavDateChronoLink() {
  var $liensChrono = $('.version-navigation');

  $liensChrono.each(function() {
    $(this).on('click keypress touch',
      {
        date: $(this).data('date')
      },
      navigationRevision);
  });
}

function bindNavDateChronoLinkOfParent(parent) {
    var $liensChrono = $(parent).find('.version-navigation');

    $liensChrono.each(function() {
      $(this).on('click keypress touch',
        {
          date: $(this).data('date')
        },
        navigationRevision);
    });
  }

function bindChronoDetailButtonOfParent(parent){
  $(parent).find('.detail-timeline button').click(function(e) {
        e.preventDefault();

        var $content = $(this).parents('.detail-timeline').siblings(
            '.content-detail-timeline').find(
            '.content-tip-timeline');

        toggleTip($(this), $content);
    });
}

function bindSubmissionCaptchaEvent(){
  $(".legifrance-captcha-form").submit(function(e) {
      var answer = $(this).find('input[name="captcha"]').first().val();
      verifyCaptcha(answer);
      return false;
  });
}

function verifyCaptcha(captchaAnswer) {
  isScroll = false;
  secureLinkValidation(idCaptcha, captchaAnswer);
  var id = idCaptcha;
}

function errorCaptcha() {
  secureLinkValidation(idCaptcha, 'invalid');
}

function captchaLink(event) {

  if (a11yClick(event)) {
    var id = event.data.id;
    var myDiv = $('#secure-download-' + id);
    $('.secure-download').not(myDiv).fadeOut(0, function() {
      $(this).addClass('hidden-div');
      $(this).html('');
    });
    if ($('#secure-download-' + id).hasClass('hidden-div')) {
      secureLinkValidation(id);
      //manage aria-expanded state into previous siblings <a> when div shown
      myDiv.parent().children('a').attr("aria-expanded", "true");
    } else {
      myDiv.fadeOut("slow", function() {
        myDiv.addClass('hidden-div');
        myDiv.html('');
      });
      //manage aria-expanded state into previous siblings <a> when div hidded
      myDiv.parent().children('a').attr("aria-expanded", "false");

    }
  }
}

function secureLinkValidation(id, captchaAnswer, scroll) {
  var myDiv = $('#secure-download-' + id);
  var dataToSend = {id: encodeURIComponent(id)};
  if (captchaAnswer != null) {
    dataToSend["captcha"] = encodeURIComponent(captchaAnswer);
  }
    var pagePdfValue = $("#pagePdf").val();
    if(pagePdfValue){
        dataToSend["pagePdf"] = encodeURIComponent(pagePdfValue);
    }

  $.ajax({
    beforeSend: function(request) {
        var token = $("meta[name='_csrf']").attr("content");
        var header = $("meta[name='_csrf_header']").attr("content");
        request.setRequestHeader(header, token);
    },
    headers: {
      Accept: "text/html, application/xhtml+xml",
      "Content-Type": "text/html, application/xhtml+xml"
    },
    url: '/download/url',
    type: 'GET',
    cache: false,
    data: dataToSend,
    dataType: 'html',
    success: function(result, statut) {
      myDiv.replaceWith(result);
      bindSubmissionCaptchaEvent();
      idCaptcha = id;
      clearTimeout(timeoutRefreshCaptcha);
      timeoutRefreshCaptcha = setTimeout(function(){
        secureLinkValidation(id, null, null);
      }, 1000 * 305); // refresh aprés 305 secs
      myDiv = $('#secure-download-' + id);

      if (myDiv.hasClass('hidden-div')) {
        myDiv.fadeIn("slow", function() {
          myDiv.removeClass('hidden-div');
        });
      }

      if ((scroll == null || !scroll) && $("#jo-" + id).length > 0 ) {
        $("html, body").animate({
          scrollTop: $("#jo-" + id).offset().top
        }, 0);
      }
    },
    error: function(jqXHR, textStatus, errorThrown) {}
  });

}

function addEventListCode() {

  if ($('#quick-search-input').length) {
    var choix = false;
    var options = {
      data: listeCodeName,
      requestDelay: 500,
      highlightPhrase: true,
      // [ALM-1561] ne plus afficher la suggestion au clic pour la recherche rapide au niveau des codes
      minCharNumber: 1,
      list: {

        match: {
              enabled: true,
              method: function (element, phrase) {
                  const normalizedElement = removeSpecialCar(element);
                  const normalizedPhrase = removeSpecialCar(phrase);
                  return normalizedElement.search(normalizedPhrase) > -1;
                }
            },
        onKeyEnterEvent: function() {
          if (choix) {
            var dataToSend = $('#quick-search-input').serialize();
            launchAjaxRequest("/liste/code", "/listeCode/ajax", dataToSend, "code", "facette", true);
            //event.preventDefault();
          }

        },
        onClickEvent: function() {
          var dataToSend = $('#quick-search-input').serialize();
          launchAjaxRequest("/liste/code", "/listeCode/ajax", dataToSend, "code", "facette", true);
          //event.preventDefault();
        },
        onSelectItemEvent: function() {
          choix = true;
        },
        onHideListEvent: function() {
          choix = false;
        },
      }
    };

    $("#quick-search-input").easyAutocomplete(options);
  }
  $('#quick-search-input').on('keypress', function(event) {
    if (event.keyCode === 13) {
      searchInCodeList(this);
      event.preventDefault();
    }
  });

  $('#quick-search-submit').on('click', function(event) {
    searchInCodeList($('#quick-search-input'));
  });
}

function searchInCodeList(input) {
  var dataToSend = $(input).serialize();
  launchAjaxRequest("/liste/code", "/listeCode/ajax", dataToSend, "code", "facette", true);
}

function changePageSize(id) {
  var url = decodeURIComponent(encodeURIComponent(window.location.toString()));
  var taillePage = $('#' + id).val();

  //Si on avait déjà des paramètres, il faut vérifier que ça ne contenait pas le paramètre de page
  if (url.indexOf('?') > -1) {
    // On retire les variables inutiles
  var parameters =  url.split("?")[1].split("&");
  var pageParameter = /page=(\d+)/g;
    var pageSizeParameter = /pageSize=(\d+)/g;
    var newParam = '';
  for(var i=0;i<parameters.length;i++){
    if(!parameters[i].match(pageParameter) && !parameters[i].match(pageSizeParameter)){
      newParam += parameters[i] + "&";
    }
  }
  window.location.href = url.split("?")[0] + '?' +newParam+'page=1&pageSize=' + taillePage;
  } else {
    //Si on n'avait aucun paramètre on rajoute la page sans se poser de question
    window.location.href = url + '?page=1&pageSize=' + taillePage;
  }
}

function showHideAbrogated(checked, id) {
  Cookies.set('seeAbrogated-' + id , checked, {secure:true});
  var listeAbroges = $("[data-a='true']");

  var  $buttonExpende = $('.code-consommation-list button.expanded').attr("aria-expanded");

  // Si on masque les abrogés
  if (checked === true) {
    // Pour chaque élément abrogé on le masque
    listeAbroges.hide();
    listeAbroges.attr('aria-hidden','true');
    listeAbroges.each(function() {
      var $ulParent = $(this).closest('ul');
      if($ulParent.find("[data-a='true']").length<=0){
        $ulParent.hide();
        $ulParent.attr('aria-hidden','false');
      }
    });


    if (isSommaireDeplie()) {
      $(".cacher-noeud[data-sa='true'], .cacher-noeud.abrogated").hide();
      $(".cacher-noeud .articles-code").children("[data-sa='true'], .abrogated").hide();
    }else  {
      $("a.articleLink.abrogated").hide();
    }
  } else {
    //Pour chaque élément abrogé on l'affiche
    listeAbroges.show();
    listeAbroges.attr('aria-hidden','false');

    listeAbroges.each(function() {
      var $ulParent = $(this).closest('ul');
      if($buttonExpende == true )$ulParent.show();
      $ulParent.attr('aria-hidden','false');
    });

    //Si notre sommaire est déplié, on s'occupe aussi du sommaire
    if (isSommaireDeplie()) {
      $("[data-sa='true'], .abrogated").show();
      $("[data-sa='true'], .abrogated").attr('aria-hidden','true');
    }
    else {
      $("a.articleLink.abrogated").show();
    }
  }

  updateSeeAbrogated();
}

function showHideAbrogatedKali(checked, id) {

  Cookies.set('seeAbrogated-' + id , checked, {secure:true});
  var listeAbroges = $("[data-a='true']");

  // Si on affiche les abrogés
  if (checked === true) {
    //Pour chaque élément abrogé on l'affiche
    listeAbroges.show();
    listeAbroges.attr('aria-hidden','false');

    //Si notre sommaire est déplié, on s'occupe aussi du sommaire
    if (isSommaireDeplie()) {
      $("[data-sa='true'], .abrogated").show();
      $("[data-sa='true'], .abrogated").attr('aria-hidden','false');
    } else {
      isSommaireExists()?$("[data-sa='true']").hide():$("[data-sa='true']").show();
    }
  } else {
    // Pour chaque élément abrogé on le masque
    listeAbroges.hide();
    listeAbroges.attr('aria-hidden','true');

    if (isSommaireDeplie()) {
      $("[data-sa='true'], .abrogated").hide();
      $(".articles-code").children("[data-sa='true'], .abrogated").hide();
    }
    else {
      $("[data-sa='true']").hide();
    }
  }

  updateSeeAbrogated();
}

function showHideAbrogatedLodaJorf(checked, id) {

  Cookies.set('seeAbrogated-' + id , checked, {secure:true});
  var listeAbroges = $("[data-a='true']");

  // Si on masque les abrogés
  if (checked === true) {
    // Pour chaque élément abrogé on le masque
    listeAbroges.hide();
    listeAbroges.attr('aria-hidden','true');
    listeAbroges.each(function() {
      var $ulParent = $(this).closest('ul');
      if($ulParent.find("[data-a='false']").length<=0){
        $ulParent.hide();
        $ulParent.attr('aria-hidden','false');
      }
    });

    if (isSommaireDeplie()) {
      $(".cacher-noeud[data-sa='true'], .cacher-noeud.abrogated").hide();
      $(".cacher-noeud .articles-code").children("[data-sa='true'], .abrogated").hide();
    }
    else {
      $("[data-sa='true']").hide();
    }
  } else {
    //Pour chaque élément abrogé on l'affiche
    listeAbroges.show();
    listeAbroges.attr('aria-hidden','false');

    listeAbroges.each(function() {
      var $ulParent = $(this).closest('ul');
      $ulParent.show();
      $ulParent.attr('aria-hidden','false');
    });

    //Si notre sommaire est déplié, on s'occupe aussi du sommaire
    if (isSommaireDeplie()) {
      $("[data-sa='true'], .abrogated").show();
      $("[data-sa='true'], .abrogated").attr('aria-hidden','false');
    } else {
      $("[data-sa='true']").show();
    }
  }

  updateSeeAbrogated();
}

function updateSeeAbrogated() {
  if ($("[name='seeAbrogated']").length === 0) {
    return;
  }

  var seeAbrogatedContainer = $("[name='seeAbrogated']").parent(".see-abrogated");

  //On affiche la case à cocher de voir ou masquer les abrogés si on a au moins un abrogé
  if ($("[data-a='true']").length>0 ||
      $("[data-sa='true']").length>0) {
    seeAbrogatedContainer.show();
    seeAbrogatedContainer.attr('aria-hidden','false');
  } else {
    seeAbrogatedContainer.hide();
    seeAbrogatedContainer.attr('aria-hidden','true');
  }
}

function deleteAdvancedFilter(id,parentId){
  var child = document.getElementById(id);
  child.parentNode.removeChild(child);
  $("#"+parentId+":not(:has(li))").remove();
  $(".advanced-filter:not(:has(li))").remove();

  facetteSoumission("/search");
}

function goToAnchor(ancre){
    var path = window.location.pathname;
    //split URL
    var pathToList= path.split('/');
    let hash = window.location.hash.substr(1);
    var diffBetwenPositions = 0;
    var listElem;
    var elem;

    // Firefox 1.0+
    var isFirefox = typeof InstallTrigger !== 'undefined';
    // Internet Explorer 6-11
    var isIE = /*@cc_on!@*/false || !!document.documentMode;

    // [ALM/1207] : Si l'ancre contient JORFTEXT ou LEGITEXT
    ﻿if(!isEmpty(ancre) && ancre.startsWith("JORFTEXT") || ancre.startsWith("LEGITEXT")){

        listElem = $("[data-anchor='topAnchor']");
        if(listElem.length>0){

            elem = listElem.first();
            if(pathToList[1] == "codes"){
                // [ALM/1207] : On calcule la distance entre l'ancre 'topAnchor' et le sommaire du CODE
                diffBetwenPositions = 120 + elem.position().top - $("[id='seeAbrogatedSummary']").not(":hidden").position().top;
            }else{
                // [ALM/1207] : Si le sommaire existe sur les LODA et JORF, On calcule la position entre l'ancre et le sommaire
                if($("[id='navigationSommaire']").not(":hidden").position() != undefined){
                    diffBetwenPositions = 80 + elem.position().top  - $("[id='navigationSommaire']").not(":hidden").position().top;
                }else{
                    // [ALM/1207] : Si le sommaire n'existe pas, on reprend les calcules de base
                    var isStickyScrollPresent = ($("#stickyScroll").length)?true:false;
                    diffBetwenPositions = (isStickyScrollPresent && window.pageYOffset >= $("#stickyScroll").offset().top)?($("#stickyScroll").height() - 9):0;
                }
            }

            setTimeout(function(){
                $("html, body").animate({
                    scrollTop: elem.offset().top - diffBetwenPositions
                  }, 0, function(){focusTarget(elem)});
            },500);
        }
    }else{
        listElem = $("[data-anchor='"+ancre+"']").not(":hidden");
        // [ALM-620][Mantis-12480] Permet d'aller sur les articles dont l'id correspond au hash
        if (listElem.length == 0) {
            listElem = $("[id='" + ancre + "']").not(":hidden");
        }

        // [ALM-930][Mantis-13232] Modifier le Positionnement de l'ancre sur les articles avec sticky
        var isStickyScrollPresent = ($("#stickyScroll").length)?true:false;

        // [ALM/1207] : Si l'ancre contient LEGISCTA ( cas d'une section de CODE)
        if(ancre.startsWith("LEGISCTA") && pathToList[1] == "codes" && ($("[id='navigationSommaire']").not(":hidden").position() != undefined) ){
            // [ALM/1207] : on calcule la distance entre l'ancre et le sommaire de la section
            if(listElem.first().position() != undefined){
                if($("[data-anchor='"+ancre+"']").not(":hidden").length != 0){
                    diffBetwenPositions = (isStickyScrollPresent && window.pageYOffset >= $("#stickyScroll").offset().top)?($("#stickyScroll").height() + 10):0;
                    if(isFirefox || isIE){
                        diffBetwenPositions = (isStickyScrollPresent && window.pageYOffset >= $("#stickyScroll").offset().top)?($("#stickyScroll").height() + 10):0;
                    }
                }else{
                    diffBetwenPositions = $("[id='navigationSommaire']").not(":hidden").position().top - listElem.first().position().top;
                    if(isFirefox || isIE){
                        diffBetwenPositions = 30 + $("[id='navigationSommaire']").not(":hidden").position().top - listElem.first().position().top;
                    }
                }
            }else{
                listElem = $("[data-anchor='" + $("h2").attr( "data-anchor" ) + "']").not(":hidden");
                diffBetwenPositions = 80 + listElem.first().position().top - $("[id='navigationSommaire']").not(":hidden").position().top;
            }
        // [ALM/1207] : dans le cas d'un article
        }else if(pathToList[2] == "article_lc" || pathToList[2] == "article_jo"){

            // [ALM/1207] : Si il y a un sommaire pour l'article
            if($("[id='navigationSommaire']").not(":hidden").position() != undefined){
                diffBetwenPositions = 73 + listElem.first().position().top - $("[id='navigationSommaire']").not(":hidden").position().top;
            }else{
                // [ALM/1207] : Si le sommaire n'existe pas, on reprend les calcules de base
                diffBetwenPositions = (isStickyScrollPresent && window.pageYOffset >= $("#stickyScroll").offset().top)?($("#stickyScroll").height()):0;
            }
        }else{
            // [ALM/1207] : Si ce n'est ni une section de code et ni un article unitaire, on reprend les calcules de base pour les sections LODA et JORF
            diffBetwenPositions = (isStickyScrollPresent && window.pageYOffset >= $("#stickyScroll").offset().top)?($("#stickyScroll").height() + 10):0;
        }

        if(listElem.length>0){
            elem = listElem.first();
            setTimeout(function(){
                $("html, body").animate({
                    scrollTop:  elem.offset().top - diffBetwenPositions
                  }, 0, function(){focusTarget(elem)});
            },500);

        }
    }
}

function isErrorTemplate(form){
  return form.find('header').length !== 0;
}

function updatePasswordInfo(value) {
  var $info = $('#passwordInfo');

  if(value === "") {
    $info.text("");
    return;
  }


  var score = zxcvbn(value).score;
  var text = 'Mot de passe ';
  var spanSecurity = '<span class="';
  var spanLeft2 = '">';
  var spanRight = '</span>';

  if(score === 0) {
    spanSecurity += 'password-insuffisant';
    spanSecurity += spanLeft2;
    spanSecurity += 'insuffisant';
    spanSecurity += spanRight;
  }

  if(score === 1) {
    spanSecurity += 'password-faible';
    spanSecurity += spanLeft2;
    spanSecurity += 'faible';
    spanSecurity += spanRight;
  }

  if(score === 2) {
    spanSecurity += 'password-correct';
    spanSecurity += spanLeft2;
    spanSecurity += 'correct';
    spanSecurity += spanRight;
  }

  if(score === 3) {
    spanSecurity += 'password-bon';
    spanSecurity += spanLeft2;
    spanSecurity += 'bon';
    spanSecurity += spanRight;
  }

  if(score === 4) {
    spanSecurity += 'password-excellent';
    spanSecurity += spanLeft2;
    spanSecurity += 'excellent';
    spanSecurity += spanRight;
  }

  $info.html(text += spanSecurity);
}

function submitActivation(active) {
  // Clean error popin
  cleanError();
  // Find submit button
  var submit = $('form').find("button[type=submit]");
  // Enabled submit button
  submit.prop({disabled: active});
  submit.attr("aria-disabled", active);
}

function cleanError() {
  $('.alert-danger').remove();
}

function updateChronoLegiYearDetails(element){

  var year = element.attr('data-year');
  var isDetailLoaded = element.attr('data-is-detail-loaded');

  var navigation = $('#btnAfficheChrono').data('navigation');
      if (!navigation) {
        navigation= "false";
      }

    var cidText = $('#btnAfficheChrono').data('chronoid');
    var libText = $('#btnAfficheChrono').data('libtext');
    var dataToSend = {cidText: cidText, year: year, navigation: navigation, libText: libText};

  if (isDetailLoaded == "false") {
    $.ajax({
        beforeSend: function(request) {
            var token = $("meta[name='_csrf']").attr("content");
            var header = $("meta[name='_csrf_header']").attr("content");
            request.setRequestHeader(header, token);
        },
        headers: {
            Accept: "text/html, application/xhtml+xml",
            "Content-Type": "text/html, application/xhtml+xml"
          },
          url: '/chronolegi/getYear',
          type: 'GET',
          data: dataToSend,
          dataType: 'html',
          success: function(result, statut) {
            //On vérifie que le retour est le contenu de la modal et non une erreur
            if (result.indexOf('class="isDetailLoaded"') >= 0) {
              element.find('[id^=expand_]').html(result);
              bindChronoDetailButtonOfParent(element);
              bindNavDateChronoLinkOfParent(element);
              element.attr('data-is-detail-loaded', 'true')
            } else {
              element.find('[id^=expand_]').html("<div>Erreur de chargement</div>");
            }
          },
          error: function(jqXHR, textStatus, errorThrown) {
            element.find('[id^=expand_]').html("<div>Erreur de chargement</div>");
          }
        });
  }
}

/**
 * Permet de faire apparaitre ou disparaitre la liste des Dossiers Legislatifs
 * @param elem le bouton expand de la liste
 */
function toogleDlListe(elem, event) {
  var $elem = $(elem);
  var $span;
  var message;
  if($elem.attr("aria-expanded") == 'true'){
    message = "Afficher les dossiers législatifs plus anciens";
    $elem.text("[+]");
    $span = $("<span></span>").text(message);
    $span.addClass('displayNone');
    $elem.attr("title",message);
    $elem.append($span);
    $elem.attr("aria-expanded",false);
  }else{
    message = "Cacher les dossiers législatifs plus anciens";
    $elem.text("[-]");
    $span = $("<span></span>").text(message);
    $span.addClass('displayNone');
    $elem.attr("title",message);
    $elem.append($span);
    $elem.attr("aria-expanded",true)
  }
  $elem.closest(".links-categories").children().not(':first').toggleClass("displayNone");
  event.preventDefault();
}

function trapFocus(elem) {
  var inputs = elem.find('button, a, select').filter(':visible');
  var firstInput = inputs.first();
  var lastInput = inputs.last();
  firstInput.focus();

  // On revient au début si on tab depuis la dernier element de la modale
  lastInput.on('keydown', function (e) {
    if ((e.which === 9 && !e.shiftKey)) {
        e.preventDefault();
        firstInput.focus();
    }
  });

  // On retourne a la fin si on shift+tab depuis la premier element de la modale
  firstInput.on('keydown', function (e) {
      if ((e.which === 9 && e.shiftKey)) {
          e.preventDefault();
          lastInput.focus();
      }
  });
}

/****
 * Fonction permettant de repositionner un lien sur son ancre "data-anchor" si l'URL est identique au href.
 * Dans ce cas on repositionne le focus au niveau du bon élément et on annule l'événement par défaut du navigateur.
 * Sinon on laisse le navigateur avec son fonctionnement par défaut
 * Ne pas utiliser sur des liens vers des ancres "classiques"
 *
 * @param link => <a> object
 * @param event => event launched
 * @returns void
 */
function checkAnchor(link,event){

  //On récupère le href de notre lien
  var linkHref = $(link).attr('href');

  //On reconstruit le lien du navigateur avec le path, la partie search (après le ?) et le hash (après la partie #)
  var browserUrl = window.location.pathname + window.location.search + window.location.hash;

  //On récupère le href (avec http) de navigateur
  var browserHref = window.location.href;

  //Dans le cas ou notre lien est identique on remet le focus sur notre ancre
  //On vérfie les deux types d'URLs
  if(linkHref===browserUrl || linkHref===browserHref){

    //On récupère l'ancre dans l'URL
    var hash = window.location.hash.substr(1);

    //On appelle la fonction de positionnement du focus
    goToAnchor(hash);

    //On annule le fonctionnement par défaut du navigateur
    event.preventDefault();
  }
}

function managePageTitle() {
  var path = window.location.pathname;
  var splitPath = path.split('/');
  if (splitPath.length) {
    var name = splitPath[1];
    if (name == '') {
      $(document).attr("title", "Légifrance - Le service public de la diffusion du droit");
    } else if (name == 'recherche') {
      $(document).attr("title", "Recherche avancée - Légifrance");
    } else if (name == 'search') {
      var pageNum = $('main [name=page]').val();
      var fond = $('strong span').next().text();

      if (pageNum && /^\d+$/.test(pageNum)) {
        $(document).attr("title", "Résultats de recherche, page " + pageNum + " - " + fond + " - Légifrance");
      }
    }
  }
}


// on document ready
$(document).ready(function() {

  // captcha submission event binding
  bindSubmissionCaptchaEvent();

});


/**
 * Methode permettant de construire le sommaire à la demande.
 *
 * @param dataToSend Données permettant de construire le sommaire.
 * @returns Le sommaire MAJ dans la page consultée.
 */
function buildSummary(dataToSend){
  // Exécuté à l'activation à la souris et au clavier
  // Seules les touches Entrée et Espace déclenchent la construction du sommaire
  if (event instanceof KeyboardEvent && (event.key !== 'Enter' && event.keyCode != 13 ) && (event.key !== ' ' && event.key !== 'Spacebar' && event.keyCode != 32) ) {
  return false;
  }
  var navigationSommaireLabel = 'navigationSommaire',
  isSummaryLoaded = $('#'+navigationSommaireLabel).attr('isSummaryLoaded'),
  summaryFund = dataToSend.summaryFund,
  targetUrl = getTargetUrl(summaryFund);

    /* [ALM-590][MANTIS-12771] L'affichage du sommaire d'un article fonctionne désormais comme pour une section,
    * pour permettre d'afficher les sections vides/sans article. Si le fonds == ARTICLE_PAGE_CODE, alors le dataToSend
    * est modifié pour simuler le sommaire d'une section.
    */
    if(summaryFund == "ARTICLE_PAGE_CODE") {
        dataToSend.articleId=window.location.pathname.split('/')[3];
        try {
            var textId=!isEmpty($("#btnAfficheChrono").attr("data-chronoid"))?$("#btnAfficheChrono").attr("data-chronoid"):$("#btnAfficheChronoArticle").attr("data-chronoid");
            if(!isEmpty(textId)){
                dataToSend.textId=textId;
            }
        } catch (err) {}
        dataToSend.sctCid=$("#listeSectionCourantebutton").attr("aria-describedby");
    }

  if(!isSommaireDeplie() && isSummaryLoaded == '0'){
    getOverlaySummaryOn();

    $.ajax({
      type: 'GET',
      contentType: 'application/json; charset=UTF-8',
      url: targetUrl,
          data:  dataToSend,
      success: function(response){
        if(response.content != null){
          // Peuplement de la div avec le sommaire complet.
          //document.getElementById("conteneurSommaire").innerHTML = response.content;
          $("#conteneurSommaire").replaceWith(response.content);
          // Affichage du sommaire complet avec la barre de scroll.
          handleSummaryBehaviour(navigationSommaireLabel, summaryFund);
          // Activation de dépliage/repliage d'éléments du sommaire.
          showHideElementForSummaryOnDemand();
          // Permet la visualisation des sections & articles abrogés.
          // si un checkbox existe, on se base de sa valeur.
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

          // Indique que le sommaire complet a été chargé.
          $('#'+navigationSommaireLabel).attr('isSummaryLoaded',"1");
        }
        getOverlaySummaryOff();
      },
      error: function(e){
        console.log("Erreur survenue : "+ e);
        getOverlaySummaryOff();
      }
    });
  // Si le sommaire est deja déplié ou chargé.
  } else if (isSummaryLoaded == '1') {
    // Les éléments sont repliés, afin de ne pas effectuer de requête
    // à chaque fois que l'utilisateur clique sur le bouton "Naviguer dans le sommaire".
    handleSummaryBehaviour(navigationSommaireLabel, summaryFund);
  }

}

/**
 * Methode permettant de fournir une URL de controller selon
 * le fonds cible.
 *
 * @param summaryFund Fonds cible.
 * @returns URL du controller des sommaires.
 */
function getTargetUrl(summaryFund){
  if('SECTION_CODE' === summaryFund || 'LODA_TEXT' === summaryFund
      || 'ARTICLE_PAGE_CODE' === summaryFund || 'ARTICLE_PAGE_LODA' === summaryFund){
    return '/sommaire/textdto';
  } else if('JORF_TEXT' === summaryFund || 'ARTICLE_PAGE_JORF' === summaryFund){
    return '/sommaire/jorfTextdto';
  } else if('KALI_TEXT' === summaryFund || 'ARTICLE_PAGE_KALI' === summaryFund){
    return '/sommaire/kaliTextdto';
  }
}

/**
 * Methode permettant de gérer le pli/déplie des éléments du sommaire.
 *
 * @param idLabel ID de la div de navigation dans le sommaire.
 * @param summaryFund Fonds cible.
 * @returns Effectuer une action sur le sommaire (pli/déplie ses noeuds).
 */
function handleSummaryBehaviour(idLabel, summaryFund){
  if('SECTION_CODE' === summaryFund || 'KALI_TEXT' === summaryFund
      || 'ARTICLE_PAGE_CODE' === summaryFund || 'ARTICLE_PAGE_KALI' === summaryFund){
    pliDepliSommaireNoeud(idLabel);
  } else if('LODA_TEXT' === summaryFund || 'JORF_TEXT' === summaryFund
      || 'ARTICLE_PAGE_JORF' === summaryFund || 'ARTICLE_PAGE_LODA' === summaryFund){
    pliDepliSommaireNoeudLodaJorf(idLabel);
  }
}


function showHideElementForSummaryOnDemand() {
  var $link_list = $('.decalScrollBar');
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
                    '.decalScrollBar').attr('data-on'),
                $textOff = $this
                .parents('.decalScrollBar').attr('data-off');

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
}
function updateNbResultHidden(){
    $('#nb_result_hidden').text($('.nb-result').html());
}

/** Gestion du overlay de chargement **/
function getOverlaySummaryOn() {
  var colWidth = $(".summary-recall").innerWidth();
  var lineHeight = $(".summary-recall").innerHeight();
  var pageTop = $(".summary-recall").position().top;
  var pageLeft = $(".summary-recall").position().left;
  $("#overlaySummary").fadeIn("slow");
  $("#overlaySummary").css("width",colWidth);
  $("#overlaySummary").css("height",lineHeight);
  $("#overlaySummary").css("top",pageTop);
  $("#overlaySummary").css("left",pageLeft);

  $("#overlaySummary #spin").css("position","absolute");
  $("#overlaySummary #spin").css("top",lineHeight/2);
};
function getOverlaySummaryOff() {
  $("#overlaySummary").fadeOut("slow");
};
