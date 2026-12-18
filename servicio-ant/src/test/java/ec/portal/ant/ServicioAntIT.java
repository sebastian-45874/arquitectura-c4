package ec.portal.ant;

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

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {"portal.frontend.iniciar=false", "ant.redis.url=", "ant.redis.token="})
class ServicioAntIT {
    private static final HttpServer ANT = iniciarSimulador();

    @LocalServerPort
    int port;

    @DynamicPropertySource
    static void propiedades(DynamicPropertyRegistry registry) {
        registry.add("ant.consulta-url", () -> "http://127.0.0.1:" + ANT.getAddress().getPort() + "/consulta");
    }

    @AfterAll
    static void cerrarSimulador() {
        ANT.stop(0);
    }

    @Test
    void consultaPuntosConRespuestaSimulada() throws Exception {
        var response = consultar("0000000000");
        assertEquals(200, response.statusCode());
        var body = new ObjectMapper().readTree(response.body());
        assertEquals(24, body.get("puntos").asInt());
        assertEquals("ANT", body.get("fuente").asString());
    }

    @Test
    void peticionInvalidaDevuelve400() throws Exception {
        assertEquals(400, consultar("123").statusCode());
    }

    private HttpResponse<String> consultar(String cedula) throws Exception {
        var uri = URI.create("http://127.0.0.1:" + port + "/api/ant/licencia/puntos");
        var request = HttpRequest.newBuilder(uri)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString("{\"cedula\":\"" + cedula + "\"}"))
                .build();
        return HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
    }

    private static HttpServer iniciarSimulador() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.createContext("/consulta", exchange -> {
                byte[] body = "<html><body><p>Puntos: 24</p></body></html>".getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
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
