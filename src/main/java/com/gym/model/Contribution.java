package com.gym.model;
import jakarta.persistence.*;
@Entity @Table(name="contributions")
public class Contribution {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
  private Long memberId;
  private String memberName;
  private Long contributionTypeId;
  private String contributionTypeName;
  private Double amountPaid;
  private String datePaid;
  private String groupName;
  public Long getId(){return id;} public void setId(Long id){this.id=id;}
  public Long getMemberId(){return memberId;} public void setMemberId(Long v){memberId=v;}
  public String getMemberName(){return memberName;} public void setMemberName(String v){memberName=v;}
  public Long getContributionTypeId(){return contributionTypeId;} public void setContributionTypeId(Long v){contributionTypeId=v;}
  public String getContributionTypeName(){return contributionTypeName;} public void setContributionTypeName(String v){contributionTypeName=v;}
  public Double getAmountPaid(){return amountPaid;} public void setAmountPaid(Double v){amountPaid=v;}
  public String getDatePaid(){return datePaid;} public void setDatePaid(String v){datePaid=v;}
  public String getGroupName(){return groupName;} public void setGroupName(String v){groupName=v;}
}
