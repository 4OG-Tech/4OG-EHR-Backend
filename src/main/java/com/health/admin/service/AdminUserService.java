package com.health.admin.service;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.StringJoiner;
import java.util.stream.Collectors;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import com.health.admin.exception.AdminException;
import com.health.admin.dto.AdminEprescribingCredentialsDTO;
import com.health.admin.dto.AdminEprescribingCredentialsRequestDTO;
import com.health.admin.dto.AdminEprescribingDetailDTO;
import com.health.admin.dto.AdminEprescribingStatusRequestDTO;
import com.health.admin.dto.AdminEprescribingUserDTO;
import com.health.admin.dto.AdminExtendTrialRequestDTO;
import com.health.admin.dto.AdminPaymentHistoryDTO;
import com.health.admin.dto.AdminSubscriptionUserDTO;
import com.health.admin.dto.AdminSubscriptionUserDetailResponseDTO;
import com.health.admin.dto.AdminUpcomingPaymentDTO;
import com.health.admin.dto.AdminUrlVerifyResponseDTO;
import com.health.admin.dto.AdminUserDetailDTO;
import com.health.admin.dto.AdminUserListDTO;
import com.health.admin.repository.AdminChcEprescribingUserRepository;
import com.health.admin.repository.AdminEprescribingFormRepository;
import com.health.admin.repository.AdminEprescribingRepository;
import com.health.admin.repository.AdminPartySubscriptionPlanRepository;
import com.health.admin.repository.AdminSubscriptionUserRepository;
import com.health.admin.repository.AdminUserQueryRepository;
import com.health.external.repository.LabOrderFormRepository;
import com.health.model.entity.ChcEprescribingUser;
import com.health.model.entity.EprescribingForm;
import com.health.model.entity.PartySubscriptionPlan;
import com.health.common.repository.PersonRepository;
import com.health.users.repository.PartyGroupRepository;
import com.health.users.repository.UserLoginRepository;
import com.health.admin.util.AdminUtils;
import com.health.common.repository.PartyRepository;
import com.health.common.service.CommonService;
import com.health.util.Utils;
import com.stripe.model.Customer;
import com.stripe.model.Invoice;
import com.stripe.model.InvoiceLineItem;
import com.stripe.model.PaymentMethod;
import com.stripe.model.PaymentMethodCollection;
import com.stripe.model.Subscription;
import com.stripe.exception.InvalidRequestException;
import com.stripe.param.CustomerCreateParams;
import com.stripe.param.SubscriptionCreateParams;
import com.stripe.param.SubscriptionUpdateParams;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminUserService {

	private static final DateTimeFormatter DETAIL_DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

	private static final Map<String, String> EPRESCRIBING_STATUS_LABELS = Map.ofEntries(
			Map.entry("form_submitted", "Form Submitted"),
			Map.entry("Form_Submitted", "Form Submitted"),
			Map.entry("admin_form_submitted", "Form Submitted"),
			Map.entry("card_submitted", "Form Submitted"),
			Map.entry("form_submitted_to_chc", "Form Submitted to CHC"),
			Map.entry("activated", "Activated"),
			Map.entry("Canceled", "Deactivated"),
			Map.entry("deactivated", "Deactivated"),
			Map.entry("cancel_form", "Deactivated"),
			Map.entry("Not_Submitted", "Pending")
	);

	private static final Map<String, String> EPCS_STATUS_LABELS = Map.of(
			"Y", "Active",
			"N", "Inactive",
			"PARTY_EPCS_PENDING", "Pending"
	);

	private static final Map<String, String> LAB_ORDER_STATUS_LABELS = Map.of(
			"activated", "Active",
			"Activated", "Active",
			"form_submitted", "Form Submitted",
			"Form_Submitted", "Form Submitted",
			"Accepted", "Accepted",
			"Sent", "Sent"
	);

	private final AdminSubscriptionUserRepository adminSubscriptionUserRepository;
	private final AdminPartySubscriptionPlanRepository adminPartySubscriptionPlanRepository;
	private final AdminEprescribingFormRepository adminEprescribingFormRepository;
	private final AdminEprescribingRepository adminEprescribingRepository;
	private final AdminChcEprescribingUserRepository adminChcEprescribingUserRepository;
	private final AdminUserQueryRepository adminUserQueryRepository;
	private final PersonRepository personRepository;
	private final PartyGroupRepository partyGroupRepository;
	private final UserLoginRepository userLoginRepository;
	private final RestTemplate restTemplate;
	private final LabOrderFormRepository labOrderFormRepository;
	private final PartyRepository partyRepository;
	private final CommonService commonService;

	@Value("${chc.api.url}")
	private String chcApiUrl;

	// ======================== SUBSCRIPTION USER - LIST ========================

	public Page<AdminSubscriptionUserDTO> getSubscriptionUsers(String partyId, String search, String country,
			String plan, String subscriptionStatus, String accountStatus, String fromDate, String toDate,
			Pageable pageable) {
		return adminSubscriptionUserRepository
				.findAllSubscriptionUsers(AdminUtils.emptyToNull(partyId), AdminUtils.emptyToNull(search),
						AdminUtils.emptyToNull(country), AdminUtils.emptyToNull(plan), AdminUtils.emptyToNull(subscriptionStatus),
						AdminUtils.emptyToNull(accountStatus), AdminUtils.emptyToNull(fromDate), AdminUtils.emptyToNull(toDate),
						pageable)
				.map(this::mapToSubscriptionUserDTO);
	}

	// ======================== SUBSCRIPTION USER - DETAIL ========================

	public AdminSubscriptionUserDetailResponseDTO getSubscriptionUserDetail(String partyId) {
		var builder = AdminSubscriptionUserDetailResponseDTO.builder().partyId(partyId);

		populateGeneralInfo(builder, partyId);

		Optional<PartySubscriptionPlan> planOpt = adminPartySubscriptionPlanRepository.findByPartyId(partyId);
		if (planOpt.isEmpty()) {
			log.warn("No subscription found for partyId: {}", partyId);
			return builder.build();
		}

		PartySubscriptionPlan plan = planOpt.get();
		builder.subscriptionStatus(plan.getSubscriptionStatus());

		populatePlanDetails(builder, partyId, plan);
		populatePlanName(builder, partyId);

		if (plan.getFromDate() != null) {
			builder.subscribedOn(plan.getFromDate());
		}
		if (plan.getCurrentCycleEnd() != null) {
			builder.planValidUpto(plan.getCurrentCycleEnd());
		}

		String customerId = plan.getUsaUserCustomerId();
		if (customerId != null) {
			builder.upcomingPayments(fetchUpcomingPayments(customerId));
			populatePaymentMethod(builder, customerId);
		}

		return builder.build();
	}

	// ======================== SUBSCRIPTION USER - ACTIVE USERS ========================

	public Page<AdminSubscriptionUserDTO> getActiveSubscriptionUsers(String partyId, Pageable pageable) {
		return adminSubscriptionUserRepository.findActiveSubscriptionUsers(partyId, pageable)
				.map(this::mapToSubscriptionActiveUserDTO);
	}

	// ======================== SUBSCRIPTION USER - PAYMENT HISTORY ========================

	public List<AdminPaymentHistoryDTO> getPaymentHistory(String partyId) {
		return adminPartySubscriptionPlanRepository.findByPartyId(partyId)
				.map(PartySubscriptionPlan::getUsaUserCustomerId)
				.filter(customerId -> customerId != null)
				.map(this::fetchPaymentHistory)
				.orElse(List.of());
	}

	public void downloadPaymentHistoryCsv(HttpServletResponse response, String partyId) throws IOException {
		List<AdminPaymentHistoryDTO> payments = getPaymentHistory(partyId);
		AdminUtils.writeCsv(response, "payment-history.csv",
				"Subscription Plan,Date,Currency,Amount Paid,Description,Status",
				writer -> payments.forEach(p -> writer.printf("%s,%s,%s,%s,%s,%s%n",
						AdminUtils.safeCsv(p.getPlanName()), AdminUtils.safeCsv(p.getDate()), AdminUtils.safeCsv(p.getCurrency()),
						AdminUtils.safeCsv(p.getAmountPaid()), AdminUtils.safeCsv(p.getDescription()), AdminUtils.safeCsv(p.getStatus()))));
	}

	// ======================== SUBSCRIPTION USER - DOWNLOAD CSV ========================

	public void downloadSubscriptionUsersCsv(HttpServletResponse response, String partyId, String search,
			String country, String plan, String subscriptionStatus, String accountStatus,
			String fromDate, String toDate) throws IOException {
		List<Object[]> users = adminSubscriptionUserRepository.findAllSubscriptionUsersForExport(
				AdminUtils.emptyToNull(partyId), AdminUtils.emptyToNull(search), AdminUtils.emptyToNull(country),
				AdminUtils.emptyToNull(plan), AdminUtils.emptyToNull(subscriptionStatus), AdminUtils.emptyToNull(accountStatus),
				AdminUtils.emptyToNull(fromDate), AdminUtils.emptyToNull(toDate));
		AdminUtils.writeCsv(response, "subscription-users.csv",
				"User ID,Email,Country,Plan,Last Visit,Subscription Status,Account Status",
				writer -> users.stream().map(this::mapToSubscriptionUserDTO).forEach(u -> writer.printf("%s,%s,%s,%s,%s,%s,%s%n",
						AdminUtils.safeCsv(u.getPartyId()), AdminUtils.safeCsv(u.getEmail()), AdminUtils.safeCsv(u.getMobileCountryCode()),
						AdminUtils.safeCsv(u.getFeatureId()), AdminUtils.safeCsv(u.getLastVisit()), AdminUtils.safeCsv(u.getSubscriptionStatus()),
						AdminUtils.safeCsv(u.getStatusId()))));
	}

	// ======================== SUBSCRIPTION USER - EXTEND TRIAL ========================

	@Transactional
	public Map<String, Object> extendTrial(AdminExtendTrialRequestDTO requestDTO) {
		Optional<PartySubscriptionPlan> planOpt = adminPartySubscriptionPlanRepository
				.findByPartyId(requestDTO.getPartyId());

		if (planOpt.isEmpty()) {
			throw new AdminException("No subscription found for this party.", HttpStatus.NOT_FOUND);
		}

		PartySubscriptionPlan plan = planOpt.get();
		boolean isCanceled = "canceled".equalsIgnoreCase(plan.getSubscriptionStatus());
		long now = System.currentTimeMillis() / 1000;
		long trialEndInSeconds = now + (requestDTO.getDays() * 24L * 60 * 60);

		try {
			if (isCanceled) {
				String priceId = plan.getSubscriptionPlanId();
				String customerId = plan.getUsaUserCustomerId();

				// Check if old Stripe customer still exists (deleted during cancellation)
				boolean needNewCustomer = false;
				try {
					Customer existing = Customer.retrieve(customerId);
					// Stripe returns deleted customers with deleted=true instead of throwing
					if (existing.getDeleted() != null && existing.getDeleted()) {
						needNewCustomer = true;
					}
				} catch (InvalidRequestException ex) {
					if ("resource_missing".equals(ex.getCode())) {
						needNewCustomer = true;
					} else {
						throw ex;
					}
				}

				if (needNewCustomer) {
					String email = userLoginRepository.findByPartyId(requestDTO.getPartyId())
							.map(ul -> ul.getUserLoginId()).orElse("");
					Customer newCustomer = Customer.create(
							CustomerCreateParams.builder()
									.setEmail(email)
									.setDescription("User: " + email + " Party ID: " + requestDTO.getPartyId())
									.build()
					);
					customerId = newCustomer.getId();
					plan.setUsaUserCustomerId(customerId);
				}

				Subscription newSubscription = Subscription.create(
						SubscriptionCreateParams.builder()
								.setCustomer(customerId)
								.addItem(SubscriptionCreateParams.Item.builder()
										.setPrice(priceId)
										.build())
								.setTrialEnd(trialEndInSeconds)
								.setCancelAtPeriodEnd(true)
								.build()
				);

				plan.setPaymentSubscriptionId(newSubscription.getId());
				plan.setCurrentCycleEnd(newSubscription.getCurrentPeriodEnd());
				plan.setSubscriptionStatus(newSubscription.getStatus());
			} else {
				// Active/trialing org: update existing Stripe subscription trial end
				long currentExpiry = plan.getCurrentCycleEnd() != null ? plan.getCurrentCycleEnd() : now;
				long baseDate = Math.max(currentExpiry, now);
				trialEndInSeconds = baseDate + (requestDTO.getDays() * 24L * 60 * 60);

				String subscriptionId = plan.getPaymentSubscriptionId();
				if (subscriptionId != null && !subscriptionId.isEmpty()) {
					Subscription subscription = Subscription.retrieve(subscriptionId);
					if ("canceled".equals(subscription.getStatus())) {
						// Stripe subscription was canceled but local DB wasn't synced — create new
						String priceId = plan.getSubscriptionPlanId();
						String custId = plan.getUsaUserCustomerId();
						Subscription newSub = Subscription.create(
								SubscriptionCreateParams.builder()
										.setCustomer(custId)
										.addItem(SubscriptionCreateParams.Item.builder()
												.setPrice(priceId)
												.build())
										.setTrialEnd(trialEndInSeconds)
										.setCancelAtPeriodEnd(true)
										.build()
						);
						plan.setPaymentSubscriptionId(newSub.getId());
						plan.setCurrentCycleEnd(newSub.getCurrentPeriodEnd());
						plan.setSubscriptionStatus(newSub.getStatus());
					} else {
						subscription.update(SubscriptionUpdateParams.builder().setTrialEnd(trialEndInSeconds).build());
						plan.setCurrentCycleEnd(trialEndInSeconds);
						plan.setSubscriptionStatus("trialing");
					}
				} else {
					plan.setCurrentCycleEnd(trialEndInSeconds);
					plan.setSubscriptionStatus("trialing");
				}
			}
		} catch (Exception e) {
			log.error("Stripe error extending trial for partyId: {}", requestDTO.getPartyId(), e);
			throw new AdminException("Failed to extend trial: " + e.getMessage());
		}

		adminPartySubscriptionPlanRepository.save(plan);

		// Reactivate owner if deactivated — preserve old password
		partyRepository.findById(requestDTO.getPartyId()).ifPresent(party -> {
			if (party.getStatus() != null && "PARTY_CANCELLED".equals(party.getStatus().getStatusId())) {
				commonService.updatePartyStatus(requestDTO.getPartyId(), "PARTY_ACTIVATED");
			}
		});

		return Map.of("message", "Trial extended successfully.");
	}

	// ======================== E-PRESCRIBING - LIST ========================

	public Page<AdminEprescribingUserDTO> getEprescribingUsers(String search, String status, String fromDate,
			String toDate, Pageable pageable) {
		return adminEprescribingFormRepository
				.findAllEprescribingUsersFiltered(AdminUtils.emptyToNull(search), AdminUtils.emptyToNull(fromDate),
						AdminUtils.emptyToNull(toDate), AdminUtils.emptyToNull(status), pageable)
				.map(this::mapToEprescribingUserDTO);
	}

	// ======================== E-PRESCRIBING - DOWNLOAD CSV ========================

	public void downloadEprescribingUsersCsv(HttpServletResponse response, String search, String status,
			String fromDate, String toDate) throws IOException {
		List<Object[]> users = adminEprescribingFormRepository.findAllEprescribingUsersForExport(
				AdminUtils.emptyToNull(search), AdminUtils.emptyToNull(fromDate),
				AdminUtils.emptyToNull(toDate), AdminUtils.emptyToNull(status));
		AdminUtils.writeCsv(response, "e-prescription-users.csv",
				"User ID,Name,Email,Created On,Status",
				writer -> users.stream().map(this::mapToEprescribingUserDTO).forEach(u -> writer.printf("%s,%s,%s,%s,%s%n",
						AdminUtils.safeCsv(u.getPartyId()), AdminUtils.safeCsv(u.getName()), AdminUtils.safeCsv(u.getUserLoginId()),
						AdminUtils.safeCsv(u.getCreatedOn()), AdminUtils.safeCsv(u.getEPrescribingStatus()))));
	}

	// ======================== E-PRESCRIBING - DETAIL ========================

	public AdminEprescribingDetailDTO getEprescribingDetail(String partyId) {
		return adminEprescribingFormRepository.findByPartyId(partyId)
				.map(this::buildEprescribingDetail)
				.orElse(null);
	}

	public void downloadEprescribingDetailCsv(HttpServletResponse response, String partyId) throws IOException {
		AdminEprescribingDetailDTO detail = getEprescribingDetail(partyId);
		AdminEprescribingCredentialsDTO creds = adminChcEprescribingUserRepository.findCredentialsByPartyId(partyId);
		AdminUtils.writeCsv(response, "e-prescription-detail.csv",
				"UHID,First Name,Last Name,Email,Mobile Number,Organization,Role,Created On,"
						+ "E-Prescribing Form ID,E-Prescribing Status,EPCS Status,Submitted Date,ID.me Status,"
						+ "User ID,Object ID",
				writer -> {
					if (detail != null) {
						writer.printf("%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s%n",
								AdminUtils.safeCsv(detail.getPartyId()),
								AdminUtils.safeCsv(detail.getFirstName()), AdminUtils.safeCsv(detail.getLastName()),
								AdminUtils.safeCsv(detail.getUserLoginId()), AdminUtils.safeCsv(detail.getMobileNumber()),
								AdminUtils.safeCsv(detail.getClientName()), AdminUtils.safeCsv(detail.getPartyRole()),
								AdminUtils.safeCsv(detail.getCreatedOn()),
								AdminUtils.safeCsv(detail.getEPrescribingFormId()),
								AdminUtils.safeCsv(detail.getEPrescribingStatus()), AdminUtils.safeCsv(detail.getEpcsStatus()),
								AdminUtils.safeCsv(detail.getSubmittedDate()), AdminUtils.safeCsv(detail.getIdMe()),
								AdminUtils.safeCsv(creds != null ? creds.getUserName() : ""),
								AdminUtils.safeCsv(creds != null ? creds.getObjectId() : ""));
					}
				});
	}

	// ======================== E-PRESCRIBING - CREDENTIALS & STATUS ========================

	public AdminEprescribingCredentialsDTO getChcCredentials(String partyId) {
		return adminChcEprescribingUserRepository.findCredentialsByPartyId(partyId);
	}

	@Transactional
	public Map<String, Object> updateChcCredentials(AdminEprescribingCredentialsRequestDTO requestDTO) {
		String partyId = requestDTO.getPartyId();

		// Check if record exists (same as old app's eprescribing_user_id check)
		Optional<ChcEprescribingUser> existing = adminChcEprescribingUserRepository.findByPartyPartyId(partyId);

		if (existing.isPresent()) {
			// Update existing record
			int updated = adminChcEprescribingUserRepository.updateCredentialsByPartyId(
					requestDTO.getUserName(),
					requestDTO.getPw(),
					requestDTO.getObjectId(),
					requestDTO.getEpcsPin(),
					partyId);

			return updated > 0
					? Map.of("message", "Credentials updated successfully.")
					: Map.of("message", "Failed to update credentials.");
		} else {
			return Map.of("message", "No e-prescribing user found for the given party.");
		}
	}

	public AdminUrlVerifyResponseDTO verifyChcUrl(String partyId) {
		AdminUrlVerifyResponseDTO response = new AdminUrlVerifyResponseDTO();
		try {
			ResponseEntity<String> result = restTemplate.exchange(
					chcApiUrl, HttpMethod.GET, new HttpEntity<>(new HttpHeaders()), String.class);
			response.setStatus(true);
			response.setStatusCode(result.getStatusCode().value());
			response.setMessage("CHC URL is accessible.");
		} catch (Exception e) {
			log.error("CHC URL verification failed", e);
			response.setStatus(false);
			response.setStatusCode(0);
			response.setMessage("CHC URL is not accessible: " + e.getMessage());
		}
		return response;
	}

	@Transactional
	public Map<String, Object> changeEprescribingStatus(AdminEprescribingStatusRequestDTO requestDTO) {
		String partyId = requestDTO.getPartyId();
		String status = requestDTO.getStatus();

		switch (status) {
			case "cancel_form":
				return handleCancelForm(partyId);

			case "form_submitted_to_chc":
				return handleFormSubmittedToChc(partyId);

			case "activated":
				return handleActivated(partyId);

			case "deactivated":
				return handleDeactivated(partyId);

			default:
				return Map.of("message", "Invalid status: " + status);
		}
	}

	private Map<String, Object> handleCancelForm(String partyId) {
		// Old system deletes records on cancel_form (not just status update)
		int deletedForm = adminEprescribingFormRepository.deleteByPartyId(partyId);
		int deletedEprescribing = adminEprescribingRepository.deleteByPartyId(partyId);

		String message = (deletedForm > 0 || deletedEprescribing > 0)
				? "E-Prescribing form cancelled and records removed successfully."
				: "No e-prescribing record found for the given party.";
		return Map.of("message", message);
	}

	private Map<String, Object> handleFormSubmittedToChc(String partyId) {
		adminEprescribingRepository.updateEprescribingStatusByPartyId("form_submitted_to_chc", partyId);
		adminEprescribingFormRepository.updateEprescribingStatusByPartyId("form_submitted_to_chc", partyId);
		adminEprescribingFormRepository.updateProgressStageByPartyId(5, partyId);

		return Map.of("message", "E-Prescribing status updated to Form Submitted to CHC.");
	}

	private Map<String, Object> handleActivated(String partyId) {
		adminEprescribingRepository.updateEprescribingStatusByPartyId("activated", partyId);
		adminEprescribingFormRepository.updateEprescribingStatusByPartyId("activated", partyId);
		adminEprescribingFormRepository.updateProgressStageByPartyId(7, partyId);

		// Handle EPCS upgrade if pending
		adminEprescribingRepository.findByPartyId(partyId).ifPresent(ep -> {
			if ("PARTY_EPCS_PENDING".equals(ep.getUpgradeToEpcs())) {
				adminEprescribingRepository.updateUpgradeToEpcsByPartyId("PARTY_EPCS_UPGRADED", partyId);
			}
		});

		return Map.of("message", "E-Prescribing status updated to Activated.");
	}

	private Map<String, Object> handleDeactivated(String partyId) {
		// Old system stores deactivation as "Canceled" in DB
		String dbStatus = "Canceled";
		adminEprescribingRepository.updateEprescribingStatusByPartyId(dbStatus, partyId);
		adminEprescribingFormRepository.updateEprescribingStatusByPartyId(dbStatus, partyId);
		// Also update CHC user table status
		adminChcEprescribingUserRepository.updateStatusByPartyId(dbStatus, partyId);

		return Map.of("message", "E-Prescribing status updated to Deactivated.");
	}

	// ======================== PRIVATE HELPERS - DETAIL BUILDERS ========================

	private void populateGeneralInfo(AdminSubscriptionUserDetailResponseDTO.AdminSubscriptionUserDetailResponseDTOBuilder builder,
			String partyId) {
		try {
			Object[] result = adminSubscriptionUserRepository.findUserGeneralInfo(partyId);
			if (result != null && result.length > 0) {
				Object[] info = (Object[]) result[0];
				builder.name(AdminUtils.safeString(info, 0))
						.email(AdminUtils.safeString(info, 1))
						.organizationName(AdminUtils.safeString(info, 2))
						.createdOn(AdminUtils.safeString(info, 3))
						.mobile((AdminUtils.isEmpty(info[4]) && AdminUtils.isEmpty(info[5])) ? null
								: AdminUtils.getFormatedPhoneNumber(info[5].toString(), info[4].toString()));
			}
		} catch (Exception e) {
			log.error("Error fetching general info for partyId: {}", partyId, e);
		}
	}

	private void populatePlanDetails(AdminSubscriptionUserDetailResponseDTO.AdminSubscriptionUserDetailResponseDTOBuilder builder,
			String partyId, PartySubscriptionPlan plan) {
		try {
			Object[] planResult = "Y".equals(plan.getPrivilegedUser())
					? adminSubscriptionUserRepository.findSubscriptionPlanOldDetails(partyId)
					: adminSubscriptionUserRepository.findSubscriptionPlanNewDetails(partyId);

			if (planResult != null && planResult.length > 0) {
				Object[] details = (Object[]) planResult[0];
				builder.amount(AdminUtils.safeString(details, 0))
						.currencySymbol(AdminUtils.safeString(details, 1))
						.planInterval(AdminUtils.safeString(details, 2));
			}
		} catch (Exception e) {
			log.error("Error fetching plan details for partyId: {}", partyId, e);
		}
	}

	private void populatePlanName(AdminSubscriptionUserDetailResponseDTO.AdminSubscriptionUserDetailResponseDTOBuilder builder,
			String partyId) {
		try {
			String featureId = adminSubscriptionUserRepository.findFeatureIdByPartyId(partyId);
			if (featureId != null) {
				builder.planName(AdminUtils.formatPlanDisplayLabel(featureId));
			}
		} catch (Exception e) {
			log.error("Error fetching plan name for partyId: {}", partyId, e);
		}
	}

	private void populatePaymentMethod(AdminSubscriptionUserDetailResponseDTO.AdminSubscriptionUserDetailResponseDTOBuilder builder,
			String customerId) {
		try {
			Customer customer = Customer.retrieve(customerId);

			// Try 1: Customer's invoice settings default payment method
			String pmId = Optional.ofNullable(customer.getInvoiceSettings())
					.map(settings -> settings.getDefaultPaymentMethod())
					.orElse(null);

			if (pmId != null) {
				applyPaymentMethod(builder, PaymentMethod.retrieve(pmId));
				return;
			}

			// Try 2: List customer's card payment methods
			PaymentMethodCollection pmCollection = PaymentMethod.list(
					Map.of("customer", customerId, "type", "card", "limit", 1));

			pmCollection.getData().stream()
					.findFirst()
					.ifPresent(pm -> applyPaymentMethod(builder, pm));
		} catch (Exception e) {
			log.error("Error retrieving payment method for customerId: {}", customerId, e);
		}
	}

	private void applyPaymentMethod(AdminSubscriptionUserDetailResponseDTO.AdminSubscriptionUserDetailResponseDTOBuilder builder,
			PaymentMethod pm) {
		if (pm.getCard() != null) {
			builder.paymentMethod(pm.getCard().getBrand())
					.paymentMethodLast4(pm.getCard().getLast4());
		}
	}

	private AdminEprescribingDetailDTO buildEprescribingDetail(EprescribingForm form) {
		// Fetch latest name from PERSON table (product screen updates PERSON, not E_PRESCRIBING_FORM)
		String firstName = form.getFirstName();
		String lastName = form.getLastName();
		Map<String, Object> person = personRepository.findPersonByPartyId(form.getPartyId());
		if (person != null) {
			firstName = person.get("firstName") != null ? person.get("firstName").toString() : firstName;
			lastName = person.get("lastName") != null ? person.get("lastName").toString() : lastName;
		}

		// Fetch latest org name from PARTY_GROUP table (product screen updates PARTY_GROUP, not E_PRESCRIBING_FORM)
		String clientName = form.getClientName();
		if (form.getPartyIdFrom() != null) {
			String groupName = partyGroupRepository.findGroupNameByPartyId(form.getPartyIdFrom());
			if (groupName != null) {
				clientName = groupName;
			}
		}

		// Fetch latest mobile number from USER_LOGIN table and format like patient list
		String mobileNumber = form.getMobileNumber();
		var phoneDetails = userLoginRepository.findUserLoginAndPhoneDetails(form.getPartyId());
		if (phoneDetails.isPresent()) {
			String phone = phoneDetails.get().getPrimaryPhone();
			String countryCode = phoneDetails.get().getMobileCountryCode();
			if (!AdminUtils.isEmpty(phone) && !AdminUtils.isEmpty(countryCode)) {
				String formatted = AdminUtils.getFormatedPhoneNumber(phone, countryCode);
				mobileNumber = AdminUtils.isEmpty(formatted) ? mobileNumber : formatted;
			} else if (!AdminUtils.isEmpty(phone)) {
				mobileNumber = phone;
			}
		}

		var builder = AdminEprescribingDetailDTO.builder()
				.ePrescribingFormId(form.getEPrescribingFormId())
				.partyId(form.getPartyId())
				.firstName(firstName)
				.lastName(lastName)
				.clientName(clientName)
				.userLoginId(form.getUserLoginId())
				.mobileNumber(mobileNumber)
				.birthDate(form.getBirthDate())
				.licenseNo(form.getLicenseNo())
				.dea(form.getDea())
				.npi(form.getNpi())
				.epcsStatus(formatEpcsStatus(form.getEpcsStatus()))
				.ePrescribingStatus(formatEprescribingStatus(form.getEPrescribingStatus()))
				.rawEprescribingStatus(form.getEPrescribingStatus())
				.progressStage(form.getProgressStage())
				.idMe(AdminUtils.isEmpty(form.getIdMe()) ? "-" : AdminUtils.uppercaseToTitleCase(form.getIdMe().trim()))
				.createdOn(form.getCreatedTxStamp() != null
						? form.getCreatedTxStamp().format(DETAIL_DATE_FORMATTER)
						: form.getCreatedStamp() != null
						? form.getCreatedStamp().format(DETAIL_DATE_FORMATTER)
						: null)
				.submittedDate(form.getLastUpdatedTxStamp() != null
						? form.getLastUpdatedTxStamp().format(DETAIL_DATE_FORMATTER)
						: null);

		String partyRole = adminEprescribingRepository.findPartyRoleByPartyId(form.getPartyId());
		builder.partyRole(AdminUtils.formatedRoleName(partyRole));

		AdminEprescribingCredentialsDTO creds = adminChcEprescribingUserRepository
				.findCredentialsByPartyId(form.getPartyId());
		if (creds != null) {
			builder.userName(creds.getUserName()).objectId(creds.getObjectId());
		}

		return builder.build();
	}

	// ======================== PRIVATE HELPERS - MAPPERS ========================

	private AdminSubscriptionUserDTO mapToSubscriptionUserDTO(Object[] obj) {
		return AdminSubscriptionUserDTO.builder()
				.partyId(AdminUtils.safeString(obj, 0))
				.email(AdminUtils.safeString(obj, 1))
				.lastVisit(AdminUtils.safeString(obj, 2))
				.mobileCountryCode(AdminUtils.safeString(obj, 4))
				.subscriptionStatus(Optional.ofNullable(AdminUtils.safeString(obj, 5))
						.map(AdminUtils::formatSubscriptionStatusLabel).orElse(null))
				.featureId(Optional.ofNullable(AdminUtils.safeString(obj, 6))
						.map(AdminUtils::formatPlanDisplayLabel).orElse(null))
				.statusId(Optional.ofNullable(AdminUtils.safeString(obj, 7))
						.map(AdminUtils::formatAccountStatusLabel).orElse(null))
				.roleTypeIdTo(AdminUtils.safeString(obj, 8))
				.build();
	}

	private AdminSubscriptionUserDTO mapToSubscriptionActiveUserDTO(Object[] obj) {
		return AdminSubscriptionUserDTO.builder()
				.partyId(AdminUtils.safeString(obj, 0))
				.name(AdminUtils.safeString(obj, 1))
				.email(AdminUtils.safeString(obj, 2))
				.statusId(Optional.ofNullable(AdminUtils.safeString(obj, 3))
						.map(AdminUtils::formatAccountStatusLabel).orElse(null))
				.build();
	}

	private AdminEprescribingUserDTO mapToEprescribingUserDTO(Object[] obj) {
		return AdminEprescribingUserDTO.builder()
				.partyId(AdminUtils.safeString(obj, 0))
				.name(AdminUtils.safeString(obj, 1))
				.userLoginId(AdminUtils.safeString(obj, 2))
				.createdOn(AdminUtils.safeString(obj, 3))
				.ePrescribingStatus(formatEprescribingStatus(AdminUtils.safeString(obj, 4)))
				.build();
	}

	// ======================== PRIVATE HELPERS - STATUS FORMATTERS ========================

	private String formatEprescribingStatus(String status) {
		if (Utils.isEmpty(status)) return "Pending";
		// Check exact match first, then case-insensitive match
		String label = EPRESCRIBING_STATUS_LABELS.get(status);
		if (label != null) return label;
		for (Map.Entry<String, String> entry : EPRESCRIBING_STATUS_LABELS.entrySet()) {
			if (entry.getKey().equalsIgnoreCase(status)) return entry.getValue();
		}
		return status.replace("_", " ");
	}

	private String formatEpcsStatus(String status) {
		if (AdminUtils.isEmpty(status)) return status;
		return EPCS_STATUS_LABELS.getOrDefault(status, AdminUtils.uppercaseToTitleCase(status));
	}

	// ======================== PRIVATE HELPERS - UTILITIES ========================


	// ======================== PRIVATE HELPERS - STRIPE API ========================

	private List<AdminPaymentHistoryDTO> fetchPaymentHistory(String customerId) {
		try {
			List<Invoice> invoices = Invoice.list(Map.of("customer", customerId, "limit", 100)).getData();

			return invoices.stream()
					.map(this::mapInvoiceToPaymentHistory)
					.collect(Collectors.toList());
		} catch (Exception e) {
			log.error("Error fetching payment history for customerId: {}", customerId, e);
			return List.of();
		}
	}

	private AdminPaymentHistoryDTO mapInvoiceToPaymentHistory(Invoice invoice) {
		List<InvoiceLineItem> lineItems = invoice.getLines().getData();

		String planName = extractPlanName(lineItems);
		String description = extractDescription(lineItems);
		String invoiceId = lineItems.stream()
				.map(InvoiceLineItem::getInvoice)
				.filter(id -> id != null)
				.findFirst()
				.orElse(null);

		return AdminPaymentHistoryDTO.builder()
				.invoiceId(invoiceId)
				.amountDue(invoice.getAmountDue())
				.currency(invoice.getCurrency())
				.amountPaid(invoice.getAmountPaid())
				.description(description)
				.planName(planName)
				.status(invoice.getStatus())
				.date(Utils.convertToDateFormat(invoice.getCreated()))
				.paid(invoice.getPaid())
				.invoicePdf(invoice.getInvoicePdf())
				.build();
	}

	private String extractPlanName(List<InvoiceLineItem> lineItems) {
		// Primary: plan name from a non-"unused time" line item
		String primaryPlan = lineItems.stream()
				.filter(item -> item.getDescription() == null
						|| !item.getDescription().toLowerCase().startsWith("unused time"))
				.filter(item -> item.getPlan() != null && item.getPlan().getNickname() != null)
				.map(item -> item.getPlan().getNickname())
				.findFirst()
				.orElse(null);

		if (primaryPlan != null) return primaryPlan;

		// Fallback: any line item with a plan nickname
		return lineItems.stream()
				.filter(item -> item.getPlan() != null && item.getPlan().getNickname() != null)
				.map(item -> item.getPlan().getNickname())
				.findFirst()
				.orElse(null);
	}

	private String extractDescription(List<InvoiceLineItem> lineItems) {
		StringJoiner joiner = new StringJoiner(" | ");

		for (InvoiceLineItem item : lineItems) {
			String desc = item.getDescription();
			if (desc == null) continue;

			String cleanedDesc = cleanLineItemDescription(desc);

			if (cleanedDesc != null
					&& !cleanedDesc.toLowerCase().startsWith("remaining time on")
					&& !cleanedDesc.toLowerCase().startsWith("unused time on")) {
				joiner.add(cleanedDesc);
			}
		}

		String result = joiner.toString();
		return result.isEmpty() ? null : result;
	}

	private String cleanLineItemDescription(String description) {
		if (description.toLowerCase().startsWith("unused time on")) {
			int onIndex = description.indexOf("on");
			int afterIndex = description.indexOf("after");
			if (onIndex != -1 && afterIndex != -1 && afterIndex > onIndex) {
				return "Prorated amount for plan change: " + description.substring(onIndex + 3, afterIndex).trim();
			}
			return "Prorated amount due to plan change";
		}
		return description;
	}

	private List<AdminUpcomingPaymentDTO.UpcomingPayment> fetchUpcomingPayments(String customerId) {
		try {
			Customer customer = Customer.retrieve(customerId, Map.of("expand", List.of("subscriptions")), null);

			return customer.getSubscriptions().getData().stream()
					.map(sub -> AdminUpcomingPaymentDTO.UpcomingPayment.builder()
							.nextSchedule(sub.getCurrentPeriodEnd())
							.quantity(sub.getItems().getData().get(0).getQuantity())
							.interval(sub.getItems().getData().get(0).getPlan().getInterval())
							.build())
					.collect(Collectors.toList());
		} catch (Exception e) {
			log.error("Error fetching upcoming payments for customerId: {}", customerId, e);
			return List.of();
		}
	}

	// ======================== LAB ORDER BY USER ========================

	public AdminUserDetailDTO.LabOrderInfo getLabOrderByPartyId(String partyId) {
		return labOrderFormRepository.findFirstByPartyIdFrom(partyId)
				.map(form -> AdminUserDetailDTO.LabOrderInfo.builder()
						.vendor(form.getLabName())
						.status(LAB_ORDER_STATUS_LABELS.getOrDefault(form.getLabOrderStatus(), form.getLabOrderStatus()))
						.build())
				.orElse(null);
	}

	// ======================== USER LIST - DOWNLOAD CSV ========================

	public void downloadUserListCsv(HttpServletResponse response, String accountStatus, String hospitalPartyId,
			String dateFilter, String fromDate, String toDate, String country, String gender, String search) throws IOException {
		if (AdminUtils.emptyToNull(dateFilter) != null) {
			String[] resolved = resolveDateFilter(dateFilter);
			fromDate = resolved[0];
			toDate = resolved[1];
		}

		List<Object[]> users = adminUserQueryRepository.findAllUsersForExport(
				AdminUtils.emptyToNull(accountStatus), AdminUtils.emptyToNull(hospitalPartyId), null,
				AdminUtils.emptyToNull(fromDate), AdminUtils.emptyToNull(toDate),
				AdminUtils.emptyToNull(country), AdminUtils.emptyToNull(gender), AdminUtils.emptyToNull(search));
		AdminUtils.writeCsv(response, "user-list.csv",
				"Name,Email,Country,Created On,Status",
				writer -> users.stream().map(this::mapToUserListDTO).forEach(u -> writer.printf("%s,%s,%s,%s,%s%n",
						AdminUtils.safeCsv(u.getName()), AdminUtils.safeCsv(u.getEmail()), AdminUtils.safeCsv(u.getCountry()),
						AdminUtils.safeCsv(u.getCreatedOn()), AdminUtils.safeCsv(u.getStatusId()))));
	}

	// ======================== USER LIST ========================

	public Page<AdminUserListDTO> getUserList(String accountStatus, String hospitalPartyId, String doctorPartyId,
			String dateFilter, String fromDate, String toDate, String country, String gender, String search, Pageable pageable) {
		// Resolve dateFilter keyword into fromDate/toDate if not using custom range
		if (AdminUtils.emptyToNull(dateFilter) != null) {
			String[] resolved = resolveDateFilter(dateFilter);
			fromDate = resolved[0];
			toDate = resolved[1];
		}
		// Map frontend status values to DB STATUS_ID values
//		accountStatus = mapAccountStatus(accountStatus);
//		if ("EPRESCRIPTION".equals(AdminUtils.emptyToNull(accountStatus))) {
//			return adminUserQueryRepository.findAllEprescriptionUsers(AdminUtils.emptyToNull(hospitalPartyId),
//					AdminUtils.emptyToNull(doctorPartyId), AdminUtils.emptyToNull(fromDate), AdminUtils.emptyToNull(toDate),
//					AdminUtils.emptyToNull(country), AdminUtils.emptyToNull(gender), AdminUtils.emptyToNull(search), pageable).map(this::mapToUserListDTO);
//		}
		return adminUserQueryRepository.findAllUsers(AdminUtils.emptyToNull(accountStatus), AdminUtils.emptyToNull(hospitalPartyId),
				AdminUtils.emptyToNull(doctorPartyId), AdminUtils.emptyToNull(fromDate), AdminUtils.emptyToNull(toDate),
				AdminUtils.emptyToNull(country), AdminUtils.emptyToNull(gender), AdminUtils.emptyToNull(search), pageable).map(this::mapToUserListDTO);
	}

//	private String mapAccountStatus(String accountStatus) {
//		if (AdminUtils.emptyToNull(accountStatus) == null) return accountStatus;
//		switch (accountStatus.toLowerCase()) {
//			case "active":       return "PARTY_ACTIVATED";
//			case "suspended":    return "PARTY_DISABLED";
//			case "deactivated":  return "PARTY_CANCELLED";
//			case "notactivated": return "NOTINTEREST";
//			default:             return accountStatus;
//		}
//	}

	private String[] resolveDateFilter(String dateFilter) {
		java.time.LocalDate today = java.time.LocalDate.now();
		java.time.LocalDate from;
		java.time.LocalDate to;

		switch (dateFilter.toUpperCase()) {
			case "TODAY":
				from = to = today;
				break;
			case "YESTERDAY":
				from = to = today.minusDays(1);
				break;
			case "THIS_WEEK":
				from = today.with(java.time.DayOfWeek.MONDAY);
				to = today;
				break;
			case "THIS_MONTH":
				from = today.withDayOfMonth(1);
				to = today;
				break;
			case "LAST_WEEK":
				from = today.minusWeeks(1).with(java.time.DayOfWeek.MONDAY);
				to = from.plusDays(6);
				break;
			case "LAST_MONTH":
				from = today.minusMonths(1).withDayOfMonth(1);
				to = from.plusMonths(1).minusDays(1);
				break;
			default:
				return new String[]{null, null};
		}
		return new String[]{from.toString(), to.toString()};
	}

	// ======================== USER DETAIL ========================

	public AdminUserDetailDTO getUserDetail(String partyId) {
		AdminUserDetailDTO.AdminUserDetailDTOBuilder builder = AdminUserDetailDTO.builder().partyId(partyId);

		// 1. Personal info
		try {
			Object[] result = adminUserQueryRepository.findUserPersonalInfo(partyId);
			if (result != null && result.length > 0) {
				Object[] info = (Object[]) result[0];
				builder.email(AdminUtils.isEmpty(info[0]) ? null : info[0].toString());
				builder.mobile(AdminUtils.isEmpty(info[1]) ? null : info[1].toString());
				String firstName = AdminUtils.isEmpty(info[3]) ? "" : info[3].toString();
				String lastName = AdminUtils.isEmpty(info[4]) ? "" : info[4].toString();
				builder.name((firstName + " " + lastName).trim());
				builder.textNotifications(AdminUtils.isEmpty(info[5]) ? null : info[5].toString());
				builder.emailNotifications(AdminUtils.isEmpty(info[6]) ? null : info[6].toString());
				builder.statusId(AdminUtils.isEmpty(info[7]) ? null : AdminUtils.formatAccountStatusLabel(info[7].toString()));
				builder.createdOn(AdminUtils.isEmpty(info[8]) ? null : info[8].toString());
				builder.country(AdminUtils.isEmpty(info[9]) ? null : info[9].toString());
				if (info.length > 10) {
					builder.password(AdminUtils.isEmpty(info[10]) ? null : info[10].toString());
				}
			}
		} catch (Exception e) {
			log.error("Error fetching personal info for partyId: {}", partyId, e);
		}

		// 2. Relation
		try {
			Object[] result = adminUserQueryRepository.findUserRelation(partyId);
			if (result != null && result.length > 0) {
				Object[] rel = (Object[]) result[0];
				builder.relation(AdminUserDetailDTO.RelationInfo.builder()
						.partyIdFrom(AdminUtils.isEmpty(rel[0]) ? null : rel[0].toString())
						.email(AdminUtils.isEmpty(rel[1]) ? null : rel[1].toString())
						.mobile(AdminUtils.isEmpty(rel[2]) ? null : rel[2].toString())
						.statusId(AdminUtils.isEmpty(rel[3]) ? null : AdminUtils.formatAccountStatusLabel(rel[3].toString()))
						.build());
			}
		} catch (Exception e) {
			log.error("Error fetching relation for partyId: {}", partyId, e);
		}

		// 3. Recent visits (last 5)
		try {
			List<Object[]> visits = adminUserQueryRepository.findUserRecentVisits(partyId);
			if (visits != null && !visits.isEmpty()) {
				List<AdminUserDetailDTO.VisitInfo> visitList = visits.stream()
						.map(v -> AdminUserDetailDTO.VisitInfo.builder()
								.fromDate(AdminUtils.isEmpty(v[0]) ? null : v[0].toString())
								.thruDate(AdminUtils.isEmpty(v[1]) ? null : v[1].toString())
								.build())
						.collect(java.util.stream.Collectors.toList());
				builder.recentVisits(visitList);
			}
		} catch (Exception e) {
			log.error("Error fetching visits for partyId: {}", partyId, e);
		}

		// 4. Account track (source and browser)
		try {
			Object[] result = adminUserQueryRepository.findUserAccountTrack(partyId);
			if (result != null && result.length > 0) {
				Object[] track = (Object[]) result[0];
				builder.source(AdminUtils.isEmpty(track[0]) ? null : track[0].toString());
				builder.browser(AdminUtils.isEmpty(track[1]) ? null : track[1].toString());
			}
		} catch (Exception e) {
			log.error("Error fetching account track for partyId: {}", partyId, e);
		}

		// 5. E-prescribing
		try {
			Object[] result = adminUserQueryRepository.findUserEprescribing(partyId);
			if (result != null && result.length > 0) {
				Object[] ep = (Object[]) result[0];
				builder.ePrescribing(AdminUserDetailDTO.EPrescribingInfo.builder()
						.vendor(Utils.isEmpty(ep[0]) ? null : ep[0].toString())
						.status(Utils.isEmpty(ep[1]) ? null : formatEprescribingStatus(ep[1].toString()))
						.build());
			}
		} catch (Exception e) {
			log.error("Error fetching eprescribing for partyId: {}", partyId, e);
		}

		return builder.build();
	}

	// ======================== USER DETAIL - DOWNLOAD CSV ========================

	public void downloadUserDetailCsv(HttpServletResponse response, String partyId) throws IOException {
		String firstName = "";
		String lastName = "";
		String email = "";
		String mobile = "";
		String status = "";
		String country = "";
		String emailNotifications = "";
		String textNotifications = "";
		String createdOn = "";
		String source = "";

		try {
			Object[] result = adminUserQueryRepository.findUserPersonalInfo(partyId);
			if (result != null && result.length > 0) {
				Object[] info = (Object[]) result[0];
				email = AdminUtils.isEmpty(info[0]) ? "" : info[0].toString();
				mobile = AdminUtils.isEmpty(info[1]) ? "" : info[1].toString();
				firstName = AdminUtils.isEmpty(info[3]) ? "" : info[3].toString();
				lastName = AdminUtils.isEmpty(info[4]) ? "" : info[4].toString();
				textNotifications = AdminUtils.isEmpty(info[5]) ? "" : info[5].toString();
				emailNotifications = AdminUtils.isEmpty(info[6]) ? "" : info[6].toString();
				status = AdminUtils.isEmpty(info[7]) ? "" : AdminUtils.formatAccountStatusLabel(info[7].toString());
				createdOn = AdminUtils.isEmpty(info[8]) ? "" : info[8].toString();
				country = AdminUtils.isEmpty(info[9]) ? "" : info[9].toString();
			}
		} catch (Exception e) {
			log.error("Error fetching personal info for CSV, partyId: {}", partyId, e);
		}

		try {
			Object[] result = adminUserQueryRepository.findUserAccountTrack(partyId);
			if (result != null && result.length > 0) {
				Object[] track = (Object[]) result[0];
				source = AdminUtils.isEmpty(track[0]) ? "" : track[0].toString();
			}
		} catch (Exception e) {
			log.error("Error fetching source for CSV, partyId: {}", partyId, e);
		}

		final String fn = firstName, ln = lastName, em = email, mob = mobile, st = status,
				cty = country, enot = emailNotifications, tnot = textNotifications, cr = createdOn, src = source;
		AdminUtils.writeCsv(response, "user-detail.csv",
				"UHID,FIRST_NAME,LAST_NAME,EMAIL_ID,MOBILE_NO,USER_ACCOUNT_STATUS,COUNTRY,EMAIL_STATUS,SMS_STATUS,CREATED_DATE,SOURCE",
				writer -> writer.printf("%s,%s,%s,%s,%s,%s,%s,%s,%s,%s,%s%n",
						AdminUtils.safeCsv(partyId), AdminUtils.safeCsv(fn), AdminUtils.safeCsv(ln),
						AdminUtils.safeCsv(em), AdminUtils.safeCsv(mob), AdminUtils.safeCsv(st),
						AdminUtils.safeCsv(cty), AdminUtils.safeCsv(enot), AdminUtils.safeCsv(tnot),
						AdminUtils.safeCsv(cr), AdminUtils.safeCsv(src)));
	}

	// ======================== USER VISITS - DOWNLOAD CSV ========================

	public void downloadUserVisitsCsv(HttpServletResponse response, String partyId) throws IOException {
		AdminUserDetailDTO detail = getUserDetail(partyId);
		String name = detail.getName() != null ? detail.getName() : "";
		List<Object[]> visits = adminUserQueryRepository.findUserRecentVisits(partyId);
		AdminUtils.writeCsv(response, "user-visits.csv",
				"PARTY_ID,NAME,SIGN IN TIME,SIGN OUT TIME",
				writer -> {
					if (visits != null) {
						visits.forEach(v -> writer.printf("%s,%s,%s,%s%n",
								AdminUtils.safeCsv(partyId), AdminUtils.safeCsv(name),
								AdminUtils.safeCsv(AdminUtils.isEmpty(v[0]) ? null : v[0].toString()),
								AdminUtils.safeCsv(AdminUtils.isEmpty(v[1]) ? null : v[1].toString())));
					}
				});
	}

	// ======================== PRIVATE HELPERS - USER LIST MAPPER ========================

	private AdminUserListDTO mapToUserListDTO(Object[] obj) {
		return AdminUserListDTO.builder()
				.partyId(AdminUtils.isEmpty(obj[0]) ? null : obj[0].toString())
				.name(AdminUtils.isEmpty(obj[1]) ? null : obj[1].toString().trim())
				.email(AdminUtils.isEmpty(obj[2]) ? null : obj[2].toString())
				.createdOn(AdminUtils.isEmpty(obj[3]) ? null : obj[3].toString())
				.statusId(AdminUtils.isEmpty(obj[4]) ? "Not Interest" : AdminUtils.formatAccountStatusLabel(obj[4].toString()))
				.country(AdminUtils.isEmpty(obj[5]) ? null : obj[5].toString())
				.build();
	}
}
