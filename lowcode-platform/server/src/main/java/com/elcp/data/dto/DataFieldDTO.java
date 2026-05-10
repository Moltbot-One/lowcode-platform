package com.elcp.data.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DataFieldDTO {

    private Long id;

    @NotNull(message = "模型ID不能为空")
    private Long modelId;

    @NotBlank(message = "字段编码不能为空")
    private String fieldCode;

    @NotBlank(message = "字段名称不能为空")
    private String fieldName;

    @NotBlank(message = "列名不能为空")
    private String columnName;

    @NotBlank(message = "数据类型不能为空")
    private String dataType;

    private Integer length;

    private Boolean isPk;

    private Boolean isRequired;

    private Boolean isUnique;

    private Boolean isIndex;

    private String defaultValue;

    private String fieldType;

    private String fieldProps;

    private String fieldRules;

    private Integer sortOrder;
}
