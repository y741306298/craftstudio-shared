package com.piliofpala.craftstudio.shared.application.admin.command;
import org.springframework.stereotype.Service;

/**
 * 测试专用集成子类：以 public override
 * 并注册为 Spring Bean 供测试注入
 */
@Service
public class TestAdminCommandService extends AdminCommandService {

    /**
     *
     */
    @Override
    public void initSuperAdmin() {
        super.initSuperAdmin();
    }

}
