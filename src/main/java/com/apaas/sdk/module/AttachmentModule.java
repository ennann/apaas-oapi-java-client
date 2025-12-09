package com.apaas.sdk.module;

import com.apaas.sdk.Client;
import com.apaas.sdk.utils.LoggerLevel;
import com.fasterxml.jackson.databind.JsonNode;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.Request;
import okhttp3.RequestBody;

import java.io.File;
import java.io.IOException;

public class AttachmentModule {
    private final Client client;
    public final FileOp file;
    public final Avatar avatar;

    public AttachmentModule(Client client) {
        this.client = client;
        this.file = new FileOp(client);
        this.avatar = new Avatar(client);
    }

    public class FileOp {
        private final Client client;
        public FileOp(Client client) { this.client = client; }

        public JsonNode upload(File file) throws IOException {
            String url = Client.BASE_URL + "/api/attachment/v1/files";
            client.log(LoggerLevel.INFO, "[attachment.file.upload] Uploading file");

            RequestBody fileBody = RequestBody.create(file, MediaType.parse("application/octet-stream"));
            RequestBody requestBody = new MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart("file", file.getName(), fileBody)
                    .build();

            Request.Builder req = new Request.Builder()
                    .url(url)
                    .post(requestBody);
            
            return client.request(req);
        }

        public byte[] download(String fileId) throws IOException {
            String url = Client.BASE_URL + String.format("/api/attachment/v1/files/%s", fileId);
            client.log(LoggerLevel.INFO, "[attachment.file.download] Downloading file: " + fileId);
            return client.requestBytes(new Request.Builder().url(url).get());
        }

        public JsonNode delete(String fileId) throws IOException {
            String url = Client.BASE_URL + String.format("/v1/files/%s", fileId);
            client.log(LoggerLevel.INFO, "[attachment.file.delete] Deleting file: " + fileId);
            return client.request(new Request.Builder().url(url).delete());
        }
    }

    public class Avatar {
        private final Client client;
        public Avatar(Client client) { this.client = client; }

        public JsonNode upload(File image) throws IOException {
            String url = Client.BASE_URL + "/api/attachment/v1/images";
            client.log(LoggerLevel.INFO, "[attachment.avatar.upload] Uploading avatar image");

            RequestBody fileBody = RequestBody.create(image, MediaType.parse("image/*"));
            RequestBody requestBody = new MultipartBody.Builder()
                    .setType(MultipartBody.FORM)
                    .addFormDataPart("image", image.getName(), fileBody)
                    .build();

            Request.Builder req = new Request.Builder()
                    .url(url)
                    .post(requestBody);

            return client.request(req);
        }

        public byte[] download(String imageId) throws IOException {
            String url = Client.BASE_URL + String.format("/api/attachment/v1/images/%s", imageId);
            client.log(LoggerLevel.INFO, "[attachment.avatar.download] Downloading avatar: " + imageId);
            return client.requestBytes(new Request.Builder().url(url).get());
        }
    }
}
