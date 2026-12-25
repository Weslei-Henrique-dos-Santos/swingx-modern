package org.jdesktop.swingx.calendar;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.SortedSet;
import java.util.TimeZone;
import java.util.TreeSet;
import org.jdesktop.swingx.JXDatePicker;
import org.jdesktop.swingx.JXMonthView;

/**
 * Bidirectional adapter between legacy {@link java.util.Date} SwingX calendar APIs
 * ({@link JXDatePicker}, {@link JXMonthView}) and modern {@code java.time} types
 * ({@link LocalDate}, {@link LocalDateTime}).
 * <p>
 * Preserves 100% compatibility with existing {@link Date}-based SwingX code while offering
 * ergonomic {@code java.time} interoperability for Java 17+ applications.
 */
public final class JavaTimeDateAdapter {

	private JavaTimeDateAdapter() {}

	public static ZoneId toZoneId(TimeZone timeZone) {
		return timeZone != null ? timeZone.toZoneId() : ZoneId.systemDefault();
	}

	public static LocalDate toLocalDate(Date date) {
		return toLocalDate(date, ZoneId.systemDefault());
	}

	public static LocalDate toLocalDate(Date date, ZoneId zoneId) {
		if (date == null) {
			return null;
		}
		ZoneId zone = zoneId != null ? zoneId : ZoneId.systemDefault();
		return Instant.ofEpochMilli(date.getTime()).atZone(zone).toLocalDate();
	}

	public static LocalDateTime toLocalDateTime(Date date) {
		return toLocalDateTime(date, ZoneId.systemDefault());
	}

	public static LocalDateTime toLocalDateTime(Date date, ZoneId zoneId) {
		if (date == null) {
			return null;
		}
		ZoneId zone = zoneId != null ? zoneId : ZoneId.systemDefault();
		return Instant.ofEpochMilli(date.getTime()).atZone(zone).toLocalDateTime();
	}

	public static Date toDate(LocalDate localDate) {
		return toDate(localDate, ZoneId.systemDefault());
	}

	public static Date toDate(LocalDate localDate, ZoneId zoneId) {
		if (localDate == null) {
			return null;
		}
		ZoneId zone = zoneId != null ? zoneId : ZoneId.systemDefault();
		return Date.from(localDate.atStartOfDay(zone).toInstant());
	}

	public static Date toDate(LocalDateTime localDateTime) {
		return toDate(localDateTime, ZoneId.systemDefault());
	}

	public static Date toDate(LocalDateTime localDateTime, ZoneId zoneId) {
		if (localDateTime == null) {
			return null;
		}
		ZoneId zone = zoneId != null ? zoneId : ZoneId.systemDefault();
		return Date.from(localDateTime.atZone(zone).toInstant());
	}

	public static LocalDate getLocalDate(JXDatePicker picker) {
		if (picker == null) {
			return null;
		}
		return toLocalDate(picker.getDate(), toZoneId(picker.getTimeZone()));
	}

	public static void setLocalDate(JXDatePicker picker, LocalDate localDate) {
		if (picker == null) {
			return;
		}
		picker.setDate(toDate(localDate, toZoneId(picker.getTimeZone())));
	}

	public static LocalDateTime getLocalDateTime(JXDatePicker picker) {
		if (picker == null) {
			return null;
		}
		return toLocalDateTime(picker.getDate(), toZoneId(picker.getTimeZone()));
	}

	public static void setLocalDateTime(JXDatePicker picker, LocalDateTime localDateTime) {
		if (picker == null) {
			return;
		}
		picker.setDate(toDate(localDateTime, toZoneId(picker.getTimeZone())));
	}

	public static LocalDate getSelectionLocalDate(JXMonthView monthView) {
		if (monthView == null) {
			return null;
		}
		return toLocalDate(monthView.getSelectionDate(), toZoneId(monthView.getTimeZone()));
	}

	public static void setSelectionLocalDate(JXMonthView monthView, LocalDate localDate) {
		if (monthView == null) {
			return;
		}
		monthView.setSelectionDate(toDate(localDate, toZoneId(monthView.getTimeZone())));
	}

	public static SortedSet<LocalDate> getSelectionLocalDates(JXMonthView monthView) {
		SortedSet<LocalDate> result = new TreeSet<>();
		if (monthView == null) {
			return result;
		}
		ZoneId zone = toZoneId(monthView.getTimeZone());
		SortedSet<Date> dates = monthView.getSelection();
		if (dates != null) {
			for (Date d : dates) {
				LocalDate ld = toLocalDate(d, zone);
				if (ld != null) {
					result.add(ld);
				}
			}
		}
		return result;
	}
}
