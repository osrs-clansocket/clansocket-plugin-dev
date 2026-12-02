package com.clansocket.panel.verify;

import java.util.ArrayList;
import java.util.List;

import com.clansocket.panel.widgets.StreamGate;
import com.clansocket.util.Strings;

public final class DataRequestText
{
	private DataRequestText() {
	}

	public static String subtitle(final String requestingName, final String requester, final List<String> switchKeys,
	        final boolean snapshot, final int seconds)
	{
		final String asker = escape(requestingName);
		final String switches = switchList(switchKeys);
		final String scope = scope(snapshot, seconds);
		if (Strings.isEmpty(requester) || requester.equals(requestingName))
		{
			return String.format(VerifyConstants.FMT_SUBTITLE_DATA_DIRECT, VerifyConstants.SUBTITLE_WIDTH, asker,
			        switches, scope);
		}
		return String.format(VerifyConstants.FMT_SUBTITLE_DATA, VerifyConstants.SUBTITLE_WIDTH, escape(requester),
		        asker, switches, scope);
	}

	public static String grantSubtitle(final String requester, final List<String> switchKeys)
	{
		return String.format(VerifyConstants.FMT_SUBTITLE_GRANT, VerifyConstants.SUBTITLE_WIDTH,
		        switchList(switchKeys), escape(requester));
	}

	public static String switchList(final List<String> switchKeys)
	{
		final List<String> labels = new ArrayList<>();
		for (final String key : switchKeys)
		{
			labels.add(StreamGate.byConfigKey(key).map(StreamGate::displayName).orElse(key));
		}
		if (labels.size() <= 1)
		{
			return String.join("", labels);
		}
		final String head = String.join(VerifyConstants.LIST_SEPARATOR, labels.subList(0, labels.size() - 1));
		return head + VerifyConstants.LIST_LAST_SEPARATOR + labels.get(labels.size() - 1);
	}

	public static String scope(final boolean snapshot, final int seconds)
	{
		if (snapshot)
		{
			return VerifyConstants.SCOPE_SNAPSHOT;
		}
		if (seconds == VerifyConstants.SECONDS_PER_MINUTE)
		{
			return VerifyConstants.SCOPE_ONE_MINUTE;
		}
		if (seconds % VerifyConstants.SECONDS_PER_MINUTE == 0)
		{
			return String.format(VerifyConstants.FMT_SCOPE_MINUTES, seconds / VerifyConstants.SECONDS_PER_MINUTE);
		}
		return String.format(VerifyConstants.FMT_SCOPE_SECONDS, seconds);
	}

	private static String escape(final String text)
	{
		if (text == null)
		{
			return "";
		}
		return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
	}
}
