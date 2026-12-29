package com.mclarkdev.tools.liblog.writer;

import java.net.SocketException;
import java.net.URI;
import java.net.UnknownHostException;

import com.mclarkdev.tools.liblog.lib.LibLogCachedLogWriter;
import com.mclarkdev.tools.liblog.lib.LibLogTCPStream;

/**
 * LibLog // LibLogTCPWriter
 * 
 * Writes log messages to a TCP server.
 * 
 * Messages are buffered if not transmitted.
 */
public class LibLogTCPWriter extends LibLogCachedLogWriter {

	/**
	 * Identifies this writer for registration.
	 *
	 * @return the {@code tcp} scheme
	 */
	public static String scheme() {
		return "tcp";
	}

	/**
	 * Resolves the host now and connects when the queue first flushes a line.
	 *
	 * @param uri TCP destination with host and port
	 * @throws UnknownHostException if host lookup fails
	 * @throws SocketException declared for compatibility, socket creation is deferred
	 */
	public LibLogTCPWriter(URI uri) //
			throws UnknownHostException, SocketException {
		super(uri, new LibLogTCPStream(uri));
	}
}
