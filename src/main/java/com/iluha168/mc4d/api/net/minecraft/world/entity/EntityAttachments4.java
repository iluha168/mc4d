package com.iluha168.mc4d.api.net.minecraft.world.entity;

import com.iluha168.mc4d.util.Err4;
import net.minecraft.world.entity.EntityAttachment;
import net.minecraft.world.entity.EntityAttachments;

/**
 * Implemented by {@link EntityAttachments}.
 */
public interface EntityAttachments4 {
	default EntityAttachments scale(float x, float y, float z, float w) { throw Err4.unimplemented(); }

	/**
	 * Implemented by {@link EntityAttachments.Builder}.
	 */
	interface Builder {
		default EntityAttachments.Builder attach(EntityAttachment attachment, float x, float y, float z, float w) { throw Err4.unimplemented(); }
	}
}
