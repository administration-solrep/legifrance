'Recherche faite sur le texte "Conseil d'école" primaire, dans tous les fonds et tous les contenus
Browser("Accueil - Légifrance").Page("Accueil - Légifrance").WebEdit("query").Set """Conseil" @@ script infofile_;_ZIP::ssf1.xml_;_
Browser("Accueil - Légifrance").Page("Accueil - Légifrance").WebEdit("query").Set """Conseil d'école"" primaire" @@ script infofile_;_ZIP::ssf2.xml_;_
Browser("Accueil - Légifrance").Page("Accueil - Légifrance").WebButton("rechercher").Click @@ script infofile_;_ZIP::ssf3.xml_;_
wait 2 'Nécessaire pour attendre l'affichage des résultats

'Test si 54 résultats affichés
Browser("Accueil - Légifrance").Page("Résultats de recherche,").Check CheckPoint("54 Résultats de recherche - Légifrance") @@ script infofile_;_ZIP::ssf4.xml_;_

'Coche dans la facette "Par fonds" le fond "Code"
Browser("Accueil - Légifrance").Page("Résultats de recherche,").WebCheckBox("fonds").Set "ON" @@ script infofile_;_ZIP::ssf5.xml_;_

wait 2
'Test si 1 résultat retourné
Browser("Accueil - Légifrance").Page("Résultats de recherche,").Check CheckPoint("1 Résultats de recherche - Légifrance") @@ script infofile_;_ZIP::ssf6.xml_;_

'Test si le bouton "Affiner la recherche" est présent
Browser("Accueil - Légifrance").Page("Résultats de recherche,").Link("Affiner la recherche").CheckProperty "Visible", True

'Coche dans la facette "Par fonds" le fond "Textes consolidés"
Browser("Accueil - Légifrance").Page("Résultats de recherche,").WebCheckBox("fonds_2").Set "ON" @@ script infofile_;_ZIP::ssf10.xml_;_
wait 2
'Test si 5 résultats retournés
Browser("Accueil - Légifrance").Page("Résultats de recherche,").Check CheckPoint("5 Résultats de recherche - Légifrance") @@ script infofile_;_ZIP::ssf11.xml_;_
'Test si le bouton "Affiner la recherche" est absent
Browser("Accueil - Légifrance").Page("Résultats de recherche,").Link("Affiner la recherche").CheckProperty "Visible", False @@ script infofile_;_ZIP::ssf12.xml_;_
