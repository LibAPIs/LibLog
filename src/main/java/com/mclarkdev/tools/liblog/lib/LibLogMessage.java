package com.mclarkdev.tools.liblog.lib;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Map;

import com.mclarkdev.tools.liblog.LibLog;

/**
 * LibLog // LibLogMessage
 * 
 * @author Matthew R. Clark (MClarkDev.com, 2021-2026)
 */
public class LibLogMessage {

	/** Severity recorded with each message. */
	public enum LogLevel {
		/** Diagnostic details. */
		DEBUG,
		/** Informational event. */
		INFO,
		/** Potential problem. */
		WARN,
		/** Failure. */
		ERROR;
	}

	/** Shared timestamp formatter using {@code YYYYMMdd HH:mm:ss} (week-based year). */
	public static final SimpleDateFormat _DFORMAT = //
			new SimpleDateFormat("YYYYMMdd HH:mm:ss");

	private final long time;
	private final String stamp;

	private final LogLevel level;
	private final String facility;
	private final String message;
	private final Throwable tossed;

	private final String className;
	private final long classLine;

	private HashMap<String, String> extras;

	/**
	 * Build a new LibLogMessage.
	 * 
	 * @param level    severity of the event
	 * @param facility log facility
	 * @param message  log message
	 * @param tossed   optional throwable
	 */
	public LibLogMessage(LogLevel level, String facility, String message, Throwable tossed) {

		this.time = System.currentTimeMillis();
		this.stamp = _DFORMAT.format(time);

		this.level = level;
		this.facility = facility;
		this.tossed = tossed;
		this.extras = null;

		StackTraceElement[] trace = Thread.currentThread().getStackTrace();

		// get call trace
		for (int x = 2;; x++) {

			// first occurrence of not LibLog
			if (!trace[x].getClassName().equals(LibLog.class.getName())) {

				this.className = trace[x].getClassName();
				this.classLine = trace[x].getLineNumber();
				break;
			}
		}

		// build the message
		this.message = message + //
				((tossed != null) ? ("\n" + getLoggedThrowableString()) : "");
	}

	/**
	 * Returns the time-stamp of message generation.
	 * 
	 * @return creation time in milliseconds since the Unix epoch
	 */
	public long getTime() {
		return time;
	}

	/**
	 * Returns the time-stamp of message generation.
	 * 
	 * @return the timestamp
	 */
	public String getTimeStamp() {
		return stamp;
	}

	/**
	 * Returns the log level passed to the logger.
	 * 
	 * @return the log level
	 */
	public LogLevel getLoggedLevel() {
		return level;
	}

	/**
	 * Returns the log facility passed to the logger.
	 * 
	 * @return the facility
	 */
	public String getLoggedFacility() {
		return facility;
	}

	/**
	 * Returns the message including the stack trace when a throwable was supplied.
	 * 
	 * @return the message
	 */
	public String getLoggedMessage() {
		return message;
	}

	/**
	 * Returns the throwable passed to the logger.
	 * 
	 * @return the throwable
	 */
	public Throwable getLoggedThrowable() {
		return tossed;
	}

	/**
	 * Returns the logged throwable wrapped with header / footer.
	 * 
	 * @return formatted stack trace or {@code null} if no throwable was supplied
	 */
	public String getLoggedThrowableString() {
		if (tossed == null) {
			return null;
		}

		StringWriter sw = new StringWriter();
		try (PrintWriter pw = new PrintWriter(sw)) {
			tossed.printStackTrace(pw);
			return String.format(//
					" --- STACK BEGIN ---\n%s\n%s --- STACK END ---", //
					tossed.getClass().getName(), sw.toString());
		}
	}

	/**
	 * Returns the logged extras string for the message.
	 * 
	 * @return formatted fields or {@code null} if no fields were added
	 */
	public String getLoggedExtrasString() {
		if (extras == null) {
			return null;
		}

		String extraString = "";
		for (Map.Entry<String, String> entry : extras.entrySet()) {
			extraString += String.format(//
					" -- %s : %s\n", entry.getKey(), entry.getValue());
		}

		return extraString;
	}

	/**
	 * Returns the class name that invoked the log operation.
	 * 
	 * @return name of calling class
	 */
	public String getLoggedClassName() {
		return className;
	}

	/**
	 * Returns the line number that invoked the log operation.
	 * 
	 * @return line number in calling class
	 */
	public long getLoggedLineNumber() {
		return classLine;
	}

	/**
	 * Add optional key / value pairs to the message.
	 * 
	 * @param key   the message key
	 * @param value the message body
	 */
	public void addExtra(String key, String value) {
		if (extras == null) {
			extras = new HashMap<>();
		}

		extras.put(key, value);
	}

	/**
	 * Build a basic log line.
	 * 
	 * @return formatted log line
	 */
	public String buildLogLine() {
		return String.format(//
				" +%s - %s [ %s ] - %s", //
				stamp, level, facility, message);
	}

	/**
	 * Build a log line with debugging information.
	 * 
	 * @return formatted log line with debug information
	 */
	public String buildDebugLine() {
		return String.format(//
				" +%s - %s [ %s @ %s : %d ] - %s", //
				stamp, level, facility, className, classLine, message);
	}

	/**
	 * Returns the logged message.
	 */
	public String toString() {
		return getLoggedMessage();
	}

	/**
	 * Creates an exception with the logged text, including any formatted stack trace.
	 *
	 * @return a new runtime exception with no cause set
	 */
	public RuntimeException asException() {
		return asException(RuntimeException.class);
	}

	/**
	 * Constructs an exception from the logged text without setting its cause.
	 *
	 * @param <T> exception type to construct
	 * @param clazz class with a public single-String constructor
	 * @return a new exception containing the logged text
	 * @throws RuntimeException if the constructor cannot be found or invoked
	 */
	public <T extends Exception> T asException(Class<T> clazz) {
		try {
			return clazz.getConstructor(String.class).newInstance(getLoggedMessage());
		} catch (Exception e) {
			throw new RuntimeException(getLoggedMessage());
		}
	}
}
