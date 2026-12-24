package com.starnoh.kraAppBackend.service;

import com.starnoh.kraAppBackend.controller.FileNillReturnController;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class FilingFailureTests {
    @Test
    void missingTokenDoesNotReportSuccess() throws Exception {
        var auth = mock(KraAuthService.class);
        when(auth.getAccessToken()).thenReturn(null);
        assertGatewayFailure(auth);
    }

    @Test
    void authenticationFailureDoesNotExposeExceptionDetails() throws Exception {
        var auth = mock(KraAuthService.class);
        when(auth.getAccessToken()).thenThrow(new IllegalStateException("fixture-detail"));
        assertGatewayFailure(auth);
    }

    private void assertGatewayFailure(KraAuthService auth) throws Exception {
        var controller = new FileNillReturnController(new FileNillReturnsService(auth));
        var response = MockMvcBuilders.standaloneSetup(controller).build()
                .perform(post("/api/v1/nil-returns")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"taxPayerPIN\":\"P000000000X\"}"))
                .andExpect(status().isBadGateway())
                .andReturn().getResponse();

        assertFalse(response.getContentAsString().contains("fixture-detail"));
        assertFalse(String.valueOf(response.getErrorMessage()).contains("fixture-detail"));
    }
}
