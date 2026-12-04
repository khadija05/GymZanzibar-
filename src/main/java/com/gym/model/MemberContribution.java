package com.gym.model;
import jakarta.persistence.*;
import java.time.LocalDate;
@Entity @Table(name="member_contributions")
public class MemberContribution {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
  private Long memberId;
  private String memberName;
  private Long contributionTypeId;
  private String contributionTypeName;
  private Double amountPaid;
  private String groupName;
  private String muhasibuPhone;
  private LocalDate datePaid = LocalDate.now();
  public Long getId(){return id;} public void setId(Long id){this.id=id;}
  public Long getMemberId(){return memberId;} public void setMemberId(Long v){memberId=v;}
  public String getMemberName(){return memberName;} public void setMemberName(String v){memberName=v;}
  public Long getContributionTypeId(){return contributionTypeId;} public void setContributionTypeId(Long v){contributionTypeId=v;}
  public String getContributionTypeName(){return contributionTypeName;} public void setContributionTypeName(String v){contributionTypeName=v;}
  public Double getAmountPaid(){return amountPaid;} public void setAmountPaid(Double v){amountPaid=v;}
  public String getGroupName(){return groupName;} public void setGroupName(String v){groupName=v;}
  public String getMuhasibuPhone(){return muhasibuPhone;} public void setMuhasibuPhone(String v){muhasibuPhone=v;}
  public LocalDate getDatePaid(){return datePaid;} public void setDatePaid(LocalDate v){datePaid=v;}
}
