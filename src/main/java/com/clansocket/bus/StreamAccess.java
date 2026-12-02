package com.clansocket.bus;

import javax.inject.Inject;
import javax.inject.Singleton;

import com.clansocket.ClanSocketConfig;
import com.clansocket.panel.widgets.StreamGate;

@Singleton
public class StreamAccess
{
	@Inject
	private ClanSocketConfig config;
	@Inject
	private DataGrant grant;

	public boolean allows(final StreamGate gate)
	{
		return gate.isEnabled(config) || grant.covers(gate, System.currentTimeMillis());
	}
}
