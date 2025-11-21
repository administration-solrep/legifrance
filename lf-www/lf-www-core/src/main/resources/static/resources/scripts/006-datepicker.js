////////////////////////////////////////////////////////////////////
//------------------------datepicker.js---------------------------//
////////////////////////////////////////////////////////////////////

// datepicker
// handle all the datepickers

'use strict';

// Définition du séparateur d'éléments pour les dates
var DEFAULT_DATE_FORMAT_SEPARATOR = '/';
// Définition du format de dates par défaut
var DEFAULT_DATE_FORMAT = 'dd' + DEFAULT_DATE_FORMAT_SEPARATOR + 'mm' + DEFAULT_DATE_FORMAT_SEPARATOR + 'yyyy';
var DEFAULT_YEAR_FORMAT = 'yyyy';
var DEFAULT_MONTH_FORMAT = 'mm' + DEFAULT_DATE_FORMAT_SEPARATOR + 'yyyy';
// Définition du séparateur de dates pour les périodes
var DEFAULT_DATE_RANGE_SEPARATOR = ' > ';
var DEFAULT_DATE_RANGE_SEPARATOR_TRIM = DEFAULT_DATE_RANGE_SEPARATOR.trim();
// Définition des types de résultats de datepickers
var DATEPICKER_RESULT_TYPES = [ 'UNIQUE', 'RANGE' ];

var DEFAULT_DATEPICKER_LABEL = 'Choisir la date';
var DEFAULT_DATEPICKER_RANGE_LABEL = 'Choisir toute cette période';
var DEFAULT_DATEPICKER_TODAY_LABEL = 'Aujourd\'hui';

$(document).ready(function(){
    // Initialisation des datepickers
    initDatepickers();
    $('#datepicker-calendar-datepicker').find('.datepicker-grid').after('<button class="datepicker-today-button" aria-label="version d’aujourd’hui" title="JJ/MM/AAAA" onclick="todayButton(\'datepicker\')">'
        + DEFAULT_DATEPICKER_TODAY_LABEL + '</button>');
    $('#datepicker-calendar-datepicker2').find('.datepicker-grid').after('<button class="datepicker-today-button" aria-label="version d’aujourd’hui" title="JJ/MM/AAAA" onclick="todayButton(\'datepicker2\')">'
        + DEFAULT_DATEPICKER_TODAY_LABEL + '</button>');
});

function initDatepickers() {
    // Par chaque div.date-selector
    $('.date-selector').each(function(index, dateSelector) {
        instanciateDp(index, dateSelector);
    });
}

function instanciateDp(index, dateSelector) {
    var $input = $(dateSelector).find('.input-date'),
        $container = $input.closest('.search-date'),
        options = {};

    // Par défaut, un datepicker est prévu pour renvoyer une seule date
    options.resultType = DATEPICKER_RESULT_TYPES[0];
    if ($(dateSelector).hasClass('ds-unique')) {
        options.resultType = DATEPICKER_RESULT_TYPES[0];
    } else if ($(dateSelector).hasClass('ds-range')) {
        options.resultType = DATEPICKER_RESULT_TYPES[1];
    }

    // Par défaut, un datepicker autorise la sélection de toutes les dates
    options.disabledDates = [];
    options.minDate = null;
    options.maxDate = null;
    options.buttonText = DEFAULT_DATEPICKER_LABEL;

    if ($(dateSelector).data('disabled-dates')) {
        var listDisabledDates = $(dateSelector).data('disabled-dates');
        var arrayDisabledDates = listDisabledDates.split(' ');

        options.disabledDates = arrayDisabledDates;
    }
    if ($(dateSelector).data('min-date')) {
        options.minDate = $(dateSelector).data('min-date');
    }
    if ($(dateSelector).data('max-date')) {
        options.maxDate = $(dateSelector).data('max-date');
    }

    if ($(dateSelector).data('datepicker-label')) {
        options.buttonText = $(dateSelector).data('datepicker-label');
    }

    instantiateDatepicker($input, options);

    // if it's a range selection (= there is another .search-date as a sibling)
    //ou s'il s'agit de la recherche affinée du cnil : cnil_search_refine_date
    if (($input.closest('.search-date-range').length > 0 && $container.siblings('.search-date').length > 0)
        || $input.closest('#cnil_search_refine_date_start').length > 0 || $input.closest('#cnil_search_refine_date_end').length > 0) {
        addRangeButton($(dateSelector));

        // update range after manual input
        $input.on('blur', function(event) {
            var value = $input.val();
            if ((value === '') || (value !== '' && formValidators.date_multiple_formats.validationFunction(value, [DEFAULT_DATE_FORMAT, DEFAULT_YEAR_FORMAT, DEFAULT_MONTH_FORMAT]))) {

                if (value !== '' && formValidators.date_year_format.validationFunction(value, [DEFAULT_YEAR_FORMAT])) {
                    var range = getYearRange(event, value);
                    setDateRange(range, $(dateSelector), $input);

                } else if (value !== '' && formValidators.date_month_format.validationFunction(value, [DEFAULT_MONTH_FORMAT])) {
                    var date = value.split(DEFAULT_DATE_FORMAT_SEPARATOR);
                    var year = date[1];
                    var month = date[0];
                    var range = getMonthRange(event, year, month);
                    setDateRange(range, $(dateSelector), $input);

                } else if ((value === '') || (value !== '' && formValidators.date_unique_format.validationFunction(value, [DEFAULT_DATE_FORMAT]))) {
                    updateDateRange($container, value);
                    changeDateRangeEvent($input.attr('id').replace('_start','').replace('_end',''));
                }
            }
        });
    }

//[ALM-419] Fonction permettant de fermer un calandrier déplié par la touche tabulation

    // Ici dans le cas d'un datepicker en format range
    $container.find('.input-group-addon').on("focusout", function() {
      var $isCalendarOpen = isCalendarOpen($(this), "ds-range");
      if($isCalendarOpen == true) {
        closeCalendar($input);
      }
    });

    var $containerWrapper = $input.closest(".wrapper-datepicker");

    // Et ici dans le cas d'un datepicker en format date unique
    $containerWrapper.find('.input-group-addon').on("focusout", function() {
      var $isCalendarOpen = isCalendarOpen($(this), "ds-unique");
      if($isCalendarOpen == true) {
        closeCalendar($input);
      }

    });
}

// Vérifie si le calendier du datepicker est ouvert
function isCalendarOpen($this, type) {
  $container = null;

  if (type == "ds-unique")
    $container = $this.closest(".ds-unique");
  else
    $container = $this.closest(".search-date");

  var $calendar = false
  if ($container.find('.below').length > 0 || $container.find('.above').length > 0) {
    $calendar = true;
  }
  return $calendar;
}

// Permet la fermeture du calendrier
function closeCalendar($input) {
  $(document).on("keyup", function(event) {
    if (event.which == 9) {
      $input.select();
      $(document).off("keyup");
    }
    var $isCalendarOpen = $(document).find('.below').length;
    var $isCalendarOpenAbove = $(document).find('.above').length;

    if ($isCalendarOpen == 0 && $isCalendarOpenAbove == 0) {
      $(document).off("keyup");
    }

  });
}

function todayButton(typeDatepicker){
  // Mettre à date du jour le datepicker du chronolegi par bouton
  $('#'+typeDatepicker).datepicker('hide');
  $('#'+typeDatepicker).datepicker('setDate', new Date());
  if (a11yClick(event)) {
    navigationDate($('#'+typeDatepicker).val());
  }
  if (event.keyCode !== 9) {
      event.preventDefault();
  }
}

/*******************************************************************************
 * Fonction d'initialisation des datepickers. Le div englobant doit comporter la
 * classe "date-selector" et l'une des classes "ds-unique" ou "ds-range"
 ******************************************************************************/
function instantiateDatepicker($input, options) {
    var previousSelectedDate = -1,
        currentSelectedDate = -1;

    // Fonction exécutée pour chacune des dates du datepicker : désactivée car pas utilisée actuellement, mais sera peut-être de retour un jour ?
    // Permet de styler tous les jours d'une période, pas seulement date de début et de fin
    // var beforeShowDayDatepickerHandler = function(date) {
    //   var styleOptions = [];
    //   var isDisabledDate = options.disabledDates.indexOf($.datepicker
    //     .formatDate('dd/mm/yy', new Date(date), {})) !== -1;
    //   var isSelectedDate = false;
    //
    //   if (options.resultType == DATEPICKER_RESULT_TYPES[0]) {
    //     // get a boolean according to the condition
    //     isSelectedDate = (date.getTime() == currentSelectedDate);
    //   } else if (options.resultType == DATEPICKER_RESULT_TYPES[1]) {
    //     // get a boolean according to the condition (true if the date is within the selected range)
    //     isSelectedDate = ((date.getTime() >= Math.min(previousSelectedDate, currentSelectedDate) && date.getTime() <= Math.max(previousSelectedDate, currentSelectedDate)));
    //   }
    //
    //   styleOptions = [
    //     !isDisabledDate,
    //     isSelectedDate ? 'date-range-selected' : '',
    //     '' ];
    //
    //   return styleOptions;
    // };

    // Fonction exécutée lorsqu'une date est sélectionnée par l'utilisateur
    var onSelectDatepickerHandler = function(formatedDate, $input) {

        // si période choisie via 1 seul calendrier et champ texte : on affiche "début > fin" dans le champ
        if (options.resultType === DATEPICKER_RESULT_TYPES[1]) {
            var selectedDate = $input.datepicker('getDate');

            previousSelectedDate = currentSelectedDate;
            currentSelectedDate = selectedDate;

            var formatedDate1, formatedDate2;

            if (previousSelectedDate === -1) {
                previousSelectedDate = selectedDate;
            }

            if (previousSelectedDate === currentSelectedDate) {
                $input.val(formatedDate);
            } else if (currentSelectedDate === -1) {
                currentSelectedDate = previousSelectedDate;
                $input.val(formatedDate);
            } else {
                formatedDate1 = convertDateToString(new Date(Date.UTC(Math.min(previousSelectedDate,	currentSelectedDate))));
                formatedDate2 = convertDateToString(new Date(Date.UTC(Math.max(previousSelectedDate,	currentSelectedDate))));
                $input.val(formatedDate1 + DEFAULT_DATE_RANGE_SEPARATOR	+ formatedDate2);
            }

        }

        if ($input.closest('.search-date-range').length > 0 || $input.closest('#cnil_search_refine_date_start').length > 0
            || $input.closest('#cnil_search_refine_date_end').length > 0) {
            var $container = $input.closest('.search-date');
            updateDateRange($container, formatedDate);
        }

        // update hidden input
        var id = $input.attr('id').replace('_start','').replace('_end','');
        changeDateRangeEvent(id);
    };

    $input.datepicker({
        theme: '',
        min: options.minDate,
        max: options.maxDate,
        datesDisabled: options.disabledDates,
        buttonLabel: options.buttonText,
        buttonTitle: options.buttonText,
        gainFocusOnConstruction: false,
        onUpdate: function(value) {
            onSelectDatepickerHandler(value, $input);
        }
    });

    // Binding des actions liées au bouton d'ouverture du datepicker : désactivée car pas utilisée actuellement, mais sera peut-être de retour un jour ?
    // $choiceButton.on('click touch',	function(e) {
    //   e.preventDefault();
    //
    //   // Récupération de la valeur actuelle du datepicker
    //   var value = $choiceButton.parent().find('input').val();
    //
    //
    //   // Récupération des dates pour rafraichissement
    //   if (value !== ''
    //     && (formValidators.date_unique_format.validationFunction(value, [DEFAULT_DATE_FORMAT])
    //       || formValidators.date_range_format.validationFunction(value, [DEFAULT_DATE_FORMAT, DEFAULT_DATE_RANGE_SEPARATOR])))
    //   {
    //     if (options.resultType == DATEPICKER_RESULT_TYPES[0]) {
    //
    //       previousSelectedDate = currentSelectedDate = $.datepicker.parseDate('dd/mm/yy', value).getTime();
    //       $(this).next().datepicker('setDate', new Date(Date.UTC(previousSelectedDate)));
    //
    //     } else if (options.resultType == DATEPICKER_RESULT_TYPES[1]) {
    //
    //       // On supprime tous les espaces de la string avant de faire le split sur '>' pour récupérer les 2 dates.
    //       var dates = value.replace(/\s/g, '').split(DEFAULT_DATE_RANGE_SEPARATOR_TRIM);
    //       previousSelectedDate = $.datepicker.parseDate('dd/mm/yy', dates[0]).getTime();
    //       currentSelectedDate = (dates.length == 1)
    //         ? previousSelectedDate
    //         : $.datepicker.parseDate('dd/mm/yy', dates[1]).getTime();
    //
    //       $(this).next().datepicker('setDate', new Date(Date.UTC(previousSelectedDate)));
    //     }
    //   } else {
    //     previousSelectedDate = -1;
    //     currentSelectedDate = -1;
    //     $(this).next().datepicker('setDate', new Date());
    //     var $container = $(this).parent().find('input').closest('.search-date');
    //     var formatedDate = $.datepicker.formatDate('dd/mm/yy',	new Date());
    //     updateDateRange($container, formatedDate);
    //   }
    //
    //   // Rafraichissement du datepicker
    //   $(this).next().datepicker('refresh').show();
    //
    // });
}

// Add a button in the calendar to select a whole range of dates (a month, a year, several years)
function addRangeButton($dateSelector) {

    var $input = $dateSelector.find('.input-date');
    var $calendar = $dateSelector.find('.datepicker-calendar');

    var $button = $('<button type="button" class="btn datepicker-range-button">' + DEFAULT_DATEPICKER_RANGE_LABEL + '</button>');

    $calendar.append($button);

    // update button title when view/range changes
    $dateSelector.on('ab.datepicker.opening', function() {
        setRangeButtonTitle($button, $input);
    });
    // this click event can't be delegated, because the datepicker code stops propagation :(
    // so here is a listener on all interactive elements of the datepicker (.datepicker-*)
    $calendar.find('[class^="datepicker-"]').on('click', function() {
        setRangeButtonTitle($button, $input);
    });

    $button.on('click', function() {
        var range = getDatepickerRange($input);

        if (setDateRange(range, $dateSelector, $input)) {
            $input.datepicker('hide');
        }
    });
}

function setRangeButtonTitle($button, $input) {
    var range = getDatepickerRange($input);

    var title = DEFAULT_DATEPICKER_RANGE_LABEL + ' : du ' + range.start + ' au ' + range.end;

    $button.attr('title', title);
}

// Renseigne un input caché (dans .arrow) avec formatage pour la période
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

function setDateRange(range, $dateSelector, $input) {
    var $container = $dateSelector.closest('.search-date');

    var $startContainer = $container.prevAll('.search-date').eq(0);
    var $endContainer = $container.nextAll('.search-date').eq(0);

    if ($startContainer.length > 0 || $endContainer.length > 0) {
        var date, otherDate, $otherContainer;

        // the other one is the start, this input is the end
        if ($startContainer.length > 0) {
            $otherContainer = $startContainer;
            otherDate = range.start;

            date = range.end;
        }

        // the other one is the end, this input is the start
        if ($endContainer.length > 0) {
            date = range.start;

            $otherContainer = $endContainer;
            otherDate = range.end;
        }

        $input.val(date);

        var $otherInput = $otherContainer.find('.date-selector .input-date');
        $otherInput.val(otherDate);

        resetDatepickerOptions($container);
        resetDatepickerOptions($otherContainer);

        updateDateRange($container, date);
        updateDateRange($otherContainer, otherDate);

        // update hidden input
        var id = $input.attr('id').replace('_start','').replace('_end','');
        changeDateRangeEvent(id);

        return true;
    }
}

function updateDateRange($container, formatedDate) {
    var $startContainer = $container.prevAll('.search-date').eq(0);
    var $endContainer = $container.nextAll('.search-date').eq(0);

    var $input = $container.find('input');

    // if this input is empty, it will only be a reset for the other date (= no changing value)
    var reset = false;
    if ($input.val() === '') {
        reset = true;
    }

    // if there is another date (start or end)
    if ($startContainer.length > 0 || $endContainer.length > 0) {
        var dateType;
        var $otherInput;

        if ($startContainer.length > 0) {
            dateType = 'max';
            $otherInput = $startContainer.find('input');

            updateOtherDate($input, $startContainer, formatedDate, dateType, reset);
        }

        if ($endContainer.length > 0) {
            dateType = 'min';
            $otherInput = $endContainer.find('input');

            updateOtherDate($input, $endContainer, formatedDate, dateType, reset);
        }

        // if it's the initialisation (= both inputs are empty), reset also the datepicker of this input
        if (reset === true && $otherInput != null && $otherInput.val() === '') {
            resetDatepickerOptions($container);
        }
    }
}

function updateOtherDate($input, $container, formatedDate, dateType, reset) {
    var $otherInput = $container.find('input');

    var limitDate = $input.datepicker('getDate');

    // dateType is min or max
    var attributeName = dateType + '-date';
    var optionName = dateType;
    var newOptions = {};

    // set its min/max date after checking with its min/maxDate attribute
    var minOrMax =  $container.find('.date-selector').data(attributeName);
    if (minOrMax) {
        var attributeDate = getDateFromString(minOrMax);

        if (reset === true) {
            newOptions[optionName] = attributeDate;
        } else {
            if ((dateType === 'min' && (limitDate > attributeDate)) || (dateType === 'max' && (limitDate < attributeDate)) ) {
                newOptions[optionName] = limitDate;
            }
        }
        // else if no min/maxDate attribute
    } else {
        if (reset === true) {
            newOptions[optionName] = null;
        } else {
            newOptions[optionName] = limitDate;
        }
    }

    // update min/max option for the other datepicker
    for (var option in newOptions) {
        if (newOptions.hasOwnProperty(option)) {
            $otherInput.datepicker(option, newOptions[option]);
        }
    }

    if (reset === false) {
        // update the other input if its value isn't consistent
        if ($otherInput.val() !== '') {
            var otherDate = getDateFromString($otherInput.val());
            if ((dateType === 'min' && (limitDate > otherDate)) || (dateType === 'max' && (limitDate < otherDate))) {
                $otherInput.val(formatedDate);
            }
            // else if the other input is empty, fill it with the same date
        } else {
            $otherInput.val(formatedDate);
        }
    }
}

function resetDatepickerOptions($container) {
    var $input = $container.find('.input-date');
    var minDate = null;
    var maxDate = null;

    // set its min date according to its minDate attribute
    if ($container.find('.date-selector').data('min-date')) {
        minDate = getDateFromString($container.find('.date-selector').data('min-date'));
    }

    // set its max date according to its maxDate attribute
    if ($container.find('.date-selector').data('max-date')) {
        maxDate = getDateFromString($container.find('.date-selector').data('max-date'));
    }
    $input.datepicker('min', minDate);
    $input.datepicker('max', maxDate);
}


// Remet a zero les date maximum et minimum des input
function clearDatepickerOption($container) {

  var $input = $container.find('.input-date');
  $input.datepicker('min', 'null');
  $input.datepicker('max', 'null');

}

// Get the current range shown by the datepicker (one month, one year, or several years)
// Returns an object : range.start & range.end
function getDatepickerRange($input) {
    var datepicker = $input.data('ab.datepicker');
    var $calendar = $input.closest('.date-selector').find('.datepicker-calendar');

    var startDate = new Date();
    var endDate = new Date();

    // if currently showing days, get the range of one month
    if (datepicker.gridType === 0) {

        // first day of the month
        startDate = new Date(Date.UTC(datepicker.year, datepicker.month, 1));
        // 0 day of the next month ==> last day of the month
        endDate = new Date(Date.UTC(datepicker.year, datepicker.month + 1, 0));

        // else if currently showing months, get the range of one year
    } else if (datepicker.gridType === 1) {

        // first day of the year
        startDate = new Date(Date.UTC(datepicker.year, 0, 1));
        // 0 day of the next year ==> last day of the year
        endDate = new Date(Date.UTC(datepicker.year + 1, 0, 0));

        // else if currently showing years, get the range of several years
    } else if (datepicker.gridType === 2) {
        var startYear = parseInt($calendar.find('.datepicker-grid .year').first().text(), 10);
        var endYear = parseInt($calendar.find('.datepicker-grid .year').last().text(), 10);

        // first day of the first year
        startDate = new Date(Date.UTC(startYear, 0, 1));
        // 0 day of the next of last year ==> last day of the last year
        endDate = new Date(Date.UTC(endYear + 1, 0, 0));
    }

    var range = {
        start: convertDateToString(startDate),
        end: convertDateToString(endDate)
    }

    return range;
}

function getYearRange(event, year) {
    year = parseInt(year, 10);

    var startDate = new Date(Date.UTC(year, 0, 1));
    var endDate = new Date(Date.UTC(year + 1, 0, 0));

    var range = {
        start: convertDateToString(startDate),
            end: convertDateToString(endDate)
    }

    return range;
}

function getMonthRange(event, year, month) {
    year = parseInt(year, 10);
    month = parseInt(month, 10) - 1; // months are 0-based for Date...

    var startDate = new Date(Date.UTC(year, month, 1));
    var endDate = new Date(Date.UTC(year, month + 1, 0));

    var range = {
        start: convertDateToString(startDate),
            end: convertDateToString(endDate)
    }

    return range;
}

// Convert a string (format : dd/mm/yyyy) in a Date object
function getDateFromString(string) {
    var splitDate = string.split(DEFAULT_DATE_FORMAT_SEPARATOR);

    var year = parseInt(splitDate[2], 10);
    var month = parseInt(splitDate[1], 10) - 1; // months are 0-based for Date...
    var day = parseInt(splitDate[0], 10);

    return new Date(Date.UTC(year, month, day));
}

// Convert a Date object in a string (format : dd/mm/yyyy)
function convertDateToString(date) {

    var year = date.getUTCFullYear();
    var month = date.getUTCMonth() + 1; // months are 0-based for Date...
    var day = date.getUTCDate();

    if (month < 10) {
        month = '0' + month;
    }

    if (day < 10) {
        day = '0' + day;
    }

    var string = day + DEFAULT_DATE_FORMAT_SEPARATOR + month + DEFAULT_DATE_FORMAT_SEPARATOR + year;

    return string;
}

$.fn.datepicker.Constructor.prototype.populateYearsCalendar = function() {
  this.$calendar.find('.datepicker-bn-prev-label').html(
      this.options.prevYearButtonLabel);
  this.$calendar.find('.datepicker-bn-next-label').html(
      this.options.nextYearButtonLabel);
  this.hideObject(this.$fastprev);
  this.hideObject(this.$fastnext);
  if (this.options.min != null
      && this.year - 1 < this.options.min.getFullYear()) {
    this.$prev.attr('title', '');
    this.$prev.addClass('disabled');
    this.$prev.removeClass('enabled');
  } else {
    this.$prev.attr('title', this.options.prevYearButtonLabel);
    this.$prev.addClass('enabled');
    this.$prev.removeClass('disabled');
  }
  this.$monthObj.attr('title', this.options.changeRangeButtonLabel);
  if (this.options.max != null
      && this.year + 20 > this.options.max.getFullYear()) {
    this.$next.attr('title', '');
    this.$next.addClass('disabled');
    this.$next.removeClass('enabled');
  } else {
    this.$next.attr('title', this.options.nextYearButtonLabel);
    this.$next.addClass('enabled');
    this.$next.removeClass('disabled');
  }
  var startYear = Math.floor(this.year / 10) * 10;
  var endYear = startYear + 19;
  var rowCount = 1;
  var $tbody = this.$grid.find('tbody');
  this.$monthObj.html(startYear + '-' + endYear);
  // clear the grid
  this.hideObject(this.$grid.find('thead'));
  $tbody.empty();
  $('#datepicker-err-msg-' + this.id).empty();
  var gridCells = '\t<tr id="row0-' + this.id + '" role="row">\n';
  // insert the months of the year.
  for (var curYear = startYear; curYear <= endYear; curYear++) {
    if (curYear == this.year) {
      gridCells += '\t\t<td id="cell' + (curYear - startYear + 1) + '-'
          + this.id + '" class="year curYear selectable"';
    } else if (this.options.min != null
        && (curYear < this.options.min.getFullYear())) {
      gridCells += '\t\t<td id="cell' + (curYear - startYear + 1) + '-'
          + this.id + '" class="year unselectable"';
    } else if (this.options.max != null
        && (curYear > this.options.max.getFullYear())) {
      gridCells += '\t\t<td id="cell' + (curYear - startYear + 1) + '-'
          + this.id + '" class="year unselectable"';
    } else if (this.options.isYearDisabled
        && this.options.isYearDisabled(curYear)) {
      gridCells += '\t\t<td id="cell' + (curYear - startYear + 1) + '-'
          + this.id + '" class="year unselectable"';
    } else {
      gridCells += '\t\t<td id="cell' + (curYear - startYear + 1) + '-'
          + this.id + '" class="year selectable"';
    }
    gridCells += ' data-value="' + curYear + '"';
    gridCells += ' title="' + curYear + '"';
    gridCells += ' role="gridcell" tabindex="-1" aria-selected="false">'
        + curYear;
    gridCells += '</td>';
    var curPos = curYear - startYear;
    if (curPos == 4 || curPos == 9 || curPos == 14) {
      gridCells += '\t</tr>\n\t<tr id="row' + rowCount + '-' + this.id
          + '" role="row">\n';
      rowCount++;
    }
  }
  gridCells += '\t</tr>';
  $tbody.append(gridCells);
  this.gridType = 2; // 0 = days grid, 1 = months grid, 2 = years Grid
};

$.fn.datepicker.Constructor.prototype.showYearsOfPrevRange = function(offset) {
  if (this.options.min != null
      && this.year - 1 < this.options.min.getFullYear()) {
    return false;
  }
  // show the previous range
  this.year -= 20;
  // populate the calendar grid
  this.populateYearsCalendar();

  // if offset was specified, set focus on the last month - specified offset
  if (offset != null) {
    var year = 'cell' + (20 - offset) + '-' + this.id;
    this.$grid.attr('aria-activedescendant', year);
    this.selectGridCell(year);
  }
  return true;
};

// [ALM-842] Ajout de fonction a la place d'un event
function blurDate (input, dateSelector, event) {
  var $input = $(input);
  var $dateSelector = $(dateSelector);
  var $container = $input.closest('.search-date')
    var value = $input.val();
    if ((value === '') || (value !== '' && formValidators.date_multiple_formats.validationFunction(value, [DEFAULT_DATE_FORMAT, DEFAULT_YEAR_FORMAT, DEFAULT_MONTH_FORMAT]))) {

        if (value !== '' && formValidators.date_year_format.validationFunction(value, [DEFAULT_YEAR_FORMAT])) {
            var range = getYearRange(event, value);
            setDateRange(range, $dateSelector, $input);

        } else if (value !== '' && formValidators.date_month_format.validationFunction(value, [DEFAULT_MONTH_FORMAT])) {
            var date = value.split(DEFAULT_DATE_FORMAT_SEPARATOR);
            var year = date[1];
            var month = date[0];
            var range = getMonthRange(event, year, month);
            setDateRange(range, $dateSelector, $input);

        } else if ((value === '') || (value !== '' && formValidators.date_unique_format.validationFunction(value, [DEFAULT_DATE_FORMAT]))) {
            updateDateRange($container, value);
        }
    }
}
