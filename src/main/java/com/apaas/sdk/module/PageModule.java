package com.apaas.sdk.module;

import com.apaas.sdk.Client;
import com.apaas.sdk.utils.LoggerLevel;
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

public class PageModule {
    private final Client client;

    public PageModule(Client client) {
        this.client = client;
    }

    public JsonNode list(int limit, int offset) throws IOException {
        String url = Client.BASE_URL + String.format("/api/builder/v1/namespaces/%s/meta/pages", client.getNamespace());
        client.log(LoggerLevel.INFO, String.format("[page.list] Fetching pages list: offset=%d, limit=%d", offset, limit));

        ObjectNode body = client.getObjectMapper().createObjectNode();
        body.put("limit", limit);
        body.put("offset", offset);

        Request.Builder req = new Request.Builder()
                .url(url)
                .post(RequestBody.create(body.toString(), MediaType.parse("application/json")));
        
        return client.request(req);
    }

    public Map<String, Object> listWithIterator(Integer limit) throws IOException {
        int pageSize = (limit != null) ? limit : 100;
        List<JsonNode> results = new ArrayList<>();
        int offset = 0;
        int total = 0;
        int pageCounter = 0;
        
        while (true) {
            final int currentOffset = offset;
            JsonNode res = client.getLimiter().execute(() -> {
                try {
                    return list(pageSize, currentOffset);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });

            if (!"0".equals(res.path("code").asText())) {
                String msg = res.path("msg").asText();
                client.log(LoggerLevel.ERROR, "[page.listWithIterator] Error fetching pages: " + msg);
                throw new IOException(msg);
            }

            JsonNode data = res.path("data");
            if (data.has("items")) {
                data.path("items").forEach(results::add);
            }
            
            if (pageCounter == 0) {
                total = data.path("total").asInt(0);
                client.log(LoggerLevel.INFO, "[page.listWithIterator] Starting paginated query: total=" + total);
            }

            pageCounter++;
            offset += pageSize;
            
            client.log(LoggerLevel.DEBUG, String.format("[page.listWithIterator] Page %d details: items=%d, offset=%d", pageCounter, data.path("items").size(), currentOffset));

            if (results.size() >= total) break;
            if (data.path("items").size() == 0) break; // Safety break
        }

        Map<String, Object> ret = new HashMap<>();
        ret.put("total", total);
        ret.put("items", results);
        return ret;
    }

    public JsonNode detail(String pageId) throws IOException {
        String url = Client.BASE_URL + String.format("/api/builder/v1/namespaces/%s/meta/pages/%s", client.getNamespace(), pageId);
        client.log(LoggerLevel.INFO, "[page.detail] Fetching page detail: " + pageId);
        return client.request(new Request.Builder().url(url).get());
    }

    public JsonNode url(String pageId, Map<String, Object> params) throws IOException {
        String url = Client.BASE_URL + String.format("/api/builder/v1/namespaces/%s/meta/pages/%s/link", client.getNamespace(), pageId);
        client.log(LoggerLevel.INFO, "[page.url] Fetching page URL: " + pageId);

        ObjectNode body = client.getObjectMapper().createObjectNode();
        if (params != null) {
            params.forEach((k, v) -> body.set(k, client.getObjectMapper().valueToTree(v)));
        }

        Request.Builder req = new Request.Builder()
                .url(url)
                .post(RequestBody.create(body.toString(), MediaType.parse("application/json")));
        
        return client.request(req);
    }
}
