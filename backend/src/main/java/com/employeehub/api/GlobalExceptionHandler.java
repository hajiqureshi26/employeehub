package com.employeehub.api;
import com.employeehub.service.*;import jakarta.servlet.http.HttpServletRequest;import org.springframework.http.*;import org.springframework.security.authentication.BadCredentialsException;import org.springframework.web.bind.MethodArgumentNotValidException;import org.springframework.web.bind.annotation.*;import java.time.Instant;import java.util.*;
@RestControllerAdvice
public class GlobalExceptionHandler {
 public record ApiError(Instant timestamp,int status,String error,String message,String path,Map<String,String> fieldErrors){}
 @ExceptionHandler(NotFoundException.class)ResponseEntity<ApiError> notFound(RuntimeException e,HttpServletRequest r){return error(HttpStatus.NOT_FOUND,e.getMessage(),r,null);}
 @ExceptionHandler({ConflictException.class,org.springframework.dao.DataIntegrityViolationException.class})ResponseEntity<ApiError> conflict(Exception e,HttpServletRequest r){return error(HttpStatus.CONFLICT,e instanceof ConflictException?e.getMessage():"A record with these details already exists",r,null);}
 @ExceptionHandler(MethodArgumentNotValidException.class)ResponseEntity<ApiError> invalid(MethodArgumentNotValidException e,HttpServletRequest r){var fields=new LinkedHashMap<String,String>();e.getBindingResult().getFieldErrors().forEach(x->fields.putIfAbsent(x.getField(),x.getDefaultMessage()));return error(HttpStatus.BAD_REQUEST,"Validation failed",r,fields);}
 @ExceptionHandler(BadCredentialsException.class)ResponseEntity<ApiError> unauthorized(Exception e,HttpServletRequest r){return error(HttpStatus.UNAUTHORIZED,"Invalid email or password",r,null);}
 @ExceptionHandler(Exception.class)ResponseEntity<ApiError> unexpected(Exception e,HttpServletRequest r){return error(HttpStatus.INTERNAL_SERVER_ERROR,"An unexpected error occurred",r,null);}
 private ResponseEntity<ApiError> error(HttpStatus s,String m,HttpServletRequest r,Map<String,String> f){return ResponseEntity.status(s).body(new ApiError(Instant.now(),s.value(),s.getReasonPhrase(),m,r.getRequestURI(),f));}
}
