package com.gym.repository;
import com.gym.model.ContributionType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;

public interface ContributionTypeRepository extends JpaRepository<ContributionType, Long> {
  List<ContributionType> findByGroupName(String groupName);
  List<ContributionType> findAllByOrderByIdDesc();
}
