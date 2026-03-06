package com.msr.smartler.adminportal.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppConfigurationDto {

    private Long id;

    @NotBlank(message = "Key is required")
    private String key;

    private String value;
    private String description;
}
