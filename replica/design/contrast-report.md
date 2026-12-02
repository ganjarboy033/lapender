# Contrast report

Command:

```bash
python3 replica/design/contrast.py replica/design/tokens.json
```

Result on 2026-12-02: **11/11 configured colour pairs pass** the selected WCAG thresholds.

- Text pairs: 4.5:1 minimum.
- UI boundary pair: 3:1 minimum.

This report validates the configured token pairs only. It does not replace device-level checks for overlays, disabled states, images, dynamic system colours, or text rendered over media.
