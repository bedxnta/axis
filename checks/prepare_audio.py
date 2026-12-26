"""Prepare the two bundled recordings for the streaming compass mixer."""
from pathlib import Path
import subprocess

assets = Path(__file__).resolve().parents[1] / "app/src/main/assets"
for name in ("direction_other", "direction_north"):
    pcm = subprocess.check_output([
        "ffmpeg", "-nostdin", "-v", "error", "-i", str(assets / (name + ".ogg")),
        "-f", "s16le", "-ar", "48000", "-ac", "2", "-"
    ])
    # Remove only whole frames of digital silence after the recording.
    end = len(pcm)
    while end >= 4 and pcm[end-4:end] == bytes(4):
        end -= 4
    assert 0 < end <= 48000 * 4
    (assets / (name + ".pcm")).write_bytes(pcm[:end])
    print(name, end // 4, "stereo frames")
