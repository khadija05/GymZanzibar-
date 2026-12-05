package com.gym.controller;
import com.gym.model.ContributionType;
import com.gym.model.Member;
import com.gym.model.MemberContribution;
import com.gym.repository.ContributionTypeRepository;
import com.gym.repository.MemberContributionRepository;
import com.gym.repository.MemberRepository;
import com.gym.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;
@RestController
@RequestMapping("/api/contributions")
public class ContributionController {
  @Autowired private ContributionTypeRepository types;
  @Autowired private MemberContributionRepository contribs;
  @Autowired private MemberRepository members;
  @Autowired private JwtUtil jwt;
  private String group(HttpServletRequest req){
    return jwt.getGroupName(req.getHeader("Authorization").substring(7));
  }
  private String phone(HttpServletRequest req){
    return jwt.getPhone(req.getHeader("Authorization").substring(7));
  }
  @PostMapping("/types")
  public ResponseEntity<?> addType(@RequestBody Map<String,String> b, HttpServletRequest req){
    ContributionType t = new ContributionType();
    t.setName(b.get("name"));
    t.setAmount(Double.parseDouble(b.get("amount")));
    t.setTimesPerYear(Integer.parseInt(b.get("timesPerYear")));
    t.setGroupName(group(req));
    types.save(t);
    return ResponseEntity.ok(Map.of("message","Aina ya mchango imesajiliwa"));
  }
  @GetMapping("/types")
  public List<ContributionType> listTypes(HttpServletRequest req){
    return types.findByGroupName(group(req));
  }
  @DeleteMapping("/types/{id}")
  public Map<String,String> delType(@PathVariable Long id){
    types.deleteById(id);
    return Map.of("message","Imefutwa");
  }
  @PostMapping
  public ResponseEntity<?> add(@RequestBody Map<String,String> b, HttpServletRequest req){
    Long memberId = Long.parseLong(b.get("memberId"));
    Long typeId = Long.parseLong(b.get("contributionTypeId"));
    Member m = members.findById(memberId).orElseThrow();
    ContributionType t = types.findById(typeId).orElseThrow();
    MemberContribution c = new MemberContribution();
    c.setMemberId(memberId);
    c.setMemberName(m.getFullName());
    c.setContributionTypeId(typeId);
    c.setContributionTypeName(t.getName());
    c.setAmountPaid(Double.parseDouble(b.get("amountPaid")));
    c.setGroupName(group(req));
    c.setMuhasibuPhone(phone(req));
    contribs.save(c);
    return ResponseEntity.ok(Map.of("message","Mchango umesajiliwa"));
  }
  @GetMapping
  public List<MemberContribution> list(HttpServletRequest req){
    return contribs.findByGroupName(group(req));
  }
  @GetMapping("/member/{memberId}")
  public List<MemberContribution> byMember(@PathVariable Long memberId){
    return contribs.findByMemberId(memberId);
  }
  @GetMapping("/total")
  public Map<String,Object> total(HttpServletRequest req){
    List<MemberContribution> all = contribs.findByGroupName(group(req));
    double sum = all.stream().mapToDouble(x -> x.getAmountPaid()==null?0:x.getAmountPaid()).sum();
    return Map.of("total", sum, "count", all.size());
  }
}
