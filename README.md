# Free Enchant

A Fabric mod for Minecraft **26.1.2** that replaces the enchanting table's
random, level-costing menu with a free-pick menu: choose any enchantment,
choose any level (up to `MAX_PICKABLE_LEVEL` in `FreeEnchantMod.java`, default
10), click Apply. No XP levels, no lapis, no randomness.

## How it works

- A mixin (`EnchantmentTableBlockMixin`) intercepts right-clicking the
  enchanting table and opens a custom menu (`FreeEnchantMenu`) instead of the
  vanilla one.
- The custom screen (`FreeEnchantScreen`) lists every registered enchantment.
  Pick one, pick a level, hit Apply.
- Applying sends a small network packet to the server, which validates the
  enchantment id/level and writes it directly onto the item's enchantment
  data component — no XP or lapis is touched.

## Building via GitHub Actions (no local setup needed)

This project includes `.github/workflows/build.yml`, which builds the jar in
the cloud automatically.

1. Create a new (can be private) repo on GitHub and push this whole folder
   to it — e.g.:
   ```
   git init
   git add .
   git commit -m "Free Enchant mod"
   git branch -M main
   git remote add origin <your-repo-url>
   git push -u origin main
   ```
2. Go to your repo's **Actions** tab. A "Build" workflow run should start
   automatically (or click "Run workflow" if it didn't).
3. Once it finishes (green check), click into the run, scroll to
   **Artifacts**, and download `free-enchant-mod` — that's a zip containing
   the actual `.jar` file.
4. Drop that `.jar` into your Minecraft `mods` folder.

No Java, Gradle, or local setup required — GitHub's servers do the compiling
and dependency downloading for you.

## Building locally

This targets Minecraft 26.1.2, which is Fabric's first **unobfuscated**
release — it uses Mojang's official mappings directly (no more Yarn/remapping),
and requires **Java 25** and a recent Loom/Gradle.

1. Install JDK 25 and make sure `JAVA_HOME` points to it.
2. This project doesn't include a Gradle wrapper jar (binary files can't be
   fetched in the environment I built this in). If you have Gradle installed
   locally, run:
   ```
   gradle wrapper --gradle-version 9.4.1
   ```
   in the project root once — that will generate `gradlew`, `gradlew.bat`,
   and the wrapper jar for you. After that, use `./gradlew build` as usual.
3. `./gradlew build` — the output jar will be in `build/libs/`.
4. Drop the jar into your `mods` folder along with Fabric API 0.145.4+26.1.2
   or newer, running Fabric Loader 0.18.4+ on Minecraft 26.1.2.

## Heads-up on the Minecraft version

26.1 is very new (mid-2026) and past my reliable knowledge cutoff, so I
built this from Fabric's official porting docs rather than hands-on
experience with the exact API surface, and I wasn't able to compile it
against the real Minecraft jar in this environment (no network access to
Mojang/Fabric's Maven repos here). The overall structure (mixin into
`EnchantmentTableBlock#useWithoutItem`, a custom `AbstractContainerMenu` +
screen, applying enchantments via `EnchantmentHelper.updateEnchantments` and
`ItemEnchantments.Mutable`) reflects the current Mojang-mapped API, but if
you hit a compile error on a specific method/class name, it's most likely a
small rename — paste me the error and I'll fix it.

## Customizing

- `MAX_PICKABLE_LEVEL` in `FreeEnchantMod.java` — raise/lower the level cap.
- If you'd rather *keep* some cost (e.g. just remove randomness but keep XP
  cost, or keep lapis but drop levels), that's a one-line change in the
  `ServerPlayNetworking` receiver in `FreeEnchantMod.java` — just ask.
