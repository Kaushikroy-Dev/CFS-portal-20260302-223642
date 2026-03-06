package com.msr.smartler.adminportal.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ControllerConfigDto {
    private String name;
    private String displayName;
    private boolean enabled;
    private List<SettingDto> settings;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SettingDto {
        private String name;
        private String displayName;
        private boolean enabled;
        private String value; // For non-boolean attributes
    }
}
