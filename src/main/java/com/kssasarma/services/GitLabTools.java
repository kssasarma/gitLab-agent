package com.kssasarma.services;

import java.util.List;
import java.util.Map;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

@Service
public class GitLabTools {

	public record Ticket(String id, String title, String severity, String status) {
	}

	public record Pipeline(String id, String ref, String status, String duration, String triggeredBy) {
	}

	public record MergeRequest(String id, String title, String author, String status, String sourceBranch,
			String targetBranch, List<String> reviewers) {
	}

	@Tool(description = "Find GitLab issues assigned to the user")
	public List<Ticket> findIssues(@ToolParam(description = "The GitLab username to search issues for") String assignee) {
		System.out.println(">> Gitlab: Searching issues for " + assignee);
		return List.of(
				new Ticket("GL-4001", "Memory Leak in Payment Service", "High", "Open"),
				new Ticket("GL-4002", "Login Timeout on Mobile", "Medium", "New"),
				new Ticket("GL-4003", "CI pipeline failing on feature/auth branch", "High", "In Progress"));
	}

	@Tool(description = "Monitor the status of a GitLab pipeline by pipeline ID")
	public String monitorPipelineStatus(@ToolParam(description = "The GitLab pipeline ID to monitor") String pipelineId) {
		System.out.println(">> Gitlab: Monitoring pipeline " + pipelineId);
		return "Pipeline " + pipelineId + " status: PASSED. Duration: 4m 32s. All 12 jobs completed successfully.";
	}

	@Tool(description = "Analyze a GitLab merge request or pull request: review the diff, comments, and CI status")
	public String analyzePR(@ToolParam(description = "The merge request ID (e.g. MR-123 or just a number)") String mrId) {
		System.out.println(">> Gitlab: Analyzing MR " + mrId);
		return "Merge Request " + mrId + " Analysis:\n" +
				"Title: Fix memory leak in PaymentService\n" +
				"Author: dev-user\n" +
				"Status: Open | Approvals: 1/2 required\n" +
				"Source: feature/fix-payment-leak → Target: main\n" +
				"Changed files: 3 | Additions: +47 | Deletions: -12\n" +
				"CI Status: PASSED (all 12 checks green)\n" +
				"Open comments: 2 unresolved threads\n" +
				"Reviewers: [alice, bob] — bob has not yet reviewed";
	}

	@Tool(description = "Create a new GitLab issue in the project")
	public String createIssue(
			@ToolParam(description = "The title of the issue") String title,
			@ToolParam(description = "Detailed description of the issue") String description,
			@ToolParam(description = "Comma-separated labels (e.g. 'bug,backend,urgent')") String labels) {
		System.out.println(">> Gitlab: Creating issue: " + title);
		String newId = "GL-" + (5000 + (int) (Math.random() * 1000));
		return "Issue created successfully.\n" +
				"ID: " + newId + "\n" +
				"Title: " + title + "\n" +
				"Labels: " + labels + "\n" +
				"Status: Open\n" +
				"URL: https://gitlab.example.com/issues/" + newId;
	}

	@Tool(description = "Assign a GitLab issue to a specific user")
	public String assignIssue(
			@ToolParam(description = "The GitLab issue ID (e.g. GL-4001)") String issueId,
			@ToolParam(description = "The GitLab username to assign the issue to") String assignee) {
		System.out.println(">> Gitlab: Assigning issue " + issueId + " to " + assignee);
		return "Issue " + issueId + " has been assigned to @" + assignee + " successfully.";
	}

	@Tool(description = "Get detailed information about a specific GitLab issue")
	public Map<String, String> getIssueDetails(
			@ToolParam(description = "The GitLab issue ID (e.g. GL-4001)") String issueId) {
		System.out.println(">> Gitlab: Getting details for issue " + issueId);
		return Map.of(
				"id", issueId,
				"title", "Memory Leak in Payment Service",
				"description", "The PaymentService is consuming excessive heap memory under high load. GC overhead limit exceeded after ~2h of traffic.",
				"severity", "High",
				"status", "In Progress",
				"assignee", "kssasarma",
				"milestone", "Sprint 42",
				"created", "2026-08-10",
				"updated", "2026-08-18",
				"url", "https://gitlab.example.com/issues/" + issueId);
	}

	@Tool(description = "List all pipelines for a GitLab project")
	public List<Pipeline> listPipelines(
			@ToolParam(description = "The GitLab project ID or name") String projectId) {
		System.out.println(">> Gitlab: Listing pipelines for project " + projectId);
		return List.of(
				new Pipeline("P-1001", "main", "PASSED", "4m 32s", "kssasarma"),
				new Pipeline("P-1002", "feature/fix-payment-leak", "RUNNING", "2m 10s", "dev-user"),
				new Pipeline("P-1003", "feature/auth-refactor", "FAILED", "1m 05s", "alice"),
				new Pipeline("P-1004", "main", "PASSED", "4m 44s", "ci-bot"));
	}

	@Tool(description = "Trigger a new GitLab CI/CD pipeline for a project on a specific branch or tag")
	public String triggerPipeline(
			@ToolParam(description = "The GitLab project ID or name") String projectId,
			@ToolParam(description = "The branch or tag ref to run the pipeline on (e.g. 'main', 'feature/my-branch')") String ref) {
		System.out.println(">> Gitlab: Triggering pipeline for project " + projectId + " on ref " + ref);
		String newPipelineId = "P-" + (2000 + (int) (Math.random() * 1000));
		return "Pipeline triggered successfully.\n" +
				"Pipeline ID: " + newPipelineId + "\n" +
				"Project: " + projectId + "\n" +
				"Ref: " + ref + "\n" +
				"Status: PENDING\n" +
				"URL: https://gitlab.example.com/projects/" + projectId + "/pipelines/" + newPipelineId;
	}
}
