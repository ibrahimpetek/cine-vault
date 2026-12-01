package com.cinevault.cinevault_be.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class RateLimitFilter extends OncePerRequestFilter {

    private static final Set<String> PROTECTED_PATHS = Set.of(
            "/api/auth/login",
            "/api/auth/register",
            "/api/auth/forgot-password",
            "/api/auth/reset-password"
    );

    private static final int CLEANUP_THRESHOLD = 10_000;

    private final int maxAttempts;
    private final long windowMs;
    private final Map<String, Deque<Long>> attempts = new ConcurrentHashMap<>();

    public RateLimitFilter(
            @Value("${app.rate-limit.max-attempts:10}") int maxAttempts,
            @Value("${app.rate-limit.window-seconds:60}") long windowSeconds
    ) {
        this.maxAttempts = Math.max(1, maxAttempts);
        this.windowMs = Math.max(1, windowSeconds) * 1000;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !HttpMethod.POST.matches(request.getMethod())
                || !PROTECTED_PATHS.contains(request.getRequestURI());
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        long now = System.currentTimeMillis();
        String key = request.getRemoteAddr() + "|" + request.getRequestURI();
        Deque<Long> queue = attempts.computeIfAbsent(key, k -> new ArrayDeque<>());

        boolean allowed;
        long retryAfterSeconds = 0;

        synchronized (queue) {
            long windowStart = now - windowMs;
            while (!queue.isEmpty() && queue.peekFirst() <= windowStart) {
                queue.pollFirst();
            }

            if (queue.size() >= maxAttempts) {
                allowed = false;
                retryAfterSeconds = (queue.peekFirst() + windowMs - now) / 1000 + 1;
            } else {
                queue.addLast(now);
                allowed = true;
            }
        }

        if (attempts.size() > CLEANUP_THRESHOLD) {
            cleanup(now);
        }

        if (!allowed) {
            reject(response, retryAfterSeconds);
            return;
        }

        filterChain.doFilter(request, response);
    }

    private void cleanup(long now) {
        long windowStart = now - windowMs;
        attempts.entrySet().removeIf(entry -> {
            Deque<Long> queue = entry.getValue();
            synchronized (queue) {
                return queue.isEmpty() || queue.peekLast() <= windowStart;
            }
        });
    }

    private void reject(HttpServletResponse response, long retryAfterSeconds) throws IOException {
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setHeader("Retry-After", String.valueOf(retryAfterSeconds));
        response.setContentType("application/json");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());

        String body = """
                {"status":429,"error":"Too Many Requests","message":"Çok fazla deneme yaptınız. Lütfen %d saniye sonra tekrar deneyin","timestamp":"%s"}
                """.formatted(retryAfterSeconds, Instant.now());

        response.getWriter().write(body);
    }
}
