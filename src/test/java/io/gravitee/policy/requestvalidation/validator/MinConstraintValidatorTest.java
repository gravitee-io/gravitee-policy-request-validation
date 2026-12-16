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

class MinConstraintValidatorTest {

    @Test
    void shouldNotValidate_invalidValue() {
        MinConstraintValidator validator = new MinConstraintValidator();
        validator.initialize("123");

        boolean valid = validator.isValid("12.d34");
        assertThat(valid).isFalse();
    }

    @Test
    void shouldNotValidate_invalidMaxValue() {
        MinConstraintValidator validator = new MinConstraintValidator();
        validator.initialize("123.invalid");

        boolean valid = validator.isValid("12.34");
        assertThat(valid).isFalse();
    }

    @Test
    void shouldNotValidate() {
        MinConstraintValidator validator = new MinConstraintValidator();
        validator.initialize("123");

        boolean valid = validator.isValid("12.34");
        assertThat(valid).isFalse();
    }

    @Test
    void shouldValidate() {
        MinConstraintValidator validator = new MinConstraintValidator();
        validator.initialize("123");

        boolean valid = validator.isValid("1243");
        assertThat(valid).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = { "NaN", "Infinity", "-Infinity", "10f", "10d", "0x1p3", " 10", "10 ", "" })
    void shouldNotValidate_nonDecimalNumber(String value) {
        MinConstraintValidator validator = new MinConstraintValidator();
        validator.initialize("-10");

        assertThat(validator.isValid(value)).isFalse();
    }

    @Test
    void shouldNotValidate_whenFractionCrossesBound() {
        MinConstraintValidator validator = new MinConstraintValidator();
        validator.initialize("-10");

        assertThat(validator.isValid("-10.5")).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = { "-10", "-10.0", "-9.5" })
    void shouldValidate_valueWithinBound(String value) {
        MinConstraintValidator validator = new MinConstraintValidator();
        validator.initialize("-10");

        assertThat(validator.isValid(value)).isTrue();
    }

    @Test
    void shouldValidate_numberOfMaximumLength() {
        MinConstraintValidator validator = new MinConstraintValidator();
        validator.initialize("0");

        assertThat(validator.isValid("1" + "0".repeat(999))).isTrue();
    }

    @Test
    void shouldNotValidate_numberLongerThanMaximumLength() {
        MinConstraintValidator validator = new MinConstraintValidator();
        validator.initialize("0");

        assertThat(validator.isValid("1" + "0".repeat(1000))).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = { "\uFF11\uFF10", "\u0661\u0660" })
    void shouldNotValidate_nonAsciiDigits(String value) {
        MinConstraintValidator validator = new MinConstraintValidator();
        validator.initialize("0");

        assertThat(validator.isValid(value)).isFalse();
    }

    @Test
    void shouldCompareWithDecimalBound() {
        MinConstraintValidator validator = new MinConstraintValidator();
        validator.initialize("10.5");

        assertThat(validator.isValid("10.6")).isTrue();
        assertThat(validator.isValid("10.4")).isFalse();
        assertThat(validator.isValid("10.5")).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = { "\uFF11\uFF10", "10 ", "NaN" })
    void shouldNotValidate_invalidBound(String bound) {
        MinConstraintValidator validator = new MinConstraintValidator();
        validator.initialize(bound);

        assertThat(validator.isValid("10")).isFalse();
    }

    @ParameterizedTest
    @ValueSource(strings = { "+10", "10.", "1e1", "1E1", "100e-1", ".10e2" })
    void shouldValidate_otherDecimalNotations(String value) {
        MinConstraintValidator validator = new MinConstraintValidator();
        validator.initialize("10");

        assertThat(validator.isValid(value)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = { "1e999999999", "-1e999999999", "1e-999999999" })
    void shouldCompareQuickly_extremeExponents(String value) {
        MinConstraintValidator validator = new MinConstraintValidator();
        validator.initialize("10");

        assertTimeoutPreemptively(Duration.ofSeconds(1), () -> validator.isValid(value));
    }

    @ParameterizedTest
    @ValueSource(strings = { "1e2147483649", "e1", "1e", "--1", "1.2.3" })
    void shouldNotValidate_malformedDecimal(String value) {
        MinConstraintValidator validator = new MinConstraintValidator();
        validator.initialize("10");

        assertThat(validator.isValid(value)).isFalse();
    }

    @Test
    void shouldNotValidate_boundLongerThanMaximumLength() {
        MinConstraintValidator validator = new MinConstraintValidator();
        validator.initialize("1" + "0".repeat(1000));

        assertThat(validator.isValid("10")).isFalse();
    }

    @Test
    void shouldCompareQuickly_longNumberWithExtremeExponent() {
        MinConstraintValidator validator = new MinConstraintValidator();
        validator.initialize("10");

        assertTimeoutPreemptively(Duration.ofSeconds(1), () -> validator.isValid("1" + "0".repeat(988) + "e-999999999"));
    }
}
