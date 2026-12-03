package com.cubesofttech.action;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.log4j.Logger;
import org.apache.struts2.ServletActionContext;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.beans.factory.annotation.Autowired;

import com.cubesofttech.dao.InternReviewDAO;
import com.cubesofttech.dao.JobApplicationDAO;
import com.cubesofttech.dao.JobDAO;
import com.cubesofttech.model.Job;
import com.cubesofttech.model.JobApplication;
import com.cubesofttech.model.Testimonial;
import com.cubesofttech.system.Constant;
import com.cubesofttech.util.ArticleHtmlSanitizer;
import com.cubesofttech.util.FileUtil;
import com.cubesofttech.util.FlashScope;
import com.cubesofttech.util.FormSubmitFailure;
import com.cubesofttech.util.JobDescriptionSectionRebuilder;
import com.cubesofttech.util.RewriteFilter;
import com.cubesofttech.util.StringUtil;
import com.cubesofttech.mail.EmailService;
import com.cubesofttech.validation.ContactFormValidator;
import com.cubesofttech.validation.ValidationResult;
import com.opensymphony.xwork2.ActionSupport;

public class CareersAction extends ActionSupport {
	public static final String REDESIGN = "redesign";
	public static final String INVALID_JOB = "invalidJob";
	public static final String SEND_JOB_FAILED = "sendJobFailed";

	// Matches struts.multipart.maxSize in actionfront.xml.
	private static final long MAX_RESUME_FILE_SIZE = 30_000_000L;
	private static final String[] ALLOWED_RESUME_EXTENSIONS = { "pdf", "doc", "docx" };
	// Intern review page: 3 rows of the 2-column card grid.
	private static final int INTERN_REVIEW_PAGE_SIZE = 6;
	// Sentinel for "..." in the pagination page-number list (same value as BlogAction.PAGE_ELLIPSIS).
	private static final int PAGE_ELLIPSIS = -1;


	Logger log = Logger.getLogger(getClass());
	HttpServletRequest request = ServletActionContext.getRequest();
	HttpServletResponse response = ServletActionContext.getResponse();

	@Autowired
	private JobDAO jobDAO;

	@Autowired
	private JobApplicationDAO jobApplicationDAO;

	@Autowired
	private InternReviewDAO internReviewDAO;

	@Autowired
	private EmailService emailService;

	@Autowired
	private Constant constant;

	private String contactName;
	private String contactEmail;
	private String contactTel;
	private String contactPosition;
	private String contactMessage;
	private File contactFile;
	private String contactFileName;
	private String jobId;
	// Job detail page's own URL, so sendEmailJob() can redirect back to it.
	private String jobUrl;
	// Intern review page number, 1-based; upper-bound clamp happens in internReview().
	private int page = 1;

	public int getPage() {
		return page;
	}

	public void setPage(int page) {
		this.page = page < 1 ? 1 : page;
	}

	public String getJobId() {
		return jobId;
	}

	public void setJobId(String jobId) {
		this.jobId = jobId;
	}

	public String getJobUrl() {
		return jobUrl;
	}

	public void setJobUrl(String jobUrl) {
		this.jobUrl = jobUrl;
	}

	public String getContactName() {
		return contactName;
	}

	public void setContactName(String contactName) {
		this.contactName = contactName;
	}

	public String getContactEmail() {
		return contactEmail;
	}

	public void setContactEmail(String contactEmail) {
		this.contactEmail = contactEmail;
	}

	public String getContactTel() {
		return contactTel;
	}

	public void setContactTel(String contactTel) {
		this.contactTel = contactTel;
	}

	public String getContactPosition() {
		return contactPosition;
	}

	public void setContactPosition(String contactPosition) {
		this.contactPosition = contactPosition;
	}

	public String getContactMessage() {
		return contactMessage;
	}

	public void setContactMessage(String contactMessage) {
		this.contactMessage = contactMessage;
	}
	
	public File getContactFile() {
		return contactFile;
	}

	public void setContactFile(File contactFile) {
		this.contactFile = contactFile;
	}
	
	public String getContactFileName() {
		return contactFileName;
	}

	public void setContactFileName(String contactFileName) {
		this.contactFileName = contactFileName;
	}

	public String init() {
		try {
			List<Job> jobList = jobDAO.findAllJobsWithPageUri();
			request.setAttribute("jobList", jobList);
			request.setAttribute("testimonials", loadTestimonials());
			request.setAttribute("constant", constant);

			String requestURI = RewriteFilter.getRequestURI(request);
			log.debug(requestURI);
			request.setAttribute("requestURI", requestURI);

			return isRedesignPreviewEnabled() ? REDESIGN : SUCCESS;
		} catch (Exception e) {
			log.error(e);
			return ERROR;
		}
	}

	public String internReview() {
		try {
			List<Testimonial> all = loadTestimonials();
			int totalPages = (int) Math.max(1, Math.ceil(all.size() / (double) INTERN_REVIEW_PAGE_SIZE));
			// Out-of-range page falls back to the last valid one.
			if (page > totalPages) {
				page = totalPages;
			}
			int from = (page - 1) * INTERN_REVIEW_PAGE_SIZE;
			int to = Math.min(from + INTERN_REVIEW_PAGE_SIZE, all.size());

			request.setAttribute("testimonials", all.subList(from, to));
			request.setAttribute("currentPage", page);
			request.setAttribute("totalPages", totalPages);
			request.setAttribute("pageNumbers", buildPageNumbers(page, totalPages));
			request.setAttribute("constant", constant);

			// Distinct <title> per page beyond 1, same as BlogAction.
			if (page > 1) {
				request.setAttribute("title", " - หน้า " + page);
			}

			String requestURI = RewriteFilter.getRequestURI(request);
			request.setAttribute("requestURI", requestURI);

			return isRedesignPreviewEnabled() ? REDESIGN : SUCCESS;
		} catch (Exception e) {
			log.error("Failed to load intern review page", e);
			return ERROR;
		}
	}

	/** Page 1, current page's neighbors, and the last page; rest collapse to PAGE_ELLIPSIS. Mirrors BlogAction. */
	private List<Integer> buildPageNumbers(int currentPage, int totalPages) {
		List<Integer> pages = new ArrayList<Integer>();
		if (totalPages <= 1) {
			pages.add(1);
			return pages;
		}

		int windowStart = Math.max(2, currentPage - 1);
		int windowEnd = Math.min(totalPages - 1, currentPage + 1);

		pages.add(1);
		if (windowStart > 2) {
			pages.add(PAGE_ELLIPSIS);
		}
		for (int p = windowStart; p <= windowEnd; p++) {
			pages.add(p);
		}
		if (windowEnd < totalPages - 1) {
			pages.add(PAGE_ELLIPSIS);
		}
		pages.add(totalPages);
		return pages;
	}

	private List<Testimonial> loadTestimonials() {
		List<Testimonial> testimonials = new ArrayList<Testimonial>();
		try {
			List<Map<String, Object>> rows = internReviewDAO.findPublished();
			if (rows == null) {
				return testimonials;
			}
			for (Map<String, Object> row : rows) {
				String path = toTrimmedString(row.get("path"));
				String avatarSrc = path == null ? null : constant.getImgContext() + path;
				testimonials.add(new Testimonial(
						toTrimmedString(row.get("display_name")),
						toTrimmedString(row.get("position_name")),
						toTrimmedString(row.get("review")),
						avatarSrc,
						toTrimmedString(row.get("university"))));
			}
		} catch (Exception e) {
			log.error("Failed to load intern reviews", e);
		}
		return testimonials;
	}

	private static String toTrimmedString(Object value) {
		if (value == null) {
			return null;
		}
		String s = value.toString().trim();
		return s.isEmpty() ? null : s;
	}

	private boolean isRedesignPreviewEnabled() {
		return constant.isRedesignEnabled();
	}

	public String jobDetail() {
		try {
			FlashScope.applyToRequest(request);
			String job_id = request.getParameter("id");
			loadJobContext(job_id);
			request.setAttribute("constant", constant);

			String requestURI = (String) request.getAttribute("rewrittenRequestURI");
			if (requestURI == null) {
	            requestURI = request.getRequestURI(); // Fallback if not set
	        }
			log.debug(requestURI);
			request.setAttribute("requestURI", requestURI);

			return isRedesignPreviewEnabled() ? REDESIGN : SUCCESS;
		} catch (Exception e) {
			log.error(e);
			return ERROR;
		}
	}

	// Shared by jobDetail() and sendEmailJob() so both render detail.jsp with the same job context.
	private void loadJobContext(String job_id) throws Exception {
		Job job = jobDAO.findById(Integer.parseInt(job_id));
		log.debug(job.getPosition());
		request.setAttribute("job", job);
		request.setAttribute("jobId", job_id);
		request.setAttribute("jobDescriptionHtml", buildJobDescriptionHtml(job.getDescription()));
	}

	// Rebuilds flat <div>/<p> postings into real <ul>/<li> so .jobdetail-card's CSS applies.
	private String buildJobDescriptionHtml(String rawHtml) {
		if (rawHtml == null || rawHtml.trim().isEmpty()) {
			return "";
		}
		Document doc = Jsoup.parseBodyFragment(rawHtml);
		JobDescriptionSectionRebuilder.rebuild(doc);
		return ArticleHtmlSanitizer.clean(doc.body().html(), constant.getImgContext());
	}

	// strict is only true on the redesign path - legacy never required a resume.
	private String validateResumeFile(File file, String fileName, boolean strict) {
		if (file == null) {
			return strict ? "Please attach your resume" : null;
		}
		if (file.length() > MAX_RESUME_FILE_SIZE) {
			return "File is too large - please upload a file under 30MB";
		}
		if (strict) {
			String extension = extractExtension(fileName);
			if (!hasAllowedExtension(extension) || !hasMatchingFileSignature(file, extension)) {
				return "Please upload a PDF, DOC, or DOCX file";
			}
		}
		return null;
	}

	private String extractExtension(String fileName) {
		if (fileName == null) {
			return null;
		}
		int dotIndex = fileName.lastIndexOf('.');
		if (dotIndex < 0) {
			return null;
		}
		return fileName.substring(dotIndex + 1).toLowerCase();
	}

	private boolean hasAllowedExtension(String extension) {
		if (extension == null) {
			return false;
		}
		for (String allowed : ALLOWED_RESUME_EXTENSIONS) {
			if (allowed.equals(extension)) {
				return true;
			}
		}
		return false;
	}

	// Extension alone is trivially spoofed - check the real file header too.
	private boolean hasMatchingFileSignature(File file, String extension) {
		byte[] header = new byte[8];
		int bytesRead;
		try (FileInputStream in = new FileInputStream(file)) {
			bytesRead = in.read(header);
		} catch (IOException e) {
			return false;
		}
		if (bytesRead < 4) {
			return false;
		}
		if ("pdf".equals(extension)) {
			return header[0] == '%' && header[1] == 'P' && header[2] == 'D' && header[3] == 'F';
		}
		if ("doc".equals(extension)) {
			// Real .doc files always start with these exact 4 bytes.
			return (header[0] & 0xFF) == 0xD0 && (header[1] & 0xFF) == 0xCF && (header[2] & 0xFF) == 0x11
					&& (header[3] & 0xFF) == 0xE0;
		}
		if ("docx".equals(extension)) {
			// Real .docx files always start with these 2 bytes (it's a zip file).
			return header[0] == 'P' && header[1] == 'K';
		}
		return false;
	}

	public String sendEmailJob() {
		boolean redesign = isRedesignPreviewEnabled();
		// Legacy detail.jsp has no jobUrl hidden field - fall back to the list page.
		if (jobUrl == null || jobUrl.trim().isEmpty()) {
			jobUrl = "/careers";
		}
		try {
			loadJobContext(jobId);
		} catch (Exception e) {
			log.error(e);
			request.setAttribute("response", "0");
			if (redesign) {
				return INVALID_JOB;
			}
			return ERROR;
		}

		try {
			ValidationResult nameResult = ContactFormValidator.validateName(contactName);
			ValidationResult emailResult = ContactFormValidator.validateEmail(contactEmail);
			// Telephone is the one optional field - only format-checked if filled in.
			boolean telProvided = contactTel != null && !contactTel.trim().isEmpty();
			ValidationResult telResult = telProvided ? ContactFormValidator.validatePhone(contactTel)
					: ValidationResult.valid(contactTel);
			ValidationResult messageResult = ContactFormValidator.validateMessage(contactMessage);
			String fileError = validateResumeFile(contactFile, contactFileName, redesign);
			// Set by BotProtectionInterceptor (actionfront.xml).
			boolean captchaValid = !redesign || Boolean.TRUE.equals(request.getAttribute("botCheckPassed"));
			boolean allValid = nameResult.isValid() && emailResult.isValid() && telResult.isValid()
					&& messageResult.isValid() && fileError == null && captchaValid;

			Map<String, Object> flash = FlashScope.newMap();

			if (!allValid) {
				flash.put("contactName", contactName);
				flash.put("contactEmail", contactEmail);
				flash.put("contactTel", contactTel);
				flash.put("contactMessage", contactMessage);
				flash.put("nameError", nameResult.getErrorMessage());
				flash.put("emailError", emailResult.getErrorMessage());
				flash.put("telError", telResult.getErrorMessage());
				flash.put("messageError", messageResult.getErrorMessage());
				flash.put("fileError", fileError);
				if (!captchaValid) {
					flash.put("captchaError", "Please complete the verification above and try again.");
				}
				FlashScope.put(request, flash);
				return SUCCESS;
			}

			log.debug("Sending job application: name=" + contactName + " email=" + contactEmail + " tel=" + contactTel
					+ " position=" + contactPosition + " resume=" + contactFileName);

			JobApplication app = buildJobApplicationEntry(nameResult, emailResult, telResult, messageResult);

			boolean rowSaved = false;
			try {
				jobApplicationDAO.save(app);
				rowSaved = true;
			} catch (Exception dbEx) {
				log.error("job_application insert failed", dbEx);
			}

			if (contactFile != null && rowSaved) {
				attachResumeFile(app, contactFile, contactFileName);
			}

			boolean sent = false;
			try {
				emailService.sendEmailJob(nameResult.getValue(), emailResult.getValue(), telResult.getValue(),
						contactPosition, messageResult.getValue(), contactFile, contactFileName);
				app.setEmailStatus("SUCCESS");
				sent = true;
			} catch (Exception sendEx) {
				log.error("Job mail send failed", sendEx);
				app.setEmailStatus("FAILED");
				app.setEmailError(StringUtil.truncate(sendEx.getMessage(), 512));
			}

			if (rowSaved) {
				try {
					jobApplicationDAO.update(app);
				} catch (Exception dbEx) {
					log.error("job_application update failed", dbEx);
				}
			}

			if (!sent) {
				return sendJobFailedResult(redesign);
			}

			flash.put("response", "1");
			FlashScope.put(request, flash);
			response.setHeader("X-Send-Result", "success");
			return SUCCESS;
		} catch (Exception e) {
			log.error(e);
			return sendJobFailedResult(redesign);
		}
	}

	private JobApplication buildJobApplicationEntry(ValidationResult nameResult, ValidationResult emailResult,
			ValidationResult telResult, ValidationResult messageResult) {
		JobApplication app = new JobApplication();
		app.setPosition(contactPosition);
		app.setName(nameResult.getValue());
		app.setEmail(emailResult.getValue());
		app.setTel(telResult.getValue());
		app.setMessage(messageResult.getValue());
		app.setEmailFrom(constant.getEmailJobFrom());
		app.setEmailTo(constant.getEmailJobTo());
		app.setEmailStatus("PENDING");
		app.setTimeCreate(new Timestamp(System.currentTimeMillis()));
		return app;
	}

	private void attachResumeFile(JobApplication app, File contactFile, String contactFileName) {
		try {
			// unguessable name; real name stays in resume_filename
			String stored = UUID.randomUUID().toString() + resumeExtension(contactFileName);
			String realBase = ServletActionContext.getServletContext().getRealPath("/");
			if (realBase != null) {
				FileUtil.upload(contactFile, realBase, "upload/email/" + stored);
				app.setResumeFilename(contactFileName);
				app.setResumePath("upload/email/" + stored);
				app.setResumeSizeBytes(contactFile.length());
			} else {
				log.error("getRealPath('/') is null - resume not stored to disk");
			}
		} catch (Exception fileEx) {
			log.error("resume upload failed", fileEx);
		}
	}

	private String sendJobFailedResult(boolean redesign) {
		request.setAttribute("response", "0");
		// forwarded result - null the fields or the JSP re-reads them off the value stack
		contactName = null;
		contactEmail = null;
		contactTel = null;
		contactMessage = null;
		if (redesign) {
			FormSubmitFailure.markRedesignFailure(request, response, constant, jobUrl);
			return SEND_JOB_FAILED;
		}
		return ERROR;
	}

	// extension only - the on-disk name is a UUID
	private static String resumeExtension(String name) {
		if (name == null) {
			return "";
		}
		int dot = name.lastIndexOf('.');
		if (dot < 0) {
			return "";
		}
		String ext = name.substring(dot + 1).toLowerCase();
		return ext.matches("[a-z0-9]{1,8}") ? "." + ext : "";
	}
}
