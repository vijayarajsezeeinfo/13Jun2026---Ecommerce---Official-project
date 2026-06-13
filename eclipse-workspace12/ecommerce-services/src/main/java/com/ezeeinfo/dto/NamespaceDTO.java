package com.ezeeinfo.dto;


import java.io.Serializable;

import com.ezeeinfo.dto.enumeration.ActiveFlag;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NamespaceDTO implements Serializable {
//  private Integer id;
	private String code;
	private String name;
	private ActiveFlag activeFlag;
	private Integer updatedBy;
}
