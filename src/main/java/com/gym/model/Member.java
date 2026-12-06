package com.gym.model;

import jakarta.persistence.*;

@Entity
@Table(name = "members")
public class Member {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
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
  private boolean active = false;

  private Long createdBy;

  public Long getId(){return id;} public void setId(Long id){this.id=id;}
  public String getFullName(){return fullName;} public void setFullName(String v){fullName=v;}
  public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
  public String getPassword(){return password;} public void setPassword(String v){password=v;}
  public String getDob(){return dob;} public void setDob(String v){dob=v;}
  public String getAddress(){return address;} public void setAddress(String v){address=v;}
  public String getReason(){return reason;} public void setReason(String v){reason=v;}
  public String getImage(){return image;} public void setImage(String v){image=v;}
  public String getGroupName(){return groupName;} public void setGroupName(String v){groupName=v;}
  public String getRole(){return role;} public void setRole(String v){role=v;}
  public boolean isActive(){return active;} public void setActive(boolean v){active=v;}
  public Long getCreatedBy(){return createdBy;} public void setCreatedBy(Long v){createdBy=v;}
}
