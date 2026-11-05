package com.piliofpala.craftstudio.shared.application.admin.query;
import com.piliofpala.craftstudio.shared.application.admin.dto.permission.AdminPermissionResult;
import com.piliofpala.craftstudio.shared.domain.admin.admin.repository.AdminRepository;
import com.piliofpala.craftstudio.shared.domain.admin.admin.service.AdminDomainService;
import com.piliofpala.craftstudio.shared.domain.admin.group.entity.AdminGroup;
import com.piliofpala.craftstudio.shared.domain.admin.group.repository.AdminGroupRepository;
import com.piliofpala.craftstudio.shared.domain.admin.permission.entity.AdminPermission;
import com.piliofpala.craftstudio.shared.domain.admin.permission.repository.AdminPermissionRepository;
import com.piliofpala.craftstudio.shared.domain.admin.policy.repository.AdminPolicyRepository;
import com.piliofpala.craftstudio.shared.domain.base.exception.BusinessNotAllowException;
import com.piliofpala.craftstudio.shared.domain.base.repository.PagedQuery;
import com.piliofpala.craftstudio.shared.domain.base.repository.PagedResult;
import io.micrometer.common.util.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AdminPermissionQueryService {
    @Autowired
    AdminRepository adminRepository;
    @Autowired
    AdminGroupRepository adminGroupRepository;
    @Autowired
    AdminPolicyRepository adminPolicyRepository;
    @Autowired
    AdminPermissionRepository adminPermissionRepository;
    @Autowired
    AdminDomainService adminDomainService;

    /**
     * 获取管理员的权限列表
     * @param adminId  管理员ID
     * @return  返回权限代码集合,结构service:resource:action
     */
    public Set<String> getAdminPermissionCodes(String adminId) {
        var admin = adminRepository.findById(adminId);
        if (admin == null) {
            return Collections.emptySet();
        }

        var groupMap = adminGroupRepository.findByIds(admin.getAdminGroupIds());
        var policyIds = groupMap.stream()
                .map(AdminGroup::getAdminPolicyIds)
                .flatMap(Collection::stream)
                .collect(Collectors.toSet());
        var policyMap = adminPolicyRepository.findByIds(policyIds);

        Set<String> allowedPermissionIds = admin.getAdminPermissionIds();
        Set<String> deniedPermissionIds = new HashSet<>();
        Map<String, String> permissionIdToCode = adminPermissionRepository.load().stream()
                .collect(Collectors.toMap(AdminPermission::getId, AdminPermission::toPermissionCode));

        return adminDomainService.calcEffectivePermissionCodes(
                allowedPermissionIds, deniedPermissionIds, policyMap, permissionIdToCode);
    }

    /**
     * 按id查询权限详情.
     */
    public AdminPermissionResult getAdminPermissionById(String permissionId) {
        if (StringUtils.isEmpty(permissionId)) {
            throw BusinessNotAllowException.badParamsException("权限id不能为空");
        }
        AdminPermission permission = adminPermissionRepository.findById(permissionId);
        if (permission == null) {
            throw BusinessNotAllowException.badParamsException("权限不存在:" + permissionId);
        }
        return AdminPermissionResult.fromDO(permission);
    }

    /**
     * 分页查询权限,支持按 filters 过滤.filters 为 null 时表示无过滤条件.
     */
    public PagedResult<AdminPermissionResult> getAdminPermissionPage(PagedQuery pagedQuery, Map<String, Object> filters) {
        if (pagedQuery == null) {
            throw BusinessNotAllowException.badParamsException("分页参数不能为空");
        }
        List<AdminPermission> all = adminPermissionRepository.load();
        List<AdminPermission> filtered = all;
        if (filters != null && !filters.isEmpty()) {
            filtered = all.stream()
                    .filter(p -> matchesFilters(p, filters))
                    .toList();
        }
        long total = filtered.size();
        int size = pagedQuery.getSize();
        long current = pagedQuery.getCurrent();
        long skip = (current - 1) * size;
        List<AdminPermissionResult> dtoItems = filtered.stream()
                .skip(skip)
                .limit(size)
                .map(AdminPermissionResult::fromDO)
                .collect(Collectors.toList());
        return new PagedResult<>(dtoItems, total, size, current);
    }

    private boolean matchesFilters(AdminPermission p, Map<String, Object> filters) {
        for (Map.Entry<String, Object> entry : filters.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            String fieldValue = switch (key) {
                case "service" -> p.getService();
                case "resource" -> p.getResource();
                case "action" -> p.getAction();
                case "desc" -> p.getDesc();
                default -> null;
            };
            if (fieldValue == null || !fieldValue.equals(String.valueOf(value))) {
                return false;
            }
        }
        return true;
    }

}
