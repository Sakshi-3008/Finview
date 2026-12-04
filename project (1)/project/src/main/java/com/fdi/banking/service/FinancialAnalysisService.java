package com.fdi.banking.service;
import com.fdi.banking.model.FinancialMetrics; import org.springframework.stereotype.Service;
@Service public class FinancialAnalysisService {
 public FinancialMetrics analyze(double income,double expenses,double obligations,double emi){
  double balance=income-expenses-obligations-emi;
  String capacity=balance>=10000?"Strong":balance>=5000?"Moderate":balance>=0?"Limited":"Insufficient";
  String stress=balance<0?"Very High":balance<3000?"High":balance<8000?"Medium":"Low";
  String risk=balance<0?"High":balance<5000?"Medium":"Low";
  return FinancialMetrics.builder().disposableIncome(balance).availableBalance(balance).repaymentCapacity(capacity).financialStress(stress).repaymentRisk(risk).build();
 }
 public double totalRepayment(double emi,int tenure){return emi*tenure;}
}
