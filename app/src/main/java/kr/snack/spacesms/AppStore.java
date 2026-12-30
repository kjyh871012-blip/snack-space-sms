package kr.snack.spacesms;
import android.content.Context;
import android.content.SharedPreferences;
import java.security.MessageDigest;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
final class AppStore {
  static final String KEY_AUTO="auto", KEY_MESSAGE="message";
  static final String DEFAULT="안녕하세요. 공간 예약 안내입니다.\\n[공간 주소]\\n[출입 방법]\\n[문의 연락처]";
  static SharedPreferences pref(Context c){return c.getSharedPreferences("snack_sms",Context.MODE_PRIVATE);}
  static String message(Context c){return pref(c).getString(KEY_MESSAGE,DEFAULT).replace("\\n","\n");}
  static boolean validMessage(String s){return s!=null && !s.trim().isEmpty() && !s.contains("[") && !s.contains("]") && s.length()<=2000;}
  static String hash(String text){try{
    byte[] bytes=MessageDigest.getInstance("SHA-256").digest(text.getBytes(StandardCharsets.UTF_8));
    StringBuilder s=new StringBuilder(); for(byte b:bytes)s.append(String.format(Locale.US,"%02x",b&255));return s.toString();
  }catch(Exception e){throw new IllegalStateException(e);}}
  static synchronized boolean first(Context c,String key){
    SharedPreferences p=pref(c);if(p.getBoolean("sent_"+key,false))return false;
    return p.edit().putBoolean("sent_"+key,true).commit();
  }
  static void release(Context c,String key){pref(c).edit().remove("sent_"+key).apply();}
  static synchronized void log(Context c,String s){
    String prior=pref(c).getString("log","");
    String next=s+"\n"+prior;
    pref(c).edit().putString("log",next.substring(0,Math.min(next.length(),6000))).apply();
  }
}
