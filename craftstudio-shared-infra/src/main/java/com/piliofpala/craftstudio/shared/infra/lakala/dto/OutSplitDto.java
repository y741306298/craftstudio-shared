package com.piliofpala.craftstudio.shared.infra.lakala.dto;

import lombok.Data;

@Data
public class OutSplitDto {

    private String out_sub_order_no;
    private String merchant_no;
    private String term_no;
    private String amount;
    private String settle_type;

}
