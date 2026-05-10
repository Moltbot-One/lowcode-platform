package com.elcp.form.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FormSchemaDTO {

    private Long id;

    @NotBlank(message = "表单编码不能为空")
    private String formCode;

    @NotBlank(message = "表单名称不能为空")
    private String formName;

    private String formType;

    private Long appId;

    private Long pageId;

    private String schemaJson;

    private String version;

    private String status;
}
