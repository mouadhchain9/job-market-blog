package com.devops.reviewms.review;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.GenerationType;

import com.fasterxml.jackson.annotation.JsonIgnore;


@Entity
public class Review {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String title;
	private String description;
	private double rating;
	private Long companyId;


	public Review() {}

	public Long getId() {
		return this.id;
	}

	public String getTitle() {
		return this.title;
	}

	public String getDescription() {
		return this.description;
	}

	public double getRating() {
		return this.rating;
	}

	public Long getCompanyId() {
		return this.companyId;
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

	public void setRating(double rating) {
		this.rating = rating;
	}

	public void setCompanyId(Long companyId) {
		this.companyId = companyId;
	}

}