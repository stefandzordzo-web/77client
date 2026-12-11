package pl.client77.module;

import pl.client77.module.impl.CobwebAssist;
import pl.client77.module.impl.ErrorKiller;
import pl.client77.module.impl.FastPlace;
import pl.client77.module.impl.WaterAssist;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class ModuleManager {
    private static final List<Module> MODULES = new ArrayList<>();

    private ModuleManager() {}

    public static void init() {
        if (!MODULES.isEmpty()) return;
        MODULES.add(ErrorKiller.INSTANCE);
        MODULES.add(new FastPlace());
        MODULES.add(new WaterAssist());
        MODULES.add(new CobwebAssist());
    }

    public static List<Module> getModules() {
        return Collections.unmodifiableList(MODULES);
    }

    public static long enabledCount() {
        return MODULES.stream().filter(Module::isEnabled).count();
    }
}
