package com.piliofpala.craftstudio.shared.infra.lakala.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class LakalaPaymentCallbackRequest {
    @Data
    public static class OrderTradeInfo {
        @JsonProperty("pay_mode")
        private String payMode;

    }
    @JsonProperty("pay_order_no")
    private String payOrderNo;

    @JsonProperty("out_order_no")

    private String outOrderNo;

    @JsonProperty("total_amount")
    private Long totalAmount;

    @JsonProperty("order_trade_info")
    private OrderTradeInfo orderTradeInfo;

    @JsonProperty("order_status")
    private String orderStatus;
}
