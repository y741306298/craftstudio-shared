package com.piliofpala.craftstudio.shared.application.admin.query;

import com.piliofpala.craftstudio.shared.domain.admin.permission.repository.PermissionTreeRepository;
import com.piliofpala.craftstudio.shared.domain.admin.permission.vo.PermissionTemplateNode;
import com.piliofpala.craftstudio.shared.domain.admin.permission.vo.PermissionTree;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Set;

@Service
public class PermissionTreeQueryService {

    @Autowired
    AdminPermissionQueryService adminPermissionQueryService;
    @Autowired
    PermissionTreeRepository permissionTreeRepository;

    /**
     * 根据权限模板与当前管理员的权限码，返回该管理员可见的权限树。
     */
    public List<PermissionTemplateNode> getAdminPermissionTree(String adminId) {
        List<PermissionTree> treeList = permissionTreeRepository.load();
        if (treeList == null || treeList.isEmpty()) {
            return Collections.emptyList();
        }
        var template = treeList.getFirst().getNodes();
        Set<String> permissionCodes = adminPermissionQueryService.getAdminPermissionCodes(adminId);
        return PermissionTemplateNode.filterTemplateTree(template, permissionCodes);
    }

}
