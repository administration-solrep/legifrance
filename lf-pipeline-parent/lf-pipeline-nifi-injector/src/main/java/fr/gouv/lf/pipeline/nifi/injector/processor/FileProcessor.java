package fr.gouv.lf.pipeline.nifi.injector.processor;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;
import org.apache.nifi.annotation.behavior.InputRequirement;
import org.apache.nifi.annotation.behavior.InputRequirement.Requirement;
import org.apache.nifi.annotation.behavior.TriggerSerially;
import org.apache.nifi.annotation.lifecycle.OnScheduled;
import org.apache.nifi.components.PropertyDescriptor;
import org.apache.nifi.flowfile.FlowFile;
import org.apache.nifi.processor.ProcessContext;
import org.apache.nifi.processor.ProcessSession;
import org.apache.nifi.processor.ProcessorInitializationContext;
import org.apache.nifi.processor.Relationship;
import org.apache.nifi.processor.exception.ProcessException;
import org.apache.nifi.processor.io.OutputStreamCallback;
import org.apache.nifi.processor.util.StandardValidators;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@InputRequirement(Requirement.INPUT_FORBIDDEN)
@TriggerSerially
public class FileProcessor extends AbstractSimpleProcessor {

  private static final Logger logger = LoggerFactory.getLogger(FileProcessor.class);

  private static final String EXTENSION_SEPARATOR = ",";

  public static final PropertyDescriptor INPUT_DIR = new PropertyDescriptor.Builder()
    .name("Input directory").required(true)
    .addValidator(StandardValidators.NON_BLANK_VALIDATOR).build();

  public static final PropertyDescriptor EXTENSIONS = new PropertyDescriptor.Builder()
    .name("Authorized extensions").required(true)
    .description("List of authorized extentions, comma separated")
    .addValidator(StandardValidators.NON_BLANK_VALIDATOR).defaultValue("xml").build();

  public static final PropertyDescriptor READ_CONTENT = new PropertyDescriptor.Builder()
    .name("Read Content").required(true)
    .description("Define if the processor should read the content of the files or not")
    .addValidator(StandardValidators.BOOLEAN_VALIDATOR).defaultValue("true").build();

  public static final Relationship EMPTY_FILE = new Relationship.Builder().name("EMPTY_FILE")
    .description("Empty file relationship").build();

  public static final PropertyDescriptor TO_DELETE = new PropertyDescriptor.Builder()
    .name("Delete file").required(true)
    .addValidator(StandardValidators.BOOLEAN_VALIDATOR).defaultValue("false").build();

  @Override
  public void init(final ProcessorInitializationContext context) {
      List<PropertyDescriptor> properties = new ArrayList<>();
      properties.add(INPUT_DIR);
      properties.add(EXTENSIONS);
      properties.add(READ_CONTENT);
      properties.add(TO_DELETE);
      this.properties = Collections.unmodifiableList(properties);

      Set<Relationship> relationships = new HashSet<>();
      relationships.add(SUCCESS);
      relationships.add(EMPTY_FILE);
      this.relationships = Collections.unmodifiableSet(relationships);
  }

  @Override
  public Set<Relationship> getRelationships() {
    return relationships;
  }

  @Override
  public List<PropertyDescriptor> getSupportedPropertyDescriptors() {
    return properties;
  }

  private final Stack<File> stack = new Stack<>();

  @OnScheduled
  public void schedule(ProcessContext context) {
    File inputDirectory = new File(context.getProperty(INPUT_DIR).toString());
    stack.add(inputDirectory);
  }

  @Override
  public void onTrigger(ProcessContext context, ProcessSession session) {
    try {
      List<String> extensions = Arrays.asList(context.getProperty(EXTENSIONS).toString().split(EXTENSION_SEPARATOR));

      boolean readContent = context.getProperty(READ_CONTENT).asBoolean();
      boolean toDelete = context.getProperty(TO_DELETE).asBoolean();

      if (!stack.isEmpty()) {
        File file = stack.pop();

        if (file.isDirectory()) {

          File[] files = file.listFiles();
          if (files != null) {
            for (File value : files) {
              stack.push(value);
            }
          }
        } else {
          if (extensions.contains(FilenameUtils.getExtension(file.getName()))) {
            logger.info(file.getName());

            FlowFile flowfile = session.create();
            session.putAttribute(flowfile, FILE_NAME_ATTRIBUTE, file.getName());
            session.putAttribute(flowfile, ABSOLUTE_PATH_ATTRIBUTE, file.getAbsolutePath());
            session.putAttribute(flowfile, FILE_SIZE_ATTRIBUTE,
              String.valueOf(file.length()));

            if (file.length() == 0) {
              session.transfer(flowfile, EMPTY_FILE);
            } else {
              if (readContent) {
                // To write the results back out ot flow file
                flowfile = session.write(flowfile, new OutputStreamCallback() {

                  @Override
                  public void process(OutputStream out) throws IOException {
                    out.write(FileUtils.readFileToString(file, "UTF-8").getBytes());
                    out.flush();
                  }
                });
              }

              String timeStamp = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
              if (file.getName() != null) {
                traceur.amorceFlowObjectId("IG-" + timeStamp + ":" +
                  file.getName().replaceAll("\\.xml", ""), flowfile, session, this.getClass().getName());
              }
              if (context.getProperty(INPUT_DIR).toString().contains("/sp")){
                if(file.getName().startsWith("F")) {
                  session.transfer(flowfile, SUCCESS);
                }
              } else {
                session.transfer(flowfile, SUCCESS);
              }
            }
            if (toDelete) {
              Files.delete(Paths.get(file.getPath()));
            }
          }
        }
      } else {
        context.yield();
      }

    } catch (

      Exception e) {
      throw new ProcessException(e);
    }

  }

}
