package com.dougg865.element74;

import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class Element74 {
    public static final String MOD_ID = "element74";
    public static final Logger LOG = LoggerFactory.getLogger("Element 74");

    private Element74() {}

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
