package com.piliofpala.craftstudio.shared.application.admin.query;

import com.piliofpala.craftstudio.shared.application.admin.dto.group.AdminGroupResult;
import com.piliofpala.craftstudio.shared.application.admin.dto.group.AdminGroupDetailResult;
import com.piliofpala.craftstudio.shared.domain.admin.group.entity.AdminGroup;
import com.piliofpala.craftstudio.shared.domain.admin.group.repository.AdminGroupRepository;
import com.piliofpala.craftstudio.shared.domain.admin.permission.service.AdminPermissionDomainService;
import com.piliofpala.craftstudio.shared.domain.admin.policy.repository.AdminPolicyRepository;
import com.piliofpala.craftstudio.shared.domain.base.exception.BusinessNotAllowException;
import com.piliofpala.craftstudio.shared.domain.base.repository.PagedQuery;
import com.piliofpala.craftstudio.shared.domain.base.repository.PagedResult;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
public class AdminGroupQueryService {
    @Autowired
    AdminGroupRepository adminGroupRepository;

    @Autowired
    AdminPolicyRepository adminPolicyRepository;

    @Autowired
    AdminPermissionDomainService adminPermissionDomainService;

    /**
     * 分页查询管理员组列表
     *
     * @param pagedQuery 分页参数
     * @param filters    过滤参数
     * @return 管理员组分页结果
     */
    public PagedResult<AdminGroupResult> getAdminGroupPage(PagedQuery pagedQuery, Map<String, Object> filters) {
        if (pagedQuery == null) {
            throw BusinessNotAllowException.badParamsException("分页参数不能为空");
        }
        List<AdminGroup> adminGroups = adminGroupRepository.load();
        long total = adminGroups.size();
        int size = pagedQuery.getSize();
        long current = pagedQuery.getCurrent();
        long skip = (current - 1) * size;
        List<AdminGroupResult> dtoItems = adminGroups.stream()
                .skip(skip)
                .limit(size)
                .map(AdminGroupResult::fromDO)
                .collect(Collectors.toList());
        return new PagedResult<>(dtoItems, total, size, current);
    }

    /**
     * 按id查询管理员组详情,展开已绑定的策略对象,并解析每个策略 statement 的权限码明细.
     */
    public AdminGroupDetailResult getAdminGroupById(String groupId) {
        if (StringUtils.isEmpty(groupId)) {
            throw BusinessNotAllowException.badParamsException("管理员组id不能为空");
        }
        AdminGroup group = adminGroupRepository.findById(groupId);
        if (group == null) {
            throw BusinessNotAllowException.badParamsException("管理员组不存在:" + groupId);
        }
        var policyMap = adminPolicyRepository.findByIds(group.getAdminPolicyIds());
        var permissionIdToCode = adminPermissionDomainService.resolvePermissionIdToCode(policyMap);
        return AdminGroupDetailResult.fromDO(group, policyMap, permissionIdToCode);
    }

}
