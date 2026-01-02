package com.devops.jobms.job.mapper;

import com.devops.jobms.job.dto.JobDTO;
import com.devops.jobms.job.external.Company;
import com.devops.jobms.job.external.Review;
import com.devops.jobms.job.Job;

import java.util.List;

public class JobMapper {

	public static JobDTO mapToJobDTO(Job job,
									 Company company,
									 List<Review> reviews) {
		JobDTO jobDTO = new JobDTO();
		jobDTO.setId(job.getId());
		jobDTO.setTitle(job.getTitle());
		jobDTO.setDescription(job.getDescription());
		jobDTO.setMinSalary(job.getMinSalary());
		jobDTO.setMaxSalary(job.getMaxSalary());
		jobDTO.setLocation(job.getLocation());
		jobDTO.setCompany(company);
		jobDTO.setReview(reviews);

		return jobDTO;
	}
}