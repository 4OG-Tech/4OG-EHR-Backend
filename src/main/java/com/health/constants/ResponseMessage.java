package com.health.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum ResponseMessage {

	// AUTHENTICATION & AUTHORIZATION (75H_001 - 75H_099)
    UNAUTHENTICATED(401, "75H_001", "Authentication failed. Please log in."),
    JWT(403, "75H_002", "Access denied due to missing or invalid JWT"),
    JWT_REFRESH_SUCCESS(200, "75H_003", "Token refreshed successfully"),
    JWT_REFRESH_FAILD(403, "75H_004", "Token refresh failed"),
    TOKEN_VALIDATION_FAILED(403, "75H_005", "Token Validation Failed"),
    UNAUTHORIZED(403, "75H_006", "Access denied: You are not authorized."),
    PLAN_RESTRICTED(403, "75H_007", "Your subscription plan does not permit access to this feature."),
    PLAN_ENDED(403, "75H_008", "Your subscription has been expired. Please contact your administrator."),
    INSUFFICIENT_PRIVILEGES(403, "75H_009", "You do not have the required privileges to perform this action."),
    UPGRADE_PLAN(403, "75H_010", "Your subscription has been cancelled or not paid. Please update your subscription info."),
    IP_BLOCKED(403, "75H_011", "Your IP address is blocked. Please contact support."),
    TOO_MANY_REQUESTS(429, "75H_012", "Access denied. Your IP address has been blocked due to too many requests."),
    RATE_LIMIT(429, "75H_013", "Rate limit exceeded. Try again in 60 seconds."),
    INVALID_SESSION(401, "75H_014", "Your session has expired or is invalid. Please log in again."),
    OLD_USER_LOGIN(403, "75H_015", "You are authorized only for the Old EHR system"),
    BAD_GETWAY(502, "75H_016", "Received an invalid response from the upstream server."),
    SERVICE_UNAVAILABLE(503, "75H_017", "The server is temporarily unable to handle the request. Please try again later."),

    // USER ERRORS (75H_020 - 75H_049)
    USER_NOT_FOUND(404, "75H_020", "User not found."),
    USER_ALREADY_REGISTERED(409, "75H_021", "User is already registered."),
    USER_ALREADY_EXISTS(409, "75H_022", "Account with email address already exists."),
    EMAIL_ALREADY_EXISTS(409, "75H_023", "Email already exists."),
    MOBILE_NUMBER_EXISTS(409, "75H_024", "Mobile Number already exists."),
    INCORRECT_PASSWORD(401, "75H_025", "Incorrect Password."),
    PASSWORD_NOT_SET(400, "75H_026", "Password not set."),
    PASSWORD_ALREADY_SET(409, "75H_027", "Password is already set!"),
    PASSWORD_SAVE_SUCCESS(200, "75H_028", "Password set successfully."),
    INVALID_OR_EXPIRED_LINK(400, "75H_029", "The link is invalid or has expired."),
    PATIENT_ALREADY_EXIST(409, "75H_030", "Account with Email address already exists"),
    MOBILE_NUMBER_ALREADY_EXIST(400, "75H_031", "This Mobile number already exists"),
    EXCEED_COMPLIMENTARY_USER(400, "75H_032", "Complimentary user creation count exceeded"),
    PASSWORD_VERIFICATION_SUCCESS(200, "75H_033", "Password verification successful."),
    PASSWORD_VERIFICATION_LINK(400, "75H_034", "You can only request a new link after 30 minutes."),
    INVALID_USER(400, "75H_035", "This user has been deactivated or suspended. Contact admin for assistance."),
    ACCEPT_AUXILIARY(200, "75H_036", "You have successfully accepted the invitation and joined the organization."),
    ALREADY_ACCEPT_AUXILIARY(400, "75H_037", "You have already accepted the invitation and are part of this organization."),
    USER_NAME_ALREADY_EXISTS(409, "75H_038", "User name is already exists."),
    CUSTOM_FORM_ALREADY_ADDED(409, "75H_039", "This Form is already added."),    
    EMAIL_ALREADY_EXIST_ANOTHER_ACCOUNT(409, "75H_040", "This patient email id already registered under another organization."),
    CUSTOM_FORM_TITLE_EXIST(409, "75H_041", "This Form title already exists."),
    OTP_SENT_SUCCESS(200, "75H_042", "OTP has been sent successfully."),
    OTP_VERIFIED_SUCCESS(200, "75H_043", "OTP verified successfully."),
    OTP_INVALID(400, "75H_044", "Invalid OTP"),
    OTP_EXPIRED(400, "75H_045", "OTP Expired"),
    OTP_ALREADY_SENT(400, "75H_046", "An OTP was recently sent. Please wait a few moments before requesting another one."),
    OTP_DAILY_LIMIT_REACHED(429, "75H_047", "Daily OTP resend limit reached"),
    OTP_TOTAL_LIMIT_REACHED(429, "75H_048", "OTP resend limit exceeded"),
    OTP_ALREADY_VERIFIED(400, "75H_049", "This account has already been verified."),
    OTP_RESENT_SUCCESS(200, "75H_050", "OTP has been re-sent successfully."),
    
    // FILE HANDLING (75H_200 - 75H_299)
    FILE_UPLOAD_FAILED(400, "75H_200", "File upload failed."),
    FILE_DELETE_FAILED(400, "75H_201", "File delete failed."),
    PAYLOAD_TOO_LARGE(413, "75H_202", "Payload too large"),
    FILE_UPLOAD_SUCCESS(200, "75H_203", "File upload successfully"),
    FILE_DELETE_SUCCESS(200, "75H_204", "File deleted successfully"),

    // VALIDATION (75H_300 - 75H_399)
    INVALID_MOBILE_NUMBER(400, "75H_300", "Please enter a valid mobile number."),
    INVALID_EMAIL_ID(400, "75H_301", "Please enter a valid email address."),
    INVALID_PHARMACY_NAME(400, "75H_302", "Please enter a valid pharmacy name."),
    INVALID_LAB_NAME(400, "75H_303", "Please enter a valid lab name."),
    INVALID_SPECIALTY(400, "75H_304", "Please enter a valid specialty."),
    INVALID_FIRSTNAME(400, "75H_305", "Please enter a valid first name."),
    INVALID_LASTNAME(400, "75H_306", "Please enter a valid last name."),
    INVALID_GENDER(400, "75H_307", "Invalid gender. Allowed values: Male, Female, Others."),
    INVALID_ROLE(400, "75H_308", "Invalid role. Allowed values: User, Doctor, Admin, etc."),
    INVALID_DATE(400, "75H_309", "Invalid date."),
    INVALID_SUBSCRIPTION(400, "75H_310", "You don't have a valid subscription plan."),
    INVALID_INPUT(400, "75H_311", "Invalid Input"),
    MISSING_PARAM(400, "75H_312", "Required Parameter Missing"),
    INVOICE_DUE(400, "75H_313", "Due Cannot be negative"),
    FAVOURITE_ITEM_ALREADY_EXISTS(409, "75H_314", "This Item already exists in Favourite List."),
    ITEM_ALREADY_EXISTS(409, "75H_315", "This Item already exists."),
    INVALID_TITLE(400, "75H_316", "Invalid title. Allowed values: Mr, Mrs, Miss, Dr, Capt, Prof, Col."),


    // CODE VALIDATION
    INVALID_ICD_CODE(400, "75H_320", "Invalid icd code."),
    INVALID_CPT_CODE(400, "75H_321", "Invalid cpt code."),
    INVALID_HCPCS_CODE(400, "75H_322", "Invalid hcpcs code."),
    INVALID_SNOMED_CODE(400, "75H_323", "Invalid snomed code."),
    INVALID_PROCEDURE_CODE(400, "75H_324", "Invalid procedure code."),
    INVALID_CODE_DESCRIPTION(400, "75H_325", "Invalid code description."),
    CODE_RESTRICTED_BY_PLAN(400, "75H_326", "Our pricing policy for the Medical code services have changed."),
    CODE_ID_NOT_FOUND(400, "75H_327", "Code Id not found, Check Settings Custom code."),
    CUSTOM_CODE_RESTRICTED_BY_PLAN(400, "75H_328", "Our pricing policy for the Custom code services have changed."),


    // GENERAL SYSTEM ERRORS (75H_400 - 75H_499)
    BAD_CLIENT_REQUEST(400, "75H_400", "The request parameter is invalid or missing"),
    INTERNAL_SERVICE_ERROR(500, "75H_401", "Something went wrong."),
    SERVER_UNAVAILABLE(503, "75H_402", "The service is currently unavailable."),
    RESOURCE_NOT_FOUND(404, "75H_403", "The requested resource could not be found."),
    RECORD_NOT_FOUND_MESSAGE(404, "75H_404", "No records were found."),
    AUDIT_LOG(500, "75H_405", "An error occurred during audit logging."),
    USERDETAILSFAILED(500, "75H_406", "An error occurred while fetching user details."),
    CONTACT_ADMIN(409, "75H_407", "Contact admin for assistance."),
    SIGNUP_FAILED(500, "75H_408", "Signup process failed."),
    ACCOUNT_UNKNOWN(400, "75H_409", "Account status unknown. Please contact support."),
    PARTY_ACTIVATED(200, "75H_410", "Account is active."),
    PARTY_DISABLED(403, "75H_411", "This account has been disabled."),
    PARTY_CANCELLED(403, "75H_412", "This account has been canceled."),
    PARTY_PENDING(400, "75H_413", "This account is pending approval."),
    PARTY_ENABLED(400, "75H_414", "This account is enabled, but requires verification."),
    PARTY_BLOCKED(403, "75H_415", "Your account is blocked."),
    CRQ_ACCEPTED(200, "75H_416", "The account has been accepted under CRQ policy."),
    LOG_OUT(200, "75H_417", "Logged out successfully"),
    NOT_FOUND(404, "75H_403", "The requested resource could not be found."),
    

    // CRUD OPERATIONS (75H_500+)
    SAVE_SUCCESS(200, "75H_500", "Record Saved."),
    SAVE_FAILED(400, "75H_501", "Insertion operation failed."),
    UPDATE_SUCCESS(200, "75H_502", "Record Updated."),
    UPDATE_FAILED(400, "75H_503", "Update operation failed."),
    NO_CHANGE_TO_UPDATE(400, "75H_504", "No changes were found to update."),
    DELETE_MESSAGE(200, "75H_505", "Record Deleted."),

    // EHR & LAB (75H_600+)
    EHR_COMPLETE_SUCCESS(200, "75H_600", "This Visit has been completed successfully"),
    LAB_SENT_SUCCESS(200, "75H_601", "Lab order has been sent successfully."),
    E_PRESCRIBING_FORM_SUCCESS(200, "75H_602", "User details saved successfully"),
    E_PRESCRIBING_FORM_UPDATE(200, "75H_603", "User details updated successfully"),
    
    EMAIL_PHARMACY_SUCCESS(200, "75H_500", " Email sent succesfully."),

    // PHARMACY / BILLING (75H_700+)
    ORDER_DISPATCH_SUCCESS(200, "75H_700", "The pharmacy order has been successfully dispatched."),
    ORDER_DISPATCH_FAILED(400, "75H_701", "The pharmacy order dispatch failed."),
    FINALIZE_BILL(200, "75H_702", "The Invoice has been finalized."),
    INVOICE_DELETED(200, "75H_703", "The Invoice has been deleted."),
    PHARMACY_ORDER_SENT(200, "75H_704", "Pharmacy order has been sent."),
    PHARMACY_ORDER_ALREADY_SENT(400, "75H_705", "Pharmacy order has already been sent for this EHR."),

    // EPRESCRIBING
    EPRESCRIBING_ACTIVATION_NOT_FOUND(404, "75H_706", "Your E-Prescribing account is not active. Please contact support@75health.com"),
    EPRESCRIBING_FORM_NOT_FOUND(404, "75H_707", "You have not submitted your form. Please Go to market place and submit."),
	
    CLAIM_ID_NOT_FOUND(400, "75H_727", "Claim Id not found"),
    
	// ELAB
	LIFEPOINT_REGISTRATION_FAILED(403, "75H_720", "Failed to register patient with LifePoint."),
    LIFEPOINT_AUTH(403, "75H_721", "Failed to parse authentication response from LifePoint."),
    LIFEPOINT_PATIENT_NOT_FOUND(404, "75H_722", "Patient has no lab order"),
	OWNER_LAB_FORM_NOT_FOUND(404,"75H_723","You have not submitted your form. Please go to marketplace and submit in LifePoint."),
	USER_LAB_FORM_NOT_FOUND(404,"75H_724","You have not submitted your form. Contact your admin."),
	ELAB_OWNER_ACCESS_NOT_ACTIVATED (403,"75H_725","Lab access is not activated. Please contact support@75health.com."),
	ELAB_USER_ACCESS_NOT_ACTIVATED (403,"75H_726","Lab access is not activated. Please contact owner"),

	// Patient Module (75H_800+)
	PATIENT_ARCHIVED(400,"75H_800","Patient is successfully archived."),
	PATIENT_UNARCHIVED(400,"75H_801","Patient is successfully unarchived.");
	
	
    private final int statusCode;
    private final String code;
    private final String message;
}
