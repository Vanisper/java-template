package cn.xxb.admin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

/**
 * <h1>后台管理系统</h1>
 * 集成全部 common-* 基础库的后台管理应用
 */
@SpringBootApplication
@EntityScan(basePackages = {"cn.xxb.admin", "dev.omni.commons.scope"})
@EnableJpaRepositories(basePackages = {"cn.xxb.admin", "dev.omni.commons.scope"})
public class AdminApplication {

    public static void main(String[] args) {
        SpringApplication.run(AdminApplication.class, args);
    }
}
