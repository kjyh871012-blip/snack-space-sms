package kr.snack.spacesms;
import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.telephony.SmsManager;

public class SentReceiver extends BroadcastReceiver {
  @Override public void onReceive(Context c, Intent i){
    int code=getResultCode();
    String result;
    switch(code){
      case Activity.RESULT_OK: result="발신 성공 (수신 미확인)";break;
      case SmsManager.RESULT_ERROR_RADIO_OFF: result="발신 실패 · 무선 꺼짐";break;
      case SmsManager.RESULT_ERROR_NO_SERVICE: result="발신 실패 · 통신 불가";break;
      default: result="발신 실패 · 코드 "+code;
    }
    AppStore.log(c,result+" "+i.getStringExtra("part"));
  }
}
