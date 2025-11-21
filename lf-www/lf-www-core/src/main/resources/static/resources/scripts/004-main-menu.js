////////////////////////////////////////////////////////////////////
//-------------------------main-menu.js---------------------------//
////////////////////////////////////////////////////////////////////

/**
 * file Handle main menu on desktop & mobile
 */

'use strict';

$(document).ready(function() {
  activeOpenMenu();
    initMainMenu();
    initMainMenuMobile();
});

/**********
* Fonction de gestion du menu principal et du sous-menu
**********/
function initMainMenu() {
  var $menuDesktop = $('.menu-desktop .main-menu'),
    mainMenuWidth = $menuDesktop.width();

  // Positionnement du menu actif
  var positionActiveMenu = function () {
    var $mainMenuActiveItemSubMenu = $menuDesktop.find('li.menu-item.active-item ul.sub-menu.level-two');
    if ( $mainMenuActiveItemSubMenu.length) {
      var windowWidth = $(window).width(),
      mainMenuWidth = $menuDesktop.width();
      // Affichage du sous-menu
      $mainMenuActiveItemSubMenu.show();

      // Positionnement du sous-menu
      $mainMenuActiveItemSubMenu.css('left', -(windowWidth - mainMenuWidth) / 2);
      $mainMenuActiveItemSubMenu.width( windowWidth );

      // Récupération de la hauteur du sous-menu
      var mainMenuActiveItemSubMenuHeight = $mainMenuActiveItemSubMenu.height();
      // Décalage du corps de la page
      $('.header-bottom').css('margin-top', mainMenuActiveItemSubMenuHeight);
    }
  }

  positionActiveMenu();

  // Récupération de tous les items du menu principal
  var $levelOneMenuItems = $menuDesktop.find('ul.level-one > li.menu-item').not(':first');
  // Pour tous les éléments du menu principal, sauf le logo
  $levelOneMenuItems.each(function(index, levelOneMenuItem) {
    var $levelOneMenuItem = $(levelOneMenuItem);

    var gainAttention = function($levelOneMenuItem) {
      mainMenuWidth = $menuDesktop.width();

      // Ajout de la classe "hover" au "li"
      $levelOneMenuItem.addClass("hover");
      // Masquage de tous les sous-menus sauf celui du menu actif
      $levelOneMenuItems.parent().children('ul.level-two').not('.active-item').hide();
      // Récupération du sous-menu concerné
      var $levelTwoMenu = $levelOneMenuItem.find('ul.level-two');
      // S'il s'agit de l'élément de menu actif, retour
      if ( $levelTwoMenu.hasClass('active-item') )
        return;
      // Affichage du sous-menu
      $levelTwoMenu.show();

      // Positionnement du sous-menu
      $levelTwoMenu.css('left', -($(window).width() - mainMenuWidth) / 2);
      $levelTwoMenu.width($(window).width());
    }

    // Lors d'un mouseenter de l'item
    $levelOneMenuItem.on('mouseenter', function(event) {
      var $this = $(event.currentTarget);
      gainAttention($this);
    });

    // Lors d'un focus du lien
    $levelOneMenuItem.children('a').on('focus', function(event) {

      // [ALM-214][Mantis-12449]: bug -> Navigation bloquée au clavier dans les pages intérieures
      // Supprimer le focus de tous les elements sauf pour celui qui est active par defaut
      var $currentElmtFocused = $(this).closest('ul.level-one > li.menu-item');
      var $allElmtFocused = $menuDesktop.find('ul.level-one > li.menu-item.expanded.hover, ul.level-one > li.menu-item.small-menu.expanded.hover').not('.active-item');
      $allElmtFocused.each(function() {
        var $elmt = $(this);
        if($currentElmtFocused != $elmt)
          looseAttention($elmt);
      });

      // donner le focus à l'element ou on se trouve
      var $this = $(event.currentTarget).parent('li.menu-item');
      gainAttention($this);
    });

    var looseAttention = function($levelOneMenuItem) {
      // Récupération du sous-menu concerné sauf celui du menu actif
      var $levelTwoMenu = $levelOneMenuItem.not('.active-item').find('ul.level-two');

      if ($levelTwoMenu.length == 0)
        return;

      // Masquage de tous les sous-menus, sauf celui qui est survolé
      $levelOneMenuItems.parent().children('ul.level-two').not($levelTwoMenu).hide();

      // Utilisation d'un timer (bug FF)
      resizeTimer = setTimeout(function() {
        // Détermination de si un sous-menu a le focus
        var isFocusOnLevelTwoMenuItem = false;
        var $levelTwoMenuItemsLinks = $levelTwoMenu.children('li.menu-item').children('a');
        $levelTwoMenuItemsLinks.each(function(index, levelTwoMenuItemLink) {
          if ($(levelTwoMenuItemLink).is(':focus'))
            isFocusOnLevelTwoMenuItem = true;
        });

        // Si la souris est sur le sous-menu
        // ou si le focus est sur un des items du sous-menu
        if ($levelTwoMenu.is(':hover')) {
          // Lors d'un mouseleave
          $levelTwoMenu.on('mouseleave', function(event) {
            // Suppression de la classe "hover" au "li"
            $levelOneMenuItem.removeClass("hover");
            // Masquage du sous-menu
            $levelTwoMenu.hide();
          });
        } else if (isFocusOnLevelTwoMenuItem) {
          // Lors d'un blur vers un autre item que ceux du sous-menu
          $levelTwoMenuItemsLinks.each(function(index, levelTwoMenuItemLink) {
            $(levelTwoMenuItemLink).on('blur', function(event) {
              // Détermination de si un item du sous-menu a le focus
              isFocusOnLevelTwoMenuItem = false;
              if ($(levelTwoMenuItemLink).parent().children('ul.level-three').length != 0) {
                isFocusOnLevelTwoMenuItem = true;
              }
              // Utilisation d'un timer (bug FF)
              resizeTimer = setTimeout(function() {
                $levelTwoMenuItemsLinks.each(function(index, itemLink) {
                  if ($(itemLink).is(':focus')) {
                    isFocusOnLevelTwoMenuItem = true;
                  }
                });
                if(!isFocusOnLevelTwoMenuItem) {
                  // Suppression de la classe "hover" au "li"
                  $levelOneMenuItem.removeClass("hover");
                  // Masquage du sous-menu
                  $levelTwoMenu.hide();
                }
              }, 10);
            });
          });
        } else {
          // Suppression de la classe "hover" au "li"
          $levelOneMenuItem.removeClass("hover");
          // Masquage du sous-menu
          $levelTwoMenu.hide();
        }
      }, 10);
    }

    // Lors d'un mouseleave de l'item
    $levelOneMenuItem.on('mouseleave', function(event) {
      var $this = $(event.currentTarget);
      looseAttention($this);
    });

    // Lors d'un blur du lien
    $levelOneMenuItem.children('a').on('blur', function(event) {
      var $this = $(event.currentTarget).parent('li.menu-item');
      looseAttention($this);
    });

    // Fonction pour fermer le menu et les sous-menus avec la touche ECHAP, lors du survol de celui-ci avec le souris
    $(document).on("keyup", function(e) {
      if (e.which == 27) {
        var $levelTwoMenu = $levelOneMenuItem.not('.active-item').find('ul.level-two');
        var $levelTwoMenuActive = $levelOneMenuItem.filter('.active-item').find('ul.level-two').find('li.hover');

        $levelOneMenuItem.removeClass("hover");
        $levelTwoMenu.hide();
        $levelTwoMenuActive.removeClass("hover");
      };
    });

  });

  // Récupération de tous les items des menus secondaires qui ont un sous-menu
  var $levelTwoMenuItems = $menuDesktop.find('ul.level-two').children('li.menu-item');
  // Pour tous les items des menus secondaires qui ont un sous-menu
  $levelTwoMenuItems.each(function(index, levelTwoMenuItem) {
    var $levelTwoMenuItem = $(levelTwoMenuItem);

    // Lors d'un mouseenter de l'item
    $levelTwoMenuItem.on('mouseenter', function(event) {
      var $this = $(event.currentTarget);
      $this.addClass('hover');
    });

    // Lors d'un focus du lien
    $levelTwoMenuItem.children('a').on('focus', function(event) {
      var $this = $(event.currentTarget).parent('li.menu-item');
      $this.addClass('hover');
      // Masquage de tous les sous-sous-menus sauf celui du sous-menu actif
      $levelTwoMenuItems.not($this).removeClass('hover');
    });

    // Lors d'un mouseenter de l'item
    $levelTwoMenuItem.on('mouseleave', function(event) {
      var $this = $(event.currentTarget);
      $this.removeClass('hover');
    });

    // Lors d'un blur du lien
    $levelTwoMenuItem.children('a').on('blur', function(event) {
      var $this = $(event.currentTarget).parent('li.menu-item');

      // Si le focus est perdu au profit d'un item du menu de niveau trois
      if ($this.children('ul.level-three').length != 0) {
        // Détermination de si un item du sous-sous-menu a le focus
        var isFocusOnLevelThreeMenuItem = false;
        // Utilisation d'un timer (bug FF)
        resizeTimer = setTimeout(function() {
          $this.children('ul.level-three').children('li.menu-item').children('a').each(function(index, itemLink) {
            if ($(itemLink).is(':focus')) {
              isFocusOnLevelThreeMenuItem = true;
            }
          });
          if(!isFocusOnLevelThreeMenuItem) {
            // Suppression de la classe "hover" au "li"
            $this.removeClass('hover');
          }
        }, 10);
      } else {
        // Suppression de la classe "hover" au "li"
        $this.removeClass('hover');
      }
    });

  });

  // Lors d'un resize de la fenêtre de navigation
  var resizeDelay = 100;
  var resizeTimer = null;
  $(window).on('resize', function() {
    if (resizeTimer !== null) {
      clearTimeout(resizeTimer);
    }
    resizeTimer = setTimeout(function() {
      // Trigger de l'évènement mouseleave
      $menuDesktop.find('.menu-item.active-item a').mouseleave();
      positionActiveMenu();
    }, resizeDelay);
  });

}

/**********
* Fonction de gestion du menu mobile
**********/
function initMainMenuMobile() {
    var $burgerButton = $('.button-burger'),
        $containerMainMenu = $('.menu-block'),
        $menu = $('.menu-mobile .main-menu'),
        $itemWithChild = $menu.find('.menu-item.expanded > a');

    $burgerButton.on('click', function(event){
        // on cache le bouton burger menu fermé
        // on affiche le bouton burger menu ouvert et le menu principal
        // et vice versa
        if( $('.top-content .button-burger').hasClass('opened-menu') ) {
            $containerMainMenu.hide();
            $(this).attr('aria-expanded','false');
            $(this).removeClass('opened-menu');
        } else {
            $containerMainMenu.show();
            $(this).addClass('opened-menu');
            $(this).attr('aria-expanded','true');
        }
    });

    // init closed menu
    $containerMainMenu.hide();
    $('.top-content .button-burger').attr('aria-expanded', 'false').removeClass('opened-menu');

    // pour version tactile
    // comportement au clic sur item
    // gestion navigation : 1er clique on déploie les niveaux 2
    // initialisation de l'attribut 'aria-expanded' à false indique
    // que les niveaux inférieurs ne sont pas dépliés

    $menu.find('.menu-item.expanded > a').attr('aria-expanded','false');

    $itemWithChild.on('click keypress', function(event){
        if(a11yClick(event) === true){
            event.preventDefault();
            // on est sur du tactil, unbind de l'event click

            // plier déplier sur les éléments parents
            // pas de page derrière les éléments parents
            if( $(this).attr('aria-expanded') == 'false' ){
                $(this).attr('aria-expanded','true');
            } else {
                $(this).attr('aria-expanded','false');
            }

        }
    });
}

/**********
* Fonction de modification du menu en fonction du fil d'ariane
**********/
function activeOpenMenu(){
  //On récupère les éléments du fil d'ariane sauf le lien accueil
  $('#filAriane').find('li:not(.home)').each(function(){

    //On récupère le lien de chaque niveau
    var a = $(this).children("a")[0];
    var href = '';

    //Si on trouve un lien on récupère son pathname
    if(a){
      href = a.pathname + a.search;

    }else{
      //Sinon on vérifie si on est dans le cas d'un élément strong "Dernier élément de la liste par exemple"
      var strong =$(this).children("strong[aria-current='page']")[0];
      if(strong){
        //On récupère sa référence dans le menu
        href = $(strong).attr('data-ref');
      }
    }

    //On vérifie si on a bien récupéré une référence
    if(href){
      //On récupère l'élément dans le menu ayant la même référence
      var link = $(".main-menu a[href$='"+href+"']");

      //Si on a trouvé un élément alors on ajouteactif sur le titre du lien
      //et on active l'élément parent pour qu'il s'ouvre (N'ouvre pas les listes)
      if(link.length>0){
        link.each(function(){
          // si l'url contient CNIL on actif le titre Autorités sinon on actif les autres titres
          if(document.URL.indexOf('/cnil/id/CNILTEXT') > -1){
            var docTitleAutourDeLoi = document.getElementById('navigation').querySelector('[href="/contenu/menu/autour-de-la-loi"]');
            var textTitle = document.getElementById('navigation').querySelector('[title^="Autorités"]');
            if(docTitleAutourDeLoi != null && !docTitleAutourDeLoi.parentElement.classList.contains('active-item')){
              this.title+=" - actif";
              $(this).parent().addClass("active-item");
              if(textTitle!=null && !textTitle.title.includes('actif')){
                textTitle.parentNode.classList.add("active-item");
                textTitle.title+=" - actif";
              }
            }
          }
          else{
            this.title+=" - actif";
            $(this).parent().addClass("active-item");
          }

        })
      }
    }

  });
}
