package ru.bsuedu.cad.lab;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@EnabledIfEnvironmentVariable(named = "LAB_TEST_DB_URL", matches = ".+")
@SpringBootTest(properties = {"spring.datasource.url=${LAB_TEST_DB_URL}", "lab.password.user=UserLab3!",
        "lab.password.moderator=ModLab3!", "lab.password.catalog=CatalogLab3!"})
@AutoConfigureMockMvc
class ApiWorkflowTest {
    @Autowired private MockMvc mvc;
    @Autowired private ObjectMapper json;

    @Test
    void requiresBasicAuthenticationAndRejectsAnUnrelatedRole() throws Exception {
        mvc.perform(get("/api")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api").with(httpBasic("user", "wrong"))).andExpect(status().isUnauthorized());
        mvc.perform(get("/api").with(httpBasic("catalog", "CatalogLab3!"))).andExpect(status().isForbidden());
        mvc.perform(get("/api/history").with(httpBasic("user", "UserLab3!"))).andExpect(status().isForbidden());
    }

    @Test
    void writesThroughTheRepositoryAndEnforcesModeratorAndCsrfRequirements() throws Exception {
        String draft = json.writeValueAsString(new TaskDraft("Сверить остатки, секция A:12", "Склад \"Север\"",
                Priority.HIGH, "Поставки"));
        var create = mvc.perform(post("/api").with(httpBasic("user", "UserLab3!")).with(csrf().asHeader())
                        .contentType(MediaType.APPLICATION_JSON).content(draft))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.priority").value("HIGH"))
                .andExpect(jsonPath("$.author").value("user")).andExpect(jsonPath("$.createdAt").isString())
                .andReturn();
        long id = json.readTree(create.getResponse().getContentAsByteArray()).get("id").asLong();
        mvc.perform(delete("/api/{id}", id).with(httpBasic("user", "UserLab3!")).with(csrf().asHeader()))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/api/{id}", id).with(httpBasic("moderator", "ModLab3!")))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/api/{id}", id).with(httpBasic("moderator", "ModLab3!")).with(csrf().asHeader()))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/history").with(httpBasic("moderator", "ModLab3!")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.changes[0].taskId").value(id));
    }
}
