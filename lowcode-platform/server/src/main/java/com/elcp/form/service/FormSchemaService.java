package com.elcp.form.service;

import com.elcp.common.BusinessException;
import com.elcp.common.PageResult;
import com.elcp.form.dto.FormSchemaDTO;
import com.elcp.form.entity.FormSchema;
import com.elcp.form.repository.FormSchemaRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class FormSchemaService {

    private final FormSchemaRepository formSchemaRepository;
    private final ObjectMapper objectMapper;

    public PageResult<FormSchemaDTO> list(String keyword, String status, Long appId, int page, int size) {
        Page<FormSchema> schemaPage = formSchemaRepository.search(keyword, status, appId,
                PageRequest.of(page - 1, size, Sort.by(Sort.Direction.DESC, "createTime")));

        List<FormSchemaDTO> list = schemaPage.getContent().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());

        return PageResult.of(list, schemaPage.getTotalElements(), page, size);
    }

    public FormSchemaDTO getById(Long id) {
        FormSchema schema = formSchemaRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "表单不存在"));
        return toDTO(schema);
    }

    @Transactional
    public FormSchemaDTO create(FormSchemaDTO dto) {
        if (formSchemaRepository.existsByFormCodeAndDeletedFalse(dto.getFormCode())) {
            throw new BusinessException(400, "表单编码已存在");
        }

        validateSchemaJson(dto.getSchemaJson());

        FormSchema schema = FormSchema.builder()
                .formCode(dto.getFormCode())
                .formName(dto.getFormName())
                .formType(dto.getFormType())
                .appId(dto.getAppId())
                .pageId(dto.getPageId())
                .schemaJson(dto.getSchemaJson())
                .version(dto.getVersion() != null ? dto.getVersion() : "1.0.0")
                .status(dto.getStatus() != null ? dto.getStatus() : "draft")
                .build();

        schema = formSchemaRepository.save(schema);
        return toDTO(schema);
    }

    @Transactional
    public FormSchemaDTO update(Long id, FormSchemaDTO dto) {
        FormSchema schema = formSchemaRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "表单不存在"));

        if (dto.getFormName() != null) schema.setFormName(dto.getFormName());
        if (dto.getFormType() != null) schema.setFormType(dto.getFormType());
        if (dto.getAppId() != null) schema.setAppId(dto.getAppId());
        if (dto.getPageId() != null) schema.setPageId(dto.getPageId());
        if (dto.getSchemaJson() != null) {
            validateSchemaJson(dto.getSchemaJson());
            schema.setSchemaJson(dto.getSchemaJson());
        }
        if (dto.getVersion() != null) schema.setVersion(dto.getVersion());
        if (dto.getStatus() != null) schema.setStatus(dto.getStatus());

        schema = formSchemaRepository.save(schema);
        return toDTO(schema);
    }

    @Transactional
    public void delete(Long id) {
        if (!formSchemaRepository.existsById(id)) {
            throw new BusinessException(404, "表单不存在");
        }
        formSchemaRepository.deleteById(id);
    }

    private void validateSchemaJson(String schemaJson) {
        if (schemaJson == null || schemaJson.isBlank()) {
            return;
        }
        try {
            objectMapper.readTree(schemaJson);
        } catch (Exception e) {
            throw new BusinessException(400, "表单Schema JSON格式无效: " + e.getMessage());
        }
    }

    private FormSchemaDTO toDTO(FormSchema schema) {
        return FormSchemaDTO.builder()
                .id(schema.getId())
                .formCode(schema.getFormCode())
                .formName(schema.getFormName())
                .formType(schema.getFormType())
                .appId(schema.getAppId())
                .pageId(schema.getPageId())
                .schemaJson(schema.getSchemaJson())
                .version(schema.getVersion())
                .status(schema.getStatus())
                .build();
    }
}
