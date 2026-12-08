package com.caminomortal;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Prueba de integracion de extremo a extremo: ejercita los controladores, la
 * seguridad (filtro JWT), el servicio, el mapper y el motor del juego completos
 * sobre la base de datos H2.
 *
 * <p>Los cuerpos JSON se arman como texto y las respuestas se leen con JsonPath para
 * no depender de un bean ObjectMapper concreto (Spring Boot 4 usa Jackson 3).</p>
 */
@SpringBootTest
@AutoConfigureMockMvc
class CaminoMortalIntegrationTest {

    @Autowired
    private MockMvc mvc;

    private String json(String... keyValuePairs) {
        StringBuilder sb = new StringBuilder("{");
        for (int i = 0; i < keyValuePairs.length; i += 2) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append('"').append(keyValuePairs[i]).append("\":\"").append(keyValuePairs[i + 1]).append('"');
        }
        return sb.append('}').toString();
    }

    private String registerAndGetToken(String username) throws Exception {
        MvcResult result = mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("username", username, "password", "secreta1")))
                .andExpect(status().isCreated())
                .andReturn();
        return JsonPath.read(result.getResponse().getContentAsString(), "$.token");
    }

    private String createGame(String token, String clan) throws Exception {
        MvcResult result = mvc.perform(post("/api/games")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("clan", clan)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.board.length()").value(31))
                .andExpect(jsonPath("$.clans.length()").value(4))
                .andReturn();
        return JsonPath.read(result.getResponse().getContentAsString(), "$.gameId");
    }

    @Test
    void fullFlowRegisterCreateGameAndPlayTurn() throws Exception {
        String token = registerAndGetToken("jugador_flujo");
        String gameId = createGame(token, "LIU_KANG");

        mvc.perform(get("/api/games/" + gameId).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.awaitingHuman").value(true));

        mvc.perform(post("/api/games/" + gameId + "/turns")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("fighterId", "LIU_KANG-1", "pathDie", "D4", "battleDie", "D6")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.recentEvents").isArray());
    }

    @Test
    void loginSucceedsAfterRegister() throws Exception {
        registerAndGetToken("jugador_login_ok");
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("username", "jugador_login_ok", "password", "secreta1")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andExpect(jsonPath("$.username").value("jugador_login_ok"));
    }

    @Test
    void registerRejectsDuplicateUsername() throws Exception {
        registerAndGetToken("jugador_duplicado");
        mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("username", "jugador_duplicado", "password", "secreta1")))
                .andExpect(status().isConflict());
    }

    @Test
    void loginWithWrongPasswordReturnsUnauthorized() throws Exception {
        registerAndGetToken("jugador_login");
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("username", "jugador_login", "password", "incorrecta")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void registerWithBlankUsernameReturnsBadRequest() throws Exception {
        mvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("username", "", "password", "secreta1")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void gameEndpointsRequireAuthentication() throws Exception {
        MvcResult result = mvc.perform(post("/api/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("clan", "LIU_KANG")))
                .andReturn();
        assertThat(result.getResponse().getStatus()).isGreaterThanOrEqualTo(400);
        assertThat(result.getResponse().getStatus()).isLessThan(500);
    }

    @Test
    void submitTurnWithForeignFighterReturnsBadRequest() throws Exception {
        String token = registerAndGetToken("jugador_ajeno");
        String gameId = createGame(token, "LIU_KANG");

        mvc.perform(post("/api/games/" + gameId + "/turns")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json("fighterId", "RAIDEN-1")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void unknownGameReturnsNotFound() throws Exception {
        String token = registerAndGetToken("jugador_inexistente");
        mvc.perform(get("/api/games/" + UUID.randomUUID())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }

    @Test
    void accessingAnotherUsersGameReturnsForbidden() throws Exception {
        String ownerToken = registerAndGetToken("propietario");
        String gameId = createGame(ownerToken, "SCORPION");

        String intruderToken = registerAndGetToken("intruso");
        mvc.perform(get("/api/games/" + gameId)
                        .header("Authorization", "Bearer " + intruderToken))
                .andExpect(status().isForbidden());
    }
}
