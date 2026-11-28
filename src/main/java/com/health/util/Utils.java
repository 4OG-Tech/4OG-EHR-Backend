package com.health.util;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Array;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.security.MessageDigest;
import java.security.spec.AlgorithmParameterSpec;
import java.security.spec.KeySpec;
import java.sql.Timestamp;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.Period;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TimeZone;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.PBEParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;
import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.google.i18n.phonenumbers.Phonenumber.PhoneNumber;
import com.health.constants.ResponseMessage;
import com.health.constants.AppConstants;
import com.health.exception.GlobalException;
import org.springframework.core.io.ClassPathResource;
import java.nio.file.Files;
import org.springframework.core.io.Resource;
import jakarta.servlet.http.HttpServletRequest;
import lombok.NonNull;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class Utils {
	
	private static final String ALGO = "AES";
	private static final byte[] keyValue = new byte[] { 'T', 'h', 'i', 's', '7', '5', 'e','h', 'r', 'H', 'e','a', 'l', 't', 'h', 'V' };
    private static final String EMAIL_REGEX = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}$";
    
    private static final Map<String, String> PLAN_MAPPING = Map.of(
	    "BASIC_MONTHLY", "BASIC",
	    "BASIC_YEARLY", "BASIC",
	    "PREMIUM_MONTHLY", "PREMIUM",
	    "PREMIUM_YEARLY", "PREMIUM",
	    "PREMIUM_PLUS_MONTHLY", "PREMIUM_PLUS",
	    "PREMIUM_PLUS_YEARLY", "PREMIUM_PLUS",
	    "ENTERPRISE_MONTHLY", "ENTERPRISE",
	    "ENTERPRISE_YEARLY", "ENTERPRISE",
	    "PREMIUM_MONTHLY_PLUS","PREMIUM_PLUS", // Old Application User Plan
	    "PREMIUM_YEARLY_PLUS","PREMIUM_PLUS"   // Old Application User Plan
	);

    // Display-label maps for admin table columns
    private static final Map<String, String> PLAN_DISPLAY_LABELS = Map.of(
        "BASIC_MONTHLY", "Basic Monthly",
        "BASIC_YEARLY", "Basic Yearly",
        "PREMIUM_MONTHLY", "Premium Monthly",
        "PREMIUM_YEARLY", "Premium Yearly",
        "PREMIUM_PLUS_MONTHLY", "Premium Plus Monthly",
        "PREMIUM_PLUS_YEARLY", "Premium Plus Yearly",
        "ENTERPRISE_MONTHLY", "Enterprise Monthly",
        "ENTERPRISE_YEARLY", "Enterprise Yearly",
        "PREMIUM_MONTHLY_PLUS", "Premium Plus Monthly",
        "PREMIUM_YEARLY_PLUS", "Premium Plus Yearly"
    );

    private static final Map<String, String> ACCOUNT_STATUS_LABELS = Map.of(
        "PARTY_ACTIVATED", "Activated",
        "PARTY_DISABLED", "Disabled",
        "PARTY_PENDING", "Pending",
        "PARTY_CANCELLED", "Cancelled"
    );

    private static final Map<String, String> SUBSCRIPTION_STATUS_LABELS = Map.of(
        "active", "Active",
        "trialing", "Trialing",
        "past_due", "Past Due",
        "unpaid", "Unpaid",
        "canceled", "Canceled",
        "notactive", "Not Active",
        "incomplete", "Incomplete",
        "incomplete_expired", "Incomplete Expired"
    );

    private static final Set<String> VALID_ROLES = Set.of(
    	    AppConstants.OWNER_ROLE, AppConstants.DOCTOR_ROLE, AppConstants.ADMIN_ROLE, 
    	    AppConstants.FRONT_OFFICE_ROLE, AppConstants.LAB_ROLE, AppConstants.PHARMACY_ROLE, AppConstants.PATIENT_ROLE
    	);

    // Private constructor to prevent instantiation
    private Utils() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    private static final String SQL_DATE_FORMAT = "yyyy-MM-dd";
    private static final List<String> SUPPORTED_FORMATS = List.of(
    		"yyyy/MM/dd", "dd/MM/yyyy", "MM/dd/yyyy",
    		"yyyy-MM-dd", "dd-MM-yyyy", "MM-dd-yyyy",
    		"yyyy.MM.dd", "dd.MM.yyyy", "MM.dd.yyyy"
    		);
    private static final byte[] SALT = new byte[]{
            (byte) 0xa2, (byte) 0x9b, (byte) 0xc5, (byte) 0xdf,
            (byte) 0x1e, (byte) 0x8f, (byte) 0x3d, (byte) 0x00
    };
    private static final int ITERATION_COUNT = 1000;
    private static final DateTimeFormatter TIMESTAMP_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

	/**
     * Checks if an object is empty.
     * Supports: String, Collection, Map, and Arrays.
     * 
     * @param value the object to check
     * @return true if the object is empty, false otherwise
     */
	
    public static boolean isEmpty(Object value) {
        if (value == null) return true;
        if (value instanceof String str) return StringUtils.isBlank(str);
        if (value instanceof Collection<?> col) return col.isEmpty();
        if (value instanceof Map<?, ?> map) return map.isEmpty();
        if (value.getClass().isArray()) return Array.getLength(value) == 0;
        return false;
    }
    
    // Capitalizes the first letter of a string
    public static String capitalize(@NonNull String str) {
        return StringUtils.capitalize(str);
    }

    // Reverses the given string
    public static String reverse(@NonNull String str) {
        return StringUtils.reverse(str);
    }

    // Joins an array of strings using the specified delimiter
    public static String join(String[] elements, @NonNull String delimiter) {
        return StringUtils.join(elements, delimiter);
    }

    // Removes all whitespace from a string
    public static String removeWhitespace(@NonNull String str) {
        return StringUtils.deleteWhitespace(str);
    }

    // Checks if a string contains only letters and spaces
    public static boolean isAlpha(@NonNull String str) {
        return str.matches("[A-Za-z ]+");
    }

    // Checks if a string contains only numeric characters
    public static boolean isNumeric(@NonNull String str) {
        return StringUtils.isNumeric(str);
    }

    // Abbreviates a string to the specified max width
    public static String abbreviate(String str, int maxWidth) {
        return StringUtils.abbreviate(str, maxWidth);
    }//no
	
    /**
     * Splits the given input string using the specified delimiter.
     * Uses Apache Commons Lang's StringUtils.splitByWholeSeparator method,
     * which treats the delimiter as a whole string rather than a regex.
     *
     * @param stringInput The input string to be split. Must not be null.
     * @param delimiter   The delimiter to split the string by. Must not be null.
     * @return An array of substrings obtained after splitting.
     *         Returns an empty array if the input is empty.
     */
    public static String[] splitStringInput(@NonNull String stringInput, @NonNull String delimiter) {
        return StringUtils.splitByWholeSeparator(stringInput, delimiter);
    }//no
    
    // Removes all non-alphanumeric characters from a string
    public static String removeNonAlphanumeric(@NonNull String str) {
        return str.replaceAll("[^a-zA-Z0-9]", "");
    }//no
    
    // Removes all occurrences of a specific substring from the input string
    public static String removeSubstring(@NonNull String str, @NonNull String remove) {
        return StringUtils.remove(str, remove);
    }//no
    
    // Converts a CamelCase string to snake_case
    public static String camelToSnakeCase(@NonNull String str) {
        return str.replaceAll("([a-z])([A-Z])", "$1_$2").toUpperCase();
    }
    
    /**
     * Converts an uppercase or snake_case string to title case.
     *
     * @param str The input string to convert.
     * @return The converted title-case string.
     */
    public static String uppercaseToTitleCase(String str) {
        if (isEmpty(str)) return str;
        str = str.toLowerCase().replace("_", " ");
        StringBuilder titleCase = new StringBuilder(str.length());
        boolean capitalizeNext = true;

        for (char c : str.toCharArray()) {
            if (Character.isWhitespace(c)) {
                capitalizeNext = true;
            } else if (capitalizeNext) {
                c = Character.toUpperCase(c);
                capitalizeNext = false;
            }
            titleCase.append(c);
        }
        return titleCase.toString();
    }
    
	
	/**
     * Converts a string into an integer, ensuring proper validation.
     */
	public static int convertStringToInt(@NonNull String str) {
        str = str.trim();
        if (isEmpty(str)) {
            throw new IllegalArgumentException("Input string must not be empty or contain only whitespace.");
        }
        try {
            return Integer.parseInt(str);
        } catch (NumberFormatException e) {
            throw new NumberFormatException("Invalid integer format: \"" + str + "\". Please provide a valid numeric string.");
        }
    }
	
	
	/*
     * Generates a random numeric string of the specified length.
     * @param countStr the desired length of the random number (as a string, must not be null)
     * @return a random numeric string of the given length
     * @throws IllegalArgumentException if count is not a positive number
     * @throws NumberFormatException if countStr is not a valid integer
     */
	public static String generateRandomNumber(@NonNull String countStr) {		
		int count = convertStringToInt(countStr);
		if (count <= 0) throw new IllegalArgumentException("Count must be greater than 0");
		final String DIGITS = "0123456789";
        StringBuilder randomNumber = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
        	randomNumber.append(DIGITS.charAt(ThreadLocalRandom.current().nextInt(DIGITS.length())));
        }
        return randomNumber.toString();
    }
	
	
	/**
     * Converts a file to a Base64-encoded string.
     *
     * @param file object to encode
     * @return the Base64 representation of the file
     * @throws IOException if file reading fails
     */
    public static String convertToBase64(MultipartFile file) {
    	try {
    		byte[] fileBytes = file.getBytes();
    		return Base64.getEncoder().encodeToString(fileBytes);
    	} catch (Exception e) {
    		throw new GlobalException(e.getMessage());
		}
    }

    
    /**
     * Encodes a byte array into a Base64 string.
     *
     * @param data the byte array to encode
     * @return the Base64-encoded string
     */
    public static String encodeBase64(byte[] data) {
        if (isEmpty(data)) {
            throw new IllegalArgumentException("Data cannot be null or empty");
        }
        return Base64.getEncoder().encodeToString(data);
    }

    
    
    /**
     * Decodes a Base64 string into a byte array.
     *
     * @param base64String the Base64-encoded string.
     * @return the decoded byte array.
     */
    public static byte[] decodeBase64(@NonNull String base64String) {
        if (isEmpty(base64String)) throw new IllegalArgumentException("Base64 string cannot be null or empty");
        return Base64.getDecoder().decode(base64String);
    }
    
    public static boolean isValidDateFormat(String dateStr) {
        if (isEmpty(dateStr)) {
            return false;
        }
        for (String format : SUPPORTED_FORMATS) {
            try {
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern(format);
                LocalDate.parse(dateStr, formatter);
                return true; 
            } catch (DateTimeParseException ignored) {
            }
        }
        return false;
    }

    /**
     * Converts a given date string from various formats to SQL date format (yyyy-MM-dd).
     *
     * @param request HttpServletRequest to fetch user settings
     * @param date    The input date string in any of the supported formats
     * @return Formatted date string in 'yyyy-MM-dd' (MySQL date format)
     * @throws IllegalArgumentException if the date format is invalid
     */
    @SuppressWarnings("unchecked")
	public static <T> T convertDateToSQLDateFormat(Object date, String userDateFormat, Class<T> returnType) {
        if (isEmpty(date)) throw new IllegalArgumentException("Date input cannot be null or empty");
        if (!SUPPORTED_FORMATS.contains(userDateFormat)) 
            throw new IllegalArgumentException("Unsupported date format: " + userDateFormat);

        try {
            SimpleDateFormat inputFormatter = new SimpleDateFormat(userDateFormat, Locale.ENGLISH);
            inputFormatter.setTimeZone(TimeZone.getTimeZone("UTC")); // Force UTC parsing
            
            SimpleDateFormat sqlFormatter = new SimpleDateFormat(SQL_DATE_FORMAT, Locale.ENGLISH);
            sqlFormatter.setTimeZone(TimeZone.getTimeZone("UTC")); // Ensure output is UTC

            Date parsedDate;

            if (date instanceof String dateString) { // Pattern Matching for instanceof
                parsedDate = inputFormatter.parse(dateString);
            } else if (date instanceof Date dateObj) { // Pattern Matching for instanceof
                parsedDate = dateObj;
            } else {
                throw new IllegalArgumentException("Unsupported date input type: " + date.getClass().getName());
            }

            if (returnType == String.class) {
                return (T) sqlFormatter.format(parsedDate);
            } else if (returnType == java.sql.Date.class) {
                return (T) new java.sql.Date(parsedDate.getTime());
            } else if (returnType == java.util.Date.class) {
                return returnType.cast(parsedDate);
            } else {
                throw new IllegalArgumentException("Unsupported return type: " + returnType.getName());
            }
        } catch (ParseException e) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Error while converting date to SQL format: " + e.getMessage());
        }
    }
    
    public static <T> T convertDateToUserFormat(Object dateObj, String userDateFormat, Class<T> returnType) {
        if (isEmpty(dateObj)) throw new IllegalArgumentException("Date cannot be null or empty");
        if (!SUPPORTED_FORMATS.contains(userDateFormat)) 
            throw new GlobalException(ResponseMessage.INVALID_DATE, "Unsupported date format: " + userDateFormat);

        try {
            Date parsedDate;

            // Convert input to Date object if it's a String
            if (dateObj instanceof String dateString) { // Pattern Matching for instanceof
                SimpleDateFormat sqlFormatter = new SimpleDateFormat(SQL_DATE_FORMAT, Locale.ENGLISH);
                parsedDate = sqlFormatter.parse(dateString);
            } 
            // Use the Date object directly
            else if (dateObj instanceof Date dateInstance) { // Pattern Matching for instanceof
                parsedDate = dateInstance;
            }
            else if (dateObj instanceof LocalDateTime localDateTime) { // <-- ADD THIS!
                parsedDate = Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
            }
            else {
                throw new GlobalException(ResponseMessage.INVALID_DATE, "Unsupported date type: " + dateObj.getClass().getName());
            }

            // Format date according to user preference
            SimpleDateFormat userFormatter = new SimpleDateFormat(userDateFormat, Locale.ENGLISH);
            String formattedDateStr = userFormatter.format(parsedDate);

            // Return based on the required return type
            if (returnType == String.class) {
                return returnType.cast(formattedDateStr);
            } else if (returnType == java.sql.Date.class) {
                return returnType.cast(new java.sql.Date(parsedDate.getTime()));
            } else if (returnType == java.util.Date.class) {
                return returnType.cast(parsedDate);
            } else {
                throw new GlobalException(ResponseMessage.INVALID_DATE, "Unsupported return type: " + returnType.getName());
            }
        } catch (ParseException e) {
            throw new GlobalException(ResponseMessage.INVALID_DATE, "Error while converting date to user format: " + e.getMessage());
        }
    }
    
    /**
     * Gets the current timestamp formatted as "yyyy-MM-dd HH:mm:ss".
     *
     * @return The formatted current timestamp.
     */
    public static String getCurrentTimestamp() {
        return LocalDateTime.now().format(TIMESTAMP_FORMATTER);
    }
    
    /**
     * Converts a LocalDateTime to a Date object.
     * 
     * @param localDateTime The LocalDateTime instance to convert. Must not be null.
     * @return A corresponding Date object.
     */
    public static Date localDateTimeToDate(@NonNull LocalDateTime localDateTime) {
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());
    }
    
    /**
     * Converts Date to LocalDateTime.
     * 
     * @param date Date object
     * @return LocalDateTime corresponding to the Date
     */
    public static LocalDateTime dateToLocalDateTime(@NonNull Date date) {
        return LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
    }

    
    /**
     * Gets the current system date as a Date object.
     * 
     * @return The current date.
     */
    public static Date getCurrentDate() {
        return new Date();
    }

    
    /**
     * Gets the current system date as a LocalDate object.
     * 
     * @return The current LocalDate.
     */
    public static LocalDate getCurrentLocalDate() {
        return LocalDate.now();
    }

    
    /**
     * Gets the current system date and time as a LocalDateTime object.
     * 
     * @return The current LocalDateTime.
     */
    public static LocalDateTime getCurrentLocalDateTime() {
        return LocalDateTime.now();
    }
    
    public static long currentTimeNow() {
		return System.currentTimeMillis()/1000;
	}
    
    public static String convertToDateFormat(Long timestampInSeconds) {
        long timestampInMillis = timestampInSeconds * 1000;
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy");
        return sdf.format(new Date(timestampInMillis));
    }
    
    public static Timestamp getSQLTimestamp() {
        ZonedDateTime zonedDateTime = ZonedDateTime.now(ZoneId.of("Asia/Kolkata"));
        LocalDateTime localDateTime = zonedDateTime.toLocalDateTime();
        return Timestamp.valueOf(localDateTime);
    }
    
    public static Timestamp convertTimeBasedOnZone(String dateTimeStr) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss[.S]");
        LocalDateTime localDateTime = LocalDateTime.parse(dateTimeStr, formatter);
        return Timestamp.valueOf(localDateTime);
    }

    public static ZoneId getUserZoneId() {
        return ZoneId.of("Asia/Kolkata");
    }

    public static LocalDateTime getCurrentTimeInUserZone() {
        return ZonedDateTime.now(getUserZoneId()).toLocalDateTime();
    }
    
    public static String getUserTimeZone(String timeZone) {
    	
    	 if (timeZone == null || timeZone.isEmpty()) {
             throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Time zone cannot be null or empty.");
         }
    	SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd & HH:mm");
    	sdf.setTimeZone(TimeZone.getTimeZone(Utils.isEmpty(timeZone) ? "Asia/Calcutta":timeZone));
        String formattedDate = sdf.format(new Date());
        return formattedDate;
    }
    
    public static String convertIstToUserTimezone(Timestamp timestamp, String userTimezone) {
        if (timestamp == null) {
            return null;
        }
        if (Utils.isEmpty(userTimezone)) {
            userTimezone = "Asia/Kolkata";
        }
 
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
 
        // If user timezone is IST, no conversion needed - timestamp is already in IST
        if ("Asia/Kolkata".equals(userTimezone) || "Asia/Calcutta".equals(userTimezone)) {
            return timestamp.toLocalDateTime().format(formatter);
        }
 
        // User timezone is different from IST - convert from IST to user timezone
        ZoneId istZone = ZoneId.of("Asia/Kolkata");
        ZoneId targetZone = ZoneId.of(userTimezone);
 
        LocalDateTime localDateTime = timestamp.toLocalDateTime();
        ZonedDateTime istZonedDateTime = localDateTime.atZone(istZone);
        ZonedDateTime targetZonedDateTime = istZonedDateTime.withZoneSameInstant(targetZone);
 
        return targetZonedDateTime.format(formatter);
    }
    
    /**
     * Generates the Cipher instance based on mode and the provided key.
     *
     * @param charKey The character key for encryption or decryption.
     * @param mode    The cipher mode (Cipher.ENCRYPT_MODE or Cipher.DECRYPT_MODE).
     * @return The initialized Cipher instance.
     * @throws Exception If an error occurs during cipher initialization.
     */
    private static Cipher getCipher(char charKey, int mode) {
        byte[] salt = SALT.clone();
        salt[7] = (byte) charKey;
        KeySpec keySpec = new PBEKeySpec(null, salt, ITERATION_COUNT);
        AlgorithmParameterSpec paramSpec = new PBEParameterSpec(salt, ITERATION_COUNT);
        try {
        	SecretKey key = SecretKeyFactory.getInstance("PBEWithMD5AndDES").generateSecret(keySpec);
            Cipher cipher = Cipher.getInstance(key.getAlgorithm());
            cipher.init(mode, key, paramSpec);
            return cipher;
        } catch (Exception e) {
        	throw new GlobalException(e.getMessage());
		}
    }

    
    /**
     * Encrypts the given value using a character-based key.
     *
     * @param valueToEncrypt The value to encrypt.
     * @param charKey        The character key for encryption.
     * @return The encrypted value in Base64 encoding.
     * @throws Exception If an error occurs during encryption.
     */
    public static String encrypt(@NonNull String valueToEncrypt, char charKey) {
        Cipher cipher = getCipher(charKey, Cipher.ENCRYPT_MODE);
        try {
            byte[] encryptedBytes = cipher.doFinal(valueToEncrypt.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(encryptedBytes);
        } catch (Exception e) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Failed to encrypt data");
        }
    }

    
    /**
     * Decrypts the given encrypted value using a character-based key.
     *
     * @param encryptedValue The encrypted value in Base64 encoding.
     * @param charKey        The character key for decryption.
     * @return The original decrypted value.
     * @throws Exception If an error occurs during decryption.
     */
    public static String decrypt(@NonNull String encryptedValue, char charKey) {
        Cipher cipher = getCipher(charKey, Cipher.DECRYPT_MODE);
        byte[] decodedBytes = Base64.getUrlDecoder().decode(encryptedValue);
        try {
            byte[] decryptedBytes = cipher.doFinal(decodedBytes);
            return new String(decryptedBytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Failed to decrypt data");
        }
    }

	
    
    /**
     * Generates a salt from the session ID of the request.
     *
     * @param request The HTTP servlet request.
     * @return A byte array representing the generated salt.
     */
    private static byte[] generateSalt(HttpServletRequest request) {
        char[] sessionId = request.getSession().getId().toCharArray();
        byte[] salt = new byte[8];
        for (int i = 0; i < 8; i++) {
            salt[i] = (byte) sessionId[i];
        }
        return salt;
    }

    
    /**
     * Generates a Cipher instance based on mode and session-based salt.
     *
     * @param request The HTTP servlet request for session-based salt generation.
     * @param mode    The cipher mode (Cipher.ENCRYPT_MODE or Cipher.DECRYPT_MODE).
     * @return The initialized Cipher instance.
     * @throws Exception If an error occurs during cipher initialization.
     */
    private static Cipher getSessionBasedCipher(HttpServletRequest request, int mode) {
        byte[] salt = generateSalt(request);
        KeySpec keySpec = new PBEKeySpec(null, salt, ITERATION_COUNT);
        AlgorithmParameterSpec paramSpec = new PBEParameterSpec(salt, ITERATION_COUNT);
        try {
            SecretKey key = SecretKeyFactory.getInstance("PBEWithMD5AndDES").generateSecret(keySpec);
            Cipher cipher = Cipher.getInstance(key.getAlgorithm());
            cipher.init(mode, key, paramSpec);
            return cipher;
        } catch (Exception e) {
        	throw new GlobalException(e.getMessage());
		}
    }

    
    /**
     * Encrypts a value using session-based salt derived from the request.
     *
     * @param request    The HTTP servlet request for session-based salt generation.
     * @param valueToEnc The value to encrypt.
     * @return The encrypted value in Base64 encoding.
     * @throws Exception If an error occurs during encryption.
     */
    public static String eeEncrypt(HttpServletRequest request, @NonNull String valueToEnc) {
        try {
            Cipher cipher = getSessionBasedCipher(request, Cipher.ENCRYPT_MODE);
            byte[] encryptedBytes = cipher.doFinal(valueToEnc.getBytes(StandardCharsets.UTF_8));
            return Base64.getUrlEncoder().encodeToString(encryptedBytes);
        } catch (Exception e) {
        	throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Failed to encrypt data");
		}
    }

    
    /**
     * Decrypts an encrypted value using session-based salt derived from the request.
     *
     * @param request         The HTTP servlet request for session-based salt generation.
     * @param encryptedValue  The encrypted value in Base64 encoding.
     * @return The original decrypted value, or null if decryption fails.
     */
    public static String eeDecrypt(HttpServletRequest request, @NonNull String encryptedValue) {
        try {
            Cipher cipher = getSessionBasedCipher(request, Cipher.DECRYPT_MODE);
            byte[] decodedBytes = Base64.getUrlDecoder().decode(encryptedValue);
            byte[] decryptedBytes = cipher.doFinal(decodedBytes);
            return new String(decryptedBytes, StandardCharsets.UTF_8);
        } catch (Exception e) {
        	throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Failed to decrypt data");
        }
    }
    
    public static String removeSpecialCharactersFromPhoneNumber(String mobileNumber ,String countryIsoCode) {
    	try {
    	    if (isEmpty(mobileNumber)) {
    	        throw new IllegalArgumentException("Mobile number cannot be null or empty");
    	    }

    	    // Remove any leading "+" if present
    	    mobileNumber = mobileNumber.replace("+", "").trim();

    	    // Ensure countryCode is valid
    	    if (isEmpty(countryIsoCode)) {
    	        throw new IllegalArgumentException("Country code cannot be null or empty");
    	    }

    	    // Parse the phone number using the provided country code
    	    PhoneNumberUtil phoneNumberUtil = PhoneNumberUtil.getInstance();
    	    PhoneNumber phoneNumber = phoneNumberUtil.parse(mobileNumber, countryIsoCode);

    	    // Convert to international format
    	    String formattedNumber = phoneNumberUtil.format(phoneNumber, PhoneNumberUtil.PhoneNumberFormat.E164);

    	    // Remove all non-numeric characters
    	    return formattedNumber.replaceAll("\\D", "");

    	} catch (NumberParseException e) {
    	    e.printStackTrace();
    	    throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Invalid mobile number: " + e.getMessage()); // Provide detailed error
    	}
    }
    
    public static String encrypt(String data) throws Exception {
	    Key key = generateKey();
	    Cipher cipher = Cipher.getInstance(ALGO);
	    cipher.init(Cipher.ENCRYPT_MODE, key);
	    byte[] encVal = cipher.doFinal(data.getBytes());
	    return Base64.getEncoder().encodeToString(encVal);
	}
    
//    public static String encrypt(String input) {
//        return Base64.getUrlEncoder().encodeToString(input.getBytes(StandardCharsets.UTF_8));
//    }


	public static String decrypt(String encryptedData) throws Exception {
	    Key key = generateKey();
	    Cipher cipher = Cipher.getInstance(ALGO);
	    cipher.init(Cipher.DECRYPT_MODE, key);
	    byte[] decordedValue = Base64.getDecoder().decode(encryptedData);
	    byte[] decValue = cipher.doFinal(decordedValue);
	    return new String(decValue);
	}
//    public static String decrypt(String encodedInput) {
//        byte[] decodedBytes = Base64.getUrlDecoder().decode(encodedInput);
//        return new String(decodedBytes, StandardCharsets.UTF_8);
//    }


	private static Key generateKey() throws Exception 
	{
		Key key = new SecretKeySpec(keyValue, ALGO);
		return key;
	}
	
    public static String calculateAge(LocalDate birthDate) {
        LocalDate currentDate = LocalDate.now();
        Period period = Period.between(birthDate, currentDate);
        int years = period.getYears();
        int months = period.getMonths();
        int days = period.getDays();

        if (years > 0) {
            return years + (years == 1 ? " Year" : " Years");
        } else if (months > 0) {
            return months + (months == 1 ? " Month" : " Months");
        } else {
            return days + (days == 1 ? " Day" : " Days");
        }
    }
    
    public static String getFormatedPhoneNumber(String phone, String countryCode) {
    	try {
    		if (phone == null || phone.trim().isEmpty()) return "";
    		
    		
    		PhoneNumber pn;
			pn = PhoneNumberUtil.getInstance().parse("+" + phone, countryCode);
			return PhoneNumberUtil.getInstance().format(pn, PhoneNumberUtil.PhoneNumberFormat.INTERNATIONAL);
		} catch (NumberParseException e) {
			e.printStackTrace();
		}
		return null;
    }
    
    public static Map<String, String> getPhoneNumberDetails(String phone, String countryCode) {
        try {
            phone = phone.replace("+", "");
            PhoneNumber phoneNumber = PhoneNumberUtil.getInstance().parse("+" + phone, countryCode);
            String updatedCountryCode = Integer.toString(phoneNumber.getCountryCode());
            String nationalNumber = PhoneNumberUtil.getInstance().isValidNumber(phoneNumber)
                    ? Long.toString(phoneNumber.getNationalNumber()) 
                    : phone;
            return Map.of("nationalNumber", nationalNumber, "countryCode", updatedCountryCode);
        } catch (NumberParseException e) {
            System.err.println("Error parsing phone number: " + e.getMessage());
            return Map.of();
        }
    }
    
    /**
     * Validates a phone number based on the provided country code.
     * For India (Country Code: 91), additional validation ensures the number:
     * - Contains exactly 10 digits.
     * - Starts with 6, 7, 8, or 9.
     *
     * @param phoneNumber The phone number to validate, which may include the country code.
     * @param countryCode The ISO 3166-1 alpha-2 country code (e.g., "IN" for India, "US" for the United States).
     * @return {@code true} if the phone number is valid for the given country; otherwise, {@code false}.
     */
    public static String validPhoneNumber(String phoneNumber, String countryCode) {
        try {
            if (!phoneNumber.startsWith("+")) {
                int countryCallingCode = PhoneNumberUtil.getInstance().getCountryCodeForRegion(countryCode);
                phoneNumber = "+" + countryCallingCode + phoneNumber;
            }
            PhoneNumberUtil phoneUtil = PhoneNumberUtil.getInstance();
            PhoneNumber parsedNumber = phoneUtil.parse(phoneNumber, countryCode);

            if (!PhoneNumberUtil.getInstance().isValidNumberForRegion(parsedNumber, countryCode)) {
                throw new GlobalException(ResponseMessage.INVALID_MOBILE_NUMBER);
            }
            
         // Step 4: Ensure no extra digits (e.g., US numbers must be 10 digits)
            String nationalNumberStr = String.valueOf(parsedNumber.getNationalNumber());
            PhoneNumber exampleNumber = phoneUtil.getExampleNumber(countryCode);
            int expectedLength = String.valueOf(exampleNumber.getNationalNumber()).length();

            if (countryCode.equals("NG")) {
                if (!phoneUtil.isValidNumber(parsedNumber)) {
                    throw new GlobalException(ResponseMessage.INVALID_MOBILE_NUMBER);
                }
            }else {
                if (nationalNumberStr.length() != expectedLength) {
                    throw new GlobalException(ResponseMessage.INVALID_MOBILE_NUMBER);
                }
            }
            
            if (parsedNumber.getCountryCode() == 91) { // India
                String indianNumber = String.valueOf(parsedNumber.getNationalNumber());
                if (!indianNumber.matches("^[6789]\\d{9}$")) {
                    throw new GlobalException(ResponseMessage.INVALID_MOBILE_NUMBER);
                }
            }
            return Integer.toString(parsedNumber.getCountryCode()) + Long.toString(parsedNumber.getNationalNumber());
        } catch (NumberParseException e) {
            throw new GlobalException(ResponseMessage.INVALID_MOBILE_NUMBER);
        }
    }
    
    public static <T> ResponseEntity<Map<String, Object>> buildPaginatedResponse(String contentText, Page<T> pageData) {
    	Map<String, Object> response = new HashMap<>();
        response.put(contentText, pageData.getContent());
        response.put("pageable", pageData.getPageable());
        response.put("last", pageData.isLast());
        response.put("totalElements", pageData.getTotalElements());
        response.put("totalPages", pageData.getTotalPages());
        response.put("numberOfElements", pageData.getNumberOfElements());
        response.put("size", pageData.getSize());
        response.put("number", pageData.getNumber());
        response.put("sort", pageData.getSort());
        response.put("first", pageData.isFirst());
        response.put("empty", pageData.isEmpty());
        return ResponseEntity.ok(response);
    }
    
    public static void validateFirstName(String firstName) {
        // Validate First Name (Only Alphabets, Space, Dot, Hyphen)
        Optional.ofNullable(firstName)
                .filter(name -> name.matches("^[A-Za-z .-]+$"))
                .orElseThrow(() -> new GlobalException(ResponseMessage.INVALID_FIRSTNAME));
    }
    
    public static void validateLastName(String lastName) {
        // Validate Last Name (Only Alphabets, Space, Dot, Hyphen)
        Optional.ofNullable(lastName)
        		.filter(name -> name.matches("^[A-Za-z .-]+$"))
                .orElseThrow(() -> new GlobalException(ResponseMessage.INVALID_LASTNAME));
    }
    
    public static void validateGender(String gender) {
        // Validate Gender (Only "M", "F", "O")
        if (!Set.of("M", "F", "O").contains(gender.toUpperCase())) {
            throw new GlobalException(ResponseMessage.INVALID_GENDER);
        }
    }
    
    public static void validateEmail(String email) {
    	Pattern emailPattern = Pattern.compile(EMAIL_REGEX);
        if(!emailPattern.matcher(email).matches()) {
            throw new GlobalException(ResponseMessage.INVALID_EMAIL_ID);
        }
    }
    
    public static void validateRole(String role) {
        if (!Set.of(AppConstants.USER_ROLE, AppConstants.DOCTOR_ROLE, AppConstants.ADMIN_ROLE, AppConstants.FRONT_OFFICE_ROLE, AppConstants.LAB_ROLE, AppConstants.PHARMACY_ROLE).contains(role)) {
            throw new GlobalException(ResponseMessage.INVALID_ROLE);
        }
    }
    
    public static void validateBirthdate(String birthdate, String userDateFormat) {
        try {
            // Parse the birthdate using the provided format
           
            if(!Utils.isEmpty(userDateFormat)) {
            	validateDateComponents(birthdate, userDateFormat);
            } else {
            	userDateFormat = "MM/dd/yyyy";
            }
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(userDateFormat);
            LocalDate parsedDate = LocalDate.parse(birthdate, formatter);

            // Ensure birthdate is not a future date
            if (parsedDate.isAfter(LocalDate.now())) {
                throw new GlobalException(ResponseMessage.INVALID_DATE, "Birthdate cannot be a future date.");
            }
        } catch (DateTimeParseException e) {
            throw new GlobalException(ResponseMessage.INVALID_DATE, "Invalid birthdate format. Expected format: " + userDateFormat);
        }
    }

    /**
     * Validates individual date components based on the given format and provides detailed error messages.
     */
    private static void validateDateComponents(String date, String format) {
    	String separator;
        if (format.contains("/")) {
            separator = "/";
        } else if (format.contains("-")) {
            separator = "-";
        } else if (format.contains(".")) {
            separator = "\\.";
        } else {
            throw new GlobalException(ResponseMessage.INVALID_DATE, "Unsupported date separator in format: " + format);
        }

        String[] parts = date.split(separator);
        if (parts.length != 3) {
            throw new GlobalException(ResponseMessage.INVALID_DATE, "Invalid date format: " + date + ". Expected format: " + format);
        }
        try {
            int part1 = Integer.parseInt(parts[0]);
            int part2 = Integer.parseInt(parts[1]);
            int part3 = Integer.parseInt(parts[2]);

            int year, month, day;

            switch (format) {
                case "yyyy/MM/dd", "yyyy-MM-dd", "yyyy.MM.dd":
                    year = part1;
                    month = part2;
                    day = part3;
                    break;
                case "dd/MM/yyyy", "dd-MM-yyyy", "dd.MM.yyyy":
                    day = part1;
                    month = part2;
                    year = part3;
                    break;
                case "MM/dd/yyyy", "MM-dd-yyyy", "MM.dd.yyyy":
                    month = part1;
                    day = part2;
                    year = part3;
                    break;
                default:
                    throw new GlobalException(ResponseMessage.INVALID_DATE, "Unsupported format: " + format);
            }
            if (month < 1 || month > 12) {
                throw new GlobalException(ResponseMessage.INVALID_DATE, "Invalid month: " + month + " in date " + date + ". It must be between 01 and 12. Expected format: " + format);
            }
            if (year < 1000 || year > 9999) {
                throw new GlobalException(ResponseMessage.INVALID_DATE, "Invalid year: " + year + " in date " + date + ". It must be a four-digit year (1000-9999). Expected format: " + format);
            }
            // Ensure the day is valid for the given month and year
            YearMonth yearMonth = YearMonth.of(year, month);
            if (day < 1 || day > yearMonth.lengthOfMonth()) {
                throw new GlobalException(ResponseMessage.INVALID_DATE, "Invalid day: " + day + " in date " + date + ". It must be between 01 and " + yearMonth.lengthOfMonth() + " for month: " + month + ". Expected format: " + format);
            }
        } catch (NumberFormatException e) {
            throw new GlobalException(ResponseMessage.INVALID_DATE, "Invalid numeric values in date: " + date + ". Expected format: " + format);
        }
    }
    
    public static String encodeImageToBase64(String imagePath) throws IOException {
        Resource resource = new ClassPathResource("static/" + imagePath);
        byte[] imageBytes = Files.readAllBytes(resource.getFile().toPath());
        return Base64.getEncoder().encodeToString(imageBytes);
    }
    
    public static String formatPartyId(String partyId) {
        return (!Utils.isEmpty(partyId) && partyId.length() > 4) ? partyId.substring(0, 4) + "-" + partyId.substring(4) : partyId;
    }

	public static String formatSubscriptionPlan(String dbPlan) {
	    return Optional.ofNullable(PLAN_MAPPING.get(dbPlan))
	        .orElseThrow(() -> new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Invalid plan: " + dbPlan));
	}

	public static String formatPlanDisplayLabel(String plan) {
	    if (isEmpty(plan)) return plan;
	    return PLAN_DISPLAY_LABELS.getOrDefault(plan, uppercaseToTitleCase(plan));
	}

	public static String formatAccountStatusLabel(String status) {
	    if (isEmpty(status)) return status;
	    return ACCOUNT_STATUS_LABELS.getOrDefault(status, status.startsWith("PARTY_") ? uppercaseToTitleCase(status.substring(6)) : uppercaseToTitleCase(status));
	}

	public static String formatSubscriptionStatusLabel(String status) {
	    if (isEmpty(status)) return status;
	    return SUBSCRIPTION_STATUS_LABELS.getOrDefault(status, uppercaseToTitleCase(status));
	}

	public static String isValidateRole(String role) {
	    if (Utils.isEmpty(role) && !VALID_ROLES.contains(role))
	        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Invalid role: " + role);
	    return role;
	}
	
	public static Map<String, Date> getDateRange(String filter, String fromDateStr, String toDateStr) {
	    Map<String, Date> dateRange = new HashMap<>();
	    LocalDate today = LocalDate.now();
	    ZoneId zone = ZoneId.systemDefault();

	    Date startDate = null;
	    Date endDate = null;

	    if (filter != null) {
	        switch (filter.toUpperCase()) {
	            case "TODAY":
	                startDate = Date.from(today.atStartOfDay(zone).toInstant());
	                endDate = Date.from(today.plusDays(1).atStartOfDay(zone).toInstant());
	                break;

	            case "YESTERDAY":
	                startDate = Date.from(today.minusDays(1).atStartOfDay(zone).toInstant());
	                endDate = Date.from(today.atStartOfDay(zone).toInstant());
	                break;

	            case "THIS_WEEK":
	                startDate = Date.from(today.with(DayOfWeek.MONDAY).atStartOfDay(zone).toInstant());
	                endDate = Date.from(today.with(DayOfWeek.SUNDAY).atStartOfDay(zone).toInstant());
	                break;

	            case "THIS_MONTH":
	                startDate = Date.from(LocalDate.now().withDayOfMonth(1).atStartOfDay(zone).toInstant());
	                endDate = Date.from(LocalDate.now().withDayOfMonth(LocalDate.now().lengthOfMonth()).atTime(LocalTime.MAX).atZone(zone).toInstant());

	                break;
	                
	            case "PAST_WEEK":
	                startDate = Date.from(today.minusWeeks(1).with(DayOfWeek.MONDAY).atStartOfDay(zone).toInstant());
	                endDate = Date.from(today.with(DayOfWeek.MONDAY).atStartOfDay(zone).toInstant());
	                break;
	            
	            case "PAST_MONTH":
					/*
					 * LocalDate firstDayOfThisMonth = today.withDayOfMonth(1); LocalDate
					 * firstDayOfLastMonth = firstDayOfThisMonth.minusMonths(1); startDate =
					 * Date.from(firstDayOfLastMonth.atStartOfDay(zone).toInstant()); endDate =
					 * Date.from(firstDayOfThisMonth.atStartOfDay(zone).toInstant());
					 */
	                
	                startDate = Date.from(LocalDate.now().withDayOfMonth(1).minusMonths(1).atStartOfDay(zone).toInstant());
	                endDate = Date.from(LocalDate.now().withDayOfMonth(1).atStartOfDay(zone).toInstant());

	                break;

	            case "CUSTOM":
	            	  if (!Utils.isEmpty(fromDateStr) && !Utils.isEmpty(toDateStr)) {
	            		  startDate = parseDate(fromDateStr);
	            		 // endDate = parseDate(toDateStr);
	            		  Date rawEnd = parseDate(toDateStr);
	            		  LocalDateTime endOfDay = rawEnd.toInstant().atZone(zone).toLocalDate().atTime(23, 59, 59);
	            	      endDate = Date.from(endOfDay.atZone(zone).toInstant());
	            	  }
	                break;
	                
	            case "MORE_THAN_ONE_YEAR":
	            	
	                startDate = Date.from(today.minusYears(100).atStartOfDay(zone).toInstant());
	                endDate = Date.from(today.minusYears(1).atStartOfDay(zone).toInstant());
	                
	                break;

	            default:
	                break;
	        }
	    }

	    dateRange.put("startDate", startDate);
	    dateRange.put("endDate", endDate);
	    return dateRange;
	}
	
	public static Map<String, Date> buildDateRange(String filter, String fromDateStr, String toDateStr) {
        Map<String, Date> dateRange = new HashMap<>();
        if (filter == null || filter.isBlank()) return dateRange;

        LocalDate today = LocalDate.now();
        ZoneId zone = ZoneId.systemDefault();
        Date startDate = null;
        Date endDate = null;

        switch (filter.toUpperCase()) {
            case "TODAY" -> {
                startDate = Date.from(today.atStartOfDay(zone).toInstant());
                endDate = Date.from(today.atTime(LocalTime.MAX).atZone(zone).toInstant());
            }
            case "YESTERDAY" -> {
                LocalDate yesterday = today.minusDays(1);
                startDate = Date.from(yesterday.atStartOfDay(zone).toInstant());
                endDate = Date.from(yesterday.atTime(LocalTime.MAX).atZone(zone).toInstant());
            }
            case "THIS_WEEK" -> {
                LocalDate start = today.with(DayOfWeek.MONDAY);
                LocalDate end = today.with(DayOfWeek.SUNDAY);
                startDate = Date.from(start.atStartOfDay(zone).toInstant());
                endDate = Date.from(end.atTime(LocalTime.MAX).atZone(zone).toInstant());
            }
            case "THIS_MONTH" -> {
                LocalDate start = today.withDayOfMonth(1);
                LocalDate end = today.withDayOfMonth(today.lengthOfMonth());
                startDate = Date.from(start.atStartOfDay(zone).toInstant());
                endDate = Date.from(end.atTime(LocalTime.MAX).atZone(zone).toInstant());
            }
            case "PAST_WEEK" -> {
                LocalDate start = today.minusWeeks(1).with(DayOfWeek.MONDAY);
                LocalDate end = today.with(DayOfWeek.MONDAY).minusDays(1);
                startDate = Date.from(start.atStartOfDay(zone).toInstant());
                endDate = Date.from(end.atTime(LocalTime.MAX).atZone(zone).toInstant());
            }
            case "PAST_MONTH" -> {
                LocalDate start = today.withDayOfMonth(1).minusMonths(1);
                LocalDate end = today.withDayOfMonth(1).minusDays(1);
                startDate = Date.from(start.atStartOfDay(zone).toInstant());
                endDate = Date.from(end.atTime(LocalTime.MAX).atZone(zone).toInstant());
            }
            case "CUSTOM" -> {
                if (!Utils.isEmpty(fromDateStr) && !Utils.isEmpty(toDateStr)) {
                    startDate = parseDate(fromDateStr);
                    Date rawEnd = parseDate(toDateStr);
                    LocalDate endLocalDate = rawEnd.toInstant().atZone(zone).toLocalDate();
                    endDate = Date.from(endLocalDate.atTime(LocalTime.MAX).atZone(zone).toInstant());
                }
            }
            case "MORE_THAN_ONE_YEAR" -> {
                LocalDate start = today.minusYears(100);
                LocalDate end = today.minusYears(1);
                startDate = Date.from(start.atStartOfDay(zone).toInstant());
                endDate = Date.from(end.atTime(LocalTime.MAX).atZone(zone).toInstant());
            }
            default -> {
                return dateRange;
            }
        }

        dateRange.put("startDate", startDate);
        dateRange.put("endDate", endDate);
        return dateRange;
    }
	
	public static Date parseDate(String dateStr) {
	    if (dateStr == null || dateStr.isEmpty()) return null;
	    String normalizedDateStr = dateStr.replace("/", "-");

	    try {
	        // Match the DB format: yyyy-MM-dd HH:mm:ss
	        return new SimpleDateFormat("MM-dd-yyyy").parse(normalizedDateStr);
	    } catch (ParseException e) {
	        e.printStackTrace();
	        return null;
	    }
	}

	public static String generateSHA256(InputStream inputStream) {
		return hashInputStream(inputStream, "SHA-256");
	}

	private static String hashInputStream(InputStream inputStream, String algorithm) {
        try {
            MessageDigest digest = MessageDigest.getInstance(algorithm);
            byte[] buffer = new byte[1024];
            int read;
            while ((read = inputStream.read(buffer)) != -1) {
                digest.update(buffer, 0, read);
            }
            byte[] hashedBytes = digest.digest();
            return convertByteArrayToHexString(hashedBytes);
        } catch (Exception ex) {
        } finally {
            try {
                if (inputStream != null) {
                    inputStream.close();
                }
            } catch (IOException ex) {
                ex.printStackTrace();
            }
        }
		return null;
    }
	
	private static String convertByteArrayToHexString(byte[] arrayBytes) {
        StringBuilder stringBuilder = new StringBuilder();
        for (int i = 0; i < arrayBytes.length; i++) {
        	stringBuilder.append(Integer.toString((arrayBytes[i] & 0xff) + 0x100, 16)
                    .substring(1));
        }
        return stringBuilder.toString();
    }
	
    public static String validateAndTrimLength(String input, int maxLen,String title) {
        if (isEmpty(input)) return "";

        if (input.length() > maxLen) 
            throw new GlobalException(ResponseMessage.INVALID_INPUT, title + " field exceeds the maximum allowed length of " + maxLen + " characters.");

     return input; 
    }
    
    public static void validateLength(String fieldValue, int maxLength, String fieldName) {
        if (fieldValue != null && fieldValue.length() > maxLength) {
            throw new IllegalArgumentException(fieldName + " too long: received '" + fieldValue + "' (" + fieldValue.length() + " characters), max allowed is " + maxLength);
        }
    }

    public static boolean isValidFile(MultipartFile file) {
        return file != null && !file.isEmpty();
    }

	public static String emptyToNull(String input) {
        return (input == null || input.trim().isEmpty()) ? null : input;
    }

    public static String getString(Object obj) {
        return (obj == null || obj.toString().trim().isEmpty()) ? null : obj.toString().trim();
    }
    private static final Pattern SEPARATOR_PATTERN = Pattern.compile("[_\\-\\s]+");

    //using Audits
    public static String formatedPlanName(String input) {
        if (Utils.isEmpty(input) || input.isBlank()) return "";
        return SEPARATOR_PATTERN.splitAsStream(input.strip().toLowerCase())
                .filter(word -> !word.isBlank())
                .map(word -> Character.toUpperCase(word.charAt(0)) + word.substring(1))
                .collect(Collectors.joining(" "));
    }
    
    public static String formatedRoleName(String role) {
        return switch (role) {
            case "HOSPITAL-ADMIN" -> "Admin";
            case "HOSPITAL-OWNER" -> "Owner";
            case "HOSPITAL" -> "Owner";
            case "DOCTOR" -> "Doctor";
            case "HOSPITAL-USER" -> "Standard User";
            case "FRONT-OFFICE-USER" -> "Front-Office User";
            case "LAB-USER" -> "Lab Technician";
            case "PHARMACY-USER" -> "Pharmacist";
            case "PATIENT" -> "Patient";
            default -> role;
        };
    }
    
    public static String formatFullName(String firstName, String lastName, String title) {
        String safeTitle = title != null ? title.trim() : "";
        String safeFirstName = firstName != null ? firstName.trim() : "";
        String safeLastName = lastName != null ? lastName.trim() : "";

        return (!safeTitle.isEmpty() ? safeTitle + ". " : "") + safeFirstName + " " + safeLastName;
    }
    
    
    public static void setNameAndRole(Map<String, String> name, List<String[]> person) {
		for (String[] str : person) {
	    	name.put("name", str[0] + " " + str[1]);
	    	name.put("title", Utils.isEmpty(str[2]) ? "Dr" : str[2]);
	    	name.put("role", str[3]);
		}
    }
    
    public static String validateRange(String value, String fieldName) {
	    double max = fieldName.contains("BP") ? 300.0 : 999.0;
	    double num;
	    if (value == null || value.trim().isEmpty()) {
	        return value;
	    }
	    try {
	        num =Double.parseDouble(value.trim());
	    } catch (NumberFormatException e) {
	        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Invalid " + fieldName + " format: " + value);
	    }
	    if (num < 1 || num > max) {
	        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,
	            "Invalid " + fieldName + " value: must be between 1 and " + max
	        );
	    }
	    return value.trim();
	}
    
    public static String convertArrayToString(List<String> str) {
        return (str != null && !str.isEmpty()) ? String.join(",", str)  : "";
    }
    
    public static List<String> convertStringToArray(String str) {
        return !isEmpty(str) ? Arrays.asList(str.split(",")): new ArrayList<>();
    }
    
    public static String gender(String gender) {
    	
    	if(Utils.isEmpty(gender)) { return null; }
    	
    	switch(gender.toUpperCase()) {
			case "M": return "Male";
			case "F": return "Female";
			case "O": return "Other";
			default:throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Invalid gender value ");
    	}
    }
    
    public static String validateMultiSelectField(int maxLength, List<String> feildValue, String feildName) {
        String value = Utils.convertArrayToString(feildValue);
        if(!Utils.isEmpty(value) && value.length() > maxLength) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, feildName + " selection cannot exceed " + maxLength + " characters. Please reduce selections or shorten entries.");
        }
        return value;
    }
    
    public static String validateMultiSelectField(int maxLength, String feildValue, String feildName) {
		if(!Utils.isEmpty(feildValue) && feildValue.length() > maxLength) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, feildName + " selection cannot exceed " + maxLength + " characters. Please reduce selections or shorten entries.");
		}
		return feildValue;
	}
	
	/**
     * Validates that the given field value does not exceed the specified max length.
     */
    public static void validateFieldLength(String fieldName, int maxLength, String fieldValue) {
        if (!isEmpty(fieldValue) && fieldValue.trim().length() > maxLength) {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, fieldName + " is too long");
        }
    }
    
    public static void validateFieldLength(String fieldName, int maxLength, Integer fieldValue) {
        if(!Utils.isEmpty(fieldValue)) {
			try {
				if(fieldValue.toString().length() > maxLength) {
					throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, fieldName + " is too long");
				}
				Double.parseDouble(fieldValue.toString());
			} catch (NumberFormatException e) {
				throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, fieldName + " value must be a valid number.");
			}
		}
	}

	/**
	 * Validates if a numeric value is within the specified range
	 * @param value The value to validate (as String)
	 * @param minRange Minimum allowed value
	 * @param maxRange Maximum allowed value
	 * @param errorMessage Custom error message to throw if validation fails
	 * @throws GlobalException if value is not within range or not a valid number
	 */
	public static void validateRange(String value, double minRange, double maxRange, String errorMessage) {
		if (isEmpty(value)) return;
		try {
			double numericValue = Double.parseDouble(value);
			if (numericValue < minRange || numericValue > maxRange) {
				throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, errorMessage + " must be between " + minRange + " and " + maxRange + " Current value: " + value);
			}
		} catch (NumberFormatException e) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, errorMessage + " Value must be a valid number.");
		}
	}

	/**
	 * Validates if an integer value is within the specified range
	 * @param value The value to validate (as String)
	 * @param minRange Minimum allowed value
	 * @param maxRange Maximum allowed value
	 * @param errorMessage Custom error message to throw if validation fails
	 * @throws GlobalException if value is not within range or not a valid number
	 */
	public static void validateIntegerRange(String value, int minRange, int maxRange, String errorMessage) {
		if (isEmpty(value)) return;
		try {
			int numericValue = Integer.parseInt(value);
			if (numericValue < minRange || numericValue > maxRange) {
				throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, errorMessage + " must be between " + minRange + " and " + maxRange + " Current value: " + value);
			}
		} catch (NumberFormatException e) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, errorMessage + " Value must be a valid number.");
		}
	}

	/**
	 * Validates if a numeric value is within the specified range and follows the specified interval
	 * @param value The value to validate (as String)
	 * @param minRange Minimum allowed value
	 * @param maxRange Maximum allowed value
	 * @param interval The interval step (e.g., 0.25 means values must be multiples of 0.25)
	 * @param errorMessage Custom error message to throw if validation fails
	 * @throws GlobalException if value is not within range, not a valid number, or doesn't follow interval
	 */
	public static void validateRangeWithInterval(String value, double minRange, double maxRange, double interval, String errorMessage) {
		if (isEmpty(value)) return;
		try {
			double numericValue = Double.parseDouble(value);

			// Check if value is within range
			if (numericValue < minRange || numericValue > maxRange) {
				throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,
					errorMessage + " must be between " + minRange + " and " + maxRange + ". Current value: " + value);
			}

			// Check if value follows the specified interval
			// Calculate how many intervals the value is from the minimum
			double intervalOffset = (numericValue - minRange) / interval;

			// Check if the offset is close to a whole number (within a small tolerance for floating point precision)
			if (Math.abs(intervalOffset - Math.round(intervalOffset)) > 0.0001) {
				throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,
					errorMessage + " must be in increments of " + interval + ". Current value: " + value);
			}

		} catch (NumberFormatException e) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, errorMessage + " must be a valid number.");
		}
	}

	/**
	 * Validates if an integer value is within the specified range and follows the specified interval
	 * @param value The value to validate (as String)
	 * @param minRange Minimum allowed value
	 * @param maxRange Maximum allowed value
	 * @param interval The interval step (e.g., 1 means values must be multiples of 1)
	 * @param errorMessage Custom error message to throw if validation fails
	 * @throws GlobalException if value is not within range, not a valid number, or doesn't follow interval
	 */
	public static void validateIntegerRangeWithInterval(String value, int minRange, int maxRange, int interval, String errorMessage) {
		if (isEmpty(value)) return;
		try {
			int numericValue = Integer.parseInt(value);

			// Check if value is within range
			if (numericValue < minRange || numericValue > maxRange) {
				throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,
					errorMessage + " must be between " + minRange + " and " + maxRange + ". Current value: " + value);
			}

			// Check if value follows the specified interval
			if ((numericValue - minRange) % interval != 0) {
				throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,
					errorMessage + " must be in increments of " + interval + ". Current value: " + value);
			}

		} catch (NumberFormatException e) {
			throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, errorMessage + " must be a valid number.");
		}
	}
	
    public static void validateName(String name, String field) {
        // Validate Name (Only Alphabets, Space, Dot, Hyphen)
        Optional.ofNullable(name)
        		.filter(value -> value.matches("^[A-Za-z .-]+$"))
                .orElseThrow(() -> new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Please give a valid " + field));
    }

}