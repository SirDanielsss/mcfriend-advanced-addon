package net.donila.friend.settings;

import java.util.LinkedHashMap;
import net.donila.friend.mind.Settings;

/**
 * Fills only keys that were absent from an older mcfriend.json.
 * Values already stored for url, model, temperature and the rest stay as read.
 */
public final class MindFiles {
    private MindFiles() {
    }

    public static void afterLoad(Settings settings, String json) {
        if (settings.provider == null) settings.provider = "";
        if (settings.apiKey == null) settings.apiKey = "";
        if (settings.providerKeys == null) settings.providerKeys = new LinkedHashMap<String, String>();
        if (!present(json, "url") || settings.url == null) settings.url = AiProvider.OLLAMA.suggestedUrl();
        if (!present(json, "model") || settings.model == null) settings.model = "friend";
        if (!present(json, "temperature")) settings.temperature = 0.7;
        if (!present(json, "maxTokens")) settings.maxTokens = 120;
        if (!present(json, "timeoutSeconds")) settings.timeoutSeconds = 60;
        if (!present(json, "contextTokens")) settings.contextTokens = 0;
        if (!present(json, "reasoning") || settings.reasoning == null) settings.reasoning = "off";
        if (!present(json, "chatTools")) settings.chatTools = true;
        if (!present(json, "voiceInput")) settings.voiceInput = true;
        if (!present(json, "voiceModel") || settings.voiceModel == null || settings.voiceModel.isBlank()) {
            settings.voiceModel = "gigaam-v3-e2e-ctc";
        }
        if (!present(json, "enabled")) settings.enabled = true;
        if (!present(json, "reactToHits")) settings.reactToHits = true;
        if (!present(json, "worldRemarks")) settings.worldRemarks = true;
        if (!present(json, "pickupRemarks")) settings.pickupRemarks = true;
        if (!present(json, "scriptedFallback")) settings.scriptedFallback = false;
    }

    private static boolean present(String json, String key) {
        return json != null && json.contains("\"" + key + "\"");
    }
}
