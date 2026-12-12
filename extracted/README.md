# Picoboom — Contenuti estratti

App reale: **Picoboom: Impostore online** — `com.vanilla.picoboom` v1.0.59 (versionCode 78, category `GAME_TRIVIA`) by Vanilla b.v.
Sorgente: XAPK `picoboom_real.xapk` → `com.vanilla.picoboom.apk` → `assets/flutter_assets/assets/data/**/*.tsv.gz`.

L'app è Flutter: TUTTI i contenuti (anche quelli premium / stagionali / "hidden") sono **già dentro** l'APK come tabelle TSV gzip, gating solo lato UI/acquisto. Nessun download remoto del testo.

## File

| File | Cosa | N. carte |
|---|---|---|
| `readable/ALL_IT.md` | Tutto in italiano (con EN se diverso), in un solo doc | 5.347 |
| `readable/gamemodeTruth.md` | Verità (Truth) | 994 |
| `readable/gamemodeDares.md` | Obblighi (Dares) | 978 |
| `readable/gamemodeClassic.md` | Passa la Bomba (Classic) | 1.116 |
| `readable/gamemodeNameThree.md` | Nomina 3 | 1.052 |
| `readable/gamemodeTaboo.md` | Mima (Taboo) | 977 |
| `gamemode*.json` | Dati completi, tutte le 29 lingue `title_<lang>` | — |
| `imposter_packs.json` | Impostore: 73 pacchetti di coppie di parole (title/altTitle/hint) | 2.282 righe |
| `summary.json` | Riepilogo conteggi | — |

## Campi TSV (JSON)

`id, active, season, hot, isExampleFor, requiresNames, text{lang}` (+ `value/group` per GuessNumber).
`season` = `christmas` / `halloween` (stagionali). `isExampleFor` = 1 segna la carta demo/free mostrata; =0 le carte "premium"/gia` sbloccate nel gioco completo.

## Note

- `gamemodeGuessNumber` non è testo (logica gettoni/valori lot), escluso dal doc leggibile.
- `Taboo` ha `active=0` su ~198 righe (varianti), presenti comunque.
- 29 lingue: en `it` es de fr de pt nl pl ro ru sv tr uk bg hr hu el fi da nb cs ja ko vi zh zht th ar id.
