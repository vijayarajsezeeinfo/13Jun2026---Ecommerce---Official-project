package com.ezeeinfo.dao.impl;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import com.ezeeinfo.dao.AddressDAO;
import com.ezeeinfo.dto.AddressDTO;
import com.ezeeinfo.dto.NamespaceDTO;
import com.ezeeinfo.dto.ResponseUserDTO;
import com.ezeeinfo.dto.enumeration.ActiveFlag;
import com.ezeeinfo.exception.AddressNotFoundException;
import com.ezeeinfo.exception.UserAndNamespaceMismatchException;
import com.ezeeinfo.response.ProcedureResponse;

import lombok.extern.slf4j.Slf4j;

@Repository
@Slf4j
public class AddressDAOImpl implements AddressDAO {

	@Autowired
	DataSource dataSource;
	@Autowired
	UserDAOImpl userDAOImpl;
	@Autowired
	NamespaceDAOImpl namespaceDAOImpl;

	@Override
	public List<AddressDTO> getAllAddresses(String namespaceCode) {

		Integer namespaceId = namespaceDAOImpl.getNamespaceId(namespaceCode);

		String sql = "SELECT code, door_no, street, place, city, state, country, pincode, user_id, namespace_id, active_flag, updated_by FROM addresses WHERE active_flag=1 AND namespace_id=? ORDER BY id";
		List<AddressDTO> addressDTOs = new ArrayList<AddressDTO>();

		try (Connection connection = dataSource.getConnection();
				PreparedStatement statement = connection.prepareStatement(sql);) {
			statement.setInt(1, namespaceId);
			try (ResultSet rs = statement.executeQuery();) {
				while (rs.next()) {

					ResponseUserDTO responseUserDTO = userDAOImpl.getUserById(rs.getInt("user_id"));
					NamespaceDTO namespaceDTO = namespaceDAOImpl.getNamespaceById(rs.getInt("namespace_id"));

					AddressDTO addressDTO = AddressDTO.builder().code(rs.getString("code"))
							.doorNo(rs.getString("door_no")).street(rs.getString("street")).place(rs.getString("place"))
							.city(rs.getString("city")).state(rs.getString("state")).country(rs.getString("country"))
							.pincode(rs.getInt("pincode")).responseUserDTO(responseUserDTO).namespaceDTO(namespaceDTO)
							.activeFlag(ActiveFlag.fromActive(rs.getInt("active_flag")))
							.updatedBy(rs.getInt("updated_by")).build();

					addressDTOs.add(addressDTO);
				}
			} catch (Exception e) {
				log.info("Exception while executing Addresses using AddressDAOImpl.getAllAddresses(). Exception: {}",
						e);
			}

		} catch (Exception e) {
			log.info("Exception while getting Addresses using AddressDAOImpl.getAllAddresses(). Exception: {}", e);
		}

		return addressDTOs;
	}

	@Override
	public AddressDTO getAddressByCode(String code) {

		String sql = "SELECT code," + " door_no," + " street," + "place," + "city," + "state," + "country," + "pincode,"
				+ "user_id," + "namespace_id," + "active_flag," + "updated_by  FROM addresses WHERE code=?";

		AddressDTO addressDTO = null;

		try (Connection connection = dataSource.getConnection();
				PreparedStatement statement = connection.prepareStatement(sql);) {

			statement.setString(1, code);

			try (ResultSet rs = statement.executeQuery();) {

				if (!rs.next()) { // if no records found
					log.info("Address with code {} is not found", code);
					throw new AddressNotFoundException("Address with code " + code + " is not found");
				}

				ResponseUserDTO responseUserDTO = userDAOImpl.getUserById(rs.getInt("user_id"));
				NamespaceDTO namespaceDTO = namespaceDAOImpl.getNamespaceById(rs.getInt("namespace_id"));

				addressDTO = AddressDTO.builder().code(rs.getString("code")).doorNo(rs.getString("door_no"))
						.street(rs.getString("street")).place(rs.getString("place")).city(rs.getString("city"))
						.state(rs.getString("state")).country(rs.getString("country")).pincode(rs.getInt("pincode"))
						.responseUserDTO(responseUserDTO).namespaceDTO(namespaceDTO)
						.activeFlag(ActiveFlag.fromActive(rs.getInt("active_flag"))).updatedBy(rs.getInt("updated_by"))
						.build();

			} catch (Exception e) {
				log.info(" Exception while retrieving Address. Exception : {}", e);
			}
		} catch (Exception e) {
			log.info("Exception while getting Address using AddressDAOImpl.getAddressByCode(). Exception : {}", e);
		}

		return addressDTO;
	}

	@Override
	public ProcedureResponse saveOrUpdate(String code, String doorNo, String street, String place, String city,
			String state, String country, Integer pincode, String userCode, String namespaceCode, Integer activeFlag,
			Integer updatedBy) {

		// =====Before Update, Delete, Reactivate --> check if address is Exists already
		boolean ud = code != null && !code.trim().isEmpty() && !"NULL".equalsIgnoreCase(code.trim());

		if (ud) {
			getAddressByCode(code);
		}
		// =====Before Update, Delete, Reactivate --> check if address is Exists already

		// ======Before Insert--> users is in given namespace=================
		boolean isInsert = code == null || code.trim().isEmpty() || "NULL".equalsIgnoreCase(code.trim());

		if (isInsert) {
			if (activeFlag != 1) {
				log.info("Give active flag as 1 for new Namespace");
				throw new IllegalArgumentException("Give active flag as 1 for new Namespace");
			}
		}
		if (!userDAOImpl.isUserExistsInSpecifiedNamespace(userCode, namespaceCode)) {
			log.info("User {} is not found in namespace {}.", userCode, namespaceCode);
			throw new UserAndNamespaceMismatchException(
					"User " + userCode + " is not found in namespace " + namespaceCode);
		}

		// ======Before Insert--> users is in given namespace=================

		String sql = "{CALL EZEE_SP_ADDRESS_IUD(?,?,?,?,?,?,?,?,?,?,?,?,?,?)}";
		ProcedureResponse procedureResponse = null;

		try (Connection connection = dataSource.getConnection(); CallableStatement stmt = connection.prepareCall(sql)) {
			stmt.setString(1, code);
			stmt.setString(2, doorNo);
			stmt.setString(3, street);
			stmt.setString(4, place);
			stmt.setString(5, city);
			stmt.setString(6, state);
			stmt.setString(7, country);
			stmt.setInt(8, pincode);
			stmt.setString(9, userCode);
			stmt.setString(10, namespaceCode);
			stmt.setInt(11, activeFlag);
			stmt.setInt(12, updatedBy);
			stmt.setInt(13, 0);

			stmt.registerOutParameter(1, Types.VARCHAR);
			stmt.registerOutParameter(14, Types.INTEGER);

			log.info("Executing  EZEE_SP_ADDRESS_IUD to do changes");

			stmt.execute();
			log.info("EZEE_SP_ADDRESS_IUD Successfully executed");

			procedureResponse = ProcedureResponse.builder().pcrCode(stmt.getString(1)).pitRowCount(stmt.getInt(14))
					.build();

		} catch (Exception e) {
			log.info("Failed to execute EZEE_SP_ADDRESS_IUD", e);
		}

		return procedureResponse;
	}
	


}
