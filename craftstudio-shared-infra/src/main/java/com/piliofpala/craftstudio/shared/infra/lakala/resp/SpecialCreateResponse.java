package com.piliofpala.craftstudio.shared.infra.lakala.resp;

import lombok.Data;

@Data
public class SpecialCreateResponse {

    private String merchant_no;
    private String channel_id;
    private String out_order_no;
    private String order_create_time;
    private String order_efficient_time;
    private String pay_order_no;
    private Long total_amount;
    private String counter_url;
}
