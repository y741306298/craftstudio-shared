package com.piliofpala.craftstudio.shared.infra.geo.recognizer;

import com.piliofpala.craftstudio.shared.domain.geo.consignee.vo.Consignee;

public interface IConsigneeRecognizer {
    Consignee recognize(String text);
}
