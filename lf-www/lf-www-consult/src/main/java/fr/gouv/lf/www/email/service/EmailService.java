package fr.gouv.lf.www.email.service;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Properties;

import jakarta.mail.Message;
import jakarta.mail.Multipart;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeBodyPart;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.MimeMultipart;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import fr.gouv.lf.www.contactus.model.Contact;

@Service
public class EmailService {

    private static Logger logger = LoggerFactory.getLogger(EmailService.class);
      private static final String WEBLEGI2_LEGIFRANCE_GOUV_FR = "weblegi2@legifrance.gouv.fr";
    private static final String CIRCULAIRES_LEGIFRANCE_GOUV_FR = "circulaires@legifrance.gouv.fr";
    private static final String JURISWEB_LEGIFRANCE_GOUV_FR = "jurisweb@legifrance.gouv.fr";
    private static final String CCN_LEGIFRANCE_GOUV_FR = "ccn@legifrance.gouv.fr";
    private static final String CONTACT_LEGIFRANCE = "Contact Légifrance";
    private static final String SUBJECT_CONVENTION_COLLECTIVE= CONTACT_LEGIFRANCE+" Convention collectives";
    private static final String SUBJECT_ACCORDS_ENTREPRISE= CONTACT_LEGIFRANCE+" Accords d'entreprises";
    private static final String SUBJECT_JURISPRUDENCE= CONTACT_LEGIFRANCE+" Jurisprudence";
    private static final String SUBJECT_CIRCULAIRE= CONTACT_LEGIFRANCE+" Circulaire";
    private static final String PRODUCTION= "PRODUCTION";
    private String host="";
      private int port;
      private String mailStartTls = "";
      private String mailAuth = "";
      private String mailDebug = "";
      private String mailSubjectEnv = "";
      private String transportProtocol = "";
      private static	List<Contact> contacts = new ArrayList<>();
    {
      contacts.add(new Contact(Arrays.asList("liste","idcc"),CCN_LEGIFRANCE_GOUV_FR, SUBJECT_CONVENTION_COLLECTIVE));
      contacts.add(new Contact(Arrays.asList("conv_coll","id"), CCN_LEGIFRANCE_GOUV_FR, SUBJECT_CONVENTION_COLLECTIVE));
      contacts.add(new Contact(Arrays.asList("search","kali"), CCN_LEGIFRANCE_GOUV_FR, SUBJECT_CONVENTION_COLLECTIVE));
      contacts.add(new Contact(Arrays.asList("liste","acco"), CCN_LEGIFRANCE_GOUV_FR, SUBJECT_ACCORDS_ENTREPRISE));
      contacts.add(new Contact(Arrays.asList("acco","id"), CCN_LEGIFRANCE_GOUV_FR, SUBJECT_ACCORDS_ENTREPRISE));
      contacts.add(new Contact(Arrays.asList("search","acco"), CCN_LEGIFRANCE_GOUV_FR, SUBJECT_ACCORDS_ENTREPRISE));
      contacts.add(new Contact(Arrays.asList("contenu","menu","droit-national-en-vigueur","jurisprudence"), JURISWEB_LEGIFRANCE_GOUV_FR, SUBJECT_JURISPRUDENCE));
      contacts.add(new Contact(Arrays.asList("search","constit"), JURISWEB_LEGIFRANCE_GOUV_FR, SUBJECT_JURISPRUDENCE));
      contacts.add(new Contact(Arrays.asList("cons","id"), JURISWEB_LEGIFRANCE_GOUV_FR, SUBJECT_JURISPRUDENCE));
      contacts.add(new Contact(Arrays.asList("search","cetat"), JURISWEB_LEGIFRANCE_GOUV_FR, SUBJECT_JURISPRUDENCE));
      contacts.add(new Contact(Arrays.asList("ceta","id"), JURISWEB_LEGIFRANCE_GOUV_FR, SUBJECT_JURISPRUDENCE));
      contacts.add(new Contact(Arrays.asList("search","juri"), JURISWEB_LEGIFRANCE_GOUV_FR, SUBJECT_JURISPRUDENCE));
      contacts.add(new Contact(Arrays.asList("juri","id"), JURISWEB_LEGIFRANCE_GOUV_FR, SUBJECT_JURISPRUDENCE));
      contacts.add(new Contact(Arrays.asList("liste","circ"), CIRCULAIRES_LEGIFRANCE_GOUV_FR, SUBJECT_CIRCULAIRE));
      contacts.add(new Contact(Arrays.asList("circulaire","id"), CIRCULAIRES_LEGIFRANCE_GOUV_FR, SUBJECT_CIRCULAIRE));
    }

      public EmailService(@Value("${mail.host}")String host, @Value("${mail.port}") int port, @Value("${mail.transport.protocol}") String transportProtocol, @Value("${mail.smtp.starttls.enable}") String mailStartTls, @Value("${mail.smtp.auth}") String mailAuth, @Value("${mail.debug}")String mailDebug, @Value("${mail.subject.environment}")String mailSubjectEnv) {
        this.host = host;
        this.port = port;
        this.mailStartTls = mailStartTls;
        this.mailAuth = mailAuth;
        this.mailDebug= mailDebug;
        this.mailSubjectEnv = mailSubjectEnv;
        this.transportProtocol = transportProtocol;
      }

      /*  // MANTIS 11252 - ALM 327
       * this method create a properties object when the smtp server config is defined and sends the mail.
       *
       * */
      public boolean sendMail(String courriel, String description, String resolutionEcran, String previousUrl) {

          Properties prop = new Properties();
          prop.put("mail.smtp.auth", mailAuth);
          prop.put("mail.smtp.starttls.enable", mailStartTls);
          prop.put("mail.smtp.host", host);
          prop.put("mail.smtp.port", port);
          prop.put("mail.debug", mailDebug);
          prop.put("mail.transport.protocol", transportProtocol);

          Pair<String, String> urlDestSubject = getPairCourrielDestSubject(previousUrl);


          try {
                Session session = Session.getInstance(prop);
                  Message message = new MimeMessage(session);
                  message.setFrom(new InternetAddress(courriel));
                  if(urlDestSubject != null) {
                  message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(urlDestSubject.getLeft()));
                  String subject ="";
                  if(PRODUCTION.equals(mailSubjectEnv)) {
                    subject= urlDestSubject.getRight();
                  }else {
                    subject = urlDestSubject.getRight() +" -- "+mailSubjectEnv;
                  }

                  message.setSubject(subject);
                  }

                  //construction of the content
                  String msgTemplate = getFileRessource("/templates/contactUsMailTemplate.html");
                  String contactUsmessage = replaceContactParameters(resolutionEcran,courriel,description,previousUrl, msgTemplate);

                  MimeBodyPart mimeBodyPart = new MimeBodyPart();
                  mimeBodyPart.setContent(contactUsmessage, "text/html; charset=UTF-8");
                  Multipart multipart = new MimeMultipart();
                  multipart.addBodyPart(mimeBodyPart);

                  message.setContent(multipart);

                  Transport.send(message);

          } catch (Exception e) {
              logger.error("error while sending contactUs mail : {}",e);
              return false;
          }
          return true;
      }

      private String replaceContactParameters(String resolutionEcran, String courriel, String description, String url,String msg) {
      if(StringUtils.isNotBlank(msg)) {
        msg = msg.replace("{courriel}", courriel);
        msg = msg.replace("{description}", description);
        msg = msg.replace("{resolutionEcran}", resolutionEcran);
        msg = msg.replace("{url}", url);
        return msg;
      }
      return StringUtils.EMPTY;
    }

    private String getFileRessource(String filePath) {
      if(StringUtils.isNotBlank(filePath)) {

        try(InputStream resourceAsStream = this.getClass().getResourceAsStream(filePath);) {
          return IOUtils.toString(resourceAsStream, StandardCharsets.UTF_8);
        } catch (IOException e) {
          logger.error("error while reading file resources EmailService");

        }
      }
    return StringUtils.EMPTY;

    }

    /*
     * this method take the url passed in parameter and sanitized it by deleting all the url's parameters and taking only the path which is converted
     * to an array string , based on this we're gonna see to which url we're gonna redirect.
     *
     *
     * */
    private Pair<String,String> getPairCourrielDestSubject(String previousUrl) {
      if(StringUtils.isNotBlank(previousUrl)) {
        try {
          URL url = new URL(previousUrl);
          String path =url.getPath();
          if(StringUtils.contains(path, "?")) {
            path = path.substring(0, path.indexOf("?"));
          }

          String[] pathArray = StringUtils.splitByWholeSeparator(path, "/");
          return findCourrielDestination(pathArray);

        } catch (MalformedURLException e) {
          logger.error("Erreur lors du traitement de l'URL pour envoi de mail URL mal formée => {}", e);
        }

      }
      return Pair.of(WEBLEGI2_LEGIFRANCE_GOUV_FR, CONTACT_LEGIFRANCE);
    }

    /*
     * this method instantiate a list of contact this object is used to compare the pathArray with the contact list and return the appropriate Email Destination
     *
     * */
    private Pair<String,String> findCourrielDestination(String[] pathArray) {


    if (pathArray != null) {
      Optional<Contact> contactOptional = contacts.stream().map(contact -> {
        if (Arrays.asList(pathArray).containsAll(contact.getUrlPath())) {
          return contact;
        }
        return null;
      }).filter(Objects::nonNull).findFirst();

      if (contactOptional.isPresent()) {
        Contact contact = contactOptional.get();
        return Pair.of(contact.getCourrielDest(), contact.getMailSubject());
      }

    }

    return Pair.of(WEBLEGI2_LEGIFRANCE_GOUV_FR, CONTACT_LEGIFRANCE);
    }
}
