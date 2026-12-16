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
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;

class RateLimitedLoggerTest {

    private static final long INTERVAL = 1_000;

    private final Logger logger = mock(Logger.class);
    private final AtomicLong clock = new AtomicLong(42);
    private final RateLimitedLogger rateLimitedLogger = new RateLimitedLogger(logger, INTERVAL, 2, clock::get);

    @Test
    void shouldLogFirstMessage() {
        rateLimitedLogger.warn("key", "message {}", "a");

        verify(logger).warn("message {}", new Object[] { "a" });
        verifyNoMoreInteractions(logger);
    }

    @Test
    void shouldSkipMessages_withinInterval() {
        rateLimitedLogger.warn("key", "message {}", "a");
        clock.addAndGet(INTERVAL - 1);
        rateLimitedLogger.warn("key", "message {}", "b");
        rateLimitedLogger.warn("key", "message {}", "c");

        verify(logger).warn("message {}", new Object[] { "a" });
        verifyNoMoreInteractions(logger);
    }

    @Test
    void shouldLogAgainWithSkippedCount_afterInterval() {
        rateLimitedLogger.warn("key", "message {}", "a");
        rateLimitedLogger.warn("key", "message {}", "b");
        rateLimitedLogger.warn("key", "message {}", "c");
        clock.addAndGet(INTERVAL);
        rateLimitedLogger.warn("key", "message {}", "d");

        verify(logger).warn("message {}", new Object[] { "a" });
        verify(logger).warn("message {} ({} similar messages skipped)", new Object[] { "d", 2L });
        verifyNoMoreInteractions(logger);
    }

    @Test
    void shouldLimitEachKeyIndependently() {
        rateLimitedLogger.warn("key-a", "message {}", "a");
        rateLimitedLogger.warn("key-a", "message {}", "a again");
        rateLimitedLogger.warn("key-b", "message {}", "b");

        verify(logger).warn("message {}", new Object[] { "a" });
        verify(logger).warn("message {}", new Object[] { "b" });
        verifyNoMoreInteractions(logger);
    }

    @Test
    void shouldForgetKeys_whenTableIsFull() {
        rateLimitedLogger.warn("key-a", "message {}", "a");
        rateLimitedLogger.warn("key-b", "message {}", "b");
        rateLimitedLogger.warn("key-c", "message {}", "c");
        rateLimitedLogger.warn("key-a", "message {}", "a again");

        verify(logger).warn("message {}", new Object[] { "a" });
        verify(logger).warn("message {}", new Object[] { "b" });
        verify(logger).warn("message {}", new Object[] { "c" });
        verify(logger).warn("message {}", new Object[] { "a again" });
        verifyNoMoreInteractions(logger);
    }

    @Test
    void shouldLimitIndependently_keysSharingALongPrefix() {
        String prefix = "p".repeat(150);
        rateLimitedLogger.warn(prefix + "a", "message {}", "a");
        rateLimitedLogger.warn(prefix + "b", "message {}", "b");

        verify(logger).warn("message {}", new Object[] { "a" });
        verify(logger).warn("message {}", new Object[] { "b" });
        verifyNoMoreInteractions(logger);
    }

    @Test
    void shouldBoundTheLengthOfLimitKeys() {
        assertThat(RateLimitedLogger.limitKey("k")).isEqualTo("k");
        assertThat(RateLimitedLogger.limitKey(null)).isEqualTo("null");
        assertThat(RateLimitedLogger.limitKey("x".repeat(100_000))).hasSizeLessThan(130);
    }

    @Test
    void shouldReplaceControlCharacters_whenSanitizing() {
        assertThat(RateLimitedLogger.sanitize("a\r\nb\tc")).isEqualTo("a  b c");
    }

    @Test
    void shouldTruncateLongValue_whenSanitizing() {
        assertThat(RateLimitedLogger.sanitize("x".repeat(150))).isEqualTo("x".repeat(100) + "...");
        assertThat(RateLimitedLogger.sanitize("\n".repeat(150))).isEqualTo(" ".repeat(100) + "...");
    }

    @Test
    void shouldSanitizeNull() {
        assertThat(RateLimitedLogger.sanitize(null)).isEqualTo("null");
    }
}
