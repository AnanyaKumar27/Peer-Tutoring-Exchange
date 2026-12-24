package edu.sst.peertutoringexchange.controller;
import edu.sst.peertutoringexchange.service.DuplicateEmailException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.*;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import java.util.*;
@RestControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(NoSuchElementException.class) ResponseEntity<Map<String,String>> missing(NoSuchElementException e){return error(HttpStatus.NOT_FOUND,e.getMessage());}
    @ExceptionHandler({DuplicateEmailException.class,DataIntegrityViolationException.class}) ResponseEntity<Map<String,String>> conflict(RuntimeException e){return error(HttpStatus.CONFLICT,e instanceof DuplicateEmailException?e.getMessage():"Contact email already exists");}
    @ExceptionHandler({MethodArgumentNotValidException.class,HttpMessageNotReadableException.class,IllegalArgumentException.class}) ResponseEntity<Map<String,String>> invalid(Exception e){return error(HttpStatus.BAD_REQUEST,"Invalid request: check required fields and field formats");}
    private ResponseEntity<Map<String,String>> error(HttpStatus status,String message){return ResponseEntity.status(status).body(Map.of("status",status.value()+"","error",status.getReasonPhrase(),"message",message==null?"Request failed":message));}
}
