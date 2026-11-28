package com.health.model.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.sql.Timestamp;

@Entity
@EntityListeners(AuditingEntityListener.class)
@EqualsAndHashCode(callSuper = true)
@Table(name = "DATA_RESOURCE")
@Data
public class DataResource extends Auditable {

    @Id
    @Column(name = "DATA_RESOURCE_ID", nullable = false, length = 20)
    private String dataResourceId;

    @Column(name = "DATA_RESOURCE_TYPE_ID", length = 20)
    private String dataResourceTypeId;

    @Column(name = "DATA_TEMPLATE_TYPE_ID", length = 20)
    private String dataTemplateTypeId;

    @Column(name = "DATA_CATEGORY_ID", length = 20)
    private String dataCategoryId;

    @Column(name = "DATA_SOURCE_ID", length = 20)
    private String dataSourceId;

    @Column(name = "STATUS_ID", length = 20)
    private String statusId;

    @Column(name = "DATA_RESOURCE_NAME", length = 100)
    private String dataResourceName;

    @Column(name = "LOCALE_STRING", length = 10)
    private String localeString;

    @Column(name = "MIME_TYPE_ID", length = 60)
    private String mimeTypeId;

    @Column(name = "OBJECT_INFO", length = 255)
    private String objectInfo;

    @Column(name = "RELATED_DETAIL_ID", length = 20)
    private String relatedDetailId;

    @Column(name = "IS_PUBLIC", length = 1)
    private String isPublic;

    @Column(name = "CREATED_DATE")
    private Timestamp createdDate;

    @Column(name = "CREATED_BY_USER_LOGIN", length = 250)
    private String createdByUserLogin;

    @Column(name = "LAST_MODIFIED_DATE")
    private Timestamp lastModifiedDate;

    @Column(name = "LAST_MODIFIED_BY_USER_LOGIN", length = 250)
    private String lastModifiedByUserLogin;

    @ManyToOne
    @JoinColumn(name = "STATUS_ID", insertable = false, updatable = false)
    private StatusItem statusItem;

    @ManyToOne
    @JoinColumn(name = "CREATED_BY_USER_LOGIN", insertable = false, updatable = false)
    private UserLogin createdByUser;

    @ManyToOne
    @JoinColumn(name = "LAST_MODIFIED_BY_USER_LOGIN", insertable = false, updatable = false)
    private UserLogin lastModifiedByUser;

}