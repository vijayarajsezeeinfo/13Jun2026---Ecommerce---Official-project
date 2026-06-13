package com.ezeeinfo.dao;

import java.util.List;

import com.ezeeinfo.dto.RequestUserDTO;
import com.ezeeinfo.dto.ResponseUserDTO;
import com.ezeeinfo.response.ProcedureResponse;

public interface UserDAO {

	List<ResponseUserDTO> getAllUsers(String namespaceCode);

	ResponseUserDTO getUserByCode(String code);
	
	ResponseUserDTO getUserById(Integer id);

//	ProcedureResponse saveOrUpdate(
//			String code,
//			String username,
//			String password,
//			String email,
//			String mobile,
//			Integer role,
//			NamespaceIO namespace,
//			Integer activeFlag,
//			Integer updatedBy);
//	
	
	ProcedureResponse saveOrUpdate(RequestUserDTO dto);
	boolean isUserExistsInSpecifiedNamespace(String userCode, String namespaceCode);
	
	boolean isEmailExists(String email);
	
	boolean isMobileExists(String mobile);
}