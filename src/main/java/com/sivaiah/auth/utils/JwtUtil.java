package com.sivaiah.auth.utils;

import jakarta.servlet.http.HttpServletRequest;
import lombok.experimental.UtilityClass;

import java.util.Optional;

@UtilityClass
public class JwtUtil {
    public static Optional<String> fromRequest(HttpServletRequest req) {
        String h = req.getHeader("Authorization");
        return (h != null && h.startsWith("Bearer ")) ? Optional.of(h.substring(7)) : Optional.empty();
    }
}
