/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package fr.gouv.lf.pipeline.nifi.injector.processor;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;

import org.apache.commons.lang3.StringUtils;
import org.apache.commons.text.RandomStringGenerator;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.mime.HttpMultipartMode;
import org.apache.http.entity.mime.MultipartEntityBuilder;
import org.apache.http.message.BasicNameValuePair;
import org.apache.nifi.annotation.behavior.EventDriven;
import org.apache.nifi.annotation.behavior.InputRequirement;
import org.apache.nifi.annotation.behavior.InputRequirement.Requirement;
import org.apache.nifi.annotation.behavior.SideEffectFree;
import org.apache.nifi.annotation.behavior.SupportsBatching;
import org.apache.nifi.annotation.documentation.CapabilityDescription;
import org.apache.nifi.annotation.documentation.Tags;
import org.apache.nifi.components.PropertyDescriptor;
import org.apache.nifi.components.PropertyValue;
import org.apache.nifi.expression.AttributeExpression;
import org.apache.nifi.flowfile.FlowFile;
import org.apache.nifi.flowfile.attributes.CoreAttributes;
import org.apache.nifi.logging.ComponentLog;
import org.apache.nifi.processor.AbstractProcessor;
import org.apache.nifi.processor.ProcessContext;
import org.apache.nifi.processor.ProcessSession;
import org.apache.nifi.processor.ProcessorInitializationContext;
import org.apache.nifi.processor.Relationship;
import org.apache.nifi.processor.io.OutputStreamCallback;
import org.apache.nifi.processor.util.StandardValidators;
import org.apache.nifi.util.StopWatch;

@EventDriven
@SideEffectFree
@SupportsBatching
@Tags({ "encode", "multipart", "form-data" })
@CapabilityDescription("Encodes or decodes attributes and/or content to multipart/form-data as of RFC 7568")
@InputRequirement(Requirement.INPUT_REQUIRED)
public class MultipartEncodeContent extends AbstractProcessor {

  private static final ContentType plainTextContentType = ContentType.create(ContentType.TEXT_PLAIN.getMimeType(),
    StandardCharsets.UTF_8);

  public static final PropertyDescriptor PROP_ATTRIBUTES_TO_ENCODE = new PropertyDescriptor.Builder()
      .name("Attributes to Send")
      .description("Regular expression that defines which attributes to send as fields in the request. "
          + "The pattern will be removed from the field name"
          + "Also any dynamic properties set will be sent as fields. "
          + "The dynamic property key will be the field name and the dynamic property value will be interpreted as expression "
          + "language to define the field value.")
      .required(false)
      .addValidator(StandardValidators.REGULAR_EXPRESSION_VALIDATOR)
      .build();

  public static final PropertyDescriptor PROP_SEND_BODY = new PropertyDescriptor.Builder()
      .name("Send message body")
      .description(
          "If true, encodes the content of the flowfile as a file field. The value of this property will be used as filename")
      //TODO for latest NiFi version .expressionLanguageSupported(ExpressionLanguageScope.FLOWFILE_ATTRIBUTES)
      .expressionLanguageSupported(true)
      .required(true)
      .defaultValue("false")
      .addValidator(StandardValidators.BOOLEAN_VALIDATOR)
      .build();

  public static final String DEFAULT_CONTENT_TYPE = "application/octet-stream";
  public static final String DEFAULT_CONTENT_FILE_NAME = "filename";
  public static final String DEFAULT_CONTENT_NAME = "content";

  public static final PropertyDescriptor PROP_CONTENT_TYPE = new PropertyDescriptor.Builder()
      .name("Content-Type")
      .description(
          "The Content-Type to specify for sending the body. "
              + "In the case of an empty value after evaluating an expression language expression, Content-Type defaults to "
              + DEFAULT_CONTENT_TYPE)
      .required(false)
      //TODO for latestNiFi version .expressionLanguageSupported(ExpressionLanguageScope.FLOWFILE_ATTRIBUTES)
      .expressionLanguageSupported(true)
      .defaultValue("${" + CoreAttributes.MIME_TYPE.key() + "}")
      .addValidator(StandardValidators
          .createAttributeExpressionLanguageValidator(AttributeExpression.ResultType.STRING))
      .build();

  public static final PropertyDescriptor PROP_CONTENT_FILE_NAME = new PropertyDescriptor.Builder()
      .name("Content filename")
      .description(
          "The filename to specify for sending the body."
              + "In the case of an empty value after evaluating an expression language expression, Content filename defaults to "
              + DEFAULT_CONTENT_FILE_NAME)
      .required(false)
      //TODO for latest NiFi version .expressionLanguageSupported(ExpressionLanguageScope.FLOWFILE_ATTRIBUTES)
      .expressionLanguageSupported(true)
      .defaultValue(DEFAULT_CONTENT_FILE_NAME)
      .addValidator(StandardValidators
          .createAttributeExpressionLanguageValidator(AttributeExpression.ResultType.STRING))
      .build();

  public static final PropertyDescriptor PROP_CONTENT_NAME = new PropertyDescriptor.Builder()
      .name("Content name")
      .description(
          "The Content name to specify for sending the body. "
              + "In the case of an empty value after evaluating an expression language expression, Content name defaults to "
              + DEFAULT_CONTENT_NAME)
      .required(false)
      //TODO for latest NiFi version .expressionLanguageSupported(ExpressionLanguageScope.FLOWFILE_ATTRIBUTES)
      .expressionLanguageSupported(true)
      .defaultValue(DEFAULT_CONTENT_NAME)
      .addValidator(StandardValidators
          .createAttributeExpressionLanguageValidator(AttributeExpression.ResultType.STRING))
      .build();

  public static final Relationship REL_SUCCESS = new Relationship.Builder()
      .name("success")
      .description("Any FlowFile that is successfully encoded or decoded will be routed to success")
      .build();

  public static final Relationship REL_FAILURE = new Relationship.Builder()
      .name("failure")
      .description("Any FlowFile that cannot be encoded or decoded will be routed to failure")
      .build();

  private List<PropertyDescriptor> properties;
  private Set<Relationship> relationships;
  private Set<PropertyDescriptor> dynamicProperties;

  private static final char[] BOUNDARY_CHARS =
      "-_1234567890abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ".toCharArray();

  @Override
  protected void init(final ProcessorInitializationContext context) {
    final List<PropertyDescriptor> props = new ArrayList<>();
    props.add(PROP_ATTRIBUTES_TO_ENCODE);
    props.add(PROP_SEND_BODY);
    this.properties = Collections.unmodifiableList(props);

    final Set<Relationship> rels = new HashSet<>();
    rels.add(REL_SUCCESS);
    rels.add(REL_FAILURE);
    this.relationships = Collections.unmodifiableSet(rels);
  }

  @Override
  public Set<Relationship> getRelationships() {
    return relationships;
  }

  @Override
  protected List<PropertyDescriptor> getSupportedPropertyDescriptors() {
    return properties;
  }

  @Override
  protected PropertyDescriptor getSupportedDynamicPropertyDescriptor(String propertyDescriptorName) {
    return new PropertyDescriptor.Builder()
        .required(false)
        .name(propertyDescriptorName)
        .addValidator(StandardValidators
            .createAttributeExpressionLanguageValidator(AttributeExpression.ResultType.STRING, true))
        .dynamic(true)
        //TODO for latest NiFi version .expressionLanguageSupported(ExpressionLanguageScope.FLOWFILE_ATTRIBUTES)
        .expressionLanguageSupported(true)
        .build();
  }

  protected void processDynamicProperty(final PropertyDescriptor descriptor) {
    if (dynamicProperties == null) {
      dynamicProperties = new HashSet<>();
    }
    dynamicProperties.add(descriptor);
  }

  @Override
  public void onPropertyModified(PropertyDescriptor descriptor, String oldValue, String newValue) {
    if (descriptor.isDynamic()) {
      processDynamicProperty(descriptor);
    }
  }

  @Override
  public void onTrigger(final ProcessContext context, final ProcessSession session) {
    FlowFile flowFile = session.get();
    if (flowFile == null) {
      return;
    }

    final ComponentLog logger = getLogger();
    final StopWatch stopWatch = new StopWatch(true);
    final String boundary = new RandomStringGenerator
        .Builder()
        .selectFrom(BOUNDARY_CHARS)
        .build()
        .generate(30);

    session.putAttribute(flowFile, "content_type_with_boudary",
        ContentType.MULTIPART_FORM_DATA.withParameters(
          new BasicNameValuePair("boundary", boundary)).toString());

    MultipartEntityBuilder builder = MultipartEntityBuilder
        .create()
        .setBoundary(boundary)
        .setMode(HttpMultipartMode.RFC6532)
        .setCharset(Charset.forName("UTF-8"))
        .setContentType(ContentType.MULTIPART_FORM_DATA);

    if(context.getProperty(PROP_ATTRIBUTES_TO_ENCODE).isSet()) {
      String pattern = context.getProperty(PROP_ATTRIBUTES_TO_ENCODE).getValue();
      logger.info("Un pattern est fourni pour envoyer des attributs : {}", new String[] { pattern });
      flowFile.getAttributes().forEach((String name, String value) -> addPropertyIfMatchPattern(pattern, name, value, builder));
    }
    // Encodes the dynamic properties
    if(dynamicProperties != null) {
      for (PropertyDescriptor property : dynamicProperties) {
        logger.info("Traitement de la propriété : {}", new String[] { property.getName() });
        builder.addTextBody(property.getName(),
            context.getProperty(property.getName()).evaluateAttributeExpressions(flowFile).getValue(),
            plainTextContentType);
      }
    }
    InputStream flowFileCloneStream = null;
    FlowFile flowFileClone = null;
    try {
      // Encodes the content of the flowfile if activated
      if (context.getProperty(PROP_SEND_BODY).evaluateAttributeExpressions(flowFile).asBoolean()) {
        flowFileClone = session.clone(flowFile);
        flowFileCloneStream= session.read(flowFileClone);
        builder.addBinaryBody(getContentName(context, flowFile), flowFileCloneStream,
            getBodyContentType(context, flowFile), getContentFileName(context, flowFile));
      }
      session.write(flowFile, new OutputStreamCallback() {
        @Override
        public void process(OutputStream out) throws IOException {
          builder.build().writeTo(out);
        }
      });
    } finally {
      if(flowFileCloneStream != null) {
        try {
          flowFileCloneStream.close();
        } catch (IOException e) {
          logger.error(
            "Impossible de libérer le flowfile : {}", new String[] { e.getMessage() });
        }
      }
      if(flowFileClone != null) {
        session.remove(flowFileClone);
      }
    }
    logger.info("Successfully encoded {}", new Object[] { flowFile });
    session.getProvenanceReporter().modifyContent(flowFile, stopWatch.getElapsed(TimeUnit.MILLISECONDS));
    session.transfer(flowFile, REL_SUCCESS);
  }

  private String getContentName(final ProcessContext context, FlowFile flowFile) {
    return getPropertyValueOrDefault(context, flowFile, PROP_CONTENT_NAME);
  }

  private String getContentFileName(final ProcessContext context, FlowFile flowFile) {
    return getPropertyValueOrDefault(context, flowFile, PROP_CONTENT_FILE_NAME);
  }

  private ContentType getBodyContentType(final ProcessContext context, FlowFile flowFile) {
    String contentType = getPropertyValueOrDefault(context, flowFile, PROP_CONTENT_TYPE);
    contentType = StringUtils.isBlank(contentType) ? DEFAULT_CONTENT_TYPE : contentType;
    getLogger().debug("Content-Type du FlowFile : {}", new String[] {contentType});
    return ContentType.parse(contentType);
  }

  private String getPropertyValueOrDefault(final ProcessContext context, FlowFile flowFile,
      PropertyDescriptor descriptor) {
    PropertyValue property = context.getProperty(descriptor);
    property = property.isSet() ? property : context.newPropertyValue(descriptor.getDefaultValue());
    return property.evaluateAttributeExpressions(flowFile).getValue();
  }

  private void addPropertyIfMatchPattern(String pattern, String name, String value, MultipartEntityBuilder builder) {
    getLogger().info("Vérification si l'attribut {} doit être inclu", new String[] { name });
    if(Pattern.compile(pattern).matcher(name).find()) {
      getLogger().info("L'attribut {} est inclu", new String[] { name });
      builder.addTextBody(name.replaceAll(pattern, ""), value, plainTextContentType);
    }
  }
}
