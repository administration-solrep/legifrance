
use strict;
use warnings;
use File::Find;
use File::Copy;
use FindBin;
require("$FindBin::Bin/UtilitairesAbonnes2016.pl");
require("$FindBin::Bin/RMIAPI.pl");


#repertoire a configuer dans lequel les fichiers des abonnes vont être crees (en local)
my $rep_abonnes = shift;

my $num_jo = shift;

my $ownmodule="generateAbonnesWorkAbonnes2016";
# doc : \\frpaf100\prj\PST-PoleD\Projets\DILA\RUN\1 - Documentation de référence\Documentation technique\legifrance\abonnes2016\MAN40911 - Installation Exploitation Abonnement JO.docx
#
#
# ce module genere dans le repertoire specifie la liste des abonnes repondant au verbe LISTE_ENVOI_SOMMAIRE de l'API.
# ce repertpoire sera purge au fur et a mesure de l'envoi des mails via le script d'envoi de sommaire envoi_massmail_threads_relance_sdeV2.Abonnes2016.pl et envoi_massmail_threads_sdeV2.Abonnes2016.pl
# la syntaxe des fichiers est mail#;#hash
# ex : legifrance@atos.net#;#d551e3835f09016e9f3d3735a3417442fcca27f8ff3c46e678e752abb7704d8b
log_date(  "$ownmodule> DEBUG debut script $ownmodule " );

my $stdoutRef ;
log_date(  "$ownmodule> Appel_RMI_LISTE_ENVOI_SOMMAIRE avec $num_jo" );
my $returnValue = Appel_RMI_LISTE_ENVOI_SOMMAIRE(\$stdoutRef, $num_jo);

log_date(  "$ownmodule> DEBUG fin de l'appel a Appel_RMI_LISTE_ENVOI_SOMMAIRE" );

my $count = 0;
my $nb = 0;
while ($stdoutRef =~ /#;#/g) { $count++ };

log_date(  "$ownmodule>INFO il y a $count couples mail/hash au total" );


#print  "call to Appel_RMI_LISTE_ENVOI_SOMMAIRE : \n $stdoutRef \n";

for my $element (split/\n/, $stdoutRef)
{
    $nb++;
  log_date  ( " INFO :  boucle $nb / $count : ajout de l'abonne abonnement en attente d abonnement $element dans $rep_abonnes \n") ;
  `touch "$rep_abonnes/$element"`;




}


log_date(  "$ownmodule>DEBUG fin script $ownmodule " );
