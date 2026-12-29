package com.mclarkdev.tools.liblog.lib;

import java.net.URI;
import java.util.Queue;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * LibLog // LibLogCachedLogWriter
 * 
 * @author Matthew R. Clark (MClarkDev.com, 2021-2026)
 */
public abstract class LibLogCachedLogWriter extends LibLogWriter {

	private static final int FLUSH_DELAY = 1000;

	// The log stream
	/** Destination for queued log lines. */
	protected final LibLogStream stream;

	// Max number of messages to cache
	/** Maximum number of lines retained before the oldest is dropped. */
	protected final int messageCacheMax;

	// The log message cache
	/** Pending lines in submission order. */
	protected final Queue<String> messageCache;

	// Counters for processed / dropped
	private long messagesProcessed = 0;
	private long messagesDropped = 0;

	// Cache flushing thread
	private final Thread flushThread = new Thread() {
		long next = 0;

		public void run() {
			setName(String.format(//
					"LibLogCachedWriter:LogSend (%s)", uri.toString()));

			while (!isInterrupted()) {
				try {

					// Wait for next flush loop
					while (next > System.currentTimeMillis()) {
						Thread.sleep(10);
					}

					// Determine next start time
					next = System.currentTimeMillis() + FLUSH_DELAY;

					// Do the flush
					flush();

				} catch (InterruptedException e) {
					return;
				}
			}
		}
	};

	/**
	 * Creates a queue for up to 500,000 lines. Call {@link #setup()} to start
	 * periodic flushing. Shutdown stops the worker without a final flush.
	 *
	 * @param uri writer destination and formatting options
	 * @param stream destination for formatted lines
	 */
	public LibLogCachedLogWriter(URI uri, LibLogStream stream) {
		super(uri);

		// The log stream
		this.stream = stream;

		// Setup log cache
		this.messageCache = new ConcurrentLinkedQueue<>();
		this.messageCacheMax = 500000;
	}

	@Override
	public void setup() {
		this.flushThread.start();
	}

	@Override
	public void shutdown() {
		try {
			this.flushThread.interrupt();
			this.flushThread.join();
		} catch (InterruptedException e) {
		} finally {
			System.gc();
		}
	}

	/**
	 * Returns the current number of messages in the cache.
	 * 
	 * @return size of the cache
	 */
	public int getMessagesCached() {
		return messageCache.size();
	}

	/**
	 * Returns the number of messages processed through the cache.
	 * 
	 * @return number of messages processed
	 */
	public long getMessagesProcessed() {
		return messagesProcessed;
	}

	/**
	 * Returns the number of messages dropped when the queue exceeded its limit.
	 * 
	 * @return number of messages dropped
	 */
	public long getMessagesDropped() {
		return messagesDropped;
	}

	/**
	 * Add a message to the cache.
	 * 
	 * @param logLine the message to cache
	 */
	public void cache(String logLine) {

		synchronized (messageCache) {
			messageCache.add(logLine);
			if (messageCache.size() > messageCacheMax) {
				messageCache.remove();
				messagesDropped++;
			}
		}
	}

	/**
	 * Writes queued lines in order, stopping when the stream rejects a line.
	 *
	 * @return {@code true} if drained, or {@code false} if a write failed
	 *         and the rejected line remains queued for retry
	 */
	public synchronized boolean flush() {

		// while the queue has messages
		while (!messageCache.isEmpty()) {

			// try to write the first message
			if (!stream.write(messageCache.peek())) {
				return false;
			}

			// remove the message
			messageCache.remove();
			messagesProcessed++;
		}

		return true;
	}

	/**
	 * Basic writer, build and cache the log line.
	 */
	@Override
	public void write(LibLogMessage message) {
		String logLine = (debug) ? //
				message.buildDebugLine() : message.buildLogLine();
		cache(logLine);
	}
}
