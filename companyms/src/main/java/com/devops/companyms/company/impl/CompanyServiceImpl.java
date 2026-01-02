package com.devops.companyms.company.impl;

import com.devops.companyms.company.*;
import com.devops.companyms.company.dto.ReviewMessage;
import com.devops.companyms.company.clients.ReviewClient;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;

import java.lang.RuntimeException;

import java.util.List;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Optional;



@Service
public class CompanyServiceImpl implements CompanyService{

	private CompanyRepository companyRepository;
	private ReviewClient reviewClient;


	public CompanyServiceImpl(CompanyRepository companyRepository,
								ReviewClient reviewClient) {
		this.companyRepository = companyRepository;
		this.reviewClient = reviewClient;
	}


	public List<Company> getAllCompanies() {
		return companyRepository.findAll();
	}

	public void createCompany(Company company) {
		companyRepository.save(company);
	}

	/////////////
	public void updateCompanyRating(ReviewMessage reviewMessage) {
		System.out.println(reviewMessage.getDescription());
		Company company = companyRepository.findById(reviewMessage.getCompanyId())
					.orElseThrow(() -> new RuntimeException("Company not found: " 
						+ reviewMessage.getCompanyId()));

		double averageRating = reviewClient.getAverageRatingForCompany(reviewMessage.getCompanyId());
		company.setRating(averageRating);
		companyRepository.save(company);
	}

	public boolean updateCompany(Long id, Company updatedCompany) {
		Optional<Company> companyOptional = companyRepository.findById(id);
		if (companyOptional.isPresent()) {
			Company company = companyOptional.get();
			company.setName(updatedCompany.getName());
			company.setDescription(updatedCompany.getDescription());
			companyRepository.save(company);
			return true;
		}
		return false;
	}

	public boolean deleteCompanyById(Long id) {

		if (companyRepository.existsById(id)){
			companyRepository.deleteById(id);
			return true;
		} else {
			return false;
		}

	}

	public Company getCompanyById(Long id) {
		return companyRepository.findById(id).orElse(null);
	}

}