
use strict;
use warnings;
use FindBin;

# API de la partie client de la partie de levolution abonnes 2016
# doc : \\frpaf100\prj\PST-PoleD\Projets\DILA\RUN\1 - Documentation de référence\Documentation technique\legifrance\abonnes2016\MAN40911 - Installation Exploitation Abonnement JO.docx
#
# utilise par tous les scripts qui contient "Abonnes2016" dans leur nom



require("$FindBin::Bin/UtilitairesAbonnes2016.pl");


######################
### Les includes...###
######################

# Pour etre plus rigoureux : toute variable doit êe déaréuse strict;
# Pour faire des requetes http
#use LWP::UserAgent;
# Pour envoyer un mail
# Pour la gerstion du temps / dates
use Time::Local;
use Time::localtime;
# pour avoir une présion inferieur àa seconde
use Time::HiRes qw(gettimeofday);

# pour getcwd
use Cwd;


######################
### Initialisation ###
######################

# abonnes 2016 : repertoire du client
#"""""""""""""""""""""""""""""""""""""""# a changer selon l'env
my %hash_proprietes_mail = Load_Properties("$FindBin::Bin/resources/legifranceEmail.properties");
my $rmiClientDir=$hash_proprietes_mail{"rmi.client.dir"};
my $javaBin=$hash_proprietes_mail{"rmi.client.java-bin"};
print STDOUT "RMI client dir $rmiClientDir \n";

###############################################################
###############################################################
###                         METHODES                        ###
###############################################################
###############################################################


##################################################
###           realise un appel au client RMI   ###
##################################################
###  Params  : parametres a envoyer au client    #
###            en mode passe plat                #
##################################################
###  Retour : le retour du client            #
###                         #
##################################################


#java  -jar userEmailClientMail.jar LISTE_ENVOI_ABONNEMENT
#Usage: java  -jar <fichier jar> <mode> [option]
#Liste des modes:
#  LISTE_ENVOI_SOMMAIRE [DEBUT FIN]
#  SOMMAIRE_ENVOYE  HASH
#  LISTE_ENVOI_ABONNEMENT [DEBUT FIN]
#  CONFIRMATION_ABONNEMENT_ENVOYE  HASH
#  LISTE_ENVOI_DESABONNEMENT [DEBUT FIN]
#  CONFIRMATION_DESABONNEMENT_ENVOYE  HASH
#  LISTE_ENVOI_REABONNEMENT [DEBUT FIN]
#  REABONNEMENT_ENVOYE  HASH
#  REABONNEMENT_MAJ  DUREE_ABONNEMENT INTERVALE_RELANCE NB_RELANCE
#  ANCIENS_ABONNEMENT JOURS_ATTENTE
#  NETTOYAGE_DESABONNEMENT
#  STATUT  EMAIL|HASH
#Exemple: java -jar clientMail.jar LISTE_ENVOI_SOMMAIRE 0 1000

my $ownmodule="RMIAPI";

my @errorCode;
$errorCode[0]= "OK";
$errorCode[1]= "Problème de connexion avec le serveur";
$errorCode[2]= "Problème avec la configuration";
$errorCode[3]= "Problème avec l'utilisation des arguments des commandes";
$errorCode[4]= "Hash non présent en BDD";

#  Codes retour:
#    0 = OK
#    1 = Problème de connexion avec le serveur
#    2 = Problème avec la configuration
#    3 = Problème avec l'utilisation des arguments des commandes
#    4 = Hash non présent en BDD

# java  -jar userEmailClientMail.jar XXXXXXXX
sub Appel_RMI_Generic
{
    my $output = shift; # ref containing stdout
    my $returnValue ;
    my $outputLen;
    my $retrunCode;

  my $oldDir = getcwd;

  chdir("$rmiClientDir") || print STDERR "Erreur chdir a $rmiClientDir \n";

  log_date ( "$ownmodule>Appel_RMI_Generic DEBUG appel reel : $javaBin -jar -Dlogback.configurationFile=$rmiClientDir/logback.xml lf-rmi-client-mail.jar @_ " );
  ${$output} = `$javaBin -jar -Dlogback.configurationFile=$rmiClientDir/logback.xml lf-rmi-client-mail.jar @_ `   ;

    $retrunCode = $?;
    $retrunCode = $retrunCode >> 8 unless ($retrunCode == -1);

    log_date ( "$ownmodule>Appel_RMI_Generic  DEBUG : code retour : $retrunCode  lors de l'appel à '$javaBin -jar -Dlogback.configurationFile=$rmiClientDir/logback.xml lf-rmi-client-mail.jar @_ '    "   );

    if ( $retrunCode != 0 ) {
        log_date ( "$ownmodule>Appel_RMI_Generic  ERREUR :  code retour : $retrunCode, errorType $errorCode[$retrunCode],  Commande : '$javaBin -jar -Dlogback.configurationFile=$rmiClientDir/logback.xml lf-rmi-client-mail.jar @_ '   retour d'API :  ${$output} "   );
    }

  chdir("$oldDir") || echo ("Erreur chdir a $oldDir \n");

    $outputLen = length ${$output};
  log_date ( "$ownmodule>Appel_RMI_Generic  returned a string of $outputLen caracters :  '${$output}'"  );

    return $retrunCode;
}1;



#java  -jar userEmailClientMail.jar LISTE_ENVOI_ABONNEMENT [DEBUT FIN]
sub Appel_RMI_LISTE_ENVOI_ABONNEMENT
{
      my $testUnitaireActive=0;
      my $output = shift;
      my $retrunCode ;
        log_date ( "$ownmodule>Appel_RMI_LISTE_ENVOI_ABONNEMENT  calling   Appel_RMI_Generic @_" );
        if ( ! $testUnitaireActive ) {
            $retrunCode =  Appel_RMI_Generic($output,"LISTE_ENVOI_ABONNEMENT",  @_);
        }
        else
        {
            log_date ( "$ownmodule>ATTENTION : retourne valeur predefinie au lieu d'un appel API pour Appel_RMI_LISTE_ENVOI_ABONNEMENT  @_" );
            # set testUnitaireActive to 1 for test only
            # erreur hash\n erreur mail\n USER OK
            ${$output} = 'david.piguetlacroix@atos.net#;#24c34c7fe856693962ecb2b91ad3bdcd9f8b1f18094fe2c166726d09d7883' ."\n". 'david.piguetlacroix@atos..net#;#24c34c7fe856693962ecb2b91ad3bdcd9f4db8b1f18094fe2c166726d09d7883'  ."\n". 'david.piguetlacroix@atos.net#;#24c34c7fe856693962ecb2b91ad3bdcd9f4db8b1f18094fe2c166726d09d7883' ;
        }
    return $retrunCode;
}1;


#java  -jar userEmailClientMail.jar CONFIRMATION_ABONNEMENT_ENVOYE HASH
sub Appel_RMI_CONFIRMATION_ABONNEMENT_ENVOYE
{
        my $testUnitaireActive=0;
        my $output = shift;
        my $retrunCode ;
        log_date ( "$ownmodule>Appel_RMI_CONFIRMATION_ABONNEMENT_ENVOYE  calling Appel_RMI_Generic  @_" );
        if ( ! $testUnitaireActive ) {
            $retrunCode =  Appel_RMI_Generic($output, "CONFIRMATION_ABONNEMENT_ENVOYE" ,  @_);
        }
        else
        {
            log_date ( "$ownmodule>ATTENTION : retourne valeur predefinie au lieu d'un appel API pour Appel_RMI_CONFIRMATION_ABONNEMENT_ENVOYE  @_" );
            # set testUnitaireActive to 1 for test only
            ${$output} = 'david.piguetlacroix@atos.net#;#24c34c7fe856693962ecb2b91ad3bdcd9f4db8b1f18094fe2c166726d09d7883' ."\n". 'david.piguetlacroix@atos.net#;#24c34c7fe856693962ecb2b91ad3bdcd9f4db8b1f18094fe2c166726d09d7883' ;
        }
    return $retrunCode;
}1;





#java  -jar userEmailClientMail.jar LISTE_ENVOI_DESABONNEMENT [DEBUT FIN]
sub Appel_RMI_LISTE_ENVOI_DESABONNEMENT
{
        my $testUnitaireActive=0;
        my $output = shift;
        my $retrunCode ;

        log_date ( "$ownmodule>Appel_RMI_LISTE_ENVOI_DESABONNEMENT  calling   Appel_RMI_Generic @_" );
        if ( ! $testUnitaireActive ) {
            $retrunCode =  Appel_RMI_Generic($output,"LISTE_ENVOI_DESABONNEMENT", @_);
        }
        else
        {
            log_date ( "$ownmodule>ATTENTION : retourne valeur predefinie au lieu d'un appel API pour Appel_RMI_LISTE_ENVOI_DESABONNEMENT  @_" );
            # set testUnitaireActive to 1 for test only
            # erreur hash\n erreur mail\n USER OK
            ${$output} = 'david.piguetlacroix@atos.net#;#24c34c7fe856693962ecb2b91ad3bdcd9f8b1f18094fe2c166726d09d7883' ."\n". 'david.piguetlacroix@atos..net#;#24c34c7fe856693962ecb2b91ad3bdcd9f4db8b1f18094fe2c166726d09d7883'  ."\n". 'david.piguetlacroix@atos.net#;#24c34c7fe856693962ecb2b91ad3bdcd9f4db8b1f18094fe2c166726d09d7883' ;
        }
    return $retrunCode;
}1;


#java  -jar userEmailClientMail.jar CONFIRMATION_DESABONNEMENT_ENVOYE HASH
sub Appel_RMI_CONFIRMATION_DESABONNEMENT_ENVOYE
{
        my $testUnitaireActive=0;
        my $output = shift;
        my $retrunCode ;

        log_date ( "$ownmodule>Appel_RMI_CONFIRMATION_DESABONNEMENT_ENVOYE  calling Appel_RMI_Generic  @_" );
        if ( ! $testUnitaireActive ) {
            $retrunCode =  Appel_RMI_Generic($output,"CONFIRMATION_DESABONNEMENT_ENVOYE" ,  @_);
        }
        else
        {
            # set testUnitaireActive to 1 for test only
            log_date ( "$ownmodule>ATTENTION : retourne valeur predefinie au lieu d'un appel API pour Appel_RMI_CONFIRMATION_DESABONNEMENT_ENVOYE  @_" );
            ${$output} = 'david.piguetlacroix@atos.net#;#24c34c7fe856693962ecb2b91ad3bdcd9f4db8b1f18094fe2c166726d09d7883' ."\n". 'david.piguetlacroix@atos.net#;#24c34c7fe856693962ecb2b91ad3bdcd9f4db8b1f18094fe2c166726d09d7883' ;

        }
    return $retrunCode;
}1;






#java  -jar userEmailClientMail.jar LISTE_ENVOI_REABONNEMENT [DEBUT FIN]
sub Appel_RMI_LISTE_ENVOI_REABONNEMENT
{
        my $testUnitaireActive=0;
        my $output = shift;
        my $retrunCode ;

        log_date ( "$ownmodule>Appel_RMI_LISTE_ENVOI_REABONNEMENT  calling   Appel_RMI_Generic @_" );
        if ( ! $testUnitaireActive ) {
            $retrunCode =  Appel_RMI_Generic($output,"LISTE_ENVOI_REABONNEMENT", @_);
      }
      else
      {
            log_date ( "$ownmodule>ATTENTION : retourne valeur predefinie au lieu d'un appel API pour Appel_RMI_LISTE_ENVOI_REABONNEMENT  @_" );
            # set testUnitaireActive to 1 for test only
            # erreur hash\n erreur mail\n USER OK
            ${$output} = 'david.piguetlacroix@atos.net#;#24c34c7fe856693962ecb2b91ad3bdcd9f8b1f18094fe2c166726d09d7883' ."\n". 'david.piguetlacroix@atos..net#;#24c34c7fe856693962ecb2b91ad3bdcd9f4db8b1f18094fe2c166726d09d7883'  ."\n". 'david.piguetlacroix@atos.net#;#24c34c7fe856693962ecb2b91ad3bdcd9f4db8b1f18094fe2c166726d09d7883' ;
        }
    return $retrunCode;
}1;


#java  -jar userEmailClientMail.jar REABONNEMENT_ENVOYE HASH
sub Appel_RMI_REABONNEMENT_ENVOYE
{
        my $testUnitaireActive=0;
        my $output = shift;
        my $retrunCode ;
        log_date ( "$ownmodule>Appel_RMI_REABONNEMENT_ENVOYE  calling Appel_RMI_Generic  @_" );
        if ( ! $testUnitaireActive ) {
        $retrunCode =  Appel_RMI_Generic($output,"REABONNEMENT_ENVOYE" ,  @_);
      }
      else
      {
            log_date ( "$ownmodule>ATTENTION : retourne valeur predefinie au lieu d'un appel API pour Appel_RMI_REABONNEMENT_ENVOYE  @_" );
            # set testUnitaireActive to 1 for test only
            ${$output} = 'david.piguetlacroix@atos.net#;#24c34c7fe856693962ecb2b91ad3bdcd9f4db8b1f18094fe2c166726d09d7883' ."\n". 'david.piguetlacroix@atos.net#;#24c34c7fe856693962ecb2b91ad3bdcd9f4db8b1f18094fe2c166726d09d7883' ;
        }
    return $retrunCode;
}1;






#java -jar userEmailClientMail.jar LISTE_ENVOI_SOMMAIRE [DEBUT FIN]
sub Appel_RMI_LISTE_ENVOI_SOMMAIRE
{
        my $testUnitaireActive=0;
        my $output = shift;
        my $retrunCode ;

        log_date (  "$ownmodule>Appel_RMI_LISTE_ENVOI_SOMMAIRE  calling   Appel_RMI_Generic  @_ ") ;
        if ( ! $testUnitaireActive ) {
        $retrunCode =  Appel_RMI_Generic($output,"LISTE_ENVOI_SOMMAIRE",  @_);
      }
      else
      {
            log_date ( "$ownmodule>ATTENTION : retourne valeur predefinie au lieu d'un appel API pour Appel_RMI_LISTE_ENVOI_SOMMAIRE  @_" );

            # set testUnitaireActive to 1 for test only
            ${$output} = 'david.piguetlacroix@atos.net#;#24c34c7fe856693962ecb2b91ad3bdcd9f4db8b1f18094fe2c166726d09d7883';
            foreach my $i (0..80000) {
                # print "$i\n";
                ${$output} = ${$output}."\n".'david.piguetlacroix@atos.net#;#24c34c7fe856693962ecb2b91ad3bdcd9f4db8b1f18094fe2c166726d09d7883' . $i;
            }
        }

    return $retrunCode;
}1;

#java -jar userEmailClientMail.jar SOMMAIRE_ENVOYE  HASH
sub Appel_RMI_SOMMAIRE_ENVOYE
{
        my $testUnitaireActive=0;
        my $output = shift;
        my $retrunCode ;

    #   log_date ( "$ownmodule>Appel_RMI_SOMMAIRE_ENVOYE  calling Appel_RMI_Generic  @_");
        if ( ! $testUnitaireActive ) {

            $retrunCode =  Appel_RMI_Generic($output,"SOMMAIRE_ENVOYE" ,  @_);
      }
      else
      {
            # set testUnitaireActive to 1 for test only
    #       log_date ( "$ownmodule>ATTENTION : retourne valeur predefinie au lieu d'un appel API pour Appel_RMI_SOMMAIRE_ENVOYE  @_" );
            ${$output} = "OK";
        }

    return $retrunCode;
}1;


#java -jar userEmailClientMail.jar SOMMAIRE_ENVOYE_DOSSIER NUMERO DOSSIER
sub Appel_RMI_SOMMAIRE_ENVOYE_DOSSIER
{
        my $testUnitaireActive=0;
        my $output = shift;
        my $retrunCode ;

    #   log_date ( "$ownmodule>Appel_RMI_SOMMAIRE_ENVOYE  calling Appel_RMI_Generic  @_");
        if ( ! $testUnitaireActive ) {

            $retrunCode =  Appel_RMI_Generic($output,"SOMMAIRE_ENVOYE_DOSSIER" ,  @_);
      }
      else
      {
            # set testUnitaireActive to 1 for test only
    #       log_date ( "$ownmodule>ATTENTION : retourne valeur predefinie au lieu d'un appel API pour Appel_RMI_SOMMAIRE_ENVOYE  @_" );
            ${$output} = "OK";
        }

    return $retrunCode;
}1;


#java -jar userEmailClientMail.jar ANCIENS_ABONNEMENT JOURS_ATTENTE
sub Appel_RMI_ANCIENS_ABONNEMENT
{
        my $testUnitaireActive=0;
        my $output = shift;
        my $retrunCode ;

        log_date ( "$ownmodule>Appel_RMI_ANCIENS_ABONNEMENT  calling Appel_RMI_Generic  @_");
        if ( ! $testUnitaireActive ) {

            $retrunCode =  Appel_RMI_Generic($output,"ANCIENS_ABONNEMENT" ,  @_);
      }
      else
      {
            # set testUnitaireActive to 1 for test only
            log_date ( "$ownmodule>ATTENTION : retourne valeur predefinie au lieu d'un appel API pour Appel_RMI_ANCIENS_ABONNEMENT  @_" );
            ${$output} = "OK";
        }

    return $retrunCode;
}1;





#java -jar userEmailClientMail.jar NETTOYAGE_DESABONNEMENT
sub Appel_RMI_NETTOYAGE_DESABONNEMENT
{
        my $testUnitaireActive=0;
        my $output = shift;
        my $retrunCode ;

        log_date ( "$ownmodule>Appel_RMI_NETTOYAGE_DESABONNEMENT  calling Appel_RMI_Generic  @_");
        if ( ! $testUnitaireActive ) {

            $retrunCode =  Appel_RMI_Generic($output,"NETTOYAGE_DESABONNEMENT" ,  @_);
      }
      else
      {
            # set testUnitaireActive to 1 for test only
            log_date ( "$ownmodule>ATTENTION : retourne valeur predefinie au lieu d'un appel API pour Appel_RMI_NETTOYAGE_DESABONNEMENT  @_" );
            ${$output} = "OK";
        }

    return $retrunCode;
}1;





#java -jar userEmailClientMail.jar STATUT  EMAIL|HASH
sub Appel_RMI_STATUT
{
        my $testUnitaireActive=0;
        my $output = shift;
        my $retrunCode ;

        log_date ( "$ownmodule>Appel_RMI_STATUT  calling Appel_RMI_Generic  @_");
        if ( ! $testUnitaireActive ) {

            $retrunCode =  Appel_RMI_Generic($output,"STATUT" ,  @_);
      }
      else
      {
            # set testUnitaireActive to 1 for test only
            log_date ( "$ownmodule>ATTENTION : retourne valeur predefinie au lieu d'un appel API pour Appel_RMI_STATUT  @_" );
            ${$output} = "OK";
        }

    return $retrunCode;
}1;




#java -jar userEmailClientMail.jar REABONNEMENT_MAJ  DUREE_ABONNEMENT INTERVALE_RELANCE NB_RELANCE
sub Appel_RMI_REABONNEMENT_MAJ
{
        my $testUnitaireActive=0;
        my $output = shift;
        my $retrunCode ;

        log_date ( "$ownmodule>Appel_RMI_REABONNEMENT_MAJ  calling Appel_RMI_Generic  @_");
        if ( ! $testUnitaireActive ) {

            $retrunCode =  Appel_RMI_Generic($output,"REABONNEMENT_MAJ" ,  @_);
      }
      else
      {
            # set testUnitaireActive to 1 for test only
            log_date ( "$ownmodule>ATTENTION : retourne valeur predefinie au lieu d'un appel API pour Appel_RMI_REABONNEMENT_MAJ  @_" );
            ${$output} = "OK";
        }

return $retrunCode;
}1;
