package com.gym.repository;
import com.gym.model.Contribution;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ContributionRepository extends JpaRepository<Contribution, Long> {
  List<Contribution> findByUserIdOrderByCreatedAtDesc(Long userId);
  List<Contribution> findByMemberIdOrderByCreatedAtDesc(Long memberId);
  List<Contribution> findAllByOrderByCreatedAtDesc();
}
