package com.compsavvy.comprioz;
import android.content.*;
import org.json.*;
import java.util.*;

final class TaskStore {
 static final String[] PRIORITIES={"Critical","High","Medium","Low","Someday"};
 static final int[] POINTS={100,75,50,25,10};
 static class Task {
  String id=UUID.randomUUID().toString(), title="", notes="", category="Business"; int priority=2; long due=0, completedAt=0; int xp=0; boolean reminded=false, advanceReminded=false;
  JSONObject json() throws JSONException { return new JSONObject().put("id",id).put("title",title).put("notes",notes).put("category",category).put("priority",priority).put("due",due).put("completedAt",completedAt).put("xp",xp).put("reminded",reminded).put("advanceReminded",advanceReminded); }
  static Task from(JSONObject j){ Task t=new Task(); t.id=j.optString("id",t.id); t.title=j.optString("title").trim(); t.notes=j.optString("notes"); t.category=j.optString("category","Business"); t.priority=Math.max(0,Math.min(4,j.optInt("priority",2))); t.due=Math.max(0,j.optLong("due")); t.completedAt=Math.max(0,j.optLong("completedAt")); t.xp=Math.max(0,Math.min(120,j.optInt("xp"))); t.reminded=j.optBoolean("reminded"); t.advanceReminded=j.optBoolean("advanceReminded",t.reminded); return t; }
 }
 static ArrayList<Task> load(Context c){ try{return decode(new JSONArray(c.getSharedPreferences("comprioz",0).getString("tasks","[]")));}catch(Exception e){return new ArrayList<>();} }
 static ArrayList<Task> decode(JSONArray a) throws JSONException { ArrayList<Task> out=new ArrayList<>(); HashSet<String> ids=new HashSet<>(); for(int i=0;i<a.length();i++){Task t=Task.from(a.getJSONObject(i)); if(!t.title.isEmpty()&&ids.add(t.id))out.add(t);} return out; }
 static JSONArray encode(List<Task> ts) throws JSONException {JSONArray a=new JSONArray(); for(Task t:ts)a.put(t.json()); return a;}
 static void save(Context c,List<Task> ts){try{c.getSharedPreferences("comprioz",0).edit().putString("tasks",encode(ts).toString()).apply();}catch(JSONException e){throw new IllegalStateException(e);}}
 static void saveUser(Context c,List<Task> ts){
    Map<String,Task> previous=new HashMap<>(); for(Task t:load(c))previous.put(t.id,t);
    for(Task t:ts){Task old=previous.remove(t.id);
      if(old!=null&&old.due==t.due&&old.completedAt==0&&t.completedAt==0){t.advanceReminded|=old.advanceReminded;t.reminded|=old.reminded;}
      else ReminderReceiver.cancelTaskNotifications(c,t.id);
    }
    for(String id:previous.keySet())ReminderReceiver.cancelTaskNotifications(c,id);
    save(c,ts);
 }
 static void complete(Task t,long now){if(t.completedAt!=0)return; t.completedAt=now; t.xp=POINTS[t.priority]+(t.due>0&&now<=t.due?20:0);}
 static void reopen(Task t){t.completedAt=0;t.xp=0;t.reminded=false;t.advanceReminded=false;}
}
