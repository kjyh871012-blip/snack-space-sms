package kr.snack.spacesms;
import android.app.Notification;
import android.os.Bundle;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
public class BookingNotificationListener extends NotificationListenerService {
  private static final String HOST_PACKAGE="com.spacecloud.partner";
  private static String safe(CharSequence s){return s==null?"":s.toString();}
  @Override public void onNotificationPosted(StatusBarNotification sbn) {
    if(!HOST_PACKAGE.equals(sbn.getPackageName()))return;
    Notification n=sbn.getNotification();if(n==null||n.extras==null||(n.flags & Notification.FLAG_GROUP_SUMMARY)!=0)return;
    Bundle b=n.extras;
    StringBuilder content=new StringBuilder(safe(b.getCharSequence(Notification.EXTRA_TITLE)))
      .append("\n").append(safe(b.getCharSequence(Notification.EXTRA_TEXT)))
      .append("\n").append(safe(b.getCharSequence(Notification.EXTRA_BIG_TEXT)));
    CharSequence[] lines=b.getCharSequenceArray(Notification.EXTRA_TEXT_LINES);
    if(lines!=null)for(CharSequence s:lines)content.append("\n").append(safe(s));
    String all=content.toString();
    if(!all.contains("예약")&&!all.contains("결제"))return;
    ReservationParser.Analysis a=ReservationParser.parse(all);
    if(!a.eligible){AppStore.log(this,"발송 보류: "+a.reason);return;}
    String id=ReservationParser.bookingId(all);
    if(id==null){
      AppStore.log(this,"발송 보류: 예약번호 확인 불가 "+ReservationParser.masked(a.phone));return;
    }
    String key=AppStore.hash("booking|"+id);
    if(!AppStore.pref(this).getBoolean(AppStore.KEY_AUTO,false)){
      AppStore.first(this,key);
      AppStore.pref(this).edit().putBoolean("sample",true).apply();
      AppStore.log(this,"예약 알림 인식 "+ReservationParser.masked(a.phone)+" (자동발송 OFF)");return;
    }
    SmsDispatch.send(this,a.phone,AppStore.message(this),key);
  }
}
