package fr.gouv.lf.rmi.clientlf;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.ArrayList;

import fr.gouv.lf.rmi.api.EmailUser;
import fr.gouv.lf.rmi.api.IRemoteEmailUser;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class EmailUserClient {
  private static final Logger log = LoggerFactory.getLogger(EmailUserClient.class);

    public static void main(String[] args) {
        try {
          //Get reference to rmi registry server
          Registry registry = LocateRegistry.getRegistry("slnxlegifranceapab02.marc.fr.ssg");

          //Lookup server object
          IRemoteEmailUser rp = (IRemoteEmailUser) registry.lookup("EmailUserClientLegifrance");

          EmailUser oil = new EmailUser("1", "david.dumoulin@soprasteria.com");
          EmailUser ojt = new EmailUser("2", "george.kaplan@coucou.brochet");
          EmailUser jpn = new EmailUser("3", "george.kaplan2@coucou.brochet");
          EmailUser hdx = new EmailUser("4", "george.kaplan3@coucou.brochet");
          EmailUser fga = new EmailUser("5", "george.kaplan4@coucou.brochet");

          log.error("Saving emails...");
          rp.save(jpn);
          rp.save(oil);
          rp.save(ojt);
          rp.save(hdx);
          rp.save(fga);

          log.error("Display all emails");
          ArrayList<EmailUser> arrProv = rp.findAll();
          for (EmailUser p : arrProv) {
            log.error(p.toString());
          }

          log.error("Delete FGA");
          rp.delete(fga.getHash());

          log.error("Display hash contains \"4\"");
          arrProv = rp.findByHashOrEmail("4").getUsers();
          for (EmailUser p : arrProv) {
            log.error(p.toString());
          }

          //Delete all provinces
          log.error("Delete all emails");
          rp.deleteAll();

        } catch (Exception e) {
          log.error("Erreur lors de la connexion au server RMI : "+ e.getMessage());
        }
      }
}
