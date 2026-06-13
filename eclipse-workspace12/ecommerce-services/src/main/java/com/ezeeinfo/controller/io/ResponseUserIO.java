package com.ezeeinfo.controller.io;

import com.ezeeinfo.dto.NamespaceDTO;
import com.ezeeinfo.dto.enumeration.ActiveFlag;
import com.ezeeinfo.dto.enumeration.Role;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResponseUserIO {

	private String code;
	private String username;
	private String email;
	private String mobile;
	private Role role;
	private NamespaceDTO namespace;
	private ActiveFlag activeFlag;
	private Integer updatedBy;
}
