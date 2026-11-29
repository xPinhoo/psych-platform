package com.psychplatform.psychologist;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.psychplatform.config.SecurityConfig;

/** The three outcomes every protected endpoint must get right: 200, 401, 403. */
@WebMvcTest(PsychologistDashboardController.class)
@Import(SecurityConfig.class)
class PsychologistDashboardControllerTest {

    private static final String URL = "/api/v1/psychologist/dashboard";

    @Autowired
    MockMvc mvc;

    @MockitoBean
    PsychologistService service;

    @Test
    void psychologist_gets200() throws Exception {
        when(service.dashboardFor(7L)).thenReturn(new DashboardResponse(1L, "Ana Ribeiro", "CBT"));

        mvc.perform(get(URL).with(jwt()
                        .jwt(j -> j.subject("7"))
                        // jwt() skips our JwtAuthenticationConverter, so we set the authority directly.
                        .authorities(new SimpleGrantedAuthority("ROLE_PSYCHOLOGIST"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.fullName").value("Ana Ribeiro"));
    }

    @Test
    void patient_gets403Problem() throws Exception {
        mvc.perform(get(URL).with(jwt()
                        .jwt(j -> j.subject("8"))
                        .authorities(new SimpleGrantedAuthority("ROLE_PATIENT"))))
                .andExpect(status().isForbidden())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(403));
    }

    @Test
    void noToken_gets401ProblemWithBearerChallenge() throws Exception {
        mvc.perform(get(URL))
                .andExpect(status().isUnauthorized())
                .andExpect(header().string("WWW-Authenticate", "Bearer"))
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.detail").value("A valid access token is required"));
    }
}
