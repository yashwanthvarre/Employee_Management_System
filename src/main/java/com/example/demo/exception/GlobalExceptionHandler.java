package com.example.demo.exception;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.ErrorResponse;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import jakarta.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(NotFoundException.class)
	public ResponseEntity<Map<String, Object>> handleNotFound(NotFoundException ex, HttpServletRequest req) {
		return build(HttpStatus.NOT_FOUND, ex.getMessage(), req, null);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex,
			HttpServletRequest req) {
		Map<String, String> fieldErrors = new HashMap<>();
		ex.getBindingResult().getFieldErrors().forEach(err -> fieldErrors.put(err.getField(), err.getDefaultMessage()));
		return build(HttpStatus.BAD_REQUEST, "Validation failed", req, fieldErrors);
	}

	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<Map<String, Object>> handleBadJson(HttpMessageNotReadableException ex,
			HttpServletRequest req) {
		return build(HttpStatus.BAD_REQUEST, "Malformed JSON request", req, null);
	}

	@ExceptionHandler(MethodArgumentTypeMismatchException.class)
	public ResponseEntity<Map<String, Object>> handleTypeMismatch(MethodArgumentTypeMismatchException ex,
			HttpServletRequest req) {
		return build(HttpStatus.BAD_REQUEST, "Invalid value for '" + ex.getName() + "'", req, null);
	}

	/**
	 * Spring's own web errors (unknown path -> 404, wrong method -> 405, unsupported media type -> 415)
	 * implement ErrorResponse. Keep their status instead of letting the catch-all turn them into 500s.
	 */
	@ExceptionHandler({ NoResourceFoundException.class, HttpRequestMethodNotSupportedException.class,
			HttpMediaTypeNotSupportedException.class })
	public ResponseEntity<Map<String, Object>> handleSpringWebError(Exception ex, HttpServletRequest req) {
		HttpStatusCode code = ((ErrorResponse) ex).getStatusCode();
		HttpStatus status = HttpStatus.resolve(code.value());
		return build(status != null ? status : HttpStatus.INTERNAL_SERVER_ERROR,
				status != null ? status.getReasonPhrase() : "Error", req, null);
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<Map<String, Object>> handleGeneric(Exception ex, HttpServletRequest req) {
		return build(HttpStatus.INTERNAL_SERVER_ERROR, "Unexpected error", req, null);
	}

	public ResponseEntity<Map<String, Object>> build(HttpStatus status, String message, HttpServletRequest req,
			Map<String, ?> errors) {
		Map<String, Object> body = new HashMap<>();
		body.put("timestamp", Instant.now().toString());
		body.put("status", status.value());
		body.put("error", status.getReasonPhrase());
		body.put("message", message);
		body.put("path", req.getRequestURI());
		if (errors != null && !errors.isEmpty()) {
			body.put("errors", errors);
		}
		return ResponseEntity.status(status).body(body);
	}
}
