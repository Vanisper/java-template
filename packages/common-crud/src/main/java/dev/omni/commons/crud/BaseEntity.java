package dev.omni.commons.crud;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 实体基类，提供 ID、创建时间、更新时间
 */
@Data
@MappedSuperclass
public abstract class BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(updatable = false)
    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    @PrePersist
    public void prePersist() {
        this.createTime = LocalDateTime.now();
        this.updateTime = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        this.updateTime = LocalDateTime.now();
    }

    /** 新增校验组 */
    public interface Create {}

    /** 修改校验组 */
    public interface Update {}
}
