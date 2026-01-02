package com.devops.companyms.company.messaging;

import org.springframework.stereotype.Service;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import com.devops.companyms.company.dto.ReviewMessage;
import com.devops.companyms.company.CompanyService;



@Service
public class ReviewMessageConsumer {


	private final CompanyService companyService;

	public ReviewMessageConsumer(CompanyService companyService) {
		this.companyService = companyService;
	}


	@RabbitListener(queues = "companyRatingQueue")
	public void consumeMessage(ReviewMessage reviewMessage) {
		companyService.updateCompanyRating(reviewMessage);
	}

}