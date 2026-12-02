package com.clansocket.bus;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import com.clansocket.panel.widgets.StreamGate;
import com.clansocket.protocol.common.Payload;

public class EventBatcherSwitchTest
{
	@Test
	public void inventoryContainerTakesTheInventorySwitch()
	{
		assertEquals(StreamGate.INVENTORY,
		        EventBatcher.switchOf(new Payload("container", "containerLabel", "INVENTORY")));
	}

	@Test
	public void equipmentContainerTakesNoSwitch()
	{
		assertNull(EventBatcher.switchOf(new Payload("container_delta", "containerLabel", "EQUIPMENT")));
	}

	@Test
	public void identityTakesNoSwitch()
	{
		assertNull(EventBatcher.switchOf(new Payload("identity")));
	}

	@Test
	public void bankEventTakesTheBankSwitch()
	{
		assertEquals(StreamGate.BANK, EventBatcher.switchOf(new Payload("bank_close")));
	}
}
