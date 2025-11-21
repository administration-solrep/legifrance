package fr.gouv.lf.pipeline.nifi.injector.validator;

import java.io.File;

import org.apache.nifi.components.ValidationContext;
import org.apache.nifi.components.ValidationResult;
import org.apache.nifi.components.Validator;

/**
 * Validateur de répertoire Valide que le chemin existe et qu'il pointe sur un répertoire
 *
 * @author bflores
 *
 */
public class DirectoryValidator implements Validator {

  /**
   * Constructor
   */
  public DirectoryValidator() {
      // void
  }

  @Override
  public ValidationResult validate(String subject, String value, final ValidationContext context) {
      final File file = new File(value);
      final boolean valid = file.exists() && file.isDirectory();
      final String explanation = valid ? null
            : "Le chemin '" + value + "'est incorrect : il n'existe pas ou ce n'est pas un dossier";
      return new ValidationResult.Builder().subject(subject).input(value).valid(valid)
            .explanation(explanation).build();
  }

}
