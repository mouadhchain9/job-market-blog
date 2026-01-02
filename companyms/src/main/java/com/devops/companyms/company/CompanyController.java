package com.devops.companyms.company;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;


import java.util.List;
import java.util.ArrayList;
import java.lang.Exception;

@RestController
@RequestMapping("/companies")
public class CompanyController {


	private CompanyService companySerivce;

	public CompanyController(CompanyService companySerivce) {
		this.companySerivce = companySerivce;
	}

	@GetMapping
	public ResponseEntity<List<Company>> getAllCompanies() {
		return new ResponseEntity<>(companySerivce.getAllCompanies(),
									HttpStatus.OK);
	}

	@PostMapping
	public ResponseEntity<String> createCompany(@RequestBody Company company) {
		companySerivce.createCompany(company);
		return new ResponseEntity<>("Company added successfully!!",
									HttpStatus.OK);
	}

	@PutMapping("/{id}")
	public ResponseEntity<String> updateCompany(@RequestBody Company updatedCompany,
												@PathVariable Long id) {
		
		companySerivce.updateCompany(id, updatedCompany);
		return new ResponseEntity<>("company updated Successfully",
									HttpStatus.OK);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<String> deleteCompany(@PathVariable Long id) {
		boolean isDeleted = companySerivce.deleteCompanyById(id);
		if (isDeleted) {
			return new ResponseEntity<>("Company was deleted Successfully!!",
										HttpStatus.OK);
		} else {
			return new ResponseEntity<>("Company Not Found",
										HttpStatus.NOT_FOUND);
		}
	}

	@GetMapping("/{id}")
	public ResponseEntity<Company> getCompany(@PathVariable Long id) {
		Company company = companySerivce.getCompanyById(id);
		if (company !=null) {
			return new ResponseEntity<>(company,
										HttpStatus.OK);
		} else {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
	}

}