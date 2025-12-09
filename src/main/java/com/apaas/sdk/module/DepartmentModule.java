package com.apaas.sdk.module;

import com.apaas.sdk.Client;
import com.apaas.sdk.utils.LoggerLevel;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.RequestBody;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class DepartmentModule {
    private final Client client;

    public DepartmentModule(Client client) {
        this.client = client;
    }

    public JsonNode exchange(String departmentIdType, String departmentId) throws IOException {
        String url = Client.BASE_URL + "/api/integration/v2/feishu/getDepartments";
        client.log(LoggerLevel.INFO, "[department.exchange] Exchanging department ID: " + departmentId);

        return client.getLimiter().execute(() -> {
            ObjectNode body = client.getObjectMapper().createObjectNode();
            body.put("department_id_type", departmentIdType);
            body.putArray("department_ids").add(departmentId);

            Request.Builder req = new Request.Builder()
                    .url(url)
                    .post(RequestBody.create(body.toString(), MediaType.parse("application/json")));
            
            try {
                JsonNode res = client.request(req);
                if (!"0".equals(res.path("code").asText())) {
                    String msg = res.path("msg").asText();
                    client.log(LoggerLevel.ERROR, "[department.exchange] Error exchanging department: " + msg);
                    throw new RuntimeException(msg);
                }
                return res.path("data").path(0);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        });
    }

    public List<JsonNode> batchExchange(String departmentIdType, List<String> departmentIds) throws IOException {
        String url = Client.BASE_URL + "/api/integration/v2/feishu/getDepartments";
        
        List<List<String>> chunks = new ArrayList<>();
        int chunkSize = 100;
        for (int i = 0; i < departmentIds.size(); i += chunkSize) {
            chunks.add(departmentIds.subList(i, Math.min(i + chunkSize, departmentIds.size())));
        }

        client.log(LoggerLevel.INFO, String.format("[department.batchExchange] Chunking %d IDs into %d groups", departmentIds.size(), chunks.size()));

        List<JsonNode> results = new ArrayList<>();

        for (int i = 0; i < chunks.size(); i++) {
            List<String> chunk = chunks.get(i);
            int idx = i;
            client.log(LoggerLevel.INFO, String.format("[department.batchExchange] Processing chunk %d/%d", idx + 1, chunks.size()));

            List<JsonNode> chunkRes = client.getLimiter().execute(() -> {
                ObjectNode body = client.getObjectMapper().createObjectNode();
                body.put("department_id_type", departmentIdType);
                ArrayNode idsArr = body.putArray("department_ids");
                chunk.forEach(idsArr::add);

                Request.Builder req = new Request.Builder()
                        .url(url)
                        .post(RequestBody.create(body.toString(), MediaType.parse("application/json")));
                try {
                    JsonNode res = client.request(req);
                    if (!"0".equals(res.path("code").asText())) {
                         throw new RuntimeException(res.path("msg").asText());
                    }
                    List<JsonNode> list = new ArrayList<>();
                    res.path("data").forEach(list::add);
                    return list;
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });
            results.addAll(chunkRes);
        }
        return results;
    }
}
