package com.feedback.customerFeedback.repository;

import com.feedback.customerFeedback.model.feedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public interface feedbackRepository extends JpaRepository<feedback, Long> {
    List<feedback> findByCustomerName(String customerName);

    List<feedback> findByRating(int rating);

    List<feedback> findByCommentsContainingIgnoreCase(String keyword);
}
