package fr.gouv.lf.pipeline.injector.core.tools.nettoieImages;

import java.io.StringReader;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import javax.xml.parsers.DocumentBuilder;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.xml.sax.InputSource;

import fr.gouv.lf.commons.core.util.LegiDocumentBuilderFactory;

/**
 * Classe utilitaire pour nettoyer le contenu d'articles JORF Le nettoyage consiste à : Lorsqu'il y
 * a plusieurs paragraphes indiquant un remplacement d'image, alors seul le premier est conservé.
 * Les autres sont supprimés
 *
 */
public class NettoieImages {
  private static Logger logger = LoggerFactory.getLogger(NettoieImages.class);

  private String idArticle = "";
  private boolean imageNettoyee = false;
  private boolean nettoyageSucces = false;
  private String contenuNettoye = "";
  private String contenuSansBalise = "";

  public NettoieImages(String contenu, String idArticle) {
      this.idArticle = idArticle;
      this.nettoieImages(contenu);
  }

  /**
   * Méthode de nettoyage Retourne le contenu nettoyé Au moindre soucis le contenu d'origine est
   * retourné On ne prend pas le risque de bloquer un process
   *
   * @param contenu
   * @return
   */
  public void nettoieImages(String contenu) {
      List<TokenImage> tokenImages;

      // Pour l'instant aucun nettoyage n'a été effectué
      // dans l'image
      this.imageNettoyee = false;

      try {
        // On ne nettoie que s'il y a des balises
        // Sans balises on ne peut pas avoir d'images
        // contigues, donc on ne touche à rien
        if (isContenuContientBalises(contenu) && isContenuANettoyer(contenu)) {
            // Découpe le contenu en tokens en utilisant
            // "<" comme séparateur
            tokenImages = tokeniseImage(contenu);
            // Reconstruit le contenu découpé en tokens en ignorant les
            // token qui correspndent aux doublons
            reconstitueContenu(marqueDoublonsASupprimer(tokenImages));
            // On indique que le nettoyage s'est bien passé
            // et aussi qu'il a été réalisé
            // Il ne sert à rien de toucher au contenu si on
            // rien modifié sauf le reconstruire
            this.nettoyageSucces = isContenuNettoyeValide() && this.imageNettoyee;
        }
      } catch (Exception e) {
        // Au moindre problème, on ne prend pas le risque d'interrompre
        // le traitement, on retourne le contenu sans le modifier
        // On log le détail du problème avec l'ID de l'article
        logger.warn(this.idArticle + " : Erreur lors du nettoyage des images contigues : "
              + e.getMessage());

      }
  }

  /**
   * Indique si le contenu passé en paramètres comporte les caractéristiques
   * nécessitant un nettoyage
   * Retourne vrai si c'est le cas, faux sinon
   *
   * @param contenu
   * @return
   */
  private boolean isContenuANettoyer(String contenu) {
      if (contenu==null) {
        return false;
      }

      return contenu.contains("class=\"cliche\"") || contenu.contains("class='cliche'");
  }

  /**
   * Découpe le contenu HTML en tokens
   *
   * @param contenu
   * @return
   */
  private List<TokenImage> tokeniseImage(String contenu) {
      List<TokenImage> tokenImages = new ArrayList<TokenImage>();
      String[] contenuDecoupe = contenu.split("<");
      boolean contenuCommenceParBalise = contenu.startsWith("<");
      boolean premierElement = true;

      // On a pas de balises mais que du contenu brut
      // On a qu'un seul token que l'on retourne
      if (contenuDecoupe.length == 1) {
        tokenImages.add(new TokenImage(contenuDecoupe[0]));
      }

      // Il y des balises, on va découper
      if (contenuDecoupe.length > 1) {
        for (int i = 0; i < contenuDecoupe.length; i++) {
            // Le premier élément peut seulement être vide si on
            // commence par une balise
            // On ignore ce caractère vide car la balise arrive dans le suivant
            // et il faudra ajouter le chevrons dans ce cas
            if (!"".equals(contenuDecoupe[i])) {
              // Si on est pas le premier élément, on ajoute systématiquement
              // le chevron
              // Sinon il faut ajouter le chevron seulement si le contenu
              // commençait par une balise
              if ((!premierElement) || (contenuCommenceParBalise)) {
                  tokenImages.add(new TokenImage("<" + contenuDecoupe[i]));
              } else {
                  tokenImages.add(new TokenImage(contenuDecoupe[i]));
              }
            }
            premierElement = false;
        }

      }
      return tokenImages;
  }

  /**
   * Marque dans la liste de tokens les éléments qui doivent être supprimés car ils correspondent à
   * des blocs d'images contigues
   *
   * @param liste
   * @return
   * @throws Exception
   */
  private List<TokenImage> marqueDoublonsASupprimer(List<TokenImage> liste) throws Exception {
      Iterator<TokenImage> it = liste.iterator();

      boolean inParagrapheImage = false;
      boolean premierParagrapheImage = true;

      while (it.hasNext()) {
        // On parcourt chaque token
        TokenImage tokenCourant = it.next();
        int typeContenu = tokenCourant.getTypeContenu();

        // On un token de contenu qui ne correspond pas à une balise
        if (typeContenu == TokenImage.CONTENU_GENERAL) {
            if (!inParagrapheImage) {
              // On relève le drapeau pour indiquer
              // que l'on commence un nouveau bloc de
              // paragraphes image
              premierParagrapheImage = true;
            }
        }
        // On a le paragraphe ouvrant d'un bloc image
        if (typeContenu == TokenImage.P_OUVRANT_IMAGE) {
            if (!inParagrapheImage) {
              // On indique que l'on est dans un bloc image
              inParagrapheImage = true;
            } else {
              // L'imbrication de blocs image n'est pas prévue
              throw new Exception("Imbrication de blocs images");
            }
        }
        // On a un paragraphe ouvrant qui n'est pas d'un bloc image
        if (typeContenu == TokenImage.P_OUVRANT) {
            if (inParagrapheImage) {
              // L'imbrication de p dans un bloc image n'est pas prévu
              throw new Exception("P dans blocs images, non traité");
            } else {
              // On relève le drapeau pour indiquer
              // que l'on commence un nouveau bloc
              // de paragraphes image
              premierParagrapheImage = true;
            }
        }
        // On a un p fermant
        if (typeContenu == TokenImage.P_FERMANT) {
            // Si on est dans un bloc image
            if (inParagrapheImage) {
              // On indique qu'on est sortie du bloc image
              inParagrapheImage = false;
              if (!premierParagrapheImage) {
                  // On est dans un bloc image, mais pas le premier
                  // On marque justement l'élément à supprimer
                  tokenCourant.setaSupprimer(true);
              }
              // On indique que c'est plus le premier
              // Il peut y avoir d'autres blocs contigus derrière
              premierParagrapheImage = false;
            }
        }

        // On n'oublie pas supprimer le p fermant d'un bloc contigu
        if ((inParagrapheImage) && (!premierParagrapheImage)) {
            tokenCourant.setaSupprimer(true);
        }
      }
      return liste;
  }

  /**
   * On reconstrui la string du contenu à partir de la liste de tokens en ignorant les tokens
   * marqués comme à supprimer
   *
   * @param liste
   * @return
   */
  private void reconstitueContenu(List<TokenImage> liste) {
      StringBuilder contenu = new StringBuilder();
      StringBuilder contenuSansBalises = new StringBuilder();
      Iterator<TokenImage> it = liste.iterator();
      boolean premierContenu = true;

      while (it.hasNext()) {
        // Pour chaque token
        TokenImage tokenCourant = it.next();
        if (!tokenCourant.isaSupprimer()) {
            // On le rajoute au contenu s'il n'est pas
            // marqué comme à supprimer
            String contenuToken = tokenCourant.getContenu();
            contenu.append(contenuToken);

            // On retire les balises pour la version sans balises
            // du contenu
            if (!contenuToken.startsWith("<")) {
              // C'est un contenu brute on l'ajoute directement
              contenuSansBalises.append(contenu);
              ajouteContenu(contenuSansBalises, contenuToken, premierContenu);
              premierContenu = false;
            } else {
              // Sinon, on récupère le contenu à la fin de la balise
              String[] contenuSepare = contenuToken.split(">");
              if (contenuSepare.length > 1) {
                  ajouteContenu(contenuSansBalises, contenuSepare[1], premierContenu);
                  premierContenu = false;
              }
            }
        } else {
            // On indique que l'on a nettoyÃ© une image
            // si du contenu a été ignoré
            this.imageNettoyee = true;
        }
      }
      this.contenuNettoye = contenu.toString();
      this.contenuSansBalise = contenuSansBalises.toString();
  }

  private void ajouteContenu(StringBuilder sb, String contenu, boolean premierContenu) {
      if (!premierContenu) {
        sb.append(" ");
      }
      sb.append(contenu);
  }

  private boolean isContenuNettoyeValide() throws Exception {
      try {
        // On considère le document comme valide si on
        // peut le parser sans problèmes
        // On doit enrober le contenu afin d'avoir un seul root element
        DocumentBuilder builder = LegiDocumentBuilderFactory.createDocumentBuilder();
        InputSource is = new InputSource(
              new StringReader("<CONTENUAVALIDER>" + this.contenuNettoye + "</CONTENUAVALIDER>"));
        builder.parse(is);
      } catch (Exception e) {
        // On moindre soucis on remonte l'exception
        // Elle sera gérée plus haut
        throw e;
      }

      // Le document est valide
      return true;
  }

  /**
   * Indique si le contenu contient des balises
   *
   * @param contenu
   * @return
   */
  private boolean isContenuContientBalises(String contenu) {
      if (contenu == null) {
        return false;
      }
      return contenu.contains("<");
  }

  public boolean isImageNettoyee() {
      return imageNettoyee;
  }

  public void setImageNettoyee(boolean imageNettoyee) {
      this.imageNettoyee = imageNettoyee;
  }

  public boolean isNettoyageSucces() {
      return nettoyageSucces;
  }

  public void setNettoyageSucces(boolean nettoyageSucces) {
      this.nettoyageSucces = nettoyageSucces;
  }

  public String getContenuNettoye() {
      return contenuNettoye;
  }

  public void setContenuNettoye(String contenuNettoye) {
      this.contenuNettoye = contenuNettoye;
  }

  public String getContenuSansBalise() {
      return contenuSansBalise;
  }

  public void setContenuSansBalise(String contenuSansBalise) {
      this.contenuSansBalise = contenuSansBalise;
  }
}
