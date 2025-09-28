package dev.kai.ecomgeek.util;

import dev.kai.ecomgeek.exception.BusinessException;
import dev.kai.ecomgeek.exception.ErrorCode;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class SecurityContextUtil {
    public Long getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated()) {
            String subject = auth.getName();
            try {
                return Long.parseLong(subject);
            } catch (NumberFormatException e) {
                throw new BusinessException(ErrorCode.TOKEN_INVALID);
            }
        }
    throw new BusinessException(ErrorCode.UNAUTHORIZED, "User not authenticated");

    }
}
