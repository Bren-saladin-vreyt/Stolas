package com.svreg.stolas;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Stolas implements ClientModInitializer {
	public static final String MOD_ID = "stolas";
	public static final Logger LOG = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitializeClient() {
		LOG.info("Stolas loaded");
	}
}
