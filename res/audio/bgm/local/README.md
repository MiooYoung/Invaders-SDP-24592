# Local team theme track

Place a recording you are allowed to use at:

```
res/audio/bgm/local/chinese_can_fly.wav
```

When this file exists, the Records screen and new-personal-best results play it
instead of the bundled original loop `res/audio/bgm/music_chinese_can_fly.wav`
(see `audio.TeamTheme`, Jira KAN-38).

Everything in this folder except this README is ignored by Git, so local tracks
stay on your machine and are never committed. Use PCM WAV (16-bit; 44.1 or
48 kHz, mono or stereo); other formats are not supported by the game's audio
system.
