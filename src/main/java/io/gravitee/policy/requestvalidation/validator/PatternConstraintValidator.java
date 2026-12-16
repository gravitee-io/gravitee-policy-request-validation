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

import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author David BRASSELY (david.brassely at graviteesource.com)
 * @author GraviteeSource Team
 */
public class PatternConstraintValidator extends StringConstraintValidator {

    private static final Logger LOGGER = LoggerFactory.getLogger(PatternConstraintValidator.class);

    private static final RateLimitedLogger INVALID_PATTERN_LOGGER = new RateLimitedLogger(LOGGER);

    private static final RateLimitedLogger TOO_LONG_INPUT_LOGGER = new RateLimitedLogger(LOGGER);

    private boolean init = false;

    private Pattern pattern;

    @Override
    public void initialize(String... parameters) {
        try {
            if (parameters != null && parameters.length > 0) {
                pattern = Pattern.compile(parameters[0]);
                init = true;
            }
        } catch (Exception e) {
            String parameter = RateLimitedLogger.sanitize(parameters[0]);
            INVALID_PATTERN_LOGGER.warn(
                parameters[0],
                "Invalid pattern '{}' for the PATTERN constraint, every input is rejected: {}",
                parameter,
                RateLimitedLogger.sanitize(e.getMessage())
            );
        }
    }

    @Override
    public boolean isValid(String value) {
        if (value == null) {
            return false;
        }
        if (!init) {
            return false;
        }
        try {
            return pattern.matcher(value).find();
        } catch (StackOverflowError e) {
            String patternToLog = RateLimitedLogger.sanitize(pattern.pattern());
            TOO_LONG_INPUT_LOGGER.warn(
                pattern.pattern(),
                "An input of {} characters is too long to be matched against the pattern '{}', it is rejected",
                value.length(),
                patternToLog
            );
            return false;
        }
    }

    @Override
    public String getMessageTemplate() {
        return "'%s' is not valid (pattern: '%s')";
    }
}
