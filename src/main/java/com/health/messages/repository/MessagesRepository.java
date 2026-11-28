package com.health.messages.repository;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.PagingAndSortingRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import com.health.messages.dto.MessageViewDTO;
import com.health.model.entity.Message;
import com.health.model.entity.MessageParty;

@Repository
public interface MessagesRepository extends PagingAndSortingRepository<Message, String>, JpaRepository<Message, String> {
    @Query(value = """
              SELECT 
                M.MESSAGE_ID AS messageId,
                M.SUBJECT AS subject,
                M.PARTY_ID_FROM AS partyId,
                DATE_FORMAT(M.FROM_DATE, '%d/%m/%y') AS fromDate,
	            DATE_FORMAT(M.FROM_DATE, '%h:%i %p') AS fromTime,
                M.DESCRIPTION AS description,
                M.IMPORT_STATUS AS importStatus,
                M.IMPORT_VISIT_ID AS importVisitId,
                M.OLD_PARTY_ID AS oldPartyId,
                U.USER_LOGIN_ID AS userLoginId,
                MP.IS_READ AS isRead,
                P.FIRST_NAME AS firstName,
                P.LAST_NAME AS lastName,
                MP.ALLOW_REPLY AS allowReply
            FROM MESSAGE M
            JOIN MESSAGE_PARTY MP ON M.MESSAGE_ID = MP.MESSAGE_ID
            JOIN USER_LOGIN U ON M.PARTY_ID_FROM = U.PARTY_ID
            JOIN PERSON P ON M.PARTY_ID_FROM = P.PARTY_ID
            WHERE MP.PARTY_ID_TO = :partyId
              AND MP.IS_DELETED IS NULL
              AND (:isNotification = false OR MP.IS_READ = 'N')
            ORDER BY M.MESSAGE_ID DESC
            """, 
            countQuery = """
            SELECT COUNT(*) FROM MESSAGE M 
            JOIN MESSAGE_PARTY MP ON M.MESSAGE_ID = MP.MESSAGE_ID
            WHERE MP.PARTY_ID_TO = :partyId 
              AND MP.IS_DELETED IS NULL
              AND (:isNotification = false OR MP.IS_READ = 'N')
            """,
            nativeQuery = true)
    Page<Object[]>  getInboxMessages(@Param("partyId") String partyId, @Param("isNotification") boolean isNotification, Pageable pageable);

        @Query(value = """
            SELECT 
                M.MESSAGE_ID AS messageId,
                M.SUBJECT AS subject,
                MP.PARTY_ID_TO AS partyId,
                DATE_FORMAT(M.FROM_DATE, '%d/%m/%y') AS fromDate,
	            DATE_FORMAT(M.FROM_DATE, '%h:%i %p') AS fromTime,
                M.DESCRIPTION AS description,
                U.USER_LOGIN_ID AS userLoginId,
                P.FIRST_NAME AS firstName,
                P.LAST_NAME AS lastName
            FROM MESSAGE M
            JOIN MESSAGE_PARTY MP ON M.MESSAGE_ID = MP.MESSAGE_ID
            JOIN USER_LOGIN U ON MP.PARTY_ID_TO = U.PARTY_ID
            JOIN PERSON P ON MP.PARTY_ID_TO = P.PARTY_ID
            WHERE M.PARTY_ID_FROM = :partyId
              AND M.IS_DELETED_MESSAGE IS NULL
            ORDER BY M.MESSAGE_ID DESC
            """, 
            countQuery = """
            SELECT COUNT(*) FROM MESSAGE M
            JOIN MESSAGE_PARTY MP ON M.MESSAGE_ID = MP.MESSAGE_ID
            WHERE M.PARTY_ID_FROM = :partyId AND M.IS_DELETED_MESSAGE IS NULL
            """,
            nativeQuery = true)
        Page<Object[]> getSentMessages(@Param("partyId") String partyId, Pageable pageable);
        
        @Query("SELECT m FROM Message m WHERE m.messageId IN :messageIds")
        List<Message> findByMessageIdIn(@Param("messageIds") List<String> messageIds);

        @Query("SELECT mp FROM MessageParty mp WHERE mp.message.messageId IN :messageIds")
        List<MessageParty> findMessagePartiesByMessageIds(@Param("messageIds") List<String> messageIds);

        @Modifying
        @Transactional
        @Query("UPDATE MessageParty mp SET mp.isDeleted = 'Y' WHERE mp.message.messageId IN :messageIds")
        void markMessagePartyAsDeleted(@Param("messageIds") List<String> messageIds);
                                                                          
        @Modifying
        @Transactional
        @Query("UPDATE Message m SET m.isDeletedMessage = 'Y' WHERE m.messageId IN :messageIds")
        void markMessageAsDeleted(@Param("messageIds") List<String> messageIds);

        @Modifying
        @Transactional
        @Query("DELETE FROM MessageParty mp WHERE mp.message.messageId IN :messageIds")
        void deleteMessagePartiesByMessageIds(@Param("messageIds") List<String> messageIds);

        @Modifying
        @Transactional
        @Query("DELETE FROM Message m WHERE m.messageId IN :messageIds")
        void deleteMessagesByMessageIds(@Param("messageIds") List<String> messageIds);

        @Query(value = "SELECT MESSAGE_ID FROM MESSAGE_PARTY WHERE PARTY_ID_TO = :partyId", nativeQuery = true)
        List<String> findMessageIdsByPartyIdTo(@Param("partyId") String partyId);
        
        @Query(value = "SELECT MESSAGE_ID FROM MESSAGE WHERE PARTY_ID_FROM = :partyId", nativeQuery = true)
        List<String> findMessageIdsByPartyIdFrom(@Param("partyId") String partyId);


        // Sent Messages Query
        @Query(value = "SELECT m.MESSAGE_ID, mp.PARTY_ID_TO AS partyId, m.SUBJECT, m.DESCRIPTION, " +
                       "       DATE_FORMAT(m.FROM_DATE, '%Y-%m-%d %H:%i:%s') AS fromDate, " +
                       "       u.USER_LOGIN_ID, p.FIRST_NAME, p.LAST_NAME " +
                       "FROM MESSAGE m " +
                       "JOIN MESSAGE_PARTY mp ON m.MESSAGE_ID = mp.MESSAGE_ID " +
                       "JOIN USER_LOGIN u ON mp.PARTY_ID_TO = u.PARTY_ID " +
                       "JOIN PERSON p ON mp.PARTY_ID_TO = p.PARTY_ID " +
                       "WHERE m.MESSAGE_ID = :messageId",
               nativeQuery = true)
        MessageViewDTO findSentMessageById(@Param("messageId") String messageId);

        // Inbox Messages Query
        @Query(value = "SELECT m.MESSAGE_ID, m.PARTY_ID_FROM AS partyId, m.SUBJECT, m.DESCRIPTION, " +
                       "       DATE_FORMAT(m.FROM_DATE, '%Y-%m-%d %H:%i:%s') AS fromDate, " +
                       "       u.USER_LOGIN_ID, p.FIRST_NAME, p.LAST_NAME " +
                       "FROM MESSAGE m " +
                       "JOIN USER_LOGIN u ON m.PARTY_ID_FROM = u.PARTY_ID " +
                       "JOIN PERSON p ON m.PARTY_ID_FROM = p.PARTY_ID " +
                       "WHERE m.MESSAGE_ID = :messageId",
               nativeQuery = true)
        MessageViewDTO findInboxMessageById(@Param("messageId") String messageId);
            
            
        @Modifying
        @Query("UPDATE MessageParty mp SET mp.isRead = 'Y' WHERE mp.message.messageId IN :messageIds AND mp.isRead = 'N'")
        int updateIsReadIfNotRead(@Param("messageIds") List<String> messageIds);
        
        @Query(value = """
        	    SELECT COUNT(MESSAGE_PARTY_ID) 
        	    FROM MESSAGE_PARTY 
        	    WHERE IS_READ = 'N' 
        	      AND (IS_DELETED IS NULL OR IS_DELETED != 'Y') 
        	      AND PARTY_ID_TO = :partyId
        	    """, nativeQuery = true)
        long countUnreadMessages(@Param("partyId") String partyId);
        
        @Query(value = """
        	    SELECT 
        	        M.MESSAGE_ID AS messageId,
        	        M.SUBJECT AS subject,
        	        M.PARTY_ID_FROM AS partyId,
        	        DATE_FORMAT(M.FROM_DATE, '%d/%m/%y') AS fromDate,
        	        DATE_FORMAT(M.FROM_DATE, '%h:%i %p') AS fromTime,
        	        M.DESCRIPTION AS description,
        	        M.IMPORT_STATUS AS importStatus,
        	        M.IMPORT_VISIT_ID AS importVisitId,
        	        M.OLD_PARTY_ID AS oldPartyId,
        	        U.USER_LOGIN_ID AS userLoginId,
        	        MP.IS_READ AS isRead,
        	        P.FIRST_NAME AS firstName,
        	        P.LAST_NAME AS lastName,
        	        MP.ALLOW_REPLY AS allowReply
        	    FROM MESSAGE M
        	    JOIN MESSAGE_PARTY MP ON M.MESSAGE_ID = MP.MESSAGE_ID
        	    JOIN USER_LOGIN U ON M.PARTY_ID_FROM = U.PARTY_ID
        	    JOIN PERSON P ON M.PARTY_ID_FROM = P.PARTY_ID
        	    WHERE M.MESSAGE_ID = :messageId
        	      AND MP.PARTY_ID_TO = :partyId
        	      AND MP.IS_DELETED IS NULL
        	    LIMIT 1
        	    """, nativeQuery = true)
        List<Object[]> getSingleInboxMessage(@Param("messageId") String messageId, @Param("partyId") String partyId);

}

