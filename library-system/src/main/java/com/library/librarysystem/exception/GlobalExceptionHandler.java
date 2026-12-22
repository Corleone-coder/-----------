package com.library.librarysystem.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public String handleBusiness(BusinessException e, Model model) {
        model.addAttribute("errorTitle", "操作未完成");
        model.addAttribute("errorMessage", e.getMessage());
        return "error";
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public String handleDataIntegrity(DataIntegrityViolationException e, Model model) {
        model.addAttribute("errorTitle", "数据冲突");
        model.addAttribute("errorMessage", "保存失败：数据已存在或违反关联约束，请检查编号是否重复。");
        return "error";
    }

    @ExceptionHandler(Exception.class)
    public String handleGeneric(Exception e, Model model) {
        model.addAttribute("errorTitle", "系统异常");
        model.addAttribute("errorMessage", e.getMessage() == null ? "未知错误" : e.getMessage());
        return "error";
    }
}
