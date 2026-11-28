package com.health.calendar.controller;

import com.google.api.services.calendar.model.Event;
import com.health.calendar.service.GoogleCalendarService;
import com.health.model.entity.HealthCareCalendar;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/google-meet")
public class GoogleAuthController {

    @Autowired
    private GoogleCalendarService googleCalendarService;
    
   // @PostMapping("/create-event")
    public String createGoogleMeetEvent(HealthCareCalendar savedAppointment) {
    	
    	try {
            Event event = googleCalendarService.createGoogleMeetEvent(savedAppointment);
            return event.getHangoutLink();
        } catch (Exception e) {
            e.printStackTrace();
            return "Error creating Google Meet event: " + e.getMessage();
        }
    }

}

