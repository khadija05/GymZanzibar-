package com.gym.model;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String fullName;

  @Column(unique = true, nullable = false)
  private String phone;

  private String password;
  private String groupName;
  private String role;

  @Column(name = "is_active")
  private Boolean active = false;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }

  public String getFullName() { return fullName; }
  public void setFullName(String fullName) { this.fullName = fullName; }

  public String getPhone() { return phone; }
  public void setPhone(String phone) { this.phone = phone; }

  public String getPassword() { return password; }
  public void setPassword(String password) { this.password = password; }

  public String getGroupName() { return groupName; }
  public void setGroupName(String groupName) { this.groupName = groupName; }

  public String getRole() { return role; }
  public void setRole(String role) { this.role = role; }

  public boolean isActive() { return active != null && active; }
  public Boolean getActive() { return active != null && active; }
  public void setActive(Boolean active) { this.active = active; }
  public void setActive(boolean active) { this.active = active; }
}
