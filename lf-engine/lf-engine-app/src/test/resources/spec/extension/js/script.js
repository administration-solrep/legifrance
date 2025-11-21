$(document).ready(function(){

        //récupéres la div qui contient le détail du test
      function getDiv(btn){
          return $("div[id='" + btn.attr("testname") + "']");
      }

    //si la barre de preview est visible on ajoutes 350 de padding au body (cf css);
    $("#infoDiv").length > 0 ?  $("body").addClass("short") :  $("body").removeClass("short");;

    //affiches la preview du test sur la droite de l'ecran au survol du boutton
    $(".btn-result").hover(function(e){
        var infoDiv = $("#infoDiv");
        infoDiv.html(getDiv($(this)).find(".exemple-data").html());
    })

      //au click affiche la bonne div
      $(".btn-result").click(function(e){
      $('html,body').animate({
              scrollTop: getDiv($(this)).offset().top
          }, 300);
      })

    //couleur de la colonne en fonction du pourcentage
    function getColor(percent){
          var color = percent == 100 ? am4core.color("#00ff00") : am4core.color("#0000ff");
          var color = percent < 50 ? am4core.color("#ff0000") : color;
          return color;
    }
    //calcul du grand total //
      var globalTotal = 0;
      var globalSuccess = 0;
    //dans search.html récupèeres pour chaque section de test le titre et moyenne des pourcentages de reussite.
    function getProperties(div){
        var reg = /(\d+\/\d+)/g;
        var tot = 0;
        var totSuccess = 0;
        var title = div.find("h4").html();
        var i = 0;
        div.find("counts").each(function(){
            var res = $(this).html().match(reg)[0].split("/");
            var success = parseInt(res[0])
            var subTot = parseInt(res[1]);
            totSuccess += success;
            tot += subTot;
            i++;
        })
        globalTotal += tot;
        globalSuccess += totSuccess;
        var percent =  i == 0 ? 0 : Math.round(100 * totSuccess / tot);
        var p = {test : title, percent : percent, color : getColor(percent)}
        return p;
    }

    //construction du graphique
    var data = [];
    $(".test-concordion").each(function(){
        props = getProperties($(this));
        data.push(props)
    })
    var percent = Math.round(100 * globalSuccess / globalTotal);
    data.push({test : "Total", percent : percent, color : getColor(percent)})

    // Create chart instance
    var chart = am4core.create("chartdiv", am4charts.XYChart);

    // Add data
    chart.data = data

    // Create axes

    var categoryAxis = chart.xAxes.push(new am4charts.CategoryAxis());
    categoryAxis.dataFields.category = "test";
    categoryAxis.renderer.grid.template.location = 0;
    categoryAxis.renderer.minGridDistance = 30;

    categoryAxis.renderer.labels.template.adapter.add("dy", function(dy, target) {
      if (target.dataItem && target.dataItem.index & 2 == 2) {
        return dy + 25;
      }
      return dy;
    });

    var valueAxis = chart.yAxes.push(new am4charts.ValueAxis());
    valueAxis.min = 0;
    valueAxis.max = 100;

    // Create series
    var series = chart.series.push(new am4charts.ColumnSeries());
    series.dataFields.valueY = "percent";
    series.dataFields.categoryX = "test";
    series.name = "Pourcentage";
    series.columns.template.tooltipText = "{categoryX}: [bold]{valueY}[/]";
    series.columns.template.fillOpacity = .3;
    series.columns.template.stroke = am4core.color("#0000ff");
    series.columns.template.fill = am4core.color("#0000ff");
    function getChartColumnColor(fill, target){
    if (target.dataItem){
                return getColor(target.dataItem.valueY)
            }
            return fill;
    }
    series.columns.template.adapter.add("fill", function(fill, target) {
      return getChartColumnColor(fill, target);
    });

    series.columns.template.adapter.add("stroke", function(fill, target) {
            return getChartColumnColor(fill, target);
      });
    var categoryLabel = series.bullets.push(new am4charts.LabelBullet());
    categoryLabel.label.text = "{percent}%";
    categoryLabel.label.fontSize = 20;
    categoryLabel.label.dy = -20;
    categoryLabel.label.fill = am4core.color("#000");


    var columnTemplate = series.columns.template;
    columnTemplate.strokeWidth = 2;
    columnTemplate.strokeOpacity = 1;
    chart.scrollbarX = new am4core.Scrollbar();
})
