package kr.snack.spacesms;
import android.Manifest;
import android.app.PendingIntent;
import android.content.Intent;
import android.telephony.SubscriptionManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.telephony.SmsManager;
import java.util.ArrayList;
final class SmsDispatch {
  static String send(Context c,String phone,String message,String key){
    if(!ReservationParser.valid(phone))return "고객 번호 형식 오류";
    if(!AppStore.validMessage(message))return "문구 미완성";
    if(c.checkSelfPermission(Manifest.permission.SEND_SMS)!=PackageManager.PERMISSION_GRANTED)return "SMS 권한 없음";
    if(SubscriptionManager.getDefaultSmsSubscriptionId()<0){
      AppStore.log(c,"발송 보류: 기본 문자 SIM 확인 필요");return "기본 문자 SIM 확인 필요";
    }
    if(!AppStore.first(c,key)){AppStore.log(c,"중복 발송 방지");return "중복 발송 방지";}
    try {
      @SuppressWarnings("deprecation") SmsManager sms=SmsManager.getDefault();
      ArrayList<String> parts=sms.divideMessage(message);
      ArrayList<PendingIntent> sent=new ArrayList<>();
      for(int j=0;j<parts.size();j++){
        Intent report=new Intent(c,SentReceiver.class).setAction("kr.snack.SENT."+key+"."+j)
            .putExtra("part",ReservationParser.masked(phone)+" ("+(j+1)+"/"+parts.size()+")");
        sent.add(PendingIntent.getBroadcast(c,0,report,PendingIntent.FLAG_IMMUTABLE|PendingIntent.FLAG_ONE_SHOT));
      }
      if(parts.size()==1)sms.sendTextMessage(phone,null,message,sent.get(0),null);
      else sms.sendMultipartTextMessage(phone,null,parts,sent,null);
      String result="전송 요청: "+ReservationParser.masked(phone)+" (도착 여부 미확인)";
      AppStore.log(c,result);return result;
    }catch(Exception e){String result="전송 요청 실패 "+e.getClass().getSimpleName();AppStore.log(c,result);return result;}
  }
}
