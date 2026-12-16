package com.winchannel.traceability.commons.util.lang;

import org.apache.commons.lang3.ArrayUtils;

import java.util.*;

/**
 * <p>
 * Array Operation Utils
 * </p>
 *
 * @author IceWee
 * @see Arrays
 * @see java.lang.reflect.Array
 * @see ArrayUtils
 */
public class ArrayUtil {

	private ArrayUtil() {
		super();
	}

	/**
	 * <p>
	 * Outputs an array as a String, treating {@code null} as an empty array.
	 * </p>
	 *
	 * <p>
	 * Multi-dimensional arrays are handled correctly, including multi-dimensional primitive arrays.
	 * </p>
	 *
	 * <p>
	 * The format is that of Java source code, for example <code>{a,b}</code>.
	 * </p>
	 *
	 * @param array the array to get a toString for, may be {@code null}
	 * @return a String representation of the array, '{}' if null array input
	 */
	public static String toString(final Object array) {
		return ArrayUtils.toString(array);
	}

	/**
	 * <p>
	 * Outputs an array as a String handling {@code null}s.
	 * </p>
	 *
	 * <p>
	 * Multi-dimensional arrays are handled correctly, including multi-dimensional primitive arrays.
	 * </p>
	 *
	 * <p>
	 * The format is that of Java source code, for example <code>{a,b}</code>.
	 * </p>
	 *
	 * @param array the array to get a toString for, may be {@code null}
	 * @param defaultIfNull the String to return if the array is {@code null}
	 * @return a String representation of the array
	 */
	public static String toString(final Object array, final String defaultIfNull) {
		return ArrayUtils.toString(array, defaultIfNull);
	}

	/**
	 * <p>
	 * Produces a new {@code long} array containing the elements between the start and end indices.
	 * </p>
	 *
	 * <p>
	 * The start index is inclusive, the end index exclusive. Null array input produces null output.
	 * </p>
	 *
	 * @param array the array
	 * @param startIndexInclusive the starting index. Undervalue (&lt;0) is promoted to 0, overvalue (&gt;array.length) results in an empty array.
	 * @param endIndexExclusive elements up to endIndex-1 are present in the returned subarray. Undervalue (&lt; startIndex) produces empty array,
	 *            overvalue (&gt;array.length) is demoted to array length.
	 * @return a new array containing the elements between the start and end indices.
	 * @see Arrays#copyOfRange(long[], int, int)
	 */
	public static long[] subarray(final long[] array, int startIndexInclusive, int endIndexExclusive) {
		return ArrayUtils.subarray(array, startIndexInclusive, endIndexExclusive);
	}

	/**
	 * <p>
	 * Produces a new {@code int} array containing the elements between the start and end indices.
	 * </p>
	 *
	 * <p>
	 * The start index is inclusive, the end index exclusive. Null array input produces null output.
	 * </p>
	 *
	 * @param array the array
	 * @param startIndexInclusive the starting index. Undervalue (&lt;0) is promoted to 0, overvalue (&gt;array.length) results in an empty array.
	 * @param endIndexExclusive elements up to endIndex-1 are present in the returned subarray. Undervalue (&lt; startIndex) produces empty array,
	 *            overvalue (&gt;array.length) is demoted to array length.
	 * @return a new array containing the elements between the start and end indices.
	 * @see Arrays#copyOfRange(int[], int, int)
	 */
	public static int[] subarray(final int[] array, int startIndexInclusive, int endIndexExclusive) {
		return ArrayUtils.subarray(array, startIndexInclusive, endIndexExclusive);
	}

	/**
	 * <p>
	 * Produces a new {@code short} array containing the elements between the start and end indices.
	 * </p>
	 *
	 * <p>
	 * The start index is inclusive, the end index exclusive. Null array input produces null output.
	 * </p>
	 *
	 * @param array the array
	 * @param startIndexInclusive the starting index. Undervalue (&lt;0) is promoted to 0, overvalue (&gt;array.length) results in an empty array.
	 * @param endIndexExclusive elements up to endIndex-1 are present in the returned subarray. Undervalue (&lt; startIndex) produces empty array,
	 *            overvalue (&gt;array.length) is demoted to array length.
	 * @return a new array containing the elements between the start and end indices.
	 * @see Arrays#copyOfRange(short[], int, int)
	 */
	public static short[] subarray(final short[] array, int startIndexInclusive, int endIndexExclusive) {
		return ArrayUtils.subarray(array, startIndexInclusive, endIndexExclusive);
	}

	/**
	 * <p>
	 * Produces a new {@code char} array containing the elements between the start and end indices.
	 * </p>
	 *
	 * <p>
	 * The start index is inclusive, the end index exclusive. Null array input produces null output.
	 * </p>
	 *
	 * @param array the array
	 * @param startIndexInclusive the starting index. Undervalue (&lt;0) is promoted to 0, overvalue (&gt;array.length) results in an empty array.
	 * @param endIndexExclusive elements up to endIndex-1 are present in the returned subarray. Undervalue (&lt; startIndex) produces empty array,
	 *            overvalue (&gt;array.length) is demoted to array length.
	 * @return a new array containing the elements between the start and end indices.
	 * @see Arrays#copyOfRange(char[], int, int)
	 */
	public static char[] subarray(final char[] array, int startIndexInclusive, int endIndexExclusive) {
		return ArrayUtils.subarray(array, startIndexInclusive, endIndexExclusive);
	}

	/**
	 * <p>
	 * Produces a new {@code byte} array containing the elements between the start and end indices.
	 * </p>
	 *
	 * <p>
	 * The start index is inclusive, the end index exclusive. Null array input produces null output.
	 * </p>
	 *
	 * @param array the array
	 * @param startIndexInclusive the starting index. Undervalue (&lt;0) is promoted to 0, overvalue (&gt;array.length) results in an empty array.
	 * @param endIndexExclusive elements up to endIndex-1 are present in the returned subarray. Undervalue (&lt; startIndex) produces empty array,
	 *            overvalue (&gt;array.length) is demoted to array length.
	 * @return a new array containing the elements between the start and end indices.
	 * @see Arrays#copyOfRange(byte[], int, int)
	 */
	public static byte[] subarray(final byte[] array, int startIndexInclusive, int endIndexExclusive) {
		return ArrayUtils.subarray(array, startIndexInclusive, endIndexExclusive);
	}

	/**
	 * <p>
	 * Produces a new {@code double} array containing the elements between the start and end indices.
	 * </p>
	 *
	 * <p>
	 * The start index is inclusive, the end index exclusive. Null array input produces null output.
	 * </p>
	 *
	 * @param array the array
	 * @param startIndexInclusive the starting index. Undervalue (&lt;0) is promoted to 0, overvalue (&gt;array.length) results in an empty array.
	 * @param endIndexExclusive elements up to endIndex-1 are present in the returned subarray. Undervalue (&lt; startIndex) produces empty array,
	 *            overvalue (&gt;array.length) is demoted to array length.
	 * @return a new array containing the elements between the start and end indices.
	 * @see Arrays#copyOfRange(double[], int, int)
	 */
	public static double[] subarray(final double[] array, int startIndexInclusive, int endIndexExclusive) {
		return ArrayUtils.subarray(array, startIndexInclusive, endIndexExclusive);
	}

	/**
	 * <p>
	 * Produces a new {@code float} array containing the elements between the start and end indices.
	 * </p>
	 *
	 * <p>
	 * The start index is inclusive, the end index exclusive. Null array input produces null output.
	 * </p>
	 *
	 * @param array the array
	 * @param startIndexInclusive the starting index. Undervalue (&lt;0) is promoted to 0, overvalue (&gt;array.length) results in an empty array.
	 * @param endIndexExclusive elements up to endIndex-1 are present in the returned subarray. Undervalue (&lt; startIndex) produces empty array,
	 *            overvalue (&gt;array.length) is demoted to array length.
	 * @return a new array containing the elements between the start and end indices.
	 * @see Arrays#copyOfRange(float[], int, int)
	 */
	public static float[] subarray(final float[] array, int startIndexInclusive, int endIndexExclusive) {
		return ArrayUtils.subarray(array, startIndexInclusive, endIndexExclusive);
	}

	/**
	 * <p>
	 * Produces a new {@code boolean} array containing the elements between the start and end indices.
	 * </p>
	 *
	 * <p>
	 * The start index is inclusive, the end index exclusive. Null array input produces null output.
	 * </p>
	 *
	 * @param array the array
	 * @param startIndexInclusive the starting index. Undervalue (&lt;0) is promoted to 0, overvalue (&gt;array.length) results in an empty array.
	 * @param endIndexExclusive elements up to endIndex-1 are present in the returned subarray. Undervalue (&lt; startIndex) produces empty array,
	 *            overvalue (&gt;array.length) is demoted to array length.
	 * @return a new array containing the elements between the start and end indices.
	 * @see Arrays#copyOfRange(boolean[], int, int)
	 */
	public static boolean[] subarray(final boolean[] array, int startIndexInclusive, int endIndexExclusive) {
		return ArrayUtils.subarray(array, startIndexInclusive, endIndexExclusive);
	}

	/**
	 * <p>
	 * Returns the length of the specified array. This method can deal with {@code Object} arrays and with primitive arrays.
	 * </p>
	 *
	 * <p>
	 * If the input array is {@code null}, {@code 0} is returned.
	 * </p>
	 *
	 * <pre>
	 * ArrayUtil.getLength(null)            = 0
	 * ArrayUtil.getLength([])              = 0
	 * ArrayUtil.getLength([null])          = 1
	 * ArrayUtil.getLength([true, false])   = 2
	 * ArrayUtil.getLength([1, 2, 3])       = 3
	 * ArrayUtil.getLength(["a", "b", "c"]) = 3
	 * </pre>
	 *
	 * @param array the array to retrieve the length from, may be null
	 * @return The length of the array, or {@code 0} if the array is {@code null}
	 * @throws IllegalArgumentException if the object argument is not an array.
	 */
	public static int getLength(final Object array) {
		return ArrayUtils.getLength(array);
	}

	/**
	 * <p>
	 * Checks whether two arrays are the same type taking into account multi-dimensional arrays.
	 * </p>
	 *
	 * @param array1 the first array, must not be {@code null}
	 * @param array2 the second array, must not be {@code null}
	 * @return {@code true} if type of arrays matches
	 * @throws IllegalArgumentException if either array is {@code null}
	 */
	public static boolean isSameType(final Object array1, final Object array2) {
		return ArrayUtils.isSameType(array1, array2);
	}

	/**
	 * <p>
	 * Reverses the order of the given array.
	 * </p>
	 *
	 * <p>
	 * There is no special handling for multi-dimensional arrays.
	 * </p>
	 *
	 * <p>
	 * This method does nothing for a {@code null} input array.
	 * </p>
	 *
	 * @param array the array to reverse, may be {@code null}
	 */
	public static void reverse(final Object[] array) {
		ArrayUtils.reverse(array);
	}

	/**
	 * <p>
	 * Reverses the order of the given array.
	 * </p>
	 *
	 * <p>
	 * This method does nothing for a {@code null} input array.
	 * </p>
	 *
	 * @param array the array to reverse, may be {@code null}
	 */
	public static void reverse(final long[] array) {
		ArrayUtils.reverse(array);
	}

	/**
	 * <p>
	 * Reverses the order of the given array.
	 * </p>
	 *
	 * <p>
	 * This method does nothing for a {@code null} input array.
	 * </p>
	 *
	 * @param array the array to reverse, may be {@code null}
	 */
	public static void reverse(final int[] array) {
		ArrayUtils.reverse(array);
	}

	/**
	 * <p>
	 * Reverses the order of the given array.
	 * </p>
	 *
	 * <p>
	 * This method does nothing for a {@code null} input array.
	 * </p>
	 *
	 * @param array the array to reverse, may be {@code null}
	 */
	public static void reverse(final short[] array) {
		ArrayUtils.reverse(array);
	}

	/**
	 * <p>
	 * Reverses the order of the given array.
	 * </p>
	 *
	 * <p>
	 * This method does nothing for a {@code null} input array.
	 * </p>
	 *
	 * @param array the array to reverse, may be {@code null}
	 */
	public static void reverse(final char[] array) {
		ArrayUtils.reverse(array);
	}

	/**
	 * <p>
	 * Reverses the order of the given array.
	 * </p>
	 *
	 * <p>
	 * This method does nothing for a {@code null} input array.
	 * </p>
	 *
	 * @param array the array to reverse, may be {@code null}
	 */
	public static void reverse(final byte[] array) {
		ArrayUtils.reverse(array);
	}

	/**
	 * <p>
	 * Reverses the order of the given array.
	 * </p>
	 *
	 * <p>
	 * This method does nothing for a {@code null} input array.
	 * </p>
	 *
	 * @param array the array to reverse, may be {@code null}
	 */
	public static void reverse(final double[] array) {
		ArrayUtils.reverse(array);
	}

	/**
	 * <p>
	 * Reverses the order of the given array.
	 * </p>
	 *
	 * <p>
	 * This method does nothing for a {@code null} input array.
	 * </p>
	 *
	 * @param array the array to reverse, may be {@code null}
	 */
	public static void reverse(final float[] array) {
		ArrayUtils.reverse(array);
	}

	/**
	 * <p>
	 * Reverses the order of the given array.
	 * </p>
	 *
	 * <p>
	 * This method does nothing for a {@code null} input array.
	 * </p>
	 *
	 * @param array the array to reverse, may be {@code null}
	 */
	public static void reverse(final boolean[] array) {
		ArrayUtils.reverse(array);
	}

	/**
	 * <p>
	 * Finds the index of the given object in the array.
	 * </p>
	 *
	 * <p>
	 * This method returns {@link #INDEX_NOT_FOUND} ({@code -1}) for a {@code null} input array.
	 * </p>
	 *
	 * @param array the array to search through for the object, may be {@code null}
	 * @param objectToFind the object to find, may be {@code null}
	 * @return the index of the object within the array, {@link #INDEX_NOT_FOUND} ({@code -1}) if not found or {@code null} array input
	 */
	public static int indexOf(final Object[] array, final Object objectToFind) {
		return ArrayUtils.indexOf(array, objectToFind);
	}

	/**
	 * <p>
	 * Finds the last index of the given object within the array.
	 * </p>
	 *
	 * <p>
	 * This method returns {@link #INDEX_NOT_FOUND} ({@code -1}) for a {@code null} input array.
	 * </p>
	 *
	 * @param array the array to travers backwords looking for the object, may be {@code null}
	 * @param objectToFind the object to find, may be {@code null}
	 * @return the last index of the object within the array, {@link #INDEX_NOT_FOUND} ({@code -1}) if not found or {@code null} array input
	 */
	public static int lastIndexOf(final Object[] array, final Object objectToFind) {
		return ArrayUtils.lastIndexOf(array, objectToFind);
	}

	/**
	 * <p>
	 * Checks if the object is in the given array.
	 * </p>
	 *
	 * <p>
	 * The method returns {@code false} if a {@code null} array is passed in.
	 * </p>
	 *
	 * @param array the array to search through
	 * @param objectToFind the object to find
	 * @return {@code true} if the array contains the object
	 */
	public static boolean contains(final Object[] array, final Object objectToFind) {
		return ArrayUtils.contains(array, objectToFind);
	}

	/**
	 * <p>
	 * Finds the index of the given value in the array.
	 * </p>
	 *
	 * <p>
	 * This method returns {@link #INDEX_NOT_FOUND} ({@code -1}) for a {@code null} input array.
	 * </p>
	 *
	 * @param array the array to search through for the object, may be {@code null}
	 * @param valueToFind the value to find
	 * @return the index of the value within the array, {@link #INDEX_NOT_FOUND} ({@code -1}) if not found or {@code null} array input
	 */
	public static int indexOf(final long[] array, final long valueToFind) {
		return ArrayUtils.indexOf(array, valueToFind);
	}

	/**
	 * <p>
	 * Finds the last index of the given value within the array.
	 * </p>
	 *
	 * <p>
	 * This method returns {@link #INDEX_NOT_FOUND} ({@code -1}) for a {@code null} input array.
	 * </p>
	 *
	 * @param array the array to travers backwords looking for the object, may be {@code null}
	 * @param valueToFind the object to find
	 * @return the last index of the value within the array, {@link #INDEX_NOT_FOUND} ({@code -1}) if not found or {@code null} array input
	 */
	public static int lastIndexOf(final long[] array, final long valueToFind) {
		return ArrayUtils.lastIndexOf(array, valueToFind);
	}

	/**
	 * <p>
	 * Checks if the value is in the given array.
	 * </p>
	 *
	 * <p>
	 * The method returns {@code false} if a {@code null} array is passed in.
	 * </p>
	 *
	 * @param array the array to search through
	 * @param valueToFind the value to find
	 * @return {@code true} if the array contains the object
	 */
	public static boolean contains(final long[] array, final long valueToFind) {
		return ArrayUtils.contains(array, valueToFind);
	}

	/**
	 * <p>
	 * Finds the index of the given value in the array.
	 * </p>
	 *
	 * <p>
	 * This method returns {@link #INDEX_NOT_FOUND} ({@code -1}) for a {@code null} input array.
	 * </p>
	 *
	 * @param array the array to search through for the object, may be {@code null}
	 * @param valueToFind the value to find
	 * @return the index of the value within the array, {@link #INDEX_NOT_FOUND} ({@code -1}) if not found or {@code null} array input
	 */
	public static int indexOf(final int[] array, final int valueToFind) {
		return ArrayUtils.indexOf(array, valueToFind);
	}

	/**
	 * <p>
	 * Finds the last index of the given value within the array.
	 * </p>
	 *
	 * <p>
	 * This method returns {@link #INDEX_NOT_FOUND} ({@code -1}) for a {@code null} input array.
	 * </p>
	 *
	 * @param array the array to travers backwords looking for the object, may be {@code null}
	 * @param valueToFind the object to find
	 * @return the last index of the value within the array, {@link #INDEX_NOT_FOUND} ({@code -1}) if not found or {@code null} array input
	 */
	public static int lastIndexOf(final int[] array, final int valueToFind) {
		return ArrayUtils.lastIndexOf(array, valueToFind);
	}

	/**
	 * <p>
	 * Checks if the value is in the given array.
	 * </p>
	 *
	 * <p>
	 * The method returns {@code false} if a {@code null} array is passed in.
	 * </p>
	 *
	 * @param array the array to search through
	 * @param valueToFind the value to find
	 * @return {@code true} if the array contains the object
	 */
	public static boolean contains(final int[] array, final int valueToFind) {
		return ArrayUtils.contains(array, valueToFind);
	}

	/**
	 * <p>
	 * Finds the index of the given value in the array.
	 * </p>
	 *
	 * <p>
	 * This method returns {@link #INDEX_NOT_FOUND} ({@code -1}) for a {@code null} input array.
	 * </p>
	 *
	 * @param array the array to search through for the object, may be {@code null}
	 * @param valueToFind the value to find
	 * @return the index of the value within the array, {@link #INDEX_NOT_FOUND} ({@code -1}) if not found or {@code null} array input
	 */
	public static int indexOf(final short[] array, final short valueToFind) {
		return ArrayUtils.indexOf(array, valueToFind);
	}

	/**
	 * <p>
	 * Finds the last index of the given value within the array.
	 * </p>
	 *
	 * <p>
	 * This method returns {@link #INDEX_NOT_FOUND} ({@code -1}) for a {@code null} input array.
	 * </p>
	 *
	 * @param array the array to travers backwords looking for the object, may be {@code null}
	 * @param valueToFind the object to find
	 * @return the last index of the value within the array, {@link #INDEX_NOT_FOUND} ({@code -1}) if not found or {@code null} array input
	 */
	public static int lastIndexOf(final short[] array, final short valueToFind) {
		return ArrayUtils.lastIndexOf(array, valueToFind);
	}

	/**
	 * <p>
	 * Checks if the value is in the given array.
	 * </p>
	 *
	 * <p>
	 * The method returns {@code false} if a {@code null} array is passed in.
	 * </p>
	 *
	 * @param array the array to search through
	 * @param valueToFind the value to find
	 * @return {@code true} if the array contains the object
	 */
	public static boolean contains(final short[] array, final short valueToFind) {
		return ArrayUtils.contains(array, valueToFind);
	}

	/**
	 * <p>
	 * Finds the index of the given value in the array.
	 * </p>
	 *
	 * <p>
	 * This method returns {@link #INDEX_NOT_FOUND} ({@code -1}) for a {@code null} input array.
	 * </p>
	 *
	 * @param array the array to search through for the object, may be {@code null}
	 * @param valueToFind the value to find
	 * @return the index of the value within the array, {@link #INDEX_NOT_FOUND} ({@code -1}) if not found or {@code null} array input
	 */
	public static int indexOf(final char[] array, final char valueToFind) {
		return ArrayUtils.indexOf(array, valueToFind);
	}

	/**
	 * <p>
	 * Finds the last index of the given value within the array.
	 * </p>
	 *
	 * <p>
	 * This method returns {@link #INDEX_NOT_FOUND} ({@code -1}) for a {@code null} input array.
	 * </p>
	 *
	 * @param array the array to travers backwords looking for the object, may be {@code null}
	 * @param valueToFind the object to find
	 * @return the last index of the value within the array, {@link #INDEX_NOT_FOUND} ({@code -1}) if not found or {@code null} array input
	 */
	public static int lastIndexOf(final char[] array, final char valueToFind) {
		return ArrayUtils.lastIndexOf(array, valueToFind);
	}

	/**
	 * <p>
	 * Checks if the value is in the given array.
	 * </p>
	 *
	 * <p>
	 * The method returns {@code false} if a {@code null} array is passed in.
	 * </p>
	 *
	 * @param array the array to search through
	 * @param valueToFind the value to find
	 * @return {@code true} if the array contains the object
	 */
	public static boolean contains(final char[] array, final char valueToFind) {
		return ArrayUtils.contains(array, valueToFind);
	}

	/**
	 * <p>
	 * Finds the index of the given value in the array.
	 * </p>
	 *
	 * <p>
	 * This method returns {@link #INDEX_NOT_FOUND} ({@code -1}) for a {@code null} input array.
	 * </p>
	 *
	 * @param array the array to search through for the object, may be {@code null}
	 * @param valueToFind the value to find
	 * @return the index of the value within the array, {@link #INDEX_NOT_FOUND} ({@code -1}) if not found or {@code null} array input
	 */
	public static int indexOf(final byte[] array, final byte valueToFind) {
		return ArrayUtils.indexOf(array, valueToFind);
	}

	/**
	 * <p>
	 * Finds the last index of the given value within the array.
	 * </p>
	 *
	 * <p>
	 * This method returns {@link #INDEX_NOT_FOUND} ({@code -1}) for a {@code null} input array.
	 * </p>
	 *
	 * @param array the array to travers backwords looking for the object, may be {@code null}
	 * @param valueToFind the object to find
	 * @return the last index of the value within the array, {@link #INDEX_NOT_FOUND} ({@code -1}) if not found or {@code null} array input
	 */
	public static int lastIndexOf(final byte[] array, final byte valueToFind) {
		return ArrayUtils.lastIndexOf(array, valueToFind);
	}

	/**
	 * <p>
	 * Checks if the value is in the given array.
	 * </p>
	 *
	 * <p>
	 * The method returns {@code false} if a {@code null} array is passed in.
	 * </p>
	 *
	 * @param array the array to search through
	 * @param valueToFind the value to find
	 * @return {@code true} if the array contains the object
	 */
	public static boolean contains(final byte[] array, final byte valueToFind) {
		return ArrayUtils.contains(array, valueToFind);
	}

	/**
	 * <p>
	 * Finds the index of the given value in the array.
	 * </p>
	 *
	 * <p>
	 * This method returns {@link #INDEX_NOT_FOUND} ({@code -1}) for a {@code null} input array.
	 * </p>
	 *
	 * @param array the array to search through for the object, may be {@code null}
	 * @param valueToFind the value to find
	 * @return the index of the value within the array, {@link #INDEX_NOT_FOUND} ({@code -1}) if not found or {@code null} array input
	 */
	public static int indexOf(final double[] array, final double valueToFind) {
		return ArrayUtils.indexOf(array, valueToFind);
	}

	/**
	 * <p>
	 * Finds the last index of the given value within the array.
	 * </p>
	 *
	 * <p>
	 * This method returns {@link #INDEX_NOT_FOUND} ({@code -1}) for a {@code null} input array.
	 * </p>
	 *
	 * @param array the array to travers backwords looking for the object, may be {@code null}
	 * @param valueToFind the object to find
	 * @return the last index of the value within the array, {@link #INDEX_NOT_FOUND} ({@code -1}) if not found or {@code null} array input
	 */
	public static int lastIndexOf(final double[] array, final double valueToFind) {
		return ArrayUtils.lastIndexOf(array, valueToFind);
	}

	/**
	 * <p>
	 * Checks if the value is in the given array.
	 * </p>
	 *
	 * <p>
	 * The method returns {@code false} if a {@code null} array is passed in.
	 * </p>
	 *
	 * @param array the array to search through
	 * @param valueToFind the value to find
	 * @return {@code true} if the array contains the object
	 */
	public static boolean contains(final double[] array, final double valueToFind) {
		return ArrayUtils.contains(array, valueToFind);
	}

	/**
	 * <p>
	 * Finds the index of the given value in the array.
	 * </p>
	 *
	 * <p>
	 * This method returns {@link #INDEX_NOT_FOUND} ({@code -1}) for a {@code null} input array.
	 * </p>
	 *
	 * @param array the array to search through for the object, may be {@code null}
	 * @param valueToFind the value to find
	 * @return the index of the value within the array, {@link #INDEX_NOT_FOUND} ({@code -1}) if not found or {@code null} array input
	 */
	public static int indexOf(final float[] array, final float valueToFind) {
		return ArrayUtils.indexOf(array, valueToFind);
	}

	/**
	 * <p>
	 * Finds the last index of the given value within the array.
	 * </p>
	 *
	 * <p>
	 * This method returns {@link #INDEX_NOT_FOUND} ({@code -1}) for a {@code null} input array.
	 * </p>
	 *
	 * @param array the array to travers backwords looking for the object, may be {@code null}
	 * @param valueToFind the object to find
	 * @return the last index of the value within the array, {@link #INDEX_NOT_FOUND} ({@code -1}) if not found or {@code null} array input
	 */
	public static int lastIndexOf(final float[] array, final float valueToFind) {
		return ArrayUtils.lastIndexOf(array, valueToFind);
	}

	/**
	 * <p>
	 * Checks if the value is in the given array.
	 * </p>
	 *
	 * <p>
	 * The method returns {@code false} if a {@code null} array is passed in.
	 * </p>
	 *
	 * @param array the array to search through
	 * @param valueToFind the value to find
	 * @return {@code true} if the array contains the object
	 */
	public static boolean contains(final float[] array, final float valueToFind) {
		return ArrayUtils.contains(array, valueToFind);
	}

	/**
	 * <p>
	 * Checks if an array of Objects is empty or {@code null}.
	 * </p>
	 *
	 * @param array the array to test
	 * @return {@code true} if the array is empty or {@code null}
	 */
	public static boolean isEmpty(final Object[] array) {
		return ArrayUtils.isEmpty(array);
	}

	/**
	 * <p>
	 * Checks if an array of primitive longs is empty or {@code null}.
	 * </p>
	 *
	 * @param array the array to test
	 * @return {@code true} if the array is empty or {@code null}
	 */
	public static boolean isEmpty(final long[] array) {
		return ArrayUtils.isEmpty(array);
	}

	/**
	 * <p>
	 * Checks if an array of primitive ints is empty or {@code null}.
	 * </p>
	 *
	 * @param array the array to test
	 * @return {@code true} if the array is empty or {@code null}
	 */
	public static boolean isEmpty(final int[] array) {
		return ArrayUtils.isEmpty(array);
	}

	/**
	 * <p>
	 * Checks if an array of primitive shorts is empty or {@code null}.
	 * </p>
	 *
	 * @param array the array to test
	 * @return {@code true} if the array is empty or {@code null}
	 */
	public static boolean isEmpty(final short[] array) {
		return ArrayUtils.isEmpty(array);
	}

	/**
	 * <p>
	 * Checks if an array of primitive chars is empty or {@code null}.
	 * </p>
	 *
	 * @param array the array to test
	 * @return {@code true} if the array is empty or {@code null}
	 */
	public static boolean isEmpty(final char[] array) {
		return ArrayUtils.isEmpty(array);
	}

	/**
	 * <p>
	 * Checks if an array of primitive bytes is empty or {@code null}.
	 * </p>
	 *
	 * @param array the array to test
	 * @return {@code true} if the array is empty or {@code null}
	 */
	public static boolean isEmpty(final byte[] array) {
		return ArrayUtils.isEmpty(array);
	}

	/**
	 * <p>
	 * Checks if an array of primitive doubles is empty or {@code null}.
	 * </p>
	 *
	 * @param array the array to test
	 * @return {@code true} if the array is empty or {@code null}
	 */
	public static boolean isEmpty(final double[] array) {
		return ArrayUtils.isEmpty(array);
	}

	/**
	 * <p>
	 * Checks if an array of primitive floats is empty or {@code null}.
	 * </p>
	 *
	 * @param array the array to test
	 * @return {@code true} if the array is empty or {@code null}
	 */
	public static boolean isEmpty(final float[] array) {
		return ArrayUtils.isEmpty(array);
	}

	/**
	 * <p>
	 * Checks if an array of primitive booleans is empty or {@code null}.
	 * </p>
	 *
	 * @param array the array to test
	 * @return {@code true} if the array is empty or {@code null}
	 */
	public static boolean isEmpty(final boolean[] array) {
		return ArrayUtils.isEmpty(array);
	}

	/**
	 * <p>
	 * Checks if an array of Objects is not empty and not {@code null}.
	 * </p>
	 *
	 * @param <T> the component type of the array
	 * @param array the array to test
	 * @return {@code true} if the array is not empty and not {@code null}
	 */
	public static <T> boolean isNotEmpty(final T[] array) {
		return !isEmpty(array);
	}

	/**
	 * <p>
	 * Checks if an array of primitive longs is not empty and not {@code null}.
	 * </p>
	 *
	 * @param array the array to test
	 * @return {@code true} if the array is not empty and not {@code null}
	 */
	public static boolean isNotEmpty(final long[] array) {
		return !isEmpty(array);
	}

	/**
	 * <p>
	 * Checks if an array of primitive ints is not empty and not {@code null}.
	 * </p>
	 *
	 * @param array the array to test
	 * @return {@code true} if the array is not empty and not {@code null}
	 */
	public static boolean isNotEmpty(final int[] array) {
		return !isEmpty(array);
	}

	/**
	 * <p>
	 * Checks if an array of primitive shorts is not empty and not {@code null}.
	 * </p>
	 *
	 * @param array the array to test
	 * @return {@code true} if the array is not empty and not {@code null}
	 */
	public static boolean isNotEmpty(final short[] array) {
		return !isEmpty(array);
	}

	/**
	 * <p>
	 * Checks if an array of primitive chars is not empty and not {@code null}.
	 * </p>
	 *
	 * @param array the array to test
	 * @return {@code true} if the array is not empty and not {@code null}
	 */
	public static boolean isNotEmpty(final char[] array) {
		return !isEmpty(array);
	}

	/**
	 * <p>
	 * Checks if an array of primitive bytes is not empty and not {@code null}.
	 * </p>
	 *
	 * @param array the array to test
	 * @return {@code true} if the array is not empty and not {@code null}
	 */
	public static boolean isNotEmpty(final byte[] array) {
		return !isEmpty(array);
	}

	/**
	 * <p>
	 * Checks if an array of primitive doubles is not empty and not {@code null}.
	 * </p>
	 *
	 * @param array the array to test
	 * @return {@code true} if the array is not empty and not {@code null}
	 */
	public static boolean isNotEmpty(final double[] array) {
		return !isEmpty(array);
	}

	/**
	 * <p>
	 * Checks if an array of primitive floats is not empty and not {@code null}.
	 * </p>
	 *
	 * @param array the array to test
	 * @return {@code true} if the array is not empty and not {@code null}
	 */
	public static boolean isNotEmpty(final float[] array) {
		return !isEmpty(array);
	}

	/**
	 * <p>
	 * Checks if an array of primitive booleans is not empty and not {@code null}.
	 * </p>
	 *
	 * @param array the array to test
	 * @return {@code true} if the array is not empty and not {@code null}
	 */
	public static boolean isNotEmpty(final boolean[] array) {
		return !isEmpty(array);
	}

	/**
	 * <p>
	 * Adds all the elements of the given arrays into a new array.
	 * </p>
	 * 
	 * <p>
	 * The new array contains all of the element of {@code array1} followed by all of the elements {@code array2}. When an array is returned, it is
	 * always a new array.
	 * </p>
	 *
	 * <pre>
	 * ArrayUtil.addAll(null, null)     = null
	 * ArrayUtil.addAll(array1, null)   = cloned copy of array1
	 * ArrayUtil.addAll(null, array2)   = cloned copy of array2
	 * ArrayUtil.addAll([], [])         = []
	 * ArrayUtil.addAll([null], [null]) = [null, null]
	 * ArrayUtil.addAll(["a", "b", "c"], ["1", "2", "3"]) = ["a", "b", "c", "1", "2", "3"]
	 * </pre>
	 *
	 * @param <T> the component type of the array
	 * @param array1 the first array whose elements are added to the new array, may be {@code null}
	 * @param array2 the second array whose elements are added to the new array, may be {@code null}
	 * @return The new array, {@code null} if both arrays are {@code null}. The type of the new array is the type of the first array, unless the first
	 *         array is null, in which case the type is the same as the second array.
	 * @throws IllegalArgumentException if the array types are incompatible
	 */
	@SuppressWarnings("unchecked")
	public static <T> T[] addAll(final T[] array1, final T... array2) {
		return ArrayUtils.addAll(array1, array2);
	}

	/**
	 * <p>
	 * Adds all the elements of the given arrays into a new array.
	 * </p>
	 * 
	 * <p>
	 * The new array contains all of the element of {@code array1} followed by all of the elements {@code array2}. When an array is returned, it is
	 * always a new array.
	 * </p>
	 *
	 * <pre>
	 * ArrayUtil.addAll(array1, null)   = cloned copy of array1
	 * ArrayUtil.addAll(null, array2)   = cloned copy of array2
	 * ArrayUtil.addAll([], [])         = []
	 * </pre>
	 *
	 * @param array1 the first array whose elements are added to the new array.
	 * @param array2 the second array whose elements are added to the new array.
	 * @return The new char[] array.
	 */
	public static char[] addAll(final char[] array1, final char... array2) {
		return ArrayUtils.addAll(array1, array2);
	}

	/**
	 * <p>
	 * Adds all the elements of the given arrays into a new array.
	 * </p>
	 * 
	 * <p>
	 * The new array contains all of the element of {@code array1} followed by all of the elements {@code array2}. When an array is returned, it is
	 * always a new array.
	 * </p>
	 *
	 * <pre>
	 * ArrayUtil.addAll(array1, null)   = cloned copy of array1
	 * ArrayUtil.addAll(null, array2)   = cloned copy of array2
	 * ArrayUtil.addAll([], [])         = []
	 * </pre>
	 *
	 * @param array1 the first array whose elements are added to the new array.
	 * @param array2 the second array whose elements are added to the new array.
	 * @return The new byte[] array.
	 */
	public static byte[] addAll(final byte[] array1, final byte... array2) {
		return ArrayUtils.addAll(array1, array2);
	}

	/**
	 * <p>
	 * Adds all the elements of the given arrays into a new array.
	 * </p>
	 * 
	 * <p>
	 * The new array contains all of the element of {@code array1} followed by all of the elements {@code array2}. When an array is returned, it is
	 * always a new array.
	 * </p>
	 *
	 * <pre>
	 * ArrayUtil.addAll(array1, null)   = cloned copy of array1
	 * ArrayUtil.addAll(null, array2)   = cloned copy of array2
	 * ArrayUtil.addAll([], [])         = []
	 * </pre>
	 *
	 * @param array1 the first array whose elements are added to the new array.
	 * @param array2 the second array whose elements are added to the new array.
	 * @return The new short[] array.
	 */
	public static short[] addAll(final short[] array1, final short... array2) {
		return ArrayUtils.addAll(array1, array2);
	}

	/**
	 * <p>
	 * Adds all the elements of the given arrays into a new array.
	 * </p>
	 * 
	 * <p>
	 * The new array contains all of the element of {@code array1} followed by all of the elements {@code array2}. When an array is returned, it is
	 * always a new array.
	 * </p>
	 *
	 * <pre>
	 * ArrayUtil.addAll(array1, null)   = cloned copy of array1
	 * ArrayUtil.addAll(null, array2)   = cloned copy of array2
	 * ArrayUtil.addAll([], [])         = []
	 * </pre>
	 *
	 * @param array1 the first array whose elements are added to the new array.
	 * @param array2 the second array whose elements are added to the new array.
	 * @return The new int[] array.
	 */
	public static int[] addAll(final int[] array1, final int... array2) {
		return ArrayUtils.addAll(array1, array2);
	}

	/**
	 * <p>
	 * Adds all the elements of the given arrays into a new array.
	 * </p>
	 * 
	 * <p>
	 * The new array contains all of the element of {@code array1} followed by all of the elements {@code array2}. When an array is returned, it is
	 * always a new array.
	 * </p>
	 *
	 * <pre>
	 * ArrayUtil.addAll(array1, null)   = cloned copy of array1
	 * ArrayUtil.addAll(null, array2)   = cloned copy of array2
	 * ArrayUtil.addAll([], [])         = []
	 * </pre>
	 *
	 * @param array1 the first array whose elements are added to the new array.
	 * @param array2 the second array whose elements are added to the new array.
	 * @return The new long[] array.
	 */
	public static long[] addAll(final long[] array1, final long... array2) {
		return ArrayUtils.addAll(array1, array2);
	}

	/**
	 * <p>
	 * Adds all the elements of the given arrays into a new array.
	 * </p>
	 * 
	 * <p>
	 * The new array contains all of the element of {@code array1} followed by all of the elements {@code array2}. When an array is returned, it is
	 * always a new array.
	 * </p>
	 *
	 * <pre>
	 * ArrayUtil.addAll(array1, null)   = cloned copy of array1
	 * ArrayUtil.addAll(null, array2)   = cloned copy of array2
	 * ArrayUtil.addAll([], [])         = []
	 * </pre>
	 *
	 * @param array1 the first array whose elements are added to the new array.
	 * @param array2 the second array whose elements are added to the new array.
	 * @return The new float[] array.
	 */
	public static float[] addAll(final float[] array1, final float... array2) {
		return ArrayUtils.addAll(array1, array2);
	}

	/**
	 * <p>
	 * Adds all the elements of the given arrays into a new array.
	 * </p>
	 * 
	 * <p>
	 * The new array contains all of the element of {@code array1} followed by all of the elements {@code array2}. When an array is returned, it is
	 * always a new array.
	 * </p>
	 *
	 * <pre>
	 * ArrayUtil.addAll(array1, null)   = cloned copy of array1
	 * ArrayUtil.addAll(null, array2)   = cloned copy of array2
	 * ArrayUtil.addAll([], [])         = []
	 * </pre>
	 *
	 * @param array1 the first array whose elements are added to the new array.
	 * @param array2 the second array whose elements are added to the new array.
	 * @return The new double[] array.
	 */
	public static double[] addAll(final double[] array1, final double... array2) {
		return ArrayUtils.addAll(array1, array2);
	}

	/**
	 * <p>
	 * Copies the given array and adds the given element at the end of the new array.
	 * </p>
	 *
	 * <p>
	 * The new array contains the same elements of the input array plus the given element in the last position. The component type of the new array is
	 * the same as that of the input array.
	 * </p>
	 *
	 * <p>
	 * If the input array is {@code null}, a new one element array is returned whose component type is the same as the element, unless the element
	 * itself is null, in which case the return type is Object[]
	 * </p>
	 *
	 * <pre>
	 * ArrayUtil.add(null, null)      = [null]
	 * ArrayUtil.add(null, "a")       = ["a"]
	 * ArrayUtil.add(["a"], null)     = ["a", null]
	 * ArrayUtil.add(["a"], "b")      = ["a", "b"]
	 * ArrayUtil.add(["a", "b"], "c") = ["a", "b", "c"]
	 * </pre>
	 *
	 * @param <T> the component type of the array
	 * @param array the array to "add" the element to, may be {@code null}
	 * @param element the object to add, may be {@code null}
	 * @return A new array containing the existing elements plus the new element The returned array type will be that of the input array (unless
	 *         null), in which case it will have the same type as the element. If both are null, an IllegalArgumentException is thrown
	 * @throws IllegalArgumentException if both arguments are null
	 */
	public static <T> T[] add(final T[] array, final T element) {
		return ArrayUtils.add(array, element);
	}

	/**
	 * <p>
	 * Copies the given array and adds the given element at the end of the new array.
	 * </p>
	 *
	 * <p>
	 * The new array contains the same elements of the input array plus the given element in the last position. The component type of the new array is
	 * the same as that of the input array.
	 * </p>
	 *
	 * <p>
	 * If the input array is {@code null}, a new one element array is returned whose component type is the same as the element.
	 * </p>
	 *
	 * <pre>
	 * ArrayUtil.add(null, 0)   = [0]
	 * ArrayUtil.add([1], 0)    = [1, 0]
	 * ArrayUtil.add([1, 0], 1) = [1, 0, 1]
	 * </pre>
	 *
	 * @param array the array to copy and add the element to, may be {@code null}
	 * @param element the object to add at the last index of the new array
	 * @return A new array containing the existing elements plus the new element
	 */
	public static byte[] add(final byte[] array, final byte element) {
		return ArrayUtils.add(array, element);
	}

	/**
	 * <p>
	 * Copies the given array and adds the given element at the end of the new array.
	 * </p>
	 *
	 * <p>
	 * The new array contains the same elements of the input array plus the given element in the last position. The component type of the new array is
	 * the same as that of the input array.
	 * </p>
	 *
	 * <p>
	 * If the input array is {@code null}, a new one element array is returned whose component type is the same as the element.
	 * </p>
	 *
	 * <pre>
	 * ArrayUtil.add(null, '0')       = ['0']
	 * ArrayUtil.add(['1'], '0')      = ['1', '0']
	 * ArrayUtil.add(['1', '0'], '1') = ['1', '0', '1']
	 * </pre>
	 *
	 * @param array the array to copy and add the element to, may be {@code null}
	 * @param element the object to add at the last index of the new array
	 * @return A new array containing the existing elements plus the new element
	 */
	public static char[] add(final char[] array, final char element) {
		return ArrayUtils.add(array, element);
	}

	/**
	 * <p>
	 * Copies the given array and adds the given element at the end of the new array.
	 * </p>
	 *
	 * <p>
	 * The new array contains the same elements of the input array plus the given element in the last position. The component type of the new array is
	 * the same as that of the input array.
	 * </p>
	 *
	 * <p>
	 * If the input array is {@code null}, a new one element array is returned whose component type is the same as the element.
	 * </p>
	 *
	 * <pre>
	 * ArrayUtil.add(null, 0)   = [0]
	 * ArrayUtil.add([1], 0)    = [1, 0]
	 * ArrayUtil.add([1, 0], 1) = [1, 0, 1]
	 * </pre>
	 *
	 * @param array the array to copy and add the element to, may be {@code null}
	 * @param element the object to add at the last index of the new array
	 * @return A new array containing the existing elements plus the new element
	 */
	public static double[] add(final double[] array, final double element) {
		return ArrayUtils.add(array, element);
	}

	/**
	 * <p>
	 * Copies the given array and adds the given element at the end of the new array.
	 * </p>
	 *
	 * <p>
	 * The new array contains the same elements of the input array plus the given element in the last position. The component type of the new array is
	 * the same as that of the input array.
	 * </p>
	 *
	 * <p>
	 * If the input array is {@code null}, a new one element array is returned whose component type is the same as the element.
	 * </p>
	 *
	 * <pre>
	 * ArrayUtil.add(null, 0)   = [0]
	 * ArrayUtil.add([1], 0)    = [1, 0]
	 * ArrayUtil.add([1, 0], 1) = [1, 0, 1]
	 * </pre>
	 *
	 * @param array the array to copy and add the element to, may be {@code null}
	 * @param element the object to add at the last index of the new array
	 * @return A new array containing the existing elements plus the new element
	 */
	public static float[] add(final float[] array, final float element) {
		return ArrayUtils.add(array, element);
	}

	/**
	 * <p>
	 * Copies the given array and adds the given element at the end of the new array.
	 * </p>
	 *
	 * <p>
	 * The new array contains the same elements of the input array plus the given element in the last position. The component type of the new array is
	 * the same as that of the input array.
	 * </p>
	 *
	 * <p>
	 * If the input array is {@code null}, a new one element array is returned whose component type is the same as the element.
	 * </p>
	 *
	 * <pre>
	 * ArrayUtil.add(null, 0)   = [0]
	 * ArrayUtil.add([1], 0)    = [1, 0]
	 * ArrayUtil.add([1, 0], 1) = [1, 0, 1]
	 * </pre>
	 *
	 * @param array the array to copy and add the element to, may be {@code null}
	 * @param element the object to add at the last index of the new array
	 * @return A new array containing the existing elements plus the new element
	 */
	public static int[] add(final int[] array, final int element) {
		return ArrayUtils.add(array, element);
	}

	/**
	 * <p>
	 * Copies the given array and adds the given element at the end of the new array.
	 * </p>
	 *
	 * <p>
	 * The new array contains the same elements of the input array plus the given element in the last position. The component type of the new array is
	 * the same as that of the input array.
	 * </p>
	 *
	 * <p>
	 * If the input array is {@code null}, a new one element array is returned whose component type is the same as the element.
	 * </p>
	 *
	 * <pre>
	 * ArrayUtil.add(null, 0)   = [0]
	 * ArrayUtil.add([1], 0)    = [1, 0]
	 * ArrayUtil.add([1, 0], 1) = [1, 0, 1]
	 * </pre>
	 *
	 * @param array the array to copy and add the element to, may be {@code null}
	 * @param element the object to add at the last index of the new array
	 * @return A new array containing the existing elements plus the new element
	 */
	public static long[] add(final long[] array, final long element) {
		return ArrayUtils.add(array, element);
	}

	/**
	 * <p>
	 * Copies the given array and adds the given element at the end of the new array.
	 * </p>
	 *
	 * <p>
	 * The new array contains the same elements of the input array plus the given element in the last position. The component type of the new array is
	 * the same as that of the input array.
	 * </p>
	 *
	 * <p>
	 * If the input array is {@code null}, a new one element array is returned whose component type is the same as the element.
	 * </p>
	 *
	 * <pre>
	 * ArrayUtil.add(null, 0)   = [0]
	 * ArrayUtil.add([1], 0)    = [1, 0]
	 * ArrayUtil.add([1, 0], 1) = [1, 0, 1]
	 * </pre>
	 *
	 * @param array the array to copy and add the element to, may be {@code null}
	 * @param element the object to add at the last index of the new array
	 * @return A new array containing the existing elements plus the new element
	 */
	public static short[] add(final short[] array, final short element) {
		return ArrayUtils.add(array, element);
	}

	/**
	 * <p>
	 * Inserts the specified element at the specified position in the array. Shifts the element currently at that position (if any) and any subsequent
	 * elements to the right (adds one to their indices).
	 * </p>
	 *
	 * <p>
	 * This method returns a new array with the same elements of the input array plus the given element on the specified position. The component type
	 * of the returned array is always the same as that of the input array.
	 * </p>
	 *
	 * <p>
	 * If the input array is {@code null}, a new one element array is returned whose component type is the same as the element.
	 * </p>
	 *
	 * <pre>
	 * ArrayUtil.add(null, 0, null)      = [null]
	 * ArrayUtil.add(null, 0, "a")       = ["a"]
	 * ArrayUtil.add(["a"], 1, null)     = ["a", null]
	 * ArrayUtil.add(["a"], 1, "b")      = ["a", "b"]
	 * ArrayUtil.add(["a", "b"], 3, "c") = ["a", "b", "c"]
	 * </pre>
	 *
	 * @param <T> the component type of the array
	 * @param array the array to add the element to, may be {@code null}
	 * @param index the position of the new object
	 * @param element the object to add
	 * @return A new array containing the existing elements and the new element
	 * @throws IndexOutOfBoundsException if the index is out of range (index &lt; 0 || index &gt; array.length).
	 * @throws IllegalArgumentException if both array and element are null
	 */
	public static <T> T[] add(final T[] array, final int index, final T element) {
		return ArrayUtils.add(array, index, element);
	}

	/**
	 * <p>
	 * Inserts the specified element at the specified position in the array. Shifts the element currently at that position (if any) and any subsequent
	 * elements to the right (adds one to their indices).
	 * </p>
	 *
	 * <p>
	 * This method returns a new array with the same elements of the input array plus the given element on the specified position. The component type
	 * of the returned array is always the same as that of the input array.
	 * </p>
	 *
	 * <p>
	 * If the input array is {@code null}, a new one element array is returned whose component type is the same as the element.
	 * </p>
	 *
	 * <pre>
	 * ArrayUtil.add(null, 0, true)          = [true]
	 * ArrayUtil.add([true], 0, false)       = [false, true]
	 * ArrayUtil.add([false], 1, true)       = [false, true]
	 * ArrayUtil.add([true, false], 1, true) = [true, true, false]
	 * </pre>
	 *
	 * @param array the array to add the element to, may be {@code null}
	 * @param index the position of the new object
	 * @param element the object to add
	 * @return A new array containing the existing elements and the new element
	 * @throws IndexOutOfBoundsException if the index is out of range (index &lt; 0 || index &gt; array.length).
	 */
	public static boolean[] add(final boolean[] array, final int index, final boolean element) {
		return ArrayUtils.add(array, index, element);
	}

	/**
	 * <p>
	 * Inserts the specified element at the specified position in the array. Shifts the element currently at that position (if any) and any subsequent
	 * elements to the right (adds one to their indices).
	 * </p>
	 *
	 * <p>
	 * This method returns a new array with the same elements of the input array plus the given element on the specified position. The component type
	 * of the returned array is always the same as that of the input array.
	 * </p>
	 *
	 * <p>
	 * If the input array is {@code null}, a new one element array is returned whose component type is the same as the element.
	 * </p>
	 *
	 * <pre>
	 * ArrayUtil.add(null, 0, 'a')            = ['a']
	 * ArrayUtil.add(['a'], 0, 'b')           = ['b', 'a']
	 * ArrayUtil.add(['a', 'b'], 0, 'c')      = ['c', 'a', 'b']
	 * ArrayUtil.add(['a', 'b'], 1, 'k')      = ['a', 'k', 'b']
	 * ArrayUtil.add(['a', 'b', 'c'], 1, 't') = ['a', 't', 'b', 'c']
	 * </pre>
	 *
	 * @param array the array to add the element to, may be {@code null}
	 * @param index the position of the new object
	 * @param element the object to add
	 * @return A new array containing the existing elements and the new element
	 * @throws IndexOutOfBoundsException if the index is out of range (index &lt; 0 || index &gt; array.length).
	 */
	public static char[] add(final char[] array, final int index, final char element) {
		return ArrayUtils.add(array, index, element);
	}

	/**
	 * <p>
	 * Inserts the specified element at the specified position in the array. Shifts the element currently at that position (if any) and any subsequent
	 * elements to the right (adds one to their indices).
	 * </p>
	 *
	 * <p>
	 * This method returns a new array with the same elements of the input array plus the given element on the specified position. The component type
	 * of the returned array is always the same as that of the input array.
	 * </p>
	 *
	 * <p>
	 * If the input array is {@code null}, a new one element array is returned whose component type is the same as the element.
	 * </p>
	 *
	 * <pre>
	 * ArrayUtil.add([1], 0, 2)         = [2, 1]
	 * ArrayUtil.add([2, 6], 2, 3)      = [2, 6, 3]
	 * ArrayUtil.add([2, 6], 0, 1)      = [1, 2, 6]
	 * ArrayUtil.add([2, 6, 3], 2, 1)   = [2, 6, 1, 3]
	 * </pre>
	 *
	 * @param array the array to add the element to, may be {@code null}
	 * @param index the position of the new object
	 * @param element the object to add
	 * @return A new array containing the existing elements and the new element
	 * @throws IndexOutOfBoundsException if the index is out of range (index &lt; 0 || index &gt; array.length).
	 */
	public static byte[] add(final byte[] array, final int index, final byte element) {
		return ArrayUtils.add(array, index, element);
	}

	/**
	 * <p>
	 * Inserts the specified element at the specified position in the array. Shifts the element currently at that position (if any) and any subsequent
	 * elements to the right (adds one to their indices).
	 * </p>
	 *
	 * <p>
	 * This method returns a new array with the same elements of the input array plus the given element on the specified position. The component type
	 * of the returned array is always the same as that of the input array.
	 * </p>
	 *
	 * <p>
	 * If the input array is {@code null}, a new one element array is returned whose component type is the same as the element.
	 * </p>
	 *
	 * <pre>
	 * ArrayUtil.add([1], 0, 2)         = [2, 1]
	 * ArrayUtil.add([2, 6], 2, 10)     = [2, 6, 10]
	 * ArrayUtil.add([2, 6], 0, -4)     = [-4, 2, 6]
	 * ArrayUtil.add([2, 6, 3], 2, 1)   = [2, 6, 1, 3]
	 * </pre>
	 *
	 * @param array the array to add the element to, may be {@code null}
	 * @param index the position of the new object
	 * @param element the object to add
	 * @return A new array containing the existing elements and the new element
	 * @throws IndexOutOfBoundsException if the index is out of range (index &lt; 0 || index &gt; array.length).
	 */
	public static short[] add(final short[] array, final int index, final short element) {
		return ArrayUtils.add(array, index, element);
	}

	/**
	 * <p>
	 * Inserts the specified element at the specified position in the array. Shifts the element currently at that position (if any) and any subsequent
	 * elements to the right (adds one to their indices).
	 * </p>
	 *
	 * <p>
	 * This method returns a new array with the same elements of the input array plus the given element on the specified position. The component type
	 * of the returned array is always the same as that of the input array.
	 * </p>
	 *
	 * <p>
	 * If the input array is {@code null}, a new one element array is returned whose component type is the same as the element.
	 * </p>
	 *
	 * <pre>
	 * ArrayUtil.add([1], 0, 2)         = [2, 1]
	 * ArrayUtil.add([2, 6], 2, 10)     = [2, 6, 10]
	 * ArrayUtil.add([2, 6], 0, -4)     = [-4, 2, 6]
	 * ArrayUtil.add([2, 6, 3], 2, 1)   = [2, 6, 1, 3]
	 * </pre>
	 *
	 * @param array the array to add the element to, may be {@code null}
	 * @param index the position of the new object
	 * @param element the object to add
	 * @return A new array containing the existing elements and the new element
	 * @throws IndexOutOfBoundsException if the index is out of range (index &lt; 0 || index &gt; array.length).
	 */
	public static int[] add(final int[] array, final int index, final int element) {
		return ArrayUtils.add(array, index, element);
	}

	/**
	 * <p>
	 * Inserts the specified element at the specified position in the array. Shifts the element currently at that position (if any) and any subsequent
	 * elements to the right (adds one to their indices).
	 * </p>
	 *
	 * <p>
	 * This method returns a new array with the same elements of the input array plus the given element on the specified position. The component type
	 * of the returned array is always the same as that of the input array.
	 * </p>
	 *
	 * <p>
	 * If the input array is {@code null}, a new one element array is returned whose component type is the same as the element.
	 * </p>
	 *
	 * <pre>
	 * ArrayUtil.add([1L], 0, 2L)           = [2L, 1L]
	 * ArrayUtil.add([2L, 6L], 2, 10L)      = [2L, 6L, 10L]
	 * ArrayUtil.add([2L, 6L], 0, -4L)      = [-4L, 2L, 6L]
	 * ArrayUtil.add([2L, 6L, 3L], 2, 1L)   = [2L, 6L, 1L, 3L]
	 * </pre>
	 *
	 * @param array the array to add the element to, may be {@code null}
	 * @param index the position of the new object
	 * @param element the object to add
	 * @return A new array containing the existing elements and the new element
	 * @throws IndexOutOfBoundsException if the index is out of range (index &lt; 0 || index &gt; array.length).
	 */
	public static long[] add(final long[] array, final int index, final long element) {
		return ArrayUtils.add(array, index, element);
	}

	/**
	 * <p>
	 * Inserts the specified element at the specified position in the array. Shifts the element currently at that position (if any) and any subsequent
	 * elements to the right (adds one to their indices).
	 * </p>
	 *
	 * <p>
	 * This method returns a new array with the same elements of the input array plus the given element on the specified position. The component type
	 * of the returned array is always the same as that of the input array.
	 * </p>
	 *
	 * <p>
	 * If the input array is {@code null}, a new one element array is returned whose component type is the same as the element.
	 * </p>
	 *
	 * <pre>
	 * ArrayUtil.add([1.1f], 0, 2.2f)               = [2.2f, 1.1f]
	 * ArrayUtil.add([2.3f, 6.4f], 2, 10.5f)        = [2.3f, 6.4f, 10.5f]
	 * ArrayUtil.add([2.6f, 6.7f], 0, -4.8f)        = [-4.8f, 2.6f, 6.7f]
	 * ArrayUtil.add([2.9f, 6.0f, 0.3f], 2, 1.0f)   = [2.9f, 6.0f, 1.0f, 0.3f]
	 * </pre>
	 *
	 * @param array the array to add the element to, may be {@code null}
	 * @param index the position of the new object
	 * @param element the object to add
	 * @return A new array containing the existing elements and the new element
	 * @throws IndexOutOfBoundsException if the index is out of range (index &lt; 0 || index &gt; array.length).
	 */
	public static float[] add(final float[] array, final int index, final float element) {
		return ArrayUtils.add(array, index, element);
	}

	/**
	 * <p>
	 * Inserts the specified element at the specified position in the array. Shifts the element currently at that position (if any) and any subsequent
	 * elements to the right (adds one to their indices).
	 * </p>
	 *
	 * <p>
	 * This method returns a new array with the same elements of the input array plus the given element on the specified position. The component type
	 * of the returned array is always the same as that of the input array.
	 * </p>
	 *
	 * <p>
	 * If the input array is {@code null}, a new one element array is returned whose component type is the same as the element.
	 * </p>
	 *
	 * <pre>
	 * ArrayUtil.add([1.1], 0, 2.2)              = [2.2, 1.1]
	 * ArrayUtil.add([2.3, 6.4], 2, 10.5)        = [2.3, 6.4, 10.5]
	 * ArrayUtil.add([2.6, 6.7], 0, -4.8)        = [-4.8, 2.6, 6.7]
	 * ArrayUtil.add([2.9, 6.0, 0.3], 2, 1.0)    = [2.9, 6.0, 1.0, 0.3]
	 * </pre>
	 *
	 * @param array the array to add the element to, may be {@code null}
	 * @param index the position of the new object
	 * @param element the object to add
	 * @return A new array containing the existing elements and the new element
	 * @throws IndexOutOfBoundsException if the index is out of range (index &lt; 0 || index &gt; array.length).
	 */
	public static double[] add(final double[] array, final int index, final double element) {
		return ArrayUtils.add(array, index, element);
	}

	/**
	 * <p>
	 * Removes the element at the specified position from the specified array. All subsequent elements are shifted to the left (subtracts one from
	 * their indices).
	 * </p>
	 *
	 * <p>
	 * This method returns a new array with the same elements of the input array except the element on the specified position. The component type of
	 * the returned array is always the same as that of the input array.
	 * </p>
	 *
	 * <p>
	 * If the input array is {@code null}, an IndexOutOfBoundsException will be thrown, because in that case no valid index can be specified.
	 * </p>
	 *
	 * <pre>
	 * ArrayUtil.remove(["a"], 0)           = []
	 * ArrayUtil.remove(["a", "b"], 0)      = ["b"]
	 * ArrayUtil.remove(["a", "b"], 1)      = ["a"]
	 * ArrayUtil.remove(["a", "b", "c"], 1) = ["a", "c"]
	 * </pre>
	 *
	 * @param <T> the component type of the array
	 * @param array the array to remove the element from, may not be {@code null}
	 * @param index the position of the element to be removed
	 * @return A new array containing the existing elements except the element at the specified position.
	 * @throws IndexOutOfBoundsException if the index is out of range (index &lt; 0 || index &gt;= array.length), or if the array is {@code null}.
	 */
	public static <T> T[] remove(final T[] array, final int index) {
		return ArrayUtils.remove(array, index);
	}

	/**
	 * <p>
	 * Removes the element at the specified position from the specified array. All subsequent elements are shifted to the left (subtracts one from
	 * their indices).
	 * </p>
	 *
	 * <p>
	 * This method returns a new array with the same elements of the input array except the element on the specified position. The component type of
	 * the returned array is always the same as that of the input array.
	 * </p>
	 *
	 * <p>
	 * If the input array is {@code null}, an IndexOutOfBoundsException will be thrown, because in that case no valid index can be specified.
	 * </p>
	 *
	 * <pre>
	 * ArrayUtil.remove([1], 0)          = []
	 * ArrayUtil.remove([1, 0], 0)       = [0]
	 * ArrayUtil.remove([1, 0], 1)       = [1]
	 * ArrayUtil.remove([1, 0, 1], 1)    = [1, 1]
	 * </pre>
	 *
	 * @param array the array to remove the element from, may not be {@code null}
	 * @param index the position of the element to be removed
	 * @return A new array containing the existing elements except the element at the specified position.
	 * @throws IndexOutOfBoundsException if the index is out of range (index &lt; 0 || index &gt;= array.length), or if the array is {@code null}.
	 */
	public static byte[] remove(final byte[] array, final int index) {
		return ArrayUtils.remove(array, index);
	}

	/**
	 * <p>
	 * Removes the element at the specified position from the specified array. All subsequent elements are shifted to the left (subtracts one from
	 * their indices).
	 * </p>
	 *
	 * <p>
	 * This method returns a new array with the same elements of the input array except the element on the specified position. The component type of
	 * the returned array is always the same as that of the input array.
	 * </p>
	 *
	 * <p>
	 * If the input array is {@code null}, an IndexOutOfBoundsException will be thrown, because in that case no valid index can be specified.
	 * </p>
	 *
	 * <pre>
	 * ArrayUtil.remove(['a'], 0)           = []
	 * ArrayUtil.remove(['a', 'b'], 0)      = ['b']
	 * ArrayUtil.remove(['a', 'b'], 1)      = ['a']
	 * ArrayUtil.remove(['a', 'b', 'c'], 1) = ['a', 'c']
	 * </pre>
	 *
	 * @param array the array to remove the element from, may not be {@code null}
	 * @param index the position of the element to be removed
	 * @return A new array containing the existing elements except the element at the specified position.
	 * @throws IndexOutOfBoundsException if the index is out of range (index &lt; 0 || index &gt;= array.length), or if the array is {@code null}.
	 */
	public static char[] remove(final char[] array, final int index) {
		return ArrayUtils.remove(array, index);
	}

	/**
	 * <p>
	 * Removes the element at the specified position from the specified array. All subsequent elements are shifted to the left (subtracts one from
	 * their indices).
	 * </p>
	 *
	 * <p>
	 * This method returns a new array with the same elements of the input array except the element on the specified position. The component type of
	 * the returned array is always the same as that of the input array.
	 * </p>
	 *
	 * <p>
	 * If the input array is {@code null}, an IndexOutOfBoundsException will be thrown, because in that case no valid index can be specified.
	 * </p>
	 *
	 * <pre>
	 * ArrayUtil.remove([1.1], 0)           = []
	 * ArrayUtil.remove([2.5, 6.0], 0)      = [6.0]
	 * ArrayUtil.remove([2.5, 6.0], 1)      = [2.5]
	 * ArrayUtil.remove([2.5, 6.0, 3.8], 1) = [2.5, 3.8]
	 * </pre>
	 *
	 * @param array the array to remove the element from, may not be {@code null}
	 * @param index the position of the element to be removed
	 * @return A new array containing the existing elements except the element at the specified position.
	 * @throws IndexOutOfBoundsException if the index is out of range (index &lt; 0 || index &gt;= array.length), or if the array is {@code null}.
	 */
	public static double[] remove(final double[] array, final int index) {
		return ArrayUtils.remove(array, index);
	}

	/**
	 * <p>
	 * Removes the element at the specified position from the specified array. All subsequent elements are shifted to the left (subtracts one from
	 * their indices).
	 * </p>
	 *
	 * <p>
	 * This method returns a new array with the same elements of the input array except the element on the specified position. The component type of
	 * the returned array is always the same as that of the input array.
	 * </p>
	 *
	 * <p>
	 * If the input array is {@code null}, an IndexOutOfBoundsException will be thrown, because in that case no valid index can be specified.
	 * </p>
	 *
	 * <pre>
	 * ArrayUtil.remove([1.1], 0)           = []
	 * ArrayUtil.remove([2.5, 6.0], 0)      = [6.0]
	 * ArrayUtil.remove([2.5, 6.0], 1)      = [2.5]
	 * ArrayUtil.remove([2.5, 6.0, 3.8], 1) = [2.5, 3.8]
	 * </pre>
	 *
	 * @param array the array to remove the element from, may not be {@code null}
	 * @param index the position of the element to be removed
	 * @return A new array containing the existing elements except the element at the specified position.
	 * @throws IndexOutOfBoundsException if the index is out of range (index &lt; 0 || index &gt;= array.length), or if the array is {@code null}.
	 */
	public static float[] remove(final float[] array, final int index) {
		return ArrayUtils.remove(array, index);
	}

	/**
	 * <p>
	 * Removes the element at the specified position from the specified array. All subsequent elements are shifted to the left (subtracts one from
	 * their indices).
	 * </p>
	 *
	 * <p>
	 * This method returns a new array with the same elements of the input array except the element on the specified position. The component type of
	 * the returned array is always the same as that of the input array.
	 * </p>
	 *
	 * <p>
	 * If the input array is {@code null}, an IndexOutOfBoundsException will be thrown, because in that case no valid index can be specified.
	 * </p>
	 *
	 * <pre>
	 * ArrayUtil.remove([1], 0)         = []
	 * ArrayUtil.remove([2, 6], 0)      = [6]
	 * ArrayUtil.remove([2, 6], 1)      = [2]
	 * ArrayUtil.remove([2, 6, 3], 1)   = [2, 3]
	 * </pre>
	 *
	 * @param array the array to remove the element from, may not be {@code null}
	 * @param index the position of the element to be removed
	 * @return A new array containing the existing elements except the element at the specified position.
	 * @throws IndexOutOfBoundsException if the index is out of range (index &lt; 0 || index &gt;= array.length), or if the array is {@code null}.
	 */
	public static int[] remove(final int[] array, final int index) {
		return ArrayUtils.remove(array, index);
	}

	/**
	 * <p>
	 * Removes the element at the specified position from the specified array. All subsequent elements are shifted to the left (subtracts one from
	 * their indices).
	 * </p>
	 *
	 * <p>
	 * This method returns a new array with the same elements of the input array except the element on the specified position. The component type of
	 * the returned array is always the same as that of the input array.
	 * </p>
	 *
	 * <p>
	 * If the input array is {@code null}, an IndexOutOfBoundsException will be thrown, because in that case no valid index can be specified.
	 * </p>
	 *
	 * <pre>
	 * ArrayUtil.remove([1], 0)         = []
	 * ArrayUtil.remove([2, 6], 0)      = [6]
	 * ArrayUtil.remove([2, 6], 1)      = [2]
	 * ArrayUtil.remove([2, 6, 3], 1)   = [2, 3]
	 * </pre>
	 *
	 * @param array the array to remove the element from, may not be {@code null}
	 * @param index the position of the element to be removed
	 * @return A new array containing the existing elements except the element at the specified position.
	 * @throws IndexOutOfBoundsException if the index is out of range (index &lt; 0 || index &gt;= array.length), or if the array is {@code null}.
	 */
	public static long[] remove(final long[] array, final int index) {
		return ArrayUtils.remove(array, index);
	}

	/**
	 * <p>
	 * Removes the element at the specified position from the specified array. All subsequent elements are shifted to the left (subtracts one from
	 * their indices).
	 * </p>
	 *
	 * <p>
	 * This method returns a new array with the same elements of the input array except the element on the specified position. The component type of
	 * the returned array is always the same as that of the input array.
	 * </p>
	 *
	 * <p>
	 * If the input array is {@code null}, an IndexOutOfBoundsException will be thrown, because in that case no valid index can be specified.
	 * </p>
	 *
	 * <pre>
	 * ArrayUtil.remove([1], 0)         = []
	 * ArrayUtil.remove([2, 6], 0)      = [6]
	 * ArrayUtil.remove([2, 6], 1)      = [2]
	 * ArrayUtil.remove([2, 6, 3], 1)   = [2, 3]
	 * </pre>
	 *
	 * @param array the array to remove the element from, may not be {@code null}
	 * @param index the position of the element to be removed
	 * @return A new array containing the existing elements except the element at the specified position.
	 * @throws IndexOutOfBoundsException if the index is out of range (index &lt; 0 || index &gt;= array.length), or if the array is {@code null}.
	 */
	public static short[] remove(final short[] array, final int index) {
		return ArrayUtils.remove(array, index);
	}

	/**
	 * <p>
	 * Removes the occurrences of the specified element from the specified array.
	 * </p>
	 *
	 * <p>
	 * All subsequent elements are shifted to the left (subtracts one from their indices). If the array doesn't contains such an element, no elements
	 * are removed from the array. {@code null} will be returned if the input array is {@code null}.
	 * </p>
	 *
	 * @param <T> the type of object in the array
	 * @param element the element to remove
	 * @param array the input array
	 *
	 * @return A new array containing the existing elements except the occurrences of the specified element.
	 */
	public static <T> T[] removeAll(final T[] array, final T element) {
		return ArrayUtils.removeAllOccurences(array, element);
	}

	/**
	 * <p>
	 * Removes the occurrences of the specified element from the specified double array.
	 * </p>
	 *
	 * <p>
	 * All subsequent elements are shifted to the left (subtracts one from their indices). If the array doesn't contains such an element, no elements
	 * are removed from the array. {@code null} will be returned if the input array is {@code null}.
	 * </p>
	 *
	 * @param element the element to remove
	 * @param array the input array
	 *
	 * @return A new array containing the existing elements except the occurrences of the specified element.
	 */
	public static double[] removeAll(final double[] array, final double element) {
		return ArrayUtils.removeAllOccurences(array, element);
	}

	/**
	 * <p>
	 * Removes the occurrences of the specified element from the specified float array.
	 * </p>
	 *
	 * <p>
	 * All subsequent elements are shifted to the left (subtracts one from their indices). If the array doesn't contains such an element, no elements
	 * are removed from the array. {@code null} will be returned if the input array is {@code null}.
	 * </p>
	 *
	 * @param element the element to remove
	 * @param array the input array
	 *
	 * @return A new array containing the existing elements except the occurrences of the specified element.
	 */
	public static float[] removeAll(final float[] array, final float element) {
		return ArrayUtils.removeAllOccurences(array, element);
	}

	/**
	 * <p>
	 * Removes the occurrences of the specified element from the specified long array.
	 * </p>
	 *
	 * <p>
	 * All subsequent elements are shifted to the left (subtracts one from their indices). If the array doesn't contains such an element, no elements
	 * are removed from the array. {@code null} will be returned if the input array is {@code null}.
	 * </p>
	 *
	 * @param element the element to remove
	 * @param array the input array
	 *
	 * @return A new array containing the existing elements except the occurrences of the specified element.
	 */
	public static long[] removeAll(final long[] array, final long element) {
		return ArrayUtils.removeAllOccurences(array, element);
	}

	/**
	 * <p>
	 * Removes the occurrences of the specified element from the specified int array.
	 * </p>
	 *
	 * <p>
	 * All subsequent elements are shifted to the left (subtracts one from their indices). If the array doesn't contains such an element, no elements
	 * are removed from the array. {@code null} will be returned if the input array is {@code null}.
	 * </p>
	 *
	 * @param element the element to remove
	 * @param array the input array
	 *
	 * @return A new array containing the existing elements except the occurrences of the specified element.
	 */
	public static int[] removeAll(final int[] array, final int element) {
		return ArrayUtils.removeAllOccurences(array, element);
	}

	/**
	 * <p>
	 * Removes the occurrences of the specified element from the specified short array.
	 * </p>
	 *
	 * <p>
	 * All subsequent elements are shifted to the left (subtracts one from their indices). If the array doesn't contains such an element, no elements
	 * are removed from the array. {@code null} will be returned if the input array is {@code null}.
	 * </p>
	 *
	 * @param element the element to remove
	 * @param array the input array
	 *
	 * @return A new array containing the existing elements except the occurrences of the specified element.
	 */
	public static short[] removeAll(final short[] array, final short element) {
		return ArrayUtils.removeAllOccurences(array, element);
	}

	/**
	 * <p>
	 * Removes the occurrences of the specified element from the specified byte array.
	 * </p>
	 * <p>
	 * All subsequent elements are shifted to the left (subtracts one from their indices). If the array doesn't contains such an element, no elements
	 * are removed from the array. {@code null} will be returned if the input array is {@code null}.
	 * </p>
	 *
	 * @param element the element to remove
	 * @param array the input array
	 *
	 * @return A new array containing the existing elements except the occurrences of the specified element.
	 */
	public static byte[] removeAll(final byte[] array, final byte element) {
		return ArrayUtils.removeAllOccurences(array, element);
	}

	/**
	 * <p>
	 * Removes the occurrences of the specified element from the specified char array.
	 * </p>
	 *
	 * <p>
	 * All subsequent elements are shifted to the left (subtracts one from their indices). If the array doesn't contains such an element, no elements
	 * are removed from the array. {@code null} will be returned if the input array is {@code null}.
	 * </p>
	 *
	 * @param element the element to remove
	 * @param array the input array
	 *
	 * @return A new array containing the existing elements except the occurrences of the specified element.
	 */
	public static char[] removeAll(final char[] array, final char element) {
		return ArrayUtils.removeAllOccurences(array, element);
	}

	/**
	 * <p>
	 * Returns a fixed-size list backed by the specified array. (Changes to the returned list "write through" to the array.) This method acts as
	 * bridge between array-based and collection-based APIs, in combination with {@link Collection#toArray}. The returned list is serializable and
	 * implements {@link RandomAccess}.
	 * </p>
	 *
	 * <p>
	 * This method also provides a convenient way to create a fixed-size list initialized to contain several elements:
	 * </p>
	 * 
	 * <pre>
	 * List&lt;String&gt; stooges = Arrays.asList("Larry", "Moe", "Curly");
	 * </pre>
	 *
	 * @param <T> the class of the objects in the array
	 * @param a the array by which the list will be backed
	 * @return a list view of the specified array
	 */
	@SafeVarargs
	public static <T> List<T> asList(T... a) {
		if (a == null) {
			return new ArrayList<>();
		}
		return Arrays.asList(a);
	}

	/**
	 * Returns a set backed by the specified array
	 * 
	 * @param <T> the class of the objects in the array
	 * @param a the array by which the list will be backed
	 * @return a set view of the specified array
	 */
	@SafeVarargs
	public static <T> Set<T> asSet(T... a) {
		return new HashSet<>(asList(a));
	}

}
