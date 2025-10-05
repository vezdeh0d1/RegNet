package de.sopro.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class LoginControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void unauthenticatedUser_shouldReturnError() throws Exception {
        mockMvc.perform(get("/api/login"))
                .andExpect(status().isUnauthorized()); // weil SecurityConfig sagt: anyRequest -> authenticated
    }

    @Test
    @WithMockUser(username = "user1", roles = {"USER"})
    void loginAsUser_shouldReturnUserInfo() throws Exception {
        mockMvc.perform(get("/api/login"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("user1"))
                .andExpect(jsonPath("$.role").value("user"))
                .andExpect(jsonPath("$.userID").value(3))
                .andExpect(jsonPath("$.targetPath").value("/login/user/3"));
    }

    @Test
    @WithMockUser(username = "admin2", roles = {"ADMIN"})
    void loginAsAdmin_shouldReturnAdminInfo() throws Exception {
        mockMvc.perform(get("/api/login"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("admin2"))
                .andExpect(jsonPath("$.role").value("admin"))
                .andExpect(jsonPath("$.userID").value(2))
                .andExpect(jsonPath("$.targetPath").value("/login/admin/2"));
    }

    @Test
    @WithMockUser(username = "reporter", roles = {"REPORTER"})
    void loginAsReporter_shouldReturnReporterInfo() throws Exception {
        mockMvc.perform(get("/api/login"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("reporter"))
                .andExpect(jsonPath("$.role").value("reporter"))
                .andExpect(jsonPath("$.userID").value(5))
                .andExpect(jsonPath("$.targetPath").value("/login/reporter/5"));
    }

    @Test
    @WithMockUser(username = "user1", roles = {"USER"})
    void user_shouldNotAccessReporterEndpoint() throws Exception {
        mockMvc.perform(get("/api/login/reporter"))
                .andExpect(status().isForbidden());
    }
}
