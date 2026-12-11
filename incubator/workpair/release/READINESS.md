# Release readiness — blocked from commercial production

## Current artifact

Local Android beta, provisional identity `WorkPair Beta`, package `com.suanss.workpair.beta`. No billing is implemented. It must not be submitted as a functioning paid-upgrade app.

## Required before internal Play distribution

- [ ] Build, lint, automated and device test results recorded in `VALIDATION.md`.
- [ ] Review actual screenshots and exported PDF on a phone and desktop.
- [ ] Confirm Play Console developer identity and intended app record.
- [ ] Confirm app name/package availability; the beta ID is not automatically the production ID.
- [ ] Confirm support email and privacy-policy controller details.
- [ ] Publish a reviewed privacy policy at a working URL.
- [ ] Configure a new upload key and secure backup, or confirm an owner-approved signing arrangement. No existing keys/passwords have been copied.
- [ ] Upload to the appropriate internal test track and verify download/install from Play.

## Required before charging

- [ ] Evidence that target users complete a real job and deliver a report to their client.
- [ ] Choose tested price and free-use policy; public prices must match configured regional products.
- [ ] Implement supported Play Billing and a real non-consumable product or choose an explicitly approved paid-app business model.
- [ ] Verify purchase state, pending/canceled purchases, purchase authenticity, acknowledgement, restore and refunds; no fake success or local boolean unlock.
- [ ] Test actual billing from a Play-delivered build using license testers.
- [ ] Update privacy policy and Data safety to reflect the final SDKs and billing data paths.
- [ ] Verify unit economics and a repeatable acquisition channel using observed data.

## Required before production

- [ ] Complete mandatory closed testing and production-access application if applicable to the account.
- [ ] Confirm current target API, billing support, permissions and native-library requirements on submission day.
- [ ] Complete truthful content rating, target audience, advertising, app-access and Data safety forms.
- [ ] Verify accessibility, landscape, dark text contrast, system font scaling and supported Android versions.
- [ ] Test interrupted writes, low storage, image decoder failure, camera cancellation, process restart, backup/restore and PDF pagination.
- [ ] Replace provisional promotional assets with reviewed assets made from the final build.
- [ ] Confirm signing recoverability, version codes, rollback/incident plan, and support route.
- [ ] Submit the final reviewed artifact for review; track approval and rollout state. Upload/submission does not mean published.

## Owner input still needed

Spending ceiling (default zero); developer-account access; support contact; any identity, legal declarations or mandatory owner-only account actions. Do not put passwords or signing secrets in chat or tracked files.

No messages to testers/customers have been sent. Broad product delegation is not treated as authorization to send outbound messages on the user's behalf.
