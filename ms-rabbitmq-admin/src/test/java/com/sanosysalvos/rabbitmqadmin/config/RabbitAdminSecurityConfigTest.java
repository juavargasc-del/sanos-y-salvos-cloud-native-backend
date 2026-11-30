package com.sanosysalvos.rabbitmqadmin.config;

import com.sanosysalvos.rabbitmqadmin.service.RabbitAdminService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest
@AutoConfigureMockMvc
@Import(SecurityConfig.class)
@TestPropertySource(properties = {
        "KAFKA_ADMIN_TENANT_ID=11111111-1111-1111-1111-111111111111",
        "KAFKA_ADMIN_OBJECT_IDS=22222222-2222-2222-2222-222222222222"
})
class RabbitAdminSecurityConfigTest {

    private static final String TENANT_ID =
            "11111111-1111-1111-1111-111111111111";
    private static final String ADMIN_OBJECT_ID =
            "22222222-2222-2222-2222-222222222222";

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private RabbitAdminService rabbitAdminService;

    @Test
    void sinJwt_responde401() throws Exception {
        mockMvc.perform(get("/api/admin/rabbitmq/queues"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void jwtInvalido_responde401() throws Exception {
        mockMvc.perform(get("/api/admin/rabbitmq/queues")
                        .header("Authorization", "Bearer not-a-jwt"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void usuarioAutorizadoPuedeListarColas() throws Exception {
        when(rabbitAdminService.queues()).thenReturn(List.of());

        mockMvc.perform(get("/api/admin/rabbitmq/queues")
                        .with(jwt().jwt(token -> token
                                .claim("tid", TENANT_ID)
                                .claim("oid", ADMIN_OBJECT_ID)))
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());
    }

    @Test
    void usuarioNoAutorizado_responde403() throws Exception {
        mockMvc.perform(get("/api/admin/rabbitmq/queues")
                        .with(jwt().jwt(token -> token
                                .claim("tid", TENANT_ID)
                                .claim("oid",
                                        "33333333-3333-3333-3333-333333333333"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void claimsFaltantes_responden403() throws Exception {
        mockMvc.perform(get("/api/admin/rabbitmq/queues")
                        .with(jwt().jwt(token -> token.claim("oid", ADMIN_OBJECT_ID))))
                .andExpect(status().isForbidden());
    }
}
