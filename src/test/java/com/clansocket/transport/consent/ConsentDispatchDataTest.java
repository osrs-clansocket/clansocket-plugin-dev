package com.clansocket.transport.consent;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import org.junit.Test;

import com.clansocket.bus.DataGrant;
import com.clansocket.transport.VerifyRequestStore;
import com.google.gson.Gson;
import com.google.gson.JsonObject;

public class ConsentDispatchDataTest
{
	private static DataRequestStore dispatched(final String secondsAndSwitches)
	{
		final DataRequestStore store = new DataRequestStore();
		final ConsentDispatch dispatch = new ConsentDispatch(new VerifyRequestStore(), new ClaimConsentStore(), store,
		        new DataGrant());
		final JsonObject frame = new Gson().fromJson("{\"type\":\"data_request\",\"requestId\":3,"
		        + "\"requestingDisplayName\":\"OSRS Clans\",\"requester\":\"Clan owner\",\"mode\":\"window\","
		        + "\"expiresAt\":" + (System.currentTimeMillis() + 60_000L) + "," + secondsAndSwitches + "}",
		        JsonObject.class);
		dispatch.tryHandle("data_request", frame);
		return store;
	}

	@Test
	public void requestInRangeIsPrompted()
	{
		assertNotNull(dispatched("\"seconds\":300,\"switches\":[\"streamBank\"]").current());
	}

	@Test
	public void requestOutsideTheContractIsDropped()
	{
		assertNull(dispatched("\"seconds\":301,\"switches\":[\"streamBank\"]").current());
		assertNull(dispatched("\"seconds\":0,\"switches\":[\"streamBank\"]").current());
		assertNull(dispatched("\"switches\":[\"streamBank\"]").current());
		assertNull(dispatched("\"seconds\":60,\"switches\":[\"streamEverything\"]").current());
	}
}
