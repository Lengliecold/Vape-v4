package gg.vape.module.blatant;

import gg.vape.Vape;
import gg.vape.event.EventHandler;
import gg.vape.event.EventPriority;
import gg.vape.event.impl.EventPacketSend;
import gg.vape.event.impl.EventPrePlayerTick;
import gg.vape.mapping.MappedClasses;
import gg.vape.module.Category;
import gg.vape.module.Mod;
import gg.vape.unmap.ModeOption;
import gg.vape.unmap.ModeSelection;
import gg.vape.value.ModeValue;
import gg.vape.value.NumberValue;
import gg.vape.wrapper.impl.CPacketPlayer_Rotation;
import gg.vape.wrapper.impl.EntityPlayerSP;
import gg.vape.wrapper.impl.Minecraft;
import gg.vape.wrapper.impl.NetworkManager;
import gg.vape.wrapper.impl.Packet;
import java.util.Random;

/**
 * 摇头丸（水影的 Derp）：只改服务端看到的朝向，本机视角不动。
 * 出站移动包的 yaw 被改写成“乱转”的角度，空闲时每 tick 补一个纯转头包。
 */
public class Derp
extends Mod {
    private final ModeOption staticOption = new ModeOption("Static");
    private final ModeOption offsetOption = new ModeOption("Offset");
    private final ModeOption randomOption = new ModeOption("Random");
    private final ModeOption jitterOption = new ModeOption("Jitter");
    private final ModeOption spinOption = new ModeOption("Spin");

    private final ModeValue yawMode;
    private final NumberValue speed;
    private final NumberValue range;

    private final Random random = new Random();
    private float staticYaw = Float.NaN;
    private float spinYaw = 0.0f;
    private float currentYaw = Float.NaN;
    private float currentPitch = 0.0f;
    private NetworkManager networkManager;

    public Derp() {
        super("Derp", -256, Category.OTHER, "摇头丸：别人看你头一直在乱转，自己屏幕视角不受影响");
        this.yawMode = ModeValue.create(this, "Yaw",
                "Static - 固定一个角度\nOffset - 在你当前视角的基础上偏移\nRandom - 每个包随机一个角度\nJitter - 当前视角左右抖\nSpin - 匀速转圈",
                this.randomOption,
                this.staticOption, this.offsetOption, this.randomOption,
                this.jitterOption, this.spinOption);
        this.speed = NumberValue.create(this, "Speed", "#", "°", 1.0, 20.0, 180.0, 1.0,
                "Spin 模式每次转多少度");
        this.range = NumberValue.create(this, "Range", "#", "°", 1.0, 45.0, 180.0, 1.0,
                "Offset / Jitter 模式的角度");
        this.addValue(this.yawMode, this.speed, this.range);
    }

    private float computeYaw(float baseYaw) {
        ModeSelection selection = (ModeSelection)this.yawMode.getValue();
        double rangeValue = this.range.getValue().doubleValue();
        if (selection == this.staticOption) {
            if (Float.isNaN(this.staticYaw)) {
                this.staticYaw = baseYaw;
            }
            return this.staticYaw;
        }
        if (selection == this.offsetOption) {
            return baseYaw + (float)rangeValue;
        }
        if (selection == this.jitterOption) {
            return baseYaw + (float)((this.random.nextDouble() * 2.0 - 1.0) * rangeValue);
        }
        if (selection == this.spinOption) {
            this.spinYaw += this.speed.getValue().floatValue();
            if (this.spinYaw > 180.0f) {
                this.spinYaw -= 360.0f;
            }
            return this.spinYaw;
        }
        return (float)(this.random.nextDouble() * 360.0 - 180.0);
    }

    @EventHandler
    public void onPrePlayerTick(EventPrePlayerTick event) {
        EntityPlayerSP player = Minecraft.thePlayer();
        if (player == null || player.isNull()) {
            return;
        }
        this.currentYaw = this.computeYaw(player.J());
        this.currentPitch = player.V();
        if (this.networkManager == null) {
            return;
        }
        try {
            this.networkManager.G(CPacketPlayer_Rotation.create(this.currentYaw, this.currentPitch, player.boolean_b()));
        }
        catch (Throwable throwable) {
            Vape.debugLog("[Derp] failed to send rotation packet: " + throwable);
        }
    }

    @EventHandler(priority=EventPriority.LOWEST)
    public void onPacketSend(EventPacketSend event) {
        if (event.getNetworkManager() != null) {
            this.networkManager = event.getNetworkManager();
        }
        Packet packet = event.getPacket();
        if (packet == null || packet.isNull()) {
            return;
        }
        if (!packet.isInstance(MappedClasses.qD)) {
            return;
        }
        EntityPlayerSP player = Minecraft.thePlayer();
        if (player == null || player.isNull()) {
            return;
        }
        float yaw = this.currentYaw;
        if (Float.isNaN(yaw)) {
            yaw = this.computeYaw(player.J());
        }
        Vape.INSTANCE.getMappings().Dq.trySetRotation(packet.getObject(), yaw, this.currentPitch);
    }

    @Override
    public void onDisable() {
        this.staticYaw = Float.NaN;
        this.spinYaw = 0.0f;
        this.currentYaw = Float.NaN;
    }

    @Override
    public boolean isBlatantMod() {
        return true;
    }
}
