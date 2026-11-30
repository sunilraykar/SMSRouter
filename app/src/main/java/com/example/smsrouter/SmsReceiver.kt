package com.example.smsrouter

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.telephony.SmsManager
import android.provider.Telephony
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SmsReceiver:BroadcastReceiver(){
 override fun onReceive(context:Context,intent:Intent){if(intent.action!=Telephony.Sms.Intents.SMS_RECEIVED_ACTION)return;val msgs=Telephony.Sms.Intents.getMessagesFromIntent(intent)?:return;val body=msgs.joinToString(""){it.messageBody.orEmpty()};val sender=msgs.firstOrNull()?.originatingAddress?:"Unknown";if(body.isBlank())return
 val stamp=SimpleDateFormat("yyyy-MM-dd HH:mm:ss",Locale.getDefault()).format(Date());val rules=RuleStore.getRules(context).filter{it.enabled};val manager=context.getSystemService(SmsManager::class.java)?:SmsManager.getDefault()
 for(r in rules){if(r.keyword.isBlank()||r.recipient.isBlank())continue;if(!body.contains(r.keyword,true)||(r.sender.isNotBlank()&&!sender.contains(r.sender,true)))continue
 try{val text="SMS Router | From: $sender | Received: $stamp\n$body";val parts=manager.divideMessage(text);if(parts.size==1)manager.sendTextMessage(r.recipient,null,text,null,null)else manager.sendMultipartTextMessage(r.recipient,null,parts,null,null);RuleStore.addLog(context,"$stamp | SENT | rule='${r.keyword}' | to=${r.recipient} | from=$sender")}catch(e:Exception){RuleStore.addLog(context,"$stamp | FAILED | to=${r.recipient} | ${e.message?:"send error"}")}}
 }
}
