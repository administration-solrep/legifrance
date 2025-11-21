////////////////////////////////////////////////////////////////////
//-------------------------search.js------------------------------//
//                                                                //
//        Bloc de javascript ayant attrait à la recherche         //
//                                                                //
////////////////////////////////////////////////////////////////////

// All scripts related to the search block

'use strict';

/**
 * Initialisation des hooks sur les différents composants de la recherche
 */
$(document).ready(function(){
  // Initialisation du callback pour l'autocomplétion générale
  initSearchAutocomplete();
  // Initialisation du callback pour l'autocomplétion sur le numéro de SIRET
  initSiretSearchAutocomplete();
  // Initialisation des champs de recherche (recherche précise et avancée)
  initSearchSelects();
  // Initialisation du callback pour l'autocomplétion des facettes
  initFilterAutocomplete();
  // Initialisation de la proximité pour la recherche tous les mots (recherche avancée)
  initSearchProximity();
  // Initialisation des critères de recherche pour la recherche avancée
  initSearchCriterion();
  // Initialisation des events de soumission de facettes
  initSearchFacetSubmit();
  // Initialisation du composant de filtre de type recherche avancée dans les résultats de recherche
  initSearchTagFilter();
  // Initialisation des champs de recherche pour l'affichage du résultat
    loadFieldForResultSearch();
    // Initilisation de la démo Onboarding
  initDemoOnboarding();

    initClickAndArrowEventOnSelect();
    addDisabledAttribute();
    initPreciseSearchButton();

    // tout cocher, tout décocher
    toutCocherToutDecocher();

    // Permet d'ajouter la mise en forme de la recherche avancée pour "Tous les contenus" avec le message d'information
    $(".one-rule").on("change", function(event){
        $("#all-info-content").remove();
        if ( $("input[name='tab_selection']:checked").val() == "all" && document.getElementsByClassName("one-rule")[0]) {
            $('.one-rule').css('margin-bottom', '0px');
            document.getElementsByClassName("one-rule")[0].insertAdjacentHTML('afterend',
            '<div id="all-info-content" class="info-bulle"><span class="icon"><img src="/resources/images/fr-icon-info-line.svg" alt="Information"></span>' +
            '<div id="courriel-error" class="info-content" title="Information : sélectionnez un fonds documentaire pour afficher tous les filtres de recherche qui lui correspondent">'
            + '<strong>Sélectionnez un fonds documentaire pour afficher tous les filtres de recherche qui lui correspondent</strong></div></div>');
            $('.stickyBarFormPreference').css('position', 'static');
            $('.stickyBarFormPreference').css('bottom', '200px');
        } else {
            $('.one-rule').css('margin-bottom', '30px');
            $('.stickyBarFormPreference').css('position', 'fixed');
            $('.stickyBarFormPreference').css('bottom', '30px');
        }
    })

$(".page-advanced-search-form").on("click touch keypress keyup", function(event){
    if (event.target.className == "text-input" || event.target.className == "form-submit search launch-search-btn" || event.target.className == "text" || event.target.className == "icon") {
        var textInput = $(".text-input");
        if (event.which == 1 || event.which == 13){
            for (var elementTag of textInput) {
                if (elementTag.value.length !== 0) {
                    var elementParentClassName = elementTag.parentElement.parentElement.className;
                    validateQuoteMark(elementTag.value, elementTag.id, elementParentClassName ,"launch-search-btn-all");
                } else {
                    applyOrHideQuoteMarkErrorMsg(false, elementTag.id, elementParentClassName ,"launch-search-btn-all");
                }
            }
        } else {
            applyOrHideQuoteMarkErrorMsg(false, event.target.id, event.target.parentElement.parentElement.className ,"launch-search-btn-all");
        }
    }
});

$(".text-input, .form-submit").on("click touch keypress keyup", function(event){
    if ($(".page-advanced-search-form" ).length == 0) {
        var elementTag = event.currentTarget;
        if (elementTag.id == "submitPreciseSearch" || elementTag.id == "reload-search-button-fond") {
            elementTag = elementTag.previousSibling.querySelector(".search-input input");
            if (elementTag.value == '*') {
                elementTag.value = '';
            }
        }
        var elementValue = elementTag.value;
        if (elementValue.length !== 0 && (event.which == 1 || event.which == 13)){
            if (elementTag.id == "query") {
              validateQuoteMark(elementValue, "query", "search-base", "submitPreciseSearch");
            } else if (elementTag.id == "query-result") {
              validateQuoteMark(elementValue, "query-result", "search-input" ,"reload-search-button-fond");
            }
        } else {
            if (elementTag.id == "query") {
              applyOrHideQuoteMarkErrorMsg(false, "query", "search-base", "submitPreciseSearch");
            } else if (elementTag.id == "query-result") {
              applyOrHideQuoteMarkErrorMsg(false, "query-result", "search-input" ,"reload-search-button-fond");
            }
        }
    }
});

    $("#query-result").on("keypress", function(event){
      if (event.which == 13) {
        var isTroncatureValid = validateTroncatureSearchPreciseQueryResult("");
        var isQuoteValid = isValidQuoteMark(event.currentTarget.value);
        if(isTroncatureValid && isQuoteValid){
          removeDisabledAttribute();
          var currentFond = window.location.pathname.split("/")[2];
                var selectedFond = document.getElementById("search-select-filter-field-00").value;
                selectedFond = selectedFond == "lawarticledecree" ? "lois" : selectedFond;
                if(selectedFond == currentFond) {
                    facetteSoumission("/search");
                } else {
                    generatePreciseQueryFonds();
                }
            }
          event.preventDefault();
        if ($(this).val() == '*') {
                    $(this).val('');
                }
      }
    });



    $("#query").on("keypress", function(event){
      if (event.which == 13) {
        var isTroncatureValid = validateTroncatureSearchPrecise("","");
        if(!isTroncatureValid){
          event.preventDefault();
        }
      }
    });


    $("#facetteSiret").on("keypress", function(event){
      if (event.which == 13) {
        formFacetteSoumission($("#form_acco"));
      }
    });

    $("#fonds").on("change", function(event){
      initPreciseSearchButton();
    });

    $("#reload-search-button").on("click touch keypress", function(event){
      if (a11yClick(event)) {
        var isTroncatureValid = validateTroncatureSearchPreciseQueryResult("");
        var isQuoteValid = isValidQuoteMark(event.currentTarget.previousSibling.querySelector(".search-input input").value);
      if (isTroncatureValid && isQuoteValid){
          removeDisabledAttribute();
          facetteSoumission("/search");
      }
      }
    });
    $("#reload-search-button-fond").on("click touch keypress", function(event){
      if (a11yClick(event)) {
            var isTroncatureValid = validateTroncatureSearchPreciseQueryResult("");
            var isQuoteValid = isValidQuoteMark(event.currentTarget.previousSibling.querySelector(".search-input input").value);
            if (isTroncatureValid && isQuoteValid){
                removeDisabledAttribute();
                var currentFond = window.location.pathname.split("/")[2];
                var selectedFond = event.currentTarget.previousSibling.querySelector("#search-select-filter-field-00").value;
                selectedFond = selectedFond == "lawarticledecree" ? "lois" : selectedFond;
                if(selectedFond == currentFond) {
                    facetteSoumission("/search");
                } else {
                    generatePreciseQueryFonds();
                }
            }
      }
    });

    $('#cassationTypePublicationBulletin').on('change',function(){
      initJurisBulletin();
  });

    $('#cassationTypePublicationBulletin').find('.search-reset-cta').on('click',function(){
      $('#searchJuriAnneeBulletinFieldset').hide();
    $('#searchJuriAnneeBulletin').val('');
    $('#searchJuriNumeroBulletinFieldset').hide();
    $('#searchJuriNumeroBulletin').val('');
    });

    $('#searchJuriNumeroBulletin').on('keypress',function(event){
      if (a11yClick(event)) {
        formFacetteSoumission(this);
      }
  });
    $('#searchJuriAnneeBulletin').on('keypress',function(event){
      if (a11yClick(event)) {
        formFacetteSoumission(this);
      }
  });

    initJurisBulletin();

    $(".search-resume input[name='searchField']").on("click touch keypress", function(event){
      if (a11yClick(event)) {
        var ruleType=$(this).filter(':checked').data('default-rule');
        if(ruleType.length>0){
          $("input[name='searchType'][type='hidden']").val(ruleType);
        }
      }
    });

    var jorfSubmit=false;
    //Si on est sur une page du sommaire jorf, on vérifie si on doit initialiser
    $('#form_sommaire_jo .search-filter-criterion fieldset').each(function(){
      if (jorfSubmit===false) {
        var container_id = $(this).attr('id');
        //Est-ce que notre fieldset est présent dans l'url (cad est-ce qu'on a fait un back ou qu'on a copié/collé une url)
        var value = getUrlParameter(container_id);

        //Si oui on reprend les paramètres
        if(value.length>0){
          jorfSubmit=true;
          facetteJorfSoumission(null);
        }
      }
    });

    initLinkSeeAllArticles();

    /* [ALM-404] RGAA - Lorsque l'utilisateur ouvre la recherche avancée, il peut
    *  désormais sélectionner les boutons radios avec la barre espace
    */
    $('.form-check-label').keydown(function(e){
      var isIE = /*@cc_on!@*/false || !!document.documentMode;
      if(e.keyCode == 32){
        e.preventDefault();
        var div = $(this).closest(".search-select");
        $(this).parent().find("input").click();
        if(isIE) {
          $(div).find("button").click();
        }
      }
    });

});


var myFacette=null;
var myFacetteNotReload=null;

function initSearchAutocomplete() {
    var choix=false;
    var texte="";
    var tabsSelected="";
    var options = {
        url : function(phrase) {
            var url = "/suggest/search?"+ $("#searchForm").serialize();
            return url;
        },

        getValue : "displayLabel",
        requestDelay : 500,
        highlightPhrase: true,
        minCharNumber: 3,

        template : {
            type : "custom",
            method: function(value, item) {
                var html = '<span class="autocomplete-item ' + item.className + '"><span class="icon" aria-hidden="true"></span>' + value + '</span>';
                return html;
            }
        },
        list : {
            maxNumberOfElements: 11,
            onKeyEnterEvent : function() {
                if(choix){
                    var itemData = $("#query").getSelectedItemData();
                    var value = itemData.value;
                    tabsSelected = $('#searchForm .form-check-input[name="tab_selection"]').serialize();
                    value = value.replace("{endpoint}",getEndpoint(tabsSelected));
                    window.location.replace(value);
                }else{
                    $("#query").val(encodeURIComponent(texte));
                    $("#searchForm").submit();
                }

            },
            onClickEvent : function() {
                var itemData = $("#query").getSelectedItemData();
                var value = itemData.value;
                if(value.substring("{endpoint}")!==-1){
                    tabsSelected = $('#searchForm .form-check-input[name="tab_selection"]').serialize();
                    value = value.replace("{endpoint}",getEndpoint(tabsSelected));
                }
                window.location.replace(value);
            },
            onSelectItemEvent : function() {
                choix = true;
            },
            onHideListEvent : function() {
                choix = false;
            },
        },

        ajaxSettings : {
          error: function(jqXHR, textStatus, errorThrown) {
              errorCallBack(jqXHR, textStatus, errorThrown, "Erreur de chargement des suggestions");
          }
        }
    };

    // Autocomplétion uniquement dans le cas où le site est dans une configuration "bureau"
    if(window.matchMedia("screen and (min-width: 75em)").matches) {
      $("#query").easyAutocomplete(options);
    }

    $("#query").keyup(function(){
        texte = $("#query").val();
    });

    $("#query-result").keyup(function(){
        texte = $("#query-result").val();
    });

    //Désactive ou réactive l'autocomplétion selon la dimension de la fenêtre
    mobileToggleAutocomplete(options);
}

function initSiretSearchAutocomplete() {
    var choix=false;
    var texte="";
    var options = {
        url : function(phrase) {
            var url = "/searchAcco/siret?"+ $("#facetteSiret").serialize();
            return url;
        },

        minCharNumber : 3,
        getValue : "displayLabel",
        requestDelay : 500,
        highlightPhrase: true,

        template : {
            type : "custom",
            method: function(value, item) {
                var html = '<span>' + value + '</span>';
                return html;
            }
        },
        list : {
            maxNumberOfElements: 10,
            onKeyEnterEvent : function() {
                if(choix){
                    var itemData = $("#facetteSiret").getSelectedItemData();
                    var value = itemData.value;
                    $("#facetteSiret").val(value);
                }else{
                    $("#facetteSiret").val(encodeURIComponent(texte));
                }
                formFacetteSoumission($("#form_acco"));
            },
            onClickEvent : function() {
                var itemData = $("#facetteSiret").getSelectedItemData();
                var value = itemData.value;
                $("#facetteSiret").val(value);
                formFacetteSoumission($("#form_acco"));
            },
            onSelectItemEvent : function() {
                $("#facetteSiret").val($("#facetteSiret").getSelectedItemData().value);
                choix = true;
            },
            onHideListEvent : function() {
                choix = false;
            },
        },

        ajaxSettings : {
          error: function(jqXHR, textStatus, errorThrown) {
          }
        }
    };

    $("#facetteSiret").easyAutocomplete(options);
    $("#facetteSiret").keyup(function(){
        texte = $("#facetteSiret").val();
    });
}

// Ajax error callback
function errorCallBack(jqXHR, textStatus, errorThrown, error) {

  //On vérifie si l'erreur sur la requête ajax ne provient pas
  //d'un abort du navigateur après appuie sur la touche entrée par l'utilisateur
  //(Cas qui arrive lorsque l'utilisateur appuie vite au moment ou une requête ajax est émise)
  if(jqXHR!=null && jqXHR.readyState >0 ){

    //On vide le champ d'erreur et on indique le message d'erreur voulu
    $('#search-precise-facet').empty()
    $('#search-precise-facet').append("<p style='color:red;'><strong>" + error + "</strong></p>");

  }


}

function initSearchSelects() {
  // adjust position & arrow for selects in search-base
  $('body').on('collapsible-open', '.search-select', function(){
    var $select = $(this);
    var $arrow = $select.find('.arrow');
    var $content = $select.find('.search-select-content');
    var $container = $select.closest('.search-base, .one-rule');

    var positionContainer = $select.position().left;
    var shiftContent = 0 - positionContainer;

    var positionArrow = positionContainer + ($select.innerWidth() / 2);

    var widthContent = $container.innerWidth();

    // take full width only if it isn't and-or, word, or in search-precise or search-resume
    if ($select.is('.type-word') || $select.is('.type-and-or') || $container.length == 0 || $container.closest('.search-resume').length > 0) {
            positionArrow = $select.innerWidth() / 2;
        } else {
            $content.css({
                width: widthContent + 'px',
                left: shiftContent +'px'
            });
        }
    $arrow.css({
      left: positionArrow +'px'
    });

  });

  updateSearchBlock($('#searchForm input[name="tab_selection"][checked="checked"]').val(),"#searchForm");

    // update select title/label according to the selected radios/checkboxes
    $('.search-select').each(function() {
        changeSearchSelectLabel($(this));
    });

    var previusIsFond = false;
    var isChamp = false;

    // Lors d'un cochage/décochage
    $('body').on('change', '#searchForm .search-select .form-check-input', function() {
        var $choice = $(this);
        var $select = $choice.closest('.search-select');

        var $container = $choice.closest('.filter-autocomplete');
        if($container.length){
          myFacette = $container;
          myFacetteNotReload = $container;
          majFacetHTML($container, false);
          myFacette = null;
        }

        //Boolean : S'agit-il d'une mise à jour du "champ"
        isChamp = $select.find('#searchField-control').length > 0;

        //Si la mise à jour concernait au paravant un "fond" et maintenant un "champ", il ne faut pas mettre le "champ" à jour.
        if(!(previusIsFond && isChamp)){
              changeSearchSelectLabel($select);
        }

        //Boolean : S'agit-il d'une mise à jour du "fond"
            previusIsFond = $select.find('#search-select-filter-content').length > 0;

        // if it's the content select, toggle search-precise & change form action
        if ($choice.attr('name') === 'tab_selection') {
          updateSearchBlock($choice.val(),"#searchForm");
          $('#search-select-tip-content').attr('aria-hidden', false);
        }
        if( document.activeElement.getAttribute('name') !== 'tab_selection' ) {
            $('#search-select-tip-content').attr('aria-hidden', true);
        }
    });

    $('body').on('change', '.search-resume .search-select .form-check-input', function() {
        var $choice = $(this);
        var $select = $choice.closest('.search-select');
        changeSearchSelectLabel($select);
    });

}

function changeSearchSelectLabel($select) {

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

function getEndpoint(tabsSelected) {
    var value = tabsSelected.split("&")[0];
    return value.split("=")[1].replace("lawarticledecree","lois").replace("cetat%7Cconstit%7Cjuri","constit");
}

function getUrlParameter (sVar, url) {
  if(url===undefined || url.length<=0){
    url = window.location.search;
  }

  return unescape(url.replace(new RegExp("^(?:.*[&\\?]" + escape(sVar).replace(/[\.\+\*]/g, "\\$&") + "(?:\\=([^&]*))?)?.*$", "i"), "$1"));
}

function updateSearchBlock(baseSelected,root)
{

  var config=getConfigFromBaseSelected(baseSelected);
  var targetsEnable=[];
  var facets = $(root).find('#search-precise-facet');



  if(config != null){
    $("#searchForm").attr('action', config.url);
    targetsEnable = config.targets.split(',');

    $(root).find("input.radio-target").each(function(){
      showHideTargetAccordingToBase(this,targetsEnable,config);
    });


      var previusIsFond = false;
      var isChamp = false;
      var existInFond = false;
      var activeChampValue;

    // update select title/label according to the selected radios/checkboxes
    $(root).find('.search-select').each(function() {

      //Boolean : S'agit-il d'une mise à jour du "champ"
      isChamp = $(this).find('#searchField-control').length > 0;
      if(isChamp){

        //Determination de la valeur du "champ" actif
        activeChampValue = $(this).find('#searchField-control').val();

        //Parcours des différentes valeurs possibles pour le "champ"
        $(this).find('.form-check-input').each(function(index, filter) {

          //Si la valeur n'est pas désactivée dans le prochain "fond" alors Boolean existInFond = True
          if ( $(filter).val() === activeChampValue && !$(filter).is(':disabled') ) {
            existInFond = true;
          }
          });
      }

      //Nous n'actualisons pas le "champ" si un "fond" a été actualisé juste avant ou si ce "champ" n'existe pas dans le nouveau "fond"
      if(!(previusIsFond && isChamp && existInFond)){
            changeSearchSelectLabel($(this));
      } else {
        // Sinon, pour le visuel, nous cliquons sur la valeur concernée
        $('#searchField-input-' + activeChampValue).click();
      }

      //Boolean : S'agit-il d'une mise à jour du "fond"
      previusIsFond = $(this).find('#search-select-filter-content').length > 0;
    });
  }
  if(facets.length > 0){
    updateFacet(baseSelected);
  }

}

function showHideTargetAccordingToBase(me,targetsEnable,config){
  if($.inArray(me.value,targetsEnable)<0){
    me.disabled=true;
    $(me).parent().hide();
    $(me).parent().attr('aria-hidden','true');

  }else{
    me.disabled=false;
    if(me.value=== config.defaultTarget){
      me.checked = true;
      // trigger change to update "label" on parent
      $(me).trigger('change');
    }
    $(me).parent().show();
    $(me).parent().attr('aria-hidden','false');

  }
}


function getConfigFromBaseSelected(baseSelected){
  var config=null;
  if(baseSelected===undefined || baseSelected.length<=0){
    baseSelected = "all";

  }


  if(typeof searchConfigs!=='undefined' && searchConfigs.length>0){
    for(var i=0; i<searchConfigs.length;i++){
      if(searchConfigs[i].value === baseSelected){
        config = searchConfigs[i];
        break;
      }
    }
  }

  return config;
}

function strUcFirst(a){return (a+'').charAt(0).toUpperCase()+a.substr(1);}

function getResultConfigFromBaseSelected(baseSelected){
  var config=null;
  if(baseSelected===undefined || baseSelected.length<=0){
    baseSelected = "all";

  }


  if(typeof resultSearchConfigs!=='undefined' && resultSearchConfigs.length>0){
    for(var i=0; i<resultSearchConfigs.length;i++){
      if(resultSearchConfigs[i].value === baseSelected){
        config = resultSearchConfigs[i];
        break;
      }
    }
  }

  return config;
}

function updateFacet(baseSelected){
  var config=getConfigFromBaseSelected(baseSelected);
  if(config!=null){
    var facetUrl = '/searchbase/facets/'+config.base+'/';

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
          url : facetUrl,
          type : 'GET',
          dataType: 'html',
          success : function(result, statut){

            $('#search-precise-facet').empty();
            $('#search-precise-facet').append(result);
            $('#search-precise-facet').find('.date-selector').each(function(index, dateSelector) {
              instanciateDp(index,dateSelector);
            });
            var $liensOpenClose = $("#search-precise-facet").find('.openClose-options');

                  $liensOpenClose.each(function() {
                    $(this).on('click keypress touch', function(event) {
                      openCloseLink(event, $(this));
                    });
                  });

                  $('.search-reset-cta').on('click keypress touch',function(event){
                                                      if(a11yClick(event)){
                                                        resetInput(this);
                                                        var form = $(this).closest('form');
                                                        var name = form.attr('id');
                                                        var elemFacette = $(this).closest('.search-reset').siblings('.filter-autocomplete');
                                                        if(elemFacette.attr('data-facette')==="true"){
                                                          ///////////
                                                          removeDisabledAttribute();
                                                          myFacette=elemFacette;

                                                          //A ne surtout pas toucher !!!
                                                          myFacetteNotReload=elemFacette;

                                                          if (name === "form_sommaire_jo") {
                                                            facetteJorfSoumission(null);
                                                          } else {
                                                            facetteSoumission(elemFacette.attr('data-url'));
                                                          }

                                                          //On réinitialise le JSON
                                                          reinitJsonFacet(elemFacette);

                                                          addDisabledAttribute();
                                                        }else{
                                                          if (name === "form_sommaire_jo") {
                                                            facetteJorfSoumission(null);
                                                          } else {
                                                            formFacetteSoumission(this);
                                                          }

                                                          //Dans le cas d'une liste de choix nous devons réinitialiser son ordre aussi
                                                          if(elemFacette.hasClass("filter-autocomplete")){
                                                            reinitJsonFacet(elemFacette);

                                                            //On met à jour le libellé supérieur
                                                            var $select = elemFacette.closest('.search-select');
                                                            changeSearchSelectLabel($select);
                                                          }

                                                          event.preventDefault();
                                                        }

                                                        // [ALM-234] : si on click sur reinitialiser, on decoche le checkbox select all de la facette
                                                        disCheckedBtnAllOfFacet(elemFacette);

                                                        // masquer le boutton affiner la recherche
                                                        if(window.location.pathname === "/search/all"){
                                                          $('.search-resume-modify-precise').hide();
                                                        }
                                                      }
                                                    });

              $('#search-precise-facet').find('.filter-autocomplete').each(function() {
                                    var $container = $(this);
                                      instantiateFilterAutocomplete($container);
                                  });
                                  $('.js-simple-tooltip').each(function() {
                                      // Call the function with this as the current tooltip
                                      accessibleSimpleTooltipAria.apply(this);
                                  });

                                  $('#search-precise-facet').find('.search-select').each(function() {
                                      changeSearchSelectLabel($(this));
                                  });

          },
          error: function(jqXHR, textStatus, errorThrown) {
            errorCallBack(jqXHR, textStatus, errorThrown, "Erreur de chargement des facettes");
          }
    });
  }
}

function reinitJsonFacet(elemFacette){
  //On réinitialise l'ensemble des checkbox dans le JSON
  var data = elemFacette.attr('data-autocomplete');
  var listAll = JSON.parse(data);
  for(var i=0;i<listAll.length; i++){
    listAll[i].checked="";
      if (listAll[i].childs.length>0){
        listAll[i].checked="";
        for(var j=0;j<listAll[i].childs.length; j++){
        listAll[i].childs[j].checked="";
        }
        }
  }
  //On met à jour le JSON
  elemFacette.attr('data-autocomplete', JSON.stringify(listAll));

  //On met à jour la facette pour la réordonner
  majFacetHTML(elemFacette,false, "resetAll");

}

function checkAllJsonFacet(elemFacette) {
  //On réinitialise l'ensemble des checkbox dans le JSON
  var data = elemFacette.attr('data-autocomplete');
  var listAll = JSON.parse(data);
  for(var i=0;i<listAll.length; i++){
    if (listAll[i].nb != "0") {
      listAll[i].checked="checked";
    }
  }

  //On met à jour le JSON
  elemFacette.attr('data-autocomplete', JSON.stringify(listAll));

  //On met à jour la facette pour la réordonner
  majFacetHTML(elemFacette,false);
}
function initFilterAutocomplete() {

    $('.filter-autocomplete').each(function() {
        var $container = $(this);
        instantiateFilterAutocomplete($container);
    });

}

function instantiateFilterAutocomplete($container) {

    var $input = $container.find('.form-control');
    var $content = $container.find('.filter-autocomplete-content');
    var soumission = $container.attr('data-url');
    var listAll = [];
  var data = $container.attr('data-autocomplete');
  listAll = JSON.parse(data);

    $input.on('keyup', function() {
      if($container.attr('data-facette')){
        myFacette = $container;
        myFacetteNotReload = $container;
      }
        majFacetHTML($container, false);
        myFacette=null;
    });

    // generate the new html
    if($container.attr('data-facette')){
        myFacette = $container;
    }
    majFacetHTML($container, true);
    myFacette=null;

    $('body').on('change','.filter-autocomplete .form-check-input',function(){

      setChangeHandler(this,$container,listAll);
  });

    $content.on('keypress', '.form-check-label[role="button"]',function(event){
      if (a11yClick(event)){
        var input = $(this).prev();
        input.prop("checked", function(){
          return !input.prop("checked");
        });
        input.trigger("change");
        event.preventDefault();
      }
    });


    $content.off( 'change' ,  '.form-check-input.displayNone' );
  $content.on('change', '.form-check-input.displayNone',function(event){
    var $this = $(this);

    if($container.attr('data-facette')){
      myFacette = $container;
      myFacetteNotReload = $container;
    }

    var name = $('#form_sommaire_jo');
    if (name.length >0 ) {
      majFacetHTML($container, false);
      facetteJorfSoumission($this);
      }else{
        removeDisabledAttribute();
      majFacetHTML($container, false);

      facetteSoumission(soumission);
      }

    // [ALM-234] : si un element de la liste est décoché, on decoche le checkbox select all de la facette
    disCheckedBtnAllOfFacet($container);

    myFacette=null;
  });
}

//Fonction de création du HTML de la liste d'enfant d'un élément
//Retourne le HTML
function addChilds(listChilds, name, regex, parentLabel,idFieldset,isFacette,isListe,opened){
  var html = '';

  html += "<fieldset ";
  if (regex == null) {
    html += "class='form-check-collapsible-content js-collapsible-content'";
  }

  if(opened===true){
    html+=" aria-hidden='false' ";
  }else{
    html+=" aria-hidden='true' ";
  }

  html +=	"id='" + idFieldset + "'> <legend class='hidden-element'>" + parentLabel + "</legend>";
  $.each(listChilds, function(index, item) {

      var className = 'form-check';
        if (item.type == 'radio') {
            className = 'form-radio';
        }

        var label = item.label;
        if (regex !== null) {
          label = label.replace(regex, '<mark>$&</mark>');
        }

        var collapse = '';
        if (item.childs != null && item.childs.length > 0) {
          collapse = 'form-check-collapsible js-collapsible';
        }
        var facetteInputClass='';
        var inputDisabled='';
        if(isFacette){
          facetteInputClass='displayNone';
          if(item.nb>=0){
            label += ' <em>('+item.nb+')</em>';
          }
          if((item.nb<1 && isListe!=='true') || (item.nb==0 && isListe==='true')){
          inputDisabled='disabled';
          className+= ' disabled-check';
          // Dans le cas où l'on ajoute la propriété disabled sur une facette et que le nombre de résultat associé à cette dernière est égal à 0
          // On la décoche
          if(item.nb == 0){
            item.checked = "";
          }
        }

        }
        html += '<div class="' + className + ' '+collapse+'">';
        html += '<input class="form-check-input '+facetteInputClass+'" id="' + item.id + '" type="' + item.type + '" name="' + name + '" value="' + item.value + '" ' + item.checked + ' '+inputDisabled+'>';
        html += '<label class="form-check-label"';
        if(isFacette){
          var pressed = false;
          if (item.checked === 'checked') {
            pressed = true;
          }
          html += 'role="button" tabindex="0" aria-pressed="' + pressed + '" ';
        }
        html += ' for="' + item.id + '">' + label + '</div>';
        if (item.childs != null && item.childs.length > 0) {
          var idFieldset = 'fieldset-'+item.id;
            html += '<button type="button" class="form-check-collapsible-cta js-collapsible-cta" aria-controls="' + idFieldset+'" aria-expanded="false">';
            html += '<span class="icon" aria-hidden="true"></span>';
            html += '<span class="hidden-element">Afficher/masquer les sous-éléments</span>';
            html += '</button>';
          html += addChilds(item.childs, item.value, regex, item.label, idFieldset,isFacette,isListe,opened);
        }
        html += '</label>';
    });
  html += "</fieldset>";
  return html;
}

function removeDisabledAttribute(){
  $('.filter-autocomplete[data-facette="true"]').each(function(){
    if(myFacetteNotReload==null || myFacetteNotReload.attr('data-name')!==$(this).attr('data-name')){
      $(this).find('.form-check-input:disabled').each(function(){
        $(this).prop( "disabled", false );
      });
    }
  });
}

function addDisabledAttribute(){
  $('.disabled-check').each(function(){
    $(this).find('.form-check-input').prop('disabled','disabled');
  });
}

function majFacetHTML($container, init, eventClicked){
  var listAllHtml = [];
  var listFiltered = [];
  var listChecked = [];
  var listFinal = [];
  var listOpenedElem = [];

  var $input = $container.find('.form-control');
  var $content = $container.find('.filter-autocomplete-content');

  var name = $container.attr('data-name');

  var data = $container.attr('data-autocomplete');
  var isFacette = $container.attr('data-facette');
  var isListe = $container.attr('data-liste');


  var text = $input.val();
  var regex = null;
  if (text) {
    regex = new RegExp(createDiacriticsRegExp(text, false), 'i');
  }

  listAllHtml = JSON.parse(data);


  // update the checked list (except on init) before doing anything
  listChecked = jQuery.grep(listAllHtml, function( item, index ) {

    if (item.childs.length>0 && $container.find("button[aria-controls='fieldset-" + item.id+"']").attr('aria-expanded')==='true') {
      listOpenedElem.push(item.id);
    }

    if(!isFacette || (myFacette!=null && myFacette.attr('data-name')===$container.attr('data-name'))){
      if ((init && item.checked === "checked") || $container.find('#' + item.id).is(':checked')) {
        if (!init && eventClicked !== "resetAll") {
          item.checked = "checked";
        }
        //only update childs state
        if(item.childs.length>0){
          $.grep(item.childs, function( item, index ) {
            if ((init && item.checked === "checked") || $container.find('#' + item.id).is(':checked')) {
              if (!init && eventClicked !== "resetAll") {
                item.checked = "checked";
              }
              return true;
            } else {
              if (!init) {
                item.checked = "";
              }
              return false;
            }
          });
        }
        return true;
      } else {
        if (!init) {
          item.checked = "";
        }
        //update childs state and return parent element if nb childs checked >0
        if (item.childs.length > 0) {
          var listChildsChecked = $.grep(item.childs, function( item, index ) {
            if ((init && item.checked === "checked") || $container.find('#' + item.id).is(':checked')) {
              if (!init) {
                item.checked = "checked";
              }
              return true;
            } else {
              if (!init) {
                item.checked = "";
              }
              return false;
            }
          });
          if (listChildsChecked.length > 0) {
            return true;
          }
        }
        return false;
      }

    }

  });
  // filter the list on labels containing the text
  listFiltered = $.grep(listAllHtml, function( item, index ) {
    if (regex != null) {
      var match = item.label.match(regex);
      if (match !== null) {
        return true;
      } else {
        if (item.childs.length > 0) {
          var listChildsChecked = $.grep(item.childs, function( item, index ) {
            var match = item.label.match(regex);
            if (match !== null) {
              return true;
            } else {
              return false;
            }
          });
          if (listChildsChecked.length > 0) {
            return true;
          }
        }
        return false;
      }
    } else {
      return true;
    }

  });

  // merge list of filtered & checked
  listFiltered = listFiltered.filter(function(item) {
    if ($.inArray(item, listChecked) >= 0) {
      return false;
    } else {
      return true;
    }
  });
  listFinal = listChecked.concat(listFiltered);

  // generate the new html
  $content.html('');
  $.each(listFinal, function(index, item) {
    var indeterminate ='';
    var nbChildsChecked =0;
    //On calcul la liste des enfants qui sont déjà checké ou qui match avec la regex
    var listChildsOk = $.grep(item.childs, function( item, index ) {
      if (regex != null) {
        var match = item.label.match(regex);
        if (match !== null || item.checked === "checked") {
          if (item.checked === "checked") {
            indeterminate = 'indeterminateInput';
            nbChildsChecked++;
          }
          return true;
        } else {
          return false;
        }
      } else {
        if (item.checked === "checked") {
          indeterminate = 'indeterminateInput';
          nbChildsChecked++;
        }
        return true;
      }
    });
    //Si tous les éléments sont checké on enlève l'état indéterminate
    if(nbChildsChecked===item.childs.length){
      indeterminate='';
    }
    var className = 'form-check';
    if (item.type == 'radio') {
      className = 'form-radio';
    }

    var label = item.label;
    //Mark the label if it match the regex
    if (regex != null) {
      label = label.replace(regex, '<mark>$&</mark>');
    }


    var collapse = '';
    if (item.childs != null && item.childs.length > 0 && regex == null) {
      collapse = 'form-check-collapsible js-collapsible';
    }
    var facetteInputClass='';
    var inputDisabled='';
    if(isFacette){
      facetteInputClass='displayNone';
      if(item.nb>=0){

        label += ' <em>('+item.nb+')</em>';
      }
      if((item.nb<1 && isListe!=='true' && $container.attr('data-name') !== "nomCode") || (item.nb==0 && isListe==='true') || (item.nb==0 && $container.attr('data-name') === "nomCode")){
        inputDisabled='disabled';
        className+= ' disabled-check';
          // Dans le cas où l'on ajoute la propriété disabled sur une facette et que le nombre de résultat associé à cette dernière est égal à 0
          // On la décoche
          if(item.nb == 0){
            item.checked = "";
          }
      }
    }
    var divChoice = $('<div class="search-choice"></div>');
    var subDiv = $('<div></div>').addClass(className + ' ' + collapse);
    var inputElem =$('<input>').addClass( 'form-check-input ' + indeterminate +  ' '+facetteInputClass );
    inputElem.attr({
      id: item.id,
      type: item.type,
      name: name,
      value: item.value
    });
    if(item.checked=='checked'){
      inputElem.prop("checked", true);
    }
    if(inputDisabled=='disabled'){
      inputElem.prop("disabled", true);
    }
    subDiv.append(inputElem);
    var labelElem = $('<label></label>').addClass('form-check-label').html(label).attr('for', item.id);
    if(isFacette){
      labelElem.attr('role','button').attr('tabindex','0');
      var pressed = false;
      if (item.checked=='checked') {
        pressed = true;
      }
      labelElem.attr('aria-pressed', pressed);
    }
    if(inputDisabled=='disabled'){
      labelElem.attr('aria-disabled','true');
    }
    subDiv.append(labelElem);
    if (listChildsOk != null && item.childs.length > 0) {
      var idFieldset = 'fieldset-' + item.id;
      var opened = $.inArray(item.id,listOpenedElem)>=0;

      if (regex == null) {
        var childButton = $('<button></button>').addClass('form-check-collapsible-cta js-collapsible-cta')
          .attr({
            type: 'button',
            'aria-controls': idFieldset,
            'aria-expanded': opened
          });
        var spanIcon = $('<span class="icon" aria-hidden="true"></span>');
        childButton.append(spanIcon);

        var spanHelp = $('<span class="hidden-element">Afficher/masquer les sous-éléments</span>');
        childButton.append(spanHelp);
      }
      subDiv.append(childButton);
      var childElement = $(addChilds(listChildsOk, item.value, regex, item.label, idFieldset,isFacette,isListe,opened));
      subDiv.append(childElement);
    }
    divChoice.append(subDiv);
    $content.append(divChoice);
  });

  // Bug d'affichage IE : si la facette est vide, on ajoute un span vide pour que la facette s'affiche correctement
  if ($content.children().length === 0) {
    $content.append('<span></span>');
  }
  setIndeterminateState($container);

  // [ALM-234] : si on maj la facette, on maj le checkbox select all de la facette
  //enableDisableBtnAllOfFacet($content, name);
  enableDisableBtnAllOfFacets();
}

//Fonction globale qui met à jour les éléments du DOM qui sont identifiés en indeterminate
function setIndeterminateState($container){
  $container.find('.form-check-input').each(function() {
    if( $(this).hasClass('indeterminateInput')) {
      this.indeterminate = true;
      $(this).next('label[role="button"]').attr('aria-pressed', 'mixed');
    } else {
      this.indeterminate = false;
    }
  });
}

//Fonction appelé à chaque clic/modification de la valeur d'une case à coché
function setChangeHandler($this, $container, listAll){
  var isIndeterminate = false;
  var nbChecked = 0;
  $this.indeterminate =false;
  //Je met à jour tous mes enfants
  if($($this).is(':checked')){
    //Si je suis checké je check tous les enfants
    $($this).siblings('fieldset').find('.form-check-input').each(function(){
      this.indeterminate =false;
      $(this).prop('checked',true);
    });
  }else{
    //Sinon je les décoche
    $($this).siblings('fieldset').find('.form-check-input').each(function(){
      this.indeterminate =false;
      $(this).prop('checked',false);
    });
  }
  var myElemParent = null;
  //On récupère l'élément parent dans la liste global si il existe
  $.each(listAll, function(index, item){
    if(item.id===$($this).closest('fieldset').prevAll('.form-check-input').first().attr('id')){
      myElemParent = item;
    }
  });

  //Si je suis le fils d'un élément on met à jour mon parent
  if(myElemParent!=null){
    //On détermine le nombre d'enfant checké
    $($this).closest('fieldset').find('.form-check-input').each(function(){
      if($(this).is(':checked')){
        nbChecked++;
        isIndeterminate=true;
      }
    });

    //Si j'ai au moins un enfant de checké mais pas tous alors je suis en status indeterminate
    if(isIndeterminate && myElemParent.childs.length!==nbChecked){
      $($this).closest('fieldset').prevAll('.form-check-input').first().addClass('indeterminateInput');
      $($this).closest('fieldset').prevAll('.form-check-input').first().prop('checked', false);
    }else{

      //Sinon je ne suis pas en indeterminate
      $($this).closest('fieldset').prevAll('.form-check-input').first().removeClass('indeterminateInput');

      //Si tous les enfants sont cochés je suis checké sinon je suis non checké
      if(myElemParent.childs.length===nbChecked){
        $($this).closest('fieldset').prevAll('.form-check-input').first().prop('checked', true);
      }else if(nbChecked===0){
        $($this).closest('fieldset').prevAll('.form-check-input').first().prop('checked', false);
      }
    }

    //Appel de la fonction globale qui met à jour les éléments indeterminate dans le dom
    setIndeterminateState($container);
  }
}

function initSearchProximity() {
    $('.search-select.type-word .form-check-input:checked').each(function() {
        var $radio = $(this);
        updateProximity($radio);
    });

    $('body').on('change', '.search-select.type-word .form-check-input', function() {
        var $radio = $(this);
        if ($radio.is(':checked')) {
            updateProximity($radio);
        }
    });
}

function updateProximity($radio) {
    var $container = $radio.closest('.form-radio');
    var $proximity = $container.find('.search-proximity');

    var $others = $container.siblings('.form-radio').find('.search-proximity');

    $proximity.show();
    $proximity.attr('aria-hidden','false');
    $others.hide();
    $others.attr('aria-hidden','true');
}

function initSearchCriterion() {
    $('.search-filter-criterion-title .form-check-input:checked').each(function() {
        var $radio = $(this);
        updateSearchCriterion($radio);
    });
    $('body').on('change', '.search-filter-criterion-title .form-check-input', function() {
        var $radio = $(this);
        if ($radio.is(':checked')) {
            updateSearchCriterion($radio);
        }
    });
}

function updateSearchCriterion($radio) {
    var $container = $radio.closest('.search-filter-criterion');
    var $content = $container.find('.search-filter-criterion-content');

    var $others = $container.siblings('.search-filter-criterion').find('.search-filter-criterion-content');

    // enable all interactive elements
    $content.find('input, button').prop('disabled', false);
    $content.find('.filter-autocomplete-content').removeAttr('tabindex');

    // disable all interactive elements in other criterion
    $others.find('input, button').prop('disabled', true);
    // add tabindex -1 because the overflow scroll makes it focusable
    $content.find('.filter-autocomplete-content').attr('tabindex', '-1');
}

function loadFieldForResultSearch(){
  var fieldList = $(".col-left-header").find(".result-search-field");
  if(fieldList.length){
    var baseSelected = fieldList.data('base');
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
    }
  }
}

// Fermer automatiquement les collapsibles à choix unique, dès le clic sur un choix
var eventclick = 0;
function initClickAndArrowEventOnSelect(){
  //  Gestion de la navigation clavier (flèches) dans les boutons radios, qui déclenche un click par défaut (pas de lien entre la target du keydown et celle du click (radio de destination), donc on écoute pour tous les radios qui sont dans un système avec autoclose, qu'il soit true ou false)
  $('body').on('keydown', '.form-radio .form-check-input[data-autoclose]', function(event){
    if(event.which === 37 || event.which === 38 || event.which === 39 || event.which === 40){
      eventclick++;
    }
  });

  $('body').on('click', '.form-radio .form-check-input[data-autoclose]', function(event){
    if($(this).attr('data-autoclose') === 'true') {
      eventclick++;
      var select = $($(this).closest('.js-collapsible'));
      setTimeout(function(){
        closeCollapsibleAfterClick(select);
      }, 100);
    } else {
      // Pour les radios en data-autoclose=false, éviter la fermeture et remettre à zéro
      eventclick = 0;
    }
  });
}
function closeCollapsibleAfterClick(elem){
  // Ne fermer que s'il s'agit d'un "vrai clic" (1 seul click = à la souris), pas avec les flèches clavier (double-événement click)
  if(eventclick > 0 && eventclick < 2){
    closeCollapsible(elem);
  }
  eventclick = 0;
}


function initSearchFacetSubmit() {
    $('body').on('click', '.search-facet-submit', function () {
        $('.js-hide-col-in').trigger('click');
    });
}

// add a status message when results & facets are updated
function updateSearchLive() {
    var $container = $('.search-facet-live')
    var $msg = $('<p>La liste de résultats et les filtres ont été mis à jour.</p>');
    $container.append($msg);
    window.setTimeout(function() {
        $container.empty();
    }, 1000);
  updateNbResultHidden();
}


function initSearchTagFilter() {
    $('.search-filter').each(function() {
        var $filter = $(this);
        updateSearchTagFilter($filter);
    });
    $('body').on('click change', '.search-filter input', function(event) {
      // avoid triggering it twice (because "click" sometimes triggers "change", i.e. for checkboxes)
        event.stopImmediatePropagation();
        var $filter = $(this).closest('.search-filter');
        // let the updates actions happen before checking the inputs
        window.setTimeout(function() {
          updateSearchTagFilter($filter);
        }, 100);
    });
    $('body').on('click change', '.search-filter option', function(event) {
      // avoid triggering it twice (because "click" sometimes triggers "change", i.e. for checkboxes)
        event.stopImmediatePropagation();
        var $filter = $(this).closest('.search-filter');
        // let the updates actions happen before checking the inputs
        window.setTimeout(function() {
          updateSearchTagFilter($filter);
        }, 100);
    });
    $('body').on('click', '.search-filter button', function(event) {
        var $filter = $(this).closest('.search-filter');
        // let the updates actions happen before checking the inputs
        window.setTimeout(function() {
            updateSearchTagFilter($filter);
        }, 100);
    });

// [ALM-939][Mantis-13105] Recherche avancée / "entrée" = submit
    $(".form-advanced-search .search-filter .search-filter-criterion .search-filter-criterion-content .search-text input[class='form-control']").on("keypress", function(event){
        if (event.which == 13 && !$(".launch-search-btn").attr("disabled")) {
            if($(".search-remove").length>0) {
                $(".search-input input").attr("data-validation","required");
            }else {
                $(".search-input input").removeAttr("data-validation");
            }
            var isInputErrorsValidator = isValidForm($(".search-input"), true);
            if (isInputErrorsValidator == false) {
                event.preventDefault();
            } else {
                generateQuery();
            }
        } else if (e.keyCode == 13){
            checkOtherErrors($(".search-input"),true);
        }
    });

    focusOn();
}

function updateSearchTagFilter($filter) {
    var countInputActive = 0;
    var $filterTitle = $filter.find('.search-filter-title');
    $filter.find('input').each(function() {
      var $input = $(this);
      // if it's NOT the radio button in .search-filter-criterion-title
      if ($input.closest('.search-filter-criterion-title').length == 0) {
          // if it's a filled text/date input, but NOT the one from filter-autocomplete
          if (($input.is('.form-control') || $input.is('.input-date')) && $input.val() !== '' && $input.closest('.filter-autocomplete').length == 0) {
              countInputActive++;
          // or if it's a checked radio/checkbox
          } else if ($input.is(':checked')) {
              countInputActive++;
            // or if it's a selected option
          } else if ($input.is(':selected') && $input.is('option')) {
              countInputActive++;
          } else if ($input.attr("id")=="pdcSearchArbo" && $input.val()!=='' && $('#pdcError').length==0) { // or if pdc input is filled
              countInputActive++;
          }
      }
    });
    $filter.find('select.form-select-multiple > option').each(function() {
        var $input = $(this);
        // if it's NOT the radio button in .search-filter-criterion-title
        if ($input.closest('.search-filter-criterion-title').length == 0) {
            if ($input.is(':selected') && $input.is('option')) {
                countInputActive++;
            }
        }
    });

    // if there is an active filter, show tag & add title accordingly
    if (countInputActive > 0) {
        $filter.addClass('is-active');
        var text = $filterTitle.text().trim().replace(/\r?\n|\r/g, ' ').replace(/\s+/g, ' ');
        $filterTitle.attr('title', text);
    // if not, remove both
    } else {
        $filter.removeClass('is-active');
        $filterTitle.removeAttr('title');
    }

    // [ALM-234] : initialiser le btn all check de la facette
    enableDisableBtnAllOfFacets();
}

/**
 * From markjs.io : https://github.com/julmot/mark.js/blob/master/dist/jquery.mark.js
 */
function createDiacriticsRegExp(str, caseSensitive) {
  var sens = caseSensitive ? '' : 'i'
  var dct = caseSensitive ? ['aàáảãạăằắẳẵặâầấẩẫậäåāą', 'AÀÁẢÃẠĂẰẮẲẴẶÂẦẤẨẪẬÄÅĀĄ', 'cçćč', 'CÇĆČ', 'dđď', 'DĐĎ', 'eèéẻẽẹêềếểễệëěēę', 'EÈÉẺẼẸÊỀẾỂỄỆËĚĒĘ', 'iìíỉĩịîïī', 'IÌÍỈĨỊÎÏĪ', 'lł', 'LŁ', 'nñňń', 'NÑŇŃ', 'oòóỏõọôồốổỗộơởỡớờợöøō', 'OÒÓỎÕỌÔỒỐỔỖỘƠỞỠỚỜỢÖØŌ', 'rř', 'RŘ', 'sšśșş', 'SŠŚȘŞ', 'tťțţ', 'TŤȚŢ', 'uùúủũụưừứửữựûüůū', 'UÙÚỦŨỤƯỪỨỬỮỰÛÜŮŪ', 'yýỳỷỹỵÿ', 'YÝỲỶỸỴŸ', 'zžżź', 'ZŽŻŹ'] : ['aàáảãạăằắẳẵặâầấẩẫậäåāąAÀÁẢÃẠĂẰẮẲẴẶÂẦẤẨẪẬÄÅĀĄ', 'cçćčCÇĆČ', 'dđďDĐĎ', 'eèéẻẽẹêềếểễệëěēęEÈÉẺẼẸÊỀẾỂỄỆËĚĒĘ', 'iìíỉĩịîïīIÌÍỈĨỊÎÏĪ', 'lłLŁ', 'nñňńNÑŇŃ', 'oòóỏõọôồốổỗộơởỡớờợöøōOÒÓỎÕỌÔỒỐỔỖỘƠỞỠỚỜỢÖØŌ', 'rřRŘ', 'sšśșşSŠŚȘŞ', 'tťțţTŤȚŢ', 'uùúủũụưừứửữựûüůūUÙÚỦŨỤƯỪỨỬỮỰÛÜŮŪ', 'yýỳỷỹỵÿYÝỲỶỸỴŸ', 'zžżźZŽŻŹ'];
  var handled = [];
  str.split('').forEach(function (ch) {
    dct.every(function (dct) {
      if (dct.indexOf(ch) !== -1) {
        if (handled.indexOf(dct) > -1) {
          return false;
        }
        str = str.replace(new RegExp('[' + dct + ']', 'gm' + sens), '[' + dct + ']');
        handled.push(dct);
      }
      return true;
    });
  });
  return str;
}

function initJurisBulletin(){

  var $input = $("input[name='cassationTypePublicationBulletin'][value='T']");
  if($input.is(":checked")){
    $('#searchJuriAnneeBulletinFieldset').show();
    $('#searchJuriNumeroBulletinFieldset').show();
    $('#searchJuriAnneeBulletinFieldset').attr('aria-hidden','false');
    $('#searchJuriNumeroBulletinFieldset').attr('aria-hidden','false');
  }else{
    $('#searchJuriAnneeBulletinFieldset').hide();
    $('#searchJuriAnneeBulletin').val('');
    $('#searchJuriNumeroBulletinFieldset').hide();
    $('#searchJuriNumeroBulletin').val('');
    $('#searchJuriAnneeBulletinFieldset').attr('aria-hidden','true');
    $('#searchJuriNumeroBulletinFieldset').attr('aria-hidden','true');
  }


}

/*
  Méthode permettant de supprimer les occurrences d'un paramètre dans l'url
*/
function removeUrlParam(key, sourceURL) {
    var rtn = sourceURL.split('?')[0],
        param,
        params_arr = [],
        queryString = (sourceURL.indexOf('?') !== -1) ? sourceURL.split('?')[1] : '';
    if (queryString !== "") {
        params_arr = queryString.split('&');
        for (var i = params_arr.length - 1; i >= 0; i -= 1) {
            param = params_arr[i].split('=')[0];
            if (param === key) {
                params_arr.splice(i, 1);
            }
    }
    if (params_arr.length > 0) {
      rtn = rtn + '?' + params_arr.join('&');
    }
    }
    return rtn;
}

function stripListFromEmptyParam(listOfParams) {
  var rtn = '',
    paramValue,
    params_arr = [],
    queryString = (listOfParams.indexOf('?') !== -1) ? listOfParams.split('?')[1] : listOfParams;

  if (queryString !== "") {
    params_arr = queryString.split('&');

    if (params_arr.length > 0) {

      for (var i = params_arr.length - 1; i >= 0; i -= 1) {

        paramValue = params_arr[i].split('=')[1];

        if (paramValue!== undefined && paramValue.length <=0) {
          params_arr.splice(i, 1);
        }
      }
      rtn = params_arr.join('&');
    }

  }
  return rtn;
}



function initPreciseSearchButton() {
  var i = 0;
  var $select = $("#fonds");
  $select.find('.form-check-input:checked').each(function(index, filter) {
      i++;
  });
  if(i===1) {
    $('.search-resume-modify-precise').show();
  } else {
    $('.search-resume-modify-precise').hide();
  }
}

function initLinkSeeAllArticles() {
    $('.seeAllArticles a').each(function() {
      var link = $(this).attr('href'),
        regex = /[?&]etatArticle=([^&#]*)/g,
        match,
        regex2 = /[?&]numArticle=([^&#]*)/g,
        match,
        match2;
      if (link) {
        while ((match = regex.exec(window.location.search)) !== null) {
          link += '&etatArticle=' + encodeURIComponent(match[1]);
        }
        while ((match2 = regex2.exec(window.location.search)) !== null) {
          link += '&numArticle=' + encodeURIComponent(match2[1]);
        }
        $(this).attr('href', link);
      }
    });
}

function mobileToggleAutocomplete(options) {
  var resizeDelay = 50;
  var resizeTimer = null;

  $(window).resize(function(){
    if (resizeTimer !== null) {
      clearTimeout(resizeTimer);
    }
    resizeTimer = setTimeout(function() {
      if(window.matchMedia("screen and (min-width: 75em)").matches) {
            if($("#query").closest($(".easy-autocomplete")).length == 0){
              $("#query").easyAutocomplete(options);
            }
            if($("#query-result").closest($(".easy-autocomplete")).length == 0){
              $("#query-result").easyAutocomplete(options);
            }
          }
          else{
            if($("#query").closest($(".easy-autocomplete")).length){
              var queryWithoutAutocomplete = $("#query").clone();
              $("#query").closest($(".easy-autocomplete")).replaceWith(queryWithoutAutocomplete);
            }
            if($("#query-result").closest($(".easy-autocomplete")).length){
              var queryWithoutAutocomplete = $("#query-result").clone();
              $("#query-result").closest($(".easy-autocomplete")).replaceWith(queryWithoutAutocomplete);
            }
          }
    }, resizeDelay);

    })
}

//Initialise la démo selon la page actuelle et les cookies sur le poste de l'utilisateur
function initDemoOnboarding(startDemoClicked = false) {

  const urlDemoResources = '/demoJson/'
  var currentUrl = window.location.pathname

  //Mapping entre l'url sur laquelle arrive l'utilisateur, le chemin vers le fichier json associé, et le nom du cookie correspondant à crééer
  var urlMappingList = [
    {
      "url": "^\/$",
      "urlJson": urlDemoResources + '000-accueil.json',
      "cookie": "lf-demo-accueil"
    },
    {
      "url": "^\/recherche",
      "urlJson": urlDemoResources + '001-recherche-avancee.json',
      "cookie": "lf-demo-recherche-avancee"
    },
    {
      "url": "^\/search\/all",
      "urlJson": urlDemoResources + '100-rr-transverse.json',
      "cookie": "lf-demo-rr-transverse"
    },
    {
      "url": "^\/search\/code",
      "urlJson": urlDemoResources + '101-rr-codes.json',
      "cookie": "lf-demo-rr-codes"
    },
    {
      "url": "^\/search\/lois",
      "urlJson": urlDemoResources + '102-rr-textes-consolides.json',
      "cookie": "lf-demo-rr-textes-consolides"
    },
    {
      "url": "^\/search\/jorf",
      "urlJson": urlDemoResources + '103-rr-jorf.json',
      "cookie": "lf-demo-rr-jorf"
    },
    {
      "url": "^\/search\/constit",
      "urlJson": urlDemoResources + '104-rr-jurisprudence-constitutionnelle.json',
      "cookie": "lf-demo-rr-jurisprudence-constitutionnelle"
    },
    {
      "url": "^\/search\/cetat",
      "urlJson": urlDemoResources + '105-rr-jurisprudence-administrative.json',
      "cookie": "lf-demo-rr-jurisprudence-administrative"
    },
    {
      "url": "^\/search\/juri",
      "urlJson": urlDemoResources + '106-rr-jurisprudence-judiciaire.json',
      "cookie": "lf-demo-rr-jurisprudence-judiciaire"
    },
    {
      "url": "^\/search\/circ",
      "urlJson": urlDemoResources + '107-rr-circulaires.json',
      "cookie": "lf-demo-rr-circulaires"
    },
    {
      "url": "^\/search\/kali",
      "urlJson": urlDemoResources + '108-rr-conventions-collectives.json',
      "cookie": "lf-demo-rr-conventions-collectives"
    },
    {
      "url": "^\/search\/acco",
      "urlJson": urlDemoResources + '109-rr-accords-entreprises.json',
      "cookie": "lf-demo-rr-accords-entreprises"
    },
    {
      "url": "^\/codes\/texte_lc",
      "urlJson": urlDemoResources + '200-consult-codes-sommaire.json',
      "cookie": "lf-demo-consult-codes-sommaire"
    },
    {
      "url": "^\/codes\/section_lc",
      "urlJson": urlDemoResources + '201-consult-codes-section.json',
      "cookie": "lf-demo-consult-codes-section"
    },
    {
      "url": "^\/codes\/article_lc",
      "urlJson": urlDemoResources + '202-consult-codes-article.json',
      "cookie": "lf-demo-consult-codes-article"
    },
    {
      "url": "^\/loda\/id",
      "urlJson": urlDemoResources + '210-consult-textes-consolides-texte.json',
      "cookie": "lf-demo-consult-textes-consolides-texte"
    },
    {
      "url": "^\/loda\/article_lc",
      "urlJson": urlDemoResources + '211-consult-textes-consolides-article.json',
      "cookie": "lf-demo-consult-textes-consolides-article"
    },
    {
      "url": "^\/conv_coll\/id\/KALICONT",
      "urlJson": urlDemoResources + '220-consult-conventions-collectives-sommaire.json',
      "cookie": "lf-demo-consult-conventions-collectives-sommaire"
    },
    {
      "url": "^\/conv_coll\/id\/KALITEXT",
      "urlJson": urlDemoResources + '221-consult-conventions-collectives-texte-base.json',
      "cookie": "lf-demo-consult-conventions-collectives-texte-base"
    },
    {
      "url": "^\/conv_coll\/id\/KALISCTA",
      "urlJson": urlDemoResources + '222-consult-conventions-collectives-texte-base-section.json',
      "cookie": "lf-demo-consult-conventions-collectives-texte-base-section"
    },
    {
      "url": "^\/conv_coll\/(article|id\/KALIARTI)",
      "urlJson": urlDemoResources + '223-consult-conventions-collectives-texte-base-article.json',
      "cookie": "lf-demo-consult-conventions-collectives-texte-base-article",
      "regex": /(?:conv_coll\/id\/)((.[\s\S]*))(?:\?)/g
    },
    {
      "url": "^\/jorf\/jo",
      "urlJson": urlDemoResources + '230-consult-jorf.json',
      "cookie": "lf-demo-consult-jorf"
    }
  ]


  // On récupère le mapping associé à l'url actuelle, s'il en existe pas, la méthode renvoie undefined
  // Le caractère "^" permet de faire une regex à partir du début du mot
  urlMapping = urlMappingList.find(element => currentUrl.match(element.url))

  // CAS PARTICULIER
  // Si l'url est du même type que celle du texte de base
  // Et qu'on est dans le cas d'un Texte attaché ou Texte salaire, doit être traité comme une section de texte de base,
  // On modifie le mapping en conséquence
  if(urlMapping !== undefined && urlMapping.urlJson === urlDemoResources + '221-consult-conventions-collectives-texte-base.json'){
    var typeTexte = document.querySelector("#liste-sommaire-noeud > li.montrer-noeud > a")

    if(typeTexte !== null &&
        ( typeTexte.innerHTML.substr(0,15) === "Textes Attachés"
          || typeTexte.innerHTML.substr(0,15) === "Textes Salaires"))
    {
      urlMapping = urlMappingList.find(element => element.urlJson === urlDemoResources + '222-consult-conventions-collectives-texte-base-section.json')
    }
  }
  // Si on ne trouve pas de mapping, c'est que la page n'est pas concernée par la démo
  if(urlMapping !== undefined){
    // Affichage du bouton d'affichage de l'aide sur les pages concernées
    $(".start-demo-block").css("display", "inline-block")
    $(".display-demo-mobile").css("display", "block")

    // Vérification des cookies de l'utilisateur pour vérifier s'il a déjà visité la page
    // [ALM-742][Mantis-12914] gestion du onboarding au chargement de la page
    if(startDemoClicked || (displayOnboarding && getCookie(urlMapping.cookie) === "")){
      startIntroJs(urlMapping.urlJson,urlMapping.regex)
    }
    // Création ou raffraichissement du cookie s'il existe déjà
    setCookieDemo(urlMapping.cookie, "1")
  }
}

function removeDataAnchor(ancor){
  if (ancor){
    if(ancor.lastIndexOf('LEGISCTA', 0) === 0){
      var el = document.querySelector("main [id='"+ancor+"']");
      if (el){
        el.removeAttribute('id');
      }
    }
    else{
      var el = document.querySelector("main [data-anchor='"+ancor+"']");
      if (el){
        el.removeAttribute('data-anchor');
      }
    }
  }
}

//Démarre la démo
function startIntroJs(urlDemo,regex){

  if (regex){
    var matches = regex.exec(window.location.href);
    if (matches && matches!== undefined && matches.length>0){
      removeDataAnchor(matches[1]);
    }
  }

  else if (window.location.hash){
    var hash= window.location.hash.replace('#','');
    if (hash){
      removeDataAnchor(hash);
    }
  }

  $.ajax({
        headers: {
            Accept: "text/html, application/xhtml+xml",
            "Content-Type": "text/html, application/xhtml+xml"
          },
        url : urlDemo,
        type : 'GET',
        dataType: 'json',
        success : function(result, statut){
          var intro = introJs();
          var nextLabel = "Suivant";
          var prevLabel = "Précédent";
          var doneLabel = "Fermer";
          var skipLabel = "Fermer";

          // On retire les éléments de la liste dont le tag "element", s'il existe, ne pointe pas vers un élément de la page en cours
          result = {
              steps: result.steps.filter(function(obj) { return !obj.element || ($(obj.element).length && $(obj.element).is(":visible"))}),
              nextLabel: nextLabel,
              prevLabel: prevLabel,
              doneLabel: doneLabel,
              skipLabel: skipLabel,
              highlightClass: 'demo-helper-layer',
              helperElementPadding: 30,
              tooltipPosition: "bottom",
              scrollTo: "tooltip",
              scrollPadding: 50,
              overlayOpacity: 0.4,
              disableInteraction: true
          }

          if(result.steps.length){
            intro.setOptions(result);
            intro.start();
          }
        },
        error: function(result, status, erreur){
          console.log("Fichier de démo introuvable ou erroné")
        }
  })
}


// Crée un cookie avec le nom cname, la valeur cvalue, et durée de vie de 13 mois (cf CNIL)
function setCookieDemo(cname, cvalue) {
  var today = new Date();
  var d = new Date(today.setMonth(today.getMonth()+13))
  var expires = "expires="+ d.toUTCString();
  document.cookie = cname + "=" + cvalue + ";" + expires + ";path=/;secure";
}

// [ALM-1117] Creation d'une fonction qui permet de creer des cookies
function setCookie(cname, cvalue, month_number) {
  var today = new Date();
  var d = new Date(today.setMonth(today.getMonth() + month_number))
  var expires = "expires="+ d.toUTCString();
  document.cookie = cname + "=" + cvalue + ";" + expires + ";path=/;secure";
}

function getCookie(cname) {
  var name = cname + "=";
  var decodedCookie = decodeURIComponent(document.cookie);
  var ca = decodedCookie.split(';');
  for(var i = 0; i <ca.length; i++) {
    var c = ca[i];
    while (c.charAt(0) == ' ') {
      c = c.substring(1);
    }
    if (c.indexOf(name) == 0) {
      return c.substring(name.length, c.length);
    }
  }
  return "";
}

//[ALM-234] : permet de selectionner [checked, dischecked] tous les filters de la facette
function selectAllfilterOfFacet(idFacet){
  idFacet = getfacetteNameOfBloc(idFacet);
  var $chBoxALLContentDefault = $(".chboxALL-content-"+idFacet);
  var isChBoxALLContentExist = $chBoxALLContentDefault.length?true:false;

  if(isChBoxALLContentExist){
    var $chBoxALLContent = $chBoxALLContentDefault.find(".search-filter-criterion-content").find(".filter-autocomplete").find(".filter-autocomplete-content");
    isChBoxALLContentExist = $chBoxALLContent.length?true:false;
    if(isChBoxALLContentExist){
      // verifier si le bouton all de la facette est coché/décoché
      var isFacetteAllChecked = $("#select-filter-all-"+idFacet).prop("checked");

      // cocher/decocher tous les inputs de l'element
      var $allSearchChoiceInput = $chBoxALLContent.find(".search-choice").find(".form-check").find(".form-check-input");
        Array.from($allSearchChoiceInput).forEach(function(element) {
          element.checked = (isFacetteAllChecked)?"checked":false;
        });

        // passer tous les attributs de l'element aria-pressed à true/false
        var $allSearchChoiceLabel = $chBoxALLContent.find(".search-choice").find(".form-check").find(".form-check-label");
        Array.from($allSearchChoiceLabel).forEach(function(element) {
          element.setAttribute("aria-pressed", isFacetteAllChecked);
        });

        // actualisation de la facette
        var soumission =  "/search";
        var myFacetteDefault = null;
      var $container = $(".chboxALL-content-"+idFacet).find(".search-filter-criterion-content").find(".filter-autocomplete");
      $container.each(function(){
        myFacette = $(this);
        myFacetteDefault = myFacette;
        myFacetteNotReload = $(this);
          removeDisabledAttribute();
          majFacetHTML($(this), false);
        soumission = $(this).attr("data-url");
        facetteSoumission(soumission);
        });

      // maj toutes les facettes afin d'éliminer les facettes désactivées
      $(".filter-autocomplete").each(function(){
        myFacette = $(this);
        removeDisabledAttribute();
          majFacetHTML($(this), false);
      });

      // soumettre à nouveau la facette au cas ou, il y'aurait une facette qui serait désactivée
      myFacette = myFacetteDefault
      removeDisabledAttribute();
      facetteSoumission(soumission);
      myFacette=null;
    }
  }
}

//[ALM-234] : permet de [enabled, disabled, checked, dischecked] le btn select All de la facette
function enableDisableBtnAllOfFacets(){
  // si tous les checkbox de la facette sont cochés, on coche aussi celui du btn all
  $('.facetteCheckboxALL').each(function() {
    var $this = $(this);
    var facetteName = $this.attr('data-name');
    var isSelectAllFacetteExist = $("#select-filter-all-"+facetteName).length?true:false;

    if(isSelectAllFacetteExist){
      var $inputCheckbox = $this.find('.filter-autocomplete-content').find('.search-choice').find('.form-check').find('.form-check-input');
      var isChecked = true;
      var isAllDisabled = 0;
      var i = 0;

      $inputCheckbox.each(function() {
        i = i+1;
        var isDisabled = $(this).is(':disabled');
        // si on moins un des checkbox est decoché, alors on décoche le btn select All
        if(isChecked && !isDisabled){
          if($(this).prop("name")!="cassDecisionAttaquee"){
            isChecked = $(this).prop("checked");
          }
        }
        // si tous les checkbox sont desactivés, alors on décoche/desactive le btn select All
//				if(isDisabled){
        if(isDisabled || $(this).prop("name")=="cassDecisionAttaquee"){
          isAllDisabled = isAllDisabled + 1;
        }
          });

      // si la facette est vide, on désactive btn all
      if(i==0){
        $("#select-filter-all-"+facetteName).prop('checked', false);
        $("#select-filter-all-"+facetteName).prop('disabled', true);
      } else if(i==isAllDisabled){
        // si tous les checkbox de la facette sont decochés,
        // désactiver le btn select All
        $("#select-filter-all-"+facetteName).prop('checked', false);
        $("#select-filter-all-"+facetteName).prop('disabled', true);
        // les enlevés du link ainsi que dans la facette
        $this.find(".filter-autocomplete").attr('data-autocomplete', "[]");
        var $content = $this.find('.filter-autocomplete-content');
        $content.html('');
        $content.append('<span></span>');
        // soumettre à nouveau avec les bons elements
//				soumission = $this.find(".filter-autocomplete").attr("data-url");
//				facetteSoumission(soumission);
      }else{
        $("#select-filter-all-"+facetteName).prop('checked', isChecked);
        $("#select-filter-all-"+facetteName).prop('disabled', false);
      }
    }
  });

  // update select title/label according to the selected radios/checkboxes
  updateDateIconSearch();
}

//[ALM-234] : permet de [dischecked] le btn select All de la facette
function disCheckedBtnAllOfFacet(elemFacette){
  // si on click sur reinitialiser, ou que l'on coche sur un checkbox, on decoche le checkbox select all de la facette
  if(elemFacette!=null){
    var facetteName = elemFacette.attr('data-name');
    facetteName = getfacetteNameOfBloc(facetteName);

    var isSelectAllFacetExist = $("#select-filter-all-"+facetteName).length?true:false;
    if(isSelectAllFacetExist){
      $("#select-filter-all-"+facetteName).prop('checked', false);
    }
  }
}


function getfacetteNameOfBloc(facetteName){
  // pour les differents blocs, recuperer le bon #id du bouton all
  if(facetteName=="cassDecision" || facetteName=="cassFormation" || facetteName=="cassDecisionAttaquee"){
    return "cassPubliBulletin";
  }
  return facetteName;
}

//[ALM-234] : permet de permet de mettre à jour l'icon bleu
function updateDateIconSearch(){
  $('.search-filter').each(function() {
        var $filter = $(this);
        var $filterTitle = $filter.find('.search-filter-title');
        var $facetteCheckboxALL = $filter.find(".facetteCheckboxALL");
        var isFacetteCheckboxALLExist = $facetteCheckboxALL.length?true:false;
        if(isFacetteCheckboxALLExist){
          var facetteName = $facetteCheckboxALL.attr('data-name');
        var checkboxVal= $("#select-filter-all-"+facetteName);

          if (!checkboxVal.prop('checked') && checkboxVal.prop('disabled')) {
              $filter.removeClass('is-active');
              $filterTitle.removeAttr('title');
          }
        }
    });
}


//[ALM-240] : function qui ajoute les parametres de la recherche
function addSearchParameterToLink(id) {
  /** initialisation des variables **/
    var locationHrefOrigin = window.location.href;										// www.localhost:8000/search/code?tab_selection=code&searchField=ALL&query=conve?tion
    var locationHref = window.location.href;
    var linkHrefDefault = $("#"+id).attr("href");										// www.hrefurl.com/#CONV001?highlight=conve?tion
    var hrefDftTab = linkHrefDefault.split(/\?(.+)/);									// [www.hrefurl.com/#CONV001, highlight=conve?tion]
    var linkHrefHostName = hrefDftTab[0];												// www.hrefurl.com/#CONV001
    var linkHrefSharp = "";
    var LinkHrefNewAdresse = "";

  /** recuperation de l'@ du lien, et son #id => [www.hrefurl.com/#CONV001] **/
    if(!linkHrefHostName.includes("#") && typeof hrefDftTab[1] !=='undefined' && hrefDftTab[1] !=="" && hrefDftTab[1].includes("#")){
      linkHrefHostName = linkHrefHostName + "#" + hrefDftTab[1].split("#")[1];
    }
    linkHrefHostName = linkHrefHostName.replace("/#", "#");								// www.hrefurl.com#CONV001
    var hostNameTab = linkHrefHostName.split("#"); 										// [www.hrefurl.com, CONV001]
    linkHrefSharp = (typeof hostNameTab[1] !=='undefined')?hostNameTab[1]:""; 			// CONV001
    linkHrefHostName = hostNameTab[0];													// www.hrefurl.com

  /** Suppression de certains parametres se trouvant dans la barre d'adresse **/
    if(locationHref.includes("isAbrogated=")){											// isAbrogated
      locationHref = locationHref.replace("&isAbrogated=true", "");
      locationHref = locationHref.replace("isAbrogated=true", "");
    }
    if(linkHrefDefault.includes("highlight=")){											// highlight
      locationHref=deleteParmeterAndValueInsideHref(locationHref, "highlight");
    }
    locationHref=deleteParmeterAndValueInsideHref(locationHref, "redirectionFrom"); 	// redirectionFrom
    locationHref=deleteParmeterAndValueInsideHref(locationHref, "anchor"); 				// anchor

  /** isAbrogated Gestion **/
    var isAbrogated = "";
    if(typeof hrefDftTab[1] !=='undefined' && hrefDftTab[1] !=="" && hrefDftTab[1].includes("isAbrogated=")){
      var texte = hrefDftTab[1].replace("&", "#").replace("/#", "#");
      isAbrogated = "isAbrogated="+(texte.split("isAbrogated=")[1]).split(/\#(.+)/)[0]+"&";
    }

  /** Highlight Gestion **/
    var parameter = locationHref.split(/\?(.+)/);										// [www.localhost:8000/search/code, tab_selection=code&searchField=ALL&query=conve?tion, ]
    var highlight = null;
    var highlightTab = linkHrefDefault.split("highlight=");								// [www.hrefurl.com/#CONV001?, conve?tion, ]
    /*
    if(typeof highlightTab[1] !=='undefined' && highlightTab[1] !==""){					// [ALM-710] ne plus afficher le highlight au niveau des liens et urls
      highlight = highlightTab[1];
      if(highlight.includes("#")){
        highlight = highlight.replace("/#", "#");
        highlight = highlight.split("#")[0];
      }
      highlight = "highlight="+encodeURI(decodeURI(highlight.split("&")[0]));			// sauvegarde du highlight => "highlight=conve?tion"
    }*/

    if(typeof parameter[1] !=='undefined' && parameter[1] !==""){
      if(linkHrefHostName[linkHrefHostName.length-1]=="/")							// si le dernier caractere est "/", on le supprime
        linkHrefHostName = linkHrefHostName.substring(0,linkHrefHostName.length-1);	// www.hrefurl.com

      if(highlight===null || parameter[1].includes(highlight))							// si highlight deja present, on le recopie pas
        LinkHrefNewAdresse = linkHrefHostName+"?"+isAbrogated+parameter[1];			// www.hrefurl.com?tab_selection=code&searchField=ALL&query=conve?tion
      else
        LinkHrefNewAdresse = linkHrefHostName+"?"+isAbrogated+highlight+"&"+parameter[1];		// www.hrefurl.com?highlight=conve?tion&tab_selection=code&searchField=ALL&query=conve?tion
    }else{
      LinkHrefNewAdresse = linkHrefHostName+""+((highlight===null)?((isAbrogated=="")?"":"?"+isAbrogated.substring(0,isAbrogated.length-1)):"?"+isAbrogated+highlight);		// ? www.hrefurl.com : www.hrefurl.com?highlight=conve?tion
    }

  /** Construction du nouveau lien **/
    if(typeof linkHrefSharp !=='undefined' && linkHrefSharp !==""){
      var newAdresseSharp = LinkHrefNewAdresse.split("#");

      if(newAdresseSharp[0].includes("?") && newAdresseSharp[0].includes("searchField")){
        LinkHrefNewAdresse = newAdresseSharp[0] +"&anchor="+linkHrefSharp+"#"+ linkHrefSharp;		// www.hrefurl.com?tab_selection=code&searchField=ALL&query=conve?tion&highlight=conve?tion&anchor=CONV001#CONV001
      }else if(newAdresseSharp[0].includes("?")){
        LinkHrefNewAdresse = newAdresseSharp[0] +"#"+ linkHrefSharp;
      }else{
        LinkHrefNewAdresse = newAdresseSharp[0] +"/#"+ linkHrefSharp;
      }

    }

    LinkHrefNewAdresse = cleanCaracteres(LinkHrefNewAdresse);
    $("#"+id).attr("href", LinkHrefNewAdresse);

  /** Gestion Historique navigateur **/
    history.replaceState({page:1}, "", linkHrefDefault);
    history.replaceState({page:1}, "", locationHrefOrigin);
}

// suppression d'un parametre et sa valeur se trouvant dans la barre d'adresse
function deleteParmeterAndValueInsideHref(href, parameterName) {
  if(href.includes(parameterName+"=")){
    href = href.split(parameterName+"=");
    var secondPart = href[1].split(/\&(.+)/)[1];
    href = href[0] + ((typeof secondPart!='undefined')?secondPart:"");
  }
  return href;
}

//suppression de certains caracteres
function cleanCaracteres(value) {
  value = value.replace("/?", "?");
  value = value.replace("?&", "?");
  value = value.replace("&&", "&");
  //value = value.replace("/#", "#");
  value = value.replace("&#", "#");
  value = value.replace("?#", "/#");
  return value;
}


function contactUsTreatment(){
  // Size of browser viewport.
  var winHeight = $(window).height();
  var winWidth = $(window).width();

  //retrieve the hidden input to set the values
  var resolutionEcran = document.getElementById("resolutionEcran");
  var urlDest = document.getElementById("previousUrl");

  resolutionEcran.value = winWidth + " * "+ winHeight;
  var previousRef = document.referrer;
  urlDest.value = previousRef;

    //[ALM-1719][Mantis-15464] replace les \r\n et \n par  <br/> car une exception etait levée
  var description = document.getElementById("description");
  description.value = description.value.replace(/\\r\\n/g, "<br/>").replace(/\\n/g, "<br/>").replace(/\\r/g, "<br/>");
  description.value = description.value.replace(/\r\n/g, "<br/>").replace(/\n/g, "<br/>").replace(/\r/g, "<br/>");

}
/** Math.trunc (not work on ie) **/
if(!Math.trunc){
  Math.trunc= function(v){
    return v<0 ? Math.ceil(v) : Math.floor(v);
  }
}

/** includes not work on ie **/
String.prototype.includes = function (str) {
  var returnValue = false;
  if (this.indexOf(str) !== -1) {
    returnValue = true;
  }
  return returnValue;
}


/** Extraction de parametres dans l'URL (not work on ie) **/
$.urlParam = function(name){
    var results = new RegExp('[\?&]' + name + '=([^&#]*)').exec(window.location.href);
    if (results == null){
      return null;
    }
    else {
      return decodeURI(results[1]) || 0;
    }
}

/** includes Array.form not work on IE **/
if (!Array.from) {
    Array.from = (function () {
        var symbolIterator;
        try {
            symbolIterator = Symbol.iterator
                ? Symbol.iterator
                : 'Symbol(Symbol.iterator)';
        } catch (e) {
            symbolIterator = 'Symbol(Symbol.iterator)';
        }

        var toStr = Object.prototype.toString;
        var isCallable = function (fn) {
            return (
                typeof fn === 'function' ||
                toStr.call(fn) === '[object Function]'
            );
        };
        var toInteger = function (value) {
            var number = Number(value);
            if (isNaN(number)) return 0;
            if (number === 0 || !isFinite(number)) return number;
            return (number > 0 ? 1 : -1) * Math.floor(Math.abs(number));
        };
        var maxSafeInteger = Math.pow(2, 53) - 1;
        var toLength = function (value) {
            var len = toInteger(value);
            return Math.min(Math.max(len, 0), maxSafeInteger);
        };

        var setGetItemHandler = function setGetItemHandler(isIterator, items) {
            var iterator = isIterator && items[symbolIterator]();
            return function getItem(k) {
                return isIterator ? iterator.next() : items[k];
            };
        };

        var getArray = function getArray(
            T,
            A,
            len,
            getItem,
            isIterator,
            mapFn
        ) {
            // 16. Let k be 0.
            var k = 0;

            // 17. Repeat, while k < len… or while iterator is done (also steps a - h)
            while (k < len || isIterator) {
                var item = getItem(k);
                var kValue = isIterator ? item.value : item;

                if (isIterator && item.done) {
                    return A;
                } else {
                    if (mapFn) {
                        A[k] =
                            typeof T === 'undefined'
                                ? mapFn(kValue, k)
                                : mapFn.call(T, kValue, k);
                    } else {
                        A[k] = kValue;
                    }
                }
                k += 1;
            }

            if (isIterator) {
                throw new TypeError(
                    'Array.from: provided arrayLike or iterator has length more then 2 ** 52 - 1'
                );
            } else {
                A.length = len;
            }

            return A;
        };

        // The length property of the from method is 1.
        return function from(arrayLikeOrIterator /*, mapFn, thisArg */) {
            // 1. Let C be the this value.
            var C = this;

            // 2. Let items be ToObject(arrayLikeOrIterator).
            var items = Object(arrayLikeOrIterator);
            var isIterator = isCallable(items[symbolIterator]);

            // 3. ReturnIfAbrupt(items).
            if (arrayLikeOrIterator == null && !isIterator) {
                throw new TypeError(
                    'Array.from requires an array-like object or iterator - not null or undefined'
                );
            }

            // 4. If mapfn is undefined, then let mapping be false.
            var mapFn = arguments.length > 1 ? arguments[1] : void undefined;
            var T;
            if (typeof mapFn !== 'undefined') {
                // 5. else
                // 5. a If IsCallable(mapfn) is false, throw a TypeError exception.
                if (!isCallable(mapFn)) {
                    throw new TypeError(
                        'Array.from: when provided, the second argument must be a function'
                    );
                }

                // 5. b. If thisArg was supplied, let T be thisArg; else let T be undefined.
                if (arguments.length > 2) {
                    T = arguments[2];
                }
            }

            // 10. Let lenValue be Get(items, "length").
            // 11. Let len be ToLength(lenValue).
            var len = toLength(items.length);

            // 13. If IsConstructor(C) is true, then
            // 13. a. Let A be the result of calling the [[Construct]] internal method
            // of C with an argument list containing the single item len.
            // 14. a. Else, Let A be ArrayCreate(len).
            var A = isCallable(C) ? Object(new C(len)) : new Array(len);

            return getArray(
                T,
                A,
                len,
                setGetItemHandler(isIterator, items),
                isIterator,
                mapFn
            );
        };
    })();
}

function toutCocherToutDecocher(){
    //Tout cocher
    $(document).on('click keypress touch','.search-checkall-cta',function(event){
        if(a11yClick(event)){
            resetInput(this);
            var form = $(this).closest('form');
            var facette = $(this).closest('fieldset');
            var name = form.attr('id');
            var checkBox = facette.find(".search-choice").find(".form-check").find(".form-check-input");
            var elemFacette = $(this).closest('.search-reset').siblings('.filter-autocomplete');
            checkAllJsonFacet(elemFacette);
            Array.from(checkBox).forEach(function(element) {
                if ($(".page-advanced-search-form").length!=0 && ($(element).attr("checked")!=1)) {
                    $("#"+$(element).attr("id")).attr("checked", "checked");
                }else if (!$(element).attr("disabled") && ($(element).attr("checked") == false || typeof $(element).attr("checked") == "undefined")) {
                    $(element).attr("checked", "checked");
                }
            })
            if (name === "form_sommaire_jo") {
                facetteJorfSoumission(null);
            } else {
                facetteSoumission(elemFacette.attr('data-url'));
            }
        }
    });
}

function focusOn () {

            //Focus suite au Reset vers la zone de saisie de texte/date dans les FACETTES
            $('.search-reset-cta').on('click keypress touch',function(event){
            var father=$(this).closest('fieldset')[0];
            var children=father.querySelector('.form-control');

            if (!children){var children=father.querySelector('.form-select');}
            if (!children){
            var children=father.querySelector('.text-input');
            $('#pdcSearchArbo').val("");
            }
            children.focus();
            });

            //Focus suite au Reset vers la zone de saisie de texte
            $('.reset-link-search').on('click keypress touch',function(event){
            var father=$(this).closest('fieldset')[0];
            var children=father.querySelector('.text-input');
            children.focus();
            });


            }
