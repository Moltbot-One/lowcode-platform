package com.elcp.system.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {

    private Long id;

    @NotBlank(message = "用户名不能为空")
    private String username;

    private String password;

    private String nickname;

    private String realName;

    private String email;

    private String phone;

    private String avatar;

    private String gender;

    private Boolean status;

    private String userType;

    private Long deptId;

    private Long tenantId;

    private List<Long> roleIds;

    private List<String> permissions;

    private List<MenuDTO> menus;
}
