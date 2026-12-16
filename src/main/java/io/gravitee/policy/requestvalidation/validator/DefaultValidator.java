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

import io.gravitee.policy.requestvalidation.Constraint;
import io.gravitee.policy.requestvalidation.ConstraintValidator;
import io.gravitee.policy.requestvalidation.ConstraintViolation;
import io.gravitee.policy.requestvalidation.Validator;
import java.util.Arrays;
import java.util.IllegalFormatException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author David BRASSELY (david.brassely at graviteesource.com)
 * @author GraviteeSource Team
 */
public class DefaultValidator implements Validator {

    private static final Logger LOGGER = LoggerFactory.getLogger(DefaultValidator.class);

    private static final RateLimitedLogger VALIDATION_ERROR_LOGGER = new RateLimitedLogger(LOGGER);

    private static final RateLimitedLogger INVALID_MESSAGE_LOGGER = new RateLimitedLogger(LOGGER);

    private static final String FALLBACK_MESSAGE_TEMPLATE = "'%s' is not valid";

    @Override
    public ConstraintViolation validate(String input, Constraint constraint) {
        ConstraintValidator<String> constraintValidator = null;
        boolean valid;
        try {
            constraintValidator = createConstraintValidator(constraint);
            constraintValidator.initialize(constraint.getParameters());
            valid = constraintValidator.isValid(input);
        } catch (Exception | StackOverflowError e) {
            // A validation error must never let the input through: it is reported as a violation.
            VALIDATION_ERROR_LOGGER.warn(
                constraint.getType() + " " + Arrays.toString(constraint.getParameters()),
                "Unable to validate the input against the {} constraint, the input is rejected: {}",
                constraint.getType(),
                RateLimitedLogger.sanitize(e)
            );
            LOGGER.debug("Validation error for the {} constraint", constraint.getType(), e);
            valid = false;
        }

        if (valid) {
            return null;
        }

        ConstraintViolation violation = new ConstraintViolation();
        violation.setMessage(buildMessage(input, constraint, constraintValidator));
        return violation;
    }

    @SuppressWarnings("unchecked")
    protected ConstraintValidator<String> createConstraintValidator(Constraint constraint) throws ReflectiveOperationException {
        return constraint.getType().validator().getDeclaredConstructor().newInstance();
    }

    private String buildMessage(String input, Constraint constraint, ConstraintValidator<String> constraintValidator) {
        String[] parameters = (constraint.getParameters() != null) ? constraint.getParameters() : new String[0];
        Object[] inputs = new Object[parameters.length + 1];
        inputs[0] = input;
        System.arraycopy(parameters, 0, inputs, 1, parameters.length);

        String customMessage = constraint.getMessage();
        if (customMessage != null && !customMessage.isEmpty()) {
            try {
                return String.format(customMessage, inputs);
            } catch (IllegalFormatException e) {
                INVALID_MESSAGE_LOGGER.warn(
                    constraint.getType() + " " + customMessage,
                    "The custom message of the {} constraint is not a valid format, the default message is used instead: {}",
                    constraint.getType(),
                    RateLimitedLogger.sanitize(e)
                );
            }
        }

        String template = constraintValidator != null ? constraintValidator.getMessageTemplate() : null;
        if (template != null) {
            try {
                return String.format(template, inputs);
            } catch (IllegalFormatException e) {
                LOGGER.debug("Unable to format the default message of the {} constraint", constraint.getType(), e);
            }
        }

        return (customMessage != null && !customMessage.isEmpty()) ? customMessage : String.format(FALLBACK_MESSAGE_TEMPLATE, input);
    }
}
