/*
 * Copyright 2011 the original author or authors.
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *       http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package com.jayway.jsonpath.internal.function.latebinding;

import com.jayway.jsonpath.Configuration;
import com.jayway.jsonpath.internal.Path;

/** Holds the result of a path argument for a single function invocation. */
public class PathLateBindingValue implements ILateBindingValue {
    private final Object result;

    public PathLateBindingValue(final Path path, final Object rootDocument, final Configuration configuration) {
        this.result = path.evaluate(rootDocument, rootDocument, configuration).getValue();
    }

    @Override
    public Object get() {
        return result;
    }
}
