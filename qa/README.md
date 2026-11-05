QA profiles use isolated directories and ports: base 26941, modules 26942, fd-only 26943. Xvfb allocation: :143.

- `base`: FD fix7 + Mekanism core + port + separate QA probe.
- `modules`: base + Mekanism Tools + Generators.
- `fd-only`: FD fix7 + port + probe, no Mekanism classes at runtime.
- Probe source is not part of the mod JAR. It validates actual registered items, bound components, food duration/animation/effects/remainders, knife abilities/durability/tags, and recipe codec decoding plus presence in the real RecipeManager.
- `python3 qa/build-offline.py`: javac/ZIP fallback with fixed timestamps. This is not Gradle build evidence.
- `python3 qa/check-resources.py`: data/model/localization coverage and unchanged upstream texture/license hashes.
- `bash qa/run-server.sh <profile>`: actual NeoForge production server launch. To reproduce externally, populate its `libraries` from the 26.1.2.122 installer and `mods` with the pinned dependency JARs in evidence/dependencies.json.
- Standard Gradle build: `./gradlew build`; fleet offline build: `./gradlew -PplatformClasspath=qa/classpath.txt build`. Java 25, Gradle 9.2.1.

Runtime directories and dependency binaries are ignored. Logs under evidence/ are committed. Never infer server/world/gameplay/visual PASS from bootstrap/probe PASS.
