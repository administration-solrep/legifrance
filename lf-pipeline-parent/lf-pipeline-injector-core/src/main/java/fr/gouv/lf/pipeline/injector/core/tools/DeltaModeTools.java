package fr.gouv.lf.pipeline.injector.core.tools;

import co.elastic.clients.elasticsearch._types.query_dsl.BoolQuery;
import co.elastic.clients.elasticsearch._types.query_dsl.QueryBuilders;
import co.elastic.clients.json.JsonpUtils;
import co.elastic.clients.json.jackson.JacksonJsonpMapper;
import org.apache.commons.collections.MapUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

public class DeltaModeTools {

  public static final String ELASTIC_ID_FIELD = "id";
  public static final String ELASTIC_CID_FIELD = "cid";
  private static final String DELETE_QUERY_FORMAT = "{\"query\": %s }";
  public static final String RESULTS_FILENAME = "resultats.csv";

  private static final Logger logger = LoggerFactory.getLogger(DeltaModeTools.class);
  public static final JacksonJsonpMapper MAPPER = new JacksonJsonpMapper();

  /**
   * Constructeur
   */
  private DeltaModeTools() {
    // Aucun paramètre
  }

  /**
   * Lit un fichier CSV contenant les identifiants. Le premier champ contient l'identifiant unique
   * de l'élément. Le deuxième champ contient l'id du parent (conteneur ou texte). La liste données
   * en entrée est remplie pendant la lecture du fichier.
   *
   * @param filePath
   *           Chemin vers le fichier à lire
   * @param identifiers
   *           Liste à compléter
   */
  public static void readIdentifiersFile(Path filePath, Map<String, Set<String>> identifiers) {
    BufferedReader out = null;
    Path normalizedFilePath = filePath.normalize();

    try {
      String currentLine;
      out = Files.newBufferedReader(normalizedFilePath);

      while ((currentLine = out.readLine()) != null) {
        if(filePath.getFileName().toString().equals(RESULTS_FILENAME) && currentLine.contains("unsent")){
          // On ne fait rien
        }else {
          String[] parts = currentLine.split(";");
          if (parts != null && parts.length >= 3) {
            String id = parts[1];
            String parentId = parts[2];

            if (!identifiers.containsKey(parentId)) {
              identifiers.put(parentId, new HashSet<String>());
            }
            identifiers.get(parentId).add(id);
          }
        }
      }
    } catch (Exception e) {
      logger.error("Erreur lors de la lecture du fichier {}", normalizedFilePath, e);
    } finally {
      if (out != null) {
        try {
          out.close();
        } catch (IOException e) {
          logger.error("Erreur lors de la fermeture du flux", e);
        }
      }
    }
  }

  /**
   * Lit un fichier CSV contenant les identifiants des éléments.
   *
   * @param filePath
   *           Chemin vers le fichier à lire
   * @return La liste des identifiants lus
   */
  public static Set<String> readElementIdentifiersFile(Path filePath) {
    BufferedReader out = null;
    Set<String> identifiers = new HashSet<>();
    Path normalizedFilePath = filePath.normalize();

    try {
      String currentLine;
      out = Files.newBufferedReader(normalizedFilePath);

      while ((currentLine = out.readLine()) != null) {
        String[] parts = currentLine.split(";");
        if (parts != null && parts.length >= 3) {
          identifiers.add(parts[1]);
        }
      }
    } catch (Exception e) {
      logger.error("Erreur lors de la lecture du fichier {}", normalizedFilePath, e);
    } finally {
      if (out != null) {
        try {
          out.close();
        } catch (IOException e) {
          logger.error("Erreur lors de la fermeture du flux", e);
        }
      }
    }

    return identifiers;
  }

  /**
   * Retourne un élément d'une liste si cet élément existe et qu'il n'est pas null
   *
   * @param ressourcesList
   *           liste
   * @param key
   *           clé
   * @param defaultValue
   *           valeur par défaut
   * @return élément de la liste si l'élement existe et qu'il n'est pas null, la valeur par défaut
   *         spécifiée sinon
   */
  public static String getRessourceValueIfExists(Map<String, String> ressourcesList, String key, String defaultValue) {
    if (defaultValue == null) {
      defaultValue = "";
    }

    if (ressourcesList != null && ressourcesList.containsKey(key)
      && ressourcesList.get(key) != null) {
      return ressourcesList.get(key);
    } else {
      return defaultValue;
    }
  }

  /**
   * Ecrit le contenu d'une map dans un fichier
   *
   * @param destinationFile
   *           fichier à écrire
   * @param resource
   *           map contenant les données à persister
   */
  public static void writeRessourceToFile(Path destinationFile, Map<String, String> resource) {
    // Create file
    try {
      if (destinationFile.toFile().exists()) {
        destinationFile.toFile().delete();
      }

      destinationFile.toFile().getParentFile().mkdirs();
      destinationFile.toFile().createNewFile();
    } catch (Exception e) {
      logger.error("Erreur lors de la création du fichier {}", destinationFile, e);
    }

    // Fill the file
    if (resource != null) {
      Iterator<String> itResource = resource.keySet().iterator();

      try (BufferedWriter out = new BufferedWriter(new FileWriter(destinationFile.toFile()))) {
        while (itResource.hasNext()) {
          String key = itResource.next();
          out.write(key + ";" + getRessourceValueIfExists(resource, key, "") + ";\n");
        }
      } catch (IOException e) {
        logger.error("Erreur l'écriture dans le fichier {}", destinationFile, e);
      }
    }
  }

  /**
   * Lit un fichier de ressource
   *
   * @param sourceFile
   *           fichier à lire
   * @return une map contenant les valeurs lues si le fichier existe, une liste vide sinon
   */
  public static Map<String, String> readRessourceFile(Path sourceFile) {
    Map<String, String> fileContent = new HashMap<>();

    if (sourceFile != null) {
      try (BufferedReader in = new BufferedReader(new FileReader(sourceFile.toFile()))) {
        String line;

        while ((line = in.readLine()) != null) {
          String[] parts = line.split(";");
          if (parts.length >= 2) {
            fileContent.put(parts[0], parts[1]);
          }
        }
      } catch (IOException e) {
        logger.error("Erreur lors de la lecture du fichier de ressource {}", sourceFile, e);
      }
    }

    return fileContent;
  }

  /**
   * Construit un chemin à partir du chemin de base et du chemin relatif. Les deux chemins sont
   * joints : si la terminaison du premier correspond au début du deuxième, on supprime la
   * terminaisn du premier avant d'ajouter le deuxième.
   *
   * Exemple : si on a "/monPremier/chemin/xml" et "/xml/2015/09/monFichier.xml", le résultat sera
   * : /monPremier/chemin/xml/2015/09/monFichier.xml
   *
   * @param ressourceFilepath
   *           chemin racine
   * @param relativeFilepath
   *           chemin relatif
   * @return Le chemin construit si les arguments donnés ne sont pas null, null sinon.
   */
  public static Path joinFilepath(String ressourceFilepath, String relativeFilepath) {
    Path path = null;

    if (ressourceFilepath != null && relativeFilepath != null) {
      Path ressourcePath = Paths.get(ressourceFilepath);
      Path relativePath = Paths.get(relativeFilepath);

      if (ressourcePath.getName(ressourcePath.getNameCount() - 1)
        .equals(relativePath.getName(0))) {
        path = Paths.get(ressourceFilepath,
          relativePath.subpath(1, relativePath.getNameCount()).toString());
      } else {
        path = Paths.get(ressourceFilepath, relativePath.toString());
      }
    }

    return path;
  }

  /**
   * Lit toutes les lignes d'un fichier et le met dans un ArrayList
   *
   * @param ressourceFilepath
   *           chemin absolu vers le fichier à lire
   * @return Un ArrayList contenant les lignes lues du fichier
   */
  public static List<String> readFileLines(String ressourceFilepath) {
    List<String> lines = new ArrayList<>();

    if (ressourceFilepath != null && !"".equals(ressourceFilepath)) {
      try (BufferedReader in = new BufferedReader(new FileReader(ressourceFilepath))) {
        if (in != null) {
          String line = null;
          while ((line = in.readLine()) != null) {
            lines.add(line);
          }
        }
      } catch (IOException e) {
        logger.error("Erreur lors de la lecture du fichier {}", ressourceFilepath);
      }
    }

    return lines;
  }

  /**
   * Crée une requête de suppression elastic de type wildcard sur le champ id
   *
   * @param identifier
   *           identifiant à supprimer
   * @return la requête de suppression créée
   */
  public static String getWildcardIdDeletionQuery(String identifier) {
    return getWildcardDeletionQuery(ELASTIC_ID_FIELD, identifier);
  }

  /**
   * Crée une requête de suppression elastic de type wildcard sur le champ cid
   *
   * @param identifier
   *           cid à supprimer
   * @return la requête de suppression créée
   */
  public static String getWildcardCidDeletionQuery(String identifier) {
    return getWildcardDeletionQuery(ELASTIC_CID_FIELD, identifier);
  }

  /**
   * Crée une requête de suppression elastic de type wildcard
   *
   * @param elasticFieldName
   *           nom du champ elastic
   * @param identifier
   *           identifiant pour la requête
   * @return requête de suppression
   */
  public static String getWildcardDeletionQuery(String elasticFieldName, String identifier) {
    BoolQuery.Builder deleteQuery = QueryBuilders.bool();
    deleteQuery.filter(QueryBuilders.wildcard(builder -> builder
        .field(elasticFieldName)
        .value(identifier + "*")
      )
    );

    return String.format(DELETE_QUERY_FORMAT,
      JsonpUtils.toJsonString(deleteQuery.build()._toQuery(), MAPPER)
        .replaceAll("\n", "").replaceAll("[ ]{2,}", ""));
  }

  /**
   * Créé une requête de suppresion elastic de type term
   *
   * @param parameters
   *           tableau des paramètres (nomChamp => valeur)
   * @return La requête de suppression
   */
  public static String getTermDeletionQuery(Map<String, String> parameters) {
    if (MapUtils.isNotEmpty(parameters)) {
      BoolQuery.Builder deleteQuery = QueryBuilders.bool();

      parameters
        .forEach((key, value) -> deleteQuery
          .should(QueryBuilders.term(builder -> builder
              .field(key)
              .value(value)
            )
          )
        );
      deleteQuery.minimumShouldMatch("1");

      return String.format(DELETE_QUERY_FORMAT,
        JsonpUtils.toJsonString(deleteQuery.build()._toQuery(), MAPPER)
          .replaceAll("\n", "").replaceAll("[ ]{2,}", ""));
    }

    return null;
  }
}
