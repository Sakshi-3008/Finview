package com.fdi.banking.config;
import com.fdi.banking.model.*; import com.fdi.banking.model.Enums.*; import com.fdi.banking.repository.*; import com.fdi.banking.service.AuthenticationService; import org.springframework.boot.CommandLineRunner; import org.springframework.context.annotation.Bean; import org.springframework.context.annotation.Configuration; import java.time.Instant;
@Configuration public class SeedData {
 @Bean CommandLineRunner seed(CustomerRepository customers,LoanRepository loans,FinancialProfileRepository profiles,RepaymentHistoryRepository history,FinancialTwinRepository twins,NegotiationRequestRepository requests,RepaymentProposalRepository proposals,NegotiationMessageRepository messages,AuditEventRepository audit,AuthenticationService auth){
  return args -> {
   Instant now=Instant.now();
   Customer c=customers.findById("CUST2001").orElse(Customer.builder().id("CUST2001").build());
   if(c.getBankId()==null||c.getBankId().isBlank()) c.setBankId("BANK-A");
   c.setName("Amit Sharma"); c.setContact("+91 90000 20001"); c.setEmail("amit@example.com"); c.setStatus("ACTIVE"); c.setOnboardingCompleted(true); customers.save(c);
   Loan l=loans.findByCustomerId("CUST2001").orElse(Loan.builder().id("LOAN2001").customerId("CUST2001").build());
   if(l.getBankId()==null||l.getBankId().isBlank()) l.setBankId("BANK-A");
   l.setCustomerId("CUST2001"); l.setLoanAccount("LN-4829107"); l.setOutstanding(380000); l.setEmi(22000); l.setInterestRate(11.5); l.setRemainingTenure(20); l.setProductType("Personal Loan"); l.setStatus("ACTIVE"); loans.save(l);
   FinancialProfile fp=profiles.findByCustomerId("CUST2001").orElse(FinancialProfile.builder().id("PROFILE2001").customerId("CUST2001").build());
   if(fp.getBankId()==null||fp.getBankId().isBlank()) fp.setBankId("BANK-A");
   fp.setCustomerId("CUST2001"); fp.setMonthlyIncome(75000); fp.setMonthlyExpenses(32000); fp.setOtherObligations(8000); fp.setSavings(100000); fp.setEmergencyReserve(50000); fp.setOtherIncome(0); profiles.save(fp);
   auth.create("CUST2001","Amit@12345",Role.CUSTOMER,"Amit Sharma","CUST2001");
   auth.create("CM2001","Priya@12345",Role.CREDIT_MANAGER,"Priya Deshmukh",null);
   if(history.findByCustomerIdOrderByRecordedAtAsc("CUST2001").isEmpty()){
    double[] paid={22000,22000,22000,22000,22000,18000}; String[] months={"Apr","May","Jun","Jul","Aug","Sep"}; double[] bal={490000,468000,446000,424000,402000,380000};
    for(int i=0;i<months.length;i++) history.save(RepaymentHistory.builder().id("RH200"+(i+1)).bankId("BANK-A").customerId("CUST2001").loanAccount(l.getLoanAccount()).month(months[i]).paid(paid[i]).balance(bal[i]).status(i==5?"Partial":"Paid").recordedAt(now.minusSeconds((months.length-i)*86400L)).build());
   }
   if(twins.findTopByCustomerIdOrderByVersionDesc("CUST2001").isEmpty()){
   }
   if(requests.findByCustomerIdOrderByCreatedAtDesc("CUST2001").isEmpty()){
    var r=requests.save(NegotiationRequest.builder().id("REQDOC2001").bankId("BANK-A").requestId("REQ2001").customerId("CUST2001").creditManagerId("CM2001").loanAccount(l.getLoanAccount()).reason("Current EMI is difficult").customerMessage("My current EMI is difficult to manage and I would like to review affordable repayment options.").requestedSupport("lower monthly EMI").status(NegotiationStatus.SUBMITTED).createdAt(now.minusSeconds(3600)).updatedAt(now.minusSeconds(3600)).build());
    messages.save(NegotiationMessage.builder().id("MSG2001").requestId(r.getRequestId()).senderRole(Role.CUSTOMER).senderId("CUST2001").message(r.getCustomerMessage()).createdAt(r.getCreatedAt()).build());
    audit.save(AuditEvent.builder().id("AUD2001").requestId(r.getRequestId()).actorId("CUST2001").actorRole(Role.CUSTOMER).eventType("STATUS_CHANGE").toStatus("SUBMITTED").message("Request submitted").createdAt(r.getCreatedAt()).build());
   }
   if(customers.findById("CUST-B001").isEmpty()){
    Customer cb=customers.save(Customer.builder().id("CUST-B001").bankId("BANK-B").name("Kavita Nair").contact("+91 90000 30001").email("kavita.nair@metrobank.example").status("ACTIVE").onboardingCompleted(true).build());
    Loan lb=loans.save(Loan.builder().id("LOAN-B001").bankId("BANK-B").customerId(cb.getId()).loanAccount("LN-MB-99102").outstanding(520000).emi(29500).interestRate(10.8).remainingTenure(22).productType("Business Term Loan").status("ACTIVE").build());
    profiles.save(FinancialProfile.builder().id("PROFILE-B001").bankId("BANK-B").customerId(cb.getId()).monthlyIncome(110000).monthlyExpenses(46000).otherObligations(12000).savings(180000).emergencyReserve(90000).otherIncome(5000).build());
    auth.create("CUST-B001","Kavita@12345",Role.CUSTOMER,"Kavita Nair",cb.getId());
    requests.save(NegotiationRequest.builder().id("REQDOC-B001").bankId("BANK-B").requestId("REQ-B001").customerId(cb.getId()).creditManagerId("CM2001").loanAccount(lb.getLoanAccount()).reason("Cash-flow seasonality").customerMessage("Requesting temporary step-up repayment structure for Q4 working capital alignment.").requestedSupport("temporary EMI relief").status(NegotiationStatus.SUBMITTED).createdAt(now.minusSeconds(1800)).updatedAt(now.minusSeconds(1800)).build());
   }
  };
 }
}
