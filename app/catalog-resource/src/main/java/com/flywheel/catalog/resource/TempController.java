package com.flywheel.catalog.resource;

import com.flywheel.commons.exception.ErrorCode;
import com.flywheel.commons.exception.FlywheelTechnicalException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.concurrent.Callable;


/**
 * This is a temporary API for testing SHUX logging related changes
 * */
@RestController
@RequestMapping(TempController.RESOURCE_PATH)
class TempController {

    private static final Logger logger = LoggerFactory.getLogger(TempController.class);

    public static final String RESOURCE_PATH = "/logging-test";
    private static final String READ_GRANT = "isAuthenticated() and principal.hasAnyAccessGroup('FAKE')";

    @GetMapping("/unauthorized-access-test")
    @PreAuthorize(READ_GRANT)
    Callable<Void> testUnauthorizedAccess() {
        return () -> null;
    }

    @GetMapping("/async-unhandled-exception-test")
    Callable<Void> testAsyncUnhandledException() {
        return () -> {
            throw new RuntimeException("This is a fake RuntimeException generated for testing purposes");
        };
    }

    @GetMapping(value = "/unhandled-exception-test")
    public Void testUnhandledException() {
        throw new RuntimeException("This is a fake RuntimeException generated for testing purposes");
    }

    @GetMapping("/async-handled-exception-test")
    Callable<Void> testAsyncHandledException() {
        return () -> {
            throw new FlywheelTechnicalException(HttpStatus.BAD_REQUEST, ErrorCode.TECHNICAL_EXCEPTION, "This is a fake ResponseStatusException generated for testing purposes");
        };
    }

    @GetMapping(value = "/handled-exception-test")
    public Void testHandledException() {
        throw new FlywheelTechnicalException(HttpStatus.BAD_REQUEST, ErrorCode.TECHNICAL_EXCEPTION, "This is a fake ResponseStatusException generated for testing purposes");
    }

    @GetMapping(value = "/async-success-test")
    Callable<String> testAsyncSuccess() {
        return () -> {
            logger.info("Returning success");
            return "This method Executed in Async mode and returned success";
        };
    }

    @GetMapping(value = "/success-test")
    String testSuccess() {
        logger.info("Returning success");
        return "This method Executed in Synchronous mode and returned success";
    }
}
