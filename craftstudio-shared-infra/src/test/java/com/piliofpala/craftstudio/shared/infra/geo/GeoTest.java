package com.piliofpala.craftstudio.shared.infra.geo;

import com.piliofpala.craftstudio.shared.domain.geo.world.algorithm.RegionCodeCompressor;
import com.piliofpala.craftstudio.shared.domain.geo.world.repository.WorldRepository;
import com.piliofpala.craftstudio.shared.domain.geo.world.vo.Region;
import com.piliofpala.craftstudio.shared.domain.geo.world.vo.World;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
public class GeoTest {
    @Autowired
    WorldRepository worldRepository;
    @Autowired
    RegionCodeCompressor regionCodeCompressor;
    @Test
    public void testLoadWorld(){
        var world = worldRepository.loadWorld();
        assert world.findRegionByCode("CN-11")!=null;
    }

    @Test
    public void testRegionCodeCompressor(){
        World world = worldRepository.loadWorld();
        Region region = world.findRegionByCode("CN-341882");
        assert region!=null && region.getCode().equals("CN-341882");
        Region parentRegion = world.getParentRegion("CN-341882");
        assert parentRegion!=null && parentRegion.getCode().equals("CN-3418");
        List<Region> ancestorRegions = world.findAncestorRegions("CN-341882");
        assert ancestorRegions.size() == 3;
        List<Region> brotherRegions = world.getBrotherRegions("CN-341882");
        assert brotherRegions.size()==8;
        assert !parentRegion.isFullUnderParent(List.of(region));
        assert !parentRegion.isFullUnderParent(brotherRegions);
        List<Region> fullRegions = new ArrayList<>(brotherRegions);
        fullRegions.add(region);
        assert parentRegion.isFullUnderParent(fullRegions);

        Region country = world.findRegionByCode("CN");
        assert country.getCode().equals("CN");
        Region countryParent = world.getParentRegion("CN");
        assert countryParent == null;
        List<Region> countryAncestorRegions = world.findAncestorRegions("CN");
        assert countryAncestorRegions.isEmpty();


        long start = System.currentTimeMillis();
        System.out.println("regionSupportTree load cost time:"+ (System.currentTimeMillis()-start)+"ms");

        var fillRegionCodes = Arrays.asList(
                "CN-11","CN-12","CN-13","CN-14","CN-15","CN-21","CN-22","CN-23","CN-31","CN-32","CN-33","CN-34"
        );
        var removeRegionCodes = Arrays.asList(
                "CN-11","CN-34"
        );
        start = System.currentTimeMillis();
        regionCodeCompressor.fillRegionCodes(fillRegionCodes);
        System.out.println("fillRegionCodes cost time:"+ (System.currentTimeMillis()-start)+"ms");

        start = System.currentTimeMillis();
        regionCodeCompressor.removeRegionCodes(removeRegionCodes);
        System.out.println("removeRegionCodes cost time:"+ (System.currentTimeMillis()-start)+"ms");

        start = System.currentTimeMillis();
        Set<String> compressedRegionCodesCodes = regionCodeCompressor.buildCompressedRegionCodes();
        System.out.println("buildCompressedRegionCodes cost time:"+ (System.currentTimeMillis()-start)+"ms");

        assert fillRegionCodes.stream().filter(rc->!removeRegionCodes.contains(rc)).collect(Collectors.toSet())
                .equals(compressedRegionCodesCodes);

        start = System.currentTimeMillis();
        regionCodeCompressor.clean();
        System.out.println("clean cost time:"+ (System.currentTimeMillis()-start)+"ms");

        start = System.currentTimeMillis();
        regionCodeCompressor.fillRegionCodes(Arrays.asList(
                "CN-11","CN-12","CN-1401","CN-15","CN-21","CN-22","CN-23","CN-31","CN-32","CN-33","CN-34"
        ));

        regionCodeCompressor.removeRegionCodes(Arrays.asList(
                "CN-110102","CN-110108","CN-110109"
        ));

        regionCodeCompressor.fillRegionCodes(Arrays.asList(
                "CN-110101","CN-110105","CN-110107"
        ));
        System.out.println(regionCodeCompressor.buildCompressedRegionCodes());
        System.out.println("business cost time:"+ (System.currentTimeMillis()-start)+"ms");
    }
}
