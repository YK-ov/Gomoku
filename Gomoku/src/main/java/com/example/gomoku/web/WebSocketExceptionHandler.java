package com.example.gomoku.web;

import com.example.gomoku.dto.ErrorResponse;
import org.springframework.messaging.handler.annotation.MessageExceptionHandler;
import org.springframework.messaging.simp.annotation.SendToUser;
import org.springframework.web.bind.annotation.ControllerAdvice;

@ControllerAdvice
public class WebSocketExceptionHandler {
    @MessageExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    @SendToUser("/queue/errors")
    public ErrorResponse handle(RuntimeException e) {
        return new ErrorResponse(e.getMessage());
    }
}
