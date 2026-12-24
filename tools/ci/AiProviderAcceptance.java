package net.donila.friend.settings;

public final class AiProviderAcceptance {
    public static void main(String[] args) {
        String ollama = "http://127.0.0.1:11434/v1/chat/completions";
        String lmStudio = "http://127.0.0.1:1234/v1/chat/completions";
        String custom = "http://localhost:9000/v1/chat/completions";

        expect(AiProvider.OLLAMA, AiProvider.LMSTUDIO, lmStudio, ollama);
        expect(AiProvider.LMSTUDIO, AiProvider.OLLAMA, ollama, lmStudio);
        expect(AiProvider.OLLAMA, AiProvider.COMPATIBLE, lmStudio, ollama);
        expect(AiProvider.OLLAMA, null, lmStudio, ollama);
        expect(AiProvider.OLLAMA, AiProvider.LMSTUDIO, custom, custom);
        expect(AiProvider.OLLAMA, AiProvider.OLLAMA, custom, custom);
        expect(AiProvider.OLLAMA, AiProvider.OPENAI, AiProvider.OPENAI.fixedUrl(), ollama);
        expect(AiProvider.OPENAI, AiProvider.OLLAMA, custom, AiProvider.OPENAI.fixedUrl());
        expect(AiProvider.OLLAMA, null, " ", ollama);
        expect(AiProvider.DEEPSEEK, AiProvider.OLLAMA, ollama, AiProvider.DEEPSEEK.fixedUrl());
        expect(AiProvider.DEEPSEEK, AiProvider.DEEPSEEK, custom, AiProvider.DEEPSEEK.fixedUrl());
        require(AiProvider.DEEPSEEK.fixedUrl().equals("https://api.deepseek.com/v1/chat/completions"), "DeepSeek endpoint");
        require(AiProvider.DEEPSEEK.usesKey() && AiProvider.DEEPSEEK.requiresKey(), "DeepSeek requires a key");
        require(AiProvider.DEEPSEEK.nativeTools(), "DeepSeek supports native tools");
        require(AiProvider.DEEPSEEK.suggestedModel().equals("deepseek-flash"), "DeepSeek default model");
        require(AiProvider.fromId("deepseek") == AiProvider.DEEPSEEK, "DeepSeek id round trip");

        System.out.println("CI_AI_PROVIDER_DEFAULT_URLS_OK");
    }

    private static void require(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private static void expect(AiProvider next, AiProvider previous, String current, String expected) {
        String selected = next.selectedUrl(previous, current);
        if (!expected.equals(selected)) {
            throw new AssertionError(previous + " -> " + next + ": expected " + expected + ", got " + selected);
        }
    }
}
