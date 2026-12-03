<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c"%>
<%@ taglib tagdir="/WEB-INF/tags" prefix="comp"%>

<script type="application/ld+json">
{
  "@context": "https://schema.org",
  "@type": "BreadcrumbList",
  "itemListElement": [
    {
      "@type": "ListItem",
      "position": 1,
      "name": "Home",
      "item": "${constant.webPath}/"
    },
    {
      "@type": "ListItem",
      "position": 2,
      "name": "Careers",
      "item": "${constant.webPath}/careers"
    },
    {
      "@type": "ListItem",
      "position": 3,
      "name": "Intern Reviews",
      "item": "${constant.webPath}/careers/intern-review"
    }
  ]
}
</script>

<style type="text/css">
.intern-review-header {
	padding-top: calc(3% + var(--navbar-offset, 80px));
	padding-left: 10%;
	padding-right: 10%;
}

.intern-review-section {
	background-color: #F6F6F6;
	padding: 96px 0;
}

.intern-review-heading {
	max-width: 900px;
	margin: 0 auto 40px;
	padding: 0 80px;
	text-align: center;
}

.intern-review-heading__title {
	margin: 0 0 16px;
	font-size: 40px;
	font-weight: 700;
	line-height: 1.25;
	color: var(--brand-red);
}

.intern-review-heading__body {
	margin: 0;
	font-size: 16px;
	line-height: 1.5;
	color: #000000;
}

/* comp:testimonialCard emits a <style> before each card; it is display:none so it never takes a grid cell. */
.intern-review-grid {
	max-width: 1360px;
	margin: 0 auto;
	padding: 0 80px;
	display: grid;
	grid-template-columns: repeat(2, minmax(0, 1fr));
	gap: 24px;
}

.intern-review-grid .testimonial-card {
	max-width: none;
	width: 100%;
	margin: 0;
}

.intern-review-empty {
	text-align: center;
	font-size: 16px;
	color: #3F3F3F;
}

/* Back button on the left, pagination on the right; wraps on narrow screens. */
.intern-review-footer {
	max-width: 1360px;
	margin: 40px auto 0;
	padding: 0 80px;
	display: flex;
	justify-content: space-between;
	align-items: center;
	flex-wrap: wrap;
	gap: 16px;
}

/* Pagination: copied from blog/blog.jsp so it looks the same (blog.css isn't loaded here). */
.pagination.blog-pagination {
	position: static;
	display: flex;
	flex-wrap: wrap;
	justify-content: flex-end;
	margin: 0;
}

.blog-pagination .page-item {
	margin: 0 4px;
}

.blog-pagination .page-link {
	margin-left: 0;
	border-radius: 8px;
	border-color: #e9dcdc;
	color: var(--brand-red);
	transition: background-color 0.2s ease, color 0.2s ease;
}

.blog-pagination .page-link:hover {
	background-color: #fdeceb;
	color: #8f1a1d;
}

.blog-pagination .page-item.active .page-link {
	background-color: #f3c9c9;
	border-color: #f3c9c9;
	color: #7a1215;
	font-weight: 600;
}

.blog-pagination .page-item.disabled .page-link {
	opacity: 0.5;
}

.page-link__icon {
	display: none;
}

@media (max-width: 575px) {
	.page-link__text {
		display: none;
	}
	.page-link__icon {
		display: inline;
	}
	.blog-pagination .page-item {
		margin: 0 2px;
	}
	.blog-pagination .page-link {
		padding: 0.375rem 0.6rem;
	}
}

.intern-review-back__button {
	display: inline-flex;
	align-items: center;
	gap: 8px;
	padding: 12px 26px;
	border-radius: 10px;
	background-color: var(--brand-red);
	color: #F4F0FF !important;
	font-size: 14px;
	font-weight: 500;
	text-decoration: none;
	white-space: nowrap;
}

.intern-review-back__button:hover {
	color: #F4F0FF !important;
	text-decoration: none;
	opacity: 0.9;
}

@media screen and (max-width: 870px) {
	.intern-review-section {
		padding: 56px 0;
	}
	.intern-review-heading {
		padding: 0 5%;
	}
	.intern-review-heading__title {
		font-size: 28px;
	}
	.intern-review-grid {
		grid-template-columns: 1fr;
		padding: 0 5%;
	}
	.intern-review-footer {
		padding: 0 5%;
	}
}

body.intern-review-open,
body.intern-review-open .fixed-top,
.intern-review-modal {
	padding-right: 0 !important;
}

.intern-review-modal .modal-dialog {
	max-width: 640px;
}

.intern-review-modal .modal-content {
	border: 0;
	border-radius: 20px;
	overflow: hidden;
	box-shadow: 0 20px 60px rgba(0, 0, 0, 0.25);
}

.intern-review-modal .modal-header {
	align-items: center;
	gap: 14px;
	padding: 24px 32px 20px;
	border-bottom: 2px solid #EDEDED;
}

.intern-review-modal .modal-header .testimonial-card__avatar-ring {
	flex-shrink: 0;
}

.intern-review-modal__meta {
	display: flex;
	flex-direction: column;
	gap: 2px;
	min-width: 0;
	flex: 1;
}

.intern-review-modal .modal-title {
	color: #1A1A1A;
	font-size: 18px;
	font-weight: 700;
}

.intern-review-modal__position {
	font-size: 13px;
	font-weight: 600;
	color: var(--brand-red);
}

.intern-review-modal__university {
	font-size: 13px;
	color: #7A7A7A;
}

.intern-review-modal .modal-header .close {
	align-self: flex-start;
	margin: 0;
	opacity: 1;
	color: #3F3F3F;
	text-shadow: none;
}

.intern-review-modal .modal-header .close:hover {
	color: var(--brand-red);
}

.intern-review-modal .modal-body {
	padding: 24px 32px 32px;
}

.intern-review-modal__quote {
	margin: 0;
	font-size: 16px;
	line-height: 1.75;
	color: #5A5A5A;
	white-space: pre-line;
}
</style>

<div class="intern-review-header">
	<comp:pageHeader label="Intern Reviews" parentLabel="Careers"
		parentHref="/careers" />
</div>

<section class="intern-review-section">
	<div class="intern-review-heading" data-aos="fade-up">
		<h2 class="intern-review-heading__title">What Our Interns Say</h2>
		<p class="intern-review-heading__body">Hear from our talented
			interns about their experience growing with our team.</p>
	</div>
	<c:choose>
		<c:when test="${not empty testimonials}">
			<div class="intern-review-grid">
				<c:forEach var="t" items="${testimonials}" varStatus="tStatus">
					<comp:testimonialCard delay="${(tStatus.index % 2) * 60}"
						quote="${t.quote}" name="${t.name}" position="${t.position}"
						avatarSrc="${t.avatarSrc}" avatarAlt="${t.name} - ${t.position}"
						university="${t.university}"
						readMoreTarget="#internReviewModal" />
				</c:forEach>
			</div>
		</c:when>
		<c:otherwise>
			<p class="intern-review-empty">There are no intern reviews yet -
				please check back soon.</p>
		</c:otherwise>
	</c:choose>
	<div class="intern-review-footer">
		<a class="intern-review-back__button" href="/careers"><span
				aria-hidden="true">&larr;</span> <span>Back to Careers</span></a>
		<c:if test="${totalPages > 1}">
			<nav aria-label="Intern review pagination">
				<ul class="pagination blog-pagination">

					<li class="page-item ${currentPage == 1 ? 'disabled' : ''}">
						<a class="page-link" href="?page=${currentPage - 1}"
							aria-label="Previous" tabindex="${currentPage == 1 ? '-1' : '0'}">
							<i class="bi bi-chevron-left page-link__icon" aria-hidden="true"></i>
							<span class="page-link__text">Previous</span>
						</a>
					</li>

					<c:forEach var="pageNum" items="${pageNumbers}">
						<c:choose>
							<c:when test="${pageNum == -1}">
								<li class="page-item disabled"><span class="page-link">&hellip;</span></li>
							</c:when>
							<c:otherwise>
								<li class="page-item ${pageNum == currentPage ? 'active' : ''}">
									<a class="page-link" href="?page=${pageNum}">${pageNum}</a>
								</li>
							</c:otherwise>
						</c:choose>
					</c:forEach>

					<li class="page-item ${currentPage == totalPages ? 'disabled' : ''}">
						<a class="page-link" href="?page=${currentPage + 1}"
							aria-label="Next" tabindex="${currentPage == totalPages ? '-1' : '0'}">
							<span class="page-link__text">Next</span>
							<i class="bi bi-chevron-right page-link__icon" aria-hidden="true"></i>
						</a>
					</li>
				</ul>
			</nav>
		</c:if>
	</div>
</section>

<c:if test="${not empty testimonials}">
<div class="modal fade intern-review-modal" id="internReviewModal" tabindex="-1"
	role="dialog" aria-labelledby="internReviewModalLabel" aria-hidden="true">
	<div class="modal-dialog modal-dialog-centered modal-dialog-scrollable" role="document">
		<div class="modal-content">
			<div class="modal-header">
				<div class="testimonial-card__avatar-ring" data-review-avatar></div>
				<div class="intern-review-modal__meta">
					<h5 class="modal-title" id="internReviewModalLabel" data-review-name></h5>
					<span class="intern-review-modal__position" data-review-position></span>
					<span class="intern-review-modal__university" data-review-university></span>
				</div>
				<button type="button" class="close" data-dismiss="modal" aria-label="ปิด">
					<span aria-hidden="true">&times;</span>
				</button>
			</div>
			<div class="modal-body">
				<p class="intern-review-modal__quote" data-review-quote></p>
			</div>
		</div>
	</div>
</div>
</c:if>

<comp:scrollToTopButton />

<script>
	document.addEventListener('DOMContentLoaded', function() {
		AOS.init({
			once : true
		});
	});

	// Same read-more / modal behaviour as careers.jsp.
	(function() {
		function markOverflow() {
			document.querySelectorAll('.testimonial-card').forEach(function(card) {
				var quote = card.querySelector('.testimonial-card__quote');
				var more = card.querySelector('.testimonial-card__more');
				if (!quote || !more) {
					return;
				}
				card.classList.remove('is-truncated');
				card.classList.toggle('is-truncated',
						quote.scrollHeight > quote.clientHeight + 1);
			});
		}

		var resizeTimer = null;
		window.addEventListener('resize', function() {
			clearTimeout(resizeTimer);
			resizeTimer = setTimeout(markOverflow, 150);
		});
		window.addEventListener('load', markOverflow);

		document.addEventListener('DOMContentLoaded', function() {
			markOverflow();
			if (!window.jQuery) {
				return;
			}
			jQuery('#internReviewModal').on('hidden.bs.modal', function() {
				document.body.classList.remove('intern-review-open');
			});
			jQuery('#internReviewModal').on('show.bs.modal', function(e) {
				document.body.classList.add('intern-review-open');
				var card = e.relatedTarget ? jQuery(e.relatedTarget).closest('.testimonial-card')[0] : null;
				if (!card) {
					return;
				}
				var modal = this;
				function text(selector) {
					var el = card.querySelector(selector);
					return el ? el.textContent : '';
				}
				modal.querySelector('[data-review-name]').textContent = text('.testimonial-card__name');
				modal.querySelector('[data-review-position]').textContent = text('.testimonial-card__position');
				var university = text('.testimonial-card__university');
				var universityEl = modal.querySelector('[data-review-university]');
				universityEl.textContent = university;
				universityEl.hidden = !university;
				modal.querySelector('[data-review-quote]').textContent = text('.testimonial-card__quote');

				var avatarSlot = modal.querySelector('[data-review-avatar]');
				while (avatarSlot.firstChild) {
					avatarSlot.removeChild(avatarSlot.firstChild);
				}
				var avatar = card.querySelector('.testimonial-card__avatar');
				if (avatar) {
					avatarSlot.appendChild(avatar.cloneNode(true));
				}
			});
		});
	})();
</script>
