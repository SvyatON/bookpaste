package ru.svyaton.bookpaste;

import java.util.List;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class BookPasteMixinPlugin implements IMixinConfigPlugin {
    @Override public boolean shouldApplyMixin(String target, String mixin) {
        if (mixin.contains(".ViaFabric")) return FabricLoader.getInstance().isModLoaded("viafabric");
        if (mixin.contains(".Scholar")) return FabricLoader.getInstance().isModLoaded("scholar");
        if (mixin.contains(".Scribble")) {
            if (!FabricLoader.getInstance().isModLoaded("scribble")) return false;
            boolean modern = getClass().getClassLoader().getResource("me/chrr/scribble/screen/ScribbleBookEditScreen.class") != null;
            return mixin.endsWith("ScribbleLegacyPageLimitMixin") ? !modern : modern;
        }
        return true;
    }

    @Override public void onLoad(String mixinPackage) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> mine, Set<String> others) {}
    @Override public List<String> getMixins() {
        //? if <1.17 {
        /*return java.util.Collections.singletonList("ClientSettingsLanguageAccessor");*/
        //?} else {
        return null;
        //?}
    }
    @Override public void preApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
    @Override public void postApply(String target, ClassNode node, String mixin, IMixinInfo info) {}
}
