package com.vestalihy.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.settings.IKeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyConflictContext;

public class Keybinds {
    public static final String CATEGORY_VESTALIHY = "key.category.vestalihy";
    public static final KeyMapping THERMAL_VISION_KEY = new KeyMapping("key.vestalihy.thermal_vision", (IKeyConflictContext)KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, 78, "key.category.vestalihy");
    public static final KeyMapping LAUNCH_PTUR_KEY = new KeyMapping("key.vestalihy.launch_ptur", (IKeyConflictContext)KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, 32, "key.category.vestalihy");
    public static final KeyMapping CONTROL_UP = new KeyMapping("key.vestalihy.control_up", (IKeyConflictContext)KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, 265, "key.category.vestalihy");
    public static final KeyMapping CONTROL_DOWN = new KeyMapping("key.vestalihy.control_down", (IKeyConflictContext)KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, 264, "key.category.vestalihy");
    public static final KeyMapping CONTROL_LEFT = new KeyMapping("key.vestalihy.control_left", (IKeyConflictContext)KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, 263, "key.category.vestalihy");
    public static final KeyMapping CONTROL_RIGHT = new KeyMapping("key.vestalihy.control_right", (IKeyConflictContext)KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, 262, "key.category.vestalihy");
    // M — переключение сетки Сосна-У: чёрная / красная (ночной режим)
    public static final KeyMapping RETICLE_COLOR_KEY = new KeyMapping("key.vestalihy.reticle_color", (IKeyConflictContext)KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, 77, "key.category.vestalihy");
    // T — замер дальности (дальномер)
    public static final KeyMapping RANGE_FINDER_KEY = new KeyMapping("key.vestalihy.range_finder", (IKeyConflictContext)KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, 84, "key.category.vestalihy");
    // J — переключение активного модуля оптики на прицеле (по порядку подключения)
    public static final KeyMapping CYCLE_OPTICS_KEY = new KeyMapping("key.vestalihy.cycle_optics", (IKeyConflictContext)KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, 74, "key.category.vestalihy");
    // R — перезарядка ПЗРК «Верба» (ракета 9М340 из инвентаря в трубу)
    public static final KeyMapping VERBA_RELOAD_KEY = new KeyMapping("key.vestalihy.verba_reload", (IKeyConflictContext)KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, 82, "key.category.vestalihy");
    // K — повторный заход в последний прицел (если он в радиусе 4 блоков)
    public static final KeyMapping SCOPE_REENTRY_KEY = new KeyMapping("key.vestalihy.scope_reentry", (IKeyConflictContext)KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, 75, "key.category.vestalihy");
    // L — повторный заход в последний перископ (если он в радиусе 4 блоков)
    public static final KeyMapping PERISCOPE_REENTRY_KEY = new KeyMapping("key.vestalihy.periscope_reentry", (IKeyConflictContext)KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, 76, "key.category.vestalihy");
}
