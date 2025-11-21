////////////////////////////////////////////////////////////////////
//---------------------lf_jorf_consult.js-------------------------//
////////////////////////////////////////////////////////////////////

function dealWithCheckValue($facettes){

    // On récupère les fieldset des facettes
    var listFromFacettes=[] ;

    $facettes.each(function() {
      //On rajoute à la liste l'ensemble des identifiants des éléments sélectionnés
      var list = getSelectedItems($(this));
      var facette = {id:$(this).attr('id') , liste:list};
      listFromFacettes.push(facette);
    });

    // On effectue le filtrage
    showOrHideElements(listFromFacettes);

    // On nettoie les éléments vides
    hideEmptyTitles();

    //
    $facettes.each(function() {
      var dataTagFacette = $(this).attr('id');

      var allSelection=[];
      var listFacetteWithoutMyFilter =[];
      $(listFromFacettes).each(function(){
        if(this.id != dataTagFacette){
          listFacetteWithoutMyFilter.push(this.liste);
        }
      });

      //Si on a bien des éléments à montrer / cacher
      if(listFacetteWithoutMyFilter.length){
        var listToCheck = listFacetteWithoutMyFilter[0];
        //On parcourre notre première boucle qui contient nos tableaux d'ids
        for(var j=0; j<listToCheck.length;j++){
          var found = true;

          //Pour chaque élément du tableau, on va vérifier qu'il est bien contenu dans les autres
          for(var i =1;i<listFacetteWithoutMyFilter.length;i++){
            if($.inArray(listToCheck[j],listFacetteWithoutMyFilter[i])<0){
              found = false;
            }
          }
          //On rajoute alors l'id à la liste des éléments à afficher
          if(found){
            allSelection.push(listToCheck[j]);
          }
        }

      }

      $(this).find('.search-filter-criterion-content .filter-autocomplete').each(function() {
        var json = jQuery.parseJSON($(this).attr('data-autocomplete'));

        if (myFacetteNotReload==null || myFacetteNotReload.attr('data-name') !== $(this).attr('data-name')) {

          var optionSelect = $(this).find(".filter-autocomplete-content .search-choice .form-check .form-check-input")
          var listWithoutMyFilter = [];
          $(allSelection).each(function(){
              if(this.length){
                listWithoutMyFilter.push($('#'+this)[0]);
              }

          });

          optionSelect.each(function(){
            var liElem = 0;
            var showHiddenElem = ":not([aria-hidden='true'])";
            var facetteValue = $(this).attr('value');

            $(listWithoutMyFilter).each(function(){
              if(facetteValue != 'Inconnu' && this.attributes !=null && this.attributes.getNamedItem("data-"+dataTagFacette) != null && this.attributes.getNamedItem("data-"+dataTagFacette).value===facetteValue){
                liElem++;
              }else if(facetteValue === 'Inconnu' && this.attributes !=null && this.attributes.getNamedItem("data-"+dataTagFacette) == null ){
                liElem++;
              }
            });
            var $option = $(this);
            var element = jQuery.grep(json, function(x){
              return x.id === $option.attr('id');
            })[0];

            element.nb = liElem;
            element.checked = $option.is(":checked") ? "checked" : "";
          });

          $(this).find('.filter-autocomplete-content').empty();

          $(this).attr('data-autocomplete', JSON.stringify(json));

          instantiateFilterAutocomplete($(this));
        }
      });
    });

}

function getSelectedItems(facette) {
  //Pour chaque élément sélectionné parmi les facettes
  var optionSelect = facette.find(".search-filter-criterion-content .filter-autocomplete .filter-autocomplete-content .search-choice .form-check input.form-check-input:checked");
  var arrayId=[];
  var dataTagFacette = facette.attr('id');

  //Si on a bien des éléments sélectionnés
  if(optionSelect.length){
    optionSelect.each(function() {
      var facetteValue = $(this).attr('value');
      var liElem;

      //On va cherche l'élément li correspondant à la facette cochée
      if(facetteValue != 'Inconnu'){
        liElem = $("div[data-noeud-jorf] li[data-"+dataTagFacette+"=\""+facetteValue+"\"]");
      } else {
        liElem = $("div[data-noeud-jorf] li:not([data-"+dataTagFacette+"])");
      }

      liElem.each(function(){
        arrayId.push($(this).attr('id'));
      });
    });
  }else{
    //Sinon on va chercher tout l'arbre
    $("div[data-noeud-jorf] li").each(function(){
      arrayId.push($(this).attr('id'));
    });
  }


  return arrayId;

}


function hideEmptyTitles(){
  // On nettoie les affichages pour ne pas avoir de parent vide
  var $divList = $("div[data-noeud-jorf]");
  $divList.each(function() {
    var notEmptyList = $(this).find("li[aria-hidden='false']");
    if(notEmptyList.length){
      $(this).show();
      $(this).attr('aria-hidden','false');
    }else{
      $(this).hide();
      $(this).attr('aria-hidden','true');
    }
  });
}


function showOrHideElements(listFromFacettesObject){

  var allSelection=[];
  var listFromFacettes=[];

  $(listFromFacettesObject).each(function(){
    listFromFacettes.push(this.liste);
  });

  //Si on a bien des éléments à montrer / cacher
  if(listFromFacettes.length){
    var listToCheck = listFromFacettes[0];
    //On parcourre notre première boucle qui contient nos tableaux d'ids
    for(var j=0; j<listToCheck.length;j++){
      var found = true;

      //Pour chaque élément du tableau, on va vérifier qu'il est bien contenu dans les autres
      for(var i =1;i<listFromFacettes.length;i++){
        if($.inArray(listToCheck[j],listFromFacettes[i])<0){
          found = false;
        }
      }
      //On rajoute alors l'id à la liste des éléments à afficher
      if(found){
        allSelection.push(listToCheck[j]);
      }
    }

  }

  var $divList = $("div[data-noeud-jorf] li");
  $divList.each(function() {
    if($.inArray($(this).attr('id'),allSelection)>=0){
      $(this).show();
      $(this).attr('aria-hidden', 'false');
    }else {
      $(this).hide();
      $(this).attr('aria-hidden', 'true');
    }
  });


}


function facetteJorfSoumission($checkbox) {

  var form = $('#form_sommaire_jo');

  var $facettes = form.find(".search-filter .search-filter-content .search-filter-criterion fieldset:has(.search-filter-criterion-content .filter-autocomplete)");

  if ($checkbox == null || !$checkbox.attr('disabled') || $checkbox.attr('disabled')!='disabled') {
    // On parse le formulaire pour récupérer tous les éléments à
    // afficher/masquer
    dealWithCheckValue($facettes);
  }

  updateHistoryUrlWithSearch(form);
  updateSearchLive();
  myFacetteNotReload = null;
}

function updateHistoryUrlWithSearch(form) {
  addCheckValueToForm(form);
  var dataToSend = form.find("input[type='hidden'], .search-filter .search-filter-content .search-filter-criterion .search-filter-criterion-content .filter-autocomplete .filter-autocomplete-content .search-choice .form-check input.form-check-input:checked").serialize();
  var path = window.location.pathname;
  history.replaceState(null, '', path + '?' + dataToSend);
}

// Ce script s'exécute au chargement de la page pour récupérer dynamiquement un jeton
// de sécurité CSRF. Il l'injecte ensuite dans tous les formulaires de la page qui en ont
// besoin. Cela permet à la page HTML d'être mise en cache sans contenir un jeton périmé,
// garantissant que les soumissions de formulaires sont toujours sécurisées avec un jeton valide.
document.addEventListener('DOMContentLoaded', () => {
    // On sélectionne TOUS les champs cachés pour le jeton.
    const csrfTokenInputs = document.querySelectorAll('input[name="_csrf"]');

    // On ne lance l'appel AJAX QUE si on a trouvé au moins un champ.
    if (csrfTokenInputs.length > 0) {
        fetch('/csrf-token')
            .then(response => {
                if (!response.ok) {
                    throw new Error(`Erreur réseau: ${response.statusText}`);
                }
                return response.json();
            })
            .then(data => {
                // On boucle sur chaque champ trouvé et on met à jour sa valeur.
                csrfTokenInputs.forEach(input => {
                    input.value = data.token;
                });
            })
            .catch(error => {
                console.error('Erreur lors de la récupération du jeton CSRF.', error);
            });
    }
});
