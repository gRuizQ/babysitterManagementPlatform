package com.babysitter.platform.dto.admin;

public final class AdminDtos {

    private AdminDtos() {
    }

    public record DashboardResponse(
        long totalUsers,
        long totalFamilies,
        long totalBabysitters,
        long approvedBabysitters,
        long pendingApprovals,
        long totalBookings,
        long completedServices,
        double averagePlatformRating
    ) {
    }
}
