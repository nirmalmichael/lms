package com.nirmal.lms.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.nirmal.lms.model.Member;
import com.nirmal.lms.repos.MemberRepository;

@Controller
public class MemberController {

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private MemberRepository memberRepository;

	@GetMapping("/members")
	public String listMembers(Model model) {
		model.addAttribute("members", memberRepository.findAll());
		return "members";
	}

	@GetMapping("/member/new")
	public String showCreateForm(Model model) {
		Member member = new Member();
		model.addAttribute("member", member);
		return "create_member";
	}

	@PostMapping("/members")
	public String saveMember(Member member, RedirectAttributes ra) {
		try {
			member.setPassword(passwordEncoder.encode(member.getPassword()));
			memberRepository.save(member);
			ra.addFlashAttribute("message", "registration complete. pls login .");
			return "redirect:/login";
		} catch (Exception e) {
			ra.addFlashAttribute("error", "Member ID already exists. use another ID.");
			return "redirect:/member/new";
		}
	}

	@GetMapping("/member/{id}")
	public String showUpdateForm(@PathVariable("id") Long id, Model model) {
		Member member = memberRepository.findById(id)
				.orElseThrow(() -> new IllegalArgumentException("Member not found"));
		model.addAttribute("member", member);
		return "update_member";
	}

	@PostMapping("/member/update")
	public String updateMember(@ModelAttribute Member member, RedirectAttributes ra) {
		try {
			Member existingMember = memberRepository.findById(member.getId()).orElseThrow();

			if (member.getPassword() == null || member.getPassword().isBlank()) {
				member.setPassword(existingMember.getPassword());
			} else {
				member.setPassword(passwordEncoder.encode(member.getPassword()));
			}
			memberRepository.save(member);

			ra.addFlashAttribute("message", "Member updated!");
		} catch (Exception e) {
			ra.addFlashAttribute("error", "Member update failed!");
		}
		return "redirect:/members";
	}

	@GetMapping("/member/delete/{id}")
	public String deleteMember(@PathVariable Long id, RedirectAttributes ra) {
		try {
			memberRepository.deleteById(id);
			ra.addFlashAttribute("message", "member deleted!");
		} catch (Exception e) {
			ra.addFlashAttribute("error", "Cannot delete:  ");
		}
		return "redirect:/members";
	}

	@PostMapping("/api/members")
	@ResponseBody
	public ResponseEntity<String> addMemberApi(@RequestBody Member member) {
		if (memberRepository.existsByMemberId(member.getMemberId())) {
			return ResponseEntity.status(HttpStatus.CONFLICT).body("Member ID already exists");
		}

		member.setPassword(passwordEncoder.encode(member.getPassword()));
		try {
			memberRepository.save(member);
		} catch (DataIntegrityViolationException e) {
			return ResponseEntity.status(HttpStatus.CONFLICT).body("Member ID already exists");
		}

		return ResponseEntity.status(HttpStatus.CREATED).body("Member added successfully");
	}

}
