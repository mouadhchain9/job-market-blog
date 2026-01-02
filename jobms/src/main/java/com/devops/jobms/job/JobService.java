package com.devops.jobms.job;

import com.devops.jobms.job.dto.JobDTO;
import java.util.List;
import java.util.ArrayList;


public interface JobService {

	List<JobDTO> findAll();
	void createJob(Job job);
	JobDTO getJobById(Long id);
	boolean deleteJobById(Long id);
	boolean updateJob(Long id, Job updatedJob);

}