package ec.portal.sri;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ServicioSriIT {
    private static final HttpServer SRI = iniciarSimulador();

    @LocalServerPort
    int port;

    @DynamicPropertySource
    static void propiedades(DynamicPropertyRegistry registry) {
        registry.add("sri.base-url", () -> "http://127.0.0.1:" + SRI.getAddress().getPort());
        registry.add("sri.ruc.existe", () -> "/existe");
    }

    @AfterAll
    static void cerrarSimulador() {
        SRI.stop(0);
    }

    @Test
    void consultaRucConRespuestaSimulada() throws Exception {
        var response = consultar("0000000000000");
        assertEquals(200, response.statusCode());
        assertTrue(new ObjectMapper().readTree(response.body()).get("existe").asBoolean());
    }

    @Test
    void peticionInvalidaDevuelve400() throws Exception {
        assertEquals(400, consultar("123").statusCode());
    }

    private HttpResponse<String> consultar(String ruc) throws Exception {
        var uri = URI.create("http://127.0.0.1:" + port + "/api/sri/ruc/existe?ruc=" + ruc);
        return HttpClient.newHttpClient().send(HttpRequest.newBuilder(uri).GET().build(),
                HttpResponse.BodyHandlers.ofString());
    }

    private static HttpServer iniciarSimulador() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext("/existe", exchange -> {
                byte[] body = "true".getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.sendResponseHeaders(200, body.length);
                try (var output = exchange.getResponseBody()) {
                    output.write(body);
                }
            });
            server.start();
            return server;
        } catch (IOException e) {
            throw new ExceptionInInitializerError(e);
        }
    }
}
