////////////////////////////////////////////////////////////////////
//-------------------lf_advanced_search.js------------------------//
////////////////////////////////////////////////////////////////////

var charList = ['/', '\\', '&', ';' , '<' , '>']; // etc...


function deleteBlock(id){
  if(id!=="group-initial" && typeof id!=='undefined' && id!=='block-rule-0-1'){
    var myParentsBlock;
    if(id.indexOf('group')>=0){
      myParentsBlock=$('#'+id).parent().closest('fieldset');
    }else{
      myParentsBlock=$('#'+id).closest('fieldset');
    }


    $('#'+id).remove();
    if(myParentsBlock.children('.item-advanced-search').children(".group-rules").length<1
        && myParentsBlock.children('.item-advanced-search').children(".one-rule").length<1 ){
      deleteBlock(myParentsBlock.attr('id'));
    }
  }
  updateSwitch();
}

function deleteRule(id){
  deleteBlock(id);
}

function createRule(idLevel, myLevel, numRegle,nbChild){
  var urlAjax = "/search/createRule";
  var dataToSend = "idLevel="+myLevel+"&numRegle="+numRegle;

  if(nbChild<2){
    dataToSend+="&firstChild=true";
  }

  ajaxConstruct(urlAjax, dataToSend, idLevel);
}

function createBlock(idLevel, myLevel,nbChild){
  var urlAjax = "/search/createBlock";
  var dataToSend = "idLevel="+myLevel;

  if(nbChild<2){
    dataToSend+="&firstChild=true";
  }

  ajaxConstruct(urlAjax, dataToSend, idLevel);
}


function ajaxConstruct(urlAjax, dataToSend, idLevel){
  $.ajax({
        beforeSend: function(request) {
          var token = $("meta[name='_csrf']").attr("content");
          var header = $("meta[name='_csrf_header']").attr("content");
          request.setRequestHeader(header, token);
        },
        headers: {
            Accept: "text/html, application/xhtml+xml",
            "Content-Type": "text/html, application/xhtml+xml"
          },
        url : urlAjax,
        type : 'GET',
        data : dataToSend,
        dataType: 'html',
        success : function(result, statut){
          $('#group-'+idLevel).children('fieldset').children('.item-advanced-search').append(result);
          var newElem = $('#group-'+idLevel).children('fieldset').children('.item-advanced-search').children().last();
          addEvent(newElem);
          updateSwitch();
          updateActions();
          focusTarget(newElem);
        },
        error: function(jqXHR, textStatus, errorThrown) {
        }
  });
}


function updateActions() {
  // Vérification de l'action ajouter règle
  $('.advanced-search-form .addRule').each(function(index, value) {
    var group = $("#"+$(this).data('cible'));
    var nbItems = group.children('fieldset').children('.item-advanced-search').children(".one-rule,.group-rules").length;

    if (nbItems >= 5) {
      $(this).parent('.search-action-item').hide();
      $(this).parent('.search-action-item').attr('aria-hidden','true');
    } else {
      $(this).parent('.search-action-item').show();
      $(this).parent('.search-action-item').attr('aria-hidden','false');
    }
  });

  //Vérification de l'action ajouter groupe
  $('.advanced-search-form .addGroup').each(function(index, value) {
    var group = $("#"+$(this).data('cible'));
    var nbItems = group.children('fieldset').children('.item-advanced-search').children(".one-rule,.group-rules").length;
    var parentLevel = group.attr("id").split("group-")[1];

    if (nbItems >= 5 || !(parentLevel === 'initial' || parentLevel.match(/^block-[0-9]$/gm) || parentLevel.match(/^block-[0-9]-[0-9]$/gm))) {
      $(this).parent('.search-action-item').hide();
      $(this).parent('.search-action-item').attr('aria-hidden','true');
    } else {
      $(this).parent('.search-action-item').show();
      $(this).parent('.search-action-item').attr('aria-hidden','false');
    }
  });
}

function addEvent(element){
  element.find('.addRule').on('click',function(event){
    var myGroup = $("#"+$(this).data('cible'));
    var nbChild = myGroup.children('fieldset').children('.item-advanced-search').children(".one-rule").length + myGroup.children('fieldset').children('.item-advanced-search').children(".group-rules").length;
    var myNum = myGroup.children('fieldset').children('.item-advanced-search').children(".one-rule").length+1;
    if(myNum<6){
      var myLevel = "0";
      var myParent = myGroup.attr("id").split("group-")[1];
      if(myGroup.attr("id") !== "group-initial"){
        myLevel = myParent;
      }

      createRule(myParent, myLevel, myNum,nbChild);
    }
  });

  element.find('.addGroup').on('click',function(event){
    var myGroup = $("#"+$(this).data('cible'));
    var nbChild = myGroup.children('fieldset').children('.item-advanced-search').children(".one-rule").length + myGroup.children('fieldset').children('.item-advanced-search').children(".group-rules").length;
    var myNum = myGroup.children('fieldset').children('.item-advanced-search').children(".group-rules").length+1;
    var myLevel = "1";
    var parentLevel = myGroup.attr("id").split("group-")[1];
    if(myNum<6){
      if(parentLevel==='initial' || parentLevel.match(/^block-[0-9]$/gm) || parentLevel.match(/^block-[0-9]-[0-9]$/gm)){
        if(myGroup.attr("id") !== "group-initial"){
          myLevel = parentLevel;
        }
        myLevel+="-"+myNum;

        createBlock(parentLevel, myLevel,nbChild);
      }
    }
  });

  element.find('.removeGroup').on('click keypress touch',function(event){
    if(a11yClick(event)){
      deleteBlock($(this).data('cible'));
      updateActions();
      updateAlerts();
    }
  });

  element.find('.removeRule').on('click keypress touch',function(event){
    if(a11yClick(event)){
      deleteRule($(this).data('cible'));
      updateActions();
      updateAlerts();
    }
  });

  element.find('.search-select-content').each(function() {
    checkTargets(this);
    });


  element.find('.text-input').on('paste input keydown', function(e) {
      //au moindre changement de la valeur de saisie on retire les messages d'erreurs && on réactive le
      //bouton 'Lancer la recherche' car bloqué suite à l'implémentation pour [1.6.3.2][ALM-1559] Mantis 14910

    $(".alert")?"":$(".search-advanced-submit button[disabled]").removeAttr("disabled");

    if (e.keyCode == 13 && !$(".launch-search-btn").attr("disabled") && $(".page-advanced-search-form").length>0) {
      //gestion de l'événement lors du click sur le clavier ENTRER dans les recherches avancées , on check avant qu'il n'existe aucune div de type block-input-errors si il y'a au moins une div on return false (ne rien faire)

      /** Dans le cas des recherches avancées à multiples critères on set à 'required' l'attribut de validation
          des input afin que la validation d'une saisie vide ne soit plus autorisée.
          Dans le cas d'une recherche à un critère nous autorisons la validation de la recherche qui aura '*'
          en saisie afin de requêter ElastiSearch de manière <<match all>>
      **/
      if($(".search-remove").length>0) {
          $(".search-input input").attr("data-validation","required");
      }else {
          $(".search-input input").removeAttr("data-validation");
      }
        //on check qu'il n'existe aucune erreur de validations dans inputs, s'il y en a isValidForm return false
      var isExistAlerteMessage = $(".alert-danger").length?true:false;
      var isInputErrorsValidator = isValidForm($(".search-input"), true);
      if (!$(".launch-search-btn").attr("disabled") && (isExistAlerteMessage || isInputErrorsValidator == false)) {
        e.preventDefault();
      } else {
          if (validQuote()) {
                    generateQuery();
        }
      }
    } else if (e.keyCode == 13){
      checkOtherErrors($(".search-input"),true);
    }
  });
  // retire l'encadrer rouge qui restait après le retrait du message d'erreur
    $('.removeRule').click(function(){
        if (!document.getElementById("input-search-0-1-error")) {
            $("#input-search-0-1")[0].style.border = "0";
        }
    })
}

function validQuote() {
    var all = true;
    var validQuoteMark = $(".text-input").each( function(index, value) {
      all = all & (isValidQuoteMark($(value).val()));
    });
    return all;
}

function updateSwitch() {
  $('.item-advanced-search').each(function() {
    var $item = $(this);
    var $switchInputs = $item.find('.type-and-or button');
    // if there is only one rule in the item, disable the switch
    if ($item.children('.one-rule, .group-rules').length <= 1) {
      $item.addClass('single');
      $switchInputs.prop('disabled', true);
    } else {
      $item.removeClass('single');
      $switchInputs.removeAttr('disabled');
    }
  });
}

function reinitSearch(){
  $('#group-block-0-radio-and').click();
  $("#group-initial").children('fieldset').children('.item-advanced-search').children(".group-rules").each(function(){
    deleteBlock($(this).attr('id'));
  });
  $("#group-initial").children('fieldset').children('.item-advanced-search').children(".one-rule").each(function(){
    deleteRule($(this).attr('id'));
  });

  $('#input-search-0-1').val('');
  $('#select-filter-content-all').click();
  $('#select-target-group-0-1-input-ALL').click();
  $('#select-filter-word-0-1-ALL').click();

  reinitPreciseFacet();
  initSearchTagFilter();
  updateActions();
}

function updateAlerts(){
  if ($('.removeRule').length===0){
    if ($('#input-search-0-1').val().length==0){
      $('#input-search-0-1-error').parent().remove();
      $('#launch-search-btn-all').removeAttr('disabled');
    }
  }
  if ($('alert-danger').length===0){
    $('#launch-search-btn-all').removeAttr('disabled');
  }
}

function generateQuery(){
  var query = generateQueryGroup($("#group-initial"));

  var oldParams = window.location.search;
  var params;
  var origine = "";
  var tabSelect = $("input[name='tab_selection']:checked").val();


  if(tabSelect==='lawarticledecree'){
    tabSelect='lois';
  }

  // En recherche avancée si on n'a saisi aucun critère de recherche on force une recherche * dans tous les champs
  if (query.length<=0) {
    query='{(@ALL[t"*"])}';
  }

  if(isValidForm($('#form_facette_'+tabSelect))){
    var url = "/search/"+tabSelect;
    var advancedSearchParams = $('#form_facette_'+tabSelect).find("select, textarea, input").serialize();
    advancedSearchParams += '&' + $('#form_preference_affichage_'+tabSelect).find("select, textarea, input").serialize();

    advancedSearchParams = stripListFromEmptyParam(advancedSearchParams);

    if((advancedSearchParams.indexOf("etatTexte=&") < 0 && strEndWith(advancedSearchParams, "etatTexte=")===false && advancedSearchParams.indexOf("etatTexte=") >= 0)
        || (advancedSearchParams.indexOf("etatArticle=&") < 0 && strEndWith(advancedSearchParams, "etatArticle=")===false && advancedSearchParams.indexOf("etatArticle=") >= 0)){

      if(advancedSearchParams.length>0){
        advancedSearchParams +="&typeRecherche=etat";
      }else {
        advancedSearchParams +="typeRecherche=etat";
      }

    }else{
      if(advancedSearchParams.length>0){
        advancedSearchParams+="&typeRecherche=date&init=true";
      } else {
        advancedSearchParams="typeRecherche=date&init=true";
      }
    }

    advancedSearchParams+="&page=1";

    //On retire les paramètres qui nous embêtent : origine et searchField
    if(oldParams.split("origine=").length>1){
      origine = oldParams.split("origine=")[1].split("&")[0];
    }
    if(oldParams.split("searchField=").length>1){
      origine = oldParams.split("searchField=")[1].split("&")[0];
    }


    if(oldParams!== "" && $("#select-tab").val()===origine){
      oldParams = oldParams.substring(1);
      var paramsArray = oldParams.split('&');
      var newParams = "";
      for(var i = 0; i< paramsArray.length; i++){
        var paramSet = false;
        var curParam = paramsArray[i].split("=")[0];

        if(curParam==='query'){
          //On remplace le paramètre de query par la bonne valeur
          newParams+="query="+encodeURIComponent(query);
          paramSet = true;
        }else if(curParam==='tab_selection'){
          //On remplace le paramètre de tab_selection par la bonne valeur
          if(tabSelect==="lois"){
            tabSelect="lawarticledecree";
          }
          newParams+="tab_selection="+tabSelect;
          paramSet = true;
        }else{
          if (curParam.length>0) {
            var select = $("select[name="+curParam+"],input[name="+curParam+"]");
            //Si on n'a pas du tout le paramètre parmi les filtres avancé on le rajoute
            if(advancedSearchParams.indexOf(curParam)<0 && select.length<=0){
              newParams+=paramsArray[i];
              paramSet = true;
            }
          }
        }

        if(i<paramsArray.length-1 && paramSet===true){
          newParams+="&";
        }
      }
      params = newParams;
      if (params.indexOf("query=")<=0) {
        params+='&query='+encodeURIComponent(query);
      }
    }else{

      if(tabSelect==="lois"){
        tabSelect="lawarticledecree";
      }
      params="tab_selection="+tabSelect;
      params+="&query="+encodeURIComponent(query);
    }

        $('.eac-item .pdcSuggest').each(function(){
            if( $(this).text()==$("#pdcSearchArbo").val()){
                $(".launch-search-btn").attr('value', "T");
            }
        });
    if(!isEmpty($('#pdcSearchArbo').val()) && $(".launch-search-btn").attr("value")=="F"){
            $('#pdcError').length==0?$('#pdcSearchArbo').before('<div id="pdcError" role="alert" class="alert alert-danger block-input-errors" aria-live="assertive" aria-relevant="additions removals"><span aria-hidden="true" class="icon"></span><div class="alert-content"> Le mot-clé n\'a pas été trouvé dans le plan de classement</div></div>'):'';
            /*e.preventDefault();*/
        }else {

            if(advancedSearchParams.length >0){
                if(strEndWith(params,'&') === false){
                    params += '&';
                }

                window.location.href = url+"?"+params+advancedSearchParams;
            } else {
                window.location.href = url+"?"+params;
            }
    }
  }
}

function strEndWith(str, end){
  return str.lastIndexOf(end) === (str.length - end.length);
}

function generateEntryUrl(){
  var url = "/recherche";
  var params = window.location.search;
  var path = window.location.pathname;
  var splitPath = path.split('/');
  var name = "";
  if(params.indexOf("isAdvancedResult=true")<0){
    params = adaptForAdvancedSearch(params);
  }
  if(splitPath.length){
    name=splitPath[splitPath.length-1].split(";")[0];
  }

  if(params!==""){
    if(params.indexOf("origine=")<0){
      params+="&origine="+name;
    }
  }else{
    params="?origine="+name;
  }
  window.location.href = url+params;
}

function generateQueryRule(rule){
  var query = "";
  var idLevel = rule.attr('id').split('block-rule-')[1];
  var terms = $("#input-search-"+idLevel).val().replace(/[\(\)]/g,'');
  if(terms !== ""){
    var type = $("#select-refine-"+idLevel).val();
    if(type==='ALL'){
      query = generateALLQuery(terms, idLevel);
    }else if (type==='ONE'){
      query = generateONEQuery(terms);
    }else if (type==='EXCEPT'){
      query = generateEXCEPTQuery(terms, idLevel);
    }else if (type==='EXACT'){
      query = generateEXACTQuery(terms, idLevel);
    }else if (type==='EXACTEXCEPT'){
      query = generateEXACTEXCEPTQuery(terms, idLevel);
    }
  }
  if(query !== "" ){
    if($("#select-target-group-"+idLevel+"-control").length){
      query= "@"+$("#select-target-group-"+idLevel+"-control").val()+"["+query+"]";
    }
    query = "("+query+")";
  }
  return query;
}

function generateALLQuery(terms, idLevel){
  var query="";

  var proximity = $("#select-filter-word-"+idLevel+"-proximity").val();


  query += 't"'+terms+'"';
  if(proximity.length>0){
    query+='~'+proximity;
  }
  return query;
}

function generateONEQuery(terms){
  var query="";

  query += 'u"'+terms+'"';
  return query;
}

function generateEXCEPTQuery(terms, idLevel){
  var query="";

  query += 's"'+terms+'"';
  return query;
}

function generateEXACTQuery(terms, idLevel){
  var query='e"'+terms+'"';
  return query;
}

function generateEXACTEXCEPTQuery(terms, idLevel){
  var query='r"'+terms+'"';
  return query;
}

function generateQueryGroup(group){
  var query ="";
  var operator ="";
  if(group.attr('id')!=null){
    var groupName = group.attr('id').replace('initial','block-0');
    if($("#"+groupName+'-radio-and').is(':checked')){
      operator = " && ";
    }else{
      operator = " || ";
    }
    var first = true;
    group.children('fieldset').children('.item-advanced-search').children(".one-rule").each(function(){
      if(first){
        query+=generateQueryRule($(this));
        first=false;
      }else{
        var result = generateQueryRule($(this));
        if(result!==""){
          query+=operator + result;
        }

      }

    });

    group.children('fieldset').children('.item-advanced-search').children(".group-rules").each(function(){
      if(first){
        query+=generateQueryGroup($(this));
        first=false;
      }else{
        var result = generateQueryGroup($(this));
        if(result!==""){
          query+=operator + result;
        }
      }

    });
  }


  if(query!==""){
    query= "{"+decodeURIComponent(encodeURIComponent(query))+"}";
    if($("#select-target-group-"+group.attr('id')+"-control").length){
      query= "@"+$("#select-target-group-"+group.attr('id')+"-control").val()+"["+query+"]";
    }
  }

  return query;
}

function generatePreciseQuery(){

  var params = window.location.search

  var tabSelect = "all";

  var $select = $("#fonds");
  $select.find('.form-check-input:checked').each(function(index, filter) {
    tabSelect = $(filter).val().toLowerCase();
  });

  if(tabSelect==="legi"){
    tabSelect="lois";
    params = params.replace(/tab_selection=all/g, "tab_selection=lawarticledecree");
    params = params + "&init=true";
  } else {
    params = params.replace(/tab_selection=all/g, "tab_selection=" + tabSelect);
  }

  var url = "/search/"+tabSelect;

  if(tabSelect === "kali"){
    params = params + "&init=true";
  }

  params = params.replace(/[?&]fonds=([^&#]*)/g, "");

  if(!params.startsWith('?')) {
    params = '?' + params;
  }

  window.location.href = url+params;
}

function checkTargets(targets){
  var tab;
  var tabSelected = $("input[name='tab_selection']:checked").val();
  var config=getConfigFromBaseSelected(tabSelected);
  var targetsEnable = [];

  if(tabSelected==='lawarticledecree'){
    tabSelected='lois';
  }

  for(var i=0; i<tabTarget.length;i++){
    if(tabTarget[i].tabName.toLowerCase() === tabSelected.toLowerCase()){
      tab = tabTarget[i];
      break;
    }
  }
  if(config!=null){
    targetsEnable = config.targets.split(',');
    $(targets).each(function(){

      $(this).find("input.radio-target").each(function(){

        showHideTargetAccordingToBase(this,targetsEnable,config);

      });

    });

    $('.form-advanced-search').each(function(){
      $(this).hide();
      $(this).attr('aria-hidden','true');
    });
  }

  if(tab!=null){
    $('#form_facette_'+tab.tabName).show();
    $('#form_facette_'+tab.tabName).attr('aria-hidden','false');
    $('#form_preference_affichage_'+tab.tabName).show();
    $('#form_preference_affichage_'+tab.tabName).attr('aria-hidden','false');
  }
}

function reinitPreciseFacet(){
  $(".search-filter-criterion input[type='text'], .search-filter-criterion input[type='hidden']").each(function(){
    $(this).val('');

  });

  $(".search-filter-criterion input[type='checkbox']").each(function(){
    this.checked=false;
  });

  $(".search-filter-criterion select option:selected").each(function(){
    this.selected=false;
  });
}


$(function(){
  addEvent($(".page-advanced-search-form"));

  $('.advanced-search-reset-link').on('click keypress touch',function(event){
    if(a11yClick(event)){
      reinitSearch();
    }
  });

  $('.launch-search-btn').on('click keypress touch',function(event){
        /** Dans le cas des recherches avancées à multiples critères on set à 'required' l'attribut de validation
        /*  des input afin que la validation d'une saisie vide ne soit plus autorisée.
        /*  Dans le cas d'une recherche à un critère nous autorisons la validation de la recherche qui aura '*'
        /*  en saisie afin de requêter ElastiSearch de manière <<match all>>
        **/
        if($(".search-remove").length>0) {
            $(".search-input input").attr("data-validation","required");
        }else {
            $(".search-input input").removeAttr("data-validation");
        }

    if ($('.alert-danger').length===0){

          //on check qu'il n'existe aucune erreur de validations dans inputs, s'il y en a isValidForm return false
          var isInputErrorsValidator = isValidForm($(".search-input"), true);
          if(isInputErrorsValidator == false){
        return false;
      }else{
        if(a11yClick(event) && validQuote()) {
          generateQuery();
        }
      }
    }
    checkOtherErrors($(".search-input"),true);
  });

  $('.page-advanced-search-form .search-reset-cta').on('click keypress touch',function(event){
    if(a11yClick(event)){
      resetInput(this);
    }
  });


  $('.search-resume-modify').on('click keypress touch',function(event){
    if(a11yClick(event)){
      generateEntryUrl();
    }
  });

  $('.search-resume-modify-precise').on('click keypress touch',function(event){
    if(a11yClick(event)){
      generatePreciseQuery();
    }
  });

  $('body').on('change', '#group-initial .search-select .form-check-input', function() {
    var $choice = $(this);

    // Si le premier search-select est étendu, c'est que nous sommes entrain de changer le "fond"
    var $isFondChange = $('#group-initial .search-select').attr('class').includes("is-expanded");

    if ($choice.attr('name') === 'tab_selection') {
      updateAdvancedFacet($choice.attr('value'));

      // Si nous mettons à jour le "fond", nous ne traitons pour le moment que celui ci :
      if ($isFondChange){
        changeSearchSelectLabel($('#select-tab').closest('.search-select'));
      } else {
        $('#group-initial .search-select').each(function() {
          changeSearchSelectLabel($(this));
        });
      }

      checkTargets($('.search-select-content'));

      // Maintenant que la facette est chargée, Nous vérifions que le "champ" se trouve dans le nouveau "fond"
      // Pour chacun des boutons "champ" :
      $('#group-initial .btn-field-search').each(function() {
        var $this = $(this);
        var $activeChampValue = $this.val();
        var $reseted = false;
        var $activeChampButton = $('#' + $this.attr("id").replace("-control", "-input-") + $activeChampValue);

        // Pour chacun des "champs" existant dans le nouveau "fond",
        $('#select-target-group-0-1-tip .form-check-input').each(function() {

          // Si le champ selectionné est inexistant dans le nouveau "fond",
          if ( $(this).val() === $activeChampValue && $(this).is(':disabled') ) {
            // On reset :
            changeSearchSelectLabel($this.closest('.search-select'));
            $reseted = true;
          }
        });

        // Si le "champ" n'a pas été reset, nous cochons la case pour le visuel
        if (!$reseted){
          $activeChampButton.click();
        }
      });$('#search-select-tip-content').attr('aria-hidden', false);

    } else {

      var $select = $choice.closest('.search-select');

      // Si la mise à jour concerne un collapsible qui est celui du "fond", il n'a pas de raison d'être mis à jour
      if (!$isFondChange){
        changeSearchSelectLabel($select);
      }
    }
  });

  $(".form-advanced-search>input[type='text']").on('keypress', function(e) {
    if (e.keyCode == 13) {
      generateQuery();
    }
  });

  $(".form-advanced-search>input[data-validation]").on('keyup', function(e) {
    var $containingDiv = $(this).closest('div');
    isValidForm($containingDiv);
  });

  // Force la mise à zéro des boutons radios, indépendamment de ce que le navigateur a gardé en mémoire
  $("input[type='radio'][checked='checked']").each(function(){
    var e = jQuery.Event("click");
    e.jQuery = true;
    $(this).trigger(e);
  });

  if($('body').hasClass('page-advanced-search-form')){
    updateAdvancedFacet();
  }

  //[ALM-1123]/[Mantis-13681] Ajustement de la taille de la barre sticky
  $(window).resize(function(){adjustWidth()});
  adjustWidth();

  updateSwitch();
  initializeFacetValue();
  initSearchTagFilter();
  initFacetCollapse();
  updateActions();

});

function resetInput(me){
  $(me).closest('fieldset').find("input[type='text']").val('');
  $(me).closest('fieldset').find("input[type='text']").trigger('keyup');
  $(me).closest('fieldset').find("input[type='checkbox']").each(function(){
        if($(this).is(":checked"))
        {
                this.checked=false;
        }
  });
  $(me).closest('fieldset').find("input[type='radio'][data-default='true']").click();
  clearDatepickerOption($(me).closest('fieldset'));
}

function changeDateRangeEvent(idField){
  var startField = $('#' + idField + '_start');
  var endField = $('#' + idField + '_end');
  if (!startField.length || !endField.length) {
    return;
  }

  var value = startField.val();

  if (endField.val().length > 0) {
    value += DEFAULT_DATE_RANGE_SEPARATOR + endField.val();
  }
  $('#' + idField).val(value);
}

function initializeFacetValue(){
  if($('body').hasClass('page-advanced-search-form')){
    var paramString = location.search;
    var origine = getUrlParameter('origine');
    var typeRecherche = getUrlParameter('typeRecherche');

    if (typeRecherche.length>0 && typeRecherche==='date') {
      paramString = removeUrlParam('etatTexte',paramString);
      paramString = removeUrlParam('etatArticle',paramString);
    }
    paramString = paramString.substring(1);

    var params = paramString.split('&');

    for(var i=0;i<params.length;i++){
      var keyValue = params[i].split('=');
      if(keyValue.length>1){
        var myVal=decodeURIComponent(keyValue[1]).replace(/\+/g,' ');
        myVal = myVal.replace(/"/g, '\\"');
        if(isCheckboxToBeInitialized(params, keyValue)) {
          $('div[id="form_facette_'+origine+'"] input[type="checkbox"][name="'+keyValue[0]+'"][value="'+myVal+'"]').prop('checked','checked');
        }
        $('div[id="form_facette_'+origine+'"] input[type="text"][name="'+keyValue[0]+'"]').val(myVal);
        $('div[id="form_facette_'+origine+'"] input[type="hidden"][name="'+keyValue[0]+'"]').val(myVal);
        var myElemDate=$('div[id="form_facette_'+origine+'"] input[type="hidden"][name="'+keyValue[0]+'"]');
        if(myElemDate.length && $('#'+myElemDate.attr('id')+'_start').length){

          var dates = myVal.split(DEFAULT_DATE_RANGE_SEPARATOR);
          $('#'+myElemDate.attr('id')+'_start').val(dates[0]);
          if(dates.length>1){
            $('#'+myElemDate.attr('id')+'_end').val(dates[1]);
          }
        }

        $('div[id="form_facette_'+origine+'"] select[name="'+keyValue[0]+'"] option[value="'+myVal+'"]').prop('selected',true);
      }
    }
  }
}

function initFacetCollapse() {
  $('.form-advanced-search:visible .search-advanced-precise .search-filter .js-expandmore').each(function() {
    if ($(this).find('.tag-filter.is-visible').length) {
      $(this).click();
    }
  })

}


function isNumberKey(evt) {
    var charCode = (evt.which) ? evt.which : event.keyCode;
    if ((charCode < 48 || charCode > 57))
        return false;

    return true;
}

function isCheckboxToBeInitialized(params, keyValue) {
  for (var param in params) {
    if((param.includes("tab_selection=lawarticledecree") === true || param.includes("tab_selection=code") === true) && param.includes("typeRecherche=etat") !== true) {
      if (keyValue[0] === 'facetteEtatArticle' || keyValue[0] === 'facetteEtatTexte') {
        return false;
      }
    }
  }
  return true;
}

function adaptForAdvancedSearch(url) {
  var regexSearchField = /[?&]searchField=([^&#]*)/g;
  var regexQuery = /[?&]query=([^&#]*)/g;
  var regexTabSelection = /[?&]tab_selection=([^&#]*)/g;
  var isToBeAdapted = true;
  var searchField;
  var query;
  var tabSelection;
  var match;
  var advancedSearchField;

  if (match = regexSearchField.exec(url)) {
    searchField = decodeURIComponent(match[1]);
  }
  if (match = regexQuery.exec(url)) {
    query = decodeURIComponent(match[1]);
  }
  if (match = regexTabSelection.exec(url)) {
    tabSelection = decodeURIComponent(match[1]);
  }

  if (searchField !== undefined && query !== undefined) {
    switch (searchField) {
    case "NUM_ARTICLE":
      advancedSearchField = "numArticle";
      break;
    case "NOR":
        advancedSearchField = "nor";
      break;
    case "NUM":
      advancedSearchField = "num";
      break;
    case "NUM_DEC":
      advancedSearchField = "numDecision";
      break;
    case "NUM_AFFAIRE":
      advancedSearchField = "numAffaire";
      break;
    case "IDCC":
      advancedSearchField = "idcc";
      break;
    default:
      isToBeAdapted = false;
    }
    if (isToBeAdapted === true) {
      url = url.replace(regexSearchField, "");
      url = url.replace(regexQuery, "");
      url += '&' + encodeURIComponent(advancedSearchField) + '=' + encodeURIComponent(query)
    }
  }
  return url + '&isAdvancedResult=true';
}

function updateAdvancedFacet(tabSelect){
  var regexTabSelection = /[?&]tab_selection=([^&#]*)/g;
  var tabSelected = $("input[name='tab_selection']:checked").val();
  var match;
  if (tabSelect === undefined) {
    if (match = regexTabSelection.exec(window.location.search)) {
      tabSelect = match[1];
    } else if (tabSelected){
      tabSelect = tabSelected;
    } else {
      tabSelect = 'all'
    }
  }
  var config=getConfigFromBaseSelected(tabSelect);
  if (tabSelect === 'lawarticledecree') {
    tabSelect = 'lois';
  }
  if (tabSelect === 'juri' || tabSelect === 'cetat') {
      $('#pdcSearchArbo').length?$('#pdcSearchArbo').parents('div.search-filter').first().remove():'';
      $('#form_facette_' + tabSelect).attr('data-loaded', 'false');
    }

  var myForm = $('#form_facette_' + tabSelect);
  if (myForm.attr('data-loaded') != 'true') {
    if(config!=null){
      let params = "";
      if(tabSelect === "code" || tabSelect === "lois" || tabSelect === "kali"){
        var defaultFond = getValueOfParmeter(window.location.search, "tab_selection");
        if (defaultFond === 'lawarticledecree') {
                    defaultFond = 'lois';
                }
        params = (window.location.pathname.includes("recherche") && defaultFond!=tabSelect)?(isEmpty(window.location.search)?"?init=true":"&init=true"):"";
      }

      var facetUrl = '/search/advancedFacet/'+config.base+'/'+window.location.search + params;

        $('#form_preference_affichage_' + tabSelect).hide();

      $.ajax({
            beforeSend: function(request) {
              var token = $("meta[name='_csrf']").attr("content");
              var header = $("meta[name='_csrf_header']").attr("content");
              request.setRequestHeader(header, token);
            },
            headers: {
                Accept: "text/html, application/xhtml+xml",
                "Content-Type": "text/html, application/xhtml+xml"
              },
            url : facetUrl,
            type : 'GET',
            dataType: 'html',
            success : function(result, statut){
              myForm.empty();
              myForm.append(result);
              myForm.attr('data-loaded','true');
              myForm.attr('aria-hidden','false');
              myForm.show();
              $('#form_preference_affichage_' + tabSelect).show();
              $('#form_preference_affichage_' + tabSelect).attr('aria-hidden','false');

              $('#form_facette_' + tabSelect).find('.date-selector').each(function(index, dateSelector) {
                instanciateDp(index,dateSelector);
              });

                $('#form_facette_' + tabSelect).find('.filter-autocomplete').each(function() {
                  var $container = $(this);
                    instantiateFilterAutocomplete($container);
                });

                $('form_facette_' + tabSelect).find('.search-select').each(function() {
                    changeSearchSelectLabel($(this));
                });

                $('form_facette_' + tabSelect).find('.text-input').on('keydown', function(e) {
                  if (e.keyCode == 13) {
                    generateQuery();
                  }
                });

                $('.page-advanced-search-form .search-reset-cta').on('click keypress touch',function(event){
                  if(a11yClick(event)){
                    resetInput(this);
                  }
                });

                $('.js-simple-tooltip').each(function() {
                    // Call the function with this as the current tooltip
                    accessibleSimpleTooltipAria.apply(this);
                });

                  initializeFacetValue();
                  //construire le container de suggestion pour pdc en recherche avancée
                      if (tabSelect == 'juri' || tabSelect == 'cetat'){
                        var validateBtnID = $(".launch-search-btn");
                        initPlanClassement();
                        initPdcSearchAutocomplete(validateBtnID);
                      }
                initSearchTagFilter();
                initCollapsibleRegions();
            },
            error: function(jqXHR, textStatus, errorThrown) {
              errorCallBack(jqXHR, textStatus, errorThrown, "Erreur de chargement des facettes");
            }
      });
    }
  }
}

function computeOperatorMessage(idLevel, numRegle) {
  var targetButton = 'search-select-and-or-'+ idLevel;
  // REcherche du bouton contenant l'operateur choisit.
  var selectedOperator = document.getElementById(targetButton);
  if(selectedOperator != null){
    var value = selectedOperator.textContent;
    // Mise à jour du message du tooltip dans le HTML relatif à la règle.
    document.getElementById('operator-message-' + idLevel + '-' + numRegle).innerHTML = "<strong>"+value+"</strong> modifier l\'opérateur";
  }
}

function renitFocusAdvencedSearch(){
  document.getElementById("select-tab").focus({preventScroll:false});
}

function adjustWidth () {
    var parentwidth = $(".main-col").width();
    $(".stickyBarFormPreference").width(parentwidth);
}
