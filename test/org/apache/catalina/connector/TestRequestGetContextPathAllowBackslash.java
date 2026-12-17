/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.apache.catalina.connector;

import javax.servlet.ServletContext;

import org.junit.Assert;
import org.junit.Test;

import org.apache.catalina.Context;
import org.easymock.EasyMock;

/*
 * With ALLOW_BACKSLASH the connector decodes %5c to '\' and then turns it into '/', so %5c is a path separator. The
 * property is read once when CoyoteAdapter is loaded, so it is set before this class uses CoyoteAdapter. The tests run
 * in their own JVM (the junit task forks per test class).
 */
public class TestRequestGetContextPathAllowBackslash {

    static {
        System.setProperty("org.apache.catalina.connector.CoyoteAdapter.ALLOW_BACKSLASH", "true");
    }


    @Test
    public void testAllowBackslashIsSet() {
        Assert.assertTrue(CoyoteAdapter.ALLOW_BACKSLASH);
    }


    @Test
    public void testEncodedReverseSolidusDotSegments() {
        doTest("/examples", "/examples/..%5cexamples%5casync0", "/examples/..%5cexamples");
    }


    @Test
    public void testEncodedReverseSolidusDotSegmentsUpperCase() {
        doTest("/examples", "/examples/..%5Cexamples%5Casync0", "/examples/..%5Cexamples");
    }


    @Test
    public void testEncodedReverseSolidusInContextPath() {
        doTest("/a/b", "/a%5cb/target", "/a%5cb");
    }


    private static void doTest(String canonicalContextPath, String requestUri, String expected) {
        ServletContext servletContext = EasyMock.createMock(ServletContext.class);
        EasyMock.expect(servletContext.getContextPath()).andStubReturn(canonicalContextPath);
        Context context = EasyMock.createMock(Context.class);
        EasyMock.expect(Boolean.valueOf(context.getAllowMultipleLeadingForwardSlashInPath())).andStubReturn(
                Boolean.FALSE);
        EasyMock.replay(servletContext, context);

        Request request = new Request(new Connector()) {
            @Override
            public ServletContext getServletContext() {
                return servletContext;
            }

            @Override
            public Context getContext() {
                return context;
            }

            @Override
            public String getRequestURI() {
                return requestUri;
            }
        };
        request.getMappingData().contextSlashCount = (int) canonicalContextPath.chars().filter(c -> c == '/').count();

        Assert.assertEquals(requestUri, expected, request.getContextPath());
    }
}
