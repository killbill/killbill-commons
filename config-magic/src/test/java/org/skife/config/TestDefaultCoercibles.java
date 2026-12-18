/*
 * Copyright 2020-2021 Equinix, Inc
 * Copyright 2014-2021 The Billing Project, LLC
 *
 * The Billing Project licenses this file to you under the Apache License, version 2.0
 * (the "License"); you may not use this file except in compliance with the
 * License.  You may obtain a copy of the License at:
 *
 *    http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS, WITHOUT
 * WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.  See the
 * License for the specific language governing permissions and limitations
 * under the License.
 */

package org.skife.config;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.sql.Date;

import org.joda.time.DateTime;
import org.junit.Assert;
import org.junit.Test;
import org.junit.experimental.categories.Category;

import static org.hamcrest.CoreMatchers.equalTo;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.CoreMatchers.notNullValue;

@Category(ConfigMagicTests.class)
public class TestDefaultCoercibles {

    @Test
    public void testValueOfCoercible1() {
        final Coercer<?> c = DefaultCoercibles.VALUE_OF_COERCIBLE.accept(Date.class);

        Assert.assertThat(c, is(notNullValue()));

        final Object result = c.coerce("2010-11-21");

        Assert.assertEquals(Date.class, result.getClass());
        Assert.assertThat(result, equalTo(Date.valueOf("2010-11-21")));
    }

    @Test
    public void testValueOfCoercible2() {
        final Coercer<?> c = DefaultCoercibles.VALUE_OF_COERCIBLE.accept(Long.class);

        Assert.assertThat(c, is(notNullValue()));

        final Object result = c.coerce("4815162342");

        Assert.assertEquals(Long.class, result.getClass());
        Assert.assertThat(result, is(4815162342L));
    }

    @Test
    public void testStringCtor1() throws MalformedURLException {
        final Coercer<?> c = DefaultCoercibles.STRING_CTOR_COERCIBLE.accept(URL.class);

        Assert.assertThat(c, is(notNullValue()));

        final Object result = c.coerce("http://www.cnn.com/");

        Assert.assertEquals(URL.class, result.getClass());
        Assert.assertThat(result, equalTo(new URL("http://www.cnn.com/")));
    }

    @Test
    public void testStringCtor2() {
        final Coercer<?> c = DefaultCoercibles.STRING_CTOR_COERCIBLE.accept(StringBuilder.class);

        Assert.assertThat(c, is(notNullValue()));

        final Object result = c.coerce("Ich bin zwei Oeltanks.");

        Assert.assertEquals(StringBuilder.class, result.getClass());
        Assert.assertThat(result.toString(), is("Ich bin zwei Oeltanks."));
    }

    @Test
    public void testObjectCtor1() {
        final Coercer<?> c = DefaultCoercibles.OBJECT_CTOR_COERCIBLE.accept(DateTime.class);

        Assert.assertThat(c, is(notNullValue()));

        final Object result = c.coerce("2010-11-22T01:58Z");

        Assert.assertEquals(DateTime.class, result.getClass());
        Assert.assertThat(result, equalTo(new DateTime("2010-11-22T01:58Z")));
    }

    @Test
    public void testTrailingAndLeadingSpaces() throws MalformedURLException {
        Assert.assertThat(DefaultCoercibles.BOOLEAN_COERCER.coerce("true "), is(Boolean.TRUE));
        Assert.assertThat(DefaultCoercibles.BOOLEAN_COERCER.coerce(" true  "), is(Boolean.TRUE));
        Assert.assertThat(DefaultCoercibles.BYTE_COERCER.coerce(" 12 "), is((byte) 12));
        Assert.assertThat(DefaultCoercibles.SHORT_COERCER.coerce("123 "), is((short) 123));
        Assert.assertThat(DefaultCoercibles.INTEGER_COERCER.coerce(" 456 "), is(456));
        Assert.assertThat(DefaultCoercibles.LONG_COERCER.coerce("4815162342 "), is(4815162342L));
        Assert.assertThat(DefaultCoercibles.FLOAT_COERCER.coerce("1.5 "), is(1.5f));
        Assert.assertThat(DefaultCoercibles.DOUBLE_COERCER.coerce(" 2.5 "), is(2.5d));
        Assert.assertThat(DefaultCoercibles.STRING_COERCER.coerce(" hello world "), is("hello world"));
        Assert.assertThat(DefaultCoercibles.URI_COERCER.coerce("http://example.com/path "), equalTo(URI.create("http://example.com/path")));

        Assert.assertThat(DefaultCoercibles.VALUE_OF_COERCIBLE.accept(Date.class).coerce("2010-11-21 "), equalTo(Date.valueOf("2010-11-21")));
        Assert.assertThat(DefaultCoercibles.STRING_CTOR_COERCIBLE.accept(URL.class).coerce("http://www.cnn.com/ "), equalTo(new URL("http://www.cnn.com/")));
        Assert.assertThat(DefaultCoercibles.STRING_CTOR_COERCIBLE.accept(TimeSpan.class).coerce("5s "), equalTo(new TimeSpan("5s")));
        Assert.assertThat(DefaultCoercibles.STRING_CTOR_COERCIBLE.accept(DataAmount.class).coerce("10kB "), equalTo(new DataAmount("10kB")));
        Assert.assertThat(DefaultCoercibles.OBJECT_CTOR_COERCIBLE.accept(DateTime.class).coerce("2010-11-22T01:58Z "), equalTo(new DateTime("2010-11-22T01:58Z")));
        Assert.assertThat(DefaultCoercibles.CASE_INSENSITIVE_ENUM_COERCIBLE.accept(ConfigEnum.class).coerce(" one "), equalTo(ConfigEnum.ONE));
        Assert.assertThat(new ExactMatchEnumCoercible().accept(ConfigEnum.class).coerce("ONE "), equalTo(ConfigEnum.ONE));
    }
}
