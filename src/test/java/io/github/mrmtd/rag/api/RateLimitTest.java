package io.github.mrmtd.rag.api;

import io.github.mrmtd.rag.dto.AskResponse;
import io.github.mrmtd.rag.service.RagService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.List;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Over the limit, /api/ask answers a readable 429 and never reaches OpenAI. */
@WebMvcTest(AskController.class)
@TestPropertySource(properties = {"app.rate-limit.per-day=2", "app.cors.allowed-origins=http://localhost:5173"})
class RateLimitTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private RagService ragService;

    @Test
    void answers429WithCorsHeadersOverTheLimit() throws Exception {
        when(ragService.ask("hi")).thenReturn(new AskResponse("ok", List.of()));

        // Preflights are free.
        for (int i = 0; i < 5; i++) {
            mvc.perform(options("/api/ask")
                            .header(HttpHeaders.ORIGIN, "http://localhost:5173")
                            .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST"))
                    .andExpect(status().isOk());
        }
        mvc.perform(ask()).andExpect(status().isOk());
        mvc.perform(ask()).andExpect(status().isOk());
        mvc.perform(ask())
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists(HttpHeaders.RETRY_AFTER))
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:5173"))
                .andExpect(jsonPath("$.detail").value("This demo has reached its daily limit. Please try again tomorrow."));
        verify(ragService, times(2)).ask("hi");
    }

    private static MockHttpServletRequestBuilder ask() {
        return post("/api/ask")
                .header(HttpHeaders.ORIGIN, "http://localhost:5173")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"question\":\"hi\"}");
    }
}
