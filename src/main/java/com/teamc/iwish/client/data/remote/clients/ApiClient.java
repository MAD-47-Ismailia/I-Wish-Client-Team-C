
package com.teamc.iwish.client.data.remote.clients;

import com.teamc.iwish.client.core.ConnectionManager;
import com.teamc.iwish.client.core.ConnectionManager.Source;
import java.net.http.HttpClient;
import java.time.Duration;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.io.IOException;
/**
 *
 * @author Mgamal
 */
public class ApiClient {
    
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();
    
    private final ConnectionManager connectionManager;
    private static String baseUrl = "http://localhost:8000" ;
    
    public ApiClient(ConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    public ConnectionManager getConnectionManager() {
        return connectionManager;
    }
    
    public static void setBaseUrl(String url) {
        while (url.endsWith("/")) url = url.substring(0, url.length() - 1);
        baseUrl = url;
    }

    public static String getBaseUrl() { return baseUrl; }
    
    private HttpRequest buildRequest(String method, String path, String body, int timeoutSeconds) {
        if (!path.startsWith("/")) path = "/" + path;

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(baseUrl + path))
                .timeout(Duration.ofSeconds(timeoutSeconds))
                .header("Accept", "application/json");

        if (body == null) {
            builder.method(method, HttpRequest.BodyPublishers.noBody());
        } else {
            builder.header("Content-Type", "application/json");
            builder.method(method, HttpRequest.BodyPublishers.ofString(body));
        }
        return builder.build();
    }
    
    private ApiResponse send(String method, String path, String body, int timeoutSeconds) {
        HttpRequest request;
        try {
            request = buildRequest(method, path, body, timeoutSeconds);
        } catch (IllegalArgumentException ex) {
            return ApiResponse.failure(
                    "Invalid server address: " + baseUrl + path
            );
        }
        try {
            HttpResponse<String> response = HTTP.send(
                    request,
                    HttpResponse.BodyHandlers.ofString()
            );
            connectionManager.setAvailable(Source.HTTP, true);
            return ApiResponse.answer(
                    response.statusCode(),
                    response.body()
            );
        } catch (java.net.http.HttpTimeoutException ex) {
            connectionManager.setAvailable(Source.HTTP, false);
            return ApiResponse.failure("The server at " + baseUrl + " did not answer in time");
        } catch (IOException ex) {
            connectionManager.setAvailable(Source.HTTP, false);
            return ApiResponse.failure("Cannot reach the server at " + baseUrl);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            return ApiResponse.failure(
                    "The request was cancelled"
            );
        }
    }
    
    public ApiResponse get(String path)                  { return send("GET", path, null, 10); }
    public ApiResponse post(String path, String json)    { return send("POST", path, json, 10); }
    public ApiResponse put(String path, String json)     { return send("PUT", path, json, 10); }
    public ApiResponse delete(String path)               { return send("DELETE", path, null, 10); }
}