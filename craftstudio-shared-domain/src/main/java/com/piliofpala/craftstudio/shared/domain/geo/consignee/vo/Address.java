package com.piliofpala.craftstudio.shared.domain.geo.consignee.vo;

import com.piliofpala.craftstudio.shared.domain.geo.world.vo.World;

public class Address {
    private String terminalRegionCode;//最后一级行政编码,前缀表示国家，比如CN-110101001表示：中国北京东城区东华门街道
    private String detailAddress;//用户自由编辑的详细地址，比如小区单元，门牌号等

    public Address() {
    }

    public Address(String terminalRegionCode, String detailAddress) {
        this.terminalRegionCode = terminalRegionCode;
        this.detailAddress = detailAddress;
    }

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

    public boolean valid(){
        return terminalRegionCode!=null && detailAddress!=null;
    }

    /**
     * 根据终端区域编码和详细地址生成完整的地址字符串（从省市区到详细地址）
     * @param world 世界地理信息对象
     * @return 完整的地址字符串，格式为：省 市 区 街道 详细地址
     */
    public String buildFullAddressString(World world) {
        if (world == null || terminalRegionCode == null || detailAddress == null) {
            return "";
        }
        
        String regionChainText = world.buildRegionChainNameText(terminalRegionCode);
        if (regionChainText == null || regionChainText.isEmpty()) {
            return detailAddress;
        }
        
        return regionChainText + " " + detailAddress;
    }
}
