package dev.meder.omf;

import dev.meder.omf.config.OmfConfig;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(OptimizedMederFeatures.MOD_ID)
public class OptimizedMederFeatures {

    public static final String MOD_ID = "optimizedmederfeatures";
    public static final Logger LOGGER = LoggerFactory.getLogger("OptimizedMederFeatures");

    public OptimizedMederFeatures() {
        LOGGER.info("Initializing Optimized Meder Features...");
        OmfConfig.get();
    }

}
