package com.devops.jobms.job.dto;

import com.devops.jobms.job.Job;
import com.devops.jobms.job.external.Company;
import com.devops.jobms.job.external.Review;

import java.util.List;

public class JobDTO {
	private Long id;
	private String title;
	private String description;
	private String minSalary;
	private String maxSalary;
	private String location;
	private Company company;
	private List<Review> reviews;


	public Long getId() {
		return this.id;
	}

	public String getTitle() {
		return this.title;
	}

	public String getDescription() {
		return this.description;
	}

	public String getMinSalary() {
		return this.minSalary;
	}

	public String getMaxSalary() {
		return this.maxSalary;
	}

	public String getLocation() {
		return this.location;
	}

	public Company getCompany() {
		return this.company;
	}

	public List<Review> getReview() {
		return this.reviews;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public void setMinSalary(String minSalary) {
		this.minSalary = minSalary;
	}

	public void setMaxSalary(String maxSalary) {
		this.maxSalary = maxSalary;
	}

	public void setLocation(String location) {
		this.location = location;
	}

	public void setCompany(Company company) {
		this.company = company;
	}

	public void setReview(List<Review> reviews) {
		this.reviews = reviews;
	}
}