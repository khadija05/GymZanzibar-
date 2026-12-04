package com.gym.model;
import jakarta.persistence.*;
import java.time.LocalDate;
@Entity @Table(name="members")
public class Member {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
  private String fullName;
  private LocalDate dob;
  private String address;
  @Column(length=1000000) private String image; // base64
  private String reason; // Kwanini unafanya mazoezi
  private String groupName;
  private String katibuPhone;
  private LocalDate createdAt = LocalDate.now();
  public Long getId(){return id;} public void setId(Long id){this.id=id;}
  public String getFullName(){return fullName;} public void setFullName(String v){fullName=v;}
  public LocalDate getDob(){return dob;} public void setDob(LocalDate v){dob=v;}
  public String getAddress(){return address;} public void setAddress(String v){address=v;}
  public String getImage(){return image;} public void setImage(String v){image=v;}
  public String getReason(){return reason;} public void setReason(String v){reason=v;}
  public String getGroupName(){return groupName;} public void setGroupName(String v){groupName=v;}
  public String getKatibuPhone(){return katibuPhone;} public void setKatibuPhone(String v){katibuPhone=v;}
  public LocalDate getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDate v){createdAt=v;}
}
