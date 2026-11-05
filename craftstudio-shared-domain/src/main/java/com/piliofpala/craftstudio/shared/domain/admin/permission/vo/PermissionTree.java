package com.piliofpala.craftstudio.shared.domain.admin.permission.vo;

import com.piliofpala.craftstudio.shared.domain.base.entity.BaseEntity;

import java.util.List;
import java.util.Set;

/**
 * 权限模板树聚合根
 */
public class PermissionTree extends BaseEntity<String> {
    private List<PermissionTemplateNode> nodes;

    public List<PermissionTemplateNode> getNodes() {
        return nodes;
    }

    public void setNodes(List<PermissionTemplateNode> nodes) {
        this.nodes = nodes;
    }

    /**
     * 按管理员持有的权限码过滤模板树并剪枝,返回新的 PermissionTree。
     *
     * @param permissionCodes 管理员持有的权限码集合
     * @return 过滤剪枝后的权限模板树
     */
    public PermissionTree filterByPermissionCodes(Set<String> permissionCodes) {
        PermissionTree result = new PermissionTree();
        result.setNodes(PermissionTemplateNode.filterTemplateTree(nodes, permissionCodes));
        return result;
    }
}
