package com.elcp.data.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DataModelDTO {

    private Long id;

    @NotBlank(message = "模型编码不能为空")
    private String modelCode;

    @NotBlank(message = "模型名称不能为空")
    private String modelName;

    private String modelType;

    @NotBlank(message = "表名不能为空")
    private String tableName;

    private Long sourceId;

    private Long appId;

    private Boolean isTree;

    private String status;

    private LocalDateTime publishTime;

    private List<DataFieldDTO> fields;
}
