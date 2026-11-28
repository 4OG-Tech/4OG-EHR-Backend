package com.health.messages.service;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.health.common.dto.ProfileImgDTO;
import com.health.common.repository.AuxiliaryUserLoginRepository;
import com.health.common.repository.PersonRepository;
import com.health.common.service.CommonService;
import com.health.common.service.HealthCareAuditService;
import com.health.common.service.MongoDBService;
import com.health.constants.AppConstants;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.dto.ResponseDTO;
import com.health.messages.dto.AssignMessageDTO;
import com.health.messages.dto.MessageViewDTO;
import com.health.messages.dto.MessagesDeleteRequestDTO;
import com.health.messages.dto.MessagesListDTO;
import com.health.messages.dto.SendMessageDTO;
import com.health.messages.repository.AssignMessageRepository;
import com.health.messages.repository.MessagePartyRepository;
import com.health.messages.repository.MessagesRepository;
import com.health.model.entity.AssignMessage;
import com.health.model.entity.Message;
import com.health.model.entity.MessageParty;
import com.health.model.entity.Party;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;

import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class MessagesService {

	private final CommonService commonService;
    private final MessagesRepository messagesRepository;
    private final MessagePartyRepository messagePartyRepository;
    private final AssignMessageRepository assignMessageRepository;
    private final PersonRepository personRepository;
    private final MongoDBService mongoDBService;
    private final HealthCareAuditService auditService;
    private final AuxiliaryUserLoginRepository auxiliaryUserLoginRepository;
    private final SimpMessagingTemplate messagingTemplate; // WebSocket Messaging
    
    private static final String MODULE_NAME ="Message";


    public Object getMessages(String partyId, String messageType,String module, int page, int size) {
    	partyId = CurrentUserUtils.getPartyId();
        boolean isNotification = "notification".equalsIgnoreCase(module);
        if ("inbox".equalsIgnoreCase(messageType)) {
        	 Pageable pageable = isNotification ? PageRequest.of(0, 10) : PageRequest.of(page, size);
        	 Page<Object[]> messages = messagesRepository.getInboxMessages(partyId,isNotification,pageable);
        	   List<Map<String, Object>> enrichedList = messages.getContent().stream().map(row -> {
                   MessagesListDTO dto = mapInbox(row);
                   ProfileImgDTO profileImg = mongoDBService.getImageById("healthProfileImage", dto.getPartyId(), 50, 50);

                   Map<String, Object> enriched = new HashMap<>();
                   enriched.put("message", dto);
                   enriched.put("profileImage", profileImg);
                   return enriched;
               }).collect(Collectors.toList());

               return isNotification ? enrichedList : new PageImpl<>(enrichedList, pageable, messages.getTotalElements());

        } else if ("sent".equalsIgnoreCase(messageType)) {
             Pageable pageable = PageRequest.of(page, size);
        	 Page<Object[]> messages = messagesRepository.getSentMessages(partyId, pageable);

            return messages.map(row -> {
            	MessagesListDTO dto = mapSent(row);
                ProfileImgDTO profileImg = mongoDBService.getImageById("healthProfileImage", dto.getPartyId(), 50, 50);

                Map<String, Object> enriched = new HashMap<>();
                enriched.put("message", dto);
                enriched.put("profileImage", profileImg);
                return enriched;
            });
        } else {
            throw new IllegalArgumentException("Invalid messageType. Use 'inbox' or 'sent'.");
        }
    }

    public  MessagesListDTO mapInbox(Object[] row) {
    	MessagesListDTO dto = new MessagesListDTO();
        dto.setMessageId((String) row[0]);
        dto.setSubject((String) row[1]);
        dto.setPartyId((String) row[2]);
        dto.setFromDate((String) row[3]);
        dto.setFromTime((String) row[4]);
        dto.setDescription((String) row[5]);
        dto.setImportStatus((String) row[6]);
        dto.setImportVisitId((String) row[7]);
        dto.setOldPartyId((String) row[8]);
        dto.setUserLoginId(bindUserLoginId((String) row[2],(String) row[9]));
        dto.setIsRead(row[10] != null ? String.valueOf(row[10]) : null);
        dto.setFirstName((String) row[11]);
        dto.setLastName((String) row[12]);
        dto.setAllowReply(row[13] != null ? String.valueOf(row[13]) : null);
        return dto;
    }
    

    public MessagesListDTO mapSent(Object[] row) {
    	MessagesListDTO dto = new MessagesListDTO();
        dto.setMessageId((String) row[0]);
        dto.setSubject((String) row[1]);
        dto.setPartyId((String) row[2]);
        dto.setFromDate((String) row[3]);
        dto.setFromTime((String) row[4]);
        dto.setDescription((String) row[5]);
        dto.setUserLoginId(bindUserLoginId((String) row[2],(String) row[6]));
        dto.setFirstName((String) row[7]);
        dto.setLastName((String) row[8]);
        return dto;
    }
    
    public String bindUserLoginId (String partyId , String userLoginId) {
    	String roleType = commonService.getRoleByPartyId(partyId);
    	// Set.of(...).contains(null) throws NPE; parties without a role fall through to userLoginId
    	if(roleType != null && Set.of(AppConstants.LAB_ROLE,AppConstants.PHARMACY_ROLE).contains(roleType)) {
    	 return	auxiliaryUserLoginRepository.findUserLoginIdByPartyId(partyId);
    	} else {
    		return userLoginId;   	
    	}
    }
    @Transactional(readOnly = true)
    public MessageViewDTO findSentMessageById(String messageId) {
        MessageViewDTO message = messagesRepository.findSentMessageById(messageId);
        if (message != null && !Utils.isEmpty(message.getPartyId())) {
        	 ProfileImgDTO profileImage = mongoDBService.getImageById("healthProfileImage", message.getPartyId(),50,50);
             message.setProfileImage(!Utils.isEmpty(profileImage) ? profileImage : null);
        }
        return message;
    }

    
    public Map<String, Object> getSingleInboxMessage(String messageId) {
        String partyId = CurrentUserUtils.getPartyId();

        List<Object[]> result  = messagesRepository.getSingleInboxMessage(messageId, partyId);
        if (Utils.isEmpty(result)) {
            throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"Message not found.");
        }
        Object[] row = result.get(0);
        MessagesListDTO dto = mapInbox(row);
        ProfileImgDTO profileImg = mongoDBService.getImageById("healthProfileImage", dto.getPartyId(), 50, 50);

        Map<String, Object> enriched = new HashMap<>();
        enriched.put("message", dto);
        enriched.put("profileImage", profileImg);
        return enriched;
    }

    @Transactional(readOnly = true)
    public MessageViewDTO findInboxMessageById(String messageId) {
        MessageViewDTO message = messagesRepository.findInboxMessageById(messageId);     
        if (message != null && !Utils.isEmpty(message.getPartyId())) {
			 ProfileImgDTO profileImage = mongoDBService.getImageById("healthProfileImage", message.getPartyId(),50,50);
		     message.setProfileImage(!Utils.isEmpty(profileImage) ? profileImage : null);
        }   
        return message;
    }

    @Transactional
    public ResponseDTO<Object>  handleMessageDeletion(MessagesDeleteRequestDTO request) {
        String action = request.getAction();
        if ("delete".equalsIgnoreCase(action)) 
        	return deleteMessages(request,false);
        else if ("clear".equalsIgnoreCase(action))
        	return clearMessages(request);
        else 
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Invalid action. Use 'delete' or 'clear'.");
    }
  
    @Transactional
    public ResponseDTO<Object> deleteMessages(MessagesDeleteRequestDTO request,Boolean isClear) {
    	String partyId = CurrentUserUtils.getPartyId();
        String loginUserName = commonService.getFullNameByPartyId(partyId);
        List<String> messageIds = request.getMessageIds();
        String messageType = request.getMessageType();
        List<Message> messages = messagesRepository.findByMessageIdIn(messageIds);
        List<MessageParty> messageParties = messagesRepository.findMessagePartiesByMessageIds(messageIds);
        List<String> toMarkAsDeleted = new ArrayList<>();
        List<String> toDelete = new ArrayList<>();

        if (messages.isEmpty() && messageParties.isEmpty()) 
            throw new GlobalException(ResponseMessage.NOT_FOUND, "No messages found to delete.");

        if ("sent".equalsIgnoreCase(messageType)) {
            for (Message message : messages) {
                boolean isReceiverDeleted = false;
                for (MessageParty mp : messageParties) {
                    if (mp.getMessage().getMessageId().equals(message.getMessageId()) && "Y".equalsIgnoreCase(mp.getIsDeleted())) {
                        isReceiverDeleted = true;
                        break; 
                    }
                }
                if (isReceiverDeleted) 
                    toDelete.add(message.getMessageId());   // Hard delete if any receiver has deleted
                else 
                    toMarkAsDeleted.add(message.getMessageId());  // Soft delete if no receiver has deleted
            }

            if (!toMarkAsDeleted.isEmpty()) 
                messagesRepository.markMessageAsDeleted(toMarkAsDeleted);  // Soft delete for those messages
            if (!toDelete.isEmpty()) {
                messagesRepository.deleteMessagePartiesByMessageIds(toDelete);  // Hard delete message parties
                messagesRepository.deleteMessagesByMessageIds(toDelete);  // Hard delete messages
            }
            if(!isClear) {
            	   String description = loginUserName + " deleted messages from sent box.";
                   auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Delete", partyId, partyId, description);
            }     
            return ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE, "Sent messages deleted successfully.");
        } 
        else if ("inbox".equalsIgnoreCase(messageType)) {
            for (MessageParty messageParty : messageParties) {
                Message message = messageParty.getMessage();
                if ("Y".equalsIgnoreCase(message.getIsDeletedMessage())) {
                    toDelete.add(message.getMessageId());  // Hard delete if message is already deleted
                } else {
                    toMarkAsDeleted.add(message.getMessageId());  // Soft delete if not yet deleted
                }
            }
            if (!toMarkAsDeleted.isEmpty()) 
                messagesRepository.markMessagePartyAsDeleted(toMarkAsDeleted);  // Soft delete message parties
            if (!toDelete.isEmpty()) {
                messagesRepository.deleteMessagePartiesByMessageIds(toDelete);  // Hard delete message parties
                messagesRepository.deleteMessagesByMessageIds(toDelete);  // Hard delete messages
            }
            if(!isClear) {
            	 String description = loginUserName + " deleted messages from inbox.";
                 auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Delete", partyId, partyId, description);
         }  
            return ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE, "Inbox messages deleted successfully.");
        }
        return ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE, "No messages updated or deleted.");
    }

    @Transactional
    public ResponseDTO<Object> clearMessages(MessagesDeleteRequestDTO request) {
        String partyId = request.getPartyId();
        String messageType = request.getMessageType();
        String userName = commonService.getFullNameByPartyId(partyId);
        List<String> messageIds;
        if ("inbox".equalsIgnoreCase(messageType)) {
            messageIds = messagesRepository.findMessageIdsByPartyIdTo(partyId);
            if (!messageIds.isEmpty()) {
                MessagesDeleteRequestDTO deleteRequest = new MessagesDeleteRequestDTO("delete", partyId, messageType, messageIds);
                String description = userName + " cleared inbox.";
                auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Delete", partyId, partyId, description);
                return deleteMessages(deleteRequest,true); 
            }
            return ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE, "No inbox messages found to clear.");
        }
        if ("sent".equalsIgnoreCase(messageType)) {
            messageIds = messagesRepository.findMessageIdsByPartyIdFrom(partyId);
            if (!messageIds.isEmpty()) {
                MessagesDeleteRequestDTO deleteRequest = new MessagesDeleteRequestDTO("delete", partyId, messageType, messageIds);
                String description = userName + " cleared sent box.";
                auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Delete", partyId, partyId, description);
                return deleteMessages(deleteRequest,true); 
            }
            return ResponseDTO.success(null, ResponseMessage.DELETE_MESSAGE, "No sent messages found to clear.");
        }
        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Invalid messageType. Use 'inbox' or 'sent'.");
    }
  
    @Transactional
    public int markInboxMessagesAsRead(List<String> messageIds) {
        return messagesRepository.updateIsReadIfNotRead(messageIds);
    }
    
    @Transactional
    public ResponseEntity<Map<String, String>> saveMessage(SendMessageDTO sendMessageDTO) {
    	String partyIdFrom = sendMessageDTO.getPartyIdFrom();
    	String partyIdTo = sendMessageDTO.getPartyIdTo();
    	String messageText = sendMessageDTO.getMessage();
    	String subject = sendMessageDTO.getSubject();
    	String isRead = Utils.isEmpty(sendMessageDTO.getIsRead()) ? "N" : sendMessageDTO.getIsRead().equalsIgnoreCase("true") ? "Y" : "N";
    	String messageId = commonService.getNextSequenceValue("MESSAGE_ID");
		String messagePartyId =	commonService.getNextSequenceValue("MESSAGE_PARTY_ID");
		Map<String, String> personFrom = new HashMap<>();
		Utils.setNameAndRole(personFrom, personRepository.findNameAndRoleByPartyId(partyIdFrom));		
		Map<String, String> personTo = new HashMap<>();
		Utils.setNameAndRole(personTo, personRepository.findNameAndRoleByPartyId(partyIdTo));	
		
        // Create and save Message
        Message message = new Message();
        message.setMessageId(messageId);
        message.setDescription(messageText);
        Party party = new Party();
        party.setPartyId(partyIdFrom);
        message.setPartyFrom(party);
        message.setSubject(subject);
        message.setFromDate(Utils.getSQLTimestamp());
        messagesRepository.save(message);

        // Create and save MessageParty
        MessageParty messageParty = new MessageParty();
        messageParty.setMessagePartyId(messagePartyId);
        messageParty.setMessage(message);
        Party partyObj = new Party();
        partyObj.setPartyId(partyIdTo);
        messageParty.setPartyIdTo(partyObj);
        messageParty.setIsRead(isRead);
        messagePartyRepository.save(messageParty);
        
        if(!Utils.isEmpty(sendMessageDTO.getAddFavourites()) && sendMessageDTO.getAddFavourites().equals("true")) {
            AssignMessageDTO assignDTO = new AssignMessageDTO();
            assignDTO.setDoctorPartyId(partyIdFrom); // Assuming sender is the doctor
            assignDTO.setNotes(messageText);
    		saveAssignMessage(assignDTO);
        }
        
        String senderName = commonService.getFullNameByPartyId(partyIdFrom);
        String recieverName = commonService.getFullNameByPartyId(partyIdTo);
        String description = senderName + " Sent a Message to " + recieverName ;
        auditService.commonAuditLog(MODULE_NAME,MODULE_NAME,"Sent/Receive", partyIdTo,partyIdTo, description);
        // Prepare WebSocket notification payload
        
        Map<String, String> messageNotification = Map.of(
        		"messageId", messageId,
                "message", sendMessageDTO.getMessage(),
                "timestamp", Utils.getSQLTimestamp().toString(),
                "senderId", sendMessageDTO.getPartyIdFrom(),
                "receiverId", sendMessageDTO.getPartyIdTo()
            );
        messagingTemplate.convertAndSend("/topic/messages/" + sendMessageDTO.getPartyIdTo(), messageNotification);

	    return ResponseEntity.ok(Map.of(
	            "message", "Message sent successfully",
	            "messageId", messageId
        ));
    }

    // favourite 
    
    public  ResponseEntity<Object> saveAssignMessage(AssignMessageDTO dto) {
    	String doctorPartyId = CurrentUserUtils.getPartyId();
	    String assignId = dto.getMessageAssignId();
	    boolean isNew = Utils.isEmpty(assignId);
	    if (isNew) {
	        assignId = commonService.getNextSequenceValue("ASSIGN_MESSAGE");
	        dto.setMessageAssignId(assignId);
	    } else {
	        Optional<AssignMessage> existingAssign = assignMessageRepository.findById(assignId);
	        if (existingAssign.isEmpty()) {
	            throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"Assign message not found with ID: " + assignId);
	        }
	    }
        AssignMessage assign = new AssignMessage();
        assign.setMessageAssignId(dto.getMessageAssignId());
        assign.setDoctorPartyIdRaw(doctorPartyId);
        assign.setNotes(dto.getNotes());
        assignMessageRepository.save(assign);

        if(isNew) {
        	//Audit Log
        	String description = MODULE_NAME +" "+AppConstants.FAVOURITE + " created.";
        	auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Create",CurrentUserUtils.getPartyId(),null, description);
        	return ResponseDTO.gsonResponse(ResponseDTO.created(null, ResponseMessage.SAVE_SUCCESS));
        } else {
        	//Audit Log
        	String description = MODULE_NAME +" "+AppConstants.FAVOURITE + " edited.";
        	auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Update",CurrentUserUtils.getPartyId(),null, description);
        	return ResponseDTO.gsonResponse(ResponseDTO.success(null, ResponseMessage.UPDATE_SUCCESS));
        }
    }

	public List<AssignMessageDTO> getFavouriteMessage(String searchString) {
		String role = CurrentUserUtils.getRole();
	    String partyId = CurrentUserUtils.getPartyId();
	    String parentPartyId = CurrentUserUtils.getGrandParentId();
	    List<String> doctorPartyIds = 
	    	    (AppConstants.OWNER_ROLES.contains(role) || AppConstants.PATIENT_ROLE.equals(role)) ? List.of(partyId) : List.of(parentPartyId, partyId);

	    String search = searchString == null ? "" : searchString.toLowerCase();

        List<AssignMessage> messages = assignMessageRepository.findByDoctorPartyIdAndNotes(doctorPartyIds, search);
        return messages.stream()
                .map(message -> {
                    AssignMessageDTO dto = new AssignMessageDTO();
                    dto.setMessageAssignId(message.getMessageAssignId());
                    dto.setDoctorPartyId(message.getDoctorPartyIdRaw());
                    dto.setNotes(message.getNotes());

                    if (!AppConstants.OWNER_ROLES.contains(role)) {
                        dto.setDataFrom(message.getDoctorPartyIdRaw().equals(parentPartyId)
                            ? AppConstants.OWNER_ROLE
                            : AppConstants.DOCTOR_ROLE);
                    }
                    return dto;
                })
                .collect(Collectors.toList());
	}
	
	@Transactional
	public ResponseEntity<Object> deleteAssignMessages(List<String> messageAssignIds) {
	    if (Utils.isEmpty(messageAssignIds)) {
	        throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"No Assign Message IDs provided for deletion.");
	    }

	    List<String> deletedIds = new ArrayList<>();
	    List<String> invalidIds = new ArrayList<>();
	    for (String id : messageAssignIds) {
	        if (assignMessageRepository.existsById(id)) {
	            assignMessageRepository.deleteById(id);
	            deletedIds.add(id);
	        } else {
	            invalidIds.add(id);
	        }
	    }
	    Map<String, Object> response = new HashMap<>();
	    response.put("deletedIds", deletedIds);
	    response.put("invalidIds", invalidIds);
	    
	  //Audit Log
	    String description = MODULE_NAME +" "+AppConstants.FAVOURITE +(deletedIds.size() > 1 ? "s" : "")+" deleted.";
	    auditService.commonAuditLog(MODULE_NAME,MODULE_NAME, "Delete",CurrentUserUtils.getPartyId(),null, description);

	    return ResponseDTO.gsonResponse(ResponseDTO.success(response, ResponseMessage.DELETE_MESSAGE));
	}

	public Map<String, Object> getUnreadMessageCount() {
		long count = messagesRepository.countUnreadMessages(CurrentUserUtils.getPartyId());
	    Map<String, Object> response = new HashMap<>();
	    response.put("unreadCount", count);
	    return response;
	 }

}
