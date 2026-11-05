package com.piliofpala.craftstudio.shared.application.geo.consignee.service;

import com.piliofpala.craftstudio.shared.domain.geo.consignee.vo.Consignee;
import com.piliofpala.craftstudio.shared.application.geo.consignee.dto.ConsigneeDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ConsigneeAssembleAppService {
    @Autowired
    AddressAssembleAppService addressAssembleAppService;
    public ConsigneeDTO assembleAddress (Consignee consignee) {
        ConsigneeDTO dto = new ConsigneeDTO();
        dto.setName(consignee.getName());
        dto.setPhone(consignee.getPhone());
        dto.setAddress(addressAssembleAppService.assembleAddress(consignee.getAddress()));
        return dto;
    }
}
