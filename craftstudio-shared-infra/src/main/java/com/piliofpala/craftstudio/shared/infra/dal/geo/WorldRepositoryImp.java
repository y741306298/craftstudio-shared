package com.piliofpala.craftstudio.shared.infra.dal.geo;

import com.piliofpala.craftstudio.shared.domain.geo.world.repository.WorldRepository;
import com.piliofpala.craftstudio.shared.domain.geo.world.vo.World;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;

@Repository
public class WorldRepositoryImp implements WorldRepository {
    @Autowired
    private ResourceLoader resourceLoader;
    private World worldCache = null;
    @Override
    public World loadWorld() {
        if(worldCache!=null){
            return worldCache;
        }
        // 使用 "classpath:" 前缀明确指定资源位置
        Resource resource = resourceLoader.getResource("classpath:world.json");
        // 读取前可进行安全检查
        if (resource.exists()) {
            try (InputStream inputStream = resource.getInputStream()) {
                // 处理输入流，例如读取属性或解析JSON
                byte[] data = inputStream.readAllBytes();
                String content = new String(data);
                ObjectMapper mapper = new ObjectMapper();
                worldCache = mapper.readValue(content, World.class);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } else {
            System.err.println("文件未找到!");
        }
        return worldCache;
    }
}
