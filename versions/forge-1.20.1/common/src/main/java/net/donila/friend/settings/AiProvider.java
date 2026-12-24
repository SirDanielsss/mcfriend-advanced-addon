package net.donila.friend.settings;

/** OpenAI-compatible providers. The request still uses the url stored in mcfriend.json. */
public enum AiProvider {
    OLLAMA,
    OPENAI,
    OPENROUTER,
    LMSTUDIO,
    COMPATIBLE;

    public String id() {
        return switch (this) {
            case OLLAMA -> "ollama";
            case OPENAI -> "openai";
            case OPENROUTER -> "openrouter";
            case LMSTUDIO -> "lmstudio";
            case COMPATIBLE -> "compatible";
        };
    }

    /** Null when the player can edit the address. */
    public String fixedUrl() {
        return switch (this) {
            case OPENAI -> "https://api.openai.com/v1/chat/completions";
            case OPENROUTER -> "https://openrouter.ai/api/v1/chat/completions";
            case OLLAMA, LMSTUDIO, COMPATIBLE -> null;
        };
    }

    public String suggestedUrl() {
        return switch (this) {
            case OLLAMA -> "http://127.0.0.1:11434/v1/chat/completions";
            case LMSTUDIO -> "http://127.0.0.1:1234/v1/chat/completions";
            case OPENAI -> "https://api.openai.com/v1/chat/completions";
            case OPENROUTER -> "https://openrouter.ai/api/v1/chat/completions";
            case COMPATIBLE -> "http://127.0.0.1:11434/v1/chat/completions";
        };
    }

    String selectedUrl(AiProvider previous, String current) {
        String fixed = fixedUrl();
        if (fixed != null) return fixed;
        if (current == null || current.isBlank() || previous != null && previous.fixedUrl() != null) {
            return suggestedUrl();
        }
        // Адрес из стандартного шаблона следует за провайдером, введённый вручную остаётся.
        if (previous != this && (OLLAMA.suggestedUrl().equals(current) || LMSTUDIO.suggestedUrl().equals(current))) {
            return suggestedUrl();
        }
        return current;
    }

    public boolean editsUrl() {
        return fixedUrl() == null;
    }

    public boolean usesKey() {
        return switch (this) {
            case OPENAI, OPENROUTER, COMPATIBLE -> true;
            case OLLAMA, LMSTUDIO -> false;
        };
    }

    public boolean requiresKey() {
        return switch (this) {
            case OPENAI, OPENROUTER -> true;
            case OLLAMA, LMSTUDIO, COMPATIBLE -> false;
        };
    }

    public static AiProvider fromId(String id) {
        if (id == null || id.isEmpty()) return null;
        for (AiProvider provider : values()) {
            if (provider.id().equals(id)) return provider;
        }
        return null;
    }
}
