package com.ecotrack.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.ModelAndView;

/** Last-resort handler; controllers normally catch BusinessException and flash the message. */
@ControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ModelAndView business(BusinessException e) {
        return page("Request rejected", e.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ModelAndView integrity(DataIntegrityViolationException e) {
        log.warn("Data integrity violation", e);
        return page("Conflict", "The data conflicts with an existing record (duplicate or invalid reference).");
    }

    private ModelAndView page(String title, String message) {
        ModelAndView mv = new ModelAndView("error");
        mv.addObject("title", title);
        mv.addObject("message", message);
        return mv;
    }
}
