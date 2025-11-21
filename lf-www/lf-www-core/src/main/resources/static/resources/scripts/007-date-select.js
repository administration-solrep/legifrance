////////////////////////////////////////////////////////////////////
//-----------------------date-select.js---------------------------//
////////////////////////////////////////////////////////////////////

// date-select
// select a range of years via 2 selects

'use strict';

// Gérer les dates dans la liste déroulante sur mobile (changement de format)
const monthNames = new Map([
    [" janvier ", '/01/'],
    [" février ", '/02/'],
    [" mars ", '/03/'],
    [" avril ", '/04/'],
    [" mai ", '/05/'],
    [" juin ", '/06/'],
    [" juillet ", '/07/'],
    [" août ", '/08/'],
    [" septembre ", '/09/'],
    [" octobre ", '/10/'],
    [" novembre ", '/11/'],
    [" décembre ", '/12/'],
]);

$(document).ready(function(){
  initDateSelects();
});

/**
 * Manipuler les de la liste déroulante sur mobile
 * @param e
 * @returns
 */
function handleMediaChange(m) {

  let options = $('select.print-vigor-title-selector option');
  if(options){
    for(let i=0; i<options.length; i++){
      if (m.matches) {
        // on change de format ex : 01/01/2021
        monthNames.forEach((value, key) => {
          options[i].text = options[i].text.replaceAll(key, value);
        });
      } else {
        // on change de format ex : 01 janvier 2021
        monthNames.forEach((value, key) => {
          options[i].text = options[i].text.replaceAll(value, key);
        });
      }
    }
  }
}

function initDateSelects() {

  // Créer une condition pour matcher les changements de taille d'écran
  const mediaQuery = window.matchMedia('(max-width: 47.938em)');

  // Subscribe event listener
  mediaQuery.addListener(handleMediaChange);

  // Le premier check up
  handleMediaChange(mediaQuery);

  $('.date-select').each(function(){
    var $dateSelect = $(this);
      var $selectStart = $dateSelect.find('.form-select').first();
      var $selectEnd = $dateSelect.find('.form-select').last();

      // on start year change, update end year list
      $selectStart.on('change', function(event) {

        var indexStart = $selectStart.find('option:selected').index();

        var $optionEnd = $selectEnd.find('option:selected');
        var indexEnd = $optionEnd.index();

        var $optionLimit = $selectEnd.find('option').eq(indexStart);

        // if the end date is earlier than the start date, or is not yet selected
        // !!!---remember the order is ante-chronological---!!!
        if (indexEnd > indexStart || indexEnd === 0) {
          // change the selected end for the same as start year
          $optionEnd.prop('selected', false);
          $optionLimit.prop('selected', true);
        }

        // disable all the earlier years
        $optionLimit.nextAll('option').prop('disabled', true);
        // enable the current and the later years, except the very first option (the empty one)
        $optionLimit.prop('disabled', false);
        $optionLimit.prevAll('option:not(:empty)').prop('disabled', false);
        //disable the first option of endDate which have the id endDateDefaultOption
        $('#endDateDefaultOption').prop('disabled', true);
        $selectEnd.prop('disabled', false);
      });

  });

}
