package com.gym.repository;
import com.gym.model.MemberContribution;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface MemberContributionRepository extends JpaRepository<MemberContribution, Long> {
  List<MemberContribution> findByGroupName(String groupName);
  List<MemberContribution> findByMemberId(Long memberId);
}
