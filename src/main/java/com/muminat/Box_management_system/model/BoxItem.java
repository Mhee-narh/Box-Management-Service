package com.muminat.Box_management_system.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;


@Entity
@Table(name = "boxItems")
@Getter
@Setter
public class BoxItem extends BaseModel{

    @Pattern(regexp = "^[a-zA-Z0-9_-]+$")
    private String name;

    private int weight;

    @Pattern(regexp = "^[A-Z0-9_]+$")
    private String code;

    @ManyToOne
    @JoinColumn(name = "box_id")
    @JsonIgnore
    private Box box;
}
