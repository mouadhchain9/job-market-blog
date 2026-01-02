package com.devops.reviewms.review.impl;


import com.devops.reviewms.review.Review;
import com.devops.reviewms.review.ReviewService;
import com.devops.reviewms.review.ReviewRepository;

import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class ReviewServiceImpl implements ReviewService {

	private final ReviewRepository reviewRepository;


	public ReviewServiceImpl(ReviewRepository reviewRepository) {
		this.reviewRepository = reviewRepository;
	}

	public List<Review> getAllReviews(Long companyId) {
		List<Review> reviews = reviewRepository.findByCompanyId(companyId);
		return reviews;
	}

	public boolean addReview(Long companyId, Review review) {
		if (companyId != null && review != null) {
			review.setCompanyId(companyId);
			reviewRepository.save(review);
			return true;
		} else {
			return false;
		}
	}

	public Review getReview(Long id) {
		return reviewRepository.findById(id).orElse(null);
	}


	public boolean updateReview(Long id, Review updatedReview) {
		Review review = reviewRepository.findById(id).orElse(null);
		if (review != null) {
			review.setTitle(updatedReview.getTitle());
			review.setDescription(updatedReview.getDescription());
			review.setRating(updatedReview.getRating());
			review.setCompanyId(updatedReview.getCompanyId());
			reviewRepository.save(review);
			return true;
		} else {
			return false;
		}
	}

	public boolean deleteReview(Long id) {
		Review review = reviewRepository.findById(id).orElse(null);
		if (review != null) {
			reviewRepository.delete(review);
			return true;
		} else {
			return false;
		}
	}
}