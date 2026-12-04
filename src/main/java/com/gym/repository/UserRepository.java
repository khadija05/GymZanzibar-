package com.gym.repository;
import com.gym.model.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface UserRepository extends JpaRepository<User, Long> {
  Optional<User> findByPhone(String phone);
  List<User> findByGroupName(String groupName);
}
