package com.gym.model;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  private String fullName;

  @Column(unique = true, nullable = false)
  private String phone;

  private String password;
  private String groupName;
  private String role;

  @Column(name = "is_active")
  private Boolean active = false;

  public Long getId(){return id;} public void setId(Long id){this.id=id;}
  public String getFullName(){return fullName;} public void setFullName(String v){fullName=v;}
  public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
  public String getPassword(){return password;} public void setPassword(String v){password=v;}
  public String getGroupName(){return groupName;} public void setGroupName(String v){groupName=v;}
  public String getRole(){return role;} public void setRole(String v){role=v;}

  // Hapa ndipo fix ilipo: kama DB imerudisha NULL, rudisha false badala ya kuvunjika
  public boolean isActive(){ return active != null && active; }
  public Boolean getActive(){ return active != null && active; }
  public void setActive(Boolean v){ active = v; }
  public void setActive(boolean v){ active = v; }
}
