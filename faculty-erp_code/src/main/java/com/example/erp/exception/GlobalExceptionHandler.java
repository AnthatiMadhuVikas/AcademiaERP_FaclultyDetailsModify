package com.example.erp.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.ModelAndView;

@ControllerAdvice
public class GlobalExceptionHandler {

    private ModelAndView page(HttpStatus status, String msg) {
        ModelAndView mv = new ModelAndView("error");
        mv.setStatus(status);
        mv.addObject("status", status.value());
        mv.addObject("message", msg);
        return mv;
    }

    @ExceptionHandler(NotFoundException.class)
    public ModelAndView notFound(NotFoundException e) { return page(HttpStatus.NOT_FOUND, e.getMessage()); }

    @ExceptionHandler(BusinessException.class)
    public ModelAndView business(BusinessException e) { return page(HttpStatus.BAD_REQUEST, e.getMessage()); }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ModelAndView tooBig(MaxUploadSizeExceededException e) { return page(HttpStatus.BAD_REQUEST, "Photograph too large (max 2MB)."); }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ModelAndView integrity(DataIntegrityViolationException e) {
        return page(HttpStatus.CONFLICT, "The change conflicts with existing data (duplicate id/email or a protected record).");
    }
}
