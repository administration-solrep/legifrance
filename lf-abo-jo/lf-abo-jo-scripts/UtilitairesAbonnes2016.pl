#liste des fonctions disponibles
# EnvoyerMail('exp','dest','sujet','contenu')
# Get_Time()
# Get_Time_ForLog()
# getContenuHTTP()
# getDateAsLong()
# Lecture_Hash('adresse de la hashmap')
# Load_Properties('path du fichier')
# Logger('log')
# Logger_DateEtClef('clef','log')



### Pas de tampon sur les entré / sorties
#$|=1;

######################
### Les includes...###
######################

# Pour etre plus rigoureux : toute variable doit êe déaréuse strict;
# Pour faire des requetes http
#use LWP::UserAgent;
# Pour envoyer un mail
use Net::SMTP;
use MIME::Lite;
# Pour la gerstion du temps / dates
use Time::Local;
use Time::localtime;
# pour avoir une présion inferieur àa seconde
use Time::HiRes qw(gettimeofday);

######################
### Initialisation ###
######################

my %hash_proprietes_mail = Load_Properties("$FindBin::Bin/resources/legifranceEmail.properties");
my $server=$hash_proprietes_mail{"email.smtp.adress"};

my %mapFichier;
my %hashLogProperties;


### A commenter si pas de proxy

### Lecture du fichier de properties des scripts
### stockage des donné dans une hashmap
#my %HashLog = Load_Properties("script.properties");



###############################################################
###############################################################
###                         METHODES                        ###
###############################################################
###############################################################


#########################################################
### Charge un fichier de properties clef=valeur       ###
#########################################################
###  Param 1 : Le nom du fichier de propriete a charger #
###           De la forme cle=valeur                    #
###			  Sans espace avant et apres l'espace.		#
###           les "#" symbolisent un commentaire          #
#########################################################
###  Retour :Une reference vers une map contenant       #
###           des couples cle - valeur                  #
#########################################################
sub Load_Properties
{
    my ($file_path) = @_;
    my %format_array;   # local key for %format_array

    # Si le fichier a dé é lu
    if (exists ($mapFichier{$file_path})) {
        %format_array = %{ $mapFichier{$file_path} };
    }
    else {
      open(FIC, $file_path) || Logger("load_properties_java :Pb d'ouverture du fichier de properties " . $file_path . "\n");
      while ( my $lineProp = <FIC> ) # tant qu'il y a des lignes dans le fichier
    {
      chomp($lineProp);	# on retire le dernier caractè
      my @Headings = split('=',$lineProp,2);


      if(!((substr $Headings[0], 0,1) eq "#")) { # On test si le premier caractè est un "#"" signe de commentaire
        $format_array{$Headings[0]} = $Headings[1];
      }

      }
      close FIC;
      $mapFichier{$file_path} = {%format_array};
    }

  #Logger("Properties - '".$file_path."' : ".Lecture_Hash(\%format_array));

    #on retourne le tableau
    return %format_array;
}1;


##################################################
###           Lit une table de hashage         ###
##################################################
###  Param 1 : La hashmap sous forme de pointeur #
###            '\%maHashMap                      #
##################################################
###  Retour : Une chaine de caractè            #
###           Map{'clef'}='valeur'               #
##################################################
sub Lecture_Hash
{
  my $hashs=$_[0];
  my %hash=%$hashs;	#conversion du pointeur en hash

  my $return;
  foreach my $key (sort keys %hash) {
    $return.="Map{$key}=$hash{$key} ¤ ";
  }
  return $return;
}1;



##############################
### Envoyer un mail          #
##############################
### Param 1 : expéteur     #
### Param 1 : destiantaires  #
### Param 1 : sujet          #
### Param 1 : contenu        #
##############################
### Retourne rien :-)        #
##############################
sub EnvoyerMail
{
  my $expediteur   = $_[0];
  my $destinataire = $_[1];
  my $sujet   = $_[2];
  my $contenu = $_[3];
  my $mail = new Net::SMTP $server;
  $mail->mail("$expediteur");
  $mail->to("$destinataire");
  $mail->data;
  $mail->datasend("To: $destinataire\n");
  $mail->datasend("Subject: $sujet\n");
  $mail->datasend("Content-Type: text/html\n");
  $mail->datasend("\n");
  $mail->datasend("<HTML><BODY>\n<br>");
  $mail->datasend("$contenu");
  $mail->datasend("\n</HTML></BODY>\n");
  $mail->dataend;
  $mail->quit;
}1;

#Envoyer un mail abonnement avec mime::lite
sub EnvoyerMailMime
{
  my $expediteur   = $_[0];
  my $destinataire = $_[1];
  my $sujet   = $_[2];
  my $contenu = $_[3];
  print " $expediteur $destinataire $sujet  $contenu ";

  $msg = MIME::Lite->new(
                From    =>"$expediteur",
                To      =>"$destinataire",
                Subject =>$sujet,
                Type    =>'multipart/mixed; charset=UTF-8',
    Charset => 'UTF-8'
                );
        $msg->attach(
                Type     =>'text/html; charset=UTF-8',
                Data     => "$contenu",
                );

  eval { $msg->send_by_smtp($server ,
                Debug    => 1,
                SkipBad  => 1);
  };

      if ($@) {

        print "[Error] Your email send errored: [$@]\n";

  }
}1;

##############################
### Répér une page Web   #
##############################
### Param 1 : url déré   #
##############################
### Return : La page         #
##############################
#sub getContenuHTTP
#{
  ### Répè l'argument de la fonction
  #my $url   = $_[0];

  #my $requete = HTTP::Request->new('GET', $url);
  #my $response = $ua->request($requete);
  #my $contenu;
  #if ($response->is_success == 1)
  #{
  #  $contenu = $response->content;
  #}
  #else
  #{
  #  Logger ("Probleme lors de la recuperation de l'URL : <$requete>, erreur : " . $response->code . "\n");
    #$contenu = "";
  #}
  #return $contenu;
#}

####################################
### Répé l'heure/date courante #
####################################
### Return : la date au format     #
###       "16:25:00 le 18/11/2003" #
####################################
sub Get_Time
{
  my $today = localtime;
  ### L'annén'est pas codécorrectement, il faut ajouter 1900
  my $year = $today->year + 1900;
  ### le mois est codéur [0..11]
  my $month = $today->mon + 1;
  my $date = sprintf("%02d:%02d:%02d le %02d/%02d/%04d", $today->hour, $today->min, $today->sec, $today->mday, $month, $year);
  return $date;
}1;

####################################
### Répé l'heure/date courante #
####################################
### Return : en millisecondes      #
####################################
sub getDateAsLong
{
  my ($seconds, $microseconds) = gettimeofday;
  ### On répè les millisecondes sur 3 chiffres : 41ms --> 041
  my $millis = sprintf("%03d",int($microseconds/1000));
  return $seconds.$millis;
}1;


##############################################################
### Répé l'heure/date courante pour l'horodatage des log #
##############################################################
### Return : la date au format                               #
###          '[YYYYMMDD-HH:MM:SS]'                           #
##############################################################
sub Get_Time_ForLog
{
  my $today = localtime;
  ### L'annén'est pas codécorrectement, il faut ajouter 1900
  my $year = $today->year + 1900;
  ### le mois est codéur [0..11]
  my $month = $today->mon + 1;
  my $date = sprintf("[%04d-%02d-%02d %02d:%02d:%02d]", $year,$month,$today->mday,$today->hour, $today->min, $today->sec);
  return $date;
}1;


#########################################
###      Logger avec Clef et Date   	#
#########################################
### Param 1 : clef, INFO, ERROR, FATAL  #
### Param 2 : texte àogguer           #
#########################################
sub Logger_DateEtClef
{
  if(!%hashLogProperties) {
    %hashLogProperties=Load_Properties("script.properties");
  }


  if($hashLogProperties{$_[0]}==1) {
      print Get_Time_ForLog." ¤ ".$_[0]." ¤ ".$_[1]."\n";
  }
}1;



##############################
### Logger                   #
##############################
### Param 1 : texte àoguer #
##############################
sub Logger
{
  print $_[0]."\n";
}1;







##############################################################
### Répé l'heure/date courante pour l'horodatage des log #
##############################################################
### Return : la date au format                               #
###          '[YYYYMMDD-HH:MM:SS]'                           #
##############################################################
sub Get_Time_ForLog
{
  my $microsecond = shift;
  my $today = localtime;
  ### L'annén'est pas codécorrectement, il faut ajouter 1900
  my $year = $today->year + 1900;
  ### le mois est codéur [0..11]
  my $month = $today->mon + 1;
  my $date = sprintf("[%04d-%02d-%02d %02d:%02d:%02d:%06d]", $year,$month,$today->mday,$today->hour, $today->min, $today->sec, $microsecond);
  return $date;
}







#
# Fonction pour logger
#
sub log_date {
  my $str = "";
  foreach (@_) {
    $str .= $_;
  }
  my $seconds;
  my $microseconds;
  ($seconds, $microseconds) = gettimeofday;
  # print strftime("%Y-%m-%d %H:%M:%S:$microseconds", localtime($seconds))." [$thread] $str\n";
  print Get_Time_ForLog($microseconds)." $str\n";
}
