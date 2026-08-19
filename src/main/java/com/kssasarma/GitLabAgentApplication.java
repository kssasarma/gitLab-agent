package com.kssasarma;

import java.util.List;

import org.springaicommunity.a2a.server.executor.DefaultAgentExecutor;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.kssasarma.services.GitLabTools;

import io.a2a.server.agentexecution.AgentExecutor;
import io.a2a.spec.AgentCapabilities;
import io.a2a.spec.AgentCard;
import io.a2a.spec.AgentSkill;

@SpringBootApplication
public class GitLabAgentApplication {

	public static void main(String[] args) {
		SpringApplication.run(GitLabAgentApplication.class, args);
	}

	@Bean
	AgentCard agentCard(@Value("${server.port:8080}") int port,
			@Value("${server.servlet.context-path:/}") String contextPath) {
		return new AgentCard.Builder()
				.name("Git Lab Agent")
				.description("Manages all GitLab tasks: finding and creating issues, analyzing merge requests, assigning issues, listing and triggering pipelines, and monitoring CI/CD status")
				.url("http://localhost:" + port + contextPath + "/")
				.version("1.0.0")
				.capabilities(new AgentCapabilities.Builder().streaming(false).build())
				.defaultInputModes(List.of("text"))
				.defaultOutputModes(List.of("text"))
				.skills(List.of(
						new AgentSkill.Builder()
								.id("find_issues")
								.name("Find Issues")
								.description("Find GitLab issues assigned to a user")
								.tags(List.of("issues", "gitlab"))
								.examples(List.of("How many issues do I have assigned?", "Show my open GitLab issues"))
								.build(),
						new AgentSkill.Builder()
								.id("monitor_pipeline_status")
								.name("Monitor Pipeline Status")
								.description("Monitor the status of a GitLab CI/CD pipeline by pipeline ID")
								.tags(List.of("monitor", "pipeline", "status", "ci", "cd"))
								.examples(List.of("What is the status of pipeline 232535?", "Did pipeline 15748 fail?"))
								.build(),
						new AgentSkill.Builder()
								.id("analyze_pr")
								.name("Analyze Merge Request")
								.description("Analyze a GitLab merge request: review its diff, comments, CI status, and approval state")
								.tags(List.of("pr", "merge-request", "review", "analysis"))
								.examples(List.of("Analyze MR-55", "What is the review status of merge request 123?"))
								.build(),
						new AgentSkill.Builder()
								.id("create_issue")
								.name("Create Issue")
								.description("Create a new GitLab issue with a title, description, and labels")
								.tags(List.of("create", "issue", "gitlab"))
								.examples(List.of("Create a GitLab issue for the payment service memory leak", "Open a new bug in GitLab for login timeout"))
								.build(),
						new AgentSkill.Builder()
								.id("assign_issue")
								.name("Assign Issue")
								.description("Assign a GitLab issue to a specific user")
								.tags(List.of("assign", "issue", "gitlab"))
								.examples(List.of("Assign GL-4001 to alice", "Assign the memory leak issue to kssasarma"))
								.build(),
						new AgentSkill.Builder()
								.id("get_issue_details")
								.name("Get Issue Details")
								.description("Get full details of a specific GitLab issue including description, assignee, milestone, and history")
								.tags(List.of("issue", "details", "gitlab"))
								.examples(List.of("Show me the details of GL-4001", "What is issue GL-4002 about?"))
								.build(),
						new AgentSkill.Builder()
								.id("list_pipelines")
								.name("List Pipelines")
								.description("List all recent CI/CD pipelines for a GitLab project")
								.tags(List.of("pipeline", "list", "ci", "cd"))
								.examples(List.of("Show all pipelines for project my-app", "List the recent pipelines for project 42"))
								.build(),
						new AgentSkill.Builder()
								.id("trigger_pipeline")
								.name("Trigger Pipeline")
								.description("Trigger a new CI/CD pipeline run for a GitLab project on a specific branch or tag")
								.tags(List.of("pipeline", "trigger", "ci", "cd"))
								.examples(List.of("Trigger a pipeline on the main branch for project my-app", "Run CI for feature/fix-payment-leak"))
								.build()))
				.protocolVersion("0.3.0")
				.build();
	}

	@Bean
	AgentExecutor agentExecutor(ChatClient.Builder chatClientBuilder, GitLabTools tools) {
		ChatClient chatClient = chatClientBuilder.clone()
				.defaultSystem("""
						You are a GitLab specialist agent. Use your tools to help with any GitLab-related task.
						Available tools and when to use them:
						- findIssues: when asked about issues or tickets assigned to a user
						- monitorPipelineStatus: when asked about the status of a specific pipeline by ID
						- analyzePR: when asked to review or analyze a merge request or pull request
						- createIssue: when asked to open or create a new GitLab issue
						- assignIssue: when asked to assign an issue to a user
						- getIssueDetails: when asked for full details of a specific issue
						- listPipelines: when asked to list pipelines for a project
						- triggerPipeline: when asked to trigger or start a new pipeline run
						Always use tools when you can. Provide clear, concise summaries of tool results.
						""")
				.defaultTools(tools)
				.build();

		return new DefaultAgentExecutor(chatClient, (chat, requestContext) -> {
			String userMessage = DefaultAgentExecutor.extractTextFromMessage(requestContext.getMessage());
			return chat.prompt().user(userMessage).call().content();
		});
	}

}
