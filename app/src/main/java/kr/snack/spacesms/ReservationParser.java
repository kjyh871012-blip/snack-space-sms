package kr.snack.spacesms;

import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Only an explicit confirmed reservation with a uniquely labeled customer phone qualifies. */
public final class ReservationParser {
  private static final Pattern PHONE = Pattern.compile("(?<!\\d)010[ .-]?\\d{4}[ .-]?\\d{4}(?!\\d)");
  private static final Pattern CUSTOMER_PHONE = Pattern.compile("(?:예약자|게스트|고객)\\s*(?:의\\s*)?(?:연락처|전화번호|휴대전화|휴대폰|번호)\\s*[:：=-]?\\s*(010[ .-]?\\d{4}[ .-]?\\d{4})");
  private static final Pattern CONFIRMED = Pattern.compile(
      "(?:^|[\\s\\[(:：])예약이?\\s*확정(?:되었습니다|됐습니다|되었어요|됐어요|완료)?(?=$|[\\s.!\\]:：)])");
  private static final Pattern EXCLUDED = Pattern.compile(
      "취소|환불|신청|변경|요청|대기|보류|거절|실패|미확정|예정|불가|만료|아님|아닙|않|필요|가능|해제|확정전|확정후|확정취소");
  private static final Pattern ID = Pattern.compile(
      "(?:^|[\\s\\[])예약\\s*(?:번호|[Ii][Dd])\\s*[:：#]\\s*([a-zA-Z0-9]+(?:-[a-zA-Z0-9]+)*)(?=$|[\\s\\],])");
  public static String bookingId(String text) {
    Matcher ids=ID.matcher(text);
    String result=null;
    while(ids.find()){
      String id=ids.group(1);
      if(id.length()<4 || id.length()>64 || !id.matches(".*[0-9].*") || valid(id)
          || (result!=null && !result.equals(id))) return null;
      result=id;
    }
    return result;
  }
  public static class Analysis {
    public final boolean eligible;
    public final String phone, reason;
    Analysis(boolean e, String p, String r) { eligible=e; phone=p; reason=r; }
  }
  public static Analysis parse(String text) {
    if(text==null || text.trim().isEmpty()) return new Analysis(false,null,"알림이 비어 있습니다.");
    if(EXCLUDED.matcher(text.replaceAll("\\s+","")).find()) return new Analysis(false,null,"미확정·취소·변경 알림");
    if(!CONFIRMED.matcher(text).find()) return new Analysis(false,null,"예약 확정 표시 없음");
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
