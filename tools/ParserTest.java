import kr.snack.spacesms.ReservationParser;
public class ParserTest {
  static void check(String s,boolean wanted) {
    boolean actual=ReservationParser.parse(s).eligible;
    if(actual!=wanted) throw new AssertionError("case failed: "+s+" actual="+actual);
  }
  public static void main(String[] args){
    check("예약 확정 예약자 연락처: 010-1234-5678",true);
    check("예약 확정 010-1234-5678",false);
    check("예약 확정",false);
    check("예약 신청 예약자 연락처: 010-1234-5678",false);
    check("예약 취소 예약 확정 예약자 연락처: 010-1234-5678",false);
    check("예약 확정 예약자 연락처: 010-1234-5678 담당자: 010-2222-3333",false);
    check("예약자 연락처: 010-1234-5678",false);
    check("결제 완료 게스트 전화번호: 01012345678",false);
    String guest=" 예약자 연락처: 010-1234-5678";
    check("예약이 확정되었습니다."+guest,true);
    check("예약 확정 대기"+guest,false);
    check("예약이 취소되었습니다. 예약 확정"+guest,false);
    check("예약 확정 예정"+guest,false);
    check("예약 확정되지 않았습니다"+guest,false);
    check("예약 확정"+guest+"9",false);
    check("예약 확정 고객 연락처: 010-****-5678",false);
    check(null,false);
    if(!"AB-1234".equals(ReservationParser.bookingId("예약번호: AB-1234\n예약 ID: AB-1234"))) throw new AssertionError("ID");
    if(ReservationParser.bookingId("예약번호: 1234 예약번호: 5678")!=null) throw new AssertionError("mixed");
    if(ReservationParser.bookingId(guest)!=null) throw new AssertionError("missing");
    System.out.println("All 19 booking parser checks passed");
  }
}
