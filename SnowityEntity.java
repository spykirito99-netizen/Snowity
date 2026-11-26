package com.spykirito.snowity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.*;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class SnowityEntity extends PathfinderMob {
    private static final EntityDataAccessor<Boolean> MONSTER =
            SynchedEntityData.defineId(SnowityEntity.class, EntityDataSerializers.BOOLEAN);

    private int giftCooldown = 0; // ticks (20 = 1 second)
    private int talkTimer = 200;  // ticks until next idle chat
    private int lifeTicks = 0;    // how long Snowity has lived (only counts while he is loaded)
    private static final int THREE_DAYS = 72000; // 3 Minecraft days (24000 ticks each)
    private int sadCooldown = 0;  // so he doesn't spam when you try to hit him

    private static final String[] SAD_LINES = {
            "Ouch... please don't hit me, I'm just a little snowball...",
            "Why are you hitting me? That makes me sad...",
            "I only want to be your friend..."};

    private static final String[] GIFT_LINES = {
            "Brrr... thanks for opening my box! Take this!",
            "Snow day! I made this just for you!",
            "You're my best friend! Here you go!",
            "Hehe, I found this in the snow for you!"};
    private static final String[] IDLE_LINES = {
            "Hi friend! Want a gift? Right-click me!",
            "It's so cold and cozy out here...",
            "Be nice to me... mean words make me REALLY angry.",
            "I love snow! Do you love snow?",
            "Made by SpyKirito_99, did you know that?"};
    private static final String[] ANGRY_LINES = {
            "You made me ANGRY!!!",
            "I was nice to you... and you hit me?!",
            "Now I'm going to EAT you!",
            "No more snowballs for you, only TEETH!"};
    private static final String[] BITE_LINES = {
            "Nom nom nom!", "You taste like cookies!", "Never trust a snowball!",
            "RAAAAWR!", "I'm still hungry..."};

    private void say(Player player, String[] lines, boolean angry) {
        String msg = lines[random.nextInt(lines.length)];
        player.sendSystemMessage(Component.literal("<Snowity> ").withStyle(ChatFormatting.WHITE)
                .append(Component.literal(msg).withStyle(angry
                        ? new ChatFormatting[]{ChatFormatting.RED, ChatFormatting.BOLD}
                        : new ChatFormatting[]{ChatFormatting.AQUA})));
    }

    public SnowityEntity(EntityType<? extends SnowityEntity> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 20.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.25D)
                .add(Attributes.ATTACK_DAMAGE, 3.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(MONSTER, false);
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.3D, true) {
            @Override public boolean canUse() { return isMonster() && super.canUse(); }
            @Override public boolean canContinueToUse() { return isMonster() && super.canContinueToUse(); }
        });
        this.goalSelector.addGoal(3, new WaterAvoidingRandomStrollGoal(this, 0.8D));
        this.goalSelector.addGoal(4, new LookAtPlayerGoal(this, Player.class, 8.0F));
        this.goalSelector.addGoal(5, new RandomLookAroundGoal(this));
        this.targetSelector.addGoal(1, new NearestAttackableTargetGoal<>(this, Player.class, true) {
            @Override public boolean canUse() { return isMonster() && super.canUse(); }
            @Override public boolean canContinueToUse() { return isMonster() && super.canContinueToUse(); }
        });
    }

    public boolean isMonster() {
        return this.entityData.get(MONSTER);
    }

    private void setMonster(boolean value) {
        this.entityData.set(MONSTER, value);
        this.refreshDimensions();
    }

    private void applyMonsterStats() {
        getAttribute(Attributes.MAX_HEALTH).setBaseValue(40.0D);
        getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(9.0D);
        getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(0.33D);
    }

    /** Called when the player makes Snowity angry. */
    public void becomeMonster(LivingEntity target) {
        setMonster(true);
        applyMonsterStats();
        setHealth(getMaxHealth());
        setTarget(target);
        playSound(SoundEvents.RAVAGER_ROAR, 1.5F, 0.7F);
        if (target instanceof Player p) say(p, ANGRY_LINES, true);
    }

    @Override
    public EntityDimensions getDimensions(Pose pose) {
        EntityDimensions base = super.getDimensions(pose);
        return isMonster() ? base.scale(2.0F) : base;
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
        if (MONSTER.equals(key)) refreshDimensions();
        super.onSyncedDataUpdated(key);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        // Calm Snowity cannot be attacked by players. Hitting him never makes him angry,
        // only mean words in chat do (see StartupHandler.onChat).
        if (!isMonster() && source.getEntity() instanceof Player player) {
            if (!level().isClientSide && sadCooldown <= 0) {
                sadCooldown = 60;
                say(player, SAD_LINES, false);
                if (level() instanceof ServerLevel sl) {
                    sl.sendParticles(ParticleTypes.FALLING_WATER, getX(), getY() + 0.5, getZ(), 8, 0.2, 0.2, 0.2, 0.0);
                }
            }
            return false;
        }
        return super.hurt(source, amount);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean ok = super.doHurtTarget(target);
        if (ok) {
            playSound(SoundEvents.GENERIC_EAT, 1.2F, 0.6F);
            if (target instanceof Player pl && random.nextInt(3) == 0) say(pl, BITE_LINES, true);
            if (target instanceof LivingEntity le && le.isDeadOrDying() && level().getServer() != null) {
                level().getServer().getPlayerList().broadcastSystemMessage(
                        Component.literal("").append(target.getDisplayName())
                                .append(Component.literal(" was eaten by Snowity")), false);
            }
        }
        return ok;
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (isMonster()) return InteractionResult.PASS;
        if (!level().isClientSide) {
            if (giftCooldown > 0) {
                player.displayClientMessage(
                        Component.literal("Snowity is resting... (" + (giftCooldown / 20 + 1) + "s)"), true);
            } else {
                giveGift(player);
            }
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    /** Gives the player a random helpful item. */
    public void giveGift(Player player) {
        if (!(level() instanceof ServerLevel sl)) return;
        giftCooldown = 600; // 30 seconds
        sl.sendParticles(ParticleTypes.SNOWFLAKE, getX(), getY() + 0.5, getZ(), 60, 0.5, 0.5, 0.5, 0.05);

        int roll = random.nextInt(100);
        ItemStack gift;
        if (roll < 25) gift = new ItemStack(Items.SNOWBALL, 16);
        else if (roll < 45) gift = new ItemStack(Items.IRON_INGOT, 3);
        else if (roll < 60) gift = new ItemStack(Items.GOLD_INGOT, 2);
        else if (roll < 72) gift = new ItemStack(Items.GOLDEN_APPLE, 1);
        else if (roll < 82) gift = new ItemStack(Items.COOKED_BEEF, 8);
        else if (roll < 90) gift = new ItemStack(Items.PACKED_ICE, 8);
        else if (roll < 96) gift = new ItemStack(Items.EMERALD, 3);
        else gift = new ItemStack(Items.DIAMOND, 2);

        Component name = gift.getHoverName();
        int count = gift.getCount();
        if (!player.getInventory().add(gift)) player.drop(gift, false);
        playSound(SoundEvents.SNOW_GOLEM_AMBIENT, 1.0F, 1.4F);
        say(player, GIFT_LINES, false);
        player.displayClientMessage(Component.literal("Snowity gives you " + count + "x ")
                .append(name).withStyle(ChatFormatting.AQUA), false);
    }

    @Override
    public void aiStep() {
        super.aiStep();
        if (level().isClientSide) {
            if (random.nextInt(isMonster() ? 2 : 4) == 0) {
                level().addParticle(isMonster() ? ParticleTypes.SMOKE : ParticleTypes.SNOWFLAKE,
                        getRandomX(0.6), getRandomY(), getRandomZ(0.6), 0, -0.05, 0);
            }
        } else {
            if (giftCooldown > 0) giftCooldown--;
            if (sadCooldown > 0) sadCooldown--;
            if (!isMonster()) {
                lifeTicks++;
                if (lifeTicks == THREE_DAYS - 12000) { // warning half a day before
                    Player w = level().getNearestPlayer(this, 32.0D);
                    if (w != null) w.sendSystemMessage(Component.literal("<Snowity> ")
                            .withStyle(ChatFormatting.WHITE).append(Component.literal(
                            "I feel strange... something is growing inside me...").withStyle(ChatFormatting.YELLOW)));
                }
                if (lifeTicks >= THREE_DAYS) {
                    Player near = level().getNearestPlayer(this, 32.0D);
                    if (near != null) near.sendSystemMessage(Component.literal("<Snowity> ")
                            .withStyle(ChatFormatting.WHITE).append(Component.literal(
                            "Three days have passed... I can't hold it anymore!!!")
                            .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD)));
                    becomeMonster(near); // near may be null, he still transforms
                }
            }
            if (!isMonster() && --talkTimer <= 0) {
                talkTimer = 400 + random.nextInt(400);
                Player near = level().getNearestPlayer(this, 8.0D);
                if (near != null) say(near, IDLE_LINES, false);
            }
        }
    }

    @Override public boolean removeWhenFarAway(double d) { return false; }

    @Override protected SoundEvent getAmbientSound() {
        return isMonster() ? SoundEvents.RAVAGER_AMBIENT : SoundEvents.SNOW_GOLEM_AMBIENT;
    }
    @Override protected SoundEvent getHurtSound(DamageSource s) { return SoundEvents.SNOW_GOLEM_HURT; }
    @Override protected SoundEvent getDeathSound() { return SoundEvents.SNOW_GOLEM_DEATH; }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putBoolean("Monster", isMonster());
        tag.putInt("GiftCooldown", giftCooldown);
        tag.putInt("LifeTicks", lifeTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        giftCooldown = tag.getInt("GiftCooldown");
        lifeTicks = tag.getInt("LifeTicks");
        if (tag.getBoolean("Monster")) {
            setMonster(true);
            applyMonsterStats();
        }
    }
}
