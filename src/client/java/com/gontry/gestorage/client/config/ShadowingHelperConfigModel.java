package com.gontry.gestorage.client.config;

import io.wispforest.owo.config.annotation.Config;

@Config(name = "gestorage/shadowing_helper", wrapperName = "ShadowingHelperConfig")
public class ShadowingHelperConfigModel {
	public boolean enabled = false;
	public boolean showOutline = true;
	public boolean showTooltip = true;
}
