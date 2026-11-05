package com.piliofpala.craftstudio.shared.infra.lakala;

import com.piliofpala.craftstudio.shared.infra.lakala.req.SpecialCreateRequest;
import com.piliofpala.craftstudio.shared.infra.lakala.resp.SpecialCreateResponse;

public interface LakalaService {
    SpecialCreateResponse specialCreate(SpecialCreateRequest request) throws Exception;
    boolean verifySignature(String headersStr, String body);
    LakalaService useTestEnv();
    LakalaService useProdEnv();
}
