package com.piliofpala.craftstudio.shared.infra.dal.base;

import com.piliofpala.craftstudio.shared.domain.base.entity.BaseEntity;
import com.piliofpala.craftstudio.shared.domain.base.exception.BusinessNotAllowException;
import com.piliofpala.craftstudio.shared.domain.base.repository.JsonResourceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public abstract class JsonResourceRepositoryImp<E extends BaseEntity<String>> implements JsonResourceRepository<E> {

    @Autowired
    ResourceLoader resourceLoader;
    @Autowired
    ObjectMapper objectMapper;

    private volatile List<E> cache;

    /**
     * classpath 资源路径
     * @return classpath:json/xxx.json
     */
    protected abstract String classpathLocation();

    /**
     * 资源描述
     * @return 如权限策略,权限组
     */
    protected abstract String resourceDesc();
    /**
     * 从资源加载数据
     * @return 从json文件解析的对象
     */
    protected abstract List<E> loadFromResource();

    protected <T> T readValue(Class<T> type) {
        Resource resource = resourceLoader.getResource(classpathLocation());
        if (!resource.exists()) {
            throw BusinessNotAllowException.badParamsException(resourceDesc() + "资源未找到: " + classpathLocation());
        }
        try (InputStream inputStream = resource.getInputStream()) {
            return objectMapper.readValue(inputStream, type);
        } catch (IOException e) {
            throw BusinessNotAllowException.badParamsException(resourceDesc() + "资源加载失败");
        }
    }

    @Override
    public List<E> load() {
        if (cache != null) {
            return cache;
        }
        cache = loadFromResource();
        return cache;
    }

    @Override
    public E findById(String id) {
        if (id == null) {
            return null;
        }
        return load().stream()
                .filter(e -> id.equals(e.getId()))
                .findFirst()
                .orElse(null);
    }

    @Override
    public Set<E> findByIds(Set<String> ids) {
        if (ids == null) {
            return null;
        }
        return load().stream()
                .filter(e -> ids.contains(e.getId()))
                .collect(Collectors.toSet());
    }
}
