package com.apaas.sdk.module;

import com.apaas.sdk.Client;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.RequestBody;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.apaas.sdk.utils.LoggerLevel;

public class GlobalModule {
    private final Client client;
    public final Options options;
    public final Variables variables;

    public GlobalModule(Client client) {
        this.client = client;
        this.options = new Options(client);
        this.variables = new Variables(client);
    }

    public class Options {
        private final Client client;
        public Options(Client client) { this.client = client; }

        public JsonNode detail(String apiName) throws IOException {
            String url = Client.BASE_URL + String.format("/api/data/v1/namespaces/%s/globalOptions/%s", client.getNamespace(), apiName);
            client.log(LoggerLevel.INFO, "[global.options.detail] Fetching global option: " + apiName);
            return client.request(new Request.Builder().url(url).get());
        }
        
        public JsonNode list(int limit, int offset, String quickQuery) throws IOException {
            String url = Client.BASE_URL + String.format("/api/data/v1/namespaces/%s/globalOptions/list", client.getNamespace());
            
            ObjectNode body = client.getObjectMapper().createObjectNode();
            body.put("limit", limit);
            body.put("offset", offset);
            if (quickQuery != null) {
                ObjectNode filter = body.putObject("filter");
                filter.put("quickQuery", quickQuery);
            }
            
            return client.request(new Request.Builder()
                    .url(url)
                    .post(RequestBody.create(body.toString(), MediaType.parse("application/json"))));
        }
    }

    public class Variables {
        private final Client client;
        public Variables(Client client) { this.client = client; }

        public JsonNode detail(String apiName) throws IOException {
             String url = Client.BASE_URL + String.format("/api/data/v1/namespaces/%s/globalVariables/%s", client.getNamespace(), apiName);
             client.log(LoggerLevel.INFO, "[global.variables.detail] Fetching global variable: " + apiName);
             return client.request(new Request.Builder().url(url).get());
        }

        public JsonNode list(int limit, int offset, String quickQuery) throws IOException {
            String url = Client.BASE_URL + String.format("/api/data/v1/namespaces/%s/globalVariables/list", client.getNamespace());

            ObjectNode body = client.getObjectMapper().createObjectNode();
            body.put("limit", limit);
            body.put("offset", offset);
            if (quickQuery != null) {
                ObjectNode filter = body.putObject("filter");
                filter.put("quickQuery", quickQuery);
            }

            return client.request(new Request.Builder()
                    .url(url)
                    .post(RequestBody.create(body.toString(), MediaType.parse("application/json"))));
       }
    }
}
