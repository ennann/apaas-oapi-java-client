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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ObjectModule {
    private final Client client;
    public final Metadata metadata;
    public final Search search;
    public final Create create;
    public final Update update;
    public final Delete delete;

    public ObjectModule(Client client) {
        this.client = client;
        this.metadata = new Metadata(client);
        this.search = new Search(client);
        this.create = new Create(client);
        this.update = new Update(client);
        this.delete = new Delete(client);
    }

    /**
     * List all objects
     */
    public JsonNode list(int offset, int limit, Map<String, String> filter) throws IOException {
        String url = Client.BASE_URL + String.format("/api/data/v1/namespaces/%s/meta/objects/list", client.getNamespace());
        
        client.log(LoggerLevel.DEBUG, String.format("[object.list] Fetching objects list: offset=%d, limit=%d", offset, limit));

        ObjectNode body = client.getObjectMapper().createObjectNode();
        body.put("offset", offset);
        body.put("limit", limit);
        if (filter != null) {
            JsonNode filterNode = client.getObjectMapper().valueToTree(filter);
            body.set("filter", filterNode);
        }

        Request.Builder request = new Request.Builder()
                .url(url)
                .post(RequestBody.create(body.toString(), MediaType.parse("application/json")));

        return client.request(request);
    }

    public class Metadata {
        private final Client client;
        public Metadata(Client client) { this.client = client; }

        public JsonNode field(String objectName, String fieldName) throws IOException {
            String url = Client.BASE_URL + String.format("/api/data/v1/namespaces/%s/meta/objects/%s/fields/%s", 
                    client.getNamespace(), objectName, fieldName);
            client.log(LoggerLevel.DEBUG, String.format("[object.metadata.field] Fetching field metadata: %s.%s", objectName, fieldName));
            return client.request(new Request.Builder().url(url).get());
        }

        public JsonNode fields(String objectName) throws IOException {
            String url = Client.BASE_URL + String.format("/api/data/v1/namespaces/%s/meta/objects/%s", 
                    client.getNamespace(), objectName);
            client.log(LoggerLevel.DEBUG, String.format("[object.metadata.fields] Fetching all fields metadata: %s", objectName));
            return client.request(new Request.Builder().url(url).get());
        }
    }

    public class Search {
        private final Client client;
        public Search(Client client) { this.client = client; }

        public JsonNode record(String objectName, String recordId, List<String> select) throws IOException {
            String url = Client.BASE_URL + String.format("/v1/data/namespaces/%s/objects/%s/records/%s", 
                    client.getNamespace(), objectName, recordId);
            
            client.log(LoggerLevel.INFO, String.format("[object.search.record] Querying record: %s", recordId));

            return client.getLimiter().execute(() -> {
                ObjectNode body = client.getObjectMapper().createObjectNode();
                if (select != null) {
                    ArrayNode selectNode = body.putArray("select");
                    select.forEach(selectNode::add);
                }
                
                Request.Builder req = new Request.Builder()
                        .url(url)
                        .post(RequestBody.create(body.toString(), MediaType.parse("application/json")));
                try {
                    return client.request(req);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });
        }

        public JsonNode records(String objectName, Map<String, Object> data) throws IOException {
            String url = Client.BASE_URL + String.format("/v1/data/namespaces/%s/objects/%s/records_query", 
                    client.getNamespace(), objectName);

            Request.Builder req = new Request.Builder()
                    .url(url)
                    .post(RequestBody.create(client.getObjectMapper().valueToTree(data).toString(), MediaType.parse("application/json")));
            
            return client.request(req);
        }
        
        // Iterators handled as specialized helper or just use manual pagination in Java
    }

    public class Create {
        private final Client client;
        public Create(Client client) { this.client = client; }

        public JsonNode record(String objectName, Map<String, Object> record) throws IOException {
            String url = Client.BASE_URL + String.format("/v1/data/namespaces/%s/objects/%s/records", 
                    client.getNamespace(), objectName);
            
            client.log(LoggerLevel.INFO, String.format("[object.create.record] Creating record in: %s", objectName));

            return client.getLimiter().execute(() -> {
                ObjectNode body = client.getObjectMapper().createObjectNode();
                body.set("record", client.getObjectMapper().valueToTree(record));

                Request.Builder req = new Request.Builder()
                        .url(url)
                        .post(RequestBody.create(body.toString(), MediaType.parse("application/json")));
                try {
                    return client.request(req);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });
        }

        public JsonNode records(String objectName, List<Map<String, Object>> records) throws IOException {
             String url = Client.BASE_URL + String.format("/v1/data/namespaces/%s/objects/%s/records_batch", 
                    client.getNamespace(), objectName);

             client.log(LoggerLevel.INFO, String.format("[object.create.records] Creating %d records in: %s", records.size(), objectName));
             
             ObjectNode body = client.getObjectMapper().createObjectNode();
             body.set("records", client.getObjectMapper().valueToTree(records));

             Request.Builder req = new Request.Builder()
                    .url(url)
                    .post(RequestBody.create(body.toString(), MediaType.parse("application/json")));

             return client.request(req);
        }
    }

    public class Update {
        private final Client client;
        public Update(Client client) { this.client = client; }

        public JsonNode record(String objectName, String recordId, Map<String, Object> record) throws IOException {
            String url = Client.BASE_URL + String.format("/v1/data/namespaces/%s/objects/%s/records/%s", 
                    client.getNamespace(), objectName, recordId);

            client.log(LoggerLevel.INFO, String.format("[object.update.record] Updating record: %s", recordId));

            return client.getLimiter().execute(() -> {
                 ObjectNode body = client.getObjectMapper().createObjectNode();
                 body.set("record", client.getObjectMapper().valueToTree(record));

                 Request.Builder req = new Request.Builder()
                        .url(url)
                        .patch(RequestBody.create(body.toString(), MediaType.parse("application/json")));
                 try {
                     return client.request(req);
                 } catch (IOException e) {
                     throw new RuntimeException(e);
                 }
            });
        }
        
        public JsonNode records(String objectName, List<Map<String, Object>> records) throws IOException {
             String url = Client.BASE_URL + String.format("/v1/data/namespaces/%s/objects/%s/records_batch", 
                    client.getNamespace(), objectName);

             client.log(LoggerLevel.INFO, String.format("[object.update.records] Updating %d records", records.size()));

             return client.getLimiter().execute(() -> {
                 ObjectNode body = client.getObjectMapper().createObjectNode();
                 body.set("records", client.getObjectMapper().valueToTree(records));

                 Request.Builder req = new Request.Builder()
                        .url(url)
                        .patch(RequestBody.create(body.toString(), MediaType.parse("application/json")));
                 try {
                     return client.request(req);
                 } catch (IOException e) {
                     throw new RuntimeException(e);
                 }
             });
        }
    }

    public class Delete {
        private final Client client;
        public Delete(Client client) { this.client = client; }

        public JsonNode record(String objectName, String recordId) throws IOException {
            String url = Client.BASE_URL + String.format("/v1/data/namespaces/%s/objects/%s/records/%s", 
                    client.getNamespace(), objectName, recordId);

            client.log(LoggerLevel.INFO, String.format("[object.delete.record] Deleting record: %s.%s", objectName, recordId));

            return client.getLimiter().execute(() -> {
                Request.Builder req = new Request.Builder()
                        .url(url)
                        .delete();
                try {
                    return client.request(req);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });
        }

        public JsonNode records(String objectName, List<String> ids) throws IOException {
            String url = Client.BASE_URL + String.format("/v1/data/namespaces/%s/objects/%s/records_batch", 
                    client.getNamespace(), objectName);

            client.log(LoggerLevel.INFO, String.format("[object.delete.records] Deleting %d records from: %s", ids.size(), objectName));

            return client.getLimiter().execute(() -> {
                ObjectNode body = client.getObjectMapper().createObjectNode();
                body.set("ids", client.getObjectMapper().valueToTree(ids));

                Request.Builder req = new Request.Builder()
                        .url(url)
                        .delete(RequestBody.create(body.toString(), MediaType.parse("application/json")));
                try {
                    return client.request(req);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });
        }
    }
}
