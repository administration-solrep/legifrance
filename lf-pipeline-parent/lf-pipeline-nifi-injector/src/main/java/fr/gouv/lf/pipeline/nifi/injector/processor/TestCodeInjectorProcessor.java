package fr.gouv.lf.pipeline.nifi.injector.processor;

import org.apache.commons.io.FileUtils;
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
import org.apache.nifi.processor.util.StandardValidators;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.util.*;

import static fr.gouv.lf.pipeline.nifi.injector.processor.model.TraceProcesseurs.FLOW_OBJECT_ID_ATTRIBUTE;

@InputRequirement(Requirement.INPUT_FORBIDDEN)
@TriggerSerially
public class TestCodeInjectorProcessor extends AbstractSimpleProcessor {

  private static final Logger logger = LoggerFactory.getLogger(TestCodeInjectorProcessor.class);

  public static final PropertyDescriptor ENABLED = new PropertyDescriptor.Builder()
        .name("Enabled").required(true)
        .description("Absolute path of a file containing the injected flowfile body")
        .addValidator(StandardValidators.BOOLEAN_VALIDATOR).defaultValue("false").build();

  public static final PropertyDescriptor CONTENT_PATH = new PropertyDescriptor.Builder()
          .name("content_path").required(true)
          .description("Absolute path of a file containing the injected flowfile body")
          .addValidator(StandardValidators.FILE_EXISTS_VALIDATOR).build();

  public static final PropertyDescriptor ABSOLUTE_PATH_ATTR = new PropertyDescriptor.Builder()
          .name("absolute.path").required(true)
          .addValidator(StandardValidators.NON_BLANK_VALIDATOR).build();

  public static final PropertyDescriptor ELEMENT_ATTR = new PropertyDescriptor.Builder()
          .name("ELEMENT_ID").required(true)
          .addValidator(StandardValidators.NON_BLANK_VALIDATOR).build();

  public static final PropertyDescriptor FILESIZE_ATTR = new PropertyDescriptor.Builder()
          .name("filesize").required(true)
          .addValidator(StandardValidators.NON_BLANK_VALIDATOR).build();

  public static final PropertyDescriptor ARCHIVE_DIR_ATTR = new PropertyDescriptor.Builder()
          .name("ARCHIVE_DIR").required(true)
          .addValidator(StandardValidators.NON_BLANK_VALIDATOR).build();

  public static final PropertyDescriptor WORK_DIR_ATTR = new PropertyDescriptor.Builder()
          .name("WORK_DIRECTORY").required(true)
          .addValidator(StandardValidators.NON_BLANK_VALIDATOR).build();

  public static final PropertyDescriptor ERROR_DIR_ATTR = new PropertyDescriptor.Builder()
          .name("ERROR_DIRECTORY").required(true)
          .addValidator(StandardValidators.NON_BLANK_VALIDATOR).build();

  public static final PropertyDescriptor LISTE_PERIODES_MODE_DELTA_ATTR = new PropertyDescriptor.Builder()
          .name("LISTE_PERIODES_MODE_DELTA").required(true)
          .addValidator(StandardValidators.NON_BLANK_VALIDATOR).build();
  private boolean triggered = true;

  @Override
  public void init(final ProcessorInitializationContext context) {
      List<PropertyDescriptor> properties = new ArrayList<>();
      properties.add(ENABLED);
      properties.add(CONTENT_PATH);
      properties.add(ABSOLUTE_PATH_ATTR);
      properties.add(ELEMENT_ATTR);
      properties.add(FILESIZE_ATTR);
      properties.add(ARCHIVE_DIR_ATTR);
      properties.add(WORK_DIR_ATTR);
      properties.add(ERROR_DIR_ATTR);
      properties.add(LISTE_PERIODES_MODE_DELTA_ATTR);
      this.properties = Collections.unmodifiableList(properties);

      Set<Relationship> relationships = new HashSet<>();
      relationships.add(SUCCESS);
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

  @OnScheduled
  public void schedule(ProcessContext context) {
      triggered = false;
  }

  @Override
  public void onTrigger(ProcessContext context, ProcessSession session) {
      synchronized(this){
        if(!context.getProperty(ENABLED).asBoolean() || triggered){
            return;
        }
        triggered = true;
      }

      FlowFile flowfile = session.create();
      flowfile = session.write(flowfile, out -> {
        out.write(FileUtils.readFileToString(new File(context.getProperty(CONTENT_PATH).toString()), "UTF-8").getBytes());
        out.flush();
      });
      session.putAttribute(flowfile,"RouteOnContent.Route","CODE");
      session.putAttribute(flowfile,ABSOLUTE_PATH_ATTRIBUTE,context.getProperty(ABSOLUTE_PATH_ATTR).toString());
      session.putAttribute(flowfile,FILE_NAME_ATTRIBUTE,context.getProperty(ELEMENT_ATTR).toString()+".xml");
      session.putAttribute(flowfile,MODE_DELTA_ATTRIBUTE,"true");
      session.putAttribute(flowfile,ARCHIVE_DIR_ATTRIBUTE,context.getProperty(ARCHIVE_DIR_ATTR).toString());
      session.putAttribute(flowfile,BUREAUTIQUE_DIR_ATTRIBUTE,context.getProperty(ARCHIVE_DIR_ATTR).toString()+"/bureautique");
      session.putAttribute(flowfile,CIRCULAIRE_DIR_ATTRIBUTE,context.getProperty(ARCHIVE_DIR_ATTR).toString()+"/pdf");
      session.putAttribute(flowfile,DELTA_FLOW_NAME_ATTRIBUTE,"BDJQUOT");
      session.putAttribute(flowfile,ELEMENT_ID_ATTRIBUTE,context.getProperty(ELEMENT_ATTR).toString());
      session.putAttribute(flowfile,PARENT_ELEMENT_ID_ATTRIBUTE,context.getProperty(ELEMENT_ATTR).toString());
      session.putAttribute(flowfile,WORK_DIR_ATTRIBUTE,context.getProperty(WORK_DIR_ATTR).toString());
      session.putAttribute(flowfile,ERROR_DIR_ATTRIBUTE,context.getProperty(ERROR_DIR_ATTR).toString());
      session.putAttribute(flowfile,ARCHIVE_IDENTIFIER_ATTRIBUTE,"20220620_203505_881_BDJQUOT");
      session.putAttribute(flowfile,FLOW_OBJECT_ID_ATTRIBUTE,"MD-20220620_203505_881_BDJQUOT:index_DATA_LEGI_"+context.getProperty(ELEMENT_ATTR).toString());
      session.putAttribute(flowfile,INDEX_TYPE_ATTRIBUTE,"DATA_LEGI");
      session.putAttribute(flowfile,KEEPED_FILES_ATTRIBUTE,"");
      session.putAttribute(flowfile,LISTE_PERIODES_MODE_DELTA_ATTRIBUTE,context.getProperty(LISTE_PERIODES_MODE_DELTA_ATTRIBUTE).toString());
      session.putAttribute(flowfile,"path","./");
      session.transfer(flowfile, SUCCESS);
  }

}
