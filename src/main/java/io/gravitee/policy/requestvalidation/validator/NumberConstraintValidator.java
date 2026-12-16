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

/**
 * @author David BRASSELY (david.brassely at graviteesource.com)
 * @author GraviteeSource Team
 */
public abstract class NumberConstraintValidator extends StringConstraintValidator {

    private static final int MAX_NUMBER_LENGTH = 1000;

    @Override
    public boolean isValid(String value) {
        try {
            return isValid(toNumber(value));
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /**
     * Parses a decimal number, as {@link BigDecimal} does: an optional sign, digits with an optional fraction, and an
     * optional exponent ({@code 10}, {@code -10.5}, {@code +10}, {@code .5}, {@code 5.}, {@code 1e3}). NaN, Infinity, float
     * suffixes, hex floats, surrounding whitespace, non-ASCII digits and values longer than 1000 characters are rejected.
     */
    static BigDecimal toNumber(String value) {
        if (value == null || value.length() > MAX_NUMBER_LENGTH || !isAscii(value)) {
            throw new NumberFormatException("Not a decimal number of at most " + MAX_NUMBER_LENGTH + " ASCII characters");
        }
        return new BigDecimal(value);
    }

    abstract boolean isValid(BigDecimal value);

    private static boolean isAscii(String value) {
        for (int i = 0; i < value.length(); i++) {
            if (value.charAt(i) > 127) {
                return false;
            }
        }
        return true;
    }
}
