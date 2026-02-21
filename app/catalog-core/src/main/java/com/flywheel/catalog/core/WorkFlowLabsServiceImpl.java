package com.flywheel.catalog.core;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.flywheel.catalog.api.model.casecreator.WflGetTicketModel;
import com.flywheel.catalog.api.service.WorkFlowLabsService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.math.BigInteger;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

@Service
public class WorkFlowLabsServiceImpl implements WorkFlowLabsService {
    private static final Logger LOGGER = LoggerFactory.getLogger(WorkFlowLabsServiceImpl.class);
    
    @Value("${wfl.accessId}")
    private String clientId;

    @Value("${wfl.secretId}")
    private String clientSecret;

    private final HttpClient httpClient;

    private final ObjectMapper objectMapper;

    public WorkFlowLabsServiceImpl() {
        this.httpClient = HttpClient.newHttpClient();
        this.objectMapper = new ObjectMapper();
    }

    public String createTicket(Long organizationId, String title, String description, String workflow) throws IOException, InterruptedException {
        var values = new HashMap<>() {{
            put("organizationId", organizationId);
            put("title", title);
            put("description", description);
            put("workflow", workflow);
        }};
        String requestBody = this.objectMapper.writeValueAsString(values);

        HttpRequest request = HttpRequest.newBuilder()
                .setHeader("Content-Type", "application/json")
                .setHeader("AccessId", this.clientId)
                .setHeader("Secret", this.clientSecret)
                .uri(URI.create("https://api.workflowlabs.net/Ticket"))
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        return response.body();
    }

    public WflGetTicketModel getTicket(String ticketId) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .setHeader("AccessId", this.clientId)
                .setHeader("Secret", this.clientSecret)
                .uri(URI.create("https://api.workflowlabs.net/Ticket/" + ticketId))
                .GET()
                .build();

        HttpResponse<String> jsonResponse = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        return this.objectMapper.readValue(jsonResponse.body(), WflGetTicketModel.class);
    }

    public String createAttachment(String discussionId, Path path) throws IOException, InterruptedException {
        Map<Object, Object> attachmentMap = new HashMap<>();
        attachmentMap.put("formFile", path);

        String boundary = new BigInteger(256, new Random()).toString();

        HttpRequest attachmentRequest = HttpRequest.newBuilder()
                .setHeader("Content-Type", "multipart/form-data; boundary=" + boundary)
                .setHeader("AccessId", this.clientId)
                .setHeader("Secret", this.clientSecret)
                .uri(URI.create("https://api.workflowlabs.net/Attachment?discussionId="+discussionId))
                .POST(ofMimeMultipartData(attachmentMap, boundary))
                .build();

        HttpResponse<String> attachmentApiResponse = httpClient.send(attachmentRequest, HttpResponse.BodyHandlers.ofString());
        return attachmentApiResponse.body();
    }

    /*
    ofMimeMultipartData is copied from:
    https://golb.hplar.ch/2019/01/java-11-http-client.html#upload-with-multipart
     */
    private HttpRequest.BodyPublisher ofMimeMultipartData(Map<Object, Object> data,
                                                         String boundary) throws IOException {
        // Result request body
        List<byte[]> byteArrays = new ArrayList<>();

        // Separator with boundary
        byte[] separator = ("--" + boundary + "\r\nContent-Disposition: form-data; name=").getBytes(StandardCharsets.UTF_8);

        // Iterating over data parts
        for (Map.Entry<Object, Object> entry : data.entrySet()) {

            // Opening boundary
            byteArrays.add(separator);

            // If value is type of Path (file) append content type with file name and file binaries, otherwise simply append key=value
            if (entry.getValue() instanceof Path) {
                var path = (Path) entry.getValue();
                String mimeType = Files.probeContentType(path);
                byteArrays.add(("\"" + entry.getKey() + "\"; filename=\"" + path.getFileName()
                        + "\"\r\nContent-Type: " + mimeType + "\r\n\r\n").getBytes(StandardCharsets.UTF_8));
                byteArrays.add(Files.readAllBytes(path));
                byteArrays.add("\r\n".getBytes(StandardCharsets.UTF_8));
            } else {
                byteArrays.add(("\"" + entry.getKey() + "\"\r\n\r\n" + entry.getValue() + "\r\n")
                        .getBytes(StandardCharsets.UTF_8));
            }
        }

        // Closing boundary
        byteArrays.add(("--" + boundary + "--").getBytes(StandardCharsets.UTF_8));

        // Serializing as byte array
        return HttpRequest.BodyPublishers.ofByteArrays(byteArrays);
    }
}
