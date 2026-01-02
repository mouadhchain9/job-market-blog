package com.devops.reviewms.review;


import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import com.devops.reviewms.review.messaging.ReviewMessageProducer;

import java.util.List;

@RestController
@RequestMapping("/reviews")
public class ReviewController {
	
	private ReviewService reviewService;
	private ReviewMessageProducer reviewMessageProducer;


	public ReviewController(ReviewService reviewService,
							ReviewMessageProducer reviewMessageProducer) {
		this.reviewService = reviewService;
		this.reviewMessageProducer = reviewMessageProducer;
	}


	@GetMapping
	public ResponseEntity<List<Review>> getAllReviews(@RequestParam Long companyId) {
		return new ResponseEntity<>(reviewService.getAllReviews(companyId),
									HttpStatus.OK);
	}

	@PostMapping
	public ResponseEntity<String> addReview(@RequestParam Long companyId,
											@RequestBody Review review) {
		
		boolean isReviewSaved = reviewService.addReview(companyId, review);

		if (isReviewSaved) {
			reviewMessageProducer.sendMessage(review);
			return new ResponseEntity<>("Review Added Successfully!!",
										HttpStatus.OK);
		} else {
			return new ResponseEntity<>("Review Not Saved",
										HttpStatus.NOT_FOUND);
		}
	}

	@GetMapping("/{id}")
	public ResponseEntity<Review> getReview(@PathVariable Long id) {

		Review review = reviewService.getReview(id);

		if (review != null) {
			return new ResponseEntity<>(review,
										HttpStatus.OK);
		} else {
			return new ResponseEntity<>(HttpStatus.NOT_FOUND);
		}
	}

	@PutMapping("/{id}")
	public ResponseEntity<String> updateReview( @PathVariable Long id,
												@RequestBody Review review) {
		boolean isReviewUpdated = reviewService.updateReview(id, review);
		if (isReviewUpdated) {
			return new ResponseEntity<>("Review Updated Successfully!!",
										HttpStatus.OK);
		} else {
			return new ResponseEntity<>("Review Not Updated",
									HttpStatus.NOT_FOUND);
		}
	}


	@DeleteMapping("/{id}")
	public ResponseEntity<String> deleteReview(@PathVariable Long id) {
		boolean isReviewDeleted = reviewService.deleteReview(id);
		if (isReviewDeleted) {
			return new ResponseEntity<>("Review Deleted Successfully!!",
										HttpStatus.OK);
		} else {
			return new ResponseEntity<>("Review Not Deleted",
									HttpStatus.NOT_FOUND);
		}
	}



	@GetMapping("/averageRating")
	public double getAverageReview(@RequestParam Long companyId) {
		List<Review> reviewList = reviewService.getAllReviews(companyId);
		return reviewList.stream().mapToDouble(Review::getRating).average()
							.orElse(0.0);
	}

}