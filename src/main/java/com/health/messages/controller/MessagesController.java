package com.health.messages.controller;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.health.external.dto.ResponseDTO;
import com.health.messages.dto.AssignMessageDTO;
import com.health.messages.dto.MessageViewDTO;
import com.health.messages.dto.MessagesDeleteRequestDTO;
import com.health.messages.dto.SendMessageDTO;
import com.health.messages.service.MessagesService;
import com.health.util.Utils;
import lombok.AllArgsConstructor;

@RestController
@RequestMapping("/messages")
@AllArgsConstructor
public class MessagesController {

    private final MessagesService messagesService;

    @GetMapping
    public ResponseEntity<?> getMessages(
            @RequestParam("partyId") String partyId,
            @RequestParam("messageType") String messageType,  // "inbox" or "sent"
            @RequestParam(value = "module", required = false) String module,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "5") int size) {

    	Object  messages = messagesService.getMessages(partyId, messageType,module, page, size);
        return ResponseEntity.ok(messages);  // Properly wrapping the response
    }

    
    @GetMapping("/view-message")
    public ResponseEntity<?> getMessageById(
            @RequestParam("messageId") String messageId,
            @RequestParam("messageType") String messageType) {

    	Object message = null;
        
        if ("sent".equalsIgnoreCase(messageType)) {
            message = messagesService.getSingleInboxMessage(messageId);
        } else if ("inbox".equalsIgnoreCase(messageType)) {
            message = messagesService.getSingleInboxMessage(messageId);
        }
        return ResponseEntity.ok(message);  // Properly wrapping the response

    }
    

    @PutMapping
    public ResponseEntity<Map<String, Object>> markMessagesAsRead(@RequestBody Map<String, List<String>> request) {
        List<String> messageIds = request.get("messageIds");
        int updatedCount = messagesService.markInboxMessagesAsRead(messageIds);
        Map<String, Object> response = new HashMap<>();
        response.put("message", updatedCount > 0 ? "Messages marked as read." : "Messages were already read.");
        response.put("updatedCount", updatedCount);
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping
    public ResponseDTO<Object> handleMessageDeletion(@RequestBody MessagesDeleteRequestDTO request) {
        return messagesService.handleMessageDeletion(request);
    }
    
    @PostMapping
    public ResponseEntity<Map<String, String>> saveMessage(@RequestBody SendMessageDTO sendMessageDTO) {
    	ResponseEntity<Map<String, String>> response = messagesService.saveMessage(sendMessageDTO);
        return response;
    }
    
    //Unread message Count
    @GetMapping("/count")
    public ResponseEntity<Map<String, Object>> getUnreadMessageCount() {
        return ResponseEntity.ok(messagesService.getUnreadMessageCount());
    }
    
    @GetMapping("/favourite")
    public List<AssignMessageDTO> searchAssignedMessages(@RequestParam("search") String search) {
    	return messagesService.getFavouriteMessage(search);
    }
    
    @PostMapping("/favourite")
    public ResponseEntity<Object> saveAssignMessage(@RequestBody AssignMessageDTO dto) {
		return messagesService.saveAssignMessage(dto);
    }
    
    @DeleteMapping("/favourite")
    public ResponseEntity<Object> deleteAssignMessages(@RequestBody Map<String, List<String>> request) {
        List<String> messageAssignIds = request.get("messageAssignIds");
        return messagesService.deleteAssignMessages(messageAssignIds);
    }
}
