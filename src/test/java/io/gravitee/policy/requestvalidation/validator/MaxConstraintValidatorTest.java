/*
 * Copyright © 2015 The Gravitee team (http://gravitee.io)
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
package io.gravitee.policy.requestvalidation.validator;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class MaxConstraintValidatorTest {

    @Test
    void shouldNotValidate_invalidValue() {
        MaxConstraintValidator validator = new MaxConstraintValidator();
        validator.initialize("123");

        boolean valid = validator.isValid("12.d34");
        assertThat(valid).isFalse();
    }

    @Test
    void shouldNotValidate_invalidMaxValue() {
        MaxConstraintValidator validator = new MaxConstraintValidator();
        validator.initialize("123.invalid");

        boolean valid = validator.isValid("12.34");
        assertThat(valid).isFalse();
    }

    @Test
    void shouldValidate() {
        MaxConstraintValidator validator = new MaxConstraintValidator();
        validator.initialize("123");

        boolean valid = validator.isValid("12.34");
        assertThat(valid).isTrue();
    }

    @Test
    void shouldNotValidate() {
        MaxConstraintValidator validator = new MaxConstraintValidator();
        validator.initialize("123");

        boolean valid = validator.isValid("1243");
        assertThat(valid).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = { "NaN", "Infinity", "-Infinity", "10f", "10d", "0x1p3", " 10", "10 ", "" })
    void shouldNotValidate_nonDecimalNumber(String value) {
        MaxConstraintValidator validator = new MaxConstraintValidator();
        validator.initialize("10");

        assertThat(validator.isValid(value)).isFalse();
    }

    @Test
    void shouldNotValidate_whenFractionCrossesBound() {
        MaxConstraintValidator validator = new MaxConstraintValidator();
        validator.initialize("10");

        assertThat(validator.isValid("10.9")).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = { "10", "10.0", "9.99" })
    void shouldValidate_valueWithinBound(String value) {
        MaxConstraintValidator validator = new MaxConstraintValidator();
        validator.initialize("10");

        assertThat(validator.isValid(value)).isTrue();
    }

    @Test
    void shouldValidate_numberOfMaximumLength() {
        MaxConstraintValidator validator = new MaxConstraintValidator();
        validator.initialize("0");

        assertThat(validator.isValid("-" + "1".repeat(999))).isTrue();
    }

    @Test
    void shouldNotValidate_numberLongerThanMaximumLength() {
        MaxConstraintValidator validator = new MaxConstraintValidator();
        validator.initialize("0");

        assertThat(validator.isValid("-" + "1".repeat(1000))).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = { "\uFF11\uFF10", "\u0661\u0660" })
    void shouldNotValidate_nonAsciiDigits(String value) {
        MaxConstraintValidator validator = new MaxConstraintValidator();
        validator.initialize("100");

        assertThat(validator.isValid(value)).isFalse();
    }

    @Test
    void shouldCompareWithDecimalBound() {
        MaxConstraintValidator validator = new MaxConstraintValidator();
        validator.initialize("10.5");

        assertThat(validator.isValid("10.4")).isTrue();
        assertThat(validator.isValid("10.6")).isFalse();
        assertThat(validator.isValid("10.5")).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = { "\uFF11\uFF10", "10 ", "NaN" })
    void shouldNotValidate_invalidBound(String bound) {
        MaxConstraintValidator validator = new MaxConstraintValidator();
        validator.initialize(bound);

        assertThat(validator.isValid("10")).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = { "+10", "10.", "1e1", "1E1", "100e-1", ".10e2" })
    void shouldValidate_otherDecimalNotations(String value) {
        MaxConstraintValidator validator = new MaxConstraintValidator();
        validator.initialize("10");

        assertThat(validator.isValid(value)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = { "1e999999999", "-1e999999999", "1e-999999999" })
    void shouldCompareQuickly_extremeExponents(String value) {
        MaxConstraintValidator validator = new MaxConstraintValidator();
        validator.initialize("10");

        assertTimeoutPreemptively(Duration.ofSeconds(1), () -> validator.isValid(value));
    }

    @ParameterizedTest
    @ValueSource(strings = { "1e2147483649", "e1", "1e", "--1", "1.2.3" })
    void shouldNotValidate_malformedDecimal(String value) {
        MaxConstraintValidator validator = new MaxConstraintValidator();
        validator.initialize("10");

        assertThat(validator.isValid(value)).isFalse();
    }

    @Test
    void shouldNotValidate_boundLongerThanMaximumLength() {
        MaxConstraintValidator validator = new MaxConstraintValidator();
        validator.initialize("1" + "0".repeat(1000));

        assertThat(validator.isValid("10")).isFalse();
    }

    @Test
    void shouldCompareQuickly_longNumberWithExtremeExponent() {
        MaxConstraintValidator validator = new MaxConstraintValidator();
        validator.initialize("10");

        assertTimeoutPreemptively(Duration.ofSeconds(1), () -> validator.isValid("1" + "0".repeat(988) + "e-999999999"));
    }
}
