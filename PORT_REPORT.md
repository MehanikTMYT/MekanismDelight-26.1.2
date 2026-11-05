# MekanismDelight 26.1.2 standalone port — QA candidate, HOLD

Дата: 2026-11-05. Minecraft 26.1.2 / NeoForge 26.1.2.122 / Java 25.

Полноценный технический порт ещё **не принят**: игровая сессия, визуальный тест и Gradle build заблокированы ограничениями текущего sandbox. Рекомендация: **HOLD / НЕ MERGE до закрытия QA**, а не MERGE по факту компиляции.

## Источник и лицензии

- Upstream: https://github.com/mochi-753/MekanismDelight, `main`, HEAD `757f569d5097105082bcfae8de45b5417f51a039` (2026-02-20). Forge 1.20.1, версия 1.1.3, 28 Java-файлов (24 runtime + 4 datagen).
- Проверка GitHub branches: только `main`. Поиск репозиториев также нашёл `sae220/MekanismDelight`: отдельный data-only проект, ветка `1.20.1`, HEAD `852ee113eebc93c13ebbc31c2dfea65bcf2c2ead`. Это не готовый Java-порт данного мода.
- Modrinth: https://modrinth.com/mod/mekanismdelight — заявлен Forge 1.20.1. В проверенных публичных источниках совместимый 26.1.2-порт не найден. Глобальную полноту поиска гарантировать нельзя.
- Исходники и бинарные ресурсы получены через подключённый GitHub API: shell DNS недоступен. Импортирован проверяемый snapshot; локальный root commit не выдаётся за исходный Git-коммит upstream. Скриншоты из upstream `docs/` не импортировались, runtime-ресурсы импортированы.
- MIT: собственный LICENSE + четыре исходных LICENSES (Mekanism, Farmer's Delight, Mekanism Extras, Evolved Mekanism) + NOTICE сохранены и включены в JAR. Побайтовые Git blob hash проверки 38 текстур/лицензий проходят. Названия upstream и правообладатели сохранены.

## Зависимости и реальные API

Файлы и SHA256: `evidence/dependencies.json`.

- Farmer's Delight: `/root/home/forks/pack-libs/fd/farmersdelight-1.3.3-fix7-26.1.2.jar`.
- Mekanism core / Tools / Generators: `/root/build-farm/build-farm/m2/repository/mekanism/Mekanism/26.1.2-10.8.0.homebaked/`.
- Точные Minecraft/NeoForge compile JAR скопированы в собственный `port-libs` из read-only доступа к существующему QA-кэшу Ocean's Delight; чужое дерево не изменялось.
- Использованы `javap`, bytecode FD, исходники MC 26.1.2 и локального Mekanism. Сигнатуры и bytecode сохранены в `evidence/api-signatures.txt`, `evidence/fd-bytecode.txt`.
- Проверенные изменения: `DeferredRegister.Items/Blocks`, автоматически назначаемые resource keys, constructor-injected IEventBus, `FoodProperties.Builder.saturationModifier/alwaysEdible`, Consumable/USE_REMAINDER, Holder<MobEffect>, актуальные tooltips, nullable radiation capability, `MekanismToolsConfig.materials`, MaterialCreator.getDurability.
- FD fix7 не добавляет drinking animation в DrinkableItem: явно установлен Consumable. FD postHurtEnemy уже снимает 1 durability: Weapon имеет 0 дополнительного урона предмету. Сохранены исходные vanilla-tier + Mekanism bonus attack values.

## Перенесённые функции

Сохранены все 45 исходных item IDs, block ID `alloy_jelly_medley` и 42 recipe IDs. Точный перечень: `evidence/resource-audit.json`.

| Интеграция | Предметы | Состояние |
|---|---:|---|
| Mekanism core | 16 | Runtime registry/components и 13 рецептов проверены |
| Generators | 2 | Runtime registry/components и 2 рецепта проверены |
| Tools | 6 | Registry, durability, attack/tool components, knife abilities/tags и 6 рецептов проверены |
| Extras | 8 | Код/данные перенесены; совместимый JAR для runtime QA не найден |
| Evolved | 10 | Код/данные перенесены; совместимый JAR для runtime QA не найден |
| Evolved Tools | 3 | Изолированный условный адаптер; нужен настоящий target emtools JAR для проверки material API |

Core: formerly_robit, robit_stew, три alloy shakes, три alloy jellies, medley block/item, polonium ice cream, три hamburger, salted rice ball, SPS pie, antimatter stew. Generators: fissile fuel и D-T drinks. Tools: bronze/lapis/osmium/refined glowstone/refined obsidian/steel knives.

Сохранены питание/насыщение, быстрое поедание jelly (16 ticks), случайное снятие ограниченного числа вредных эффектов shakes, Comfort (300 ticks), Nourishment (6000 ticks), дозы радиации, урон Robit stew, взрыв/смерть от antimatter stew и 1% награда SPS pie. Награда SPS исправлена на server-only. Фактические эффекты на игроке ещё не проверены.

Ресурсы: 45 новых item definitions с исходными model JSON/PNG; единственное блюдо-блок и его servings; singular registry directories (`recipe`, `advancement`, `tags/item`); Forge conditional wrappers заменены на NeoForge registered conditions; ingredient strings, output id, Mekanism snake_case chemicals/fluid/item inputs; актуальный FD cutting result format. Сохранены en_us/ja_jp, добавлен отсутствовавший ключ SPS pie. Теги перенесены на `c:` с актуальными foods/bread, foods/leafy_green, tools/knife. У block loot добавлено условие регистрации предмета.

Отсутствующие модули не инициируют свои registries. Evolved Tools дополнительно требует фактического `emtools`, а не только `mekanismtools`; его классы не разрешаются в базовом профиле. Никаких API-заглушек и правок зависимостей нет. Однако reflection material adapter Evolved Tools ещё не подтверждён целевым JAR и не является основанием для заявления полной совместимости.

## QA

| Проверка | Результат и граница доказательства |
|---|---|
| BUILD / javac Java 25 | PASS по точному target classpath; воспроизводимый JAR создан fallback-скриптом |
| BUILD / Gradle 9.2.1 | BLOCKED до project configuration: FileLockContentionHandler / usable wildcard IP (EPERM сокетов) |
| SERVER / core bootstrap | PASS registry 16 items; 13 loaded recipes, 29 корректно пропущены |
| SERVER / Tools + Generators bootstrap | PASS registry 24 items; 21 loaded recipes, 21 корректно пропущен |
| SERVER / без Mekanism | PASS bootstrap 0 optional items, 0 loaded / 42 skipped recipes; нет linkage-ошибок |
| SERVER / полноценный dedicated | BLOCKED: TCP socket creation EPERM, нет Done / игрового соединения |
| GAMEPLAY | PARTIAL: компоненты, теги, ножевые способности, recipe codecs + наличие в реальном RecipeManager проверены отдельным QA-модом; употребление/бой/машины на игроке не проверены |
| CLIENT / VISUAL | BLOCKED: Xvfb :143 не может создать UNIX listening sockets; реальный client launch остановлен на glfwInit failed. VISUAL PASS не заявляется |
| SAVE/RELOAD | НЕ PASS: level.dat создаётся и повторно читается при повторных bootstrap запусках, но мир не прошёл полноценную игровую загрузку/тики |
| RESOURCE/LICENSE | PASS: JSON, item definitions, локализация, 38 исходных asset/license hashes |

Финальные запуски: `evidence/final-server-*.log`. QA probe отдельный, не входит в mod JAR: `qa/probe/src/PortProbe.java`. Проверки компонентов выполняются после DefaultDataComponentsBoundEvent, а не на раннем FMLCommonSetup. Первые логи с неверным временем probe оставлены как диагностическая история, не как итоговое доказательство.

В локальном Mekanism JAR также обнаружены 12 уже сломанных FD compatibility sawing recipes: `mekanism:compat/farmersdelight/sawing/*`, старый `item_input` без ingredient. Они не относятся к рецептам MekanismDelight; исходники/JAR Mekanism не менялись. В наших загруженных рецептах ошибок декодирования нет.

Статический model audit отмечает 9 ссылок на текстуры отсутствующих Extras/Evolved. Они относятся к условным предметам; визуальная корректность при установке соответствующих модулей должна быть проверена с их настоящими ресурсами.

## Что нужно для MERGE

1. Разрешённые локальные сокеты и доступная Gradle-среда: выполнить Gradle build.
2. Dedicated server core и core+Tools+Generators до Done, реальные предметы/рецепты/машины/эффекты на игроке, сохранение всех измерений и повторная загрузка мира.
3. Клиент на отдельном DISPLAY: модели всех доступных предметов, medley servings, drinking/eating, tooltips, en_us/ja_jp, screenshots.
4. Настоящие target Extras/Evolved/emtools JAR: проверить регистры, материалы трёх Evolved Tools knives, ingredient tags и 9 внешних текстур. До этого расширенные интеграции считаются непроверенными.
5. Отдельно устранить ошибки Mekanism compatibility recipes в задаче владельца зависимости; здесь их не маскировать.

## Изоляция и передача

Отдельный Git-репозиторий `/root/home/forks/MekanismDelight-26.1.2`, ветка `port/26.1.2`. Не было push, изменений production, Food-Compendium и modules/*.list, чужих worktree или остановки чужих процессов. Compile: один worker / Xmx1G; runtime: Xmx1800m, ActiveProcessorCount=2. Финальные профили запускались последовательно. Порты 26941–26943, DISPLAY :143.

Артефакт: `artifacts/mekanismdelight-1.1.3-26.1.2-port.1.jar`; SHA256 в `artifacts/SHA256SUMS`. Это QA candidate, не production-ready релиз.

Дополнительная просьба про глобальные навыки OpenCode: обнаружены 17 навыков, но `/root/.codex/skills` read-only. Ничего глобально не установлено. Готовый безопасный installer: `/root/home/forks/install-opencode-skills-global.py` (сохраняет существующие одноимённые навыки). Он требует writable общего каталога Codex.

## Повторная проверка прав и клиентский запуск

После сообщения пользователя об обновлении прав Gradle повторён: `evidence/gradle-after-permissions.log`, тот же отказ до конфигурации проекта. Прямой AF_INET socket — EPERM; глобальные skills — read-only. Запуск вне sandbox автоматически отклонён активной политикой `sandbox_approval: false`. Это наблюдаемое ограничение данной сессии, а не утверждение о настройках пользователя вне неё.

Реальный клиентский launcher: `qa/launch-client.py`; доступная копия client libraries использована только для чтения, gameDir/natives/mods отдельные. Ошибка раннего графического окна: glfwInit failed. Затем FML циклически печатал prompt при EOF; мой запуск не имел таймаута, из-за чего лог быстро вырос. Диагностика сохранена в `evidence/client-launch-excerpt.log`. Пользователь выполнил точечный cleanup `qa/stop-own-client.py` вне sandbox: остановлен только наш PID 2539539; лог сокращён до 20KB. Launcher исправлен: явный ответ n и 90-second timeout. Чужие процессы не затронуты. Этот запуск не является визуальным тестом.

`gh` и `graphify` CLI в PATH и стандартных местах не найдены; roadmap через подключённый GitHub недоступен (404 на data/mods.yaml). Roadmap не менялся. Новый статус в нём не заявляется.
