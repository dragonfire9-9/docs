package dev.nclient.module;

import dev.nclient.module.impl.*;
import java.util.ArrayList;
import java.util.List;

public class ModuleManager {
    private final List<Feature> modules = new ArrayList<>();

    public ModuleManager() {
        CombatModules.register(this);
        MovementModules.register(this);
        PlayerModules.register(this);
        RenderModules.register(this);
        WorldModules.register(this);
        MiscModules.register(this);
    }
    public void add(Feature m) { modules.add(m); }
    public List<Feature> all() { return modules; }
    public List<Feature> in(Category c) { return modules.stream().filter(m -> m.category == c).toList(); }
    public <T extends Feature> T get(Class<T> c) { for (Feature m : modules) if (c.isInstance(m)) return c.cast(m); return null; }
    public Feature byName(String n) { for (Feature m : modules) if (m.name.equalsIgnoreCase(n)) return m; return null; }
    public void tick() { for (Feature m : modules) if (m.enabled) { try { m.onTick(); } catch (Throwable t) { t.printStackTrace(); } } }
}
