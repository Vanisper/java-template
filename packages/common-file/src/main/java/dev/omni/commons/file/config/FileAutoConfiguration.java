package dev.omni.commons.file.config;

import dev.omni.commons.file.core.FileService;
import dev.omni.commons.file.local.LocalFileService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * <h1>文件自动配置</h1>
 * 注册默认的本地文件存储实现，当容器中不存在 FileService Bean 时生效
 */
@AutoConfiguration
@EnableConfigurationProperties(FileProperties.class)
public class FileAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public FileService fileService(FileProperties properties) {
        return new LocalFileService(properties);
    }
}
