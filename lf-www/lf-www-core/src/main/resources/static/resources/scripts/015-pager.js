////////////////////////////////////////////////////////////////////
//---------------------------pager.js-----------------------------//
////////////////////////////////////////////////////////////////////

// pager
// specific actions for pager

'use strict';

$(document).ready(function(){
  initPager();
});

// handle pager link/buttons
function initPager() {

    // pager with "ajax links" (search results)
  $('body').on('click keypress touch', '.pager.type-ajax .pager-item a', function (event) {
        if(a11yClick(event)){
            event.preventDefault();
            var id = $(this).attr('data-id');
            var num = $(this).attr('data-num');
            ajaxReloadForLink(id, event, num);
        }
    });

    $('body').on('click keypress touch', '.pager.type-ajax .pager-previous a', function (event) {
        if(a11yClick(event)){
            event.preventDefault();
            var id = $(this).attr('data-id');
            goToPreviousPage(id, event);
        }
    });

    $('body').on('click keypress touch', '.pager.type-ajax .pager-next a', function (event) {
        if(a11yClick(event)){
            event.preventDefault();
            var id = $(this).attr('data-id');
            goToNextPage(id, event);
        }
    });

    // pager with "reload links" (JORF search)
    $('body').on('click keypress touch', '.pager.type-reload a', function (event) {
        if(a11yClick(event)){
            event.preventDefault();
            var num = $(this).attr('data-num');
            window.location.href = getUrl(num);
        }
    });

    initPagerLinks();
}

function sendFromLink(id) {
    var form = $('#form_' + id);
    addCheckValueToForm(form);
    var dataToSend = form.serialize();
    // Si on est sur une page du fonds BOCC, cas spécifique.
    if(id.valueOf() == new String("boccTexts").valueOf()){
      // Extraction de l'id du bocc global cible.
      const queryString = window.location.search;
      const idGlobalBocc = $.urlParam('id');
      // Surcharge du parametre "id" dans le dataToSend.
      dataToSend += "&id="+idGlobalBocc;
    }
    if (form.hasClass('form-liste')) {
        launchAjaxRequest("/liste/" + id, "/liste" + id.charAt(0).toUpperCase() + id.slice(1).toLowerCase() + "/ajax", dataToSend, id, "lien", false);

    } else {
        launchAjaxRequest("/search/" + id, "/search" + id.charAt(0).toUpperCase() + id.slice(1).toLowerCase() + "/ajax", dataToSend, id, "lien", false);

    }

    $('html, body').stop().animate({
        scrollTop: $('#main_' + id).offset().top
    }, 2000);
}

function ajaxReloadForLink(id, event, page) {
    $('#page_' + id).val(page);
    sendFromLink(id);
}

function goToPreviousPage(id, event) {
    var numPage = $('#page_' + id).val();
    numPage = numPage * 1 - 1;
    $('#page_' + id).val(numPage);
    sendFromLink(id);
}

function goToNextPage(id, event) {
    var numPage = $('#page_' + id).val();
    numPage = numPage * 1 + 1;
    $('#page_' + id).val(numPage);
    sendFromLink(id);
}

function getUrl(page) {
    var url = window.location.toString();

    //Si on avait déjà des paramètres, il faut vérifier que ça ne contenait pas le paramètre de page
    if(url.indexOf('?')>-1){
        var pageParameter = /&page=(\d+)/g;
        var pageFirstParameter = /\?page=(\d+)/g;
        if(url.match(pageParameter)){
          return url.replace(pageParameter,'&page='+page);
        } else {
            if(url.match(pageFirstParameter)){
              return url.replace(pageFirstParameter,'?page='+page);

            }else {
              return url+'&page='+page;
            }
        }
    } else {
        //Si on n'avait aucun paramètre on rajoute la page sans se poser de question
      return url+'?page='+page;
    }
}

function initPagerLinks() {
    $('.pager .pager-item a').each(function() {
      var numPage = $(this).attr('data-num');
      if(!isNaN(numPage)) {
        $(this).attr('href', getUrl(numPage));
      }
    });

    $('.pager .pager-previous a').each(function() {
      var id = $(this).attr('data-id');
      var numPage = $('#page_' + id).val();
      numPage = parseInt(numPage, 10) - 1;
      if(!isNaN(numPage)) {
        $(this).attr('href', getUrl(numPage));
      }
    });

    $('.pager .pager-next a').each(function() {
      var id = $(this).attr('data-id');
      var numPage = $('#page_' + id).val();
      numPage = parseInt(numPage, 10) + 1 ;
      if(!isNaN(numPage)) {
        $(this).attr('href', getUrl(numPage));
      }
    });
}
