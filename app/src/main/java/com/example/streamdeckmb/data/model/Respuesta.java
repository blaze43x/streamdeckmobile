package com.example.streamdeckmb.data.model;

public class Respuesta {

    public static final int OK = 200;
    public static final int BAD_REQUEST = 400;
    public static final int UNAUTHORIZED = 401;
    public static final int FORBIDDEN = 403;
    public static final int NOT_FOUND = 404;
    public static final int CONFLICT = 409;
    public static final int INTERNAL_SERVER_ERROR = 500;
    public static final int SERVICE_UNAVAILABLE = 503;

    private Boolean success;
    private Integer status;
    private String message;
    private Object data;

    public Respuesta() {
    }

    public Respuesta(Boolean success, String message) {
        this.success = success;
        this.message = message;
    }

    public Respuesta(Boolean success, Integer status) {
        this.success = success;
        this.status = status;
    }

    public Respuesta(Boolean success, Integer status, String message) {
        this.success = success;
        this.status = status;
        this.message = message;
    }

    public Respuesta(Boolean success, Integer status, String message, Object data) {
        this.success = success;
        this.status = status;
        this.message = message;
        this.data = data;
    }

    public Boolean getSuccess() {
        return success;
    }

    public void setSuccess(Boolean success) {
        this.success = success;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public Object getData() {
        return data;
    }

    public void setData(Object data) {
        this.data = data;
    }

    public static Respuesta ok() {
        return new Respuesta(true, OK);
    }

    public static Respuesta internalServerError() {
        return new Respuesta(false, INTERNAL_SERVER_ERROR);
    }

    public static Respuesta internalNotFound() {
        return new Respuesta(false, NOT_FOUND);
    }

    public static Respuesta internalBadRequest() {
        return new Respuesta(false, BAD_REQUEST);
    }

    public static Respuesta internalUnauthorized() {
        return new Respuesta(false, UNAUTHORIZED);
    }

    public static Respuesta internalForbidden() {
        return new Respuesta(false, FORBIDDEN);
    }

    public static Respuesta internalConflict() {
        return new Respuesta(false, CONFLICT);
    }

    public static Respuesta internalServiceUnavailable() {
        return new Respuesta(false, SERVICE_UNAVAILABLE);
    }
}
