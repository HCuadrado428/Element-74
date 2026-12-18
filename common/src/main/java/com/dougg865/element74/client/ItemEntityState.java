package com.dougg865.element74.client;

import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;

/** Para las entidades que se dibujan con el modelo de un objeto. */
class ItemEntityState extends EntityRenderState {
    final ItemStackRenderState item = new ItemStackRenderState();
}
