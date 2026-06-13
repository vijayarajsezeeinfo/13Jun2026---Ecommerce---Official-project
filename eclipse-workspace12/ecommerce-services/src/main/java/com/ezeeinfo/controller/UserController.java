package com.ezeeinfo.controller;

import java.sql.SQLException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import com.ezeeinfo.controller.io.RequestUserIO;
import com.ezeeinfo.controller.io.ResponseUserIO;
import com.ezeeinfo.response.ProcedureResponse;
import com.ezeeinfo.service.UserService;

@RestController
@RequestMapping("/user")
public class UserController {

	@Autowired
	UserService userService;

	@RequestMapping(value = "/all/{namespaceCode}", method = RequestMethod.GET)
	public List<ResponseUserIO> getAllUsers(@PathVariable("namespaceCode") String namespaceCode) {
		return userService.getAllUsers(namespaceCode);
	}

	@RequestMapping(value = "/code/{code}", method = RequestMethod.GET)
	public ResponseUserIO getUserByCode(@PathVariable("code") String code) {
		return userService.getUserByCode(code);
	}

	@RequestMapping(value = "/", method = RequestMethod.POST)
	public ResponseEntity<String> saveOrUpdate(@RequestBody RequestUserIO userIo)
	        throws SQLException {

	    ProcedureResponse response = userService.saveOrUpdate(userIo);

	    String code = response.getPcrCode();
	    Integer rowCount = response.getPitRowCount();

	    return ResponseEntity.status(HttpStatus.OK)
	            .body("User Code : " + code + ". " + rowCount + " row(s) affected");
	}
}
