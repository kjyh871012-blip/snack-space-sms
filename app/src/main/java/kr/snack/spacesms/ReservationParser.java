package kr.snack.spacesms;

import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Only an explicit confirmed reservation with a uniquely labeled customer phone qualifies. */
public final class ReservationParser {
  private static final Pattern PHONE = Pattern.compile("(?<!\\d)010[ .-]?\\d{4}[ .-]?\\d{4}(?!\\d)");
  private static final Pattern CUSTOMER_PHONE = Pattern.compile("(?:예약자|게스트|고객)\\s*(?:의\\s*)?(?:연락처|전화번호|휴대전화|휴대폰|번호)\\s*[:：=-]?\\s*(010[ .-]?\\d{4}[ .-]?\\d{4})");
  private static final String[] CONFIRMED = {"예약확정","예약 확정","예약이 확정","예약완료","예약 완료","결제완료","결제 완료","결제가 완료"};
  private static final String[] EXCLUDED = {"예약취소","예약 취소","취소 완료","환불","결제대기","결제 대기","예약 요청","예약요청","예약 신청","예약신청","승인 대기","예약 변경","예약변경"};
  public static class Analysis {
    public final boolean eligible;
    public final String phone, reason;
    Analysis(boolean e, String p, String r) { eligible=e; phone=p; reason=r; }
  }
  public static Analysis parse(String text) {
    if(text==null || text.isBlank()) return new Analysis(false,null,"알림이 비어 있습니다.");
    for(String s: EXCLUDED) if(text.contains(s)) return new Analysis(false,null,"미확정·취소·변경 알림");
    boolean confirmed=false;
    for(String s: CONFIRMED) if(text.contains(s)) confirmed=true;
    if(!confirmed) return new Analysis(false,null,"예약 확정 표시 없음");
    Set<String> distinct=new HashSet<>();
    Matcher all=PHONE.matcher(text);
    while(all.find()) distinct.add(normalize(all.group()));
    if(distinct.size()!=1) return new Analysis(false,null,"고객 번호가 없거나 번호가 여러 개입니다.");
    Matcher customer=CUSTOMER_PHONE.matcher(text);
    if(!customer.find()) return new Analysis(false,null,"예약자 연락처 표시 없음");
    String phone=normalize(customer.group(1));
    if(!distinct.contains(phone)) return new Analysis(false,null,"예약자 번호 불일치");
    return new Analysis(true,phone,"예약 확정·예약자 번호 확인");
  }
  public static String normalize(String s){return s==null?"":s.replaceAll("[^0-9]","");}
  public static boolean valid(String s){return normalize(s).matches("010\\d{8}");}
  public static String masked(String s){String n=normalize(s);return n.length()==11?"010-****-"+n.substring(7):"(번호 없음)";}
}
