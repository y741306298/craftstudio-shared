# Admin 模块使用说明

admin 模块提供管理员、权限、权限组、权限策略及权限模板树的管理能力,分布在 `domain` / `application` / `infra` 三层。

---

## 1. 超级管理员配置与初始化

### 1.1 application.yml 配置

在 application 的 yml 中配置 `craftstudio.super-admin`，用于超级管理员的初始化：

```yaml
craftstudio:
  super-admin:
    # 生产环境必须通过环境变量 SUPER_ADMIN_NAME / SUPER_ADMIN_PASSWORD 覆盖
    name: ${SUPER_ADMIN_NAME:admin}
    password: ${SUPER_ADMIN_PASSWORD:13579&asd%}
```

| 配置项 | 环境变量 | 默认值        | 说明 |
|--------|---------|------------|------|
| `craftstudio.super-admin.name` | `SUPER_ADMIN_NAME` | `xxxxxxxx` | 超级管理员名称 |
| `craftstudio.super-admin.password` | `SUPER_ADMIN_PASSWORD` | `********` | 超级管理员密码明文，存储时自动 SHA256 加密 |

> **生产环境务必通过环境变量覆盖默认密码**，避免使用源码中的弱密码。

### 1.2 配置属性类

配置通过 `SuperAdminProperties` 绑定(位于 infra 层)：

```java
@Data
@Component
@ConfigurationProperties(prefix = "craftstudio.super-admin")
public class SuperAdminProperties {
    private String name;
    private String password;
}
```

### 1.3 初始化流程

初始化逻辑由 `AdminCommandService.initSuperAdmin` 提供。`AdminCommandService` 不注册为 Spring Bean，也不自动触发初始化；第三方应用需通过继承子类，在合适时机（如 `@EventListener(ApplicationReadyEvent.class)`）显式调用 `initSuperAdmin()`：

1. 检查 `adminRepository.total() > 0`，若已存在管理员则跳过初始化
2. 从 `permissionList.json` 加载通配权限 `*:*:*`
3. 读取 `SuperAdminProperties` 的 `name` / `password`
4. 使用`name` / `password`，创建超管(密码 SHA256 加密)并绑定通配权限

```
集成方子类 @EventListener(ApplicationReadyEvent) （或其它合适时机）
  └─ AdminCommandService.initSuperAdmin()
       ├─ AdminRepository.total()                              # 检查是否已有管理员
       ├─ AdminPermissionRepository.findByPermissionCode("*:*:*")
       │    └─ JsonResourceLoader.load("classpath:json/permissionList.json")
       ├─ SuperAdminProperties.getName() / getPassword()
       ├─ Admin.createSuperAdmin(name, HashUtils.SHA256(pwd), {permissionId})
       └─ AdminRepository.add(admin)
```

---

## 2. 权限 JSON 文件

### 2.1 文件位置

所有权限 JSON 文件位于 infra 模块的 resources 目录下

引入shared依赖需要根据项目构建文件及放到resources/json目录下,例如:

```
craftstudio-shared-infra/src/main/resources/json/
├── permissionList.json      # 权限列表(扁平)
├── permissionTree.json      # 权限模板树(层级菜单)
├── permissionGroup.json     # 权限组(角色)
└── permissionPolicy.json    # 权限策略(Allow/Deny)
```

加载路径在代码中硬编码为 `classpath:json/xxx.json`，由 `JsonResourceLoader` 通过 Spring `ResourceLoader` 解析，并使用 Jackson `ObjectMapper` 反序列化。各 Repository 采用懒加载 + 字段级缓存，首次访问后缓存到内存。

### 2.2 permissionList.json —— 权限列表

**用途**：定义所有权限项，权限码由 `service:resource:action` 拼接，权限码同时作为权限 ID。

**格式**：JSON 数组，每个元素包含以下字段：

| 字段 | 类型 | 说明                                 |
|------|------|------------------------------------|
| `service` | string | 服务标识，如 `admin`；通配为 `*`             |
| `resource` | string | 资源标识，如 `order`、`dashboard`；通配为 `*` |
| `action` | string | 操作标识，如 `read`、`write`；通配为 `*`      |
| `desc` | string | 权限描述                               |


记录的id无需手动指明,导入json格式自动生成,格式为`service:resource:action`,例如：admin:dashboard:read
**示例**：


```json
[
  {"service": "admin", "resource": "dashboard", "action": "read", "desc": "Dashboard读权限"},
  {"service": "admin", "resource": "order", "action": "read", "desc": "订单读权限"},
  {"service": "admin", "resource": "org", "action": "read", "desc": "企业读权限"},
  {"service": "admin", "resource": "admin", "action": "write", "desc": "admin写权限"},
  {"service": "*", "resource": "*", "action": "*", "desc": "所有操作权限"}
]
```

> 末尾的 `*:*:*` 为通配权限,超级管理员初始化时绑定此项,在permissionList中必须添加通配符`*:*:*`的记录,当数据库中没有管理员,会初始化超级管理员权限

### 2.3 permissionTree.json —— 权限模板树

**用途**：定义前端菜单/按钮的层级结构，用于根据管理员实际权限动态裁剪并返回可见的菜单树。

**格式**：根对象含 `nodes` 数组，每个节点字段如下：

| 字段 | 类型 | 说明                                                             |
|------|------|----------------------------------------------------------------|
| `name` | string | 节点显示名称                                                         |
| `permission` | string | 关联的权限码(`service:resource:action`),在接口声明中通过@RequirePermission注解 |
| `router` | string | 前端路由路径(可选)                                                     |
| `type` | enum | 节点类型，枚举取值见下方 [type 枚举说明](#231-type-枚举说明)                       |
| `children` | array | 子节点数组(递归,可为空数组)                                                |

**示例**：

```json
{
  "nodes": [
    {
      "name": "数据看板",
      "permission": "admin:dashboard:read",
      "router": "/dashboard",
      "type": "menu",
      "children": []
    },
    {
      "name": "企业管理",
      "permission": "admin:org:read",
      "router": "/org",
      "type": "menu",
      "children": [
        {
          "name": "企业列表",
          "permission": "admin:org:read",
          "router": "/org/list",
          "type": "menu",
          "children": [
            {
              "name": "审核通过",
              "permission": "admin:org:read",
              "type": "tab",
              "router": "/org/list",
              "children": [
                {"name": "查看", "permission": "admin:order:read", "type": "button", "router": "/org/list", "children": []},
                {"name": "充值", "permission": "admin:fundingschedule:read", "type": "button", "router": "/org/list", "children": []}
              ]
            }
          ]
        }
      ]
    }
  ]
}
```

#### 2.3.1 type 枚举说明

`type` 为枚举类型，取值固定为以下五种，不同类型在权限裁剪时遵循不同规则：

| 取值 | 含义                              | 可否含子节点 | 裁剪规则 |
|------|---------------------------------|-------------|---------|
| `menu` | 菜单节点，对应一个页面,在权限树中展示             | 可以 | 管理员无该节点权限时，节点及其全部子节点被裁剪；若子节点均为 `menu`/`tab` 且全部无权限，该父节点也被裁剪 |
| `tab` | 标签页节点，页面内的页签划分,不在权限树中展示         | 可以 | 与 `menu` 相同，按自身权限判断可见性 |
| `button` | 按钮节点页面内操作入口(如"查看""编辑"),不在权限树中展示 | **不可以(必须为叶子节点)** | 仅当父节点已授权且自身未授权时才裁剪；父节点未授权时随父节点整体隐藏 |
| `switch` | 开关节点，页面内开关类操作入口,不在权限树中展示                | **不可以(必须为叶子节点)** | 与 `button` 相同，作为操作入口依赖父节点授权 |
| `direct` | 直达链接节点，跳转到外部或指定路由,不在权限树中展示      | 可以 | 按自身权限判断可见性 |

**关键约束**：

- `button` 和 `switch` 是页面内操作入口(代码中统称为 action node），**只能作为叶子节点使用，不应包含 `children`**。它们代表具体操作（如按钮点击、开关切换），不承载子级页面结构。
- `menu` 和 `tab` 是容器型节点，可以包含子节点，用于构建页面层级结构。
- 裁剪时 `button`/`switch` 不单独按自身权限裁剪，而是依赖其父节点(页面)已授权后才按自身权限隐藏;若父页面未授权，操作入口随父节点整体消失。

**裁剪规则**：`PermissionTreeQueryService.getAdminPermissionTree(adminId)` 根据管理员有效权限码对模板树递归剪枝，支持通配符按段匹配（如 `admin:order:*` 匹配 `admin:order:read`）。

### 2.4 permissionGroup.json —— 权限组

**用途**：定义权限组（角色），一个组关联一组权限策略。

**格式**：JSON 数组，每个元素字段如下：

| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | string | 组 ID |
| `name` | string | 组名称 |
| `desc` | string | 组描述 |
| `adminPolicyIds` | string[] | 关联的权限策略 ID 数组 |

**示例**：

```json
[
  {"id": "1", "name": "超级管理员组", "desc": "超级管理员组", "adminPolicyIds": ["1"]},
  {"id": "2", "name": "客服组", "desc": "客服权限组", "adminPolicyIds": ["2"]},
  {"id": "3", "name": "运营组", "desc": "运营权限组", "adminPolicyIds": ["3"]}
]
```

### 2.5 permissionPolicy.json —— 权限策略

**用途**：定义权限策略，由若干策略声明组成，每条声明指定 Allow 或 Deny 一组权限码。**Deny 优先**：同一权限同时被 Allow 和 Deny 时，Deny 生效。

**格式**：JSON 数组，每个元素字段如下：

| 字段 | 类型 | 说明 |
|------|------|------|
| `id` | string | 策略 ID |
| `name` | string | 策略名称 |
| `desc` | string | 策略描述 |
| `adminPolicyStatements` | object[] | 策略声明数组 |
| `adminPolicyStatements[].effect` | string | 效果：`Allow` 或 `Deny`（默认 Deny） |
| `adminPolicyStatements[].adminPermissionIds` | string[] | 权限码数组 |

**示例**：

```json
[
  {
    "id": "1",
    "name": "超级管理员策略",
    "desc": "超级管理员策略",
    "adminPolicyStatements": [
      {"effect": "Allow", "adminPermissionIds": ["*:*:*"]}
    ]
  },
  {
    "id": "2",
    "name": "客服策略",
    "desc": "客服权限的策略",
    "adminPolicyStatements": [
      {"effect": "Allow", "adminPermissionIds": ["admin:order:read", "admin:ccc:read"]}
    ]
  },
  {
    "id": "3",
    "name": "运营策略",
    "desc": "运营权限的策略",
    "adminPolicyStatements": [
      {"effect": "Allow", "adminPermissionIds": ["*:*:*"]},
      {"effect": "Deny", "adminPermissionIds": ["admin:ccc:read", "admin:admin:write"]}
    ]
  }
]
```

---

## 3. 权限模型关系

```
Admin（管理员）
  ├── adminPermissionIds  ──直接绑定──>  AdminPermission（权限）
  └── adminGroupIds       ──关联──>     AdminGroup（权限组）
                                          └── adminPolicyIds ──> AdminPolicy（策略）
                                                                   └── adminPolicyStatements
                                                                        ├── effect: Allow/Deny
                                                                        └── adminPermissionIds ──> AdminPermission
```

**有效权限计算**（`AdminDomainService.calcEffectivePermissionCodes`）：
1. 汇总管理员直接绑定的权限码
2. 汇总所属权限组下所有策略的声明
3. 展开通配符（如 `*:*:*` 展开为全部权限码）
4. **Deny 优先**：从 Allow 集合中移除所有 Deny 的权限码

**权限模板树裁剪**：根据上一步得到的有效权限码，对 `permissionTree.json` 递归剪枝，返回管理员可见的菜单/按钮结构。

---

## 4. @RequirePermission 注解使用

`@RequirePermission` 是接口级权限校验注解，声明访问当前接口所需的权限码。注解定义在 `craftstudio-shared-interfaces` 模块：

```
com.piliofpala.craftstudio.shared.interfaces.base.annotation.RequirePermission
```

可标注在 **方法** 或 **类** 上（`@Target({ElementType.METHOD, ElementType.TYPE})`），由 `RequirePermissionAspect` 切面统一拦截校验。

### 4.1 权限码格式

权限码格式为 `service:resource:action`，必须与 `permissionList.json` 中定义的权限项一致，例如：

| 权限码 | 含义            |
|--------|---------------|
| `admin:dashboard:read` | Dashboard 读权限 |
| `admin:order:read` | 订单读权限         |
| `admin:admin:write` | 管理员写权限        |
| `*:*:*` | 通配权限(超级管理员持有) |

### 4.2 方法级注解

在 Controller 方法上直接声明所需权限码，未持有该权限码的访问将被拒绝：

```java
@RestController
@RequestMapping("/admin/order")
public class OrderController {

    @GetMapping("/list")
    @RequirePermission("admin:order:read")
    public ApiResponse<?> list() {
        return ApiResponse.success("ok");
    }

    @PostMapping("/save")
    @RequirePermission("admin:order:write")
    public ApiResponse<?> save() {
        return ApiResponse.success("ok");
    }
}
```

### 4.3 类级注解与方法级覆盖

在 Controller 类上声明 `@RequirePermission` 作为该类所有方法的默认权限；方法上未单独标注时继承类级声明，方法上单独标注时以方法级为准（覆盖类级）：

```java
@RestController
@RequestMapping("/admin/org")
@RequirePermission("admin:org:read")
public class OrgController {

    // 继承类级 admin:org:read
    @GetMapping("/list")
    public ApiResponse<?> list() {
        return ApiResponse.success("ok");
    }

    // 方法级覆盖为 admin:org:write
    @PostMapping("/update")
    @RequirePermission("admin:org:write")
    public ApiResponse<?> update() {
        return ApiResponse.success("ok");
    }
}
```

### 4.4 多权限码与逻辑关系

`value` 支持声明多个权限码，通过 `logical` 指定之间的逻辑关系（默认 `Logical.AND`）：

- `Logical.AND`(默认)：必须同时持有全部声明权限码才放行
- `Logical.OR`：持有任一声明权限码即放行

```java
// AND 语义：必须同时持有 admin:org:read 和 admin:org:write
@GetMapping("/org/full")
@RequirePermission(value = {"admin:org:read", "admin:org:write"}, logical = Logical.AND)
public ApiResponse<?> orgFull() {
    return ApiResponse.success("ok");
}

// OR 语义：持有 admin:order:read 或 admin:org:read 任一即放行
@GetMapping("/order-or-org")
@RequirePermission(value = {"admin:order:read", "admin:org:read"}, logical = Logical.OR)
public ApiResponse<?> orderOrOrg() {
    return ApiResponse.success("ok");
}
```

### 4.5 校验流程与异常

`RequirePermissionAspect`（`@Around`）按以下流程校验：

1. 解析注解：方法级 `@RequirePermission` 优先,否则回退到类级声明；均无则直接放行
2. 从 `AuthContext.getUid()` 取当前登录管理员 id；未登录抛 `UnauthorizedException`（401）
3. 调用 `AdminPermissionQueryService.getAdminPermissionCodes(uid)` 获取已持有权限码
4. 按声明的 `logical` 计算缺失权限码：
   - `AND`：返回所有未持有的声明权限码
   - `OR`：任一已持有则放行,否则返回全部声明权限码
5. 存在缺失权限码时抛 `BusinessNotAllowException`（403），异常消息包含缺失的具体权限码

> 未标注 `@RequirePermission` 的方法/类不会被切面拦截，直接放行。

---

## 5. 模块分层结构

| 层 | 路径 | 职责 |
|----|------|------|
| domain | `craftstudio-shared-domain/.../domain/admin/` | Admin、AdminPermission、AdminGroup、AdminPolicy 聚合,领域服务，权限模板树 VO |
| application | `craftstudio-shared-application/.../application/admin/` | `AdminCommandService`(提供超管初始化逻辑,需集成方继承)、各 QueryService、DTO |
| infra | `craftstudio-shared-infra/.../infra/dal/admin/` | Repository 实现，JSON 资源加载，`SuperAdminProperties` 配置 |
