package com.piliofpala.craftstudio.shared.infra.lakala.req;

import com.piliofpala.craftstudio.shared.infra.lakala.dto.OrderSceneFieldDto;
import com.piliofpala.craftstudio.shared.infra.lakala.dto.OutSplitDto;
import lombok.Data;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import static net.sf.jsqlparser.parser.feature.Feature.timeOut;

@Data
public class SpecialCreateRequest {
    private String externalCustomerNo;
    private String out_order_no;
    private String merchant_no;
    private String vpos_id;
    private String channel_id;
    private Long total_amount;
    private String order_efficient_time;
    private String notify_url;
    private Integer support_cancel = 0;
    private Integer support_refund = 0;
    private Integer support_repeat_pay = 1;
    private String out_user_id;
    private String callback_url;
    private String return_url;
    private String order_info;
    private String term_no;
    private String split_mark;
    private String settle_type;
    private List<OutSplitDto> out_split_info;
    private String counter_param;
    private String counter_remark;
    private String busi_type_param;
    private List<String> sgn_info;
    private String product_id;
    private String goods_mark;
    private String goods_field;
    private OrderSceneFieldDto order_scene_field;
    private String age_limit;
    private String repeat_pay_auto_refund;
    private String repeat_pay_notify;
    private String close_order_auto_refund;
    private String shop_name;
    private String inte_routing;
    private String discount_code;
    private String electrical_equipment_category;
    private String organCode;

    public void setExpiredTime(LocalDateTime expiredTime){
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
        this.order_efficient_time = expiredTime.format(formatter);
    }

    public void initDefaults() {
        if(this.order_efficient_time == null){
            setExpiredTime(LocalDateTime.now().plusHours(2));
        }
        this.merchant_no = this.externalCustomerNo;
        if (this.counter_param != null) {
            this.counter_param = "{\"pay_mode\":\"" + this.counter_param + "\"}";
        }
    }

}
