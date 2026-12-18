package ec.portal.sri;

import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.assertThrows;

class SriClientTest {
    private final SriClient client = new SriClient(
            "http://127.0.0.1:1/existe",
            "http://127.0.0.1:1/detalle",
            new ObjectMapper(),
            new SriClient.RutasVehiculo(
                    "http://127.0.0.1:1/placa",
                    "http://127.0.0.1:1/vehiculo",
                    "http://127.0.0.1:1/rubros"));

    @Test
    void rechazaRucConMenosDeTreceDigitos() {
        assertThrows(IllegalArgumentException.class, () -> client.existe("123"));
    }

    @Test
    void rechazaRucConLetras() {
        assertThrows(IllegalArgumentException.class, () -> client.detalle("ABCDEFGHIJKLM"));
    }

    @Test
    void rechazaPlacaInvalida() {
        assertThrows(IllegalArgumentException.class, () -> client.matricula("ABC"));
    }
}
