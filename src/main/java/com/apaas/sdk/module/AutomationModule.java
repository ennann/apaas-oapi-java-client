package com.apaas.sdk.module;

import com.apaas.sdk.Client;
import com.apaas.sdk.utils.LoggerLevel;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.RequestBody;

import java.io.IOException;
import java.util.Map;

public class AutomationModule {
    private final Client client;
    public final V1 v1;
    public final V2 v2;

    public AutomationModule(Client client) {
        this.client = client;
        this.v1 = new V1(client);
        this.v2 = new V2(client);
    }

    public class V1 {
        private final Client client;
        public V1(Client client) { this.client = client; }

        public JsonNode execute(String flowApiName, Map<String, Object> operator, Map<String, Object> params) throws IOException {
            String url = Client.BASE_URL + String.format("/api/flow/v1/namespaces/%s/flows/%s/execute", 
                    client.getNamespace(), flowApiName);
            
            client.log(LoggerLevel.INFO, "[automation.v1.execute] Executing flow: " + flowApiName);

            ObjectNode body = client.getObjectMapper().createObjectNode();
            body.set("operator", client.getObjectMapper().valueToTree(operator));
            body.set("params", client.getObjectMapper().valueToTree(params));

            return client.request(new Request.Builder()
                    .url(url)
                    .post(RequestBody.create(body.toString(), MediaType.parse("application/json"))));
        }
    }

    public class V2 {
        private final Client client;
        public V2(Client client) { this.client = client; }

        public JsonNode execute(String flowApiName, Map<String, Object> operator, Map<String, Object> params, 
                                Boolean isResubmit, String preInstanceId) throws IOException {
            String url = Client.BASE_URL + String.format("/v2/namespaces/%s/flows/%s/execute", 
                    client.getNamespace(), flowApiName);

            client.log(LoggerLevel.INFO, "[automation.v2.execute] Executing flow: " + flowApiName);

            ObjectNode body = client.getObjectMapper().createObjectNode();
            body.set("operator", client.getObjectMapper().valueToTree(operator));
            body.set("params", client.getObjectMapper().valueToTree(params));
            if (isResubmit != null) body.put("is_resubmit", isResubmit);
            if (preInstanceId != null) body.put("pre_instance_id", preInstanceId);

            return client.request(new Request.Builder()
                    .url(url)
                    .post(RequestBody.create(body.toString(), MediaType.parse("application/json"))));
        }
    }
}
