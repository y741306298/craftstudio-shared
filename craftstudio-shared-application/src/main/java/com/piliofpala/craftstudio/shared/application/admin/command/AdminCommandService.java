package com.piliofpala.craftstudio.shared.application.admin.command;

import com.piliofpala.craftstudio.shared.application.admin.dto.admin.*;
import com.piliofpala.craftstudio.shared.domain.admin.admin.entity.Admin;
import com.piliofpala.craftstudio.shared.domain.admin.admin.repository.AdminRepository;
import com.piliofpala.craftstudio.shared.domain.admin.group.entity.AdminGroup;
import com.piliofpala.craftstudio.shared.domain.admin.group.repository.AdminGroupRepository;
import com.piliofpala.craftstudio.shared.domain.admin.permission.entity.AdminPermission;
import com.piliofpala.craftstudio.shared.domain.admin.permission.repository.AdminPermissionRepository;
import com.piliofpala.craftstudio.shared.domain.base.exception.BusinessNotAllowException;
import com.piliofpala.craftstudio.shared.infra.auth.AuthContext;
import com.piliofpala.craftstudio.shared.infra.config.SuperAdminProperties;
import com.piliofpala.craftstudio.shared.infra.crypto.HashUtils;
import com.piliofpala.craftstudio.shared.infra.utils.PasswordGenerator;
import io.micrometer.common.util.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 管理员命令处理基类。
 * 不注册为Spring Bean,也不自动触发超管初始化, 第三方应用需通过继承本类来集成：
 * 在子类中按需以 public override暴露initSuperAdmin,并在合适时机如@EventListener(ApplicationReadyEvent)调用完成初始化
 */
@Slf4j
public class AdminCommandService {
    @Autowired
    protected AdminRepository adminRepository;
    @Autowired
    protected AdminGroupRepository adminGroupRepository;
    @Autowired
    protected AdminPermissionRepository adminPermissionRepository;
    @Autowired
    protected SuperAdminProperties superAdminProperties;

    protected AdminCommandService() {
    }

    /**
     * 初始化超级管理员,以admin身份登录,拥有所有权限
     * 由集成方子类在合适时机显式调用,本类不自动触发
     */
    protected void initSuperAdmin() {
        if (adminRepository.total() > 0) {
            log.info("已有管理员,跳过初始化...");
            return;
        }
        log.info("初始化超管...");
        AdminPermission allPermission = adminPermissionRepository.findByPermissionCode(AdminPermission.ALL_PERMISSION_CODE);
        if (allPermission == null) {
            log.warn("初始化超管失败,通配符权限不存在");
            return;
        }
        String superAdminName = superAdminProperties.getName();
        String password = superAdminProperties.getPassword();
        if (StringUtils.isEmpty(superAdminName) || StringUtils.isEmpty(password)) {
            log.warn("超管用户名和密码不能为空");
            return;
        }
        Admin admin = Admin.createSuperAdmin(superAdminName, HashUtils.SHA256(password), Set.of(allPermission.getId()));
        adminRepository.add(admin);
        log.info("超管初始化完成: name={}", superAdminName);
    }

    /**
     * 添加管理员
     *
     * @param adminDTO 管理员信息
     */
    public void addAdmin(AdminDTO adminDTO) {
        if (adminDTO == null) {
            throw BusinessNotAllowException.badParamsException("管理员信息不能为空");
        }
        String phone = adminDTO.getPhone();
        if (StringUtils.isNotEmpty(phone) && adminRepository.existByPhone(phone)) {
            throw BusinessNotAllowException.badParamsException("手机号已存在:" + phone);
        }
        String name = adminDTO.getName();
        if (adminRepository.existByName(name)) {
            throw BusinessNotAllowException.badParamsException("管理员名称已存在:" + name);
        }
        Admin admin = adminDTO.toDO();
        adminRepository.add(admin);
    }

    /**
     * 更新管理员基本信息(name/desc/phone/adminGroupIds,adminPermissionIds),不修改密码
     */
    public void updateAdmin(AdminDTO adminDTO) {
        if (adminDTO == null) {
            throw BusinessNotAllowException.badParamsException("管理员信息不能为空");
        }
        String adminId = adminDTO.getId();
        Admin existAdmin = adminRepository.findById(adminId);
        if (existAdmin == null) {
            throw BusinessNotAllowException.badParamsException("管理员不存在:" + adminId);
        }
        String name = adminDTO.getName();
        if (name != null && adminRepository.existByNameAndNotId(name, adminId)) {
            throw BusinessNotAllowException.badParamsException("管理员名称已存在:" + name);
        }
        String phone = adminDTO.getPhone();
        if (phone != null && adminRepository.existByPhoneAndNotId(phone, adminId)) {
            throw BusinessNotAllowException.badParamsException("手机号已存在:" + phone);
        }
        existAdmin.setDesc(adminDTO.getDesc());
        existAdmin.setName(name);
        existAdmin.setAdminGroupIds(adminDTO.getAdminGroupIds());
        existAdmin.setAdminPermissionIds(adminDTO.getAdminPermissionIds());
        if (phone != null) {
            existAdmin.setPhone(phone);
        }
        adminRepository.update(existAdmin);
    }

    /**
     * 修改管理员密码,需要校验旧密码是否正确
     */
    public void changePassword(ChangePasswordDTO adminChangePasswordDTO) {
        if (adminChangePasswordDTO == null) {
            throw BusinessNotAllowException.badParamsException("密码信息不能为空");
        }
        String adminId = adminChangePasswordDTO.getId();
        Admin admin = adminRepository.findById(adminId);
        if (admin == null) {
            throw BusinessNotAllowException.badParamsException("管理员不存在:" + adminId);
        }

        String password = adminChangePasswordDTO.getPassword();
        String newPassword = adminChangePasswordDTO.getNewPassword();
        if (StringUtils.isEmpty(password) || StringUtils.isEmpty(newPassword)) {
            throw BusinessNotAllowException.badParamsException("密码不能为空");
        }
        if (!Objects.equals(admin.getPassword(), HashUtils.SHA256(password))) {
            throw BusinessNotAllowException.badParamsException("原始密码错误");
        }
        admin.setPassword(HashUtils.SHA256(newPassword));
        adminRepository.update(admin);
    }

    /**
     * 重置密码,返回生成的密码,管理员登录时使用该密码
     */
    public String resetPassword(ResetPasswordDTO resetPasswordDTO) {
        if (resetPasswordDTO == null) {
            throw BusinessNotAllowException.badParamsException("重置密码不能为空");
        }
        String adminId = resetPasswordDTO.getId();
        Admin admin = adminRepository.findById(adminId);
        if (admin == null) {
            throw BusinessNotAllowException.badParamsException("管理员不存在:" + adminId);
        }
        String resePassword = PasswordGenerator.generate();
        admin.setPassword(HashUtils.SHA256(resePassword));
        adminRepository.update(admin);
        return resePassword;
    }


    /**
     * 将用户组分配给管理员
     */
    public void assignGroupToAdmin(AssignGroupToAdminDTO assignGroupToAdminDTO) {
        Admin admin = loadAdminWithValidGroups(assignGroupToAdminDTO);
        admin.addAdminGroupIds(assignGroupToAdminDTO.getGroupIds());
        adminRepository.update(admin);
    }

    public void removeGroupFromAdmin(AssignGroupToAdminDTO assignGroupToAdminDTO) {
        Admin admin = loadAdminWithValidGroups(assignGroupToAdminDTO);
        admin.removeAdminGroupIds(assignGroupToAdminDTO.getGroupIds());
        adminRepository.update(admin);
    }

    /**
     * 校验入参非空、管理员存在、目标用户组均存在,返回已加载的管理员实体。
     * assignGroupToAdmin 与 removeGroupFromAdmin 共用此前置校验。
     */
    private Admin loadAdminWithValidGroups(AssignGroupToAdminDTO assignGroupToAdminDTO) {
        if (assignGroupToAdminDTO == null) {
            throw BusinessNotAllowException.badParamsException("管理员组信息不能为空");
        }
        String adminId = assignGroupToAdminDTO.getId();
        Admin admin = adminRepository.findById(adminId);
        if (admin == null) {
            throw BusinessNotAllowException.badParamsException("管理员不存在:" + adminId);
        }
        Set<String> groupIds = assignGroupToAdminDTO.getGroupIds();
        Set<AdminGroup> adminGroups = adminGroupRepository.findByIds(groupIds);
        if (adminGroups.size() != groupIds.size()) {
            throw BusinessNotAllowException.badParamsException("管理员组不存在");
        }
        return admin;
    }

    /**
     * 将权限直接分配给管理员(绕过policy的直接授权）
     */
    public void assignPermissionsToAdmin(AssignPermissionToAdminDTO assignPermissionToAdminDTO) {
        Admin admin = loadAdminWithValidPermissions(assignPermissionToAdminDTO);
        admin.addAdminPermissionIds(assignPermissionToAdminDTO.getPermissionIds());
        adminRepository.update(admin);
    }

    public void removePermissionsFromAdmin(AssignPermissionToAdminDTO assignPermissionToAdminDTO) {
        Admin admin = loadAdminWithValidPermissions(assignPermissionToAdminDTO);
        admin.removeAdminPermissionIds(assignPermissionToAdminDTO.getPermissionIds());
        adminRepository.update(admin);
    }

    /**
     * 校验入参非空、管理员存在、目标权限均存在,返回已加载的管理员实体。
     * assignPermissionsToAdmin 与 removePermissionsFromAdmin 共用此前置校验。
     */
    private Admin loadAdminWithValidPermissions(AssignPermissionToAdminDTO assignPermissionToAdminDTO) {
        if (assignPermissionToAdminDTO == null) {
            throw BusinessNotAllowException.badParamsException("权限信息不能为空");
        }
        String adminId = assignPermissionToAdminDTO.getId();
        Admin admin = adminRepository.findById(adminId);
        if (admin == null) {
            throw BusinessNotAllowException.badParamsException("管理员不存在: " + adminId);
        }
        Set<String> permissionIds = assignPermissionToAdminDTO.getPermissionIds();
        Map<String, AdminPermission> adminPermissionMap = adminPermissionRepository.load().stream()
                .filter(p -> permissionIds.contains(p.getId()))
                .collect(Collectors.toMap(AdminPermission::getId, p -> p));
        if (adminPermissionMap.size() != permissionIds.size()) {
            Set<String> notExistIds = permissionIds.stream().filter(id -> !adminPermissionMap.containsKey(id)).collect(Collectors.toSet());
            throw BusinessNotAllowException.badParamsException("权限不存在:" + notExistIds);
        }
        return admin;
    }

    /**
     * 批量删除管理员
     * 不允许删除当前登录的管理员(即不能删除自己)
     * adminIds 管理员id集合
     */
    public void deleteAdmins(AdminDeleteDTO batchDeleteDTO) {
        if (batchDeleteDTO == null || batchDeleteDTO.getIds() == null || batchDeleteDTO.getIds().isEmpty()) {
            throw BusinessNotAllowException.badParamsException("管理员id集合不能为空");
        }
        Set<String> ids = batchDeleteDTO.getIds();
        String currentUid = AuthContext.getUid();
        if (currentUid != null && ids.contains(currentUid)) {
            throw BusinessNotAllowException.forbiddenException("不能删除当前登录的管理员:" + currentUid);
        }
        Map<String, Admin> deleteMap = adminRepository.findByIds(ids);
        if (deleteMap.size() != ids.size()) {
            Set<String> notExistIds = ids.stream().filter(id -> !deleteMap.containsKey(id)).collect(Collectors.toSet());
            throw BusinessNotAllowException.badParamsException("管理员不存在:" + notExistIds);
        }
        adminRepository.batchDeleteByIds(ids);
    }

}
