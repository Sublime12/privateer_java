package com.privateer.discord;

import com.privateer.setting.Setting;
import com.privateer.setting.SettingRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;
import java.util.Optional;

@Service
public class DiscordService {

    private static final Logger log = LoggerFactory.getLogger(DiscordService.class);

    private final SettingRepository settingRepository;
    private final RestTemplate restTemplate = new RestTemplate();

    public DiscordService(SettingRepository settingRepository) {
        this.settingRepository = settingRepository;
    }

    public void sendDiscordMessage(String content) {
        Optional<Setting> discordSetting = settingRepository.findByKey("discord");
        if (discordSetting.isEmpty() || discordSetting.get().getValue() == null || discordSetting.get().getValue().isBlank()) {
            return;
        }

        String webhookUrl = discordSetting.get().getValue();
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            Map<String, String> body = Map.of("content", content);
            HttpEntity<Map<String, String>> entity = new HttpEntity<>(body, headers);

            restTemplate.postForEntity(webhookUrl, entity, String.class);
            log.info("Sent Discord notification: {}", content);
        } catch (Exception e) {
            log.warn("Failed to send Discord notification to {}: {}", webhookUrl, e.getMessage());
        }
    }
}
