
package com.gym.repository;
import com.gym.model.Member; import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface MemberRepository extends JpaRepository<Member,Long>{
  List<Member> findByGroupName(String groupName);
  Optional<Member> findByPhone(String phone);
}
