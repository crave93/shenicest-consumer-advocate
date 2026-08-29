# DEV_NO_REINSTALL_MODE — CA-20260829-OUTCOME01

- The installed APK is treated as the stable execution shell.
- Proxy/Windows changes (Planner, prompt, schema, Case ontology, candidate policy, and Role Safety) must not trigger APK reinstall.
- Small Android method-body changes should use Android Studio Apply Changes when available; do not default to full deploy.
- Never use `adb uninstall` or `am force-stop` for this project package.
- A full install is allowed only for manifest/service/resource or non-hot-swappable class/signature changes.
- Before a necessary full install, capture the current Accessibility component. Afterward run `tools/restore_dev_accessibility.ps1` and verify `accessibility_enabled`, enabled component, and bound service before any Case action.
- If shell restoration does not produce all three checks, stop at `NEED_USER_ACCESSIBILITY_REENABLE`.
