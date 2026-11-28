package com.health.constants;

import java.util.Set;

public class AppConstants {

    private AppConstants() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }
	
	public static final String ERROR_MSG="errmsg";
	public static final String MEDIA_TYPE = "application/json; charset=utf-8";
	public static final String INVALID_ACCESS="Invalid Access";
	public static final String STATUS="status";
	public static final String APPLICATION_JSON="application/json";
	public static final String APPLICATION_ID="applicationId";
	public static final String REFERER="Referer";
	public static final String HTTP="Http://";
	public static final String DOCTOR_PARTY_ID="doctorPartyId";
	public static final String VISIT_ID="visitId";
	public static final String PARTY_ID="PARTY_ID";
	public static final String USED_ON_FOCUS="usedonfocus";
	public static final String INCORRECT_INPUT_DATA="Incorrect input data";
	public static final String HOSPITAL="HOSPITAL";
	public static final String DOCTOR="DOCTOR";
	public static final String HOSPITAL_USER="HOSPITAL-USER";
	public static final String COMPANY = "Kaaspro";
	public static final String APP = "75Health.com";
	public static final String APP_NAME = "75Health";
	public static final String DOMAIN = "app.75health.com"; 
	public static final String CAPTION = null; 
	public static final String DOMAIN_PATH = null; 
	public static final String RELATIVE_PATH = null;
	public static final String PROTOCOL = "https";
	public static final String SERVER_NAME = null;
	public static final int HTTP_PORT = 8080;
	public static final String APP_VERSION = "2.0.0";
	public static final String GEO_COUNTRY = null;
	public static final String PROD_URL = "https://app.75health.com";
	public static final String OLD_PROD_URL = "https://www.app.75health.com";
	public static final String NON_SSL_PROD_URL="http://app.75health.com";
	
	public static final String APP_URL="www.75health.com";
	public static final String WEB_SITE_PROD_URL ="https://ehr.75health.com";
	public static final String BACK_PROD_URL = "https://api.75health.com";
	public static final String WEB_SITE_TEST_URL = "https://testehr.75health.com";
	public static final String BACK_TEST_URL = "https://testapi.75health.com";
	public static final String WEB_SITE_LOCAL_URL = "http://localhost:8100";
	public static final String BACK_LOCAL_URL = "http://localhost:8080";
	
	public static final String TEST_URL_WITHOUT_PROTOCOL = BACK_TEST_URL.replace("https://", "");
	public static final String SUPPORT_EMAIL = "support@75health.com";
	public static final String ADMIN_EMAIL = "admin@75health.com";
	public static final String IND_SENDER_ID = "KAASMS";
	public static final String IND_SERVICE_NAME = "TEMPLATE_BASED";
	public static final String INTERNATIONAL_SENDER_ID = "75health";
	public static final String INTERNATIONAL_SERVICE_NAME = "INTL_TEMPLATE";
	
	//Logo and background images (stored in src/main/resources/static)
    public static final String APP_LOGO = "/logo/darkWordmarkLogo.png";
    public static final String EMAIL_BG_IMAGE = "/logo/doodleBG.jpg";
    
    //
    public static final String EMAIL_REGISTERED ="/email/registered.png";
    public static final String PASSWORD_RECOVERY = "/email/pswdRecovery.png";
    public static final String PASSWORD_UPDATE = "/email/pswdRecovery.png";
    public static final String APPOINTMENT_CONFIRMED = "/email/appointmentConfirmed.png";
    public static final String APPOINTMENT_CANCELLED = "/email/appointmentCancelled.png";
    public static final String DOCTOR_REFERRED = "/email/Referred.png";
    public static final String APPOINTMENT_REQUEST ="/email/emailUpdationRequest.png";
    
    // Social media images (stored in src/main/resources/static)
    public static final String FACEBOOK = "/email/footer/facebook.jpg";
    public static final String INSTAGRAM = "/email/footer/instagram.jpg";
    public static final String LINKEDIN = "/email/footer/linkedin.jpg";
    public static final String TWITTER_X = "/email/footer/twitter-x.jpg";
    public static final String YOUTUBE = "/email/footer/youtube.jpg";
    
    // Static roles
    public static final String OWNER_ROLE = "HOSPITAL-OWNER";
    public static final String ADMIN_ROLE = "HOSPITAL-ADMIN";
    public static final String DOCTOR_ROLE = "DOCTOR";
    public static final String USER_ROLE = "HOSPITAL-USER";
    public static final String LAB_ROLE = "LAB-USER";
    public static final String PHARMACY_ROLE = "PHARMACY-USER";
    public static final String FRONT_OFFICE_ROLE = "FRONT-OFFICE-USER";
    public static final String PATIENT_ROLE = "PATIENT";
    public static final Set<String> OWNER_ROLES = Set.of("HOSPITAL-OWNER", "HOSPITAL");

    
    // Static Subscription Plans
    public static final String BASIC = "BASIC";
    public static final String PREMIUM = "PREMIUM";
    public static final String PREMIUM_PLUS = "PREMIUM_PLUS";
    public static final String ENTERPRISE = "ENTERPRISE";
    
    
    public static final String SPECIALTY = "specialty";
    
    // Mongo Database List
    public static final String MONGO_DB_PROFILE = "healthProfileImage";
    public static final String MONGO_DB_PHY_EXAM = "healthPhysicalImage";
    public static final String MONGO_DB_PHY_EXAM_ASSIGN = "healthPhysicalImageAssign";
    public static final String MONGO_DB_LAB = "healthLabDb";
    public static final String MONGO_DB_ATTACH_FILE = "healthMongoDb";
    public static final String MONGO_DB_CLAIM_ATTCHEMENT = "healthClaimAttachment";
    // Mysql constant status
    // EHR & appointment status
    public static final String VISIT_IN_PROGRESS = "HC_VISIT_IN_PROGRESS";


    //validation part
    public static final String REGEX_DECIMAL_NUMBER = "^([0-9]+([.][0-9]*)?|[.][0-9]+)$";
    
    //user Setting
    public static final String DATE_FORMAT = "MM/dd/yyyy";
    
    public static final String FAVOURITE = "favourite";
    
    // Party Status
    public static final String  PARTY_PENDING = "PARTY_PENDING";
    public static final String  PARTY_DISABLED = "PARTY_DISABLED";
    public static final String  PARTY_ACTIVATED = "PARTY_ACTIVATED";
    public static final String  PARTY_CANCELLED = "PARTY_CANCELLED";
    
    public static final String BRANDLOGO = "BRANDLOGO";
    public static final String BRAND_USER_LOGO = "BRAND_USER_LOGO";
    public static final String SIGNATURE = "SIGNATURE";
    public static final String PATIENT_SIGNATURE_PRIMARY ="PATIENT_SIGNATURE_PRIMARY";
    public static final String INSURED_SIGNATURE_PRIMARY ="INSURED_SIGNATURE_PRIMARY";
    public static final String PHYSICIAN_SIGNATURE ="PHYSICIAN_SIGNATURE";
    public static final String PATIENT_SIGNATURE_SECONDARY ="PATIENT_SIGNATURE_SECONDARY";
    public static final String INSURED_SIGNATURE_SECONDARY="INSURED_SIGNATURE_SECONDARY";
    
    public static final String BRAND_ENABLE = "brand_enable";
    
    // Auxiliary status
    public static final String AUXILIARY_INVITED = "INVITED";
    public static final String AUXILIARY_ACCEPTED = "ACCEPTED";
    
    // SEQUENCE_VALUE_ITEM
    public static final String INPATIENT_INVOICE_TRACK_ID = "INPATIENT_INVOICE_TRACK_ID";

}