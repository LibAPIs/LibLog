package com.mclarkdev.tools.liblog.lib;

/**
 * LibLog // LibLogStream
 * 
 * @author Matthew R. Clark (MClarkDev.com, 2021-2026)
 */
public interface LibLogStream {

	/**
	 * The implemented stream write.
	 * 
	 * @param message the message to write
	 * @return write successful
	 */
	public abstract boolean write(String message);
}
