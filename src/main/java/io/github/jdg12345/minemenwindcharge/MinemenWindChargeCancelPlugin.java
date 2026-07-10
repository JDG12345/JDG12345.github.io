package io.github.jdg12345.minemenwindcharge;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.util.Vector;

public final class MinemenWindChargeCancelPlugin extends JavaPlugin implements Listener {
    private String permission;
    private boolean requireAirborne;
    private double maxHorizontalDistance;
    private double maxVerticalDistanceBelowFeet;
    private double maxVerticalDistanceAboveFeet;
    private double upwardBoost;
    private double horizontalRetention;
    private double maxHorizontalSpeed;
    private boolean resetFallDistance;
    private int cooldownTicks;
    private boolean playFeedback;
    private final Map<UUID, Long> lastCancelTicks = new HashMap<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        loadSettings();
        getServer().getPluginManager().registerEvents(this, this);
    }

    @Override
    public void reloadConfig() {
        super.reloadConfig();
        loadSettings();
    }

    private void loadSettings() {
        FileConfiguration config = getConfig();
        permission = config.getString("permission", "minemenwindcharge.use");
        requireAirborne = config.getBoolean("require-airborne", true);
        maxHorizontalDistance = config.getDouble("max-horizontal-distance", 1.45D);
        maxVerticalDistanceBelowFeet = config.getDouble("max-vertical-distance-below-feet", 1.25D);
        maxVerticalDistanceAboveFeet = config.getDouble("max-vertical-distance-above-feet", 0.55D);
        upwardBoost = config.getDouble("upward-boost", 0.16D);
        horizontalRetention = config.getDouble("horizontal-retention", 0.72D);
        maxHorizontalSpeed = config.getDouble("max-horizontal-speed", 0.55D);
        resetFallDistance = config.getBoolean("reset-fall-distance", true);
        cooldownTicks = Math.max(0, config.getInt("cooldown-ticks", 0));
        playFeedback = config.getBoolean("play-feedback", true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onWindChargeHit(ProjectileHitEvent event) {
        Entity projectile = event.getEntity();
        if (projectile.getType() != EntityType.WIND_CHARGE) {
            return;
        }

        ProjectileSource shooter = event.getEntity().getShooter();
        if (!(shooter instanceof Player player)) {
            return;
        }

        if (!permission.isBlank() && !player.hasPermission(permission)) {
            return;
        }

        if (requireAirborne && player.isOnGround()) {
            return;
        }

        Location hitLocation = projectile.getLocation();
        Location feetLocation = player.getLocation();
        if (!isFootHit(feetLocation, hitLocation)) {
            return;
        }

        if (isOnCooldown(player)) {
            return;
        }

        applyVelocityCancel(player);
        rememberCancel(player);
    }

    private boolean isFootHit(Location feetLocation, Location hitLocation) {
        if (!feetLocation.getWorld().equals(hitLocation.getWorld())) {
            return false;
        }

        double horizontalDistance = Math.hypot(
            hitLocation.getX() - feetLocation.getX(),
            hitLocation.getZ() - feetLocation.getZ()
        );
        double verticalOffset = hitLocation.getY() - feetLocation.getY();

        return horizontalDistance <= maxHorizontalDistance
            && verticalOffset >= -maxVerticalDistanceBelowFeet
            && verticalOffset <= maxVerticalDistanceAboveFeet;
    }

    private boolean isOnCooldown(Player player) {
        if (cooldownTicks == 0) {
            return false;
        }

        long currentTick = player.getWorld().getFullTime();
        Long previousTick = lastCancelTicks.get(player.getUniqueId());
        return previousTick != null && currentTick - previousTick < cooldownTicks;
    }

    private void rememberCancel(Player player) {
        if (cooldownTicks > 0) {
            lastCancelTicks.put(player.getUniqueId(), player.getWorld().getFullTime());
        }
    }

    private void applyVelocityCancel(Player player) {
        Vector velocity = player.getVelocity();
        Vector horizontal = new Vector(velocity.getX(), 0.0D, velocity.getZ()).multiply(horizontalRetention);

        if (horizontal.lengthSquared() > maxHorizontalSpeed * maxHorizontalSpeed) {
            horizontal.normalize().multiply(maxHorizontalSpeed);
        }

        player.setVelocity(horizontal.setY(upwardBoost));

        if (resetFallDistance) {
            player.setFallDistance(0.0F);
        }

        if (playFeedback) {
            Location effectLocation = player.getLocation().add(0.0D, 0.15D, 0.0D);
            player.getWorld().spawnParticle(Particle.CLOUD, effectLocation, 8, 0.25D, 0.08D, 0.25D, 0.01D);
            player.getWorld().playSound(effectLocation, Sound.ENTITY_BREEZE_WIND_BURST, 0.35F, 1.65F);
        }
    }
}
