package com.piliofpala.craftstudio.shared.domain.geo.world.vo;


import java.util.ArrayList;
import java.util.List;

public class Region {
    private String code;
    private String name;
    private int level;
    private List<Region> children;

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public List<Region> getChildren() {
        return children;
    }

    public void setChildren(List<Region> children) {
        this.children = children;
    }

    public Region findRegionByCode(String regionCode) {
        if(children==null){
            return null;
        }
        for(Region region:children){
            if(regionCode.equals(region.getCode())) {//已经完全匹配
                return region;
            }else if(regionCode.startsWith(region.getCode())){//发现是目标的祖先地区
                return region.findRegionByCode(regionCode);//去父地区找
            }
        }
        return null;
    }

    public Region findParentRegionByCode(String regionCode) {
        if(children==null){
            return null;
        }
        for(Region region:children){
            if(regionCode.equals(region.getCode())) {//已经完全匹配
                return this;
            }else if(regionCode.startsWith(region.getCode())){//发现是目标的祖先地区
                return region.findParentRegionByCode(regionCode);//去祖先地区找
            }
        }
        return null;
    }

    public List<Region> findAncestorRegionByCode(String regionCode) {
        List<Region> regions = new ArrayList<>();
        if(children==null){
            return regions;
        }
        for(Region region:children){
            //发现是目标的祖先地区
            if(regionCode.startsWith(region.getCode()) && !regionCode.equals(region.getCode())){
                regions.add(region);
                regions.addAll(region.findAncestorRegionByCode(regionCode));//继续在祖先地区中找
            }
        }
        return regions;
    }

    public boolean isFullUnderParent(List<Region> childRegions) {
        if(childRegions==null || childRegions.size()!=children.size()){
            return false;
        }
        for(Region child : children){
            if(childRegions.stream().noneMatch(c->c.getCode().equals(child.getCode()))){
                return false;
            }
        }
        return true;
    }

    public boolean isFullUnderParentWithRegionCode(List<String> childRegionCodes) {
        if(childRegionCodes==null){
            return false;
        }
        for(Region child : children){
            if(childRegionCodes.stream().noneMatch(code->code.equals(child.getCode()))){
                return false;
            }
        }
        return true;
    }

    public boolean isTerminal(){
        return children == null || children.isEmpty();
    }
    /**
     * 是否是后代地区
     * @param regionCode 目标地区码
     * @return 判断结果
     */
    public static boolean isDescendantsRegion(String regionCode, String testRegionCode) {
        //以其开头，但不完全相等，认为是后代地区
        return testRegionCode.startsWith(regionCode) && !testRegionCode.equals(regionCode);
    }

    /**
     * 获取所在省代码
     * @return 如果当前行政区高于省（e.g.国），则返回null
     */
    public String provinceCode() {
        if(code.length()<5) {
            return null;
        }
        return code.substring(0,5);

    }

    /**
     * 获取所在（地级）市代码
     * @return 如果当前行政区高于（地级）市(e.g.国、省)，则返回null
     */
    public String cityCode() {
        if(code.length()<7) {
            return null;
        }
        return code.substring(0,7);
    }
}
