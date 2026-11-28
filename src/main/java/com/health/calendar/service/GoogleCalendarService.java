package com.health.calendar.service;

import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.http.HttpRequest;
import com.google.api.client.http.HttpRequestInitializer;
import com.google.api.client.http.HttpTransport;
import com.google.api.client.json.JsonFactory;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.services.calendar.Calendar;
import com.google.api.services.calendar.model.ConferenceData;
import com.google.api.services.calendar.model.ConferenceSolutionKey;
import com.google.api.services.calendar.model.CreateConferenceRequest;
import com.google.api.services.calendar.model.Event;
import com.google.api.services.calendar.model.EventAttendee;
import com.google.api.services.calendar.model.EventDateTime;
import com.health.calendar.dto.DoctorScheduleDTO;
import com.health.calendar.repository.CalendarEventRepository;
import com.health.calendar.repository.CalendarRepository;
import com.health.model.entity.CalendarEvent;
import com.health.model.entity.HealthCareCalendar;
import com.health.users.repository.UserLoginRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class GoogleCalendarService {

    private static final String APPLICATION_NAME = "Google Calendar API Java Quickstart";
    private static final JsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();

    @Autowired
    private GoogleAuthService googleAuthService;
    @Autowired
    private UserLoginRepository userLoginRepo;
    @Autowired
    private CalendarRepository calendarRepo;
    @Autowired
    private CalendarEventRepository calendarEventRepository;
    
    public Calendar getCalendarService() throws IOException, GeneralSecurityException {
        
    	String accessToken = googleAuthService.getAccessToken();

        HttpTransport httpTransport = GoogleNetHttpTransport.newTrustedTransport();

        return new Calendar.Builder(
                httpTransport,
                JSON_FACTORY,
                new HttpRequestInitializer() {
                    @Override
                    public void initialize(HttpRequest request) throws IOException {
                        request.getHeaders().setAuthorization("Bearer " + accessToken);
                    }
                })
                .setApplicationName(APPLICATION_NAME)
                .build();
    }
    
    public Event createGoogleMeetEvent(HealthCareCalendar calendarDTO) throws Exception {
        
    	Calendar calendarService = getCalendarService();
        
    	String timeZone = calendarDTO.getAppointmentTimezone() != null ? calendarDTO.getAppointmentTimezone(): "Asia/Kolkata";
    	String title = "75Health - Doctor Online Appointment";
    	String appointmentDescription = calendarDTO.getCalendarId() + " - " + calendarDTO.getDescription();
    	
    	String doctorLoginId 	= userLoginRepo.findOnlyUserLoginId(calendarDTO.getPartyId());
    	String patientLoginId 	= userLoginRepo.findOnlyUserLoginId(calendarDTO.getPartyIdTo());
    	List<EventAttendee> attendees = new ArrayList<>();
		if (patientLoginId != null) {
			attendees.add(new EventAttendee().setEmail(patientLoginId).setResponseStatus("accepted"));
			attendees.add(new EventAttendee().setEmail(doctorLoginId).setResponseStatus("accepted"));
		}
		
		Event.Organizer organizer = new Event.Organizer().setEmail(patientLoginId);
		Event.Creator creator = new Event.Creator().setEmail(doctorLoginId);
		
        LocalDateTime localStartDateTime = calendarDTO.getFromDate();
        ZoneId zoneId = ZoneId.of(timeZone);
        ZonedDateTime startDateTime = localStartDateTime.atZone(zoneId);

        DoctorScheduleDTO scheduleDTO = new DoctorScheduleDTO();
        int defaultSlot = scheduleDTO.getDefaultTimeSlot();  // For example: 30 minutes

        ZonedDateTime zonedEndTime = startDateTime.plusMinutes(defaultSlot);
        
        // Convert ZonedDateTime to EventDateTime
        EventDateTime eventStart = new EventDateTime()
            .setDateTime(new com.google.api.client.util.DateTime(startDateTime.toInstant().toEpochMilli()))
            .setTimeZone(startDateTime.getZone().getId());
        
        EventDateTime eventEnd = new EventDateTime()
            .setDateTime(new com.google.api.client.util.DateTime(zonedEndTime.toInstant().toEpochMilli()))
            .setTimeZone(zonedEndTime.getZone().getId());

        ConferenceSolutionKey conferenceSolutionKey = new ConferenceSolutionKey()
                .setType("hangoutsMeet");

        CreateConferenceRequest createConferenceRequest = new CreateConferenceRequest()
                .setRequestId("meet-" + UUID.randomUUID())
                .setConferenceSolutionKey(conferenceSolutionKey);

        ConferenceData conferenceData = new ConferenceData()
                .setCreateRequest(createConferenceRequest);

        Event event = new Event();
        event.setSummary(title);
        event.setDescription(appointmentDescription);
        event.setStart(eventStart);
        event.setEnd(eventEnd);
        event.setAttendees(attendees);
        event.setConferenceData(conferenceData);
		event.setGuestsCanModify(true);
		event.setGuestsCanInviteOthers(true);
		event.setGuestsCanSeeOtherGuests(true);
        event.setOrganizer(organizer);
        event.setCreator(creator);
        event.setAnyoneCanAddSelf(true);
        
        String googleCalendarId = "primary";
        Event createdEvent = calendarService.events().insert(googleCalendarId, event).setConferenceDataVersion(1).execute();
		String eventId = createdEvent.getId();
		String conferenceId = createdEvent.getConferenceData().getConferenceId();
		String requestId = createdEvent.getConferenceData().getCreateRequest().getRequestId();
		String hangoutLink = createdEvent.getHangoutLink();
		String startEventTime = createdEvent.getStart().getDateTime().toString();
		long startEventTimeValue = createdEvent.getStart().getDateTime().getValue();
		String startEventTimeValueStr = String.valueOf(startEventTimeValue);
		String endEventTime = createdEvent.getEnd().getDateTime().toString();
		 
		// Parse the input strings into LocalDateTime objects
        LocalDateTime startDateAndTime = LocalDateTime.parse(startEventTime, DateTimeFormatter.ISO_DATE_TIME);
        LocalDateTime endDateAndTime = LocalDateTime.parse(endEventTime, DateTimeFormatter.ISO_DATE_TIME);
        
        CalendarEvent calendarEvent = calendarEventRepository.findById(eventId)
                .orElse(new CalendarEvent());
        
        HealthCareCalendar healthCareCalendar = calendarRepo.findById(calendarDTO.getCalendarId())
                .orElseThrow(() -> new RuntimeException("HealthCareCalendar not found"));
        
        calendarEvent.setEventId(eventId);
        calendarEvent.setPartyIdFrom(calendarDTO.getPartyId());
        calendarEvent.setPartyIdTo(calendarDTO.getPartyIdTo());
        calendarEvent.setConferenceId(conferenceId);
        calendarEvent.setRequestId(requestId);
        calendarEvent.setHangoutLink(hangoutLink);
        
        calendarEvent.setStartTime(startDateAndTime);
        calendarEvent.setTime(startEventTimeValueStr);
        calendarEvent.setEndTime(endDateAndTime);
        calendarEvent.setHealthCareCalendar(healthCareCalendar);

        calendarEventRepository.save(calendarEvent);
        
       /* return calendarService.events()
                .insert("primary", event)
                .setConferenceDataVersion(1)
                .execute();
        */
        
        return createdEvent;
    }

}
