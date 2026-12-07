package com.gym.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "contributions")
public class Contribution {
  @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  // === Field zako za zamani - Tunazitunza ===
  private Long memberId;
  private String memberName;
  private Long contributionTypeId;
  private String contributionTypeName;
  private Double amountPaid;
  private String datePaid;
  private String groupName;

  // === Field mpya zinazohitajika na Controller + Frontend ===
  private Long userId;
  private String fullName;
  private String phone;
  private String type;
  private Double amount;
  private String method;
  private String ref;
  private String status;
  private LocalDateTime createdAt = LocalDateTime.now();

  // --- Getters / Setters - zote ---

  public Long getId(){return id;} public void setId(Long v){id=v;}

  public Long getMemberId(){return memberId;} public void setMemberId(Long v){memberId=v;}
  public String getMemberName(){return memberName;} public void setMemberName(String v){memberName=v;}
  public Long getContributionTypeId(){return contributionTypeId;} public void setContributionTypeId(Long v){contributionTypeId=v;}
  public String getContributionTypeName(){return contributionTypeName;} public void setContributionTypeName(String v){contributionTypeName=v;}
  public Double getAmountPaid(){return amountPaid;} public void setAmountPaid(Double v){amountPaid=v;}
  public String getDatePaid(){return datePaid;} public void setDatePaid(String v){datePaid=v;}
  public String getGroupName(){return groupName;} public void setGroupName(String v){groupName=v;}

  public Long getUserId(){return userId;} public void setUserId(Long v){userId=v;}
  public String getFullName(){return fullName;} public void setFullName(String v){fullName=v;}
  public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
  public String getType(){return type;} public void setType(String v){type=v;}
  public Double getAmount(){return amount;} public void setAmount(Double v){amount=v;}
  public String getMethod(){return method;} public void setMethod(String v){method=v;}
  public String getRef(){return ref;} public void setRef(String v){ref=v;}
  public String getStatus(){return status;} public void setStatus(String v){status=v;}
  public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime v){createdAt=v;}
}
