package de.maxi.underwatertorches.core;

import net.minecraftforge.fml.relauncher.IFMLLoadingPlugin;

import java.util.Map;

/** Meldet bei Forge die Klasse an, die das Wasser ändert. Steht im Manifest des Jars als FMLCorePlugin. */
@IFMLLoadingPlugin.Name("UnderwaterTorches")
@IFMLLoadingPlugin.MCVersion("1.12.2")
@IFMLLoadingPlugin.SortingIndex(1001) // nach Forges Umbenennung der Methoden
@IFMLLoadingPlugin.TransformerExclusions("de.maxi.underwatertorches.core")
public class TorchPlugin implements IFMLLoadingPlugin {
    @Override
    public String[] getASMTransformerClass() {
        return new String[] {"de.maxi.underwatertorches.core.TorchTransformer"};
    }

    @Override
    public String getModContainerClass() {
        return null;
    }

    @Override
    public String getSetupClass() {
        return null;
    }

    @Override
    public void injectData(Map<String, Object> data) {
    }

    @Override
    public String getAccessTransformerClass() {
        return null;
    }
}
