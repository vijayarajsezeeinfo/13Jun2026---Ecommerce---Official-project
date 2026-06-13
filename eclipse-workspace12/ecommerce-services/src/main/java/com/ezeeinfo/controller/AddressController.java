package com.ezeeinfo.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.ezeeinfo.controller.io.AddressIO;
import com.ezeeinfo.response.ProcedureResponse;
import com.ezeeinfo.service.AddressService;

@RestController
@RequestMapping("/address")
public class AddressController {
	@Autowired
	AddressService addressService;

	@RequestMapping(value = "/all/{namespaceCode}", method = RequestMethod.GET)
	public List<AddressIO> getAllAddresses(@PathVariable("namespaceCode")  String namespaceCode) {
		return addressService.getAllAddresses(namespaceCode);
	}

	@RequestMapping(value = "/code/{code}", method = RequestMethod.GET)
	public AddressIO getAddressByCode(@PathVariable("code") String code) {
		return addressService.getAddressByCode(code);
	}

	@RequestMapping(value="/", method = RequestMethod.POST)
	public ResponseEntity<String> saveOrUpdate(@RequestBody AddressIO addressIO) {
		
        		
		
		ProcedureResponse response = addressService.saveOrUpdate(addressService.addressIOToDTO(addressIO));
		return ResponseEntity.status(HttpStatus.OK).body(
				"Address Code : " + response.getPcrCode() + ". " + response.getPitRowCount() + " row(s) affected");
	}

}
