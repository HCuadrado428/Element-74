package com.dougg865.element74.neoforge.gametest;

import com.dougg865.element74.Element74;
import com.dougg865.element74.gametest.ModGameTests;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.TestFunction;
import net.neoforged.neoforge.gametest.GameTestHolder;

import java.util.Collection;

@GameTestHolder(Element74.MOD_ID)
public class NeoForgeGameTests {
    @GameTestGenerator
    public static Collection<TestFunction> tests() {
        return ModGameTests.all();
    }
}
