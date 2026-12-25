package com.example.employee;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class EmployeeApiIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    private static final String VALID = """
        {"name":"John Smith","email":"john@example.com","department":"IT","salary":85000}
        """;

    @Test
    void employeeLifecycle() throws Exception {
        String response = mvc.perform(post("/api/employees").contentType("application/json").content(VALID))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.name").value("John Smith"))
                .andReturn().getResponse().getContentAsString();
        long id = mapper.readTree(response).get("id").asLong();

        mvc.perform(post("/api/employees").contentType("application/json").content(VALID))
                .andExpect(status().isConflict()).andExpect(jsonPath("$.status").value(409));

        mvc.perform(get("/api/employees")).andExpect(status().isOk()).andExpect(jsonPath("$").isArray());
        mvc.perform(get("/api/employees/{id}", id)).andExpect(status().isOk()).andExpect(jsonPath("$.id").value(id));
        mvc.perform(put("/api/employees/{id}", id).contentType("application/json")
                        .content(VALID.replace("85000", "90000")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.salary").value(90000));

        mvc.perform(delete("/api/employees/{id}", id)).andExpect(status().isNoContent()).andExpect(content().string(""));
        mvc.perform(get("/api/employees/{id}", id)).andExpect(status().isNotFound()).andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void contractValidation() throws Exception {
        mvc.perform(post("/api/employees").contentType("application/json").content("{}"))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.errors").isMap());
        mvc.perform(post("/api/employees").contentType("application/json").content(VALID.replace("John Smith", "   ")))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/employees").contentType("application/json").content(VALID.replace("john@example.com", "not-an-email")))
                .andExpect(status().isBadRequest());
        mvc.perform(post("/api/employees").contentType("application/json").content(VALID.replace("85000", "85000.001")))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/api/employees/0")).andExpect(status().isBadRequest());
        mvc.perform(get("/api/employees/abc")).andExpect(status().isBadRequest());
    }

    @Test
    void documentationUsesOriginalYaml() throws Exception {
        mvc.perform(get("/openapi.yaml")).andExpect(status().isOk())
                .andExpect(content().string(containsString("operationId: createEmployee")));
        mvc.perform(get("/v3/api-docs/swagger-config")).andExpect(status().isOk())
                .andExpect(jsonPath("$.url").value("/openapi.yaml"));
        mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/employees'].post.operationId").value("createEmployee"));
    }
}
