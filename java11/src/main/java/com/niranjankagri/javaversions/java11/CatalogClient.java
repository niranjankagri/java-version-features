package com.niranjankagri.javaversions.java11;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

/**
 * Reads prices from the shop's catalog service with java.net.http.HttpClient (Java 11). Before it
 * there was HttpURLConnection (Java 1.1 era: no HTTP/2, no async, awkward streams) or a library.
 */
public final class CatalogClient {

    private final HttpClient http;
    private final URI baseUri;

    public CatalogClient(URI baseUri) {
        this.baseUri = baseUri;
        // A builder, immutable once built, and safe to share between threads.
        this.http = HttpClient.newBuilder()
                .version(HttpClient.Version.HTTP_2) // falls back to HTTP/1.1 if the server cannot do 2
                .connectTimeout(Duration.ofSeconds(5))
                .build();
    }

    /** The price text of one product, or empty when the service answers 404. */
    public Optional<String> price(String product) throws IOException, InterruptedException {
        var request = HttpRequest.newBuilder(baseUri.resolve("/prices/" + product))
                .timeout(Duration.ofSeconds(5))
                .header("Accept", "text/plain")
                .GET()
                .build();
        var response = http.send(request, HttpResponse.BodyHandlers.ofString());
        return response.statusCode() == 200 ? Optional.of(response.body()) : Optional.empty();
    }

    /**
     * The prices of several products, asked all at once with sendAsync and joined when all are back.
     * Products the service does not know are left out.
     */
    public List<String> prices(List<String> products) {
        List<CompletableFuture<HttpResponse<String>>> calls = products.stream()
                .map(product -> HttpRequest.newBuilder(baseUri.resolve("/prices/" + product)).build())
                .map(request -> http.sendAsync(request, HttpResponse.BodyHandlers.ofString()))
                .collect(Collectors.toList());
        return calls.stream()
                .map(CompletableFuture::join)
                .filter(response -> response.statusCode() == 200)
                .map(HttpResponse::body)
                .collect(Collectors.toUnmodifiableList()); // Java 10
    }
}
