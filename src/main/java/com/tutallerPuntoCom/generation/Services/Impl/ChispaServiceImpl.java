package com.tutallerPuntoCom.generation.Services.Impl;

import com.tutallerPuntoCom.generation.Models.Appointment;
import com.tutallerPuntoCom.generation.Models.User;
import com.tutallerPuntoCom.generation.Repositories.AppointmentRepository;
import com.tutallerPuntoCom.generation.Repositories.UserRepository;
import com.tutallerPuntoCom.generation.Services.Contracts.ChispaServiceI;
import com.tutallerPuntoCom.generation.Utils.Enums.AppointmentStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StreamUtils;
import org.springframework.web.client.RestClient;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ChispaServiceImpl implements ChispaServiceI {

    private final RestClient client;
    private final String model;
    private final String systemContext;
    private final UserRepository userRepo;
    private final AppointmentRepository appointmentRepo;

    public ChispaServiceImpl(UserRepository userRepo,
                             AppointmentRepository appointmentRepo,
                             @Value("${groq.api-key}") String apiKey,
                             @Value("${groq.url}") String url,
                             @Value("${groq.model}") String model,
                             @Value("classpath:chispa/chispa-context.txt") Resource contextFile) throws IOException {

        this.userRepo = userRepo;
        this.appointmentRepo = appointmentRepo;
        this.model = model;
        this.systemContext = StreamUtils.copyToString(contextFile.getInputStream(), StandardCharsets.UTF_8);
        this.client = RestClient.builder()
                .baseUrl(url)
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .build();
    }

    @Override
    public String ask(String question) {
        return ask(question, "");
    }

    @Override
    public String ask(String question, String userContext) {
        String system = systemContext;
        if (!userContext.isBlank()) {
            system += "\n\n" + userContext
                    + "\nUse only the user data above. Do not mention data from other people.";
        }

        Map<String, Object> requestBody = Map.of(
                "model", model,
                "max_tokens", 300,
                "temperature", 0.3,
                "messages", List.of(
                        Map.of("role", "system", "content", system),
                        Map.of("role", "user", "content", question)
                )
        );

        Map<String, Object> response = client.post()
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .body(new ParameterizedTypeReference<Map<String, Object>>() {});

        String answer = "";
        if (response != null
                && response.get("choices") instanceof List<?> choices
                && !choices.isEmpty()
                && choices.get(0) instanceof Map<?, ?> choice
                && choice.get("message") instanceof Map<?, ?> message
                && message.get("content") instanceof String content) {
            answer = content;
        }

        if (answer.isBlank()) {
            throw new IllegalStateException("Empty response from model");
        }
        return answer.trim();
    }

    @Override
    @Transactional(readOnly = true)
    public String askWithUserData(String question, String email) {
        List<Appointment> appointments = appointmentRepo.findActiveByUserEmail(
                email,
                List.of(AppointmentStatus.PENDIENTE, AppointmentStatus.CONFIRMADA)
        );

        String userData = appointments.stream()
                .map(a -> "- " + a.getGarage().getName() + ", " + a.getDate() + ", " + a.getStatus())
                .collect(Collectors.joining("\n"));

        if (userData.isBlank()) {
            userData = "The user has no active appointments.";
        }

        return ask(question, "User data for the person asking:\n" + userData);
    }}