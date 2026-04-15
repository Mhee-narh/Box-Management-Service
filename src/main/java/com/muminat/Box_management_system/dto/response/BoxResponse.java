package com.muminat.Box_management_system.dto.response;

import com.muminat.Box_management_system.enums.BoxState;
import com.muminat.Box_management_system.model.BoxItem;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class BoxResponse{
    private Long id;
    private String txref;
    private int weightLimit;
    private int batteryCapacity;
    private BoxState state;
    private List<BoxItem> items;
}
