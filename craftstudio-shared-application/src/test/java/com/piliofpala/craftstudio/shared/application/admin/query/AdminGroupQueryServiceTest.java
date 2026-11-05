package com.piliofpala.craftstudio.shared.application.admin.query;

import com.piliofpala.craftstudio.shared.application.admin.dto.group.AdminGroupDetailResult;
import com.piliofpala.craftstudio.shared.domain.admin.group.entity.AdminGroup;
import com.piliofpala.craftstudio.shared.domain.admin.group.repository.AdminGroupRepository;
import com.piliofpala.craftstudio.shared.domain.admin.permission.repository.PermissionTreeRepository;
import com.piliofpala.craftstudio.shared.domain.admin.permission.vo.PermissionTree;
import com.piliofpala.craftstudio.shared.domain.admin.policy.entity.AdminPolicy;
import com.piliofpala.craftstudio.shared.domain.admin.policy.repository.AdminPolicyRepository;
import com.piliofpala.craftstudio.shared.domain.base.exception.BusinessNotAllowException;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 测试管理员组查询服务。
 */

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@Slf4j
public class AdminGroupQueryServiceTest {

    @Autowired
    AdminGroupQueryService adminGroupQueryService;

    @Autowired
    AdminGroupRepository adminGroupRepository;

    @Autowired
    PermissionTreeRepository adminTreeRepository;

    @Autowired
    AdminPolicyRepository adminPolicyRepository;


    private String uniqueSuffix() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    }

    // ==================== getAdminGroupById ====================

    @Test
    void getAdminGroupByIdWhenIdEmptyThenThrow() {
        // id为空→抛异常
        BusinessNotAllowException ex = assertThrows(BusinessNotAllowException.class,
                () -> adminGroupQueryService.getAdminGroupById(""));
        assertEquals(BusinessNotAllowException.BusinessExceptionCode.badParams, ex.getExceptionCode());
    }

    @Test
    void getAdminGroupByIdWhenGroupNotExistsThenThrow() {
        // 组不存在→抛异常
        BusinessNotAllowException ex = assertThrows(BusinessNotAllowException.class,
                () -> adminGroupQueryService.getAdminGroupById("9999-" + uniqueSuffix()));
        assertEquals(BusinessNotAllowException.BusinessExceptionCode.badParams, ex.getExceptionCode());
    }

    @Test
    void getAdminGroupByIdWhenValidThenSuccess() {
        // 正常查询→成功
        AdminGroupDetailResult result = adminGroupQueryService.getAdminGroupById("1");
        assertNotNull(result);
        assertEquals("1", result.getId());
        assertEquals("超级管理员组", result.getName());
        assertFalse(result.getAdminPolicies().isEmpty(), "应展开策略对象");
    }

    @Test
    void getAdminGroups() {
        List<AdminGroup> allAdminGroups = adminGroupRepository.load();
        for (AdminGroup adminGroup : allAdminGroups) {
            System.out.println("name: " + adminGroup.getName());
        }
        assertNotNull(allAdminGroups);
        assertFalse(allAdminGroups.isEmpty());
        assertTrue(allAdminGroups.size() == 3);
    }

    @Test
    void loadPermissionTree() {
        List<PermissionTree> trees = adminTreeRepository.load();
        assert (trees.size() == 1);
        PermissionTree permissionTree = trees.get(0);
        assertNotNull(permissionTree);
        System.out.println(permissionTree);
    }

    @Test
    void loadAdminPolicies() {
        List<AdminPolicy> allPresetAdminPolicies = adminPolicyRepository.load();
        assertNotNull(allPresetAdminPolicies);
        for (AdminPolicy adminPolicy : allPresetAdminPolicies) {
            System.out.println("name: " + adminPolicy.getName());
        }
    }
}
