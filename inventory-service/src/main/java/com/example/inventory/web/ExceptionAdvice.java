package com.example.inventory.web;

import com.example.inventory.jsonapi.ErrorObject;
import com.example.inventory.jsonapi.ErrorResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.List;

@ControllerAdvice
public class ExceptionAdvice {

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> bad(IllegalArgumentException ex){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(List.of(new ErrorObject("400","Bad Request", ex.getMessage()))));
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> general(RuntimeException ex){
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY)
                .body(new ErrorResponse(List.of(new ErrorObject("502","Upstream Error", ex.getMessage()))));
    }
}
