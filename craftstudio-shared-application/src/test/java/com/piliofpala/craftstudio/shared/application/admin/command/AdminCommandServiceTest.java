package com.piliofpala.craftstudio.shared.application.admin.command;

import com.piliofpala.craftstudio.shared.application.admin.dto.admin.AdminDeleteDTO;
import com.piliofpala.craftstudio.shared.application.admin.dto.admin.ChangePasswordDTO;
import com.piliofpala.craftstudio.shared.application.admin.dto.admin.AdminDTO;
import com.piliofpala.craftstudio.shared.application.admin.dto.admin.AssignGroupToAdminDTO;
import com.piliofpala.craftstudio.shared.application.admin.dto.admin.AssignPermissionToAdminDTO;
import com.piliofpala.craftstudio.shared.domain.admin.admin.entity.Admin;
import com.piliofpala.craftstudio.shared.domain.admin.admin.repository.AdminRepository;
import com.piliofpala.craftstudio.shared.domain.base.exception.BusinessNotAllowException;
import com.piliofpala.craftstudio.shared.infra.auth.AuthContext;
import com.piliofpala.craftstudio.shared.infra.crypto.HashUtils;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * AdminCommandService 集成测试
 * 通过测试专用子类 TestAdminCommandHandler暴露protected方法进行验证。
 * 按方法的每个分支逻辑逐分支编写独立测试方法，每个方法覆盖一条分支路径。
 */

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
public class AdminCommandServiceTest {

    @Autowired
    TestAdminCommandService testAdminCommandService;
    @Autowired
    AdminRepository adminRepository;

    private String uniqueSuffix() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    }

    private String uniqueName() {
        return "cmdTestAdmin-" + uniqueSuffix();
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

    @BeforeEach
    void setUpRequestContext() {
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(new MockHttpServletRequest()));
    }

    @AfterEach
    void tearDown() {
        RequestContextHolder.resetRequestAttributes();
        testAdminCommandService.initSuperAdmin();
    }

    // ==================== addAdmin ====================

    @Test
    void addAdminWhenNullThenThrow() {
        // 入参为空→抛异常
        BusinessNotAllowException ex = assertThrows(BusinessNotAllowException.class,
                () -> testAdminCommandService.addAdmin(null));
        assertEquals(BusinessNotAllowException.BusinessExceptionCode.badParams, ex.getExceptionCode());
    }

    @Test
    void addAdminWhenPhoneExistsThenThrow() {
        // 手机号已存在→抛异常
        Admin admin = createAdmin();
        AdminDTO dto = new AdminDTO();
        dto.setName(uniqueName());
        dto.setPhone(admin.getPhone());
        dto.setPassword("pwd123");
        BusinessNotAllowException ex = assertThrows(BusinessNotAllowException.class,
                () -> testAdminCommandService.addAdmin(dto));
        assertEquals(BusinessNotAllowException.BusinessExceptionCode.badParams, ex.getExceptionCode());
    }

    @Test
    void addAdminWhenNameExistsThenThrow() {
        // 管理员名称已存在→抛异常
        Admin admin = createAdmin();
        AdminDTO dto = new AdminDTO();
        dto.setName(admin.getName());
        dto.setPassword("pwd123");
        BusinessNotAllowException ex = assertThrows(BusinessNotAllowException.class,
                () -> testAdminCommandService.addAdmin(dto));
        assertEquals(BusinessNotAllowException.BusinessExceptionCode.badParams, ex.getExceptionCode());
    }

    @Test
    void addAdminWhenValidThenSuccess() {
        // 正常添加→成功
        AdminDTO dto = new AdminDTO();
        dto.setName(uniqueName());
        dto.setPhone(uniquePhone());
        dto.setPassword("pwd123");
        dto.setDesc("测试管理员");
        testAdminCommandService.addAdmin(dto);
        Admin found = adminRepository.findByName(dto.getName());
        assertNotNull(found, "admin should be added");
        assertEquals("测试管理员", found.getDesc());
    }

    // ==================== updateAdmin ====================

    @Test
    void updateAdminWhenNullThenThrow() {
        // 入参为空→抛异常
        BusinessNotAllowException ex = assertThrows(BusinessNotAllowException.class,
                () -> testAdminCommandService.updateAdmin(null));
        assertEquals(BusinessNotAllowException.BusinessExceptionCode.badParams, ex.getExceptionCode());
    }

    @Test
    void updateAdminWhenAdminNotExistsThenThrow() {
        // 管理员不存在→抛异常
        AdminDTO dto = new AdminDTO();
        dto.setId("nonexistent-" + uniqueSuffix());
        dto.setName(uniqueName());
        BusinessNotAllowException ex = assertThrows(BusinessNotAllowException.class,
                () -> testAdminCommandService.updateAdmin(dto));
        assertEquals(BusinessNotAllowException.BusinessExceptionCode.badParams, ex.getExceptionCode());
    }

    @Test
    void updateAdminWhenNameExistsThenThrow() {
        // 名称已被其他管理员占用→抛异常
        Admin admin1 = createAdmin();
        Admin admin2 = createAdmin();
        AdminDTO dto = new AdminDTO();
        dto.setId(admin2.getId());
        dto.setName(admin1.getName());
        BusinessNotAllowException ex = assertThrows(BusinessNotAllowException.class,
                () -> testAdminCommandService.updateAdmin(dto));
        assertEquals(BusinessNotAllowException.BusinessExceptionCode.badParams, ex.getExceptionCode());
    }

    @Test
    void updateAdminWhenPhoneExistsThenThrow() {
        // 手机号已被其他管理员占用→抛异常
        Admin admin1 = createAdmin();
        Admin admin2 = createAdmin();
        AdminDTO dto = new AdminDTO();
        dto.setId(admin2.getId());
        dto.setPhone(admin1.getPhone());
        BusinessNotAllowException ex = assertThrows(BusinessNotAllowException.class,
                () -> testAdminCommandService.updateAdmin(dto));
        assertEquals(BusinessNotAllowException.BusinessExceptionCode.badParams, ex.getExceptionCode());
    }

    @Test
    void updateAdminWhenPhoneNullThenKeepPhone() {
        // phone为null→不修改手机号
        Admin admin = createAdmin();
        String originalPhone = admin.getPhone();
        AdminDTO dto = new AdminDTO();
        dto.setId(admin.getId());
        dto.setName(admin.getName());
        dto.setDesc("updated-desc");
        dto.setAdminGroupIds(Set.of("2"));
        dto.setAdminPermissionIds(Set.of("admin:order:read"));
        testAdminCommandService.updateAdmin(dto);
        Admin updated = adminRepository.findById(admin.getId());
        assertEquals("updated-desc", updated.getDesc());
        assertEquals(originalPhone, updated.getPhone(), "phone should not change");
        assertTrue(updated.getAdminGroupIds().contains("2"));
        assertTrue(updated.getAdminPermissionIds().contains("admin:order:read"));
    }

    @Test
    void updateAdminWhenPhoneNotNullThenUpdatePhone() {
        // phone非null→修改手机号
        Admin admin = createAdmin();
        String newPhone = uniquePhone();
        AdminDTO dto = new AdminDTO();
        dto.setId(admin.getId());
        dto.setName(admin.getName());
        dto.setPhone(newPhone);
        testAdminCommandService.updateAdmin(dto);
        Admin updated = adminRepository.findById(admin.getId());
        assertEquals(newPhone, updated.getPhone(), "phone should be updated");
    }

    // ==================== changePassword ====================

    @Test
    void changePasswordWhenNullThenThrow() {
        // 入参为空→抛异常
        BusinessNotAllowException ex = assertThrows(BusinessNotAllowException.class,
                () -> testAdminCommandService.changePassword(null));
        assertEquals(BusinessNotAllowException.BusinessExceptionCode.badParams, ex.getExceptionCode());
    }

    @Test
    void changePasswordWhenAdminNotExistsThenThrow() {
        // 管理员不存在→抛异常
        ChangePasswordDTO dto = new ChangePasswordDTO();
        dto.setId("nonexistent-" + uniqueSuffix());
        dto.setPassword("old");
        dto.setNewPassword("new");
        BusinessNotAllowException ex = assertThrows(BusinessNotAllowException.class,
                () -> testAdminCommandService.changePassword(dto));
        assertEquals(BusinessNotAllowException.BusinessExceptionCode.badParams, ex.getExceptionCode());
    }

    @Test
    void changePasswordWhenPasswordEmptyThenThrow() {
        // 密码为空→抛异常
        Admin admin = createAdmin();
        ChangePasswordDTO dto = new ChangePasswordDTO();
        dto.setId(admin.getId());
        dto.setPassword("");
        dto.setNewPassword("newPwd");
        BusinessNotAllowException ex = assertThrows(BusinessNotAllowException.class,
                () -> testAdminCommandService.changePassword(dto));
        assertEquals(BusinessNotAllowException.BusinessExceptionCode.badParams, ex.getExceptionCode());
    }

    @Test
    void changePasswordWhenOldPasswordWrongThenThrow() {
        // 原始密码错误→抛异常
        Admin admin = createAdmin();
        ChangePasswordDTO dto = new ChangePasswordDTO();
        dto.setId(admin.getId());
        dto.setPassword("wrongPwd");
        dto.setNewPassword("newPwd");
        BusinessNotAllowException ex = assertThrows(BusinessNotAllowException.class,
                () -> testAdminCommandService.changePassword(dto));
        assertEquals(BusinessNotAllowException.BusinessExceptionCode.badParams, ex.getExceptionCode());
    }

    @Test
    void changePasswordWhenValidThenSuccess() {
        // 正常修改密码→成功
        Admin admin = createAdmin();
        ChangePasswordDTO dto = new ChangePasswordDTO();
        dto.setId(admin.getId());
        dto.setPassword("pwd123");
        dto.setNewPassword("newPwd456");
        testAdminCommandService.changePassword(dto);
        Admin updated = adminRepository.findById(admin.getId());
        assertEquals(HashUtils.SHA256("newPwd456"), updated.getPassword(), "password should be updated");
    }

    // ==================== assignGroupToAdmin ====================

    @Test
    void assignGroupToAdminWhenNullThenThrow() {
        // 入参为空→抛异常
        BusinessNotAllowException ex = assertThrows(BusinessNotAllowException.class,
                () -> testAdminCommandService.assignGroupToAdmin(null));
        assertEquals(BusinessNotAllowException.BusinessExceptionCode.badParams, ex.getExceptionCode());
    }

    @Test
    void assignGroupToAdminWhenAdminNotExistsThenThrow() {
        // 管理员不存在→抛异常
        AssignGroupToAdminDTO dto = new AssignGroupToAdminDTO();
        dto.setId("nonexistent-" + uniqueSuffix());
        dto.setGroupIds(Set.of("1"));
        BusinessNotAllowException ex = assertThrows(BusinessNotAllowException.class,
                () -> testAdminCommandService.assignGroupToAdmin(dto));
        assertEquals(BusinessNotAllowException.BusinessExceptionCode.badParams, ex.getExceptionCode());
    }

    @Test
    void assignGroupToAdminWhenGroupNotExistsThenThrow() {
        // 组不存在→抛异常
        Admin admin = createAdmin();
        AssignGroupToAdminDTO dto = new AssignGroupToAdminDTO();
        dto.setId(admin.getId());
        dto.setGroupIds(Set.of("9999"));
        BusinessNotAllowException ex = assertThrows(BusinessNotAllowException.class,
                () -> testAdminCommandService.assignGroupToAdmin(dto));
        assertEquals(BusinessNotAllowException.BusinessExceptionCode.badParams, ex.getExceptionCode());
    }

    @Test
    void assignGroupToAdminWhenValidThenSuccess() {
        // 正常分配组→成功
        Admin admin = createAdmin();
        AssignGroupToAdminDTO dto = new AssignGroupToAdminDTO();
        dto.setId(admin.getId());
        dto.setGroupIds(Set.of("2"));
        testAdminCommandService.assignGroupToAdmin(dto);
        Admin updated = adminRepository.findById(admin.getId());
        assertTrue(updated.getAdminGroupIds().contains("2"), "group should be assigned");
    }

    // ==================== removeGroupFromAdmin ====================

    @Test
    void removeGroupFromAdminWhenNullThenThrow() {
        // 入参为空→抛异常
        BusinessNotAllowException ex = assertThrows(BusinessNotAllowException.class,
                () -> testAdminCommandService.removeGroupFromAdmin(null));
        assertEquals(BusinessNotAllowException.BusinessExceptionCode.badParams, ex.getExceptionCode());
    }

    @Test
    void removeGroupFromAdminWhenAdminNotExistsThenThrow() {
        // 管理员不存在→抛异常
        AssignGroupToAdminDTO dto = new AssignGroupToAdminDTO();
        dto.setId("nonexistent-" + uniqueSuffix());
        dto.setGroupIds(Set.of("1"));
        BusinessNotAllowException ex = assertThrows(BusinessNotAllowException.class,
                () -> testAdminCommandService.removeGroupFromAdmin(dto));
        assertEquals(BusinessNotAllowException.BusinessExceptionCode.badParams, ex.getExceptionCode());
    }

    @Test
    void removeGroupFromAdminWhenGroupNotExistsThenThrow() {
        // 组不存在→抛异常
        Admin admin = createAdmin();
        AssignGroupToAdminDTO dto = new AssignGroupToAdminDTO();
        dto.setId(admin.getId());
        dto.setGroupIds(Set.of("9999"));
        BusinessNotAllowException ex = assertThrows(BusinessNotAllowException.class,
                () -> testAdminCommandService.removeGroupFromAdmin(dto));
        assertEquals(BusinessNotAllowException.BusinessExceptionCode.badParams, ex.getExceptionCode());
    }

    @Test
    void removeGroupFromAdminWhenValidThenSuccess() {
        // 正常移除组→成功
        Admin admin = createAdmin();
        AssignGroupToAdminDTO assignDto = new AssignGroupToAdminDTO();
        assignDto.setId(admin.getId());
        assignDto.setGroupIds(Set.of("2"));
        testAdminCommandService.assignGroupToAdmin(assignDto);
        AssignGroupToAdminDTO removeDto = new AssignGroupToAdminDTO();
        removeDto.setId(admin.getId());
        removeDto.setGroupIds(Set.of("2"));
        testAdminCommandService.removeGroupFromAdmin(removeDto);
        Admin updated = adminRepository.findById(admin.getId());
        assertFalse(updated.getAdminGroupIds().contains("2"), "group should be removed");
    }

    // ==================== assignPermissionsToAdmin ====================

    @Test
    void assignPermissionsToAdminWhenNullThenThrow() {
        // 入参为空→抛异常
        BusinessNotAllowException ex = assertThrows(BusinessNotAllowException.class,
                () -> testAdminCommandService.assignPermissionsToAdmin(null));
        assertEquals(BusinessNotAllowException.BusinessExceptionCode.badParams, ex.getExceptionCode());
    }

    @Test
    void assignPermissionsToAdminWhenAdminNotExistsThenThrow() {
        // 管理员不存在→抛异常
        AssignPermissionToAdminDTO dto = new AssignPermissionToAdminDTO();
        dto.setId("nonexistent-" + uniqueSuffix());
        dto.setPermissionIds(Set.of("admin:order:read"));
        BusinessNotAllowException ex = assertThrows(BusinessNotAllowException.class,
                () -> testAdminCommandService.assignPermissionsToAdmin(dto));
        assertEquals(BusinessNotAllowException.BusinessExceptionCode.badParams, ex.getExceptionCode());
    }

    @Test
    void assignPermissionsToAdminWhenPermissionNotExistsThenThrow() {
        // 权限不存在→抛异常
        Admin admin = createAdmin();
        AssignPermissionToAdminDTO dto = new AssignPermissionToAdminDTO();
        dto.setId(admin.getId());
        dto.setPermissionIds(Set.of("nonexistent:perm:read"));
        BusinessNotAllowException ex = assertThrows(BusinessNotAllowException.class,
                () -> testAdminCommandService.assignPermissionsToAdmin(dto));
        assertEquals(BusinessNotAllowException.BusinessExceptionCode.badParams, ex.getExceptionCode());
    }

    @Test
    void assignPermissionsToAdminWhenValidThenSuccess() {
        // 正常分配权限→成功
        Admin admin = createAdmin();
        AssignPermissionToAdminDTO dto = new AssignPermissionToAdminDTO();
        dto.setId(admin.getId());
        dto.setPermissionIds(Set.of("admin:order:read"));
        testAdminCommandService.assignPermissionsToAdmin(dto);
        Admin updated = adminRepository.findById(admin.getId());
        assertTrue(updated.getAdminPermissionIds().contains("admin:order:read"), "permission should be assigned");
    }

    // ==================== removePermissionsFromAdmin ====================

    @Test
    void removePermissionsFromAdminWhenNullThenThrow() {
        // 入参为空→抛异常
        BusinessNotAllowException ex = assertThrows(BusinessNotAllowException.class,
                () -> testAdminCommandService.removePermissionsFromAdmin(null));
        assertEquals(BusinessNotAllowException.BusinessExceptionCode.badParams, ex.getExceptionCode());
    }

    @Test
    void removePermissionsFromAdminWhenAdminNotExistsThenThrow() {
        // 管理员不存在→抛异常
        AssignPermissionToAdminDTO dto = new AssignPermissionToAdminDTO();
        dto.setId("nonexistent-" + uniqueSuffix());
        dto.setPermissionIds(Set.of("admin:order:read"));
        BusinessNotAllowException ex = assertThrows(BusinessNotAllowException.class,
                () -> testAdminCommandService.removePermissionsFromAdmin(dto));
        assertEquals(BusinessNotAllowException.BusinessExceptionCode.badParams, ex.getExceptionCode());
    }

    @Test
    void removePermissionsFromAdminWhenPermissionNotExistsThenThrow() {
        // 权限不存在→抛异常
        Admin admin = createAdmin();
        AssignPermissionToAdminDTO dto = new AssignPermissionToAdminDTO();
        dto.setId(admin.getId());
        dto.setPermissionIds(Set.of("nonexistent:perm:read"));
        BusinessNotAllowException ex = assertThrows(BusinessNotAllowException.class,
                () -> testAdminCommandService.removePermissionsFromAdmin(dto));
        assertEquals(BusinessNotAllowException.BusinessExceptionCode.badParams, ex.getExceptionCode());
    }

    @Test
    void removePermissionsFromAdminWhenValidThenSuccess() {
        // 正常移除权限→成功
        Admin admin = createAdmin();
        AssignPermissionToAdminDTO assignDto = new AssignPermissionToAdminDTO();
        assignDto.setId(admin.getId());
        assignDto.setPermissionIds(Set.of("admin:order:read"));
        testAdminCommandService.assignPermissionsToAdmin(assignDto);
        AssignPermissionToAdminDTO removeDto = new AssignPermissionToAdminDTO();
        removeDto.setId(admin.getId());
        removeDto.setPermissionIds(Set.of("admin:order:read"));
        testAdminCommandService.removePermissionsFromAdmin(removeDto);
        Admin updated = adminRepository.findById(admin.getId());
        assertFalse(updated.getAdminPermissionIds().contains("admin:order:read"), "permission should be removed");
    }

    // ==================== deleteAdmins ====================

    @Test
    void deleteAdminsWhenNullThenThrow() {
        // 入参为空→抛异常
        BusinessNotAllowException ex = assertThrows(BusinessNotAllowException.class,
                () -> testAdminCommandService.deleteAdmins(null));
        assertEquals(BusinessNotAllowException.BusinessExceptionCode.badParams, ex.getExceptionCode());
    }

    @Test
    void deleteAdminsWhenIdsNullThenThrow() {
        // id集合为null→抛异常
        AdminDeleteDTO dto = new AdminDeleteDTO();
        dto.setIds(null);
        BusinessNotAllowException ex = assertThrows(BusinessNotAllowException.class,
                () -> testAdminCommandService.deleteAdmins(dto));
        assertEquals(BusinessNotAllowException.BusinessExceptionCode.badParams, ex.getExceptionCode());
    }

    @Test
    void deleteAdminsWhenIdsEmptyThenThrow() {
        // id集合为空→抛异常
        AdminDeleteDTO dto = new AdminDeleteDTO();
        dto.setIds(Set.of());
        BusinessNotAllowException ex = assertThrows(BusinessNotAllowException.class,
                () -> testAdminCommandService.deleteAdmins(dto));
        assertEquals(BusinessNotAllowException.BusinessExceptionCode.badParams, ex.getExceptionCode());
    }

    @Test
    void deleteAdminsWhenContainsCurrentUidThenThrow() {
        // 包含当前登录管理员→抛forbidden
        Admin admin = createAdmin();
        AuthContext.setUid(admin.getId());
        AdminDeleteDTO dto = new AdminDeleteDTO();
        dto.setIds(Set.of(admin.getId()));
        BusinessNotAllowException ex = assertThrows(BusinessNotAllowException.class,
                () -> testAdminCommandService.deleteAdmins(dto));
        assertEquals(BusinessNotAllowException.BusinessExceptionCode.forbidden, ex.getExceptionCode());
    }

    @Test
    void deleteAdminsWhenAdminNotExistsThenThrow() {
        // 管理员不存在→抛异常
        AdminDeleteDTO dto = new AdminDeleteDTO();
        dto.setIds(Set.of("nonexistent-" + uniqueSuffix()));
        BusinessNotAllowException ex = assertThrows(BusinessNotAllowException.class,
                () -> testAdminCommandService.deleteAdmins(dto));
        assertEquals(BusinessNotAllowException.BusinessExceptionCode.badParams, ex.getExceptionCode());
    }

    @Test
    void deleteAdminsWhenValidThenSuccess() {
        // 正常删除→成功
        Admin admin = createAdmin();
        AdminDeleteDTO dto = new AdminDeleteDTO();
        dto.setIds(Set.of(admin.getId()));
        testAdminCommandService.deleteAdmins(dto);
        assertNull(adminRepository.findById(admin.getId()), "admin should be deleted");
    }
}
