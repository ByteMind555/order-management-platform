package com.anz.retail.core.order.exception;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler exceptionHandler;
    private ListAppender<ILoggingEvent> logAppender;
    private Logger logger;

    @BeforeEach
    void setUp() {
        exceptionHandler = new GlobalExceptionHandler();
        
        // Setup logger to capture log messages
        logger = (Logger) LoggerFactory.getLogger(GlobalExceptionHandler.class);
        logAppender = new ListAppender<>();
        logAppender.start();
        logger.addAppender(logAppender);
    }

    @AfterEach
    void tearDown() {
        logger.detachAppender(logAppender);
    }

    @Test
    void handleValidationException_ShouldReturnBadRequest() {
        // Given
        String errorMessage = "Invalid input data";
        RequestValidationException exception = new RequestValidationException(errorMessage);

        // When
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleValidationException(exception);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("VALIDATION_ERROR", response.getBody().getCode());
        assertEquals(errorMessage, response.getBody().getMessage());
    }

    @Test
    void handleValidationException_ShouldLogError() {
        // Given
        String errorMessage = "Validation failed";
        RequestValidationException exception = new RequestValidationException(errorMessage);

        // When
        exceptionHandler.handleValidationException(exception);

        // Then
        List<ILoggingEvent> logsList = logAppender.list;
        assertEquals(1, logsList.size());
        assertEquals(Level.ERROR, logsList.get(0).getLevel());
        assertEquals(errorMessage, logsList.get(0).getMessage());
    }

    @Test
    void handleOrderNotFoundException_ShouldReturnNotFound() {
        // Given
        String errorMessage = "Order with ID 123 not found";
        OrderNotFoundException exception = new OrderNotFoundException(errorMessage);

        // When
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleOrderNotFoundException(exception);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Not Found", response.getBody().getCode());
        assertEquals(errorMessage, response.getBody().getMessage());
    }

    @Test
    void handleOrderNotFoundException_ShouldLogError() {
        // Given
        String errorMessage = "Order not found";
        OrderNotFoundException exception = new OrderNotFoundException(errorMessage);

        // When
        exceptionHandler.handleOrderNotFoundException(exception);

        // Then
        List<ILoggingEvent> logsList = logAppender.list;
        assertEquals(1, logsList.size());
        assertEquals(Level.ERROR, logsList.get(0).getLevel());
        assertEquals(errorMessage, logsList.get(0).getMessage());
    }

    @Test
    void handleIllegalStateException_ShouldReturnBadRequest() {
        // Given
        String errorMessage = "Invalid state transition";
        IllegalStateException exception = new IllegalStateException(errorMessage);

        // When
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleIllegalStateException(exception);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Bad Request", response.getBody().getCode());
        assertEquals(errorMessage, response.getBody().getMessage());
    }

    @Test
    void handleIllegalStateException_ShouldLogError() {
        // Given
        String errorMessage = "Illegal state";
        IllegalStateException exception = new IllegalStateException(errorMessage);

        // When
        exceptionHandler.handleIllegalStateException(exception);

        // Then
        List<ILoggingEvent> logsList = logAppender.list;
        assertEquals(1, logsList.size());
        assertEquals(Level.ERROR, logsList.get(0).getLevel());
        assertEquals(errorMessage, logsList.get(0).getMessage());
    }

    @Test
    void handleUnexpectedException_ShouldReturnInternalServerError() {
        // Given
        String errorMessage = "Unexpected error occurred";
        Exception exception = new Exception(errorMessage);

        // When
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleUnexpectedException(exception);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Internal Server Error", response.getBody().getCode());
        assertEquals(errorMessage, response.getBody().getMessage());
    }

    @Test
    void handleUnexpectedException_ShouldLogError() {
        // Given
        String errorMessage = "Unexpected exception";
        Exception exception = new Exception(errorMessage);

        // When
        exceptionHandler.handleUnexpectedException(exception);

        // Then
        List<ILoggingEvent> logsList = logAppender.list;
        assertEquals(1, logsList.size());
        assertEquals(Level.ERROR, logsList.get(0).getLevel());
        assertEquals(errorMessage, logsList.get(0).getMessage());
    }

    @Test
    void handleUnexpectedException_ShouldHandleNullPointerException() {
        // Given
        NullPointerException exception = new NullPointerException("Null pointer encountered");

        // When
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleUnexpectedException(exception);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Internal Server Error", response.getBody().getCode());
    }

    @Test
    void handleUnexpectedException_ShouldHandleRuntimeException() {
        // Given
        RuntimeException exception = new RuntimeException("Runtime error");

        // When
        ResponseEntity<ErrorResponse> response = exceptionHandler.handleUnexpectedException(exception);

        // Then
        assertNotNull(response);
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals("Runtime error", response.getBody().getMessage());
    }

    @Test
    void allHandlers_ShouldHandleExceptionsWithNullMessage() {
        // Given
        RequestValidationException validationException = new RequestValidationException(null);
        OrderNotFoundException notFoundException = new OrderNotFoundException(null);
        IllegalStateException illegalStateException = new IllegalStateException((String) null);
        Exception genericException = new Exception((String) null);

        // When
        ResponseEntity<ErrorResponse> validationResponse = exceptionHandler.handleValidationException(validationException);
        ResponseEntity<ErrorResponse> notFoundResponse = exceptionHandler.handleOrderNotFoundException(notFoundException);
        ResponseEntity<ErrorResponse> illegalStateResponse = exceptionHandler.handleIllegalStateException(illegalStateException);
        ResponseEntity<ErrorResponse> genericResponse = exceptionHandler.handleUnexpectedException(genericException);

        // Then
        assertNotNull(validationResponse.getBody());
        assertNull(validationResponse.getBody().getMessage());
        
        assertNotNull(notFoundResponse.getBody());
        assertNull(notFoundResponse.getBody().getMessage());
        
        assertNotNull(illegalStateResponse.getBody());
        assertNull(illegalStateResponse.getBody().getMessage());
        
        assertNotNull(genericResponse.getBody());
        assertNull(genericResponse.getBody().getMessage());
    }
}

// Mock exception classes for testing (place these in test package)
class RequestValidationException extends RuntimeException {
    public RequestValidationException(String message) {
        super(message);
    }
}

class OrderNotFoundException extends RuntimeException {
    public OrderNotFoundException(String message) {
        super(message);
    }
}

// ErrorResponse class (if not already present)
class ErrorResponse {
    private String code;
    private String message;

    public ErrorResponse(String code, String message) {
        this.code = code;
        this.message = message;
    }

    public String getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}