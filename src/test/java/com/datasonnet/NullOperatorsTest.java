package com.datasonnet;

/*-
 * Copyright 2019-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

import com.datasonnet.document.DefaultDocument;
import com.datasonnet.document.MediaTypes;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class NullOperatorsTest {

    @Test
    void testNullCoalescing_nullFallsThrough() {
        Mapper mapper = new Mapper("null ?? 'default'");
        String value = mapper.transform("{}").replaceAll("\"", "");
        assertEquals("default", value);
    }

    @Test
    void testNullCoalescing_nonNullPreserved() {
        Mapper mapper = new Mapper("'value' ?? 'default'");
        String value = mapper.transform("{}").replaceAll("\"", "");
        assertEquals("value", value);
    }

    @Test
    void testNullCoalescing_withPayloadNullField() {
        Mapper mapper = new Mapper("payload.currency ?? 'USD'");
        String value = mapper.transform(new DefaultDocument<>("{\"currency\": null}", MediaTypes.APPLICATION_JSON))
                .getContent().replaceAll("\"", "");
        assertEquals("USD", value);
    }

    @Test
    void testNullCoalescing_withPayloadNonNullField() {
        Mapper mapper = new Mapper("payload.currency ?? 'USD'");
        String value = mapper.transform(new DefaultDocument<>("{\"currency\": \"EUR\"}", MediaTypes.APPLICATION_JSON))
                .getContent().replaceAll("\"", "");
        assertEquals("EUR", value);
    }

    @Test
    void testNullCoalescing_chainedNulls() {
        Mapper mapper = new Mapper("null ?? null ?? 'final'");
        String value = mapper.transform("{}").replaceAll("\"", "");
        assertEquals("final", value);
    }

    @Test
    void testNullCoalescing_withArithmetic() {
        // ?? should have lower precedence than +, so x ?? 1 + 2 parses as x ?? (1 + 2)
        Mapper mapper = new Mapper("null ?? 1 + 2");
        String value = mapper.transform("{}").replaceAll("\"", "");
        assertEquals("3", value);
    }

    @Test
    void testNullCoalescing_precedenceVerification() {
        // This test distinguishes the two possible parse trees:
        // If ?? binds looser than +: 5 ?? 1 + 2 = 5 ?? (3) = 5
        // If ?? binds tighter than +: 5 ?? 1 + 2 = (5) + 2 = 7
        Mapper mapper = new Mapper("5 ?? 1 + 2");
        String value = mapper.transform("{}").replaceAll("\"", "");
        assertEquals("5", value);
    }

    @Test
    void testNullCoalescing_numberPreserved() {
        Mapper mapper = new Mapper("42 ?? 0");
        String value = mapper.transform("{}").replaceAll("\"", "");
        assertEquals("42", value);
    }

    @Test
    void testNullCoalescing_falsePreserved() {
        // false is not null, so it should be preserved
        Mapper mapper = new Mapper("false ?? true");
        String value = mapper.transform("{}").replaceAll("\"", "");
        assertEquals("false", value);
    }

    @Test
    void testOptionalChaining_nullObject() {
        Mapper mapper = new Mapper("null?.field");
        String value = mapper.transform("{}");
        assertEquals("null", value);
    }

    @Test
    void testOptionalChaining_nonNullObject() {
        Mapper mapper = new Mapper("{a: {b: 'c'}}.a?.b");
        String value = mapper.transform("{}").replaceAll("\"", "");
        assertEquals("c", value);
    }

    @Test
    void testOptionalChaining_chained() {
        Mapper mapper = new Mapper("null?.a?.b");
        String value = mapper.transform("{}");
        assertEquals("null", value);
    }

    @Test
    void testOptionalChaining_nullNestedField() {
        Mapper mapper = new Mapper("{a: null}.a?.b");
        String value = mapper.transform("{}");
        assertEquals("null", value);
    }

    @Test
    void testOptionalChaining_withPayload() {
        Mapper mapper = new Mapper("payload.order?.customer");
        String value = mapper.transform(new DefaultDocument<>("{\"order\": null}", MediaTypes.APPLICATION_JSON))
                .getContent();
        assertEquals("null", value);
    }

    @Test
    void testOptionalChaining_withPayloadNonNull() {
        Mapper mapper = new Mapper("payload.order?.name");
        String value = mapper.transform(new DefaultDocument<>("{\"order\": {\"name\": \"test\"}}", MediaTypes.APPLICATION_JSON))
                .getContent().replaceAll("\"", "");
        assertEquals("test", value);
    }

    @Test
    void testOptionalChaining_indexAccess() {
        Mapper mapper = new Mapper("null?[0]");
        String value = mapper.transform("{}");
        assertEquals("null", value);
    }

    @Test
    void testOptionalChaining_indexAccessNonNull() {
        Mapper mapper = new Mapper("[1, 2, 3]?[1]");
        String value = mapper.transform("{}").replaceAll("\"", "");
        assertEquals("2", value);
    }

    @Test
    void testCombination_optionalChainingWithNullCoalescing() {
        Mapper mapper = new Mapper("payload.address?.city ?? 'Unknown'");
        String value = mapper.transform(new DefaultDocument<>("{\"address\": null}", MediaTypes.APPLICATION_JSON))
                .getContent().replaceAll("\"", "");
        assertEquals("Unknown", value);
    }

    @Test
    void testCombination_optionalChainingWithNullCoalescing_nonNull() {
        Mapper mapper = new Mapper("payload.address?.city ?? 'Unknown'");
        String value = mapper.transform(new DefaultDocument<>("{\"address\": {\"city\": \"NYC\"}}", MediaTypes.APPLICATION_JSON))
                .getContent().replaceAll("\"", "");
        assertEquals("NYC", value);
    }

    // --- Additional edge case tests ---

    @Test
    void testNullCoalescing_emptyStringPreserved() {
        // Empty string is not null
        Mapper mapper = new Mapper("'' ?? 'default'");
        String value = mapper.transform("{}").replaceAll("\"", "");
        assertEquals("", value);
    }

    @Test
    void testNullCoalescing_zeroPreserved() {
        // 0 is not null
        Mapper mapper = new Mapper("0 ?? 42");
        String value = mapper.transform("{}").replaceAll("\"", "");
        assertEquals("0", value);
    }

    @Test
    void testNullCoalescing_emptyArrayPreserved() {
        Mapper mapper = new Mapper("[] ?? [1]");
        String value = mapper.transform("{}");
        assertEquals("[]", value);
    }

    @Test
    void testNullCoalescing_emptyObjectPreserved() {
        Mapper mapper = new Mapper("{} ?? {a: 1}");
        String value = mapper.transform("{}");
        assertEquals("{}", value);
    }

    @Test
    void testNullCoalescing_rhsNotEvaluatedWhenLhsNonNull() {
        // If LHS is non-null, RHS should not be evaluated (short-circuit)
        // error would throw if evaluated
        Mapper mapper = new Mapper("'value' ?? error 'should not reach'");
        String value = mapper.transform("{}").replaceAll("\"", "");
        assertEquals("value", value);
    }

    @Test
    void testNullCoalescing_doesNotCatchErrors() {
        // Unlike 'default', ?? should NOT catch errors - only handle null
        assertThrows(IllegalArgumentException.class, () -> {
            Mapper mapper = new Mapper("error 'fail' ?? 'fallback'");
            mapper.transform("{}");
        });
    }

    @Test
    void testNullCoalescing_missingFieldThrows() {
        // ?? does NOT catch missing field errors (unlike 'default')
        assertThrows(IllegalArgumentException.class, () -> {
            Mapper mapper = new Mapper("payload.nonexistent ?? 'fallback'");
            mapper.transform(new DefaultDocument<>("{}", MediaTypes.APPLICATION_JSON));
        });
    }

    @Test
    void testOptionalChaining_deepChainWithNullInMiddle() {
        Mapper mapper = new Mapper("payload.a?.b?.c?.d");
        String value = mapper.transform(new DefaultDocument<>("{\"a\": {\"b\": null}}", MediaTypes.APPLICATION_JSON))
                .getContent();
        assertEquals("null", value);
    }

    @Test
    void testOptionalChaining_nonObjectThrows() {
        // ?. on a non-null, non-object value should still throw
        assertThrows(IllegalArgumentException.class, () -> {
            Mapper mapper = new Mapper("'string'?.field");
            mapper.transform("{}");
        });
    }

    @Test
    void testOptionalChaining_indexOnObjectWithStringKey() {
        Mapper mapper = new Mapper("null?['key']");
        String value = mapper.transform("{}");
        assertEquals("null", value);
    }

    @Test
    void testOptionalChaining_indexOnNonNullObject() {
        Mapper mapper = new Mapper("{a: 1}?['a']");
        String value = mapper.transform("{}").replaceAll("\"", "");
        assertEquals("1", value);
    }

    @Test
    void testCombination_complexExpression() {
        // Realistic scenario: deeply nested optional access with fallback
        Mapper mapper = new Mapper("payload.user?.address?.zip ?? payload.user?.defaultZip ?? '00000'");
        String value = mapper.transform(new DefaultDocument<>("{\"user\": {\"address\": null, \"defaultZip\": null}}", MediaTypes.APPLICATION_JSON))
                .getContent().replaceAll("\"", "");
        assertEquals("00000", value);
    }

    @Test
    void testCombination_optionalChainingInObject() {
        Mapper mapper = new Mapper("{result: payload.data?.value ?? 'none'}");
        String value = mapper.transform(new DefaultDocument<>("{\"data\": null}", MediaTypes.APPLICATION_JSON))
                .getContent();
        assertEquals("{\"result\":\"none\"}", value.replaceAll("\\s", ""));
    }

    @Test
    void testNullCoalescing_withConditional() {
        Mapper mapper = new Mapper("if (payload.x ?? 0) > 0 then 'positive' else 'non-positive'");
        String value = mapper.transform(new DefaultDocument<>("{\"x\": null}", MediaTypes.APPLICATION_JSON))
                .getContent().replaceAll("\"", "");
        assertEquals("non-positive", value);
    }

    @Test
    void testNullCoalescing_withConditional_nonNull() {
        Mapper mapper = new Mapper("if (payload.x ?? 0) > 0 then 'positive' else 'non-positive'");
        String value = mapper.transform(new DefaultDocument<>("{\"x\": 5}", MediaTypes.APPLICATION_JSON))
                .getContent().replaceAll("\"", "");
        assertEquals("positive", value);
    }
}
