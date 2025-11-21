package fr.gouv.lf.pipeline.nifi.injector.validator;

import java.io.File;

import org.apache.nifi.components.ValidationContext;
import org.apache.nifi.components.ValidationResult;
import org.apache.nifi.components.Validator;

/**
 * Validateur de chemin. Valide que le chemin existe et qu'il est accessible en lecture
 *
 * @author bflores
 *
 */
public class FileWriteRightValidator implements Validator {

  /**
   * Constructor
   */
  public FileWriteRightValidator() {
      // void
  }

  @Override
  public ValidationResult validate(String subject, String value, final ValidationContext context) {
      final File file = new File(value);
      boolean valid = file.exists() && file.isDirectory();
      String explanation = null;
      if (!valid) {
        explanation = "Le chemin '" + value + "' est incorrect : il n'existe pas";
      } else {
        valid = file.canWrite();

        if (!valid) {
            explanation = "Le chemin '" + value + "' n'est pas accessible en écriture";
        }
      }

      return new ValidationResult.Builder().subject(subject).input(value).valid(valid)
            .explanation(explanation).build();
  }
}
