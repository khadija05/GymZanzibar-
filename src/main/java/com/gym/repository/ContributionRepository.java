package com.gym.repository;
import com.gym.model.Contribution;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

public interface ContributionRepository extends JpaRepository<Contribution, Long> {
  List<Contribution> findByUserIdOrderByCreatedAtDesc(Long userId);
  List<Contribution> findByMemberIdOrderByCreatedAtDesc(Long memberId);
  List<Contribution> findAllByOrderByCreatedAtDesc();

  // === MPYA: Kwa Admin kufuta account - futa michango yake kwanza ===
  @Modifying
  @Transactional
  void deleteByUserId(Long userId);

  @Modifying
  @Transactional
  void deleteByMemberId(Long memberId);
}
