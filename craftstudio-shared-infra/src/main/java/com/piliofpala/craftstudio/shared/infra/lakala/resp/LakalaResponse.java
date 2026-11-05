package com.piliofpala.craftstudio.shared.infra.lakala.resp;


import lombok.Data;

@Data
public class LakalaResponse<T> {

    private String code;
    private String msg;
    private String message;
    private Boolean success;
    private String resp_time;
    private T resp_data;

}
