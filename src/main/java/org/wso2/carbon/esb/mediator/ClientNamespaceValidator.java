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

import java.util.regex.Pattern;

/** Faults the flow unless clientNamespace looks like host/path, e.g. usconfigr57.dayforcehcm.com/Api/ddn. */
public class ClientNamespaceValidator extends AbstractMediator {

    // Host without port or userinfo, then path segments where a dot may only sit between other characters.
    private static final Pattern CLIENT_NAMESPACE =
            Pattern.compile("[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*(/[A-Za-z0-9_-]+(\\.[A-Za-z0-9_-]+)*)+");

    @Override
    public boolean mediate(MessageContext synCtx) {
        Object clientNamespace = synCtx.getProperty("uri.var.clientNamespace");
        if (clientNamespace == null || !CLIENT_NAMESPACE.matcher(clientNamespace.toString()).matches()) {
            handleException("Invalid clientNamespace: expected a value like <host>/Api/<client>", synCtx);
        }
        return true;
    }
}
