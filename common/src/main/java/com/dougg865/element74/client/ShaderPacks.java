package com.dougg865.element74.client;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/** Lo que hay que saber de Iris cuando está instalado. No hace falta tenerlo. */
final class ShaderPacks {
    private static final MethodHandle SHADOW_PASS = find();

    private ShaderPacks() {}

    private static MethodHandle find() {
        try {
            Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
            MethodHandles.Lookup lookup = MethodHandles.publicLookup();
            Object iris = lookup.findStatic(api, "getInstance", MethodType.methodType(api)).invoke();
            return lookup.findVirtual(api, "isRenderingShadowPass", MethodType.methodType(boolean.class)).bindTo(iris);
        } catch (Throwable e) {
            return null;
        }
    }

    /** Se está dibujando desde el sol, para las sombras. */
    static boolean drawingShadows() {
        if (SHADOW_PASS == null) return false;
        try {
            return (boolean) SHADOW_PASS.invoke();
        } catch (Throwable e) {
            return false;
        }
    }
}
