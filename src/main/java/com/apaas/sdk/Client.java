package com.apaas.sdk;

import com.apaas.sdk.module.*;
import com.apaas.sdk.utils.Limiter;
import com.apaas.sdk.utils.LoggerLevel;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.time.Instant;
import java.util.concurrent.TimeUnit;

public class Client {
    private static final Logger logger = LoggerFactory.getLogger(Client.class);
    private static final String BASE_URL = "https://ae-openapi.feishu.cn";

    private final String clientId;
    private final String clientSecret;
    private final String namespace;
    private final boolean disableTokenCache;

    private String accessToken;
    private Long expireTime; // Timestamp in milliseconds

    private final OkHttpClient httpClient;
    private final ObjectMapper objectMapper;
    private final Limiter limiter;
    private LoggerLevel loggerLevel = LoggerLevel.INFO;

    // Modules
    public final ObjectModule object;
    public final DepartmentModule department;
    public final FunctionModule function;
    public final PageModule page;
    public final AttachmentModule attachment;
    public final GlobalModule global;
    public final AutomationModule automation;

    public Client(ClientOptions options) {
        this.clientId = options.getClientId();
        this.clientSecret = options.getClientSecret();
        this.namespace = options.getNamespace();
        this.disableTokenCache = options.isDisableTokenCache();

        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
        this.objectMapper = new ObjectMapper();
        this.limiter = new Limiter();

        // Initialize modules
        this.object = new ObjectModule(this);
        this.department = new DepartmentModule(this);
        this.function = new FunctionModule(this);
        this.page = new PageModule(this);
        this.attachment = new AttachmentModule(this);
        this.global = new GlobalModule(this);
        this.automation = new AutomationModule(this);

        this.log(LoggerLevel.INFO, "[client] Client initialized successfully");
    }

    public void setLoggerLevel(LoggerLevel level) {
        this.loggerLevel = level;
        this.log(LoggerLevel.INFO, "[logger] Log level set to " + level);
    }

    public void log(LoggerLevel level, String message) {
        if (this.loggerLevel.isEnabled(level)) {
             // Map to SLF4J
             switch (level) {
                 case FATAL: logger.error(message); break;
                 case ERROR: logger.error(message); break;
                 case WARN: logger.warn(message); break;
                 case INFO: logger.info(message); break;
                 case DEBUG: logger.debug(message); break;
                 case TRACE: logger.trace(message); break;
             }
        }
    }

    public void init() throws IOException {
        ensureTokenValid();
        this.log(LoggerLevel.INFO, "[client] Client initialized and ready");
    }

    private synchronized void ensureTokenValid() throws IOException {
        if (disableTokenCache) {
            this.log(LoggerLevel.DEBUG, "[auth] Token cache disabled, refreshing token");
            getAccessToken();
            return;
        }

        if (accessToken == null || expireTime == null) {
            this.log(LoggerLevel.DEBUG, "[auth] No token cached, fetching new token");
            getAccessToken();
            return;
        }

        long now = System.currentTimeMillis();
        if (now + 60 * 1000 > expireTime) {
            this.log(LoggerLevel.DEBUG, "[auth] Token expired, refreshing");
            getAccessToken();
        }
    }

    private void getAccessToken() throws IOException {
        String url = BASE_URL + "/auth/v1/appToken";
        String jsonBody = objectMapper.createObjectNode()
                .put("clientId", clientId)
                .put("clientSecret", clientSecret)
                .toString();

        Request request = new Request.Builder()
                .url(url)
                .post(RequestBody.create(jsonBody, MediaType.parse("application/json")))
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            String respBody = response.body().string();
            JsonNode root = objectMapper.readTree(respBody);

            if (!"0".equals(root.path("code").asText())) {
                String msg = root.path("msg").asText();
                this.log(LoggerLevel.ERROR, "[auth] Failed to fetch access token: " + msg);
                throw new IOException("Failed to get accessToken: " + msg);
            }

            JsonNode data = root.path("data");
            this.accessToken = data.path("accessToken").asText();
            this.expireTime = data.path("expireTime").asLong();
            this.log(LoggerLevel.INFO, "[auth] Access token refreshed successfully");
        }
    }

    // Helper methods for modules
    public Limiter getLimiter() {
        return limiter;
    }

    public ObjectMapper getObjectMapper() {
        return objectMapper;
    }

    public String getNamespace() {
        return namespace;
    }

    public JsonNode request(Request.Builder requestBuilder) throws IOException {
        return request(requestBuilder, true);
    }
    
    public JsonNode request(Request.Builder requestBuilder, boolean checkToken) throws IOException {
        if (checkToken) {
            ensureTokenValid();
            requestBuilder.header("Authorization", this.accessToken);
        }
        
        // Always set Content-Type if not set? OkHttp Body handles it.
        // Node client sets Content-Type: application/json in default axios instance.
        // We handle per request or add default interceptor.
        
        Request request = requestBuilder.build();
        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                 throw new IOException("HTTP Request failed: " + response.code());
            }
            if (response.body() == null) return null;
            return objectMapper.readTree(response.body().string());
        }
    }
    
    // Raw request for streams
    public byte[] requestBytes(Request.Builder requestBuilder) throws IOException {
        ensureTokenValid();
        requestBuilder.header("Authorization", this.accessToken);
        Request request = requestBuilder.build();
        try (Response response = httpClient.newCall(request).execute()) {
             if (!response.isSuccessful()) {
                 throw new IOException("HTTP Request failed: " + response.code());
            }
            return response.body().bytes();
        }
    }
    
    /**
     * Inner Options class
     */
    public static class ClientOptions {
        private String namespace;
        private String clientId;
        private String clientSecret;
        private boolean disableTokenCache;

        public ClientOptions(String namespace, String clientId, String clientSecret) {
            this.namespace = namespace;
            this.clientId = clientId;
            this.clientSecret = clientSecret;
        }

        public ClientOptions disableTokenCache(boolean disable) {
            this.disableTokenCache = disable;
            return this;
        }

        public String getNamespace() { return namespace; }
        public String getClientId() { return clientId; }
        public String getClientSecret() { return clientSecret; }
        public boolean isDisableTokenCache() { return disableTokenCache; }
    }
}
