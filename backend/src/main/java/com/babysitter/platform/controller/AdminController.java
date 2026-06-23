package com.babysitter.platform.controller;

import com.babysitter.platform.dto.admin.AdminDtos;
import com.babysitter.platform.model.User;
import com.babysitter.platform.service.AdminService;
import com.babysitter.platform.service.BabysitterService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AdminService adminService;
    private final BabysitterService babysitterService;

    @GetMapping("/dashboard")
    public AdminDtos.DashboardResponse dashboard() {
        return adminService.getDashboard();
    }

    @PutMapping("/users/{id}/block")
    public User blockUser(@PathVariable String id) {
        return adminService.blockUser(id);
    }

    @PutMapping("/babysitters/{id}/approve")
    public Object approveBabysitter(@PathVariable String id) {
        return babysitterService.approve(id);
    }
}
