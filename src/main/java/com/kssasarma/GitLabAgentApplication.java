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
		// This AgentCard is automatically exposed at /.well-known/agent-card.json
		// Other agents discover this agent's capabilities through this endpoint
		return new AgentCard.Builder().name("Git Lab Agent").description(
				"Manages all GitLab related tasks such as finding issues assigned to the user, analyzing the PR, monitory the pipelines and more")
				.url("http://localhost:" + port + contextPath + "/").version("1.0.0")
				.capabilities(new AgentCapabilities.Builder().streaming(false).build())
				.defaultInputModes(List.of("text")).defaultOutputModes(List.of("text"))
				.skills(List.of(
						new AgentSkill.Builder().id("find_issues").name("Find Issues")
								.description("Find GitLab issues assigned to the user")
								.tags(List.of("issues", "gitlab"))
								.examples(List.of("How many issues do I have assigned?",
										"Show my tickets for next week."))
								.build(),
						new AgentSkill.Builder().id("monitor_pipeline_status").name("Monitor Pipeline Status")
								.description("Monitor the status of a GitLab pipeline")
								.tags(List.of("monitor", "pipeline", "status")).examples(List
										.of("What is the pipeline status of 232535", "Did the pipeline 15748 failed?"))
								.build()))
				.protocolVersion("0.3.0").build();
	}

	@Bean
	AgentExecutor agentExecutor(ChatClient.Builder chatClientBuilder, GitLabTools tools) {
		ChatClient chatClient = chatClientBuilder.clone().defaultSystem(
				"You are a gitlab agent, use the tools to findIssues and analyzePRs and monitor pipelines. Always use the tools when you can to get the most accurate information.")
				.defaultTools(tools) // Register Spring AI tools
				.build();

		return new DefaultAgentExecutor(chatClient, (chat, requestContext) -> {
			String userMessage = DefaultAgentExecutor.extractTextFromMessage(requestContext.getMessage());
			return chat.prompt().user(userMessage).call().content();
		});
	}

}
