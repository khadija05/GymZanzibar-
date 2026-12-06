package com.gym.model;

import jakarta.persistence.*;

@Entity
@Table(name = "members")
public class Member {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String fullName;
  private String phone;
  private String password;
  private String dob;
  private String address;
  private String reason;

  @Column(length = 1000000)
  private String image;

  private String groupName;
  private String role = "MWANACHAMA";

  @Column(name = "is_active")
  private Boolean active = false;

  private Long createdBy;

  public Long getId() { return id; }
  public void setId(Long id) { this.id = id; }

  public String getFullName() { return fullName; }
  public void setFullName(String fullName) { this.fullName = fullName; }

  public String getPhone() { return phone; }
  public void setPhone(String phone) { this.phone = phone; }

  public String getPassword() { return password; }
  public void setPassword(String password) { this.password = password; }

  public String getDob() { return dob; }
  public void setDob(String dob) { this.dob = dob; }

  public String getAddress() { return address; }
  public void setAddress(String address) { this.address = address; }

  public String getReason() { return reason; }
  public void setReason(String reason) { this.reason = reason; }

  public String getImage() { return image; }
  public void setImage(String image) { this.image = image; }

  public String getGroupName() { return groupName; }
  public void setGroupName(String groupName) { this.groupName = groupName; }

  public String getRole() { return role; }
  public void setRole(String role) { this.role = role; }

  public boolean isActive() { return active != null && active; }
  public Boolean getActive() { return active != null && active; }
  public void setActive(Boolean active) { this.active = active; }
  public void setActive(boolean active) { this.active = active; }

  public Long getCreatedBy() { return createdBy; }
  public void setCreatedBy(Long createdBy) { this.createdBy = createdBy; }
}
