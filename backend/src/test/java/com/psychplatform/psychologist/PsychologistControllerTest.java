package com.psychplatform.psychologist;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.psychplatform.common.NotFoundException;
import com.psychplatform.config.SecurityConfig;

/** Web-layer slice test: only the controller + JSON/HTTP handling is loaded, the service is mocked. */
@WebMvcTest(PsychologistController.class)
@Import(SecurityConfig.class) // public endpoint: must work WITHOUT a token
class PsychologistControllerTest {

    @Autowired
    MockMvc mvc;

    @MockitoBean
    PsychologistService service;

    @Test
    void list_returnsJsonArray() throws Exception {
        when(service.findAll()).thenReturn(List.of(
                new PsychologistResponse(1L, "Ana Ribeiro", "CBT", "bio")));

        mvc.perform(get("/api/v1/psychologists"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].fullName").value("Ana Ribeiro"));
    }

    @Test
    void get_returns404ProblemWhenMissing() throws Exception {
        when(service.findById(99L)).thenThrow(new NotFoundException("Psychologist 99 not found"));

        mvc.perform(get("/api/v1/psychologists/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.detail").value("Psychologist 99 not found"));
    }
}
