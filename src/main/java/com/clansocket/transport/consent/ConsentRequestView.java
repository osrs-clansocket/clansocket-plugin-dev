package com.clansocket.transport.consent;

public interface ConsentRequestView
{
	long getRequestId();

	long getExpiresAtMs();

	String getRequestingDisplayName();

	default String getRequestedRsn()
	{
		return "";
	}

	default String getRequestedClanName()
	{
		return "";
	}
}
