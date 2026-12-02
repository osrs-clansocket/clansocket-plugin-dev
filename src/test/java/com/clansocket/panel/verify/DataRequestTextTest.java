package com.clansocket.panel.verify;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;

import org.junit.Test;

public class DataRequestTextTest
{
	@Test
	public void scopeNamesSnapshotMinutesOrSeconds()
	{
		assertEquals("one snapshot", DataRequestText.scope(true, 300));
		assertEquals("1 minute", DataRequestText.scope(false, 60));
		assertEquals("5 minutes", DataRequestText.scope(false, 300));
		assertEquals("90 seconds", DataRequestText.scope(false, 90));
	}

	@Test
	public void switchListJoinsLabels()
	{
		assertEquals("Bank", DataRequestText.switchList(Collections.singletonList("streamBank")));
		assertEquals("Skills snapshot, Bank and Loot",
		        DataRequestText.switchList(Arrays.asList("streamSkillsSnapshot", "streamBank", "streamLoot")));
	}

	@Test
	public void subtitleNamesRequesterAndSite()
	{
		final String text = DataRequestText.subtitle("OSRS Clans", "Clan owner <Zezima>",
		        Collections.singletonList("streamBank"), true, 60);
		assertTrue(text.contains("<b>Clan owner &lt;Zezima&gt;</b> asks through OSRS Clans to read your Bank."));
		assertTrue(text.contains("This covers one snapshot."));
	}

	@Test
	public void subtitleWithoutRequesterNamesTheSite()
	{
		final String text = DataRequestText.subtitle("OSRS Clans", "", Collections.singletonList("streamBank"), false,
		        300);
		assertTrue(text.contains("<b>OSRS Clans</b> asks to read your Bank. This covers 5 minutes."));
	}
}
