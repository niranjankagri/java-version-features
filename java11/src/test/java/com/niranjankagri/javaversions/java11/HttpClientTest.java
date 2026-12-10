package com.niranjankagri.javaversions.java11;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.niranjankagri.javaversions.support.FeatureTest;
import com.niranjankagri.javaversions.support.Since;
import com.sun.net.httpserver.HttpServer;

/** The client talks to a small catalog service started inside the test (the JDK's own HttpServer). */
class HttpClientTest extends FeatureTest {

    private static final Map<String, String> PRICES = Map.of("Keyboard", "2499.00", "Mouse", "799.00");

    private HttpServer server;
    private CatalogClient client;

    @BeforeEach
    void startCatalogService() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0); // port 0: any free port
        server.createContext("/prices/", exchange -> {
            String product = exchange.getRequestURI().getPath().substring("/prices/".length());
            String price = PRICES.get(product);
            byte[] body = (price == null ? "unknown" : price).getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(price == null ? 404 : 200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
        });
        server.start();
        client = new CatalogClient(URI.create("http://127.0.0.1:" + server.getAddress().getPort()));
    }

    @AfterEach
    void stopCatalogService() {
        server.stop(0);
    }

    @Test
    @Since(value = "11", jep = 321)
    @DisplayName("HTTP client: a GET request with a builder, the body as a String")
    void synchronousGet() throws Exception {
        assertThat(client.price("Keyboard")).contains("2499.00");
        assertThat(client.price("Laptop")).isEmpty(); // 404
    }

    @Test
    @Since(value = "11", jep = 321)
    @DisplayName("HTTP client: several requests at once with sendAsync")
    void asynchronousRequests() {
        List<String> prices = client.prices(List.of("Mouse", "Laptop", "Keyboard"));

        assertThat(prices).containsExactly("799.00", "2499.00"); // order kept, the 404 left out
    }
}
