package com.starnoh.kraAppBackend.controller;

import com.starnoh.kraAppBackend.dto.FileReturnsDto;
import com.starnoh.kraAppBackend.service.FileNillReturnsService;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class FileNillReturnControllerTests {
    private static class RecordingService extends FileNillReturnsService {
        int calls;
        FileReturnsDto received;

        RecordingService() {
            super(null);
        }

        @Override
        public String fileReturns(FileReturnsDto request) {
            calls++;
            received = request;
            return "receipt";
        }
    }

    private final RecordingService service = new RecordingService();
    private final FileNillReturnController controller = new FileNillReturnController(service);

    @Test
    void rejectsMissingOrBlankPinBeforeCallingService() {
        for (String pin : new String[] {null, "", "  ", "\t\n", "\u2003"}) {
            FileReturnsDto request = new FileReturnsDto();
            request.setTaxPayerPIN(pin);
            assertEquals(400, controller.fileNillReturns(request).getStatusCode().value());
        }
        assertEquals(0, service.calls);
    }

    @Test
    void forwardsNonBlankPinOnceAndReturnsReceipt() {
        FileReturnsDto request = new FileReturnsDto();
        request.setTaxPayerPIN("P000000000X");
        var response = controller.fileNillReturns(request);
        assertEquals(200, response.getStatusCode().value());
        assertEquals("receipt", response.getBody());
        assertEquals(1, service.calls);
        assertSame(request, service.received);
    }
}
