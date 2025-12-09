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

public class FunctionModule {
    private final Client client;

    public FunctionModule(Client client) {
        this.client = client;
    }

    public JsonNode invoke(String name, Map<String, Object> params) throws IOException {
        String url = Client.BASE_URL + String.format("/api/cloudfunction/v1/namespaces/%s/invoke/%s", client.getNamespace(), name);
        
        client.log(LoggerLevel.INFO, "[function.invoke] Invoking cloud function: " + name);

        ObjectNode body = client.getObjectMapper().createObjectNode();
        body.set("params", client.getObjectMapper().valueToTree(params));

        Request.Builder req = new Request.Builder()
                .url(url)
                .post(RequestBody.create(body.toString(), MediaType.parse("application/json")));
        
        return client.request(req);
    }
}
