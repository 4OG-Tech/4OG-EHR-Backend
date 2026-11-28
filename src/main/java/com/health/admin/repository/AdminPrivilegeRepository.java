package com.health.admin.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.health.model.entity.AdminUserList;

import java.util.List;

@Repository
public interface AdminPrivilegeRepository extends JpaRepository<AdminUserList, String> {

	@Query("""
	       SELECT a.userLoginId, a.password, a.authorizeStatus, a.createdStamp
	       FROM AdminUserList a
	       WHERE a.password IS NOT NULL
	       AND (:authorizeStatus IS NULL OR a.authorizeStatus = :authorizeStatus)
	       ORDER BY a.createdStamp DESC
	       """)
	Page<Object[]> findPrivileges(
	        @Param("authorizeStatus") String authorizeStatus,
	        Pageable pageable);

    @Query(value = """
            SELECT USER_LOGIN_ID, AUTHORIZE_STATUS
            FROM ADMIN_USER_LIST
            WHERE (:authorizeStatus IS NULL OR AUTHORIZE_STATUS = :authorizeStatus)
            ORDER BY USER_LOGIN_ID ASC
            """, nativeQuery = true)
    List<Object[]> findPrivilegesForExport(
            @Param("authorizeStatus") String authorizeStatus);
}
