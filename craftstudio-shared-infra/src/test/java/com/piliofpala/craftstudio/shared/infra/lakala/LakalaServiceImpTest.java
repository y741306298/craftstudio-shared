package com.piliofpala.craftstudio.shared.infra.lakala;

import com.piliofpala.craftstudio.shared.infra.lakala.req.SpecialCreateRequest;
import com.piliofpala.craftstudio.shared.infra.lakala.resp.SpecialCreateResponse;
import com.piliofpala.craftstudio.shared.infra.lakala.utils.PemUtil;
import com.piliofpala.craftstudio.shared.infra.lakala.utils.Signer;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.security.PrivateKey;
import java.util.HashMap;
import java.util.Map;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
public class LakalaServiceImpTest {

    @Autowired
    private LakalaServiceImp lakalaServiceImp;

    @Autowired
    private Signer signer;

    @Test
    public void testSpecialCreateWithAlipay() throws Exception {
        SpecialCreateRequest request = new SpecialCreateRequest();
        request.setExternalCustomerNo("8223380731100N7");
        request.setOut_order_no("ORDER" + System.currentTimeMillis());
        request.setTotal_amount(1L);
        request.setCounter_param("ALIPAY");
        request.setCallback_url("http://example.com/pay/callback");
        request.setReturn_url("http://example.com/pay/return");
        request.setOrder_info("测试订单-支付宝支付");

        SpecialCreateResponse response = lakalaServiceImp.specialCreate(request);

        Assertions.assertNotNull(response);
        Assertions.assertEquals(request.getOut_order_no(), response.getOut_order_no());
        Assertions.assertNotNull(response.getPay_order_no());
        Assertions.assertNotNull(response.getCounter_url());
    }

    @Test
    public void testVerifySignature() throws Exception {
        String headersStr = "LKLAPI-SHA256withRSA timestamp=\"1779346801\",nonce_str=\"M3atmsfnhS6V\",signature=\"CVRPX9vfcevHZR2ADTDrlkIX9aYlmB/wKh8I9Ty5ShwSFKGk0DLYVUKK/0vrPJXd2RUeptjths16d+YTS5lVb4CyrYCBTMt6XoGQa4a5TQeuthJjzaH7BcxFxTvTYfFrkBI8hEm2oeic0yp3g+SLydcCkl1l1W9lK2z2Os58kQl1nqy/+F/IL6UEr7552LtZRJi84Cc4rRQVazt1TjFHmAG8NpEBF/Pq97HoW5oD5xuVsq6lIPLFIDOv+PfnIDefEQ2xraHt6h0wOQmTOgWiM3cEbWdpUBXrqPIe/ceqRKWuaOWE6rvLhNmP/+sPuMOljjgI1Qa5V9i1UePY64Z6NQ==\"";
        
        String body = "{\"channel_id\":\"95\",\"merchant_no\":\"8223380731100N7\",\"order_create_time\":\"20260521142955\",\"order_efficient_time\":\"20260523142954\",\"order_info\":\"企业账户充值\",\"order_status\":\"2\",\"order_trade_info\":{\"acc_discount_amount\":\"\",\"acc_mdiscount_amount\":\"\",\"acc_other_discount_amount\":\"\",\"acc_settle_amount\":\"1\",\"acc_trade_no\":\"2026052122001473601451410359\",\"acc_type\":\"04\",\"busi_type\":\"SCPAY\",\"log_no\":\"66224348795703\",\"pay_mode\":\"ALIPAY\",\"payer_amount\":1,\"request_ip\":\"114.103.188.64\",\"settle_merchant_no\":\"8223380731100N7\",\"settle_term_no\":\"P3361970\",\"trade_amount\":1,\"trade_no\":\"20260521110113230266224348795703\",\"trade_remark\":\"\",\"trade_status\":\"S\",\"trade_time\":\"20260521143147\",\"trade_type\":\"PAY\",\"user_id1\":\"133****8430\",\"user_id2\":\"2088542676173605\"},\"out_order_no\":\"ORG_ACCOUNT_TOP_UP-2050211195883741186-1779344994435\",\"pay_order_no\":\"26052111012001101011714809197\",\"term_no\":\"P3361970\",\"total_amount\":1,\"trans_merchant_no\":\"8223380731100N7\",\"trans_term_no\":\"P3361970\"}";

        boolean result = lakalaServiceImp.verifySignature(headersStr, body);

        Assertions.assertTrue(result, "签名验证应该通过");
    }

}
