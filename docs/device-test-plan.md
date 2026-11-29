# Device verification gate (NOT RUN)

Use a dedicated test device/profile and synthetic SMS only. Never change the default SMS application for normal operation. A normal SMS from a personal test SIM will be preserved (sender policy); validating a positive case requires a legitimately controlled bulk sender or a dedicated debug notification fixture. Do not impersonate a production sender. Record OS, app version, device model and redacted results. Never include private message content or notification keys.

| ID | Scenario | Expected |
|---|---|---|
| A01 | Clean build and install | Debug APK installs; no SMS/internet/contact permissions in merged manifest |
| A02 | Fresh install without approval | Off / no intervention |
| A03 | Enable and grant notification access | State shows connection; no change of default messenger |
| A04 | Deny, retry, revoke | No intervention; truthful UI status |
| A05 | Supported single promo from test bulk sender | Candidate cancellation; confirm actual removal manually; SMS remains |
| A06 | Essential messages, including promo-like text | No dismissal |
| A07 | Group summary, mixed messages, truncated/redacted preview | No dismissal |
| A08 | Other app and unsupported/default switched app | No dismissal |
| A09 | Locked screen, app in background | Record detection, cancellation and sound latency |
| A10 | Restart, battery saver, force stop | Verify observed behavior; ordinary notifications continue if service down |
| A11 | Concurrent notification update for same key | Verify no legitimate notification loss; residual race is release blocker |
| A12 | Offline, network monitoring | No outbound traffic from app UID |
| A13 | Stop protection and uninstall | Messenger continues normal behavior |
| A14 | Android 15+ sensitive notification redaction | No attempt to bypass; leave notification alone |
| A15 | Usability with novice testers | Measure activation time, taps and whether they understand scope |

Gate: do not advance to public release until build, device tests and safety/UX evaluation are complete. No claim of 95% recall/99% precision or actual spam-folder transfer without evidence. If actual message notifications are not eligible due to layout, evaluate a separately tested parser; do not broaden cancellation indiscriminately.
