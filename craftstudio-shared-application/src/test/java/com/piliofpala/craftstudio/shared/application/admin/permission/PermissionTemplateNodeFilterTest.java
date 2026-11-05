package com.piliofpala.craftstudio.shared.application.admin.permission;

import com.piliofpala.craftstudio.shared.domain.admin.permission.vo.PermissionTemplateNode;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 权限模板树过滤剪枝规则测试。
 * 权限码均取自 resources/json/permissionList.json 的三段式权限（service:resource:action）。
 * 重点验证"子节点全无权限"时按子节点类型区分父节点可见性：
 * - 子节点中包含 button/switch(操作入口) → 保留父节点
 * - 子节点中不含任何 button/switch(如全为 menu 分组)全裁 → 隐藏父节点
 */
public class PermissionTemplateNodeFilterTest {

    @Test
    public void menuParent_allButtonChildrenUnauthorized_parentKept() {
        // 场景A：工厂列表(menu) read 已授权，button 子节点均未授权
        // → 子节点被"read 父节点下 button 未授权"规则裁剪，但子节点全为 button(操作入口)，menu 父节点保留
        PermissionTemplateNode parent = node("工厂列表", "menu", "admin:mf:read",
                node("利润方式", "button", "admin:mf:write"),
                node("查看", "button", "admin:mf:read"),
                node("结算", "button", "admin:mf:write"));
        Set<String> codes = new HashSet<>(List.of("admin:mf:read"));

        List<PermissionTemplateNode> result = PermissionTemplateNode.filterTemplateTree(List.of(parent), codes);

        assertEquals(1, result.size(), "menu parent kept when all children are buttons");
        assertEquals("工厂列表", result.get(0).getName());
        assertTrue(result.get(0).getChildren().size() == 1, "unauthorized button children should be pruned");
    }

    @Test
    public void menuParent_mixedButtonAndMenuChildrenUnauthorized_parentKept() {
        // 场景A扩展：工厂列表(menu) read 已授权，子节点为 button + menu 混合且均未授权
        // → 子节点全部被裁剪，但子节点中包含 button(操作入口)，menu 父节点保留
        PermissionTemplateNode parent = node("工厂列表", "menu", "admin:mf:read",
                node("利润方式", "button", "admin:mf:write"),
                node("工厂详情", "menu", "admin:mfdetail:read"));
        Set<String> codes = new HashSet<>(List.of("admin:mf:read"));

        List<PermissionTemplateNode> result = PermissionTemplateNode.filterTemplateTree(List.of(parent), codes);

        assertEquals(1, result.size(), "menu parent kept when children contain button");
        assertEquals("工厂列表", result.get(0).getName());
        assertTrue(result.get(0).getChildren().isEmpty(), "unauthorized children should be pruned");
    }

    @Test
    public void menuParent_allMenuChildrenUnauthorized_parentHidden() {
        // 场景A对照：工厂管理(menu) read 已授权，子节点均为 menu 且声明 read 但未授权
        // → 子节点被"未授权 read"规则裁剪，且子节点中不含任何 button/switch，menu 父节点一并隐藏
        PermissionTemplateNode parent = node("工厂管理", "menu", "admin:mf:read",
                node("工厂列表", "menu", "admin:mflist:read"),
                node("工厂详情", "menu", "admin:mfdetail:read"));
        Set<String> codes = new HashSet<>(List.of("admin:mf:read"));

        List<PermissionTemplateNode> result = PermissionTemplateNode.filterTemplateTree(List.of(parent), codes);

        assertTrue(result.isEmpty(), "menu parent hidden when children without button/switch all pruned");
    }

    @Test
    public void menuParent_buttonChildUnauthorized_parentKept() {
        // 场景C：系统设置(menu) read 已授权，button 子节点未授权
        // → 子节点被裁剪，menu 父节点保留
        PermissionTemplateNode parent = node("系统设置", "menu", "admin:system:read",
                node("企业创建审核", "button", "admin:system:write"));
        Set<String> codes = new HashSet<>(List.of("admin:system:read"));

        List<PermissionTemplateNode> result = PermissionTemplateNode.filterTemplateTree(List.of(parent), codes);

        assertEquals(1, result.size(), "menu parent should be kept");
        assertEquals("系统设置", result.get(0).getName());
        assertTrue(result.get(0).getChildren().isEmpty(), "unauthorized children should be pruned");
    }

    @Test
    public void menuParent_authorizedChild_bothKept() {
        // 正向对照：工厂列表(menu) read 已授权，查看(button) 也已授权 → 父子均保留
        PermissionTemplateNode parent = node("工厂列表", "menu", "admin:mf:read",
                node("查看", "button", "admin:mf:read"));
        Set<String> codes = new HashSet<>(List.of("admin:mf:read", "admin:mf:read"));

        List<PermissionTemplateNode> result = PermissionTemplateNode.filterTemplateTree(List.of(parent), codes);

        assertEquals(1, result.size(), "menu parent should be kept");
        assertEquals(1, result.get(0).getChildren().size(), "authorized children should be kept");
        assertEquals("查看", result.get(0).getChildren().get(0).getName());
    }

    @Test
    public void menuParent_readUnauthorized_parentHidden() {
        // 规则1对照：订单管理(menu) 声明 read 但未授权 → 父节点直接被剪掉，整棵子树不显示
        PermissionTemplateNode parent = node("订单管理", "menu", "admin:order:read",
                node("查看", "button", "admin:order:read"));
        Set<String> codes = new HashSet<>();

        List<PermissionTemplateNode> result = PermissionTemplateNode.filterTemplateTree(List.of(parent), codes);

        assertTrue(result.isEmpty(), "menu parent with unauthorized read should be pruned");
    }

    @Test
    public void switchChildUnauthorized_parentAuthorized_childHidden() {
        PermissionTemplateNode parent = node("系统设置", "menu", "admin:system:read",
                node("企业创建审核", "switch", "admin:system:write"));

        List<PermissionTemplateNode> result = PermissionTemplateNode.filterTemplateTree(
                List.of(parent), Set.of("admin:system:read"));

        assertEquals(1, result.size());
        assertTrue(result.get(0).getChildren().isEmpty());
    }

    @Test
    public void wildcardPermission_authorizesMatchingNodes() {
        PermissionTemplateNode parent = node("订单管理", "menu", "admin:order:read",
                node("查看", "button", "admin:order:read"));

        List<PermissionTemplateNode> result = PermissionTemplateNode.filterTemplateTree(
                List.of(parent), Set.of(" admin:order:* "));

        assertEquals(1, result.size());
        assertEquals(1, result.get(0).getChildren().size());
    }

    @Test
    public void menuParent_emptyChildrenList_authorized_parentKept() {
        // children 为空列表(非 null)时不应被误判为空容器裁剪
        PermissionTemplateNode parent = node("工厂列表", "menu", "admin:mf:read");
        parent.setChildren(List.of());
        Set<String> codes = new HashSet<>(List.of("admin:mf:read"));

        List<PermissionTemplateNode> result = PermissionTemplateNode.filterTemplateTree(List.of(parent), codes);

        assertEquals(1, result.size(), "menu parent with permission and empty children list should be kept");
        assertEquals("工厂列表", result.get(0).getName());
    }

    @Test
    public void nullOrEmptyInput_returnsEmptyList() {
        assertTrue(PermissionTemplateNode.filterTemplateTree(null, null).isEmpty());
        assertTrue(PermissionTemplateNode.filterTemplateTree(List.of(), Set.of()).isEmpty());
    }

    private static PermissionTemplateNode node(String name, String type, String permission,
                                               PermissionTemplateNode... children) {
        PermissionTemplateNode n = new PermissionTemplateNode();
        n.setName(name);
        n.setType(type);
        n.setPermission(permission);
        n.setChildren(children.length == 0 ? null : List.of(children));
        return n;
    }
}
