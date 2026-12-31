package kr.snack.spacesms;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.provider.Settings;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
  private EditText template, phone;
  private Switch auto;
  private TextView status, history;
  private LinearLayout root;

  private int dp(int n){return (int)(n*getResources().getDisplayMetrics().density);}
  private TextView text(String s,int size){
    TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(0xff202734);
    t.setPadding(0,dp(8),0,dp(8));return t;
  }
  private void add(String s,int size){root.addView(text(s,size));}
  private void button(String s,View.OnClickListener action){
    Button b=new Button(this);b.setAllCaps(false);b.setText(s);b.setOnClickListener(action);root.addView(b);
  }
  private void notice(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
  private boolean smsAllowed(){return checkSelfPermission(Manifest.permission.SEND_SMS)==PackageManager.PERMISSION_GRANTED;}
  private boolean listenerAllowed(){
    String setting=Settings.Secure.getString(getContentResolver(),"enabled_notification_listeners");
    return setting!=null && setting.contains(getPackageName());
  }
  private void refresh(){
    if(status==null)return;
    status.setText("문자 권한: "+(smsAllowed()?"허용":"미허용")+
      " / 알림 접근: "+(listenerAllowed()?"허용":"미허용")+
      "\n자동발송: "+(AppStore.pref(this).getBoolean(AppStore.KEY_AUTO,false)?"켜짐":"꺼짐"));
    history.setText(AppStore.pref(this).getString("log","아직 기록이 없습니다."));
  }
  @Override public void onCreate(Bundle b){
    super.onCreate(b);
    ScrollView scroll=new ScrollView(this);
    root=new LinearLayout(this);
    root.setOrientation(LinearLayout.VERTICAL);
    root.setPadding(dp(18),dp(20),dp(18),dp(30));
    root.setBackgroundColor(0xfff7f8fb);
    scroll.setOnApplyWindowInsetsListener((v,i)->{
      v.setPadding(i.getSystemWindowInsetLeft(),i.getSystemWindowInsetTop(),
          i.getSystemWindowInsetRight(),i.getSystemWindowInsetBottom());return i;
    });
    scroll.addView(root);setContentView(scroll);
    add("SNACK 공간예약 자동문자",24);
    add("스페이스클라우드 호스트 앱의 알림을 읽는 실험용 버전입니다. 실제 연동은 아직 검증되지 않았습니다.",13);
    status=text("",14);root.addView(status);
    button("1. SMS 권한 허용",v->{
      if(!smsAllowed())requestPermissions(new String[]{Manifest.permission.SEND_SMS},101);
      else notice("이미 허용되었습니다.");
    });
    button("2. 알림 접근 권한 설정",v->startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)));
    add("3. 보낼 안내문",19);
    add("대괄호 항목을 실제 문구로 바꾸세요. 완성되지 않으면 자동발송을 켤 수 없습니다.",12);
    template=new EditText(this);
    template.setText(AppStore.message(this));
    template.setMinLines(6);template.setGravity(Gravity.TOP);
    template.setTextSize(15);template.setBackgroundColor(Color.WHITE);
    root.addView(template);
    button("안내문 저장",v->{
      String s=template.getText().toString();
      AppStore.pref(this).edit().putString(AppStore.KEY_MESSAGE,s).apply();
      if(!AppStore.validMessage(s)){
        AppStore.pref(this).edit().putBoolean(AppStore.KEY_AUTO,false).apply();
        auto.setChecked(false);
        notice("대괄호를 없애고 실제 내용을 입력하세요.");
      }else notice("저장되었습니다.");
      refresh();
    });
    add("4. 자동발송",19);
    auto=new Switch(this);
    auto.setText("예약 확정 · 예약번호 · 예약자 연락처 확인 시 발송");
    auto.setChecked(AppStore.pref(this).getBoolean(AppStore.KEY_AUTO,false));
    root.addView(auto);
    auto.setOnCheckedChangeListener((button,checked)->{
      boolean saved=AppStore.pref(this).getBoolean(AppStore.KEY_AUTO,false);
      if(checked==saved)return;
      if(!checked){AppStore.pref(this).edit().putBoolean(AppStore.KEY_AUTO,false).apply();refresh();return;}
      if(!AppStore.pref(this).getBoolean("sample",false)){
        auto.setChecked(false);
        new AlertDialog.Builder(this).setTitle("먼저 실제 알림을 확인하세요")
          .setMessage("자동발송을 끈 상태에서 실제 예약 확정 알림이 와야 합니다. 최근 기록의 번호 끝자리와 예약 정보를 대조하세요. 예시 분석은 인정되지 않습니다.")
          .setPositiveButton("확인",null).show();return;
      }
      if(!smsAllowed()||!listenerAllowed()||!AppStore.validMessage(AppStore.message(this))){
        auto.setChecked(false);
        new AlertDialog.Builder(this).setTitle("활성화 불가")
          .setMessage("권한을 허용하고 안내문을 완성하여 저장하세요.")
          .setPositiveButton("확인",null).show();
        return;
      }
      auto.setChecked(false);
      new AlertDialog.Builder(this).setTitle("실제 고객에게 문자 자동발송?")
        .setMessage("예약 확정 알림에서 고객 번호를 정확히 찾은 경우에만 전송을 시도합니다. 문자 요금이 발생할 수 있습니다. 실제 예약자 번호와 기록을 대조했고 본인 문자 수신도 확인했나요?")
        .setPositiveButton("확인했고 활성화",(d,w)->{
          AppStore.pref(this).edit().putBoolean(AppStore.KEY_AUTO,true).apply();
          auto.setChecked(true);refresh();
        }).setNegativeButton("취소",null).show();
    });
    add("5. 테스트",19);
    add("본인 번호만 입력하세요. 긴 문자는 여러 건으로 나뉘어 과금될 수 있습니다.",13);
    button("예시 예약 알림 분석 (문자 발송 없음)",v->{
      ReservationParser.Analysis a=ReservationParser.parse("예약 확정 예약자 연락처: 010-1234-5678");
      new AlertDialog.Builder(this).setMessage(a.reason+" / "+ReservationParser.masked(a.phone))
        .setPositiveButton("확인",null).show();
    });
    phone=new EditText(this);
    phone.setHint("내 전화번호 01012345678");
    phone.setInputType(android.text.InputType.TYPE_CLASS_PHONE);
    root.addView(phone);
    button("내 번호로 테스트 문자 보내기",v->{
      String p=ReservationParser.normalize(phone.getText().toString());
      String msg=template.getText().toString();
      if(!ReservationParser.valid(p)||!AppStore.validMessage(msg)||!smsAllowed()){
        notice("번호·문구·권한을 확인하세요.");return;
      }
      new AlertDialog.Builder(this).setTitle("실제 문자 발송 확인")
        .setMessage(p+" (본인 번호)로 전송할까요? 통신사 요금이 발생할 수 있습니다.")
        .setNegativeButton("취소",null).setPositiveButton("발송",(d,w)->{
          notice(SmsDispatch.send(this,p,msg,AppStore.hash("manual|"+p+"|"+System.currentTimeMillis())));
          refresh();
        }).show();
    });
    add("6. 최근 기록",19);
    button("기록 새로고침",v->refresh());
    history=text("",12);history.setBackgroundColor(Color.WHITE);root.addView(history);
    add("주의: 예약 알림에 고객 전화번호가 없다면 이 앱으로는 자동발송할 수 없습니다.",13);
    refresh();
  }
  @Override protected void onResume(){super.onResume();refresh();}
  @Override public void onRequestPermissionsResult(int code,String[] perms,int[] results){
    super.onRequestPermissionsResult(code,perms,results);refresh();
  }
}
