package kr.snack.spacesms;
import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.telephony.SmsManager;
import java.util.ArrayList;
final class SmsDispatch {
  static String send(Context c,String phone,String message,String key){
    if(!ReservationParser.valid(phone))return "고객 번호 형식 오류";
    if(!AppStore.validMessage(message))return "문구 미완성";
    if(c.checkSelfPermission(Manifest.permission.SEND_SMS)!=PackageManager.PERMISSION_GRANTED)return "SMS 권한 없음";
    if(!AppStore.first(c,key))return "중복 발송 방지";
    try {
      @SuppressWarnings("deprecation") SmsManager sms=SmsManager.getDefault();
      ArrayList<String> parts=sms.divideMessage(message);
      if(parts.size()==1)sms.sendTextMessage(phone,null,message,null,null);
      else sms.sendMultipartTextMessage(phone,null,parts,null,null);
      String result="전송 요청: "+ReservationParser.masked(phone)+" (도착 여부 미확인)";
      AppStore.log(c,result);return result;
    }catch(Exception e){AppStore.release(c,key);String result="전송 요청 실패 "+e.getClass().getSimpleName();AppStore.log(c,result);return result;}
  }
}
