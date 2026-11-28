# Third-party notices

Budget Ku is MIT licensed (see [LICENSE](LICENSE)). It bundles or vendors the following
third-party material, which keeps its own license.

## Bundled assets

### Material Design icons

The vector drawables under `app/src/main/res/drawable/` that follow the Material Design icon set
(`ic_arrow_back_*`, `ic_baseline_navigate_next_24`, `ic_photo_*`, `ic_problem`, `ic_edit`,
`calc_ic_backspace`) are derived from Google's Material Design Icons.

- Copyright Google LLC
- Licensed under the **Apache License, Version 2.0**
  (<http://www.apache.org/licenses/LICENSE-2.0>).

### Comfortaa font

`app/src/main/res/font/comfortaa_regular.ttf`, `comfortaa_bold.ttf`, `comfortaa_light.ttf`

- Copyright 2008 The Comfortaa Project Authors (<https://github.com/googlefonts/comfortaa>)
- Licensed under the **SIL Open Font License, Version 1.1**.
- Full license text: <https://openfontlicense.org/open-font-license-official-text/>
  (also shipped as `OFL.txt` upstream).

The OFL permits bundling and redistribution with an application, including a commercial one,
provided the font files are not sold on their own and the license notice is retained. The font
files here are unmodified.

## Vendored source

### Calculator dialog — `app/src/main/java/com/anangkur/budgetku/calcDialog/`

Vendored from Nicolas Maltais' calculator dialog library
(<https://github.com/maltaisn/calcdialoglib>, published as `com.maltaisn:calcdialoglib`).

- Copyright 2019 Nicolas Maltais
- Licensed under the **Apache License, Version 2.0**
  (<http://www.apache.org/licenses/LICENSE-2.0>).

The original copyright and license header is retained in `CalcDialog.java`.

### Currency EditText — `app/src/main/java/com/anangkur/budgetku/currencyEditText/`

Vendored from Abhinay Me's `CurrencyEditText`
(<https://github.com/AbhinayMe/currency-edittext>), which is distributed under the
**Apache License, Version 2.0** (<http://www.apache.org/licenses/LICENSE-2.0>).

Files: `CurrencyEditText.java`, `CurrencySymbols.java`. Class and package names were changed when
the code was vendored into this app; no other modification is claimed.

## Runtime dependencies

Third-party libraries are declared in `buildSrc/src/main/java/Depedencies.kt` and resolved from
Google Maven, Maven Central and JitPack. Their licenses are those of their upstream projects; the
ones with attribution requirements at distribution time (Apache-2.0, OFL) are the two sources and
the font above, plus the AndroidX libraries shipped as AARs whose notices travel inside the
artifacts.
