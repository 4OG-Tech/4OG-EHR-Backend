package com.health.model.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Represents the UserChatHistory entity, which maps to the "USER_CHAT_HISTORY" table in the database.
 * This entity stores the chat history for users, including messages, timestamps, and application information.
 */
@Data
@Entity
@EntityListeners(AuditingEntityListener.class)
@Table(name = "USER_CHAT_HISTORY") // Maps this class to the "USER_CHAT_HISTORY" table in the database
@EqualsAndHashCode(callSuper = true)
public class UserChatHistory extends Auditable {

    /**
     * The unique ID of the chat.
     * This is the primary key for the chat record and represents a specific chat history entry.
     */
    @Id
    @Column(name = "CHAT_ID", length = 20 , nullable = false)
    private String chatId;

    /**
     * The user message indicator (typically a flag).
     * This field stores a flag indicating if a message is from the user or not.
     */
    @Column(name = "USER_MESSAGE", length = 1)
    private String userMessage;

    /**
     * The timestamp of the chat entry.
     * Represents the date and time when the message was sent.
     */
    @Column(name = "TIME_STAMP")
    private LocalDateTime timeStamp;

    /**
     * The application associated with the chat.
     * This field stores the name or identifier of the application from which the chat originated.
     */
    @Column(name = "APPLICATION", length = 20)
    private String application;

    /**
     * The login ID of the user participating in the chat.
     * This field stores the user's login ID for identifying the user in the chat.
     */
    @Column(name = "USER_LOGIN_ID", length = 250)
    private String userLoginId;

    /**
     * The content of the chat message.
     * This field stores the actual text or content of the chat message.
     */
    @Column(name = "TEXT", columnDefinition = "LONGTEXT")
    private String text;

}
