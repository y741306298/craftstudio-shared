package com.piliofpala.craftstudio.shared.infra.db.mongo;
import com.piliofpala.craftstudio.shared.domain.base.repository.PagedQuery;
import com.piliofpala.craftstudio.shared.domain.base.entity.BaseEntity;
import com.piliofpala.craftstudio.shared.infra.db.StringIDEntity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Map;


@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
public class MongoTest {
    @Autowired
    TestMongoRepository testRepository;
    @Test
    public void testDB(){
        System.out.println("testDB");
        StringIDEntity entity = new StringIDEntity();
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
        StringIDEntity entity = new StringIDEntity();
        entity.setName("testName");
        entity = testRepository.add(entity);
        assert entity.getId()!=null;
    }

    @Test
    public void testDelete(){
        List<StringIDEntity> entities = new ArrayList<>();
        for(int i = 0;i<10;i++) {
            StringIDEntity entity = new StringIDEntity();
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
        StringIDEntity entity1 = new StringIDEntity();
        entity1.setName("existByIdsName1");
        entity1 = testRepository.add(entity1);

        StringIDEntity entity2 = new StringIDEntity();
        entity2.setName("existByIdsName2");
        entity2 = testRepository.add(entity2);

        String missingId = "missing-" + System.currentTimeMillis();
        var result = testRepository.existByIds(new HashSet<>(List.of(entity1.getId(), entity2.getId(), missingId)));

        assert result.size() == 3;
        assert Boolean.TRUE.equals(result.get(entity1.getId()));
        assert Boolean.TRUE.equals(result.get(entity2.getId()));
        assert Boolean.FALSE.equals(result.get(missingId));
    }

    @Test
    public void testFilterQuery(){
        StringIDEntity entity = new StringIDEntity();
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
        StringIDEntity entity = new StringIDEntity();
        String name = "myTestFuzzySearchQueryName"+System.currentTimeMillis();
        entity.setName(name);
        entity = testRepository.add(entity);
        var pagedResult = testRepository.fuzzyPagedSearch( Map.of("name","Fuzzy"), new PagedQuery(0,10));
        assert !pagedResult.items().isEmpty();
        assert pagedResult.items().stream().anyMatch(e->e.getName().equals(name));
    }

    @Test
    public void testFuzzySearchQueryWithSpecialCharacters(){
        String keyword = "网格布(大";
        StringIDEntity entity = new StringIDEntity();
        String name = "myTest" + keyword + System.currentTimeMillis();
        entity.setName(name);
        entity = testRepository.add(entity);

        var pagedResult = testRepository.fuzzyPagedSearch(Map.of("name", keyword), new PagedQuery(0,10));

        assert !pagedResult.items().isEmpty();
        assert pagedResult.items().stream().anyMatch(e -> e.getName().equals(name));
    }
}
