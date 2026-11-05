package com.piliofpala.craftstudio.shared.infra.lakala.req;

import lombok.Data;

@Data
public class LakalaRequest <T> {

    private String version;
    private String req_time;
    private T req_data;
    private String orgCode;

}
