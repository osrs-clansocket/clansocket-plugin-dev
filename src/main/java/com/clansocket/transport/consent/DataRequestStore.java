package com.clansocket.transport.consent;

import java.util.List;

import javax.inject.Singleton;

import lombok.Value;

@Singleton
public final class DataRequestStore extends AbstractConsentRequestStore<DataRequestStore.Request>
{
	@Value
	public static class Request implements ConsentRequestView
	{
		long requestId;
		String requestingDisplayName;
		String requester;
		List<String> switchKeys;
		boolean snapshot;
		int seconds;
		long expiresAtMs;
	}
}
