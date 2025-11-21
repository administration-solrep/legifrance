////////////////////////////////////////////////////////////////////
//---------------------form-radio-switch.js-----------------------//
////////////////////////////////////////////////////////////////////

// form-radio-switch
// make the whole switch clickable so it switches automatically between the 2 radio buttons

'use strict';

$(document).ready(function(){
  initRadioSwitch();
});

function initRadioSwitch() {

  $('body').on('click', '.form-radio-switch label', function(event) {
    event.preventDefault();
    var $label = $(this);
    var $switch = $label.closest('.form-radio-switch');
    var $input = $label.closest('.form-radio-switch').find('input');

    // if input isn't disabled, switch between this radio or the other one
    if ($input.prop('disabled') !== true) {
      if ($input.prop('checked') === true) {
        $input.prop('checked', false);
        $switch.siblings('.form-radio-switch').first().find('input').prop('checked', true);
      } else {
        $input.prop('checked', true);
      }
    }
  });
}
