package com.privateer.setup;

import com.privateer.auth.User;
import com.privateer.auth.UserService;
import com.privateer.setting.Setting;
import com.privateer.setting.SettingRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.regex.Pattern;

@RestController
public class SetupController {

    private final SettingRepository settingRepository;
    private final UserService userService;

    private static final Pattern DISCORD_WEBHOOK_RE = Pattern.compile(
            "^https://(ptb\\.|canary\\.)?discord(app)?\\.com/api/webhooks/\\d+/[\\w\\-]+$"
    );

    public SetupController(SettingRepository settingRepository, UserService userService) {
        this.settingRepository = settingRepository;
        this.userService = userService;
    }

    @GetMapping("/setup")
    public ResponseEntity<SetupOut> getSetup() {
        List<Setting> settingsList = settingRepository.findAll();
        Map<String, String> settingsMap = new HashMap<>();
        for (Setting s : settingsList) {
            settingsMap.put(s.getKey(), s.getValue());
        }

        Set<String> required = Set.of("name", "description", "slogan", "mode");
        Set<String> presentNonEmpty = new HashSet<>();
        for (Map.Entry<String, String> entry : settingsMap.entrySet()) {
            if (entry.getValue() != null && !entry.getValue().trim().isEmpty()) {
                presentNonEmpty.add(entry.getKey());
            }
        }

        boolean isSetup = presentNonEmpty.containsAll(required);
        return ResponseEntity.ok(new SetupOut(settingsMap, isSetup));
    }

    @PostMapping("/setup")
    public ResponseEntity<Void> setup(HttpServletRequest request, @RequestBody SetupRequest payload) {
        User adminUser = userService.registerUserAndLogin(
                request,
                payload.getUsername(),
                payload.getPassword(),
                true
        );

        saveOrUpdateSetting("name", payload.getName());
        saveOrUpdateSetting("description", payload.getDescription());
        saveOrUpdateSetting("slogan", payload.getSlogan());
        saveOrUpdateSetting("mode", payload.getMode());

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/discord")
    public ResponseEntity<DiscordUrlResponse> getDiscordIntegration() {
        Optional<Setting> setting = settingRepository.findByKey("discord");
        return ResponseEntity.ok(new DiscordUrlResponse(setting.map(Setting::getValue).orElse(null)));
    }

    @PostMapping("/discord")
    public ResponseEntity<DiscordUrlResponse> setDiscordIntegration(@RequestBody DiscordUrlRequest payload) {
        if (payload.getUrl() == null || !DISCORD_WEBHOOK_RE.matcher(payload.getUrl()).matches()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Url doit être du format Discord webhook");
        }

        saveOrUpdateSetting("discord", payload.getUrl());
        return ResponseEntity.ok(new DiscordUrlResponse(payload.getUrl()));
    }

    private void saveOrUpdateSetting(String key, String value) {
        Setting setting = settingRepository.findByKey(key).orElse(new Setting(key, value));
        setting.setValue(value);
        settingRepository.save(setting);
    }
}
