////////////////////////////////////////////////////////////////////
//-------------------------a11y-click.js--------------------------//
////////////////////////////////////////////////////////////////////

/**
 * file Activation of buttons or pseudo-buttons
 */

'use strict';

/**********
 * Fonction d'activation d'une fonction via clic, touch, touche entrée et touche barre d'espace
 **********/
function a11yClick(event) {
    if (event.type === 'click' || event.type === 'touch') {
        return true;
    } else if (event.type === 'keypress') {
        var code = event.charCode || event.keyCode;
        if ((code === 32) || (code === 13)) {
            return true;
        }
    } else {
        return false;
    }
}
