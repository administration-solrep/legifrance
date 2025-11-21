/**
 *
 */
package fr.gouv.lf.www.consult.jorf.repository;

import fr.gouv.lf.rmi.api.IRemoteEmailUser;

/**
 * Service de proxy des methodes RMI exposées par le serveur RMI concernant l'abonnement au JO
 * effectuant des opérations sur la base Postgres
 * L'interface propose la même API que le Remote
 */
public interface SubscriptionJorfRepository extends IRemoteEmailUser {

}
