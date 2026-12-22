import com.compsavvy.comprioz.ReminderPolicy;
import static com.compsavvy.comprioz.ReminderPolicy.Event.*;
public class ReminderPolicyTest {
 public static void main(String[] args) {
  long due=100_000_000L, h=3_600_000L;
  check(ReminderPolicy.next(due,0,false,false,due-2*h)==due-h,"one hour before");
  check(ReminderPolicy.event(due,0,false,false,due-h-1)==NONE,"not early");
  check(ReminderPolicy.event(due,0,false,false,due-h)==ADVANCE,"advance");
  check(ReminderPolicy.event(due,0,false,false,due-20*60_000L)==ADVANCE,"late-created task");
  check(ReminderPolicy.next(due,0,true,false,due-h)==due,"next deadline");
  check(ReminderPolicy.event(due,0,true,false,due-h)==NONE,"no duplicate");
  check(ReminderPolicy.event(due,0,false,false,due)==DUE,"skip stale advance");
  check(ReminderPolicy.event(due,0,true,false,due+1)==DUE,"deadline");
  check(ReminderPolicy.next(due,0,true,true,due)==Long.MAX_VALUE,"no duplicate deadline");
  check(ReminderPolicy.event(due,due-h,false,false,due)==NONE,"completed");
  check(ReminderPolicy.next(0,0,false,false,due)==Long.MAX_VALUE,"unscheduled");
  check(ReminderPolicy.next(due+2*h,0,false,false,due)==due+h,"rescheduled");
  System.out.println("PASS: 12 reminder timing checks");
 }
 static void check(boolean b,String message){if(!b)throw new AssertionError(message);}
}
