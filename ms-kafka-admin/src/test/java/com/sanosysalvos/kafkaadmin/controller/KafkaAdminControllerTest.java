package com.sanosysalvos.kafkaadmin.controller;

import com.sanosysalvos.kafkaadmin.service.KafkaAdminService;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class KafkaAdminControllerTest {

    @Test
    void eliminarTopicoRespondeSinContenido() {
        KafkaAdminService service = mock(KafkaAdminService.class);
        KafkaAdminController controller = new KafkaAdminController(service);

        var response = controller.deleteTopic("eft-prueba-admin");

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(service).deleteTopic("eft-prueba-admin");
    }
}
