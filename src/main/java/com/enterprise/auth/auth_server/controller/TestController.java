package com.enterprise.auth.auth_server.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/test")
public class TestController {
	@GetMapping("/read")
	@PreAuthorize("hasAuthority('READ')")
	public String readTest() {
		return "READ ACCESS SUCCESS";
	}

	@PostMapping("/write")
	@PreAuthorize("hasAuthority('WRITE')")
	public String writeTest() {
		return "WRITE ACCESS SUCCESS";
	}

}
