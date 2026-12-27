package com.iluha168.mc4d.coremod;

import net.neoforged.neoforgespi.transformation.ClassProcessorProvider;

public class MC4DCoreMod implements ClassProcessorProvider {
	@Override
	public void createProcessors(Context context, Collector collector) {
		collector.add(new RedirectMethodProcessor());
	}
}
