package com.unispace.service;

import com.unispace.domain.user.Role;
import com.unispace.domain.user.User;
import com.unispace.domain.user.UserRepository;
import com.unispace.dto.request.LoginRequest;
import com.unispace.dto.request.SignUpRequest;
import com.unispace.dto.response.TokenResponse;
import com.unispace.exception.BusinessException;
import com.unispace.exception.ErrorCode;
import com.unispace.security.JwtTokenProvider;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtTokenProvider tokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
    }

    @Transactional
    public void signUp(SignUpRequest req) {
        // username = email 로 통일 (프론트엔드는 email 로 로그인)
        if (userRepository.findByEmail(req.email()).isPresent()
                || userRepository.existsByUsername(req.email())) {
            throw new BusinessException(ErrorCode.DUPLICATE_USERNAME, "이미 사용 중인 이메일입니다.");
        }
        userRepository.save(User.builder()
                .username(req.email())
                .email(req.email())
                .password(passwordEncoder.encode(req.password()))
                .name(req.name())
                .affiliation(req.organization())
                .role(Role.USER)
                .build());
    }

    @Transactional(readOnly = true)
    public TokenResponse login(LoginRequest req) {
        User user = userRepository.findByEmail(req.email())
                .orElseThrow(() -> new BusinessException(ErrorCode.LOGIN_FAILED));
        if (!passwordEncoder.matches(req.password(), user.getPassword())) {
            throw new BusinessException(ErrorCode.LOGIN_FAILED);
        }
        return buildTokens(user);
    }

    @Transactional(readOnly = true)
    public TokenResponse reissue(String refreshToken) {
        if (refreshToken == null || !tokenProvider.validate(refreshToken)) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "유효하지 않은 리프레시 토큰입니다.");
        }
        String email = tokenProvider.getUsername(refreshToken);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BusinessException(ErrorCode.USER_NOT_FOUND));
        return buildTokens(user);
    }

    private TokenResponse buildTokens(User user) {
        String access = tokenProvider.createToken(user.getEmail(), user.getRole().name());
        String refresh = tokenProvider.createRefreshToken(user.getEmail());
        return new TokenResponse(access, refresh, "Bearer", tokenProvider.getValidityMs(),
                user.getEmail(), user.getName(), user.getRole().name());
    }
}
