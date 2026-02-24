package com.kssasarma.services;

import java.util.List;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

@Service
public class GitLabTools {

	public record Ticket(String id, String title, String severity, String status) {
	}

	@Tool(description = "Find GitLab issues assigned to the user")
	public List<Ticket> findIssues(String assignee) {
		System.out.println(">> Gitlab: Searching issues for " + assignee);
		// Mocking data as requested. In production, use RestClient to call GitLab
		// API.
		return List.of(new Ticket("VE-4001", "Memory Leak in Payment Service", "High", "Open"),
				new Ticket("VE-4002", "Login Timeout on Mobile", "Medium", "New"));
	}

	@Tool(description = "Monitor the status of a GitLab pipeline")
	public String monitorPipelinStatus(String pipelineId) {
		return "Pipeline " + pipelineId + " was successful.";
	}
}
