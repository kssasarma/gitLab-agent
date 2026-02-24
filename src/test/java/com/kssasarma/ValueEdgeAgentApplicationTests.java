package com.kssasarma;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.kssasarma.services.GitLabTools;

/**
 * Unit tests for Value Edge Agent. Note: Full Spring Boot context tests require
 * a valid LLM API configuration.
 */
class GitLabAgentApplicationTests {

	@Test
	void gitLabToolsCanBeInstantiated() {
		GitLabTools tools = new GitLabTools();
		assertNotNull(tools);
	}

	@Test
	void findTicketsReturnsResults() {
		GitLabTools tools = new GitLabTools();
		var tickets = tools.findIssues("karavindasar");
		assertNotNull(tickets);
		assert tickets.size() > 0;
	}

	@Test
	void monitorPipelineStatus() {
		GitLabTools tools = new GitLabTools();
		String result = tools.monitorPipelinStatus("15236");
		assertNotNull(result);
		assert result.contains("Email sent successfully");
	}

}
