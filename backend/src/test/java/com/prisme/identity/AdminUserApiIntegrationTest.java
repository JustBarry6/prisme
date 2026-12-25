package com.prisme.identity;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.prisme.identity.application.UserDirectory;
import com.prisme.support.PostgresTestContainer;
import com.prisme.support.TestUsers;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** Access control and validation of the user administration; Keycloak itself is replaced. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import(PostgresTestContainer.class)
class AdminUserApiIntegrationTest {

    private static final String USERS = "/api/v1/admin/users";
    private static final String NEW_USER = """
            {"username": "%s", "firstName": "New", "lastName": "User", "email": "new@example.com", "role": "HANDLER"}""";

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private UserDirectory directory;

    @Test
    void administratorsCreateAccounts() throws Exception {
        UUID id = UUID.randomUUID();
        when(directory.create(any(), any())).thenReturn(id);

        mvc.perform(post(USERS)
                        .with(TestUsers.admin().token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(NEW_USER.formatted("new.user")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(id.toString()))
                .andExpect(jsonPath("$.temporaryPassword").isNotEmpty());
    }

    @Test
    void invalidUsernamesAreRejected() throws Exception {
        mvc.perform(post(USERS)
                        .with(TestUsers.admin().token())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(NEW_USER.formatted("Élodie Martin")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.username").isNotEmpty());
        verifyNoInteractions(directory);
    }

    @Test
    void otherRolesCannotManageAccounts() throws Exception {
        for (TestUsers user : new TestUsers[] {TestUsers.customer(), TestUsers.handler(), TestUsers.seniorHandler()}) {
            mvc.perform(post(USERS)
                            .with(user.token())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(NEW_USER.formatted("new.user")))
                    .andExpect(status().isForbidden());
            mvc.perform(put(USERS + "/{id}/role", user.id())
                            .with(user.token())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"role\": \"ADMIN\"}"))
                    .andExpect(status().isForbidden());
            mvc.perform(post(USERS + "/{id}/password-reset", UUID.randomUUID()).with(user.token()))
                    .andExpect(status().isForbidden());
        }
        verifyNoInteractions(directory);
    }
}
