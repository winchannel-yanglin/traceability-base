package com.winchannel.traceability.business.util;

import org.apache.commons.io.IOUtils;

import java.io.*;
import java.net.*;
import java.nio.charset.Charset;
import java.nio.charset.UnsupportedCharsetException;
import java.util.List;

/**
 * <p>
 * IO Operation Utils
 * </p>
 *
 * @author IceWee
 * @see org.apache.commons.io.IOUtils
 */
public class IOUtil {

	private IOUtil() {
		super();
	}

	/**
	 * <p>
	 * Closes a URLConnection.
	 * </p>
	 * 
	 * @param conn the connection to close.
	 */
	public static void close(URLConnection conn) {
		IOUtils.close(conn);
	}

	/**
	 * <p>
	 * Unconditionally close a <code>Closeable</code>.
	 * </p>
	 * 
	 * <p>
	 * Equivalent to {@link Closeable#close()}, except any exceptions will be
	 * ignored. This is typically used in finally blocks.
	 * </p>
	 * 
	 * <p>
	 * Example code:
	 * 
	 * <pre>
	 * Closeable closeable = null;
	 * try {
	 * 	closeable = new FileReader("foo.txt");
	 * 	// process closeable
	 * 	closeable.close();
	 * } catch (Exception e) {
	 * 	// error handling
	 * } finally {
	 * 	IOUtil.close(closeable);
	 * }
	 * </pre>
	 * </p>
	 *
	 * @param closeable the object to close, may be null or already closed
	 */
	public static void close(Closeable closeable) {
		IOUtils.closeQuietly(closeable);
	}

	/**
	 * <p>
	 * Unconditionally close a <code>Socket</code>.
	 * </p>
	 * 
	 * <p>
	 * Equivalent to {@link Socket#close()}, except any exceptions will be
	 * ignored. This is typically used in finally blocks.
	 * </p>
	 * 
	 * <p>
	 * Example code:
	 * 
	 * <pre>
	 * Socket socket = null;
	 * try {
	 * 	socket = new Socket("http://www.foo.com/", 80);
	 * 	// process socket
	 * 	socket.close();
	 * } catch (Exception e) {
	 * 	// error handling
	 * } finally {
	 * 	IOUtils.close(socket);
	 * }
	 * </pre>
	 * </p>
	 *
	 * @param sock the Socket to close, may be null or already closed
	 */
	public static void close(Socket sock) {
		IOUtils.closeQuietly(sock);
	}

	/**
	 * <p>
	 * Unconditionally close a <code>ServerSocket</code>.
	 * </p>
	 * 
	 * <p>
	 * Equivalent to {@link ServerSocket#close()}, except any exceptions will be
	 * ignored. This is typically used in finally blocks.
	 * </p>
	 * 
	 * <p>
	 * Example code:
	 * 
	 * <pre>
	 * ServerSocket socket = null;
	 * try {
	 * 	socket = new ServerSocket();
	 * 	// process socket
	 * 	socket.close();
	 * } catch (Exception e) {
	 * 	// error handling
	 * } finally {
	 * 	IOUtils.closeQuietly(socket);
	 * }
	 * </pre>
	 * </p>
	 *
	 * @param sock the ServerSocket to close, may be null or already closed
	 */
	public static void close(ServerSocket sock) {
		IOUtils.closeQuietly(sock);
	}

	// read toByteArray
	// -----------------------------------------------------------------------
	/**
	 * <p>
	 * Get the contents of an <code>InputStream</code> as a <code>byte[]</code>.
	 * </p>
	 * 
	 * <p>
	 * This method buffers the input internally, so there is no need to use a
	 * <code>BufferedInputStream</code>.
	 * </p>
	 * 
	 * @param input the <code>InputStream</code> to read from
	 * @return the requested byte array
	 * @throws NullPointerException if the input is null
	 * @throws IOException if an I/O error occurs
	 */
	public static byte[] toByteArray(InputStream input) throws IOException {
		return IOUtils.toByteArray(input);
	}

	/**
	 * <p>
	 * Get the contents of a <code>Reader</code> as a <code>byte[]</code> using
	 * the default character encoding of the platform.
	 * </p>
	 * 
	 * <p>
	 * This method buffers the input internally, so there is no need to use a
	 * <code>BufferedReader</code>.
	 * </p>
	 * 
	 * @param input the <code>Reader</code> to read from
	 * @return the requested byte array
	 * @throws NullPointerException if the input is null
	 * @throws IOException if an I/O error occurs
	 */
	public static byte[] toByteArray(Reader input) throws IOException {
		return IOUtils.toByteArray(input);
	}

	/**
	 * <p>
	 * Get the contents of a <code>Reader</code> as a <code>byte[]</code> using
	 * the specified character encoding.
	 * </p>
	 * 
	 * <p>
	 * This method buffers the input internally, so there is no need to use a
	 * <code>BufferedReader</code>.
	 * </p>
	 * 
	 * @param input the <code>Reader</code> to read from
	 * @param encoding the encoding to use, null means platform default
	 * @return the requested byte array
	 * @throws NullPointerException if the input is null
	 * @throws IOException if an I/O error occurs
	 */
	public static byte[] toByteArray(Reader input, Charset encoding) throws IOException {
		return IOUtils.toByteArray(input, encoding);
	}

	/**
	 * <p>
	 * Get the contents of a <code>Reader</code> as a <code>byte[]</code> using
	 * the specified character encoding.
	 * </p>
	 * 
	 * <p>
	 * Character encoding names can be found at
	 * <a href="http://www.iana.org/assignments/character-sets">IANA</a>.
	 * </p>
	 * 
	 * <p>
	 * This method buffers the input internally, so there is no need to use a
	 * <code>BufferedReader</code>.
	 * </p>
	 * 
	 * @param input the <code>Reader</code> to read from
	 * @param encoding the encoding to use, null means platform default
	 * @return the requested byte array
	 * @throws NullPointerException if the input is null
	 * @throws IOException if an I/O error occurs
	 * @throws UnsupportedCharsetException thrown instead of
	 *             {@link UnsupportedEncodingException} in version 2.2 if the
	 *             encoding is not supported.
	 */
	public static byte[] toByteArray(Reader input, String encoding) throws IOException {
		return IOUtils.toByteArray(input, encoding);
	}

	/**
	 * <p>
	 * Get the contents of a <code>URI</code> as a <code>byte[]</code>.
	 * </p>
	 * 
	 * @param uri the <code>URI</code> to read
	 * @return the requested byte array
	 * @throws NullPointerException if the uri is null
	 * @throws IOException if an I/O exception occurs
	 */
	public static byte[] toByteArray(URI uri) throws IOException {
		return IOUtils.toByteArray(uri.toURL());
	}

	/**
	 * <p>
	 * Get the contents of a <code>URL</code> as a <code>byte[]</code>.
	 * </p>
	 * 
	 * @param url the <code>URL</code> to read
	 * @return the requested byte array
	 * @throws NullPointerException if the input is null
	 * @throws IOException if an I/O exception occurs
	 */
	public static byte[] toByteArray(URL url) throws IOException {
		return IOUtils.toByteArray(url);
	}

	/**
	 * <p>
	 * Get the contents of a <code>URLConnection</code> as a
	 * <code>byte[]</code>.
	 * </p>
	 * 
	 * @param urlConn the <code>URLConnection</code> to read
	 * @return the requested byte array
	 * @throws NullPointerException if the urlConn is null
	 * @throws IOException if an I/O exception occurs
	 */
	public static byte[] toByteArray(URLConnection urlConn) throws IOException {
		return IOUtils.toByteArray(urlConn);
	}

	// read char[]
	// -----------------------------------------------------------------------
	/**
	 * <p>
	 * Get the contents of an <code>InputStream</code> as a character array
	 * using the default character encoding of the platform.
	 * </p>
	 * 
	 * <p>
	 * This method buffers the input internally, so there is no need to use a
	 * <code>BufferedInputStream</code>.
	 * </p>
	 * 
	 * @param is the <code>InputStream</code> to read from
	 * @return the requested character array
	 * @throws NullPointerException if the input is null
	 * @throws IOException if an I/O error occurs
	 */
	public static char[] toCharArray(InputStream is) throws IOException {
		return IOUtils.toCharArray(is);
	}

	/**
	 * <p>
	 * Get the contents of an <code>InputStream</code> as a character array
	 * using the specified character encoding.
	 * </p>
	 * 
	 * <p>
	 * This method buffers the input internally, so there is no need to use a
	 * <code>BufferedInputStream</code>.
	 * </p>
	 * 
	 * @param is the <code>InputStream</code> to read from
	 * @param encoding the encoding to use, null means platform default
	 * @return the requested character array
	 * @throws NullPointerException if the input is null
	 * @throws IOException if an I/O error occurs
	 */
	public static char[] toCharArray(InputStream is, Charset encoding) throws IOException {
		return IOUtils.toCharArray(is, encoding);
	}

	/**
	 * <p>
	 * Get the contents of an <code>InputStream</code> as a character array
	 * using the specified character encoding.
	 * </p>
	 * 
	 * <p>
	 * Character encoding names can be found at
	 * <a href="http://www.iana.org/assignments/character-sets">IANA</a>.
	 * </p>
	 * 
	 * <p>
	 * This method buffers the input internally, so there is no need to use a
	 * <code>BufferedInputStream</code>.
	 * </p>
	 * 
	 * @param is the <code>InputStream</code> to read from
	 * @param encoding the encoding to use, null means platform default
	 * @return the requested character array
	 * @throws NullPointerException if the input is null
	 * @throws IOException if an I/O error occurs
	 * @throws UnsupportedCharsetException thrown instead of
	 *             {@link UnsupportedEncodingException} in version 2.2 if the
	 *             encoding is not supported.
	 */
	public static char[] toCharArray(InputStream is, String encoding) throws IOException {
		return IOUtils.toCharArray(is, encoding);
	}

	/**
	 * <p>
	 * Get the contents of a <code>Reader</code> as a character array.
	 * </p>
	 * 
	 * <p>
	 * This method buffers the input internally, so there is no need to use a
	 * <code>BufferedReader</code>.
	 * </p>
	 * 
	 * @param input the <code>Reader</code> to read from
	 * @return the requested character array
	 * @throws NullPointerException if the input is null
	 * @throws IOException if an I/O error occurs
	 */
	public static char[] toCharArray(Reader input) throws IOException {
		return IOUtils.toCharArray(input);
	}

	// read toString
	// -----------------------------------------------------------------------
	/**
	 * <p>
	 * Get the contents of an <code>InputStream</code> as a String using the
	 * default character encoding of the platform.
	 * </p>
	 * 
	 * <p>
	 * This method buffers the input internally, so there is no need to use a
	 * <code>BufferedInputStream</code>.
	 * </p>
	 * 
	 * @param input the <code>InputStream</code> to read from
	 * @return the requested String
	 * @throws NullPointerException if the input is null
	 * @throws IOException if an I/O error occurs
	 */
	public static String toString(InputStream input) throws IOException {
		return IOUtils.toString(input);
	}

	/**
	 * <p>
	 * Get the contents of an <code>InputStream</code> as a String using the
	 * specified character encoding.
	 * </p>
	 * 
	 * <p>
	 * This method buffers the input internally, so there is no need to use a
	 * <code>BufferedInputStream</code>.
	 * </p>
	 * 
	 * @param input the <code>InputStream</code> to read from
	 * @param encoding the encoding to use, null means platform default
	 * @return the requested String
	 * @throws NullPointerException if the input is null
	 * @throws IOException if an I/O error occurs
	 */
	public static String toString(InputStream input, Charset encoding) throws IOException {
		return IOUtils.toString(input, encoding);
	}

	/**
	 * <p>
	 * Get the contents of an <code>InputStream</code> as a String using the
	 * specified character encoding.
	 * </p>
	 * 
	 * <p>
	 * Character encoding names can be found at
	 * <a href="http://www.iana.org/assignments/character-sets">IANA</a>.
	 * </p>
	 * 
	 * <p>
	 * This method buffers the input internally, so there is no need to use a
	 * <code>BufferedInputStream</code>.
	 * </p>
	 * 
	 * @param input the <code>InputStream</code> to read from
	 * @param encoding the encoding to use, null means platform default
	 * @return the requested String
	 * @throws NullPointerException if the input is null
	 * @throws IOException if an I/O error occurs
	 * @throws UnsupportedCharsetException thrown instead of
	 *             {@link UnsupportedEncodingException} in version 2.2 if the
	 *             encoding is not supported.
	 */
	public static String toString(InputStream input, String encoding) throws IOException {
		return IOUtils.toString(input, encoding);
	}

	/**
	 * <p>
	 * Get the contents of a <code>Reader</code> as a String.
	 * </p>
	 * 
	 * <p>
	 * This method buffers the input internally, so there is no need to use a
	 * <code>BufferedReader</code>.
	 * </p>
	 * 
	 * @param input the <code>Reader</code> to read from
	 * @return the requested String
	 * @throws NullPointerException if the input is null
	 * @throws IOException if an I/O error occurs
	 */
	public static String toString(Reader input) throws IOException {
		return IOUtils.toString(input);
	}

	/**
	 * <p>
	 * Gets the contents at the given URI.
	 * </p>
	 * 
	 * @param uri The URI source.
	 * @return The contents of the URL as a String.
	 * @throws IOException if an I/O exception occurs.
	 */
	public static String toString(URI uri) throws IOException {
		return IOUtils.toString(uri);
	}

	/**
	 * <p>
	 * Gets the contents at the given URI.
	 * </p>
	 * 
	 * @param uri The URI source.
	 * @param encoding The encoding name for the URL contents.
	 * @return The contents of the URL as a String.
	 * @throws IOException if an I/O exception occurs.
	 */
	public static String toString(URI uri, Charset encoding) throws IOException {
		return IOUtils.toString(uri, encoding);
	}

	/**
	 * <p>
	 * Gets the contents at the given URI.
	 * </p>
	 * 
	 * @param uri The URI source.
	 * @param encoding The encoding name for the URL contents.
	 * @return The contents of the URL as a String.
	 * @throws IOException if an I/O exception occurs.
	 * @throws UnsupportedCharsetException thrown instead of
	 *             {@link UnsupportedEncodingException} in version 2.2 if the
	 *             encoding is not supported.
	 */
	public static String toString(URI uri, String encoding) throws IOException {
		return IOUtils.toString(uri, encoding);
	}

	/**
	 * <p>
	 * Gets the contents at the given URL.
	 * </p>
	 * 
	 * @param url The URL source.
	 * @return The contents of the URL as a String.
	 * @throws IOException if an I/O exception occurs.
	 */
	public static String toString(URL url) throws IOException {
		return IOUtils.toString(url);
	}

	/**
	 * <p>
	 * Gets the contents at the given URL.
	 * </p>
	 * 
	 * @param url The URL source.
	 * @param encoding The encoding name for the URL contents.
	 * @return The contents of the URL as a String.
	 * @throws IOException if an I/O exception occurs.
	 */
	public static String toString(URL url, Charset encoding) throws IOException {
		return IOUtils.toString(url, encoding);
	}

	/**
	 * <p>
	 * Gets the contents at the given URL.
	 * </p>
	 * 
	 * @param url The URL source.
	 * @param encoding The encoding name for the URL contents.
	 * @return The contents of the URL as a String.
	 * @throws IOException if an I/O exception occurs.
	 * @throws UnsupportedCharsetException thrown instead of
	 *             {@link UnsupportedEncodingException} in version 2.2 if the
	 *             encoding is not supported.
	 */
	public static String toString(URL url, String encoding) throws IOException {
		return IOUtils.toString(url, encoding);
	}

	/**
	 * <p>
	 * Get the contents of a <code>byte[]</code> as a String using the specified
	 * character encoding.
	 * </p>
	 * 
	 * <p>
	 * Character encoding names can be found at
	 * <a href="http://www.iana.org/assignments/character-sets">IANA</a>.
	 * </p>
	 * 
	 * @param input the byte array to read from
	 * @param encoding the encoding to use, null means platform default
	 * @return the requested String
	 * @throws NullPointerException if the input is null
	 * @throws IOException if an I/O error occurs (never occurs)
	 */
	public static String toString(byte[] input, String encoding) throws IOException {
		return IOUtils.toString(input, encoding);
	}

	// readLines
	// -----------------------------------------------------------------------
	/**
	 * <p>
	 * Get the contents of an <code>InputStream</code> as a list of Strings, one
	 * entry per line, using the default character encoding of the platform.
	 * </p>
	 * 
	 * <p>
	 * This method buffers the input internally, so there is no need to use a
	 * <code>BufferedInputStream</code>.
	 * </p>
	 *
	 * @param input the <code>InputStream</code> to read from, not null
	 * @return the list of Strings, never null
	 * @throws NullPointerException if the input is null
	 * @throws IOException if an I/O error occurs
	 */
	public static List<String> readLines(InputStream input) throws IOException {
		return IOUtils.readLines(input);
	}

	/**
	 * <p>
	 * Get the contents of an <code>InputStream</code> as a list of Strings, one
	 * entry per line, using the specified character encoding.
	 * </p>
	 * 
	 * <p>
	 * This method buffers the input internally, so there is no need to use a
	 * <code>BufferedInputStream</code>.
	 * </p>
	 *
	 * @param input the <code>InputStream</code> to read from, not null
	 * @param encoding the encoding to use, null means platform default
	 * @return the list of Strings, never null
	 * @throws NullPointerException if the input is null
	 * @throws IOException if an I/O error occurs
	 */
	public static List<String> readLines(InputStream input, Charset encoding) throws IOException {
		return IOUtils.readLines(input, encoding);
	}

	/**
	 * <p>
	 * Get the contents of an <code>InputStream</code> as a list of Strings, one
	 * entry per line, using the specified character encoding.
	 * </p>
	 * 
	 * <p>
	 * Character encoding names can be found at
	 * <a href="http://www.iana.org/assignments/character-sets">IANA</a>.
	 * </p>
	 * 
	 * <p>
	 * This method buffers the input internally, so there is no need to use a
	 * <code>BufferedInputStream</code>.
	 * </p>
	 * 
	 * @param input the <code>InputStream</code> to read from, not null
	 * @param encoding the encoding to use, null means platform default
	 * @return the list of Strings, never null
	 * @throws NullPointerException if the input is null
	 * @throws IOException if an I/O error occurs
	 * @throws UnsupportedCharsetException thrown instead of
	 *             {@link UnsupportedEncodingException} in version 2.2 if the
	 *             encoding is not supported.
	 */
	public static List<String> readLines(InputStream input, String encoding) throws IOException {
		return IOUtils.readLines(input, encoding);
	}

	/**
	 * <p>
	 * Get the contents of a <code>Reader</code> as a list of Strings, one entry
	 * per line.
	 * </p>
	 * 
	 * <p>
	 * This method buffers the input internally, so there is no need to use a
	 * <code>BufferedReader</code>.
	 * </p>
	 *
	 * @param input the <code>Reader</code> to read from, not null
	 * @return the list of Strings, never null
	 * @throws NullPointerException if the input is null
	 * @throws IOException if an I/O error occurs
	 */
	public static List<String> readLines(Reader input) throws IOException {
		return IOUtils.readLines(input);
	}

	// copy from InputStream
	// -----------------------------------------------------------------------
	/**
	 * <p>
	 * Copy bytes from an <code>InputStream</code> to an
	 * <code>OutputStream</code>.
	 * </p>
	 * 
	 * <p>
	 * This method buffers the input internally, so there is no need to use a
	 * <code>BufferedInputStream</code>.
	 * </p>
	 * 
	 * <p>
	 * Large streams (over 2GB) will return a bytes copied value of
	 * <code>-1</code> after the copy has completed since the correct number of
	 * bytes cannot be returned as an int. For large streams use the
	 * <code>copyLarge(InputStream, OutputStream)</code> method.
	 * </p>
	 * 
	 * @param input the <code>InputStream</code> to read from
	 * @param output the <code>OutputStream</code> to write to
	 * @return the number of bytes copied, or -1 if &gt; Integer.MAX_VALUE
	 * @throws NullPointerException if the input or output is null
	 * @throws IOException if an I/O error occurs
	 */
	public static int copy(InputStream input, OutputStream output) throws IOException {
		return IOUtils.copy(input, output);
	}

	/**
	 * <p>
	 * Copy bytes from a large (over 2GB) <code>InputStream</code> to an
	 * <code>OutputStream</code>.
	 * </p>
	 * 
	 * <p>
	 * This method buffers the input internally, so there is no need to use a
	 * <code>BufferedInputStream</code>.
	 * </p>
	 * 
	 * <p>
	 * The buffer size is given by {@link #}.
	 * </p>
	 * 
	 * @param input the <code>InputStream</code> to read from
	 * @param output the <code>OutputStream</code> to write to
	 * @return the number of bytes copied
	 * @throws NullPointerException if the input or output is null
	 * @throws IOException if an I/O error occurs
	 */
	public static long copyLarge(InputStream input, OutputStream output) throws IOException {
		return IOUtils.copyLarge(input, output);
	}

	/**
	 * <p>
	 * Copy bytes from an <code>InputStream</code> to chars on a
	 * <code>Writer</code> using the default character encoding of the platform.
	 * </p>
	 * 
	 * <p>
	 * This method buffers the input internally, so there is no need to use a
	 * <code>BufferedInputStream</code>.
	 * </p>
	 * 
	 * <p>
	 * This method uses {@link InputStreamReader}.
	 * </p>
	 *
	 * @param input the <code>InputStream</code> to read from
	 * @param output the <code>Writer</code> to write to
	 * @throws NullPointerException if the input or output is null
	 * @throws IOException if an I/O error occurs
	 */
	public static void copy(InputStream input, Writer output) throws IOException {
		IOUtils.copy(input, output);
	}

	// copy from Reader
	// -----------------------------------------------------------------------
	/**
	 * <p>
	 * Copy chars from a <code>Reader</code> to a <code>Writer</code>.
	 * </p>
	 * 
	 * <p>
	 * This method buffers the input internally, so there is no need to use a
	 * <code>BufferedReader</code>.
	 * </p>
	 * 
	 * <p>
	 * Large streams (over 2GB) will return a chars copied value of
	 * <code>-1</code> after the copy has completed since the correct number of
	 * chars cannot be returned as an int. For large streams use the
	 * <code>copyLarge(Reader, Writer)</code> method.
	 * </p>
	 *
	 * @param input the <code>Reader</code> to read from
	 * @param output the <code>Writer</code> to write to
	 * @return the number of characters copied, or -1 if &gt; Integer.MAX_VALUE
	 * @throws NullPointerException if the input or output is null
	 * @throws IOException if an I/O error occurs
	 */
	public static int copy(Reader input, Writer output) throws IOException {
		return IOUtils.copy(input, output);
	}

	/**
	 * <p>
	 * Copy chars from a large (over 2GB) <code>Reader</code> to a
	 * <code>Writer</code>.
	 * </p>
	 * 
	 * <p>
	 * This method buffers the input internally, so there is no need to use a
	 * <code>BufferedReader</code>.
	 * </p>
	 * 
	 * <p>
	 * The buffer size is given by {@link #}.
	 * </p>
	 *
	 * @param input the <code>Reader</code> to read from
	 * @param output the <code>Writer</code> to write to
	 * @return the number of characters copied
	 * @throws NullPointerException if the input or output is null
	 * @throws IOException if an I/O error occurs
	 */
	public static long copyLarge(Reader input, Writer output) throws IOException {
		return IOUtils.copyLarge(input, output);
	}

	/**
	 * <p>
	 * Copy chars from a <code>Reader</code> to bytes on an
	 * <code>OutputStream</code> using the default character encoding of the
	 * platform, and calling flush.
	 * </p>
	 * 
	 * <p>
	 * This method buffers the input internally, so there is no need to use a
	 * <code>BufferedReader</code>.
	 * </p>
	 * 
	 * <p>
	 * Due to the implementation of OutputStreamWriter, this method performs a
	 * flush.
	 * </p>
	 * 
	 * <p>
	 * This method uses {@link OutputStreamWriter}.
	 * </p>
	 *
	 * @param input the <code>Reader</code> to read from
	 * @param output the <code>OutputStream</code> to write to
	 * @throws NullPointerException if the input or output is null
	 * @throws IOException if an I/O error occurs
	 */
	public static void copy(Reader input, OutputStream output) throws IOException {
		IOUtils.copy(input, output);
	}

	/**
	 * <p>
	 * Copy chars from a <code>Reader</code> to bytes on an
	 * <code>OutputStream</code> using the specified character encoding, and
	 * calling flush.
	 * </p>
	 * 
	 * <p>
	 * This method buffers the input internally, so there is no need to use a
	 * <code>BufferedReader</code>.
	 * </p>
	 * 
	 * <p>
	 * Due to the implementation of OutputStreamWriter, this method performs a
	 * flush.
	 * </p>
	 * 
	 * <p>
	 * This method uses {@link OutputStreamWriter}.
	 * </p>
	 *
	 * @param input the <code>Reader</code> to read from
	 * @param output the <code>OutputStream</code> to write to
	 * @param encoding the encoding to use, null means platform default
	 * @throws NullPointerException if the input or output is null
	 * @throws IOException if an I/O error occurs
	 */
	public static void copy(Reader input, OutputStream output, Charset encoding) throws IOException {
		IOUtils.copy(input, output, encoding);
	}

	/**
	 * <p>
	 * Copy chars from a <code>Reader</code> to bytes on an
	 * <code>OutputStream</code> using the specified character encoding, and
	 * calling flush.
	 * </p>
	 * 
	 * <p>
	 * This method buffers the input internally, so there is no need to use a
	 * <code>BufferedReader</code>.
	 * <p>
	 * Character encoding names can be found at
	 * <a href="http://www.iana.org/assignments/character-sets">IANA</a>.
	 * <p>
	 * Due to the implementation of OutputStreamWriter, this method performs a
	 * flush.
	 * <p>
	 * This method uses {@link OutputStreamWriter}.
	 *
	 * @param input the <code>Reader</code> to read from
	 * @param output the <code>OutputStream</code> to write to
	 * @param encoding the encoding to use, null means platform default
	 * @throws NullPointerException if the input or output is null
	 * @throws IOException if an I/O error occurs
	 * @throws UnsupportedCharsetException thrown instead of
	 *             {@link UnsupportedEncodingException} in version 2.2 if the
	 *             encoding is not supported.
	 */
	public static void copy(Reader input, OutputStream output, String encoding) throws IOException {
		IOUtils.copy(input, output, encoding);
	}

	// content equals
	// -----------------------------------------------------------------------
	/**
	 * <p>
	 * Compare the contents of two Streams to determine if they are equal or
	 * not.
	 * </p>
	 * 
	 * <p>
	 * This method buffers the input internally using
	 * <code>BufferedInputStream</code> if they are not already buffered.
	 * </p>
	 *
	 * @param input1 the first stream
	 * @param input2 the second stream
	 * @return true if the content of the streams are equal or they both don't
	 *         exist, false otherwise
	 * @throws NullPointerException if either input is null
	 * @throws IOException if an I/O error occurs
	 */
	public static boolean contentEquals(InputStream input1, InputStream input2) throws IOException {
		return IOUtils.contentEquals(input1, input2);
	}

	/**
	 * <p>
	 * Compare the contents of two Readers to determine if they are equal or
	 * not.
	 * </p>
	 * 
	 * <p>
	 * This method buffers the input internally using
	 * <code>BufferedReader</code> if they are not already buffered.
	 * </p>
	 *
	 * @param input1 the first reader
	 * @param input2 the second reader
	 * @return true if the content of the readers are equal or they both don't
	 *         exist, false otherwise
	 * @throws NullPointerException if either input is null
	 * @throws IOException if an I/O error occurs
	 */
	public static boolean contentEquals(Reader input1, Reader input2) throws IOException {
		return IOUtils.contentEquals(input1, input2);
	}

}
