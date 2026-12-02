package com.clansocket.bus;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import javax.inject.Singleton;

import com.clansocket.ClanSocketConstants;
import com.clansocket.panel.widgets.StreamGate;

import lombok.Value;

@Singleton
public class DataGrant
{
	@Value
	public static class View
	{
		long requestId;
		String requester;
		List<String> switchKeys;
		boolean snapshot;
		long endsAtMs;
	}

	@Value
	public static class Drained
	{
		long requestId;
		List<Map<String, Object>> items;
	}

	private final Object lock = new Object();
	private final List<Runnable> listeners = new ArrayList<>();
	private final Set<String> delivered = new HashSet<>();
	private final List<Map<String, Object>> items = new ArrayList<>();
	private View current;
	private long itemsRequestId;

	public void start(final View grant)
	{
		synchronized (lock)
		{
			current = grant;
			delivered.clear();
			items.clear();
		}
		fire();
	}

	public boolean covers(final StreamGate gate, final long nowMs)
	{
		synchronized (lock)
		{
			return coversLocked(gate, nowMs);
		}
	}

	public boolean offer(final StreamGate gate, final Object event, final long nowMs)
	{
		synchronized (lock)
		{
			if (!coversLocked(gate, nowMs))
			{
				return false;
			}
			final Map<String, Object> item = new LinkedHashMap<>();
			item.put(ClanSocketConstants.WS_FIELD_SWITCH, gate.configKey());
			item.put(ClanSocketConstants.WS_FIELD_EVENT, event);
			items.add(item);
			itemsRequestId = current.getRequestId();
			delivered.add(gate.configKey());
			return true;
		}
	}

	public Optional<Drained> drain()
	{
		synchronized (lock)
		{
			if (items.isEmpty())
			{
				return Optional.empty();
			}
			final Drained out = new Drained(itemsRequestId, new ArrayList<>(items));
			items.clear();
			return Optional.of(out);
		}
	}

	public Optional<View> current(final long nowMs)
	{
		synchronized (lock)
		{
			expireLocked(nowMs);
			return Optional.ofNullable(current);
		}
	}

	public void end(final long requestId)
	{
		synchronized (lock)
		{
			if (current == null || current.getRequestId() != requestId)
			{
				return;
			}
			current = null;
			items.clear();
		}
		fire();
	}

	public void endAny()
	{
		synchronized (lock)
		{
			if (current == null)
			{
				return;
			}
			current = null;
			items.clear();
		}
		fire();
	}

	public void addListener(final Runnable listener)
	{
		synchronized (lock)
		{
			listeners.add(listener);
		}
	}

	private boolean coversLocked(final StreamGate gate, final long nowMs)
	{
		expireLocked(nowMs);
		if (current == null || !current.getSwitchKeys().contains(gate.configKey()))
		{
			return false;
		}
		return !current.isSnapshot() || !delivered.contains(gate.configKey());
	}

	private void expireLocked(final long nowMs)
	{
		if (current != null && nowMs > current.getEndsAtMs())
		{
			current = null;
		}
	}

	private void fire()
	{
		final List<Runnable> snapshot;
		synchronized (lock)
		{
			snapshot = new ArrayList<>(listeners);
		}
		for (final Runnable l : snapshot)
		{
			l.run();
		}
	}

	public static List<String> switchKeysOf(final Collection<String> requested)
	{
		final List<String> known = new ArrayList<>();
		for (final String key : requested)
		{
			if (StreamGate.byConfigKey(key).isPresent() && !known.contains(key))
			{
				known.add(key);
			}
		}
		return known;
	}
}
