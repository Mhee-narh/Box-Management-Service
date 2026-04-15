package com.muminat.Box_management_system.model;

import com.muminat.Box_management_system.enums.BoxState;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "boxes")
public class Box extends BaseModel{

    @Column(length =20, unique = true, nullable = false, updatable = false)
    private String txref;

    @Column(nullable = false)
    private int weightLimit;

    @Column(nullable = false)
    private int batteryCapacity;

    @Enumerated(EnumType.STRING)
    private BoxState state;

    @OneToMany(mappedBy = "box", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<BoxItem> items = new ArrayList<>();
}
