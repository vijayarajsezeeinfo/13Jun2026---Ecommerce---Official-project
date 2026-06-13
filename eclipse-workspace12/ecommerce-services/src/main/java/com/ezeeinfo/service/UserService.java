package com.ezeeinfo.service;

import java.sql.SQLException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import com.ezeeinfo.controller.io.RequestUserIO;
import com.ezeeinfo.controller.io.ResponseUserIO;
import com.ezeeinfo.dao.impl.UserDAOImpl;
import com.ezeeinfo.dto.RequestUserDTO;
import com.ezeeinfo.dto.ResponseUserDTO;
import com.ezeeinfo.response.ProcedureResponse;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class UserService {

	@Autowired
	UserDAOImpl userDao;

	public RequestUserDTO userIOToDTO(RequestUserIO io) {

		return RequestUserDTO.builder().code(io.getCode()).username(io.getUsername()).password(io.getPassword())
				.email(io.getEmail()).mobile(io.getMobile()).role(io.getRole())
				.namespace(io.getNamespace() == null ? null
						: com.ezeeinfo.dto.NamespaceDTO.builder().code(io.getNamespace().getCode())
								.name(io.getNamespace().getName()).activeFlag(io.getNamespace().getActiveFlag())
								.updatedBy(io.getNamespace().getUpdatedBy()).build())
				.activeFlag(io.getActiveFlag()).updatedBy(io.getUpdatedBy()).build();
	}

	public ResponseUserIO userDTOToIO(ResponseUserDTO dto) {
		return ResponseUserIO.builder().code(dto.getCode()).username(dto.getUsername()).email(dto.getEmail())
				.mobile(dto.getMobile()).role(dto.getRole()).namespace(dto.getNamespace())
				.activeFlag(dto.getActiveFlag()).updatedBy(dto.getUpdatedBy()).build();
	}

	@Cacheable(value = "users", cacheManager = "ehCacheManager")
	public List<ResponseUserIO> getAllUsers(String namespaceCode) {
		log.info("Reached UserService.getAllUsers() and Hitting DB to retrieve all users");
		return userDao.getAllUsers(namespaceCode).stream().map(dto -> userDTOToIO(dto)).toList();
	}

	@Cacheable(value = "user", key = "#code", cacheManager = "ehCacheManager")
	public ResponseUserIO getUserByCode(String code) {
		log.info("Reached UserService.getUserByCode() and Hitting DB to retrieve user {}", code);
		return userDTOToIO(userDao.getUserByCode(code));
	}

//	@Caching(evict = { @CacheEvict(value = "user", allEntries = true, cacheManager = "ehCacheManager"),
//			@CacheEvict(value = "users", allEntries = true, cacheManager = "ehCacheManager") })
//	public ProcedureResponse saveOrUpdate(RequestUserDTO requestUserDTO) throws SQLException {
//		log.info("Reached UserService.saveOrUpdate() and Hitting DB to do modification");
//		return userDao.saveOrUpdate(requestUserDTO.getCode(), requestUserDTO.getUsername(), requestUserDTO.getPassword(),
//				requestUserDTO.getEmail(), requestUserDTO.getMobile(), requestUserDTO.getRole().getValue(),
//				requestUserDTO.getNamespace(), requestUserDTO.getActiveFlag().getValue(), requestUserDTO.getUpdatedBy());
//	}

	@Caching(evict = { @CacheEvict(value = "user", allEntries = true, cacheManager = "ehCacheManager"),
			@CacheEvict(value = "users", allEntries = true, cacheManager = "ehCacheManager") })
	public ProcedureResponse saveOrUpdate(RequestUserIO requestUserIO) throws SQLException {

		log.info("Reached UserService.saveOrUpdate() and Hitting DB to do modification");

		RequestUserDTO dto = userIOToDTO(requestUserIO);

		return userDao.saveOrUpdate(dto);
	}
}
