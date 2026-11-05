package com.piliofpala.craftstudio.shared.application.geo.consignee.dto;


import com.piliofpala.craftstudio.shared.domain.geo.consignee.vo.Consignee;
import com.piliofpala.craftstudio.shared.domain.geo.world.vo.World;

public class ConsigneeDTO {
    private String name;
    private String phone;
    private AddressDTO address;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public AddressDTO getAddress() {
        return address;
    }

    public void setAddress(AddressDTO address) {
        this.address = address;
    }

    public Consignee toDO(){
        Consignee consignee = new Consignee();
        consignee.setName(name);
        consignee.setPhone(phone);
        consignee.setAddress(address.toDO());
        return consignee;
    }

    public static ConsigneeDTO fromDO(Consignee consignee, World world){
        ConsigneeDTO dto = new ConsigneeDTO();
        dto.setName(consignee.getName());
        dto.setPhone(consignee.getPhone());
        dto.setAddress(AddressDTO.fromDO(consignee.getAddress(),world));
        return dto;
    }
}
