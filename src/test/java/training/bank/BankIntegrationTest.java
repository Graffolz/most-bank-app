package training.bank;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:banktest;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc(printOnlyOnFailure = false, print = org.springframework.boot.test.autoconfigure.web.servlet.MockMvcPrint.NONE)
class BankIntegrationTest {
    @Autowired MockMvc api;
    @Autowired JdbcTemplate db;
    @Autowired ObjectMapper json;
    @Autowired JwtDecoder decoder;
    @Autowired AccountDAO accounts;
    @Autowired TransactionDeposit deposits;
    @Autowired BankCore bank;

    private ResultActions request(MockHttpServletRequestBuilder req, String token, Object body) throws Exception {
        if (token != null) req.header("Authorization", token);
        if (body != null) req.contentType("application/json").content(json.writeValueAsBytes(body));
        return api.perform(req);
    }

    private String login(String name) throws Exception {
        var password = UUID.randomUUID().toString();
        var input = Map.of("username", name, "password", password);
        request(post("/register"), null, input).andExpect(status().isCreated());
        assertNotEquals(password, db.queryForObject("SELECT password FROM users WHERE username=?", String.class, name));
        request(post("/register"), null, input).andExpect(status().isConflict());
        String auth = Base64.getEncoder().encodeToString((name + ":" + password).getBytes(StandardCharsets.UTF_8));
        String jwt = request(post("/authenticate"), "Basic " + auth, null).andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andReturn().getResponse().getContentAsString();
        var claims = decoder.decode(jwt);
        assertEquals(name, claims.getSubject());
        assertEquals(claims.getIssuedAt().plusSeconds(900), claims.getExpiresAt());
        return "Bearer " + jwt;
    }

    private String create(String token, String type) throws Exception {
        byte[] response = request(post("/accounts"), token, Map.of("type", type)).andExpect(status().isCreated())
                .andExpect(jsonPath("$.balance").value(0)).andExpect(jsonPath("$.type").value(type))
                .andReturn().getResponse().getContentAsByteArray();
        String id = json.readTree(response).get("id").asText();
        assertTrue(id.matches("001[0-9]{6}"));
        return "/accounts/" + id;
    }

    @Test void accessAndDocumentation() throws Exception {
        api.perform(get("/me")).andExpect(status().isUnauthorized());
        api.perform(get("/accounts")).andExpect(status().isUnauthorized());
        api.perform(post("/authenticate")).andExpect(status().isUnauthorized());
        request(post("/authenticate"), "Basic ???", null).andExpect(status().isUnauthorized());
        request(post("/register"), null, Map.of("username", "invalid", "password", "short"))
                .andExpect(status().isBadRequest());
        api.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/accounts/{id}/transactions']").exists())
                .andExpect(jsonPath("$.components.securitySchemes.login.scheme").value("basic"))
                .andExpect(jsonPath("$.paths['/authenticate'].post.security[0].login").isArray())
                .andExpect(jsonPath("$.paths['/me'].get.security[0].bearer").isArray())
                .andExpect(jsonPath("$.components.securitySchemes.bearer.scheme").value("bearer"));
        String token = login("first");
        request(get("/me"), token, null).andExpect(status().isOk()).andExpect(jsonPath("$.username").value("first"));
        request(get("/me"), token + "a", null).andExpect(status().isUnauthorized());
    }

    @Test void ownerCanTransferWithoutReadingRecipientsData() throws Exception {
        String alice = login("alice");
        String bob = login("bob");
        String source = create(alice, "CHECKING");
        String target = create(bob, "SAVING");
        var cash = Map.of("amount", new BigDecimal("37.52"));
        request(get(source), bob, null).andExpect(status().isNotFound());
        request(get(source + "/transactions"), bob, null).andExpect(status().isNotFound());
        request(delete(source), bob, null).andExpect(status().isNotFound());
        request(post(source + "/deposit"), bob, cash).andExpect(status().isNotFound());
        request(post(source + "/deposit"), alice, cash).andExpect(status().isOk());
        request(post(source + "/withdraw"), bob, cash).andExpect(status().isNotFound());
        request(delete(source), alice, null).andExpect(status().isConflict());
        String dest = target.substring(target.lastIndexOf('/') + 1);
        var transfer = Map.of("amount", new BigDecimal("12.51"), "destination_account_id", dest);
        request(post(source + "/transfer"), bob, transfer).andExpect(status().isNotFound());
        request(post(source + "/transfer"), alice, transfer).andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(25.01));
        request(get(target), alice, null).andExpect(status().isNotFound());
        request(get(target), bob, null).andExpect(jsonPath("$.balance").value(12.51));
        request(get("/accounts"), bob, null).andExpect(jsonPath("$.length()").value(1));
        request(get(source + "/transactions"), alice, null).andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[1].operation").value("WITHDRAW"));
        request(get(target + "/transactions"), bob, null).andExpect(jsonPath("$[0].operation").value("DEPOSIT"));
        request(post(source + "/withdraw"), alice, Map.of("amount", new BigDecimal("25.01"))).andExpect(status().isOk());
        request(delete(source), alice, null).andExpect(status().isOk());
        request(get(source), alice, null).andExpect(status().isNotFound());
        request(get("/accounts"), alice, null).andExpect(jsonPath("$.length()").value(0));
    }

    @Test void invalidOperationsDoNotChangeBalances() throws Exception {
        String token = login("limits");
        String fixed = create(token, "FIXED");
        String current = create(token, "SAVING");
        request(post("/accounts"), token, Map.of("type", "OTHER")).andExpect(status().isBadRequest());
        request(post("/accounts"), token, Map.of("type", "SAVING", "clientID", "other"))
                .andExpect(status().isBadRequest());
        for (String amount : new String[]{"0", "-1", "1.001", "100000000000000000"}) {
            request(post(current + "/deposit"), token, Map.of("amount", new BigDecimal(amount)))
                    .andExpect(status().isBadRequest());
        }
        request(post(fixed + "/deposit"), token, Map.of("amount", 20)).andExpect(status().isOk());
        request(post(fixed + "/withdraw"), token, Map.of("amount", 5)).andExpect(status().isBadRequest());
        request(post(current + "/withdraw"), token, Map.of("amount", 1)).andExpect(status().isBadRequest());
        request(post(current + "/transfer"), token, Map.of("amount", 1, "destination_account_id", "999999"))
                .andExpect(status().isNotFound());
        request(get(current), token, null).andExpect(jsonPath("$.balance").value(0));
        request(get(fixed), token, null).andExpect(jsonPath("$.balance").value(20));
        request(get(current + "/transactions"), token, null).andExpect(jsonPath("$.length()").value(0));
    }

    @Test void staleUpdateCannotOverwriteDeposit() {
        var old = bank.createNewAccount(AccountType.SAVING, "simulation");
        deposits.execute(old, BigDecimal.TEN);
        assertThrows(IllegalStateException.class, () -> deposits.execute(old, BigDecimal.ONE));
        assertEquals(new BigDecimal("10.00"), accounts.getClientAccount("simulation", old.getId()).getBalance());
    }
}
