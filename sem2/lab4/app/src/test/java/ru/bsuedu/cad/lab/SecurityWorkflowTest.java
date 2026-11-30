package ru.bsuedu.cad.lab;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@EnabledIfEnvironmentVariable(named = "LAB_TEST_DB_URL", matches = ".+")
@SpringBootTest(properties = {"lab.password.user=UserLab3!", "spring.datasource.url=${LAB_TEST_DB_URL}"})
@AutoConfigureMockMvc
class SecurityWorkflowTest {
    @Autowired
    private MockMvc mvc;

    @Autowired
    private TaskService tasks;

    @Test
    void redirectsAnonymousVisitorsAndAuthenticatesCorrectCredentials() throws Exception {
        mvc.perform(get("/tasks"))
                .andExpect(status().isFound())
                .andExpect(redirectedUrl("http://localhost/login"));
        mvc.perform(formLogin().user("user").password("UserLab3!"))
                .andExpect(authenticated().withRoles("USER"));
        mvc.perform(formLogin().user("user").password("incorrect"))
                .andExpect(unauthenticated())
                .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    void userCreatesTasksAndOnlyModeratorCanManageThem() throws Exception {
        String title = "Проверить остатки " + UUID.randomUUID();
        mvc.perform(post("/tasks").with(user("user").roles("USER")).with(csrf()).param("title", title))
                .andExpect(redirectedUrl("/tasks"));
        long id = tasks.findAll().stream().filter(task -> task.getTitle().equals(title)).findFirst().orElseThrow().getId();
        mvc.perform(get("/tasks").with(user("user").roles("USER")))
                .andExpect(content().string(containsString(title)))
                .andExpect(content().string(not(containsString("/tasks/" + id + "/delete"))));
        mvc.perform(post("/tasks/{id}/status", id).with(user("user").roles("USER")).with(csrf())
                        .param("completed", "true"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/tasks/{id}/delete", id).with(user("user").roles("USER")).with(csrf()))
                .andExpect(status().isForbidden());
        mvc.perform(post("/tasks/{id}/status", id).with(user("moderator").roles("MODERATOR"))
                        .param("completed", "true"))
                .andExpect(status().isForbidden());
        mvc.perform(post("/tasks/{id}/status", id).with(user("moderator").roles("MODERATOR")).with(csrf())
                        .param("completed", "true"))
                .andExpect(redirectedUrl("/tasks"));
        mvc.perform(get("/tasks").with(user("user").roles("USER")))
                .andExpect(content().string(containsString("Выполнена")));
        mvc.perform(post("/tasks/{id}/delete", id).with(user("moderator").roles("MODERATOR")).with(csrf()))
                .andExpect(redirectedUrl("/tasks"));
        mvc.perform(get("/tasks").with(user("user").roles("USER")))
                .andExpect(content().string(not(containsString(title))));
    }

    @Test
    void onlyCatalogRoleCanViewAndDownloadProducts() throws Exception {
        mvc.perform(get("/").with(user("catalog").roles("CATALOG")))
                .andExpect(redirectedUrl("/catalog"));
        mvc.perform(get("/catalog").with(user("catalog").roles("CATALOG")))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Всего товаров: 10")));
        mvc.perform(get("/catalog/html").with(user("catalog").roles("CATALOG")))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"products.html\""))
                .andExpect(content().string(containsString("Сухой корм для собак")));
        mvc.perform(get("/catalog/html").with(user("user").roles("USER")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/catalog").with(user("moderator").roles("MODERATOR")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/tasks").with(user("catalog").roles("CATALOG")))
                .andExpect(status().isForbidden());
    }
}
