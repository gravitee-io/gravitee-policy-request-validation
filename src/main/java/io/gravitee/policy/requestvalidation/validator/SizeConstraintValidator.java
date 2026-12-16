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

import java.util.Arrays;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author David BRASSELY (david.brassely at graviteesource.com)
 * @author GraviteeSource Team
 */
public class SizeConstraintValidator extends StringConstraintValidator {

    private static final Logger LOGGER = LoggerFactory.getLogger(SizeConstraintValidator.class);

    private static final RateLimitedLogger INVALID_BOUNDS_LOGGER = new RateLimitedLogger(LOGGER);

    private long min;
    private long max;

    private boolean init = false;

    @Override
    public void initialize(String... parameters) {
        try {
            if (parameters != null && parameters.length > 1) {
                min = Long.parseLong(parameters[0]);
                max = Long.parseLong(parameters[1]);
                init = true;
            }
        } catch (Exception e) {
            String bounds = RateLimitedLogger.sanitize(Arrays.toString(parameters));
            INVALID_BOUNDS_LOGGER.warn(
                Arrays.toString(parameters),
                "Invalid bounds {} for the SIZE constraint, every input is rejected: {}",
                bounds,
                RateLimitedLogger.sanitize(e.getMessage())
            );
        }
    }

    @Override
    public boolean isValid(String value) {
        return init && value != null && value.length() >= min && value.length() <= max;
    }

    @Override
    public String getMessageTemplate() {
        return "'%s' length must be higher or equals to '%s' and lower or equals to '%s'";
    }
}
