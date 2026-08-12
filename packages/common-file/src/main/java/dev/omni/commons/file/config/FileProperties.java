package dev.omni.commons.file.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * <h1>文件配置属性</h1>
 * 前缀为 file 的配置属性，用于控制文件存储行为
 */
@ConfigurationProperties(prefix = "file")
public class FileProperties {

    /** 上传目录，默认 ./uploads */
    private String uploadDir = "./uploads";

    /** 文件访问 URL 前缀 */
    private String urlPrefix = "/files";

    public String getUploadDir() {
        return uploadDir;
    }

    public void setUploadDir(String uploadDir) {
        this.uploadDir = uploadDir;
    }

    public String getUrlPrefix() {
        return urlPrefix;
    }

    public void setUrlPrefix(String urlPrefix) {
        this.urlPrefix = urlPrefix;
    }
}
