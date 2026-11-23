/*
 * Copyright (c) 2026, WSO2 LLC. (https://www.wso2.com).
 *
 * WSO2 LLC. licenses this file to you under the Apache License,
 * Version 2.0 (the "License"); you may not use this file except
 * in compliance with the License.
 * You may obtain a copy of the License at
 *
 * http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing,
 * software distributed under the License is distributed on an
 * "AS IS" BASIS, WITHOUT WARRANTIES OR CONDITIONS OF ANY
 * KIND, either express or implied. See the License for the
 * specific language governing permissions and limitations
 * under the License.
 */
package org.wso2.carbon.esb.mediator;

import org.apache.synapse.MessageContext;
import org.apache.synapse.mediators.AbstractMediator;

import java.io.File;
import java.net.URI;
import java.util.regex.Pattern;

/** Faults the flow unless clientNamespace resolves to a registry path under uriPath. */
public class ClientNamespaceValidator extends AbstractMediator {

    @Override
    public boolean mediate(MessageContext synCtx) {
        Object clientNamespace = synCtx.getProperty("uri.var.clientNamespace");
        if (clientNamespace == null || !staysUnderUriPath(clientNamespace.toString())) {
            handleException("Invalid clientNamespace: it resolves to a registry path outside uriPath", synCtx);
        }
        return true;
    }

    private static boolean staysUnderUriPath(String namespace) {
        // The registry read only uses the part before '@', while the write uses the whole value.
        for (String path : new String[] {namespace.split("@", -1)[0], namespace}) {
            String decoded;
            try {
                // Decodes once like the registry does.
                decoded = new File(URI.create("file:///" + path)).getPath();
            } catch (IllegalArgumentException e) {
                return false;
            }
            int depth = 0;
            for (String segment : decoded.split(Pattern.quote(File.separator))) {
                if ("..".equals(segment)) {
                    if (--depth < 0) {
                        return false;
                    }
                } else if (!segment.isEmpty() && !".".equals(segment)) {
                    depth++;
                }
            }
            if (depth == 0) {
                return false;
            }
        }
        return true;
    }
}
