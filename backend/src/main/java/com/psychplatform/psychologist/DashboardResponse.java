package com.psychplatform.psychologist;

/**
 * What the psychologist sees after logging in. Starts small; milestone 3 adds today's
 * appointments, milestone 4 recent session notes.
 */
public record DashboardResponse(Long psychologistId, String fullName, String specialty) {
}
