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
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.LongAdder;
import java.util.function.LongSupplier;
import java.util.regex.Pattern;
import org.slf4j.Logger;

/**
 * Logs a warning at most once per interval and per key, so that a message triggered by each request cannot flood the logs,
 * while a frequent message cannot hide a different one. The number of messages skipped for a key since its last logged
 * message is appended to the next one. Keys are kept in a bounded table, which is emptied when it is full.
 *
 * @author GraviteeSource Team
 */
final class RateLimitedLogger {

    static final long DEFAULT_INTERVAL_NANOS = TimeUnit.MINUTES.toNanos(1);
    static final int DEFAULT_MAX_KEYS = 1_000;

    private static final int MAX_LOGGED_VALUE_LENGTH = 100;
    private static final Pattern CONTROL_CHARACTERS = Pattern.compile("\\p{Cntrl}");

    private final Logger logger;
    private final long intervalNanos;
    private final int maxKeys;
    private final LongSupplier nanoClock;
    private final ConcurrentMap<String, Limit> limits = new ConcurrentHashMap<>();

    RateLimitedLogger(Logger logger) {
        this(logger, DEFAULT_INTERVAL_NANOS, DEFAULT_MAX_KEYS, System::nanoTime);
    }

    RateLimitedLogger(Logger logger, long intervalNanos, int maxKeys, LongSupplier nanoClock) {
        this.logger = logger;
        this.intervalNanos = intervalNanos;
        this.maxKeys = maxKeys;
        this.nanoClock = nanoClock;
    }

    /**
     * @param rawKey the values that identify the message, before {@link #sanitize(Object)}: two keys that only differ after
     *               the truncation done by {@link #sanitize(Object)} must not share a limit.
     */
    void warn(String rawKey, String format, Object... arguments) {
        long now = nanoClock.getAsLong();
        String key = limitKey(rawKey);
        Limit limit = limits.get(key);
        if (limit == null) {
            if (limits.size() >= maxKeys) {
                limits.clear();
            }
            limit = limits.computeIfAbsent(key, k -> new Limit(now));
        }

        long next = limit.nextLogTime.get();
        if (now - next < 0 || !limit.nextLogTime.compareAndSet(next, now + intervalNanos)) {
            limit.skipped.increment();
            return;
        }

        long skippedCount = limit.skipped.sumThenReset();
        if (skippedCount == 0) {
            logger.warn(format, arguments);
        } else {
            Object[] withCount = Arrays.copyOf(arguments, arguments.length + 1);
            withCount[arguments.length] = skippedCount;
            logger.warn(format + " ({} similar messages skipped)", withCount);
        }
    }

    /**
     * Bounds the memory a key holds, while keeping distinct the keys that share a long prefix.
     */
    static String limitKey(String rawKey) {
        if (rawKey == null) {
            return "null";
        }
        if (rawKey.length() <= MAX_LOGGED_VALUE_LENGTH) {
            return rawKey;
        }
        return rawKey.substring(0, MAX_LOGGED_VALUE_LENGTH) + "#" + rawKey.length() + "#" + rawKey.hashCode();
    }

    /**
     * Makes a value safe to log: it is truncated, and control characters are replaced so that it cannot forge log lines.
     */
    static String sanitize(Object value) {
        if (value == null) {
            return "null";
        }
        String text = value.toString();
        boolean truncated = text.length() > MAX_LOGGED_VALUE_LENGTH;
        if (truncated) {
            text = text.substring(0, MAX_LOGGED_VALUE_LENGTH);
        }
        text = CONTROL_CHARACTERS.matcher(text).replaceAll(" ");
        return truncated ? text + "..." : text;
    }

    private static final class Limit {

        private final AtomicLong nextLogTime;
        private final LongAdder skipped = new LongAdder();

        private Limit(long now) {
            this.nextLogTime = new AtomicLong(now);
        }
    }
}
