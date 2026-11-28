package com.health.jasper.services;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.sql.Connection;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import com.health.constants.AppConstants;
import com.health.constants.ResponseMessage;
import com.health.exception.GlobalException;
import com.health.external.service.SmsService;
import com.health.jasper.dto.ResportDTO;
import com.health.patient.repository.InpatientAdmissionTrackRepository;
import com.health.settings.service.SettingsService;
import com.health.util.CurrentUserUtils;
import com.health.util.Utils;
import lombok.RequiredArgsConstructor;
import javax.sql.DataSource;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.export.HtmlExporter;
import net.sf.jasperreports.engine.export.JRCsvExporter;
import net.sf.jasperreports.engine.util.JRLoader;
import net.sf.jasperreports.export.SimpleExporterInput;
import net.sf.jasperreports.export.SimpleHtmlExporterOutput;
import net.sf.jasperreports.export.SimpleHtmlReportConfiguration;
import net.sf.jasperreports.export.SimpleWriterExporterOutput;
import net.sf.jasperreports.engine.DefaultJasperReportsContext;
import net.sf.jasperreports.engine.JREmptyDataSource;
import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JRPropertiesUtil;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final DataSource dataSource;
    private final SettingsService settingsService;
    private final InpatientAdmissionTrackRepository inpatientAdmissionTrackRepository;
    
	private static final String ENTERPRISE = "ENTERPRISE";
	
	private static final String REPORT_BASE_PATH = "/reports/";
	private static final String COMMON_SUBREPORT_PATH = "/reports/commonTemplateSubreports/";
	private static final String BRAND_LOGO = "/reports/75Hlogo.png";
    
    
    private static final Set<String> ADMIN_REPORTS = Set.of("billingSummaryReport", "appointmentSummaryReport", "visitSummaryReport",
            "medicationListReport", "appointmentDetailsReport", "bookedAppointmentReport","patientBillingReport");
    
    private static final Set<String> PATIENT_REPORTS = Set.of("patientClinicalDetailsReport","patientListReport", "patientDischargeSummaryREPORT","roomsAndBedsReport","claims", "patientStickerReport");

    private static final Set<String> PATIENT_EHR_REPORTS = Set.of("prescriptionReport", "testOrderReport", "vaccineReport");
    
    private static final Logger log = LoggerFactory.getLogger(SmsService.class);

    
    //processRequest
//    public ResponseEntity<byte[]> processRequest(ResportDTO dto) throws IOException {
//    	
//    	ByteArrayOutputStream baos = new ByteArrayOutputStream();
//        ByteArrayOutputStream htmlOutputStream = new ByteArrayOutputStream();
//        
//        log.info("report 1");
//        validateReport(dto.getReportName());
//        
//        byte[] brandLogo = null;
//        
//        if(CurrentUserUtils.getPlan().contains(ENTERPRISE)) {
//        	String logoToggle = userSettingRepository.findByPartyIdAndSettingTypeId(CurrentUserUtils.getParentId(), "brand_enable");
//  		  if(!Utils.isEmpty(logoToggle) && logoToggle.equals("true")) {
//  			 ResponseEntity <byte[]> brandLogoByte = settingsService.getImage(AppConstants.BRANDLOGO, null);
//  			brandLogo = brandLogoByte.getBody();
//            if(Utils.isEmpty(brandLogo)) {
//                brandLogo = ReportService.class.getResourceAsStream(BRAND_LOGO).readAllBytes();
//            }
//  		  }
//  		  else {
//  			brandLogo = ReportService.class.getResourceAsStream(BRAND_LOGO).readAllBytes();
//  		  }
//        }
//        else {
//            brandLogo = ReportService.class.getResourceAsStream(BRAND_LOGO).readAllBytes();
//        }
//        
//        log.info("report 2");
//        
//        if(ADMIN_REPORTS.contains(dto.getReportName())) {log.info("report 3");
//        	return processRegularReport(dto, baos, htmlOutputStream,brandLogo);
//        }
//        else if(PATIENT_REPORTS.contains(dto.getReportName())) {log.info("report 4");
//        	return processLandscapeReport(dto, baos, htmlOutputStream, brandLogo);
//        }
//        else if(PATIENT_EHR_REPORTS.contains(dto.getReportName())) {log.info("report 5");
//        	return processCommonTemplateReport(dto, baos, htmlOutputStream, brandLogo);
//        }
//        else {
//        	throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Unsupported report Name: "+dto.getReportName());
//        }
//    	
//    }
    
public ResponseEntity<byte[]> processRequest(ResportDTO dto) throws IOException {
        
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ByteArrayOutputStream htmlOutputStream = new ByteArrayOutputStream();
        
        log.info("report 1");
        validateReport(dto.getReportName());
        
        byte[] brandLogo = null;

        // Get showLogoPrint setting based on hierarchy (user's own config or owner's config)
        boolean showLogoPrint = settingsService.getShowLogoPrintForReport(CurrentUserUtils.getPartyId());

        if (showLogoPrint) {
            if(CurrentUserUtils.getPlan().contains(ENTERPRISE)) {
                // Get logo based on hierarchy (user's own logo or owner's logo)
                ResponseEntity<byte[]> brandLogoByte = settingsService.getLogoWithFallback(CurrentUserUtils.getPartyId());
                brandLogo = brandLogoByte.getBody();
                if(Utils.isEmpty(brandLogo)) {
                    brandLogo = ReportService.class.getResourceAsStream(BRAND_LOGO).readAllBytes();
                }
            } else {
                brandLogo = ReportService.class.getResourceAsStream(BRAND_LOGO).readAllBytes();
            }
        } else {
            brandLogo = ReportService.class.getResourceAsStream(BRAND_LOGO).readAllBytes();
        }
        
        log.info("report 2");
        
        if(ADMIN_REPORTS.contains(dto.getReportName())) {
            log.info("report 3");
            return processRegularReport(dto, baos, htmlOutputStream, brandLogo);
        } else if(PATIENT_REPORTS.contains(dto.getReportName())) {
            log.info("report 4");
            return processLandscapeReport(dto, baos, htmlOutputStream, brandLogo);
        } else if(PATIENT_EHR_REPORTS.contains(dto.getReportName())) {
            log.info("report 5");
            return processCommonTemplateReport(dto, baos, htmlOutputStream, brandLogo);
        } else {
            throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Unsupported report Name: "+dto.getReportName());
        }
    }

//	public ResponseEntity<byte[]> processRegularReport(
//    		ResportDTO dto,
//            ByteArrayOutputStream baos,
//            ByteArrayOutputStream htmlOutputStream, 
//            byte[] brandLogo
//    ) {
//	    log.info("report 6");
//    	String reportName = dto.getReportName();
//    	String exportType = dto.getExportType();
//    	
//        try (Connection con = dataSource.getConnection()) {
//        	
//            // Adjust report name if it's a CSV export
//            if ("billingSummaryReport".equals(reportName) && "CSV".equalsIgnoreCase(exportType)) {
//                reportName = "csvBillingSummaryReport";
//            }
//            
//            log.info("report 7");
//            
//            Map<String, Object> reportParams = buildParamsForReport(dto);
//            
//            
//            InputStream logoStream = new ByteArrayInputStream(brandLogo);
//            reportParams.put("imagePath", logoStream);
//            // Load the main report template
//            JasperReport report = loadReportTemplate(reportName);
//            log.info("report 8");
//            // Check if header and footer should be included
//            boolean isHeaderTemplateReport = isHeaderTemplateReport(reportName);
//
//            if (isHeaderTemplateReport) {log.info("report 9");
//                // Load header and footer templates
//                JasperReport headerReport = loadHeaderFooterReport(getHeaderFooterReportPath(CurrentUserUtils.getPlan(), true));
//                JasperReport footerReport = loadHeaderFooterReport(getHeaderFooterReportPath(CurrentUserUtils.getPlan(), false));
//
//                // Set image paths
//                setReportImagePaths(reportParams);
//
//                // Put header/footer reports into parameters
//                reportParams.put("headerReportPath", headerReport);
//                reportParams.put("footerReportPath", footerReport);
//
//                if ("patientBillingReport".equals(reportName)) {
//                    reportParams.put("subreportpath", "/reports/");
//                }
//            }
//            log.info("report 10");
//            // Fill the report
//            JRPropertiesUtil.getInstance(DefaultJasperReportsContext.getInstance()).setProperty("net.sf.jasperreports.default.font.name", "SansSerif");
//            JasperPrint jasperPrint = JasperFillManager.fillReport(report, reportParams, con);
//
//            // Export the report to the output streams
//            exportReport(jasperPrint, exportType, baos, htmlOutputStream);
//            
//            byte[] reportBytes = baos.toByteArray();
//            log.info("report 11");
//            return ResponseEntity
//                    .ok()
//                    .header("Content-Disposition", getContentDispositionHeader(dto.getReportName(), dto.getExportType()))
//                    .header("Content-Type", getContentType(dto.getExportType()))
//                    .body(reportBytes); 
//
//        } catch (Exception e) {
//            // Log error instead of printing stacktrace
//            throw new RuntimeException("Failed to generate report: " + reportName, e);
//        }
//    }
	
    public ResponseEntity<byte[]> processRegularReport(
            ResportDTO dto,
            ByteArrayOutputStream baos,
            ByteArrayOutputStream htmlOutputStream, 
            byte[] brandLogo
    ) {
        log.info("report 6");
        String reportName = dto.getReportName();
        String exportType = dto.getExportType();
        
        try (Connection con = dataSource.getConnection()) {
            
            if ("billingSummaryReport".equals(reportName) && "CSV".equalsIgnoreCase(exportType)) {
                reportName = "csvBillingSummaryReport";
            }
            
            log.info("report 7");
            
            Map<String, Object> reportParams = buildParamsForReport(dto);
            
            if (brandLogo != null) {
                InputStream logoStream = new ByteArrayInputStream(brandLogo);
                reportParams.put("imagePath", logoStream);
            } else {
                reportParams.put("imagePath", null);
            }
            
            // Load the main report template
            JasperReport report = loadReportTemplate(reportName);
            log.info("report 8");
            
			// Check if header and footer should be included
			boolean isHeaderTemplateReport = isHeaderTemplateReport(reportName);

			if (isHeaderTemplateReport) {
				log.info("report 9");
				// Load header and footer templates
				JasperReport headerReport = loadHeaderFooterReport(getHeaderFooterReportPath(CurrentUserUtils.getPlan(), true));
				JasperReport footerReport = loadHeaderFooterReport(getHeaderFooterReportPath(CurrentUserUtils.getPlan(), false));

				// Set image paths
				setReportImagePaths(reportParams);

				// Put header/footer reports into parameters
				reportParams.put("headerReportPath", headerReport);
				reportParams.put("footerReportPath", footerReport);
				System.out.println("subreport path added"+reportParams.get("headerReportPath"));
				System.out.println("subreport path added"+reportParams.get("footerReportPath"));

				if ("patientBillingReport".equals(reportName)) {
					addSubreportPath(reportParams, "/reports/", reportName);
//					addSubreportPath(reportParams, "/reports/patientBillingSubReport.jasper", reportName);
//					reportParams.put("subreportpath", REPORT_BASE_PATH +"patientBillingSubReport.jasper");
					System.out.println("subreport path added"+reportParams.get("subReportPath"));
//					reportParams.put("subreportpath", loadSubreport(REPORT_BASE_PATH));
				}
			}
			log.info("report 10");
			// Fill the report
			JRPropertiesUtil.getInstance(DefaultJasperReportsContext.getInstance()).setProperty("net.sf.jasperreports.default.font.name", "SansSerif");
			JasperPrint jasperPrint = JasperFillManager.fillReport(report, reportParams, con);

			// Export the report to the output streams
			exportReport(jasperPrint, exportType, baos, htmlOutputStream);
			
			byte[] reportBytes = baos.toByteArray();
			log.info("report 11");
			return ResponseEntity
					.ok()
					.header("Content-Disposition", getContentDispositionHeader(dto.getReportName(), dto.getExportType()))
					.header("Content-Type", getContentType(dto.getExportType()))
					.body(reportBytes); 

		} catch (Exception e) {
			// Log error instead of printing stacktrace
			throw new RuntimeException("Failed to generate report: " + reportName, e);
		}
	}
    
    
	public ResponseEntity<byte[]> processLandscapeReport(
	        ResportDTO dto,
	        ByteArrayOutputStream baos,
	        ByteArrayOutputStream htmlOutputStream,
	        byte[] brandLogo
	) {
	    String reportName = dto.getReportName();
	    String exportType = dto.getExportType();
	    boolean isNoVisitId = false;

	    try (Connection con = dataSource.getConnection()) {
	        // Load the main report
	        JasperReport report = loadReportTemplate(reportName);

	        // Load header/footer based on user plan
	        JasperReport headerReport = loadHeaderFooterReport(getLandscapeHeaderFooterReportPath(CurrentUserUtils.getPlan(), true));
	        JasperReport footerReport = loadHeaderFooterReport(getLandscapeHeaderFooterReportPath(CurrentUserUtils.getPlan(), false));

	        // Build report parameters
	        Map<String, Object> reportParams = buildParamsForReport(dto);

	        if (brandLogo != null) {
                InputStream logoStream = new ByteArrayInputStream(brandLogo);
                reportParams.put("imagePath", logoStream);
            } else {
                reportParams.put("imagePath", null);
            }

	        // Set additional header/footer and image path
	        reportParams.put("headerReportPath", headerReport);
	        reportParams.put("footerReportPath", footerReport);
	        setReportImagePaths(reportParams);

	        // Handle subreports by report name
	        switch (reportName) {
	            case "patientClinicalDetailsReport":
	                //reportParams.put("subReportPath", "/reports/patientClinicalDetailsSubreport/");
	                addSubreportPath(reportParams, "/reports/patientClinicalDetailsSubreport/", reportName);
	                System.out.println("subreport path added"+reportParams.get("subReportPath"));
	                break;
	            case "patientListReport":
//	                reportParams.put("subreportpath", "/reports/");
	                URL subreportDir = getClass().getResource(REPORT_BASE_PATH);
	                reportParams.put("subreportpath", subreportDir != null ? subreportDir.toString() : "");
	                break;
	            case "patientDischargeSummaryREPORT":
	            	addSubreportPath(reportParams, "/reports/patientDischargeSummarySubreports/", reportName);
		            break;
	            case "claims":
	                addSubreportPath(reportParams, "/reports/commonTemplateSubreports/", reportName);
	               break;
	            case "patientStickerReport":
	               break;
	        }
	        if(reportName.equals("patientDischargeSummaryREPORT")) {
	        	List<String> visitIds = inpatientAdmissionTrackRepository.findVisitIdByAdmissionId(dto.getAdmissionId());
	        	if (visitIds == null || visitIds.isEmpty()) {
	        		isNoVisitId = true;
	        		throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Create Visit for this Admission to generate Discharge Summary Report.");
	        	}
	        }
	        
	        JRPropertiesUtil propertiesUtil = JRPropertiesUtil.getInstance(DefaultJasperReportsContext.getInstance());
	        propertiesUtil.setProperty("net.sf.jasperreports.default.font.name", "SansSerif");
 
	        // Enable subreport overflow handling
	        propertiesUtil.setProperty("net.sf.jasperreports.subreport.overflow.enabled", "true");
	        propertiesUtil.setProperty("net.sf.jasperreports.print.keep.full.text", "true");
 

	        // Set fallback font globally
//	        JRPropertiesUtil.getInstance(DefaultJasperReportsContext.getInstance()).setProperty("net.sf.jasperreports.default.font.name", "SansSerif");

	        // Fill the report
	        JasperPrint jasperPrint = JasperFillManager.fillReport(report, reportParams, con);

	        // Export the report
	        exportReport(jasperPrint, exportType, baos, htmlOutputStream);

	        byte[] reportBytes = baos.toByteArray();

	        // Build the response
	        return ResponseEntity
	                .ok()
	                .header("Content-Disposition", getContentDispositionHeader(dto.getReportName(), dto.getExportType()))
	                .header("Content-Type", getContentType(dto.getExportType()))
	                .body(reportBytes);

	    } catch (Exception e) {
	    	if(isNoVisitId) {
	    		throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST, "Create Visit for this Admission to generate Discharge Summary Report.");
	    	}else {		
	    		throw new RuntimeException("Error processing landscape report: " + reportName, e);
	    	}
	    }
	}
	
	private void addSubreportPath(Map<String, Object> params, String path, String reportName) {
	    URL dir = getClass().getResource(path);
	    if (dir != null) {
	        params.put("subReportPath", dir.toString());
	    } else {
	        throw new RuntimeException("Subreport path not found for " + reportName);
	    }
	}

	

	private static String getLandscapeHeaderFooterReportPath(String loginUserPlan, boolean isHeader) {
	    String plan = (loginUserPlan != null) ? loginUserPlan.toUpperCase() : "";

	    if (plan.contains(ENTERPRISE)) {
	        return REPORT_BASE_PATH + (isHeader ? "enterpriseLandscapeHeaderReport.jasper" : "LandscapeFooterReport.jasper");
	    } else if (plan.contains("BASIC")) {
	        return REPORT_BASE_PATH + (isHeader ? "basicLandscapeHeaderReport.jasper" : "LandscapeFooterReport.jasper");
	    } else {
	        // Default or PREMIUM
	        return REPORT_BASE_PATH + (isHeader ? "premiumLandscapeHeaderReport.jasper" : "LandscapeFooterReport.jasper");
	    }
	}
	
	public ResponseEntity<byte[]> processCommonTemplateReport(
	        ResportDTO dto,
	        ByteArrayOutputStream baos,
	        ByteArrayOutputStream htmlOutputStream,
	        byte[] brandLogo
	) {
	    String reportName = dto.getReportName();
	    String exportType = dto.getExportType();

	    try (Connection con = dataSource.getConnection()) {
	        // Load main report
	        JasperReport report = loadReportTemplate(reportName);

	        // Load header and footer based on user plan
	        JasperReport headerReport = loadHeaderFooterReport(getCommonTemplateHeaderFooterPath(CurrentUserUtils.getPlan(), true));
	        JasperReport footerReport = loadHeaderFooterReport(getCommonTemplateHeaderFooterPath(CurrentUserUtils.getPlan(), false));

	        // Build report parameters
	        Map<String, Object> reportParams = buildParamsForReport(dto);

//	        // Set brand logo
//	        InputStream logoStream = new ByteArrayInputStream(brandLogo);
//	        reportParams.put("imagePath", logoStream);
	        
//	        if(CurrentUserUtils.getPlan().contains("BASIC") && dto.getHideLogo() != null && dto.getHideLogo().equalsIgnoreCase("true")) {
//	            reportParams.put("imagePath", brandLogo);
//	        } else {
//	            InputStream logoStream = new ByteArrayInputStream(brandLogo);
//	            reportParams.put("imagePath", logoStream);
//	        }
	        
	        if (brandLogo != null) {
	            InputStream logoStream = new ByteArrayInputStream(brandLogo);
	            reportParams.put("imagePath", logoStream);
	        } else {
	            reportParams.put("imagePath", null);
	        }

	        // Header/footer and image path setup
	        reportParams.put("headerReportPath", headerReport);
	        reportParams.put("footerReportPath", footerReport);
//	    	if(CurrentUserUtils.getPlan().contains("BASIC")) {
//	    		setReportImagePathsBasic(reportParams);
//	        }else {
//	        	setReportImagePaths(reportParams);
//	        }
	        
	        setReportImagePaths(reportParams);

	        // Load subreports if needed
	        loadCommonTemplateSubreports(reportName, reportParams);

	        // Set default font
	        JRPropertiesUtil.getInstance(DefaultJasperReportsContext.getInstance())
	                .setProperty("net.sf.jasperreports.default.font.name", "SansSerif");

	        // Generate report
	        JasperPrint jasperPrint = JasperFillManager.fillReport(report, reportParams, con);

	        // Export report to streams
	        exportReport(jasperPrint, exportType, baos, htmlOutputStream);

	        byte[] reportBytes = baos.toByteArray();

	        return ResponseEntity
	                .ok()
	                .header("Content-Disposition", getContentDispositionHeader(dto.getReportName(), dto.getExportType()))
	                .header("Content-Type", getContentType(dto.getExportType()))
	                .body(reportBytes);

	    } catch (Exception e) {
	        throw new RuntimeException("Error processing the common template report: " + reportName, e);
	    }
	}
	
	private static String getCommonTemplateHeaderFooterPath(String loginUserPlan, boolean isHeader) {
	    String plan = (loginUserPlan != null) ? loginUserPlan.toUpperCase() : "";

	    if (plan.contains(ENTERPRISE)) {
	        return REPORT_BASE_PATH + (isHeader 
	            ? "enterprisePrescriptionLandscapeHeader.jasper" 
	            : "LandscapeFooterReport.jasper");
	    } else if (plan.contains("BASIC")) {
	        return REPORT_BASE_PATH + (isHeader 
	            ? "basicPrescriptionHeaderReport.jasper" 
	            : "basicFooterReport.jasper");
	    }

	    return REPORT_BASE_PATH + (isHeader 
	        ? "prescriptionLandscapeHeader.jasper" 
	        : "LandscapeFooterReport.jasper");
	}

	private static void loadCommonTemplateSubreports(String reportName, Map<String, Object> reportParams) throws JRException {
	    switch (reportName) {
	        case "prescriptionReport":
	            reportParams.put("subReportPath", loadSubreport(COMMON_SUBREPORT_PATH + "medicationSubreport.jasper"));
	            break;
	        case "testOrderReport":
	            reportParams.put("subReportPath", loadSubreport(COMMON_SUBREPORT_PATH + "testOrderSubREPORT.jasper"));
	            break;
	        case "vaccineReport":
	            reportParams.put("subReportPath", loadSubreport(COMMON_SUBREPORT_PATH + "vaccineSubreport.jasper"));
	            break;
	        default:
	            throw new IllegalArgumentException("Unsupported common template report: " + reportName);
	    }

	    // Shared subreports across all 3 types
	    reportParams.put("visitReasonSubreportPath", loadSubreport(COMMON_SUBREPORT_PATH + "visitReasonSubreport.jasper"));
	    reportParams.put("notesSubreportPath", loadSubreport(COMMON_SUBREPORT_PATH + "notesSubreport.jasper"));
	}
	
	private static JasperReport loadSubreport(String path) throws JRException {
	    try (InputStream stream = ReportService.class.getResourceAsStream(path)) {
	        if (stream == null) {
	            throw new IllegalArgumentException("Subreport not found at path: " + path);
	        }
	        return (JasperReport) JRLoader.loadObject(stream);
	    } catch (IOException e) {
	        throw new RuntimeException("Failed to close subreport stream: " + path, e);
	    }
	}

    
    
    private static JasperReport loadReportTemplate(String reportName) throws JRException, IOException {
		try (InputStream reportStream = ReportService.class
			.getResourceAsStream("/reports/" + reportName + ".jasper")) {
			if (reportStream == null) {
				throw new RuntimeException("Report file not found: " + reportName);
			}
			return (JasperReport) JRLoader.loadObject(reportStream);
		}
	}
    
    private static boolean isHeaderTemplateReport(String reportName) {
		String[] headerTemplateReportNames = {
			"billingSummaryReport", "appointmentSummaryReport", "visitSummaryReport", "medicationListReport",
			"appointmentDetailsReport", "bookedAppointmentReport", "csvBillingSummaryReport","patientBillingReport"
		};
		return Arrays.asList(headerTemplateReportNames).contains(reportName);
	}
    
    private static String getHeaderFooterReportPath(String loginUserPlan, boolean isHeader) {
	    if (loginUserPlan != null) {
	        if (loginUserPlan.contains(ENTERPRISE)) {
	            return isHeader ? "/reports/enterpriseHeaderReport.jasper" : "/reports/LandscapeFooterReport.jasper";
	        } else if (loginUserPlan.contains("BASIC")) {
	            return isHeader ? "/reports/basicHeaderReport.jasper" : "/reports/LandscapeFooterReport.jasper";
	        }
	    }
	    return isHeader ? "/reports/premiumHeaderReport.jasper" : "/reports/LandscapeFooterReport.jasper";
	}
    
    private static JasperReport loadHeaderFooterReport(String reportPath) throws JRException, IOException {
		try (InputStream reportStream = ReportService.class.getResourceAsStream(reportPath)) {
			if (reportStream == null) {
				throw new GlobalException(ResponseMessage.RESOURCE_NOT_FOUND,"Report file not found: " + reportPath);
			}
			return (JasperReport) JRLoader.loadObject(reportStream);
		}
	}
    
    private static void setReportImagePaths(Map<String, Object> reportParams) {
    	reportParams.put("mailimagePath", ReportService.class.getResource("/reports/mail.png").toString());
        reportParams.put("phonemailPath", ReportService.class.getResource("/reports/phone.png").toString());	
    }
    
//    private static void setReportImagePathsBasic(Map<String, Object> reportParams) {
//        try {
//            InputStream mailImageStream = ReportService.class.getResourceAsStream("/reports/mail.png");
//            InputStream phoneImageStream = ReportService.class.getResourceAsStream("/reports/phone.png");
//
//            if (mailImageStream != null) {
//                reportParams.put("mailimagePath", mailImageStream);
//            }
//            if (phoneImageStream != null) {
//                reportParams.put("phonemailPath", phoneImageStream);
//            }
//        } catch (Exception e) {
//            throw new RuntimeException("Failed to load image resources", e);
//        }
//    }

    
    private static void exportReport(JasperPrint print, String exportType, ByteArrayOutputStream baos,
    		ByteArrayOutputStream htmlOutputStream) throws JRException, IOException {
    		switch (exportType.toUpperCase()) {
    		case "PDF":
    			JasperExportManager.exportReportToPdfStream(print, baos);
    			break;
    		case "CSV":
    			JRCsvExporter csvExporter = new JRCsvExporter();
    			csvExporter.setExporterInput(new SimpleExporterInput(print));
    			csvExporter.setExporterOutput(new SimpleWriterExporterOutput(baos));
    			csvExporter.exportReport();
    			break;
    		case "HTML":
    			HtmlExporter htmlExporter = new HtmlExporter();
    			htmlExporter.setExporterInput(new SimpleExporterInput(print));
    			htmlExporter.setExporterOutput(new SimpleHtmlExporterOutput(htmlOutputStream));
    			SimpleHtmlReportConfiguration config = new SimpleHtmlReportConfiguration();
    			htmlExporter.setConfiguration(config);
    			htmlExporter.exportReport();
    			break;
    		default:
    			throw new GlobalException(ResponseMessage.BAD_GETWAY,"Unsupported export type: " + exportType);
    		}
    	}
    
    private Map<String, Object> buildParamsForReport(ResportDTO dto) {
        Map<String, Object> params = new HashMap<>();
        params.put("loginUserPlan", CurrentUserUtils.getPlan());
        params.put("timeZone",Utils.getUserTimeZone(dto.getTimeZone()));
        
        ResponseEntity <byte[]> signatureByte = settingsService.getImage(AppConstants.SIGNATURE, null);
        byte[] signature = signatureByte.getBody();
        if(!Utils.isEmpty(signature)) {
            InputStream signStream = new ByteArrayInputStream(signature);
            params.put("signature", signStream);
       }

        switch (dto.getReportName()) {
            case "patientClinicalDetailsReport":
            case "prescriptionReport":
            case "testOrderReport":
            case "vaccineReport":
                params.put("partyId", dto.getPatientPartyId());
                params.put("visitId", dto.getVisitId());
                break;

            case "patientStickerReport":
                params.put("patientId", dto.getPatientPartyId());
                break;

            case "bookedAppointmentReport":
                //String startDate = Utils.convertDateToSQLDateFormat(dto.getFromDate(), CurrentUserUtils.getDateFormat(),java.sql.Date.class).toString();
                params.put("hospitalPartyId", dto.getHospitalPartyId());
                params.put("startFromDate", dto.getFromDate());
                break;

            case "roomsAndBedsReport":
            	params.put("partyIdFrom",CurrentUserUtils.getGrandParentId());
                break;

            case "patientDischargeSummaryREPORT":
                params.put("partyId", dto.getPatientPartyId());
                params.put("admissionId", dto.getAdmissionId());
                break;

            case "patientListReport":
                params.put("partyId", dto.getHospitalPartyId());
                break;

            case "patientBillingReport":
                params.put("partyIdFrom", dto.getHospitalPartyId());
                params.put("invoiceID", dto.getInvoiceId());
                break;
            case "claims":
                params.put("partyId", dto.getPatientPartyId());
                params.put("userPartyId",dto.getUserPartyId());
                break;
            default:
                //String formattedStart = Utils.convertDateToSQLDateFormat(dto.getFromDate(), CurrentUserUtils.getDateFormat(),java.sql.Date.class).toString();
                //String formattedEnd =  Utils.convertDateToSQLDateFormat(dto.getToDate(), CurrentUserUtils.getDateFormat(),java.sql.Date.class).toString();
                
                params.put("startFromDate", dto.getFromDate());
                params.put("endToDate", dto.getToDate());
                params.put("partyId", dto.getPatientPartyId());
                params.put("partyIdFrom", dto.getUserPartyId());
                params.put("hospitalPartyId", dto.getHospitalPartyId());
        }
        return params;
    }
    
    private String getContentType(String exportType) {
        return switch (exportType.toUpperCase()) {
            case "PDF" -> "application/pdf";
            case "CSV" -> "text/csv";
            case "HTML" -> "text/html";
            default -> throw new GlobalException(ResponseMessage.BAD_CLIENT_REQUEST,"Unsupported export type: " + exportType);
        };
    }

    private String getContentDispositionHeader(String reportName, String exportType) {
        return switch (exportType.toUpperCase()) {
            case "CSV" -> "attachment; filename=\"" + reportName + ".csv\"";
            case "PDF", "HTML" -> "inline; filename=\"" + reportName + "." + exportType.toLowerCase() + "\"";
            default -> "attachment; filename=\"" + reportName + "\"";
        };
    }


    public byte[] generateReport(String jrxmlPath, Map<String, Object> parameters) throws Exception {
        // Load and compile the JRXML file
        InputStream reportStream = getClass().getResourceAsStream(jrxmlPath);
        JasperReport jasperReport = JasperCompileManager.compileReport(reportStream);
        
        JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, new JREmptyDataSource());

        // Fill the report with data using a JDBC connection
        try (Connection connection = dataSource.getConnection();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

           // JasperPrint jasperPrint = JasperFillManager.fillReport(jasperReport, parameters, connection);
        	

            // Export report to ByteArrayOutputStream
            JasperExportManager.exportReportToPdfStream(jasperPrint, outputStream);

            return outputStream.toByteArray();
        }
    }
    
    private void validateReport(String report) {
        if(!CurrentUserUtils.getPlan().contains(ENTERPRISE) && Set.of("patientDischargeSummaryREPORT", "roomsAndBedsReport","claims").contains(report)) {
           throw new GlobalException(ResponseMessage.PLAN_RESTRICTED);
        }
        if(Set.of(AppConstants.FRONT_OFFICE_ROLE, AppConstants.LAB_ROLE, AppConstants.PHARMACY_ROLE, AppConstants.PATIENT_ROLE).contains(CurrentUserUtils.getRole()) && !report.equalsIgnoreCase("patientStickerReport")) {
            throw new GlobalException(ResponseMessage.INSUFFICIENT_PRIVILEGES);
        }
    }
}
