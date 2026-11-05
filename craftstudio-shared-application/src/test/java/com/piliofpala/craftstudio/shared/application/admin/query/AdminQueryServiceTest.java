package com.piliofpala.craftstudio.shared.application.admin.query;

import com.piliofpala.craftstudio.shared.application.admin.dto.admin.AdminDetailResult;
import com.piliofpala.craftstudio.shared.application.admin.dto.admin.AdminLoginDTO;
import com.piliofpala.craftstudio.shared.application.admin.dto.admin.AdminLoginResult;
import com.piliofpala.craftstudio.shared.domain.admin.admin.entity.Admin;
import com.piliofpala.craftstudio.shared.domain.admin.admin.repository.AdminRepository;
import com.piliofpala.craftstudio.shared.domain.base.exception.BusinessNotAllowException;
import com.piliofpala.craftstudio.shared.domain.base.repository.PagedQuery;
import com.piliofpala.craftstudio.shared.domain.base.repository.PagedResult;
import com.piliofpala.craftstudio.shared.infra.crypto.HashUtils;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

/**
 * @author piliofpala
 */

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
public class AdminQueryServiceTest {

    @Autowired
    AdminQueryService adminQueryService;
    @Autowired
    AdminRepository adminRepository;

    private String uniqueSuffix() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    }

    private String uniqueName() {
        return "queryTestAdmin-" + uniqueSuffix();
    }

    private String uniquePhone() {
        return String.valueOf(System.currentTimeMillis());
    }

    private Admin createAdmin(String password) {
        Admin admin = new Admin();
        admin.setName(uniqueName());
        admin.setPhone(uniquePhone());
        admin.setPassword(HashUtils.SHA256(password));
        return adminRepository.add(admin);
    }

    // ==================== login ====================

    @Test
    void loginWhenNullThenThrow() {
        // 入参为空→抛异常
        BusinessNotAllowException ex = assertThrows(BusinessNotAllowException.class,
                () -> adminQueryService.login(null));
        assertEquals(BusinessNotAllowException.BusinessExceptionCode.badParams, ex.getExceptionCode());
    }

    @Test
    void loginWhenNameOrPasswordNullThenThrow() {
        // 账号或密码为空→抛异常
        AdminLoginDTO dto = new AdminLoginDTO();
        dto.setName(null);
        dto.setPassword("pwd");
        BusinessNotAllowException ex = assertThrows(BusinessNotAllowException.class,
                () -> adminQueryService.login(dto));
        assertEquals(BusinessNotAllowException.BusinessExceptionCode.badParams, ex.getExceptionCode());
    }

    @Test
    void loginWhenNameWrongThenThrow() {
        // 账号错误→抛异常
        AdminLoginDTO dto = new AdminLoginDTO();
        dto.setName("nonexistent-" + uniqueSuffix());
        dto.setPassword("pwd");
        BusinessNotAllowException ex = assertThrows(BusinessNotAllowException.class,
                () -> adminQueryService.login(dto));
        assertEquals(BusinessNotAllowException.BusinessExceptionCode.badParams, ex.getExceptionCode());
    }

    @Test
    void loginWhenPasswordWrongThenThrow() {
        // 密码错误→抛异常
        Admin admin = createAdmin("pwd123");
        AdminLoginDTO dto = new AdminLoginDTO();
        dto.setName(admin.getName());
        dto.setPassword("wrongPwd");
        BusinessNotAllowException ex = assertThrows(BusinessNotAllowException.class,
                () -> adminQueryService.login(dto));
        assertEquals(BusinessNotAllowException.BusinessExceptionCode.badParams, ex.getExceptionCode());
    }

    @Test
    void loginWhenValidThenSuccess() {
        // 正常登录→成功
        Admin admin = createAdmin("pwd123");
        AdminLoginDTO dto = new AdminLoginDTO();
        dto.setName(admin.getName());
        dto.setPassword("pwd123");
        AdminLoginResult result = adminQueryService.login(dto);
        assertNotNull(result);
        assertEquals(admin.getId(), result.getId());
        assertEquals(admin.getName(), result.getName());
    }

    // ==================== getAdminPage ====================

    @Test
    void getAdminPageWhenPagedQueryNullThenThrow() {
        // 分页参数为空→抛异常
        BusinessNotAllowException ex = assertThrows(BusinessNotAllowException.class,
                () -> adminQueryService.getAdminPage(null, null));
        assertEquals(BusinessNotAllowException.BusinessExceptionCode.badParams, ex.getExceptionCode());
    }

    @Test
    void getAdminPageWhenFiltersNullThenPagedList() {
        // filters为null→无过滤分页
        PagedQuery pagedQuery = new PagedQuery(1, 10);
        PagedResult<AdminDetailResult> result = adminQueryService.getAdminPage(pagedQuery, null);
        assertNotNull(result);
        assertTrue(result.total() >= 0);
    }

    @Test
    void getAdminPageWhenFiltersNotEmptyThenFilterPagedList() {
        // filters非空→过滤分页
        Admin admin = createAdmin("pwd123");
        PagedQuery pagedQuery = new PagedQuery(1, 10);
        PagedResult<AdminDetailResult> result = adminQueryService.getAdminPage(pagedQuery,
                Map.of("name", admin.getName()));
        assertNotNull(result);
        assertTrue(result.total() >= 1, "应至少查到刚创建的管理员");
        assertTrue(result.items().stream().anyMatch(dto -> admin.getName().equals(dto.getName())));
    }

    // ==================== getAdminDetail ====================

    @Test
    void getAdminDetailWhenIdEmptyThenThrow() {
        // id为空→抛异常
        BusinessNotAllowException ex = assertThrows(BusinessNotAllowException.class,
                () -> adminQueryService.getAdminDetail(""));
        assertEquals(BusinessNotAllowException.BusinessExceptionCode.badParams, ex.getExceptionCode());
    }

    @Test
    void getAdminDetailWhenAdminNotExistsThenThrow() {
        // 管理员不存在→抛异常
        BusinessNotAllowException ex = assertThrows(BusinessNotAllowException.class,
                () -> adminQueryService.getAdminDetail("nonexistent-" + uniqueSuffix()));
        assertEquals(BusinessNotAllowException.BusinessExceptionCode.badParams, ex.getExceptionCode());
    }

    @Test
    void getAdminDetailWhenValidThenSuccess() {
        // 正常查询→成功
        Admin admin = createAdmin("pwd123");
        admin.addAdminPermissionIds(Set.of("admin:order:read"));
        admin.addAdminGroupIds(Set.of("2"));
        adminRepository.update(admin);
        AdminDetailResult result = adminQueryService.getAdminDetail(admin.getId());
        assertNotNull(result);
        assertEquals(admin.getName(), result.getName());
        assertFalse(result.getAdminPermissions().isEmpty(), "应展开权限对象");
        assertFalse(result.getAdminGroups().isEmpty(), "应展开组对象");
    }
}
