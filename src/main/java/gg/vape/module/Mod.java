package gg.vape.module;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import gg.vape.Vape;
import gg.vape.config.ConfigJsonUtils;
import gg.vape.event.EventBus;
import gg.vape.event.EventListener;
import gg.vape.event.IEvent;
import gg.vape.event.impl.EventKeyPress;
import gg.vape.event.impl.EventModStateChange;
import gg.vape.input.BindActivationMode;
import gg.vape.notification.NotificationText;
import gg.vape.notification.NotificationType;
import gg.vape.notification.ReusableTextNotification;
import gg.vape.module.render.hud.HudModule;
import gg.vape.module.none.ClientSettings;
import gg.vape.ui.click.frame.Frame;
import gg.vape.ui.click.frame.impl.hud.HudModuleFrameBase;
import gg.vape.ui.click.frame.impl.main.ClickGuiModuleCardRenderState;
import gg.vape.unmap.Bendable;
import gg.vape.unmap.INamed;
import gg.vape.unmap.ModBendable;
import gg.vape.unmap.PropertyContainer;
import gg.vape.value.ModuleValueDisplayFormatter;
import gg.vape.value.SubModuleValue;
import gg.vape.value.Value;
import gg.vape.value.ValueDisplayDescriptor;
import gg.vape.wrapper.impl.Minecraft;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;
import org.jetbrains.annotations.Nullable;

public class Mod
extends PropertyContainer
implements INamed,
EventListener {
    private boolean enabled;
    private static String staticName;
    private final List<ValueDisplayDescriptor> valueDisplayDescriptors;
    private final ReusableTextNotification toggleNotification;
    private DelayedModuleToggleTask moduleRunnable;
    private final Bendable bind;
    protected Category category;
    private final List<Value<?, ?>> values;
    private boolean requiresBind;
    private boolean favorited;
    private final String name;
    private final int defaultKeybind;
    private final List<SubModule> subModules;
    private ModuleDisplayScope displayScope;
    private final int guiColor;
    private boolean developmentWarningShown;
    private boolean defaultVisible = true;
    private boolean visible = true;
    private final List<Value<?, ?>> allValues = new ArrayList();
