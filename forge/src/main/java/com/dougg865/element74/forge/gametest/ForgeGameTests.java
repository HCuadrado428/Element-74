package com.dougg865.element74.forge.gametest;

import com.dougg865.element74.Element74;
import com.dougg865.element74.gametest.ModGameTests;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraftforge.gametest.GameTestHolder;

import java.util.Collection;

@GameTestHolder(Element74.MOD_ID)
public class ForgeGameTests {
    @GameTestGenerator
    public static Collection<TestFunction> tests() {
        return ModGameTests.all();
    }
}
