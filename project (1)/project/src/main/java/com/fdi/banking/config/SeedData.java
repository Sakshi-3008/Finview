package com.fdi.banking.config;
import com.fdi.banking.model.*; import com.fdi.banking.model.Enums.*; import com.fdi.banking.repository.*; import com.fdi.banking.service.AuthenticationService; import org.springframework.boot.CommandLineRunner; import org.springframework.context.annotation.Bean; import org.springframework.context.annotation.Configuration; import java.time.Instant;
@Configuration public class SeedData {
 @Bean CommandLineRunner seed(CustomerRepository customers,LoanRepository loans,FinancialProfileRepository profiles,RepaymentHistoryRepository history,FinancialTwinRepository twins,NegotiationRequestRepository requests,RepaymentProposalRepository proposals,NegotiationMessageRepository messages,AuditEventRepository audit,AuthenticationService auth){
  return args -> {
   Instant now=Instant.now();
   Customer c=customers.findById("CUST2001").orElse(Customer.builder().id("CUST2001").build());
   c.setName("Amit Sharma"); c.setContact("+91 90000 20001"); c.setEmail("amit@example.com"); c.setStatus("ACTIVE"); c.setOnboardingCompleted(true); customers.save(c);
   Loan l=loans.findByCustomerId("CUST2001").orElse(Loan.builder().id("LOAN2001").customerId("CUST2001").build());
   l.setCustomerId("CUST2001"); l.setLoanAccount("LN-4829107"); l.setOutstanding(380000); l.setEmi(22000); l.setInterestRate(11.5); l.setRemainingTenure(20); l.setProductType("Personal Loan"); l.setStatus("ACTIVE"); loans.save(l);
   FinancialProfile fp=profiles.findByCustomerId("CUST2001").orElse(FinancialProfile.builder().id("PROFILE2001").customerId("CUST2001").build());
   fp.setCustomerId("CUST2001"); fp.setMonthlyIncome(75000); fp.setMonthlyExpenses(32000); fp.setOtherObligations(8000); fp.setSavings(100000); fp.setEmergencyReserve(50000); fp.setOtherIncome(0); profiles.save(fp);
   auth.create("CUST2001","Amit@12345",Role.CUSTOMER,"Amit Sharma","CUST2001");
   auth.create("CM2001","Priya@12345",Role.CREDIT_MANAGER,"Priya Deshmukh",null);
   if(history.findByCustomerIdOrderByRecordedAtAsc("CUST2001").isEmpty()){
    double[] paid={22000,22000,22000,22000,22000,18000}; String[] months={"Apr","May","Jun","Jul","Aug","Sep"}; double[] bal={490000,468000,446000,424000,402000,380000};
    for(int i=0;i<months.length;i++) history.save(RepaymentHistory.builder().id("RH200"+(i+1)).customerId("CUST2001").loanAccount(l.getLoanAccount()).month(months[i]).paid(paid[i]).balance(bal[i]).status(i==5?"Partial":"Paid").recordedAt(now.minusSeconds((months.length-i)*86400L)).build());
   }
   if(twins.findTopByCustomerIdOrderByVersionDesc("CUST2001").isEmpty()){
   }
   if(requests.findByCustomerIdOrderByCreatedAtDesc("CUST2001").isEmpty()){
    var r=requests.save(NegotiationRequest.builder().id("REQDOC2001").requestId("REQ2001").customerId("CUST2001").creditManagerId("CM2001").loanAccount(l.getLoanAccount()).reason("Current EMI is difficult").customerMessage("My current EMI is difficult to manage and I would like to review affordable repayment options.").requestedSupport("lower monthly EMI").status(NegotiationStatus.SUBMITTED).createdAt(now.minusSeconds(3600)).updatedAt(now.minusSeconds(3600)).build());
    messages.save(NegotiationMessage.builder().id("MSG2001").requestId(r.getRequestId()).senderRole(Role.CUSTOMER).senderId("CUST2001").message(r.getCustomerMessage()).createdAt(r.getCreatedAt()).build());
    audit.save(AuditEvent.builder().id("AUD2001").requestId(r.getRequestId()).actorId("CUST2001").actorRole(Role.CUSTOMER).eventType("STATUS_CHANGE").toStatus("SUBMITTED").message("Request submitted").createdAt(r.getCreatedAt()).build());
   }
  };
 }
}
