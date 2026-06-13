package com.ezeeinfo.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.ezeeinfo.controller.io.AddressIO;
import com.ezeeinfo.controller.io.ResponseUserIO;
import com.ezeeinfo.dao.impl.AddressDAOImpl;
import com.ezeeinfo.dto.AddressDTO;
import com.ezeeinfo.dto.NamespaceDTO;
import com.ezeeinfo.dto.ResponseUserDTO;
import com.ezeeinfo.response.ProcedureResponse;

@Service
public class AddressService {

	@Autowired
	AddressDAOImpl addressDAOImpl;

	@Autowired
	NamespaceService namespaceService;

	public AddressDTO addressIOToDTO(AddressIO addressIO) {

		ResponseUserDTO userDTO = ResponseUserDTO.builder().code(addressIO.getUserIO().getCode())
				.username(addressIO.getUserIO().getUsername()).email(addressIO.getUserIO().getEmail())
				.mobile(addressIO.getUserIO().getMobile()).role(addressIO.getUserIO().getRole())
				.namespace(addressIO.getUserIO().getNamespace()).activeFlag(addressIO.getUserIO().getActiveFlag())
				.updatedBy(addressIO.getUserIO().getUpdatedBy()).build();

		NamespaceDTO namespaceDTO = NamespaceDTO.builder().code(addressIO.getNamespaceIO().getCode())
				.name(addressIO.getNamespaceIO().getName()).activeFlag(addressIO.getNamespaceIO().getActiveFlag())
				.updatedBy(addressIO.getNamespaceIO().getUpdatedBy()).build();

		return AddressDTO.builder().code(addressIO.getCode()).doorNo(addressIO.getDoorNo())
				.street(addressIO.getStreet()).place(addressIO.getPlace()).city(addressIO.getCity())
				.state(addressIO.getState()).country(addressIO.getCountry()).pincode(addressIO.getPincode())
				.responseUserDTO(userDTO).namespaceDTO(namespaceDTO).activeFlag(addressIO.getActiveFlag())
				.updatedBy(addressIO.getUpdatedBy()).build();
	}

	public AddressIO addressDTOToIo(AddressDTO dto) {

		ResponseUserIO responseUserIo = ResponseUserIO.builder().code(dto.getResponseUserDTO().getCode())
				.username(dto.getResponseUserDTO().getUsername()).email(dto.getResponseUserDTO().getEmail())
				.mobile(dto.getResponseUserDTO().getMobile()).role(dto.getResponseUserDTO().getRole())
				.namespace(dto.getResponseUserDTO().getNamespace()).activeFlag(dto.getResponseUserDTO().getActiveFlag())
				.updatedBy(dto.getResponseUserDTO().getUpdatedBy()).build();

		return AddressIO.builder().code(dto.getCode()).doorNo(dto.getDoorNo()).street(dto.getStreet())
				.place(dto.getPlace()).city(dto.getCity()).state(dto.getState()).country(dto.getCountry())
				.pincode(dto.getPincode()).userIO(responseUserIo)
				.namespaceIO(namespaceService.namespaceDTOToIO(dto.getNamespaceDTO())).activeFlag(dto.getActiveFlag())
				.updatedBy(dto.getUpdatedBy()).build();
	}

	public List<AddressIO> getAllAddresses(String namespaceCode) {
		return addressDAOImpl.getAllAddresses(namespaceCode).stream().map(dto -> addressDTOToIo(dto)).toList();
	}

	public AddressIO getAddressByCode(String code) {
		return addressDTOToIo(addressDAOImpl.getAddressByCode(code));
	}

	public ProcedureResponse saveOrUpdate(AddressDTO addressDTO) {

		return addressDAOImpl.saveOrUpdate(addressDTO.getCode(), addressDTO.getDoorNo(), addressDTO.getStreet(),
				addressDTO.getPlace(), addressDTO.getCity(), addressDTO.getState(), addressDTO.getCountry(),
				addressDTO.getPincode(), addressDTO.getResponseUserDTO().getCode(), addressDTO.getNamespaceDTO().getCode(),
				addressDTO.getActiveFlag().getValue(), addressDTO.getUpdatedBy());
	}
}
