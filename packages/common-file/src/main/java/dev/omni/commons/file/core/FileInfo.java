package dev.omni.commons.file.core;

import lombok.Data;

/**
 * <h1>文件元数据</h1>
 * 存储上传文件的元信息，包括原始名称、存储名称、大小、类型、MD5 和路径
 */
@Data
public class FileInfo {

    /** 原始文件名 */
    private String originalName;

    /** 存储文件名（UUID 防冲突） */
    private String storedName;

    /** 文件大小（字节） */
    private long size;

    /** MIME 类型 */
    private String contentType;

    /** MD5 校验值 */
    private String md5;

    /** 存储相对路径 */
    private String path;
}
