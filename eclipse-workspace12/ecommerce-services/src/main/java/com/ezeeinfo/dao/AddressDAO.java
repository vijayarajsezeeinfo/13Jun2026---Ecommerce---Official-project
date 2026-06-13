package com.ezeeinfo.dao;

import java.util.List;

import com.ezeeinfo.dto.AddressDTO;
import com.ezeeinfo.response.ProcedureResponse;

public interface AddressDAO {

	List<AddressDTO> getAllAddresses(String namespaceCode);

	AddressDTO getAddressByCode(String code);

	ProcedureResponse saveOrUpdate(String code, String doorNo, String street, String place, String city, String state,
			String country, Integer pincode, String userCode, String namespaceCode, Integer activeFlag,
			Integer updatedBy);
}
