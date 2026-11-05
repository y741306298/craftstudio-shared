package com.piliofpala.craftstudio.shared.infra.geo;

import com.piliofpala.craftstudio.shared.infra.geo.recognizer.IConsigneeRecognizer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
public class ConsigneeRecognizerTest {
    @Autowired
    IConsigneeRecognizer aliCloudConsigneeRecognizer;
    @Test
    public void tesConsigneeRecognizer(){
        long startTime = System.currentTimeMillis();
        var consignee = aliCloudConsigneeRecognizer.recognize("张三 13349138430 山西省 运城市 临猗县 角杯乡清池村");
        assert consignee.getName().equals("张三");
        assert consignee.getPhone().equals("13349138430");
        assert consignee.getAddress().getDetailAddress().equals("清池村");
        assert consignee.getAddress().getTerminalRegionCode().equals("CN-140821109");
        System.out.println("cost time:"+(System.currentTimeMillis()-startTime)/1000);

        var consignee2 = aliCloudConsigneeRecognizer.recognize("李四13349138431北京市市辖区东城区东华门街道建材城西路27号楼7单元603");
        assert consignee2.getName().equals("李四");
        assert consignee2.getPhone().equals("13349138431");
        assert consignee2.getAddress().getDetailAddress().equals("建材城西路27号楼7单元603");
        assert consignee2.getAddress().getTerminalRegionCode().equals("CN-110101001");
    }
}
