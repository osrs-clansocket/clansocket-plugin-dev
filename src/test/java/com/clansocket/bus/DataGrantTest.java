package com.clansocket.bus;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.List;

import org.junit.Test;

import com.clansocket.panel.widgets.StreamGate;
import com.clansocket.protocol.common.Payload;

public class DataGrantTest
{
	private static final long NOW = 1_000_000L;

	private static DataGrant granted(final boolean snapshot)
	{
		final DataGrant grant = new DataGrant();
		grant.start(new DataGrant.View(7L, "Clan owner", Arrays.asList("streamBank", "streamXpGains"), snapshot,
		        NOW + 60_000L));
		return grant;
	}

	@Test
	public void snapshotKeepsFirstItemPerSwitch()
	{
		final DataGrant grant = granted(true);
		assertTrue(grant.offer(StreamGate.BANK, new Payload("bank_open"), NOW));
		assertFalse(grant.offer(StreamGate.BANK, new Payload("bank_close"), NOW));
		assertFalse(grant.covers(StreamGate.BANK, NOW));
		assertTrue(grant.covers(StreamGate.XP_GAINS, NOW));
	}

	@Test
	public void windowKeepsEveryItem()
	{
		final DataGrant grant = granted(false);
		grant.offer(StreamGate.XP_GAINS, new Payload("xp_gained"), NOW);
		grant.offer(StreamGate.XP_GAINS, new Payload("xp_gained"), NOW);
		final DataGrant.Drained drained = grant.drain().orElseThrow();
		assertEquals(7L, drained.getRequestId());
		assertEquals(2, drained.getItems().size());
		assertEquals("streamXpGains", drained.getItems().get(0).get("switch"));
	}

	@Test
	public void unlistedSwitchIsNotCovered()
	{
		assertFalse(granted(false).offer(StreamGate.LOCATION, new Payload("location"), NOW));
	}

	@Test
	public void grantEndsAtItsDeadline()
	{
		final DataGrant grant = granted(false);
		assertFalse(grant.covers(StreamGate.BANK, NOW + 60_001L));
		assertFalse(grant.current(NOW + 60_001L).isPresent());
	}

	@Test
	public void endDropsUnsentItems()
	{
		final DataGrant grant = granted(false);
		grant.offer(StreamGate.BANK, new Payload("bank_open"), NOW);
		grant.end(7L);
		assertFalse(grant.drain().isPresent());
		assertFalse(grant.covers(StreamGate.BANK, NOW));
	}

	@Test
	public void endOfAnotherRequestKeepsTheGrant()
	{
		final DataGrant grant = granted(false);
		grant.end(8L);
		assertTrue(grant.covers(StreamGate.BANK, NOW));
	}

	@Test
	public void switchKeysDropUnknownAndRepeated()
	{
		final List<String> keys = DataGrant.switchKeysOf(Arrays.asList("streamBank", "streamEverything", "streamBank"));
		assertEquals(Arrays.asList("streamBank"), keys);
	}
}
