package com.campus.course.health;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.campus.course.common.ApiResponse;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;

class HealthControllerTest {

    @Test
    void reportsUpWhenDatabaseResponds() {
        JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
        when(jdbcTemplate.queryForObject("SELECT 1", Integer.class)).thenReturn(1);
        HealthController controller = new HealthController(jdbcTemplate);

        ResponseEntity<ApiResponse<Map<String, String>>> response = controller.health();

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(0, response.getBody().code());
        assertEquals("UP", response.getBody().data().get("database"));
    }

    @Test
    void reportsServiceUnavailableWhenDatabaseFails() {
        JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
        when(jdbcTemplate.queryForObject("SELECT 1", Integer.class))
                .thenThrow(new DataAccessResourceFailureException("database down"));
        HealthController controller = new HealthController(jdbcTemplate);

        ResponseEntity<ApiResponse<Map<String, String>>> response = controller.health();

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
        assertEquals(503, response.getBody().code());
        assertEquals("DOWN", response.getBody().data().get("database"));
    }
}

