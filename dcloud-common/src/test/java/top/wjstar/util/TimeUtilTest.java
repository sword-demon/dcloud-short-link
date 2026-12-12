package top.wjstar.util;

import org.junit.Test;

import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class TimeUtilTest {

    @Test
    public void remainingSecondsMatchNextLocalMidnight() {
        Date now = new Date();
        Date epoch = new Date(0L);

        assertEquals(expectedSeconds(now), TimeUtil.getRemainSecondsOneDay(now).intValue());
        assertEquals(expectedSeconds(epoch), TimeUtil.getRemainSecondsOneDay(epoch).intValue());
    }

    @Test
    public void remainingSecondsStayWithinOneDay() {
        int seconds = TimeUtil.getRemainSecondsOneDay(new Date());

        assertTrue(seconds > 0);
        assertTrue(seconds <= 86400);
    }

    private static int expectedSeconds(Date currentDate) {
        Calendar calendar = Calendar.getInstance(TimeZone.getDefault());
        calendar.setTime(currentDate);
        calendar.add(Calendar.DAY_OF_YEAR, 1);
        calendar.set(Calendar.HOUR_OF_DAY, 0);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return (int) ((calendar.getTimeInMillis() - currentDate.getTime()) / 1000);
    }
}
