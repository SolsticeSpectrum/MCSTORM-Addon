package org.darkreaper.darkhack.utils;

import org.darkreaper.darkhack.DarkHack;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpClient.Redirect;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpRequest.Builder;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandler;
import java.time.Duration;
import java.util.concurrent.CompletableFuture;

public class OnlineMang {

    public static final HttpClient HTTP_CLIENT = HttpClient.newBuilder().followRedirects(Redirect.ALWAYS).build();
    private static final URI RESOURCE_URL = URI.create("https://raw.githubusercontent.com/DarkReaper231/darkhack-resources/main/");

    public static URI getResourceUrl() {
        return RESOURCE_URL;
    }

    public static <T> T getResource(String path, BodyHandler<T> handler) {
        McStorm.LOG.info("Getting Resource (/" + path + ")");
        return sendRequest(RESOURCE_URL.resolve(path), "GET", null, null, 5000, handler).body();
    }

    public static <T> CompletableFuture<T> getResourceAsync(String path, BodyHandler<T> handler) {
        McStorm.LOG.info("Getting Resource (/" + path + ")");
        return sendAsyncRequest(RESOURCE_URL.resolve(path), "GET", null, null, 5000, handler).thenApply(HttpResponse::body);
    }

    // Raw request methods
    public static <T> HttpResponse<T> sendRequest(URI url, String method, String[] headers, String body, int timeout, BodyHandler<T> handler) {
        return sendRequest(HTTP_CLIENT, url, method, headers, body, timeout, handler);
    }

    public static <T> HttpResponse<T> sendRequest(HttpClient client, URI url, String method, String[] headers, String body, int timeout, BodyHandler<T> handler) {
        try {
            Builder rqBuilder = HttpRequest
                .newBuilder(url)
                .timeout(Duration.ofMillis(timeout))
                .method(method, body != null ? BodyPublishers.ofString(body) : BodyPublishers.noBody());

            if (headers != null) rqBuilder.headers(headers);

            return client.send(rqBuilder.build(), handler);
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static <T> CompletableFuture<HttpResponse<T>> sendAsyncRequest(URI url, String method, String[] headers, String body, int timeout, BodyHandler<T> handler) {
        return sendAsyncRequest(HTTP_CLIENT, url, method, headers, body, timeout, handler);
    }

    public static <T> CompletableFuture<HttpResponse<T>> sendAsyncRequest(HttpClient client, URI url, String method, String[] headers, String body, int timeout, BodyHandler<T> handler) {
        Builder rqBuilder = HttpRequest
            .newBuilder(url)
            .timeout(Duration.ofMillis(timeout))
            .method(method, body != null ? BodyPublishers.ofString(body) : BodyPublishers.noBody());

        if (headers != null) rqBuilder.headers(headers);

        return client.sendAsync(rqBuilder.build(), handler);
    }
}
