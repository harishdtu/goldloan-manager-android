package com.portfolio.goldloan
import kotlin.math.*
object Finance {
 fun eligibility(weight: Double, purity: Int, price: Double, ltv: Double): Double {
  require(weight.isFinite() && weight > 0 && purity in listOf(18,22,24) && price.isFinite() && price > 0 && ltv in 0.0..75.0)
  return (weight * purity / 24 * price * ltv / 100).also { require(it.isFinite()) }
 }
 fun emi(principal: Double, annual: Double, months: Int): Double {
  require(principal.isFinite() && principal > 0 && annual in 0.0..100.0 && months in 1..360)
  val r = annual / 1200
  return if (r == 0.0) principal / months else principal * r / -expm1(-months * ln1p(r))
 }
}
