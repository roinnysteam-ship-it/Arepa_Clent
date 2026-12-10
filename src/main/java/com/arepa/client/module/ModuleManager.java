package com.arepa.client.module;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** Registro central de módulos; no contiene lógica de UI ni de renderizado. */
public final class ModuleManager {
    private final Map<String, Module> modulesById = new LinkedHashMap<>();

    public void register(Module module) {
        Objects.requireNonNull(module, "module");
        String id = module.getId();
        if (modulesById.containsKey(id)) {
            throw new IllegalArgumentException("Ya existe un módulo con id: " + id);
        }
        modulesById.put(id, module);
    }

    public Optional<Module> get(String id) {
        return Optional.ofNullable(modulesById.get(Objects.requireNonNull(id, "id")));
    }

    public List<Module> getAll() {
        return List.copyOf(modulesById.values());
    }

    public List<Module> getByCategory(ModuleCategory category) {
        Objects.requireNonNull(category, "category");
        List<Module> matching = new ArrayList<>();
        for (Module module : modulesById.values()) {
            if (module.getCategory() == category) matching.add(module);
        }
        return List.copyOf(matching);
    }

    public List<Module> getEnabled() {
        return modulesById.values().stream().filter(Module::isEnabled).toList();
    }

    public int size() {
        return modulesById.size();
    }
}
