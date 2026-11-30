package com.example.smsrouter

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { MaterialTheme { RouterScreen() } } }
}

@Composable
fun RouterScreen() {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    var rules by remember { mutableStateOf(RuleStore.getRules(ctx)) }
    var keyword by remember { mutableStateOf("") }; var recipient by remember { mutableStateOf("") }; var sender by remember { mutableStateOf("") }
    var logList by remember { mutableStateOf(RuleStore.logs(ctx)) }
    val permissions = arrayOf(Manifest.permission.RECEIVE_SMS, Manifest.permission.SEND_SMS)
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { rules = RuleStore.getRules(ctx) }
    val granted = permissions.all { ContextCompat.checkSelfPermission(ctx, it) == PackageManager.PERMISSION_GRANTED }
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("SMS Router", style=MaterialTheme.typography.headlineMedium); Text("Local SMS keyword routing")
        Spacer(Modifier.height(12.dp)); Button(onClick={ launcher.launch(permissions) }) { Text(if (granted) "SMS permissions granted" else "Grant SMS permissions") }
        Spacer(Modifier.height(12.dp)); Text("Add forwarding rule", style=MaterialTheme.typography.titleMedium)
        OutlinedTextField(keyword,{keyword=it},label={Text("Keyword / phrase")},modifier=Modifier.fillMaxWidth())
        OutlinedTextField(sender,{sender=it},label={Text("Sender filter (optional)")},modifier=Modifier.fillMaxWidth())
        OutlinedTextField(recipient,{recipient=it},label={Text("Forward to phone number")},modifier=Modifier.fillMaxWidth())
        Button(onClick={ if(keyword.isNotBlank()&&recipient.isNotBlank()){rules=rules+Rule(keyword.trim(),recipient.trim(),sender.trim());RuleStore.saveRules(ctx,rules);keyword="";sender="";recipient="" } },enabled=keyword.isNotBlank()&&recipient.isNotBlank()){Text("Add rule")}
        Spacer(Modifier.height(12.dp)); Text("Rules",style=MaterialTheme.typography.titleMedium)
        LazyColumn(Modifier.weight(1f)) {
            items(rules) { rule ->
                Row(Modifier.fillMaxWidth().padding(vertical=6.dp),horizontalArrangement=Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)){Text("Contains: ${rule.keyword}");Text("Sender: ${if(rule.sender.isBlank()) "Any" else rule.sender} → ${rule.recipient}",style=MaterialTheme.typography.bodySmall)}
                    Switch(rule.enabled,{enabled->rules=rules.map{if(it==rule)it.copy(enabled=enabled)else it};RuleStore.saveRules(ctx,rules)})
                    TextButton(onClick={rules=rules.filterNot{it==rule};RuleStore.saveRules(ctx,rules)}){Text("Delete")}
                }
            }
            item { Text("Recent forwarding log",style=MaterialTheme.typography.titleMedium) }
            items(logList) { Text(it,style=MaterialTheme.typography.bodySmall,modifier=Modifier.padding(vertical=3.dp)) }
            item { TextButton(onClick={logList=RuleStore.logs(ctx)}){Text("Refresh log")} }
        }
        Text("Messages are processed locally. Do not route OTPs or sensitive messages. Test rules before enabling.",style=MaterialTheme.typography.bodySmall)
    }
}
