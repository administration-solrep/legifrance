////////////////////////////////////////////////////////////////////
//------------------------comparison.js---------------------------//
////////////////////////////////////////////////////////////////////

/**
 * file Script for comparison pages/popins
 */
'use strict';

$(document).ready(function(){
    initComparison();
});

function initComparison() {
    $('body').on('shown.bs.modal', function() {
      var $content = $('.compare-content');

      if ($content.length > 0) {
          $content.find('table').each(function() {
              var $table = $(this);
              if ($table.parent('.table-scroll').length == 0) {
                  var $tableContainer = $('<div class="table-scroll"></div>');
                  $tableContainer.insertAfter($table);
                  $table.appendTo($tableContainer);
              }
          });
      }
    });
}
