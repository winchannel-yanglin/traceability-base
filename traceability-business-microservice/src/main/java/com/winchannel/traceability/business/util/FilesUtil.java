package com.winchannel.traceability.business.util;

import org.apache.commons.io.FileExistsException;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.FilenameUtils;

import java.io.*;
import java.net.URL;
import java.nio.charset.Charset;
import java.nio.charset.UnsupportedCharsetException;
import java.util.Collection;
import java.util.List;

/**
 * <p>
 * File Operation Utils
 * </p>
 *
 * @author IceWee
 * @see org.apache.commons.io.FileUtils
 * @see org.apache.commons.io.FilenameUtils
 */
public class FilesUtil {

	private FilesUtil() {
		super();
	}

	/**
	 * Returns the path to the system temporary directory.
	 *
	 * @return the path to the system temporary directory.
	 */
	public static String getTempDirectoryPath() {
		return FileUtils.getTempDirectoryPath();
	}

	/**
	 * Returns a {@link File} representing the system temporary directory.
	 *
	 * @return the system temporary directory.
	 */
	public static File getTempDirectory() {
		return FileUtils.getTempDirectory();
	}

	/**
	 * Returns the path to the user's home directory.
	 *
	 * @return the path to the user's home directory.
	 */
	public static String getUserDirectoryPath() {
		return FileUtils.getUserDirectoryPath();
	}

	/**
	 * Returns a {@link File} representing the user's home directory.
	 *
	 * @return the user's home directory.
	 */
	public static File getUserDirectory() {
		return FileUtils.getUserDirectory();
	}

	/**
	 * Opens a {@link FileInputStream} for the specified file, providing better
	 * error messages than simply calling
	 * <code>new FileInputStream(file)</code>.
	 * <p>
	 * At the end of the method either the stream will be successfully opened,
	 * or an exception will have been thrown.
	 * <p>
	 * An exception is thrown if the file does not exist. An exception is thrown
	 * if the file object exists but is a directory. An exception is thrown if
	 * the file exists but cannot be read.
	 *
	 * @param file the file to open for input, must not be {@code null}
	 * @return a new {@link FileInputStream} for the specified file
	 * @throws FileNotFoundException if the file does not exist
	 * @throws IOException if the file object is a directory
	 * @throws IOException if the file cannot be read
	 */
	public static FileInputStream openInputStream(File file) throws IOException {
		return FileUtils.openInputStream(file);
	}

	/**
	 * Opens a {@link FileOutputStream} for the specified file, checking and
	 * creating the parent directory if it does not exist.
	 * <p>
	 * At the end of the method either the stream will be successfully opened,
	 * or an exception will have been thrown.
	 * <p>
	 * The parent directory will be created if it does not exist. The file will
	 * be created if it does not exist. An exception is thrown if the file
	 * object exists but is a directory. An exception is thrown if the file
	 * exists but cannot be written to. An exception is thrown if the parent
	 * directory cannot be created.
	 *
	 * @param file the file to open for output, must not be {@code null}
	 * @return a new {@link FileOutputStream} for the specified file
	 * @throws IOException if the file object is a directory
	 * @throws IOException if the file cannot be written to
	 * @throws IOException if a parent directory needs creating but that fails
	 */
	public static FileOutputStream openOutputStream(File file) throws IOException {
		return FileUtils.openOutputStream(file);
	}

	/**
	 * Opens a {@link FileOutputStream} for the specified file, checking and
	 * creating the parent directory if it does not exist.
	 * <p>
	 * At the end of the method either the stream will be successfully opened,
	 * or an exception will have been thrown.
	 * <p>
	 * The parent directory will be created if it does not exist. The file will
	 * be created if it does not exist. An exception is thrown if the file
	 * object exists but is a directory. An exception is thrown if the file
	 * exists but cannot be written to. An exception is thrown if the parent
	 * directory cannot be created.
	 *
	 * @param file the file to open for output, must not be {@code null}
	 * @param append if {@code true}, then bytes will be added to the end of the
	 *            file rather than overwriting
	 * @return a new {@link FileOutputStream} for the specified file
	 * @throws IOException if the file object is a directory
	 * @throws IOException if the file cannot be written to
	 * @throws IOException if a parent directory needs creating but that fails
	 */
	public static FileOutputStream openOutputStream(File file, boolean append) throws IOException {
		return FileUtils.openOutputStream(file, append);
	}

	/**
	 * Implements the same behaviour as the "touch" utility on Unix. It creates
	 * a new file with size 0 or, if the file exists already, it is opened and
	 * closed without modifying it, but updating the file date and time.
	 * <p>
	 * NOTE: As from v1.3, this method throws an IOException if the last
	 * modified date of the file cannot be set. Also, as from v1.3 this method
	 * creates parent directories if they do not exist.
	 *
	 * @param file the File to touch
	 * @throws IOException If an I/O problem occurs
	 */
	public static void touch(File file) throws IOException {
		FileUtils.touch(file);
	}

	/**
	 * Finds files within a given directory (and optionally its subdirectories)
	 * which match an array of extensions.
	 *
	 * @param directory the directory to search in
	 * @param extensions an array of extensions, ex. {"java","xml"}. If this
	 *            parameter is {@code null}, all files are returned.
	 * @param recursive if true all subdirectories are searched as well
	 * @return an collection of java.io.File with the matching files
	 */
	public static Collection<File> listFiles(File directory, String[] extensions, boolean recursive) {
		return FileUtils.listFiles(directory, extensions, recursive);
	}

	/**
	 * Compares the contents of two files to determine if they are equal or not.
	 * <p>
	 * This method checks to see if the two files are different lengths or if
	 * they point to the same file, before resorting to byte-by-byte comparison
	 * of the contents.
	 * <p>
	 * Code origin: Avalon
	 *
	 * @param file1 the first file
	 * @param file2 the second file
	 * @return true if the content of the files are equal or they both don't
	 *         exist, false otherwise
	 * @throws IOException in case of an I/O error
	 */
	public static boolean contentEquals(File file1, File file2) throws IOException {
		return FileUtils.contentEquals(file1, file2);
	}

	/**
	 * Convert from a <code>URL</code> to a <code>File</code>.
	 * <p>
	 * From version 1.1 this method will decode the URL. Syntax such as
	 * <code>file:///my%20docs/file.txt</code> will be correctly decoded to
	 * <code>/my docs/file.txt</code>. Starting with version 1.5, this method
	 * uses UTF-8 to decode percent-encoded octets to characters. Additionally,
	 * malformed percent-encoded octets are handled leniently by passing them
	 * through literally.
	 *
	 * @param url the file URL to convert, {@code null} returns {@code null}
	 * @return the equivalent <code>File</code> object, or {@code null} if the
	 *         URL's protocol is not <code>file</code>
	 */
	public static File toFile(URL url) {
		return FileUtils.toFile(url);
	}

	/**
	 * Converts each of an array of <code>URL</code> to a <code>File</code>.
	 * <p>
	 * Returns an array of the same size as the input. If the input is
	 * {@code null}, an empty array is returned. If the input contains
	 * {@code null}, the output array contains {@code null} at the same index.
	 * <p>
	 * This method will decode the URL. Syntax such as
	 * <code>file:///my%20docs/file.txt</code> will be correctly decoded to
	 * <code>/my docs/file.txt</code>.
	 *
	 * @param urls the file URLs to convert, {@code null} returns empty array
	 * @return a non-{@code null} array of Files matching the input, with a
	 *         {@code null} item if there was a {@code null} at that index in
	 *         the input array
	 * @throws IllegalArgumentException if any file is not a URL file
	 * @throws IllegalArgumentException if any file is incorrectly encoded
	 */
	public static File[] toFiles(URL[] urls) {
		return FileUtils.toFiles(urls);
	}

	/**
	 * Copies a file to a directory preserving the file date.
	 * <p>
	 * This method copies the contents of the specified source file to a file of
	 * the same name in the specified destination directory. The destination
	 * directory is created if it does not exist. If the destination file
	 * exists, then this method will overwrite it.
	 * <p>
	 * <strong>Note:</strong> This method tries to preserve the file's last
	 * modified date/times using {@link File#setLastModified(long)}, however it
	 * is not guaranteed that the operation will succeed. If the modification
	 * operation fails, no indication is provided.
	 *
	 * @param srcFile an existing file to copy, must not be {@code null}
	 * @param destDir the directory to place the copy in, must not be
	 *            {@code null}
	 *
	 * @throws NullPointerException if source or destination is null
	 * @throws IOException if source or destination is invalid
	 * @throws IOException if an IO error occurs during copying
	 */
	public static void copyFileToDirectory(File srcFile, File destDir) throws IOException {
		FileUtils.copyFileToDirectory(srcFile, destDir);
	}

	/**
	 * Copies a file to a directory optionally preserving the file date.
	 * <p>
	 * This method copies the contents of the specified source file to a file of
	 * the same name in the specified destination directory. The destination
	 * directory is created if it does not exist. If the destination file
	 * exists, then this method will overwrite it.
	 * <p>
	 * <strong>Note:</strong> Setting <code>preserveFileDate</code> to
	 * {@code true} tries to preserve the file's last modified date/times using
	 * {@link File#setLastModified(long)}, however it is not guaranteed that the
	 * operation will succeed. If the modification operation fails, no
	 * indication is provided.
	 *
	 * @param srcFile an existing file to copy, must not be {@code null}
	 * @param destDir the directory to place the copy in, must not be
	 *            {@code null}
	 * @param preserveFileDate true if the file date of the copy should be the
	 *            same as the original
	 *
	 * @throws NullPointerException if source or destination is {@code null}
	 * @throws IOException if source or destination is invalid
	 * @throws IOException if an IO error occurs during copying
	 */
	public static void copyFileToDirectory(File srcFile, File destDir, boolean preserveFileDate) throws IOException {
		FileUtils.copyDirectory(srcFile, destDir, preserveFileDate);
	}

	/**
	 * Copies a file to a new location preserving the file date.
	 * <p>
	 * This method copies the contents of the specified source file to the
	 * specified destination file. The directory holding the destination file is
	 * created if it does not exist. If the destination file exists, then this
	 * method will overwrite it.
	 * <p>
	 * <strong>Note:</strong> This method tries to preserve the file's last
	 * modified date/times using {@link File#setLastModified(long)}, however it
	 * is not guaranteed that the operation will succeed. If the modification
	 * operation fails, no indication is provided.
	 *
	 * @param srcFile an existing file to copy, must not be {@code null}
	 * @param destFile the new file, must not be {@code null}
	 *
	 * @throws NullPointerException if source or destination is {@code null}
	 * @throws IOException if source or destination is invalid
	 * @throws IOException if an IO error occurs during copying
	 */
	public static void copyFile(File srcFile, File destFile) throws IOException {
		FileUtils.copyFile(srcFile, destFile);
	}

	/**
	 * Copies a file to a new location.
	 * <p>
	 * This method copies the contents of the specified source file to the
	 * specified destination file. The directory holding the destination file is
	 * created if it does not exist. If the destination file exists, then this
	 * method will overwrite it.
	 * <p>
	 * <strong>Note:</strong> Setting <code>preserveFileDate</code> to
	 * {@code true} tries to preserve the file's last modified date/times using
	 * {@link File#setLastModified(long)}, however it is not guaranteed that the
	 * operation will succeed. If the modification operation fails, no
	 * indication is provided.
	 *
	 * @param srcFile an existing file to copy, must not be {@code null}
	 * @param destFile the new file, must not be {@code null}
	 * @param preserveFileDate true if the file date of the copy should be the
	 *            same as the original
	 *
	 * @throws NullPointerException if source or destination is {@code null}
	 * @throws IOException if source or destination is invalid
	 * @throws IOException if an IO error occurs during copying
	 * @see #copyFileToDirectory(File, File, boolean)
	 */
	public static void copyFile(File srcFile, File destFile, boolean preserveFileDate) throws IOException {
		FileUtils.copyFile(srcFile, destFile, preserveFileDate);
	}

	/**
	 * Copies a directory to within another directory preserving the file dates.
	 * <p>
	 * This method copies the source directory and all its contents to a
	 * directory of the same name in the specified destination directory.
	 * <p>
	 * The destination directory is created if it does not exist. If the
	 * destination directory did exist, then this method merges the source with
	 * the destination, with the source taking precedence.
	 * <p>
	 * <strong>Note:</strong> This method tries to preserve the files' last
	 * modified date/times using {@link File#setLastModified(long)}, however it
	 * is not guaranteed that those operations will succeed. If the modification
	 * operation fails, no indication is provided.
	 *
	 * @param srcDir an existing directory to copy, must not be {@code null}
	 * @param destDir the directory to place the copy in, must not be
	 *            {@code null}
	 *
	 * @throws NullPointerException if source or destination is {@code null}
	 * @throws IOException if source or destination is invalid
	 * @throws IOException if an IO error occurs during copying
	 */
	public static void copyDirectoryToDirectory(File srcDir, File destDir) throws IOException {
		FileUtils.copyDirectoryToDirectory(srcDir, destDir);
	}

	/**
	 * Copies a whole directory to a new location preserving the file dates.
	 * <p>
	 * This method copies the specified directory and all its child directories
	 * and files to the specified destination. The destination is the new
	 * location and name of the directory.
	 * <p>
	 * The destination directory is created if it does not exist. If the
	 * destination directory did exist, then this method merges the source with
	 * the destination, with the source taking precedence.
	 * <p>
	 * <strong>Note:</strong> This method tries to preserve the files' last
	 * modified date/times using {@link File#setLastModified(long)}, however it
	 * is not guaranteed that those operations will succeed. If the modification
	 * operation fails, no indication is provided.
	 *
	 * @param srcDir an existing directory to copy, must not be {@code null}
	 * @param destDir the new directory, must not be {@code null}
	 *
	 * @throws NullPointerException if source or destination is {@code null}
	 * @throws IOException if source or destination is invalid
	 * @throws IOException if an IO error occurs during copying
	 */
	public static void copyDirectory(File srcDir, File destDir) throws IOException {
		FileUtils.copyDirectory(srcDir, destDir);
	}

	/**
	 * Copies a whole directory to a new location.
	 * <p>
	 * This method copies the contents of the specified source directory to
	 * within the specified destination directory.
	 * <p>
	 * The destination directory is created if it does not exist. If the
	 * destination directory did exist, then this method merges the source with
	 * the destination, with the source taking precedence.
	 * <p>
	 * <strong>Note:</strong> Setting <code>preserveFileDate</code> to
	 * {@code true} tries to preserve the files' last modified date/times using
	 * {@link File#setLastModified(long)}, however it is not guaranteed that
	 * those operations will succeed. If the modification operation fails, no
	 * indication is provided.
	 *
	 * @param srcDir an existing directory to copy, must not be {@code null}
	 * @param destDir the new directory, must not be {@code null}
	 * @param preserveFileDate true if the file date of the copy should be the
	 *            same as the original
	 *
	 * @throws NullPointerException if source or destination is {@code null}
	 * @throws IOException if source or destination is invalid
	 * @throws IOException if an IO error occurs during copying
	 */
	public static void copyDirectory(File srcDir, File destDir, boolean preserveFileDate) throws IOException {
		FileUtils.copyDirectory(srcDir, destDir, preserveFileDate);
	}

	/**
	 * Copies a filtered directory to a new location preserving the file dates.
	 * <p>
	 * This method copies the contents of the specified source directory to
	 * within the specified destination directory.
	 * <p>
	 * The destination directory is created if it does not exist. If the
	 * destination directory did exist, then this method merges the source with
	 * the destination, with the source taking precedence.
	 * <p>
	 * <strong>Note:</strong> This method tries to preserve the files' last
	 * modified date/times using {@link File#setLastModified(long)}, however it
	 * is not guaranteed that those operations will succeed. If the modification
	 * operation fails, no indication is provided.
	 *
	 * <h4>Example: Copy directories only</h4>
	 *
	 * <pre>
	 * // only copy the directory structure
	 * FileUtils.copyDirectory(srcDir, destDir, DirectoryFileFilter.DIRECTORY);
	 * </pre>
	 *
	 * <h4>Example: Copy directories and txt files</h4>
	 *
	 * <pre>
	 * // Create a filter for ".txt" files
	 * IOFileFilter txtSuffixFilter = FileFilterUtils.suffixFileFilter(".txt");
	 * IOFileFilter txtFiles = FileFilterUtils.andFileFilter(FileFileFilter.FILE, txtSuffixFilter);
	 *
	 * // Create a filter for either directories or ".txt" files
	 * FileFilter filter = FileFilterUtils.orFileFilter(DirectoryFileFilter.DIRECTORY, txtFiles);
	 *
	 * // Copy using the filter
	 * FileUtils.copyDirectory(srcDir, destDir, filter);
	 * </pre>
	 *
	 * @param srcDir an existing directory to copy, must not be {@code null}
	 * @param destDir the new directory, must not be {@code null}
	 * @param filter the filter to apply, null means copy all directories and
	 *            files should be the same as the original
	 *
	 * @throws NullPointerException if source or destination is {@code null}
	 * @throws IOException if source or destination is invalid
	 * @throws IOException if an IO error occurs during copying
	 */
	public static void copyDirectory(File srcDir, File destDir, FileFilter filter) throws IOException {
		FileUtils.copyDirectory(srcDir, destDir, filter);
	}

	/**
	 * Copies a filtered directory to a new location.
	 * <p>
	 * This method copies the contents of the specified source directory to
	 * within the specified destination directory.
	 * <p>
	 * The destination directory is created if it does not exist. If the
	 * destination directory did exist, then this method merges the source with
	 * the destination, with the source taking precedence.
	 * <p>
	 * <strong>Note:</strong> Setting <code>preserveFileDate</code> to
	 * {@code true} tries to preserve the files' last modified date/times using
	 * {@link File#setLastModified(long)}, however it is not guaranteed that
	 * those operations will succeed. If the modification operation fails, no
	 * indication is provided.
	 *
	 * <h4>Example: Copy directories only</h4>
	 *
	 * <pre>
	 * // only copy the directory structure
	 * FileUtils.copyDirectory(srcDir, destDir, DirectoryFileFilter.DIRECTORY, false);
	 * </pre>
	 *
	 * <h4>Example: Copy directories and txt files</h4>
	 *
	 * <pre>
	 * // Create a filter for ".txt" files
	 * IOFileFilter txtSuffixFilter = FileFilterUtils.suffixFileFilter(".txt");
	 * IOFileFilter txtFiles = FileFilterUtils.andFileFilter(FileFileFilter.FILE, txtSuffixFilter);
	 *
	 * // Create a filter for either directories or ".txt" files
	 * FileFilter filter = FileFilterUtils.orFileFilter(DirectoryFileFilter.DIRECTORY, txtFiles);
	 *
	 * // Copy using the filter
	 * FileUtils.copyDirectory(srcDir, destDir, filter, false);
	 * </pre>
	 *
	 * @param srcDir an existing directory to copy, must not be {@code null}
	 * @param destDir the new directory, must not be {@code null}
	 * @param filter the filter to apply, null means copy all directories and
	 *            files
	 * @param preserveFileDate true if the file date of the copy should be the
	 *            same as the original
	 *
	 * @throws NullPointerException if source or destination is {@code null}
	 * @throws IOException if source or destination is invalid
	 * @throws IOException if an IO error occurs during copying
	 */
	public static void copyDirectory(File srcDir, File destDir, FileFilter filter, boolean preserveFileDate) throws IOException {
		FileUtils.copyDirectory(srcDir, destDir, filter, preserveFileDate);
	}

	/**
	 * Copies bytes from the URL <code>source</code> to a file
	 * <code>destination</code>. The directories up to <code>destination</code>
	 * will be created if they don't already exist. <code>destination</code>
	 * will be overwritten if it already exists.
	 * <p>
	 * Warning: this method does not set a connection or read timeout and thus
	 * might block forever. Use {@link #copyURLToFile(URL, File, int, int)} with
	 * reasonable timeouts to prevent this.
	 *
	 * @param source the <code>URL</code> to copy bytes from, must not be
	 *            {@code null}
	 * @param destination the non-directory <code>File</code> to write bytes to
	 *            (possibly overwriting), must not be {@code null}
	 * @throws IOException if <code>source</code> URL cannot be opened
	 * @throws IOException if <code>destination</code> is a directory
	 * @throws IOException if <code>destination</code> cannot be written
	 * @throws IOException if <code>destination</code> needs creating but can't
	 *             be
	 * @throws IOException if an IO error occurs during copying
	 */
	public static void copyURLToFile(URL source, File destination) throws IOException {
		FileUtils.copyURLToFile(source, destination);
	}

	/**
	 * Copies bytes from the URL <code>source</code> to a file
	 * <code>destination</code>. The directories up to <code>destination</code>
	 * will be created if they don't already exist. <code>destination</code>
	 * will be overwritten if it already exists.
	 *
	 * @param source the <code>URL</code> to copy bytes from, must not be
	 *            {@code null}
	 * @param destination the non-directory <code>File</code> to write bytes to
	 *            (possibly overwriting), must not be {@code null}
	 * @param connectionTimeout the number of milliseconds until this method
	 *            will timeout if no connection could be established to the
	 *            <code>source</code>
	 * @param readTimeout the number of milliseconds until this method will
	 *            timeout if no data could be read from the <code>source</code>
	 * @throws IOException if <code>source</code> URL cannot be opened
	 * @throws IOException if <code>destination</code> is a directory
	 * @throws IOException if <code>destination</code> cannot be written
	 * @throws IOException if <code>destination</code> needs creating but can't
	 *             be
	 * @throws IOException if an IO error occurs during copying
	 */
	public static void copyURLToFile(URL source, File destination, int connectionTimeout, int readTimeout) throws IOException {
		FileUtils.copyURLToFile(source, destination, connectionTimeout, readTimeout);
	}

	/**
	 * Copies bytes from an {@link InputStream} <code>source</code> to a file
	 * <code>destination</code>. The directories up to <code>destination</code>
	 * will be created if they don't already exist. <code>destination</code>
	 * will be overwritten if it already exists.
	 *
	 * @param source the <code>InputStream</code> to copy bytes from, must not
	 *            be {@code null}
	 * @param destination the non-directory <code>File</code> to write bytes to
	 *            (possibly overwriting), must not be {@code null}
	 * @throws IOException if <code>destination</code> is a directory
	 * @throws IOException if <code>destination</code> cannot be written
	 * @throws IOException if <code>destination</code> needs creating but can't
	 *             be
	 * @throws IOException if an IO error occurs during copying
	 */
	public static void copyInputStreamToFile(InputStream source, File destination) throws IOException {
		FileUtils.copyInputStreamToFile(source, destination);
	}

	/**
	 * Deletes a directory recursively.
	 *
	 * @param directory directory to delete
	 * @throws IOException in case deletion is unsuccessful
	 */
	public static void deleteDirectory(File directory) throws IOException {
		FileUtils.deleteDirectory(directory);
	}

	/**
	 * Deletes a file, never throwing an exception. If file is a directory,
	 * delete it and all sub-directories.
	 * <p>
	 * The difference between File.delete() and this method are:
	 * <ul>
	 * <li>A directory to be deleted does not have to be empty.</li>
	 * <li>No exceptions are thrown when a file or directory cannot be
	 * deleted.</li>
	 * </ul>
	 *
	 * @param file file or directory to delete, can be {@code null}
	 * @return {@code true} if the file or directory was deleted, otherwise
	 *         {@code false}
	 */
	public static boolean delete(File file) {
		return FileUtils.deleteQuietly(file);
	}

	/**
     * Determines whether the {@code parent} directory contains the {@code child} element (a file or directory).
     * <p>
     * Files are normalized before comparison.
     * </p>
     *
     * Edge cases:
     * <ul>
     * <li>A {@code directory} must not be null: if null, throw IllegalArgumentException</li>
     * <li>A {@code directory} must be a directory: if not a directory, throw IllegalArgumentException</li>
     * <li>A directory does not contain itself: return false</li>
     * <li>A null child file is not contained in any parent: return false</li>
     * </ul>
     *
     * @param directory
     *            the file to consider as the parent.
     * @param child
     *            the file to consider as the child.
     * @return true is the candidate leaf is under by the specified composite. False otherwise.
     * @throws IOException
     *             if an IO error occurs while checking the files.
     */
    public static boolean directoryContains(final File directory, final File child) throws IOException {
		return FileUtils.directoryContains(directory, child);
    }

	/**
	 * Cleans a directory without deleting it.
	 *
	 * @param directory directory to clean
	 * @throws IOException in case cleaning is unsuccessful
	 */
	public static void cleanDirectory(File directory) throws IOException {
		FileUtils.cleanDirectory(directory);
	}

	/**
	 * Reads the contents of a file into a String. The file is always closed.
	 *
	 * @param file the file to read, must not be {@code null}
	 * @param encoding the encoding to use, {@code null} means platform default
	 * @return the file contents, never {@code null}
	 * @throws IOException in case of an I/O error
	 */
	public static String readFileToString(File file, Charset encoding) throws IOException {
		return FileUtils.readFileToString(file, encoding);
	}

	/**
	 * Reads the contents of a file into a String. The file is always closed.
	 *
	 * @param file the file to read, must not be {@code null}
	 * @param encoding the encoding to use, {@code null} means platform default
	 * @return the file contents, never {@code null}
	 * @throws IOException in case of an I/O error
	 * @throws UnsupportedCharsetException thrown instead of
	 *             {@link UnsupportedEncodingException} in version 2.2 if the
	 *             encoding is not supported.
	 */
	public static String readFileToString(File file, String encoding) throws IOException {
		return FileUtils.readFileToString(file, encoding);
	}

	/**
	 * Reads the contents of a file into a String using the default encoding for
	 * the VM. The file is always closed.
	 *
	 * @param file the file to read, must not be {@code null}
	 * @return the file contents, never {@code null}
	 * @throws IOException in case of an I/O error
	 */
	public static String readFileToString(File file) throws IOException {
		return FileUtils.readFileToString(file);
	}

	/**
	 * Reads the contents of a file into a byte array. The file is always
	 * closed.
	 *
	 * @param file the file to read, must not be {@code null}
	 * @return the file contents, never {@code null}
	 * @throws IOException in case of an I/O error
	 */
	public static byte[] readFileToByteArray(File file) throws IOException {
		return FileUtils.readFileToByteArray(file);
	}

	/**
	 * Reads the contents of a file line by line to a List of Strings. The file
	 * is always closed.
	 *
	 * @param file the file to read, must not be {@code null}
	 * @param encoding the encoding to use, {@code null} means platform default
	 * @return the list of Strings representing each line in the file, never
	 *         {@code null}
	 * @throws IOException in case of an I/O error
	 */
	public static List<String> readLines(File file, Charset encoding) throws IOException {
		return FileUtils.readLines(file, encoding);
	}

	/**
	 * Reads the contents of a file line by line to a List of Strings. The file
	 * is always closed.
	 *
	 * @param file the file to read, must not be {@code null}
	 * @param encoding the encoding to use, {@code null} means platform default
	 * @return the list of Strings representing each line in the file, never
	 *         {@code null}
	 * @throws IOException in case of an I/O error
	 * @throws UnsupportedCharsetException thrown instead of
	 *             {@link UnsupportedEncodingException} in version 2.2 if the
	 *             encoding is not supported.
	 */
	public static List<String> readLines(File file, String encoding) throws IOException {
		return FileUtils.readLines(file, encoding);
	}

	/**
	 * Reads the contents of a file line by line to a List of Strings using the
	 * default encoding for the VM. The file is always closed.
	 *
	 * @param file the file to read, must not be {@code null}
	 * @return the list of Strings representing each line in the file, never
	 *         {@code null}
	 * @throws IOException in case of an I/O error
	 */
	public static List<String> readLines(File file) throws IOException {
		return FileUtils.readLines(file);
	}

	/**
	 * Writes a CharSequence to a file creating the file if it does not exist
	 * using the default encoding for the VM.
	 *
	 * @param file the file to write
	 * @param data the content to write to the file
	 * @throws IOException in case of an I/O error
	 */
	public static void write(File file, CharSequence data) throws IOException {
		FileUtils.write(file, data);
	}

	/**
	 * Writes a CharSequence to a file creating the file if it does not exist
	 * using the default encoding for the VM.
	 *
	 * @param file the file to write
	 * @param data the content to write to the file
	 * @param append if {@code true}, then the data will be added to the end of
	 *            the file rather than overwriting
	 * @throws IOException in case of an I/O error
	 */
	public static void write(File file, CharSequence data, boolean append) throws IOException {
		FileUtils.write(file, data, append);
	}

	/**
	 * Writes a CharSequence to a file creating the file if it does not exist.
	 *
	 * @param file the file to write
	 * @param data the content to write to the file
	 * @param encoding the encoding to use, {@code null} means platform default
	 * @throws IOException in case of an I/O error
	 */
	public static void write(File file, CharSequence data, Charset encoding) throws IOException {
		FileUtils.write(file, data, encoding);
	}

	/**
	 * Writes a CharSequence to a file creating the file if it does not exist.
	 *
	 * @param file the file to write
	 * @param data the content to write to the file
	 * @param encoding the encoding to use, {@code null} means platform default
	 * @throws IOException in case of an I/O error
	 * @throws UnsupportedEncodingException if the encoding is not
	 *             supported by the VM
	 */
	public static void write(File file, CharSequence data, String encoding) throws IOException {
		FileUtils.write(file, data, encoding);
	}

	/**
	 * Writes a CharSequence to a file creating the file if it does not exist.
	 *
	 * @param file the file to write
	 * @param data the content to write to the file
	 * @param encoding the encoding to use, {@code null} means platform default
	 * @param append if {@code true}, then the data will be added to the end of
	 *            the file rather than overwriting
	 * @throws IOException in case of an I/O error
	 */
	public static void write(File file, CharSequence data, Charset encoding, boolean append) throws IOException {
		FileUtils.write(file, data, encoding, append);
	}

	/**
	 * Writes a CharSequence to a file creating the file if it does not exist.
	 *
	 * @param file the file to write
	 * @param data the content to write to the file
	 * @param encoding the encoding to use, {@code null} means platform default
	 * @param append if {@code true}, then the data will be added to the end of
	 *            the file rather than overwriting
	 * @throws IOException in case of an I/O error
	 * @throws UnsupportedCharsetException thrown instead of
	 *             {@link UnsupportedEncodingException} in version 2.2 if the
	 *             encoding is not supported by the VM
	 */
	public static void write(File file, CharSequence data, String encoding, boolean append) throws IOException {
		FileUtils.write(file, data, encoding, append);
	}

	/**
	 * Writes a byte array to a file creating the file if it does not exist.
	 * <p>
	 * NOTE: As from v1.3, the parent directories of the file will be created if
	 * they do not exist.
	 *
	 * @param file the file to write to
	 * @param data the content to write to the file
	 * @throws IOException in case of an I/O error
	 */
	public static void writeByteArrayToFile(File file, byte[] data) throws IOException {
		FileUtils.writeByteArrayToFile(file, data);
	}

	/**
	 * Writes a byte array to a file creating the file if it does not exist.
	 *
	 * @param file the file to write to
	 * @param data the content to write to the file
	 * @param append if {@code true}, then bytes will be added to the end of the
	 *            file rather than overwriting
	 * @throws IOException in case of an I/O error
	 */
	public static void writeByteArrayToFile(File file, byte[] data, boolean append) throws IOException {
		FileUtils.writeByteArrayToFile(file, data, append);
	}

	/**
	 * Writes the <code>toString()</code> value of each item in a collection to
	 * the specified <code>File</code> line by line. The specified character
	 * encoding and the default line ending will be used.
	 * <p>
	 * NOTE: As from v1.3, the parent directories of the file will be created if
	 * they do not exist.
	 *
	 * @param file the file to write to
	 * @param encoding the encoding to use, {@code null} means platform default
	 * @param lines the lines to write, {@code null} entries produce blank lines
	 * @throws IOException in case of an I/O error
	 * @throws UnsupportedEncodingException if the encoding is not
	 *             supported by the VM
	 */
	public static void writeLines(File file, String encoding, Collection<?> lines) throws IOException {
		FileUtils.writeLines(file, encoding, lines);
	}

	/**
	 * Writes the <code>toString()</code> value of each item in a collection to
	 * the specified <code>File</code> line by line, optionally appending. The
	 * specified character encoding and the default line ending will be used.
	 *
	 * @param file the file to write to
	 * @param encoding the encoding to use, {@code null} means platform default
	 * @param lines the lines to write, {@code null} entries produce blank lines
	 * @param append if {@code true}, then the lines will be added to the end of
	 *            the file rather than overwriting
	 * @throws IOException in case of an I/O error
	 * @throws UnsupportedEncodingException if the encoding is not
	 *             supported by the VM
	 */
	public static void writeLines(File file, String encoding, Collection<?> lines, boolean append) throws IOException {
		FileUtils.writeLines(file, encoding, lines, append);
	}

	/**
	 * Writes the <code>toString()</code> value of each item in a collection to
	 * the specified <code>File</code> line by line. The default VM encoding and
	 * the default line ending will be used.
	 *
	 * @param file the file to write to
	 * @param lines the lines to write, {@code null} entries produce blank lines
	 * @throws IOException in case of an I/O error
	 */
	public static void writeLines(File file, Collection<?> lines) throws IOException {
		FileUtils.writeLines(file, lines);
	}

	/**
	 * Writes the <code>toString()</code> value of each item in a collection to
	 * the specified <code>File</code> line by line. The default VM encoding and
	 * the default line ending will be used.
	 *
	 * @param file the file to write to
	 * @param lines the lines to write, {@code null} entries produce blank lines
	 * @param append if {@code true}, then the lines will be added to the end of
	 *            the file rather than overwriting
	 * @throws IOException in case of an I/O error
	 */
	public static void writeLines(File file, Collection<?> lines, boolean append) throws IOException {
		FileUtils.writeLines(file, lines, append);
	}

	/**
	 * Writes the <code>toString()</code> value of each item in a collection to
	 * the specified <code>File</code> line by line. The specified character
	 * encoding and the line ending will be used.
	 * <p>
	 * NOTE: As from v1.3, the parent directories of the file will be created if
	 * they do not exist.
	 *
	 * @param file the file to write to
	 * @param encoding the encoding to use, {@code null} means platform default
	 * @param lines the lines to write, {@code null} entries produce blank lines
	 * @param lineEnding the line separator to use, {@code null} is system
	 *            default
	 * @throws IOException in case of an I/O error
	 * @throws UnsupportedEncodingException if the encoding is not
	 *             supported by the VM
	 */
	public static void writeLines(File file, String encoding, Collection<?> lines, String lineEnding) throws IOException {
		FileUtils.writeLines(file, encoding, lines, lineEnding);
	}

	/**
	 * Writes the <code>toString()</code> value of each item in a collection to
	 * the specified <code>File</code> line by line. The specified character
	 * encoding and the line ending will be used.
	 *
	 * @param file the file to write to
	 * @param encoding the encoding to use, {@code null} means platform default
	 * @param lines the lines to write, {@code null} entries produce blank lines
	 * @param lineEnding the line separator to use, {@code null} is system
	 *            default
	 * @param append if {@code true}, then the lines will be added to the end of
	 *            the file rather than overwriting
	 * @throws IOException in case of an I/O error
	 * @throws UnsupportedEncodingException if the encoding is not
	 *             supported by the VM
	 */
	public static void writeLines(File file, String encoding, Collection<?> lines, String lineEnding, boolean append) throws IOException {
		FileUtils.writeLines(file, encoding, lines, lineEnding, append);
	}

	/**
	 * Writes the <code>toString()</code> value of each item in a collection to
	 * the specified <code>File</code> line by line. The default VM encoding and
	 * the specified line ending will be used.
	 *
	 * @param file the file to write to
	 * @param lines the lines to write, {@code null} entries produce blank lines
	 * @param lineEnding the line separator to use, {@code null} is system
	 *            default
	 * @throws IOException in case of an I/O error
	 */
	public static void writeLines(File file, Collection<?> lines, String lineEnding) throws IOException {
		FileUtils.writeLines(file, lines, lineEnding);
	}

	/**
	 * Writes the <code>toString()</code> value of each item in a collection to
	 * the specified <code>File</code> line by line. The default VM encoding and
	 * the specified line ending will be used.
	 *
	 * @param file the file to write to
	 * @param lines the lines to write, {@code null} entries produce blank lines
	 * @param lineEnding the line separator to use, {@code null} is system
	 *            default
	 * @param append if {@code true}, then the lines will be added to the end of
	 *            the file rather than overwriting
	 * @throws IOException in case of an I/O error
	 */
	public static void writeLines(File file, Collection<?> lines, String lineEnding, boolean append) throws IOException {
		FileUtils.writeLines(file, lines, lineEnding, append);
	}

	/**
	 * Returns the size of the specified file or directory. If the provided
	 * {@link File} is a regular file, then the file's length is returned. If
	 * the argument is a directory, then the size of the directory is calculated
	 * recursively. If a directory or subdirectory is security restricted, its
	 * size will not be included.
	 * 
	 * @param file the regular file or directory to return the size of (must not
	 *            be {@code null}).
	 * 
	 * @return the length of the file, or recursive size of the directory,
	 *         provided (in bytes).
	 * 
	 * @throws NullPointerException if the file is {@code null}
	 * @throws IllegalArgumentException if the file does not exist.
	 */
	public static long sizeOf(File file) {
		return FileUtils.sizeOf(file);
	}

	/**
	 * Counts the size of a directory recursively (sum of the length of all
	 * files).
	 * 
	 * @param directory directory to inspect, must not be {@code null}
	 * @return size of directory in bytes, 0 if directory is security
	 *         restricted, a negative number when the real total is greater than
	 *         {@link Long#MAX_VALUE}.
	 * @throws NullPointerException if the directory is {@code null}
	 */
	public static long sizeOfDirectory(File directory) {
		return FileUtils.sizeOfDirectory(directory);
	}

	/**
	 * Moves a directory.
	 * <p>
	 * When the destination directory is on another file system, do a "copy and
	 * delete".
	 *
	 * @param srcDir the directory to be moved
	 * @param destDir the destination directory
	 * @throws NullPointerException if source or destination is {@code null}
	 * @throws FileExistsException if the destination directory exists
	 * @throws IOException if source or destination is invalid
	 * @throws IOException if an IO error occurs moving the file
	 */
	public static void moveDirectory(File srcDir, File destDir) throws IOException {
		FileUtils.moveDirectory(srcDir, destDir);
	}

	/**
	 * Moves a directory to another directory.
	 *
	 * @param src the file to be moved
	 * @param destDir the destination file
	 * @param createDestDir If {@code true} create the destination directory,
	 *            otherwise if {@code false} throw an IOException
	 * @throws NullPointerException if source or destination is {@code null}
	 * @throws FileExistsException if the directory exists in the destination
	 *             directory
	 * @throws IOException if source or destination is invalid
	 * @throws IOException if an IO error occurs moving the file
	 */
	public static void moveDirectoryToDirectory(File src, File destDir, boolean createDestDir) throws IOException {
		FileUtils.moveDirectoryToDirectory(src, destDir, createDestDir);
	}

	/**
	 * Moves a file.
	 * <p>
	 * When the destination file is on another file system, do a "copy and
	 * delete".
	 *
	 * @param srcFile the file to be moved
	 * @param destFile the destination file
	 * @throws NullPointerException if source or destination is {@code null}
	 * @throws FileExistsException if the destination file exists
	 * @throws IOException if source or destination is invalid
	 * @throws IOException if an IO error occurs moving the file
	 */
	public static void moveFile(File srcFile, File destFile) throws IOException {
		FileUtils.moveFile(srcFile, destFile);
	}

	/**
	 * Moves a file to a directory.
	 *
	 * @param srcFile the file to be moved
	 * @param destDir the destination file
	 * @param createDestDir If {@code true} create the destination directory,
	 *            otherwise if {@code false} throw an IOException
	 * @throws NullPointerException if source or destination is {@code null}
	 * @throws FileExistsException if the destination file exists
	 * @throws IOException if source or destination is invalid
	 * @throws IOException if an IO error occurs moving the file
	 */
	public static void moveFileToDirectory(File srcFile, File destDir, boolean createDestDir) throws IOException {
		FileUtils.moveFileToDirectory(srcFile, destDir, createDestDir);
	}

	/**
	 * Moves a file or directory to the destination directory.
	 * <p>
	 * When the destination is on another file system, do a "copy and delete".
	 *
	 * @param src the file or directory to be moved
	 * @param destDir the destination directory
	 * @param createDestDir If {@code true} create the destination directory,
	 *            otherwise if {@code false} throw an IOException
	 * @throws NullPointerException if source or destination is {@code null}
	 * @throws FileExistsException if the directory or file exists in the
	 *             destination directory
	 * @throws IOException if source or destination is invalid
	 * @throws IOException if an IO error occurs moving the file
	 */
	public static void moveToDirectory(File src, File destDir, boolean createDestDir) throws IOException {
		FileUtils.moveToDirectory(src, destDir, createDestDir);
	}

	/**
	 * Concatenates a filename to a base path using normal command line style
	 * rules.
	 * <p>
	 * The effect is equivalent to resultant directory after changing directory
	 * to the first argument, followed by changing directory to the second
	 * argument.
	 * <p>
	 * The first argument is the base path, the second is the path to
	 * concatenate. The returned path is always normalized via
	 * {@link #normalize(String)}, thus <code>..</code> is handled.
	 * <p>
	 * If <code>pathToAdd</code> is absolute (has an absolute prefix), then it
	 * will be normalized and returned. Otherwise, the paths will be joined,
	 * normalized and returned.
	 * <p>
	 * The output will be the same on both Unix and Windows except for the
	 * separator character.
	 * 
	 * <pre>
	 * /foo/ + bar          -->   /foo/bar
	 * /foo + bar           -->   /foo/bar
	 * /foo + /bar          -->   /bar
	 * /foo + C:/bar        -->   C:/bar
	 * /foo + C:bar         -->   C:bar (*)
	 * /foo/a/ + ../bar     -->   foo/bar
	 * /foo/ + ../../bar    -->   null
	 * /foo/ + /bar         -->   /bar
	 * /foo/.. + /bar       -->   /bar
	 * /foo + bar/c.txt     -->   /foo/bar/c.txt
	 * /foo/c.txt + bar     -->   /foo/c.txt/bar (!)
	 * </pre>
	 * 
	 * (*) Note that the Windows relative drive prefix is unreliable when used
	 * with this method. (!) Note that the first parameter must be a path. If it
	 * ends with a name, then the name will be built into the concatenated path.
	 * If this might be a problem, use {@link #getFullPath(String)} on the base
	 * path argument.
	 *
	 * @param basePath the base path to attach to, always treated as a path
	 * @param fullFilenameToAdd the filename (or path) to attach to the base
	 * @return the concatenated path, or null if invalid
	 */
	public static String concat(String basePath, String fullFilenameToAdd) {
		return FilenameUtils.concat(basePath, fullFilenameToAdd);
	}

	/**
	 * Determines whether the {@code parent} directory contains the
	 * {@code child} element (a file or directory).
	 * <p>
	 * The files names are expected to be normalized.
	 * </p>
	 * 
	 * Edge cases:
	 * <ul>
	 * <li>A {@code directory} must not be null: if null, throw
	 * IllegalArgumentException</li>
	 * <li>A directory does not contain itself: return false</li>
	 * <li>A null child file is not contained in any parent: return false</li>
	 * </ul>
	 * 
	 * @param canonicalParent the file to consider as the parent.
	 * @param canonicalChild the file to consider as the child.
	 * @return true is the candidate leaf is under by the specified composite.
	 *         False otherwise.
	 * @throws IOException if an IO error occurs while checking the files.
	 */
	public static boolean directoryContains(final String canonicalParent, final String canonicalChild) throws IOException {
		return FilenameUtils.directoryContains(canonicalParent, canonicalChild);
	}

	/**
	 * Converts all separators to the Unix separator of forward slash.
	 * 
	 * @param path the path to be changed, null ignored
	 * @return the updated path
	 */
	public static String separatorsToUnix(String path) {
		return FilenameUtils.separatorsToUnix(path);
	}

	/**
	 * Converts all separators to the Windows separator of backslash.
	 * 
	 * @param path the path to be changed, null ignored
	 * @return the updated path
	 */
	public static String separatorsToWindows(String path) {
		return FilenameUtils.separatorsToWindows(path);
	}

	/**
	 * Converts all separators to the system separator.
	 * 
	 * @param path the path to be changed, null ignored
	 * @return the updated path
	 */
	public static String separatorsToSystem(String path) {
		return FilenameUtils.separatorsToSystem(path);
	}

	/**
	 * Gets the full path from a full filename, which is the prefix + path.
	 * <p>
	 * This method will handle a file in either Unix or Windows format. The
	 * method is entirely text based, and returns the text before and including
	 * the last forward or backslash.
	 * 
	 * <pre>
	 * C:\a\b\c.txt --> C:\a\b\
	 * ~/a/b/c.txt  --> ~/a/b/
	 * a.txt        --> ""
	 * a/b/c        --> a/b/
	 * a/b/c/       --> a/b/c/
	 * C:           --> C:
	 * C:\          --> C:\
	 * ~            --> ~/
	 * ~/           --> ~/
	 * ~user        --> ~user/
	 * ~user/       --> ~user/
	 * </pre>
	 * <p>
	 * The output will be the same irrespective of the machine that the code is
	 * running on.
	 *
	 * @param filename the filename to query, null returns null
	 * @return the path of the file, an empty string if none exists, null if
	 *         invalid
	 */
	public static String getFullPath(String filename) {
		return FilenameUtils.getFullPath(filename);
	}

	/**
	 * Gets the full path from a full filename, which is the prefix + path, and
	 * also excluding the final directory separator.
	 * <p>
	 * This method will handle a file in either Unix or Windows format. The
	 * method is entirely text based, and returns the text before the last
	 * forward or backslash.
	 * 
	 * <pre>
	 * C:\a\b\c.txt --> C:\a\b
	 * ~/a/b/c.txt  --> ~/a/b
	 * a.txt        --> ""
	 * a/b/c        --> a/b
	 * a/b/c/       --> a/b/c
	 * C:           --> C:
	 * C:\          --> C:\
	 * ~            --> ~
	 * ~/           --> ~
	 * ~user        --> ~user
	 * ~user/       --> ~user
	 * </pre>
	 * <p>
	 * The output will be the same irrespective of the machine that the code is
	 * running on.
	 *
	 * @param filename the filename to query, null returns null
	 * @return the path of the file, an empty string if none exists, null if
	 *         invalid
	 */
	public static String getFullPathNoEndSeparator(String filename) {
		return FilenameUtils.getFullPathNoEndSeparator(filename);
	}

	/**
	 * Gets the name minus the path from a full filename.
	 * <p>
	 * This method will handle a file in either Unix or Windows format. The text
	 * after the last forward or backslash is returned.
	 * 
	 * <pre>
	 * a/b/c.txt --> c.txt
	 * a.txt     --> a.txt
	 * a/b/c     --> c
	 * a/b/c/    --> ""
	 * </pre>
	 * <p>
	 * The output will be the same irrespective of the machine that the code is
	 * running on.
	 *
	 * @param filename the filename to query, null returns null
	 * @return the name of the file without the path, or an empty string if none
	 *         exists
	 */
	public static String getName(String filename) {
		return FilenameUtils.getName(filename);
	}

	/**
	 * Gets the base name, minus the full path and extension, from a full
	 * filename.
	 * <p>
	 * This method will handle a file in either Unix or Windows format. The text
	 * after the last forward or backslash and before the last dot is returned.
	 * 
	 * <pre>
	 * a/b/c.txt --> c
	 * a.txt     --> a
	 * a/b/c     --> c
	 * a/b/c/    --> ""
	 * </pre>
	 * <p>
	 * The output will be the same irrespective of the machine that the code is
	 * running on.
	 *
	 * @param filename the filename to query, null returns null
	 * @return the name of the file without the path, or an empty string if none
	 *         exists
	 */
	public static String getBaseName(String filename) {
		return FilenameUtils.getBaseName(filename);
	}

	/**
	 * Gets the extension of a filename.
	 * <p>
	 * This method returns the textual part of the filename after the last dot.
	 * There must be no directory separator after the dot.
	 * 
	 * <pre>
	 * foo.txt      --> "txt"
	 * a/b/c.jpg    --> "jpg"
	 * a/b.txt/c    --> ""
	 * a/b/c        --> ""
	 * </pre>
	 * <p>
	 * The output will be the same irrespective of the machine that the code is
	 * running on.
	 *
	 * @param filename the filename to retrieve the extension of.
	 * @return the extension of the file or an empty string if none exists or
	 *         {@code null} if the filename is {@code null}.
	 */
	public static String getExtension(String filename) {
		return FilenameUtils.getExtension(filename);
	}

	/**
	 * Removes the extension from a filename.
	 * <p>
	 * This method returns the textual part of the filename before the last dot.
	 * There must be no directory separator after the dot.
	 * 
	 * <pre>
	 * foo.txt    --> foo
	 * a\b\c.jpg  --> a\b\c
	 * a\b\c      --> a\b\c
	 * a.b\c      --> a.b\c
	 * </pre>
	 * <p>
	 * The output will be the same irrespective of the machine that the code is
	 * running on.
	 *
	 * @param filename the filename to query, null returns null
	 * @return the filename minus the extension
	 */
	public static String removeExtension(String filename) {
		return FilenameUtils.removeExtension(filename);
	}

	/**
	 * 写入TXT，覆盖原内容
	 * 
	 * @param content
	 * @param fileName
	 * @return
	 * @throws Exception
	 */
	public static boolean writeTxtFile(String content, File fileName) throws Exception {
		boolean flag = false;
		FileOutputStream fileOutputStream = null;
		try {
			fileOutputStream = new FileOutputStream(fileName);
			fileOutputStream.write(content.getBytes("gbk"));
			flag = true;
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			if (fileOutputStream != null) {
				fileOutputStream.close();
			}
		}
		return flag;
	}

}
