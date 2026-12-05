package com.gym.model;
import jakarta.persistence.*;
@Entity @Table(name="contribution_types")
public class ContributionType {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
  private String name; // Jina la mchango
  private Double amount; // Kiasi
  private Integer timesPerYear; // Mara ngapi kwa mwaka
  private String groupName;
  public Long getId(){return id;} public void setId(Long id){this.id=id;}
  public String getName(){return name;} public void setName(String v){name=v;}
  public Double getAmount(){return amount;} public void setAmount(Double v){amount=v;}
  public Integer getTimesPerYear(){return timesPerYear;} public void setTimesPerYear(Integer v){timesPerYear=v;}
  public String getGroupName(){return groupName;} public void setGroupName(String v){groupName=v;}
}
