package br.com.supermercados.prices;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.com.supermercados.prices.support.PostgresTestDatabase;
import br.com.supermercados.prices.support.SignedInAccounts;
import br.com.supermercados.prices.support.SignedInAccounts.Account;
import jakarta.persistence.EntityManager;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

/** "Minhas compras": a named checklist of any items, with no prices or stores involved. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ChecklistIntegrationTests {

    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper json;
    @Autowired private JdbcTemplate jdbc;
    @Autowired private EntityManager entityManager;

    private SignedInAccounts accounts;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        PostgresTestDatabase.register(registry);
    }

    @BeforeEach
    void setUp() {
        accounts = new SignedInAccounts(mvc, json, jdbc, entityManager);
    }

    @Test
    void freeAccountNamesAPurchaseAddsAnyItemsAndChecksThemOff() throws Exception {
        Account account = accounts.free();
        String checklist = checklist(account, "Churrasco de sábado");
        String charcoal = item(account, checklist, "Carvão", 2);
        item(account, checklist, "Pão de alho", 1);

        accounts.perform(put("/api/v1/checklists/" + checklist + "/items/" + charcoal + "/check"), account)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.checkedAt").isNotEmpty());

        accounts.perform(get("/api/v1/checklists/" + checklist), account)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Churrasco de sábado"))
                .andExpect(jsonPath("$.items.length()").value(2))
                .andExpect(jsonPath("$.items[0].name").value("Carvão"))
                .andExpect(jsonPath("$.items[0].quantity").value(2))
                .andExpect(jsonPath("$.items[0].checkedAt").isNotEmpty())
                .andExpect(jsonPath("$.items[1].name").value("Pão de alho"))
                .andExpect(jsonPath("$.items[1].checkedAt").isEmpty());

        accounts.perform(get("/api/v1/checklists"), account)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].itemCount").value(2))
                .andExpect(jsonPath("$[0].checkedCount").value(1));
    }

    @Test
    void sameItemTwiceIsRefusedAndQuantityChangesInstead() throws Exception {
        Account account = accounts.free();
        String checklist = checklist(account, "Feira");
        String milk = item(account, checklist, "Leite", 1);

        accounts.perform(post("/api/v1/checklists/" + checklist + "/items")
                        .content(accounts.write(Map.of("name", " leite ", "quantity", 3))), account)
                .andExpect(status().isConflict());

        accounts.perform(put("/api/v1/checklists/" + checklist + "/items/" + milk)
                        .content(accounts.write(Map.of("quantity", 3))), account)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantity").value(3));
    }

    @Test
    void uncheckingEverythingLetsThePurchaseBeReused() throws Exception {
        Account account = accounts.free();
        String checklist = checklist(account, "Compra do mês");
        String rice = item(account, checklist, "Arroz 5 kg", 1);
        accounts.perform(put("/api/v1/checklists/" + checklist + "/items/" + rice + "/check"), account)
                .andExpect(status().isOk());

        accounts.perform(delete("/api/v1/checklists/" + checklist + "/checks"), account)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].checkedAt").isEmpty());
    }

    @Test
    void renamingRemovingAndDeletingAPurchase() throws Exception {
        Account account = accounts.free();
        String checklist = checklist(account, "Mercado");
        String soap = item(account, checklist, "Sabão em pó", 1);

        accounts.perform(put("/api/v1/checklists/" + checklist)
                        .content(accounts.write(Map.of("name", "Limpeza"))), account)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Limpeza"));

        accounts.perform(delete("/api/v1/checklists/" + checklist + "/items/" + soap), account)
                .andExpect(status().isNoContent());

        accounts.perform(delete("/api/v1/checklists/" + checklist), account)
                .andExpect(status().isNoContent());

        accounts.perform(get("/api/v1/checklists/" + checklist), account)
                .andExpect(status().isNotFound());
    }

    @Test
    void anotherAccountCannotSeeOrChangeThePurchase() throws Exception {
        Account owner = accounts.free();
        Account stranger = accounts.free();
        String checklist = checklist(owner, "Só minha");
        String item = item(owner, checklist, "Café", 1);

        accounts.perform(get("/api/v1/checklists/" + checklist), stranger)
                .andExpect(status().isNotFound());

        accounts.perform(put("/api/v1/checklists/" + checklist + "/items/" + item + "/check"), stranger)
                .andExpect(status().isNotFound());

        accounts.perform(get("/api/v1/checklists"), stranger)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void blankNamesAreRefused() throws Exception {
        Account account = accounts.free();

        accounts.perform(post("/api/v1/checklists").content(accounts.write(Map.of("name", "  "))), account)
                .andExpect(status().isBadRequest());
    }

    @Test
    void dataExportIncludesThePurchases() throws Exception {
        Account account = accounts.free();
        String checklist = checklist(account, "Aniversário");
        item(account, checklist, "Velas", 1);
        entityManager.flush();

        accounts.perform(get("/api/v1/users/me/export"), account)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.minhasCompras[0].nome").value("Aniversário"))
                .andExpect(jsonPath("$.minhasCompras[0].itens[0].item").value("Velas"));
    }

    private String checklist(Account account, String name) throws Exception {
        return accounts.read(accounts.perform(post("/api/v1/checklists")
                        .content(accounts.write(Map.of("name", name))), account)
                .andExpect(status().isCreated())).path("id").asString();
    }

    private String item(Account account, String checklist, String name, int quantity) throws Exception {
        return accounts.read(accounts.perform(post("/api/v1/checklists/" + checklist + "/items")
                        .content(accounts.write(Map.of("name", name, "quantity", quantity))), account)
                .andExpect(status().isCreated())).path("id").asString();
    }
}
