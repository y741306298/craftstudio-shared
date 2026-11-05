package com.piliofpala.craftstudio.shared.interfaces.base.aspect;

import com.piliofpala.craftstudio.shared.application.admin.dto.admin.AssignPermissionToAdminDTO;
import com.piliofpala.craftstudio.shared.domain.admin.admin.entity.Admin;
import com.piliofpala.craftstudio.shared.domain.admin.admin.repository.AdminRepository;
import com.piliofpala.craftstudio.shared.domain.admin.permission.entity.AdminPermission;
import com.piliofpala.craftstudio.shared.infra.auth.jwt.JWTUtil;
import com.piliofpala.craftstudio.shared.infra.crypto.HashUtils;
import com.piliofpala.craftstudio.shared.interfaces.base.dto.resp.ApiResponse;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * RequirePermissionAspect 集成测试，覆盖方法级/类级注解、有权限/无权限/未登录等场景。
 * 使用真实 MongoDB + MockMvc
 */
@SpringBootTest(classes = PermissionTestConfig.class)
@AutoConfigureMockMvc
@Slf4j
public class RequirePermissionAspectTest {

    @Autowired
    MockMvc mockMvc;
    @Autowired
    AdminRepository adminRepository;
    @Autowired
    TestAdminCommandService testAdminCommandService;

    private String uniqueSuffix() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 8);
    }

    private String uniquePhone() {
        return String.valueOf(System.currentTimeMillis());
    }

    private AdminPermission createPermission(String service, String resource, String action) {
        AdminPermission permission = new AdminPermission();
        permission.setService(service);
        permission.setResource(resource);
        permission.setAction(action);
        permission.setDesc("权限切面测试权限");
        permission.setId(permission.toPermissionCode());
        return permission;
    }

    private String createAdminWithPermissions(Set<String> permissionIds) {
        Admin admin = new Admin();
        admin.setName("permTestAdmin-" + uniqueSuffix());
        admin.setPhone(uniquePhone());
        admin.setPassword(HashUtils.SHA256("pwd123"));
        admin = adminRepository.add(admin);
        if (permissionIds != null && !permissionIds.isEmpty()) {
            AssignPermissionToAdminDTO dto = new AssignPermissionToAdminDTO();
            dto.setId(admin.getId());
            dto.setPermissionIds(permissionIds);
            testAdminCommandService.assignPermissionsToAdmin(dto);
        }
        return admin.getId();
    }

    private String tokenFor(String uid) {
        Map<String, String> payload = new HashMap<>();
        payload.put("uid", uid);
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.MINUTE, 30);
        return JWTUtil.getToken(payload, JWTUtil.accessSecret, calendar.getTime());
    }

    /**
     * 场景1: 未标注 @RequirePermission 的端点 → 切面不拦截，正常返回 success
     */
    @Test
    public void noAnnotationPass() throws Exception {
        AdminPermission read = createPermission("admin", "order", "read");
        String adminId = createAdminWithPermissions(Set.of(read.getId()));

        mockMvc.perform(get("/perm-test/public")
                        .header("accessToken", tokenFor(adminId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(ApiResponse.RepStatusCode.success));
        log.info("Scenario 1 passed:");
    }

    /**
     * 场景2: 标注 @RequirePermission 且管理员持有该权限 → 正常返回 success
     */
    @Test
    public void hasPermissionPass() throws Exception {
        AdminPermission read = createPermission("admin", "order", "read");
        String adminId = createAdminWithPermissions(Set.of(read.getId()));

        mockMvc.perform(get("/perm-test/read")
                        .header("accessToken", tokenFor(adminId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(ApiResponse.RepStatusCode.success));
        log.info("Scenario 2 passed: Request with permission passed.");
    }

    /**
     * 场景3: 标注 @RequirePermission 但管理员不持有该权限 → 返回 forbidden(403)
     */
    @Test
    public void noPermissionForbidden() throws Exception {
        AdminPermission read = createPermission("admin", "order", "read");
        createPermission("admin", "org", "write");
        String adminId = createAdminWithPermissions(Set.of(read.getId()));

        mockMvc.perform(get("/perm-test/write")
                        .header("accessToken", tokenFor(adminId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(ApiResponse.RepStatusCode.forbidden));
        log.info("Scenario 3 passed:  403 forbidden");
    }

    /**
     * 场景4: 标注 @RequirePermission 但未携带 token → JWTInterceptor 先拦截，返回 badParams(请先登录)
     */
    @Test
    public void noTokenBlockedByAuth() throws Exception {
        mockMvc.perform(get("/perm-test/read")
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(ApiResponse.RepStatusCode.badParams));
        log.info("Scenario 4 passed: No token blocked by auth interceptor.");
    }

    /**
     * 场景5: 类级 @RequirePermission 生效，方法未单独标注则继承类级权限 → 持有则放行
     */
    @Test
    public void classLevelAnnotationInheritedPass() throws Exception {
        AdminPermission read = createPermission("admin", "order", "read");
        String adminId = createAdminWithPermissions(Set.of(read.getId()));

        mockMvc.perform(get("/perm-test-class/inherited")
                        .header("accessToken", tokenFor(adminId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(ApiResponse.RepStatusCode.success));
        log.info("Scenario 5 passed: ");
    }

    /**
     * 场景6: 类级 @RequirePermission 生效，管理员不持有类级权限 → 返回 forbidden(403)
     */
    @Test
    public void classLevelAnnotationNoPermissionForbidden() throws Exception {
        AdminPermission write = createPermission("admin", "org", "write");
        String adminId = createAdminWithPermissions(Set.of(write.getId()));

        mockMvc.perform(get("/perm-test-class/inherited")
                        .header("accessToken", tokenFor(adminId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(ApiResponse.RepStatusCode.forbidden));
        log.info("Scenario 6 passed:");
    }

    /**
     * 场景7: 方法级 @RequirePermission 覆盖类级声明 → 以方法级权限为准，缺少则 forbidden(403)
     */
    @Test
    public void methodLevelOverrideClassLevelForbidden() throws Exception {
        AdminPermission read = createPermission("admin", "order", "read");
        String adminId = createAdminWithPermissions(Set.of(read.getId()));

        mockMvc.perform(get("/perm-test-class/override")
                        .header("accessToken", tokenFor(adminId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(ApiResponse.RepStatusCode.forbidden));
        log.info("Scenario 7 passed:No write 403");
    }

    /**
     * 场景8: 方法级 @RequirePermission 覆盖类级声明 → 持有方法级权限则放行
     */
    @Test
    public void methodLevelOverrideClassLevelPass() throws Exception {
        AdminPermission write = createPermission("admin", "org", "write");
        String adminId = createAdminWithPermissions(Set.of(write.getId()));

        mockMvc.perform(get("/perm-test-class/override")
                        .header("accessToken", tokenFor(adminId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(ApiResponse.RepStatusCode.success));
        log.info("Scenario 8 passed: method-level overrides class-level, holds write, allowed");
    }

    /**
     * 场景9: OR 语义多权限 → 仅持有 read 放行
     */
    @Test
    public void orLogicalHasReadPass() throws Exception {
        AdminPermission read = createPermission("admin", "order", "read");
        createPermission("admin", "org", "write");
        String adminId = createAdminWithPermissions(Set.of(read.getId()));

        mockMvc.perform(get("/perm-test/read-or-write")
                        .header("accessToken", tokenFor(adminId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(ApiResponse.RepStatusCode.success));
        log.info("Scenario 9 passed: OR semantics, holds read, allowed");
    }

    /**
     * 场景10: OR 语义多权限 → 仅持有 write 放行
     */
    @Test
    public void orLogicalHasWritePass() throws Exception {
        createPermission("admin", "order", "read");
        AdminPermission write = createPermission("admin", "org", "write");
        String adminId = createAdminWithPermissions(Set.of(write.getId()));

        mockMvc.perform(get("/perm-test/read-or-write")
                        .header("accessToken", tokenFor(adminId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(ApiResponse.RepStatusCode.success));
        log.info("Scenario 10 passed: OR semantics, holds write, allowed");
    }

    /**
     * 场景11: OR 语义多权限 → read/write 均不持有返回 forbidden(403)
     */
    @Test
    public void orLogicalNoneForbidden() throws Exception {
        createPermission("admin", "order", "read");
        createPermission("admin", "org", "write");
        AdminPermission other = createPermission("admin", "system", "read");
        String adminId = createAdminWithPermissions(Set.of(other.getId()));

        mockMvc.perform(get("/perm-test/read-or-write")
                        .header("accessToken", tokenFor(adminId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(ApiResponse.RepStatusCode.forbidden));
        log.info("Scenario 11 passed: OR semantics, read/write both missing, 403");
    }

    /**
     * 场景12: AND 语义多权限 → 仅持有 read 缺 write 返回 forbidden(403)
     */
    @Test
    public void andLogicalOnlyReadForbidden() throws Exception {
        AdminPermission read = createPermission("admin", "order", "read");
        createPermission("admin", "org", "write");
        String adminId = createAdminWithPermissions(Set.of(read.getId()));

        mockMvc.perform(get("/perm-test/read-and-write")
                        .header("accessToken", tokenFor(adminId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(ApiResponse.RepStatusCode.forbidden));
        log.info("Scenario 12 passed: AND semantics, only read, 403");
    }

    /**
     * 场景13: AND 语义多权限 → 仅持有 write 缺 read 返回 forbidden(403)
     */
    @Test
    public void andLogicalOnlyWriteForbidden() throws Exception {
        createPermission("admin", "order", "read");
        AdminPermission write = createPermission("admin", "org", "write");
        String adminId = createAdminWithPermissions(Set.of(write.getId()));

        mockMvc.perform(get("/perm-test/read-and-write")
                        .header("accessToken", tokenFor(adminId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(ApiResponse.RepStatusCode.forbidden));
        log.info("Scenario 13 passed: AND semantics, only write, 403");
    }

    /**
     * 场景14: AND 语义多权限 → 同时持有 read 与 write 放行
     */
    @Test
    public void andLogicalHasBothPass() throws Exception {
        AdminPermission read = createPermission("admin", "order", "read");
        AdminPermission write = createPermission("admin", "org", "write");
        String adminId = createAdminWithPermissions(Set.of(read.getId(), write.getId()));

        mockMvc.perform(get("/perm-test/read-and-write")
                        .header("accessToken", tokenFor(adminId))
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(ApiResponse.RepStatusCode.success));
        log.info("Scenario 14 passed: AND semantics, holds read+write, allowed");
    }
}
