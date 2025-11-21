/*!
anchor focus
Fixes anchor focus in Chrome/Safari/IE
*/
// by setting the tabindex of the target container to -1 on click/enter
// see -> http://stackoverflow.com/questions/3572843/skip-navigation-link-not-working-in-google-chrome/6188217#6188217

$(document).ready(function(){

  $("a[href^='#']").click(function(evt){
      var anchortarget = $(this).attr("href");
      $(anchortarget).attr("tabindex", -1).focus();
  });

  // Fixes anchor focus in Chrome/Safari/IE by setting the tabindex of the
  // target container to -1 on page load
  if (window.location.hash) {
      $(window.location.hash).attr("tabindex", -1).focus();
  }
});

$(document).ready(function(){

  /* gestion de la hauteur du menu si N2 ouvert */

  function menuBehavior() {
    var $menus = $('.main-menu'),
        $itemWithChild = $menus.find('.menu-item.expanded > a');

    heightMainMenu("on");

    // gestion au survol
    $menus.find('li.menu-item a').hover(
      function() {
        $(this).parents("li").addClass("hover");

        if( $(this).parents("li").hasClass("expanded") ) {
          heightMainMenu("on");
        }
      },
      function() {
        $(this).parents("li").removeClass("hover");

        if( $(this).parents("li").hasClass("expanded") ) {
          heightMainMenu("off");
        }
      }
    );

    // version spécial desktop -- affichage sous menu au focus du parent
    if ( $(window).width() > 1029 ) {
      $menus.find('li.menu-item a').focus(function() {
        $(this).parents("li").addClass("focus");
        $(this).parent().children('.sub-menu').slideDown(200);
      }).blur(function() {
        $(this).parents("li").removeClass("focus");
        $(this).parent().siblings().children('.sub-menu').slideUp(200);
      });
    }
  }

  function heightMainMenu($switch) {
    // pousse le contenu pour laisser la place au sous menu
    $('.level-one').css('overflow','hidden');

    var $mainMenu = $('.main-menu'),
        heightL1 = $('.level-one').height(),
        heightL2 = $('.level-two').height(),
        minHeightMenu = heightL1 + heightL2 + 1;
        doMinHeight = false;

    // calcule de la hauteur si élément actif
    $('.main-menu .level-one > li').each(function( index ) {
      if ( $(this).hasClass('active-item') ) {
        doMinHeight = true;
      }
    });

    $('.level-one').css('overflow','inherit');

    if (doMinHeight == true) {
      $mainMenu.css('min-height',minHeightMenu);
    } else {
      if( $switch == "on") {
        $mainMenu.css('min-height',minHeightMenu);
      } else {
        $mainMenu.css('min-height','auto');
      }
    }
  }

  menuBehavior();
});

$(document).ready(function(){

  /* ---- select personnalisé ---- */
  // $(".form-select").chosen({disable_search:true});

  /* ---- afficher/cacher option partage / paramètre ---- */
  function toggleTip($button, $content) {
    if( $button.hasClass('opened') ) {
      $button.attr('aria-expanded', 'false').removeClass('opened');
      $content.attr('aria-hidden','true');
    } else {
      $button.attr('aria-expanded', 'true').addClass('opened');
      $content.attr('aria-hidden','false');
    }
  }

  function closeToggleTip() {
    var $buttons = $('.share-link, .parameter-link'),
        $contents = $('#tip-share, #tip-parameter');

    $buttons.each( function() {
      $(this).attr('aria-expanded', 'false').removeClass('opened');
    });

    $contents.each( function() {
      $(this).attr('aria-hidden','true');
    });
  }

  var $contentShare = $('#tip-share'),
      $contentParameter = $('#tip-parameter')

  $contentShare.attr('aria-hidden',true);
  $contentParameter.attr('aria-hidden',true);

  $('.share-link').click( function(e){
    e.preventDefault();
    toggleTip($(this), $contentShare);
  });

  $('.parameter-link').click( function(e){
    e.preventDefault();
    toggleTip($(this), $contentParameter);
  });

  $('.share-link, .parameter-link').on('keydown', function(e) {
    if (e.keyCode == 13 || e.keycode == 32) {
      toggleTip();
    }
  });

  $(document).on('keydown', function(e){
    if (e.keyCode == 27) {
      closeToggleTip();
    }
  })

  /* ---- afficher/cacher option téléchargement - page liste code ---- */
  var $downloadButton = $('.options-code .picto-download'),
      $downloadContent = $downloadButton.find('.content-tip-code');

  $downloadContent.attr('aria-hidden',true);

  $downloadButton.find('> a').hover(
    function() {
      $(this).attr('aria-expanded', 'true').addClass('opened');
      $(this).siblings('.content-tip-code').attr('aria-hidden','false');
    },
    function() {
      $(this).attr('aria-expanded', 'false').removeClass('opened');
      $(this).siblings('.content-tip-code').attr('aria-hidden','true');
    }
  );

  /* ---- onglets - gestion défilement horizontal ---- */
  /* calcule de la largeur des onglets pour voir
  si on a besoin d'une navigation horizontale*/
  var $items = $('.tabs__item a'),
      totalWidth = 0,
      $tabsParent = $('.tabs__list'),
      $tabsParentWidth = $('.tabs__list').width(),
      $button_nav_prev = $('.tabs .prev-tab'),
      $button_nav_next = $('.tabs .next-tab');

  $items.each( function() {
    totalWidth = totalWidth + $items.width();
  });

  if ( totalWidth > 1199 ) {

    $button_nav_prev.hide();

    $(".prev-tab").click(function () {
      var leftPos = $tabsParent.scrollLeft();
      $tabsParent.animate({
          scrollLeft: leftPos - 200
      }, 800);
      $button_nav_next.show();
    });

    $(".next-tab").click(function () {
      var leftPos = $tabsParent.scrollLeft();
      $tabsParent.animate({
          scrollLeft: leftPos + 200
      }, 800);
      $button_nav_prev.show();
    });

    var scrollLeftPrev = 0;
    $tabsParent.scroll(function () {
        var $elem = $tabsParent;
        var newScrollLeft = $elem.scrollLeft(),
            width=$elem.outerWidth(),
            scrollWidth=$elem.get(0).scrollWidth;

        if (scrollWidth-newScrollLeft==width) {
            $button_nav_next.hide();
        }
        if (newScrollLeft === 0) {
            $button_nav_prev.hide();
        }

        scrollLeftPrev = newScrollLeft;
    });

  } else {

    $button_nav_prev.hide();
    $button_nav_next.hide();

  }

  /* ---- filtres en accordéon ---- */
  $(function () {
    $('.js-accordion').accordion({
      headersSelector: '> .js-accordion__header', // relative to panel
      panelsSelector: '> .js-accordion__panel', // relative to wrapper
      buttonsSelector: '> button.js-accordion__header', // relative to wrapper
    });
  });

  /* ---- case à cocher - tout cocher / tout décocher ---- */
  var $resetLinkCheckbox = $('.js-reset-checkbox');

  $resetLinkCheckbox.click( function(e){
    e.preventDefault();

    var $this = $(this),
      $titleLink = $this.text(),
      $textOn = $this.attr('data-on'),
      $textOff = $this.attr('data-off'),
      $parent = $this.parents('.checkboxes-container'),
      $checkboxes = $parent.find('input[type="checkbox"]:not([disabled])');

    if ( $titleLink == $textOn ) {

      $checkboxes.each( function() {
        $(this).attr('checked', false);
      })

      $this.text($textOff);

    } else {

      $checkboxes.each( function() {
        $(this).attr('checked', true);
      })

      $this.text($textOn);
    }
  });

  /* ---- Afficher / cacher la colonne de gauche ---- */
  var $showHideColumn = $('.js-hide-col');

  $showHideColumn.click( function(e){
    e.preventDefault();

    var $this = $(this),
      $txtLink = $this.find('span')
      $titleLink = $txtLink.text(),
      $textOn = $this.attr('data-on'),
      $textOff = $this.attr('data-off'),
      $parent = $this.parents('.layout-colonne'),
      $colLeft = $parent.find('.col-left');

    if ( $titleLink == $textOn ) {

      $colLeft.hide();
      $this.addClass('column-hidden');
      $this.parents('.main-col').addClass('column-hidden');
      $txtLink.text($textOff);

    } else {

      $colLeft.show();
      $this.removeClass('column-hidden');
      $this.parents('.main-col').removeClass('column-hidden');
      $txtLink.text($textOn);
    }
  });

  /* ---- datepicker avec période ---- */
  $.datepicker._defaults.onAfterUpdate = null;

  var datepicker__updateDatepicker = $.datepicker._updateDatepicker;
  $.datepicker._updateDatepicker = function( inst ) {
    datepicker__updateDatepicker.call( this, inst );

    var onAfterUpdate = this._get(inst, 'onAfterUpdate');
    if (onAfterUpdate)
        onAfterUpdate.apply((inst.input ? inst.input[0] : null),
          [(inst.input ? inst.input.val() : ''), inst]);
  }


  $(function() {
    var cur = -1, prv = -1;

    $('.js-jrange div')
        .datepicker({
          changeMonth: true,
          changeYear: true,
          showButtonPanel: true,

          beforeShowDay: function ( date ) {
            return [true, ( (date.getTime() >= Math.min(prv, cur) && date.getTime() <= Math.max(prv, cur)) ? 'date-range-selected' : '')];
          },

          onSelect: function ( dateText, inst ) {
              var d1, d2;

              prv = cur;
              cur = (new Date(inst.selectedYear, inst.selectedMonth, inst.selectedDay)).getTime();
              if ( prv == -1 || prv == cur ) {
                prv = cur;
                $('.js-jrange input').val( dateText );
              } else {
                d1 = $.datepicker.formatDate( 'mm/dd/yy', new Date(Math.min(prv,cur)), {} );
                d2 = $.datepicker.formatDate( 'mm/dd/yy', new Date(Math.max(prv,cur)), {} );
                $('.js-jrange input').val( d1+' - '+d2 );
              }
          },

          onChangeMonthYear: function ( year, month, inst ) {
            //prv = cur = -1;
          },

          onAfterUpdate: function ( inst ) {
            $('<button type="button" class="ui-datepicker-close ui-state-default ui-priority-primary ui-corner-all" data-handler="hide" data-event="click">Done</button>')
            .appendTo($('.js-jrange div .ui-datepicker-buttonpane'))
            .on('click', function () {
              $('#jrange div').hide();
            });
          }
        })
        .hide()
        .position({
            my: 'left top',
            at: 'left bottom',
            of: $('.js-jrange input')
        });

    $('.js-jrange input').on('focus', function (e) {
          var v = this.value,
              d;

          try {
              if ( v.indexOf(' - ') > -1 ) {
                d = v.split(' - ');

                prv = $.datepicker.parseDate( 'mm/dd/yy', d[0] ).getTime();
                cur = $.datepicker.parseDate( 'mm/dd/yy', d[1] ).getTime();

              } else if ( v.length > 0 ) {
                prv = cur = $.datepicker.parseDate( 'mm/dd/yy', v ).getTime();
              }
          } catch ( e ) {
              cur = prv = -1;
          }

          if ( cur > -1 )
              $('.js-jrange div').datepicker('setDate', new Date(cur));

          $('.js-jrange div').datepicker('refresh').show();
        });

  });
});

/*!
Skip-link
Show skip-link on focus
*/

$(document).ready(function(){
  // affichage et masquage des liens d'évitement
  $('.skip-link a').on('focus', function () {
    $(this).parents('.container').addClass('skip-link-focus');
  }).on('blur', function () {
    $(this).parents('.container').removeClass('skip-link-focus');
  });
});
