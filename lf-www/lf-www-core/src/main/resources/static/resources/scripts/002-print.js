////////////////////////////////////////////////////////////////////
//---------------------------print.js-----------------------------//
////////////////////////////////////////////////////////////////////

// print
// specific actions for printing

'use strict';

$(document).ready(function(){
  initPrint();
  initHeaderDate();
});

// handle print buttons
// [1.8.4][AML-722]:Réécriture de l'ouverture des panels pour l'impression du bouton "Voir les modifications dans le temps"
function initPrint() {
    function waiter(callback){
        var allSections=$(".accordion-timeline-item");
      const intervalId = setInterval(()=>{
            var allLength =Object.entries(allSections).filter(current=>current[0]<allSections.length).map(current=>current[1]).filter(now=>!(now.className.includes("version-init"))).map(current=>current.clientHeight);
        //Validation de la condition d'arret
        if (allLength.every(current=>current!=78)){
          clearInterval(intervalId);
          callback();
        }
      },1100);
    }

    var filterResolve = function() {
        //[ALM-1135][MANTIS-13862] Creation d'un tableau pour contenir les elements clique
      var openedForPrintingArray = [];

        //[ALM-1135][MANTIS-13862] Remplissage du tableau en ouvrant les sous sections
        openedForPrintingArray = openAllSubsection();

        var allSections=$(".accordion-timeline-item");
        var allLength =Object.entries(allSections).filter(current=>current[0]<allSections.length).map(current=>current[1]).filter(now=>!(now.className.includes("version-init"))).map(current=>current.clientHeight);
        var allButton =Object.entries(allSections).filter(current=>current[0]<allSections.length).map(current=>current[1]).filter(now=>!(now.className.includes("version-init"))).map(current=>current.childNodes[0].childNodes[0]);

      allButton.forEach(
        function (value, i) {
          if(allLength[i]===78)
            value.click();
        }
      )
      //Execution de cette partie en callback
      waiter(function(){
        window.print();
      })
    };

    $('body').on('click', 'button.print, .options-item.type-print .options-cta', filterResolve);
}

//[ALM-1135][MANTIS-13862] Clicage sur tout les boutons fermes
function openAllSubsection() {
  var openedForPrintingArray = [];
  var allYear = $(".expandmore__button:not(.search-facet .expandmore__button[id^=label_expand_]), .js-expandmore-button:not(.search-facet .js-expandmore-button[id^=label_expand_])");
  allYear.each(function(index) {
    if(!$(this).hasClass("is-opened")) {
      openedForPrintingArray.push($(this));
      $(this).click();
    }
  });
  var allButton = $(".detail-timeline-cta");
  allButton.each(function(index) {
    if(!$(this).hasClass("opened")) {
      openedForPrintingArray.push($(this));
      $(this).click();
    }
  });
  return openedForPrintingArray;
}

//get the current date to be displayed in header
function initHeaderDate() {

  // get current date
  var date = new Date();

  var options = {
    day: "numeric",
    month: "long",
    year: "numeric"
  };

  // convert to string
  var dateText = date.toLocaleDateString();

  // if supports locales & options, convert to formatted string
  if (toLocaleDateStringSupportsLocales) {
    dateText = date.toLocaleDateString("fr-FR", options);
  }

  // display in header
  $('.header-date').text(dateText);

}

// test if locales & options are supported by the browser
// see https://developer.mozilla.org/fr/docs/Web/JavaScript/Reference/Objets_globaux/Date/toLocaleDateString#check
function toLocaleDateStringSupportsLocales() {
  try {
      new Date().toLocaleDateString("i");
  } catch (e) {
      return e.name === "RangeError";
  }
  return false;
}

// replace fieldsets with divs, because of a print bug in Firefox
// see https://bugzilla.mozilla.org/show_bug.cgi?id=471015
function switchFieldsets() {
    $('fieldset').each(function () {
        var $fieldset = $(this);

        var fieldsetAttributes = getAttributes($fieldset);

        var $divFieldset = $('<div/>');

        $divFieldset.attr(fieldsetAttributes);
        $divFieldset.addClass('print-fieldset');

        // use of wrapInner/unwrap to avoid losing event listeners on children elements
        $fieldset.wrapInner($divFieldset);
        $fieldset.children('.print-fieldset').unwrap();
    });

    if( navigator.userAgent.toLowerCase().indexOf('firefox') > -1 || navigator.appName.toLowerCase()==='netscape'){
    // if firefox => change content class name before print
    replaceContentClassName();
  }

    if(checkUrl()) {
    // if url is correct, we add tag to print
        addTagForPrint();
    }
}

// check if a part of the url match codes or loda
function checkUrl() {
    var currentUrl = document.location.href;
    var currentUrl = currentUrl.replace(/\/$/, "");
    var queue_url = currentUrl.substring (currentUrl.indexOf( "/" )+1 );
    queue_url = queue_url.substring(queue_url.indexOf("/")+1).substring((queue_url.substring(queue_url.indexOf("/")+1)).indexOf("/")+1)

    return queue_url.startsWith('codes') || queue_url.startsWith('loda');
}

// put fieldsets back where they were before being replaced
function restoreFieldsets() {
    $('.print-fieldset').each(function () {
        var $divFieldset = $(this);

        var divAttributes = getAttributes($divFieldset);

        var $fieldset = $('<fieldset/>');

        $fieldset.attr(divAttributes);
        $fieldset.removeClass('print-fieldset');

        // use of wrapInner/unwrap to avoid losing event listeners on children elements
        $divFieldset.wrapInner($fieldset);
        $divFieldset.children('fieldset').unwrap();
    });

    if( navigator.userAgent.toLowerCase().indexOf('firefox') > -1 || navigator.appName.toLowerCase()==='netscape'){
    // if firefox => restore content class name after print
    restoreContentClassName();
  }

    // if url is correct, we remove tag after we close the print
    if(checkUrl()) {
        removeTagForPrint();
    }
}

// get all attributes of an element, as an object
function getAttributes($elem) {
    var attrs = {};
    $.each($elem[0].attributes, function ( index, attribute ) {
        attrs[attribute.name] = attribute.value;
    });

    return attrs;
}

//change name of content class, because bugg in firefox (troncat page) when print
function replaceContentClassName(){
  var elements = document.getElementsByClassName('content');
  elements = [].slice.call(elements);
  elements.forEach(function(element) {
      element.className="contentPrint";
    });

  // blc header duplicat
  elements = document.getElementsByClassName('breadcrumb');
  elements = [].slice.call(elements);
  elements.forEach(function(element) {
      element.className="breadcrumbPrint";
    });

    elements = document.getElementsByClassName('print-page');
    elements = [].slice.call(elements);
  elements.forEach(function(element) {
      element.className="print-pagePrint";
    });

    if(document.getElementsByClassName('button-expand')[0] != null || document.getElementsByClassName('button-expand')[0] != undefined){
      elements = document.getElementsByClassName('button-expand')[0].children;
      elements = [].slice.call(elements);
      elements.forEach(function(element) {
          element.className="opened";
        });
    }

    if(navigator.userAgent.toLowerCase().indexOf('firefox') > -1){
      elements = document.getElementsByClassName('frame-block print-sommaire');
        elements = [].slice.call(elements);
      elements.forEach(function(element) {
          element.className="block-framePrint";
        });
    }
}

// add tag to correct the print for element with class date
function addTagForPrint(){
  var elements = document.getElementsByClassName('date');
  elements = [].slice.call(elements);
  elements.forEach(function(element) {
      var numberOfElement = element.childElementCount;
    if(element.closest('li.opened') !=null) {
      if(element.closest('li.opened').querySelector('.version-article') != null || numberOfElement > 1
      || element.innerText.length + element.closest('li.opened').querySelector('.name-article').textContent.length  > 120) {
                var addBr = "<br class=\"printable\">".repeat(numberOfElement + 1);
                element.outerHTML=element.outerHTML.concat(addBr);
        }
      } else if(element.closest('div').querySelector('.version-article') != null || numberOfElement > 1
        || element.innerText.length + element.closest('div').querySelector('.name-article').textContent.length  > 120) {
            var addBr = "<br class=\"printable\">".repeat(numberOfElement + 1);
            element.outerHTML=element.outerHTML.concat(addBr);
      }
    });
}

// rename with the default class name of content after print
function restoreContentClassName(){

  var elements = document.getElementsByClassName('contentPrint');
  elements = [].slice.call(elements);
  elements.forEach(function(element) {
      element.className="content";
    });

  // restore header
  elements = document.getElementsByClassName('breadcrumbPrint');
  elements = [].slice.call(elements);
  elements.forEach(function(element) {
      element.className="breadcrumb";
    });

    elements = document.getElementsByClassName('print-pagePrint');
    elements = [].slice.call(elements);
  elements.forEach(function(element) {
      element.className="print-page";
    });

  if(document.getElementsByClassName('button-expand')[0] != null || document.getElementsByClassName('button-expand')[0] != undefined){
      elements = document.getElementsByClassName('button-expand')[0].children;
      elements = [].slice.call(elements);
      elements.forEach(function(element) {
          element.className="";
        });
    }

  if(navigator.userAgent.toLowerCase().indexOf('firefox') > -1){
    elements = document.getElementsByClassName('block-framePrint');
        elements = [].slice.call(elements);
      elements.forEach(function(element) {
          element.className="frame-block print-sommaire";
        });
  }

}

// remove tags we added for the print
function removeTagForPrint(){
  var elements = document.getElementsByClassName('printable');
  elements = [].slice.call(elements);
  elements.forEach(function(element) {
      element.remove();
    });
}
