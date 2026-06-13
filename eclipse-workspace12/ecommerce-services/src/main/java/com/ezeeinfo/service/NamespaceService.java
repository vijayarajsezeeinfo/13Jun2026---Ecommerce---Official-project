package com.ezeeinfo.service;

import java.sql.SQLException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;

import com.ezeeinfo.controller.io.NamespaceIO;
import com.ezeeinfo.dao.impl.NamespaceDAOImpl;
import com.ezeeinfo.dto.NamespaceDTO;
import com.ezeeinfo.response.ProcedureResponse;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class NamespaceService {

	@Autowired
	NamespaceDAOImpl namespaceDao;
	
	public NamespaceIO namespaceDTOToIO(NamespaceDTO dto) {
		return NamespaceIO.builder()
				.code(dto.getCode())
				.name(dto.getName())
				.activeFlag(dto.getActiveFlag())
				.updatedBy(dto.getUpdatedBy())
				.build();
	}

	@Cacheable(value = "namespaces",cacheManager = "redisCacheManager")
	public List<NamespaceIO> getAllNamespaces() {
		log.info("Reached NamespaceService.getAllNamespaces() and Hitting DB to retrieve all namespaces");
		return namespaceDao.getAllNamespaces().stream().map(dto->namespaceDTOToIO(dto)).toList();
	}

	@Cacheable(value = "namespace", key = "#code",cacheManager = "redisCacheManager")
	public NamespaceIO getNamespaceByCode(String code) {
		log.info("Reached NamespaceService.getNamespaceByCode() and Hitting DB to retrieve namespace {}", code);
		return namespaceDTOToIO(namespaceDao.getNamespaceByCode(code)) ;
	}

	@Caching(evict = { @CacheEvict(value = "namespace", allEntries = true, cacheManager = "redisCacheManager"),
			@CacheEvict(value = "namespaces", allEntries = true, cacheManager = "redisCacheManager") })
	public ProcedureResponse saveOrUpdate(NamespaceDTO namespaceDto) throws SQLException {
		log.info("Reached NamespaceService.saveOrUpdate() and Hitting DB to do modification");
		return namespaceDao.saveOrUpdate(namespaceDto.getCode(), namespaceDto.getName(),
				namespaceDto.getActiveFlag().getValue(), namespaceDto.getUpdatedBy());
	}
}
