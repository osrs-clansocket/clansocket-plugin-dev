package com.clansocket.transport.consent;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;
import javax.inject.Singleton;

import com.clansocket.ClanSocketConstants;
import com.clansocket.bus.DataGrant;
import com.clansocket.transport.VerifyRequestStore;
import com.clansocket.util.Json;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

@Singleton
public final class ConsentDispatch
{
	private final VerifyRequestStore rsn;
	private final ClaimConsentStore claim;
	private final DataRequestStore data;
	private final DataGrant grant;

	@Inject
	public ConsentDispatch(final VerifyRequestStore rsn, final ClaimConsentStore claim, final DataRequestStore data,
	        final DataGrant grant) {
		this.rsn = rsn;
		this.claim = claim;
		this.data = data;
		this.grant = grant;
	}

	public boolean tryHandle(final String type, final JsonObject obj)
	{
		return handleRsn(type, obj) || handleClaim(type, obj) || handleData(type, obj);
	}

	private boolean handleRsn(final String type, final JsonObject obj)
	{
		if (ClanSocketConstants.WS_TYPE_RSN_VERIFY_REQUEST.equals(type))
		{
			rsn.submit(new VerifyRequestStore.Request(getId(obj), getDisplayName(obj), getRsn(obj), getExpiresAt(obj)));
			return true;
		}
		if (ClanSocketConstants.WS_TYPE_RSN_VERIFY_CANCELLED.equals(type))
		{
			rsn.cancel(getId(obj));
			return true;
		}
		return false;
	}

	private boolean handleClaim(final String type, final JsonObject obj)
	{
		if (ClanSocketConstants.WS_TYPE_CLAIM_CONSENT_REQUEST.equals(type))
		{
			claim.submit(new ClaimConsentStore.Request(getId(obj), getDisplayName(obj), getRsn(obj), getClanName(obj),
			        getExpiresAt(obj)));
			return true;
		}
		if (ClanSocketConstants.WS_TYPE_CLAIM_CONSENT_CANCELLED.equals(type))
		{
			claim.cancel(getId(obj));
			return true;
		}
		return false;
	}

	private boolean handleData(final String type, final JsonObject obj)
	{
		if (ClanSocketConstants.WS_TYPE_DATA_REQUEST.equals(type))
		{
			final List<String> switches = DataGrant.switchKeysOf(getSwitches(obj));
			final int seconds = getSeconds(obj);
			if (switches.isEmpty() || seconds < ClanSocketConstants.DATA_SECONDS_MIN
			        || seconds > ClanSocketConstants.DATA_SECONDS_MAX)
			{
				return true;
			}
			data.submit(new DataRequestStore.Request(getId(obj), getDisplayName(obj),
			        Json.optString(obj, ClanSocketConstants.WS_FIELD_REQUESTER), switches,
			        ClanSocketConstants.DATA_MODE_SNAPSHOT.equals(Json.optString(obj, ClanSocketConstants.WS_FIELD_MODE)),
			        seconds, getExpiresAt(obj)));
			return true;
		}
		if (ClanSocketConstants.WS_TYPE_DATA_REQUEST_CANCELLED.equals(type))
		{
			data.cancel(getId(obj));
			grant.end(getId(obj));
			return true;
		}
		return false;
	}

	private static List<String> getSwitches(final JsonObject obj)
	{
		final List<String> out = new ArrayList<>();
		final JsonElement switches = obj.get(ClanSocketConstants.WS_FIELD_SWITCHES);
		if (switches == null || !switches.isJsonArray())
		{
			return out;
		}
		for (final JsonElement e : switches.getAsJsonArray())
		{
			out.add(e.getAsString());
		}
		return out;
	}

	private static int getSeconds(final JsonObject obj)
	{
		final JsonElement seconds = obj.get(ClanSocketConstants.WS_FIELD_SECONDS);
		if (seconds == null || !seconds.isJsonPrimitive() || !seconds.getAsJsonPrimitive().isNumber())
		{
			return 0;
		}
		return seconds.getAsInt();
	}

	private static long getId(final JsonObject obj)
	{
		return obj.get(ClanSocketConstants.WS_FIELD_REQUEST_ID).getAsLong();
	}

	private static long getExpiresAt(final JsonObject obj)
	{
		return obj.get(ClanSocketConstants.WS_FIELD_EXPIRES_AT).getAsLong();
	}

	private static String getDisplayName(final JsonObject obj)
	{
		return obj.get(ClanSocketConstants.WS_FIELD_REQUESTING_DISPLAY_NAME).getAsString();
	}

	private static String getRsn(final JsonObject obj)
	{
		return obj.get(ClanSocketConstants.WS_FIELD_REQUESTED_RSN).getAsString();
	}

	private static String getClanName(final JsonObject obj)
	{
		return obj.get(ClanSocketConstants.WS_FIELD_REQUESTED_CLAN_NAME).getAsString();
	}
}
