package com.mclarkdev.tools.liblog.writer;

import java.io.PrintStream;
import java.net.URI;

import com.mclarkdev.tools.liblog.lib.LibLogMessage;
import com.mclarkdev.tools.liblog.lib.LibLogWriter;

/**
 * LibLog // LibLogConsoleWriter
 * 
 * Writes messages to STDOUT.
 */
public class LibLogConsoleWriter extends LibLogWriter {

	/**
	 * Identifies this writer for registration.
	 *
	 * @return the {@code console} scheme
	 */
	public static String scheme() {
		return "console";
	}

	private final PrintStream out;

	/**
	 * Captures the current standard output stream.
	 *
	 * @param uri console URI with optional debug formatting
	 */
	public LibLogConsoleWriter(URI uri) {
		super(uri);

		this.out = System.out;
	}

	@Override
	public void setup() {
	}

	/**
	 * Write log messages to the console. (stdout)
	 */
	@Override
	public void write(LibLogMessage message) {

		String logLine = (debug) ? //
				message.buildDebugLine() : message.buildLogLine();

		// Write to stream
		synchronized (out) {
			out.println(logLine);
		}
	}

	@Override
	public void shutdown() {
	}
}
