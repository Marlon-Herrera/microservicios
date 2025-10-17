package com.example.products.web;

import com.example.products.jsonapi.ErrorObject;
import com.example.products.jsonapi.ErrorResponse;
import com.example.products.service.ProductService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.List;

@ControllerAdvice
public class ExceptionAdvice {

    @ExceptionHandler(ProductService.NotFound.class)
    public ResponseEntity<ErrorResponse> notFound(ProductService.NotFound ex){
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(List.of(new ErrorObject("404","Not Found", ex.getMessage()))));
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> general(RuntimeException ex){
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(List.of(new ErrorObject("400","Bad Request", ex.getMessage()))));
    }
}
