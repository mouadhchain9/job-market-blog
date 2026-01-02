package com.devops.jobms.job;

import org.springframework.web.client.RestTemplate;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Bean;

/*
*
class needed only when using RestTemplate 
@LoadBalanced annotation is a call for a 
load-balanced veersion of RestTemplate

RestTemplate needs a lot of boilerplate code
to do the same functionalities that OpenFeign
could do. 

RestTemplate is at this point a legacy tech

Open Feign uses Ribbon for client side Loadbalancing
*
*/
@Configuration
public class AppConfig {

	@LoadBalanced
	@Bean
	public RestTemplate restTemplate() {
		return new RestTemplate();
	}
}