package com.riches;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Regression: a missing binary asset must be a JSON 404, never a 500. */
@SpringBootTest
@AutoConfigureMockMvc
class StaticResourceErrorTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void missingPngReturnsStructured404() throws Exception {
        mockMvc.perform(get("/assets/does-not-exist.png"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("RESOURCE_NOT_FOUND"))
                .andExpect(jsonPath("$.retryable").value(false))
                .andExpect(jsonPath("$.correlationId").isNotEmpty());
    }

    @Test
    void existingMapAssetIsServed() throws Exception {
        mockMvc.perform(get("/assets/55map.png"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.IMAGE_PNG));
    }
}
