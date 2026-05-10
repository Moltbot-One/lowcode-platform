package com.elcp.data.service;

import com.elcp.common.BusinessException;
import com.elcp.common.PageResult;
import com.elcp.data.dto.DataFieldDTO;
import com.elcp.data.dto.DataModelDTO;
import com.elcp.data.entity.DataField;
import com.elcp.data.entity.DataModel;
import com.elcp.data.repository.DataFieldRepository;
import com.elcp.data.repository.DataModelRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DataModelService {

    private final DataModelRepository dataModelRepository;
    private final DataFieldRepository dataFieldRepository;

    public PageResult<DataModelDTO> list(String keyword, String status, Long appId, int page, int size) {
        Page<DataModel> modelPage = dataModelRepository.search(keyword, status, appId,
                PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createTime")));

        List<DataModelDTO> list = modelPage.getContent().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());

        return PageResult.of(list, modelPage.getTotalElements(), page, size);
    }

    public DataModelDTO getById(Long id) {
        DataModel model = dataModelRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "数据模型不存在"));
        DataModelDTO dto = toDTO(model);
        dto.setFields(dataFieldRepository.findByModelIdAndDeletedFalseOrderBySortOrderAsc(id).stream()
                .map(this::toFieldDTO)
                .collect(Collectors.toList()));
        return dto;
    }

    @Transactional
    public DataModelDTO create(DataModelDTO dto) {
        if (dataModelRepository.existsByModelCodeAndDeletedFalse(dto.getModelCode())) {
            throw new BusinessException(400, "模型编码已存在");
        }

        DataModel model = DataModel.builder()
                .modelCode(dto.getModelCode())
                .modelName(dto.getModelName())
                .modelType(dto.getModelType())
                .tableName(dto.getTableName())
                .sourceId(dto.getSourceId())
                .appId(dto.getAppId())
                .isTree(dto.getIsTree() != null ? dto.getIsTree() : false)
                .status(dto.getStatus() != null ? dto.getStatus() : "draft")
                .build();

        model = dataModelRepository.save(model);
        return toDTO(model);
    }

    @Transactional
    public DataModelDTO update(Long id, DataModelDTO dto) {
        DataModel model = dataModelRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "数据模型不存在"));

        if (dto.getModelName() != null) model.setModelName(dto.getModelName());
        if (dto.getModelType() != null) model.setModelType(dto.getModelType());
        if (dto.getTableName() != null) model.setTableName(dto.getTableName());
        if (dto.getSourceId() != null) model.setSourceId(dto.getSourceId());
        if (dto.getAppId() != null) model.setAppId(dto.getAppId());
        if (dto.getIsTree() != null) model.setIsTree(dto.getIsTree());
        if (dto.getStatus() != null) model.setStatus(dto.getStatus());

        model = dataModelRepository.save(model);
        return toDTO(model);
    }

    @Transactional
    public void delete(Long id) {
        if (!dataModelRepository.existsById(id)) {
            throw new BusinessException(404, "数据模型不存在");
        }
        dataModelRepository.deleteById(id);
        dataFieldRepository.deleteByModelId(id);
    }

    @Transactional
    public DataModelDTO publish(Long id) {
        DataModel model = dataModelRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "数据模型不存在"));

        List<DataField> fields = dataFieldRepository.findByModelIdAndDeletedFalseOrderBySortOrderAsc(id);
        String ddl = generateDDL(model, fields);
        log.info("Generated DDL for model {}: {}", model.getModelCode(), ddl);

        model.setStatus("published");
        model.setPublishTime(LocalDateTime.now());
        model = dataModelRepository.save(model);

        return toDTO(model);
    }

    private String generateDDL(DataModel model, List<DataField> fields) {
        StringBuilder ddl = new StringBuilder();
        ddl.append("CREATE TABLE IF NOT EXISTS ").append(model.getTableName()).append(" (\n");

        List<String> columnDefs = fields.stream()
                .map(field -> {
                    StringBuilder col = new StringBuilder();
                    col.append("  ").append(field.getColumnName()).append(" ");
                    col.append(mapDataType(field.getDataType(), field.getLength()));
                    if (Boolean.TRUE.equals(field.getIsRequired())) {
                        col.append(" NOT NULL");
                    }
                    if (field.getDefaultValue() != null && !field.getDefaultValue().isBlank()) {
                        col.append(" DEFAULT '").append(field.getDefaultValue()).append("'");
                    }
                    return col.toString();
                })
                .collect(Collectors.toList());

        fields.stream()
                .filter(f -> Boolean.TRUE.equals(f.getIsPk()))
                .findFirst()
                .ifPresent(pk -> columnDefs.add("  PRIMARY KEY (" + pk.getColumnName() + ")"));

        ddl.append(String.join(",\n", columnDefs));
        ddl.append("\n)");
        return ddl.toString();
    }

    private String mapDataType(String dataType, Integer length) {
        return switch (dataType.toLowerCase()) {
            case "string", "varchar" -> "VARCHAR(" + (length != null ? length : 255) + ")";
            case "text" -> "TEXT";
            case "integer", "int" -> "INTEGER";
            case "long", "bigint" -> "BIGINT";
            case "decimal" -> "DECIMAL(" + (length != null ? length : 10) + ",2)";
            case "boolean" -> "BOOLEAN";
            case "date" -> "DATE";
            case "datetime", "timestamp" -> "TIMESTAMP";
            case "float" -> "FLOAT";
            case "double" -> "DOUBLE";
            default -> "VARCHAR(255)";
        };
    }

    private DataModelDTO toDTO(DataModel model) {
        return DataModelDTO.builder()
                .id(model.getId())
                .modelCode(model.getModelCode())
                .modelName(model.getModelName())
                .modelType(model.getModelType())
                .tableName(model.getTableName())
                .sourceId(model.getSourceId())
                .appId(model.getAppId())
                .isTree(model.getIsTree())
                .status(model.getStatus())
                .publishTime(model.getPublishTime())
                .build();
    }

    private DataFieldDTO toFieldDTO(DataField field) {
        return DataFieldDTO.builder()
                .id(field.getId())
                .modelId(field.getModelId())
                .fieldCode(field.getFieldCode())
                .fieldName(field.getFieldName())
                .columnName(field.getColumnName())
                .dataType(field.getDataType())
                .length(field.getLength())
                .isPk(field.getIsPk())
                .isRequired(field.getIsRequired())
                .isUnique(field.getIsUnique())
                .isIndex(field.getIsIndex())
                .defaultValue(field.getDefaultValue())
                .fieldType(field.getFieldType())
                .fieldProps(field.getFieldProps())
                .fieldRules(field.getFieldRules())
                .sortOrder(field.getSortOrder())
                .build();
    }
}
