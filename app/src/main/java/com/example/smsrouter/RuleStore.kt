package com.example.smsrouter

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

object RuleStore {
 private const val PREFS="sms_router"; private const val RULES="rules"; private const val LOGS="logs"
 fun getRules(ctx:Context):List<Rule>{val raw=ctx.getSharedPreferences(PREFS,0).getString(RULES,"[]")?:"[]";val a=JSONArray(raw);return (0 until a.length()).map{val o=a.getJSONObject(it);Rule(o.optString("keyword"),o.optString("recipient"),o.optString("sender"),o.optBoolean("enabled",true))}}
 fun saveRules(ctx:Context,rules:List<Rule>){val a=JSONArray();rules.forEach{a.put(JSONObject().put("keyword",it.keyword).put("recipient",it.recipient).put("sender",it.sender).put("enabled",it.enabled))};ctx.getSharedPreferences(PREFS,0).edit().putString(RULES,a.toString()).apply()}
 fun addLog(ctx:Context,line:String){val p=ctx.getSharedPreferences(PREFS,0);val a=JSONArray(p.getString(LOGS,"[]")?:"[]");a.put(line);while(a.length()>100)a.remove(0);p.edit().putString(LOGS,a.toString()).apply()}
 fun logs(ctx:Context):List<String>{val a=JSONArray(ctx.getSharedPreferences(PREFS,0).getString(LOGS,"[]")?:"[]");return (0 until a.length()).map{a.getString(it)}.reversed()}
}
data class Rule(val keyword:String,val recipient:String,val sender:String="",val enabled:Boolean=true)
