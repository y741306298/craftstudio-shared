package com.piliofpala.craftstudio.shared.interfaces;

import com.piliofpala.craftstudio.shared.infra.auth.jwt.JWTUtil;
import com.piliofpala.craftstudio.shared.interfaces.base.dto.resp.ApiResponse;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc // 自动配置 MockMvc

public class JWTTest {
    @Autowired
    private MockMvc mockMvc;
    @Test
    void test() throws Exception {
        System.out.println("test");
        mockMvc.perform(get("/test")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(ApiResponse.RepStatusCode.badParams));
    }

    @Test
    void testJWT() throws Exception {
        System.out.println("testJWT");

        //无token
        mockMvc.perform(get("/test")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(ApiResponse.RepStatusCode.badParams));

        //无效token
        mockMvc.perform(get("/test")
                        .header("accessToken", "fake token")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(ApiResponse.RepStatusCode.unAuth));


        //有效token
        Map<String,String> payload = new HashMap<>();
        payload.put("uid", "testUid");
        payload.put("name", "testName");
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.MINUTE,30);
        String accessToken = JWTUtil.getToken(payload, JWTUtil.accessSecret, calendar.getTime());
        mockMvc.perform(get("/test")
                        .header("accessToken", accessToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(ApiResponse.RepStatusCode.success))
                .andExpect(jsonPath("$.data").value("testName"));
    }

}
