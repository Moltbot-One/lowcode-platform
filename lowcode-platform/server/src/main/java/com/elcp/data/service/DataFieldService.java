package com.elcp.data.service;

import com.elcp.common.BusinessException;
import com.elcp.data.dto.DataFieldDTO;
import com.elcp.data.entity.DataField;
import com.elcp.data.repository.DataFieldRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DataFieldService {

    private final DataFieldRepository dataFieldRepository;

    public List<DataFieldDTO> listByModelId(Long modelId) {
        return dataFieldRepository.findByModelIdAndDeletedFalseOrderBySortOrderAsc(modelId).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public DataFieldDTO getById(Long id) {
        DataField field = dataFieldRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "数据字段不存在"));
        return toDTO(field);
    }

    @Transactional
    public DataFieldDTO create(DataFieldDTO dto) {
        DataField field = DataField.builder()
                .modelId(dto.getModelId())
                .fieldCode(dto.getFieldCode())
                .fieldName(dto.getFieldName())
                .columnName(dto.getColumnName())
                .dataType(dto.getDataType())
                .length(dto.getLength())
                .isPk(dto.getIsPk() != null ? dto.getIsPk() : false)
                .isRequired(dto.getIsRequired() != null ? dto.getIsRequired() : false)
                .isUnique(dto.getIsUnique() != null ? dto.getIsUnique() : false)
                .isIndex(dto.getIsIndex() != null ? dto.getIsIndex() : false)
                .defaultValue(dto.getDefaultValue())
                .fieldType(dto.getFieldType())
                .fieldProps(dto.getFieldProps())
                .fieldRules(dto.getFieldRules())
                .sortOrder(dto.getSortOrder())
                .build();

        field = dataFieldRepository.save(field);
        return toDTO(field);
    }

    @Transactional
    public DataFieldDTO update(Long id, DataFieldDTO dto) {
        DataField field = dataFieldRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "数据字段不存在"));

        if (dto.getFieldCode() != null) field.setFieldCode(dto.getFieldCode());
        if (dto.getFieldName() != null) field.setFieldName(dto.getFieldName());
        if (dto.getColumnName() != null) field.setColumnName(dto.getColumnName());
        if (dto.getDataType() != null) field.setDataType(dto.getDataType());
        if (dto.getLength() != null) field.setLength(dto.getLength());
        if (dto.getIsPk() != null) field.setIsPk(dto.getIsPk());
        if (dto.getIsRequired() != null) field.setIsRequired(dto.getIsRequired());
        if (dto.getIsUnique() != null) field.setIsUnique(dto.getIsUnique());
        if (dto.getIsIndex() != null) field.setIsIndex(dto.getIsIndex());
        if (dto.getDefaultValue() != null) field.setDefaultValue(dto.getDefaultValue());
        if (dto.getFieldType() != null) field.setFieldType(dto.getFieldType());
        if (dto.getFieldProps() != null) field.setFieldProps(dto.getFieldProps());
        if (dto.getFieldRules() != null) field.setFieldRules(dto.getFieldRules());
        if (dto.getSortOrder() != null) field.setSortOrder(dto.getSortOrder());

        field = dataFieldRepository.save(field);
        return toDTO(field);
    }

    @Transactional
    public void delete(Long id) {
        if (!dataFieldRepository.existsById(id)) {
            throw new BusinessException(404, "数据字段不存在");
        }
        dataFieldRepository.deleteById(id);
    }

    private DataFieldDTO toDTO(DataField field) {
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
