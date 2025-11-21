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

import org.apache.nifi.components.PropertyDescriptor;
import org.apache.nifi.expression.ExpressionLanguageScope;
import org.apache.nifi.flowfile.attributes.CoreAttributes;
import org.apache.nifi.processor.util.StandardValidators;
import org.apache.nifi.util.MockFlowFile;
import org.apache.nifi.util.TestRunner;
import org.apache.nifi.util.TestRunners;
import org.junit.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class TestMultipartEncodeContent {

  private static final Logger logger = LoggerFactory.getLogger(TestMultipartEncodeContent.class);

  @Test
  public void testDynamicProperties() {

    MultipartEncodeContent multipartEncodeContent = new MultipartEncodeContent();
    TestRunner testRunner = TestRunners.newTestRunner(multipartEncodeContent);
    testRunner.setAllowSynchronousSessionCommits(true);
    testRunner.setProperty(MultipartEncodeContent.PROP_SEND_BODY, "false");
    testRunner.setProperty("toto", "toto");
    testRunner.assertValid();

    testRunner.enqueue(
      "{ json }".getBytes(StandardCharsets.UTF_8),
      toMap(CoreAttributes.MIME_TYPE.key(), "application/json"));

    testRunner.run();

    testRunner.assertTransferCount(MultipartEncodeContent.REL_FAILURE, 0);
    MockFlowFile success = testRunner.getFlowFilesForRelationship(MultipartEncodeContent.REL_SUCCESS).get(0);
    logger.info(new String(success.toByteArray()));
  }

  private Map<String, String> toMap(String... keyAndValues) {
    Map<String, String> results = new HashMap<>();
    int i = 0;
    do {
      results.put(keyAndValues[i++], keyAndValues[i++]);
    } while (i < keyAndValues.length);
    return results;
  }

}
