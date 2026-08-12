package dev.omni.commons.file.core;

import java.io.InputStream;

/**
 * <h1>文件服务接口</h1>
 * 定义文件存储的抽象操作，支持通过不同实现扩展存储后端
 */
public interface FileService {

    /**
     * 上传文件
     *
     * @param inputStream  文件输入流
     * @param originalName 原始文件名
     * @param contentType  文件 MIME 类型
     * @return 文件元数据
     */
    FileInfo upload(InputStream inputStream, String originalName, String contentType);

    /**
     * 下载文件
     *
     * @param storedName 存储文件名
     * @return 文件输入流
     */
    InputStream download(String storedName);

    /**
     * 删除文件
     *
     * @param storedName 存储文件名
     */
    void delete(String storedName);

    /**
     * 获取文件访问 URL
     *
     * @param storedName 存储文件名
     * @return 文件访问 URL
     */
    String getUrl(String storedName);
}
