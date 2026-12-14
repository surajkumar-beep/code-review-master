package com.codereview.realtime;

import com.codereview.common.exception.ResourceNotFoundException;
import com.codereview.project.ProjectService;
import com.codereview.review.ReviewRequestRepository;
import com.codereview.security.AppUserDetailsService;
import com.codereview.security.JwtService;
import com.codereview.user.User;
import com.codereview.user.UserService;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

import java.security.Principal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
public class StompAuthChannelInterceptor implements ChannelInterceptor {

    private static final Pattern REVIEW_TOPIC = Pattern.compile("^/topic/review-requests/(\\d+)$");
    private static final String BEARER = "Bearer ";

    private final JwtService jwtService;
    private final AppUserDetailsService userDetailsService;
    private final ReviewRequestRepository reviewRequestRepository;
    private final ProjectService projectService;
    private final UserService userService;

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null || accessor.getCommand() == null) {
            return message;
        }
        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            authenticate(accessor);
        } else if (StompCommand.SUBSCRIBE.equals(accessor.getCommand())) {
            authorizeSubscription(accessor);
        }
        return message;
    }

    private void authenticate(StompHeaderAccessor accessor) {
        String header = accessor.getFirstNativeHeader(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith(BEARER)) {
            throw new BadCredentialsException("Missing bearer token");
        }
        UserDetails details;
        try {
            String email = jwtService.extractEmail(header.substring(BEARER.length()));
            details = userDetailsService.loadUserByUsername(email);
        } catch (JwtException | IllegalArgumentException | UsernameNotFoundException e) {
            throw new BadCredentialsException("Invalid token");
        }
        if (!details.isEnabled()) {
            throw new BadCredentialsException("Account is disabled");
        }
        accessor.setUser(new UsernamePasswordAuthenticationToken(details, null, details.getAuthorities()));
    }

    private void authorizeSubscription(StompHeaderAccessor accessor) {
        String destination = accessor.getDestination();
        if (destination == null) {
            return;
        }
        Matcher matcher = REVIEW_TOPIC.matcher(destination);
        if (!matcher.matches()) {
            throw new AccessDeniedException("Unknown topic");
        }
        Long reviewRequestId = Long.valueOf(matcher.group(1));
        Long projectId = reviewRequestRepository.findProjectIdByRequestId(reviewRequestId)
                .orElseThrow(() -> new ResourceNotFoundException("Review request", reviewRequestId));
        User user = currentUser(accessor);
        projectService.findAccessible(projectId, user);
    }

    private User currentUser(StompHeaderAccessor accessor) {
        Principal principal = accessor.getUser();
        if (principal == null) {
            throw new AccessDeniedException("Not authenticated");
        }
        return userService.getByEmail(principal.getName());
    }
}