package cn.xxb.template.entity;

import dev.omni.commons.crud.BaseEntity;
import dev.omni.commons.crud.Search;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@Entity
@Table(name = "_example")
@EqualsAndHashCode(callSuper = true)
public class _ExampleEntity extends BaseEntity {

    @Search
    private String name;

    private String description;
}
