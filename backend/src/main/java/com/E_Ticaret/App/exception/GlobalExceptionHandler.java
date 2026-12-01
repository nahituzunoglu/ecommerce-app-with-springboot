package com.E_Ticaret.App.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice //
public class GlobalExceptionHandler {

    @ExceptionHandler(BaseException.class)
    public ResponseEntity<ApiError> handleBaseException(BaseException ex){
    MessageType type = ex.getMessageType();

    ApiError body  = new ApiError(
            type.getStatus().value(),
            type.getCode(),
            ex.getMessage());

    return  ResponseEntity.status(type.getStatus()).body(body);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class) //GENEL OLARAK İNCELE burayı
    public ResponseEntity<Map<String, Object>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(e -> errors.put(e.getField(), e.getDefaultMessage()));

        Map<String, Object> body = new HashMap<>();
        body.put("status", 400);
        body.put("message", "Geçersiz veri");
        body.put("errors", errors);

        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(Exception.class) //Burayıda
    public ResponseEntity<ApiError> handleGeneral(Exception ex) {
        ex.printStackTrace();   // hata IntelliJ konsoluna yazılır client görmez
        MessageType type = MessageType.GENERAL_EXCEPTION;
        return ResponseEntity.status(type.getStatus())
                .body(new ApiError(type.getStatus().value(), type.getCode(), type.getMessage()));
    }
}
