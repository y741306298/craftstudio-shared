package com.piliofpala.craftstudio.shared.infra.dal.geo.consignee.po;

import com.piliofpala.craftstudio.shared.domain.geo.consignee.vo.Consignee;
import lombok.Data;

@Data
public class ConsigneePO {
    private String name;
    private String phone;
    private AddressPO address;
    public Consignee toDO(){
        Consignee consignee = new Consignee();
        consignee.setName(name);
        consignee.setPhone(phone);
        consignee.setAddress(address.toDO());
        return consignee;
    }
    public static ConsigneePO fromDO(Consignee consignee) {
        ConsigneePO po = new ConsigneePO();
        po.setName(consignee.getName());
        po.setPhone(consignee.getPhone());
        po.setAddress(AddressPO.fromDO(consignee.getAddress()));
        return po;
    }
}
