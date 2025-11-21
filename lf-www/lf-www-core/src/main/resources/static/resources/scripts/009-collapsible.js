////////////////////////////////////////////////////////////////////
//----------------------collapsible.js----------------------------//
////////////////////////////////////////////////////////////////////

/**
 * file Script for custom collapsible elements
 */
'use strict';

$(document).ready(function(){
    initCollapsible();
});

function initCollapsible() {
  // toggle on click on the button
    // ne plus l'afficher au click sur le bouton, mais plutot au passage de la souris
    $('body').on('click', '.js-collapsible-cta', function(event) {
        var $cta = $(this);
        var $collapsible = $cta.closest('.js-collapsible');

        if ($cta.attr('aria-expanded') === 'false') {
            openCollapsible($collapsible);
        } else {
            closeCollapsible($collapsible);
        }
    });

    $('body').on('mouseenter', '.js-collapsible-cta', function(event) {
        var $cta = $(this);
        var $collapsible = $cta.closest('.js-collapsible');
        var isMiniBarButton = $collapsible.find('.js-collapsible-cta').first().attr('class').includes('collapse_mini_bar');
        var idButton = $collapsible.find('.js-collapsible-cta').first().attr('id');

        if (idButton != undefined && $cta.attr('aria-expanded') === 'false' && !isMiniBarButton && !idButton.includes('select-refine-') && !idButton.includes('search-select-and-or-')
            && !idButton.includes('search-select-filter-field-')) {
            openCollapsible($collapsible);
        }
    });

    $('body').on('mouseleave', '.js-collapsible', function(event) {
        var $collapsible = $(this);
        var $cta = $collapsible.find('.js-collapsible-cta');
        var collapsibleOffset = $collapsible.offset();
        var isMiniBarButton = $cta.attr('class').includes('collapse_mini_bar');
        var idButton = $cta.attr('id');
        var collapsibleOffsetRight = Math.trunc(collapsibleOffset.left + $collapsible.width());

        if (idButton != undefined && $cta.attr('aria-expanded') === 'true' && !isMiniBarButton && !idButton.includes('select-refine-') && !idButton.includes('search-select-and-or-') && !idButton.includes('search-select-filter-field-')
            && (collapsibleOffset.top > event.pageY || collapsibleOffset.left > event.pageX || collapsibleOffsetRight <= event.pageX)) {
            closeCollapsible($collapsible);
        }
    });

    $('body').on('mouseleave', '.js-collapsible-content', function(event) {
        var $cta = $(this);
        var $collapsible = $cta.closest('.js-collapsible');
        var isMiniBarButton = $collapsible.find('.js-collapsible-cta').first().attr('class').includes('collapse_mini_bar');
        var idButton = $collapsible.find('.js-collapsible-cta').first().attr('id');

        if(idButton != undefined && !isMiniBarButton && !isMiniBarButton && !idButton.includes('select-refine-') && !idButton.includes('search-select-and-or-')
            && !idButton.includes('search-select-filter-field-')){
            closeCollapsible($collapsible);
        }
    });

    // close on click somewhere else
    $('body').on('click focusin', function(event) {
        var $target = $(event.target);
        // maybe the click is somewhere inside a collapsible
        var $parent = $target.parents('.js-collapsible');

        // for all open collapsibles, but not the one where the click happens
        $('.js-collapsible.is-expanded').not($parent).each(function() {
            var $collapsible = $(this);
            // close them only if their data-collapsible-close==true
            if ($collapsible.attr('data-collapsible-close') === 'true') {
                closeCollapsible($collapsible);
            }
        });
    });

    // close on ESC key
    $('body').on('keypress', '.js-collapsible-content', function(event) {
        var $target = $(event.target);
        // maybe the click is somewhere inside a collapsible
        var $collapsible = $target.closest('.js-collapsible');
        var $cta = $collapsible.find('.js-collapsible-cta').first();

        var code = event.charCode || event.keyCode;
        if (code === 27) {
            closeCollapsible($collapsible);
            // to avoid losing the focus in a black hole : put it back on the button
            focusTarget($cta);
        }
    });
}

function openCollapsible($collapsible) {
    var $cta = $collapsible.find('.js-collapsible-cta').first();
    var $content = $('#' + $cta.attr('aria-controls'));

    $cta.attr('aria-expanded', 'true');
    $collapsible.addClass('is-expanded');
    $content.attr('aria-hidden', 'false');

    // custom event
    $collapsible.trigger('collapsible-open');
}

function closeCollapsible($collapsible) {
    var $cta = $collapsible.find('.js-collapsible-cta').first();
    var $content = $('#' + $cta.attr('aria-controls'));

    $cta.attr('aria-expanded', 'false');
    $collapsible.removeClass('is-expanded');
    $content.attr('aria-hidden', 'true');

    // custom event
    $collapsible.trigger('collapsible-close');
}


/**
 * Permet de faire apparaitre ou disparaitre une balise
 * @param id celui de la balise à manipuler
 */
function toogleEltById(id) {
    var elt = document.getElementById(id);
    if (elt.style.display === "none") {
      elt.style.display = "block";
    } else {
      elt.style.display = "none";
    }
}
