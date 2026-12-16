package com.aegis.infrastructure.controller;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import com.aegis.infrastructure.service.ReportLifecycleService;
import com.aegis.infrastructure.service.StatusHistoryService;
import com.aegis.infrastructure.exception.InvalidStatusTransitionException;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:api;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa", "spring.datasource.password=",
        "spring.flyway.enabled=false", "spring.jpa.hibernate.ddl-auto=none",
        "app.uploads.dir=target/test-uploads"
})
@AutoConfigureMockMvc
class ApiSecurityIntegrationTest {
    @Autowired MockMvc mvc;
    @MockBean ReportLifecycleService lifecycleService;
    @MockBean StatusHistoryService historyService;

    @Test
    void healthIsPublic() throws Exception {
        mvc.perform(get("/api/health")).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void fiveRoleEndpointsAcceptOnlyMatchingRole() throws Exception {
        String[] roles = {"ADMIN", "OFFICER", "CITIZEN", "SUPERVISOR", "WORKER"};
        for (String role : roles) {
            mvc.perform(get("/api/protected/" + role.toLowerCase()).with(user("user").authorities(
                    new SimpleGrantedAuthority("ROLE_" + role))))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.role").value(role));
        }
    }

    @Test
    void roleMismatchIsForbiddenAndAnonymousIsUnauthorized() throws Exception {
        mvc.perform(get("/api/protected/admin").with(user("citizen").roles("CITIZEN")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/assets")).andExpect(status().isUnauthorized());
    }

    @Test
    void citizenCannotTransitionAndMalformedTransitionIsRejected() throws Exception {
        mvc.perform(patch("/api/reports/1/status").with(user("citizen").roles("CITIZEN")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("{\"toStatus\":\"UNDER_REVIEW\"}"))
                .andExpect(status().isForbidden());
        mvc.perform(patch("/api/reports/1/status").with(user("officer").roles("OFFICER")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("{\"toStatus\":\"unknown\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void invalidLifecycleTransitionReturnsConflict() throws Exception {
        doThrow(new InvalidStatusTransitionException("Invalid status transition"))
                .when(lifecycleService).transition(eq(1L), any(), any(), eq("officer"));
        mvc.perform(patch("/api/reports/1/status").with(user("officer").roles("OFFICER")).with(csrf())
                .contentType(MediaType.APPLICATION_JSON).content("{\"toStatus\":\"VERIFIED\"}"))
                .andExpect(status().isConflict());
    }
}
