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

import java.math.BigDecimal;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * @author David BRASSELY (david.brassely at graviteesource.com)
 * @author GraviteeSource Team
 */
public class MaxConstraintValidator extends NumberConstraintValidator {

    private static final Logger LOGGER = LoggerFactory.getLogger(MaxConstraintValidator.class);

    private static final RateLimitedLogger INVALID_BOUND_LOGGER = new RateLimitedLogger(LOGGER);

    private BigDecimal max;

    private boolean init = false;

    @Override
    public void initialize(String... parameters) {
        try {
            if (parameters != null && parameters.length > 0) {
                max = toNumber(parameters[0]);
                init = true;
            }
        } catch (Exception e) {
            String parameter = RateLimitedLogger.sanitize(parameters[0]);
            INVALID_BOUND_LOGGER.warn(
                parameters[0],
                "Invalid bound '{}' for the MAX constraint, every input is rejected: {}",
                parameter,
                RateLimitedLogger.sanitize(e.getMessage())
            );
        }
    }

    @Override
    boolean isValid(BigDecimal value) {
        return init && value.compareTo(max) <= 0;
    }

    @Override
    public String getMessageTemplate() {
        return "'%s' must be lower or equals to '%s'";
    }
}
