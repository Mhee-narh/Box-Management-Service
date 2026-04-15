package com.muminat.Box_management_system.dto.request;

import jakarta.validation.constraints.Pattern;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BoxItemRequest {

    @Pattern(regexp = "^[a-zA-Z0-9_-]+$")
    private String name;

    private int weight;

    @Pattern(regexp = "^[A-Z0-9_]+$")
    private String code;
}
