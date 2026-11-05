package com.piliofpala.craftstudio.shared.application.geo.consignee.service;

import com.piliofpala.craftstudio.shared.domain.geo.consignee.vo.Address;
import com.piliofpala.craftstudio.shared.domain.geo.world.repository.WorldRepository;
import com.piliofpala.craftstudio.shared.domain.geo.world.vo.World;
import com.piliofpala.craftstudio.shared.application.geo.consignee.dto.AddressDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AddressAssembleAppService {
    @Autowired
    WorldRepository worldRepository;
    public AddressDTO assembleAddress (Address address) {
        AddressDTO dto = new AddressDTO();
        dto.setTerminalRegionCode(address.getTerminalRegionCode());
        dto.setDetailAddress(address.getDetailAddress());
        World world = worldRepository.loadWorld();
        dto.setFullAddressText(world.buildRegionChainNameText(address.getTerminalRegionCode()) + " " + address.getDetailAddress());
        return dto;
    }
}
