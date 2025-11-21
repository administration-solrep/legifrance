////////////////////////////////////////////////////////////////////
//--------------------------alert.js------------------------------//
////////////////////////////////////////////////////////////////////

/**
 * file Alert/info/error messages
 */

'use strict';

$(document).ready(function(){
    initAlert();
});

function initAlert() {
    $('body').on('click', '.alert-close-cta', function() {
      var $cta = $(this);
      var $alert = $cta.closest('.alert');

      $alert.remove();
    });
}
