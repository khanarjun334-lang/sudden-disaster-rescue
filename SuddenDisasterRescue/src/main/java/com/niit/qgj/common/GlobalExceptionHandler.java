package com.niit.qgj.common;

import javax.validation.ConstraintViolation;
import javax.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<?> handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
        List<FieldError> fieldErrors = ex.getBindingResult().getFieldErrors();
        String message = fieldErrors.stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.joining("; "));
        if (message.isEmpty()) {
            message = "参数校验失败";
        }
        return Result.fail(400, message);
    }

    @ExceptionHandler(BindException.class)
    public Result<?> handleBindException(BindException ex) {
        List<FieldError> fieldErrors = ex.getBindingResult().getFieldErrors();
        String message = fieldErrors.stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .collect(Collectors.joining("; "));
        if (message.isEmpty()) {
            message = "参数绑定失败";
        }
        return Result.fail(400, message);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public Result<?> handleConstraintViolation(ConstraintViolationException ex) {
        Set<ConstraintViolation<?>> violations = ex.getConstraintViolations();
        String message = violations.stream()
                .map(v -> v.getPropertyPath() + ": " + v.getMessage())
                .collect(Collectors.joining("; "));
        if (message.isEmpty()) {
            message = "参数约束违反";
        }
        return Result.fail(400, message);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Result<?> handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
        return Result.fail(400, "请求体格式错误或缺失");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public Result<?> handleDataIntegrity(DataIntegrityViolationException ex) {
        String message = ex.getMessage();
        // 检查是否是唯一键冲突
        if (message != null && (message.contains("Duplicate entry") || message.contains("duplicate key"))) {
            if (message.contains("uk_user_username") || message.contains("username")) {
                return Result.fail(409, "用户名已存在");
            } else if (message.contains("uk_user_phone") || message.contains("phone")) {
                return Result.fail(409, "手机号已被使用");
            } else if (message.contains("uk_user_email") || message.contains("email")) {
                return Result.fail(409, "邮箱已被使用");
            } else if (message.contains("uk_team_code") || message.contains("code")) {
                return Result.fail(409, "编码已存在");
            }
            return Result.fail(409, "数据已存在，请检查输入");
        }
        // 外键约束
        if (message != null && (message.contains("foreign key") || message.contains("Cannot delete"))) {
            return Result.fail(409, "该数据正在被使用，无法删除");
        }
        return Result.fail(409, "操作失败，数据冲突");
    }

    @ExceptionHandler(java.sql.SQLIntegrityConstraintViolationException.class)
    public Result<?> handleSqlIntegrity(java.sql.SQLIntegrityConstraintViolationException ex) {
        String message = ex.getMessage();
        // 检查是否是唯一键冲突
        if (message != null && (message.contains("Duplicate entry") || message.contains("duplicate key"))) {
            if (message.contains("uk_user_username") || message.contains("username")) {
                return Result.fail(409, "用户名已存在");
            } else if (message.contains("uk_user_phone") || message.contains("phone")) {
                return Result.fail(409, "手机号已被使用");
            } else if (message.contains("uk_user_email") || message.contains("email")) {
                return Result.fail(409, "邮箱已被使用");
            }
            return Result.fail(409, "数据已存在，请检查输入");
        }
        // 外键约束
        if (message != null && (message.contains("foreign key") || message.contains("Cannot delete"))) {
            return Result.fail(409, "该数据正在被使用，无法删除");
        }
        return Result.fail(409, "操作失败，数据约束冲突");
    }

    @ExceptionHandler(org.hibernate.exception.ConstraintViolationException.class)
    public Result<?> handleHibernateConstraint(org.hibernate.exception.ConstraintViolationException ex) {
        String message = ex.getSQLException() != null ? ex.getSQLException().getMessage() : null;
        // 检查是否是唯一键冲突
        if (message != null && (message.contains("Duplicate entry") || message.contains("duplicate key"))) {
            if (message.contains("uk_user_username") || message.contains("username")) {
                return Result.fail(409, "用户名已存在");
            } else if (message.contains("uk_user_phone") || message.contains("phone")) {
                return Result.fail(409, "手机号已被使用");
            } else if (message.contains("uk_user_email") || message.contains("email")) {
                return Result.fail(409, "邮箱已被使用");
            }
            return Result.fail(409, "数据已存在，请检查输入");
        }
        // 外键约束
        if (message != null && (message.contains("foreign key") || message.contains("Cannot delete"))) {
            return Result.fail(409, "该数据正在被使用，无法删除");
        }
        return Result.fail(409, "操作失败，数据约束冲突");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public Result<?> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        String message = "参数类型错误：" + ex.getName();
        return Result.fail(400, message);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public Result<?> handleMissingParam(MissingServletRequestParameterException ex) {
        String message = "缺少必需参数：" + ex.getParameterName();
        return Result.fail(400, message);
    }

    @ExceptionHandler(Exception.class)
    public Result<?> handleGeneric(Exception ex) {
        // 记录详细错误日志供开发人员排查
        ex.printStackTrace();
        // 但只返回通用错误信息给前端
        return Result.fail(500, "服务器繁忙，请稍后重试");
    }
}