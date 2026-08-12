# common-file 模块规格

## 目标
创建 `packages/common-file` 基础库，提供文件存储能力，默认本地文件系统，通过 FileService 接口支持扩展。

## 包结构
```
dev.omni.commons.file
├── core/FileService.java           # 文件服务接口
├── core/FileInfo.java              # 文件元数据
├── local/LocalFileService.java     # 默认本地存储实现
├── config/FileProperties.java      # 配置属性（file.*）
└── config/FileAutoConfiguration.java # 自动配置
```

## 依赖
- api → common-web
- 不依赖 OSS SDK、MinIO SDK

## FileInfo 模型
- originalName: 原始文件名
- storedName: 存储文件名（UUID 防冲突）
- size: 文件大小（字节）
- contentType: MIME 类型
- md5: MD5 校验值
- path: 存储相对路径

## FileService 接口
```java
public interface FileService {
    FileInfo upload(InputStream inputStream, String originalName, String contentType);
    InputStream download(String storedName);
    void delete(String storedName);
    String getUrl(String storedName);
}
```

## 默认 LocalFileService
- 存储目录通过 file.upload-dir 配置，默认 ./uploads
- 文件名 UUID 重命名防冲突
- 按日期分级目录（yyyy/MM/dd）

## FileAutoConfiguration
- @AutoConfiguration
- @EnableConfigurationProperties(FileProperties.class)
- 注册 LocalFileService 默认 Bean
