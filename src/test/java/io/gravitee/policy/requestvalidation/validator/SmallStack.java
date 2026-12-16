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

import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

/**
 * Runs a call on a thread with a small stack, so that a deep regex recursion overflows it whatever the JVM's default stack size.
 */
final class SmallStack {

    private static final long STACK_SIZE = 256 * 1024;

    private SmallStack() {}

    static <T> T call(Supplier<T> supplier) throws InterruptedException {
        AtomicReference<T> result = new AtomicReference<>();
        AtomicReference<Throwable> failure = new AtomicReference<>();
        Thread thread = new Thread(
            null,
            () -> {
                try {
                    result.set(supplier.get());
                } catch (Throwable t) {
                    failure.set(t);
                }
            },
            "small-stack",
            STACK_SIZE
        );
        thread.start();
        thread.join();
        if (failure.get() != null) {
            throw new AssertionError("The call failed on the small stack", failure.get());
        }
        return result.get();
    }
}
