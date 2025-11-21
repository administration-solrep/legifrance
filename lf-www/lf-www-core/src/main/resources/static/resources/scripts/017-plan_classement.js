////////////////////////////////////////////////////////////////////
//---------------------------Plan_Classement.js-----------------------------//
////////////////////////////////////////////////////////////////////

// pager
// specific actions for pager

'use strict';

$(document).ready(function(){
  // Initialisation des fonctions de base
    initPlanClassement();

    // Initialisation du callback pour l'autocomplétion générale du plan de classement depuis l'ecran de recherche
    var validateBtnID = null;
    window.location.pathname.includes('recherche') ? validateBtnID = $(".launch-search-btn") : validateBtnID = $("#pdcSearchArboBtn");
    initPdcSearchAutocomplete(validateBtnID);

    // Initialisation du callback pour l'autocomplétion générale du plan de classement depuis l'ecran de plan de classement
    initPdcScreenSearchAutocomplete();
});


function initPlanClassement(){

    // Suppression du bouton copier en haut de page plan de classement
    if(window.location.pathname.includes('classement')){
        $('.text-copy-button').remove();
        //pour sticky dans stickyScrollFunction() du 001-main.js
    }

    // Gestion du click sur le checkbox du PDC
    $("#pdcRestreindreArret").on("change", function(){
        pdcRestreindreArret();
    });

    // Gestion de la validation sur la facette du PDC
    $('input#pdcSearchArbo').on('paste input keydown', function(event) {
        $('#pdcError').remove();
        $("#pdcSearchArboBtn").attr('value', "F");
        $(".launch-search-btn").attr('value', "F");
        if (event.keyCode == 13) {
            validatePdcInput();
            $('#eac-container-pdcSearchArbo ul').hide();
        }
    });
    $("#pdcSearchArboBtn").on("click touch keypress", function(event){
        validatePdcInput();
    });

    // Gestion du click sur le bouton 'Retourner au niveau précédent'
    $('#prevLevel').on('click', function(){
        updateOnClickPrevLevel();
    });

    //Tooltip (pour ne pas toucher à la librairie)
    $('.pdcAccess').find('.simpletooltip_container').first().css('z-index', '3');
}

// Méthode exécutée lorsqu'on valide la saisie input sur la facette plan de classement juri/ceta
function validatePdcInput(){
    isValueFromSuggests();
    if(!isEmpty($('#pdcSearchArbo').val()) && $(".launch-search-btn").attr('value') == "T"){
        $('#pdcError').remove();
    }
    //resultPage: no error
    else if(!isEmpty($('#pdcSearchArbo').val()) && $("#pdcSearchArboBtn").attr('value') == "T"){
        $('#pdcError').remove();
        pdcSendValueOfLibelle();
    }
    //error
    else if($('#pdcError').length == 0){
        //affichage message erreur
        $('#pdcSearchArbo').before('<div id="pdcError" role="alert" class="alert alert-danger block-input-errors" aria-live="assertive" aria-relevant="additions removals"><span aria-hidden="true" class="icon"></span><div class="alert-content"> Le mot-clé n\'a pas été trouvé dans le plan de classement</div></div>');
        //cas de la RA dans isValidForm du 014-lf_advanced_search.js
    }
}


/** Permet de faire une requete ajax qui va afficher les jurinomes fils **/
function pdc(element){
    var $this = $(element);
    var loaded = $this.attr("aria-loaded");
    if(loaded === 'true'){
        toggleTipPdc($this);
        return 0;
    }
    else{
        var windowLocation = window.location;
        var urlHref = windowLocation.href;
        var urlParam = urlHref.split(/\?(.+)/);
        urlParam = (urlParam.length>=2)?"?"+urlParam[1]:"";
        var urlAjax = "/planclassement/niveau";
        var btnPagerType = btnIsPagerType($this);

        var dataToSend ={
                jurinome : $this.attr("aria-jurinome"),
                niveau : $this.attr("aria-niveau"),
                page : getPager($this),
                fond : getFondJuri(),
                libelle : getValueOfParmeter(urlHref, "pdcSearchArbo_form"),
                searchParameter : urlParam
            };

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

                if(btnPagerType){
                    addJurinomeAtTheSameNiveau(result);
                }else{
                    addJurinome(result, $this);
                }
                getOverlayOff();
            },
            error: function () {
                getOverlayOff();
            }
        });
        //restructuration de l'arborescence quand aria-loaded=false
        navigationArbo($this);
    }
}

function navigationArbo($this) {
    if($this.attr("aria-niveau")>=4 && $('#prevLevel').empty()){
        //### Masquer les premiers élements ###
        $father = $("button[aria-jurinome='"+$this.attr('aria-parent')+"']");
        $father.parents('li').first().siblings().each(function(){
          if($(this).find('button.opened')){
              $(this).find('button.opened').click();
          }
        });
        $("button.title-link").each(function() {
            if(!$this.attr('aria-arbo').includes($(this).attr('aria-parent')) && $(this).hasClass("opened") && $(this).attr("aria-niveau")!=0){   //toute autre arborescence ouverte
                $(this).click();$(this).parent().hide();
            }else if($(this).attr('aria-niveau') < $this.attr("aria-niveau")){
                $(this).parent().hide();
            }
        });$("button[aria-jurinome='"+$this.attr('aria-parent')+"']").parent().show();
        $("a.pdc_label_feuille").each(function() {
                if($(this).attr('aria-niveau') < $this.attr("aria-niveau")){
                        $(this).parent().hide();
                }
        });
        //### masquer les boutons 'Afficher plus d'éléments' ###
        $("a[aria-type='pager']").each(function() {
                if($(this).attr('aria-niveau') < $this.attr("aria-niveau")){
                        $(this).parent().hide();
                }
        });
        //Affichage des enfants de type feuille pour chaque déroulement
        $this.parent().siblings('ul:hidden').show();
        //masquer les siblings du parent de l'élément slectionné
        $father.parents('ul').first().parents('li').first().siblings().hide();
        //### MàJ du bouton 'Retourner au niveau précédent' ###
        $grandpa = $("button[aria-jurinome='"+$father.attr('aria-parent')+"']");
        $('#prevLevel').html("↑ Retourner au niveau précédent (" + $grandpa.next().text() + ")");
        //### MàJ du fil d'ariane ###
        createBreadcrumbs($this);
    }
}

function addJurinome(result){
    if(!isEmpty(result.content) && !isEmpty(result.cid)){
        var $pdc = $("#pdc_"+result.cid);
        if(!isEmpty($pdc)){
            var nbElmt = $pdc.find(".pdc_btn").length;
            if(!isEmpty(nbElmt) && nbElmt>1){
                $("#pdc_"+result.cid+" .pdc_btn:last").before(result.content);
            }else{
                $pdc.append(result.content);
            }
            $("#fold_planclassement_"+result.cid).attr("aria-loaded", true);
            toggleTipPdc($("#fold_planclassement_"+result.cid));
        }
    }
}
function addJurinomeAtTheSameNiveau(result, element){
    if(!isEmpty(result.content) && !isEmpty(result.cid)){
        var $pdc = $("#pdc_pager-"+result.cid);
        if(!isEmpty($pdc)){
            var $pdcParent = $pdc.closest(".plan-classement-list");
            $pdc.remove();
            $pdcParent.append(result.content);
        }
    }
}

/* ---- afficher/cacher option partage / paramètre ---- */
function toggleTipPdc($button) {
    var idParent = $button.attr("id").split("fold_planclassement_")[1];
    var $closest = $button.closest("#pdc_"+idParent);
    var $pdcFils = $closest.find(".plan-classement-list");

    if($button.hasClass("opened") || $button.hasClass("opened")==='true') {
      $button.attr("aria-expanded", "false");
      $button.removeClass("opened");
      $pdcFils.removeClass("montrer-noeud");
      $pdcFils.addClass("cacher-noeud");
    } else {
      $button.attr("aria-expanded", 'true');
      $button.addClass("opened");
      $pdcFils.addClass("montrer-noeud");
      $pdcFils.removeClass("cacher-noeud");
      //update à chaque déroulement d'un élément de l'arborescence en présence d'un fil d'ariane
      if($button.attr('aria-loaded')=="true" && $button.attr('aria-niveau')>=4){
        createBreadcrumbs($button);
        updateArboWhenBreadcrumbs($button.attr('aria-jurinome'));
      }else if($button.attr('aria-loaded')=="true" && $button.attr('aria-niveau')==3){
        updateArboWithoutBreadcrumbs($button.attr('aria-jurinome'));
      }
    }
}

function updateArboWhenBreadcrumbs(jurinome){
    $button = $("button[aria-jurinome='"+ jurinome +"']");
    $elemToClose = $("button[aria-parent='"+$button.attr('aria-jurinome')+"']");
    //### arborescence ###
    //on affiche ceux qui doivent l'être dans l'arbo
    $("button[aria-jurinome='"+ $button.attr('aria-parent') +"']").parent().show(); //selected's parent
    $button.parents('li').first().siblings().each(function(){ //les frères du dernier élément déroulé
        $(this).find('div').show();
        $(this).show();
    });
    $button.parent().show();  //selected
    $elemToClose.parent().show();   //selected's sons
    //on supprime ce qui suit les éléments à replier si besoin
    $elemToClose.each(function(){
        $(this).parent().next().remove();
        $(this).attr("class", "expanded title-link js-planclassement-jurinome");
        $(this).attr("aria-loaded", "false");
    });
    //on affiche/masque les éléments 'Afficher plus d'éléments'
    updateExtandButton($elemToClose.attr('aria-jurinome'), jurinome);
    //### bouton retour en arrière ###
    $('#prevLevel').html("↑ Retourner au niveau précédent (" + $("#breadcrumbs span:last").siblings('span.breadcrumbPdc').last().prevAll('span.breadcrumbPdc').first().text() + ")");
}
function updateArboWithoutBreadcrumbs(jurinome){
    //### On retire le bouton ###
    $('#prevLevel').empty();
    //### On retire le fil d'ariane ###
    $('#breadcrumbs').empty();
    //### Structurer l'arborescence à son état initial ###
    //Suppression des niveaux > 4
    $button = $("button[aria-jurinome='"+ jurinome +"']");
    $elemToClose = $("button[aria-parent='"+$button.attr('aria-jurinome')+"']");
    //on supprime ce qui suit les éléments à replier si besoin
    $elemToClose.each(function(){
        $(this).parent().next().remove();
        $(this).attr("class", "expanded title-link js-planclassement-jurinome");
        $(this).attr("aria-loaded", "false");
    });
    //Affichage des premiers élements initialement affichés
    $("ul").find( ":hidden").show();
    $("ul.plan-classement-list.cacher-noeud").each(function(){
        if($(this).prev().find("button[aria-expanded='false']")){
            $(this).css("display", "");
        }
    });

    //### Ancrage sur le dernier élément ouvert|choisi ###
    $("html, body").animate({
      scrollTop: $button.offset().top -200
    }, 800);
}

/** Permet de faire une requete ajax qui va afficher le resultat lors qu'on clic sur le checkbox restreindre arret du pdc **/
function pdcRestreindreArret(){
    var fond = getFondJuri();
    var form = eval("$('#form_" + fond + "')");
    if(!isErrorTemplate(form)){
        $('#page_' + fond).val(1);
        addCheckValueToForm(form);
        var dataToSend = form.serialize();
        launchAjaxRequest("/search/"+fond, "/search"+fond[0].toUpperCase() + fond.substring(1)+"/ajax", dataToSend, fond, "onglet", true);
    }
}

/** Permet de faire une requete ajax qui va afficher le resultat lors qu'on clic sur le bouton valider du pdc **/
function pdcSendValueOfLibelle(){
    var fond = getFondJuri();
  var form = eval("$('#form_" + fond + "')");
    if(!isErrorTemplate(form)){
        $('#page_' + fond).val(1);
        addCheckValueToForm(form);
        var dataToSend = form.serialize();
        addValueOfLibelle(dataToSend);
        launchAjaxRequest("/search/"+fond, "/search"+fond[0].toUpperCase() + fond.substring(1)+"/ajax", dataToSend, fond, "onglet", false);
    }
}

/** Fonction permettant d'ajouter la valeur du champs libelle du pdc **/
function addValueOfLibelle(dataToSend){
  // vigor-title
  var isExistLibelleVal= $("#pdcSearchArboBtn").length?true:false;
  dataToSend["pdcSearchArbo"]=(isExistLibelleVal)?$("#pdcSearchArboBtn").val():"";
}


/** Gestion de la suggestion **/
function initPdcSearchAutocomplete(validateBtnID) {
    var choix=false;
    var texte="";
    var tabsSelected="";
    var options = {
        url : function(phrase) {
            var url = "/suggest/searchPdc?tab_selection="+ getFondJuri()+"&pdcSearchArbo="+$("#pdcSearchArbo").val();
            return url;
        },

        getValue : "displayLabel",
        requestDelay : 500,
        highlightPhrase: true,
        minCharNumber: 3,

        template : {
            type : "custom",
            method: function(value, item) {
                var html = '<span class="autocomplete-item ' + item.className + ' pdcSuggest">' + value + '</span>';
                return html;
            }
        },
        list : {
            maxNumberOfElements: 11,
            onKeyEnterEvent : function() {
                if(choix){
                    var itemData = $("#pdcSearchArbo").getSelectedItemData();
                    var value = itemData.value;
                    var inputLabel = itemData.inputLabel;
                    validateBtnID.prop('value', "T");
                    $("#pdcSearchArbo").val(inputLabel);
                }else{
                    $("#pdcSearchArbo").val(encodeURIComponent(texte));
                }
                $("#pdcSearchArboId").val("");

            },
            onClickEvent : function() {
                var itemData = $("#pdcSearchArbo").getSelectedItemData();
                var value = itemData.value;
                var inputLabel = itemData.inputLabel;
                validateBtnID.prop('value', "T");
                $("#pdcSearchArbo").val(inputLabel);
                $("#pdcSearchArboId").val("");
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
      $("#pdcSearchArbo").easyAutocomplete(options);
    }

    $("#pdcSearchArbo").keyup(function(){
        texte = $("#pdcSearchArbo").val();
    });

    //Désactive ou réactive l'autocomplétion selon la dimension de la fenêtre
    mobileToggleAutocomplete(options);
}

/** Gestion de la suggestion depuis l'ecran de plan de classement **/
function initPdcScreenSearchAutocomplete() {
    var choix=false;
    var texte="";
    var tabsSelected="";
    var options = {
        url : function(phrase) {
            var url = "/suggest/searchPdc?tab_selection="+ getFondJuri()+"&origin=pdc&pdcSearchArbo="+$("#pdcSearchArbo_form").val();
            return url;
        },

        getValue : "displayLabel",
        requestDelay : 500,
        highlightPhrase: true,
        minCharNumber: 3,

        template : {
            type : "custom",
            method: function(value, item) {
                var html = '<span class="autocomplete-item ' + item.className + ' pdcSuggest">' + value + '</span>';
                return html;
            }
        },
        list : {
            maxNumberOfElements: 11,
            onKeyEnterEvent : function() {
                if(choix){
                    var itemData = $("#pdcSearchArbo_form").getSelectedItemData();
                    var value = itemData.value;
                    var inputLabel = itemData.inputLabel;
                    $("#pdcSearchArbo_form").val(inputLabel);
                    var redirectUrl = getUrlToRedirect(inputLabel);
                    history.pushState(null, '', redirectUrl);
                    window.location.replace(redirectUrl);
                }else{
                    $("#pdcSearchArbo_form").val(encodeURIComponent(texte));
                }

            },
            onClickEvent : function() {
                var itemData = $("#pdcSearchArbo_form").getSelectedItemData();
                var value = itemData.value;
                var inputLabel = itemData.inputLabel;
                $("#pdcSearchArbo_form").val(inputLabel);
                var redirectUrl = getUrlToRedirect(inputLabel);
                history.pushState(null, '', redirectUrl);
                window.location.replace(redirectUrl);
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
      $("#pdcSearchArbo_form").easyAutocomplete(options);
    }

    $("#pdcSearchArbo_form").keyup(function(){
        texte = $("#pdcSearchArbo_form").val();
    });

    //Désactive ou réactive l'autocomplétion selon la dimension de la fenêtre
    mobileToggleAutocomplete(options);
}

/** quelques fonctions utiles **/
function getUrlToRedirect(value){
    var fond = getFondJuri();
    var url = "/search/"+fond+"?tab_selection="+fond+"&searchField=ALL&pdcSearchArbo="+value;
    return url;
}
function getUrlToRedirectPdC(niveau, parent){
    var fond = getFondJuri();
    var url = "/"+fond+"/planclassement?niveau="+niveau+"&parent="+parent;
    return url;
}
function getPager(element){
    var $elmt = element.attr("aria-pager");
    var isElementEmpty = isEmpty($elmt);
    if(!isElementEmpty)
        return $elmt;
    return 1;
}
function btnIsPagerType(element){
    var $elmt = element.attr("aria-type");
    var isElementEmpty = isEmpty($elmt);
    return (!isElementEmpty && $elmt=="pager");
}

/** Retrouve le fond sur lequel on est, à partir du href **/
function getFondJuri(){
    var urlPathname = window.location.pathname;
  var fond = urlPathname.toLowerCase().split("/");

    if(fond[1] != 'recherche'){
        switch(fond[1]) {
            case 'juri':
                return "juri";
                break;
            case 'ceta':
            case 'cetat':
                return "cetat";
                break;
            default:
                return fond[2];
        }
    }else {
        //dans recherche avancée
        var fond = $("input[name='tab_selection']:checked").val();
        switch(fond) {
            case 'juri':
                return "juri";
                break;
            case 'cetat':
                return "cetat";
                break;
            default:
                return "all";
        }
    }
}

function isValueFromSuggests(){
    //is value in suggests list
    $('.eac-item .pdcSuggest').each(function(){
        if( $(this).text()==$("#pdcSearchArbo").val()){
            $("#pdcSearchArboBtn").attr('value', "T");
            $(".launch-search-btn").attr('value', "T");
        }
    });
}

// Gestion du fil d'Ariane au click de ses différents éléments
function breadcrumbsChoice(choice) {
    $this = $("#breadcrumbs span[aria-arboid='"+choice+"']");
    $elemToClose = $this.next().next().attr('aria-arboid');
    if($this.prevAll('span.breadcrumbPdc').length>=4){
        //### fil d'ariane ###
        updateBreadcrumbs(choice);
        //### MàJ de l'arborescence ###
        updateArboWhenBreadcrumbs(choice);
    }else {
        updateArboWithoutBreadcrumbs(choice);
    }
}

// Gestion du bouton
function updateOnClickPrevLevel() {
    //l'id du dernier element nécessitant d'être masqué
    $lastElementID = $('#breadcrumbs span').last().attr('aria-arboid');
    //le prochain dernier noeud ouvert affiché
    $newLastElementID = $('#breadcrumbs span.breadcrumbPdc').last().attr('aria-arboid');
    //niveau du premier élement affiché dans l'arbo
    $niveau = $("button.title-link:visible").attr('aria-niveau');
    if($niveau>3){
        //### MàJ du fil d'ariane ###
        updateBreadcrumbs($newLastElementID);
        //### MàJ de l'arborescence ###
        updateArboWhenBreadcrumbs($newLastElementID);
    }else {
        updateArboWithoutBreadcrumbs($newLastElementID);
    }
}

function createBreadcrumbs(pressedButton){
    //### MàJ du fil d'ariane ###
    /*$fil = (pressedButton.attr("aria-libellearbo")).split(' - ');
    $arboId = (pressedButton.attr("aria-arbo")).split(' - ');
    $filAriane="";
    $fil.forEach(function callback(value, index) {
        if(index<$fil.length-1) {
            index==0? $filAriane+="<span class='breadcrumbPdc' onclick=breadcrumbsChoice('"+$arboId[index+1]+"') aria-arboId='"+$arboId[index+1]+"'>"+value+"</span>" : $filAriane+="<span> > </span><span class='breadcrumbPdc' onclick=breadcrumbsChoice('"+$arboId[index+1]+"') aria-arboId='"+$arboId[index+1]+"'>"+value+"</span>";
        }else{
            $filAriane+="<span> > </span><span aria-arboId='"+$arboId[index+1]+"'>"+value+"</span>";
        }
    });
    //Ajout du niveau 0 (à changer ultérieurement après chantier DILA)
    $filAriane = "<span class='breadcrumbPdc' onclick=breadcrumbsChoice('"+$arboId[0]+"') aria-arboId='"+$arboId[0]+"'>"+pressedButton.closest(".niveau_0").attr('aria-value')+"</span><span> > </span>" + $filAriane;
    $('#breadcrumbs').html($filAriane);*/

    $arboId = (pressedButton.attr("aria-arbo")).split('-');
    $filAriane="";
    $arboId.forEach(function callback(value, index) {
        if(index<$arboId.length-2) {
            index==0? $filAriane+="<span class='breadcrumbPdc' onclick=breadcrumbsChoice('"+$arboId[index+1]+"') aria-arboId='"+$arboId[index+1]+"'>"+$("button[aria-jurinome='"+$arboId[index+1]+"']").next().text()+"</span>" : $filAriane+="<span> > </span><span class='breadcrumbPdc' onclick=breadcrumbsChoice('"+$arboId[index+1]+"') aria-arboId='"+$arboId[index+1]+"'>"+$("button[aria-jurinome='"+$arboId[index+1]+"']").next().text()+"</span>";
        }else if(index<$arboId.length-1){
            $filAriane+="<span> > </span><span aria-arboId='"+$arboId[index+1]+"'>"+$("button[aria-jurinome='"+$arboId[index+1]+"']").next().text()+"</span>";
        }else{
        }
    });
    //Ajout du niveau 0 (à changer ultérieurement après chantier DILA)
    $filAriane = "<span class='breadcrumbPdc' onclick=breadcrumbsChoice('"+$arboId[0]+"') aria-arboId='"+$arboId[0]+"'>"+pressedButton.closest(".niveau_0").attr('aria-value')+"</span><span> > </span>" + $filAriane;
    $('#breadcrumbs').html($filAriane);
}

function updateBreadcrumbs(elemToUpdate){
    //suppression du dernier element avec son chevron qui lui précède
    $("#breadcrumbs span[aria-arboid='"+elemToUpdate+"']").nextAll().remove();
    //changement de class du nouveau dernier element
    $('#breadcrumbs span.breadcrumbPdc').last().attr("class", "");
}

function updateExtandButton(oldLastElem, newLastElem){
    $("button[aria-jurinome='"+newLastElem+"']").parents('ul').first().siblings('div.pdc_btn_pager').hide(); //selected's parent's siblings
    $("button[aria-jurinome='"+newLastElem+"']").parent().siblings('div.pdc_btn_pager').show(); //selected's siblings
    $("button[aria-jurinome='"+oldLastElem+"']").parent().siblings('div.pdc_btn_pager').show(); //selected's childrens
}
