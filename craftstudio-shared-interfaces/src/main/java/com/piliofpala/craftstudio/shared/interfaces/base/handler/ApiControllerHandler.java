package com.piliofpala.craftstudio.shared.interfaces.base.handler;

import com.piliofpala.craftstudio.shared.domain.base.exception.BusinessNotAllowException;
import com.piliofpala.craftstudio.shared.domain.base.exception.InconsistencyException;
import com.piliofpala.craftstudio.shared.domain.base.exception.UnauthorizedException;
import com.piliofpala.craftstudio.shared.application.exception.ServiceException;
import com.piliofpala.craftstudio.shared.infra.exception.CloudServiceException;
import com.piliofpala.craftstudio.shared.infra.exception.DBException;
import com.piliofpala.craftstudio.shared.interfaces.base.dto.resp.ApiResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiControllerHandler {

    @ExceptionHandler(InvalidRequestException.class)
    public ResponseEntity<ApiResponse<?>> handleInvalidRequestException(InvalidRequestException e) {
        ApiResponse<?> result = ApiResponse.fail(ApiResponse.RepStatusCode.badParams, e.getMessage());
        return ResponseEntity.ok().body(result);
    }

    @ExceptionHandler(BusinessNotAllowException.class)
    public ResponseEntity<ApiResponse<?>> handleBusinessNotAllowException(BusinessNotAllowException e) {
        ApiResponse<?> result = ApiResponse.fail(e.getExceptionCode(), e.getMessage());
        return ResponseEntity.ok().body(result);
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ApiResponse<?>> handleUnauthorizedException(UnauthorizedException e) {
        ApiResponse<?> result = ApiResponse.fail(ApiResponse.RepStatusCode.unAuth, e.getMessage());
        return ResponseEntity.ok().body(result);
    }

    @ExceptionHandler(InconsistencyException.class)
    public ResponseEntity<ApiResponse<?>> handleInconsistencyException(InconsistencyException e) {
        ApiResponse<?> result = ApiResponse.fail(ApiResponse.RepStatusCode.serviceError, e.getMessage());
        return ResponseEntity.ok().body(result);
    }

    @ExceptionHandler(DBException.class)
    public ResponseEntity<ApiResponse<?>> handleDBException(DBException e) {
        ApiResponse<?> result = ApiResponse.fail(ApiResponse.RepStatusCode.serviceError, e.getMessage());
        return ResponseEntity.ok().body(result);
    }

    @ExceptionHandler(ServiceException.class)
    public ResponseEntity<ApiResponse<?>> handleServiceException(ServiceException e) {
        ApiResponse<?> result = ApiResponse.fail(ApiResponse.RepStatusCode.serviceError, e.getMessage());
        return ResponseEntity.ok().body(result);
    }

    @ExceptionHandler(CloudServiceException.class)
    public ResponseEntity<ApiResponse<?>> handleCloudServiceException(CloudServiceException e) {
        ApiResponse<?> result = ApiResponse.fail(ApiResponse.RepStatusCode.serviceError, e.getMessage());
        return ResponseEntity.ok().body(result);
    }
}
