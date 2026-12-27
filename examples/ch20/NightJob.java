// "Each night at 2:30" does not exist on each day.
import java.time.*;

void main() {
    var zone = ZoneId.of("America/New_York");
    var march14 = LocalDate.of(2027, 3, 14);               // The clock jumps from 2:00 to 3:00
    IO.println(ZonedDateTime.of(march14, LocalTime.of(2, 30), zone));
    // => 2027-03-14T03:30-04:00[America/New_York]

    var november7 = LocalDate.of(2027, 11, 7);             // 1:30 comes two times
    var first = ZonedDateTime.of(november7, LocalTime.of(1, 30), zone);
    IO.println(first);
    // => 2027-11-07T01:30-04:00[America/New_York]
    IO.println(first.plusHours(1));
    // => 2027-11-07T01:30-05:00[America/New_York]
}
