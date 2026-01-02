package com.devops.jobms.job.external;


public class Review {

	private Long id;
	private String title;
	private String description;
	private double rating;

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

}