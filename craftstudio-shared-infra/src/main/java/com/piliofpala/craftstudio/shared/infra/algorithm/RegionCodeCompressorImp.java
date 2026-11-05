package com.piliofpala.craftstudio.shared.infra.algorithm;

import com.piliofpala.craftstudio.shared.domain.geo.world.algorithm.RegionCodeCompressor;
import com.piliofpala.craftstudio.shared.domain.geo.world.repository.WorldRepository;
import com.piliofpala.craftstudio.shared.domain.geo.world.vo.Region;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class RegionCodeCompressorImp implements RegionCodeCompressor {
    private List<RegionNode> countryNodes;
    @Autowired
    WorldRepository worldRepository;
    private static class RegionNode {
        private String code;
        private String name;
        private List<RegionNode> children;
        private boolean support = false;
        public static RegionNode fromRegion(Region region) {
            RegionNode node = new RegionNode();
            node.code = region.getCode();
            node.name = region.getName();
            if (region.getChildren()!=null) {
                node.children = region.getChildren().stream().map(RegionNode::fromRegion).toList();
            }
            return node;
        }

        public void fillRegionCodes(Collection<String> regionCodes) {
            if(support) {//如果已经支持直接返回，防止重复填充一些相同的regionCode
                return;
            }
            if(regionCodes.stream().anyMatch(regionCode->code.startsWith(regionCode))) {
                support = true;
            }
            if(children!=null && !children.isEmpty()) {
                children.forEach(child->child.fillRegionCodes(regionCodes));
                if(children.stream().allMatch(child->child.support)) {
                    //如果子地区填充后发现满员，则当前地区直接支持
                    support = true;
                }
            }

        }
        public void removeRegionCodes(Collection<String> regionCodes) {
            if(regionCodes==null || regionCodes.isEmpty()){
                return;
            }
            if(support){
                if(regionCodes.stream().anyMatch(regionCode->code.startsWith(regionCode))) {
                    //如果待取消支持地区中存在本地区的祖先地区，则取消
                    support = false;
                }
                if(regionCodes.stream().anyMatch(regionCode->regionCode.startsWith(code))) {
                    //如果后代地区存在被取消支持的,本地区也必须被取消
                    support = false;
                }
            }

            if(children!=null) {
                children.forEach(child->child.removeRegionCodes(regionCodes));
            }
        }

        public List<String> buildCompressedRegionCodes() {
            if(support){
                return Collections.singletonList(this.code);
            }

            List<String> codes = new ArrayList<>();
            if(children!=null) {
                children.forEach(child->codes.addAll(child.buildCompressedRegionCodes()));
            }
            return codes;
        }

        public void clean(){
            this.support = false;
            if(children!=null) {
                children.forEach(RegionNode::clean);
            }
        }
    }

    @PostConstruct
    public void init() {
        var world = worldRepository.loadWorld();
        countryNodes = world.getCountries().stream().map(RegionNode::fromRegion).toList();
    }

    @Override
    public void fillRegionCodes(Collection<String> regionCodes) {
        this.countryNodes.forEach(countryNode->countryNode.fillRegionCodes(regionCodes));
    }

    @Override
    public void removeRegionCodes(Collection<String> regionCodes) {
        this.countryNodes.forEach(countryNode->countryNode.removeRegionCodes(regionCodes));
    }

    @Override
    public Set<String> buildCompressedRegionCodes() {
        Set<String> regionCodes = new HashSet<>();
        this.countryNodes.forEach(countryNode->{
            regionCodes.addAll(countryNode.buildCompressedRegionCodes());
        });

        return regionCodes;
    }

    @Override
    public void clean() {
        this.countryNodes.forEach(RegionNode::clean);
    }

}
