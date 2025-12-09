package com.apaas.sdk;

import com.apaas.sdk.Client;
import com.apaas.sdk.utils.LoggerLevel;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.HashMap;
import java.util.Map;

public class Example {
    public static void main(String[] args) {
        // Initialize Client
        Client.ClientOptions options = new Client.ClientOptions(
                "app_test_namespace",
                "cli_123456",
                "secret_abcdef"
        );
        Client client = new Client(options);
        
        // Set log level
        client.setLoggerLevel(LoggerLevel.DEBUG);

        try {
            // Init (fetches token)
            client.init();

            // 1. List Objects
            JsonNode objects = client.object.list(0, 10, null);
            System.out.println("Objects: " + objects);

            // 2. Search Record
            JsonNode record = client.object.search.record("object_demo", "rec_123", null);
            System.out.println("Record: " + record);

            // 3. Create Record
            Map<String, Object> newRecord = new HashMap<>();
            newRecord.put("name", "Test Name");
            JsonNode created = client.object.create.record("object_demo", newRecord);
            System.out.println("Created: " + created);

            // 4. Invoke Cloud Function
            Map<String, Object> params = new HashMap<>();
            params.put("foo", "bar");
            JsonNode funcRes = client.function.invoke("my_function", params);
            System.out.println("Function Result: " + funcRes);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
