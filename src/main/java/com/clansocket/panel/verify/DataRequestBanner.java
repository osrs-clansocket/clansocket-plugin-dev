package com.clansocket.panel.verify;

import javax.inject.Inject;
import javax.inject.Singleton;

import net.runelite.client.callback.ClientThread;

import com.clansocket.CSTrackerRegistry;
import com.clansocket.ClanSocket;
import com.clansocket.ClanSocketConstants;
import com.clansocket.bus.DataGrant;
import com.clansocket.tracking.inventory.BankSessionTracker;
import com.clansocket.transport.consent.ConsentRequestView;
import com.clansocket.transport.consent.DataRequestStore;

@Singleton
public class DataRequestBanner extends AbstractConsentBanner
{
	private final DataGrant grant;
	private final ClientThread clientThread;
	private final CSTrackerRegistry trackers;
	private final BankSessionTracker bank;

	@Inject
	@SuppressWarnings({"PMD.ConstructorCallsOverridableMethod", "checkstyle:ParameterNumber"})
	public DataRequestBanner(final ClanSocket socket, final DataRequestStore store, final DataGrant grant,
	        final ClientThread clientThread, final CSTrackerRegistry trackers, final BankSessionTracker bank) {
		super(socket, VerifyConstants.LABEL_TITLE_DATA, store);
		this.grant = grant;
		this.clientThread = clientThread;
		this.trackers = trackers;
		this.bank = bank;
	}

	@Override
	protected String subtitleFormat()
	{
		return VerifyConstants.FMT_SUBTITLE_DATA;
	}

	@Override
	protected String rejectConfirmMessage()
	{
		return VerifyConstants.REJECT_CONFIRM_MESSAGE_DATA;
	}

	@Override
	protected String responseFrameType()
	{
		return ClanSocketConstants.WS_TYPE_DATA_REQUEST_RESPONSE;
	}

	@Override
	protected String subtitleFor(final ConsentRequestView view)
	{
		final DataRequestStore.Request request = (DataRequestStore.Request) view;
		return DataRequestText.subtitle(request.getRequestingDisplayName(), request.getRequester(),
		        request.getSwitchKeys(), request.isSnapshot(), request.getSeconds());
	}

	@Override
	protected void onConfirmed(final ConsentRequestView view)
	{
		final DataRequestStore.Request request = (DataRequestStore.Request) view;
		final String requester = request.getRequester().isEmpty()
		        ? request.getRequestingDisplayName()
		        : request.getRequester();
		final long endsAtMs = System.currentTimeMillis() + request.getSeconds() * VerifyConstants.MS_PER_SECOND
		        + ClanSocketConstants.DATA_GRANT_SLACK_MS;
		grant.start(new DataGrant.View(request.getRequestId(), requester, request.getSwitchKeys(), request.isSnapshot(),
		        endsAtMs));
		clientThread.invokeLater(() ->
		{
			trackers.broadcastResetForReconnect();
			bank.offerLastSnapshot();
		});
	}
}
