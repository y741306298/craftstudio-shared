package com.piliofpala.craftstudio.shared.application.admin.query;

import com.piliofpala.craftstudio.shared.application.admin.dto.admin.AdminDetailResult;
import com.piliofpala.craftstudio.shared.application.admin.dto.admin.AdminLoginDTO;
import com.piliofpala.craftstudio.shared.application.admin.dto.admin.AdminLoginResult;
import com.piliofpala.craftstudio.shared.domain.admin.admin.entity.Admin;
import com.piliofpala.craftstudio.shared.domain.admin.admin.repository.AdminRepository;
import com.piliofpala.craftstudio.shared.domain.admin.admin.service.AdminDomainService;
import com.piliofpala.craftstudio.shared.domain.admin.group.repository.AdminGroupRepository;
import com.piliofpala.craftstudio.shared.domain.admin.group.entity.AdminGroup;
import com.piliofpala.craftstudio.shared.domain.admin.permission.repository.AdminPermissionRepository;
import com.piliofpala.craftstudio.shared.domain.admin.permission.entity.AdminPermission;
import com.piliofpala.craftstudio.shared.domain.base.exception.BusinessNotAllowException;
import com.piliofpala.craftstudio.shared.domain.base.repository.PagedQuery;
import com.piliofpala.craftstudio.shared.domain.base.repository.PagedResult;
import com.piliofpala.craftstudio.shared.infra.crypto.HashUtils;
import io.micrometer.common.util.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AdminQueryService {

    @Autowired
    AdminDomainService adminDomainService;

    @Autowired
    AdminRepository adminRepository;

    @Autowired
    AdminGroupRepository adminGroupRepository;

    @Autowired
    AdminPermissionRepository adminPermissionRepository;

    /**
     * 管理员登录,返回amdin信息,accessToken,refreshToken设置由业务方实现.
     * 后续 RequirePermissionAspect 通过 AuthContext.getUid() 调用 AdminPermissionQueryService.hasAnyPermission 完成权限校验。
     *
     * @param adminLoginDTO 登录入参(name + password)
     * @return 登录结果
     */
    public AdminLoginResult login(AdminLoginDTO adminLoginDTO) {
        if (adminLoginDTO == null) {
            throw BusinessNotAllowException.badParamsException("登录信息不能为空");
        }
        String name = adminLoginDTO.getName();
        String password = adminLoginDTO.getPassword();
        if (name == null || password == null) {
            throw BusinessNotAllowException.badParamsException("账号或密码不能为空");
        }
        Admin admin = adminDomainService.login(name, HashUtils.SHA256(password));
        AdminLoginResult adminLoginResult = new AdminLoginResult();
        adminLoginResult.setId(admin.getId());
        adminLoginResult.setName(admin.getName());
        return adminLoginResult;
    }

    /**
     * 分页查询管理员,支持按 filters 过滤.filters 为 null 时表示无过滤条件.
     * 每条记录展开已绑定的组与权限对象,权限按全量加载复用,组按id集合批量加载.
     */
    public PagedResult<AdminDetailResult> getAdminPage(PagedQuery pagedQuery, Map<String, String> filters) {
        if (pagedQuery == null) {
            throw BusinessNotAllowException.badParamsException("分页参数不能为空");
        }
        PagedResult<Admin> paged;
        if (filters == null || filters.isEmpty()) {
            paged = adminRepository.pagedList(pagedQuery);
        } else {
            paged = adminRepository.fuzzyPagedSearch(filters, pagedQuery);
        }
        var permissionMap = adminPermissionRepository.load().stream()
                .collect(Collectors.toMap(AdminPermission::getId, p -> p));
        var allGroupIds = paged.items().stream()
                .flatMap(a -> a.getAdminGroupIds().stream())
                .collect(Collectors.toSet());
        var groupMap = adminGroupRepository.findByIds(allGroupIds).stream()
                .collect(Collectors.toMap(AdminGroup::getId, g -> g));
        List<AdminDetailResult> dtoItems = paged.items().stream()
                .map(admin -> {
                    Set<AdminGroup> groups = admin.getAdminGroupIds().stream()
                            .map(groupMap::get)
                            .filter(Objects::nonNull)
                            .collect(Collectors.toSet());
                    return AdminDetailResult.fromDO(admin, permissionMap, groups);
                })
                .collect(Collectors.toList());
        return paged.map(dtoItems);
    }

    /**
     * 查询管理员详情视图,展开已绑定的组与权限对象,关联按id集合批量加载.
     */
    public AdminDetailResult getAdminDetail(String adminId) {
        if (StringUtils.isEmpty(adminId)) {
            throw BusinessNotAllowException.badParamsException("管理员id不能为空");
        }
        Admin admin = adminRepository.findById(adminId);
        if (admin == null) {
            throw BusinessNotAllowException.badParamsException("管理员不存在:" + adminId);
        }
        var permissionMap = adminPermissionRepository.load().stream()
                .filter(p -> admin.getAdminPermissionIds().contains(p.getId()))
                .collect(Collectors.toMap(AdminPermission::getId, p -> p));
        var groupMap = adminGroupRepository.findByIds(admin.getAdminGroupIds());
        return AdminDetailResult.fromDO(admin, permissionMap, groupMap);
    }
}
