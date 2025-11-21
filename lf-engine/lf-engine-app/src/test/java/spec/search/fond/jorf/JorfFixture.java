package spec.search.fond.jorf;

import java.io.IOException;

import spec.search.SearchFixture;

public class JorfFixture extends SearchFixture {

  public String createSimpleJorfAPIQuery(String query) throws IOException {
    String template = readFile("/spec/search/fond/template_jorf_all_un_des_mots.json");
    String format = String.format(template, query);
    return format;
  }

}
