package com.piliofpala.craftstudio.shared.infra.db.mysql;
import com.piliofpala.craftstudio.shared.domain.base.repository.PagedQuery;
import com.piliofpala.craftstudio.shared.domain.base.entity.BaseEntity;
import com.piliofpala.craftstudio.shared.infra.db.LongIDEntity;
import com.piliofpala.craftstudio.shared.infra.db.StringIDEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
public class MysqlTest {
    @Autowired
    TestMysqlRepository testRepository;
    @Test
    public void testDB(){
        System.out.println("testDB");
        LongIDEntity entity = new LongIDEntity();
        entity.setName("testName");
        entity = testRepository.add(entity);
        assert entity.getId()!=null;
        assert "testName".equals(entity.getName());
        entity.setName("testName2");
        testRepository.update(entity);
        assert "testName2".equals(entity.getName());
        testRepository.delete(entity);
        entity = testRepository.findById(entity.getId());
        assert entity==null;
    }
    @Test
    public void testAdd(){
        LongIDEntity entity = new LongIDEntity();
        entity.setName("testName");
        entity = testRepository.add(entity);
        assert entity.getId()!=null;

        var entities = testRepository.batchAdd(List.of(new LongIDEntity("name1"),new LongIDEntity("name2")));
        entities.stream().allMatch(e->e.getId()!=null);
    }

    @Test
    public void testDelete(){
        List<LongIDEntity> entities = new ArrayList<>();
        for(int i = 0;i<10;i++) {
            LongIDEntity entity = new LongIDEntity();
            entity.setName("testDelete"+i);
            entity = testRepository.add(entity);
            entities.add(entity);
        }
        assert entities.size()==10;
        var singleDeleteEntity = entities.get(0);
        testRepository.delete(singleDeleteEntity);
        assert testRepository.findById(singleDeleteEntity.getId()) == null;

        var batchDeleteEntities = entities.subList(1,entities.size());
        assert batchDeleteEntities.size()==9;

        testRepository.batchDeleteByIds(batchDeleteEntities.stream().map(BaseEntity::getId).toList());
        var entitiesMap = testRepository.findByIds(batchDeleteEntities.stream().map(BaseEntity::getId).toList());
        assert entitiesMap.isEmpty();
    }

    @Test
    public void testQuery(){
        var pagedResult = testRepository.pagedList(new PagedQuery(0,10));
        var entities = testRepository.findByIds(pagedResult.items().stream().map(BaseEntity::getId).toList());
        assert entities.size()==pagedResult.items().size();
        long total = testRepository.total();
        assert total==pagedResult.total();
    }

    @Test
    public void testExistByIds(){
        LongIDEntity entity1 = testRepository.add(new LongIDEntity("existByIdsName1"));
        LongIDEntity entity2 = testRepository.add(new LongIDEntity("existByIdsName2"));

        var result = testRepository.existByIds(new HashSet<>(List.of(entity1.getId(), entity2.getId(), -1L)));

        assert result.size() == 3;
        assert Boolean.TRUE.equals(result.get(entity1.getId()));
        assert Boolean.TRUE.equals(result.get(entity2.getId()));
        assert Boolean.FALSE.equals(result.get(-1L));
    }

    @Test
    public void testFilterQuery(){
        LongIDEntity entity = new LongIDEntity();
        String name = "testFilterQueryName"+System.currentTimeMillis();
        entity.setName(name);
        entity = testRepository.add(entity);
        var pagedResult = testRepository.filterPagedList(Map.of("name",entity.getName()), new PagedQuery(0,10));
        assert pagedResult.items().size()==1;
        var ids = testRepository.filterListIds(Map.of("name", entity.getName()));
        assert ids.size() == 1;
        assert ids.contains(entity.getId());
    }

    @Test
    public void testFuzzySearchQuery(){
        LongIDEntity entity = new LongIDEntity();
        String name = "testFuzzySearchQueryName"+System.currentTimeMillis();
        entity.setName(name);
        entity = testRepository.add(entity);
        var pagedResult = testRepository.fuzzyPagedSearch( Map.of("name","Fuzzy"),new PagedQuery(0,10));
        assert !pagedResult.items().isEmpty();
        assert pagedResult.items().stream().anyMatch(e->e.getName().equals(name));
    }
}
