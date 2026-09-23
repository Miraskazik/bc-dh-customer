package cz.doghotel.customer.controller;

import cz.doghotel.customer.service.CustomerNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.http.ProblemDetail;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.access.AccessDeniedException;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();
    private final MockHttpServletRequest request = new MockHttpServletRequest("GET", "/customers/42");

    @Test
    void customerNotFound_mapsTo404() {
        ProblemDetail problem = handler.handleNotFound(new CustomerNotFoundException(UUID.randomUUID()), request);

        assertThat(problem.getStatus()).isEqualTo(404);
        assertThat(problem.getProperties()).containsEntry("errorCode", "CUSTOMER_NOT_FOUND");
        assertThat(problem.getInstance()).hasToString("/customers/42");
    }

    @Test
    void unexpectedException_mapsTo500WithoutLeakingDetail() {
        ProblemDetail problem = handler.handleUnexpected(new IllegalStateException("db password=secret"), request);

        assertThat(problem.getStatus()).isEqualTo(500);
        assertThat(problem.getDetail()).doesNotContain("secret");
        assertThat(problem.getProperties()).containsEntry("errorCode", "INTERNAL_ERROR");
    }

    @Test
    void securityException_isRethrownForSpringSecurity() {
        AccessDeniedException ex = new AccessDeniedException("denied");

        assertThatThrownBy(() -> handler.rethrowSecurity(ex)).isSameAs(ex);
    }
}
