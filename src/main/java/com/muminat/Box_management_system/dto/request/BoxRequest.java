package com.muminat.Box_management_system.dto.request;

import jakarta.persistence.Column;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BoxRequest {
    private int weightLimit;

    private int batteryCapacity;
}
