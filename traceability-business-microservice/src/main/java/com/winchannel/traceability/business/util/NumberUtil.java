package com.winchannel.traceability.business.util;

import org.apache.commons.lang.time.DateFormatUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.util.Date;
import java.util.Objects;
import java.util.Random;

/**
 * <p>
 * Number Operation Utils
 * </p>
 *
 * @author IceWee
 * @see DecimalFormat
 * @see org.apache.commons.lang3.math.NumberUtils
 */
public class NumberUtil {

	/**
	 * integer zero - 0
	 */
	public static final int INTEGER_ZERO = 0;

	/**
	 * default money format
	 */
	public static final String DEFAULT_MONEY_PATTERN = "###,###,##0.00";

	/**
	 * default percent format
	 */
	public static final String DEFAULT_PERCENT_PATTERN = "##0.00%";

	/**
	 * default rounding mode
	 */
	private static final int DEFAULT_ROUND = BigDecimal.ROUND_HALF_UP;

	/**
	 * default scale
	 */
	private static final int DEFAULT_SCALE = 10;

	private NumberUtil() {
		super();
	}

	// Number checks
	// -----------------------------------------------------------------------
	/**
	 * <p>
	 * Checks whether the {@code String} contains only digit characters.
	 * </p>
	 *
	 * <p>
	 * {@code null} and empty String will return {@code false}.
	 * </p>
	 *
	 * @param obj
	 *            the {@code String} to check
	 * @return {@code true} if str contains only Unicode numeric
	 */
	public static boolean isDigits(final Object obj) {
		return NumberUtils.isDigits(Objects.toString(obj));
	}

	/**
	 * <p>
	 * Checks whether the Object a valid Java number.
	 * </p>
	 *
	 * <p>
	 * Valid numbers include hexadecimal marked with the {@code 0x} or {@code 0X} qualifier, octal numbers, scientific notation and numbers marked
	 * with a type qualifier (e.g. 123L).
	 * </p>
	 *
	 * <p>
	 * Non-hexadecimal strings beginning with a leading zero are treated as octal values. Thus the string {@code 09} will return {@code false}, since
	 * {@code 9} is not a valid octal value. However, numbers beginning with {@code 0.} are treated as decimal.
	 * </p>
	 *
	 * <p>
	 * {@code null} and empty/blank {@code String} will return {@code false}.
	 * </p>
	 *
	 * <p>
	 * Note, { #createNumber(String)} should return a number for every input resuling in {@code true}.
	 * </p>
	 *
	 * @param obj
	 *            the {@code Object} to check
	 * @return {@code true} if the string is a correctly formatted number
	 */
	public static boolean isNumber(final Object obj) {
		return NumberUtils.isParsable(Objects.toString(obj));
	}

	// Number compares
	// -----------------------------------------------------------------------
	/**
	 * <p>
	 * Compares two {@code int} values numerically. This is the same functionality as provided in Java 7.
	 * </p>
	 *
	 * @param x
	 *            the first {@code int} to compare
	 * @param y
	 *            the second {@code int} to compare
	 * @return the value {@code 0} if {@code x == y}; a value less than {@code 0} if {@code x < y}; and a value greater than {@code 0} if
	 *         {@code x > y}
	 */
	public static int compare(int x, int y) {
		return NumberUtils.compare(x, y);
	}

	/**
	 * <p>
	 * Compares to {@code long} values numerically. This is the same functionality as provided in Java 7.
	 * </p>
	 *
	 * @param x
	 *            the first {@code long} to compare
	 * @param y
	 *            the second {@code long} to compare
	 * @return the value {@code 0} if {@code x == y}; a value less than {@code 0} if {@code x < y}; and a value greater than {@code 0} if
	 *         {@code x > y}
	 */
	public static int compare(long x, long y) {
		return NumberUtils.compare(x, y);
	}

	/**
	 * <p>
	 * Compares to {@code short} values numerically. This is the same functionality as provided in Java 7.
	 * </p>
	 *
	 * @param x
	 *            the first {@code short} to compare
	 * @param y
	 *            the second {@code short} to compare
	 * @return the value {@code 0} if {@code x == y}; a value less than {@code 0} if {@code x < y}; and a value greater than {@code 0} if
	 *         {@code x > y}
	 */
	public static int compare(short x, short y) {
		return NumberUtils.compare(x, y);
	}

	/**
	 * <p>
	 * Compares two {@code byte} values numerically. This is the same functionality as provided in Java 7.
	 * </p>
	 *
	 * @param x
	 *            the first {@code byte} to compare
	 * @param y
	 *            the second {@code byte} to compare
	 * @return the value {@code 0} if {@code x == y}; a value less than {@code 0} if {@code x < y}; and a value greater than {@code 0} if
	 *         {@code x > y}
	 */
	public static int compare(byte x, byte y) {
		return NumberUtils.compare(x, y);
	}

	// Number constructs
	// -----------------------------------------------------------------------
	/**
	 * <p>
	 * Convert a {@code Object} to a {@code BigDecimal}.
	 * </p>
	 *
	 * <p>
	 * Returns {@code null} if the obj is {@code null}.
	 * </p>
	 *
	 * @param obj
	 *            a {@code Object} to convert, may be null
	 * @return converted {@code BigDecimal} (or null if the input is null)
	 */
	public static BigDecimal createBigDecimal(final Object obj) {
		BigDecimal bd = null;
		if (isNumber(obj)) {
			bd = NumberUtils.createBigDecimal(Objects.toString(obj));
		}
		return bd;
	}

	/**
	 * <p>
	 * Convert a {@code Object} to a {@code BigDecimal}.
	 * </p>
	 *
	 * <p>
	 * Returns {@code null} if the obj is {@code null}.
	 * </p>
	 *
	 * @param obj
	 *            a {@code Object} to convert, may be null
	 * @param defaultIfNull
	 *            default {@code BigDecimal} if obj is null
	 * @return converted {@code BigDecimal} (or defaultIfNull if the input is null)
	 */
	public static BigDecimal createBigDecimal(final Object obj, final BigDecimal defaultIfNull) {
		BigDecimal bd = defaultIfNull;
		if (obj != null) {
			bd = createBigDecimal(obj);
		}
		return bd;
	}

	/**
	 * <p>
	 * Convert a {@code Object} to a {@code BigDecimal}, using rounding mode-ROUND_HALF_UP by default
	 * </p>
	 *
	 * <p>
	 * Returns {@code null} if the obj is {@code null}.
	 * </p>
	 *
	 * @param obj
	 *            a {@code Object} to convert, may be null
	 * @param scale
	 *            scale of the {@code BigDecimal} value to be returned.
	 * @return converted {@code BigDecimal} (or null if the input is null)
	 */
	public static BigDecimal createBigDecimal(final Object obj, int scale) {
		BigDecimal bd = null;
		if (isNumber(obj)) {
			bd = createBigDecimal(bd, scale, DEFAULT_ROUND);
		}
		return bd;
	}

	/**
	 * <p>
	 * Convert a {@code Object} to a {@code BigDecimal}, using rounding mode-ROUND_HALF_UP by default
	 * </p>
	 *
	 * <p>
	 * Returns {@code null} if the obj is {@code null}.
	 * </p>
	 *
	 * @param obj
	 *            a {@code Object} to convert, may be null
	 * @param scale
	 *            scale of the {@code BigDecimal} value to be returned.
	 * @param defaultIfNull
	 *            default {@code BigDecimal} if obj is null
	 * @return converted {@code BigDecimal} (or defaultIfNull if the input is null)
	 */
	public static BigDecimal createBigDecimal(final Object obj, int scale, final BigDecimal defaultIfNull) {
		BigDecimal bd = defaultIfNull;
		if (obj != null) {
			bd = createBigDecimal(obj, scale, DEFAULT_ROUND);
		} else {
			if (bd != null) {
				bd = setScale(bd, scale, DEFAULT_ROUND);
			}
		}
		return bd;
	}

	/**
	 * <p>
	 * Convert a {@code Object} to a {@code BigDecimal}.
	 * </p>
	 *
	 * <p>
	 * Returns {@code null} if the obj is {@code null}.
	 * </p>
	 *
	 * @param obj
	 *            a {@code Object} to convert, may be null
	 * @param scale
	 *            scale of the {@code BigDecimal} value to be returned.
	 * @param roundingMode
	 *            The rounding mode to apply.
	 * @return converted {@code BigDecimal} (or null if the input is null)
	 */
	public static BigDecimal createBigDecimal(final Object obj, int scale, int roundingMode) {
		BigDecimal bd = null;
		if (isNumber(obj)) {
			bd = createBigDecimal(obj);
			bd = setScale(bd, scale, roundingMode);
		}
		return bd;
	}

	/**
	 * <p>
	 * Convert a {@code Object} to a {@code BigDecimal}.
	 * </p>
	 *
	 * <p>
	 * Returns {@code null} if the obj is {@code null}.
	 * </p>
	 *
	 * @param obj
	 *            a {@code Object} to convert, may be null
	 * @param scale
	 *            scale of the {@code BigDecimal} value to be returned.
	 * @param roundingMode
	 *            The rounding mode to apply.
	 * @param defaultIfNull
	 *            default {@code BigDecimal} if obj is null
	 * @return converted {@code BigDecimal} (or defaultIfNull if the input is null)
	 */
	public static BigDecimal createBigDecimal(final Object obj, int scale, int roundingMode, final BigDecimal defaultIfNull) {
		BigDecimal bd = defaultIfNull;
		if (obj != null) {
			bd = createBigDecimal(obj, scale, roundingMode);
		} else {
			if (bd != null) {
				bd = setScale(bd, scale, roundingMode);
			}
		}
		return bd;
	}

	/**
	 * <p>
	 * Convert a {@code Object} to a {@code Integer}.
	 * </p>
	 *
	 * <pre>
	 * NumberUtil.createInteger("1234.56789") = 1235
	 * </pre>
	 *
	 * <p>
	 * Returns {@code null} if the obj is {@code null}.
	 * </p>
	 *
	 * @param obj
	 *            a {@code Object} to convert, may be null
	 * @return converted {@code Integer} (or null if the input is null)
	 */
	public static Integer createInteger(final Object obj) {
		return createInteger(obj, DEFAULT_ROUND);
	}

	/**
	 * <p>
	 * Convert a {@code Object} to a {@code Integer}.
	 * </p>
	 *
	 * <pre>
	 * NumberUtil.createInteger("1234.56789") = 1235
	 * </pre>
	 *
	 * <p>
	 * Returns {@code defaultIfNull} if the obj is {@code null}.
	 * </p>
	 *
	 * @param obj
	 *            a {@code Object} to convert, may be null
	 * @param defaultIfNull
	 *            default {@code Integer} if obj is null
	 * @return converted {@code Integer} (or null if the input is null)
	 */
	public static Integer createInteger(final Object obj, final Integer defaultIfNull) {
		return createInteger(obj, DEFAULT_ROUND, defaultIfNull);
	}

	/**
	 * <p>
	 * Convert a {@code Object} to a {@code Integer}.
	 * </p>
	 *
	 * <p>
	 * Returns {@code null} if the obj is {@code null}.
	 * </p>
	 *
	 * @param obj
	 *            a {@code Object} to convert, may be null
	 * @param roundingMode
	 *            The rounding mode to apply.
	 * @return converted {@code Integer} (or null if the input is null)
	 */
	public static Integer createInteger(final Object obj, int roundingMode) {
		Integer integer = null;
		if (isNumber(obj)) {
			integer = createBigDecimal(obj, INTEGER_ZERO, roundingMode).intValue();
		}
		return integer;
	}

	/**
	 * <p>
	 * Convert a {@code Object} to a {@code Integer}.
	 * </p>
	 *
	 * <p>
	 * Returns {@code defaultIfNull} if the obj is {@code null}.
	 * </p>
	 *
	 * @param obj
	 *            a {@code Object} to convert, may be null
	 * @param roundingMode
	 *            The rounding mode to apply.
	 * @param defaultIfNull
	 *            default {@code Integer} if obj is null
	 * @return converted {@code Integer} (or null if the input is null)
	 */
	public static Integer createInteger(final Object obj, int roundingMode, final Integer defaultIfNull) {
		Integer integer = defaultIfNull;
		if (obj != null) {
			integer = createInteger(obj, roundingMode);
		}
		return integer;
	}

	/**
	 * <p>
	 * Convert a {@code Object} to a {@code Long}.
	 * </p>
	 *
	 * <pre>
	 * NumberUtil.createLong("1234.56789") = 1235
	 * </pre>
	 *
	 * <p>
	 * Returns {@code null} if the obj is {@code null}.
	 * </p>
	 *
	 * @param obj
	 *            a {@code Object} to convert, may be null
	 * @return converted {@code Long} (or null if the input is null)
	 */
	public static Long createLong(final Object obj) {
		return createLong(obj, DEFAULT_ROUND);
	}

	/**
	 * <p>
	 * Convert a {@code Object} to a {@code Long}.
	 * </p>
	 *
	 * <pre>
	 * NumberUtil.createLong("1234.56789") = 1235
	 * </pre>
	 *
	 * <p>
	 * Returns {@code null} if the obj is {@code null}.
	 * </p>
	 *
	 * @param obj
	 *            a {@code Object} to convert, may be null
	 * @param defaultIfNull
	 *            default {@code Long} if obj is null
	 * @return converted {@code Long} (or defaultIfNull if the input is null)
	 */
	public static Long createLong(final Object obj, final Long defaultIfNull) {
		return createLong(obj, DEFAULT_ROUND, defaultIfNull);
	}

	/**
	 * <p>
	 * Convert a {@code Object} to a {@code Long}.
	 * </p>
	 *
	 * <p>
	 * Returns {@code null} if the obj is {@code null}.
	 * </p>
	 *
	 * @param obj
	 *            a {@code Object} to convert, may be null
	 * @param roundingMode
	 *            The rounding mode to apply.
	 * @return converted {@code Long} (or null if the input is null)
	 */
	public static Long createLong(final Object obj, int roundingMode) {
		Long ln = null;
		if (isNumber(obj)) {
			ln = createBigDecimal(obj, INTEGER_ZERO, roundingMode).longValue();
		}
		return ln;
	}

	/**
	 * <p>
	 * Convert a {@code Object} to a {@code Long}.
	 * </p>
	 *
	 * <p>
	 * Returns {@code null} if the obj is {@code null}.
	 * </p>
	 *
	 * @param obj
	 *            a {@code Object} to convert, may be null
	 * @param roundingMode
	 *            The rounding mode to apply.
	 * @param defaultIfNull
	 *            default {@code Long} if obj is null
	 * @return converted {@code Long} (or defaultIfNull if the input is null)
	 */
	public static Long createLong(final Object obj, int roundingMode, final Long defaultIfNull) {
		Long ln = defaultIfNull;
		if (obj != null) {
			ln = createLong(obj, roundingMode);
		}
		return ln;
	}

	/**
	 * <p>
	 * Convert a {@code Object} to a {@code Double}.
	 * </p>
	 *
	 * <p>
	 * Returns {@code null} if the obj is {@code null}.
	 * </p>
	 *
	 * @param obj
	 *            a {@code Object} to convert, may be null
	 * @return converted {@code Double} (or null if the input is null)
	 */
	public static Double createDouble(final Object obj) {
		Double db = null;
		if (isNumber(obj)) {
			db = createBigDecimal(obj).doubleValue();
		}
		return db;
	}

	/**
	 * <p>
	 * Convert a {@code Object} to a {@code Double}.
	 * </p>
	 *
	 * <p>
	 * Returns {@code null} if the obj is {@code null}.
	 * </p>
	 *
	 * @param obj
	 *            a {@code Object} to convert, may be null
	 * @param defaultIfNull
	 *            default {@code Double} if obj is null
	 * @return converted {@code Double} (or defaultIfNull if the input is null)
	 */
	public static Double createDouble(final Object obj, final Double defaultIfNull) {
		Double db = defaultIfNull;
		if (obj != null) {
			db = createDouble(obj);
		}
		return db;
	}

	/**
	 * <p>
	 * Convert a {@code Object} to a {@code Double}, using rounding mode-ROUND_HALF_UP by default
	 * </p>
	 *
	 * <p>
	 * Returns {@code null} if the obj is {@code null}.
	 * </p>
	 *
	 * @param obj
	 *            a {@code Object} to convert, may be null
	 * @param scale
	 *            scale of the {@code Double} value to be returned.
	 * @return converted {@code Double} (or null if the input is null)
	 */
	public static Double createDouble(final Object obj, int scale) {
		Double db = null;
		if (isNumber(obj)) {
			db = createDouble(obj, scale, DEFAULT_ROUND);
		}
		return db;
	}

	/**
	 * <p>
	 * Convert a {@code Object} to a {@code Double}, using rounding mode-ROUND_HALF_UP by default
	 * </p>
	 *
	 * <p>
	 * Returns {@code null} if the obj is {@code null}.
	 * </p>
	 *
	 * @param obj
	 *            a {@code Object} to convert, may be null
	 * @param scale
	 *            scale of the {@code Double} value to be returned.
	 * @param defaultIfNull
	 *            default {@code Double} if obj is null
	 * @return converted {@code Double} (or defaultIfNull if the input is null)
	 */
	public static Double createDouble(final Object obj, int scale, final Double defaultIfNull) {
		Double db = defaultIfNull;
		if (obj != null) {
			db = createDouble(obj, scale, DEFAULT_ROUND);
		} else {
			if (db != null) {
				db = createDouble(db, scale);
			}
		}
		return db;
	}

	/**
	 * <p>
	 * Convert a {@code Object} to a {@code Double}.
	 * </p>
	 *
	 * <p>
	 * Returns {@code null} if the obj is {@code null}.
	 * </p>
	 *
	 * @param obj
	 *            a {@code Object} to convert, may be null
	 * @param scale
	 *            scale of the {@code Double} value to be returned.
	 * @param roundingMode
	 *            The rounding mode to apply.
	 * @return converted {@code Double} (or null if the input is null)
	 */
	public static Double createDouble(final Object obj, int scale, int roundingMode) {
		Double db = null;
		if (isNumber(obj)) {
			db = createBigDecimal(obj, scale, roundingMode).doubleValue();
		}
		return db;
	}

	/**
	 * <p>
	 * Convert a {@code Object} to a {@code Double}.
	 * </p>
	 *
	 * <p>
	 * Returns {@code null} if the obj is {@code null}.
	 * </p>
	 *
	 * @param obj
	 *            a {@code Object} to convert, may be null
	 * @param scale
	 *            scale of the {@code Double} value to be returned.
	 * @param roundingMode
	 *            The rounding mode to apply.
	 * @param defaultIfNull
	 *            default {@code Double} if obj is null
	 * @return converted {@code Double} (or defaultIfNull if the input is null)
	 */
	public static Double createDouble(final Object obj, int scale, int roundingMode, final Double defaultIfNull) {
		Double db = defaultIfNull;
		if (obj != null) {
			db = createDouble(obj, scale, roundingMode);
		} else {
			if (db != null) {
				db = createDouble(db, scale, roundingMode);
			}
		}
		return db;
	}

	// Number operations
	// -----------------------------------------------------------------------
	/**
	 * <p>
	 * Returns a {@code BigDecimal} whose value is {@code (augend +
	 * addend)}, and whose scale is {@code max(augend.scale(),
	 * addend.scale())}.
	 * </p>
	 *
	 * @param augend
	 *            {@code BigDecimal}.
	 * @param addend
	 *            {@code BigDecimal}.
	 * @return {@code augend + addend}
	 */
	public static BigDecimal add(final Object augend, final Object addend) {
		BigDecimal sum = null;
		if (isNumber(augend) && isNumber(addend)) {
			sum = createBigDecimal(augend).add(createBigDecimal(addend));
		}
		return sum;
	}

	/**
	 * <p>
	 * Returns a {@code BigDecimal} whose value is {@code (augend +
	 * addend)}, using rounding mode-ROUND_HALF_UP by default
	 * </p>
	 *
	 * @param augend
	 *            {@code BigDecimal}.
	 * @param addend
	 *            {@code BigDecimal}.
	 * @param scale
	 *            scale of the {@code BigDecimal} value to be returned.
	 * @return {@code augend + addend}
	 */
	public static BigDecimal add(final Object augend, final Object addend, int scale) {
		return add(augend, addend, scale, DEFAULT_ROUND);
	}

	/**
	 * <p>
	 * Returns a {@code BigDecimal} whose value is {@code (augend +
	 * addend)}.
	 * </p>
	 *
	 * @param augend
	 *            {@code BigDecimal}.
	 * @param addend
	 *            {@code BigDecimal}.
	 * @param scale
	 *            scale of the {@code BigDecimal} value to be returned.
	 * @param roundingMode
	 *            The rounding mode to apply.
	 * @return {@code augend + addend}
	 */
	public static BigDecimal add(final Object augend, final Object addend, int scale, int roundingMode) {
		return createBigDecimal(add(augend, addend), scale, roundingMode);
	}

	/**
	 * <p>
	 * Returns a {@code BigDecimal} whose value is {@code (minuend -
	 * subtrahend)}, and whose scale is {@code max(minuend.scale(),
	 * subtrahend.scale())}.
	 * </p>
	 *
	 * @param minuend
	 *            {@code BigDecimal}.
	 * @param subtrahend
	 *            {@code BigDecimal}.
	 * @return {@code minuend - subtrahend}
	 */
	public static BigDecimal subtract(final Object minuend, final Object subtrahend) {
		BigDecimal difference = null;
		if (isNumber(minuend) && isNumber(subtrahend)) {
			difference = createBigDecimal(minuend).subtract(createBigDecimal(subtrahend));
		}
		return difference;
	}

	/**
	 * <p>
	 * Returns a {@code BigDecimal} whose value is {@code (minuend -
	 * subtrahend)}, using rounding mode-ROUND_HALF_UP by default
	 * </p>
	 *
	 * @param minuend
	 *            {@code BigDecimal}.
	 * @param subtrahend
	 *            {@code BigDecimal}.
	 * @param scale
	 *            scale of the {@code BigDecimal} value to be returned.
	 * @return {@code minuend - subtrahend}
	 */
	public static BigDecimal subtract(final Object minuend, final Object subtrahend, int scale) {
		return subtract(minuend, subtrahend, scale, DEFAULT_ROUND);
	}

	/**
	 * <p>
	 * Returns a {@code BigDecimal} whose value is {@code (minuend -
	 * subtrahend)}.
	 * </p>
	 *
	 * @param minuend
	 *            {@code BigDecimal}.
	 * @param subtrahend
	 *            {@code BigDecimal}.
	 * @param scale
	 *            scale of the {@code BigDecimal} value to be returned.
	 * @param roundingMode
	 *            The rounding mode to apply.
	 * @return {@code minuend - subtrahend}
	 */
	public static BigDecimal subtract(final Object minuend, final Object subtrahend, int scale, int roundingMode) {
		return createBigDecimal(subtract(minuend, subtrahend), scale, roundingMode);
	}

	/**
	 * <p>
	 * Returns a {@code BigDecimal} whose value is <tt>(multiplicand &times;
	 * multiplier)</tt>, and whose scale is {@code (multiplicand.scale() +
	 * multiplier.scale())}.
	 * </p>
	 *
	 * @param multiplicand
	 *            {@code BigDecimal}.
	 * @param multiplier
	 *            {@code BigDecimal}.
	 * @return {@code multiplicand * multiplier}
	 */
	public static BigDecimal multiply(final Object multiplicand, final Object multiplier) {
		BigDecimal product = null;
		if (isNumber(multiplicand) && isNumber(multiplier)) {
			product = createBigDecimal(multiplicand).multiply(createBigDecimal(multiplier));
		}
		return product;
	}

	/**
	 * <p>
	 * Returns a {@code BigDecimal} whose value is <tt>(multiplicand &times;
	 * multiplier)</tt>, using rounding mode-ROUND_HALF_UP by default
	 * </p>
	 *
	 * @param multiplicand
	 *            {@code BigDecimal}.
	 * @param multiplier
	 *            {@code BigDecimal}.
	 * @param scale
	 *            scale of the {@code BigDecimal} value to be returned.
	 * @return {@code multiplicand * multiplier}
	 */
	public static BigDecimal multiply(final Object multiplicand, final Object multiplier, int scale) {
		return multiply(multiplicand, multiplier, scale, DEFAULT_ROUND);
	}

	/**
	 * <p>
	 * Returns a {@code BigDecimal} whose value is <tt>(multiplicand &times;
	 * multiplier)</tt>.
	 * </p>
	 *
	 * @param multiplicand
	 *            {@code BigDecimal}.
	 * @param multiplier
	 *            {@code BigDecimal}.
	 * @param scale
	 *            scale of the {@code BigDecimal} value to be returned.
	 * @param roundingMode
	 *            The rounding mode to apply.
	 * @return {@code multiplicand * multiplier}
	 */
	public static BigDecimal multiply(final Object multiplicand, final Object multiplier, int scale, int roundingMode) {
		return createBigDecimal(multiply(multiplicand, multiplier), scale, roundingMode);
	}

	/**
	 * <p>
	 * Returns a {@code BigDecimal} whose value is {@code (dividend /
	 * divisor)}, and whose preferred scale is {@code (dividend.scale() -
	 * divisor.scale())}; if the exact quotient cannot be represented (because it has a non-terminating decimal expansion) an
	 * {@code ArithmeticException} is thrown, using rounding mode-ROUND_HALF_UP by default, default scale 10
	 * </p>
	 *
	 * @param dividend
	 *            {@code BigDecimal}.
	 * @param divisor
	 *            {@code BigDecimal}.
	 * @return {@code dividend / divisor}
	 */
	public static BigDecimal divide(final Object dividend, final Object divisor) {
		return divide(dividend, divisor, DEFAULT_SCALE, DEFAULT_ROUND);
	}

	/**
	 * <p>
	 * Returns a {@code BigDecimal} whose value is {@code (dividend /
	 * divisor)}, and whose preferred scale is {@code (dividend.scale() -
	 * divisor.scale())}; if the exact quotient cannot be represented (because it has a non-terminating decimal expansion) an
	 * {@code ArithmeticException} is thrown, using rounding mode-ROUND_HALF_UP by default
	 * </p>
	 *
	 * @param dividend
	 *            {@code BigDecimal}.
	 * @param divisor
	 *            {@code BigDecimal}.
	 * @param scale
	 *            scale of the {@code BigDecimal} value to be returned.
	 * @return {@code dividend / divisor}
	 */
	public static BigDecimal divide(final Object dividend, final Object divisor, int scale) {
		return divide(dividend, divisor, scale, DEFAULT_ROUND);
	}

	/**
	 * <p>
	 * Returns a {@code BigDecimal} whose value is {@code (dividend /
	 * divisor)}, and whose preferred scale is {@code (dividend.scale() -
	 * divisor.scale())}; if the exact quotient cannot be represented (because it has a non-terminating decimal expansion) an
	 * {@code ArithmeticException} is thrown.
	 * </p>
	 *
	 * @param dividend
	 *            {@code BigDecimal}.
	 * @param divisor
	 *            {@code BigDecimal}.
	 * @param scale
	 *            scale of the {@code BigDecimal} value to be returned.
	 * @param roundingMode
	 *            The rounding mode to apply.
	 * @return {@code dividend / divisor}
	 */
	public static BigDecimal divide(final Object dividend, final Object divisor, int scale, int roundingMode) {
		BigDecimal product = null;
		if (isNumber(dividend) && isNumber(divisor)) {
			product = createBigDecimal(dividend).divide(createBigDecimal(divisor), scale, roundingMode);
		}
		return product;
	}

	/**
	 * <p>
	 * Returns a {@code BigDecimal} whose scale is the specified value, and whose unscaled value is determined by multiplying or dividing this
	 * {@code BigDecimal}'s unscaled value by the appropriate power of ten to maintain its overall value. If the scale is reduced by the operation,
	 * the unscaled value must be divided (rather than multiplied), and the value may be changed; in this case, the specified rounding mode is applied
	 * to the division.
	 * </p>
	 *
	 * <p>
	 * Note that since BigDecimal objects are immutable, calls of this method do <i>not</i> result in the original object being modified, contrary to
	 * the usual convention of having methods named <tt>set<i>X</i></tt> mutate field <i>{@code X}</i>. Instead, {@code setScale} returns an object
	 * with the proper scale; the returned object may or may not be newly allocated.
	 * </p>
	 *
	 * <p>
	 * The new { #setScale(int, RoundingMode)} method should be used in preference to this legacy method.
	 * </p>
	 *
	 * @param scale
	 *            scale of the {@code BigDecimal} value to be returned.
	 * @param roundingMode
	 *            The rounding mode to apply.
	 * @return a {@code BigDecimal} whose scale is the specified value, and whose unscaled value is determined by multiplying or dividing this
	 *         {@code BigDecimal}'s unscaled value by the appropriate power of ten to maintain its overall value.
	 * @see BigDecimal#ROUND_UP
	 * @see BigDecimal#ROUND_DOWN
	 * @see BigDecimal#ROUND_CEILING
	 * @see BigDecimal#ROUND_FLOOR
	 * @see BigDecimal#ROUND_HALF_UP
	 * @see BigDecimal#ROUND_HALF_DOWN
	 * @see BigDecimal#ROUND_HALF_EVEN
	 * @see BigDecimal#ROUND_UNNECESSARY
	 */
	public static BigDecimal setScale(final BigDecimal bd, int scale, int roundingMode) {
		BigDecimal scaledBD = bd;
		if (isNumber(bd) && scale >= INTEGER_ZERO && isValidRoundingMode(roundingMode)) {
			scaledBD = bd.setScale(scale, roundingMode);
		}
		return scaledBD;
	}

	/**
	 * <p>
	 * Checks whether {@code roundingMode} a valid rounding mode
	 * </p>
	 * 
	 * @param roundingMode
	 * @return {@code true} if input a valid rounding mode
	 */
	public static boolean isValidRoundingMode(int roundingMode) {
		return roundingMode >= BigDecimal.ROUND_UP && roundingMode <= BigDecimal.ROUND_UNNECESSARY;
	}

	// Number formats
	// -----------------------------------------------------------------------
	/**
	 * Formats an object to produce a string. This is equivalent to <blockquote> { #format(Object, StringBuffer, FieldPosition)
	 * format}<code>(obj,
	 *         new StringBuffer(), new FieldPosition(0)).toString();</code> </blockquote>
	 *
	 * @param obj
	 *            The object to format
	 * @return Formatted string or null.
	 */
	public static String format(final Object obj, final String pattern) {
		String str = null;
		if (obj != null && StringUtils.isNotBlank(pattern)) {
			DecimalFormat formatter = new DecimalFormat(pattern);
			str = formatter.format(createBigDecimal(obj));
		}
		return str;
	}

	/**
	 * Formats an object to produce a default money-string.
	 *
	 * @param obj
	 *            The object to format
	 * @return Formatted string or null.
	 */
	public static String formatMoney(final Object obj) {
		String str = null;
		if (obj != null) {
			DecimalFormat formatter = new DecimalFormat(DEFAULT_MONEY_PATTERN);
			str = formatter.format(createBigDecimal(obj));
		}
		return str;
	}

	/**
	 * Formats an object to produce a default percent-string.
	 *
	 * @param obj
	 *            The object to format
	 * @return Formatted string or null.
	 */
	public static String formatPercent(final Object obj) {
		String str = null;
		if (obj != null) {
			DecimalFormat formatter = new DecimalFormat(DEFAULT_PERCENT_PATTERN);
			str = formatter.format(createBigDecimal(obj));
		}
		return str;
	}

	/**
	 * Generates a randow num-string with specified length.
	 *
	 * @param length
	 *            The length to create
	 * @return Random num-string with specified length.
	 */
	public static String createRandomNumString(int length) {
		Random random = new Random();
		double num = (1 + random.nextDouble()) * Math.pow(10, length);
		String string = Objects.toString(num);
		return StringUtils.substring(string, 1, length + 1);
	}

	/**
	 * 获取19位随机数
	 * @return
	 */
	public static Long getRandomNumber(){
		String prefix = "";
		String randomNumber = prefix + DateFormatUtils.format(new Date(), "yyMMddHHmmssSSS")
				+ GeneratePwd.generate4MobileCode();
		return Long.valueOf(randomNumber);
	}

}
