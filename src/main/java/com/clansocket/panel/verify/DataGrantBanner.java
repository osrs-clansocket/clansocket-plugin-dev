package com.clansocket.panel.verify;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.util.Optional;

import javax.inject.Inject;
import javax.inject.Singleton;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import net.runelite.client.ui.ColorScheme;

import com.clansocket.ClanSocket;
import com.clansocket.ClanSocketConstants;
import com.clansocket.bus.DataGrant;
import com.clansocket.panel.PanelConstants;
import com.clansocket.panel.swingfactory.SwingFactory;
import com.clansocket.protocol.common.Payload;

@Singleton
public class DataGrantBanner extends JPanel
{
	private final ClanSocket socket;
	private final DataGrant grant;
	private final JLabel countdown = SwingFactory.smallLabel("", SwingConstants.RIGHT, ColorScheme.MEDIUM_GRAY_COLOR);
	private final JLabel subtitle = SwingFactory.smallLabel("", ColorScheme.LIGHT_GRAY_COLOR);

	@Inject
	@SuppressWarnings("PMD.ConstructorCallsOverridableMethod")
	public DataGrantBanner(final ClanSocket socket, final DataGrant grant) {
		this.socket = socket;
		this.grant = grant;
		setLayout(new BorderLayout(0, VerifyConstants.GAP));
		setBackground(ColorScheme.DARKER_GRAY_COLOR);
		setBorder(new CompoundBorder(new LineBorder(VerifyConstants.PULSE_GREEN, VerifyConstants.BORDER_WIDTH),
		        new EmptyBorder(PanelConstants.ROW_PADDING_Y, PanelConstants.ROW_PADDING_X, PanelConstants.ROW_PADDING_Y,
		                PanelConstants.ROW_PADDING_X)));
		setAlignmentX(Component.LEFT_ALIGNMENT);
		final JLabel title = SwingFactory.smallLabel(VerifyConstants.LABEL_TITLE_GRANT, PanelConstants.COLOR_GOLD_TEXT);
		add(SwingFactory.transparentRow(VerifyConstants.GAP, title, countdown, BorderLayout.EAST), BorderLayout.NORTH);
		add(subtitle, BorderLayout.CENTER);
		add(buildStop(), BorderLayout.SOUTH);
		grant.addListener(() -> SwingUtilities.invokeLater(this::refresh));
		new Timer(VerifyConstants.GRANT_REFRESH_MS, e -> refresh()).start();
		refresh();
	}

	private JButton buildStop()
	{
		final JButton stop = new JButton(VerifyConstants.LABEL_STOP);
		SwingFactory.applySmall(stop, null);
		SwingFactory.applyColors(stop, VerifyConstants.BTN_REJECT, Color.WHITE);
		stop.setFocusPainted(false);
		stop.addActionListener(e -> stop());
		return stop;
	}

	private void refresh()
	{
		final Optional<DataGrant.View> view = grant.current(System.currentTimeMillis());
		setVisible(view.isPresent());
		view.ifPresent(v ->
		{
			subtitle.setText(DataRequestText.grantSubtitle(v.getRequester(), v.getSwitchKeys()));
			final long left = Math.max(0L, v.getEndsAtMs() - ClanSocketConstants.DATA_GRANT_SLACK_MS
			        - System.currentTimeMillis());
			countdown.setText(String.format(VerifyConstants.FMT_COUNTDOWN, left / VerifyConstants.MS_PER_MINUTE,
			        (left % VerifyConstants.MS_PER_MINUTE) / VerifyConstants.MS_PER_SECOND));
		});
		revalidate();
		repaint();
	}

	private void stop()
	{
		final Optional<DataGrant.View> view = grant.current(System.currentTimeMillis());
		if (view.isEmpty())
		{
			return;
		}
		final long requestId = view.get().getRequestId();
		socket.send(new Payload(ClanSocketConstants.WS_TYPE_DATA_REQUEST_RESPONSE, ClanSocketConstants.WS_FIELD_REQUEST_ID,
		        requestId, ClanSocketConstants.WS_FIELD_ACTION, ClanSocketConstants.CONSENT_ACTION_STOP));
		grant.end(requestId);
	}

	@Override
	public Dimension getMaximumSize()
	{
		return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
	}
}
