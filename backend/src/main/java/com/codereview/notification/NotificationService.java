package com.codereview.notification;

import com.codereview.common.exception.ResourceNotFoundException;
import com.codereview.project.ProjectMember;
import com.codereview.project.ProjectMemberRepository;
import com.codereview.review.ReviewComment;
import com.codereview.review.ReviewCommentRepository;
import com.codereview.review.ReviewDecisionType;
import com.codereview.review.ReviewRequest;
import com.codereview.review.ReviewRequestRepository;
import com.codereview.user.User;
import com.codereview.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
@RequiredArgsConstructor
public class NotificationService {

    private static final Pattern MENTION = Pattern.compile("@([A-Za-z0-9._-]+)");
    private static final String APP_NAME = "Code Master";

    private final NotificationRepository notificationRepository;
    private final ReviewRequestRepository reviewRequestRepository;
    private final ReviewCommentRepository reviewCommentRepository;
    private final ProjectMemberRepository memberRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    @Transactional
    public void notifyMentions(ReviewRequest request, String body, User author) {
        Set<String> names = new HashSet<>();
        Matcher matcher = MENTION.matcher(body);
        while (matcher.find()) {
            names.add(matcher.group(1).toLowerCase(Locale.ROOT));
        }
        if (names.isEmpty()) {
            return;
        }

        Long projectId = request.getRepository().getProject().getId();
        for (ProjectMember member : memberRepository.findByProjectId(projectId)) {
            User recipient = member.getUser();
            if (recipient.getId().equals(author.getId())) {
                continue;
            }
            if (names.contains(localPart(recipient.getEmail()))) {
                saveInApp(recipient, NotificationType.MENTION,
                        author.getFullName() + " mentioned you in \"" + request.getTitle() + "\"", request);
            }
        }
    }

    @Transactional
    public void notifyReviewAssigned(Long reviewRequestId, Long reviewerId) {
        ReviewRequest request = findRequest(reviewRequestId);
        User reviewer = userRepository.findById(reviewerId)
                .orElseThrow(() -> new ResourceNotFoundException("User", reviewerId));

        String projectName = request.getRepository().getProject().getName();
        String message = "You were assigned to review \"" + request.getTitle() + "\"";
        String emailBody = "Hi " + reviewer.getFullName() + ",\n\n"
                + "You have been assigned to review pull request #" + request.getPullNumber()
                + " \"" + request.getTitle() + "\" in the project \"" + projectName + "\".\n\n"
                + "Log in to " + APP_NAME + " to review the changes.";

        saveAndEmail(reviewer, NotificationType.REVIEW_ASSIGNED, message, request,
                APP_NAME + ": you were assigned a review", emailBody);
    }

    @Transactional
    public void notifyMemberAdded(User recipient, String projectName, String roleLabel, String addedByName) {
        String message = "You were added to the project \"" + projectName + "\" as " + roleLabel;
        String emailBody = "Hi " + recipient.getFullName() + ",\n\n"
                + addedByName + " added you to the project \"" + projectName + "\" as " + roleLabel + ".\n\n"
                + "Log in to " + APP_NAME + " to get started.";

        saveAndEmail(recipient, NotificationType.MEMBER_ADDED, message, null,
                APP_NAME + ": you were added to a project", emailBody);
    }

    @Transactional
    public void notifyDecision(Long reviewRequestId, Long reviewerId, String reviewerName, ReviewDecisionType decision) {
        ReviewRequest request = findRequest(reviewRequestId);
        User author = request.getCreatedBy();
        if (author.getId().equals(reviewerId)) {
            return;
        }
        saveInApp(author, NotificationType.DECISION_SUBMITTED,
                reviewerName + " marked \"" + request.getTitle() + "\" as " + decision.name(), request);
    }

    @Transactional
    public void notifyReply(Long commentId, User replier, String body) {
        ReviewComment comment = findComment(commentId);
        ReviewComment root = comment.getParent() == null ? comment : comment.getParent();
        ReviewRequest request = root.getReviewRequest();
        User rootAuthor = root.getAuthor();

        if (!rootAuthor.getId().equals(replier.getId())) {
            saveInApp(rootAuthor, NotificationType.REPLY,
                    replier.getFullName() + " replied to your comment in \"" + request.getTitle() + "\"", request);
        }
        notifyMentions(request, body, replier);
    }

    @Transactional
    public void notifyThreadResolved(Long commentId, User actor) {
        ReviewComment comment = findComment(commentId);
        ReviewComment root = comment.getParent() == null ? comment : comment.getParent();
        ReviewRequest request = root.getReviewRequest();

        Map<Long, User> participants = new LinkedHashMap<>();
        participants.put(root.getAuthor().getId(), root.getAuthor());
        for (ReviewComment reply : reviewCommentRepository.findByParentId(root.getId())) {
            participants.putIfAbsent(reply.getAuthor().getId(), reply.getAuthor());
        }
        participants.remove(actor.getId());

        for (User recipient : participants.values()) {
            saveInApp(recipient, NotificationType.THREAD_RESOLVED,
                    actor.getFullName() + " resolved a thread in \"" + request.getTitle() + "\"", request);
        }
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> list(User actor) {
        return notificationRepository.findTop50ByRecipientIdOrderByIdDesc(actor.getId()).stream()
                .map(NotificationResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public long unreadCount(User actor) {
        return notificationRepository.countByRecipientIdAndReadFalse(actor.getId());
    }

    @Transactional
    public NotificationResponse markRead(Long id, User actor) {
        Notification notification = notificationRepository.findByIdAndRecipientId(id, actor.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Notification", id));
        notification.setRead(true);
        return NotificationResponse.from(notification);
    }

    @Transactional
    public int markAllRead(User actor) {
        List<Notification> unread = notificationRepository.findByRecipientIdAndReadFalse(actor.getId());
        unread.forEach(notification -> notification.setRead(true));
        return unread.size();
    }

    private void saveInApp(User recipient, NotificationType type, String message, ReviewRequest request) {
        notificationRepository.save(new Notification(recipient, type, message, request));
    }

    private void saveAndEmail(User recipient, NotificationType type, String message,
                              ReviewRequest request, String subject, String emailBody) {
        notificationRepository.save(new Notification(recipient, type, message, request));
        emailService.send(recipient.getEmail(), subject, emailBody);
    }

    private ReviewRequest findRequest(Long id) {
        return reviewRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review request", id));
    }

    private ReviewComment findComment(Long id) {
        return reviewCommentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comment", id));
    }

    private String localPart(String email) {
        return email.substring(0, email.indexOf('@')).toLowerCase(Locale.ROOT);
    }
}