package com.portfolio.goldloan
import org.junit.Test
import org.junit.Assert.*
class FinanceTest {
 @Test fun gold(){assertEquals(51562.5,Finance.eligibility(10.0,22,7500.0,75.0),0.01)}
 @Test fun zeroInterest(){assertEquals(1000.0,Finance.emi(12000.0,0.0,12),0.01)}
 @Test fun reducingBalance(){assertEquals(8884.88,Finance.emi(100000.0,12.0,12),0.01)}
 @Test(expected=IllegalArgumentException::class) fun invalidWeight(){Finance.eligibility(-1.0,22,7500.0,75.0)}
 @Test(expected=IllegalArgumentException::class) fun invalidTenure(){Finance.emi(1000.0,12.0,0)}
}
