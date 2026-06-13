package com.ezeeinfo.controller.io;

import com.ezeeinfo.dto.enumeration.ActiveFlag;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AddressIO {

	private String code;
	private String doorNo;
	private String street;
	private String place;
	private String city;
	private String state;
	private String country;
	private Integer pincode;
	private ResponseUserIO userIO;
	private NamespaceIO namespaceIO;
	private ActiveFlag activeFlag;
	private Integer updatedBy;
	
}
