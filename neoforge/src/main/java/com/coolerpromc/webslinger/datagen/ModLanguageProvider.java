package com.coolerpromc.webslinger.datagen;

import com.coolerpromc.webslinger.Constants;
import com.coolerpromc.webslinger.item.ModItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

public class ModLanguageProvider extends LanguageProvider {
    public ModLanguageProvider(PackOutput output) {
        super(output, Constants.MODID, "en_us");
    }

    @Override
    protected void addTranslations() {
        add(ModItems.WEB_SHOOTER.get(), "Web Shooter");
        add(ModItems.WEB_FLUID_CARTRIDGE.get(), "Web Fluid Cartridge");

        add("creativetab.webslinger", "Web Slinger");

        add("key.category.webslinger.web_slinger", "Web Slinger");
        add("key.webslinger.swing", "Web Swing (hold) / Web Zip (double-tap)");
        add("key.webslinger.reload", "Reload Web Shooter");

        add("tooltip.webslinger.web_fluid", "Web fluid: %s / %s");
        add("tooltip.webslinger.web_shooter.wear", "Hold it, or wear it in a Curios / Trinkets wrist slot");
        add("tooltip.webslinger.web_shooter.swing", "Hold [R] to swing");
        add("tooltip.webslinger.web_shooter.zip", "Double-tap [R] to zip");
        add("tooltip.webslinger.web_shooter.reload", "Use it or press [V] to refill from a Web Fluid Cartridge");
        add("tooltip.webslinger.web_fluid_cartridge", "Use to refill your Web Shooter");

        add("message.webslinger.empty", "Web Shooter is empty - press [V] to reload");
        add("message.webslinger.full", "Web Shooter is already full");
        add("message.webslinger.no_cartridge", "No Web Fluid Cartridge in your inventory");

        add("subtitles.webslinger.web_shoot", "Web shoots");
        add("subtitles.webslinger.web_swing", "Web line whooshes");
        add("subtitles.webslinger.web_empty", "Web Shooter clicks empty");
        add("subtitles.webslinger.reload", "Web Shooter refills");
    }
}
