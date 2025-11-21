package fr.gouv.lf.commons.core.renderer;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;

import com.google.common.collect.ImmutableList;

public class BytesRenderer {

  private static final double BYTES_IN_KB = 1024;

  private static final double DISPLAY_LIMIT = 1000;

  private static final String OUTPUT_DECIMAL_FORMAT = "#.#";

  private static final List<String> DEFAULT_UNITS = ImmutableList.of("o", "Ko", "Mo", "Go", "To");

  private static final BytesRenderer INSTANCE = new BytesRenderer();

  public static BytesRenderer get() {
      return INSTANCE;
  }

  private final List<String> units;

  private BytesRenderer() {
      this.units = ImmutableList.copyOf(DEFAULT_UNITS);
  }

  protected BytesRenderer(Iterable<String> unitKeys) {
      this.units = ImmutableList.copyOf(unitKeys);
  }

  public String render(long value) {
      double humanReadableSize = (double) value;
      int unitIndex = 0;

      while (humanReadableSize > DISPLAY_LIMIT && unitIndex < units.size() - 1) {
        humanReadableSize = humanReadableSize / BYTES_IN_KB;
        unitIndex++;
      }

      DecimalFormat twoDecimalsFormat = new DecimalFormat(OUTPUT_DECIMAL_FORMAT,
            DecimalFormatSymbols.getInstance(Locale.FRENCH));

      return new StringBuilder(twoDecimalsFormat.format(humanReadableSize))
            .append(" ")
            .append(units.get(unitIndex))
            .toString();
  }

}
