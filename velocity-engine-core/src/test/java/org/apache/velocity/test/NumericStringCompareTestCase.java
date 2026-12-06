package org.apache.velocity.test;

/*
 * Licensed to the Apache Software Foundation (ASF) under one
 * or more contributor license agreements.  See the NOTICE file
 * distributed with this work for additional information
 * regarding copyright ownership.  The ASF licenses this file
 * to you under the Apache License, Version 2.0 (the
 * "License"); you may not use this file except in compliance
 * with the License.  You may obtain a copy of the License at
 *
 *   http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied.  See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */

import org.apache.velocity.app.VelocityEngine;
import org.apache.velocity.runtime.RuntimeConstants;

/**
 * RTB House patch (CORE-4508): numeric-looking strings on both sides of a comparison
 * are compared as numbers, like in Velocity 2.3.
 */
public class NumericStringCompareTestCase extends BaseTestCase
{
    public NumericStringCompareTestCase(String name)
    {
        super(name);
    }

    @Override
    public void setUp() throws Exception
    {
        super.setUp();
        context.put("one", "1");
        context.put("oneDecimal", "1.0");
    }

    public void testNonStrict()
    {
        VelocityEngine ve = createEngine(false);
        assertEvalEquals("T", "#if('1' == '1.0')T#{else}F#end", ve);
        assertEvalEquals("F", "#if('1' != '1.0')T#{else}F#end", ve);
        assertEvalEquals("T", "#if('01' == '1')T#{else}F#end", ve);
        assertEvalEquals("T", "#if('1' < '2.5')T#{else}F#end", ve);
        assertEvalEquals("T", "#if('10' > '9')T#{else}F#end", ve);
        assertEvalEquals("T", "#if($one == $oneDecimal)T#{else}F#end", ve);
        assertEvalEquals("T", "#if('1' == 1)T#{else}F#end", ve);
        assertEvalEquals("T", "#if('abc' == 'abc')T#{else}F#end", ve);
        assertEvalEquals("F", "#if('abc' == 'abd')T#{else}F#end", ve);
    }

    public void testStrict()
    {
        VelocityEngine ve = createEngine(true);
        assertEvalEquals("T", "#if('1' == '1.0')T#{else}F#end", ve);
        assertEvalEquals("T", "#if('1' < '2.5')T#{else}F#end", ve);
        assertEvalEquals("T", "#if('10' > '9')T#{else}F#end", ve);
        assertEvalEquals("T", "#if($one <= $oneDecimal)T#{else}F#end", ve);
        assertEvalEquals("T", "#if('abc' == 'abc')T#{else}F#end", ve);
    }

    private VelocityEngine createEngine(boolean strict)
    {
        VelocityEngine ve = new VelocityEngine();
        ve.setProperty(RuntimeConstants.CONVERSION_HANDLER_CLASS, "none");
        ve.setProperty(RuntimeConstants.RUNTIME_REFERENCES_STRICT, strict);
        ve.init();
        return ve;
    }
}
