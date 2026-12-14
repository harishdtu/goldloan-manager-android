package com.portfolio.goldloan
import android.os.Bundle
import android.app.Application
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import java.text.NumberFormat
import java.util.Locale
import org.json.JSONArray
class MainActivity: ComponentActivity() { override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { MaterialTheme(colorScheme = if(isSystemInDarkTheme()) darkColorScheme(primary=Color(0xFFE8C56C)) else lightColorScheme(primary=Color(0xFF18304C), secondary=Color(0xFF806000))) { GoldApp() } } } }
class LoanModel(app: Application): AndroidViewModel(app) {
 private val prefs=app.getSharedPreferences("records",0)
 var records by mutableStateOf(load()); private set
 private fun load(): List<String> = runCatching { val a=JSONArray(prefs.getString("items","[]")); List(a.length()){a.getString(it)} }.getOrDefault(emptyList())
 private fun persist(){ prefs.edit().putString("items",JSONArray(records).toString()).apply() }
 fun add(s:String){records=listOf(s)+records; persist()}
 fun delete(i:Int){records=records.filterIndexed { index,_ -> index!=i }; persist()}
}
fun money(n:Double)=NumberFormat.getCurrencyInstance(Locale("en","IN")).format(n)
@OptIn(ExperimentalMaterial3Api::class)
@Composable fun GoldApp(vm:LoanModel=viewModel()) {
 var page by rememberSaveable { mutableIntStateOf(0) }
 val tabs=listOf("Home","Gold","EMI","Loans","History")
 Scaffold(topBar={TopAppBar(title={Text("GoldLoan Manager")})},bottomBar={NavigationBar { tabs.forEachIndexed { i,t -> NavigationBarItem(selected=page==i,onClick={page=i},icon={Text(listOf("⌂","G","₹","L","H")[i])},label={Text(t)}) } }}) { pad ->
 Column(Modifier.padding(pad).fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
 Text(tabs[page],style=MaterialTheme.typography.headlineMedium)
 Text("Independent demo • Illustrative estimates only",style=MaterialTheme.typography.bodySmall)
 when(page){
 0 -> { Card(Modifier.fillMaxWidth()){Column(Modifier.padding(20.dp)){Text("Your gold. Your possibilities.",style=MaterialTheme.typography.headlineSmall); Text("${vm.records.count{it.startsWith("Loan:")}} demo applications")}}; Button(onClick={page=1}){Text("Estimate gold loan")}; OutlinedButton(onClick={page=2}){Text("Calculate EMI")}; Text("Recent activity"); vm.records.take(3).forEach{Text(it)}; if(vm.records.isEmpty()) Text("No saved activity yet.") }
 1 -> Calculator(false,vm)
 2 -> Calculator(true,vm)
 3 -> { var amount by rememberSaveable{mutableStateOf("")}; var status by rememberSaveable{mutableStateOf("Pending")}; var error by rememberSaveable{mutableStateOf("")}; Field("Requested amount (INR)",amount){amount=it}; Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){listOf("Pending","Approved","Rejected").forEach{ s-> FilterChip(selected=status==s,onClick={status=s},label={Text(s)}) }}; Button(onClick={val n=amount.toDoubleOrNull(); if(n==null||!n.isFinite()||n<=0) error="Enter a positive amount" else {vm.add("Loan: ${money(n)} • $status (demo)"); amount=""; error=""}}){Text("Save demo application")}; Text(error,color=MaterialTheme.colorScheme.error); vm.records.filter{it.startsWith("Loan:")}.forEach{Card(Modifier.fillMaxWidth()){Text(it,Modifier.padding(16.dp))}} }
 4 -> { if(vm.records.isEmpty()) Text("No saved records."); vm.records.forEachIndexed{i,s->Card(Modifier.fillMaxWidth()){Column(Modifier.padding(16.dp)){Text(s); TextButton(onClick={vm.delete(i)}){Text("Delete")}}}} }
 }
 }
 }
}
@Composable fun Field(label:String,value:String,change:(String)->Unit){OutlinedTextField(value=value,onValueChange=change,label={Text(label)},singleLine=true,modifier=Modifier.fillMaxWidth())}
@Composable fun Calculator(emi:Boolean,vm:LoanModel){
 var a by rememberSaveable(emi){mutableStateOf(if(emi) "100000" else "10")}; var b by rememberSaveable(emi){mutableStateOf(if(emi) "12" else "7500")}; var c by rememberSaveable(emi){mutableStateOf(if(emi) "12" else "75")}; var purity by rememberSaveable{mutableIntStateOf(22)}; var result by rememberSaveable(emi){mutableStateOf("")}; var error by rememberSaveable(emi){mutableStateOf("")}
 Field(if(emi) "Principal (INR)" else "Weight (grams)",a){a=it;result=""}; Field(if(emi) "Annual interest (%)" else "24K price per gram (INR)",b){b=it;result=""}; Field(if(emi) "Tenure (months)" else "LTV (%)",c){c=it;result=""}
 if(!emi) Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){listOf(18,22,24).forEach{p->FilterChip(selected=purity==p,onClick={purity=p;result=""},label={Text("${p}K")})}}
 Button(onClick={runCatching{if(emi){val principal=a.toDouble(); val months=c.toInt(); val e=Finance.emi(principal,b.toDouble(),months); "Monthly EMI: ${money(e)}\nTotal interest: ${money(e*months-principal)}\nTotal repayment: ${money(e*months)}"}else "Estimated eligibility: ${money(Finance.eligibility(a.toDouble(),purity,b.toDouble(),c.toDouble()))}"}.onSuccess{result=it;error=""}.onFailure{result="";error="Check inputs: positive amounts, valid rate, tenure or LTV (0–75%)."}}){Text("Calculate")}
 if(error.isNotEmpty()) Text(error,color=MaterialTheme.colorScheme.error)
 if(result.isNotEmpty()){Card(Modifier.fillMaxWidth()){Text(result,Modifier.padding(20.dp),style=MaterialTheme.typography.titleLarge)}; OutlinedButton(onClick={vm.add(result);result=""}){Text("Save to history")}}
}
