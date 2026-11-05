package com.piliofpala.craftstudio.shared.interfaces.base.dto.req;

public class RequestValidationResult {
    private boolean valid;
    private String validationMessage = "valid";

    public boolean isValid() {
        return valid;
    }

    public void setValid(boolean valid) {
        this.valid = valid;
    }

    public String getValidationMessage() {
        return validationMessage;
    }

    public void setValidationMessage(String validationMessage) {
        this.validationMessage = validationMessage;
    }

    public static RequestValidationResult invalid(String validationMessage) {
        RequestValidationResult result = new RequestValidationResult();
        result.setValid(false);
        result.setValidationMessage(validationMessage);
        return result;
    }

    public static RequestValidationResult valid() {
        RequestValidationResult result = new RequestValidationResult();
        result.setValid(true);
        return result;
    }


}
