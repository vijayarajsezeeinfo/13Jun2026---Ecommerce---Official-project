package com.ezeeinfo.controller.io;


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
public class NamespaceIO implements Serializable{
 
	//private Integer id;
	private String code;
	private String name;
	private ActiveFlag activeFlag;
	private Integer updatedBy;
}
