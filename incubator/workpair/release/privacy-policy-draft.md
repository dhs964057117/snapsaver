# Privacy policy draft for the current WorkPair beta

**Not ready to publish:** the operator's identity, support contact, effective date and public URL need confirmation. This text describes the current source, and must be rechecked against the final packaged app and SDK inventory.

WorkPair stores report titles, client names, report dates, business names, notes and selected photo copies in its private storage on your device. The current beta has no account, advertising SDK, analytics SDK, billing SDK or app-operated cloud service. It does not request internet, location or broad photo-library access.

When you select an image, the app makes a local JPEG copy, resizing the long edge to at most 2,000 pixels and applying supported orientation information. Original image metadata is not included in this normalized copy. The original file on your device is not modified. The app may ask an installed camera app to take a photo and then import its result; that camera app has its own privacy practices.

Report dates are entered by you. The app does not certify original capture times, location, authorship or work completion.

When you choose to share, save or back up, the app writes the requested files to your selected destination or grants your selected receiving app access to the generated files. Reports and backups can contain personal or confidential information. The receiving apps and storage providers process that information under their own policies.

The app keeps local records until you remove them or uninstall it. Removing a report removes it from the visible report list, but photo copies that were referenced by deleted or replaced items may remain in private storage. Clearing app storage or uninstalling the app removes those private copies. Generated exports may remain in temporary app cache until Android clears it or the app is removed. Files you saved outside the app and files sent to others must be managed separately.

The current beta does not use Android cloud backup. You can explicitly export a ZIP backup and save it outside the app. A valid restore replaces the local report list and business name. Backups are not encrypted by WorkPair; use an appropriate private destination.

For support or privacy inquiries, use the operator's verified support contact, which must be added before distribution.

If billing, analytics, cloud storage or other data-processing services are added, this policy and the Play Data safety declaration must be updated before that version is released.

## Data safety working notes (not a submitted declaration)

- Review the final merged manifest, packaged libraries and network behavior.
- In the current source there are no app-operated remote data transfers.
- User-directed sharing/backup must be evaluated against Google's then-current declaration definitions.
- Do not claim that deleting one report immediately erases every internal photo/cache copy.
- Recheck everything after any SDK or business-model change.
