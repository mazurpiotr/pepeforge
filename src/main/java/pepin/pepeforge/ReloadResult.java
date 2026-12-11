package pepin.pepeforge;

/**
 * Outcome of {@link PepeForgePlugin#reloadPlugin()}.
 */
public enum ReloadResult {
    RELOADED("messages.config.reloaded"),
    IN_PROGRESS("messages.config.reload_in_progress"),
    /** {@code config.yml} could not be parsed; the previous configuration and runtime remain active. */
    CONFIG_INVALID("messages.config.reload_failed");

    private final String messageKey;

    ReloadResult(String messageKey) {
        this.messageKey = messageKey;
    }

    public String messageKey() {
        return messageKey;
    }
}
