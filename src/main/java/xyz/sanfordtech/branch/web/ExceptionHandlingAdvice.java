package xyz.sanfordtech.branch.web;

import java.time.Instant;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import xyz.sanfordtech.branch.common_errors.RateLimitReachedException;
import xyz.sanfordtech.branch.common_errors.ResourceNotFoundException;

@RestControllerAdvice
public class ExceptionHandlingAdvice {
    
    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public Map<String, Object> handleResourceNotFound(ResourceNotFoundException ex) {
        return Map.of(
            "timestamp", Instant.now(),
            "status", 404,
            "error", "Not Found",
            "resourceType", ex.getResourceType(),
            "message", ex.getMessage()
        );
    }
    
    @ExceptionHandler(RateLimitReachedException.class)
    @ResponseStatus(HttpStatus.TOO_MANY_REQUESTS)
    public Map<String, Object> handleRateLimitHit(RateLimitReachedException ex) {
        return Map.of(
            "timestamp", Instant.now(),
            "status", 429,
            "error", "Too Many Requests",
            "message", ex.getMessage()
        );
    }
}