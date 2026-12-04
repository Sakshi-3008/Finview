package com.intentsecurity.exception;

import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.net.URI;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestControllerAdvice(name = "intentGlobalExceptionHandler", basePackages = "com.intentsecurity")
@Slf4j
public class GlobalExceptionHandler {

        private static final String BASE_TYPE = "https://intentsecurity.com/errors/";

        @ExceptionHandler(AccessDeniedException.class)
        public ResponseEntity<ProblemDetail> handleAccessDenied(AccessDeniedException ex) {
                ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                                HttpStatus.FORBIDDEN,
                                ex.getMessage() != null ? ex.getMessage() : "Access denied");
                problem.setType(URI.create(BASE_TYPE + "forbidden"));
                problem.setTitle("Forbidden");
                problem.setProperty("timestamp", Instant.now().toString());
                return ResponseEntity.status(HttpStatus.FORBIDDEN).body(problem);
        }

        @ExceptionHandler(NoResourceFoundException.class)
        public ResponseEntity<ProblemDetail> handleNoResourceFound(NoResourceFoundException ex) {
                log.warn("Resource not found: {}", ex.getResourcePath());
                ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                                HttpStatus.NOT_FOUND,
                                "The requested endpoint or resource does not exist: " + ex.getResourcePath());
                problem.setType(URI.create(BASE_TYPE + "not-found"));
                problem.setTitle("Resource Not Found");
                problem.setProperty("timestamp", Instant.now().toString());
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problem);
        }

        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ProblemDetail> handleValidationErrors(
                        MethodArgumentNotValidException ex) {

                List fieldErrors = ex.getBindingResult()
                                .getFieldErrors()
                                .stream()
                                .map(fe -> Map.of(
                                                "field", fe.getField(),
                                                "message", fe.getDefaultMessage() != null ? fe.getDefaultMessage() : "",
                                                "rejected", String.valueOf(fe.getRejectedValue())))
                                .toList();

                log.warn("Validation failure: {} field errors", fieldErrors.size());

                ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                                HttpStatus.BAD_REQUEST,
                                "Request body failed validation. See 'errors' for field-level details.");
                problem.setType(URI.create(BASE_TYPE + "validation-error"));
                problem.setTitle("Validation Error");
                problem.setProperty("timestamp", Instant.now().toString());
                problem.setProperty("errors", fieldErrors);

                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(problem);
        }

        @ExceptionHandler(IllegalArgumentException.class)
        public ResponseEntity<ProblemDetail> handleIllegalArgument(
                        IllegalArgumentException ex) {

                log.warn("Illegal argument: {}", ex.getMessage());

                ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                                HttpStatus.BAD_REQUEST, ex.getMessage());
                problem.setType(URI.create(BASE_TYPE + "bad-request"));
                problem.setTitle("Bad Request");
                problem.setProperty("timestamp", Instant.now().toString());

                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(problem);
        }

        @ExceptionHandler(AssessmentNotFoundException.class)
        public ResponseEntity<ProblemDetail> handleAssessmentNotFound(
                        AssessmentNotFoundException ex) {

                log.warn("Assessment not found: assessmentId={}", ex.getAssessmentId());

                ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                                HttpStatus.NOT_FOUND, ex.getMessage());
                problem.setType(URI.create(BASE_TYPE + "assessment-not-found"));
                problem.setTitle("Assessment Not Found");
                problem.setProperty("timestamp", Instant.now().toString());
                problem.setProperty("assessmentId", ex.getAssessmentId());

                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problem);
        }

        @ExceptionHandler(IllegalStateException.class)
        public ResponseEntity<ProblemDetail> handleIllegalState(
                        IllegalStateException ex) {

                log.warn("State conflict: {}", ex.getMessage());

                ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                                HttpStatus.CONFLICT, ex.getMessage());
                problem.setType(URI.create(BASE_TYPE + "state-conflict"));
                problem.setTitle("State Conflict");
                problem.setProperty("timestamp", Instant.now().toString());

                return ResponseEntity.status(HttpStatus.CONFLICT).body(problem);
        }

        @ExceptionHandler(Exception.class)
        public ResponseEntity<ProblemDetail> handleUnexpected(Exception ex) {

                log.error("Unexpected error processing request", ex);

                ProblemDetail problem = ProblemDetail.forStatusAndDetail(
                                HttpStatus.INTERNAL_SERVER_ERROR,
                                "An unexpected internal error occurred. The incident has been logged.");
                problem.setType(URI.create(BASE_TYPE + "internal-error"));
                problem.setTitle("Internal Server Error");
                problem.setProperty("timestamp", Instant.now().toString());

                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(problem);
        }
}
