package com.gym.model;
import jakarta.persistence.*;
@Entity @Table(name="users")
public class User {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
  private String fullName;
  @Column(unique=true, nullable=false) private String phone;
  private String password;
  private String groupName;
  private String role; // KATIBU, NAIBU_KATIBU, MUHASIBU, NAIBU_MUHASIBU, MWANACHAMA, ADMIN
  private boolean active = false;
  public Long getId(){return id;} public void setId(Long id){this.id=id;}
  public String getFullName(){return fullName;} public void setFullName(String v){fullName=v;}
  public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
  public String getPassword(){return password;} public void setPassword(String v){password=v;}
  public String getGroupName(){return groupName;} public void setGroupName(String v){groupName=v;}
  public String getRole(){return role;} public void setRole(String v){role=v;}
  public boolean isActive(){return active;} public void setActive(boolean v){active=v;}
}
