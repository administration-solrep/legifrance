/**
 *
 */
package fr.gouv.lf.www.consult.jorf.service;

import java.rmi.RemoteException;

public interface SubscriptionJorfService {

  /**
   * Effectue la première étape d'abonnement au JO pour un mail donné
   * Cela devra enregistrer l'email pour qu'un mail de confirmation y soit envoyé
   * @param email
   * @throws RemoteException en cas d'erreur lors de l'appel avec le serveur RMI distant
   */
  public void subscribe(String email) throws RemoteException;

  /**
   * Effectue la première étape de desabonnement au JO pour un mail donné
   * Cela devra enregistrer l'email pour qu'un mail de confirmation de desabonnement y soit envoyé
   * @param email
   * @throws RemoteException en cas d'erreur lors de l'appel avec le serveur RMI distant
   */
  public void unsubscribe(String email) throws RemoteException;

  /**
   * Denière étape du processus d'abonnement : enregistre l'utilisateur avec le hash afin que le mail lui soit envoyé tous les jours
   * @param email
   * @return true en cas de succés, false si une erreur est surevenue, comme un lien expiré
   * @throws RemoteException en cas d'erreur lors de l'appel avec le serveur RMI distant
   */
  public boolean confirmSubscribe(String hash) throws RemoteException;

  /**
   * Dernière étape du processus de desabonnement : retire l'entrée utilisateur correspondant au hash pour arreter de recevoir les mails
   * @param email
   * @throws RemoteException en cas d'erreur lors de l'appel avec le serveur RMI distant
   */
  public void confirmUnsubscribe(String hash) throws RemoteException;

}
