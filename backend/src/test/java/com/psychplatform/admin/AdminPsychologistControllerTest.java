package com.psychplatform.admin;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import com.psychplatform.auth.EmailAlreadyUsedException;
import com.psychplatform.config.SecurityConfig;

@WebMvcTest(AdminPsychologistController.class)
@Import(SecurityConfig.class)
class AdminPsychologistControllerTest {

    private static final String URL = "/api/v1/admin/psychologists";
    private static final String VALID_BODY = """
            {"fullName": "Tiago Moreira", "specialty": "Trauma", "bio": "",
             "email": "tiago@clinic.test", "password": "tiago-dev-password"}
            """;

    @Autowired
    MockMvc mvc;

    @MockitoBean
    AdminPsychologistService service;

    private static RequestPostProcessor as(String role) {
        return jwt().authorities(new SimpleGrantedAuthority("ROLE_" + role));
    }

    @Test
    void admin_createsPsychologist_201() throws Exception {
        when(service.create(any())).thenReturn(
                new AdminPsychologistResponse(4L, "Tiago Moreira", "Trauma", "tiago@clinic.test"));

        mvc.perform(post(URL).with(as("ADMIN")).contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.email").value("tiago@clinic.test"));
    }

    @Test
    void psychologist_cannotCreatePsychologists_403() throws Exception {
        mvc.perform(post(URL).with(as("PSYCHOLOGIST")).contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isForbidden());
    }

    @Test
    void patient_cannotListPsychologistLogins_403() throws Exception {
        mvc.perform(get(URL).with(as("PATIENT")))
                .andExpect(status().isForbidden());
    }

    @Test
    void invalidBody_400WithFieldErrors() throws Exception {
        mvc.perform(post(URL).with(as("ADMIN")).contentType(MediaType.APPLICATION_JSON).content("""
                        {"fullName": "", "specialty": "", "email": "nope", "password": "short"}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.fullName").exists())
                .andExpect(jsonPath("$.errors.specialty").exists())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.password").exists());
    }

    @Test
    void takenEmail_409() throws Exception {
        when(service.create(any())).thenThrow(new EmailAlreadyUsedException());

        mvc.perform(post(URL).with(as("ADMIN")).contentType(MediaType.APPLICATION_JSON).content(VALID_BODY))
                .andExpect(status().isConflict());
    }
}
