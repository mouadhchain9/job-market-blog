package com.devops.companyms.company;

import com.devops.companyms.company.dto.ReviewMessage;

import java.util.List;

public interface CompanyService {

	List<Company> getAllCompanies();
	void createCompany(Company company);
	boolean updateCompany(Long id, Company updateCompany);
	boolean deleteCompanyById(Long id);
	Company getCompanyById(Long id);
	void updateCompanyRating(ReviewMessage reviewMessage);


}