package com.clansocket.tracking.progression;

import javax.inject.Inject;
import javax.inject.Singleton;

import com.clansocket.bus.StreamAccess;
import com.clansocket.panel.widgets.StreamGate;
import com.clansocket.bus.GameChatTracker;
import com.clansocket.tracking.movement.LocationContext;

@Singleton
public class ClueCompletedTracker extends GameChatTracker
{
	@Inject
	private StreamAccess streams;
	@Inject
	private LocationContext locationContext;

	@Override
	protected void handleGameChat(final String text)
	{
		if (!streams.allows(StreamGate.CLUES))
		{
			return;
		}
		ClueCompletionParser.parse(text, locationContext.capture()).ifPresent(batcher::enqueue);
	}
}
