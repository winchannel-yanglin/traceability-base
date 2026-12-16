package com.winchannel.traceability.commons.util.lang;

import org.apache.commons.lang3.StringEscapeUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.UnsupportedEncodingException;
import java.util.*;
import java.util.regex.Pattern;

/**
 * <p>
 * String Operation Utils
 * </p>
 *
 * @author IceWee
 * @see Objects
 * @see StringUtils
 */
public class StringUtil {

	/**
	 * A String for a space character.
	 */
	public static final String SPACE = " ";

	/**
	 * The empty String {@code ""}.
	 */
	public static final String EMPTY = "";

	/**
	 * A String for linefeed LF ("\n").
	 *
	 * @see <a href= "http://docs.oracle.com/javase/specs/jls/se7/html/jls-3.html#jls-3.10.6">JLF: Escape Sequences for Character and String
	 *      Literals</a>
	 */
	public static final String LF = "\n";

	/**
	 * A String for carriage return CR ("\r").
	 *
	 * @see <a href= "http://docs.oracle.com/javase/specs/jls/se7/html/jls-3.html#jls-3.10.6">JLF: Escape Sequences for Character and String
	 *      Literals</a>
	 */
	public static final String CR = "\r";

	private StringUtil() {
		super();
	}

	// Empty checks
	// -----------------------------------------------------------------------
	/**
	 * <p>
	 * Checks if a CharSequence is empty ("") or null.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.isEmpty(null)      = true
	 * StringUtil.isEmpty("")        = true
	 * StringUtil.isEmpty(" ")       = false
	 * StringUtil.isEmpty("bob")     = false
	 * StringUtil.isEmpty("  bob  ") = false
	 * </pre>
	 *
	 * <p>
	 * NOTE: This method changed in Lang version 2.0. It no longer trims the CharSequence. That functionality is available in isBlank().
	 * </p>
	 *
	 * @param cs
	 *            the CharSequence to check, may be null
	 * @return {@code true} if the CharSequence is empty or null
	 */
	public static boolean isEmpty(final CharSequence cs) {
		return StringUtils.isEmpty(cs);
	}

	/**
	 * <p>
	 * Checks if a CharSequence is not empty ("") and not null.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.isNotEmpty(null)      = false
	 * StringUtil.isNotEmpty("")        = false
	 * StringUtil.isNotEmpty(" ")       = true
	 * StringUtil.isNotEmpty("bob")     = true
	 * StringUtil.isNotEmpty("  bob  ") = true
	 * </pre>
	 *
	 * @param cs
	 *            the CharSequence to check, may be null
	 * @return {@code true} if the CharSequence is not empty and not null
	 */
	public static boolean isNotEmpty(final CharSequence cs) {
		return !isEmpty(cs);
	}

	/**
	 * <p>
	 * Checks if any one of the CharSequences are empty ("") or null.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.isAnyEmpty(null)             = true
	 * StringUtil.isAnyEmpty(null, "foo")      = true
	 * StringUtil.isAnyEmpty("", "bar")        = true
	 * StringUtil.isAnyEmpty("bob", "")        = true
	 * StringUtil.isAnyEmpty("  bob  ", null)  = true
	 * StringUtil.isAnyEmpty(" ", "bar")       = false
	 * StringUtil.isAnyEmpty("foo", "bar")     = false
	 * </pre>
	 *
	 * @param css
	 *            the CharSequences to check, may be null or empty
	 * @return {@code true} if any of the CharSequences are empty or null
	 */
	public static boolean isAnyEmpty(final CharSequence... css) {
		return StringUtils.isAnyEmpty(css);
	}

	/**
	 * <p>
	 * Checks if none of the CharSequences are empty ("") or null.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.isNoneEmpty(null)             = false
	 * StringUtil.isNoneEmpty(null, "foo")      = false
	 * StringUtil.isNoneEmpty("", "bar")        = false
	 * StringUtil.isNoneEmpty("bob", "")        = false
	 * StringUtil.isNoneEmpty("  bob  ", null)  = false
	 * StringUtil.isNoneEmpty(" ", "bar")       = true
	 * StringUtil.isNoneEmpty("foo", "bar")     = true
	 * </pre>
	 *
	 * @param css
	 *            the CharSequences to check, may be null or empty
	 * @return {@code true} if none of the CharSequences are empty or null
	 */
	public static boolean isNoneEmpty(final CharSequence... css) {
		return !isAnyEmpty(css);
	}

	/**
	 * <p>
	 * Checks if a CharSequence is whitespace, empty ("") or null.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.isBlank(null)      = true
	 * StringUtil.isBlank("")        = true
	 * StringUtil.isBlank(" ")       = true
	 * StringUtil.isBlank("bob")     = false
	 * StringUtil.isBlank("  bob  ") = false
	 * </pre>
	 *
	 * @param cs
	 *            the CharSequence to check, may be null
	 * @return {@code true} if the CharSequence is null, empty or whitespace
	 */
	public static boolean isBlank(final CharSequence cs) {
		return StringUtils.isBlank(cs);
	}

	/**
	 * <p>
	 * Checks if a CharSequence is not empty (""), not null and not whitespace only.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.isNotBlank(null)      = false
	 * StringUtil.isNotBlank("")        = false
	 * StringUtil.isNotBlank(" ")       = false
	 * StringUtil.isNotBlank("bob")     = true
	 * StringUtil.isNotBlank("  bob  ") = true
	 * </pre>
	 *
	 * @param cs
	 *            the CharSequence to check, may be null
	 * @return {@code true} if the CharSequence is not empty and not null and not whitespace
	 */
	public static boolean isNotBlank(final CharSequence cs) {
		return !isBlank(cs);
	}

	/**
	 * <p>
	 * Checks if any one of the CharSequences are blank ("") or null and not whitespace only..
	 * </p>
	 *
	 * <pre>
	 * StringUtil.isAnyBlank(null)             = true
	 * StringUtil.isAnyBlank(null, "foo")      = true
	 * StringUtil.isAnyBlank(null, null)       = true
	 * StringUtil.isAnyBlank("", "bar")        = true
	 * StringUtil.isAnyBlank("bob", "")        = true
	 * StringUtil.isAnyBlank("  bob  ", null)  = true
	 * StringUtil.isAnyBlank(" ", "bar")       = true
	 * StringUtil.isAnyBlank("foo", "bar")     = false
	 * </pre>
	 *
	 * @param css
	 *            the CharSequences to check, may be null or empty
	 * @return {@code true} if any of the CharSequences are blank or null or whitespace only
	 */
	public static boolean isAnyBlank(final CharSequence... css) {
		return StringUtils.isAnyBlank(css);
	}

	/**
	 * <p>
	 * Checks if none of the CharSequences are blank ("") or null and whitespace only..
	 * </p>
	 *
	 * <pre>
	 * StringUtil.isNoneBlank(null)             = false
	 * StringUtil.isNoneBlank(null, "foo")      = false
	 * StringUtil.isNoneBlank(null, null)       = false
	 * StringUtil.isNoneBlank("", "bar")        = false
	 * StringUtil.isNoneBlank("bob", "")        = false
	 * StringUtil.isNoneBlank("  bob  ", null)  = false
	 * StringUtil.isNoneBlank(" ", "bar")       = false
	 * StringUtil.isNoneBlank("foo", "bar")     = true
	 * </pre>
	 *
	 * @param css
	 *            the CharSequences to check, may be null or empty
	 * @return {@code true} if none of the CharSequences are blank or null or whitespace only
	 */
	public static boolean isNoneBlank(final CharSequence... css) {
		return !isAnyBlank(css);
	}

	// Trim
	// -----------------------------------------------------------------------
	/**
	 * <p>
	 * Removes control characters (char &lt;= 32) from both ends of this String, handling {@code null} by returning {@code null}.
	 * </p>
	 *
	 * <p>
	 * The String is trimmed using {@link String#trim()}. Trim removes start and end characters &lt;= 32. To strip whitespace use
	 * {@link #strip(String)}.
	 * </p>
	 *
	 * <p>
	 * To trim your choice of characters, use the {@link #strip(String, String)} methods.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.trim(null)          = null
	 * StringUtil.trim("")            = ""
	 * StringUtil.trim("     ")       = ""
	 * StringUtil.trim("abc")         = "abc"
	 * StringUtil.trim("    abc    ") = "abc"
	 * </pre>
	 *
	 * @param str
	 *            the String to be trimmed, may be null
	 * @return the trimmed string, {@code null} if null String input
	 */
	public static String trim(final String str) {
		return StringUtils.trim(str);
	}

	// Equals
	// -----------------------------------------------------------------------
	/**
	 * <p>
	 * Compares two CharSequences, returning {@code true} if they represent equal sequences of characters.
	 * </p>
	 *
	 * <p>
	 * {@code null}s are handled without exceptions. Two {@code null} references are considered to be equal. The comparison is case sensitive.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.equals(null, null)   = true
	 * StringUtil.equals(null, "abc")  = false
	 * StringUtil.equals("abc", null)  = false
	 * StringUtil.equals("abc", "abc") = true
	 * StringUtil.equals("abc", "ABC") = false
	 * </pre>
	 *
	 * @see Object#equals(Object)
	 * @param cs1
	 *            the first CharSequence, may be {@code null}
	 * @param cs2
	 *            the second CharSequence, may be {@code null}
	 * @return {@code true} if the CharSequences are equal (case-sensitive), or both {@code null}
	 */
	public static boolean equals(final CharSequence cs1, final CharSequence cs2) {
		return StringUtils.equals(cs1, cs2);
	}

	/**
	 * <p>
	 * Compares two CharSequences, returning {@code true} if they represent equal sequences of characters, ignoring case.
	 * </p>
	 *
	 * <p>
	 * {@code null}s are handled without exceptions. Two {@code null} references are considered equal. Comparison is case insensitive.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.equalsIgnoreCase(null, null)   = true
	 * StringUtil.equalsIgnoreCase(null, "abc")  = false
	 * StringUtil.equalsIgnoreCase("abc", null)  = false
	 * StringUtil.equalsIgnoreCase("abc", "abc") = true
	 * StringUtil.equalsIgnoreCase("abc", "ABC") = true
	 * </pre>
	 *
	 * @param str1
	 *            the first CharSequence, may be null
	 * @param str2
	 *            the second CharSequence, may be null
	 * @return {@code true} if the CharSequence are equal, case insensitive, or both {@code null}
	 */
	public static boolean equalsIgnoreCase(final CharSequence cs1, final CharSequence cs2) {
		return StringUtils.equalsIgnoreCase(cs1, cs2);
	}

	// IndexOf
	// -----------------------------------------------------------------------
	/**
	 * <p>
	 * Finds the first index within a CharSequence, handling {@code null}. This method uses {@link String#indexOf(int, int)} if possible.
	 * </p>
	 *
	 * <p>
	 * A {@code null} or empty ("") CharSequence will return {@code INDEX_NOT_FOUND (-1)}.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.indexOf(null, *)         = -1
	 * StringUtil.indexOf("", *)           = -1
	 * StringUtil.indexOf("aabaabaa", 'a') = 0
	 * StringUtil.indexOf("aabaabaa", 'b') = 2
	 * </pre>
	 *
	 * @param seq
	 *            the CharSequence to check, may be null
	 * @param searchChar
	 *            the character to find
	 * @return the first index of the search character, -1 if no match or {@code null} string input
	 */
	public static int indexOf(final CharSequence seq, final int searchChar) {
		return StringUtils.indexOf(seq, searchChar);
	}

	/**
	 * <p>
	 * Finds the first index within a CharSequence, handling {@code null}. This method uses {@link String#indexOf(String, int)} if possible.
	 * </p>
	 *
	 * <p>
	 * A {@code null} CharSequence will return {@code -1}.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.indexOf(null, *)          = -1
	 * StringUtil.indexOf(*, null)          = -1
	 * StringUtil.indexOf("", "")           = 0
	 * StringUtil.indexOf("", *)            = -1 (except when * = "")
	 * StringUtil.indexOf("aabaabaa", "a")  = 0
	 * StringUtil.indexOf("aabaabaa", "b")  = 2
	 * StringUtil.indexOf("aabaabaa", "ab") = 1
	 * StringUtil.indexOf("aabaabaa", "")   = 0
	 * </pre>
	 *
	 * @param seq
	 *            the CharSequence to check, may be null
	 * @param searchSeq
	 *            the CharSequence to find, may be null
	 * @return the first index of the search CharSequence, -1 if no match or {@code null} string input
	 */
	public static int indexOf(final CharSequence seq, final CharSequence searchSeq) {
		return StringUtils.indexOf(seq, searchSeq);
	}

	/**
	 * <p>
	 * Finds the last index within a CharSequence, handling {@code null}. This method uses {@link String#lastIndexOf(String)} if possible.
	 * </p>
	 *
	 * <p>
	 * A {@code null} CharSequence will return {@code -1}.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.lastIndexOf(null, *)          = -1
	 * StringUtil.lastIndexOf(*, null)          = -1
	 * StringUtil.lastIndexOf("", "")           = 0
	 * StringUtil.lastIndexOf("aabaabaa", "a")  = 7
	 * StringUtil.lastIndexOf("aabaabaa", "b")  = 5
	 * StringUtil.lastIndexOf("aabaabaa", "ab") = 4
	 * StringUtil.lastIndexOf("aabaabaa", "")   = 8
	 * </pre>
	 *
	 * @param seq
	 *            the CharSequence to check, may be null
	 * @param searchSeq
	 *            the CharSequence to find, may be null
	 * @return the last index of the search String, -1 if no match or {@code null} string input
	 */
	public static int lastIndexOf(final CharSequence seq, final CharSequence searchSeq) {
		return StringUtils.lastIndexOf(seq, searchSeq);
	}

	/**
	 * <p>
	 * Case in-sensitive find of the first index within a CharSequence.
	 * </p>
	 *
	 * <p>
	 * A {@code null} CharSequence will return {@code -1}. A negative start position is treated as zero. An empty ("") search CharSequence always
	 * matches. A start position greater than the string length only matches an empty search CharSequence.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.indexOfIgnoreCase(null, *)          = -1
	 * StringUtil.indexOfIgnoreCase(*, null)          = -1
	 * StringUtil.indexOfIgnoreCase("", "")           = 0
	 * StringUtil.indexOfIgnoreCase("aabaabaa", "a")  = 0
	 * StringUtil.indexOfIgnoreCase("aabaabaa", "b")  = 2
	 * StringUtil.indexOfIgnoreCase("aabaabaa", "ab") = 1
	 * </pre>
	 *
	 * @param str
	 *            the CharSequence to check, may be null
	 * @param searchStr
	 *            the CharSequence to find, may be null
	 * @return the first index of the search CharSequence, -1 if no match or {@code null} string input
	 */
	public static int indexOfIgnoreCase(final CharSequence seq, final CharSequence searchSeq) {
		return StringUtils.indexOfIgnoreCase(seq, searchSeq);
	}

	/**
	 * <p>
	 * Case in-sensitive find of the last index within a CharSequence.
	 * </p>
	 *
	 * <p>
	 * A {@code null} CharSequence will return {@code -1}. A negative start position returns {@code -1}. An empty ("") search CharSequence always
	 * matches unless the start position is negative. A start position greater than the string length searches the whole string.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.lastIndexOfIgnoreCase(null, *)          = -1
	 * StringUtil.lastIndexOfIgnoreCase(*, null)          = -1
	 * StringUtil.lastIndexOfIgnoreCase("aabaabaa", "A")  = 7
	 * StringUtil.lastIndexOfIgnoreCase("aabaabaa", "B")  = 5
	 * StringUtil.lastIndexOfIgnoreCase("aabaabaa", "AB") = 4
	 * </pre>
	 *
	 * @param str
	 *            the CharSequence to check, may be null
	 * @param searchStr
	 *            the CharSequence to find, may be null
	 * @return the first index of the search CharSequence, -1 if no match or {@code null} string input
	 */
	public static int lastIndexOfIgnoreCase(final CharSequence seq, final CharSequence searchSeq) {
		return StringUtils.lastIndexOfIgnoreCase(seq, searchSeq);
	}

	// Contains
	// -----------------------------------------------------------------------
	/**
	 * <p>
	 * Checks if CharSequence contains a search CharSequence, handling {@code null}. This method uses {@link String#indexOf(String)} if possible.
	 * </p>
	 *
	 * <p>
	 * A {@code null} CharSequence will return {@code false}.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.contains(null, *)     = false
	 * StringUtil.contains(*, null)     = false
	 * StringUtil.contains("", "")      = true
	 * StringUtil.contains("abc", "")   = true
	 * StringUtil.contains("abc", "a")  = true
	 * StringUtil.contains("abc", "z")  = false
	 * </pre>
	 *
	 * @param seq
	 *            the CharSequence to check, may be null
	 * @param searchSeq
	 *            the CharSequence to find, may be null
	 * @return true if the CharSequence contains the search CharSequence, false if not or {@code null} string input
	 */
	public static boolean contains(final CharSequence seq, final CharSequence searchSeq) {
		return StringUtils.contains(seq, searchSeq);
	}

	/**
	 * <p>
	 * Checks if CharSequence contains a search CharSequence irrespective of case, handling {@code null}. Case-insensitivity is defined as by
	 * {@link String#equalsIgnoreCase(String)}.
	 *
	 * <p>
	 * A {@code null} CharSequence will return {@code false}.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.containsIgnoreCase(null, *) = false
	 * StringUtil.containsIgnoreCase(*, null) = false
	 * StringUtil.containsIgnoreCase("", "") = true
	 * StringUtil.containsIgnoreCase("abc", "") = true
	 * StringUtil.containsIgnoreCase("abc", "a") = true
	 * StringUtil.containsIgnoreCase("abc", "z") = false
	 * StringUtil.containsIgnoreCase("abc", "A") = true
	 * StringUtil.containsIgnoreCase("abc", "Z") = false
	 * </pre>
	 *
	 * @param str
	 *            the CharSequence to check, may be null
	 * @param searchStr
	 *            the CharSequence to find, may be null
	 * @return true if the CharSequence contains the search CharSequence irrespective of case or false if not or {@code null} string input
	 */
	public static boolean containsIgnoreCase(final CharSequence seq, final CharSequence searchSeq) {
		return StringUtils.containsIgnoreCase(seq, searchSeq);
	}

	// Substring
	// -----------------------------------------------------------------------
	/**
	 * <p>
	 * Gets a substring from the specified String avoiding exceptions.
	 * </p>
	 *
	 * <p>
	 * A negative start position can be used to start {@code n} characters from the end of the String.
	 * </p>
	 *
	 * <p>
	 * A {@code null} String will return {@code null}. An empty ("") String will return "".
	 * </p>
	 *
	 * <pre>
	 * StringUtil.substring(null, *)   = null
	 * StringUtil.substring("", *)     = ""
	 * StringUtil.substring("abc", 0)  = "abc"
	 * StringUtil.substring("abc", 2)  = "c"
	 * StringUtil.substring("abc", 4)  = ""
	 * StringUtil.substring("abc", -2) = "bc"
	 * StringUtil.substring("abc", -4) = "abc"
	 * </pre>
	 *
	 * @param str
	 *            the String to get the substring from, may be null
	 * @param start
	 *            the position to start from, negative means count back from the end of the String by this many characters
	 * @return substring from start position, {@code null} if null String input
	 */
	public static String substring(final String str, int start) {
		return StringUtils.substring(str, start);
	}

	/**
	 * <p>
	 * Gets a substring from the specified String avoiding exceptions.
	 * </p>
	 *
	 * <p>
	 * A negative start position can be used to start/end {@code n} characters from the end of the String.
	 * </p>
	 *
	 * <p>
	 * The returned substring starts with the character in the {@code start} position and ends before the {@code end} position. All position counting
	 * is zero-based -- i.e., to start at the beginning of the string use {@code start = 0}. Negative start and end positions can be used to specify
	 * offsets relative to the end of the String.
	 * </p>
	 *
	 * <p>
	 * If {@code start} is not strictly to the left of {@code end}, "" is returned.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.substring(null, *, *)    = null
	 * StringUtil.substring("", * ,  *)    = "";
	 * StringUtil.substring("abc", 0, 2)   = "ab"
	 * StringUtil.substring("abc", 2, 0)   = ""
	 * StringUtil.substring("abc", 2, 4)   = "c"
	 * StringUtil.substring("abc", 4, 6)   = ""
	 * StringUtil.substring("abc", 2, 2)   = ""
	 * StringUtil.substring("abc", -2, -1) = "b"
	 * StringUtil.substring("abc", -4, 2)  = "ab"
	 * </pre>
	 *
	 * @param str
	 *            the String to get the substring from, may be null
	 * @param start
	 *            the position to start from, negative means count back from the end of the String by this many characters
	 * @param end
	 *            the position to end at (exclusive), negative means count back from the end of the String by this many characters
	 * @return substring from start position to end position, {@code null} if null String input
	 */
	public static String substring(final String str, int start, int end) {
		return StringUtils.substring(str, start, end);
	}

	// Left/Right/Mid
	// -----------------------------------------------------------------------
	/**
	 * <p>
	 * Gets the leftmost {@code len} characters of a String.
	 * </p>
	 *
	 * <p>
	 * If {@code len} characters are not available, or the String is {@code null}, the String will be returned without an exception. An empty String
	 * is returned if len is negative.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.left(null, *)    = null
	 * StringUtil.left(*, -ve)     = ""
	 * StringUtil.left("", *)      = ""
	 * StringUtil.left("abc", 0)   = ""
	 * StringUtil.left("abc", 2)   = "ab"
	 * StringUtil.left("abc", 4)   = "abc"
	 * </pre>
	 *
	 * @param str
	 *            the String to get the leftmost characters from, may be null
	 * @param len
	 *            the length of the required String
	 * @return the leftmost characters, {@code null} if null String input
	 */
	public static String left(final String str, final int len) {
		return StringUtils.left(str, len);
	}

	/**
	 * <p>
	 * Gets the rightmost {@code len} characters of a String.
	 * </p>
	 *
	 * <p>
	 * If {@code len} characters are not available, or the String is {@code null}, the String will be returned without an an exception. An empty
	 * String is returned if len is negative.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.right(null, *)    = null
	 * StringUtil.right(*, -ve)     = ""
	 * StringUtil.right("", *)      = ""
	 * StringUtil.right("abc", 0)   = ""
	 * StringUtil.right("abc", 2)   = "bc"
	 * StringUtil.right("abc", 4)   = "abc"
	 * </pre>
	 *
	 * @param str
	 *            the String to get the rightmost characters from, may be null
	 * @param len
	 *            the length of the required String
	 * @return the rightmost characters, {@code null} if null String input
	 */
	public static String right(final String str, final int len) {
		return StringUtils.right(str, len);
	}

	// SubStringAfter/SubStringBefore
	// -----------------------------------------------------------------------
	/**
	 * <p>
	 * Gets the substring before the first occurrence of a separator. The separator is not returned.
	 * </p>
	 *
	 * <p>
	 * A {@code null} string input will return {@code null}. An empty ("") string input will return the empty string. A {@code null} separator will
	 * return the input string.
	 * </p>
	 *
	 * <p>
	 * If nothing is found, the string input is returned.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.substringBefore(null, *)      = null
	 * StringUtil.substringBefore("", *)        = ""
	 * StringUtil.substringBefore("abc", "a")   = ""
	 * StringUtil.substringBefore("abcba", "b") = "a"
	 * StringUtil.substringBefore("abc", "c")   = "ab"
	 * StringUtil.substringBefore("abc", "d")   = "abc"
	 * StringUtil.substringBefore("abc", "")    = ""
	 * StringUtil.substringBefore("abc", null)  = "abc"
	 * </pre>
	 *
	 * @param str
	 *            the String to get a substring from, may be null
	 * @param separator
	 *            the String to search for, may be null
	 * @return the substring before the first occurrence of the separator, {@code null} if null String input
	 */
	public static String substringBefore(final String str, final String separator) {
		return StringUtils.substringBefore(str, separator);
	}

	/**
	 * <p>
	 * Gets the substring after the first occurrence of a separator. The separator is not returned.
	 * </p>
	 *
	 * <p>
	 * A {@code null} string input will return {@code null}. An empty ("") string input will return the empty string. A {@code null} separator will
	 * return the empty string if the input string is not {@code null}.
	 * </p>
	 *
	 * <p>
	 * If nothing is found, the empty string is returned.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.substringAfter(null, *)      = null
	 * StringUtil.substringAfter("", *)        = ""
	 * StringUtil.substringAfter(*, null)      = ""
	 * StringUtil.substringAfter("abc", "a")   = "bc"
	 * StringUtil.substringAfter("abcba", "b") = "cba"
	 * StringUtil.substringAfter("abc", "c")   = ""
	 * StringUtil.substringAfter("abc", "d")   = ""
	 * StringUtil.substringAfter("abc", "")    = "abc"
	 * </pre>
	 *
	 * @param str
	 *            the String to get a substring from, may be null
	 * @param separator
	 *            the String to search for, may be null
	 * @return the substring after the first occurrence of the separator, {@code null} if null String input
	 */
	public static String substringAfter(final String str, final String separator) {
		return StringUtils.substringAfter(str, separator);
	}

	/**
	 * <p>
	 * Gets the substring before the last occurrence of a separator. The separator is not returned.
	 * </p>
	 *
	 * <p>
	 * A {@code null} string input will return {@code null}. An empty ("") string input will return the empty string. An empty or {@code null}
	 * separator will return the input string.
	 * </p>
	 *
	 * <p>
	 * If nothing is found, the string input is returned.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.substringBeforeLast(null, *)      = null
	 * StringUtil.substringBeforeLast("", *)        = ""
	 * StringUtil.substringBeforeLast("abcba", "b") = "abc"
	 * StringUtil.substringBeforeLast("abc", "c")   = "ab"
	 * StringUtil.substringBeforeLast("a", "a")     = ""
	 * StringUtil.substringBeforeLast("a", "z")     = "a"
	 * StringUtil.substringBeforeLast("a", null)    = "a"
	 * StringUtil.substringBeforeLast("a", "")      = "a"
	 * </pre>
	 *
	 * @param str
	 *            the String to get a substring from, may be null
	 * @param separator
	 *            the String to search for, may be null
	 * @return the substring before the last occurrence of the separator, {@code null} if null String input
	 */
	public static String substringBeforeLast(final String str, final String separator) {
		return StringUtils.substringBeforeLast(str, separator);
	}

	/**
	 * <p>
	 * Gets the substring after the last occurrence of a separator. The separator is not returned.
	 * </p>
	 *
	 * <p>
	 * A {@code null} string input will return {@code null}. An empty ("") string input will return the empty string. An empty or {@code null}
	 * separator will return the empty string if the input string is not {@code null}.
	 * </p>
	 *
	 * <p>
	 * If nothing is found, the empty string is returned.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.substringAfterLast(null, *)      = null
	 * StringUtil.substringAfterLast("", *)        = ""
	 * StringUtil.substringAfterLast(*, "")        = ""
	 * StringUtil.substringAfterLast(*, null)      = ""
	 * StringUtil.substringAfterLast("abc", "a")   = "bc"
	 * StringUtil.substringAfterLast("abcba", "b") = "a"
	 * StringUtil.substringAfterLast("abc", "c")   = ""
	 * StringUtil.substringAfterLast("a", "a")     = ""
	 * StringUtil.substringAfterLast("a", "z")     = ""
	 * </pre>
	 *
	 * @param str
	 *            the String to get a substring from, may be null
	 * @param separator
	 *            the String to search for, may be null
	 * @return the substring after the last occurrence of the separator, {@code null} if null String input
	 */
	public static String substringAfterLast(final String str, final String separator) {
		return StringUtils.substringAfterLast(str, separator);
	}

	// Substring between
	// -----------------------------------------------------------------------
	/**
	 * <p>
	 * Gets the String that is nested in between two instances of the same String.
	 * </p>
	 *
	 * <p>
	 * A {@code null} input String returns {@code null}. A {@code null} tag returns {@code null}.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.substringBetween(null, *)            = null
	 * StringUtil.substringBetween("", "")             = ""
	 * StringUtil.substringBetween("", "tag")          = null
	 * StringUtil.substringBetween("tagabctag", null)  = null
	 * StringUtil.substringBetween("tagabctag", "")    = ""
	 * StringUtil.substringBetween("tagabctag", "tag") = "abc"
	 * </pre>
	 *
	 * @param str
	 *            the String containing the substring, may be null
	 * @param tag
	 *            the String before and after the substring, may be null
	 * @return the substring, {@code null} if no match
	 */
	public static String substringBetween(final String str, final String tag) {
		return StringUtils.substringBetween(str, tag);
	}

	// Splitting
	// -----------------------------------------------------------------------
	/**
	 * <p>
	 * Splits the provided text into an array, separators specified. This is an alternative to using StringTokenizer.
	 * </p>
	 *
	 * <p>
	 * The separator is not included in the returned String array. Adjacent separators are treated as one separator. For more control over the split
	 * use the StrTokenizer class.
	 * </p>
	 *
	 * <p>
	 * A {@code null} input String returns {@code null}. A {@code null} separatorChars splits on whitespace.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.split(null, *)         = null
	 * StringUtil.split("", *)           = []
	 * StringUtil.split("abc def", null) = ["abc", "def"]
	 * StringUtil.split("abc def", " ")  = ["abc", "def"]
	 * StringUtil.split("abc  def", " ") = ["abc", "def"]
	 * StringUtil.split("ab:cd:ef", ":") = ["ab", "cd", "ef"]
	 * </pre>
	 *
	 * @param str
	 *            the String to parse, may be null
	 * @param separatorChars
	 *            the characters used as the delimiters, {@code null} splits on whitespace
	 * @return an array of parsed Strings, {@code null} if null String input
	 */
	public static String[] split(final String str, final String separatorChars) {
		return StringUtils.split(str, separatorChars);
	}

	// Joining
	// -----------------------------------------------------------------------
	/**
	 * <p>
	 * Joins the elements of the provided array into a single String containing the provided list of elements.
	 * </p>
	 *
	 * <p>
	 * No delimiter is added before or after the list. A {@code null} separator is the same as an empty String (""). Null objects or empty strings
	 * within the array are represented by empty strings.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.join(null, *)                = null
	 * StringUtil.join([], *)                  = ""
	 * StringUtil.join([null], *)              = ""
	 * StringUtil.join(["a", "b", "c"], "--")  = "a--b--c"
	 * StringUtil.join(["a", "b", "c"], null)  = "abc"
	 * StringUtil.join(["a", "b", "c"], "")    = "abc"
	 * StringUtil.join([null, "", "a"], ',')   = ",,a"
	 * </pre>
	 *
	 * @param array
	 *            the array of values to join together, may be null
	 * @param separator
	 *            the separator character to use, null treated as ""
	 * @return the joined String, {@code null} if null array input
	 */
	public static String join(final Object[] array, final String separator) {
		return StringUtils.join(array, separator);
	}

	/**
	 * <p>
	 * Joins the elements of the provided {@code Iterator} into a single String containing the provided elements.
	 * </p>
	 *
	 * <p>
	 * No delimiter is added before or after the list. A {@code null} separator is the same as an empty String ("").
	 * </p>
	 *
	 * <p>
	 * See the examples here: {@link #join(Object[],String)}.
	 * </p>
	 *
	 * @param iterator
	 *            the {@code Iterator} of values to join together, may be null
	 * @param separator
	 *            the separator character to use, null treated as ""
	 * @return the joined String, {@code null} if null iterator input
	 */
	public static String join(final Iterator<?> iterator, final String separator) {
		return StringUtils.join(iterator, separator);
	}

	/**
	 * <p>
	 * Joins the elements of the provided {@code Collection} into a single String containing the provided elements.
	 * </p>
	 *
	 * <p>
	 * No delimiter is added before or after the list. A {@code null} separator is the same as an empty String ("").
	 * </p>
	 *
	 * <p>
	 * See the examples here: {@link #join(Object[],String)}.
	 * </p>
	 *
	 * @param collection
	 *            the {@code Collection} of values to join together, may be null
	 * @param separator
	 *            the separator character to use, null treated as ""
	 * @return the joined String, {@code null} if null collection input
	 */
	public static String join(final Collection<?> collection, final String separator) {
		if (collection == null) {
			return null;
		}
		return StringUtils.join(collection.iterator(), separator);
	}

	// Delete
	// -----------------------------------------------------------------------
	/**
	 * <p>
	 * Deletes all whitespaces from a String as defined by {@link Character#isWhitespace(char)}.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.deleteWhitespace(null)         = null
	 * StringUtil.deleteWhitespace("")           = ""
	 * StringUtil.deleteWhitespace("abc")        = "abc"
	 * StringUtil.deleteWhitespace("   ab  c  ") = "abc"
	 * </pre>
	 *
	 * @param str
	 *            the String to delete whitespace from, may be null
	 * @return the String without whitespaces, {@code null} if null String input
	 */
	public static String deleteWhitespace(final String str) {
		return StringUtils.deleteWhitespace(str);
	}

	// Remove
	// -----------------------------------------------------------------------
	/**
	 * <p>
	 * Removes a substring only if it is at the beginning of a source string, otherwise returns the source string.
	 * </p>
	 *
	 * <p>
	 * A {@code null} source string will return {@code null}. An empty ("") source string will return the empty string. A {@code null} search string
	 * will return the source string.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.removeStart(null, *)      = null
	 * StringUtil.removeStart("", *)        = ""
	 * StringUtil.removeStart(*, null)      = *
	 * StringUtil.removeStart("www.domain.com", "www.")   = "domain.com"
	 * StringUtil.removeStart("domain.com", "www.")       = "domain.com"
	 * StringUtil.removeStart("www.domain.com", "domain") = "www.domain.com"
	 * StringUtil.removeStart("abc", "")    = "abc"
	 * </pre>
	 *
	 * @param str
	 *            the source String to search, may be null
	 * @param remove
	 *            the String to search for and remove, may be null
	 * @return the substring with the string removed if found, {@code null} if null String input
	 */
	public static String removeStart(final String str, final String remove) {
		return StringUtils.removeStart(str, remove);
	}

	/**
	 * <p>
	 * Case insensitive removal of a substring if it is at the beginning of a source string, otherwise returns the source string.
	 * </p>
	 *
	 * <p>
	 * A {@code null} source string will return {@code null}. An empty ("") source string will return the empty string. A {@code null} search string
	 * will return the source string.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.removeStartIgnoreCase(null, *)      = null
	 * StringUtil.removeStartIgnoreCase("", *)        = ""
	 * StringUtil.removeStartIgnoreCase(*, null)      = *
	 * StringUtil.removeStartIgnoreCase("www.domain.com", "www.")   = "domain.com"
	 * StringUtil.removeStartIgnoreCase("www.domain.com", "WWW.")   = "domain.com"
	 * StringUtil.removeStartIgnoreCase("domain.com", "www.")       = "domain.com"
	 * StringUtil.removeStartIgnoreCase("www.domain.com", "domain") = "www.domain.com"
	 * StringUtil.removeStartIgnoreCase("abc", "")    = "abc"
	 * </pre>
	 *
	 * @param str
	 *            the source String to search, may be null
	 * @param remove
	 *            the String to search for (case insensitive) and remove, may be null
	 * @return the substring with the string removed if found, {@code null} if null String input
	 */
	public static String removeStartIgnoreCase(final String str, final String remove) {
		return StringUtils.removeStartIgnoreCase(str, remove);
	}

	/**
	 * <p>
	 * Removes a substring only if it is at the end of a source string, otherwise returns the source string.
	 * </p>
	 *
	 * <p>
	 * A {@code null} source string will return {@code null}. An empty ("") source string will return the empty string. A {@code null} search string
	 * will return the source string.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.removeEnd(null, *)      = null
	 * StringUtil.removeEnd("", *)        = ""
	 * StringUtil.removeEnd(*, null)      = *
	 * StringUtil.removeEnd("www.domain.com", ".com.")  = "www.domain.com"
	 * StringUtil.removeEnd("www.domain.com", ".com")   = "www.domain"
	 * StringUtil.removeEnd("www.domain.com", "domain") = "www.domain.com"
	 * StringUtil.removeEnd("abc", "")    = "abc"
	 * </pre>
	 *
	 * @param str
	 *            the source String to search, may be null
	 * @param remove
	 *            the String to search for and remove, may be null
	 * @return the substring with the string removed if found, {@code null} if null String input
	 */
	public static String removeEnd(final String str, final String remove) {
		return StringUtils.removeEnd(str, remove);
	}

	/**
	 * <p>
	 * Case insensitive removal of a substring if it is at the end of a source string, otherwise returns the source string.
	 * </p>
	 *
	 * <p>
	 * A {@code null} source string will return {@code null}. An empty ("") source string will return the empty string. A {@code null} search string
	 * will return the source string.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.removeEndIgnoreCase(null, *)      = null
	 * StringUtil.removeEndIgnoreCase("", *)        = ""
	 * StringUtil.removeEndIgnoreCase(*, null)      = *
	 * StringUtil.removeEndIgnoreCase("www.domain.com", ".com.")  = "www.domain.com"
	 * StringUtil.removeEndIgnoreCase("www.domain.com", ".com")   = "www.domain"
	 * StringUtil.removeEndIgnoreCase("www.domain.com", "domain") = "www.domain.com"
	 * StringUtil.removeEndIgnoreCase("abc", "")    = "abc"
	 * StringUtil.removeEndIgnoreCase("www.domain.com", ".COM") = "www.domain")
	 * StringUtil.removeEndIgnoreCase("www.domain.COM", ".com") = "www.domain")
	 * </pre>
	 *
	 * @param str
	 *            the source String to search, may be null
	 * @param remove
	 *            the String to search for (case insensitive) and remove, may be null
	 * @return the substring with the string removed if found, {@code null} if null String input
	 */
	public static String removeEndIgnoreCase(final String str, final String remove) {
		return StringUtils.removeEndIgnoreCase(str, remove);
	}

	/**
	 * <p>
	 * Removes all occurrences of a substring from within the source string.
	 * </p>
	 *
	 * <p>
	 * A {@code null} source string will return {@code null}. An empty ("") source string will return the empty string. A {@code null} remove string
	 * will return the source string. An empty ("") remove string will return the source string.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.remove(null, *)        = null
	 * StringUtil.remove("", *)          = ""
	 * StringUtil.remove(*, null)        = *
	 * StringUtil.remove(*, "")          = *
	 * StringUtil.remove("queued", "ue") = "qd"
	 * StringUtil.remove("queued", "zz") = "queued"
	 * </pre>
	 *
	 * @param str
	 *            the source String to search, may be null
	 * @param remove
	 *            the String to search for and remove, may be null
	 * @return the substring with the string removed if found, {@code null} if null String input
	 */
	public static String remove(final String str, final String remove) {
		return StringUtils.remove(str, remove);
	}

	/**
	 * <p>
	 * Case insensitive removal of all occurrences of a substring from within the source string.
	 * </p>
	 *
	 * <p>
	 * A {@code null} source string will return {@code null}. An empty ("") source string will return the empty string. A {@code null} remove string
	 * will return the source string. An empty ("") remove string will return the source string.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.removeIgnoreCase(null, *)        = null
	 * StringUtil.removeIgnoreCase("", *)          = ""
	 * StringUtil.removeIgnoreCase(*, null)        = *
	 * StringUtil.removeIgnoreCase(*, "")          = *
	 * StringUtil.removeIgnoreCase("queued", "ue") = "qd"
	 * StringUtil.removeIgnoreCase("queued", "zz") = "queued"
	 * StringUtil.removeIgnoreCase("quEUed", "UE") = "qd"
	 * StringUtil.removeIgnoreCase("queued", "zZ") = "queued"
	 * </pre>
	 *
	 * @param str
	 *            the source String to search, may be null
	 * @param remove
	 *            the String to search for (case insensitive) and remove, may be null
	 * @return the substring with the string removed if found, {@code null} if null String input
	 */
	public static String removeIgnoreCase(final String str, final String remove) {
		return StringUtils.removeIgnoreCase(str, remove);
	}

	/**
	 * <p>
	 * Removes each substring of the text String that matches the given regular expression.
	 * </p>
	 *
	 * This method is a {@code null} safe equivalent to:
	 * <ul>
	 * <li>{@code text.replaceAll(regex, StringUtil.EMPTY)}</li>
	 * <li>{@code Pattern.compile(regex).matcher(text).replaceAll(StringUtil.EMPTY)}</li>
	 * </ul>
	 *
	 * <p>
	 * A {@code null} reference passed to this method is a no-op.
	 * </p>
	 *
	 * <p>
	 * Unlike in the {@link #removePattern(String, String)} method, the {@link Pattern#DOTALL} option is NOT automatically added. To use the DOTALL
	 * option prepend <code>"(?s)"</code> to the regex. DOTALL is also know as single-line mode in Perl.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.removeAll(null, *)      = null
	 * StringUtil.removeAll("any", null)  = "any"
	 * StringUtil.removeAll("any", "")    = "any"
	 * StringUtil.removeAll("any", ".*")  = ""
	 * StringUtil.removeAll("any", ".+")  = ""
	 * StringUtil.removeAll("abc", ".?")  = ""
	 * StringUtil.removeAll("A&lt;__&gt;\n&lt;__&gt;B", "&lt;.*&gt;")      = "A\nB"
	 * StringUtil.removeAll("A&lt;__&gt;\n&lt;__&gt;B", "(?s)&lt;.*&gt;")  = "AB"
	 * StringUtil.removeAll("ABCabc123abc", "[a-z]")     = "ABC123"
	 * </pre>
	 *
	 * @param text
	 *            text to remove from, may be null
	 * @param regex
	 *            the regular expression to which this string is to be matched
	 * @return the text with any removes processed, {@code null} if null String input
	 *
	 * @throws java.util.regex.PatternSyntaxException
	 *             if the regular expression's syntax is invalid
	 *
	 * @see #replaceAll(String, String, String)
	 * @see #removePattern(String, String)
	 * @see String#replaceAll(String, String)
	 * @see Pattern
	 * @see Pattern#DOTALL
	 */
	public static String removeAll(final String text, final String regex) {
		return StringUtils.removeAll(text, regex);
	}

	/**
	 * <p>
	 * Removes the first substring of the text string that matches the given regular expression.
	 * </p>
	 *
	 * This method is a {@code null} safe equivalent to:
	 * <ul>
	 * <li>{@code text.replaceFirst(regex, StringUtil.EMPTY)}</li>
	 * <li>{@code Pattern.compile(regex).matcher(text).replaceFirst(StringUtil.EMPTY)}</li>
	 * </ul>
	 *
	 * <p>
	 * A {@code null} reference passed to this method is a no-op.
	 * </p>
	 *
	 * <p>
	 * The {@link Pattern#DOTALL} option is NOT automatically added. To use the DOTALL option prepend <code>"(?s)"</code> to the regex. DOTALL is also
	 * know as single-line mode in Perl.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.removeFirst(null, *)      = null
	 * StringUtil.removeFirst("any", null)  = "any"
	 * StringUtil.removeFirst("any", "")    = "any"
	 * StringUtil.removeFirst("any", ".*")  = ""
	 * StringUtil.removeFirst("any", ".+")  = ""
	 * StringUtil.removeFirst("abc", ".?")  = "bc"
	 * StringUtil.removeFirst("A&lt;__&gt;\n&lt;__&gt;B", "&lt;.*&gt;")      = "A\n&lt;__&gt;B"
	 * StringUtil.removeFirst("A&lt;__&gt;\n&lt;__&gt;B", "(?s)&lt;.*&gt;")  = "AB"
	 * StringUtil.removeFirst("ABCabc123", "[a-z]")          = "ABCbc123"
	 * StringUtil.removeFirst("ABCabc123abc", "[a-z]+")      = "ABC123abc"
	 * </pre>
	 *
	 * @param text
	 *            text to remove from, may be null
	 * @param regex
	 *            the regular expression to which this string is to be matched
	 * @return the text with the first replacement processed, {@code null} if null String input
	 *
	 * @throws java.util.regex.PatternSyntaxException
	 *             if the regular expression's syntax is invalid
	 *
	 * @see #replaceFirst(String, String, String)
	 * @see String#replaceFirst(String, String)
	 * @see Pattern
	 * @see Pattern#DOTALL
	 */
	public static String removeFirst(final String text, final String regex) {
		return StringUtils.removeFirst(text, regex);
	}

	// Replacing
	// -----------------------------------------------------------------------
	/**
	 * <p>
	 * Replaces a String with another String inside a larger String, once.
	 * </p>
	 *
	 * <p>
	 * A {@code null} reference passed to this method is a no-op.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.replaceOnce(null, *, *)        = null
	 * StringUtil.replaceOnce("", *, *)          = ""
	 * StringUtil.replaceOnce("any", null, *)    = "any"
	 * StringUtil.replaceOnce("any", *, null)    = "any"
	 * StringUtil.replaceOnce("any", "", *)      = "any"
	 * StringUtil.replaceOnce("aba", "a", null)  = "aba"
	 * StringUtil.replaceOnce("aba", "a", "")    = "ba"
	 * StringUtil.replaceOnce("aba", "a", "z")   = "zba"
	 * </pre>
	 *
	 * @see #replace(String text, String searchString, String replacement, int max)
	 * @param text
	 *            text to search and replace in, may be null
	 * @param searchString
	 *            the String to search for, may be null
	 * @param replacement
	 *            the String to replace with, may be null
	 * @return the text with any replacements processed, {@code null} if null String input
	 */
	public static String replaceOnce(final String text, final String searchString, final String replacement) {
		return StringUtils.replaceOnce(text, searchString, replacement);
	}

	/**
	 * <p>
	 * Case insensitively replaces a String with another String inside a larger String, once.
	 * </p>
	 *
	 * <p>
	 * A {@code null} reference passed to this method is a no-op.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.replaceOnceIgnoreCase(null, *, *)        = null
	 * StringUtil.replaceOnceIgnoreCase("", *, *)          = ""
	 * StringUtil.replaceOnceIgnoreCase("any", null, *)    = "any"
	 * StringUtil.replaceOnceIgnoreCase("any", *, null)    = "any"
	 * StringUtil.replaceOnceIgnoreCase("any", "", *)      = "any"
	 * StringUtil.replaceOnceIgnoreCase("aba", "a", null)  = "aba"
	 * StringUtil.replaceOnceIgnoreCase("aba", "a", "")    = "ba"
	 * StringUtil.replaceOnceIgnoreCase("aba", "a", "z")   = "zba"
	 * StringUtil.replaceOnceIgnoreCase("FoOFoofoo", "foo", "") = "Foofoo"
	 * </pre>
	 *
	 * @see #replaceIgnoreCase(String text, String searchString, String replacement, int max)
	 * @param text
	 *            text to search and replace in, may be null
	 * @param searchString
	 *            the String to search for (case insensitive), may be null
	 * @param replacement
	 *            the String to replace with, may be null
	 * @return the text with any replacements processed, {@code null} if null String input
	 */
	public static String replaceOnceIgnoreCase(final String text, final String searchString, final String replacement) {
		return StringUtils.replaceIgnoreCase(text, searchString, replacement);
	}

	/**
	 * <p>
	 * Replaces each substring of the text String that matches the given regular expression with the given replacement.
	 * </p>
	 *
	 * This method is a {@code null} safe equivalent to:
	 * <ul>
	 * <li>{@code text.replaceAll(regex, replacement)}</li>
	 * <li>{@code Pattern.compile(regex).matcher(text).replaceAll(replacement)}</li>
	 * </ul>
	 *
	 * <p>
	 * A {@code null} reference passed to this method is a no-op.
	 * </p>
	 *
	 * <p>
	 * Unlike in the {@link #replacePattern(String, String, String)} method, the {@link Pattern#DOTALL} option is NOT automatically added. To use the
	 * DOTALL option prepend <code>"(?s)"</code> to the regex. DOTALL is also know as single-line mode in Perl.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.replaceAll(null, *, *)       = null
	 * StringUtil.replaceAll("any", null, *)   = "any"
	 * StringUtil.replaceAll("any", *, null)   = "any"
	 * StringUtil.replaceAll("", "", "zzz")    = "zzz"
	 * StringUtil.replaceAll("", ".*", "zzz")  = "zzz"
	 * StringUtil.replaceAll("", ".+", "zzz")  = ""
	 * StringUtil.replaceAll("abc", "", "ZZ")  = "ZZaZZbZZcZZ"
	 * StringUtil.replaceAll("&lt;__&gt;\n&lt;__&gt;", "&lt;.*&gt;", "z")      = "z\nz"
	 * StringUtil.replaceAll("&lt;__&gt;\n&lt;__&gt;", "(?s)&lt;.*&gt;", "z")  = "z"
	 * StringUtil.replaceAll("ABCabc123", "[a-z]", "_")       = "ABC___123"
	 * StringUtil.replaceAll("ABCabc123", "[^A-Z0-9]+", "_")  = "ABC_123"
	 * StringUtil.replaceAll("ABCabc123", "[^A-Z0-9]+", "")   = "ABC123"
	 * StringUtil.replaceAll("Lorem ipsum  dolor   sit", "( +)([a-z]+)", "_$2")  = "Lorem_ipsum_dolor_sit"
	 * </pre>
	 *
	 * @param text
	 *            text to search and replace in, may be null
	 * @param regex
	 *            the regular expression to which this string is to be matched
	 * @param replacement
	 *            the string to be substituted for each match
	 * @return the text with any replacements processed, {@code null} if null String input
	 *
	 * @throws java.util.regex.PatternSyntaxException
	 *             if the regular expression's syntax is invalid
	 *
	 * @see #replacePattern(String, String, String)
	 * @see String#replaceAll(String, String)
	 * @see Pattern
	 * @see Pattern#DOTALL
	 */
	public static String replaceAll(final String text, final String regex, final String replacement) {
		return StringUtils.replaceAll(text, regex, replacement);
	}

	/**
	 * <p>
	 * Replaces the first substring of the text string that matches the given regular expression with the given replacement.
	 * </p>
	 *
	 * This method is a {@code null} safe equivalent to:
	 * <ul>
	 * <li>{@code text.replaceFirst(regex, replacement)}</li>
	 * <li>{@code Pattern.compile(regex).matcher(text).replaceFirst(replacement)}</li>
	 * </ul>
	 *
	 * <p>
	 * A {@code null} reference passed to this method is a no-op.
	 * </p>
	 *
	 * <p>
	 * The {@link Pattern#DOTALL} option is NOT automatically added. To use the DOTALL option prepend <code>"(?s)"</code> to the regex. DOTALL is also
	 * know as single-line mode in Perl.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.replaceFirst(null, *, *)       = null
	 * StringUtil.replaceFirst("any", null, *)   = "any"
	 * StringUtil.replaceFirst("any", *, null)   = "any"
	 * StringUtil.replaceFirst("", "", "zzz")    = "zzz"
	 * StringUtil.replaceFirst("", ".*", "zzz")  = "zzz"
	 * StringUtil.replaceFirst("", ".+", "zzz")  = ""
	 * StringUtil.replaceFirst("abc", "", "ZZ")  = "ZZabc"
	 * StringUtil.replaceFirst("&lt;__&gt;\n&lt;__&gt;", "&lt;.*&gt;", "z")      = "z\n&lt;__&gt;"
	 * StringUtil.replaceFirst("&lt;__&gt;\n&lt;__&gt;", "(?s)&lt;.*&gt;", "z")  = "z"
	 * StringUtil.replaceFirst("ABCabc123", "[a-z]", "_")          = "ABC_bc123"
	 * StringUtil.replaceFirst("ABCabc123abc", "[^A-Z0-9]+", "_")  = "ABC_123abc"
	 * StringUtil.replaceFirst("ABCabc123abc", "[^A-Z0-9]+", "")   = "ABC123abc"
	 * StringUtil.replaceFirst("Lorem ipsum  dolor   sit", "( +)([a-z]+)", "_$2")  = "Lorem_ipsum  dolor   sit"
	 * </pre>
	 *
	 * @param text
	 *            text to search and replace in, may be null
	 * @param regex
	 *            the regular expression to which this string is to be matched
	 * @param replacement
	 *            the string to be substituted for the first match
	 * @return the text with the first replacement processed, {@code null} if null String input
	 *
	 * @throws java.util.regex.PatternSyntaxException
	 *             if the regular expression's syntax is invalid
	 *
	 * @see String#replaceFirst(String, String)
	 * @see Pattern
	 * @see Pattern#DOTALL
	 */
	public static String replaceFirst(final String text, final String regex, final String replacement) {
		return StringUtils.replaceFirst(text, regex, replacement);
	}

	/**
	 * <p>
	 * Replaces all occurrences of a String within another String.
	 * </p>
	 *
	 * <p>
	 * A {@code null} reference passed to this method is a no-op.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.replace(null, *, *)        = null
	 * StringUtil.replace("", *, *)          = ""
	 * StringUtil.replace("any", null, *)    = "any"
	 * StringUtil.replace("any", *, null)    = "any"
	 * StringUtil.replace("any", "", *)      = "any"
	 * StringUtil.replace("aba", "a", null)  = "aba"
	 * StringUtil.replace("aba", "a", "")    = "b"
	 * StringUtil.replace("aba", "a", "z")   = "zbz"
	 * </pre>
	 *
	 * @see #replace(String text, String searchString, String replacement, int max)
	 * @param text
	 *            text to search and replace in, may be null
	 * @param searchString
	 *            the String to search for, may be null
	 * @param replacement
	 *            the String to replace it with, may be null
	 * @return the text with any replacements processed, {@code null} if null String input
	 */
	public static String replace(final String text, final String searchString, final String replacement) {
		return StringUtils.replace(text, searchString, replacement);
	}

	/**
	 * <p>
	 * Case insensitively replaces all occurrences of a String within another String.
	 * </p>
	 *
	 * <p>
	 * A {@code null} reference passed to this method is a no-op.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.replaceIgnoreCase(null, *, *)        = null
	 * StringUtil.replaceIgnoreCase("", *, *)          = ""
	 * StringUtil.replaceIgnoreCase("any", null, *)    = "any"
	 * StringUtil.replaceIgnoreCase("any", *, null)    = "any"
	 * StringUtil.replaceIgnoreCase("any", "", *)      = "any"
	 * StringUtil.replaceIgnoreCase("aba", "a", null)  = "aba"
	 * StringUtil.replaceIgnoreCase("abA", "A", "")    = "b"
	 * StringUtil.replaceIgnoreCase("aba", "A", "z")   = "zbz"
	 * </pre>
	 *
	 * @see #replaceIgnoreCase(String text, String searchString, String replacement, int max)
	 * @param text
	 *            text to search and replace in, may be null
	 * @param searchString
	 *            the String to search for (case insensitive), may be null
	 * @param replacement
	 *            the String to replace it with, may be null
	 * @return the text with any replacements processed, {@code null} if null String input
	 */
	public static String replaceIgnoreCase(final String text, final String searchString, final String replacement) {
		return StringUtils.replaceIgnoreCase(text, searchString, replacement);
	}

	// Replace, character based
	// -----------------------------------------------------------------------
	/**
	 * <p>
	 * Replaces all occurrences of a character in a String with another. This is a null-safe version of {@link String#replace(char, char)}.
	 * </p>
	 *
	 * <p>
	 * A {@code null} string input returns {@code null}. An empty ("") string input returns an empty string.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.replaceChars(null, *, *)        = null
	 * StringUtil.replaceChars("", *, *)          = ""
	 * StringUtil.replaceChars("abcba", 'b', 'y') = "aycya"
	 * StringUtil.replaceChars("abcba", 'z', 'y') = "abcba"
	 * </pre>
	 *
	 * @param str
	 *            String to replace characters in, may be null
	 * @param searchChar
	 *            the character to search for, may be null
	 * @param replaceChar
	 *            the character to replace, may be null
	 * @return modified String, {@code null} if null string input
	 */
	public static String replaceChars(final String str, final char searchChar, final char replaceChar) {
		return StringUtils.replaceChars(str, searchChar, replaceChar);
	}

	// Padding
	// -----------------------------------------------------------------------
	/**
	 * <p>
	 * Repeat a String {@code repeat} times to form a new String.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.repeat(null, 2) = null
	 * StringUtil.repeat("", 0)   = ""
	 * StringUtil.repeat("", 2)   = ""
	 * StringUtil.repeat("a", 3)  = "aaa"
	 * StringUtil.repeat("ab", 2) = "abab"
	 * StringUtil.repeat("a", -2) = ""
	 * </pre>
	 *
	 * @param str
	 *            the String to repeat, may be null
	 * @param repeat
	 *            number of times to repeat str, negative treated as zero
	 * @return a new String consisting of the original String repeated, {@code null} if null String input
	 */
	public static String repeat(final String str, final int repeat) {
		return StringUtils.repeat(str, repeat);
	}

	/**
	 * <p>
	 * Repeat a String {@code repeat} times to form a new String, with a String separator injected each time.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.repeat(null, null, 2) = null
	 * StringUtil.repeat(null, "x", 2)  = null
	 * StringUtil.repeat("", null, 0)   = ""
	 * StringUtil.repeat("", "", 2)     = ""
	 * StringUtil.repeat("", "x", 3)    = "xxx"
	 * StringUtil.repeat("?", ", ", 3)  = "?, ?, ?"
	 * </pre>
	 *
	 * @param str
	 *            the String to repeat, may be null
	 * @param separator
	 *            the String to inject, may be null
	 * @param repeat
	 *            number of times to repeat str, negative treated as zero
	 * @return a new String consisting of the original String repeated, {@code null} if null String input
	 */
	public static String repeat(final String str, final String separator, final int repeat) {
		return StringUtils.repeat(str, separator, repeat);
	}

	/**
	 * <p>
	 * Returns padding using the specified delimiter repeated to a given length.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.repeat('e', 0)  = ""
	 * StringUtil.repeat('e', 3)  = "eee"
	 * StringUtil.repeat('e', -2) = ""
	 * </pre>
	 *
	 * <p>
	 * Note: this method doesn't not support padding with <a href= "http://www.unicode.org/glossary/#supplementary_character">Unicode Supplementary
	 * Characters</a> as they require a pair of {@code char}s to be represented. If you are needing to support full I18N of your applications consider
	 * using {@link #repeat(String, int)} instead.
	 * </p>
	 *
	 * @param ch
	 *            character to repeat
	 * @param repeat
	 *            number of times to repeat char, negative treated as zero
	 * @return String with repeated character
	 * @see #repeat(String, int)
	 */
	public static String repeat(final char ch, final int repeat) {
		return StringUtils.repeat(ch, repeat);
	}

	/**
	 * <p>
	 * Left pad a String with a specified String.
	 * </p>
	 *
	 * <p>
	 * Pad to a size of {@code size}.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.leftPad(null, *, *)      = null
	 * StringUtil.leftPad("", 3, "z")      = "zzz"
	 * StringUtil.leftPad("bat", 3, "yz")  = "bat"
	 * StringUtil.leftPad("bat", 5, "yz")  = "yzbat"
	 * StringUtil.leftPad("bat", 8, "yz")  = "yzyzybat"
	 * StringUtil.leftPad("bat", 1, "yz")  = "bat"
	 * StringUtil.leftPad("bat", -1, "yz") = "bat"
	 * StringUtil.leftPad("bat", 5, null)  = "  bat"
	 * StringUtil.leftPad("bat", 5, "")    = "  bat"
	 * </pre>
	 *
	 * @param str
	 *            the String to pad out, may be null
	 * @param size
	 *            the size to pad to
	 * @param padStr
	 *            the String to pad with, null or empty treated as single space
	 * @return left padded String or original String if no padding is necessary, {@code null} if null String input
	 */
	public static String leftPad(final String str, final int size, String padStr) {
		return StringUtils.leftPad(str, size, padStr);
	}

	/**
	 * <p>
	 * Right pad a String with a specified String.
	 * </p>
	 *
	 * <p>
	 * The String is padded to the size of {@code size}.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.rightPad(null, *, *)      = null
	 * StringUtil.rightPad("", 3, "z")      = "zzz"
	 * StringUtil.rightPad("bat", 3, "yz")  = "bat"
	 * StringUtil.rightPad("bat", 5, "yz")  = "batyz"
	 * StringUtil.rightPad("bat", 8, "yz")  = "batyzyzy"
	 * StringUtil.rightPad("bat", 1, "yz")  = "bat"
	 * StringUtil.rightPad("bat", -1, "yz") = "bat"
	 * StringUtil.rightPad("bat", 5, null)  = "bat  "
	 * StringUtil.rightPad("bat", 5, "")    = "bat  "
	 * </pre>
	 *
	 * @param str
	 *            the String to pad out, may be null
	 * @param size
	 *            the size to pad to
	 * @param padStr
	 *            the String to pad with, null or empty treated as single space
	 * @return right padded String or original String if no padding is necessary, {@code null} if null String input
	 */
	public static String rightPad(final String str, final int size, String padStr) {
		return StringUtils.rightPad(str, size, padStr);
	}

	/**
	 * Gets a CharSequence length or {@code 0} if the CharSequence is {@code null}.
	 *
	 * @param cs
	 *            a CharSequence or {@code null}
	 * @return CharSequence length or {@code 0} if the CharSequence is {@code null}.
	 */
	public static int length(final CharSequence cs) {
		return StringUtils.length(cs);
	}

	// Centering
	// -----------------------------------------------------------------------
	/**
	 * <p>
	 * Centers a String in a larger String of size {@code size}. Uses a supplied String as the value to pad the String with.
	 * </p>
	 *
	 * <p>
	 * If the size is less than the String length, the String is returned. A {@code null} String returns {@code null}. A negative size is treated as
	 * zero.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.center(null, *, *)     = null
	 * StringUtil.center("", 4, " ")     = "    "
	 * StringUtil.center("ab", -1, " ")  = "ab"
	 * StringUtil.center("ab", 4, " ")   = " ab "
	 * StringUtil.center("abcd", 2, " ") = "abcd"
	 * StringUtil.center("a", 4, " ")    = " a  "
	 * StringUtil.center("a", 4, "yz")   = "yayz"
	 * StringUtil.center("abc", 7, null) = "  abc  "
	 * StringUtil.center("abc", 7, "")   = "  abc  "
	 * </pre>
	 *
	 * @param str
	 *            the String to center, may be null
	 * @param size
	 *            the int size of new String, negative treated as zero
	 * @param padStr
	 *            the String to pad the new String with, must not be null or empty
	 * @return centered String, {@code null} if null String input
	 * @throws IllegalArgumentException
	 *             if padStr is {@code null} or empty
	 */
	public static String center(final String str, final int size, final String padStr) {
		return StringUtils.center(str, size, padStr);
	}

	// Case conversion
	// -----------------------------------------------------------------------
	/**
	 * <p>
	 * Converts a String to upper case as per {@link String#toUpperCase()}.
	 * </p>
	 *
	 * <p>
	 * A {@code null} input String returns {@code null}.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.upperCase(null)  = null
	 * StringUtil.upperCase("")    = ""
	 * StringUtil.upperCase("aBc") = "ABC"
	 * </pre>
	 *
	 * <p>
	 * <strong>Note:</strong> As described in the documentation for {@link String#toUpperCase()}, the result of this method is affected by the current
	 * locale. For platform-independent case transformations, the method {@link #lowerCase(String, Locale)} should be used with a specific locale
	 * (e.g. {@link Locale#ENGLISH}).
	 * </p>
	 *
	 * @param str
	 *            the String to upper case, may be null
	 * @return the upper cased String, {@code null} if null String input
	 */
	public static String upperCase(final String str) {
		return StringUtils.upperCase(str);
	}

	/**
	 * <p>
	 * Converts a String to lower case as per {@link String#toLowerCase()}.
	 * </p>
	 *
	 * <p>
	 * A {@code null} input String returns {@code null}.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.lowerCase(null)  = null
	 * StringUtil.lowerCase("")    = ""
	 * StringUtil.lowerCase("aBc") = "abc"
	 * </pre>
	 *
	 * <p>
	 * <strong>Note:</strong> As described in the documentation for {@link String#toLowerCase()}, the result of this method is affected by the current
	 * locale. For platform-independent case transformations, the method {@link #lowerCase(String, Locale)} should be used with a specific locale
	 * (e.g. {@link Locale#ENGLISH}).
	 * </p>
	 *
	 * @param str
	 *            the String to lower case, may be null
	 * @return the lower cased String, {@code null} if null String input
	 */
	public static String lowerCase(final String str) {
		return StringUtils.lowerCase(str);
	}

	/**
	 * <p>
	 * Capitalizes a String changing the first character to title case as per {@link Character#toTitleCase(char)}. No other characters are changed.
	 * </p>
	 *
	 * <p>
	 * For a word based algorithm, see {@link org.apache.commons.lang3.text.WordUtils#capitalize(String)}. A {@code null} input String returns
	 * {@code null}.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.capitalize(null)  = null
	 * StringUtil.capitalize("")    = ""
	 * StringUtil.capitalize("cat") = "Cat"
	 * StringUtil.capitalize("cAt") = "CAt"
	 * StringUtil.capitalize("'cat'") = "'cat'"
	 * </pre>
	 *
	 * @param str
	 *            the String to capitalize, may be null
	 * @return the capitalized String, {@code null} if null String input
	 * @see org.apache.commons.lang3.text.WordUtils#capitalize(String)
	 * @see #uncapitalize(String)
	 */
	public static String capitalize(final String str) {
		return StringUtils.capitalize(str);
	}

	/**
	 * <p>
	 * Uncapitalizes a String, changing the first character to lower case as per {@link Character#toLowerCase(char)}. No other characters are changed.
	 * </p>
	 *
	 * <p>
	 * For a word based algorithm, see {@link org.apache.commons.lang3.text.WordUtils#uncapitalize(String)}. A {@code null} input String returns
	 * {@code null}.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.uncapitalize(null)  = null
	 * StringUtil.uncapitalize("")    = ""
	 * StringUtil.uncapitalize("cat") = "cat"
	 * StringUtil.uncapitalize("Cat") = "cat"
	 * StringUtil.uncapitalize("CAT") = "cAT"
	 * </pre>
	 *
	 * @param str
	 *            the String to uncapitalize, may be null
	 * @return the uncapitalized String, {@code null} if null String input
	 * @see org.apache.commons.lang3.text.WordUtils#uncapitalize(String)
	 * @see #capitalize(String)
	 */
	public static String uncapitalize(final String str) {
		return StringUtils.uncapitalize(str);
	}

	// Character Tests
	// -----------------------------------------------------------------------
	/**
	 * <p>
	 * Checks if the CharSequence contains only whitespace.
	 * </p>
	 *
	 * <p>
	 * {@code null} will return {@code false}. An empty CharSequence (length()=0) will return {@code true}.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.isWhitespace(null)   = false
	 * StringUtil.isWhitespace("")     = true
	 * StringUtil.isWhitespace("  ")   = true
	 * StringUtil.isWhitespace("abc")  = false
	 * StringUtil.isWhitespace("ab2c") = false
	 * StringUtil.isWhitespace("ab-c") = false
	 * </pre>
	 *
	 * @param cs
	 *            the CharSequence to check, may be null
	 * @return {@code true} if only contains whitespace, and is non-null
	 */
	public static boolean isWhitespace(final CharSequence cs) {
		return StringUtils.isWhitespace(cs);
	}

	// Reversing
	// -----------------------------------------------------------------------
	/**
	 * <p>
	 * Reverses a String as per {@link StringBuilder#reverse()}.
	 * </p>
	 *
	 * <p>
	 * A {@code null} String returns {@code null}.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.reverse(null)  = null
	 * StringUtil.reverse("")    = ""
	 * StringUtil.reverse("bat") = "tab"
	 * </pre>
	 *
	 * @param str
	 *            the String to reverse, may be null
	 * @return the reversed String, {@code null} if null String input
	 */
	public static String reverse(final String str) {
		return StringUtils.reverse(str);
	}

	// Abbreviating
	// -----------------------------------------------------------------------
	/**
	 * <p>
	 * Abbreviates a String using ellipses. This will turn "Now is the time for all good men" into "Now is the time for..."
	 * </p>
	 *
	 * <p>
	 * Specifically:
	 * </p>
	 * <ul>
	 * <li>If the number of characters in {@code str} is less than or equal to {@code maxWidth}, return {@code str}.</li>
	 * <li>Else abbreviate it to {@code (substring(str, 0, max-3) + "...")}.</li>
	 * <li>If {@code maxWidth} is less than {@code 4}, throw an {@code IllegalArgumentException}.</li>
	 * <li>In no case will it return a String of length greater than {@code maxWidth}.</li>
	 * </ul>
	 *
	 * <pre>
	 * StringUtil.abbreviate(null, *)      = null
	 * StringUtil.abbreviate("", 4)        = ""
	 * StringUtil.abbreviate("abcdefg", 6) = "abc..."
	 * StringUtil.abbreviate("abcdefg", 7) = "abcdefg"
	 * StringUtil.abbreviate("abcdefg", 8) = "abcdefg"
	 * StringUtil.abbreviate("abcdefg", 4) = "a..."
	 * StringUtil.abbreviate("abcdefg", 3) = IllegalArgumentException
	 * </pre>
	 *
	 * @param str
	 *            the String to check, may be null
	 * @param maxWidth
	 *            maximum length of result String, must be at least 4
	 * @return abbreviated String, {@code null} if null String input
	 * @throws IllegalArgumentException
	 *             if the width is too small
	 */
	public static String abbreviate(final String str, final int maxWidth) {
		return StringUtils.abbreviate(str, maxWidth);
	}

	// startsWith
	// -----------------------------------------------------------------------
	/**
	 * <p>
	 * Check if a CharSequence starts with a specified prefix.
	 * </p>
	 *
	 * <p>
	 * {@code null}s are handled without exceptions. Two {@code null} references are considered to be equal. The comparison is case sensitive.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.startsWith(null, null)      = true
	 * StringUtil.startsWith(null, "abc")     = false
	 * StringUtil.startsWith("abcdef", null)  = false
	 * StringUtil.startsWith("abcdef", "abc") = true
	 * StringUtil.startsWith("ABCDEF", "abc") = false
	 * </pre>
	 *
	 * @see String#startsWith(String)
	 * @param str
	 *            the CharSequence to check, may be null
	 * @param prefix
	 *            the prefix to find, may be null
	 * @return {@code true} if the CharSequence starts with the prefix, case sensitive, or both {@code null}
	 */
	public static boolean startsWith(final CharSequence str, final CharSequence prefix) {
		return StringUtils.startsWith(str, prefix);
	}

	/**
	 * <p>
	 * Case insensitive check if a CharSequence starts with a specified prefix.
	 * </p>
	 *
	 * <p>
	 * {@code null}s are handled without exceptions. Two {@code null} references are considered to be equal. The comparison is case insensitive.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.startsWithIgnoreCase(null, null)      = true
	 * StringUtil.startsWithIgnoreCase(null, "abc")     = false
	 * StringUtil.startsWithIgnoreCase("abcdef", null)  = false
	 * StringUtil.startsWithIgnoreCase("abcdef", "abc") = true
	 * StringUtil.startsWithIgnoreCase("ABCDEF", "abc") = true
	 * </pre>
	 *
	 * @see String#startsWith(String)
	 * @param str
	 *            the CharSequence to check, may be null
	 * @param prefix
	 *            the prefix to find, may be null
	 * @return {@code true} if the CharSequence starts with the prefix, case insensitive, or both {@code null}
	 */
	public static boolean startsWithIgnoreCase(final CharSequence str, final CharSequence prefix) {
		return StringUtils.startsWithIgnoreCase(str, prefix);
	}

	// endsWith
	// -----------------------------------------------------------------------
	/**
	 * <p>
	 * Check if a CharSequence ends with a specified suffix.
	 * </p>
	 *
	 * <p>
	 * {@code null}s are handled without exceptions. Two {@code null} references are considered to be equal. The comparison is case sensitive.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.endsWith(null, null)      = true
	 * StringUtil.endsWith(null, "def")     = false
	 * StringUtil.endsWith("abcdef", null)  = false
	 * StringUtil.endsWith("abcdef", "def") = true
	 * StringUtil.endsWith("ABCDEF", "def") = false
	 * StringUtil.endsWith("ABCDEF", "cde") = false
	 * StringUtil.endsWith("ABCDEF", "")    = true
	 * </pre>
	 *
	 * @see String#endsWith(String)
	 * @param str
	 *            the CharSequence to check, may be null
	 * @param suffix
	 *            the suffix to find, may be null
	 * @return {@code true} if the CharSequence ends with the suffix, case sensitive, or both {@code null}
	 */
	public static boolean endsWith(final CharSequence str, final CharSequence suffix) {
		return StringUtils.endsWith(str, suffix);
	}

	/**
	 * <p>
	 * Case insensitive check if a CharSequence ends with a specified suffix.
	 * </p>
	 *
	 * <p>
	 * {@code null}s are handled without exceptions. Two {@code null} references are considered to be equal. The comparison is case insensitive.
	 * </p>
	 *
	 * <pre>
	 * StringUtil.endsWithIgnoreCase(null, null)      = true
	 * StringUtil.endsWithIgnoreCase(null, "def")     = false
	 * StringUtil.endsWithIgnoreCase("abcdef", null)  = false
	 * StringUtil.endsWithIgnoreCase("abcdef", "def") = true
	 * StringUtil.endsWithIgnoreCase("ABCDEF", "def") = true
	 * StringUtil.endsWithIgnoreCase("ABCDEF", "cde") = false
	 * </pre>
	 *
	 * @see String#endsWith(String)
	 * @param str
	 *            the CharSequence to check, may be null
	 * @param suffix
	 *            the suffix to find, may be null
	 * @return {@code true} if the CharSequence ends with the suffix, case insensitive, or both {@code null}
	 */
	public static boolean endsWithIgnoreCase(final CharSequence str, final CharSequence suffix) {
		return StringUtils.endsWithIgnoreCase(str, suffix);
	}

	/**
	 * Returns the result of calling {@code toString} for a non-{@code
	 * null} argument and {@code "null"} for a {@code null} argument.
	 *
	 * @param o
	 *            an object
	 * @return the result of calling {@code toString} for a non-{@code
	 * null} argument and {@code "null"} for a {@code null} argument
	 * @see Object#toString
	 * @see String#valueOf(Object)
	 */
	public static String toString(final Object obj) {
		return (obj == null) ? "" : obj.toString();
	}

	/**
	 * Returns the result of calling {@code toString} on the first argument if the first argument is not {@code null} and returns the second argument
	 * otherwise.
	 *
	 * @param o
	 *            an object
	 * @param defaultIfNull
	 *            string to return if the first argument is {@code null}
	 * @return the result of calling {@code toString} on the first argument if it is not {@code null} and the second argument otherwise.
	 * @see Objects#toString(Object)
	 */
	public static String toString(final Object obj, final String defaultIfNull) {
		return Objects.toString(obj, defaultIfNull);
	}

	/**
	 * <p>
	 * Wraps a String with another String.
	 * </p>
	 * 
	 * <p>
	 * A {@code null} input String returns {@code null}.
	 * </p>
	 * 
	 * <pre>
	 * StringUtil.wrap(null, *)         = null
	 * StringUtil.wrap("", *)           = ""
	 * StringUtil.wrap("ab", null)      = "ab"
	 * StringUtil.wrap("ab", "x")       = "xabx"
	 * StringUtil.wrap("ab", "\"")      = "\"ab\""
	 * StringUtil.wrap("\"ab\"", "\"")  = "\"\"ab\"\""
	 * StringUtil.wrap("ab", "'")       = "'ab'"
	 * StringUtil.wrap("'abcd'", "'")   = "''abcd''"
	 * StringUtil.wrap("\"abcd\"", "'") = "'\"abcd\"'"
	 * StringUtil.wrap("'abcd'", "\"")  = "\"'abcd'\""
	 * </pre>
	 * 
	 * @param str
	 *            the String to be wrapper, may be null
	 * @param wrapWith
	 *            the String that will wrap str
	 * @return wrapped String, {@code null} if null String input
	 */
	public static String wrap(final String str, final String wrapWith) {
		return StringUtils.wrap(str, wrapWith);
	}

	/**
	 * <p>
	 * Wraps a string with a string if that string is missing from the start or end of the given string.
	 * </p>
	 * 
	 * <pre>
	 * StringUtil.wrap(null, *)         = null
	 * StringUtil.wrap("", *)           = ""
	 * StringUtil.wrap("ab", null)      = "ab"
	 * StringUtil.wrap("ab", "x")       = "xabx"
	 * StringUtil.wrap("ab", "\"")      = "\"ab\""
	 * StringUtil.wrap("\"ab\"", "\"")  = "\"ab\""
	 * StringUtil.wrap("ab", "'")       = "'ab'"
	 * StringUtil.wrap("'abcd'", "'")   = "'abcd'"
	 * StringUtil.wrap("\"abcd\"", "'") = "'\"abcd\"'"
	 * StringUtil.wrap("'abcd'", "\"")  = "\"'abcd'\""
	 * StringUtil.wrap("/", "/")  = "/"
	 * StringUtil.wrap("a/b/c", "/")  = "/a/b/c/"
	 * StringUtil.wrap("/a/b/c", "/")  = "/a/b/c/"
	 * StringUtil.wrap("a/b/c/", "/")  = "/a/b/c/"
	 * </pre>
	 * 
	 * @param str
	 *            the string to be wrapped, may be {@code null}
	 * @param wrapWith
	 *            the char that will wrap {@code str}
	 * @return the wrapped string, or {@code null} if {@code str==null}
	 */
	public static String wrapIfMissing(final String str, final String wrapWith) {
		return StringUtils.wrapIfMissing(str, wrapWith);
	}

	/**
	 * Appends the suffix to the end of the string if the string does not already end with any of the suffixes.
	 *
	 * <pre>
	 * StringUtil.appendIfMissing(null, null) = null
	 * StringUtil.appendIfMissing("abc", null) = "abc"
	 * StringUtil.appendIfMissing("", "xyz") = "xyz"
	 * StringUtil.appendIfMissing("abc", "xyz") = "abcxyz"
	 * StringUtil.appendIfMissing("abcxyz", "xyz") = "abcxyz"
	 * StringUtil.appendIfMissing("abcXYZ", "xyz") = "abcXYZxyz"
	 * </pre>
	 *
	 * @param str
	 *            The string.
	 * @param suffix
	 *            The suffix to append to the end of the string.
	 *
	 * @return A new String if suffix was appended, the same string otherwise.
	 */
	public static String appendIfMissing(final String str, final CharSequence suffix) {
		return StringUtils.appendIfMissing(str, suffix);
	}

	/**
	 * Appends the suffix to the end of the string if the string does not already end, case insensitive, with any of the suffixes.
	 *
	 * <pre>
	 * StringUtil.appendIfMissingIgnoreCase(null, null) = null
	 * StringUtil.appendIfMissingIgnoreCase("abc", null) = "abc"
	 * StringUtil.appendIfMissingIgnoreCase("", "xyz") = "xyz"
	 * StringUtil.appendIfMissingIgnoreCase("abc", "xyz") = "abcxyz"
	 * StringUtil.appendIfMissingIgnoreCase("abcxyz", "xyz") = "abcxyz"
	 * StringUtil.appendIfMissingIgnoreCase("abcXYZ", "xyz") = "abcXYZ"
	 * </pre>
	 *
	 * @param str
	 *            The string.
	 * @param suffix
	 *            The suffix to append to the end of the string.
	 *
	 * @return A new String if suffix was appended, the same string otherwise.
	 */
	public static String appendIfMissingIgnoreCase(final String str, final CharSequence suffix) {
		return StringUtils.appendIfMissingIgnoreCase(str, suffix);
	}

	// Escape
	// -----------------------------------------------------------------------
	/**
	 * <p>
	 * Escapes the characters in a <code>String</code> to be suitable to pass to an SQL query.
	 * </p>
	 *
	 * <p>
	 * For example,
	 * 
	 * <pre>
	 * statement.executeQuery("SELECT * FROM MOVIES WHERE TITLE='" + StringEscapeUtils.escapeSql("McHale's Navy") + "'");
	 * </pre>
	 * </p>
	 *
	 * <p>
	 * At present, this method only turns single-quotes into doubled single-quotes (<code>"McHale's Navy"</code> => <code>"McHale''s Navy"</code>). It
	 * does not handle the cases of percent (%) or underscore (_) for use in LIKE clauses.
	 * </p>
	 *
	 * see http://www.jguru.com/faq/view.jsp?EID=8881
	 * 
	 * @param str
	 *            the string to escape, may be null
	 * @return a new String, escaped for SQL, <code>null</code> if null string input
	 */
	public static String escapeSql(final String str) {
		if (str == null) {
			return null;
		}
		return replace(str, "'", "''");
	}

	/**
	 * <p>
	 * Escapes the characters in a {@code String} using Json String rules.
	 * </p>
	 * 
	 * <p>
	 * Escapes any values it finds into their Json String form. Deals correctly with quotes and control-chars (tab, backslash, cr, ff, etc.)
	 * </p>
	 *
	 * <p>
	 * So a tab becomes the characters {@code '\\'} and {@code 't'}.
	 * </p>
	 *
	 * <p>
	 * The only difference between Java strings and Json strings is that in Json, forward-slash (/) is escaped.
	 * </p>
	 *
	 * <p>
	 * See http://www.ietf.org/rfc/rfc4627.txt for further details.
	 * </p>
	 *
	 * <p>
	 * Example:
	 * </p>
	 * 
	 * <pre>
	 * input string: He didn't say, "Stop!"
	 * output string: He didn't say, \"Stop!\"
	 * </pre>
	 *
	 * @param input
	 *            String to escape values in, may be null
	 * @return String with escaped values, {@code null} if null string input
	 */
	public static String escapeJson(final String input) {
		return StringEscapeUtils.escapeJson(input);
	}

	/**
	 * <p>
	 * Returns a {@code String} value for a CSV column enclosed in double quotes, if required.
	 * </p>
	 *
	 * <p>
	 * If the value contains a comma, newline or double quote, then the String value is returned enclosed in double quotes.
	 * </p>
	 *
	 * <p>
	 * Any double quote characters in the value are escaped with another double quote.
	 * </p>
	 *
	 * <p>
	 * If the value does not contain a comma, newline or double quote, then the String value is returned unchanged.
	 * </p>
	 *
	 * @see <a href= "http://en.wikipedia.org/wiki/Comma-separated_values">Wikipedia</a> and <a href="http://tools.ietf.org/html/rfc4180">RFC
	 *      4180</a>.
	 * @param input
	 *            the input CSV column String, may be null
	 * @return the input String, enclosed in double quotes if the value contains a comma, newline or double quote, {@code null} if null string input
	 */
	public static String escapeCsv(final String input) {
		return StringEscapeUtils.escapeCsv(input);
	}

	/**
	 * <p>
	 * Static factory to retrieve a type 4 (pseudo randomly generated) UUID.
	 * </p>
	 *
	 * <p>
	 * The {@code UUID} is generated using a cryptographically strong pseudo random number generator.
	 * </p>
	 *
	 * @return A randomly generated {@code UUID} without "-"
	 */
	public static String uuid() {
		return replace(UUID.randomUUID().toString(), "-", "");
	}

	/**
	 * <p>
	 * Constructs a new {@code String} by specified string using the ASCII charset.
	 * </p>
	 *
	 * @param str
	 *            source string
	 * @throws UnsupportedEncodingException
	 *             If the named charset is not supported
	 */
	public static String toASCII(final String str) throws UnsupportedEncodingException {
		return encoding(str, CharsetUtil.CHARSET_US_ASCII);
	}

	/**
	 * <p>
	 * Constructs a new {@code String} by specified string using the ASCII charset, decoding with origin charset
	 * </p>
	 *
	 * @param str
	 *            source string
	 * @param originCharsetName
	 *            The name of origin charset
	 * @throws UnsupportedEncodingException
	 *             If the named charset is not supported
	 */
	public static String toASCII(final String str, final String originCharsetName) throws UnsupportedEncodingException {
		return encoding(str, originCharsetName, CharsetUtil.CHARSET_US_ASCII);
	}

	/**
	 * <p>
	 * Constructs a new {@code String} by specified string using the ISO-8859-1 charset
	 * </p>
	 *
	 * @param str
	 *            source string
	 * @throws UnsupportedEncodingException
	 *             If the named charset is not supported
	 */
	public static String toISO_8859_1(final String str) throws UnsupportedEncodingException {
		return encoding(str, CharsetUtil.CHARSET_ISO_8859_1);
	}

	/**
	 * <p>
	 * Constructs a new {@code String} by specified string using the ISO-8859-1 charset, decoding with origin charset
	 * </p>
	 *
	 * @param str
	 *            source string
	 * @param originCharsetName
	 *            The name of origin charset
	 * @throws UnsupportedEncodingException
	 *             If the named charset is not supported
	 */
	public static String toISO_8859_1(final String str, final String originCharsetName) throws UnsupportedEncodingException {
		return encoding(str, originCharsetName, CharsetUtil.CHARSET_ISO_8859_1);
	}

	/**
	 * <p>
	 * Constructs a new {@code String} by specified string using the UTF-8 charset
	 * </p>
	 *
	 * @param str
	 *            source string
	 * @throws UnsupportedEncodingException
	 *             If the named charset is not supported
	 */
	public static String toUTF_8(final String str) throws UnsupportedEncodingException {
		return encoding(str, CharsetUtil.CHARSET_UTF_8);
	}

	/**
	 * <p>
	 * Constructs a new {@code String} by specified string using the UTF-8 charset, decoding with origin charset
	 * </p>
	 *
	 * @param str
	 *            source string
	 * @param originCharsetName
	 *            The name of origin charset
	 * @throws UnsupportedEncodingException
	 *             If the named charset is not supported
	 */
	public static String toUTF_8(final String str, final String originCharsetName) throws UnsupportedEncodingException {
		return encoding(str, originCharsetName, CharsetUtil.CHARSET_UTF_8);
	}

	/**
	 * <p>
	 * Constructs a new {@code String} by specified string using the GBK charset
	 * </p>
	 *
	 * @param str
	 *            source string
	 * @throws UnsupportedEncodingException
	 *             If the named charset is not supported
	 */
	public static String toGBK(final String str) throws UnsupportedEncodingException {
		return encoding(str, CharsetUtil.CHARSET_GBK);
	}

	/**
	 * <p>
	 * Constructs a new {@code String} by specified string using the GBK charset, decoding with origin charset
	 * </p>
	 *
	 * @param str
	 *            source string
	 * @param originCharsetName
	 *            The name of origin charset
	 * @throws UnsupportedEncodingException
	 *             If the named charset is not supported
	 */
	public static String toGBK(final String str, final String originCharsetName) throws UnsupportedEncodingException {
		return encoding(str, originCharsetName, CharsetUtil.CHARSET_GBK);
	}

	/**
	 * <p>
	 * Constructs a new {@code String} by specified string using the specified charset.
	 * </p>
	 *
	 * @param str
	 *            source string
	 * @param charsetName
	 *            The name of charset
	 * @throws UnsupportedEncodingException
	 *             If the named charset is not supported
	 */
	public static String encoding(final String str, final String charsetName) throws UnsupportedEncodingException {
		String newStr = str;
		if (isNotBlank(str)) {
			newStr = new String(str.getBytes(), charsetName);
		}
		return newStr;
	}

	/**
	 * <p>
	 * Constructs a new {@code String} by specified string using the specified charset, decoding with origin charset
	 * </p>
	 *
	 * @param str
	 *            source string
	 * @param originCharsetName
	 *            The name of origin charset
	 * @param newCharsetName
	 *            The name of new charset
	 * @throws UnsupportedEncodingException
	 *             If the named charset is not supported
	 */
	public static String encoding(final String str, final String originCharsetName, final String newCharsetName) throws UnsupportedEncodingException {
		String newStr = str;
		if (isNotBlank(str)) {
			newStr = new String(str.getBytes(originCharsetName), newCharsetName);
		}
		return newStr;
	}

	/**
	 * 
	 * @author liuhanning
	 * @date  2017年5月22日 上午11:01:37
	 * @Description 去除特殊字符串
	 * @param str
	 * @return
	 */
	public static String removeSpecialCharacters(String str) {
		if (StringUtil.isEmpty(str)) {
			return str;
		}
		return str.replaceAll("[^a-zA-Z0-9_\u4e00-\u9fa5]", "");
	}
}
