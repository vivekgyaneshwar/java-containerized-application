package wealthmanagement.security;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import wealthmanagement.api.ApiController;
import wealthmanagement.client.ClientService;
import wealthmanagement.dashboard.DashboardService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@WebMvcTest(ApiController.class)
@Import(SecurityConfiguration.class)
@TestPropertySource(properties = {
        "wealthmanagement.security.username=advisor",
        "wealthmanagement.security.password=test-password-123",
        "wealthmanagement.security.jwt.issuer-uri=https://issuer.example.test",
        "wealthmanagement.security.jwt.audience=wealthmanagement-api",
        "wealthmanagement.security.jwt.required-scope=wealth.api"
})
class SecurityConfigurationTest {

    private static final String VALID_CLIENT_JSON = """
            {
              "name": "Sample Client",
              "email": "sample@example.test",
              "phone": "",
              "riskProfile": "MODERATE",
              "status": "ACTIVE",
              "totalAssets": 1000,
              "ytdReturn": 1.25,
              "nextReview": null
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ClientService clientService;

    @MockitoBean
    private DashboardService dashboardService;

    @MockitoBean
    private JwtDecoder jwtDecoder;

    @Test
    void apiRequiresAnAuthenticatedAdvisor() throws Exception {
        mockMvc.perform(get("/api/clients"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void authenticatedAdvisorCanAccessApi() throws Exception {
        when(clientService.findAll()).thenReturn(List.of());
        MockHttpSession session = login();

        mockMvc.perform(get("/api/clients").session(session))
                .andExpect(status().isOk());
    }

    @Test
    void jwtWithRequiredScopeCanAccessApi() throws Exception {
        when(clientService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/clients")
                        .with(jwt().authorities(new SimpleGrantedAuthority("SCOPE_wealth.api"))))
                .andExpect(status().isOk());
    }

    @Test
    void jwtWithoutRequiredScopeIsForbidden() throws Exception {
        mockMvc.perform(get("/api/clients")
                        .with(jwt().authorities(new SimpleGrantedAuthority("SCOPE_other"))))
                .andExpect(status().isForbidden());
    }

    @Test
    void bearerTokenMutationDoesNotRequireSessionCsrfToken() throws Exception {
        mockMvc.perform(post("/api/clients")
                        .with(jwt().authorities(new SimpleGrantedAuthority("SCOPE_wealth.api")))
                        .contentType("application/json")
                        .content(VALID_CLIENT_JSON))
                .andExpect(status().isCreated());
    }

    @Test
    void loginRejectsInvalidPassword() throws Exception {
        mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "advisor")
                        .param("password", "incorrect-password"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    void apiMutationRequiresCsrfToken() throws Exception {
        MockHttpSession session = login();

        mockMvc.perform(post("/api/clients")
                        .session(session)
                        .contentType("application/json")
                        .content(VALID_CLIENT_JSON))
                .andExpect(status().isForbidden());
    }

    private MockHttpSession login() throws Exception {
        MvcResult result = mockMvc.perform(post("/login")
                        .with(csrf())
                        .param("username", "advisor")
                        .param("password", "test-password-123"))
                .andExpect(status().is3xxRedirection())
                .andReturn();
        return (MockHttpSession) result.getRequest().getSession(false);
    }
}
