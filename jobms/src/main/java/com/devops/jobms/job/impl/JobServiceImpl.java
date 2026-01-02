package com.devops.jobms.job.impl;

import com.devops.jobms.job.JobService;
import com.devops.jobms.job.Job;
import com.devops.jobms.job.JobRepository;
import com.devops.jobms.job.external.Company;
import com.devops.jobms.job.external.Review;
import com.devops.jobms.job.dto.JobDTO;
import com.devops.jobms.job.mapper.JobMapper;
import com.devops.jobms.job.clients.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.client.RestTemplate;
import org.springframework.stereotype.Service;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpMethod;
import org.springframework.core.ParameterizedTypeReference;


import java.util.List;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Optional;
import java.util.stream.Collectors;


@Service
public class JobServiceImpl implements JobService {

	JobRepository jobRepository;

	@Autowired
	RestTemplate restTemplate;

	private CompanyClient companyClient;
	private ReviewClient reviewClient;


	public JobServiceImpl(JobRepository jobRepository,
						  CompanyClient companyClient,
						  ReviewClient reviewClient) {

		this.jobRepository = jobRepository; 
		this.companyClient = companyClient;
		this.reviewClient  = reviewClient;
	}

	public List<JobDTO> findAll() {

		List<Job> jobs = jobRepository.findAll();
		List<JobDTO> jobDTO = new ArrayList<>();

		return jobs.stream().map(this::convertToDTO)
					.collect(Collectors.toList());
	}

	public JobDTO convertToDTO(Job job) {

		// Company company = restTemplate.getForObject(
		// 		"http://companyms:8081/companies/" +
		// 		 job.getCompanyId(),
		// 		 Company.class);
		Company company = companyClient.getCompany(job.getCompanyId());

		// ResponseEntity<List<Review>> reviewResponse = restTemplate.exchange(
		// 		"http://reviewms:8083/reviews?companyId=" +
		// 		 job.getCompanyId(),
		// 		 HttpMethod.GET,
		// 		 null,
		// 		 new ParameterizedTypeReference<List<Review>>() { });

	 	// List<Review> reviews = reviewResponse.getBody();

		List<Review> reviews = reviewClient.getReviews(job.getCompanyId());

		JobDTO jobDTO = JobMapper.
							mapToJobDTO(job, company, reviews);

		return jobDTO;
	}

	public void createJob(Job job) {
		jobRepository.save(job);
	}

	public JobDTO getJobById(Long id) {
		Job job = jobRepository.findById(id).orElse(null);
		return convertToDTO(job);
	}

	public boolean deleteJobById(Long id) { 
		try {
			jobRepository.deleteById(id);
			return true;
		} catch (Exception e) {
			return false;
		}
	}

	public boolean updateJob(Long id, Job updatedJob) {
		Optional<Job> jobOptional = jobRepository.findById(id);
		if (jobOptional.isPresent()) {
			Job job = jobOptional.get();
			job.setId(updatedJob.getId());
			job.setTitle(updatedJob.getTitle());
			job.setDescription(updatedJob.getDescription());
			job.setMinSalary(updatedJob.getMinSalary());
			job.setMaxSalary(updatedJob.getMaxSalary());
			job.setLocation(updatedJob.getLocation());
			jobRepository.save(job);
			return true;
		}
		return false;
	}
}