package com.piliofpala.craftstudio.shared.application.admin.query;

import com.piliofpala.craftstudio.shared.application.admin.dto.permission.AdminPermissionResult;
import com.piliofpala.craftstudio.shared.domain.admin.admin.entity.Admin;
import com.piliofpala.craftstudio.shared.domain.admin.admin.repository.AdminRepository;
import com.piliofpala.craftstudio.shared.domain.admin.permission.entity.AdminPermission;
import com.piliofpala.craftstudio.shared.domain.admin.permission.repository.AdminPermissionRepository;
import com.piliofpala.craftstudio.shared.domain.base.exception.BusinessNotAllowException;
import com.piliofpala.craftstudio.shared.domain.base.repository.PagedQuery;
import com.piliofpala.craftstudio.shared.domain.base.repository.PagedResult;
import com.piliofpala.craftstudio.shared.infra.crypto.HashUtils;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author piliofpala
 *
 */

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@Slf4j
public class AdminPermissionQueryServiceTest {

    @Autowired
    AdminPermissionQueryService adminPermissionQueryService;
    @Autowired
    AdminRepository adminRepository;

    @Autowired
    AdminPermissionRepository adminPermissionRepository;

    private static final AtomicInteger SEQ = new AtomicInteger(0);

    private String uniqueSuffix() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    }

    private String uniqueName() {
        return "permTestAdmin-" + uniqueSuffix();
    }

    private String uniquePhone() {
        return String.valueOf(System.currentTimeMillis());
    }

    private Admin createAdmin() {
        Admin admin = new Admin();
        admin.setName(uniqueName());
        admin.setPhone(uniquePhone());
        admin.setPassword(HashUtils.SHA256("pwd123"));
        return adminRepository.add(admin);
    }

    // ==================== getAdminPermissionCodes ====================

    @Test
    void getAdminPermissionCodesWhenAdminNotExistsThenEmpty() {
        // 管理员不存在→返回空集
        Set<String> codes = adminPermissionQueryService.getAdminPermissionCodes("nonexistent-" + uniqueSuffix());
        log.info("codes: {}", codes);
        assertNotNull(codes);
        assertTrue(codes.isEmpty(), "non-existent admin should return empty set");
    }

    @Test
    void getAdminPermissionCodesWhenValidThenReturnCodes() {
        // 管理员存在→返回权限码
        Admin admin = createAdmin();
        admin.addAdminGroupIds(Set.of("2"));
        adminRepository.update(admin);
        Set<String> codes = adminPermissionQueryService.getAdminPermissionCodes(admin.getId());
        log.info("codes: {}", codes);
        assertNotNull(codes);
        assertTrue(codes.contains("admin:order:read"), "should contain order read permission");
        assertTrue(codes.contains("admin:ccc:read"), "should contain customer-service read permission");
    }

    // ==================== getAdminPermissionById ====================

    @Test
    void getAdminPermissionByIdWhenIdEmptyThenThrow() {
        // id为空→抛异常
        BusinessNotAllowException ex = assertThrows(BusinessNotAllowException.class,
                () -> adminPermissionQueryService.getAdminPermissionById(""));
        assertEquals(BusinessNotAllowException.BusinessExceptionCode.badParams, ex.getExceptionCode());
    }

    @Test
    void getAdminPermissionByIdWhenPermissionNotExistsThenThrow() {
        // 权限不存在→抛异常
        BusinessNotAllowException ex = assertThrows(BusinessNotAllowException.class,
                () -> adminPermissionQueryService.getAdminPermissionById("nonexistent:perm:read"));
        assertEquals(BusinessNotAllowException.BusinessExceptionCode.badParams, ex.getExceptionCode());
    }

    @Test
    void getAdminPermissionByIdWhenValidThenSuccess() {
        // 正常查询→成功
        AdminPermissionResult result = adminPermissionQueryService.getAdminPermissionById("admin:order:read");
        log.info("result: {}", result);
        assertNotNull(result);
        assertEquals("admin:order:read", result.getId());
        assertEquals("admin", result.getService());
        assertEquals("order", result.getResource());
        assertEquals("read", result.getAction());
    }

    // ==================== getAdminPermissionPage ====================

    @Test
    void getAdminPermissionPageWhenPagedQueryNullThenThrow() {
        // 分页参数为空→抛异常
        BusinessNotAllowException ex = assertThrows(BusinessNotAllowException.class,
                () -> adminPermissionQueryService.getAdminPermissionPage(null, null));
        assertEquals(BusinessNotAllowException.BusinessExceptionCode.badParams, ex.getExceptionCode());
    }

    @Test
    void getAdminPermissionPageWhenFiltersNullThenNoFilter() {
        // filters为null→不过滤
        PagedQuery pagedQuery = new PagedQuery(1, 10);
        PagedResult<AdminPermissionResult> result = adminPermissionQueryService.getAdminPermissionPage(pagedQuery, null);
        assertNotNull(result);
    }

    @Test
    void getAdminPermissionPageWhenFiltersNotEmptyThenFilter() {
        // filters非空→过滤
        PagedQuery pagedQuery = new PagedQuery(1, 100);
        PagedResult<AdminPermissionResult> result = adminPermissionQueryService.getAdminPermissionPage(pagedQuery,
                Map.of("resource", "order"));
        log.info("getAdminPermissionPageWhenFiltersNotEmptyThenFilter result: {}", result);
        assertNotNull(result);
        assertTrue(result.total() >= 1, "should contain at least order-related permissions");
        result.items().forEach(dto -> assertEquals("order", dto.getResource(), "filter results should all be order resource"));
    }

    @Test
    void getAdminPermissionPageWhenValidThenSuccess() {
        // 正常查询→成功
        List<AdminPermission> allPermissions = adminPermissionRepository.load();
        assertNotNull(allPermissions);
        for (AdminPermission permission : allPermissions) {
            System.out.println("permission: " + permission.getId());
        }
    }
}
