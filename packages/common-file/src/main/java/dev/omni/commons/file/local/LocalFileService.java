package dev.omni.commons.file.local;

import dev.omni.commons.file.config.FileProperties;
import dev.omni.commons.file.core.FileInfo;
import dev.omni.commons.file.core.FileService;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HexFormat;
import java.util.UUID;

/**
 * <h1>本地文件存储实现</h1>
 * 基于本地文件系统的 FileService 默认实现，UUID 重命名防冲突，按日期分级存储
 */
public class LocalFileService implements FileService {

    private final Path uploadDir;
    private final String urlPrefix;

    public LocalFileService(FileProperties properties) {
        this.uploadDir = Paths.get(properties.getUploadDir()).toAbsolutePath().normalize();
        this.urlPrefix = properties.getUrlPrefix();
        try {
            Files.createDirectories(uploadDir);
        } catch (IOException e) {
            throw new UncheckedIOException("无法创建上传目录: " + uploadDir, e);
        }
    }

    @Override
    public FileInfo upload(InputStream inputStream, String originalName, String contentType) {
        String ext = getExtension(originalName);
        String storedName = UUID.randomUUID().toString().replace("-", "") + ext;
        String dateDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        Path targetDir = uploadDir.resolve(dateDir);
        Path targetPath = targetDir.resolve(storedName);

        try {
            Files.createDirectories(targetDir);
            byte[] bytes = readAllBytes(inputStream);
            Files.copy(new ByteArrayInputStream(bytes), targetPath, StandardCopyOption.REPLACE_EXISTING);
            long size = bytes.length;
            String md5 = computeMd5(bytes);

            FileInfo info = new FileInfo();
            info.setOriginalName(originalName);
            info.setStoredName(storedName);
            info.setSize(size);
            info.setContentType(contentType);
            info.setMd5(md5);
            info.setPath(dateDir + "/" + storedName);
            return info;
        } catch (IOException e) {
            throw new UncheckedIOException("上传文件失败: " + originalName, e);
        }
    }

    @Override
    public InputStream download(String storedName) {
        Path filePath = resolveByStoredName(storedName);
        if (!Files.exists(filePath)) {
            throw new RuntimeException("文件不存在: " + storedName);
        }
        try {
            return new FileInputStream(filePath.toFile());
        } catch (IOException e) {
            throw new UncheckedIOException("下载文件失败: " + storedName, e);
        }
    }

    @Override
    public void delete(String storedName) {
        Path filePath = resolveByStoredName(storedName);
        try {
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            throw new UncheckedIOException("删除文件失败: " + storedName, e);
        }
    }

    @Override
    public String getUrl(String storedName) {
        Path filePath = resolveByStoredName(storedName);
        if (!Files.exists(filePath)) {
            return null;
        }
        String relativePath = uploadDir.relativize(filePath).toString().replace("\\", "/");
        return urlPrefix + "/" + relativePath;
    }

    /**
     * 根据存储名称递归查找文件
     */
    private Path resolveByStoredName(String storedName) {
        try (var stream = Files.walk(uploadDir)) {
            return stream
                    .filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().equals(storedName))
                    .findFirst()
                    .orElse(uploadDir.resolve(storedName));
        } catch (IOException e) {
            throw new UncheckedIOException("查找文件失败: " + storedName, e);
        }
    }

    private String getExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "";
        }
        return filename.substring(filename.lastIndexOf("."));
    }

    private byte[] readAllBytes(InputStream inputStream) throws IOException {
        return inputStream.readAllBytes();
    }

    private String computeMd5(byte[] bytes) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(bytes);
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5 算法不可用", e);
        }
    }
}
