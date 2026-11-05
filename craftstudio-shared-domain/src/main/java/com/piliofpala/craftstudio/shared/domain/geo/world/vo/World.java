package com.piliofpala.craftstudio.shared.domain.geo.world.vo;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 聚合根
 */
public class World {
    private List<Region> countries;

    public List<Region> getCountries() {
        return countries;
    }

    public void setCountries(List<Region> countries) {
        this.countries = countries;
    }

    public boolean isRegionCodeValid(String regionCode) {
        return findRegionByCode(regionCode)!=null;
    }

    public List<Region> getChildRegionsByCode(String parentRegionCode) {
        if(parentRegionCode == null){
            return countries;
        }
        var parentRegion = findRegionByCode(parentRegionCode);
        if(parentRegion==null){
            return null;
        }
        return parentRegion.getChildren();
    }

    public Region findRegionByCode(String regionCode) {
        if(regionCode==null){
            return null;
        }
        for(Region country:countries){
            if(regionCode.equals(country.getCode())){
                return country;
            }else{
                return country.findRegionByCode(regionCode);//否则去国家里找
            }
        }
        return null;
    }

    public Region getParentRegion(String regionCode) {
        if(regionCode==null){
            return null;
        }
        for(Region country:countries){
            if(regionCode.equals(country.getCode())){//国家没有父地区
                return null;
            }else{
                return country.findParentRegionByCode(regionCode);//否则去国家里找
            }
        }
        return null;
    }

    public List<Region> findAncestorRegions(String regionCode) {
        List<Region> regions = new ArrayList<>();
        if(regionCode==null){
            return regions;
        }
        for(Region country: countries){
            if(regionCode.startsWith(country.getCode())) {
                if(!regionCode.equals(country.getCode())){//不是国家地区，添加作为祖先地区
                    regions.add(country);
                    regions.addAll(country.findAncestorRegionByCode(regionCode));//继续在祖先国家中找
                }else {
                    return regions;
                }
                break;
            }
        }
        return regions;
    }

    public List<Region> getBrotherRegions(String regionCode) {
        Region parentRegion = getParentRegion(regionCode);
        if(parentRegion==null){
            return new ArrayList<>();
        }
        return parentRegion.getChildren().stream().filter(child -> !regionCode.equals(child.getCode())).toList();
    }

    public String buildRegionChainNameText(Region lastRegion){
        if(lastRegion==null){
            return "";
        }
        List<Region> ancestorRegions = findAncestorRegions(lastRegion.getCode());
        return ancestorRegions.stream().map(Region::getName).collect(Collectors.joining(" ")) + " " + lastRegion.getName();
    }
    public String buildRegionChainNameText(String lastRegionCode){
        if(lastRegionCode==null){
            return "";
        }
        Region lastRegion = findRegionByCode(lastRegionCode);
        if(lastRegion==null){
            return "";
        }
        List<Region> ancestorRegions = findAncestorRegions(lastRegionCode);
        return ancestorRegions.stream().map(Region::getName).collect(Collectors.joining(" ")) + " " + lastRegion.getName();
    }



}
