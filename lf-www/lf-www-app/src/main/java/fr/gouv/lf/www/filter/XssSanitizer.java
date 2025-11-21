package fr.gouv.lf.www.filter;

import org.owasp.esapi.ESAPI;
import org.owasp.esapi.Encoder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.PropertySource;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Pattern;

@Component
@PropertySource("classpath:ESAPI.properties")
@PropertySource("classpath:validation.properties")
public class XssSanitizer {

    private static final Logger LOGGER = LoggerFactory.getLogger(XssSanitizer.class);
    private static Encoder esapiEncoder = ESAPI.encoder();

    public  String stripXSS(String value) {

        String cleanValue = value;
        try {
            if (cleanValue != null) {
                cleanValue = esapiEncoder.canonicalize(value);
                cleanValue = value.replaceAll("\u0000", "");

                Pattern xssInputPattern;
                List<Pattern> xssInputPatterns = buildXssInputPatterns();
                for(Iterator<Pattern> var2 = xssInputPatterns.iterator(); var2.hasNext(); cleanValue = xssInputPattern.matcher(value).replaceAll("")) {
                    xssInputPattern = var2.next();
                }
            }
        } catch (Exception var4) {
            LOGGER.warn("Could not strip XSS from value = " + value + " | ex = " + var4.getMessage());
        }
        return cleanValue;
    }

    /**
     *
     * @return
     */
    private List<Pattern> buildXssInputPatterns(){
        List<Pattern> xssInputPatterns = new ArrayList<>();

        // Avoid anything between script tags
        xssInputPatterns.add(Pattern.compile("<script>(.*?)</script>", Pattern.CASE_INSENSITIVE));

        // avoid iframes
        xssInputPatterns.add(Pattern.compile("<iframe(.*?)>(.*?)</iframe>", Pattern.CASE_INSENSITIVE));

        // Avoid anything in a src='...' type of expression
        xssInputPatterns.add(Pattern.compile("src[\r\n]*=[\r\n]*\\\'(.*?)\\\'", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL));

        xssInputPatterns.add(Pattern.compile("src[\r\n]*=[\r\n]*\\\"(.*?)\\\"", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL));

        xssInputPatterns.add(Pattern.compile("src[\r\n]*=[\r\n]*([^>]+)", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL));

        // Remove any lonesome </script> tag
        xssInputPatterns.add(Pattern.compile("</script>", Pattern.CASE_INSENSITIVE));

        // Remove any lonesome <script ...> tag
        xssInputPatterns.add(Pattern.compile("<script(.*?)>", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL));

        // Suppression des balises
        xssInputPatterns.add(Pattern.compile("<[^>]*>", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL));
        // Avoid eval(...) expressions
        xssInputPatterns.add(Pattern.compile("eval\\((.*?)\\)", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL));

        // Avoid expression(...) expressions
        xssInputPatterns.add(Pattern.compile("expression\\((.*?)\\)", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL));

        // Avoid javascript:... expressions
        xssInputPatterns.add(Pattern.compile("javascript:", Pattern.CASE_INSENSITIVE));

        // Avoid vbscript:... expressions
        xssInputPatterns.add(Pattern.compile("vbscript:", Pattern.CASE_INSENSITIVE));

        // Avoid onload= expressions
        xssInputPatterns.add(Pattern.compile("onload(.*?)=", Pattern.CASE_INSENSITIVE | Pattern.MULTILINE | Pattern.DOTALL));

        // removing of \r and \n
        xssInputPatterns.add(Pattern.compile("[\r\n]"));
        return xssInputPatterns;
    }

}
