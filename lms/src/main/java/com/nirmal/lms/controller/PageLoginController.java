package com.nirmal.lms.controller;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.springframework.http.HttpHeaders;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.nirmal.lms.model.Member;
import com.nirmal.lms.repos.MemberRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Controller
public class PageLoginController {
    private final MemberRepository memberRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;

    public PageLoginController(MemberRepository memberRepository, PasswordEncoder passwordEncoder, JwtEncoder jwtEncoder) {
        this.memberRepository = memberRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtEncoder = jwtEncoder;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String memberId, @RequestParam String password,
                        HttpServletRequest request, HttpServletResponse response, Model model) {
        Member member = memberRepository.findByMemberId(memberId).orElse(null);
        if (member == null || !passwordEncoder.matches(password, member.getPassword())) {
            model.addAttribute("error", "Member ID or password incorrect. .");
            return "login";
        }

        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("lms").issuedAt(now).expiresAt(now.plus(1, ChronoUnit.HOURS))
                .subject(member.getMemberId()).claim("memberId", member.getMemberId())
                .claim("name", member.getName()).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(
                org.springframework.security.oauth2.jwt.JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        String cookiePath = request.getContextPath().isEmpty() ? "/" : request.getContextPath() + "/";
        response.addHeader(HttpHeaders.SET_COOKIE, "LMS_TOKEN=" + token + "; Path=" + cookiePath
                + "; Max-Age=3600; HttpOnly; SameSite=Lax" + (request.isSecure() ? "; Secure" : ""));
        return "redirect:/";
    }

    @PostMapping("/logout")
    public String logout(HttpServletRequest request, HttpServletResponse response, RedirectAttributes redirectAttributes) {
        String cookiePath = request.getContextPath().isEmpty() ? "/" : request.getContextPath() + "/";
        response.addHeader(HttpHeaders.SET_COOKIE, "LMS_TOKEN=; Path=" + cookiePath
                + "; Max-Age=0; HttpOnly; SameSite=Lax" + (request.isSecure() ? "; Secure" : ""));
        redirectAttributes.addFlashAttribute("message", " logout .");
        return "redirect:/login";
    }
}
