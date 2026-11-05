package com.piliofpala.craftstudio.shared.domain.admin.permission.vo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 权限模板树节点
 */
public class PermissionTemplateNode {
    private static final String TYPE_BUTTON = "button";
    private static final String TYPE_SWITCH = "switch";

    private String name;
    private String permission;
    private String router;
    private String type;
    private List<PermissionTemplateNode> children;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPermission() {
        return permission;
    }

    public void setPermission(String permission) {
        this.permission = permission;
    }

    public String getRouter() {
        return router;
    }

    public void setRouter(String router) {
        this.router = router;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public List<PermissionTemplateNode> getChildren() {
        return children;
    }

    public void setChildren(List<PermissionTemplateNode> children) {
        this.children = children;
    }

    /**
     * 按管理员权限过滤模板树。该方法不会修改传入的模板节点，而是返回节点副本。
     * 1. type为menu的父节点,管理员无权限该节点和其子节点节点将被裁剪
     * 2. type为button/switch的节点,该节点没权限将被裁剪,父节点有权限,保留该节点
     * 3. type为menu的父节点有权限,但其子节点均为menu/tab且均没权限时,该父节点也被裁剪
     *
     * @param template        权限模板树
     * @param permissionCodes 管理员权限码集合
     */
    public static List<PermissionTemplateNode> filterTemplateTree(List<PermissionTemplateNode> template,
                                                                  Set<String> permissionCodes) {
        if (template == null || template.isEmpty()) {
            return Collections.emptyList();
        }
        PermissionMatcher matcher = new PermissionMatcher(permissionCodes);
        return template.stream()
                .map(node -> filterNode(node, null, matcher))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * 统一处理根节点和子节点。
     * <p>操作节点不在根节点级别直接按自身权限裁剪：它们通常代表页面内的按钮或开关，只有在所属页面已授权时才需要按自身权限隐藏。</p>
     */
    private static PermissionTemplateNode filterNode(PermissionTemplateNode node, PermissionTemplateNode parent,
                                                     PermissionMatcher matcher) {
        if (node == null || matcher.shouldHide(node, parent)) {
            return null;
        }

        List<PermissionTemplateNode> originalChildren = node.getChildren();
        List<PermissionTemplateNode> filteredChildren = filterChildren(node, originalChildren, matcher);
        if (isEmptyContainer(originalChildren, filteredChildren)) {
            return null;
        }
        return copyWithChildren(node, filteredChildren);
    }

    /**
     * 递归过滤当前节点的直接子节点。每个子节点都携带当前节点作为 parent，
     * 以便正确处理 button/switch 的父节点授权规则。
     */
    private static List<PermissionTemplateNode> filterChildren(PermissionTemplateNode parentNode,
                                                               List<PermissionTemplateNode> children,
                                                               PermissionMatcher matcher) {
        if (children == null) {
            return Collections.emptyList();
        }
        return children.stream()
                .map(child -> filterNode(child, parentNode, matcher))
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * 只裁剪“原本有子节点、过滤后无可见子节点、且直接子节点不含操作入口”的容器节点。
     * 原始 children 必须参与判断，否则无法区分“本来就是叶子节点”和“子节点全部被裁剪”。
     */
    private static boolean isEmptyContainer(List<PermissionTemplateNode> originalChildren,
                                            List<PermissionTemplateNode> filteredChildren) {
        return originalChildren != null && !originalChildren.isEmpty() && filteredChildren.isEmpty()
                && originalChildren.stream().noneMatch(PermissionTemplateNode::isActionNode);
    }

    /**
     * button 和 switch 是页面内操作入口，与 menu/tab 等页面或容器节点采用不同裁剪规则。
     */
    private static boolean isActionNode(PermissionTemplateNode node) {
        if (node == null) {
            return false;
        }
        return TYPE_BUTTON.equalsIgnoreCase(node.getType()) || TYPE_SWITCH.equalsIgnoreCase(node.getType());
    }

    /**
     * 归一化权限码。空权限表示容器节点不依赖自身权限控制可见性。
     */
    private static String normalizePermission(String permission) {
        if (permission == null) {
            return null;
        }
        String normalized = permission.trim();
        return normalized.isEmpty() ? null : normalized;
    }

    /**
     * 复制节点的元数据并替换 children，避免直接修改权限模板缓存中的原始节点。
     */
    private static PermissionTemplateNode copyWithChildren(PermissionTemplateNode source, List<PermissionTemplateNode> children) {
        PermissionTemplateNode copy = new PermissionTemplateNode();
        copy.setName(source.getName());
        copy.setPermission(source.getPermission());
        copy.setRouter(source.getRouter());
        copy.setType(source.getType());
        copy.setChildren(children);
        return copy;
    }

    /**
     * 预处理权限码并缓存判断结果，避免递归过程中反复扫描权限集合。
     * 通配符按权限码分段匹配，例如 admin:order:* 匹配 admin:order:read。
     */
    private static final class PermissionMatcher {
        private final Set<String> exactCodes = new HashSet<>();
        private final List<String[]> wildcardCodes = new ArrayList<>();
        private final Map<String, Boolean> authorizationCache = new HashMap<>();

        private PermissionMatcher(Set<String> permissionCodes) {
            if (permissionCodes == null) {
                return;
            }
            permissionCodes.stream()
                    .map(PermissionTemplateNode::normalizePermission)
                    .filter(Objects::nonNull)
                    .forEach(this::add);
        }

        private void add(String permission) {
            if (permission.contains("*")) {
                wildcardCodes.add(permission.split(":", -1));
            } else {
                exactCodes.add(permission);
            }
        }

        /**
         * 判断节点是否应被裁剪。容器节点按自身权限判断，操作节点则额外依赖父节点是否可见。
         */
        private boolean shouldHide(PermissionTemplateNode node, PermissionTemplateNode parent) {
            String nodePermission = normalizePermission(node.getPermission());
            if (nodePermission == null) {
                return false;
            }
            if (isActionNode(node)) {
                return parent != null && isAuthorized(parent.getPermission()) && !isAuthorized(nodePermission);
            }
            return !isAuthorized(nodePermission);
        }

        /**
         * 统一处理空白权限码并缓存结果,避免同一权限在树的多个节点中重复匹配。
         */
        private boolean isAuthorized(String permission) {
            String normalized = normalizePermission(permission);
            return normalized != null && authorizationCache.computeIfAbsent(normalized, this::matches);
        }

        /**
         * 精确权限优先,随后按段匹配通配符。
         */
        private boolean matches(String declaredPermission) {
            if (exactCodes.contains(declaredPermission)) {
                return true;
            }
            String[] declaredParts = declaredPermission.split(":", -1);
            return wildcardCodes.stream().anyMatch(grantedParts -> matchesParts(grantedParts, declaredParts));
        }

        private static boolean matchesParts(String[] grantedParts, String[] declaredParts) {
            if (grantedParts.length != declaredParts.length) {
                return false;
            }
            for (int i = 0; i < grantedParts.length; i++) {
                if (!"*".equals(grantedParts[i]) && !grantedParts[i].equals(declaredParts[i])) {
                    return false;
                }
            }
            return true;
        }
    }
}