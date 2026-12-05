// ContributionRepository.java
package com.gym.repository;
import com.gym.model.Contribution; import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface ContributionRepository extends JpaRepository<Contribution,Long>{
  List<Contribution> findByGroupName(String groupName);
}
