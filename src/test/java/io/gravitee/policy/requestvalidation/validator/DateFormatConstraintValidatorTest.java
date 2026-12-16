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

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class DateFormatConstraintValidatorTest {

    @Test
    void shouldNotValidate_nullValue() {
        DateFormatConstraintValidator validator = new DateFormatConstraintValidator();
        validator.initialize("dd/MM/yyyy");
        boolean valid = validator.isValid(null);
        assertThat(valid).isFalse();
    }

    @Test
    void shouldNotValidate_doesNotRespectPattern() {
        DateFormatConstraintValidator validator = new DateFormatConstraintValidator();
        validator.initialize("dd/MM/yyyy");
        boolean valid = validator.isValid("31/20/19991");
        assertThat(valid).isFalse();
    }

    @Test
    void shouldValidate_simpleFormat() {
        DateFormatConstraintValidator validator = new DateFormatConstraintValidator();
        validator.initialize("dd/MM/yyyy");
        boolean valid = validator.isValid("29/02/2012");
        assertThat(valid).isTrue();
    }

    @Test
    void shouldValidate_complexFormat() {
        DateFormatConstraintValidator validator = new DateFormatConstraintValidator();
        validator.initialize("yyyy-MM-dd'T'HH:mm:ss.SSSZ");
        boolean valid = validator.isValid("2001-07-04T12:08:56.235-0700");
        assertThat(valid).isTrue();
    }

    @Test
    void shouldReject_whenValueHasTrailingText() {
        DateFormatConstraintValidator validator = new DateFormatConstraintValidator();
        validator.initialize("yyyy-MM-dd");
        assertThat(validator.isValid("2026-12-07x")).isFalse();
        assertThat(validator.isValid("2026-12-07T10:00:00Z")).isFalse();
    }

    @Test
    void shouldValidate_exactDate() {
        DateFormatConstraintValidator validator = new DateFormatConstraintValidator();
        validator.initialize("yyyy-MM-dd");
        assertThat(validator.isValid("2026-12-07")).isTrue();
    }

    @Test
    void shouldNotValidate_invalidFormat() {
        DateFormatConstraintValidator validator = new DateFormatConstraintValidator();
        validator.initialize("invalid-format-q");
        assertThat(validator.isValid("2026-12-07")).isFalse();
    }
}
