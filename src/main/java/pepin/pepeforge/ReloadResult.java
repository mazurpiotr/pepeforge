package pepin.pepeforge;

/**
 * Outcome of {@link PepeForgePlugin#reloadPlugin()}.
 */
public enum ReloadResult {
    RELOADED("messages.config.reloaded"),
    IN_PROGRESS("messages.config.reload_in_progress"),
    /** {@code config.yml} could not be parsed; the previous configuration and runtime remain active. */
    CONFIG_INVALID("messages.config.reload_failed"),
    /** The new configuration or language files could not be prepared; the active runtime was not touched. */
    VALIDATION_FAILED("messages.config.reload_validation_failed"),
    /** The new runtime failed to start; the runtime was started again from the previous configuration. */
    ROLLED_BACK("messages.config.reload_rolled_back"),
    /** Neither the new nor the previous configuration could be started; the plugin is inactive. */
    FAILED("messages.config.reload_runtime_failed");

    private final String messageKey;

    ReloadResult(String messageKey) {
        this.messageKey = messageKey;
    }

    public String messageKey() {
        return messageKey;
    }
}
