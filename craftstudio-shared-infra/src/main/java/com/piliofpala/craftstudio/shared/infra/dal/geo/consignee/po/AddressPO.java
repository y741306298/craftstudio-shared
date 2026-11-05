package com.piliofpala.craftstudio.shared.infra.dal.geo.consignee.po;

import com.piliofpala.craftstudio.shared.domain.geo.consignee.vo.Address;
import lombok.Data;

@Data
public class AddressPO {
    private String terminalRegionCode;
    private String detailAddress;
    public Address toDO(){
        Address address = new Address();
        address.setTerminalRegionCode(terminalRegionCode);
        address.setDetailAddress(detailAddress);
        return address;
    }
    public static AddressPO fromDO(Address address) {
        AddressPO po = new AddressPO();
        po.setTerminalRegionCode(address.getTerminalRegionCode());
        po.setDetailAddress(address.getDetailAddress());
        return po;
    }
}
