package com.piliofpala.craftstudio.shared.application.geo.consignee.dto;


import com.piliofpala.craftstudio.shared.domain.geo.consignee.vo.Address;
import com.piliofpala.craftstudio.shared.domain.geo.world.vo.World;

public class AddressDTO {
    private String terminalRegionCode;
    private String detailAddress;
    private String fullAddressText;

    public String getTerminalRegionCode() {
        return terminalRegionCode;
    }

    public void setTerminalRegionCode(String terminalRegionCode) {
        this.terminalRegionCode = terminalRegionCode;
    }

    public String getDetailAddress() {
        return detailAddress;
    }

    public void setDetailAddress(String detailAddress) {
        this.detailAddress = detailAddress;
    }

    public String getFullAddressText() {
        return fullAddressText;
    }

    public void setFullAddressText(String fullAddressText) {
        this.fullAddressText = fullAddressText;
    }

    public Address toDO() {
        Address address = new Address();
        address.setTerminalRegionCode(terminalRegionCode);
        address.setDetailAddress(detailAddress);
        return address;
    }

    public static AddressDTO fromDO(Address address, World world) {
        if(address == null) {
            return null;
        }
        var dto = new AddressDTO();
        dto.terminalRegionCode = address.getTerminalRegionCode();
        dto.detailAddress = address.getDetailAddress();
        if(world!=null){
            dto.fullAddressText = world.buildRegionChainNameText(address.getTerminalRegionCode())
                    + " " + address.getDetailAddress();
        }
        return dto;
    }
}
