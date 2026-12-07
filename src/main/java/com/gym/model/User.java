package com.gym.model;

import jakarta.persistence.*;
import java.time.LocalDate;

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

  // === NYONGEZA: Field za Mwanachama ===
  private LocalDate dob; // Tarehe ya Kuzaliwa
  private String address; // Anuani / Location - Mf: Stone Town
  private String reason; // Kwanini anafanya mazoezi - Mf: Kupunguza Uzito

  @Column(length = 1000000)
  private String photo; // Picha - Base64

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

  // === Getters & Setters za field mpya ===
  public LocalDate getDob() { return dob; }
  public void setDob(LocalDate dob) { this.dob = dob; }

  public String getAddress() { return address; }
  public void setAddress(String address) { this.address = address; }

  public String getReason() { return reason; }
  public void setReason(String reason) { this.reason = reason; }

  public String getPhoto() { return photo; }
  public void setPhoto(String photo) { this.photo = photo; }
}
