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
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MvcResult;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.mockito.ArgumentMatchers.isNull;
import java.util.List;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.aegis.infrastructure.dto.ReportResponse;
import com.aegis.infrastructure.dto.ReportMapResponse;
import com.aegis.infrastructure.dto.AssetResponse;
import com.aegis.infrastructure.model.ReportStatus;
import com.aegis.infrastructure.model.WorkOrderPriority;
import com.aegis.infrastructure.model.AssetCategory;
import com.aegis.infrastructure.model.AssetCondition;
import com.aegis.infrastructure.service.ReportService;
import com.aegis.infrastructure.service.AssetService;
import com.aegis.infrastructure.repository.ReportRepository;

import com.aegis.infrastructure.service.ReportLifecycleService;
import com.aegis.infrastructure.service.StatusHistoryService;
import com.aegis.infrastructure.exception.InvalidStatusTransitionException;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:api;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa", "spring.datasource.password=",
        "spring.flyway.enabled=false", "spring.jpa.hibernate.ddl-auto=none"
})
@AutoConfigureMockMvc
class ApiSecurityIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired JdbcTemplate jdbc;
    @Autowired ObjectMapper objectMapper;
    @Autowired ReportRepository reportRepository;
    @MockBean ReportLifecycleService lifecycleService;
    @MockBean StatusHistoryService historyService;
    @MockBean ReportService reportService;
    @MockBean AssetService assetService;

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

    @Test
    void reportAndAssetFiltersReachServices() throws Exception {
        when(reportService.search(ReportStatus.ASSIGNED, WorkOrderPriority.HIGH, "road")).thenReturn(List.of());
        when(assetService.findByCategory(AssetCategory.ROAD)).thenReturn(List.of());
        mvc.perform(get("/api/reports").param("status", "ASSIGNED").param("priority", "HIGH")
                .param("category", "road").with(user("officer").roles("OFFICER")))
                .andExpect(status().isOk()).andExpect(content().json("[]"));
        mvc.perform(get("/api/assets").param("category", "ROAD").with(user("citizen").roles("CITIZEN")))
                .andExpect(status().isOk()).andExpect(content().json("[]"));
        verify(reportService).search(ReportStatus.ASSIGNED, WorkOrderPriority.HIGH, "road");
        verify(assetService).findByCategory(AssetCategory.ROAD);
    }

    @Test
    void mapEndpointReturnsLeafletCoordinateFields() throws Exception {
        when(reportService.mapReports()).thenReturn(List.of(new ReportMapResponse(7L, "Broken road",
                ReportStatus.ASSIGNED, "road", new java.math.BigDecimal("12.9"),
                new java.math.BigDecimal("77.6"))));
        mvc.perform(get("/api/reports/map").with(user("citizen").roles("CITIZEN")))
                .andExpect(status().isOk()).andExpect(jsonPath("$[0].id").value(7))
                .andExpect(jsonPath("$[0].title").value("Broken road"))
                .andExpect(jsonPath("$[0].status").value("Assigned"))
                .andExpect(jsonPath("$[0].category").value("road"))
                .andExpect(jsonPath("$[0].latitude").value(12.9))
                .andExpect(jsonPath("$[0].longitude").value(77.6));
    }

    @Test
    void reportRepositoryExecutesStatusPriorityCategoryAndCoordinateQueries() {
        jdbc.execute("create table if not exists reports (report_id bigint primary key, status varchar(30), "
                + "created_at timestamp, title varchar(160), location varchar(300), description text, category varchar(100), "
                + "location_lat decimal(10,7), location_lng decimal(10,7), priority varchar(20), photo_url varchar(255), reported_by bigint)");
        jdbc.update("delete from reports");
        jdbc.update("insert into reports(report_id,status,created_at,title,location,category,location_lat,location_lng,priority) "
                + "values (9,'assigned',current_timestamp,'Bridge crack','Ward 2','Road',12.9,77.6,'high')");
        var filtered = reportRepository.search(ReportStatus.ASSIGNED, WorkOrderPriority.HIGH, "road");
        org.junit.jupiter.api.Assertions.assertEquals(1, filtered.size());
        org.junit.jupiter.api.Assertions.assertEquals("Bridge crack", filtered.get(0).getTitle());
        org.junit.jupiter.api.Assertions.assertEquals(1, reportRepository.findAllWithCoordinates().size());
    }

    @Test
    void dashboardCountsMatchIndependentRawCountQueries() throws Exception {
        jdbc.execute("create table if not exists reports (report_id bigint primary key, status varchar(30), "
                + "created_at timestamp, title varchar(160), location varchar(300), description text, category varchar(100), "
                + "location_lat decimal(10,7), location_lng decimal(10,7), priority varchar(20), photo_url varchar(255), reported_by bigint)");
        jdbc.execute("create table if not exists work_orders (work_order_id bigint auto_increment primary key, "
                + "report_id bigint, due_date date)");
        jdbc.execute("create table if not exists status_history (history_id bigint auto_increment primary key, "
                + "report_id bigint, status varchar(50), updated_at timestamp)");
        jdbc.execute("delete from status_history");
        jdbc.execute("delete from work_orders");
        jdbc.execute("delete from reports");
        LocalDateTime now = LocalDateTime.now().withNano(0);
        insertReport(1, "reported", now.minusHours(1));
        insertReport(2, "under_review", now.minusHours(2));
        insertReport(3, "completed", now.minusHours(3));
        insertReport(4, "verified", now.minusHours(4));
        jdbc.update("insert into work_orders(report_id,due_date) values (1, ?), (3, ?)",
                java.sql.Date.valueOf(java.time.LocalDate.now().minusDays(1)),
                java.sql.Date.valueOf(java.time.LocalDate.now().minusDays(1)));
        jdbc.update("insert into status_history(report_id,status,updated_at) values (1,'under_review',?), (2,'under_review',?), (4,'verified',?)",
                Timestamp.valueOf(now.minusHours(1).plusSeconds(60)),
                Timestamp.valueOf(now.minusHours(2).plusSeconds(180)),
                Timestamp.valueOf(now.minusHours(4).plusSeconds(3000)));

        MvcResult result = mvc.perform(get("/api/dashboard/summary").with(user("officer").roles("OFFICER")))
                .andExpect(status().isOk()).andReturn();
        JsonNode aggregate = objectMapper.readTree(result.getResponse().getContentAsString());
        long rawOpen = jdbc.queryForObject("select count(*) from reports where status not in ('completed','verified')", Long.class);
        long rawOverdue = jdbc.queryForObject("select count(distinct r.report_id) from reports r join work_orders w "
                + "on w.report_id=r.report_id where w.due_date < current_date and r.status not in ('completed','verified')", Long.class);
        long rawUnassigned = jdbc.queryForObject("select count(*) from reports r where r.status in ('reported','under_review') "
                + "and not exists (select 1 from work_orders w where w.report_id=r.report_id)", Long.class);
        org.junit.jupiter.api.Assertions.assertEquals(rawOpen, aggregate.get("openReports").asLong());
        org.junit.jupiter.api.Assertions.assertEquals(rawOverdue, aggregate.get("overdueReports").asLong());
        org.junit.jupiter.api.Assertions.assertEquals(rawUnassigned, aggregate.get("unassignedReports").asLong());
        System.out.printf("DASHBOARD_VERIFY aggregate=%d/%d/%d rawCount=%d/%d/%d%n",
                aggregate.get("openReports").asLong(), aggregate.get("overdueReports").asLong(),
                aggregate.get("unassignedReports").asLong(), rawOpen, rawOverdue, rawUnassigned);
    }

    private void insertReport(long id, String status, LocalDateTime createdAt) {
        jdbc.update("insert into reports(report_id,status,created_at,title,location,category) values (?,?,?,?,?,?)",
                id, status, Timestamp.valueOf(createdAt), "Report " + id, "Test location", "road");
    }
}
