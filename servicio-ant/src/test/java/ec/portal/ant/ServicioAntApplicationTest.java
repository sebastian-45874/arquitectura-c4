package ec.portal.ant;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ServicioAntApplicationTest {
    private final ServicioAntApplication servicio = new ServicioAntApplication(
            "http://127.0.0.1:1/consulta", "", "", new ObjectMapper());

    @Test
    void rechazaCedulaCorta() {
        var error = assertThrows(ResponseStatusException.class,
                () -> servicio.puntos(new ServicioAntApplication.Consulta("123")));
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
    }

    @Test
    void rechazaCedulaNula() {
        var error = assertThrows(ResponseStatusException.class,
                () -> servicio.puntos(new ServicioAntApplication.Consulta(null)));
        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
    }
}
