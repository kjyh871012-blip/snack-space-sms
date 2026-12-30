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
    check("결제 완료 게스트 전화번호: 01012345678",true);
    System.out.println("All 8 booking parser tests passed");
  }
}
