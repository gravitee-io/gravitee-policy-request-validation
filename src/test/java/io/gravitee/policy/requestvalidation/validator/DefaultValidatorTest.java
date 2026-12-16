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

import io.gravitee.policy.requestvalidation.Constraint;
import io.gravitee.policy.requestvalidation.ConstraintType;
import io.gravitee.policy.requestvalidation.ConstraintValidator;
import io.gravitee.policy.requestvalidation.ConstraintViolation;
import org.junit.jupiter.api.Test;

class DefaultValidatorTest {

    @Test
    void shouldReturnNoViolation_whenInputIsValid() {
        ConstraintViolation violation = new DefaultValidator().validate("test", constraint(ConstraintType.PATTERN, null, "^test$"));

        assertThat(violation).isNull();
    }

    @Test
    void shouldReportViolation_whenInputIsInvalid() {
        ConstraintViolation violation = new DefaultValidator().validate("other", constraint(ConstraintType.PATTERN, null, "^test$"));

        assertThat(violation).isNotNull();
        assertThat(violation.getMessage()).isEqualTo("'other' is not valid (pattern: '^test$')");
    }

    @Test
    void shouldReportViolation_whenValidatorThrows() {
        DefaultValidator validator = new DefaultValidator() {
            @Override
            protected ConstraintValidator<String> createConstraintValidator(Constraint constraint) {
                return new ThrowingConstraintValidator(new IllegalStateException("boom"));
            }
        };

        ConstraintViolation violation = validator.validate("test", constraint(ConstraintType.PATTERN, null, "^test$"));

        assertThat(violation).isNotNull();
        assertThat(violation.getMessage()).isEqualTo("'test' is not valid (pattern: '^test$')");
    }

    @Test
    void shouldReportViolation_whenValidatorOverflowsStack() {
        DefaultValidator validator = new DefaultValidator() {
            @Override
            protected ConstraintValidator<String> createConstraintValidator(Constraint constraint) {
                return new ThrowingConstraintValidator(new StackOverflowError());
            }
        };

        ConstraintViolation violation = validator.validate("test", constraint(ConstraintType.PATTERN, null, "^test$"));

        assertThat(violation).isNotNull();
    }

    @Test
    void shouldReportViolation_whenPatternOverflowsStackOnLongInput() throws InterruptedException {
        // The input matches the pattern: only the stack overflow can reject it.
        String longInput = "ab".repeat(50_000);

        ConstraintViolation violation = SmallStack.call(() ->
            new DefaultValidator().validate(longInput, constraint(ConstraintType.PATTERN, null, "^(a|b)*$"))
        );

        assertThat(violation).isNotNull();
    }

    @Test
    void shouldReportViolation_whenCustomMessageHasInvalidFormat() {
        ConstraintViolation violation = new DefaultValidator().validate(
            "other",
            constraint(ConstraintType.PATTERN, "must be 100% test", "^test$")
        );

        assertThat(violation).isNotNull();
        assertThat(violation.getMessage()).isEqualTo("'other' is not valid (pattern: '^test$')");
    }

    @Test
    void shouldKeepCustomMessage_whenItIsValid() {
        ConstraintViolation violation = new DefaultValidator().validate(
            "other",
            constraint(ConstraintType.PATTERN, "%s does not match %s", "^test$")
        );

        assertThat(violation).isNotNull();
        assertThat(violation.getMessage()).isEqualTo("other does not match ^test$");
    }

    private static Constraint constraint(ConstraintType type, String message, String... parameters) {
        Constraint constraint = new Constraint();
        constraint.setType(type);
        constraint.setMessage(message);
        constraint.setParameters(parameters);
        return constraint;
    }

    private static class ThrowingConstraintValidator extends PatternConstraintValidator {

        private final Throwable throwable;

        ThrowingConstraintValidator(Throwable throwable) {
            this.throwable = throwable;
        }

        @Override
        public boolean isValid(String value) {
            if (throwable instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw (Error) throwable;
        }
    }
}
