package art.arcane.hiddenore;

import art.arcane.hiddenore.api.HiddenOreAPI;
import art.arcane.hiddenore.generation.GenerationRules;
import art.arcane.hiddenore.rules.MiningRuleManager;
import art.arcane.hiddenore.util.common.Messages;
import art.arcane.hiddenore.vein.SeededVeinGenerator;
import art.arcane.volmlib.integration.ReloadAware;
import art.arcane.volmlib.util.bukkit.ChunkPositionSet;
import art.arcane.volmlib.util.config.BukkitConfigEditor;
import art.arcane.volmlib.util.diagnostics.BukkitDebugDump;
import art.arcane.volmlib.util.localization.BukkitLanguageSwitcher;
import art.arcane.volmlib.util.localization.LocalizationSnapshot;
import io.github.slimjar.app.builder.SpigotApplicationBuilder;
import org.bukkit.NamespacedKey;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletionStage;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * The plugin class. Startup and shutdown live in {@link HiddenOreLifecycle}: the packed jar keeps every class this
 * one names outside its compressed runtime, so this class stays small.
 */
public class HiddenOre extends JavaPlugin implements ReloadAware {
  private final HiddenOreLifecycle lifecycle;

  public HiddenOre() {
    info("Loading dependencies...");
    new SpigotApplicationBuilder(this)
      .build();
    info("Dependencies loaded.");
    lifecycle = new HiddenOreLifecycle(this);
  }

  @Override
  public void onEnable() {
    lifecycle.enable();
  }

  @Override
  public void onDisable() {
    lifecycle.disable();
  }

  @Override
  public CompletionStage<Void> commitReload(ReloadAware.PreUnloadReason reason) {
    return lifecycle.commitReload(reason);
  }

  public void info(String message, Object... args) {
    log(Level.INFO, message, args);
  }

  public void debug(String message, Object... args) {
    log(Level.FINE, message, args);
  }

  public void warn(String message, Object... args) {
    log(Level.WARNING, message, args);
  }

  public void warnThrottled(String key, String message, Object... args) {
    lifecycle.warnThrottled(key, message, args);
  }

  public void logException(Level level, Throwable failure, String message, Object... args) {
    Logger logger = getLogger();
    if (logger.isLoggable(level)) {
      logger.log(level, format(message, args), failure);
    }
  }

  public static void sendMessage(CommandSender sender, Object component) {
    HiddenOreLifecycle.sendMessage(sender, component);
  }

  public MiningRuleManager getRuleManager() {
    return getRuntimeState().ruleManager();
  }

  public Messages getMessages() {
    return getRuntimeState().messages();
  }

  public Messages prepareReloadMessages(String configToml) {
    return lifecycle.prepareReloadMessages(configToml);
  }

  public boolean reloadAll(String configToml, Messages preparedMessages,
                          Map<String, LocalizationSnapshot> preparedLocales, long expectedRevision) {
    return lifecycle.reloadAll(configToml, preparedMessages, preparedLocales, expectedRevision);
  }

  public BukkitDebugDump debugDump() {
    return lifecycle.debugDump();
  }

  public BukkitLanguageSwitcher languageSwitcher() {
    return lifecycle.languageSwitcher();
  }

  public BukkitConfigEditor configEditor() {
    return lifecycle.configEditor();
  }

  public boolean isDebug(UUID uuid) {
    return lifecycle.isDebug(uuid);
  }

  public void setDebug(UUID uuid, boolean debug) {
    lifecycle.setDebug(uuid, debug);
  }

  public boolean toggleDebug(UUID uuid) {
    return lifecycle.toggleDebug(uuid);
  }

  public boolean isAutoPickup() {
    return getRuntimeState().autoPickup();
  }

  public boolean suppressBlockDropOnCustomDrop() {
    return getRuntimeState().suppressBlockDrop();
  }

  public SeededVeinGenerator getVeinGenerator() {
    return getRuntimeState().veinGenerator();
  }

  public ChunkPositionSet getPlacedBlocks() {
    return lifecycle.getPlacedBlocks();
  }

  public ChunkPositionSet getConsumedVeins() {
    return lifecycle.getConsumedVeins();
  }

  /**
   * The chunk key backing {@link #getPlacedBlocks()}, for callers that rewrite a whole chunk's
   * positions in one write instead of one position at a time.
   */
  public NamespacedKey getPlacedBlocksKey() {
    return lifecycle.getPlacedBlocksKey();
  }

  /**
   * The chunk key backing {@link #getConsumedVeins()}.
   */
  public NamespacedKey getConsumedVeinsKey() {
    return lifecycle.getConsumedVeinsKey();
  }

  public HiddenOreAPI getApi() {
    return lifecycle.getApi();
  }

  public RuntimeState getRuntimeState() {
    return lifecycle.getRuntimeState();
  }

  public RuntimeState runtimeStateOrNull() {
    return lifecycle.runtimeStateOrNull();
  }

  public GenerationRules getGenerationRules() {
    return lifecycle.getGenerationRules();
  }

  public boolean isDraining() {
    return lifecycle.isDraining();
  }

  public long configurationRevision() {
    return lifecycle.configurationRevision();
  }

  private void log(Level level, String message, Object... args) {
    Logger logger = getLogger();
    if (logger.isLoggable(level)) {
      logger.log(level, format(message, args));
    }
  }

  private static String format(String message, Object... args) {
    return args.length > 0 ? String.format(message, args) : message;
  }

  public record RuntimeState(MiningRuleManager ruleManager,
                             Messages messages,
                             SeededVeinGenerator veinGenerator,
                             GenerationRules.GenerationPolicy generationPolicy,
                             boolean autoPickup,
                             boolean suppressBlockDrop,
                             boolean metrics,
                             boolean updateNotifications) {
  }
}
