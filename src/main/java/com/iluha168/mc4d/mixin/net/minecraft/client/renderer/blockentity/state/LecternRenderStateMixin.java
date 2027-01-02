package com.iluha168.mc4d.mixin.net.minecraft.client.renderer.blockentity.state;

import com.iluha168.mc4d.api.net.minecraft.client.renderer.blockentity.state.LecternRenderState4;
import net.minecraft.client.renderer.blockentity.state.LecternRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LecternRenderState.class)
class LecternRenderStateMixin implements LecternRenderState4 {
	@Unique
	private float wRot;

	@Override
	public float wRot() {
		return this.wRot;
	}
	@Override
	public void setWRot(float wRot) {
		this.wRot = wRot;
	}
}
