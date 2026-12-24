# Словарь имён: кириллица → латиница

Идентификаторы только латиницей: классы, методы, поля, параметры, локальные
переменные, пакеты и имена файлов. Строки и комментарии остаются русскими.
Этот словарь — единственный источник английских имён для #25, #26 и #27.
Одно и то же русское написание переводится одинаково во всех копиях кода:
`common/` вместе с `loaders/*-1.21.1`, `versions/forge-1.20.1`, `versions/1.16.5`.

Регистр зависит от роли, основа слов одна:

- тип — PascalCase;
- обычный метод и поле — camelCase;
- имя, записанное одними заглавными (`ШАГ`, `ЖЕЛЕЗО_ДАЙ`), — `UPPER_SNAKE`.

Если написание одновременно тип и метод (`Кусок`), в таблице типов стоит
PascalCase, в таблице членов — camelCase тех же слов. Префикс `mcfriend$` у
полей и методов миксинов сохраняется: его требует Mixin, чтобы не столкнуться
с полем ванили.

Кириллических сегментов пакетов нет: каталоги под `net.donila.friend` уже
латинские. Имя файла верхнего класса совпадает с именем класса; файл
`Язык.java` становится `Language.java`.

Инвентарь снят скриптом `tools/find_cyrillic_identifiers.py` (лексер пропускает
строки и комментарии). В словарь членов попали методы, поля и константы
перечислений, чьё имя встречается хотя бы в двух целях из четырёх
(`common`, `loaders`, `forge-1.20.1`, `1.16.5`). Параметры и локальные
переменные в таблицу не входят: если такое же написание есть ниже, берут его
английское имя; иначе то же русское слово переводят одинаково во всех копиях.

## Перенос чужих фиксов

После перехода на латиницу фиксы из оригинального мода DoNila, из
[Kenshelent/mcfriend](https://github.com/Kenshelent/mcfriend) и из
[mcfriend-remake](https://github.com/Serj-Kir/mcfriend-remake) переносятся
вручную. Русское имя в чужом diff ищут в этом словаре и в нашем коде пишут
английское. Автозамена по буквам и транслит не используются: падежи и омонимы
так разъедутся между копиями.

## Проверка в CI

Скрипт возвращает код 1, пока кириллица есть в идентификаторе или в имени
файла либо каталога, и 0, когда её не осталось. Файл с латинским содержимым
и русским именем тоже не проходит. Шаг в `.github/workflows/ci.yml` рядом с `checkCommonPurity`
подключён, но выключен (`if: false`). Его включают (`if: true`) после слияния
#25 (`common/` и `loaders/`), #26 (Forge 1.20.1) и #27 (1.16.5). До этого
новые кириллические идентификаторы не добавляют, даже если шаг ещё молчит.

```bash
python3 tools/find_cyrillic_identifiers.py
```

## Имена, где перевод неочевиден

Одна основа на все падежи и формы (`шахта`, `шахте`, `шахту` → `mine`).
Предлоги, когда они отдельное слово в имени: `в` → `in`, `на` → `on`,
`до` → `to`, `от` → `from`, `с` → `with`, `к` → `toward`, `у` → `by`,
`за` → `for`, `по` → `along`, `под` → `under`, `из` → `from`, `не` → `not`,
`про` → `about`. У `за` и `с` есть второе значение («позади», «с чего-то»);
в словаре оставлено первое, кроме имён, которые переопределены ниже по смыслу
класса (`ForGift`, `ForSaplings`).

- `т` (короткий перевод интерфейса, `Язык.т`) → `tr`. Рядом уже есть `translate`.
- `Вид` → `Kind` (разновидность), не «вид из окна».
- `Как` → `Manner` (перечисление «как именно»).
- `Что` → `What` (и руда/слитки/топливо, и категория реплики).
- `Где` → `Where`.
- `Ход` → `Move`, `Шаг` → `Step`, `Ступень` → `Tier` (ступень навыка, не шаг пути).
- `Кусок` → `Piece` (и кусок мира, и кусок текста).
- `Класс` в дневнике → `Category`, чтобы не столкнуться с `Kind`.
- `МешокБори` → `BoryaSack`: меню уже называется `BoryaBag`.
- `КиркаХозяйки` → `FormerOwnerPickaxe`, как ключ `item.mcfriend.former_owner_pickaxe`.
- `Окно` → `Window`, суффикс `Screen` остаётся (`BoryaWindowScreen`).
- `Настр` → `Tuning`, `Отпир` → `Unlock` (сокращения в экране навыков).
- `Цветок` → `Flower`; отдельно `цвет` в других именах остаётся `color`.
- `Уступает` → `GivesWay`, не `yield`: так имя не путается с ключевым словом Java.
- Если два разных русских имени внутри одного класса сошлись в одно английское,
  ко второму по алфавиту добавлена цифра (`2`, `3`). Так рядом живут формы
  одного слова (`бежит` / `бежишь`). Цифра есть только в таблице членов.

## Типы и файлы

| Русское имя | English | Пакет |
|---|---|---|
| `Берег` | `Shore` | `net.donila.friend.task` |
| `Блок` | `Block` | `net.donila.friend.debug` |
| `Блоки` | `Blocks` | `net.donila.friend.task` |
| `Бок` | `Side` | `net.donila.friend.task` |
| `Броня` | `Armor` | `net.donila.friend.okno` |
| `Броски` | `Throws` | `net.donila.friend.task` |
| `Бросок` | `Throw` | `net.donila.friend.task` |
| `Был` | `WasThere` | `net.donila.friend.task` |
| `Было` | `WasBefore` | `net.donila.friend.debug` |
| `ВКруге` | `InCircle` | `net.donila.friend.debug` |
| `Веер` | `Fan` | `net.donila.friend.client.skills` |
| `Вернуть` | `BringBack` | `net.donila.friend.task` |
| `ВерстакПоказ` | `CraftingTableShow` | `net.donila.friend.task` |
| `ВерстакПризрак` | `CraftingTableGhost` | `net.donila.friend.client` |
| `ВестиДомой` | `LeadHome` | `net.donila.friend.task` |
| `Ветка` | `Branch` | `net.donila.friend.client.skills` |
| `Вещь` | `Thing` | `net.donila.friend.home`, `net.donila.friend.task` |
| `Взгляд` | `Gaze` | `net.donila.friend.task` |
| `Взятие` | `Taking` | `net.donila.friend.client.skills` |
| `Вид` | `Kind` | `net.donila.friend.client.skills`, `net.donila.friend.debug`, `net.donila.friend.task` |
| `Видна` | `Visible` | `net.donila.friend.client.skills` |
| `Видно` | `Seen` | `net.donila.friend.okno` |
| `Возврат` | `GiveBack` | `net.donila.friend.task` |
| `Вопрос` | `Question` | `net.donila.friend.home` |
| `Встреча` | `Meeting` | `net.donila.friend.task` |
| `Вход` | `Entrance` | `net.donila.friend.debug` |
| `Выбор` | `Choice` | `net.donila.friend.task` |
| `Выкопал` | `DugOut` | `net.donila.friend.task` |
| `Вылазка` | `Outing` | `net.donila.friend.task` |
| `Где` | `Where` | `net.donila.friend.client`, `net.donila.friend.debug`, `net.donila.friend.perception` |
| `Голод` | `Hunger` | `net.donila.friend.task` |
| `Голос` | `Voice` | `net.donila.friend.task` |
| `ГрустьОКирке` | `PickaxeGrief` | `net.donila.friend.task` |
| `ДелаетВещи` | `MakesThings` | `net.donila.friend.task` |
| `Дело` | `Task` | `net.donila.friend.okno`, `net.donila.friend.task` |
| `ДелоСтрокой` | `TaskLine` | `net.donila.friend.okno` |
| `Деревня` | `Village` | `net.donila.friend.debug` |
| `Дерево` | `Tree` | `net.donila.friend.task`, `net.donila.friend.wood` |
| `ДеревянныеВещи` | `WoodenThings` | `net.donila.friend.task` |
| `ДержитРыбу` | `HoldsFish` | `net.donila.friend.task` |
| `ДержитЦенное` | `HoldsValuable` | `net.donila.friend.task` |
| `ДоСундука` | `ToTheChest` | `net.donila.friend.task` |
| `Добывает` | `Mines` | `net.donila.friend.task` |
| `ДолгийБег` | `LongRun` | `net.donila.friend.task` |
| `Доля` | `Share` | `net.donila.friend.client.skills` |
| `Дом` | `Home` | `net.donila.friend.home` |
| `ДомЖителя` | `VillagerHome` | `net.donila.friend.task` |
| `ДомойПешком` | `WalkHome` | `net.donila.friend.task` |
| `Дорога` | `Road` | `net.donila.friend.task` |
| `Доспех` | `ArmorPiece` | `net.donila.friend.task` |
| `ДругойМир` | `OtherWorld` | `net.donila.friend.task` |
| `Ждём` | `WeWait` | `net.donila.friend.task` |
| `Ждёт` | `Awaits` | `net.donila.friend.debug`, `net.donila.friend.home`, `net.donila.friend.talk` |
| `ЖелезныеВещи` | `IronThings` | `net.donila.friend.task` |
| `Животноводство` | `Husbandry` | `net.donila.friend.task` |
| `Жила` | `Vein` | `net.donila.friend.task` |
| `ЗаПодарком` | `ForGift` | `net.donila.friend.task` |
| `ЗаСаженцами` | `ForSaplings` | `net.donila.friend.task` |
| `Забой` | `WorkingFace` | `net.donila.friend.task` |
| `Загон` | `Pen` | `net.donila.friend.task` |
| `Заказ` | `Order` | `net.donila.friend.task` |
| `Замок` | `Lock` | `net.donila.friend.client.skills` |
| `Замурован` | `WalledIn` | `net.donila.friend.task` |
| `ЗапасБлоков` | `BlockStock` | `net.donila.friend.task` |
| `ЗапасДерева` | `WoodStock` | `net.donila.friend.task` |
| `ЗапасЖелеза` | `IronStock` | `net.donila.friend.task` |
| `Запись` | `Recording` | `net.donila.friend.debug` |
| `ЗаписьСцены` | `SceneRecording` | `net.donila.friend.debug` |
| `Запрос` | `Request` | `net.donila.friend.task` |
| `Звезда` | `Star` | `net.donila.friend.client.skills` |
| `Звено` | `ChainLink` | `net.donila.friend.client.skills` |
| `Звук` | `Sound` | `net.donila.friend.perception` |
| `Земледелие` | `Farming` | `net.donila.friend.task` |
| `Злой` | `Angry` | `net.donila.friend.debug` |
| `ЗлойВШахте` | `AngryInMine` | `net.donila.friend.task` |
| `ЗлыеВокругБори` | `HostilesAroundBorya` | `net.donila.friend.entity` |
| `Знак` | `Sign` | `net.donila.friend.client.skills` |
| `Зона` | `Zone` | `net.donila.friend.home` |
| `ИграетСКристаллами` | `PlaysWithCrystals` | `net.donila.friend.task` |
| `Игрок` | `Player` | `net.donila.friend.debug` |
| `ИзРощиДомой` | `GroveToHome` | `net.donila.friend.task` |
| `Изделие` | `Product` | `net.donila.friend.task` |
| `Инвентарь` | `Inventory` | `net.donila.friend.task` |
| `Инструмент` | `Tool` | `net.donila.friend.task` |
| `Инструменты` | `Tools` | `net.donila.friend.task` |
| `Искра` | `Spark` | `net.donila.friend.client.skills` |
| `Итог` | `Result` | `net.donila.friend.task` |
| `КСундуку` | `TowardTheChest` | `net.donila.friend.task` |
| `Кадр` | `Frame` | `net.donila.friend.debug` |
| `Как` | `Manner` | `net.donila.friend.home`, `net.donila.friend.okno`, `net.donila.friend.task` |
| `КамераБори` | `BoryaCamera` | `net.donila.friend.client.okno` |
| `КамераПовтора` | `ReplayCamera` | `net.donila.friend.client`, `net.donila.friend.fabric.client` |
| `КамераПовтораFabric` | `FabricReplayCamera` | `net.donila.friend.fabric` |
| `КамераПовтораForge` | `ForgeReplayCamera` | `net.donila.friend.forge` |
| `КамераЧастиц` | `ParticleCamera` | `net.donila.friend.client.okno` |
| `Картинка` | `Picture` | `net.donila.friend.client.skills` |
| `Кирка` | `Pickaxe` | `net.donila.friend.task` |
| `КиркаХозяйки` | `FormerOwnerPickaxe` | `net.donila.friend.item` |
| `Класс` | `Category` | `net.donila.friend.diary` |
| `Клетка` | `Cell` | `net.donila.friend.debug`, `net.donila.friend.task` |
| `Кнопка` | `Button` | `net.donila.friend.client.wheel` |
| `КопаетКамень` | `DigsStone` | `net.donila.friend.task` |
| `Копилка` | `PiggyBank` | `net.donila.friend.home` |
| `Круг` | `Circle` | `net.donila.friend.client.skills`, `net.donila.friend.task` |
| `Крыша` | `Roof` | `net.donila.friend.perception` |
| `Кукла` | `Doll` | `net.donila.friend.face` |
| `КуклаБори` | `BoryaDoll` | `net.donila.friend.okno` |
| `Кусок` | `Piece` | `net.donila.friend.client.okno`, `net.donila.friend.diary`, `net.donila.friend.okno`, `net.donila.friend.talk` |
| `Лаз` | `Passage` | `net.donila.friend.task` |
| `Лишнее` | `Excess` | `net.donila.friend.task` |
| `ЛогБеты` | `BetaLog` | `net.donila.friend.debug` |
| `Ломается` | `Breaks` | `net.donila.friend.client.skills` |
| `Лунка` | `SeedHole` | `net.donila.friend.task` |
| `Лучший` | `Best` | `net.donila.friend.client` |
| `Мастерит` | `Crafts` | `net.donila.friend.task` |
| `Мастерская` | `Workshop` | `net.donila.friend.task` |
| `Материал` | `Material` | `net.donila.friend.home` |
| `Место` | `Place` | `net.donila.friend.client.skills`, `net.donila.friend.diary`, `net.donila.friend.home`, `net.donila.friend.talk`, `net.donila.friend.task` |
| `МечКадр` | `SwordFrame` | `net.donila.friend.client.skills` |
| `МешокБори` | `BoryaSack` | `net.donila.friend.entity` |
| `Мир` | `World` | `net.donila.friend.task` |
| `МирВокругБори` | `WorldAroundBorya` | `net.donila.friend.okno` |
| `МирЗагружен` | `WorldLoaded` | `net.donila.friend.entity` |
| `МирЗагруженКлиент` | `ClientWorldLoaded` | `net.donila.friend.client` |
| `МирКопия` | `WorldCopy` | `net.donila.friend.client.okno` |
| `Настр` | `Tuning` | `net.donila.friend.client.skills` |
| `НоваяКирка` | `NewPickaxe` | `net.donila.friend.task` |
| `Обзор` | `Overview` | `net.donila.friend.task` |
| `Обратно` | `Back` | `net.donila.friend.task` |
| `Обстановка` | `Situation` | `net.donila.friend.diary` |
| `Окна` | `Windows` | `net.donila.friend.debug` |
| `ОкноБори` | `BoryaWindow` | `net.donila.friend.okno` |
| `ОкноБориScreen` | `BoryaWindowScreen` | `net.donila.friend.client.okno` |
| `ОкноБориКлиент` | `BoryaWindowClient` | `net.donila.friend.client.okno` |
| `ОкноБориМир` | `BoryaWindowWorld` | `net.donila.friend.okno` |
| `ОкноБориОткрыть` | `BoryaWindowOpen` | `net.donila.friend.okno` |
| `ОкноБориСервер` | `BoryaWindowServer` | `net.donila.friend.okno` |
| `ОкноБориСостояние` | `BoryaWindowState` | `net.donila.friend.okno` |
| `ОкноБориСущества` | `BoryaWindowBeings` | `net.donila.friend.okno` |
| `ОкноБориФигура` | `BoryaWindowFigure` | `net.donila.friend.okno` |
| `ОкноШахты` | `MineWindow` | `net.donila.friend.skills` |
| `Осадки` | `Precipitation` | `net.donila.friend.perception` |
| `Осколок` | `Shard` | `net.donila.friend.client.skills` |
| `Ответ` | `Answer` | `net.donila.friend.task`, `net.donila.friend.wheel` |
| `ОтдаётРуду` | `GivesOre` | `net.donila.friend.task` |
| `Откуда` | `FromWhere` | `net.donila.friend.debug` |
| `Отложенный` | `Deferred` | `net.donila.friend.client.skills` |
| `Отметка` | `Mark` | `net.donila.friend.debug` |
| `ОтметкаМир` | `WorldMark` | `net.donila.friend.debug` |
| `Отпир` | `Unlock` | `net.donila.friend.client.skills` |
| `Оценка` | `Score` | `net.donila.friend.home` |
| `Память` | `Memory` | `net.donila.friend.debug` |
| `Первая` | `FirstTime` | `net.donila.friend.task` |
| `Печка` | `Furnace` | `net.donila.friend.task` |
| `Печь` | `Oven` | `net.donila.friend.debug` |
| `Плавильня` | `Smeltery` | `net.donila.friend.task` |
| `План` | `Plan` | `net.donila.friend.task` |
| `ПоТоннелю` | `AlongTunnel` | `net.donila.friend.task` |
| `Повышение` | `LevelUp` | `net.donila.friend.client.skills` |
| `ПодЗемлёй` | `Underground` | `net.donila.friend.task` |
| `Подарок` | `Gift` | `net.donila.friend.task` |
| `ПодбираетРуду` | `PicksUpOre` | `net.donila.friend.task` |
| `ПодготовкаШахты` | `MinePrep` | `net.donila.friend.task` |
| `Подобрал` | `PickedUp` | `net.donila.friend.entity` |
| `Поесть` | `Eat` | `net.donila.friend.task` |
| `Поиск` | `Search` | `net.donila.friend.task`, `net.donila.friend.wood` |
| `Показ` | `Display` | `net.donila.friend.debug`, `net.donila.friend.task` |
| `Показанная` | `Shown` | `net.donila.friend.task` |
| `ПоказываетРуду` | `ShowsOre` | `net.donila.friend.task` |
| `Получено` | `ReceivedStack` | `net.donila.friend.task` |
| `Получил` | `Received` | `net.donila.friend.task` |
| `Помнит` | `Recall` | `net.donila.friend.wood` |
| `Послано` | `Sent` | `net.donila.friend.okno` |
| `ПослеСна` | `AfterSleep` | `net.donila.friend.task` |
| `Постройка` | `Building` | `net.donila.friend.home`, `net.donila.friend.task` |
| `Постройки` | `Buildings` | `net.donila.friend.task` |
| `Посылка` | `Parcel` | `net.donila.friend.task` |
| `Поход` | `Expedition` | `net.donila.friend.task` |
| `Появление` | `Appearance` | `net.donila.friend.entity` |
| `ПравкаНавыков` | `SkillEdit` | `net.donila.friend.skills` |
| `Признаки` | `Features` | `net.donila.friend.home` |
| `Примета` | `Landmark` | `net.donila.friend.task` |
| `Приметное` | `Notable` | `net.donila.friend.task` |
| `Прислушивается` | `Listens` | `net.donila.friend.task` |
| `ПробаПодарка` | `TryGift` | `net.donila.friend.debug` |
| `Проверка` | `Check` | `net.donila.friend.debug` |
| `ПроверкаБета` | `BetaCheck` | `net.donila.friend.debug` |
| `ПроверкаБета21` | `BetaCheck21` | `net.donila.friend.debug` |
| `ПроверкаВторой` | `SecondCheck` | `net.donila.friend.debug` |
| `ПроверкаГолод` | `HungerCheck` | `net.donila.friend.debug` |
| `ПроверкаДвенадцатое` | `TwelfthCheck` | `net.donila.friend.debug` |
| `ПроверкаДеревня` | `VillageCheck` | `net.donila.friend.debug` |
| `ПроверкаДерево` | `TreeCheck` | `net.donila.friend.debug` |
| `ПроверкаДомИд` | `HomeIdCheck` | `net.donila.friend.debug` |
| `ПроверкаДрака` | `FightCheck` | `net.donila.friend.debug` |
| `ПроверкаЕда` | `FoodCheck` | `net.donila.friend.debug` |
| `ПроверкаЖелезо` | `IronCheck` | `net.donila.friend.debug` |
| `ПроверкаИнвентарь` | `InventoryCheck` | `net.donila.friend.debug` |
| `ПроверкаКамень` | `StoneCheck` | `net.donila.friend.debug` |
| `ПроверкаКирки` | `PickaxeCheck` | `net.donila.friend.debug` |
| `ПроверкаКлиент` | `ClientCheck` | `net.donila.friend.client` |
| `ПроверкаЛёжа` | `LyingCheck` | `net.donila.friend.debug` |
| `ПроверкаМысли` | `ThoughtCheck` | `net.donila.friend.debug` |
| `ПроверкаПодарки` | `GiftsCheck` | `net.donila.friend.debug` |
| `ПроверкаПодарокМусор` | `TrashGiftCheck` | `net.donila.friend.debug` |
| `ПроверкаПостройки` | `BuildingsCheck` | `net.donila.friend.debug` |
| `ПроверкаРоща` | `GroveCheck` | `net.donila.friend.debug` |
| `ПроверкаСам` | `SelfCheck` | `net.donila.friend.debug` |
| `ПроверкаСписок` | `ListCheck` | `net.donila.friend.debug` |
| `ПроверкаСтройка` | `BuildCheck` | `net.donila.friend.debug` |
| `ПроверкаХодьба` | `WalkCheck` | `net.donila.friend.debug` |
| `ПроверкаШахта` | `MineCheck` | `net.donila.friend.debug` |
| `Проводить` | `SeeOff` | `net.donila.friend.entity` |
| `Проект` | `Project` | `net.donila.friend.debug` |
| `Прозвучала` | `Sounded` | `net.donila.friend.talk` |
| `Прозрачно` | `ClearView` | `net.donila.friend.client` |
| `ПроситКусочек` | `AsksForPiece` | `net.donila.friend.task` |
| `ПроситсяВШахту` | `AsksIntoMine` | `net.donila.friend.task` |
| `ПроситсяДнём` | `AsksByDay` | `net.donila.friend.task` |
| `ПроситсяНочью` | `AsksByNight` | `net.donila.friend.task` |
| `Пункт` | `Entry` | `net.donila.friend.debug`, `net.donila.friend.home` |
| `Путь` | `Path` | `net.donila.friend.debug`, `net.donila.friend.task` |
| `Разбор` | `Breakdown` | `net.donila.friend.client.skills` |
| `Разглядывает` | `LooksOver` | `net.donila.friend.task` |
| `Разгрузиться` | `Unload` | `net.donila.friend.task` |
| `Разгрузка` | `Unloading` | `net.donila.friend.task` |
| `Разлука` | `Separation` | `net.donila.friend.task` |
| `Размытие` | `Blur` | `net.donila.friend.client` |
| `Разобрать` | `Dismantle` | `net.donila.friend.task` |
| `Расклад` | `Spread` | `net.donila.friend.task` |
| `Раскладка` | `Arrangement` | `net.donila.friend.client.skills` |
| `Режим` | `Mode` | `net.donila.friend.task` |
| `Реплика` | `SpokenLine` | `net.donila.friend.talk` |
| `Решение` | `Decision` | `net.donila.friend.task` |
| `Род` | `Genus` | `net.donila.friend.debug`, `net.donila.friend.task` |
| `Роща` | `Grove` | `net.donila.friend.task` |
| `Рубка` | `Chop` | `net.donila.friend.wood` |
| `Руда` | `Ore` | `net.donila.friend.task` |
| `РудаВСундук` | `OreIntoChest` | `net.donila.friend.task` |
| `РудуТебе` | `OreForYou` | `net.donila.friend.task` |
| `Рука` | `Hand` | `net.donila.friend.entity` |
| `Рыба` | `Fish` | `net.donila.friend.task` |
| `СажаетРощу` | `PlantsGrove` | `net.donila.friend.task` |
| `Сажалка` | `Planter` | `net.donila.friend.task` |
| `СаженцыВСундук` | `SaplingsIntoChest` | `net.donila.friend.task` |
| `СамВШахту` | `HimselfIntoMine` | `net.donila.friend.task` |
| `СамПросится` | `AsksHimself` | `net.donila.friend.task` |
| `Сводка` | `Summary` | `net.donila.friend.perception` |
| `Свои` | `OwnOnes` | `net.donila.friend.face` |
| `СвояШахта` | `OwnMine` | `net.donila.friend.task` |
| `Своё` | `OwnThing` | `net.donila.friend.entity`, `net.donila.friend.face` |
| `Связь` | `Bond` | `net.donila.friend.client.skills` |
| `Сердце` | `Heart` | `net.donila.friend.client.skills` |
| `Сетка` | `Grid` | `net.donila.friend.client.okno` |
| `СинхронНавыков` | `SkillSync` | `net.donila.friend.skills` |
| `Сказано` | `Said` | `net.donila.friend.home` |
| `Следит` | `Watches` | `net.donila.friend.task` |
| `Сломал` | `Broke` | `net.donila.friend.task` |
| `Слух` | `Hearing` | `net.donila.friend.client.skills` |
| `Случай` | `Case` | `net.donila.friend.client.skills` |
| `Случайное` | `RandomEvent` | `net.donila.friend.task` |
| `Смотреть` | `Look` | `net.donila.friend.okno` |
| `Снаряжение` | `Gear` | `net.donila.friend.task` |
| `Снимок` | `Snapshot` | `net.donila.friend.okno` |
| `СнимокНавыков` | `SkillSnapshot` | `net.donila.friend.skills` |
| `Согнали` | `DroveOff` | `net.donila.friend.task` |
| `Спрайты` | `Sprites` | `net.donila.friend.client` |
| `Срубленное` | `Felled` | `net.donila.friend.task` |
| `Ставит` | `Places` | `net.donila.friend.task` |
| `СтарыйДом` | `OldHome` | `net.donila.friend.home` |
| `Стенка` | `Wall` | `net.donila.friend.debug` |
| `Столб` | `Pillar` | `net.donila.friend.perception` |
| `Стоя` | `Standing` | `net.donila.friend.task` |
| `Строитель` | `Builder` | `net.donila.friend.debug` |
| `Стройка` | `Construction` | `net.donila.friend.debug`, `net.donila.friend.move` |
| `Строка` | `TextRow` | `net.donila.friend.client.skills`, `net.donila.friend.debug` |
| `СтрокаЦветка` | `FlowerRow` | `net.donila.friend.debug` |
| `Ступень` | `Tier` | `net.donila.friend.client.skills`, `net.donila.friend.home`, `net.donila.friend.task` |
| `Ступенька` | `Stair` | `net.donila.friend.client` |
| `Суд` | `Judgment` | `net.donila.friend.task` |
| `Сундук` | `Chest` | `net.donila.friend.task` |
| `СуществаВОкне` | `BeingsInWindow` | `net.donila.friend.client.okno` |
| `Существо` | `Being` | `net.donila.friend.okno` |
| `Сцена` | `Scene` | `net.donila.friend.debug` |
| `Сценка` | `Skit` | `net.donila.friend.task` |
| `Счёт` | `Tally` | `net.donila.friend.entity` |
| `Текстура` | `Texture` | `net.donila.friend.client.skills` |
| `Тело` | `Body` | `net.donila.friend.client.wheel` |
| `Теснота` | `Cramped` | `net.donila.friend.task` |
| `Точка` | `Point` | `net.donila.friend.client.skills` |
| `Трасса` | `Route` | `net.donila.friend.task` |
| `Тушится` | `GoesOut` | `net.donila.friend.task` |
| `ТыСломал` | `YouBroke` | `net.donila.friend.task` |
| `УВхода` | `AtEntrance` | `net.donila.friend.task` |
| `Уверенность` | `Confidence` | `net.donila.friend.task` |
| `Узел` | `Node` | `net.donila.friend.client.skills`, `net.donila.friend.task` |
| `Улика` | `Clue` | `net.donila.friend.home` |
| `Уступает` | `GivesWay` | `net.donila.friend.task` |
| `Уход` | `Departure` | `net.donila.friend.client.skills`, `net.donila.friend.task` |
| `Участок` | `Plot` | `net.donila.friend.debug` |
| `УчитсяКопать` | `LearnsToDig` | `net.donila.friend.task` |
| `Фаза` | `Phase` | `net.donila.friend.task` |
| `Фонарь` | `Lantern` | `net.donila.friend.client.skills` |
| `Фраза` | `Phrase` | `net.donila.friend.talk` |
| `Ход` | `Move` | `net.donila.friend.client.skills`, `net.donila.friend.task` |
| `ХодЗлого` | `HostileMove` | `net.donila.friend.task` |
| `ХозяйствоСундуки` | `HouseholdChests` | `net.donila.friend.task` |
| `Хочет` | `Wants` | `net.donila.friend.entity` |
| `Цветок` | `Flower` | `net.donila.friend.task` |
| `ЦветокФраз` | `FlowerPhrases` | `net.donila.friend.debug` |
| `Цветы` | `Flowers` | `net.donila.friend.task` |
| `ЦелитсяВБорю` | `AimsAtBorya` | `net.donila.friend.place` |
| `Цель` | `Goal` | `net.donila.friend.task` |
| `Ценности` | `Valuables` | `net.donila.friend.task` |
| `Чары` | `Enchantments` | `net.donila.friend.item` |
| `Частица` | `Particle` | `net.donila.friend.client.skills` |
| `ЧастицыОкну` | `WindowParticles` | `net.donila.friend.okno` |
| `Часть` | `Part` | `net.donila.friend.talk` |
| `Что` | `What` | `net.donila.friend.talk`, `net.donila.friend.task` |
| `Шаг` | `Step` | `net.donila.friend.task`, `net.donila.friend.wood` |
| `Шахта` | `Mine` | `net.donila.friend.debug`, `net.donila.friend.task` |
| `Этаж` | `Storey` | `net.donila.friend.task` |
| `Ягоды` | `Berries` | `net.donila.friend.task` |
| `Язык` | `Language` | `net.donila.friend.talk` |
| `ЯзыкИгрока` | `PlayerLanguage` | `net.donila.friend.talk` |
| `ЯзыкКлиент` | `ClientLanguage` | `net.donila.friend.client` |
| `Яма` | `Pit` | `net.donila.friend.task` |

Файл есть только у верхнего класса. Если русское имя совпадает с именем
`.java`-файла, файл называется так же, как английский тип, с суффиксом `.java`.

## Методы, поля и константы перечислений

Только имена, которые встречаются больше чем в одной цели.

| Русское имя | English | Роль |
|---|---|---|
| `argbЦвет` | `argbColor` | метод |
| `mcfriend$блок` | `mcfriendBlock` | метод |
| `mcfriend$боря` | `mcfriendBorya` | поле |
| `mcfriend$возраст` | `mcfriendAge` | метод |
| `mcfriend$все` | `mcfriendAll` | метод |
| `mcfriend$до` | `mcfriendTo` | поле |
| `mcfriend$докуда` | `mcfriendHowFar` | метод |
| `mcfriend$естьОсадки` | `mcfriendExistsPrecipitation` | метод |
| `mcfriend$замечатьБорю` | `mcfriendNoticedBorya` | метод |
| `mcfriend$звучал` | `mcfriendSounded` | метод, поле |
| `mcfriend$иБорю` | `mcfriendAndBorya` | метод |
| `mcfriend$иБоряСпит` | `mcfriendAndBoryaSleep` | метод |
| `mcfriend$иДоБори` | `mcfriendAndToBorya` | метод |
| `mcfriend$какиеОсадки` | `mcfriendWhichPrecipitation` | метод |
| `mcfriend$кБлижнему` | `mcfriendTowardNearest` | метод |
| `mcfriend$кого` | `mcfriendWhomGen` | метод |
| `mcfriend$кончил` | `mcfriendEnded` | метод |
| `mcfriend$крикнул` | `mcfriendShouted` | метод |
| `mcfriend$наИгрока` | `mcfriendOnPrepPlayer` | метод |
| `mcfriend$наКого` | `mcfriendOnPrepWhomGen` | метод |
| `mcfriend$начал` | `mcfriendBegan` | метод |
| `mcfriend$опыт` | `mcfriendExperience` | метод |
| `mcfriend$подалГолос` | `mcfriendAlongGaveVoice` | метод |
| `mcfriend$предметИмени` | `mcfriendObjectName` | метод |
| `mcfriend$проверял` | `mcfriendCheck` | поле |
| `mcfriend$светОкна` | `mcfriendLightNWindow` | метод |
| `mcfriend$слушать` | `mcfriendListen` | метод |
| `mcfriend$сменился` | `mcfriendShiftN` | метод |
| `mcfriend$событиеОкну` | `mcfriendEventWindow` | метод |
| `mcfriend$сторона` | `mcfriendSides` | метод |
| `mcfriend$таймерИмени` | `mcfriendTimerName` | метод |
| `mcfriend$таймерСтроки` | `mcfriendTimerLines` | метод |
| `mcfriend$толькоВбок` | `mcfriendOnlyAside` | метод |
| `mcfriend$условия` | `mcfriendCondition` | метод |
| `mcfriend$частицыОкну` | `mcfriendParticleWindow` | метод |
| `mcfriend$часто` | `mcfriendOften` | метод |
| `REST_ДОЛГО` | `REST_LONG` | поле |
| `ROOM_ПОД_ЗЕМЛЁЙ` | `ROOM_UNDER_GROUND` | поле |
| `ticksКакНаЗемле` | `ticksHowOnPrepGround` | метод |
| `tн` | `tn` | поле |
| `АД` | `HELL` | константа |
| `адреса` | `address` | метод |
| `ай` | `ow` | метод |
| `актёр` | `actor` | метод, поле |
| `АЛМАЗ` | `DIAMOND` | константа |
| `алмазный` | `diamond` | поле |
| `АЛМАЗЫ` | `DIAMOND` | поле, константа |
| `АЛМАЗЫ_БОРЯ` | `DIAMOND_BORYA` | поле |
| `АЛМАЗЫ_ТЫ` | `DIAMOND_YOU` | поле |
| `АЛЬФА` | `ALPHA` | поле |
| `аметист` | `amethyst` | метод, поле |
| `АМЕТИСТ` | `AMETHYST` | поле |
| `амп` | `amp` | поле |
| `англ` | `english` | метод |
| `АНГЛ_МЕТКИ` | `ENGLISH_MARK` | поле |
| `английскиеТексты` | `englishText` | метод |
| `английский` | `english2` | метод |
| `арбалет` | `crossbow` | метод |
| `арт` | `art` | поле |
| `б` | `b` | метод |
| `база` | `base` | поле |
| `байт` | `byteName` | метод |
| `бах` | `bang` | метод |
| `БАШНЯ` | `TOWER` | константа |
| `бег` | `run` | метод, поле |
| `БЕГ_X` | `RUN_X` | поле |
| `БЕГ_Z` | `RUN_Z` | поле |
| `БЕГ_ДОМ` | `RUN_HOME` | поле |
| `БЕГ_КРОВАТЬ` | `RUN_BED` | поле |
| `БЕГАЕТ` | `RUN` | константа |
| `БЕГАЕТ_ТИКОВ` | `RUN_TICK` | поле |
| `бегаешьРядом` | `runNearby` | метод |
| `бегИздалека` | `runFromAfar` | метод |
| `бегКровать` | `runBed` | метод |
| `бегом` | `run` | метод |
| `БЕГОМ_ДАЛЬШЕ` | `RUN_FAR` | поле |
| `БЕГОМ_ЗА_ТИК` | `RUN_BEHIND_TICK` | поле |
| `бегСказан` | `runWillSay` | поле |
| `бегСчёт` | `runTally` | метод |
| `беда` | `trouble` | метод |
| `бежал` | `run` | поле |
| `БЕЖАТЬ` | `RUN` | поле |
| `бежать` | `run` | метод |
| `БЕЖАТЬ_ДО` | `RUN_TO` | поле |
| `БЕЖАТЬ_ЕЩЁ` | `RUN_STILL` | поле |
| `БЕЖАТЬ_ОТ` | `RUN_OFF_FROM` | поле |
| `БЕЖАТЬ_СРАЗУ` | `RUN_AT_ONCE_NOW` | поле |
| `БЕЖАТЬ_ТИКОВ` | `RUN_TICK` | поле |
| `бежатьЕсли` | `runIf` | метод |
| `бежатьОт` | `runOffFrom` | метод |
| `бежит` | `run2` | метод |
| `бежитДомой` | `runHome` | метод |
| `бежитЗаСпинуС` | `runBehindBackNWith` | поле |
| `бежитКТебе` | `runTowardYou` | метод |
| `бежитОтЗлого` | `runOffFromAngry` | метод, поле |
| `бежишь` | `run2` | метод |
| `БЕЖИШЬ_ДО` | `RUN_TO` | поле |
| `БЕЖИШЬ_ЗА_3С` | `RUN_BEHIND_3_WITH` | поле |
| `БЕЖИШЬ_ОТ` | `RUN_OFF_FROM` | поле |
| `БЕЗ` | `WITHOUT` | поле |
| `БЕЗ_ДЕЛА` | `WITHOUT_DOES` | поле |
| `БЕЗ_ДЕЛА_НА_ХОДУ` | `WITHOUT_DOES_ON_PREP_MOVE` | поле |
| `БЕЗ_ДОМА_ДО` | `WITHOUT_HOME_TO` | поле |
| `БЕЗ_ДОМА_ОТ` | `WITHOUT_HOME_OFF_FROM` | поле |
| `БЕЗ_ДРАКИ` | `WITHOUT_BRAWL` | поле |
| `БЕЗ_ЖРЕБИЯ` | `WITHOUT_LOT` | поле |
| `БЕЗ_КНОПКИ` | `WITHOUT_BUTTON` | поле |
| `БЕЗ_МИНУТЫ` | `WITHOUT_MINUTE` | поле |
| `БЕЗ_МНОГО_ЗЛЫХ` | `WITHOUT_MANY_ANGRY` | поле |
| `БЕЗ_ОБХОДА` | `WITHOUT_GO_AROUND` | поле |
| `БЕЗ_РУКИ` | `WITHOUT_HAND` | константа |
| `БЕЗ_СВЯЗЕЙ` | `WITHOUT_LINK_N` | поле |
| `БЕЗ_СИЛ` | `WITHOUT_STRENGTH` | поле |
| `БЕЗ_СИЛ_МЕТКА` | `WITHOUT_STRENGTH_MARK` | поле |
| `БЕЗ_СТОРОЖА_ПОДЪЁМА` | `WITHOUT_GUARDS_LIFTS` | поле |
| `БЕЗ_СТРОЙКИ` | `WITHOUT_BUILDING` | поле |
| `БЕЗ_ТОЛКУ` | `WITHOUT_SENSE` | поле |
| `безБоя` | `withoutFear` | метод |
| `безБрёвен` | `withoutLog` | метод |
| `безВыхода` | `withoutExit` | поле |
| `безВышел` | `withoutLeftPlace` | метод |
| `безДела` | `withoutDoes` | метод |
| `безДобычиНаСтенде` | `withoutMinesOnPrepWall` | поле |
| `безДомика` | `withoutHome` | метод |
| `безДосаждателей` | `withoutPests` | метод |
| `безЗабора` | `withoutFence` | метод |
| `безЗаметил` | `withoutNoticed` | метод |
| `безЗверей` | `withoutBeast` | метод |
| `безЗлых` | `withoutAngry` | метод |
| `безЗначка` | `withoutIcon` | метод |
| `безИспуга` | `withoutFright` | метод |
| `безКамня` | `withoutStone` | поле |
| `безКоробок` | `withoutBox` | метод |
| `безКроватей` | `withoutBed` | метод |
| `безЛавыУГлубокой` | `withoutLavaByDeeper` | метод |
| `безЛаза` | `withoutPassage` | поле |
| `безЛопаты` | `withoutShovel` | метод, поле |
| `безМеста` | `withoutPlace` | метод |
| `безМобов` | `withoutMob` | метод |
| `безНавыка` | `withoutSkill` | метод |
| `безНавыков` | `withoutSkill` | метод |
| `безНожниц` | `withoutShears` | метод |
| `безОбхода` | `withoutGoAround` | поле |
| `безопасно` | `withoutDangerous` | метод |
| `безОружия` | `withoutWeapon` | метод |
| `безПаузы` | `withoutPause` | метод |
| `безПерерыва` | `withoutBreakTime` | метод |
| `безПодСебя` | `withoutUnderOneself` | метод |
| `безПодъёма` | `withoutLifts` | поле |
| `безПортала` | `withoutPortal` | метод |
| `безПостроек` | `withoutBuilding` | метод |
| `безПрудов` | `withoutPond` | метод |
| `безПрыжкаДо` | `withoutJumpTo` | поле |
| `безРельсов` | `withoutRails` | метод |
| `безРуды` | `withoutOre` | метод |
| `безРуки` | `withoutHand` | метод |
| `безСвязей` | `withoutLinkN` | поле |
| `безСил` | `withoutStrength` | метод |
| `безСледов` | `withoutTrack` | метод |
| `безСледовНаПолосе` | `withoutTrackOnPrepStripe` | метод |
| `безСледовХолмы` | `withoutTrackHill` | метод |
| `безСознания` | `withoutConsciousness` | метод |
| `безСознанияВВоде` | `withoutConsciousnessInWater` | метод |
| `безСтены` | `withoutWall` | метод |
| `безСтройки` | `withoutBuilding` | метод |
| `безТебя` | `withoutYouDat` | метод, поле |
| `безТебяС` | `withoutYouDatWith` | поле |
| `безТопора` | `withoutAxe` | метод |
| `безТрассы` | `withoutRoute` | поле |
| `безУма` | `withoutMind` | метод |
| `безУрона` | `withoutDamage` | метод |
| `безФразы` | `withoutPhrase` | поле |
| `безЦелиС` | `withoutGoalsWith` | поле |
| `безЧужих` | `withoutForeign` | метод |
| `безЩитаДолго` | `withoutShieldLong` | метод |
| `бел` | `white` | метод |
| `белая` | `white2` | метод |
| `БЕЛЫЙ` | `WHITE` | поле |
| `берег` | `shore` | поле |
| `БЕРЕГ_БЛОКОВ` | `SHORE_BLOCK` | поле |
| `БЕРЕГ_КЛЕТОК` | `SHORE_CELL` | поле |
| `берегИскатьВ` | `shoreSearchIn` | поле |
| `берегС` | `shoreWith` | поле |
| `БЕРЁТ` | `TAKE` | поле |
| `бесконечный` | `endless` | метод |
| `БЕТА_16` | `BETA_16` | поле |
| `БЕТА_2` | `BETA_2` | поле |
| `БЕТА_2_БЕДЫ` | `BETA_2_TROUBLE` | поле |
| `БЕТОН` | `CONCRETE` | поле |
| `БИБЛИОТЕКА` | `LIBRARY` | поле |
| `биение` | `beat` | метод |
| `БИЕНИЕ_МС` | `BEAT_MS` | поле |
| `биениеНачало` | `beatBegan` | поле |
| `бил` | `beat` | поле |
| `БИЛЕТ` | `TICKET` | поле |
| `билетГде` | `ticketWhere` | поле |
| `билетРадиус` | `ticketRadius` | поле |
| `БИЛИ_У_ТЕБЯ` | `BEAT_BY_YOU_DAT` | поле |
| `биом` | `biome` | поле |
| `БИРКА` | `TAG` | поле |
| `бит` | `bit` | метод |
| `БИТ_ДОСПЕХОВ` | `BIT_ARMOR_PIECE` | поле |
| `битУТебя` | `bitTowardYou` | метод |
| `биты` | `bit` | метод |
| `битые` | `broken` | поле |
| `бить` | `beat` | метод |
| `благодарить` | `thank` | поле |
| `блеск` | `shine` | метод, поле |
| `блески` | `shine2` | поле |
| `ближайшийЗверь` | `nearestBeast` | метод |
| `ближе` | `nearest` | метод, поле |
| `БЛИЖЕ` | `NEAREST` | поле |
| `ближеВ` | `nearestIn` | поле |
| `ближеВсего` | `nearestAll` | поле |
| `ближеДругой` | `nearestOther` | метод |
| `ближеК` | `nearestToward` | поле |
| `ближеС` | `nearestWith` | поле |
| `ближеТик` | `nearestTick` | метод, поле |
| `ближеЦели` | `nearestGoals` | метод |
| `ближний` | `nearest2` | метод |
| `ближнийВЖиле` | `nearestInVein` | метод |
| `ближнийПодарок` | `nearestGift` | метод |
| `ближняя` | `nearest` | метод |
| `ближняяЦелая` | `nearestWhole` | метод |
| `БЛИЗКО` | `NEAREST` | поле |
| `близко` | `nearest` | метод |
| `БЛИЗКО_ЗАПАС` | `NEAREST_STOCK` | поле |
| `блик` | `shine` | метод |
| `БЛИК` | `SHINE` | поле |
| `БЛИК_ВПЕРЁД` | `SHINE_AHEAD` | поле |
| `блики` | `shine2` | метод |
| `блок` | `block` | метод, поле |
| `блокВ` | `blockIn` | поле |
| `блокДляСтройки` | `blockForBuilding` | метод |
| `блокЖеоды` | `blockGeode` | метод |
| `блоки` | `block2` | метод, поле |
| `БЛОКИ` | `BLOCK` | поле |
| `БЛОКИ_1` | `BLOCK_1` | поле |
| `БЛОКИ_2` | `BLOCK_2` | поле |
| `БЛОКИ_ДАЙ` | `BLOCK_GIVE` | поле |
| `БЛОКИ_ИДУ` | `BLOCK_GO` | поле |
| `БЛОКИ_МНОГО` | `BLOCK_MANY` | поле |
| `БЛОКИ_ПЕРЕЕХАЛ` | `BLOCK_MOVE_HOUSE` | поле |
| `БЛОКИ_РЯДОМ` | `BLOCK_NEARBY` | поле |
| `БЛОКИ_СПАСИБО` | `BLOCK_THANKS` | поле |
| `БЛОКИ_УБЕЖАЛ` | `BLOCK_BY_RUN` | поле |
| `блоков` | `block` | метод, поле |
| `БЛОКОВ` | `BLOCK` | поле |
| `БЛОКОВ_ДО` | `BLOCK_TO` | поле |
| `БЛОКОВ_ЗА` | `BLOCK_BEHIND` | поле |
| `блоковВМешке` | `blockInSack` | метод |
| `блоковВЯчейке` | `blockInCell` | метод |
| `БОДРЫЙ` | `BRISK` | поле |
| `БОИТСЯ` | `AFRAID` | поле |
| `боится` | `afraid` | метод |
| `бой` | `fight` | метод, поле |
| `БОЙ` | `FIGHT` | поле |
| `БОЙ_БРОСАЮ` | `FIGHT_THROW` | поле |
| `БОЙ_БРОСИЛ` | `FIGHT_THROW2` | поле |
| `БОЙ_В_ДОМЕ` | `FIGHT_IN_HOME` | поле |
| `БОЙ_В_ЩИТ` | `FIGHT_IN_SHIELD` | поле |
| `БОЙ_ВЗЯЛ` | `FIGHT_TAKE` | поле |
| `БОЙ_ВЫЛЕЗ` | `FIGHT_CLIMBED_OUT` | поле |
| `БОЙ_ДАЙ` | `FIGHT_GIVE` | поле |
| `БОЙ_ДАЛЬШЕ_САМ` | `FIGHT_FAR_SELF` | поле |
| `БОЙ_ДЕРЖИСЬ` | `FIGHT_HOLD` | поле |
| `БОЙ_ДЕРЖИТ` | `FIGHT_HOLD` | поле |
| `БОЙ_ДЕРУСЬ` | `FIGHT_FIGHT_HIM` | поле |
| `БОЙ_ДОМОЙ` | `FIGHT_HOME` | поле |
| `БОЙ_ДОШЛИ` | `FIGHT_STEPPED_TO` | поле |
| `БОЙ_ДРУГОЕ` | `FIGHT_OTHER` | поле |
| `БОЙ_ЗА_СПИНОЙ` | `FIGHT_BEHIND_BACK_N` | поле |
| `БОЙ_ЗАМЕТИЛ` | `FIGHT_NOTICED` | поле |
| `БОЙ_ИЗ_НОРЫ_ДОМОЙ` | `FIGHT_FROM_BURROW_HOME` | поле |
| `БОЙ_ИЗВИНИ` | `FIGHT_SORRY` | поле |
| `БОЙ_К_ТЕБЕ` | `FIGHT_TOWARD_YOU_DAT` | поле |
| `БОЙ_КОРОБКА` | `FIGHT_BOX` | поле |
| `БОЙ_КРИПЕР` | `FIGHT_CREEPER` | поле |
| `БОЙ_КРИПЕР_ЗАДЕЛО` | `FIGHT_CREEPER_GRAZES` | поле |
| `БОЙ_КРИПЕР_ОТСКОК` | `FIGHT_CREEPER_BOUNCE` | поле |
| `БОЙ_КРИПЕР_ЦЕЛ` | `FIGHT_CREEPER_WHOLE` | поле |
| `БОЙ_КРИПЕР_ЩИТ` | `FIGHT_CREEPER_SHIELD` | поле |
| `БОЙ_КУЛАКАМИ` | `FIGHT_FIST` | поле |
| `БОЙ_МИМО` | `FIGHT_PAST` | поле |
| `БОЙ_НА_СТОЛБЕ` | `FIGHT_ON_PREP_PILLAR` | поле |
| `БОЙ_НЕ_ЛЕЧЬ` | `FIGHT_NOT_LIE_DOWN` | поле |
| `БОЙ_НЕ_ПРОВОДИЛ` | `FIGHT_NOT_CONDUCT` | поле |
| `БОЙ_НЕ_ТУДА` | `FIGHT_NOT_THERE_TO` | поле |
| `БОЙ_НЕ_УМЕЮ` | `FIGHT_NOT_CAN` | поле |
| `БОЙ_НЕ_УХОДИ` | `FIGHT_NOT_LEAVE` | поле |
| `БОЙ_НОРА` | `FIGHT_BURROW` | поле |
| `БОЙ_ОН_ТУТ` | `FIGHT_HE_THERE` | поле |
| `БОЙ_ОПАСНО` | `FIGHT_DANGEROUS` | поле |
| `БОЙ_ПО_ДОРОГЕ` | `FIGHT_ALONG_ROAD` | поле |
| `БОЙ_ПОБЕДИЛ` | `FIGHT_VICTORY` | поле |
| `БОЙ_ПОМОГАЮ` | `FIGHT_HELP` | поле |
| `БОЙ_ПОШЛИ` | `FIGHT_I_WILL_GO` | поле |
| `БОЙ_ПРОВОДИ` | `FIGHT_CONDUCT` | поле |
| `БОЙ_ПРОВОДИ_СНОВА` | `FIGHT_CONDUCT_AGAIN` | поле |
| `БОЙ_ПРОСИТСЯ_НОЧЬЮ` | `FIGHT_ASKED_NIGHTS` | поле |
| `БОЙ_РАНЕН` | `FIGHT_WOUNDED` | поле |
| `БОЙ_С_ТОБОЙ` | `FIGHT_WITH_BY_YOU` | поле |
| `БОЙ_С_ТОБОЙ_СНОВА` | `FIGHT_WITH_BY_YOU_AGAIN` | поле |
| `БОЙ_СЗАДИ` | `FIGHT_BEHIND_US` | поле |
| `БОЙ_СЛОМАЛОСЬ` | `FIGHT_BROKE` | поле |
| `БОЙ_СПАССЯ` | `FIGHT_ESCAPED` | поле |
| `БОЙ_СТРЕЛ_НЕТ` | `FIGHT_ARROW_NO` | поле |
| `БОЙ_СТРЕЛЯЕТ` | `FIGHT_ARROW` | поле |
| `БОЙ_УТРО` | `FIGHT_MORNING` | поле |
| `БОЙ_ХОТЕЛ_ДРАТЬСЯ` | `FIGHT_WANTED_BRAWL` | поле |
| `БОЙ_Я_ТУТ` | `FIGHT_I_THERE` | поле |
| `бойДо` | `fightTo` | поле |
| `бойЛицо` | `fightFaceSkin` | метод, поле |
| `боком` | `side` | метод |
| `боль` | `pain` | поле |
| `больноВ` | `painIn` | метод, поле |
| `больноПод` | `painUnder` | метод |
| `больноСтоять` | `painStands` | метод |
| `БОЛЬШОЙ` | `BIG` | поле |
| `бонус` | `bonus` | метод |
| `БОРИ` | `BORYA` | поле |
| `БОРИНЫХ` | `BORYA` | поле |
| `боря` | `borya` | метод, поле |
| `БОРЯ` | `BORYA` | поле |
| `БОРЯ_X1` | `BORYA_X1` | поле |
| `БОРЯ_X2` | `BORYA_X2` | поле |
| `БОРЯ_Y1` | `BORYA_Y1` | поле |
| `БОРЯ_Y2` | `BORYA_Y2` | поле |
| `БОРЯ_БИЛ` | `BORYA_BEAT` | поле |
| `БОРЯ_БЛИЖЕ` | `BORYA_NEAREST` | поле |
| `БОРЯ_ДАЛЬШЕ` | `BORYA_FAR` | поле |
| `БОРЯ_МС` | `BORYA_MS` | поле |
| `боряX` | `boryaX` | поле |
| `боряВ` | `boryaIn` | поле |
| `боряЕсть` | `boryaExists` | метод |
| `боряРядом` | `boryaNearby` | метод |
| `боряРядомНеВидяЖеоды` | `boryaNearbyNotSawGeode` | метод |
| `боряСцены` | `boryaScene` | поле |
| `БОТИНКИ` | `BOOTS` | константа |
| `бояться` | `afraid` | метод |
| `бревно` | `log` | метод |
| `БРИЗЫ` | `BREEZE` | поле |
| `БРОНЯ` | `ARMOR` | поле |
| `броня` | `armor` | метод |
| `БРОНЯ_X` | `ARMOR_X` | поле |
| `БРОНЯ_Y` | `ARMOR_Y` | поле |
| `БРОНЯ_ШАГ` | `ARMOR_STEP` | поле |
| `БРОНЯ_Я` | `ARMOR_I` | поле |
| `бросил` | `throwName` | метод, поле |
| `БРОСИЛ_НЕ_ТРОГАЕТ` | `THROW_NOT_TOUCHES_IT` | поле |
| `БРОСИЛ_РАЗГОВОР` | `THROW_TALK` | поле |
| `бросилВ` | `throwIn` | поле |
| `бросили` | `throwName` | метод, поле |
| `бросить` | `throwName2` | метод |
| `БРОСИТЬ_НА_ХОДУ` | `THROW_ON_PREP_MOVE` | поле |
| `БРОСИТЬ_НЕ_ПОЗЖЕ` | `THROW_NOT_LATER` | поле |
| `БРОСИТЬ_НЕ_РАНЬШЕ` | `THROW_NOT_EARLY` | поле |
| `БРОСИТЬ_ОТСЮДА` | `THROW_FROM_HERE` | поле |
| `БРОСИТЬ_ЧЕРЕЗ` | `THROW_ACROSS_PREP` | поле |
| `броситьЖизнь` | `throwAlive` | метод |
| `броситьНеПозже` | `throwNotLater` | поле |
| `броситьНеРаньше` | `throwNotEarly` | поле |
| `броски` | `throwName2` | метод, поле |
| `Бросок` | `throwName` | метод, ещё и тип, см. выше |
| `БРОСОК_ПРЕДЕЛ` | `THROW_BOUND` | поле |
| `бросьВверх` | `throwUp` | метод |
| `бросьКрафт` | `throwCraft` | метод |
| `бросьКубик` | `throwCube` | метод |
| `бросьТебе` | `throwYouDat` | метод |
| `брошен` | `throwName` | поле |
| `брошено` | `throwName3` | метод, поле |
| `брошеноМне` | `throwMe` | метод |
| `брошеноТобой` | `throwByYou` | метод |
| `брёвен` | `log` | метод, поле |
| `БРЁВЕН_МАКС` | `LOG_MAX` | поле |
| `брёвенВМешке` | `logInSack` | метод |
| `брёвенВСундуке` | `logIntoChest` | метод |
| `брёвенДоКрафта` | `logToCraft` | поле |
| `брёвенНеХватает` | `logNotGrip` | метод |
| `брёвенСебе` | `logOneself` | метод |
| `брёвна` | `log` | поле |
| `брёвнаДерева` | `logTree` | поле |
| `будетПроситьТопор` | `willAskedAxe` | метод |
| `БУДИЛЬНИК` | `ALARM` | поле |
| `БУДИТЬ` | `WAKE` | поле |
| `БУЛЫЖНИКА` | `COBBLE` | поле |
| `бурчитВ` | `grumbleIn` | поле |
| `буферы` | `buffers` | поле |
| `бываетПогода` | `happensWeather` | метод |
| `БЫЛ_У` | `WAS_BY` | поле |
| `была` | `was` | поле |
| `былаБы` | `wasWould` | метод |
| `былаХозяйкина` | `wasMasterN` | поле |
| `былаЦель` | `wasGoals` | поле |
| `былДень` | `wasDay` | поле |
| `былЗанят` | `wasOccupied` | поле |
| `былиДоехавшими` | `wasArrived` | поле |
| `былНад` | `wasAbove` | поле |
| `былНаклон` | `wasTilt` | поле |
| `было` | `was` | метод, поле |
| `БЫЛО` | `WAS` | поле |
| `БЫЛО_КЛИЕНТ` | `WAS_CLIENT` | поле |
| `былоPitch` | `wasPitch` | поле |
| `былоYaw` | `wasYaw` | поле |
| `былоВЛевой` | `wasLeft` | поле |
| `былоКадр` | `wasFrame` | поле |
| `былоОткр` | `wasOpenShort` | поле |
| `былоРуды` | `wasOre` | поле |
| `былоСлитков` | `wasIngot` | поле |
| `былоТоплива` | `wasFuel` | поле |
| `былоТопливо` | `wasFuel2` | поле |
| `былоУТебя` | `wasTowardYou` | поле |
| `былоЧувства` | `wasFeelings` | поле |
| `былПоворот` | `wasTurns` | поле |
| `былРядом` | `wasNearby` | метод, поле |
| `былТик` | `wasTick` | поле |
| `былТут` | `wasThere` | метод, поле |
| `быстроЛомается` | `fastBreaks` | метод |
| `быстрота` | `fast` | метод |
| `бью` | `beat2` | поле |
| `бьюС` | `beatWith` | поле |
| `бьёт` | `beat2` | метод, поле |
| `бьётДо` | `beatTo` | метод |
| `в` | `in` | метод, поле |
| `В_БОЮ` | `IN_FIGHT` | поле |
| `В_ВОДЕ_БЕЗ_СИЛ` | `IN_WATER_WITHOUT_STRENGTH` | поле |
| `В_КОМНАТУ` | `IN_ROOM` | константа |
| `В_КОРОБКЕ` | `IN_BOX` | поле, константа |
| `В_НОРЕ` | `IN_BURROW` | константа |
| `В_ОБМОРОКЕ` | `IN_FAINT` | поле |
| `В_ОКНЕ` | `IN_WINDOW` | поле |
| `В_ПРЫЖКЕ` | `IN_JUMP` | поле |
| `В_ШАХТУ` | `IN_MINE` | поле |
| `В_ШАХТУ_ПОСЛЕ_ДОЖДЯ` | `IN_MINE_AFTER_RAIN` | поле |
| `В_ШАХТУ_РАНЕН` | `IN_MINE_WOUNDED` | поле |
| `В_ШАХТУ_УЖЕ` | `IN_MINE_ALREADY` | поле |
| `вJson` | `inJson` | метод |
| `варден` | `warden` | метод |
| `варденВ` | `wardenIn` | поле |
| `вБлоках` | `inBlock` | метод |
| `ВБОК` | `ASIDE` | поле |
| `вбок` | `aside` | метод |
| `ВБОК_X` | `ASIDE_X` | поле |
| `ВБОК_Z` | `ASIDE_Z` | поле |
| `ВБОК_ДАЛЬ` | `ASIDE_FAR` | поле |
| `ВБОК_ДО` | `ASIDE_TO` | поле |
| `ВБОК_ЗА_ТИК` | `ASIDE_BEHIND_TICK` | поле |
| `ВБОК_ОТ` | `ASIDE_OFF_FROM` | поле |
| `ВБОК_ПОСЛЕ` | `ASIDE_AFTER` | поле |
| `ВБОК_ПРЯМО` | `ASIDE_STRAIGHT` | поле |
| `ВБОК_РЯДОМ` | `ASIDE_NEARBY` | поле |
| `ВБОК_С_ТИКА` | `ASIDE_WITH_TICK` | поле |
| `ВБОК_С_ТИКА_НА_СТУПЕНЬКУ` | `ASIDE_WITH_TICK_ON_PREP_STEP` | поле |
| `вбокДо` | `asideTo` | метод, поле |
| `вбокНа` | `asideOnPrep` | метод |
| `вбокСторона` | `asideSides` | поле |
| `ВВЕРХ` | `UP` | поле |
| `вверх` | `up` | метод |
| `ВВЕРХ_ВБОК_НЕ_РЕЗЧЕ` | `UP_ASIDE_NOT_SHARP` | поле |
| `ВВЕРХ_ВНИЗ` | `UP_DOWN` | поле |
| `ВВЕРХ_ВПЛОТНУЮ` | `UP_CLOSE` | поле |
| `ВВЕРХ_ЗА_ТИК` | `UP_BEHIND_TICK` | поле |
| `ВВЕРХ_НА_НЕБО` | `UP_ON_PREP_SKY` | поле |
| `ВВЕРХ_НА_ТЕБЯ` | `UP_ON_PREP_YOU_DAT` | поле |
| `ВВЕРХ_НЕ_РЕЗЧЕ` | `UP_NOT_SHARP` | поле |
| `вверхБросал` | `upThrow` | поле |
| `вверхЗакрыто` | `upCloses` | поле |
| `вВетке` | `inBranch` | метод |
| `вВоде` | `inWater` | метод, поле |
| `вГлубокой` | `inDeeper` | метод |
| `ВГЛУБЬ` | `IN_DEEPER` | поле |
| `вглубь` | `inDeeper` | метод |
| `вглубьТьмы` | `inDeeperDarkness` | метод |
| `ВДАЛИ` | `IN_FAR` | поле |
| `ВДАЛИ_X` | `IN_FAR_X` | поле |
| `ВДАЛИ_Z` | `IN_FAR_Z` | поле |
| `вдалиОтДома` | `inFarOffFromHome` | метод |
| `ВДАЛЬ` | `IN_FAR` | поле |
| `вдаль` | `inFar` | метод |
| `ВДАЛЬ_ДО` | `IN_FAR_TO` | поле |
| `ВДАЛЬ_ОТ` | `IN_FAR_OFF_FROM` | поле |
| `вДвойные` | `inDouble` | метод |
| `вДеревне` | `inVillage` | метод |
| `вДеревню` | `inVillage` | метод |
| `вдоль` | `along` | метод, поле |
| `вдольХода` | `alongMove` | метод |
| `вДом` | `inHome` | метод |
| `вДоме` | `inHome` | метод, поле |
| `вДосках` | `inPlank` | метод |
| `вДоски` | `inPlank` | метод |
| `вДругомМире` | `inOtherWorld` | метод |
| `вДымке` | `inHaze` | метод |
| `ведём` | `lead` | поле |
| `ведёмГолову` | `leadHead` | поле |
| `ведёмТиков` | `leadTick` | поле |
| `ведётВТоннеле` | `leadInTunnel` | метод |
| `ведётГолову` | `leadHead2` | метод |
| `веер` | `fan` | поле |
| `векиЕдут` | `eyelidRides` | поле |
| `векиКогда` | `eyelidWhen` | поле |
| `векиСейчас` | `eyelidNow` | поле |
| `веко` | `eyelid` | метод |
| `векоВерх` | `eyelidTop` | метод |
| `векоНиз` | `eyelidLower` | метод |
| `велели` | `ordered` | поле |
| `велено` | `ordered` | метод, поле |
| `веленоКогда` | `orderedWhen` | поле |
| `велеть` | `ordered2` | метод |
| `вена` | `vein` | метод |
| `ВЕНА` | `VEIN` | поле |
| `ВЕНА_X` | `VEIN_X` | поле |
| `ВЕНА_Y` | `VEIN_Y` | поле |
| `ВЕНА_ГАСНЕТ` | `VEIN_GOES_OUT` | поле |
| `ВЕНА_ЗЛОЙ` | `VEIN_ANGRY` | поле |
| `ВЕНА_ПУЛЬС` | `VEIN_PULSE` | поле |
| `ВЕНА_РАЗМЕР` | `VEIN_SIZE` | поле |
| `венаДержит` | `veinHold` | поле |
| `венаЗнал` | `veinKnow` | поле |
| `венаМасштаб` | `veinScale` | метод |
| `венаНомер` | `veinNumber` | метод |
| `венаС` | `veinWith` | поле |
| `ВЕНОЙ` | `VEIN2` | поле |
| `ВЕРИТ_СТЕНЕ` | `BELIEVES_WALL` | поле |
| `верни` | `returnName` | метод |
| `ВЕРНИ` | `RETURN` | константа |
| `ВЕРНИ_ЖДЁТ` | `RETURN_WAIT` | поле |
| `вернулсяВИгру` | `returnWiggle` | поле |
| `вернулсяИДогнал` | `returnAndCaught` | метод |
| `вернуть` | `returnName` | метод |
| `вернутьКнопку` | `returnButton` | поле |
| `вернутьМеч` | `returnSword` | метод |
| `вернутьНеУмею` | `returnNotCan` | метод |
| `вернутьПоСтарому` | `returnAlongOld` | метод |
| `вернутьСвои` | `returnOwn` | метод |
| `вернутьСейчас` | `returnNow` | метод |
| `вернуться` | `returnName` | метод |
| `вероятность` | `chance` | метод, поле |
| `верстак` | `craftingTable` | метод, поле |
| `ВЕРСТАК` | `CRAFTING_TABLE` | поле, константа |
| `ВЕРСТАК_ГДЕ` | `CRAFTING_TABLE_WHERE` | поле |
| `ВЕРСТАК_ГДЕ_ХОЧЕШЬ` | `CRAFTING_TABLE_WHERE_WANTED` | поле |
| `ВЕРСТАК_ДАЛЬ` | `CRAFTING_TABLE_FAR` | поле |
| `ВЕРСТАК_ПОКАЖУ` | `CRAFTING_TABLE_SHOW` | поле |
| `ВЕРСТАК_ПОСТАВИЛ` | `CRAFTING_TABLE_SET_DOWN` | поле |
| `верстакВМешке` | `craftingTableInSack` | метод |
| `верстакДома` | `craftingTableHome` | метод |
| `верстакЕсть` | `craftingTableExists` | метод |
| `верстакРядом` | `craftingTableNearby` | метод |
| `верх` | `top` | метод, поле |
| `ВЕРХ` | `TOP` | поле, константа |
| `ВЕРХ_ДО` | `TOP_TO` | поле |
| `ВЕРХ_ОТ` | `TOP_OFF_FROM` | поле |
| `верхи` | `top2` | поле |
| `верхний` | `top` | метод |
| `верхОткрыт` | `topOpens` | метод |
| `верхСтолба` | `topPillar` | метод |
| `верхТростника` | `topReeds` | метод |
| `ВЕС` | `WEIGHT` | поле |
| `вес` | `weight` | метод, поле |
| `ВЕС_ВДАЛЬ` | `WEIGHT_IN_FAR` | поле |
| `ВЕС_ПОД_НОГИ` | `WEIGHT_UNDER_FEET` | поле |
| `ВЕС_ПРИМЕТНОГО` | `WEIGHT_LANDMARK` | поле |
| `весИнструмента` | `weightTool` | метод |
| `вестиВеки` | `leadEyelid` | метод |
| `вестиВыходки` | `leadAntic` | метод |
| `вестиВыходку` | `leadAntic2` | метод |
| `вестиГолову` | `leadHead3` | метод |
| `вестиЗрачки` | `leadPupil` | метод |
| `вестиМоргание` | `leadBlink` | метод |
| `вестиПлавание` | `leadSwim` | метод |
| `вестиПоРельсам` | `leadAlongRails` | метод |
| `вестиРазмер` | `leadSize` | метод |
| `ВЕСЬ_ЗАПАС_ОТ` | `ALL_STOCK_OFF_FROM` | поле |
| `ВЕСЬ_С_КНОПКОЙ` | `ALL_WITH_BUTTON` | поле |
| `ВЕТКА` | `BRANCH` | поле |
| `ветка` | `branch` | поле |
| `веткаДля` | `branchFor` | метод |
| `веткаЗакрыта` | `branchCloses` | поле |
| `веткаКоманда` | `branchCommand` | метод |
| `ВЕТКИ` | `BRANCH` | поле |
| `веткиДо` | `branchTo` | поле |
| `ВЕЩЕЙ` | `THING` | поле |
| `вещи` | `thing` | метод, поле |
| `ВЕЩИ` | `THING` | константа |
| `вещиВОкне` | `thingInWindow` | метод |
| `вещиВокруг` | `thingAround` | метод |
| `вещиИБоря` | `thingAndBorya` | метод |
| `вещь` | `thing` | метод, поле |
| `ВЕЩЬ` | `THING` | поле, константа |
| `вЖелезе` | `inIron` | метод |
| `вЖеоде` | `inGeode` | метод |
| `вЖурнал` | `inJournal` | метод |
| `вЗагоне` | `inPen` | метод |
| `взгляд` | `gaze` | метод, поле |
| `ВЗГЛЯД` | `GAZE` | поле |
| `ВЗГЛЯД_ДО` | `GAZE_TO` | поле |
| `ВЗГЛЯД_ОПАЗДЫВАЕТ` | `GAZE_IS_LATE` | поле |
| `ВЗГЛЯД_ОТ` | `GAZE_OFF_FROM` | поле |
| `ВЗГЛЯД_СТРОКА` | `GAZE_LINES` | поле |
| `взглядДержат` | `gazeHold` | метод |
| `взглядКуска` | `gazePiece` | метод |
| `взглядНачала` | `gazeBegan` | метод |
| `ВЗГЛЯДОВ` | `GAZE` | поле |
| `взглядШаг` | `gazeStep` | поле |
| `ВЗГЛЯДЫ` | `GAZE2` | поле |
| `взгляды` | `gaze` | поле |
| `ВЗДРОГНУЛ` | `FLINCH` | поле |
| `вздрогнулГоловой` | `flinchHead` | поле |
| `вздрогнулКуда` | `flinchWhereTo` | поле |
| `вздрогнулРазгляд` | `flinchLookOver` | поле |
| `вздрогнулСейчас` | `flinchNow` | поле |
| `вздрогнулСрочно` | `flinchUrgent` | поле |
| `вздрогнулТиков` | `flinchTick` | поле |
| `вздрогнуть` | `flinch` | метод |
| `ВЗДРОГНУТЬ` | `FLINCH` | поле |
| `вздрогнутьВБою` | `flinchBorya` | метод |
| `ВЗМАХ` | `SWING` | поле, константа |
| `взмах` | `swing` | поле |
| `взмахи` | `swing` | поле |
| `ВЗРЫВ` | `BLAST` | поле |
| `ВЗРЫВ_СЛЫШНО` | `BLAST_LISTEN` | поле |
| `взрывомВ` | `blastIn` | метод, поле |
| `взрывы` | `blast` | метод |
| `взял` | `take` | метод, поле |
| `взялаВ` | `takeIn` | поле |
| `взялаОт` | `takeOffFrom` | поле |
| `взялВ` | `takeIn` | поле |
| `взялОтсюда` | `takeFromHere` | метод, поле |
| `взялсяРядом` | `takeNearby` | поле |
| `взят` | `take` | метод |
| `взятие` | `take` | поле |
| `взятиеКадр` | `takeFrame` | метод |
| `взятоДо` | `takeTo` | метод, поле |
| `взяты` | `take` | метод |
| `взять` | `take2` | метод |
| `ВЗЯТЬ` | `TAKE` | константа |
| `взятьВстречу` | `takeMet` | метод |
| `взятьГотовое` | `takeReady` | метод |
| `взятьДерево` | `takeTree` | метод |
| `взятьЕду` | `takeRides` | метод |
| `взятьЖелезо` | `takeIron` | метод |
| `взятьИзЯщика` | `takeFromBoxN` | метод |
| `взятьКамень` | `takeStone` | метод |
| `взятьКусочек` | `takePiece` | метод |
| `взятьОружие` | `takeWeapon` | метод |
| `взятьПодойти` | `takeAlongWillReach` | метод |
| `взятьСейчас` | `takeNow` | метод |
| `взятьСлитки` | `takeIngot` | метод |
| `взятьСогнали` | `takeDroveAway` | метод |
| `взятьТопливо` | `takeFuel` | метод |
| `взятьТопор` | `takeAxe` | метод |
| `взятьУголь` | `takeCoal` | метод |
| `взятьУслышанного` | `takeHeard` | метод |
| `ВИГЛ` | `WIGGLE` | поле |
| `ВИГЛ_ПОВОРОТ` | `WIGGLE_TURNS` | поле |
| `ВИГЛ_СДВИГ` | `WIGGLE_SHIFT` | поле |
| `вИгре` | `inGame` | метод |
| `вид` | `kind` | метод, поле |
| `ВИД_РАЗ_В` | `KIND_TIME_N_IN` | поле |
| `видБрони` | `kindArmor` | метод |
| `видел` | `saw` | метод, поле |
| `виделДо` | `sawTo` | поле |
| `виделПеремен` | `sawChanges` | поле |
| `виделПодарок` | `sawGift` | поле |
| `виделПодобранное` | `sawPicksUp` | поле |
| `виден` | `saw` | метод |
| `виденЗверь` | `sawBeast` | метод |
| `видЗлого` | `kindAngry` | метод |
| `видимая` | `saw` | метод |
| `видит` | `saw2` | метод, поле |
| `ВИДИТ_МЕСТО` | `SAW_PLACE` | поле |
| `ВИДИТ_РАЗ_В` | `SAW_TIME_N_IN` | поле |
| `ВИДИТ_РУБКУ` | `SAW_CHOPPED_WOOD` | поле |
| `видитВещь` | `sawThing` | метод |
| `видитМесто` | `sawPlace` | метод |
| `видитПроверял` | `sawCheck` | поле |
| `видитТебя` | `sawYouDat` | метод |
| `видитТочку` | `sawPoint` | метод |
| `видитЧасть` | `sawParts` | метод |
| `видитЧастьСпереди` | `sawPartsAhead` | метод |
| `видишь` | `saw` | метод |
| `видМеча` | `kindSword` | метод |
| `видна` | `saw` | метод |
| `виднаТочка` | `sawPoint` | метод |
| `ВИДНО` | `SAW` | поле |
| `видно` | `saw2` | метод, поле |
| `ВИДНО_КАЖДЫЕ` | `SAW_EVERY` | поле |
| `видноБоре` | `sawBorya` | метод |
| `видноВ` | `sawIn` | поле |
| `видноВКлетке` | `sawInCell` | метод |
| `видноГде` | `sawWhere` | поле |
| `видноДоКлетки` | `sawToCell` | метод |
| `видноЕго` | `sawHis` | метод |
| `видноЕщё` | `sawStill` | метод |
| `видноКлетку` | `sawCell` | метод |
| `видноНебо` | `sawSky` | метод |
| `видноНомер` | `sawNumber` | поле |
| `видноОттуда` | `sawFromThere` | метод |
| `видноТочку` | `sawPoint2` | метод |
| `видноЧасть` | `sawParts2` | метод |
| `видные` | `saw2` | метод |
| `видный` | `saw2` | метод |
| `ВИДОВ` | `KIND` | поле |
| `видПоследний` | `kindLast` | поле |
| `виды` | `kind` | поле |
| `висеть` | `hang` | метод |
| `вКамере` | `inCamera` | метод |
| `вкл` | `on` | поле |
| `вКлетку` | `inCell` | метод |
| `включено` | `on` | поле |
| `ВКЛЮЧЁН` | `ON` | поле |
| `вКолодце` | `inWell` | метод |
| `вКольце` | `inRingShape` | поле |
| `вКомнате` | `inRoom` | метод, поле |
| `вКомнатеРуда` | `inRoomOre` | метод |
| `вКомнату` | `inRoom2` | метод |
| `вКонусе` | `inCone` | метод |
| `вКоридоре` | `inCorridor` | метод |
| `вКоробку` | `inBox` | метод |
| `вКрае` | `inEdge` | метод |
| `вКровать` | `inBed` | поле |
| `вКруге` | `inCircle` | метод |
| `владелец` | `owner` | метод |
| `вЛапуЛучшую` | `inPawBest` | метод |
| `ВЛЕВО` | `LEFT` | поле |
| `вЛевой` | `inLeftSide` | метод, поле |
| `влезет` | `fits` | метод |
| `влезетЧтоНесёт` | `fitsWhatCarry` | метод |
| `вЛог` | `inLogBook` | метод |
| `вместе` | `inPlace` | метод, поле |
| `ВМЕСТЕ` | `IN_PLACE` | поле |
| `ВМЕСТЕ_БЛИЖЕ` | `IN_PLACE_NEAREST` | поле |
| `ВМЕСТЕ_НАДО` | `IN_PLACE_MUST` | поле |
| `ВМЕСТЕ_САМ` | `IN_PLACE_SELF` | поле |
| `вместеВШахте` | `inPlaceInMine` | метод, поле |
| `вместеСтало` | `inPlaceBecame` | метод |
| `вместо` | `inPlace` | метод |
| `вместоПоказа` | `inPlaceShow` | метод |
| `вМешке` | `inSack` | метод, поле |
| `вМир` | `inWorld` | метод |
| `вМире` | `inWorld` | метод |
| `ВНИЗ` | `DOWN` | поле, константа |
| `вниз` | `down` | метод |
| `ВНИЗ_БЛИЖЕ` | `DOWN_NEAREST` | поле |
| `ВНИЗ_ЗА_ТИК` | `DOWN_BEHIND_TICK` | поле |
| `ВНИЗ_НА_ТЕБЯ` | `DOWN_ON_PREP_YOU_DAT` | поле |
| `внизДо` | `downTo` | поле |
| `внизу` | `down` | поле |
| `ВНИЗУ_БЛИЖЕ` | `DOWN_NEAREST` | поле |
| `ВНИЗУ_ДАЛЬШЕ` | `DOWN_FAR` | поле |
| `ВНИЗУ_ДО` | `DOWN_TO` | поле |
| `ВНИМАНИЕ` | `ATTENTION` | поле |
| `вНоре` | `inBurrow` | метод |
| `вНореБыл` | `inBurrowWas` | поле |
| `вНору` | `inBurrow2` | метод |
| `внутри` | `inside` | метод |
| `ВНУТРИ` | `INSIDE` | поле |
| `ВНУТРИ_МС` | `INSIDE_MS` | поле |
| `ВНУТРИ_С` | `INSIDE_WITH` | поле |
| `ВНУТРЬ` | `INSIDE` | поле |
| `вОбмороке` | `inFaint` | метод |
| `ВОДА` | `WATER` | константа |
| `вода` | `water` | метод, поле |
| `ВОДА_ДАЛЬ` | `WATER_FAR` | поле |
| `ВОДА_ДО` | `WATER_TO` | поле |
| `ВОДА_ДРОВА_ЗЛЮСЬ` | `WATER_FIREWOOD_ANGRY` | поле |
| `ВОДА_ЖДАТЬ` | `WATER_WAIT` | поле |
| `ВОДА_ЗЛЮСЬ` | `WATER_ANGRY` | поле |
| `ВОДА_И_БРЁВНА` | `WATER_AND_LOG` | поле |
| `ВОДА_ОТ` | `WATER_OFF_FROM` | поле |
| `ВОДА_СТОЛКНУЛ` | `WATER_PUSHED` | поле |
| `ВОДА_УГОЛЬ` | `WATER_COAL` | поле |
| `ВОДА_ЧИНИТЬ` | `WATER_REPAIRS` | поле |
| `водаДо` | `waterTo` | поле |
| `водаДоля` | `waterShare` | метод |
| `водаНадТобой` | `waterAboveByYou` | метод |
| `водаОт` | `waterOffFrom` | поле |
| `водаТиков` | `waterTick` | поле |
| `водаУ` | `waterBy` | метод |
| `водаУНог` | `waterAtFeet` | метод |
| `водный` | `water2` | метод |
| `воды` | `water` | поле |
| `ВОДЫ_НЕ_БОЛЬШЕ` | `WATER_NOT_MORE` | поле |
| `ВОЗВРАТ` | `RETURN` | поле |
| `возврат` | `returnName` | метод |
| `возвращается` | `returnName2` | метод |
| `воздух` | `air` | поле |
| `ВОЗДУХ_ДАЛЬ` | `AIR_FAR` | поле |
| `ВОЗДУХ_ДОЛЯ` | `AIR_SHARE` | поле |
| `ВОЗДУХ_ЗАПАС` | `AIR_STOCK` | поле |
| `ВОЗДУХ_ПОЛОСА` | `AIR_STRIPE` | поле |
| `воздуха` | `air` | поле |
| `ВОЗДУХА_НЕ_БОЛЬШЕ` | `AIR_NOT_MORE` | поле |
| `воздухаНа` | `airOnPrep` | метод |
| `возраст` | `age` | поле |
| `возьмётся` | `willTake` | метод |
| `вОкне` | `inWindow` | метод, поле |
| `вокруг` | `around` | метод, поле |
| `ВОКРУГ` | `AROUND` | поле |
| `вольно` | `freely` | метод |
| `вооружить` | `arm` | метод |
| `ВОПРОС` | `QUESTION` | поле |
| `вопрос` | `question` | метод, поле |
| `ВОПРОС_МАКС` | `QUESTION_MAX` | поле |
| `ворчаГлядит` | `grumblingLook` | метод |
| `ворчал` | `grumbling` | поле |
| `ворчалВ` | `grumblingIn` | поле |
| `ворчалСтоя` | `grumblingStands` | поле |
| `ворчание` | `grumbling` | метод, поле |
| `ворчать` | `grumbling2` | метод |
| `ВОРЧАТЬ` | `GRUMBLING` | поле |
| `ВОРЧАТЬ_ДАЛЬ` | `GRUMBLING_FAR` | поле |
| `ворчатьНеГлядя` | `grumblingNotLook` | метод |
| `ВОРЧИТ` | `GRUMBLING` | константа |
| `ворчит` | `grumbling3` | метод |
| `ВОРЧИТ_РАЗ_В` | `GRUMBLING_TIME_N_IN` | поле |
| `ворчитНа` | `grumblingOnPrep` | метод, поле |
| `ворчитСтоя` | `grumblingStands2` | метод |
| `вОтвет` | `inAnswer` | метод |
| `вОтветТиков` | `inAnswerTick` | поле |
| `вотВот` | `hereHere` | поле |
| `вОчередь` | `inQueue` | метод |
| `вошёл` | `entered` | метод, поле |
| `вошёлТиков` | `enteredTick` | поле |
| `вПалки` | `inStick` | метод |
| `вПапке` | `inFolder` | метод |
| `впервые` | `firstTime` | метод, поле |
| `впередиДо` | `aheadTo` | поле |
| `ВПЕРЁД` | `AHEAD` | поле |
| `вперёдВТоннеле` | `aheadInTunnel` | метод |
| `ВПЕЧАТЛЕНИЯ` | `IMPRESSIONS` | константа |
| `вПечке` | `inFurnace` | поле |
| `вПещеру` | `inCave` | метод |
| `вплавь` | `swimming` | метод, поле |
| `вплавьДо` | `swimmingTo` | метод, поле |
| `ВПЛОТНУЮ` | `CLOSE` | поле |
| `вплотную` | `close` | метод |
| `ВПЛОТНУЮ_6` | `CLOSE_6` | поле |
| `ВПОЛОБОРОТА` | `HALF_TURN` | поле |
| `вПостройке` | `inBuilding` | метод |
| `вПоходе` | `inTrip` | метод |
| `ВПРАВО` | `RIGHT` | поле |
| `вПределахЗрачков` | `inBoundPupil` | метод |
| `вПроходе` | `inPassageWay` | метод |
| `вПруд` | `inPond` | метод |
| `вПрыжке` | `inJump` | метод |
| `вПутиДалеко` | `inPathFar` | метод |
| `вПутиДомой` | `inPathHome` | метод |
| `врагДалеко` | `enemyFar` | метод |
| `враги` | `enemy` | метод, поле |
| `вражда` | `enemy` | метод |
| `вредит` | `harms` | метод |
| `врезался` | `crashed` | поле |
| `временный` | `temporary` | поле |
| `время` | `time` | метод |
| `ВРЕМЯНКА` | `SHACK` | константа |
| `времяПолёта` | `timeFlight` | поле |
| `вровень` | `levelWith` | метод |
| `ВРОЗЬ` | `APART` | поле |
| `врозь` | `apart` | метод, поле |
| `вРост` | `inGrowth` | метод |
| `вРоще` | `inGrove` | метод, поле |
| `вРуках` | `inHand` | метод |
| `вРуке` | `inHand` | поле |
| `вРукеДля` | `inHandFor` | метод |
| `вРуку` | `inHand` | метод |
| `вРучей` | `inStream` | метод |
| `вСвоёмХоде` | `inOwnMove` | метод |
| `ВСЕ` | `ALL` | поле |
| `все` | `all` | метод, поле |
| `всегда` | `always` | метод, поле |
| `ВСЕГО` | `ALL` | поле |
| `всего` | `all` | метод |
| `всеНаПерерыве` | `allOnPrepBreakTime` | метод |
| `ВСКОПАТЬ` | `TILL` | константа |
| `ВСЛЕД` | `AFTER_THAT` | поле |
| `вслед` | `afterThat` | поле |
| `вСнегу` | `inSnow` | метод |
| `всплеск` | `splash` | метод |
| `всплылY` | `surfacedY` | поле |
| `всплылТиков` | `surfacedTick` | поле |
| `ВСПОМИНАЕТ` | `RECALL` | константа |
| `вспомнить` | `recall` | поле |
| `вспыхнул` | `flared` | поле |
| `вспышка` | `flared` | метод |
| `ВСПЫШКА_МС` | `FLARED_MS` | поле |
| `вставить` | `insert` | метод |
| `встал` | `gettingUp` | метод |
| `ВСТАЛ_ЗА_ТОБОЙ` | `GETTING_UP_BEHIND_BY_YOU` | поле |
| `встали` | `gettingUp` | метод |
| `встанет` | `gettingUp` | метод |
| `встать` | `gettingUp` | метод, поле |
| `ВСТАТЬ` | `GETTING_UP` | поле |
| `ВСТАЁТ` | `GETTING_UP` | поле |
| `вСтену` | `inWall` | метод |
| `вСтолбе` | `inPillar` | метод |
| `встретил` | `met` | метод |
| `ВСТРЕТИЛИСЬ` | `MET` | поле |
| `встретить` | `met` | метод |
| `ВСТРЕТИТЬ_ПОМНИТ` | `MET_REMEMBERS` | поле |
| `встретитьДо` | `metTo` | поле |
| `встреч` | `met2` | метод |
| `встреча` | `met` | метод, поле |
| `ВСТРЕЧИ` | `MET` | поле |
| `вСундук` | `inChest` | метод |
| `вСундуках` | `inChest` | метод, поле |
| `вСундуке` | `inChest` | поле |
| `вСундукИлиССобой` | `inChestOrWithSelf` | метод |
| `вСухомУДождя` | `inDryByRain` | метод |
| `вСчёт` | `inTally` | метод |
| `вСчётПохода` | `inTallyTrip` | метод |
| `всёЕщёДома` | `allStillHome` | метод |
| `вТемноте` | `inDark` | метод |
| `вТемнотеСказал` | `inDarkWillSay` | метод |
| `вТолпе` | `inCrowd` | метод |
| `вТоннеле` | `inTunnel` | метод |
| `вТоннель` | `inTunnel` | метод |
| `вторая` | `second` | метод |
| `второй` | `second` | метод, поле |
| `ВТОРОЙ_НЕ_ПОЗЖЕ` | `SECOND_NOT_LATER` | поле |
| `ВТОРОЙ_НЕ_РАНЬШЕ` | `SECOND_NOT_EARLY` | поле |
| `вТьме` | `inDarkness` | метод |
| `вУкрытии` | `inSheltered` | метод |
| `вход` | `entrance` | метод, поле |
| `ВХОД` | `ENTRANCE` | поле, константа |
| `ВХОД_Ш1` | `ENTRANCE_SH_1` | поле |
| `ВХОД_Ш1_ЛИЦОМ` | `ENTRANCE_SH_1_FACE_SKIN` | поле |
| `входит` | `enters` | метод |
| `входКакБыл` | `entranceHowWas` | метод |
| `входЯмы` | `entrancePit` | поле |
| `вЧат` | `inChat` | поле |
| `вчераВШахте` | `yesterdayInMine` | метод |
| `вШахте` | `inMine` | метод, поле |
| `ВШАХТЕ_ДО` | `IN_MINE_TO` | поле |
| `вШахтеКопает` | `inMineDig` | метод |
| `вШахту` | `inMine` | метод |
| `вШахтуНачать` | `inMineBegan` | метод |
| `вШахтуНельзя` | `inMineCannot` | метод |
| `вШахтуПойти` | `inMineIWillGo` | метод |
| `вЩитСейчас` | `inShieldNow` | поле |
| `выбирается` | `getsOut` | метод |
| `выбираетсяНаружу` | `getsOutOutward` | метод |
| `выбираюсь` | `getsOut2` | поле |
| `выбор` | `choice` | поле |
| `выбрал` | `choice` | метод |
| `выбрался` | `choice` | метод |
| `выбранВ` | `choiceIn` | поле |
| `выбрано` | `choice` | поле |
| `выбрать` | `choice` | метод |
| `выбратьКогоСтеречь` | `choiceWhomGenGuards` | метод |
| `выбратьПлан` | `choicePlan` | метод |
| `выбраться` | `choice2` | метод |
| `ВЫБРАТЬСЯ_ДО` | `CHOICE_TO` | поле |
| `ВЫБРАТЬСЯ_ОТ` | `CHOICE_OFF_FROM` | поле |
| `выбратьсяНаверх` | `choiceUp` | метод |
| `ВЫДЕРЖКА` | `ENDURANCE` | поле |
| `ВЫЕЗД` | `DEPARTURE` | поле |
| `выезд` | `departure` | метод |
| `выждатьИСказать` | `waitOutAndSay` | метод |
| `вызыватель` | `summoner` | метод |
| `ВЫЗЫВАТЕЛЬ_ДАЛЬ` | `SUMMONER_FAR` | поле |
| `ВЫЗЫВАТЕЛЬ_ДОСТАЁТ` | `SUMMONER_TOOK_OUT` | поле |
| `ВЫЗЫВАТЕЛЬ_ЗАБЫТЬ` | `SUMMONER_FORGETS` | поле |
| `ВЫЗЫВАТЕЛЬ_НЕ_ДАЛЬШЕ` | `SUMMONER_NOT_FAR` | поле |
| `выйти` | `exit` | метод |
| `выкапывается` | `diggingOut` | метод |
| `ВЫКАПЫВАЕТСЯ` | `DIGGING_OUT` | константа |
| `выкапывать` | `diggingOut` | метод |
| `ВЫКИНУЛ_ПЕРЕРЫВ` | `TOSSED_BREAK_TIME` | поле |
| `выкинулФразаВ` | `tossedPhraseIn` | поле |
| `выкинуть` | `tossed` | метод |
| `выключен` | `off` | метод |
| `ВЫКЛЮЧЕН` | `OFF` | поле |
| `выключена` | `off` | метод |
| `ВЫКЛЮЧЕНЫ` | `OFF` | поле |
| `выкопал` | `diggingOut` | метод, поле |
| `ВЫКОПАЛ` | `DIGGING_OUT` | поле |
| `выкопалВ` | `diggingOutIn` | поле |
| `выкопано` | `diggingOut` | метод |
| `выкопать` | `diggingOut` | метод |
| `выкопаться` | `diggingOut` | метод |
| `вылазка` | `outing` | метод, поле |
| `ВЫЛЕЗ` | `CLIMBED_OUT` | поле |
| `вылез` | `climbedOut` | метод |
| `ВЫЛЕЗ_ИЗ_ВОДЫ` | `CLIMBED_OUT_FROM_WATER` | поле |
| `вылезКТебе` | `climbedOutTowardYou` | метод |
| `вылезС` | `climbedOutWith` | поле |
| `вылезСказал` | `climbedOutWillSay` | метод, поле |
| `вылезФраза` | `climbedOutPhrase` | поле |
| `вылетел` | `flewOut` | поле |
| `вынуть` | `takeOut` | метод |
| `вынутьКамень` | `takeOutStone` | метод |
| `вынутьСлитки` | `takeOutIngot` | метод |
| `ВЫПАДЕТ` | `WILL_DROP` | поле |
| `выпадет` | `willDrop` | метод |
| `выполнено` | `done` | метод |
| `выполнить` | `done` | метод |
| `вырастить` | `grow` | метод |
| `ВЫРЕЗ` | `CUTOUT` | поле |
| `ВЫРЕЗ_ВЫШЕ_НОГ` | `CUTOUT_HIGHER_FEET` | поле |
| `ВЫРЕЗ_НЕ_ДОХОДЯ` | `CUTOUT_NOT_ON_THE_WAY` | поле |
| `вырезано` | `cutout` | метод |
| `вырезатьХод` | `cutoutMove` | метод |
| `выросло` | `grow` | метод, поле |
| `вырыть` | `digOut` | метод |
| `выс` | `height` | поле |
| `ВЫС` | `HEIGHT` | поле |
| `высокий` | `height` | поле |
| `высокийY` | `heightY` | поле |
| `высоко` | `height` | метод |
| `ВЫСОКО` | `HEIGHT` | поле |
| `ВЫСОКО_ТЫ` | `HEIGHT_YOU` | поле |
| `ВЫСОТА` | `HEIGHT` | поле |
| `высота` | `height` | поле |
| `высотаЗрачка` | `heightPupil` | метод |
| `высотаСейчас` | `heightNow` | поле |
| `высотаЭтажа` | `heightFloorN` | метод |
| `высох` | `dried` | метод |
| `высохЖдётС` | `driedWaitWith` | поле |
| `высохСказано` | `driedSaid` | поле |
| `ВЫСПАЛСЯ` | `SLEPT_WELL` | поле |
| `выстрел` | `shot` | метод |
| `ВЫСТУП_ВЕРХ` | `LEDGE_TOP` | поле |
| `ВЫСТУП_ДОСКА` | `LEDGE_PLANK` | поле |
| `ВЫСТУП_НИЗ` | `LEDGE_LOWER` | поле |
| `выступыШапки` | `ledgeHat` | метод |
| `вытесняет` | `pushesOut` | метод, поле |
| `ВЫХОД` | `EXIT` | поле |
| `выход` | `exit` | метод, поле |
| `ВЫХОД_ЗА` | `EXIT_BEHIND` | поле |
| `ВЫХОД_КЛЕТОК` | `EXIT_CELL` | поле |
| `выходаНет` | `exitNo` | поле |
| `выходЕсть` | `exitExists` | метод |
| `выходИзКлетки` | `exitFromCell` | метод |
| `выходит` | `exit` | метод |
| `ВЫХОДИТ` | `EXIT` | константа |
| `ВЫХОДИТ_ТИКОВ` | `EXIT_TICK` | поле |
| `выходИщу` | `exitSearch` | поле |
| `выходка` | `antic` | метод |
| `выходкаВбок` | `anticAside` | метод |
| `выходкаВвысь` | `anticAloft` | метод |
| `выходкаВерх` | `anticTop` | метод |
| `выходкаДержит` | `anticHold` | поле |
| `выходкаЗнал` | `anticKnow` | поле |
| `выходкаИдёт` | `anticGo` | метод |
| `выходкаИдётТиков` | `anticGoTick` | поле |
| `выходкаКакая` | `anticWhich` | поле |
| `выходкаКакаяЗнал` | `anticWhichKnow` | поле |
| `выходкаНаклонВерх` | `anticTiltTop` | метод |
| `выходкаНаклонНиз` | `anticTiltLower` | метод |
| `выходкаНачалась` | `anticBegan` | поле |
| `выходкаНиз` | `anticLower` | метод |
| `выходкаНовая` | `anticNew` | метод |
| `выходкаНомер` | `anticNumber` | поле |
| `выходкаОтДела` | `anticOffFromDoes` | поле |
| `выходкаРеплики` | `anticLineSpoken` | поле |
| `выходкаСейчас` | `anticNow` | метод, поле |
| `выходкаШире` | `anticWidth` | метод |
| `выходкаЩель` | `anticGapN` | метод |
| `выходНаверх` | `exitUp` | поле |
| `ВЫШЕ` | `HIGHER` | поле |
| `выше` | `higher` | метод, поле |
| `ВЫШЕ_НИЖЕ` | `HIGHER_LOWER` | поле |
| `вышеВсего` | `higherAll` | поле |
| `вышеЕсть` | `higherExists` | метод |
| `вышел` | `leftPlace` | метод |
| `ВЫШЕЛ_ИДЁТ` | `LEFT_PLACE_GO` | поле |
| `ВЫШЕЛ_К_ТЕБЕ` | `LEFT_PLACE_TOWARD_YOU_DAT` | константа |
| `ВЫШЕЛ_ЧЕРЕЗ` | `LEFT_PLACE_ACROSS_PREP` | поле |
| `вышелКТебе` | `leftPlaceTowardYou` | метод |
| `вязкие` | `sticky` | метод |
| `вЯме` | `inPit` | метод |
| `вЯщик` | `inBoxN` | метод |
| `вЯщике` | `inBoxN` | метод |
| `г` | `b` | поле |
| `где` | `where` | метод, поле |
| `ГДЕ` | `WHERE` | поле |
| `ГДЕ_Y1` | `WHERE_Y1` | поле |
| `ГДЕ_Y2` | `WHERE_Y2` | поле |
| `ГДЕ_БОРЯ` | `WHERE_BORYA` | поле |
| `ГДЕ_БЫЛА` | `WHERE_WAS` | поле |
| `ГДЕ_КЛИЕНТ` | `WHERE_CLIENT` | поле |
| `ГДЕ_ХОЧЕШЬ` | `WHERE_WANTED` | поле |
| `гдеБыл` | `whereWas` | поле |
| `гдеВстать` | `whereGettingUp` | метод |
| `гдеВстатьБезЛуча` | `whereGettingUpWithoutRay` | метод |
| `гдеПоставить` | `whereSetDown` | метод |
| `гдеПрисел` | `whereCrouch` | поле |
| `гдеРука` | `whereHand` | метод |
| `гдеСтоит` | `whereStands` | метод |
| `гдеСтоять` | `whereStands` | метод |
| `гдеСтроить` | `whereBuilding` | метод |
| `гдеСухо` | `whereDry` | метод |
| `гдеТик` | `whereTick` | поле |
| `гдеУбил` | `whereKilled` | поле |
| `гдеЧастица` | `whereParticle` | метод |
| `гдеЯ` | `whereI` | метод |
| `ГИБЕЛЬ_БОРЯ` | `DOOM_BORYA` | поле |
| `ГИБЕЛЬ_КРИПЕРЫ` | `DOOM_CREEPER` | поле |
| `ГИБЕЛЬ_ТЫ` | `DOOM_YOU` | поле |
| `гигант` | `giant` | метод, поле |
| `глава` | `chapter` | метод, поле |
| `главная` | `main` | метод |
| `ГЛАЗ_Ш` | `EYE_SH` | поле |
| `глаза` | `eye` | метод, поле |
| `ГЛАЗА_ВБОК` | `EYE_ASIDE` | поле |
| `ГЛАЗА_ВПЕРЁД` | `EYE_AHEAD` | поле |
| `ГЛАЗА_ВЫШЕ` | `EYE_HIGHER` | поле |
| `ГЛАЗА_ПОД_ДВЕРЬЮ` | `EYE_UNDER_DOOR` | поле |
| `глазаВ` | `eyeIn` | метод |
| `глазаВТоннеле` | `eyeInTunnel` | метод |
| `глазаЗакрыты` | `eyeCloses` | метод |
| `ГЛАЗАМ_ЗАПАС` | `EYE_STOCK` | поле |
| `глазами` | `eye` | метод, поле |
| `ГЛАЗАМИ` | `EYE` | поле |
| `ГЛУБЖЕ` | `DEEPER` | поле |
| `ГЛУБЖЕ_ПРОСИТСЯ` | `DEEPER_ASKED` | поле |
| `ГЛУБИНА` | `DEEPER` | поле |
| `ГЛУБОКАЯ` | `DEEPER` | поле |
| `глубокий` | `deeper` | поле |
| `глубокийY` | `deeperY` | поле |
| `ГЛУБОКО` | `DEEPER2` | поле |
| `глубоко` | `deeper` | метод |
| `ГЛУБОКО_В_ШАХТЕ` | `DEEPER_IN_MINE` | поле |
| `ГЛУБЬ` | `DEEPER` | поле |
| `глухаяКомната` | `deafRoom` | метод |
| `глядеть` | `look` | метод, поле |
| `ГЛЯДЕТЬ` | `LOOK` | поле |
| `ГЛЯДЕТЬ_ДОЛЬШЕ` | `LOOK_LONG` | поле |
| `глядетьГлазами` | `lookEye` | метод |
| `глядетьГоловой` | `lookHead` | метод |
| `глядетьНа` | `lookOnPrep` | метод |
| `глядетьНаБросок` | `lookOnPrepThrow` | метод |
| `глядетьНаПодходе` | `lookOnPrepApproach` | метод |
| `ГЛЯДИТ` | `LOOK` | поле, константа |
| `глядит` | `look` | метод, поле |
| `ГЛЯДИТ_ДО` | `LOOK_TO` | поле |
| `ГЛЯДИТ_НА_ПОДХОДЕ` | `LOOK_ON_PREP_APPROACH` | поле |
| `ГЛЯДИТ_ОТ` | `LOOK_OFF_FROM` | поле |
| `ГЛЯДИТ_ТИКОВ` | `LOOK_TICK` | поле |
| `глядитВОтвет` | `lookInReply` | метод |
| `глядитДо` | `lookTo` | поле |
| `глядитНа` | `lookOnPrep` | поле |
| `глядитС` | `lookWith` | поле |
| `ГЛЯДЯ` | `LOOK` | поле |
| `глядя` | `look` | метод |
| `ГЛЯНУЛ` | `LOOK` | поле |
| `ГЛЯНУЛ_И_ГОВОРИТ` | `LOOK_AND_SAY` | поле |
| `глянулДо` | `lookTo2` | поле |
| `глянулКуда` | `lookWhereTo` | поле |
| `глянуть` | `look` | метод |
| `ГЛЯНУТЬ` | `LOOK` | поле |
| `ГЛЯНУТЬ_НЕ_ДОЛЬШЕ` | `LOOK_NOT_LONG` | поле |
| `ГЛЯНУТЬ_ОТВЕЧАЯ` | `LOOK_ANSWER` | поле |
| `ГЛЯНУТЬ_ОТДАВАЯ` | `LOOK_GIVING` | поле |
| `ГНАТЬ` | `CHASE` | поле |
| `гнать` | `chase` | метод |
| `ГНАТЬСЯ_ДОЛЬШЕ` | `CHASE_LONG` | поле |
| `говорит` | `say` | метод, поле |
| `ГОВОРИТ` | `SAY` | константа |
| `говорить` | `say2` | метод |
| `говоритьВСценке` | `sayInScene` | метод |
| `годенВерх` | `fitTop` | метод |
| `годенСтеречь` | `fitGuards` | метод |
| `годится` | `fit` | метод |
| `годна` | `fit` | метод |
| `годнаПомеха` | `fitInterference` | метод |
| `годно` | `fit` | метод |
| `годных` | `fit` | метод |
| `ГОДНЫХ_РЯДОМ` | `FIT_NEARBY` | поле |
| `ГОДНЫХ_У_МЕСТА` | `FIT_BY_PLACE` | поле |
| `голем` | `golem` | метод |
| `големНаТебе` | `golemOnPrepYouDat` | метод |
| `големЦел` | `golemWhole` | метод |
| `голова` | `head` | метод, поле |
| `ГОЛОВА_ШИРЕ` | `HEAD_WIDTH` | поле |
| `головаГде` | `headWhere` | поле |
| `головаМоя` | `headMy` | поле |
| `головаСвоя` | `headOwn` | метод |
| `головаСейчас` | `headNow` | поле |
| `головаСтоит` | `headStands` | поле |
| `ГОЛОВОЙ_ПОСЛЕ_ГЛАЗ` | `HEAD_AFTER_EYE` | поле |
| `голод` | `hunger` | метод, поле |
| `ГОЛОДЕН` | `HUNGER` | поле |
| `голоден` | `hunger` | метод, поле |
| `ГОЛОДЕН_ЖДАТЬ` | `HUNGER_WAIT` | поле |
| `голоденС` | `hungerWith` | поле |
| `голоденТы` | `hungerYou` | метод |
| `голодКЯгодам` | `hungerTowardBerries` | метод |
| `голодный` | `hunger` | метод |
| `ГОЛОС` | `VOICE` | поле |
| `голос` | `voice` | метод, поле |
| `ГОЛОС_СНАЧАЛА` | `VOICE_WITH_BEGAN` | поле |
| `ГОЛОС_СТРОКА` | `VOICE_LINES` | поле |
| `ГОЛОСА` | `VOICE` | поле |
| `голосБыл` | `voiceWas` | поле |
| `голосом` | `voice` | метод |
| `гонит` | `drives` | поле |
| `горел` | `burns` | поле |
| `ГОРИТ` | `BURNS` | поле |
| `горит` | `burns` | метод |
| `ГОРОД_КРАЙ` | `CITY_EDGE` | поле |
| `ГОРШКИ` | `POTS` | поле |
| `горшки` | `pots` | поле |
| `гость` | `guest` | метод, поле |
| `ГОСТЬ_БЛИЖЕ` | `GUEST_NEAREST` | поле |
| `ГОСТЬ_ЖДАТЬ` | `GUEST_WAIT` | поле |
| `ГОСТЬ_ОТОШЁЛ` | `GUEST_STEP_AWAY` | поле |
| `ГОСТЬ_РЯДОМ` | `GUEST_NEARBY` | поле |
| `готов` | `ready` | метод |
| `ГОТОВА` | `READY` | константа |
| `готова` | `ready` | поле |
| `готовая` | `ready` | метод |
| `готоваяВ` | `readyIn` | метод |
| `готовВ` | `readyIn` | поле |
| `готовить` | `ready` | метод |
| `готовКРазведению` | `readyTowardBreeding` | метод |
| `готово` | `ready` | метод, поле |
| `ГОТОВО` | `READY` | константа |
| `ГОТОВОЕ` | `READY` | константа |
| `готовПункт` | `readyEntry` | поле |
| `ГРАВИЙ_РАЗ_В` | `GRAVEL_TIME_N_IN` | поле |
| `гравийНад` | `gravelAbove` | метод |
| `ГРАД` | `HAIL` | поле |
| `гребёт` | `rows` | метод |
| `ГРОЗА` | `STORM` | константа |
| `гроза` | `storm` | поле |
| `ГРОЗА_ДНЁМ` | `STORM_DAY` | поле |
| `ГРОМ_ЗАМОК` | `THUNDER_LOCK` | поле |
| `ГРОМ_КРУЖКИ` | `THUNDER_MUG` | поле |
| `ГРОМ_ТАБЛ` | `THUNDER_TABLE` | поле |
| `ГРОМ_УГОЛКИ` | `THUNDER_CORNER` | поле |
| `громкость` | `thunder` | поле |
| `ГРОМКОСТЬ_БОРИ` | `THUNDER_BORYA` | поле |
| `ГРОМКОСТЬ_КРУЖКОВ` | `THUNDER_MUG` | поле |
| `ГРОМКОСТЬ_РАЙЗЕРА` | `THUNDER_RISER` | поле |
| `громкостьЗначка` | `thunderIcon` | поле |
| `громкостьЛута` | `thunderLoot` | поле |
| `грохнуло` | `thunder` | метод |
| `грохот` | `thunder` | метод |
| `груда` | `heap` | метод |
| `ГРУППА` | `GROUP` | поле |
| `группа` | `group` | метод, поле |
| `ГРУППА_СТРОКА` | `GROUP_LINES` | поле |
| `ГРУППЫ` | `GROUP` | поле |
| `группыБитых` | `groupBroken` | поле |
| `ГРУСТЬ` | `GRIEF` | поле |
| `грустьДо` | `griefTo` | поле |
| `ГРЯДКА` | `BED` | поле |
| `грязные` | `dirty` | поле |
| `грёбТик` | `rowsTick` | поле |
| `ДА` | `YES` | поле, константа |
| `да` | `yes` | метод, поле |
| `ДАВНО` | `LONG_AGO` | поле |
| `давно` | `longAgo` | метод |
| `давноНеБлиже` | `longAgoNotNearest` | метод |
| `ДАЛ` | `GAVE` | поле |
| `дал` | `gave` | поле |
| `ДАЛ_ВЕЩЬ` | `GAVE_THING` | поле |
| `ДАЛ_СДАЧИ` | `GAVE_CHANGE_DUE` | поле |
| `ДАЛЕКО` | `FAR` | поле |
| `далеко` | `far` | метод, поле |
| `ДАЛЕКО_ДОЛЬШЕ` | `FAR_LONG` | поле |
| `ДАЛЕКО_ОТ_ДОМА` | `FAR_OFF_FROM_HOME` | поле |
| `ДАЛЕКО_СТОИТ` | `FAR_STANDS` | поле |
| `далекоОтДома` | `farOffFromHome` | метод |
| `далекоСказал` | `farWillSay` | поле |
| `дали` | `far2` | метод |
| `ДАЛЬ` | `FAR` | поле |
| `даль` | `far` | метод, поле |
| `ДАЛЬ_X` | `FAR_X` | поле |
| `ДАЛЬ_Z` | `FAR_Z` | поле |
| `ДАЛЬ_БОРИ` | `FAR_BORYA` | поле |
| `ДАЛЬ_ДА` | `FAR_YES` | поле |
| `ДАЛЬ_НА_БЕГУ` | `FAR_ON_PREP_RUN` | поле |
| `ДАЛЬ_НА_СКОРОСТЬ` | `FAR_ON_PREP_SPEED` | поле |
| `ДАЛЬ_НЕ_БОЛЬШЕ` | `FAR_NOT_MORE` | поле |
| `ДАЛЬ_НЕТ` | `FAR_NO` | поле |
| `ДАЛЬ_ОТСТАЛ` | `FAR_LAGGED` | поле |
| `ДАЛЬ_С_КНОПКОЙ` | `FAR_WITH_BUTTON` | поле |
| `дальность` | `far` | метод |
| `дальОтЗлых` | `farOffFromAngry` | метод |
| `дальПослал` | `farSentOff` | поле |
| `дальше` | `far` | метод |
| `ДАЛЬШЕ` | `FAR2` | поле |
| `ДАЛЬШЕ_ОТ_ТЕБЯ` | `FAR_OFF_FROM_YOU_DAT` | поле |
| `далью` | `far2` | метод |
| `данные` | `data` | метод, поле |
| `данныеПовышения` | `dataPromotion` | метод |
| `ДАТЧИКИ` | `SENSORS` | поле |
| `дать` | `give` | метод |
| `ДАТЬ_ПРОГРУЗИТЬСЯ` | `GIVE_LOAD_THROUGH` | поле |
| `датьСдачи` | `giveChangeDue` | метод |
| `даёт` | `give` | метод, поле |
| `даётКамень` | `giveStone` | метод |
| `ДВА` | `TWO` | поле |
| `ДВА_В_ЯМЕ` | `TWO_IN_PIT` | поле |
| `ДВА_ГОДНО` | `TWO_FIT` | поле |
| `ДВА_ЗОМБИ` | `TWO_ZOMBIE` | поле |
| `ДВА_ИТОГ` | `TWO_RESULT` | поле |
| `дваБлиже` | `twoNearest` | поле |
| `дваВид` | `twoKind` | метод |
| `дваВЯме` | `twoInPit` | метод |
| `дваДальше` | `twoFar` | поле |
| `дваДоЗлогоПриСтене` | `twoToAngryAtWall` | поле |
| `дваЗдоровье` | `twoHealth` | поле |
| `дваЗдоровьеБыло` | `twoHealthWas` | поле |
| `дваЗомби` | `twoZombie` | метод |
| `дваЗомбиВ` | `twoZombieIn` | метод |
| `дваМеча` | `twoSword` | метод |
| `дваНаНегоНа` | `twoOnPrepHimOnPrep` | поле |
| `дваНачать` | `twoBegan` | метод |
| `дваНомер` | `twoNumber` | поле |
| `дваОтОкна` | `twoOffFromWindow` | поле |
| `дваС` | `twoWith` | поле |
| `дваСказан` | `twoWillSay` | поле |
| `дваСтенаНа` | `twoWallOnPrep` | поле |
| `дваСтенБыло` | `twoWallWas` | поле |
| `дваСтупенейБыло` | `twoStepWas` | поле |
| `дваТик` | `twoTick` | метод |
| `дваЯмаТик` | `twoPitTick` | метод |
| `ДВЕРЕЙ` | `DOOR` | поле |
| `двери` | `door` | поле |
| `дверь` | `door` | метод, поле |
| `ДВЕРЬ` | `DOOR` | константа |
| `ДВЕРЬ_ЗАБЫТЬ` | `DOOR_FORGETS` | поле |
| `ДВЕРЬ_ТИКОВ` | `DOOR_TICK` | поле |
| `дверьДела` | `doorDoes` | поле |
| `дверьДома` | `doorHome` | метод |
| `дверьМешает` | `doorBothers` | метод |
| `дверьСтанет` | `doorBecame` | метод |
| `двигалсяВ` | `movedIn` | поле |
| `ДВИЖЕШЬСЯ` | `MOVED` | поле |
| `ДВОЙНАЯ` | `DOUBLE` | поле |
| `двойное` | `doubleName` | поле |
| `двойноеЧерез` | `doubleAcrossPrep` | поле |
| `двойных` | `doubleName` | поле |
| `декор` | `decor` | метод |
| `ДЕКОР` | `DECOR` | константа |
| `ДЕЛА` | `DOES` | поле |
| `дела` | `does` | поле |
| `делает` | `makes` | метод, поле |
| `ДЕЛАЕТ` | `MAKES` | константа |
| `делаетРядомСТобой` | `makesNearbyWithYou` | метод |
| `делаетТопор` | `makesAxe` | поле |
| `делать` | `does` | поле |
| `делатьРядом` | `doesNearby` | метод, поле |
| `дело` | `task` | метод, поле |
| `ДЕЛО_Y1` | `TASK_Y1` | поле |
| `ДЕЛО_Y2` | `TASK_Y2` | поле |
| `ДЕЛО_ШАГОВ` | `TASK_STEP` | поле |
| `делоВ` | `taskIn` | поле |
| `делоГде` | `taskWhere` | поле |
| `делоЗапомнить` | `taskRemember` | метод |
| `делоМимо` | `taskPast` | поле |
| `дельта` | `delta` | метод |
| `день` | `day` | метод, поле |
| `ДЕНЬ_ДО` | `DAY_TO` | поле |
| `ДЕНЬ_С` | `DAY_WITH` | поле |
| `деньВШахте` | `dayInMine` | поле |
| `деньЖребия` | `dayLot` | поле |
| `ДЕРЕВНЯ` | `VILLAGE` | константа |
| `деревня` | `village` | метод |
| `ДЕРЕВО` | `TREE` | поле, константа |
| `дерево` | `tree` | метод, поле |
| `ДЕРЕВО_ВПЕРЕДИ` | `TREE_AHEAD` | поле |
| `деревоГигант` | `treeGiant` | поле |
| `деревоКончилось` | `treeEnded` | метод |
| `деревоНаЗемле` | `treeOnPrepGround` | метод |
| `деревоТвоё` | `treeYour` | поле |
| `деревьевНет` | `treeNo` | метод |
| `деревянная` | `wooden` | поле |
| `деревянные` | `wooden` | метод |
| `деревянный` | `wooden` | поле |
| `ДЕРЖ_ДОЛЯ` | `HOLD_SHARE` | поле |
| `держали` | `hold` | поле |
| `держалось` | `hold` | метод |
| `держать` | `hold` | метод, поле |
| `ДЕРЖАТЬ` | `HOLD` | поле |
| `держатьДо` | `holdTo` | метод |
| `держатьЕщё` | `holdStill` | метод |
| `держатьПослеПереноса` | `holdAfterTransfer` | метод |
| `держатьСпереди` | `holdAhead` | метод |
| `держатьСразу` | `holdAtOnceNow` | метод |
| `держаться` | `hold` | метод |
| `держДоля` | `holdShare` | метод |
| `держи` | `hold` | метод, поле |
| `держим` | `hold2` | метод |
| `держит` | `hold2` | метод, поле |
| `ДЕРЖИТ` | `HOLD` | поле |
| `ДЕРЖИТ_БЕЗ_ЦЕЛИ` | `HOLD_WITHOUT_GOALS` | поле |
| `ДЕРЖИТ_ДО` | `HOLD_TO` | поле |
| `ДЕРЖИТ_ОТ` | `HOLD_OFF_FROM` | поле |
| `держитВбок` | `holdAside` | поле |
| `держитВзгляд` | `holdGaze` | метод |
| `держитДо` | `holdTo` | поле |
| `держитНаклон` | `holdTilt` | поле |
| `держится` | `hold` | метод |
| `держитсяРядом` | `holdNearby` | метод |
| `держитТут` | `holdThere` | метод |
| `держу` | `hold3` | метод, поле |
| `ДЕРЖУ_ТИКОВ` | `HOLD_TICK` | поле |
| `держуНаБерегу` | `holdOnPrepShore` | поле |
| `держуС` | `holdWith` | поле |
| `дерётся` | `fightHim` | метод, поле |
| `дерётсяСейчас` | `fightHimNow` | метод |
| `ДЕРЁШЬСЯ` | `FIGHT_HIM` | поле |
| `динамит` | `tnt` | поле |
| `ДИНАМИТ_ИГРОКА` | `TNT_PLAYER` | поле |
| `длина` | `length` | метод, поле |
| `ДЛИНА` | `LENGTH` | поле |
| `ДЛИНА_МС` | `LENGTH_MS` | поле |
| `ДЛИНЕ` | `LENGTH` | поле |
| `длится` | `lasts` | метод |
| `ДЛЯ_РЕБЯТ` | `FOR_KIDS` | поле |
| `дляЗрачка` | `forPupil` | метод |
| `дляКорма` | `forFodder` | поле |
| `дляОсмотра` | `forInspects` | метод |
| `дляОтметки` | `forMark` | метод |
| `дно` | `bottom` | метод |
| `ДНО` | `BOTTOM` | поле |
| `днём` | `day` | метод |
| `ДНЁМ_ДО` | `DAY_TO` | поле |
| `до` | `to` | метод, поле |
| `ДО_БЕДЫ` | `TO_TROUBLE` | поле |
| `ДО_ДОМА` | `TO_HOME` | поле |
| `ДО_КАМНЯ` | `TO_STONE` | поле |
| `ДО_НЕБА` | `TO_SKY` | поле |
| `ДО_ПОСТРОЙКИ` | `TO_BUILDING` | поле |
| `доM` | `toM` | поле |
| `доO` | `toO` | поле |
| `доX` | `toX` | поле |
| `доY` | `toY` | поле |
| `добавить` | `add` | метод |
| `добавитьОпыт` | `addExperience` | метод |
| `ДОБЕЖАЛ` | `RAN_TO` | поле |
| `добежал` | `ranTo` | метод |
| `добежалДо` | `ranToTo` | поле |
| `добежалКогда` | `ranToWhen` | поле |
| `добит` | `finishedOff` | метод |
| `добратьБлоки` | `collectMoreBlock` | метод |
| `ДОБУДЕТ` | `WILL_GET` | константа |
| `добудетСам` | `willGetSelf` | метод |
| `ДОБЫВАЕТ_НИЖЕ` | `MINES_LOWER` | поле |
| `добывать` | `mines` | метод |
| `добыл` | `mines` | метод |
| `добыто` | `mines` | поле |
| `добыча` | `mines2` | метод, поле |
| `ДОБЫЧА_ДАЛЬ` | `MINES_FAR` | поле |
| `ДОБЫЧА_ДРОВА_ЗЛЮСЬ` | `MINES_FIREWOOD_ANGRY` | поле |
| `ДОБЫЧА_ЗЛЮСЬ` | `MINES_ANGRY` | поле |
| `ДОБЫЧА_НЕ_ДОЛЬШЕ` | `MINES_NOT_LONG` | поле |
| `добычаБыло` | `minesWas` | поле |
| `добычаЖила` | `minesOreVein` | поле |
| `добычаНаСтенде` | `minesOnPrepWall` | поле |
| `добычаС` | `minesWith` | поле |
| `добычаТопор` | `minesAxe` | метод |
| `доВас` | `toYouAll` | метод |
| `ДОВЕРНУТЬСЯ` | `TURN_MORE` | поле |
| `ДОВЕСТИ` | `BRING_TO` | поле |
| `доВзгляда` | `toGaze` | поле |
| `доВыходки` | `toAntic` | поле |
| `ДОГНАЛ` | `CAUGHT_UP` | поле |
| `ДОГНАЛО` | `CAUGHT_UP` | поле |
| `догнать` | `caughtUp` | метод, поле |
| `договорил` | `finishedSaying` | метод |
| `договорилВ` | `finishedSayingIn` | поле |
| `догоняем` | `caughtUp2` | поле |
| `догоняет` | `caughtUp` | метод, поле |
| `доДвери` | `toDoor` | метод |
| `доДна` | `toBottom` | метод |
| `доДома` | `toHome` | метод |
| `доДомаВНачале` | `toHomeAtFirst` | поле |
| `доехал` | `arrived` | поле |
| `дождался` | `waitedUntil` | метод |
| `ДОЖДЬ` | `RAIN` | поле, константа |
| `дождь` | `rain` | метод, поле |
| `ДОЖДЬ_БЕЖИТ` | `RAIN_RUN` | поле |
| `ДОЖДЬ_ДЕРЕВО` | `RAIN_TREE` | поле |
| `ДОЖДЬ_ДОМА` | `RAIN_HOME` | поле |
| `ДОЖДЬ_ЖДЁТ` | `RAIN_WAIT` | поле |
| `ДОЖДЬ_КОНЧИЛСЯ` | `RAIN_ENDED` | поле |
| `ДОЖДЬ_НАЧАЛСЯ` | `RAIN_BEGAN` | поле |
| `ДОЖДЬ_НЕГДЕ` | `RAIN_NOWHERE` | поле |
| `ДОЖДЬ_ТЫ_РЯДОМ` | `RAIN_YOU_NEARBY` | поле |
| `ДОЖДЬ_УКРЫЛСЯ` | `RAIN_SHELTERED` | поле |
| `дождьБыл` | `rainWas` | поле |
| `доЗемли` | `toGround` | метод, поле |
| `доиграло` | `playedOut` | метод |
| `дойдёт` | `willReach` | метод |
| `дойдётГотово` | `willReachReady` | поле |
| `дойдётДля` | `willReachFor` | поле |
| `дойдётДолгийТик` | `willReachLongTick` | поле |
| `дойдётМс` | `willReachMs` | поле |
| `дойдётОткуда` | `willReachFromWhere` | поле |
| `дойдётОчередь` | `willReachQueue` | поле |
| `дойдётТиков` | `willReachTick` | поле |
| `ДОЙТИ` | `WILL_REACH` | поле |
| `дойти` | `willReach` | поле |
| `ДОЙТИ_ДОЛЬШЕ` | `WILL_REACH_LONG` | поле |
| `ДОЙТИ_ЗА_ТИК` | `WILL_REACH_BEHIND_TICK` | поле |
| `ДОЙТИ_КЛЕТОК` | `WILL_REACH_CELL` | поле |
| `дойтиВ` | `willReachIn` | поле |
| `дойтиДо` | `willReachTo` | поле |
| `доКлетки` | `toCell` | метод |
| `докопал` | `dugTo` | метод |
| `докопать` | `dugTo2` | метод |
| `долг` | `debt` | метод, поле |
| `долгВещь` | `debtThing` | поле |
| `долгЗаТопливо` | `debtBehindFuel` | метод |
| `ДОЛГИЙ` | `LONG` | поле |
| `ДОЛГИЙ_БЕГ` | `LONG_RUN` | поле |
| `ДОЛГИЙ_ПУТЬ` | `LONG_PATH` | поле |
| `долгийБег` | `longRun` | метод, поле |
| `долгКто` | `debtWho` | поле |
| `ДОЛГО` | `LONG` | поле |
| `долго` | `longName` | поле |
| `ДОЛГО_ИЩЕТ` | `LONG_SEARCH` | поле |
| `ДОЛГО_НЕ_БЛИЖЕ` | `LONG_NOT_NEAREST` | поле |
| `долгЧто` | `debtWhat` | метод, поле |
| `должник` | `debt2` | метод |
| `должно` | `must` | поле |
| `доли` | `share` | метод, поле |
| `долить` | `pourMore` | метод |
| `ДОЛИТЬ_ДО` | `POUR_MORE_TO` | поле |
| `ДОЛОЖИТЬ` | `REPORT` | константа |
| `доложить` | `report` | метод |
| `ДОЛЬШЕ` | `LONG` | поле |
| `доля` | `share2` | метод, поле |
| `ДОЛЯ_В` | `SHARE_IN` | поле |
| `ДОЛЯ_ТЕЧЕНИЯ` | `SHARE_FLOW` | поле |
| `ДОЛЯ_Ш` | `SHARE_SH` | поле |
| `доляВОкне` | `shareInWindow` | метод |
| `дом` | `home` | метод, поле |
| `ДОМ` | `HOME` | поле, константа |
| `ДОМ1_X` | `HOME_1_X` | поле |
| `ДОМ1_Z` | `HOME_1_Z` | поле |
| `ДОМ2_X` | `HOME_2_X` | поле |
| `ДОМ2_Z` | `HOME_2_Z` | поле |
| `ДОМ_БЛИЖЕ` | `HOME_NEAREST` | поле |
| `ДОМ_ДАЛЕКО` | `HOME_FAR` | поле |
| `ДОМ_ДАЛЬ` | `HOME_FAR` | поле |
| `ДОМ_ДАЛЬ_С_КНОПКОЙ` | `HOME_FAR_WITH_BUTTON` | поле |
| `ДОМ_ЖИЛА` | `HOME_ORE_VEIN` | поле |
| `ДОМ_НАЧАЛ` | `HOME_BEGAN` | поле |
| `ДОМ_НЕ_ДОВЕРЯЕТ` | `HOME_NOT_TRUSTS` | поле |
| `ДОМ_НЕ_КОПАТЬ` | `HOME_NOT_DIG` | поле |
| `ДОМ_ОЧЕНЬ_ДАЛЕКО` | `HOME_VERY_FAR` | поле |
| `ДОМ_ПО_ДОРОГЕ` | `HOME_ALONG_ROAD` | поле |
| `ДОМ_ПОЧТИ` | `HOME_ALMOST` | поле |
| `ДОМ_РЯДОМ` | `HOME_NEARBY` | поле |
| `ДОМ_САМ` | `HOME_SELF` | поле |
| `ДОМ_САМ_ИГРЫ` | `HOME_SELF_GAME` | поле |
| `ДОМ_САМ_ПРОВОДЫ_ИГРЫ` | `HOME_SELF_CONDUCT_GAME` | поле |
| `ДОМ_СЛОМАЛИ` | `HOME_BROKE` | поле |
| `ДОМ_СТАЛ` | `HOME_BECAME` | поле |
| `ДОМ_У_ПЕЧКИ` | `HOME_BY_FURNACE` | константа |
| `дома` | `home2` | метод, поле |
| `ДОМА` | `HOME` | поле, константа |
| `ДОМА_ГЛЯДИТ` | `HOME_LOOK` | поле |
| `ДОМА_ДАЛЬ` | `HOME_FAR` | поле |
| `ДОМА_РЯДОМ` | `HOME_NEARBY` | поле |
| `ДОМА_У_СТЕНЫ` | `HOME_BY_WALL` | поле |
| `домаДо` | `homeTo` | поле |
| `домаКуда` | `homeWhereTo` | поле |
| `домБлизкоСам` | `homeNearestSelf` | метод |
| `домБори` | `homeBorya` | поле |
| `домДалеко` | `homeFar` | метод |
| `домДошёл` | `homeSteppedTo` | метод, поле |
| `ДОМИК` | `HOME` | поле |
| `домик` | `home` | метод |
| `домикВ` | `homeIn` | поле |
| `домНеДоверяетДо` | `homeNotTrustsTo` | поле |
| `ДОМОЙ` | `HOME2` | поле, константа |
| `домой` | `home2` | метод, поле |
| `ДОМОЙ_БЕЗ_СИЛ` | `HOME_WITHOUT_STRENGTH` | поле |
| `ДОМОЙ_ВЕРНУТЬСЯ_БЛИЖЕ` | `HOME_RETURN_NEAREST` | поле |
| `ДОМОЙ_ВОКРУГ` | `HOME_AROUND` | поле |
| `ДОМОЙ_ДАЛЬ` | `HOME_FAR` | поле |
| `ДОМОЙ_ЗЛОЙ` | `HOME_ANGRY` | поле |
| `ДОМОЙ_ИДУ` | `HOME_GO` | поле |
| `ДОМОЙ_НИЖЕ` | `HOME_LOWER` | поле |
| `ДОМОЙ_ПОПЫТОК` | `HOME_ATTEMPTS` | поле |
| `ДОМОЙ_ТИКОВ` | `HOME_TICK` | поле |
| `домойНекуда` | `homeNowhere` | поле |
| `домойНеРаньше` | `homeNotEarly` | поле |
| `домойОтВхода` | `homeOffFromEntrance` | метод |
| `домойПешком` | `homeOnFoot` | метод, поле |
| `домойПоКнопке` | `homeAlongButton` | метод, поле |
| `домойПослал` | `homeSentOff` | поле |
| `домойРазошлись` | `homeParted` | поле |
| `домойСам` | `homeSelf2` | метод |
| `домойСебе` | `homeOneself` | метод |
| `домойТрип` | `homeTripWire` | поле |
| `домом` | `home` | поле |
| `домОченьДалеко` | `homeVeryFar` | метод |
| `домПоДороге` | `homeAlongRoad` | метод |
| `домПроводов` | `homeConduct` | поле |
| `домРядом` | `homeNearby` | метод |
| `домСам` | `homeSelf` | поле |
| `домСамПроводы` | `homeSelfConduct` | поле |
| `домСломали` | `homeBroke` | метод |
| `домСтенда` | `homeWall` | метод |
| `домСтендаНомер` | `homeWallNumber` | поле |
| `домСтоит` | `homeStands` | метод |
| `домЦел` | `homeWhole` | метод |
| `ДОНЕСТИ_ДО` | `CARRY_TO_TO` | поле |
| `доОсмотра` | `toInspects` | поле |
| `доОтрезка` | `toSegment` | метод |
| `доПоверхности` | `toSurface` | метод |
| `дополнитьБлоки` | `completeBlock` | метод |
| `доПолного` | `toFull` | поле |
| `ДОРАСТИТЬ_ДО` | `GROW_MORE_TO` | поле |
| `дорога` | `road` | поле |
| `дорогаДомой` | `roadHome` | метод |
| `дорогиНет` | `roadNo` | метод |
| `досадить` | `plantMore` | метод, поле |
| `досадитьЕщё` | `plantMoreStill` | метод |
| `досилы` | `toStrength` | метод |
| `доска` | `plank` | метод |
| `ДОСКА_ГОРИТ` | `PLANK_BURNS` | поле |
| `досказал` | `finishedSaying` | поле |
| `досказать` | `finishedSaying` | метод |
| `доскиИз` | `plankFrom` | метод |
| `доСледующего` | `toNext` | поле |
| `доСмерти` | `toDeaths` | метод, поле |
| `досмотрел` | `watchedUntil` | метод |
| `ДОСМОТРЕТЬ` | `WATCHED_UNTIL` | поле |
| `досок` | `plank` | метод, поле |
| `ДОСОК_В_БРЕВНЕ` | `PLANK_IN_LOG` | поле |
| `ДОСОК_НА_ВЕРСТАК` | `PLANK_ON_PREP_CRAFTING_TABLE` | поле |
| `досокНа` | `plankOnPrep` | метод |
| `досокНаНабор` | `plankOnPrepSet` | метод |
| `досокНаПлавку` | `plankOnPrepSmelter` | метод |
| `досокСверх` | `plankWithTop` | метод |
| `доспехи` | `armorPiece` | поле |
| `доспехиВсе` | `armorPieceAll` | поле |
| `доспехиСейчас` | `armorPieceNow` | поле |
| `доставалС` | `tookOutWith` | поле |
| `ДОСТАНЕТ` | `TOOK_OUT` | поле |
| `достанет` | `tookOut` | метод |
| `достать` | `tookOut` | метод |
| `ДОСТАТЬ` | `TOOK_OUT` | поле |
| `ДОСТАТЬ_СВЕРХУ` | `TOOK_OUT_WITH_TOP` | поле |
| `достатьЛук` | `tookOutBow` | метод |
| `достатьМеч` | `tookOutSword` | метод |
| `достатьЩит` | `tookOutShield` | метод |
| `ДОСТАЁТ` | `TOOK_OUT` | поле, константа |
| `достаёт` | `tookOut2` | метод |
| `ДОСТАЁТ_ВЫСОТА` | `TOOK_OUT_HEIGHT` | поле |
| `ДОСТАЁТ_ПАУК` | `TOOK_OUT_SPIDER` | поле |
| `ДОСТАЁТ_РЯДОМ` | `TOOK_OUT_NEARBY` | поле |
| `ДОСТОЯТЬ` | `HOLD_OUT` | поле, константа |
| `доступен` | `reachable` | метод |
| `доступна` | `reachable` | метод |
| `доСундука` | `toChest` | поле |
| `ДОТЯНЕТСЯ` | `WILL_REACH_FOR` | поле |
| `дотянется` | `willReachFor` | метод |
| `дотянулся` | `willReachFor` | поле |
| `доХода` | `toMove` | метод |
| `доЦели` | `toGoals` | метод, поле |
| `дошагивал` | `steppedTo` | поле |
| `ДОШАГНУТЬ` | `STEPPED_TO` | поле |
| `ДОШЁЛ` | `STEPPED_TO` | поле, константа |
| `дошёл` | `steppedTo2` | метод, поле |
| `ДОШЁЛ_ДОСТАЁТ` | `STEPPED_TO_TOOK_OUT` | поле |
| `дошёлДо` | `steppedToTo` | поле |
| `дошёлДомой` | `steppedToHome` | метод |
| `дошёлСюда` | `steppedToHereTo` | метод |
| `ДРАКА` | `BRAWL` | поле |
| `драка` | `brawl` | метод |
| `ДРАКА_РЯДОМ` | `BRAWL_NEARBY` | поле |
| `дракаВ` | `brawlIn` | поле |
| `дракон` | `dragon` | метод |
| `драконПобеждён` | `dragonVictory` | поле |
| `ДРАЛИСЬ_РЯДОМ` | `BRAWL_NEARBY` | поле |
| `дралисьЭтойНочью` | `brawlThisNights` | метод |
| `ДРАЛСЯ` | `BRAWL` | поле |
| `дрова` | `firewood` | метод, поле |
| `ДРОВА` | `FIREWOOD` | поле |
| `ДРОВА_БЕЗ_СИЛ` | `FIREWOOD_WITHOUT_STRENGTH` | поле |
| `ДРОВА_БЕРУСЬ_РЯДОМ` | `FIREWOOD_TAKE_NEARBY` | поле |
| `ДРОВА_БОЛЬШЕ_НЕТ` | `FIREWOOD_MORE_NO` | поле |
| `ДРОВА_БРОСАЮ_ОТСЮДА` | `FIREWOOD_THROW_FROM_HERE` | поле |
| `ДРОВА_БРОСАЮ_СНИЗУ` | `FIREWOOD_THROW_FROM_BELOW` | поле |
| `ДРОВА_В_СУНДУКЕ` | `FIREWOOD_IN_CHEST` | поле |
| `ДРОВА_ВЗЯЛ_ТОПОР` | `FIREWOOD_TAKE_AXE` | поле |
| `ДРОВА_ВЫСПАЛСЯ` | `FIREWOOD_SLEPT_WELL` | поле |
| `ДРОВА_ДАЛЕКО` | `FIREWOOD_FAR` | поле |
| `ДРОВА_ДЕРЕВЬЕВ_НЕТ` | `FIREWOOD_TREE_NO` | поле |
| `ДРОВА_ДЕРЖИ` | `FIREWOOD_HOLD` | поле |
| `ДРОВА_ДОЖДЬ` | `FIREWOOD_RAIN` | поле |
| `ДРОВА_ДОЖДЬ_ДЕРЖИ` | `FIREWOOD_RAIN_HOLD` | поле |
| `ДРОВА_ДОЖДЬ_ПОШЁЛ` | `FIREWOOD_RAIN_I_WILL_GO` | поле |
| `ДРОВА_ДОРУБЛЮ` | `FIREWOOD_WILL_CHOP` | поле |
| `ДРОВА_ДРУГАЯ_ПОРОДА` | `FIREWOOD_OTHER_SPECIES` | поле |
| `ДРОВА_ЕЩЁ_А_В_СУНДУКЕ` | `FIREWOOD_STILL_A_IN_CHEST` | поле |
| `ДРОВА_ЗЛЮСЬ` | `FIREWOOD_ANGRY` | поле |
| `ДРОВА_ИДУ` | `FIREWOOD_GO` | поле |
| `ДРОВА_ИЗ_СУНДУКА` | `FIREWOOD_FROM_CHEST` | поле |
| `ДРОВА_ИЩУ_ДАЛЬШЕ` | `FIREWOOD_SEARCH_FAR` | поле |
| `ДРОВА_МЕСТО_ЕСТЬ` | `FIREWOOD_PLACE_EXISTS` | поле |
| `ДРОВА_МОЖНО` | `FIREWOOD_MAY` | поле |
| `ДРОВА_МОЖНО_ТВОЁ` | `FIREWOOD_MAY_YOUR` | поле |
| `ДРОВА_НЕ_НАШЁЛ` | `FIREWOOD_NOT_FOUND` | поле |
| `ДРОВА_НЕ_ПОДНЯЛ` | `FIREWOOD_NOT_LIFTS` | поле |
| `ДРОВА_НЕ_УМЕЮ` | `FIREWOOD_NOT_CAN` | поле |
| `ДРОВА_НЕ_УСПЕЛ` | `FIREWOOD_NOT_WILL_MANAGE` | поле |
| `ДРОВА_НЕЛЬЗЯ` | `FIREWOOD_CANNOT` | поле |
| `ДРОВА_НЕТ_ТОПОРА` | `FIREWOOD_NO_AXE` | поле |
| `ДРОВА_НОЧЬЮ` | `FIREWOOD_NIGHTS` | поле |
| `ДРОВА_ОТДАМ_СНОВА` | `FIREWOOD_GIVING_AGAIN` | поле |
| `ДРОВА_ПОДОЖДУ` | `FIREWOOD_WAIT_A_BIT` | поле |
| `ДРОВА_ПОМОГ_ДЕРЖИ` | `FIREWOOD_HELP_HOLD` | поле |
| `ДРОВА_ПОМОГУ` | `FIREWOOD_HELP` | поле |
| `ДРОВА_ПРИ_ВСТРЕЧЕ` | `FIREWOOD_AT_MET` | поле |
| `ДРОВА_ПРЯЧУСЬ` | `FIREWOOD_HID` | поле |
| `ДРОВА_РУКАМИ` | `FIREWOOD_HAND` | поле |
| `ДРОВА_СПАСИБО_А_ТОПОР` | `FIREWOOD_THANKS_A_AXE` | поле |
| `ДРОВА_СПУСКАЙСЯ` | `FIREWOOD_DESCENT` | поле |
| `ДРОВА_ТОПОР_СЛОМАЛСЯ` | `FIREWOOD_AXE_BROKE` | поле |
| `ДРОВА_ТЫ_ЗАБРАЛ` | `FIREWOOD_YOU_TOOK_AWAY` | поле |
| `ДРОВА_ТЫ_УБЕЖАЛ` | `FIREWOOD_YOU_BY_RUN` | поле |
| `ДРОВА_ТЫ_УШЁЛ` | `FIREWOOD_YOU_LEAVE` | поле |
| `ДРОВА_УЖЕ` | `FIREWOOD_ALREADY` | поле |
| `ДРОВА_УЖЕ_ПОМОГАЮ` | `FIREWOOD_ALREADY_HELP` | поле |
| `ДРОВА_УКРЫТИЕ_ДЕРЖИ` | `FIREWOOD_SHELTERED_HOLD` | поле |
| `ДРОВА_УСТАЛ` | `FIREWOOD_TIRED` | поле |
| `ДРОВА_ХВАТИТ` | `FIREWOOD_GRIP` | поле |
| `ДРОВА_ЯБЛОКО` | `FIREWOOD_APPLE` | поле |
| `дроваНачать` | `firewoodBegan` | метод |
| `дроваОтказ` | `firewoodRefusal` | метод, поле |
| `дроваОтказПроверить` | `firewoodRefusalCheck` | метод |
| `дроваПоПросьбе` | `firewoodAlongRequestWord` | метод |
| `ДРОЖЬ` | `SHIVER` | поле |
| `другаяСказал` | `otherWillSay` | поле |
| `ДРУГИЕ_ЗА` | `OTHER_BEHIND` | поле |
| `другойX` | `otherX` | поле |
| `другойZ` | `otherZ` | поле |
| `другойДом` | `otherHome` | метод |
| `другойКиркой` | `otherPickaxe` | поле |
| `другойМир` | `otherWorld` | метод, поле |
| `дружба` | `friendship` | поле |
| `ДУБ` | `OAK` | поле |
| `ДУБ_ВДАЛИ` | `OAK_IN_FAR` | поле |
| `дубы` | `oak` | метод |
| `дуга` | `arc` | метод |
| `дугаВверх` | `arcUp` | метод |
| `дугиКольца` | `arcRingShape` | метод |
| `дуется` | `pouts` | метод |
| `ДУЕТСЯ` | `POUTS` | поле |
| `ДУЕТСЯ_ЗА_ВОДУ` | `POUTS_BEHIND_WATER` | поле |
| `дуетсяДо` | `poutsTo` | поле |
| `дуетсяНа` | `poutsOnPrep` | метод, поле |
| `дуетсяНаКого` | `poutsOnPrepWhomGen` | метод |
| `думает` | `thinks` | метод |
| `думать` | `thinks2` | метод |
| `дуться` | `pouts` | метод |
| `ДХ` | `DH` | поле |
| `дымка` | `haze` | метод |
| `дыра` | `hole` | метод |
| `дырявый` | `hole2` | поле |
| `ДЫРЯВЫЙ` | `HOLE` | константа |
| `дёрг` | `twitch` | поле |
| `ЕГО` | `HIS` | константа |
| `ЕДА` | `FOOD` | поле |
| `еда` | `food` | метод, поле |
| `ЕДА_БЕЗ_ПРОСЬБЫ` | `FOOD_WITHOUT_REQUEST_WORD` | поле |
| `ЕДА_БЕЗ_ПРОСЬБЫ_МНОГО` | `FOOD_WITHOUT_REQUEST_WORD_MANY` | поле |
| `ЕДА_БУРЧИТ` | `FOOD_GRUMBLE` | поле |
| `ЕДА_ДОБЫЛ` | `FOOD_MINES` | поле |
| `ЕДА_ДОМОЙ` | `FOOD_HOME` | поле |
| `ЕДА_ЖДАЛ` | `FOOD_WAIT` | поле |
| `ЕДА_ЖИТЕЛЬ` | `FOOD_VILLAGER` | поле |
| `ЕДА_ЗАМЕТИЛ` | `FOOD_NOTICED` | поле |
| `ЕДА_ЗВЕРЬ_В_ВОДЕ` | `FOOD_BEAST_IN_WATER` | поле |
| `ЕДА_ЗОЛОТО` | `FOOD_GOLD` | поле |
| `ЕДА_ЗОЛОТО_ВМЕСТО` | `FOOD_GOLD_IN_PLACE` | поле |
| `ЕДА_ЗОЛОТО_СЪЕЛ` | `FOOD_GOLD_ATE` | поле |
| `ЕДА_ЛЕНЬ` | `FOOD_LAZY` | поле |
| `ЕДА_МОЁ` | `FOOD_MY` | поле |
| `ЕДА_МОЁ_НЕТ` | `FOOD_MY_NO` | поле |
| `ЕДА_МОЁ_СПАСИБО` | `FOOD_MY_THANKS` | поле |
| `ЕДА_МЯСО_В_ВОДЕ` | `FOOD_MEAT_IN_WATER` | поле |
| `ЕДА_НАПОМНИТЬ` | `FOOD_REMINDED` | поле |
| `ЕДА_НЕ_ДОСТАТЬ_КОРОВУ` | `FOOD_NOT_TOOK_OUT_COW` | поле |
| `ЕДА_НЕ_ДОСТАТЬ_КУРИЦУ` | `FOOD_NOT_TOOK_OUT_CHICKEN` | поле |
| `ЕДА_НЕ_ДОСТАТЬ_ОВЦУ` | `FOOD_NOT_TOOK_OUT_SHEEP` | поле |
| `ЕДА_НЕ_ДОСТАТЬ_СВИНЬЮ` | `FOOD_NOT_TOOK_OUT_PIG` | поле |
| `ЕДА_НЕ_ЕДА` | `FOOD_NOT_FOOD` | поле |
| `ЕДА_НЕТ` | `FOOD_NO` | поле |
| `ЕДА_НУ_ЛАДНО` | `FOOD_WELL_THEN_ALRIGHT` | поле |
| `ЕДА_ОБОШЁЛ` | `FOOD_GO_AROUND` | поле |
| `ЕДА_ОТДАЁТ_СВОЮ` | `FOOD_GIVES_OWN` | поле |
| `ЕДА_ОХОТА` | `FOOD_HUNT` | поле |
| `ЕДА_ОХОТА_НЕ_ВЫШЛА` | `FOOD_HUNT_NOT_LEFT_PLACE` | поле |
| `ЕДА_ПОЕЛ` | `FOOD_ATE` | поле |
| `ЕДА_ПРИШЁЛ` | `FOOD_ARRIVED_HE` | поле |
| `ЕДА_ПРОСИТ` | `FOOD_ASKED` | поле |
| `ЕДА_СПАСИБО` | `FOOD_THANKS` | поле |
| `ЕДА_СХОЖУ` | `FOOD_DESCENTS` | поле |
| `ЕДА_СЫРОЕ` | `FOOD_RAW` | поле |
| `ЕДА_ТЫ_ЕШЬ` | `FOOD_YOU_FOOD` | поле |
| `ЕДА_УБЕЖАЛ` | `FOOD_BY_RUN` | поле |
| `едаВместе` | `foodInPlace` | метод |
| `едаОтказ` | `foodRefusal` | метод, поле |
| `едет` | `rides` | поле |
| `ЕДЫ` | `FOOD` | поле |
| `еды` | `food2` | метод |
| `ЕДЫ_СЕБЕ` | `FOOD_ONESELF` | поле |
| `ЕДЫ_УЖЕ` | `FOOD_ALREADY` | поле |
| `едыНачать` | `foodBegan` | метод |
| `елСам` | `foodSelf` | поле |
| `ЕСТ` | `FOOD` | константа |
| `ест` | `food` | поле |
| `ЕСТ_НИЖЕ` | `FOOD_LOWER` | поле |
| `есть` | `exists` | метод, поле |
| `ЕСТЬ` | `EXISTS` | константа |
| `естьАлмаз` | `existsDiamond` | поле |
| `естьБроня` | `existsArmor` | метод |
| `естьВМешке` | `existsInSack` | метод |
| `естьВстреча` | `existsMet` | метод, поле |
| `естьГдеЛечь` | `existsWhereLieDown` | метод |
| `естьЕда` | `existsFood` | метод |
| `естьКирка` | `existsPickaxe` | метод |
| `естьКровать` | `existsBed` | метод |
| `естьКрыша` | `existsRoof` | метод |
| `естьКуда` | `existsWhereTo` | метод |
| `естьКурица` | `existsChicken` | поле |
| `естьМесто` | `existsPlace` | метод |
| `естьМеч` | `existsSword` | метод |
| `естьНаЧтоПотратить` | `existsOnPrepWhatSpend` | метод |
| `естьПодарок` | `existsGift` | метод |
| `естьРядом` | `existsNearby` | метод |
| `естьСейчас` | `existsNow` | метод |
| `естьСтрелы` | `existsArrow` | метод |
| `естьТакиеЖе` | `existsSuchSame` | метод |
| `естьТвоя` | `existsYour` | метод |
| `естьХозяйкина` | `existsMasterN` | метод |
| `естьЧасть` | `existsParts` | метод |
| `естьЧем` | `existsThan` | метод |
| `естьЧемСтроить` | `existsThanBuilding` | метод |
| `естьЧемТопить` | `existsThanHeatIt` | метод |
| `естьЧтоВзять` | `existsWhatTake` | метод |
| `естьЧтоКопать` | `existsWhatDig` | метод |
| `ЕЩЁ_ДЕРЕВО` | `STILL_TREE` | поле |
| `ЕЩЁ_СЧИТАЮ` | `STILL_COUNTS` | поле |
| `ещёБежитВКомнату` | `stillRunInRoom` | метод |
| `ещёГрохнуло` | `stillThunder` | метод |
| `ещёСкользит` | `stillSlides` | метод |
| `ж` | `emph` | метод |
| `жар` | `heat` | поле |
| `жарДля` | `heatFor` | поле |
| `жарко` | `heat2` | метод |
| `жарПосле` | `heatAfter` | метод |
| `жарТам` | `heatThere` | поле |
| `ждал` | `wait` | поле |
| `ЖДАЛ_БЫСТРО` | `WAIT_FAST` | поле |
| `ЖДАЛ_БЫСТРО_ТИКОВ` | `WAIT_FAST_TICK` | поле |
| `ЖДАЛ_ДОЛЬШЕ` | `WAIT_LONG` | поле |
| `ждалБы` | `waitWould` | метод |
| `ждалВзрыва` | `waitBlast` | метод |
| `ждалСпуска` | `waitDescent` | поле |
| `ждалТебя` | `waitYouDat` | метод, поле |
| `ждать` | `wait2` | метод, поле |
| `ЖДАТЬ` | `WAIT` | константа |
| `ЖДАТЬ_ВСТРЕЧИ` | `WAIT_MET` | поле |
| `ЖДАТЬ_ВЫСОХ` | `WAIT_DRIED` | поле |
| `ЖДАТЬ_ДОЖДЬ` | `WAIT_RAIN` | поле |
| `ЖДАТЬ_МС` | `WAIT_MS` | поле |
| `ЖДАТЬ_НАЧАЛО` | `WAIT_BEGAN` | поле |
| `ЖДАТЬ_ОТВЕТ` | `WAIT_ANSWER` | поле |
| `ЖДАТЬ_ПРИЦЕЛ` | `WAIT_SIGHT` | поле |
| `ЖДАТЬ_РЯДОМ` | `WAIT_NEARBY` | поле |
| `ЖДАТЬ_СВОБОДЫ` | `WAIT_FREE` | поле |
| `ЖДАТЬ_СКАЗАТЬ` | `WAIT_SAY` | поле |
| `ЖДАТЬ_СПУСКА` | `WAIT_DESCENT` | поле |
| `ЖДАТЬ_ТОПОР` | `WAIT_AXE` | поле |
| `ЖДАТЬ_У_КРОВАТИ` | `WAIT_BY_BED` | поле |
| `ждатьДо` | `waitTo` | поле |
| `ждатьДорогу` | `waitRoad` | метод |
| `ждатьОкно` | `waitWindow` | метод |
| `ждатьПервоеКопание` | `waitFirstDig` | метод |
| `ждатьПоказа` | `waitShow` | метод |
| `ЖДУ_ЗАПАС` | `WAIT_STOCK` | поле |
| `ЖДУ_НОЧИ` | `WAIT_NIGHTS` | поле |
| `ждуЗапасС` | `waitStockWith` | поле |
| `ждуИскатьВ` | `waitSearchIn` | поле |
| `ждуСвою` | `waitOwn` | поле |
| `ждуСпускаДо` | `waitDescentTo` | поле |
| `ждут` | `wait` | поле |
| `ЖДУТ` | `WAIT` | поле |
| `ждутКамня` | `waitStone` | метод |
| `ждутКукле` | `waitDoll` | поле |
| `ЖДЁМ` | `WAIT` | поле |
| `ждём` | `wait` | поле |
| `ждёмПрицел` | `waitSight` | поле |
| `ждёт` | `wait2` | метод, поле |
| `ЖДЁТ` | `WAIT` | поле, константа |
| `ЖДЁТ_ВОДЫ` | `WAIT_WATER` | поле |
| `ЖДЁТ_ДЕЛА` | `WAIT_DOES` | поле |
| `ЖДЁТ_ИДЯ` | `WAIT_GO` | поле |
| `ЖДЁТ_КЛЕТКУ` | `WAIT_CELL` | поле |
| `ЖДЁТ_ОТВЕТ` | `WAIT_ANSWER` | константа |
| `ЖДЁТ_ОТВЕТА` | `WAIT_ANSWER` | поле |
| `ЖДЁТ_ПЕРВЫЙ` | `WAIT_FIRST` | поле |
| `ЖДЁТ_ПОДОЙТИ` | `WAIT_ALONG_WILL_REACH` | константа |
| `ЖДЁТ_ПОКАЗ` | `WAIT_SHOW` | константа |
| `ЖДЁТ_РАЗ_В` | `WAIT_TIME_N_IN` | поле |
| `ЖДЁТ_РАЗОМ` | `WAIT_AT_ONCE` | поле |
| `ЖДЁТ_РУКИ` | `WAIT_HAND` | поле |
| `ждётБроню` | `waitArmor` | метод, поле |
| `ждётВ` | `waitIn` | поле |
| `ждётВодыДо` | `waitWaterTo` | поле |
| `ждётДержит` | `waitHold` | поле |
| `ждётДо` | `waitTo` | поле |
| `ждётДождя` | `waitRain` | метод |
| `ждётДолго` | `waitLong` | метод |
| `ждётЕды` | `waitFood` | метод |
| `ждётКакая` | `waitWhich` | поле |
| `ждётНочи` | `waitNights` | поле |
| `ждётНочиУ` | `waitNightsBy` | метод, поле |
| `ждётОт` | `waitOffFrom` | поле |
| `ждётОтвета` | `waitAnswer` | метод, поле |
| `ждётОтветаВШахту` | `waitAnswerInMine` | метод |
| `ждётОтветаС` | `waitAnswerWith` | поле |
| `ждётОтпускания` | `waitRelease` | поле |
| `ждётПодключено` | `waitConnected` | поле |
| `ждётПодойти` | `waitAlongWillReach` | метод |
| `ждётПоказа` | `waitShow2` | метод |
| `ждётРеплики` | `waitLineSpoken` | поле |
| `ждётРуку` | `waitHand` | метод |
| `ждётРядом` | `waitNearby` | метод |
| `ждётС` | `waitWith` | поле |
| `ждётСуда` | `waitJudgment` | метод |
| `ждётТвоегоОтвета` | `waitYourAnswer` | метод |
| `ждётТопор` | `waitAxe` | метод |
| `ждётУ` | `waitBy` | поле |
| `ждётУВхода` | `waitEntrance` | метод |
| `ждёшь` | `wait` | метод |
| `жевал` | `chew` | поле |
| `жевать` | `chew2` | метод, поле |
| `желает` | `wants` | поле |
| `железа` | `iron` | метод, поле |
| `ЖЕЛЕЗА_НЕТ` | `IRON_NO` | поле |
| `железаНадо` | `ironMust` | поле |
| `железная` | `iron` | поле |
| `ЖЕЛЕЗНАЯ` | `IRON` | поле, константа |
| `железный` | `iron` | поле |
| `ЖЕЛЕЗО` | `IRON` | поле, константа |
| `железо` | `iron` | метод |
| `ЖЕЛЕЗО_БЕЗ_ПРОСЬБЫ` | `IRON_WITHOUT_REQUEST_WORD` | поле |
| `ЖЕЛЕЗО_ДАЙ` | `IRON_GIVE` | поле, константа |
| `ЖЕЛЕЗО_САМ` | `IRON_SELF` | поле |
| `ЖЕЛЕЗО_СДЕЛАЛ` | `IRON_MADE` | поле |
| `ЖЕЛЕЗО_СПАСИБО` | `IRON_THANKS` | поле |
| `железоКакВИгре` | `ironHowWiggle` | метод |
| `железоНаСтенде` | `ironOnPrepWall` | поле |
| `железоПотом` | `ironThen` | метод |
| `железоСрочно` | `ironUrgent` | метод |
| `ЖЕОДА` | `GEODE` | поле |
| `ЖЕОДА_ПЕЩЕРА` | `GEODE_CAVE` | поле |
| `жеодуВидел` | `geodeSaw` | поле |
| `живаяК` | `aliveToward` | поле |
| `живаяКлюч` | `aliveKey` | поле |
| `живаяЛиства` | `aliveLeaf` | метод |
| `живаяМордочка` | `aliveMuzzle` | метод |
| `живаяТ` | `aliveTr` | поле |
| `ЖИВЕЕ_СТЕНА` | `LIVELIER_WALL` | поле |
| `ЖИВЕЕ_СТОИТ` | `LIVELIER_STANDS` | поле |
| `живееСтена` | `livelierWall` | метод |
| `живееСтоит` | `livelierStands` | метод |
| `живое` | `alive` | метод, поле |
| `живой` | `alive` | метод |
| `ЖИВОТНОВОДСТВО` | `HUSBANDRY` | поле |
| `животноводство` | `husbandry` | метод |
| `ЖИВОТНОВОДСТВО_НЕТ` | `HUSBANDRY_NO` | поле |
| `ЖИВЁТ` | `ALIVE` | поле |
| `живёт` | `alive` | метод, поле |
| `жизнь` | `alive2` | поле |
| `ЖИЛА` | `ORE_VEIN` | поле |
| `жила` | `oreVein` | метод, поле |
| `ЖИЛА_БЛОКОВ` | `ORE_VEIN_BLOCK` | поле |
| `ЖИЛА_ДАЛЬ` | `ORE_VEIN_FAR` | поле |
| `ЖИЛА_ТИКОВ` | `ORE_VEIN_TICK` | поле |
| `жилаНадЛавой` | `oreVeinAboveLava` | метод |
| `ЖИТЕЛЬ_В_КРОВАТИ` | `VILLAGER_IN_BED` | поле |
| `ЖИТЕЛЬ_В_ЧУЖОЙ` | `VILLAGER_IN_FOREIGN` | поле |
| `ЖМЁТСЯ` | `HUDDLES` | поле |
| `ЖРЕБИЕВ` | `LOT` | поле |
| `жребий` | `lot` | метод |
| `жребийНочи` | `lotNights` | метод |
| `ЖУЁТ` | `CHEW` | константа |
| `з` | `z` | метод, поле |
| `ЗА_БЛОК` | `BEHIND_BLOCK` | поле |
| `ЗА_КАМНЕМ_УГОЛЬ` | `BEHIND_STONE_COAL` | поле |
| `ЗА_МНОЙ` | `BEHIND_ME` | поле |
| `ЗА_МНОЙ_ХВАТИТ` | `BEHIND_ME_GRIP` | поле |
| `ЗА_ОЧКО` | `BEHIND_POINTS` | поле |
| `ЗА_САЖЕНЦАМИ_ДО` | `BEHIND_SAPLING_TO` | поле |
| `ЗА_СПИНОЙ` | `BEHIND_BACK_N` | поле, константа |
| `ЗА_СПИНОЙ_ВЫСОТА` | `BEHIND_BACK_N_HEIGHT` | поле |
| `ЗА_СПИНОЙ_ГОВОРИТ` | `BEHIND_BACK_N_SAY` | поле |
| `ЗА_СПИНУ` | `BEHIND_BACK_N` | поле |
| `ЗА_СПИНУ_НЕ_БЛИЖЕ` | `BEHIND_BACK_N_NOT_NEAREST` | поле |
| `ЗА_СПИНУ_ОБХОД` | `BEHIND_BACK_N_GO_AROUND` | поле |
| `ЗА_СПИНУ_СИЛЬНЫЙ` | `BEHIND_BACK_N_STRENGTH` | поле |
| `ЗА_СПИНУ_СЛАБЫЙ` | `BEHIND_BACK_N_WEAKER` | поле |
| `ЗА_СТЕКЛОМ` | `BEHIND_GLASS` | поле |
| `ЗА_СТЕНОЙ` | `BEHIND_WALL` | поле |
| `ЗА_СТЕНОЙ_ДО` | `BEHIND_WALL_TO` | поле |
| `ЗА_ТИК` | `BEHIND_TICK` | поле |
| `ЗА_ТИК_СНА` | `BEHIND_TICK_SLEEP` | поле |
| `ЗА_ТОБОЙ` | `BEHIND_BY_YOU` | константа |
| `ЗАБАГОВАНО` | `BUGGED` | поле |
| `ЗАБАГОВАНО_ЦВЕТ` | `BUGGED_COLOR` | поле |
| `ЗАБАГОВАНЫ` | `BUGGED2` | поле |
| `забит` | `packed` | метод |
| `ЗАБОР` | `FENCE` | поле |
| `забор` | `fence` | метод |
| `заборный` | `fence` | метод |
| `забрал` | `tookAway` | поле |
| `забралСлитки` | `tookAwayIngot` | метод |
| `забрать` | `tookAway` | метод |
| `забратьВерстак` | `tookAwayCraftingTable` | метод |
| `забратьСвойВерстак` | `tookAwayOwnCraftingTable` | метод |
| `забывает` | `forgets` | метод |
| `ЗАБЫЛ` | `FORGETS` | поле |
| `ЗАБЫТО` | `FORGETS` | поле |
| `забыть` | `forgets` | метод |
| `ЗАБЫТЬ` | `FORGETS` | поле |
| `ЗАБЫТЬ_ДАЛЬ` | `FORGETS_FAR` | поле |
| `ЗАБЫТЬ_ПОСЛЕ` | `FORGETS_AFTER` | поле |
| `забытьБерег` | `forgetsShore` | метод |
| `забытьБитых` | `forgetsBroken` | метод |
| `забытьДальнее` | `forgetsFar` | метод |
| `забытьДальнююДверь` | `forgetsFarDoor` | метод |
| `забытьДляПроверки` | `forgetsForCheck` | метод |
| `забытьДраку` | `forgetsBrawl` | метод |
| `забытьКуклу` | `forgetsDoll` | метод |
| `забытьПолученное` | `forgetsReceived` | метод |
| `забытьЭтажи` | `forgetsFloorN` | метод |
| `завеса` | `veil` | метод |
| `завести` | `wound` | метод |
| `завестиАктёра` | `woundActor` | метод |
| `завестиВыходки` | `woundAntic` | метод |
| `завестиКод` | `woundCode` | метод |
| `завестиКуклу` | `woundDoll` | метод |
| `завестиЧасы` | `woundClock` | метод |
| `завис` | `stuck` | поле |
| `заглянуть` | `glanceIn` | метод, поле |
| `ЗАГЛЯНУТЬ_ИДЁТ` | `GLANCE_IN_GO` | поле |
| `ЗАГЛЯНУТЬ_СМОТРИТ` | `GLANCE_IN_LOOK` | поле |
| `ЗАГНАЛ_БЛИЖЕ` | `DRIVEN_NEAREST` | поле |
| `загнан` | `driven` | метод, поле |
| `загнуть` | `bend` | метод |
| `загон` | `pen2` | метод |
| `Загон` | `pen` | метод, ещё и тип, см. выше |
| `ЗАГОН` | `PEN` | константа |
| `ЗАГОН_ДАЛЬ` | `PEN_FAR` | поле |
| `ЗАГОН_КЛЕТОК` | `PEN_CELL` | поле |
| `загоны` | `pen3` | поле |
| `ЗАГОНЫ` | `PEN` | поле |
| `загорелся` | `caughtFire` | метод |
| `заготовить` | `stockUp` | метод |
| `загружен` | `loaded` | метод |
| `ЗАГРУЖЕНЫ` | `LOADED` | поле |
| `загрузился` | `loaded2` | метод |
| `загрузить` | `loaded` | метод |
| `заДверью` | `behindDoor` | метод |
| `ЗАДЕВАЕТ_ОТ` | `GRAZES_OFF_FROM` | поле |
| `ЗАДЕВАЕТ_РАЗБРОС` | `GRAZES_SCATTER` | поле |
| `задел` | `grazes` | метод |
| `задержка` | `delay` | поле |
| `задержкаПоиска` | `delaySearching` | метод, поле |
| `задетьВ` | `grazesIn` | поле |
| `зажата` | `heldDown` | метод |
| `зажатаБыла` | `heldDownWas` | поле |
| `зажать` | `heldDown` | метод |
| `зажечь` | `light` | метод |
| `заЗабором` | `behindFence` | метод |
| `ЗАЙТИ` | `GO_IN` | константа |
| `заказ` | `order` | метод |
| `ЗАКАЗ_ДОЛЬШЕ` | `ORDER_LONG` | поле |
| `заказГдеТы` | `orderWhereYou` | поле |
| `заказКругов` | `orderCircle` | поле |
| `заказС` | `orderWith` | поле |
| `заказЦель` | `orderGoals` | поле |
| `ЗАКАТ` | `SUNSET` | поле |
| `закат` | `sunset` | метод |
| `заКем` | `behindWhom` | поле |
| `закладЗаметил` | `bookmarkNoticed` | метод |
| `закладСмотрелВ` | `bookmarkLookIn` | поле |
| `закончилЗаМнойВ` | `finishedBehindMeIn` | поле |
| `закр` | `close` | поле |
| `закроетЗаСобой` | `willCloseBehindSelf` | метод |
| `закрОт` | `closeOffFrom` | поле |
| `закрывает` | `closes` | метод, поле |
| `ЗАКРЫВАЕТ` | `CLOSES` | константа |
| `закрываетДверь` | `closesDoor` | метод |
| `закрыватьДвери` | `closesDoor` | поле |
| `закрыватьЗаСобой` | `closesBehindSelf` | метод, поле |
| `закрывший` | `closes` | метод |
| `закрылСверху` | `closesWithTop` | метод |
| `закрыт` | `closes2` | метод, поле |
| `закрыта` | `closes` | метод |
| `закрытаяКалитка` | `closesGate` | метод |
| `ЗАКРЫТО` | `CLOSES` | константа |
| `закрыто` | `closes2` | метод |
| `закрытыйХод` | `closesMove` | метод |
| `закрыть` | `closes2` | метод, поле |
| `закрытьВетку` | `closesBranch` | метод |
| `закрытьВсё` | `closesAll` | метод |
| `закрытьДверь` | `closesDoor2` | метод |
| `закрытьЕсли` | `closesIf` | метод |
| `закрытьИз` | `closesFrom` | поле |
| `ЗАЛ` | `HALL` | поле |
| `зал` | `hall` | метод |
| `ЗАЛ_БОРЯ` | `HALL_BORYA` | поле |
| `ЗАЛ_ЗОМБИ` | `HALL_ZOMBIE` | поле |
| `ЗАЛ_ЛИНИЯ` | `HALL_LINE` | поле |
| `ЗАЛ_ЛОЗА` | `HALL_VINE` | поле |
| `ЗАЛ_НИШИ` | `HALL_NICHE` | поле |
| `ЗАЛ_ПРИРОДНАЯ` | `HALL_NATURE` | поле |
| `ЗАЛ_ПРУД` | `HALL_POND` | поле |
| `ЗАЛ_ПРЯТКИ` | `HALL_HID` | поле |
| `ЗАЛ_РУДА` | `HALL_ORE` | поле |
| `ЗАЛ_СВЕТ` | `HALL_LIGHT_N` | поле |
| `ЗАЛ_УГОЛЬ` | `HALL_COAL` | поле |
| `ЗАЛИВАТЬ_РАЗ_В` | `FLOOD_TIME_N_IN` | поле |
| `заливка` | `flood` | метод, поле |
| `ЗАЛИВКА` | `FLOOD` | поле |
| `заливкаВ` | `floodIn` | поле |
| `заливок` | `flood` | поле |
| `залит` | `flood` | метод |
| `залито` | `flood2` | поле |
| `залить` | `flood` | метод |
| `заложено` | `filledIn` | поле |
| `заложить` | `filledIn` | метод |
| `залы` | `hall` | поле |
| `ЗАЛЫ` | `HALL` | поле |
| `замах` | `windup` | поле |
| `ЗАМАХ_МС` | `WINDUP_MS` | поле |
| `замена` | `replacement` | метод, поле |
| `замер` | `freeze` | поле |
| `замеритьТебя` | `measureYouDat` | метод |
| `замеритьХод` | `measureMove` | метод |
| `заметил` | `noticed` | метод, поле |
| `ЗАМЕТИЛ` | `NOTICED` | поле |
| `заметилВ` | `noticedIn` | поле |
| `заметилМетки` | `noticedMark` | метод |
| `заметилНаБегу` | `noticedOnPrepRun` | метод |
| `заметилПропажу` | `noticedWillVanish` | метод |
| `заметитЗа` | `noticedBehind` | поле |
| `заметить` | `noticed` | метод |
| `заметно` | `noticed` | метод |
| `ЗАМЕЧАЕТ` | `NOTICED` | поле |
| `замечен` | `noticed2` | метод |
| `заминок` | `hitches` | метод, поле |
| `ЗАМИРАЕТ` | `FREEZES` | поле |
| `замкиСтенок` | `lockWall` | метод |
| `заМной` | `behindMe` | поле |
| `заМнойДалеко` | `behindMeFar` | метод, поле |
| `заМнойДалекоПроверить` | `behindMeFarCheck` | метод |
| `заМнойДалекоСразу` | `behindMeFarAtOnceNow` | метод |
| `заМнойМесто` | `behindMePlace` | метод, поле |
| `заМнойОтсюда` | `behindMeFromHere` | метод |
| `заМнойС` | `behindMeWith` | метод, поле |
| `ЗАМОК` | `LOCK` | поле |
| `замок` | `lock` | метод, поле |
| `ЗАМОК_КЛЕТКИ` | `LOCK_CELL` | поле |
| `ЗАМОК_НОЛЬ` | `LOCK_ZERO` | поле |
| `замокБоя` | `lockFear` | метод |
| `замокБояСломан` | `lockFearBroke` | поле |
| `замокНаКружке` | `lockOnPrepMug` | метод |
| `замокСломан` | `lockBroke` | метод |
| `замолчать` | `fallSilent` | метод |
| `замуровал` | `walled` | метод, поле |
| `замуровалКто` | `walledWho` | метод, поле |
| `ЗАМУРОВАН` | `WALLED` | поле |
| `ЗАМУРОВАН_ДРОВА_ЗЛЮСЬ` | `WALLED_FIREWOOD_ANGRY` | поле |
| `ЗАМУРОВАН_ЗАЧЕМ` | `WALLED_WHY` | поле |
| `ЗАМУРОВАН_ЗЛЮСЬ` | `WALLED_ANGRY` | поле |
| `ЗАМУРОВАН_ЛОМАЮ` | `WALLED_BREAKS` | поле |
| `ЗАМУРОВАН_ПРЕДУПРЕЖДАЮ` | `WALLED_WARNED` | поле |
| `ЗАМУРОВАН_УКРЫТИЕ` | `WALLED_SHELTERED` | поле |
| `ЗАМУРОВАН_УХОЖУ` | `WALLED_LEAVE` | поле |
| `ЗАМУРОВАНА` | `WALLED` | константа |
| `ЗАМУРОВАНО` | `WALLED` | константа |
| `заново` | `anew` | метод |
| `ЗАНОВО` | `ANEW` | поле, константа |
| `занявший` | `occupied` | метод |
| `ЗАНЯЛ` | `OCCUPIED` | поле |
| `ЗАНЯТ` | `OCCUPIED` | константа |
| `занят` | `occupied` | метод |
| `ЗАНЯТ_НЕДАВНО` | `OCCUPIED_RECENTLY` | поле |
| `занята` | `occupied` | метод |
| `занятаЖителем` | `occupiedVillager` | метод |
| `занятаИгроком` | `occupiedPlayer` | метод |
| `занятВ` | `occupiedIn` | поле |
| `занятКроватью` | `occupiedBed` | метод |
| `ЗАНЯТО` | `OCCUPIED` | константа |
| `занято` | `occupied` | поле |
| `занятПриСпуске` | `occupiedAtDescent` | поле |
| `занять` | `occupied2` | метод |
| `ЗАПАД` | `WEST` | поле |
| `ЗАПАС` | `STOCK` | поле, константа |
| `запас` | `stock` | метод |
| `ЗАПАС_ГОЛОВЫ` | `STOCK_HEAD` | поле |
| `ЗАПАС_КИРКА` | `STOCK_PICKAXE` | поле |
| `ЗАПАС_ЛОПАТА` | `STOCK_SHOVEL` | поле |
| `ЗАПАС_ЛУК` | `STOCK_BOW` | поле |
| `ЗАПАС_МЕЧ` | `STOCK_SWORD` | поле |
| `ЗАПАС_МОТЫГА` | `STOCK_HOE` | поле |
| `ЗАПАС_ОТ_ДОМА` | `STOCK_OFF_FROM_HOME` | поле |
| `ЗАПАС_ТОПОР` | `STOCK_AXE` | поле |
| `ЗАПАС_ХОДОВ` | `STOCK_MOVE` | поле |
| `ЗАПАС_ЩИТ` | `STOCK_SHIELD` | поле |
| `запасБлоков` | `stockBlock` | метод, поле |
| `запасДерева` | `stockTree` | метод, поле |
| `запасЖелеза` | `stockIron` | метод, поле |
| `запасИлиПоиск` | `stockOrSearching` | метод |
| `запасная` | `stock` | метод |
| `ЗАПАСНОЕ` | `STOCK` | поле |
| `ЗАПАСНЫЕ` | `STOCK` | поле |
| `ЗАПЕРТ` | `LOCKED` | константа |
| `заперта` | `locked` | метод |
| `заперто` | `locked2` | метод |
| `записан` | `written` | поле |
| `записаннаяЦель` | `writtenGoals` | поле |
| `записать` | `written2` | метод |
| `запись` | `recording` | поле |
| `запомнить` | `remember` | метод |
| `запомнитьПоказ` | `rememberShow` | метод |
| `запретить` | `ban` | метод |
| `запретовБыло` | `banWas` | поле |
| `запретОт` | `banOffFrom` | поле |
| `запреты` | `ban` | метод |
| `запрос` | `request` | метод, поле |
| `заработано` | `earned` | метод |
| `заработаноСада` | `earnedGarden` | поле |
| `заработаноСтада` | `earnedHerd` | поле |
| `заработать` | `earned2` | метод |
| `ЗАРАНЕЕ_ОСТАЛОСЬ` | `BEFOREHAND_REMAINED` | поле |
| `зарылся` | `burrowed` | метод |
| `зарылсяСказал` | `burrowedWillSay` | поле |
| `зарыться` | `burrowed2` | метод |
| `заряжен` | `charged` | метод |
| `засвечусь` | `willGlow` | поле |
| `заслон` | `screen` | метод, поле |
| `заСпиной` | `behindBackN` | метод |
| `заСпину` | `behindBackN` | метод |
| `заСпинуВ` | `behindBackNIn` | поле |
| `заставить` | `force` | метод |
| `заСтенкой` | `behindWall` | метод |
| `заСтеной` | `behindWall` | метод |
| `застрял` | `stuck` | метод, поле |
| `засчитан` | `counted` | поле |
| `засчитать` | `counted` | метод |
| `засчитатьВсё` | `countedAll` | метод |
| `засчитатьОчко` | `countedPoints` | метод |
| `ЗАСЫПАЕТ` | `FALLS_ASLEEP` | поле |
| `засыпатьИЗабыть` | `fallsAsleepAndForget` | метод |
| `заТебя` | `behindYouDat` | поле |
| `ЗАТЕМНЕНИЕ` | `DIMMING` | поле |
| `заТобой` | `behindByYou` | метод, поле |
| `заТобойЛёг` | `behindByYouLayDown` | поле |
| `заход` | `call` | метод |
| `заходит` | `call` | метод |
| `ЗАХОДИТ` | `CALL` | константа |
| `заходов` | `call` | поле |
| `зачемИдти` | `whyGo` | поле |
| `защита` | `defense` | метод |
| `звенеть` | `ring` | метод |
| `ЗВЕНО` | `LINK` | поле |
| `звенья` | `link` | поле |
| `ЗВЕНЬЯ_БОК` | `LINK_SIDE` | поле |
| `ЗВЕНЬЯ_ВЕРХ` | `LINK_TOP` | поле |
| `звери` | `beast` | метод |
| `ЗВЕРИ` | `BEAST` | поле |
| `зверь` | `beast` | метод, поле |
| `ЗВЕРЬ_ДАЛЬ` | `BEAST_FAR` | поле |
| `ЗВЕРЬ_ДАЛЬ_С_КНОПКОЙ` | `BEAST_FAR_WITH_BUTTON` | поле |
| `зверьБыл` | `beastWas` | поле |
| `зверьПоглазеть` | `beastAlongEye` | метод |
| `зверьПоПути` | `beastAlongPath` | метод |
| `зверьРядом` | `beastNearby` | метод |
| `звон` | `ring` | метод |
| `звук` | `sound` | метод, поле |
| `звукБори` | `soundBorya` | поле |
| `звукЗахода` | `soundCall` | метод |
| `звуки` | `sound` | поле |
| `звукиВзятия` | `soundTake` | метод |
| `звукиОткрытия` | `soundOpens` | метод |
| `звукиОтпирания` | `soundUnlock` | метод |
| `звукМеча` | `soundSword` | поле |
| `звукПоявления` | `soundAppeared` | метод |
| `звукТаблички` | `soundTable` | поле |
| `звукУхода` | `soundLeave` | метод |
| `звучала` | `sounded` | поле |
| `звучалоВ` | `soundedIn` | поле |
| `звучит` | `sounded` | метод, поле |
| `звёзды` | `star` | поле |
| `звёздыКадр` | `starFrame` | метод |
| `здоровье` | `health` | поле |
| `здоровьеИз` | `healthFrom` | поле |
| `ЗЕВАЕТ` | `YAWNS` | поле |
| `ЗЕЛЬЯ_СЛАБЕЕ` | `POTIONS_WEAKER` | поле |
| `ЗЕМЛЕДЕЛИЕ` | `FARMING` | поле |
| `ЗЕМЛЕДЕЛИЕ_НЕТ` | `FARMING_NO` | поле |
| `земля` | `ground` | метод |
| `ЗЕМЛЯ` | `GROUND` | поле, константа |
| `ЗЕМЛЯ_НЕ_ВЫШЕ` | `GROUND_NOT_HIGHER` | поле |
| `ЗЕМЛЯ_НЕ_НИЖЕ` | `GROUND_NOT_LOWER` | поле |
| `землёйПоХоду` | `groundAlongMove` | метод |
| `зерк` | `mirror` | поле |
| `ЗЕРНО` | `GRAIN` | поле |
| `злится` | `angry` | метод, поле |
| `ЗЛИТСЯ` | `ANGRY` | поле |
| `злитсяЗаВоду` | `angryBehindWater` | метод |
| `злитсяЗаДобычу` | `angryBehindMines` | метод |
| `злитсяЗаПечку` | `angryBehindFurnace` | метод |
| `злитсяЗаСтену` | `angryBehindWall` | метод |
| `злитсяМолчит` | `angrySilent` | метод |
| `злиться` | `angry2` | метод |
| `злой` | `angry` | метод, поле |
| `ЗЛОЙ_БЛИЖЕ` | `ANGRY_NEAREST` | поле |
| `ЗЛОЙ_НА_ПОДХОДЕ` | `ANGRY_ON_PREP_APPROACH` | поле |
| `ЗЛОЙ_РЯДОМ` | `ANGRY_NEARBY` | поле |
| `злойБлизко` | `angryNearest` | метод |
| `злойВ` | `angryIn` | метод |
| `злойДо` | `angryTo` | поле |
| `злойДоТик` | `angryToTick` | поле |
| `злойЖдёмВ` | `angryWaitIn` | поле |
| `злойОтказал` | `angryRefusal` | метод |
| `злойОтказалДо` | `angryRefusalTo` | поле |
| `злойРядом` | `angryNearby` | метод |
| `злойСзади` | `angryBehindUs` | метод |
| `злойУ` | `angryBy` | метод |
| `злойУКоробки` | `angryByBox` | метод |
| `злойУСтолба` | `angryPillar` | метод |
| `зломуВстать` | `angryGettingUp` | метод |
| `ЗЛОСТЬ` | `ANGRY` | поле |
| `зЛУ` | `zLu` | поле |
| `зЛХ` | `zLh` | поле |
| `злые` | `angry2` | метод, поле |
| `ЗЛЫЕ` | `ANGRY` | поле |
| `ЗЛЫЕ_БЛИЖЕ` | `ANGRY_NEAREST` | поле |
| `ЗЛЫЕ_ДАЛЬ` | `ANGRY_FAR` | поле |
| `ЗЛЫЕ_РЯДОМ` | `ANGRY_NEARBY` | поле |
| `злыеРядом` | `angryNearby` | метод |
| `злыеУ` | `angryBy` | метод |
| `злымВПещере` | `angryInCave` | метод |
| `злых` | `angry` | метод |
| `злыхНет` | `angryNo` | метод |
| `злыхРядом` | `angryNearby` | метод |
| `ЗЛЮСЬ` | `ANGRY` | поле |
| `ЗМ` | `ZM` | поле |
| `знаем` | `know` | метод |
| `знает` | `know` | метод |
| `знаетЗлых` | `knowAngry` | метод |
| `знаетКого` | `knowWhomGen` | метод |
| `знаетСразу` | `knowAtOnceNow` | метод |
| `знак` | `sign` | метод, поле |
| `знамя` | `sign` | поле |
| `значок` | `icon` | метод, поле |
| `значокБыло` | `iconWas` | поле |
| `значокВПокое` | `iconAtRest` | метод |
| `значокДx` | `iconDx` | поле |
| `значокДy` | `iconDy` | поле |
| `значокДела` | `iconDoes` | метод |
| `значокКрупно` | `iconLarge` | метод |
| `значокНаМесте` | `iconOnPrepPlace` | метод |
| `значокОсобый` | `iconSpecial` | поле |
| `значокПоТочкам` | `iconAlongPoint` | метод |
| `знаю` | `know` | метод |
| `ЗОВУТ` | `CALLED` | поле |
| `зовут` | `called` | метод, поле |
| `ЗОЛОТАЯ_МОРКОВЬ` | `GOLD_CARROT` | поле |
| `ЗОЛОТО` | `GOLD` | поле, константа |
| `золото` | `gold` | поле |
| `ЗОЛОТО_БОРЯ` | `GOLD_BORYA` | поле |
| `ЗОЛОТО_ТЫ` | `GOLD_YOU` | поле |
| `золотоВ` | `goldIn` | поле |
| `ЗОЛОТОЕ` | `GOLD` | поле |
| `золотой` | `gold` | метод |
| `ЗОЛОТОЙ_БЛЕСК` | `GOLD_SHINE` | поле |
| `зомби` | `zombie` | метод |
| `ЗОМБИ_НА_УРОВЕНЬ` | `ZOMBIE_ON_PREP_LEVEL_N` | поле |
| `зомбиЗаСпиной` | `zombieBehindBackN` | метод |
| `зомбиНаЛестнице` | `zombieOnPrepLadder` | метод |
| `зомбиПодПолом` | `zombieUnderFloor` | метод |
| `зомбиУДвери` | `zombieByDoor` | метод |
| `зомбиУОкна` | `zombieByWindow` | метод |
| `зон` | `zones` | поле |
| `зона` | `zones` | метод, поле |
| `зоны` | `zones2` | метод, поле |
| `зПУ` | `zPu` | поле |
| `зПХ` | `zPh` | поле |
| `зрачки` | `pupil` | поле |
| `зрачкиДоехали` | `pupilArrived` | поле |
| `зрачкиЗаведены` | `pupilWound` | поле |
| `зрачкиКогда` | `pupilWhen` | поле |
| `зрачок` | `pupil` | поле |
| `ЗРАЧОК_В` | `PUPIL_IN` | поле |
| `ЗРАЧОК_Ш` | `PUPIL_SH` | поле |
| `зрачокНа` | `pupilOnPrep` | метод |
| `зрачокУ` | `pupilBy` | метод |
| `зрачокХ` | `pupilH` | метод |
| `И_ТАМ_И_ТАМ` | `AND_THERE_AND_THERE` | константа |
| `ИГРА_СОБЫТИЯ` | `GAME_EVENT` | поле |
| `ИГРА_ЧАСТИЦЫ` | `GAME_PARTICLE` | поле |
| `ИГРАЕТ` | `PLAYS` | константа |
| `ИГРАЕТ_ТИКОВ` | `PLAYS_TICK` | поле |
| `играть` | `play` | метод |
| `игрок` | `player` | метод, поле |
| `ИГРОК_БЛИЗКО` | `PLAYER_NEAREST` | поле |
| `ИГРОК_ДАЛЬШЕ` | `PLAYER_FAR` | поле |
| `игрокБлизко` | `playerNearest` | метод |
| `игроки` | `player` | поле |
| `игрокРядом` | `playerNearby` | метод |
| `ИДИ` | `GO` | поле |
| `ИДТИ` | `GO` | поле, константа |
| `идти` | `go` | метод |
| `ИДТИ_ДОЛЬШЕ` | `GO_LONG` | поле |
| `ИДТИ_С` | `GO_WITH` | поле |
| `идтиДалеко` | `goFar` | метод |
| `идтиДо` | `goTo` | поле |
| `идтиНеРаньше` | `goNotEarly` | поле |
| `идтиТиков` | `goTick` | поле |
| `иду` | `go2` | метод, поле |
| `ИДУ_ЗА_ТОБОЙ` | `GO_BEHIND_BY_YOU` | поле |
| `ИДУ_ОТОШЁЛ` | `GO_STEP_AWAY` | поле |
| `ИДУ_СПАТЬ` | `GO_SLEEP` | поле |
| `ИДУ_СПАТЬ_ЧЬЯ` | `GO_SLEEP_WHOSE` | поле |
| `идуОткуда` | `goFromWhere` | поле |
| `идуСказать` | `goSay` | метод |
| `идёт` | `go2` | метод, поле |
| `ИДЁТ` | `GO` | поле, константа |
| `ИДЁТ_ТИКОВ` | `GO_TICK` | поле |
| `идётКЗверю` | `goTowardBeast` | метод |
| `идётСпать` | `goSleep` | метод |
| `ИДЁШЬ` | `GO` | поле |
| `ИДЁШЬ_НА_НЕГО` | `GO_ON_PREP_HIM` | поле |
| `ИДЁШЬ_НА_НЕГО_ШАГОВ` | `GO_ON_PREP_HIM_STEP` | поле |
| `из` | `from` | метод, поле |
| `ИЗ_ВОДЫ` | `FROM_WATER` | поле |
| `ИЗ_ВОДЫ_ОТ_ЗЛЫХ` | `FROM_WATER_OFF_FROM_ANGRY` | поле |
| `ИЗ_СЕРЕДИНЫ` | `FROM_MIDDLE` | поле |
| `ИЗ_СУНДУКОВ` | `FROM_CHEST` | поле |
| `изВыкопанного` | `fromDiggingOut` | метод |
| `изгиб` | `bendPath` | поле |
| `изголовье` | `headboard` | метод |
| `ИЗДАЛЕКА` | `FROM_AFAR` | поле |
| `издалека` | `fromAfar` | метод |
| `ИЗДАЛЕКА_ОБЫЧНО` | `FROM_AFAR_USUALLY` | поле |
| `ИЗДАЛЕКА_СТРОКА` | `FROM_AFAR_LINES` | поле |
| `издалекаДаль` | `fromAfarFar` | метод |
| `издали` | `fromAfar` | поле |
| `изДеревни` | `fromVillage` | метод |
| `изДома` | `fromHome` | метод, поле |
| `изЗаписи` | `fromWritten` | поле |
| `изЗаСпины` | `fromBehindBackN` | поле |
| `изКоробкиНаверх` | `fromBoxUp` | метод |
| `изменено` | `changed` | метод |
| `изМешка` | `fromSack` | метод |
| `изНорыЗабыть` | `fromBurrowForgets` | метод |
| `ИЗНОС_КАМНЯ` | `WEAR_STONE` | поле |
| `износитьИнструмент` | `wearTool` | метод |
| `изнутри` | `fromInside` | метод, поле |
| `изогнуть` | `bendPath` | метод |
| `изПамяти` | `fromMemory` | метод |
| `ИЗРЕДКА` | `RARELY` | поле |
| `изРук` | `fromHand` | метод |
| `изСундука` | `fromChest` | метод |
| `изТочек` | `fromPoint` | метод |
| `ИЗУМРУД` | `EMERALD` | поле, константа |
| `ИЗУМРУД_БОРЯ` | `EMERALD_BORYA` | поле |
| `ИЗУМРУД_ТЫ` | `EMERALD_YOU` | поле |
| `ИМЕНА` | `NAME` | поле |
| `имена` | `name` | метод |
| `имя` | `name` | метод, поле |
| `ИМЯ` | `NAME` | поле |
| `имяЖелезной` | `nameIron` | поле |
| `имяКаменной` | `nameStone` | поле |
| `имяЛица` | `nameFaceSkin` | метод |
| `имяПапки` | `nameFolder` | метод |
| `имяФайла` | `nameFile` | метод |
| `имяШагаВетки` | `nameStepBranch` | метод |
| `ИНВ_ВЫКИНУЛ` | `INV_TOSSED` | поле |
| `ИНВ_ДОГОНЮ` | `INV_CAUGHT_UP` | поле |
| `ИНВ_ДОМОЙ` | `INV_HOME` | поле |
| `ИНВ_ЗАБИТ` | `INV_PACKED` | поле |
| `ИНВЕНТАРЬ` | `INVENTORY` | поле |
| `инвентарь` | `inventory` | метод, поле |
| `ИНОЕ` | `ANOTHER` | поле |
| `ИНСТР_X` | `TOOL_SHORT_X` | поле |
| `ИНСТР_Y` | `TOOL_SHORT_Y` | поле |
| `ИНСТР_ДЕРЕВА_НЕТ` | `TOOL_SHORT_TREE_NO` | поле |
| `ИНСТР_ИДУ` | `TOOL_SHORT_GO` | поле |
| `ИНСТР_САМ_ТОПОР` | `TOOL_SHORT_SELF_AXE` | поле |
| `ИНСТР_СДЕЛАЛ` | `TOOL_SHORT_MADE` | поле |
| `ИНСТР_СПАСИБО` | `TOOL_SHORT_THANKS` | поле |
| `ИНСТР_ТОПОР_В_ЛЕСУ` | `TOOL_SHORT_AXE_IN_FOREST` | поле |
| `ИНСТР_Я` | `TOOL_SHORT_I` | поле |
| `ИНСТРУМЕНТ` | `TOOL` | поле |
| `инструментX` | `toolX` | метод |
| `инструментДля` | `toolFor` | метод |
| `инструменты` | `tool` | метод, поле |
| `ИНСТРУМЕНТЫ` | `TOOL` | поле |
| `ИНСТРУМЕНТЫ_НА_СТЕНДЕ` | `TOOL_ON_PREP_WALL` | поле |
| `ИНСТРУМЕНТЫ_САМ` | `TOOL_SELF` | поле |
| `искал` | `search` | поле |
| `искалВ` | `searchIn` | поле |
| `искалГде` | `searchWhere` | поле |
| `искалУВходаВ` | `searchEntranceIn` | поле |
| `ИСКАТЬ` | `SEARCH` | поле, константа |
| `искать` | `search` | метод |
| `ИСКАТЬ_ВИДНЫЙ` | `SEARCH_SAW` | поле |
| `ИСКАТЬ_ДО` | `SEARCH_TO` | поле |
| `ИСКАТЬ_ЗА_ТИК` | `SEARCH_BEHIND_TICK` | поле |
| `ИСКАТЬ_КАЖДЫЕ` | `SEARCH_EVERY` | поле |
| `ИСКАТЬ_СНОВА` | `SEARCH_AGAIN` | поле |
| `ИСКАТЬ_УЛИЦУ` | `SEARCH_STREET` | поле |
| `искатьЗаранее` | `searchBeforehand` | метод |
| `искатьНавес` | `searchCanopy` | метод |
| `искатьОброненное` | `searchDroppedItem` | метод |
| `искатьСнова` | `searchAgain` | поле |
| `искры` | `spark` | метод, поле |
| `ИСКРЫ_ЗАМКА` | `SPARK_LOCK` | поле |
| `испуг` | `fright` | метод |
| `ИСПУГ_БЛИЖЕ` | `FRIGHT_NEAREST` | поле |
| `ИСПУГ_ВВЕРХ` | `FRIGHT_UP` | поле |
| `ИСПУГ_ЗРАЧОК` | `FRIGHT_PUPIL` | поле |
| `ИСПУГ_НАКЛОН` | `FRIGHT_TILT` | поле |
| `ИСПУГ_НЕ_ЧАЩЕ` | `FRIGHT_NOT_OFTEN` | поле |
| `испугалсяВ` | `frightIn` | поле |
| `испугалсяЗаТебя` | `frightBehindYouDat` | поле |
| `испугалсяКого` | `frightWhomGen` | поле |
| `испугаться` | `fright` | метод |
| `испугИграет` | `frightPlays` | метод |
| `ИСПЫТ` | `TRIAL` | поле |
| `испытание` | `trial` | метод |
| `испытания` | `trial` | поле |
| `испытанияИХранилища` | `trialAndStores` | метод |
| `история` | `story` | метод, поле |
| `итог` | `result` | метод, поле |
| `итогМимо` | `resultPast` | метод |
| `итогЦель` | `resultGoals` | метод, поле |
| `итогЧей` | `resultWhose` | метод, поле |
| `ИЩЕТ` | `SEARCH` | поле |
| `ищет` | `search2` | метод, поле |
| `ИЩЕТ_ВЫХОД` | `SEARCH_EXIT` | поле |
| `ищетДорогу` | `searchRoad` | метод |
| `ищетС` | `searchWith` | поле |
| `ищетСебе` | `searchOneself` | метод |
| `к` | `toward` | метод, поле |
| `К_КРАЮ_РАЗ` | `TOWARD_EDGE_TIME_N` | поле |
| `К_КРОВАТИ` | `TOWARD_BED` | константа |
| `К_ЛУНКЕ` | `TOWARD_HOLE_PLANT` | поле |
| `К_ПРИМЕТНОМУ` | `TOWARD_LANDMARK` | поле |
| `К_СУНДУКУ` | `TOWARD_CHEST` | константа |
| `К_ТЕБЕ` | `TOWARD_YOU_DAT` | поле, константа |
| `К_ТЕБЕ_БЕГОМ` | `TOWARD_YOU_DAT_RUN` | поле |
| `К_ТЕБЕ_НЕЛЬЗЯ` | `TOWARD_YOU_DAT_CANNOT` | поле |
| `К_УКРЫТИЮ` | `TOWARD_SHELTERED` | поле |
| `кx` | `kx` | поле |
| `кy` | `ky` | поле |
| `кадавр` | `cadaver` | метод |
| `КАДАВР` | `CADAVER` | поле |
| `кадаврВЯме` | `cadaverInPit` | метод |
| `кадаврНаНего` | `cadaverOnPrepHim` | метод |
| `кадаврРядом` | `cadaverNearby` | метод |
| `кадр` | `frame` | метод |
| `кадрКлипа` | `frameClip` | метод |
| `кадрНазад` | `frameBack` | метод |
| `кадров` | `frame` | поле |
| `кадры` | `frame` | поле |
| `КАЖДЫЕ` | `EVERY` | поле |
| `как` | `how` | поле |
| `какая` | `which` | метод, поле |
| `какаяНужна` | `whichNeed` | метод |
| `какВИгре` | `howWiggle` | метод |
| `какДом` | `howHome` | метод |
| `какиеВещи` | `whichThing` | метод |
| `какНаБерегу` | `howOnPrepShore` | поле |
| `какого` | `which` | метод |
| `какое` | `which` | метод |
| `какой` | `which2` | метод |
| `какойУмеет` | `whichCan` | метод |
| `какСейчас` | `howNow` | поле |
| `какУстроено` | `howArranged` | метод |
| `какую` | `which` | метод, поле |
| `КАМЕННАЯ` | `STONE` | поле |
| `каменная` | `stone` | метод, поле |
| `каменные` | `stone` | метод |
| `каменный` | `stone` | поле |
| `камень` | `stone2` | метод |
| `КАМЕНЬ` | `STONE` | константа |
| `КАМЕНЬ_ДАЙ` | `STONE_GIVE` | поле, константа |
| `КАМЕНЬ_ИДУ` | `STONE_GO` | поле |
| `КАМЕНЬ_КИРКА_ТУТ` | `STONE_PICKAXE_THERE` | поле |
| `КАМЕНЬ_РЯДОМ` | `STONE_NEARBY` | поле |
| `КАМЕНЬ_САМ` | `STONE_SELF` | поле |
| `КАМЕНЬ_СДЕЛАЛ` | `STONE_MADE` | поле |
| `КАМЕНЬ_СПАСИБО` | `STONE_THANKS` | поле |
| `КАМЕНЬ_УБЕЖАЛ` | `STONE_BY_RUN` | поле |
| `каменьКакВИгре` | `stoneHowWiggle` | метод |
| `каменьНаПечку` | `stoneOnPrepFurnace` | метод |
| `каменьНаСтенде` | `stoneOnPrepWall` | поле |
| `КАМЕРА_ЧАСТИЦ` | `CAMERA_PARTICLE` | поле |
| `камней` | `stone` | поле |
| `КАМНЯ` | `STONE` | поле |
| `камня` | `stone2` | метод, поле |
| `камняБыло` | `stoneWas` | поле |
| `камняВСундуках` | `stoneIntoChest` | метод |
| `камняВыкопал` | `stoneDiggingOut` | поле |
| `камняНа` | `stoneOnPrep` | метод |
| `камняНадо` | `stoneMust` | поле |
| `камняНет` | `stoneNo` | метод |
| `камняНетДо` | `stoneNoTo` | поле |
| `камняНетРядом` | `stoneNoNearby` | метод |
| `камняНеХватало` | `stoneNotGrip` | метод |
| `камняПросил` | `stoneAsked` | метод, поле |
| `камняРядом` | `stoneNearby` | метод, поле |
| `камняРядомПусто` | `stoneNearbyEmpty` | метод |
| `камняРядомХватит` | `stoneNearbyGrip` | метод |
| `камняУНего` | `stoneByHim` | метод |
| `КАНАЛ_ПОВТОРА` | `CHANNEL_REPLAY` | поле |
| `кандидат` | `candidate` | поле |
| `КАНДИДАТОВ` | `CANDIDATE` | поле |
| `кандидаты` | `candidate` | поле |
| `каньон` | `canyon` | метод |
| `КАНЬОН` | `CANYON` | поле |
| `КАНЬОН_ГЛУБЖЕ` | `CANYON_DEEPER` | поле |
| `КАНЬОН_ЛАВА` | `CANYON_LAVA` | поле |
| `капалоГде` | `drippedWhere` | поле |
| `капать` | `dripped` | метод |
| `капель` | `dripped2` | метод, поле |
| `КАПЕЛЬ_НА_1` | `DRIPPED_ON_PREP_1` | поле |
| `КАПЕЛЬ_НА_15` | `DRIPPED_ON_PREP_15` | поле |
| `КАПЕЛЬНИК_БОРЯ` | `DRIPPED_BORYA` | поле |
| `КАПЕЛЬНИК_ЗОМБИ` | `DRIPPED_ZOMBIE` | поле |
| `КАПЕЛЬНИК_ТЫ` | `DRIPPED_YOU` | поле |
| `капли` | `dripped` | метод |
| `КАПЛИ_ДАЛЬ` | `DRIPPED_FAR` | поле |
| `КАПЛИ_ЛАВА` | `DRIPPED_LAVA` | поле |
| `каплиДо` | `drippedTo` | метод, поле |
| `капля` | `dripped3` | метод |
| `капнуть` | `dripped4` | поле |
| `карман` | `pocket` | метод, поле |
| `КАРМАН` | `POCKET` | константа |
| `карманНачала` | `pocketBegan` | поле |
| `КАРСТ` | `KARST` | поле |
| `карст` | `karst` | метод |
| `КАРСТ_БОРЯ` | `KARST_BORYA` | поле |
| `КАРСТ_СТАЛАКТИТЫ` | `KARST_STALACTITE` | поле |
| `КАРСТ_СТЕНА` | `KARST_WALL` | поле |
| `КАРСТ_СТЕНА_БОРЯ` | `KARST_WALL_BORYA` | поле |
| `КАРСТ_ТОННЕЛЬ` | `KARST_TUNNEL` | поле |
| `КАРСТ_ТОННЕЛЬ_БОРЯ` | `KARST_TUNNEL_BORYA` | поле |
| `карстНиша` | `karstNiche` | метод |
| `КАРТ_В` | `MAP_IN` | поле |
| `КАРТ_Ш` | `MAP_SH` | поле |
| `картинка` | `picture2` | метод, поле |
| `Картинка` | `picture` | метод, ещё и тип, см. выше |
| `КАРТИНКА_В` | `PICTURE_IN` | поле |
| `КАРТИНКА_Ш` | `PICTURE_SH` | поле |
| `картинкаЗначка` | `pictureIcon` | метод |
| `КАРТИНКИ` | `PICTURE` | поле |
| `картинки` | `picture3` | поле |
| `касаетсяПостройки` | `touchesBuilding` | метод |
| `касаний` | `touches` | поле |
| `кач` | `swingIdle` | поле |
| `качание` | `swingIdle` | метод |
| `кБрошеннойПослал` | `towardThrowSentOff` | поле |
| `кБрошеннойШёл` | `towardThrowWent` | поле |
| `кБрошенному` | `towardThrow` | метод |
| `квад` | `quad` | метод |
| `квадрат` | `quad` | метод |
| `квадУмножить` | `quadMultiply` | метод |
| `КВЕРХУ_ЖДАТЬ` | `UP_WAIT` | поле |
| `кВерхуС` | `towardTopWith` | поле |
| `кДвери` | `towardDoor` | метод |
| `кем` | `whom` | метод |
| `кинул` | `threw` | поле |
| `кинуть` | `threw2` | метод |
| `кинутьВ` | `threwIn` | поле |
| `КИРКА` | `PICKAXE` | поле, константа |
| `кирка` | `pickaxe` | метод, поле |
| `киркаВспышка` | `pickaxeFlared` | поле |
| `киркаПоказана` | `pickaxeShow` | метод |
| `киркаШахтыПоказана` | `pickaxeMineShow` | поле |
| `кирпич` | `brick` | метод |
| `кирпичей` | `brick2` | метод |
| `кисть` | `brush` | поле |
| `кКомнате` | `towardRoom` | поле |
| `кКомнатеТиков` | `towardRoomTick` | поле |
| `кКрафту` | `towardCraft` | метод |
| `кКраюОткуда` | `towardEdgeFromWhere` | поле |
| `кКраюСтоит` | `towardEdgeStands` | поле |
| `кКровати` | `towardBed` | метод |
| `клавиша` | `key` | метод, поле |
| `клавишаНажата` | `keyPressed` | метод |
| `клавишаОтпущена` | `keyRelease` | поле |
| `кладётСейчас` | `putsNow` | метод |
| `класс` | `category2` | метод |
| `Класс` | `category` | метод, ещё и тип, см. выше |
| `классСобытия` | `categoryEvent` | метод |
| `КЛАССЫ` | `CATEGORY` | поле |
| `кЛестнице` | `towardLadder` | метод |
| `клетка` | `cell` | метод, поле |
| `КЛЕТКА` | `CELL` | поле |
| `клеткаДляПроверки` | `cellForCheck` | метод |
| `клеткаОпоры` | `cellSupport` | метод |
| `клеткаУРуды` | `cellAtOre` | метод |
| `клетки` | `cell` | метод, поле |
| `КЛЕТОК` | `CELL2` | поле |
| `клеток` | `cell` | метод, поле |
| `КЛЕТОК_ОТСТАЛ` | `CELL_LAGGED` | поле |
| `клетокВМешке` | `cellInSack` | метод |
| `клиентКто` | `clientWho` | поле |
| `клип` | `clip` | поле |
| `клипДоиграть` | `clipPlayedOut` | поле |
| `клипЖдёт` | `clipWait` | поле |
| `клипКадр` | `clipFrame` | метод |
| `клипНавёл` | `clipPointed` | метод |
| `клипНазад` | `clipBack` | поле |
| `клипНазадT0` | `clipBackT0` | поле |
| `клипНазадОт` | `clipBackOffFrom` | поле |
| `клипНачало` | `clipBegan` | поле |
| `клипПрозр` | `clipOpacity` | поле |
| `клипСам` | `clipSelf` | метод |
| `клипСмесь` | `clipMix` | поле |
| `клипСмесьT0` | `clipMixT0` | поле |
| `клипСмесьНаведение` | `clipMixAim` | поле |
| `клипСмесьОт` | `clipMixOffFrom` | поле |
| `клипТочки` | `clipPoint` | поле |
| `клипУход` | `clipDeparture` | поле |
| `клипУходT0` | `clipDepartureT0` | поле |
| `клипУходОт` | `clipDepartureOffFrom` | поле |
| `клипУходПрозр` | `clipDepartureOpacity` | поле |
| `клипУшла` | `clipLeave` | метод |
| `кЛозе` | `towardVine` | метод |
| `кЛуне` | `towardMoon` | метод |
| `КЛЮЧ` | `KEY` | поле |
| `ключ` | `key` | метод, поле |
| `кМесту` | `towardPlace` | поле |
| `кнопка` | `button` | метод, поле |
| `КНОПКА` | `BUTTON` | поле |
| `КНОПКА_НАД` | `BUTTON_ABOVE` | поле |
| `КНОПКА_НЕЛЬЗЯ` | `BUTTON_CANNOT` | поле |
| `кнопки` | `button` | поле |
| `кНореПодошёл` | `towardBurrowAlongSteppedTo` | поле |
| `кНореШёл` | `towardBurrowWent` | поле |
| `КОВРЫ` | `CARPETS` | поле |
| `ковры` | `carpets` | поле |
| `когда` | `whenName` | метод, поле |
| `КОГДА` | `WHEN` | поле |
| `когдаБежит` | `whenRun` | метод |
| `когдаБыл` | `whenWas` | поле |
| `когдаОглянуться` | `whenLookedAround` | метод |
| `когдаПодойдёшь` | `whenYouWillCome` | метод |
| `когдаУшёл` | `whenLeave` | метод |
| `кого` | `whomGen` | метод, поле |
| `код` | `code` | метод, поле |
| `кодОкна` | `codeWindow` | метод |
| `КОЛ` | `STAKE` | поле |
| `колесо` | `wheel` | поле |
| `КОЛЕСОМ` | `WHEEL` | поле |
| `колода` | `deck` | метод, поле |
| `КОЛОКОЛЬЧИК` | `BELL` | поле |
| `колонка` | `column` | метод |
| `колонки` | `column2` | поле |
| `кольца` | `ringShape` | метод |
| `КОЛЬЦА` | `RING_SHAPE` | поле, константа |
| `кольцо` | `ringShape2` | метод, поле |
| `КОЛЬЦО` | `RING_SHAPE` | поле |
| `КОМНАТ` | `ROOM` | поле |
| `КОМНАТ_ДАЛЬ` | `ROOM_FAR` | поле |
| `КОМНАТА` | `ROOM` | поле |
| `комната` | `room` | метод, поле |
| `КОМНАТА_X` | `ROOM_X` | поле |
| `КОМНАТА_Z` | `ROOM_Z` | поле |
| `КОМНАТА_БОРЯ` | `ROOM_BORYA` | поле |
| `КОМНАТА_БОРЯ_У_РУДЫ` | `ROOM_BORYA_BY_ORE` | поле |
| `КОМНАТА_ПЛАН` | `ROOM_PLAN` | поле |
| `КОМНАТА_РУДА` | `ROOM_ORE` | поле |
| `КОМНАТА_СТЕНКА` | `ROOM_WALL` | поле |
| `КОМНАТА_ТЫ` | `ROOM_YOU` | поле |
| `КОМНАТА_ТЫ_У_РУДЫ` | `ROOM_YOU_BY_ORE` | поле |
| `комнатаВыбрана` | `roomChoice` | поле |
| `комнатаГде` | `roomWhere` | метод |
| `комнатаПоиск` | `roomSearching` | поле |
| `КОМНАТКА` | `ROOM` | поле |
| `комнату` | `room2` | метод |
| `комнаты` | `room2` | поле |
| `комнатыРядом` | `roomNearby` | метод |
| `кому` | `whomDat` | метод, поле |
| `КОНЕЦ` | `END` | поле |
| `конец` | `end` | метод |
| `конецВсплеска` | `endSplash` | поле |
| `конецЖдётС` | `endWaitWith` | поле |
| `конецИстории` | `endStory` | метод |
| `конецОткрытия` | `endOpens` | метод |
| `конецОтпирания` | `endUnlock` | метод |
| `контур` | `outline` | метод, поле |
| `кончил` | `ended` | метод, поле |
| `кончились` | `ended` | метод |
| `кончилось` | `ended` | поле |
| `кончился` | `ended` | метод |
| `кончить` | `ended` | метод |
| `кончитьДобычу` | `endedMines` | метод |
| `копает` | `dig` | метод |
| `КОПАЕТ` | `DIG` | константа |
| `копаетДелом` | `digDoes` | метод |
| `копаетДом` | `digHome` | метод |
| `копаетКРуде` | `digOreCrude` | поле |
| `копаетРядомСТобой` | `digNearbyWithYou` | метод |
| `копаетСейчас` | `digNow` | метод |
| `копаетТут` | `digThere` | метод |
| `КОПАЕШЬ_ЗА` | `DIG_BEHIND` | поле |
| `КОПАЕШЬ_ЛОМОК` | `DIG_BREAKS` | поле |
| `копалДеломВ` | `digDoesIn` | поле |
| `КОПАТЬ` | `DIG` | поле, константа |
| `копать` | `dig2` | метод, поле |
| `КОПАТЬ_ДОЛЬШЕ` | `DIG_LONG` | поле |
| `КОПАТЬ_КАМЕНЬ` | `DIG_STONE` | константа |
| `копатьЗаБлоками` | `digBehindBlock` | метод, поле |
| `копатьКамня` | `digStone` | метод, поле |
| `копатьНаМесте` | `digOnPrepPlace` | метод |
| `копатьСтупень` | `digTier` | метод |
| `КОПИИ` | `COPIES` | поле |
| `копилка` | `piggyBank` | метод, поле |
| `копия` | `copies` | метод |
| `копнул` | `dig` | поле |
| `копнуть` | `dig` | метод |
| `КОРИДОР` | `CORRIDOR` | поле |
| `коридор` | `corridor` | поле |
| `коридорГде` | `corridorWhere` | метод |
| `корм` | `fodder` | поле |
| `КОРМ_ВПЕРЁД` | `FODDER_AHEAD` | поле |
| `КОРМ_ДОБЫЧА` | `FODDER_MINES` | поле |
| `КОРМ_ЖДАТЬ` | `FODDER_WAIT` | поле |
| `КОРМ_ИЗ_СУНДУКА` | `FODDER_FROM_CHEST` | константа |
| `КОРМ_НАЗАД` | `FODDER_BACK` | поле |
| `кормБыл` | `fodderWas` | поле |
| `кормДля` | `fodderFor` | метод |
| `КОРМИТЬ` | `FODDER` | константа |
| `кормНачало` | `fodderBegan` | поле |
| `КОРОБКА` | `BOX` | поле, константа |
| `коробка` | `box` | метод, поле |
| `КОРОБКА_НЕ_БЛИЖЕ` | `BOX_NOT_NEAREST` | поле |
| `коробкаВидел` | `boxSaw` | метод, поле |
| `коробкаС` | `boxWith` | метод, поле |
| `корова` | `cow` | метод |
| `коровуВдали` | `cowInFar` | метод |
| `коровуВПруд` | `cowIntoPond` | метод |
| `коровуНаМели` | `cowOnPrepShoal` | метод |
| `коровуРядом` | `cowNearby` | метод |
| `коровы` | `cow2` | метод |
| `КОРОТКИЙ_ДАЛЬШЕ` | `SHORT_FAR` | поле |
| `КОРОТКИЙ_ОТ_ДОМА` | `SHORT_OFF_FROM_HOME` | поле |
| `короткийПервый` | `shortFirst` | метод |
| `КОРПУС` | `BODY` | поле |
| `КОС` | `SCYTHE` | поле |
| `КОСО` | `ASKEW` | поле |
| `косо` | `askew` | поле |
| `косоТиков` | `askewTick` | поле |
| `кости` | `bones` | поле |
| `КОСТИ` | `BONES` | поле |
| `костюм` | `costume` | поле |
| `костёр` | `campfire` | метод |
| `КОШАЧИЙ` | `FELINE` | поле |
| `кПримете` | `towardLandmark` | поле |
| `кПриметному` | `towardLandmark2` | метод |
| `крадётся` | `sneaks` | метод, поле |
| `край` | `edge` | метод, поле |
| `КРАЙ` | `EDGE` | поле, константа |
| `КРАЙ_ВБОК` | `EDGE_ASIDE` | поле |
| `КРАЙ_ВВЕРХ` | `EDGE_UP` | поле |
| `крайСказал` | `edgeWillSay` | поле |
| `КРАСНАЯ` | `RED` | поле, константа |
| `красная` | `red` | метод |
| `КРАСНАЯ_БОРЯ` | `RED_BORYA` | поле |
| `КРАСНАЯ_ГЛУБИННАЯ` | `RED_DEEPER` | поле |
| `кратко` | `brief` | метод |
| `КРАФТ` | `CRAFT` | константа |
| `крафт` | `craft` | метод |
| `КРАФТ_ПОПЫТОК` | `CRAFT_ATTEMPTS` | поле |
| `крафтИдёт` | `craftGo` | поле |
| `крафтНеВышел` | `craftNotLeftPlace` | метод |
| `крафтНеВышло` | `craftNotLeftPlace2` | поле |
| `крафтНеРаньше` | `craftNotEarly` | поле |
| `крепкий` | `strong` | метод |
| `КРЕПОСТЬ` | `STRONG` | поле |
| `крикнулОнТут` | `shoutedHeThere` | поле |
| `крикнулТут` | `shoutedThere` | поле |
| `КРИКНУТЬ_БЛИЖЕ` | `SHOUTED_NEAREST` | поле |
| `КРИКУН` | `SCREAMER` | поле |
| `КРИКУН_ВСТАТЬ` | `SCREAMER_GETTING_UP` | поле |
| `крикунНаМесте` | `screamerOnPrepPlace` | метод |
| `крикуны` | `screamer` | поле |
| `крипер` | `creeper` | метод |
| `КРИПЕР_БЛИЖЕ` | `CREEPER_NEAREST` | поле |
| `КРИПЕР_ДРАКИ` | `CREEPER_BRAWL` | поле |
| `КРИПЕР_ОПАСНО` | `CREEPER_DANGEROUS` | поле |
| `КРИПЕР_ОТБРОС` | `CREEPER_DISCARD` | поле |
| `КРИПЕР_РВАНУЛ` | `CREEPER_DASHED` | константа |
| `КРИПЕР_СМОТРИТ` | `CREEPER_LOOK` | поле |
| `КРИПЕР_У_ДОМА` | `CREEPER_BY_HOME` | поле |
| `криперКакУТебя` | `creeperHowTowardYou` | метод |
| `криперНаБегу` | `creeperOnPrepRun` | метод |
| `криперНаСтенде` | `creeperOnPrepWall` | поле |
| `криперРванул` | `creeperDashed` | поле |
| `кристалл` | `crystal` | метод, поле |
| `кристаллы` | `crystal2` | метод, поле |
| `КРИТ` | `CRIT` | поле, константа |
| `крит` | `crit` | поле |
| `кричалТутВ` | `shoutedThereIn` | поле |
| `кричатьИзНоры` | `shoutedFromBurrow` | метод |
| `КРИЧИТ_БЛИЖЕ` | `SHOUTED_NEAREST` | поле |
| `кроватейВДоме` | `bedInHome` | метод |
| `кровати` | `bed` | метод, поле |
| `КРОВАТИ` | `BED` | поле |
| `КРОВАТИ_НЕТ` | `BED_NO` | поле |
| `кроватиИгроков` | `bedPlayer` | метод |
| `кроватиТвои` | `bedYour` | метод |
| `кровать` | `bed` | метод, поле |
| `КРОВАТЬ` | `BED` | поле, константа |
| `КРОВАТЬ_ДАЛЕКО` | `BED_FAR` | поле |
| `КРОВАТЬ_ДАЛЬ` | `BED_FAR` | поле |
| `КРОВАТЬ_ЗАНЯЛ` | `BED_OCCUPIED` | поле |
| `КРОВАТЬ_НЕ_ПРОЙТИ` | `BED_NOT_PASSED` | поле |
| `КРОВАТЬ_РЯДОМ` | `BED_NEARBY` | поле |
| `КРОВАТЬ_СВЕЖАЯ` | `BED_FRESH` | поле |
| `КРОВАТЬ_СЛОМАЛИ` | `BED_BROKE` | поле |
| `КРОВАТЬ_СМЕНИЛАСЬ_В_ПУТИ` | `BED_SHIFT_N_IN_PATH` | поле |
| `КРОВАТЬ_УЖЕ_НЕ_МОЯ` | `BED_ALREADY_NOT_MY` | поле |
| `кроватьБори` | `bedBorya` | поле |
| `кроватьВШахте` | `bedInMine` | метод |
| `кроватьПослеСна` | `bedAfterSleep` | поле |
| `кромка` | `edgeTrim` | поле |
| `КРОНА` | `CROWN` | поле |
| `КРОШЕК` | `CRUMBS` | поле |
| `крошка` | `crumbs` | метод |
| `КРОШКА` | `CRUMBS` | поле |
| `крошки` | `crumbs2` | поле |
| `круг` | `circle` | метод |
| `КРУГ_ВЫХОД` | `CIRCLE_EXIT` | поле |
| `КРУГ_ДО` | `CIRCLE_TO` | поле |
| `кругБлижеТик` | `circleNearestTick` | поле |
| `круговБезТолку` | `circleWithoutSense` | поле |
| `кругом` | `circle` | поле |
| `кРуде` | `towardOre` | поле |
| `КРУЖКИ_МЕЖДУ` | `MUG_BETWEEN` | поле |
| `КРУЖКИ_МС` | `MUG_MS` | поле |
| `КРУЖКИ_ПОСЛЕ` | `MUG_AFTER` | поле |
| `КРУЖКИ_С` | `MUG_WITH` | поле |
| `кружок` | `mug` | метод |
| `кружокНаМесте` | `mugOnPrepPlace` | метод |
| `крыша` | `roof` | метод, поле |
| `КРЫША` | `ROOF` | константа |
| `КРЫША_ДАЛЬ` | `ROOF_FAR` | поле |
| `КРЫША_ДО` | `ROOF_TO` | поле |
| `КРЫШИ` | `ROOF` | поле |
| `крышка` | `lid` | поле |
| `крюк` | `hook` | поле |
| `КРЮК_Л` | `HOOK_L` | поле |
| `КРЮК_П` | `HOOK_P` | поле |
| `кСередине` | `towardMiddle` | метод |
| `кСолнцу` | `towardSun` | метод |
| `кСтупени` | `towardStep` | поле |
| `кСтупениВход` | `towardStepEntrance` | поле |
| `кСундуку` | `towardChest` | метод |
| `кТебе` | `towardYouDat` | метод, поле |
| `КТЕБЕ_ИСКАТЬ` | `TOWARD_YOU_SEARCH` | поле |
| `КТЕБЕ_МАКС` | `TOWARD_YOU_MAX` | поле |
| `кТебеВерх` | `towardYouDatTop` | поле |
| `кТебеИлиСундук` | `towardYouDatOrChest` | метод |
| `кТебеНельзяДо` | `towardYouDatCannotTo` | поле |
| `кТебеНетДороги` | `towardYouDatNoRoad` | метод |
| `кТебеНиз` | `towardYouDatLower` | поле |
| `кТебеОтЗомби` | `towardYouDatOffFromZombie` | метод |
| `кто` | `who` | метод, поле |
| `ктоВней` | `whoHer` | метод |
| `ктоЗабрал` | `whoTookAway` | метод |
| `ктоНибудь` | `whoSome` | метод |
| `ктоРядом` | `whoNearby` | метод |
| `ктоСломал` | `whoBroke` | метод |
| `ктоУПечки` | `whoFurnace` | метод |
| `ктоЭто` | `whoThis` | метод |
| `куб` | `cube` | поле |
| `кубик` | `cube` | метод, поле |
| `кубикСтенда` | `cubeWall` | поле |
| `куда` | `whereTo` | метод, поле |
| `кудаБежать` | `whereToRun` | метод |
| `кудаВместо` | `whereToInPlace` | метод |
| `кудаВыйти` | `whereToExit` | метод |
| `кудаДома` | `whereToHome` | метод |
| `кудаИдти` | `whereToGo` | поле |
| `кудаЛечь` | `whereToLieDown` | метод |
| `кудаНести` | `whereToCarry` | метод |
| `куданибудь` | `whereTo` | метод |
| `кудаОбидчик` | `whereToHurt` | метод |
| `кудаОглядывается` | `whereToLookedAround` | метод |
| `кудаСмотрит` | `whereToLook` | метод |
| `кудаСмотришь` | `whereToLook` | метод |
| `кукла` | `doll` | метод, поле |
| `куклаЧья` | `dollWhose` | поле |
| `КУКЛЕ_ЗАПАС` | `DOLL_STOCK` | поле |
| `куклы` | `doll` | поле |
| `КУЛАК` | `FIST` | поле |
| `КУЛДАУН_ТИКОВ` | `COOLDOWN_TICK` | поле |
| `культура` | `culture` | метод |
| `КУРИНОЕ` | `CHICKEN` | поле |
| `КУРИЦА_ШАНС` | `CHICKEN_CHANCE_N` | поле |
| `куски` | `piece2` | метод, поле |
| `КУСКОВ` | `PIECE` | поле |
| `КУСКОВ_НА_ПРЕДЕЛ` | `PIECE_ON_PREP_BOUND` | поле |
| `Кусок` | `piece` | метод, ещё и тип, см. выше |
| `кусок` | `piece3` | метод, поле |
| `кусокСДержи` | `pieceWithHold` | метод |
| `кусочек` | `piece` | метод |
| `КУСОЧЕК_ЖДЁТ` | `PIECE_WAIT` | поле |
| `КУСОЧЕК_НЕ_ЧАЩЕ` | `PIECE_NOT_OFTEN` | поле |
| `кусочекВ` | `pieceIn` | поле |
| `кусочекДали` | `pieceFar` | метод, поле |
| `кусочекЖдёт` | `pieceWait` | метод |
| `кусочекОт` | `pieceOffFrom` | поле |
| `кЦели` | `towardGoals` | метод |
| `кЦелиЗаказ` | `towardGoalsOrder` | поле |
| `кЦелиС` | `towardGoalsWith` | поле |
| `кЦелиУгол` | `towardGoalsCorner` | метод |
| `лава` | `lava` | метод |
| `ЛАВА_X` | `LAVA_X` | поле |
| `ЛАВА_Z` | `LAVA_Z` | поле |
| `ЛАВА_БЛИЖЕ` | `LAVA_NEAREST` | поле |
| `ЛАВА_ВОКРУГ` | `LAVA_AROUND` | поле |
| `ЛАВА_ЖИЛА` | `LAVA_ORE_VEIN` | поле |
| `ЛАВА_ЗА` | `LAVA_BEHIND` | константа |
| `ЛАВА_ПОД` | `LAVA_UNDER` | поле |
| `ЛАВА_РАЗ_В` | `LAVA_TIME_N_IN` | поле |
| `ЛАВА_СЛЫШНО` | `LAVA_LISTEN` | поле |
| `ЛАВА_ТЫ` | `LAVA_YOU` | поле |
| `ЛАВА_ТЫ_БЛИЖЕ` | `LAVA_YOU_NEAREST` | поле |
| `ЛАВА_У` | `LAVA_BY` | константа |
| `ЛАВА_УГОЛЬ` | `LAVA_COAL` | поле |
| `ЛАВА_ЯМКА` | `LAVA_PIT` | поле |
| `лаваВ` | `lavaIn` | поле |
| `лаваВнизу` | `lavaDown` | метод |
| `лаваВплотную` | `lavaClose` | метод |
| `лаваЗаКамнем` | `lavaBehindStone` | метод |
| `лаваЗаСтеной` | `lavaBehindWall` | метод |
| `лаваМетки` | `lavaMark` | метод |
| `лаваНаЛуче` | `lavaOnPrepRay` | метод |
| `лаваПод` | `lavaUnder` | метод |
| `лаваПоказ` | `lavaShow` | метод |
| `лаваТебеВидна` | `lavaYouDatSaw` | метод |
| `лаваУ` | `lavaBy` | метод |
| `лаз` | `passage` | метод, поле |
| `лазалка` | `climber` | метод |
| `лазаНет` | `passageNo` | поле |
| `лазЗаново` | `passageAnew` | метод |
| `лазКопает` | `passageDig` | поле |
| `лазНеРаньше` | `passageNotEarly` | поле |
| `лазом` | `passage2` | метод |
| `лазПоиск` | `passageSearching` | поле |
| `лазСбоев` | `passageFailures` | поле |
| `ЛАЗУРИТ` | `LAPIS` | поле, константа |
| `ЛАЗУРИТ_БОРЯ` | `LAPIS_BORYA` | поле |
| `ЛАЗУРИТ_ТЫ` | `LAPIS_YOU` | поле |
| `ЛАПКА` | `PAW` | поле |
| `лежалоПриВопросе` | `lyingAtQuestion` | поле |
| `лежит` | `lying` | метод, поле |
| `ЛЕЖИТ` | `LYING` | константа |
| `лезут` | `climb` | метод |
| `ЛЕС` | `FOREST` | поле |
| `лес` | `forest` | метод |
| `лесенка` | `ladder` | метод, поле |
| `лесенкаГлубже` | `ladderDeeper` | метод, поле |
| `лесенкаДома` | `ladderHome` | метод |
| `лесенкаКуда` | `ladderWhereTo` | метод, поле |
| `лесенкаРядом` | `ladderNearby` | метод |
| `лесПоКарте` | `forestAlongMap` | метод |
| `ЛЕТ_X` | `YEARS_X` | поле |
| `ЛЕТ_Z` | `YEARS_Z` | поле |
| `летает` | `flies` | метод |
| `летит` | `flies` | метод |
| `ЛЕТИТ` | `FLIES` | константа |
| `летятВБорю` | `fliesBorya` | поле |
| `ЛЕЧИТСЯ_КАЖДЫЕ` | `HEALS_EVERY` | поле |
| `ЛЕЧИТСЯ_ПОСЛЕ` | `HEALS_AFTER` | поле |
| `лечиться` | `heals` | метод |
| `ЛЕЧЬ` | `LIE_DOWN` | поле |
| `лечь` | `lieDown` | метод, поле |
| `ЛЕЧЬ_ДОЛЬШЕ` | `LIE_DOWN_LONG` | поле |
| `ЛЕЧЬ_ПО_ВЫСОТЕ` | `LIE_DOWN_ALONG_HEIGHT` | поле |
| `лечьКуда` | `lieDownWhereTo` | метод |
| `лимитЗаРаз` | `limitBehindTimeN` | метод |
| `лимитПар` | `limitSteam` | метод |
| `линия` | `line` | метод, поле |
| `линияРельсов` | `lineRails` | метод |
| `лист` | `leaf` | метод |
| `ЛИСТ_X` | `LEAF_X` | поле |
| `ЛИСТ_БОРЯ` | `LEAF_BORYA` | поле |
| `ЛИСТ_ДО_Z` | `LEAF_TO_Z` | поле |
| `ЛИСТ_ОТ_Z` | `LEAF_OFF_FROM_Z` | поле |
| `ЛИСТ_ТЫ` | `LEAF_YOU` | поле |
| `ЛИСТВА` | `LEAF` | константа |
| `листваВисит` | `leafHang` | метод |
| `листваРядом` | `leafNearby` | метод |
| `ЛИСТВЫ_МИН` | `LEAF_MIN` | поле |
| `ЛИЦО` | `FACE_SKIN` | поле |
| `лицо` | `faceSkin` | метод, поле |
| `ЛИЦО_СЕКУНД` | `FACE_SKIN_SECONDS` | поле |
| `лицоВедёт` | `faceSkinLead` | поле |
| `лицоДо` | `faceSkinTo` | поле |
| `лицоЖдёт` | `faceSkinWait` | поле |
| `лицоЖдётДо` | `faceSkinWaitTo` | поле |
| `лицоКуска` | `faceSkinPiece` | метод |
| `лицом` | `faceSkin` | метод |
| `ЛИЦОМ_ХОД` | `FACE_SKIN_MOVE` | поле |
| `лицомВбок` | `faceSkinAside` | метод |
| `лицомК` | `faceSkinToward` | метод |
| `лицомКВыходу` | `faceSkinTowardExit` | метод |
| `лицоНаВсю` | `faceSkinOnPrepAll` | метод |
| `лицоПоКуску` | `faceSkinAlongPiece` | метод |
| `лицоРеплики` | `faceSkinLineSpoken` | метод |
| `лицоСейчас` | `faceSkinNow` | поле |
| `ЛИШНЕЕ` | `EXCESS` | поле, константа |
| `лишнее` | `excess` | метод |
| `лишнееДерево` | `excessTree` | метод |
| `лишнийКамень` | `excessStone` | метод |
| `ЛЛМ` | `LLM` | поле |
| `лоза` | `vine` | метод, поле |
| `ЛОЗА_ДАЛЬ` | `VINE_FAR` | поле |
| `ломает` | `breaks` | метод |
| `ЛОМАЕТ` | `BREAKS` | константа |
| `ломается` | `breaks` | метод |
| `ЛОМАЕТСЯ` | `BREAKS` | константа |
| `ломал` | `breaks` | поле |
| `ЛОМАТЬ` | `BREAKS` | поле |
| `ломать` | `breaks2` | метод |
| `ломаются` | `breaks` | поле |
| `ломка` | `breaks` | метод |
| `ЛОМКА_МС` | `BREAKS_MS` | поле |
| `ЛОПАТА` | `SHOVEL` | поле, константа |
| `ЛОПАТА_НЕ_УМЕЮ` | `SHOVEL_NOT_CAN` | поле |
| `лопатаНеПоСилам` | `shovelNotAlongStrength` | метод |
| `луг` | `meadow` | метод |
| `ЛУЖА` | `PUDDLE` | поле |
| `ЛУК` | `BOW` | поле |
| `ЛУК_БЛИЖЕ` | `BOW_NEAREST` | поле |
| `ЛУК_ВПЕРЁД` | `BOW_AHEAD` | поле |
| `ЛУК_ДАЛЬШЕ` | `BOW_FAR` | поле |
| `ЛУК_НАТЯГ` | `BOW_DRAWSTRING` | поле |
| `ЛУК_НИЖЕ_ГЛАЗ` | `BOW_LOWER_EYE` | поле |
| `ЛУК_ПАУЗА` | `BOW_PAUSE` | поле |
| `ЛУК_РАЗБРОС` | `BOW_SCATTER` | поле |
| `ЛУК_УРОН` | `BOW_DAMAGE` | поле |
| `лукВзялВ` | `bowTakeIn` | поле |
| `лукИСтрелы` | `bowAndArrows` | метод |
| `лукНаСтенде` | `bowOnPrepWall` | поле |
| `луком` | `bow` | метод |
| `лукТолькоВзял` | `bowOnlyTake` | метод |
| `ЛУНА` | `MOON` | поле |
| `лунаВидна` | `moonSaw` | метод |
| `лунка` | `seedHole` | метод |
| `лут` | `loot` | поле |
| `лутВдали` | `lootInFar` | метод |
| `лутВокруг` | `lootAround` | метод |
| `луч` | `ray` | метод |
| `лучшая` | `best` | метод |
| `ЛУЧШЕ_В_ДЕЛЕ` | `BEST_IN_DOES` | константа |
| `ЛУЧШЕ_ЗАПАСНОГО` | `BEST_STOCK` | константа |
| `лучшеДляДобычи` | `bestForMines` | метод |
| `лучшее` | `best` | поле |
| `лучшееВ` | `bestIn` | метод |
| `лучшеСЧарами` | `bestEnchant` | метод |
| `лучший` | `best` | метод |
| `лучшийДля` | `bestFor` | метод |
| `лучшийЛук` | `bestBow` | метод |
| `лучшийМеч` | `bestSword` | метод |
| `льёт` | `pours` | метод, поле |
| `любаяРядом` | `anyNearby` | метод |
| `ЛЮБОЕ` | `ANY` | поле |
| `ЛЮК` | `HATCH` | константа |
| `лёг` | `layDown` | поле |
| `ЛЁГ_С_ТОБОЙ` | `LAY_DOWN_WITH_BY_YOU` | поле |
| `лёгВ` | `layDownIn` | поле |
| `лёгВПути` | `layDownOnTheWayThere` | поле |
| `лёгДнём` | `layDownDay` | поле |
| `лёгСТобой` | `layDownWithYou` | поле |
| `лёгСухим` | `layDownDry` | поле |
| `лёжа` | `lying2` | метод, поле |
| `ЛЁЖА_ВБОК` | `LYING_ASIDE` | поле |
| `ЛЁЖА_ДЛИНА` | `LYING_LENGTH` | поле |
| `ЛЁЖА_УШИ` | `LYING_EARS` | поле |
| `лёжаТело` | `lyingBody` | метод |
| `макс` | `max` | метод |
| `МАКС` | `MAX` | поле |
| `МАКС_ОЧКОВ` | `MAX_POINTS` | поле |
| `МАКСИМУМ` | `MAX` | поле |
| `МАЛЕНЬКАЯ` | `SMALL` | поле |
| `МАЛО` | `FEW` | поле |
| `МАЛЫЙ` | `SMALL` | поле |
| `МАРШРУТ_ВПЕРЁД` | `ROUTE_AHEAD` | поле |
| `маршрутГлубже` | `routeDeeper` | метод |
| `маска` | `mask` | метод, поле |
| `маска32` | `mask32` | метод |
| `маски` | `mask` | поле |
| `мастерит` | `master` | метод |
| `мастерская` | `workshop` | поле |
| `масштаб` | `scale` | метод |
| `материал` | `material` | метод |
| `МАТЕРИАЛ` | `MATERIAL` | поле |
| `материалом` | `material2` | метод |
| `МАТЕРИАЛЫ` | `MATERIAL` | поле |
| `мебель` | `furniture` | метод |
| `медальонБоя` | `locketFear` | метод |
| `медл` | `slow` | поле |
| `медленный` | `slow` | метод |
| `МЕЖДУ` | `BETWEEN` | поле |
| `между` | `between` | метод, поле |
| `МЕЖДУ_ВЗЯТЫМ` | `BETWEEN_TAKE` | поле |
| `МЕЖДУ_ЗАМКАМИ` | `BETWEEN_LOCK` | поле |
| `МЕЖДУ_ФРАЗАМИ` | `BETWEEN_PHRASE` | поле |
| `мелкий` | `small` | метод |
| `МЕЛКО_ГАЗ` | `SMALL_GAS` | поле |
| `мелочи` | `trifles` | поле |
| `мелочь` | `trifles2` | метод |
| `мест` | `place` | метод, поле |
| `МЕСТ` | `PLACE` | поле |
| `МЕСТ_ДО` | `PLACE_TO` | поле |
| `МЕСТ_ИСКАТЬ` | `PLACE_SEARCH` | поле |
| `МЕСТА` | `PLACE` | поле |
| `места` | `place2` | метод, поле |
| `местаДома` | `placeHome` | метод |
| `местаПохода` | `placeTrip` | поле |
| `местаУЛавы` | `placeLava` | поле |
| `местаФонарей` | `placeLantern` | метод |
| `место` | `place3` | метод, поле |
| `Место` | `place` | метод, ещё и тип, см. выше |
| `МЕСТО` | `PLACE` | константа |
| `МЕСТО_ДОШЁЛ` | `PLACE_STEPPED_TO` | поле |
| `МЕСТО_ОТЪЕХАЛО` | `PLACE_DROVE_OFF` | поле |
| `МЕСТО_РЯДОМ` | `PLACE_NEARBY` | поле |
| `местоX` | `placeX` | поле |
| `местоY` | `placeY` | поле |
| `местоВ` | `placeIn` | поле |
| `местоДля` | `placeFor` | поле |
| `местоДляСтолба` | `placeForPillar` | метод |
| `местоЕсть` | `placeExists` | метод |
| `местоРядом` | `placeNearby` | метод |
| `местоУЛавы` | `placeLava2` | метод |
| `МЕТКА` | `MARK` | поле |
| `метка` | `mark` | метод, поле |
| `меткаВспомнить` | `markRecall` | метод |
| `меткаЭнергии` | `markEnergy` | метод |
| `метки` | `mark2` | метод, поле |
| `МЕЧ` | `SWORD` | поле, константа |
| `меч` | `sword` | метод, поле |
| `МЕЧ_И_КИРКА` | `SWORD_AND_PICKAXE` | поле |
| `мечДляДраки` | `swordForBrawl` | метод |
| `мечДраки` | `swordBrawl` | поле |
| `мечКадр` | `swordFrame` | метод |
| `мечКлипом` | `swordClip` | метод |
| `мешает` | `bothers` | метод |
| `МЕШОК` | `SACK` | поле |
| `мешок` | `sack` | метод, поле |
| `мешокПолон` | `sackFull` | поле |
| `мзр` | `mzr` | поле |
| `миг` | `moment` | метод |
| `МИМО` | `PAST` | поле |
| `мимо` | `past` | метод, поле |
| `МИМО_МЕТОДЫ` | `PAST_METHODS` | поле |
| `МИМО_РЯДОМ` | `PAST_NEARBY` | поле |
| `мимоВорча` | `pastGrumbling` | метод, поле |
| `мимоПоставил` | `pastSetDown` | метод, поле |
| `мимоСнял` | `pastTookOff` | метод, поле |
| `мимоТебя` | `pastYouDat` | поле |
| `мимоХода` | `pastMove` | метод |
| `мимоходом` | `past` | метод |
| `мин` | `min` | метод |
| `МИН` | `MIN` | поле |
| `минусСтрела` | `minusArrow` | метод |
| `МИНУТА` | `MINUTE` | поле |
| `МИНУТА_БЛИЖЕ` | `MINUTE_NEAREST` | поле |
| `минутаДаль` | `minuteFar` | поле |
| `мир` | `world` | метод, поле |
| `МИР` | `WORLD` | поле |
| `МИР_УХОДА` | `WORLD_LEAVE` | поле |
| `МИР_УХОДА_ИМЯ` | `WORLD_LEAVE_NAME` | поле |
| `мирГроза` | `worldStorm` | метод |
| `МНОГО` | `MANY` | поле |
| `МНОГО_БЛИЖЕ` | `MANY_NEAREST` | поле |
| `МНОГО_ЗЛЫХ` | `MANY_ANGRY` | поле |
| `МНОГО_РАЗ_В` | `MANY_TIME_N_IN` | поле |
| `многоВ` | `manyIn` | поле |
| `многоЗлых` | `manyAngry` | метод |
| `многоЗомби` | `manyZombie` | метод |
| `мнётся` | `crumples` | метод |
| `мнётсяС` | `crumplesWith` | поле |
| `моб` | `mob` | метод, поле |
| `можно` | `may` | метод, поле |
| `МОЖНО` | `MAY` | поле, константа |
| `можноВверх` | `mayUp` | метод |
| `можноВДраку` | `mayInBrawl` | метод |
| `можноВыкопать` | `mayDiggingOut` | метод |
| `можноДостать` | `mayTookOut` | метод |
| `можноИдти` | `mayGo` | метод |
| `можноИзРук` | `mayFromHand` | метод |
| `можноКопать` | `mayDig` | метод |
| `можноКусочек` | `mayPiece` | метод |
| `можноНазвать` | `mayNamed` | метод |
| `можноОтвлечься` | `mayDistract` | метод |
| `можноОткрыть` | `mayOpens` | метод |
| `можноОхотиться` | `mayHunt` | метод |
| `можноПеренести` | `mayAgainCarry` | метод |
| `можноПодСобой` | `mayUnderSelf` | метод |
| `можноПоставить` | `maySetDown` | метод |
| `можноПросить` | `mayAsked` | метод |
| `можноПрыгнуть` | `mayJump` | метод |
| `можноРаботать` | `mayWork` | метод |
| `можноРядом` | `mayNearby` | метод |
| `можноСамому` | `maySelf` | метод |
| `можноСлать` | `maySend` | метод |
| `можноСломать` | `mayWithBreaks` | метод |
| `можноСпать` | `maySleep` | метод |
| `можноСтоять` | `mayStands` | метод |
| `можноТвоё` | `mayYour` | поле |
| `можноТуда` | `mayThereTo` | метод |
| `можноТут` | `mayThere` | метод |
| `можноТутГде` | `mayThereWhere` | метод |
| `можноУВхода` | `mayEntrance` | метод |
| `мои` | `my` | метод, поле |
| `мойУрон` | `myDamage` | поле |
| `мокВЭтотДождь` | `wetIntoThisRain` | поле |
| `мокнет` | `wet` | поле |
| `мокнетБезСил` | `wetWithoutStrength` | поле |
| `МОКНУ` | `WET` | поле |
| `мокну` | `wet` | метод |
| `МОКНУ_БЕЗ_СИЛ` | `WET_WITHOUT_STRENGTH` | поле |
| `мокнуть` | `wet` | метод |
| `МОКРОТА` | `WET` | поле |
| `мокрота` | `wet2` | поле |
| `мокроТиков` | `wetTick` | поле |
| `мокрый` | `wet3` | метод |
| `мокрыйБезСознания` | `wetWithoutConsciousness` | метод |
| `молнии` | `lightning` | поле |
| `МОЛНИЮ_СЛЫШНО` | `LIGHTNING_LISTEN` | поле |
| `МОЛНИЯ` | `LIGHTNING` | поле |
| `молния` | `lightning` | метод |
| `МОЛНИЯ_ДАЛЬШЕ_НЕТ` | `LIGHTNING_FAR_NO` | поле |
| `МОЛНИЯ_ЗАДЕРЖКА` | `LIGHTNING_DELAY` | поле |
| `молча` | `silent` | метод |
| `МОЛЧА` | `SILENT` | константа |
| `молчание` | `silent` | метод |
| `МОЛЧАТЬ` | `SILENT` | поле |
| `МОЛЧАТЬ_ДОЖДЬ` | `SILENT_RAIN` | поле |
| `МОЛЧАТЬ_ДОЖДЬ_КОНЧИЛСЯ` | `SILENT_RAIN_ENDED` | поле |
| `МОЛЧАТЬ_ДОЖДЬ_НАЧАЛСЯ` | `SILENT_RAIN_BEGAN` | поле |
| `МОЛЧАТЬ_НА_ВЗГЛЯД` | `SILENT_ON_PREP_GAZE` | поле |
| `МОЛЧАТЬ_НОЧЬ` | `SILENT_NIGHTS` | поле |
| `МОЛЧАТЬ_СНЕГ` | `SILENT_SNOW` | поле |
| `МОЛЧАТЬ_СО_СТРАХУ` | `SILENT_WITH_FEAR_N` | поле |
| `МОЛЧАТЬ_У_ВОДЫ` | `SILENT_BY_WATER` | поле |
| `МОЛЧИТ` | `SILENT` | поле |
| `молчит` | `silent` | метод, поле |
| `молчитБезТебя` | `silentWithoutYouDat` | метод |
| `молчитДляПроверки` | `silentForCheck` | метод |
| `моментУдара` | `momentHit` | метод |
| `монстрУКровати` | `monsterByBed` | метод |
| `МОНСТРЫ_ВБОК` | `MONSTER_ASIDE` | поле |
| `МОНСТРЫ_ВЫСОТА` | `MONSTER_HEIGHT` | поле |
| `моргание` | `blink` | метод, поле |
| `морганийОтВзгляда` | `blinkOffFromGaze` | поле |
| `МОРГАТЬ_ОТ` | `BLINK_OFF_FROM` | поле |
| `моргНачало` | `blinkBegan` | поле |
| `моргнуть` | `blink2` | метод, поле |
| `МОРГНУТЬ` | `BLINK` | поле |
| `моргнутьСейчас` | `blinkNow` | метод |
| `моргС` | `blinkWith` | поле |
| `МОРДА_ГЛАЗА` | `MUZZLE_EYE` | поле |
| `МОРДА_ЖДЁТ` | `MUZZLE_WAIT` | поле |
| `МОРДА_СКОРОСТЬ` | `MUZZLE_SPEED` | поле |
| `МОРДА_ХОД` | `MUZZLE_MOVE` | поле |
| `мордаБыло` | `muzzleWas` | поле |
| `мордочка` | `muzzle` | метод, поле |
| `мордочки` | `muzzle2` | поле |
| `МОРКОВЬ` | `CARROT` | поле |
| `мост` | `bridge` | поле |
| `МОСТ_МАКС` | `BRIDGE_MAX` | поле |
| `мостик` | `bridge` | метод, поле |
| `МОСТИК` | `BRIDGE` | поле |
| `МОТЫГА` | `HOE` | поле, константа |
| `МОТЫГА_АЛМАЗ` | `HOE_DIAMOND` | поле |
| `МОТЫГА_ДЕРЕВО` | `HOE_TREE` | поле |
| `МОТЫГА_ЖЕЛЕЗО` | `HOE_IRON` | поле |
| `МОТЫГА_ИЗ_СУНДУКА` | `HOE_FROM_CHEST` | константа |
| `МОТЫГА_КАМЕНЬ` | `HOE_STONE` | поле |
| `МОТЫГА_МАСТЕР` | `HOE_MASTER` | поле |
| `мох` | `moss` | поле |
| `моя` | `my` | метод |
| `МОЯ` | `MY` | поле |
| `мояЖила` | `myOreVein` | метод |
| `моёВПечке` | `myInFurnace` | метод |
| `мур` | `purr` | метод |
| `мурНачало` | `purrBegan` | поле |
| `МУРЧАНИЕ` | `PURR` | поле |
| `МУРЧАТЬ` | `PURR` | поле |
| `МУРЧИТ` | `PURR` | поле |
| `мурчит` | `purr` | метод |
| `МУРЧИТ_СЛОВО` | `PURR_WORD` | поле |
| `мусор` | `trash` | метод |
| `МУСОР` | `TRASH` | константа |
| `мусорный` | `trash` | метод |
| `мусорРядом` | `trashNearby` | метод |
| `МУТНЕЕТ_МС` | `GROWS_DIM_MS` | поле |
| `МЧ` | `MCH` | поле |
| `МЫСЛЬ` | `THOUGHT` | поле |
| `МЫСЛЬ_ВДАЛЬ` | `THOUGHT_IN_FAR` | поле |
| `МЫСЛЬ_МОЛЧАТЬ` | `THOUGHT_SILENT` | поле |
| `МЫСЛЬ_ТЫ_БЛИЖЕ` | `THOUGHT_YOU_NEAREST` | поле |
| `мысльНеРаньше` | `thoughtNotEarly` | поле |
| `мышь` | `mouse` | метод |
| `МЫШЬ_ВБОК` | `MOUSE_ASIDE` | поле |
| `МЫШЬ_ВВЕРХ` | `MOUSE_UP` | поле |
| `мышьX` | `mouseX` | поле |
| `мышьY` | `mouseY` | поле |
| `МЯГКОЕ` | `SOFT` | константа |
| `мягкое` | `soft` | метод |
| `МЯЛСЯ` | `CRUMPLES` | поле |
| `МЯСО_БРОСИТЬ` | `MEAT_THROW` | поле |
| `мяться` | `crumples2` | метод |
| `мяу` | `meow` | метод |
| `мёртвая` | `dead` | поле |
| `н` | `n` | поле |
| `на` | `onPrep` | метод, поле |
| `НА_БЕГУ_В` | `ON_PREP_RUN_IN` | поле |
| `НА_БЕГУ_НЕ_ЧАЩЕ` | `ON_PREP_RUN_NOT_OFTEN` | поле |
| `НА_БЕГУ_ТОЛЬКО_РЯДОМ` | `ON_PREP_RUN_ONLY_NEARBY` | поле |
| `НА_БЛОК` | `ON_PREP_BLOCK` | поле |
| `НА_БОРЮ` | `ON_PREP_BORYA` | поле |
| `НА_ВЕРХУ` | `ON_PREP_TOP` | поле |
| `НА_ВЕЩИ` | `ON_PREP_THING` | поле |
| `НА_ГЛАЗАХ` | `ON_PREP_EYE` | поле |
| `НА_КЛЕТКЕ` | `ON_PREP_CELL` | поле |
| `НА_МЕСТЕ` | `ON_PREP_PLACE` | поле |
| `НА_НЕБО_ДО` | `ON_PREP_SKY_TO` | поле |
| `НА_НЕБО_ОТ` | `ON_PREP_SKY_OFF_FROM` | поле |
| `НА_НЁМ` | `ON_PREP_HIM_LOC` | константа |
| `НА_РЕЛЬСЫ` | `ON_PREP_RAILS` | поле |
| `НА_СТЕНДЕ` | `ON_PREP_WALL` | поле |
| `НА_СТОЛБЕ` | `ON_PREP_PILLAR` | поле, константа |
| `НА_СТОН` | `ON_PREP_MOAN` | поле |
| `НА_ТЕБЕ` | `ON_PREP_YOU_DAT` | поле |
| `НА_ТЕБЕ_НЕ_ИЗ_ТАБЛИЦЫ` | `ON_PREP_YOU_DAT_NOT_FROM_TABLE` | поле |
| `НА_ТЕБЯ` | `ON_PREP_YOU_DAT` | поле |
| `НА_ТЕБЯ_НЕ_ПОЗЖЕ` | `ON_PREP_YOU_DAT_NOT_LATER` | поле |
| `НА_ХОДУ` | `ON_PREP_MOVE` | поле, константа |
| `НА_ХОДУ_ЖДЁТ` | `ON_PREP_MOVE_WAIT` | поле |
| `наБегу` | `onPrepRun` | метод |
| `наБегуМожно` | `onPrepRunMay` | метод |
| `наБерегу` | `onPrepShore` | метод |
| `наблюдатель` | `observer` | поле |
| `НАБОР` | `SET` | константа |
| `НАБОР_ДОСОК` | `SET_PLANK` | поле |
| `НАБОР_ПАЛОК` | `SET_STICK` | поле |
| `наБоре` | `onPrepBorya` | метод |
| `наборНужен` | `setNeed` | метод |
| `наборПолон` | `setFull` | метод |
| `наборСДосками` | `setWithPlanks` | метод |
| `наборСкота` | `setLivestock` | метод |
| `наБорю` | `onPrepBorya2` | метод |
| `набрал` | `gathered` | метод |
| `набрано` | `gathered` | поле |
| `нав` | `nav` | поле |
| `наведение` | `aim` | поле |
| `наверх` | `up` | метод |
| `НАВЕРХ` | `UP` | константа |
| `НАВЕРХ_ЖДАТЬ` | `UP_WAIT` | поле |
| `НАВЕРХ_СНОВА` | `UP_AGAIN` | поле |
| `наверхБезКирки` | `upWithoutPickaxe` | метод |
| `наверхЖдуС` | `upWaitWith` | поле |
| `наверхЗаказ` | `upOrder` | поле |
| `наверхКЦели` | `upTowardGoal` | поле |
| `наверхНеДо` | `upNotTo` | поле |
| `наверхПотом` | `upThen` | поле |
| `наверхПоход` | `upTrip` | поле |
| `наверхСам` | `upSelf` | метод, поле |
| `наверхТрип` | `upTripWire` | поле |
| `наверху` | `up` | метод |
| `НАВЕРХУ` | `UP` | поле |
| `наВерху` | `onPrepTop` | поле |
| `НАВЕРХУ_ПО_СТАРОМУ` | `UP_ALONG_OLD` | поле |
| `НАВЕРХУ_С` | `UP_WITH` | поле |
| `навес` | `canopy` | метод, поле |
| `НАВЕС` | `CANOPY` | поле, константа |
| `навести` | `pointAt` | метод |
| `наВещи` | `onPrepThing` | метод |
| `наВзглядСказал` | `onPrepGazeWillSay` | поле |
| `наВиду` | `onPrepKind` | метод |
| `наВоду` | `onPrepWater` | поле |
| `навык` | `skill` | метод |
| `навыки` | `skill` | метод |
| `НАВЫКИ` | `SKILL` | поле |
| `навыкКрипера` | `skillCreeper` | метод |
| `навыкЛука` | `skillBow` | метод |
| `навыкНаСтенде` | `skillOnPrepWall` | поле |
| `навыкСкелетов` | `skillSkeleton` | метод |
| `навыкЩита` | `skillShield` | метод |
| `наВысоте` | `onPrepHeight` | метод |
| `наВыход` | `onPrepExit` | метод |
| `навязано` | `imposed` | поле |
| `навёл` | `pointed` | метод |
| `НАГРУДНИК` | `CHESTPLATE` | константа |
| `над` | `above` | поле |
| `НАД_ГОЛОВОЙ` | `ABOVE_HEAD` | константа |
| `НАД_ЗОМБИ` | `ABOVE_ZOMBIE` | поле |
| `НАД_ИНВЕНТАРЁМ` | `ABOVE_INVENTORY` | константа |
| `НАД_НИЗОМ` | `ABOVE_LOWER` | поле |
| `НАД_СТЕНОЙ` | `ABOVE_WALL` | поле |
| `НАД_СТЕНОЙ_БОРЯ` | `ABOVE_WALL_BORYA` | поле |
| `НАД_СТЕНОЙ_ТЫ` | `ABOVE_WALL_YOU` | поле |
| `НАД_СТЕНОЙ_УГОЛЬ` | `ABOVE_WALL_COAL` | поле |
| `надВеткой` | `aboveBranch` | метод |
| `надГоловой` | `aboveHead` | метод |
| `наДерево` | `onPrepTree` | метод |
| `надеть` | `wearIt` | метод |
| `надЗапертой` | `aboveLocked` | поле |
| `надЗемлёй` | `aboveGround` | метод |
| `надо` | `must` | метод, поле |
| `надоело` | `bored` | поле |
| `надписи` | `label` | метод, поле |
| `надписиНаМесте` | `labelOnPrepPlace` | метод |
| `надпись` | `label2` | поле |
| `НАДПИСЬ_КАЖДЫЕ` | `LABEL_EVERY` | поле |
| `надписьКогда` | `labelWhen` | поле |
| `надСтеной` | `aboveWall` | метод |
| `надСтенойБезУгля` | `aboveWallWithoutCorner` | метод |
| `наЕгоВысоте` | `onPrepHisHeight` | метод |
| `нажал` | `pressed` | метод |
| `нажата` | `pressed` | поле |
| `нажать` | `pressed` | метод |
| `назад` | `back` | метод, поле |
| `НАЗАД` | `BACK` | поле, константа |
| `НАЗАД_БЫСТРЕЕ` | `BACK_FASTER` | поле |
| `НАЗАД_В_ПРЫЖКЕ` | `BACK_IN_JUMP` | поле |
| `НАЗАД_ДАЛЬШЕ_НЕТ` | `BACK_FAR_NO` | поле |
| `НАЗАД_ЗА_ТИК` | `BACK_BEHIND_TICK` | поле |
| `НАЗАД_КЛЕТОК` | `BACK_CELL` | поле |
| `НАЗАД_ТЕКСТ` | `BACK_TEXT` | поле |
| `НАЗАД_ШАГИ` | `BACK_STEP` | поле |
| `НАЗАД_ШРИФТ` | `BACK_FONT` | поле |
| `назадВ` | `backIn` | поле |
| `назадВидно` | `backSaw` | поле |
| `назадВПрыжке` | `backInJump` | метод |
| `назадГотов` | `backReady` | поле |
| `назадДо` | `backTo` | поле |
| `назадНачат` | `backBegan` | поле |
| `назадОчередь` | `backQueue` | поле |
| `назадПоМосту` | `backAlongBridge` | метод |
| `назадПоход` | `backTrip` | поле |
| `назадС` | `backWith` | поле |
| `назадСчитан` | `backCounted` | метод |
| `назадТиков` | `backTick` | поле |
| `назвал` | `named` | метод |
| `назвалВ` | `namedIn` | поле |
| `название` | `name` | метод, поле |
| `названные` | `named2` | поле |
| `НАЗВАТЬ` | `NAMED` | поле |
| `наЗемле` | `onPrepGround` | метод |
| `наЗемлю` | `onPrepGround` | метод |
| `назначена` | `assigned` | метод, поле |
| `назначить` | `assigned2` | метод |
| `назначитьПечку` | `assignedFurnace` | метод |
| `называл` | `named3` | поле |
| `НАИСКОСЬ` | `DIAGONALLY` | поле |
| `найдена` | `found` | поле |
| `найдено` | `found` | метод, поле |
| `НАЙДЕНО` | `FOUND` | поле |
| `НАЙДИ` | `FOUND` | поле |
| `НАЙДИ_ДЕРЖИ` | `FOUND_HOLD` | поле |
| `НАЙДИ_ДОЖДЬ` | `FOUND_RAIN` | поле |
| `НАЙДИ_ЗА_МНОЙ_ДЕРЖИ` | `FOUND_BEHIND_ME_HOLD` | поле |
| `НАЙДИ_ЗА_МНОЙ_ПУСТО` | `FOUND_BEHIND_ME_EMPTY` | поле |
| `НАЙДИ_ЗЛЮСЬ_ВОДА` | `FOUND_ANGRY_WATER` | поле |
| `НАЙДИ_ЗЛЮСЬ_ДОБЫЧА` | `FOUND_ANGRY_MINES` | поле |
| `НАЙДИ_ЗЛЮСЬ_ПЕЧКА` | `FOUND_ANGRY_FURNACE` | поле |
| `НАЙДИ_ЗЛЮСЬ_СТЕНА` | `FOUND_ANGRY_WALL` | поле |
| `НАЙДИ_ЗЛЮСЬ_УДАРЫ` | `FOUND_ANGRY_HIT` | поле |
| `НАЙДИ_ИДУ` | `FOUND_GO` | поле |
| `НАЙДИ_НАШЁЛ_ТЕБЯ` | `FOUND_FOUND_YOU_DAT` | поле |
| `НАЙДИ_НИЧЕГО` | `FOUND_NOTHING` | поле |
| `НАЙДИ_ПОД_ЗЕМЛЁЙ` | `FOUND_UNDER_GROUND` | поле |
| `НАЙДИ_ПОЛНЫЙ` | `FOUND_FULL` | поле |
| `НАЙДИ_СЪЕЛ` | `FOUND_ATE` | поле |
| `НАЙДИ_УСТАЛ` | `FOUND_TIRED` | поле |
| `найдиЕды` | `foundFood` | метод, поле |
| `найдиЕдыЗаМной` | `foundFoodBehindMe` | метод, поле |
| `найдиЕдыПозвал` | `foundFoodCalledOver` | метод, поле |
| `найдиЕдыПозвать` | `foundFoodCalledOver2` | метод |
| `найдиЕдыС` | `foundFoodWith` | метод, поле |
| `найти` | `found` | метод |
| `найтиБезДома` | `foundWithoutHome` | метод |
| `найтиДляПроверки` | `foundForCheck` | метод |
| `найтиЗверя` | `foundBeast` | метод |
| `найтиКирку` | `foundPickaxe` | метод |
| `найтиМесто` | `foundPlace` | метод |
| `найтиПортал` | `foundPortal` | метод |
| `найтиРаботу` | `foundWork` | метод |
| `найтиСлотВМешке` | `foundSlotInSack` | метод |
| `найтиСундук` | `foundChest` | метод |
| `найтиУкрытие` | `foundSheltered` | метод |
| `найтиЦель` | `foundGoals` | метод |
| `наказать` | `punish` | метод |
| `наклон` | `tilt` | метод, поле |
| `НАКЛОН` | `TILT` | поле |
| `НАКЛОН_ВНИЗ` | `TILT_DOWN` | поле |
| `НАКЛОН_ДО` | `TILT_TO` | поле |
| `НАКЛОН_МАКС` | `TILT_MAX` | поле |
| `НАКЛОН_МИН` | `TILT_MIN` | поле |
| `НАКЛОН_ОТ` | `TILT_OFF_FROM` | поле |
| `наклонВерх` | `tiltTop` | метод |
| `наклонЗаведён` | `tiltWound` | поле |
| `наклонНиз` | `tiltLower` | метод |
| `наклонСейчас` | `tiltNow` | поле |
| `наКого` | `onPrepWhomGen` | метод, поле |
| `наКольце` | `onPrepRingShape` | метод |
| `наКраюСтупени` | `onPrepEdgeStep` | метод |
| `наЛинии` | `onPrepLine` | метод |
| `наложилась` | `overlapped` | метод |
| `наМесте` | `onPrepPlace` | метод, поле |
| `намокДо` | `soakedTo` | метод, поле |
| `намёкСейчас` | `hintNow` | поле |
| `наНас` | `onPrepUs` | метод |
| `наНебо` | `onPrepSky` | метод |
| `наНегоВПути` | `onPrepHimOnTheWayThere` | метод |
| `наОпасном` | `onPrepDanger` | метод |
| `наОстрове` | `onPrepIsland` | метод |
| `наОчко` | `onPrepPoints` | поле |
| `наПерерыве` | `onPrepBreakTime` | метод |
| `наПлаву` | `onPrepSmelter` | метод |
| `НАПЛЫВ` | `OVERLAP` | поле |
| `наПоле` | `onPrepFloor` | метод |
| `напомнил` | `reminded` | поле |
| `наПриметное` | `onPrepLandmark` | метод |
| `наПути` | `onPrepPath` | метод |
| `нарезать` | `slice` | метод |
| `наРельсы` | `onPrepRails` | метод |
| `нарисовать` | `sketch` | метод |
| `нарублено` | `chopped` | поле |
| `наружу` | `outward` | метод, поле |
| `наСвоём` | `onPrepOwn` | метод |
| `наСтенде` | `onPrepWall` | поле |
| `НАСТИГ` | `OVERTOOK` | поле |
| `наСтолб` | `onPrepPillar` | метод |
| `наСтолбе` | `onPrepPillar2` | метод |
| `настороже` | `alert` | метод |
| `НАСТОРОЖЕННЫЙ` | `ALERT` | поле |
| `настр` | `tuning` | метод |
| `настроение` | `mood` | метод, поле |
| `наТебя` | `onPrepYouDat` | метод, поле |
| `наТого` | `onPrepOfThat` | метод |
| `натягиваетС` | `drawstringWith` | поле |
| `наугад` | `atRandom` | метод |
| `наУлице` | `onPrepStreet` | метод |
| `научился` | `learned` | поле |
| `научиться` | `learned2` | метод |
| `наХоду` | `onPrepMove` | метод |
| `наХодуНеДовернуть` | `onPrepMoveNotTurnMore` | метод |
| `наХодуНеДовернутьКакБыло` | `onPrepMoveNotTurnMoreHowWas` | метод |
| `наЦели` | `onPrepGoals` | метод |
| `нацелился` | `aim` | метод |
| `нацелилсяС` | `aimWith` | поле |
| `наЦель` | `onPrepGoals` | поле |
| `начал` | `began` | метод, поле |
| `НАЧАЛ` | `BEGAN` | константа |
| `началНочью` | `beganNights` | метод |
| `начало` | `began` | метод, поле |
| `началоГотово` | `beganReady` | поле |
| `началоЖдётС` | `beganWaitWith` | поле |
| `началоИБег` | `beganAndRun` | метод |
| `началоИстории` | `beganStory` | метод |
| `началоКружка` | `beganMug` | метод |
| `началось` | `began` | метод, поле |
| `началоФразы` | `beganPhrase` | метод |
| `начат` | `began` | метод, поле |
| `начато` | `began` | метод, поле |
| `начать` | `began2` | метод |
| `НАЧАТЬ` | `BEGAN` | поле |
| `начатьЕсть` | `beganExists` | метод |
| `начатьЖевать` | `beganChew` | метод |
| `начатьОбход` | `beganGoAround` | метод |
| `начатьПовышение` | `beganPromotion` | метод |
| `начатьПрыжок` | `beganJump` | метод |
| `начатьЭтаж` | `beganStorey` | метод |
| `наШаг` | `onPrepStep` | метод |
| `нашФитиль` | `ourFuse` | метод |
| `нашёл` | `found2` | метод, поле |
| `НАШЁЛ` | `FOUND` | поле, константа |
| `наЭкране` | `onPrepScreenN` | метод |
| `наЭтаже` | `onPrepFloorN` | поле |
| `нДо` | `nTo` | поле |
| `НЕ` | `NOT` | поле |
| `НЕ_БЛИЖЕ_ТИКОВ` | `NOT_NEAREST_TICK` | поле |
| `НЕ_БОЛЬШЕ` | `NOT_MORE` | поле |
| `НЕ_БЫЛ` | `NOT_WAS` | поле |
| `НЕ_ВИДНО_ТЕБЯ` | `NOT_SAW_YOU_DAT` | поле |
| `НЕ_ВОЗВРАЩАТЬСЯ` | `NOT_RETURN` | поле |
| `НЕ_ВПЛОТНУЮ` | `NOT_CLOSE` | поле |
| `НЕ_ВХОД` | `NOT_ENTRANCE` | поле |
| `НЕ_ВЫСПАЛСЯ` | `NOT_SLEPT_WELL` | поле |
| `НЕ_ВЫШЕ` | `NOT_HIGHER` | поле |
| `НЕ_ВЫШЛО` | `NOT_LEFT_PLACE` | константа |
| `НЕ_ДО_РАЗГОВОРОВ` | `NOT_TO_TALK` | поле |
| `НЕ_ДОГНАЛ` | `NOT_CAUGHT_UP` | поле |
| `НЕ_ДОГНАЛ_ПОМНИТ` | `NOT_CAUGHT_UP_REMEMBERS` | поле |
| `НЕ_ДОГНАТЬ` | `NOT_CAUGHT_UP` | поле |
| `НЕ_ДОЙТИ` | `NOT_WILL_REACH` | поле |
| `НЕ_ДОЙТИ_МЕСТ` | `NOT_WILL_REACH_PLACE` | поле |
| `НЕ_ДОЙТИ_РЯДОМ` | `NOT_WILL_REACH_NEARBY` | поле |
| `НЕ_ДОЙТИ_СДВИГ` | `NOT_WILL_REACH_SHIFT` | поле |
| `НЕ_ДОЙТИ_СМОТРЕТЬ` | `NOT_WILL_REACH_LOOK` | поле |
| `НЕ_ДОЙТИ_ТИКОВ` | `NOT_WILL_REACH_TICK` | поле |
| `НЕ_ДОЛЬШЕ` | `NOT_LONG` | поле |
| `НЕ_ДОПЛЫТЬ` | `NOT_SWIM_TO` | поле |
| `НЕ_ДОСТАЛ` | `NOT_TOOK_OUT` | поле |
| `НЕ_ДОСТАТЬ` | `NOT_TOOK_OUT` | поле |
| `НЕ_ДОСТАТЬ_ТИКОВ` | `NOT_TOOK_OUT_TICK` | поле |
| `НЕ_ДОШЁЛ` | `NOT_STEPPED_TO` | поле, константа |
| `НЕ_ДОШЁЛ_ПЕРЕРЫВ` | `NOT_STEPPED_TO_BREAK_TIME` | поле |
| `НЕ_ДОШЁЛ_РАЗ` | `NOT_STEPPED_TO_TIME_N` | поле |
| `НЕ_ЗВЕРИ` | `NOT_BEAST` | поле |
| `НЕ_ЗНАЕМ` | `NOT_KNOW` | поле |
| `НЕ_ЗНАЮ` | `NOT_KNOW` | константа |
| `НЕ_ИДТИ` | `NOT_GO` | поле |
| `НЕ_ИЗ_ТАБЛИЦЫ` | `NOT_FROM_TABLE` | поле |
| `НЕ_ИСКАТЬ` | `NOT_SEARCH` | поле |
| `НЕ_ИСПУГАЛСЯ` | `NOT_FRIGHT` | поле |
| `НЕ_ИЩЕТ` | `NOT_SEARCH` | константа |
| `НЕ_К_ТЕБЕ_ПОСЛЕ` | `NOT_TOWARD_YOU_DAT_AFTER` | поле |
| `НЕ_КОРОЧЕ` | `NOT_SHORT` | поле |
| `НЕ_МЕНЬШЕ` | `NOT_FEW` | поле |
| `НЕ_МИМО` | `NOT_PAST` | поле |
| `НЕ_НА_ГЛАЗАХ` | `NOT_ON_PREP_EYE` | поле |
| `НЕ_НА_ЗЕМЛЕ` | `NOT_ON_PREP_GROUND` | поле |
| `НЕ_НА_МЕСТЕ` | `NOT_ON_PREP_PLACE` | поле |
| `НЕ_НАДО` | `NOT_MUST` | поле |
| `НЕ_НАШЁЛ` | `NOT_FOUND` | поле |
| `НЕ_ОГЛЯДЫВАТЬСЯ` | `NOT_LOOKED_AROUND` | поле |
| `НЕ_ОТВЕТИЛ_ЗА` | `NOT_ANSWER_BEHIND` | поле |
| `НЕ_ОТВЕЧАТЬ` | `NOT_ANSWER` | поле |
| `НЕ_ОТВЕЧАТЬ_СРАЗУ` | `NOT_ANSWER_AT_ONCE_NOW` | поле |
| `НЕ_ОТСТУПАТЬ` | `NOT_RETREAT` | поле |
| `НЕ_ПО_СИЛАМ` | `NOT_ALONG_STRENGTH` | константа |
| `НЕ_ПОДНИМАЮСЬ` | `NOT_LIFTS` | поле |
| `НЕ_ПОЙДУ` | `NOT_I_WILL_GO` | поле |
| `НЕ_ПОНЯТЬ` | `NOT_UNDERSTAND` | константа |
| `НЕ_ПРОВОЖУ` | `NOT_CONDUCT` | поле |
| `НЕ_ПРОЙТИ` | `NOT_PASSED` | поле |
| `НЕ_ПРОСИТЬ` | `NOT_ASKED` | поле |
| `НЕ_СЛОМАТЬ` | `NOT_WITH_BREAKS` | поле |
| `НЕ_ТРОГАТЬ` | `NOT_TOUCHES_IT` | константа |
| `НЕ_ТУДА` | `NOT_THERE_TO` | поле |
| `НЕ_ТУДА_ЖЕ` | `NOT_THERE_TO_SAME` | поле |
| `НЕ_ХОДИ` | `NOT_MOVE` | поле |
| `НЕ_ЧАЩЕ` | `NOT_OFTEN` | поле |
| `неБлиже` | `notNearest` | метод |
| `небо` | `sky` | метод, поле |
| `НЕБО_ДАЛЬ` | `SKY_FAR` | поле |
| `НЕБО_ДАЛЬШЕ` | `SKY_FAR` | поле |
| `НЕБО_ДО` | `SKY_TO` | поле |
| `НЕБО_НИЖЕ` | `SKY_LOWER` | поле |
| `НЕБО_ОТ` | `SKY_OFF_FROM` | поле |
| `НЕБО_РЯДОМ` | `SKY_NEARBY` | поле |
| `НЕБО_СНОВА` | `SKY_AGAIN` | поле |
| `небоВидно` | `skySaw` | метод |
| `небоится` | `notAfraid` | метод, поле |
| `небоОткрыто` | `skyOpens` | метод |
| `небоРядом` | `skyNearby` | метод |
| `неБратьсяДо` | `notTakeTo` | поле |
| `неБыл` | `notWas` | метод |
| `неБылРядом` | `notWasNearby` | метод |
| `невидноС` | `unseenWith` | поле |
| `неВлезло` | `notFits` | метод |
| `неВплотную` | `notClose` | метод |
| `невраждебенСейчас` | `notHostileNow` | метод |
| `неВСвоёмМире` | `notInOwnWorld` | метод |
| `неВстало` | `notGettingUp` | поле |
| `неВышло` | `notLeftPlace` | метод, поле |
| `неВышлоСтолбом` | `notLeftPlacePillar` | метод |
| `негде` | `nowhere` | метод, поле |
| `негдеС` | `nowhereWith` | поле |
| `негдеСказано` | `nowhereSaid` | поле |
| `неГлядеть` | `notLook` | метод |
| `негодные` | `unfit` | метод, поле |
| `недавноОтказал` | `recentlyRefusal` | метод |
| `неДальше` | `notFar` | метод |
| `неДерево` | `notTree` | метод |
| `неДобежал` | `notRanTo` | метод |
| `НЕДОВОЛЕН` | `UNHAPPY` | поле |
| `недоволен` | `unhappy` | метод |
| `НЕДОВОЛЬНЫЙ` | `UNHAPPY` | поле |
| `неДойти` | `notWillReach` | метод, поле |
| `недойти` | `cannotReach` | метод, поле |
| `неДойтиГде` | `notWillReachWhere` | поле |
| `неДойтиНаверняка` | `notWillReachSurely` | поле |
| `неДойтиОтсюда` | `notWillReachFromHere` | метод |
| `неДойтиС` | `notWillReachWith` | поле |
| `неДоРазговоров` | `notToTalk` | метод |
| `недостал` | `cannotReach` | метод, поле |
| `недостать` | `cannotReach2` | метод, поле |
| `неДостать` | `notTookOut` | метод |
| `недостатьОткуда` | `cannotReachFromWhere` | поле |
| `недоступна` | `unreachable` | метод, поле |
| `недоступный` | `unreachable` | метод |
| `неДошёл` | `notSteppedTo` | метод, поле |
| `неДошёлДо` | `notSteppedToTo` | поле |
| `неЕшьС` | `notFoodWith` | поле |
| `неЖдать` | `notWait` | метод |
| `неЗакрывать` | `notCloses` | метод |
| `неЗаложил` | `notFilledIn` | метод |
| `незверь` | `notBeast` | метод |
| `незеритВесь` | `netheriteAll` | метод |
| `неИдтиДо` | `notGoTo` | поле |
| `неИскатьДо` | `notSearchTo` | поле |
| `НЕЙТРАЛЬНЫЙ_ОТ` | `NEUTRAL_OFF_FROM` | поле |
| `неКопать` | `notDig` | метод, поле |
| `некуда` | `nowhere` | метод, поле |
| `НЕКУДА` | `NOWHERE` | константа |
| `НЕКУДА_ПЕРЕРЫВ` | `NOWHERE_BREAK_TIME` | поле |
| `некудаДо` | `nowhereTo` | поле |
| `некудаИскать` | `nowhereSearch` | метод |
| `некудаКогда` | `nowhereWhen` | поле |
| `некудаПро` | `nowhereAboutIt` | поле |
| `неЛожится` | `notLiesDown` | метод |
| `НЕЛЬЗЯ` | `CANNOT` | поле, константа |
| `нельзя` | `cannot` | метод, поле |
| `нельзяЗаТобой` | `cannotBehindByYou` | метод |
| `нельзяЭто` | `cannotThis` | метод |
| `неМимо` | `notPast` | метод |
| `немогуЛечь` | `cannotLieDown` | поле |
| `неМоргает` | `notBlink` | метод |
| `неМоргать` | `notBlink` | метод |
| `неМоргатьТиков` | `notBlinkTick` | поле |
| `неНаЗемле` | `notOnPrepGround` | поле |
| `неОглядыватьсяДо` | `notLookedAroundTo` | поле |
| `неОтветил` | `notAnswer` | метод |
| `неОтвечатьДо` | `notAnswerTo` | поле |
| `неПодойти` | `notAlongWillReach` | метод |
| `неПопросилсяНочью` | `notAskedNights` | метод |
| `неПоСилам` | `notAlongStrength` | метод, поле |
| `неПройти` | `notPassed` | метод |
| `непросил` | `didNotAsk` | метод |
| `непросит` | `didNotAsk` | метод |
| `непроситьДо` | `didNotAskTo` | поле |
| `неПятится` | `notBacksAway` | метод |
| `неРаньше` | `notEarly` | поле |
| `неРезчеРазгона` | `notSharpAcceleration` | метод |
| `неРядомС` | `notNearbyWith` | поле |
| `несказано` | `unsaid` | метод |
| `неспокойный` | `uneasy` | метод |
| `неСпрятаться` | `notHid` | поле |
| `неСтать` | `notBecame` | поле |
| `нести` | `carry` | метод |
| `НЕСТИ_НЕ_ДОЛЬШЕ` | `CARRY_NOT_LONG` | поле |
| `несу` | `carry` | метод, поле |
| `НЕСУ_А_ТЫ_ЗОВЁШЬ` | `CARRY_A_YOU_CALLED` | поле |
| `НЕСУ_КРОВАТЬ` | `CARRY_BED` | поле |
| `несуВ` | `carryIn` | метод, поле |
| `несуПоход` | `carryTrip` | поле |
| `несуС` | `carryWith` | поле |
| `несуСмотрит` | `carryLook` | метод, поле |
| `несёт` | `carry2` | метод |
| `несётДрова` | `carryFirewood` | метод |
| `несётКровать` | `carryBed` | поле |
| `несётТвоего` | `carryYour` | метод |
| `НЕТ` | `NO` | поле, константа |
| `нет` | `no` | метод |
| `НЕТ_ДЕРЕВЬЕВ` | `NO_TREE` | поле |
| `НЕТ_ДОМА` | `NO_HOME` | поле |
| `НЕТ_КАМНЯ` | `NO_STONE` | поле |
| `НЕТ_КРОВАТИ` | `NO_BED` | поле |
| `НЕТ_СУНДУКА` | `NO_CHEST` | поле |
| `неТвоё` | `notYour` | метод |
| `нетВторой` | `noSecond` | метод |
| `нетДеревьев` | `noTree` | метод |
| `нетДеревьевДо` | `noTreeTo` | поле |
| `нетНаМесте` | `noOnPrepPlace` | метод |
| `неТрогать` | `notTouchesIt` | поле |
| `нетСундукаДо` | `noChestTo` | поле |
| `неТудаЖеДо` | `notThereToSameTo` | поле |
| `неТудаСказал` | `notThereToWillSay` | поле |
| `неудача` | `failure` | метод |
| `неудачи` | `failure2` | поле |
| `неУлеглось` | `notSettled` | метод |
| `неУмеет` | `notCan` | метод |
| `неУмею` | `notCan` | метод |
| `неХватает` | `notGrip` | метод |
| `неХодиТуда` | `notMoveThereTo` | метод |
| `неХочу` | `notWanted` | метод |
| `нечегоЛомать` | `nothingBreaks` | метод |
| `неЧинится` | `notRepairs` | поле |
| `неясно` | `unclear` | поле |
| `ниже` | `lower` | метод, поле |
| `НИЖЕ` | `LOWER` | поле |
| `нижеРельефа` | `lowerTerrain` | метод |
| `низ` | `lower` | метод, поле |
| `НИЗ` | `LOWER` | поле |
| `НИКОГДА` | `NEVER` | поле |
| `никого` | `nobody` | метод |
| `никогоВИгре` | `nobodyWiggle` | метод |
| `НИКУДА` | `NOWHERE` | поле |
| `НИЧЕГО` | `NOTHING` | поле, константа |
| `НИЧЬЯ` | `TIE` | поле |
| `ничьяРядом` | `tieNearby` | метод |
| `ниша` | `niche` | метод |
| `НИША` | `NICHE` | поле |
| `НИША_БОРЯ` | `NICHE_BORYA` | поле |
| `НИША_ТЫ` | `NICHE_YOU` | поле |
| `нНачало` | `nBegan` | поле |
| `новая` | `newName` | метод |
| `НОВАЯ` | `NEW` | поле |
| `НОВАЯ_КРОВАТЬ` | `NEW_BED` | поле |
| `новаяСторона` | `newSides` | метод |
| `НОВОЕ_ВЕЩИ` | `NEW_THING` | поле |
| `НОВОЕ_ВИДА` | `NEW_KIND` | поле |
| `НОВОЕ_МЕСТО` | `NEW_PLACE` | константа |
| `новоеОчко` | `newPoints` | метод |
| `НОВОЛУНИЕ` | `NEW_MOON` | поле |
| `НОВУЮ_БЛИЖЕ` | `NEW_NEAREST` | поле |
| `НОВУЮ_ПОМНИТ` | `NEW_REMEMBERS` | поле |
| `НОВУЮ_ТЫ_БЛИЖЕ` | `NEW_YOU_NEAREST` | поле |
| `новуюС` | `newWith` | поле |
| `новуюСказать` | `newSay` | поле |
| `новыеВещи` | `newThing` | метод |
| `новый` | `newName` | метод, поле |
| `НОВЫЙ` | `NEW` | поле |
| `НОВЫЙ_БЫЛ` | `NEW_WAS` | поле |
| `НОВЫЙ_ДОЖДЬ` | `NEW_RAIN` | поле |
| `НОВЫЙ_ЗЛОЙ` | `NEW_ANGRY` | поле |
| `НОВЫЙ_МИР` | `NEW_WORLD` | поле |
| `новыйБоря` | `newBorya` | метод |
| `новыйДождь` | `newRain` | метод |
| `новыйУдар` | `newHit` | метод |
| `новыхВещей` | `newThing2` | метод |
| `ноги` | `feet` | метод, поле |
| `ногиВедутТело` | `feetInRidesBody` | метод |
| `ногиВелиТик` | `feetOrderedTick` | поле |
| `ногиРабота` | `feetWork` | поле |
| `ногиСейчас` | `feetNow` | метод |
| `ногиТик` | `feetTick` | поле |
| `ножницы` | `shears` | метод, поле |
| `НОЖНИЦЫ_ИЗ_СУНДУКА` | `SHEARS_FROM_CHEST` | константа |
| `номер` | `number` | метод, поле |
| `НОМЕР` | `NUMBER` | поле |
| `номерные` | `number` | метод |
| `номерСейчас` | `numberNow` | поле |
| `нора` | `burrow` | метод, поле |
| `НОРА` | `BURROW` | поле, константа |
| `НОРА_X` | `BURROW_X` | поле |
| `НОРА_Z` | `BURROW_Z` | поле |
| `НОРА_БОРЯ` | `BURROW_BORYA` | поле |
| `НОРА_ДВЕРЬ` | `BURROW_DOOR` | константа |
| `НОРА_ДОМ_БЛИЗКО` | `BURROW_HOME_NEAREST` | поле |
| `НОРА_КАДАВРЫ` | `BURROW_CADAVER` | поле |
| `НОРА_НИЖЕ` | `BURROW_LOWER` | поле |
| `НОРА_ПРОЁМ` | `BURROW_OPENING` | константа |
| `НОРА_СНОВА` | `BURROW_AGAIN` | поле |
| `НОРА_СТЕНА` | `BURROW_WALL` | константа |
| `НОРА_ТЫ` | `BURROW_YOU` | поле |
| `нораВход` | `burrowEntrance` | метод, поле |
| `нораМирная` | `burrowPeaceful` | метод |
| `нораНочью` | `burrowNights` | метод |
| `нораОтКадавров` | `burrowOffFromCadaver` | метод |
| `нораОткрыть` | `burrowOpens` | метод, поле |
| `нораПодЗемлёй` | `burrowUnderGround` | поле |
| `нораСноваВ` | `burrowAgainIn` | поле |
| `нораСтоя` | `burrowStands` | метод, поле |
| `норма` | `norm` | метод, поле |
| `НОРМА_ДО` | `NORM_TO` | поле |
| `НОРМА_ОТ` | `NORM_OFF_FROM` | поле |
| `нОт` | `nOffFrom` | поле |
| `ночей` | `nights` | поле |
| `НОЧЕЙ_ПОДРЯД` | `NIGHTS_IN_A_ROW` | поле |
| `ночи` | `nights2` | метод |
| `НОЧУЕТ` | `SPENDS_NIGHT` | константа |
| `ночует` | `spendsNight` | поле |
| `ночь` | `nights` | метод |
| `НОЧЬ_ДО` | `NIGHTS_TO` | поле |
| `НОЧЬ_С` | `NIGHTS_WITH` | поле |
| `НОЧЬ_ТИКОВ` | `NIGHTS_TICK` | поле |
| `ночьВорчал` | `nightsGrumbling` | поле |
| `ночьДляНоры` | `nightsForBurrow` | метод |
| `ночьДраки` | `nightsBrawl` | поле |
| `ночьЖребия` | `nightsLot` | поле |
| `ночьЗамены` | `nightsReplacement` | поле |
| `ночьНедоступна` | `nightsUnreachable` | поле |
| `ночьПереносов` | `nightsTransfer` | поле |
| `ночьПлохих` | `nightsBad` | поле |
| `ночьПросьбы` | `nightsRequestWord` | поле |
| `ночью` | `nights` | метод |
| `ношуССобой` | `carryItWithSelf` | метод |
| `нс` | `ns` | поле |
| `нужда` | `need` | метод, поле |
| `нужен` | `need` | метод, поле |
| `нужна` | `need` | метод |
| `нужнаДелу` | `needDoes` | метод |
| `нужнаЖелезная` | `needIron` | метод |
| `НУЖНО` | `NEED` | поле |
| `нужно` | `need` | метод, поле |
| `НУЖНО_Y1` | `NEED_Y1` | поле |
| `НУЖНО_Y2` | `NEED_Y2` | поле |
| `НУЖНО_БЛОКОВ` | `NEED_BLOCK` | поле |
| `НУЖНО_КЛЕТОК` | `NEED_CELL` | поле |
| `нужноЖелезное` | `needIron` | метод |
| `нужноОпыта` | `needExperience` | метод |
| `нужноРаз` | `needTimeN` | поле |
| `нужны` | `need2` | метод, поле |
| `нужныВсе` | `needAll` | поле |
| `нужныВсегда` | `needAlways` | метод |
| `ныряю` | `dive` | поле |
| `обвести` | `traceAround` | метод |
| `обернулсяВ` | `turnedIn` | поле |
| `обернулсяЗаТебя` | `turnedBehindYouDat` | поле |
| `обжито` | `livedIn` | поле |
| `ОБЖИТО_ВЕС` | `LIVED_IN_WEIGHT` | поле |
| `ОБЖИТО_ЗА` | `LIVED_IN_BEHIND` | поле |
| `ОБЖИТО_ЗАПАС` | `LIVED_IN_STOCK` | поле |
| `обжить` | `livedIn` | метод |
| `ОБЗОР` | `OVERVIEW` | поле |
| `обзор` | `overview` | поле |
| `обзорСтрокой` | `overviewLines` | метод |
| `ОБИДА` | `HURT` | поле |
| `обидаБыла` | `hurtWas` | поле |
| `обидаЗаВодуДо` | `hurtBehindWaterTo` | поле |
| `обидаЗаДобычуДо` | `hurtBehindMinesTo` | поле |
| `обидаЗаПечкуДо` | `hurtBehindFurnaceTo` | поле |
| `обидаЗаСтенуДо` | `hurtBehindWallTo` | поле |
| `обиделсяДо` | `hurtTo` | метод, поле |
| `обиделсяЗаВоду` | `hurtBehindWater` | метод |
| `обиделсяЗаДобычу` | `hurtBehindMines` | метод |
| `обиделсяЗаПечку` | `hurtBehindFurnace` | метод |
| `обиделсяЗаСтену` | `hurtBehindWall` | метод |
| `обидчик` | `hurt` | поле |
| `обидчикГде` | `hurtWhere` | поле |
| `ОБМОРОК` | `FAINT` | поле |
| `обморокСохранён` | `faintSaved` | метод, поле |
| `обойти` | `goAround` | метод |
| `обойтиЗаново` | `goAroundAnew` | метод |
| `оболочка` | `shell` | метод |
| `ОБОРАЧИВАЕТСЯ` | `TURNED` | поле |
| `ОБОРАЧИВАЕТСЯ_ЗА_ТЕБЯ` | `TURNED_BEHIND_YOU_DAT` | поле |
| `ОБОРАЧИВАЕТСЯ_НЕ_ЧАЩЕ` | `TURNED_NOT_OFTEN` | поле |
| `оборвать` | `breakOff` | метод |
| `обошёл` | `goAround` | метод |
| `обошёлВ` | `goAroundIn` | поле |
| `обошёлНедавно` | `goAroundRecently` | метод |
| `ОБРАБОТАННОЕ` | `PROCESSED` | константа |
| `образец` | `sample` | поле |
| `обратно` | `back` | метод, поле |
| `обрезать` | `trim` | метод |
| `ОБРОНИЛ` | `DROPPED_ITEM` | поле |
| `обронил` | `droppedItem` | метод, поле |
| `обрыв` | `cliff` | метод |
| `обсидиан` | `obsidian` | поле |
| `обставить` | `furnish` | метод |
| `ОБСТАНОВКА` | `SITUATION` | поле |
| `обстановка` | `situation` | метод, поле |
| `обстановкаМелочей` | `situationTrifles` | поле |
| `обУсталости` | `aboutTired` | метод, поле |
| `ОБУСТРАИВАЕТ` | `SETTLES` | поле |
| `ОБХОД` | `GO_AROUND` | поле, константа |
| `обход` | `goAround` | метод |
| `ОБХОД_БЕЗ_ТЕБЯ` | `GO_AROUND_WITHOUT_YOU_DAT` | поле |
| `ОБХОД_В` | `GO_AROUND_IN` | поле |
| `ОБХОД_ДО` | `GO_AROUND_TO` | поле |
| `ОБХОД_ДО_ТОЧКИ` | `GO_AROUND_TO_POINT` | поле |
| `ОБХОД_ЕЩЁ` | `GO_AROUND_STILL` | поле |
| `ОБХОД_НЕ_ЧАЩЕ` | `GO_AROUND_NOT_OFTEN` | поле |
| `ОБХОД_С_ТОБОЙ` | `GO_AROUND_WITH_BY_YOU` | поле |
| `ОБХОД_СБОКУ` | `GO_AROUND_FROM_THE_SIDE` | поле |
| `ОБХОД_ТОЧЕК` | `GO_AROUND_POINT` | поле |
| `обходил` | `goAround` | поле |
| `обходилВ` | `goAroundIn` | поле |
| `ОБХОДИТ` | `GO_AROUND` | константа |
| `обходить` | `goAround` | метод |
| `обходовОгня` | `goAroundFire` | поле |
| `обходС` | `goAroundWith` | поле |
| `обходТочка` | `goAroundPoint` | поле |
| `обходТы` | `goAroundYou` | поле |
| `обходУгол` | `goAroundCorner` | поле |
| `обходШире` | `goAroundWidth` | поле |
| `общий` | `common` | метод, поле |
| `объезд` | `detour` | метод |
| `ОБЪЕЗД_НЕ_ЧАЩЕ` | `DETOUR_NOT_OFTEN` | поле |
| `ОБЪЕЗД_У_ЦЕЛИ_НЕ_ЧАЩЕ` | `DETOUR_BY_GOALS_NOT_OFTEN` | поле |
| `объездВ` | `detourIn` | поле |
| `объездДоСвоей` | `detourToOwn` | поле |
| `объездДошёлБы` | `detourSteppedToWould` | поле |
| `объездИдёт` | `detourGo` | поле |
| `объездов` | `detour2` | поле |
| `объездХвост` | `detourTail` | поле |
| `объезжатьЗлых` | `detourAngry` | метод |
| `объём` | `volume` | поле |
| `ОБЫЧНЫЕ` | `USUALLY` | поле |
| `обычныйИсчерпан` | `usuallyExhausted` | метод, поле |
| `обычныйПусто` | `usuallyEmpty` | метод, поле |
| `ОБЫЧНЫХ` | `USUALLY2` | поле |
| `обязательное` | `required` | метод |
| `обязательноеДо` | `requiredTo` | поле |
| `ОВ` | `SHEEP_PLURAL` | поле |
| `ОВАЛ` | `OVAL` | поле |
| `овца` | `sheep` | поле |
| `огляделся` | `lookedAround` | поле |
| `ОГЛЯДЕТЬСЯ` | `LOOKED_AROUND` | поле |
| `оглядитсяВ` | `lookedAroundIn` | поле |
| `ОГЛЯДЫВАЕТ` | `LOOKED_AROUND` | поле |
| `оглядывается` | `lookedAround` | метод, поле |
| `ОГЛЯДЫВАЕТСЯ` | `LOOKED_AROUND` | поле, константа |
| `ОГЛЯДЫВАЕТСЯ_НЕ_ЧАЩЕ` | `LOOKED_AROUND_NOT_OFTEN` | поле |
| `оглядывался` | `lookedAround` | поле |
| `оглядываться` | `lookedAround` | метод |
| `оглядыватьсяДома` | `lookedAroundHome` | метод |
| `оглядыватьсяНаБегу` | `lookedAroundOnPrepRun` | метод |
| `оглянулся` | `lookedAround2` | метод |
| `ОГЛЯНУЛСЯ_НА_БЕГУ` | `LOOKED_AROUND_ON_PREP_RUN` | поле |
| `оглянулсяВ` | `lookedAroundIn` | поле |
| `оглянуться` | `lookedAround2` | метод, поле |
| `ОГЛЯНУТЬСЯ` | `LOOKED_AROUND2` | поле |
| `ОГЛЯНУТЬСЯ_ДО` | `LOOKED_AROUND_TO` | поле |
| `ОГЛЯНУТЬСЯ_КАЖДЫЕ` | `LOOKED_AROUND_EVERY` | поле |
| `ОГЛЯНУТЬСЯ_НА` | `LOOKED_AROUND_ON_PREP` | поле |
| `ОГЛЯНУТЬСЯ_ОТ` | `LOOKED_AROUND_OFF_FROM` | поле |
| `оглянутьсяВ` | `lookedAroundIn2` | поле |
| `огня` | `fire` | метод |
| `огонь` | `fire` | метод |
| `ОГОНЬ` | `FIRE` | поле |
| `ОГОНЬ_X` | `FIRE_X` | поле |
| `ОГОНЬ_Z` | `FIRE_Z` | поле |
| `огромная` | `huge` | метод |
| `ОГРОМНАЯ` | `HUGE` | поле |
| `ОГРОМНАЯ_ВВЕРХ` | `HUGE_UP` | поле |
| `ОГРОМНАЯ_ВОЗДУХА` | `HUGE_AIR` | поле |
| `ОГРОМНАЯ_ШАР` | `HUGE_SPHERE` | поле |
| `огромнаяТут` | `hugeThere` | метод |
| `одет` | `dressed` | метод |
| `один` | `one` | метод |
| `одинаковы` | `one` | метод |
| `ОДНО` | `ONE` | поле |
| `одно` | `one` | метод |
| `ОДНОЙ_ВЕЩИ` | `ONE_THING` | поле |
| `оДожде` | `aboutRain` | метод, поле |
| `ОЗЕРО` | `LAKE` | поле |
| `ОЗЕРО_X` | `LAKE_X` | поле |
| `ОЗЕРО_Z` | `LAKE_Z` | поле |
| `окажется` | `turnsOut` | метод |
| `окна` | `window` | поле |
| `ОКНА` | `WINDOW` | константа |
| `окно` | `window` | метод, поле |
| `ОКНО` | `WINDOW` | поле |
| `окноЖдёт` | `windowWait` | поле |
| `окноОткрыто` | `windowOpens` | метод |
| `окноПодЗемлёй` | `windowUnderGround` | метод |
| `окноСейчас` | `windowNow` | метод |
| `окноСломанный` | `windowBroke` | метод |
| `окноСмотрел` | `windowLook` | поле |
| `окноШахтыОткрылось` | `windowMineOpens` | метод |
| `окноШахтыОткрылосьМс` | `windowMineOpensMs` | поле |
| `окр` | `aroundShort` | метод |
| `ОКРЕСТ` | `AROUND_SHORT` | поле |
| `округлить` | `round` | метод |
| `окружена` | `round` | метод |
| `он` | `he` | поле |
| `ОН` | `HE` | поле |
| `она` | `she` | метод |
| `онГлубоко` | `heDeeper` | метод, поле |
| `онПодЗемлёй` | `heUnderGround` | поле |
| `опасно` | `dangerous` | метод |
| `ОПАСНО_БЛИЖЕ` | `DANGEROUS_NEAREST` | поле |
| `ОПАСНО_ВПЛОТНУЮ` | `DANGEROUS_CLOSE` | поле |
| `ОПАСНО_ОБХОД` | `DANGEROUS_GO_AROUND` | поле |
| `ОПАСНО_ЦЕНА` | `DANGEROUS_PRICE` | поле |
| `опасноБлиже` | `dangerousNearest` | метод |
| `опасноДома` | `dangerousHome` | метод |
| `опасноРядом` | `dangerousNearby` | метод |
| `опасность` | `danger` | метод |
| `ОПАСНОСТЬ` | `DANGER` | константа |
| `опасные` | `danger` | метод, поле |
| `опасныеКлетки` | `dangerCell` | метод |
| `ОПАСНЫХ` | `DANGER` | поле |
| `описание` | `description` | поле |
| `описШагаВетки` | `descriptionStepBranch` | метод |
| `оповестилВ` | `notifiedIn` | поле |
| `оповестить` | `notify` | метод |
| `ОПОВЕСТИТЬ_БЛИЖЕ` | `NOTIFY_NEAREST` | поле |
| `ОПОВЕЩАТЬ_НЕ_ЧАЩЕ` | `NOTIFY_NOT_OFTEN` | поле |
| `оповещение` | `notify2` | метод, поле |
| `ОПОВЕЩЕНИЙ` | `NOTIFY` | поле |
| `оповещений` | `notify3` | метод, поле |
| `опора` | `support` | метод, поле |
| `ОПУСТИТЬ` | `LOWER_IT` | поле |
| `опуститьЩит` | `lowerItShield` | метод |
| `опыт` | `experience` | метод, поле |
| `ОПЫТ` | `EXPERIENCE` | поле |
| `ОПЫТ_ГОЛЕМ` | `EXPERIENCE_GOLEM` | поле |
| `ОПЫТ_ФОН` | `EXPERIENCE_BACKGROUND` | поле |
| `опытБоя` | `experienceFear` | поле |
| `опытШахты` | `experienceMine` | поле |
| `оружие` | `weapon` | метод |
| `осадки` | `precipitation` | метод, поле |
| `ОСАДКИ_ВОКРУГ` | `PRECIPITATION_AROUND` | поле |
| `освежитьДом` | `refreshHome` | метод |
| `освободился` | `freed` | метод |
| `освободить` | `freed` | метод |
| `осилит` | `canManage` | метод |
| `осколки` | `shard` | метод, поле |
| `ОСКОЛКИ_ЗАМКА` | `SHARD_LOCK` | поле |
| `ОСКОЛКИ_СТЕНОК` | `SHARD_WALL` | поле |
| `ОСКОЛКИ_УЗЛА` | `SHARD_NODE` | поле |
| `осколкиЗамка` | `shardLock` | метод |
| `осколкиИВспышка` | `shardAndFlash` | метод |
| `осколкиКадр` | `shardFrame` | метод |
| `осматривает` | `inspects` | метод |
| `осматривается` | `inspects` | метод |
| `осматриваетсяДо` | `inspectsTo` | поле |
| `осматриваться` | `inspects2` | метод |
| `ОСМОТР` | `INSPECTS` | поле, константа |
| `осмотр` | `inspects` | поле |
| `осмотрел` | `inspects` | метод |
| `осмотрелНа` | `inspectsOnPrep` | поле |
| `осмотрелся` | `inspects2` | поле |
| `осмотрелТут` | `inspectsThere` | поле |
| `осмотрено` | `inspects` | поле |
| `осмотреть` | `inspects` | метод |
| `осмотреться` | `inspects3` | метод |
| `ОСНОВА` | `BASIS` | поле |
| `основа` | `basis` | метод |
| `основать` | `foundOn` | метод |
| `особая` | `special` | метод |
| `особое` | `special` | метод, поле |
| `особые` | `special` | поле |
| `особый` | `special2` | метод, поле |
| `ОСОБЫХ` | `SPECIAL` | поле |
| `особых` | `special3` | метод |
| `оставил` | `leftBehind` | метод |
| `оставить` | `leftBehind` | метод |
| `оставитьСебе` | `leftBehindOneself` | метод |
| `осталось` | `remained` | метод, поле |
| `осталосьОткрыто` | `remainedOpens` | метод |
| `ОСТАЛЬНЫЕ` | `OTHERS` | поле |
| `остатокДо` | `remainderTo` | поле |
| `ОСТРОВ` | `ISLAND` | поле |
| `от` | `offFrom` | метод, поле |
| `ОТ_ВЗГЛЯДА_НЕ_ЧАЩЕ` | `OFF_FROM_GAZE_NOT_OFTEN` | поле |
| `ОТ_ВЫЗЫВАТЕЛЯ` | `OFF_FROM_SUMMONER` | константа |
| `ОТ_ДОМА` | `OFF_FROM_HOME` | поле |
| `ОТ_ДОМА_ДО` | `OFF_FROM_HOME_TO` | поле |
| `ОТ_ЗЛОГО` | `OFF_FROM_ANGRY` | поле |
| `ОТ_ЗЛЫХ_ДЕРЖИТ` | `OFF_FROM_ANGRY_HOLD` | поле |
| `ОТ_ЗЛЫХ_НАЗАД` | `OFF_FROM_ANGRY_BACK` | поле |
| `ОТ_ЗЛЫХ_НЕ_ДОЛЬШЕ` | `OFF_FROM_ANGRY_NOT_LONG` | поле |
| `ОТ_ЗЛЫХ_НЕ_ЧАЩЕ` | `OFF_FROM_ANGRY_NOT_OFTEN` | поле |
| `ОТ_ИЗГОЛОВЬЯ` | `OFF_FROM_HEADBOARD` | поле |
| `ОТ_КРИПЕРА` | `OFF_FROM_CREEPER` | поле, константа |
| `ОТ_КРИПЕРА_ТИКОВ` | `OFF_FROM_CREEPER_TICK` | поле |
| `ОТ_МЕСТА` | `OFF_FROM_PLACE` | поле |
| `ОТ_НЕГО` | `OFF_FROM_HIM` | поле |
| `ОТ_РУДЫ` | `OFF_FROM_ORE` | поле |
| `ОТ_СПАВНЕРА` | `OFF_FROM_SPAWNER` | поле |
| `ОТ_СТЕНЫ` | `OFF_FROM_WALL` | поле |
| `ОТ_СТЕНЫ_ДО` | `OFF_FROM_WALL_TO` | поле |
| `ОТ_СТРЕЛКА` | `OFF_FROM_ARROW` | поле |
| `ОТ_СТРЕЛКА_ШАГОВ` | `OFF_FROM_ARROW_STEP` | поле |
| `ОТ_СУНДУКА` | `OFF_FROM_CHEST` | поле |
| `ОТ_ТЕБЯ` | `OFF_FROM_YOU_DAT` | поле, константа |
| `ОТ_ХОДА` | `OFF_FROM_MOVE` | поле |
| `ОТ_ЦЕНТРА` | `OFF_FROM_CENTER` | поле |
| `отM` | `offFromM` | поле |
| `отO` | `offFromO` | поле |
| `отX` | `offFromX` | поле |
| `отY` | `offFromY` | поле |
| `отбег` | `fromRuns` | метод |
| `ОТБЕГ_БЛИЖЕ` | `FROM_RUNS_NEAREST` | поле |
| `ОТБЕГ_БЛОКОВ` | `FROM_RUNS_BLOCK` | поле |
| `ОТБЕГ_ДО` | `FROM_RUNS_TO` | поле |
| `ОТБЕГ_КЛЕТОК` | `FROM_RUNS_CELL` | поле |
| `ОТБЕГ_НЕ_ЧАЩЕ` | `FROM_RUNS_NOT_OFTEN` | поле |
| `отбегВ` | `fromRunsIn` | поле |
| `отбегов` | `fromRuns2` | поле |
| `ОТБИВАЕТСЯ_БЛИЖЕ` | `FIGHTS_OFF_NEAREST` | поле |
| `отвернулся` | `fromReturn` | метод |
| `отвестиГлаза` | `fromLeadEye` | метод |
| `ответ` | `answer` | метод, поле |
| `ОТВЕТ_ЖДЁТ` | `ANSWER_WAIT` | поле |
| `ответил` | `answer2` | метод |
| `ответилНа` | `answerOnPrep` | поле |
| `ответилНет` | `answerNo2` | метод, поле |
| `ответить` | `answer2` | метод |
| `ответНеРаньше` | `answerNotEarly` | поле |
| `ответНет` | `answerNo` | метод |
| `ответПроводить` | `answerConduct` | метод, поле |
| `ответы` | `answer` | метод, поле |
| `отвечает` | `answer3` | метод |
| `отвечаетГлядя` | `answerLook` | метод |
| `отвечаю` | `answer4` | поле |
| `отвечаюВ` | `answerIn` | поле |
| `отвечаюДоехал` | `answerArrived` | поле |
| `отвечаюС` | `answerWith` | поле |
| `отВзглядаЖдать` | `offFromGazeWait` | поле |
| `отворачивается` | `turnsAway` | поле |
| `отворачиваетсяС` | `turnsAwayWith` | поле |
| `отВызывателя` | `offFromSummoner` | метод |
| `отВызывателяДаль` | `offFromSummonerFar` | поле |
| `отВызывателяНоги` | `offFromSummonerFeet` | метод |
| `отВызывателяУдар` | `offFromSummonerHit` | поле |
| `отвёл` | `ledAway` | поле |
| `ОТВЁЛ_ВЗГЛЯД` | `LED_AWAY_GAZE` | поле |
| `ОТДАЙ` | `GIVING` | поле |
| `ОТДАЙ_РУДУ` | `GIVING_ORE` | поле |
| `отдал` | `fromGave` | метод |
| `отдалСвоюВ` | `fromGaveOwnIn` | поле |
| `отдастКогдаВылезешь` | `givingWhenClimbedOut` | метод |
| `отдастСейчас` | `givingNow` | метод |
| `ОТДАТЬ` | `FROM_GIVE` | константа |
| `отдать` | `fromGive` | метод |
| `ОТДАТЬ_ИЩЕТ` | `FROM_GIVE_SEARCH` | поле |
| `отдатьМобов` | `fromGiveMob` | метод |
| `отдатьНазад` | `fromGiveBack` | метод |
| `отдатьОбратно` | `fromGiveBack` | метод |
| `отдатьС` | `fromGiveWith` | поле |
| `отдатьСнова` | `fromGiveAgain` | поле |
| `ОТДАЁТ` | `GIVES` | константа |
| `отДвери` | `offFromDoor` | метод |
| `отДелаГде` | `offFromDoesWhere` | поле |
| `отДелаГлазами` | `offFromDoesEye` | поле |
| `отДелаЖивая` | `offFromDoesAlive` | поле |
| `отДелаКто` | `offFromDoesWho` | поле |
| `ОТДОХНУЛ` | `RESTED` | поле |
| `отдыхает` | `rested` | метод, поле |
| `отдышаться` | `rested` | метод |
| `отЖара` | `offFromHeat` | поле |
| `отЗлых` | `offFromAngry` | метод |
| `отЗлыхКуда` | `offFromAngryWhereTo` | поле |
| `отЗлыхНазад` | `offFromAngryBack` | поле |
| `отЗлыхНеРаньше` | `offFromAngryNotEarly` | поле |
| `отЗлыхОт` | `offFromAngryOffFrom` | поле |
| `отЗлыхС` | `offFromAngryWith` | поле |
| `отказ` | `refusal` | метод |
| `ОТКАЗ` | `REFUSAL` | поле |
| `ОТКАЗ_В` | `REFUSAL_IN` | поле |
| `ОТКАЗ_ДОЖДЬ` | `REFUSAL_RAIN` | поле |
| `ОТКАЗ_РАЗ_В` | `REFUSAL_TIME_N_IN` | поле |
| `ОТКАЗ_УСТАЛ` | `REFUSAL_TIRED` | поле |
| `отказалВСерии` | `refusalInSeries` | поле |
| `отказалЗаМной` | `refusalBehindMe` | метод, поле |
| `отказалиПроводить` | `refusalConduct` | метод, поле |
| `ОТКОПАЛ_БЛИЖЕ` | `FROM_DIG_NEAREST` | поле |
| `откопали` | `fromDig` | метод |
| `откр` | `openShort` | поле |
| `отКраяДома` | `offFromEdgeHome` | метод |
| `отКрипера` | `offFromCreeper` | метод |
| `отКрипераНоги` | `offFromCreeperFeet` | метод |
| `открывает` | `opens` | метод |
| `открыт` | `opens` | метод, поле |
| `открыта` | `opens` | метод |
| `открытаВетка` | `opensBranch` | метод |
| `открытая` | `opens` | метод |
| `ОТКРЫТАЯ` | `OPENS` | константа |
| `ОТКРЫТАЯ_ВНИЗ` | `OPENS_DOWN` | поле |
| `ОТКРЫТАЯ_ДАЛЬ` | `OPENS_FAR` | поле |
| `открытаяВода` | `opensWater` | метод |
| `открыто` | `opens` | метод |
| `ОТКРЫТО` | `OPENS` | поле, константа |
| `ОТКРЫТО_КЛЕТОК` | `OPENS_CELL` | поле |
| `открытоНа` | `opensOnPrep` | метод |
| `открытые` | `opens2` | поле |
| `открытыйПол` | `opensFloor` | метод |
| `открытыхВВетке` | `opensInBranch` | метод |
| `открыть` | `opens2` | метод, поле |
| `открытьЕщё` | `opensStill` | метод |
| `открытьОкно` | `opensWindow` | метод |
| `открытьПапку` | `opensFolder` | метод |
| `открытьУход` | `opensDeparture` | метод |
| `откуда` | `fromWhere` | метод, поле |
| `откудаВзгляда` | `fromWhereGaze` | метод, поле |
| `откудаВидно` | `fromWhereSaw` | метод |
| `откудаЛица` | `fromWhereFaceSkin` | метод, поле |
| `откудаШаг` | `fromWhereStep` | поле |
| `ОТЛЕЖАВШЕЕСЯ` | `AGED` | поле |
| `ОТЛЕТЕЛА` | `FLEW_OFF` | поле |
| `отложен` | `deferred` | метод |
| `отложена` | `deferred` | метод |
| `отложенное` | `deferred` | метод |
| `отложено` | `deferred2` | поле |
| `отложеноКому` | `deferredWhomDat` | поле |
| `отложеноС` | `deferredWith` | поле |
| `отложены` | `deferred2` | поле |
| `ОТЛОЖИЛ` | `DEFERRED` | константа |
| `отложить` | `deferred3` | метод |
| `ОТЛОЖИТЬ` | `DEFERRED` | поле |
| `отложитьСвои` | `deferredOwn` | метод |
| `отметить` | `noteDown` | метод |
| `отметитьВход` | `noteDownEntrance` | метод |
| `отметитьПриезд` | `noteDownArrival` | метод |
| `отметки` | `mark` | поле |
| `ОТНОШЕНИЯ` | `RELATIONS` | поле |
| `отнялГолод` | `tookFromHunger` | метод, поле |
| `отнять` | `tookFrom` | метод |
| `отозвался` | `responded` | метод |
| `ОТОЙТИ` | `STEP_AWAY` | поле |
| `отойтиОтДвери` | `stepAwayOffFromDoor` | метод |
| `отОпоры` | `offFromSupport` | метод |
| `отошёл` | `stepAway` | метод |
| `ОТОШЁЛ` | `STEP_AWAY` | поле |
| `отперто` | `unlocked` | метод |
| `отпечаток` | `print` | метод |
| `отпир` | `unlock` | поле |
| `отплыть` | `sailOff` | метод |
| `отправлен` | `sent` | поле |
| `отправленКто` | `sentWho` | поле |
| `отправленСонные` | `sentDream` | поле |
| `отпрыгнуть` | `jumpOff` | метод |
| `отпускаем` | `release` | поле |
| `отпускаемВсего` | `releaseAll` | поле |
| `ОТПУСКАЕТ` | `RELEASE` | поле |
| `отпустил` | `release` | метод |
| `ОТПУСТИЛ_НА_БЕГУ` | `RELEASE_ON_PREP_RUN` | поле |
| `отпустилВ` | `releaseIn` | поле |
| `отпустить` | `release2` | метод |
| `ОТПУСТИТЬ_ВНИЗ` | `RELEASE_DOWN` | поле |
| `ОТПУСТИТЬ_ДАЛЬ` | `RELEASE_FAR` | поле |
| `ОТПУСТИТЬ_ТИКОВ` | `RELEASE_TICK` | поле |
| `отпуститьВзгляд` | `releaseGaze` | метод |
| `отпуститьГлаза` | `releaseEye` | метод |
| `отпуститьРубку` | `releaseChoppedWood` | метод |
| `отпущен` | `release2` | метод, поле |
| `ОТРАВА` | `POISON` | поле |
| `ОТСКОК` | `BOUNCE` | поле |
| `отскок` | `bounce` | метод |
| `ОТСКОК_ТИКОВ` | `BOUNCE_TICK` | поле |
| `отскокВ` | `bounceIn` | поле |
| `отскокДо` | `bounceTo` | поле |
| `отскокКуда` | `bounceWhereTo` | поле |
| `отскокСказанПро` | `bounceWillSayAboutIt` | поле |
| `отскокСказать` | `bounceSay` | метод |
| `отскочить` | `bounce` | метод |
| `ОТСТАЛ` | `LAGGED` | поле |
| `отстал` | `lagged` | метод |
| `ОТСТАЛ_ДАЛЬ` | `LAGGED_FAR` | поле |
| `ОТСТАЛ_ПОМНИТ` | `LAGGED_REMEMBERS` | поле |
| `ОТСТАЛ_ТИКОВ` | `LAGGED_TICK` | поле |
| `отстали` | `lagged` | метод |
| `отсталС` | `laggedWith` | поле |
| `отСтены` | `offFromWall` | метод |
| `ОТСТУПАЛ` | `RETREAT` | поле |
| `ОТСТУПИТЬ` | `RETREAT2` | поле |
| `отступитьОтБлока` | `retreatOffFromBlock` | метод |
| `отсюда` | `fromHere` | метод |
| `отТебя` | `offFromYouDat` | метод |
| `оттолкнуть` | `pushOff` | метод |
| `ОТТОЛКНУТЬ_КАЖДЫЕ` | `PUSH_OFF_EVERY` | поле |
| `ОТТОЛКНУТЬ_РАЗ` | `PUSH_OFF_TIME_N` | поле |
| `отТолпы` | `offFromCrowd` | метод |
| `ОТХОД` | `LEAVING` | поле |
| `отходит` | `leaving` | метод, поле |
| `отходитКуда` | `leavingWhereTo` | поле |
| `отходитОтВызывателя` | `leavingOffFromSummoner` | метод |
| `отходитТиков` | `leavingTick` | поле |
| `ОТХОДИТЬ` | `LEAVING` | поле |
| `отШеи` | `offFromNeck` | поле |
| `ОХОТА` | `HUNT` | поле, константа |
| `охота` | `hunt` | метод |
| `ОХОТА_ВЕРХ_ДО` | `HUNT_TOP_TO` | поле |
| `ОХОТА_ВЕРХ_ОТ` | `HUNT_TOP_OFF_FROM` | поле |
| `ОХОТА_ЩЕЛЬ` | `HUNT_GAP_N` | поле |
| `охотаДальше` | `huntFar` | метод |
| `охотаСила` | `huntStrength` | метод |
| `охотаЧья` | `huntWhose` | поле |
| `охотился` | `hunt2` | поле |
| `охотится` | `hunt` | метод |
| `оценить` | `rate` | метод |
| `оценка` | `rate` | метод, поле |
| `ОЧЕНЬ_ГОЛОДЕН` | `VERY_HUNGER` | поле |
| `очередь` | `queue` | метод, поле |
| `очистить` | `clearAway` | метод |
| `очки` | `points` | метод, поле |
| `очкиБориВзято` | `pointsBoryaTake` | поле |
| `очкиБориПоказано` | `pointsBoryaShow` | поле |
| `очкиБоя` | `pointsFear` | поле |
| `очкиБрони` | `pointsArmor` | метод |
| `очкиМеча` | `pointsSword` | метод |
| `очкиШахты` | `pointsMine` | поле |
| `очкоБори` | `pointsBorya` | метод |
| `очкоВетки` | `pointsBranch` | метод |
| `очкоСадаПосле` | `pointsGardenAfter` | поле |
| `очкоСтадаПосле` | `pointsHerdAfter` | поле |
| `очнись` | `wakeUp` | метод |
| `ОЧНУЛСЯ` | `WAKE_UP` | поле |
| `очнулсяОтУдара` | `wakeUpOffFromHit` | поле |
| `очнуться` | `wakeUp` | метод |
| `ОШ` | `OSH` | поле |
| `ошейник` | `collar` | метод |
| `ОШЕЙНИК` | `COLLAR` | поле |
| `ошейникПовышения` | `collarPromotion` | метод |
| `п` | `p` | поле |
| `П10` | `P_10` | поле |
| `П11` | `P_11` | поле |
| `П14` | `P_14` | поле |
| `П18` | `P_18` | поле |
| `П24` | `P_24` | поле |
| `П25` | `P_25` | поле |
| `П3` | `P_3` | поле |
| `П4` | `P_4` | поле |
| `П5` | `P_5` | поле |
| `П6` | `P_6` | поле |
| `П7` | `P_7` | поле |
| `П8` | `P_8` | поле |
| `П9` | `P_9` | поле |
| `П_X1` | `P_X1` | поле |
| `П_X2` | `P_X2` | поле |
| `падает` | `falls` | метод, поле |
| `ПАДАЕТ_ДОЛЬШЕ` | `FALLS_LONG` | поле |
| `ПАДАТЬ` | `FALLS` | поле |
| `падать` | `falls` | метод |
| `ПАДАЮ` | `FALLS` | поле |
| `падают` | `falls` | поле |
| `падение` | `falls` | поле |
| `палка` | `stick` | метод |
| `палок` | `stick` | метод, поле |
| `палокДоКрафта` | `stickToCraft` | поле |
| `память` | `memory` | метод |
| `ПАНЕЛИ` | `PANEL` | константа |
| `ПАПКА` | `FOLDER` | поле |
| `папка` | `folder` | метод, поле |
| `папкаЛи` | `folderWhether` | метод |
| `парГотово` | `steamReady` | поле |
| `парная` | `paired` | метод |
| `ПАСХАЛКА` | `EASTER_EGG` | поле |
| `ПАСХАЛКА2` | `EASTER_EGG_2` | поле |
| `ПАСХАЛКА2_С` | `EASTER_EGG_2_WITH` | поле |
| `ПАСХАЛКА_МС` | `EASTER_EGG_MS` | поле |
| `ПАСХАЛКА_НАЧАЛО2` | `EASTER_EGG_START_2` | поле |
| `ПАСХАЛКА_С` | `EASTER_EGG_WITH` | поле |
| `ПАСХАЛКА_ШИРЕ` | `EASTER_EGG_WIDTH` | поле |
| `ПАУЗА` | `PAUSE` | поле |
| `пауза` | `pause` | поле |
| `ПАУЗА_БОЯ` | `PAUSE_FEAR` | поле |
| `ПАУЗА_ДО` | `PAUSE_TO` | поле |
| `ПАУЗА_ДРАКИ` | `PAUSE_BRAWL` | поле |
| `ПАУЗА_МАКС` | `PAUSE_MAX` | поле |
| `ПАУЗА_МИН` | `PAUSE_MIN` | поле |
| `ПАУЗА_ОТ` | `PAUSE_OFF_FROM` | поле |
| `паузаБоя` | `pauseFear` | метод |
| `паузаДействия` | `pauseActions` | метод |
| `паузаДо` | `pauseTo` | поле |
| `паузаДраки` | `pauseBrawl` | метод |
| `паузаПередСледующей` | `pauseBeforeNext` | метод |
| `паутина` | `spider` | метод, поле |
| `ПАУТИНА` | `SPIDER` | поле |
| `ПАУТИНА_РАЗ_В` | `SPIDER_TIME_N_IN` | поле |
| `паутинаВ` | `spiderIn` | поле |
| `пачка` | `batch` | метод, поле |
| `первая` | `first` | метод, поле |
| `ПЕРВАЯ` | `FIRST` | поле, константа |
| `ПЕРВАЯ_БРОНЯ` | `FIRST_ARMOR` | поле |
| `ПЕРВАЯ_НЕ_МЕНЬШЕ` | `FIRST_NOT_FEW` | поле |
| `ПЕРВАЯ_СИДИТ` | `FIRST_SID` | поле |
| `ПЕРВАЯ_ФРАЗА` | `FIRST_PHRASE` | поле |
| `перваяБыла` | `firstWas` | метод |
| `перваяСказана` | `firstWillSay` | метод |
| `ПЕРВОЕ_БЕЗ_ОКНА_МС` | `FIRST_WITHOUT_WINDOW_MS` | поле |
| `ПЕРВОЕ_ЖДЁТ_МС` | `FIRST_WAIT_MS` | поле |
| `первоеЖелезо` | `firstIron` | метод, поле |
| `первоеЖелезоСказано` | `firstIronSaid` | метод |
| `первоеКопаниеБыло` | `firstDigWas` | метод |
| `первоеКопаниеЖдёт` | `firstDigWait` | поле |
| `первоеКопаниеЖдётСМс` | `firstDigWaitSms` | поле |
| `первоеКопаниеМожно` | `firstDigMay` | метод |
| `первойЖдёт` | `firstWait` | поле |
| `первуюОставить` | `firstLeftBehind` | метод |
| `ПЕРВЫЕ` | `FIRST` | поле |
| `ПЕРВЫЕ_ДНИ` | `FIRST_BOTTOM` | поле |
| `первыеБыли` | `firstWas2` | метод |
| `первыеДни` | `firstBottom` | метод |
| `первыеДниНаСтенде` | `firstBottomOnPrepWall` | поле |
| `первыеМинутыНаСтенде` | `firstMinuteOnPrepWall` | поле |
| `первыеРуды` | `firstOre` | метод, поле |
| `первый` | `first` | метод, поле |
| `первыйВМешке` | `firstInSack` | метод |
| `первыйЛазурит` | `firstLapis` | метод, поле |
| `первыйЛазуритСказан` | `firstLapisWillSay` | метод |
| `первыйУголь` | `firstCoal` | метод, поле |
| `первыйУгольСказан` | `firstCoalWillSay` | метод |
| `перевестиВ` | `againLeadIn` | поле |
| `ПЕРЕВОДИТ` | `TRANSLATION` | поле |
| `ПЕРЕВОДИТ_ЧЕРЕЗ` | `TRANSLATION_ACROSS_PREP` | поле |
| `перевёлВ` | `translationIn` | поле |
| `ПЕРЕГОН` | `DRIVE` | поле |
| `ПЕРЕД` | `BEFORE` | константа |
| `ПЕРЕД_ВОДОЙ` | `BEFORE_WATER` | поле |
| `передВодой` | `beforeWater` | поле |
| `передГлазами` | `beforeEye` | метод |
| `передДракой` | `beforeBrawl` | метод |
| `передышка` | `breather` | метод |
| `ПЕРЕЕЗД` | `MOVE_HOUSE` | поле, константа |
| `переехало` | `moveHouse` | метод, поле |
| `переждать` | `againWait` | метод |
| `ПЕРЕЖДАТЬ` | `AGAIN_WAIT` | поле |
| `ПЕРЕЖДАТЬ_ДО` | `AGAIN_WAIT_TO` | поле |
| `ПЕРЕЖДАТЬ_ОТ` | `AGAIN_WAIT_OFF_FROM` | поле |
| `пережидает` | `waitsOut` | метод |
| `пережидатьС` | `waitsOutWith` | поле |
| `пережидаю` | `waitsOut` | поле |
| `перейти` | `cross` | метод |
| `ПЕРЕКЛЮЧЕНИЕ` | `SWITCH` | поле |
| `ПЕРЕКЛЮЧЕНИЕ_ЗА_СПИНОЙ` | `SWITCH_BEHIND_BACK_N` | поле |
| `переключилВ` | `againKeyIn` | поле |
| `переключить` | `againKey` | метод |
| `переложил` | `movedOver` | поле |
| `переложить` | `movedOver` | метод |
| `ПЕРЕЛЁТ` | `FLIGHT` | поле |
| `перемен` | `changes` | метод, поле |
| `переменБыло` | `changesWas` | поле |
| `переменДля` | `changesFor` | поле |
| `перемешать` | `shuffle` | метод |
| `перенести` | `againCarry` | метод |
| `перенестиВниз` | `againCarryDown` | метод |
| `перенестись` | `transfer` | метод |
| `ПЕРЕНОС` | `TRANSFER` | поле |
| `перенос` | `transfer` | метод |
| `ПЕРЕНОСОВ` | `TRANSFER2` | поле |
| `переносов` | `transfer` | поле |
| `ПЕРЕНЁС` | `TRANSFER` | поле |
| `ПЕРЕПАД` | `DROP_OFF` | поле |
| `ПЕРЕПОСЛАТЬ` | `RESEND` | поле |
| `ПЕРЕПОСЛАТЬ_ДАЛЬШЕ` | `RESEND_FAR` | поле |
| `ПЕРЕРЫВ` | `BREAK_TIME` | поле |
| `ПЕРЕРЫВ_ЗА_МНОЙ` | `BREAK_TIME_BEHIND_ME` | поле |
| `пересекаются` | `intersect` | метод |
| `пересеклись` | `intersect` | метод |
| `ПЕРЕСМОТР` | `AGAIN_LOOK` | поле |
| `перестать` | `stopDoing` | метод |
| `ПЕРЕСТРОИТЬ` | `REBUILD` | поле |
| `пересчитать` | `recount` | метод |
| `ПЕРЕСЧЁТ` | `RECOUNT` | поле |
| `ПЕРЕСЧЁТ_В_КРУГЕ` | `RECOUNT_IN_CIRCLE` | поле |
| `пересчётов` | `recount` | поле |
| `перецелиться` | `reaim` | метод |
| `ПЕРИОД` | `PERIOD` | поле |
| `печка` | `furnace` | метод, поле |
| `ПЕЧКА` | `FURNACE` | константа |
| `ПЕЧКА_ВЕРНИ_РУДУ` | `FURNACE_RETURN_ORE` | поле |
| `ПЕЧКА_ВЕРНИ_СЛИТКИ` | `FURNACE_RETURN_INGOT` | поле |
| `ПЕЧКА_ВЕРНИ_ТОПЛИВО` | `FURNACE_RETURN_FUEL` | поле |
| `ПЕЧКА_ВЕРНУЛ` | `FURNACE_RETURN` | поле |
| `ПЕЧКА_ГДЕ` | `FURNACE_WHERE` | поле |
| `ПЕЧКА_ГДЕ_ХОЧЕШЬ` | `FURNACE_WHERE_WANTED` | поле |
| `ПЕЧКА_ДРОВА_ЗЛЮСЬ` | `FURNACE_FIREWOOD_ANGRY` | поле |
| `ПЕЧКА_ЖДЁТ` | `FURNACE_WAIT` | поле |
| `ПЕЧКА_ЗЛЮСЬ` | `FURNACE_ANGRY` | поле |
| `ПЕЧКА_КАМЕНЬ` | `FURNACE_STONE` | константа |
| `ПЕЧКА_КАМЕНЬ_ДАЙ` | `FURNACE_STONE_GIVE` | поле |
| `ПЕЧКА_КАМЕНЬ_МАЛО` | `FURNACE_STONE_FEW` | поле |
| `ПЕЧКА_КАМЕНЬ_СПАСИБО` | `FURNACE_STONE_THANKS` | поле |
| `ПЕЧКА_ПОКАЖУ` | `FURNACE_SHOW` | поле |
| `ПЕЧКА_ПОСТАВИЛ` | `FURNACE_SET_DOWN` | поле |
| `ПЕЧКА_СЛОМАЛ` | `FURNACE_BROKE` | поле |
| `ПЕЧКА_ТОПЛИВО` | `FURNACE_FUEL` | поле |
| `печкаДома` | `furnaceHome` | метод |
| `ПЕЧКИ` | `FURNACE` | поле |
| `печкуДелать` | `furnaceDoes` | метод |
| `печкуСломали` | `furnaceBroke` | метод |
| `печкуСтавить` | `furnacePlaces` | метод |
| `печь` | `furnace` | метод, поле |
| `ПЕЧЬ` | `FURNACE` | константа |
| `ПЕШКОМ` | `ON_FOOT` | поле |
| `пешком` | `onFoot` | метод, поле |
| `ПЕШКОМ_ВНИЗ` | `ON_FOOT_DOWN` | поле |
| `ПЕШКОМ_ДАЛЬ` | `ON_FOOT_FAR` | поле |
| `ПЕШКОМ_КЛЕТОК` | `ON_FOOT_CELL` | поле |
| `ПЕШКОМ_РАЗ_В` | `ON_FOOT_TIME_N_IN` | поле |
| `ПЕШКОМ_ШАГОВ` | `ON_FOOT_STEP` | поле |
| `пешкомКТебе` | `onFootTowardYou` | метод |
| `пешкомНет` | `onFootNo` | поле |
| `пешкомНетОткуда` | `onFootNoFromWhere` | поле |
| `пешкомПослан` | `onFootSentOff` | поле |
| `пешкомПослеСмерти` | `onFootAfterDeaths` | метод, поле |
| `ПЕЩЕРА` | `CAVE` | поле, константа |
| `пещера` | `cave` | метод |
| `ПЕЩЕРА_НЕ_БЛИЖЕ` | `CAVE_NOT_NEAREST` | поле |
| `ПЕЩЕРЫ` | `CAVE` | поле |
| `пещеры` | `cave` | метод |
| `пикселейНаТочку` | `pixelsOnPrepPoint` | метод |
| `пикселиБлеска` | `pixelsShine` | поле |
| `ПИКСЕЛЬ` | `PIXELS` | поле |
| `писатель` | `writer` | метод, поле |
| `писательКлиента` | `writerClient` | метод, поле |
| `писать` | `writer2` | метод |
| `ПИСАТЬ_ВЗГЛЯД` | `WRITER_GAZE` | поле |
| `ПИШЕМ` | `WRITER` | поле |
| `пишемТиков` | `writerTick` | поле |
| `пишет` | `writer3` | метод |
| `пкс` | `pks` | метод |
| `плав` | `swim` | поле |
| `ПЛАВ_ЖДЁТ` | `SWIM_WAIT` | поле |
| `ПЛАВ_НА_ЖИВОМ` | `SWIM_ON_PREP_ALIVE` | поле |
| `ПЛАВ_ПАУЗА` | `SWIM_PAUSE` | поле |
| `ПЛАВ_РАЗМАХ` | `SWIM_SPAN` | поле |
| `ПЛАВ_СКОРОСТЬ` | `SWIM_SPEED` | поле |
| `плавает` | `swim` | поле |
| `плавалО` | `swimAbout` | поле |
| `плавание` | `swim2` | метод |
| `плаваниеВбок` | `swimAside2` | метод |
| `плаваниеВвысь` | `swimAloft2` | метод |
| `плаваниеКогда` | `swimWhen` | поле |
| `плавВбок` | `swimAside` | поле |
| `плавВвысь` | `swimAloft` | поле |
| `плавильня` | `smelter` | поле |
| `плавит` | `smelter2` | метод, поле |
| `ПЛАВИТ` | `SMELTER` | константа |
| `плавить` | `smelter3` | метод |
| `плавно` | `smooth` | метод |
| `плавЦель` | `swimGoals` | поле |
| `плавЦельВбок` | `swimGoalsAside` | поле |
| `плавЦельВвысь` | `swimGoalsAloft` | поле |
| `план` | `plan` | метод, поле |
| `ПЛАН_КАЖДЫЕ` | `PLAN_EVERY` | поле |
| `планДо` | `planTo` | поле |
| `ПЛЕЧО_ДО` | `SHOULDER_TO` | поле |
| `ПЛЕЧО_ОТ` | `SHOULDER_OFF_FROM` | поле |
| `ПЛИТА` | `SLAB` | поле |
| `ПЛОД` | `FRUIT` | константа |
| `плохая` | `bad` | метод |
| `плохие` | `bad` | метод, поле |
| `плохиеМеста` | `badPlace` | поле |
| `ПЛОХИХ` | `BAD` | поле |
| `плохих` | `bad` | поле |
| `плохоГде` | `badWhere` | поле |
| `плохое` | `bad` | метод |
| `ПЛОХОЕ` | `BAD` | поле |
| `плохоеМесто` | `badPlace2` | метод |
| `плохоеУВхода` | `badEntrance` | метод |
| `плохоПочему` | `badWhySo` | поле |
| `площадка` | `platform` | метод, поле |
| `ПЛОЩАДКА` | `PLATFORM` | поле, константа |
| `площадкаНоры` | `platformBurrow` | метод |
| `площадь` | `area` | поле |
| `плывётПоДелу` | `swimAlongDoes` | метод |
| `плывётСТобой` | `swimWithYou` | метод |
| `ПЛЫТЬ` | `SWIM` | поле |
| `плюс` | `plus` | метод |
| `плюсВместе` | `plusInPlace` | метод |
| `плюсОчко` | `plusPoints` | метод |
| `плюсРуда` | `plusOre` | метод |
| `плюсУровень` | `plusLevelN` | метод |
| `ПЛЮХ` | `SPLASH_IN` | поле |
| `плюхнулся` | `splashIn` | метод |
| `плюхов` | `splashIn2` | метод, поле |
| `ПО_ВОЗДУХУ` | `ALONG_AIR` | поле |
| `ПО_ВЫСОТЕ` | `ALONG_HEIGHT` | поле |
| `ПО_ДОРОГЕ_НЕ_РАНЬШЕ` | `ALONG_ROAD_NOT_EARLY` | поле |
| `ПО_ЗЕМЛЕ_ДАЛЬШЕ` | `ALONG_GROUND_FAR` | поле |
| `ПО_РАБОТЕ` | `ALONG_WORK` | поле |
| `ПО_УМОЛЧАНИЮ` | `ALONG_DEFAULT` | поле |
| `победил` | `victory` | метод |
| `побил` | `alongBeat` | метод |
| `поблагодарилЗа` | `thankedBehind` | поле |
| `поближе` | `alongNearest` | метод |
| `побыть` | `stayABit` | метод |
| `пов` | `pov` | поле |
| `ПОВАДКИ` | `HABITS` | поле |
| `повадки` | `habits` | поле |
| `ПОВЕРНУЛСЯ` | `ALONG_RETURN` | поле |
| `повернуться` | `alongReturn` | метод |
| `ПОВЕРНУТЬСЯ` | `ALONG_RETURN` | поле, константа |
| `поверх` | `alongTop` | метод |
| `поверху` | `alongTop` | метод |
| `повести` | `alongLead` | метод |
| `ПОВОДОК` | `LEASH` | поле |
| `ПОВОДОК_ПЕРВЫЕ_ДНИ` | `LEASH_FIRST_BOTTOM` | поле |
| `ПОВОДОК_ТРЕНИРОВКА` | `LEASH_TRAINING` | поле |
| `поворачивается` | `turns` | метод |
| `поворот` | `turns` | метод, поле |
| `ПОВОРОТ` | `TURNS` | поле, константа |
| `ПОВОРОТ_ДО` | `TURNS_TO` | поле |
| `ПОВОРОТ_ДОЛЬШЕ` | `TURNS_LONG` | поле |
| `ПОВОРОТ_ОТ` | `TURNS_OFF_FROM` | поле |
| `поворотТиков` | `turnsTick` | поле |
| `повороты` | `turns` | метод |
| `повысить` | `raise` | метод |
| `повышения` | `promotion` | поле |
| `повёрнут` | `turns` | метод |
| `повёрнутый` | `turns` | метод |
| `погасить` | `extinguish` | метод |
| `погиб` | `perished` | метод, поле |
| `ПОГИБ` | `PERISHED` | поле |
| `погибнуть` | `perished2` | метод |
| `ПОГЛАЗЕТЬ` | `ALONG_EYE` | поле |
| `поглядеть` | `alongLook` | поле |
| `ПОГЛЯДЕТЬ` | `ALONG_LOOK` | поле |
| `ПОГЛЯДЕТЬ_ДО` | `ALONG_LOOK_TO` | поле |
| `ПОГЛЯДЕТЬ_ОТ` | `ALONG_LOOK_OFF_FROM` | поле |
| `ПОГЛЯДЫВАЕТ_НА` | `GLANCES_ON_PREP` | поле |
| `ПОГЛЯДЫВАЕТ_ПАУЗА` | `GLANCES_PAUSE` | поле |
| `поглядываетНа` | `glancesOnPrep` | поле |
| `поглядываетС` | `glancesWith` | поле |
| `ПОГЛЯДЫВАТЬ` | `GLANCES` | поле |
| `поглядывать` | `glances` | метод |
| `погода` | `weather` | метод, поле |
| `погодаТебе` | `weatherYouDat` | метод |
| `под` | `under` | метод, поле |
| `ПОД_ДОЖДЁМ_ДАЛЬ` | `UNDER_RAIN_FAR` | поле |
| `ПОД_ДОЖДЁМ_ПОПЫТОК` | `UNDER_RAIN_ATTEMPTS` | поле |
| `ПОД_ЗЕМЛЁЙ` | `UNDER_GROUND` | поле |
| `ПОД_ЗЕМЛЁЙ_К_ТЕБЕ` | `UNDER_GROUND_TOWARD_YOU_DAT` | поле |
| `ПОД_КРОВАТЬ` | `UNDER_BED` | поле |
| `ПОД_МАКУШКОЙ` | `UNDER_CROWN` | поле |
| `ПОД_НОГАМИ` | `UNDER_FEET` | поле |
| `ПОД_НОГИ_БЛИЖЕ` | `UNDER_FEET_NEAREST` | поле |
| `ПОД_НОГИ_ДАЛЬШЕ` | `UNDER_FEET_FAR` | поле |
| `ПОД_НОГИ_ДО` | `UNDER_FEET_TO` | поле |
| `ПОД_НОГИ_ЖДАТЬ` | `UNDER_FEET_WAIT` | поле |
| `ПОД_НОГИ_ОТ` | `UNDER_FEET_OFF_FROM` | поле |
| `ПОД_ПОЛЕМ` | `UNDER_FLOOR` | поле |
| `ПОД_СЕБЯ` | `UNDER_ONESELF` | поле |
| `ПОД_СЕБЯ_БЫСТРО` | `UNDER_ONESELF_FAST` | поле |
| `ПОД_СТРУЁЙ` | `UNDER_TRICKLE` | поле |
| `ПОДАЛЬШЕ` | `ALONG_FAR` | поле, константа |
| `ПОДАЛЬШЕ_ВВЕРХ` | `ALONG_FAR_UP` | поле |
| `ПОДАЛЬШЕ_ДО` | `ALONG_FAR_TO` | поле |
| `ПОДАЛЬШЕ_ОТ` | `ALONG_FAR_OFF_FROM` | поле |
| `ПОДАРКИ` | `GIFT` | поле |
| `подарки` | `gift` | метод |
| `подарок` | `gift2` | метод, поле |
| `ПОДАРОК` | `GIFT` | константа |
| `ПОДАРОК_ЗАНЯТ` | `GIFT_OCCUPIED` | поле |
| `ПОДАРОК_МНОГО` | `GIFT_MANY` | поле |
| `ПОДАРОК_НЕКУДА` | `GIFT_NOWHERE` | поле |
| `ПОДАРОК_ПОЧТИ` | `GIFT_ALMOST` | поле |
| `ПОДАРОК_УДОЧКА` | `GIFT_ROD_N` | поле |
| `подарокКирки` | `giftPickaxe` | метод |
| `подарокЛук` | `giftBow` | метод |
| `ПОДБИРАЕТ` | `PICKS_UP` | константа |
| `ПОДБИРАТЬ` | `PICKS_UP` | поле |
| `подбирать` | `picksUp` | метод |
| `подбираюДо` | `picksUpTo` | поле |
| `подбор` | `picksUp` | метод |
| `подготовитьБлеск` | `underReadyShine` | метод |
| `подДеревом` | `underTree` | метод |
| `подДождь` | `underRain` | поле |
| `подДождём` | `underRain` | метод, поле |
| `подДождёмКлетка` | `underRainCell` | метод |
| `подержатьИВернуть` | `alongHoldAndReturn` | метод |
| `поджечь` | `setFire` | метод |
| `поджечьНадолго` | `setFireForLong` | метод |
| `поджёг` | `setFire` | поле |
| `ПОДЗЕМЕЛЬЕ` | `CAVE` | поле |
| `подЗемлёй` | `underGround` | метод, поле |
| `подЗемлёйКопает` | `underGroundDig` | метод, поле |
| `подЗемлёйКопатьЕсть` | `underGroundDigExists` | метод |
| `подземный` | `cave` | метод |
| `подключить` | `underKey` | метод |
| `подКровать` | `underBed` | метод |
| `подКрышей` | `underRoof` | метод |
| `подЛиствой` | `underLeaf` | метод |
| `подложил` | `slippedUnder` | поле |
| `ПОДЛОЖИТЬ` | `SLIPPED_UNDER` | поле |
| `подЛозой` | `underVine` | метод |
| `подмести` | `underPlace` | метод |
| `подНавесом` | `underCanopy` | метод |
| `поднимаетС` | `liftsWith` | поле |
| `подНоги` | `underFeet` | метод |
| `поднята` | `lifts` | поле |
| `поднятаВ` | `liftsIn` | поле |
| `поднять` | `lifts` | метод |
| `ПОДНЯТЬ_ДАЛЬ` | `LIFTS_FAR` | поле |
| `ПОДНЯТЬ_ТИКОВ` | `LIFTS_TICK` | поле |
| `поднятьЩит` | `liftsShield` | метод |
| `подобрал` | `pickedUp` | метод, поле |
| `ПОДОБРАЛ_ТЫ` | `PICKED_UP_YOU` | поле |
| `подобранное` | `picksUp` | метод |
| `подобрано` | `picksUp` | метод, поле |
| `подобрать` | `underBack` | метод |
| `ПОДОБРАТЬ` | `UNDER_BACK` | константа |
| `подобратьСЗемли` | `underBackWithGround` | метод |
| `ПОДОЖДАТЬ` | `WAIT_A_BIT` | поле |
| `подождиМеня` | `waitABitMe` | метод |
| `подождуСказал` | `waitABitWillSay` | поле |
| `ПОДОЙДЁШЬ_БЛИЖЕ` | `YOU_WILL_COME_NEAREST` | поле |
| `подойдёшьВид` | `youWillComeKind` | поле |
| `подойдёшьДо` | `youWillComeTo` | поле |
| `подойдёшьКому` | `youWillComeWhomDat` | поле |
| `ПОДОЙТИ` | `ALONG_WILL_REACH` | поле |
| `подойти` | `alongWillReach` | метод |
| `подойтиРаз` | `alongWillReachTimeN` | метод |
| `ПОДОШЁЛ` | `ALONG_STEPPED_TO` | поле |
| `ПОДПИСЬ` | `SIGNATURE` | поле |
| `подпись` | `signature` | метод |
| `подпорки` | `props` | поле |
| `подПрицелом` | `underSight` | метод |
| `ПОДРАСТАЕТ` | `GROWS_UP` | поле |
| `ПОДРОБНО` | `IN_DETAIL` | поле |
| `ПОДРУЧНОЕ` | `HANDY` | константа |
| `подряд` | `inARow` | поле |
| `ПОДСВЕТКА` | `GLOW` | поле |
| `подСебя` | `underOneself` | поле |
| `подсказка` | `hintText` | метод |
| `ПОДСКАЗКА_МС` | `HINT_TEXT_MS` | поле |
| `подсказкаС` | `hintTextWith` | поле |
| `подставить` | `putUnder` | метод |
| `ПОДСТАВИТЬ` | `PUT_UNDER` | поле |
| `подставка` | `putUnder` | метод |
| `подСталактитом` | `underStalactite` | метод |
| `подСтрелы` | `underArrow` | метод |
| `подСтрую` | `underTrickle` | метод |
| `подСтруёй` | `underTrickle` | метод |
| `подСтруёйБезРаботы` | `underTrickleWithoutWork` | метод |
| `подТобой` | `underByYou` | метод |
| `подходил` | `approach` | поле |
| `подходит` | `approach2` | метод |
| `ПОДХОДИТ_ЗА` | `APPROACH_BEHIND` | поле |
| `ПОДХОДИТ_НА` | `APPROACH_ON_PREP` | поле |
| `подходитДолгу` | `approachDebt` | метод |
| `подъём` | `lifts2` | метод, поле |
| `ПОДЪЁМ` | `LIFTS` | поле |
| `ПОДЪЁМ_МС` | `LIFTS_MS` | поле |
| `ПОДЪЁМ_С` | `LIFTS_WITH` | поле |
| `поел` | `ate` | метод |
| `ПОЕЛ_РЯДОМ` | `ATE_NEARBY` | поле |
| `поелСКнопки` | `ateWithButton` | метод, поле |
| `пожелал` | `wished` | поле |
| `пожелать` | `wished2` | метод |
| `ПОЖЕЛАТЬ_РЯДОМ` | `WISHED_NEARBY` | поле |
| `позади` | `behindUs` | поле |
| `позвал` | `calledOver` | метод |
| `поздороваться` | `greet` | метод, поле |
| `поЗемле` | `alongGround` | метод, поле |
| `позже` | `later` | поле |
| `позиция` | `position` | поле |
| `поиск` | `searching` | поле |
| `ПОИСКАТЬ_СНОВА` | `SEARCHING_AGAIN` | поле |
| `поискДальше` | `searchingFar` | поле |
| `пойти` | `iWillGo` | метод |
| `ПОКА` | `FOR_NOW` | поле |
| `ПОКА_ТАК` | `FOR_NOW_SO` | поле |
| `ПОКАЖИ_МЕСТО` | `SHOW_PLACE` | поле |
| `ПОКАЖУ` | `SHOW` | поле |
| `показ` | `show` | метод, поле |
| `ПОКАЗ` | `SHOW` | поле |
| `показал` | `show` | метод, поле |
| `показалУровень` | `showLevelN` | метод |
| `показан` | `show` | поле |
| `показаннаяСтупень` | `shownTier` | метод |
| `ПОКАЗАННЫХ` | `SHOW` | поле |
| `ПОКАЗАНО` | `SHOW` | поле |
| `показано` | `show2` | метод, поле |
| `показать` | `show2` | метод |
| `ПОКАЗАТЬ` | `SHOW` | константа |
| `показатьКирку` | `showPickaxe` | метод |
| `показатьСтупень` | `showTier` | метод |
| `показГоден` | `showFit` | метод |
| `показЖдёт` | `showWait` | метод |
| `показКончен` | `showEnded` | метод |
| `показная` | `show3` | метод |
| `показСтенки` | `showWall` | метод, поле |
| `показУзлы` | `showNode` | метод, поле |
| `показывает` | `show3` | метод, поле |
| `показывать` | `show2` | метод |
| `покаТак` | `forNowSo` | метод |
| `покой` | `calm` | поле |
| `покойМеча` | `calmSword` | метод |
| `покормилПервого` | `alongFodderFirst` | поле |
| `пол` | `floor` | метод, поле |
| `ПОЛ` | `FLOOR` | поле |
| `ПОЛ_БЛОК` | `FLOOR_BLOCK` | поле |
| `ПОЛ_ГОДНО` | `FLOOR_FIT` | поле |
| `ПОЛ_ИТОГ` | `FLOOR_RESULT` | поле |
| `ПОЛ_НЕ_ДОЛЬШЕ` | `FLOOR_NOT_LONG` | поле |
| `ПОЛ_НИЖЕ` | `FLOOR_LOWER` | поле |
| `полВыбит` | `floorKnockedOut` | поле |
| `поле` | `floor` | метод, поле |
| `ПОЛЕ` | `FLOOR` | поле |
| `ПОЛЕ_X` | `FLOOR_X` | поле |
| `ПОЛЕ_Z` | `FLOOR_Z` | поле |
| `ПОЛЕ_ЗОМБИ` | `FLOOR_ZOMBIE` | поле |
| `полегку` | `gently` | поле |
| `ПОЛЕГКУ` | `GENTLY` | поле |
| `ПОЛЕГКУ_ВЯЗКО` | `GENTLY_STICKY` | поле |
| `ПОЛЕЗ` | `USEFUL` | поле |
| `полезное` | `useful` | метод |
| `полеКармана` | `floorPocket` | метод |
| `поЛестнице` | `alongLadder` | поле |
| `поЛинии` | `alongLine` | поле |
| `ПОЛКА` | `SHELF` | поле |
| `полки` | `shelf` | поле |
| `ПОЛНО` | `FULL` | поле |
| `полНомер` | `floorNumber` | поле |
| `полный` | `full` | метод |
| `положен` | `placed` | поле |
| `положено` | `placed` | поле |
| `положил` | `placed` | метод, поле |
| `положилРуды` | `placedOre` | метод |
| `положилТопливо` | `placedFuel` | метод |
| `положить` | `placed2` | метод |
| `ПОЛОЖИТЬ` | `PLACED` | константа |
| `положитьВещь` | `placedThing` | метод |
| `положитьДерево` | `placedTree` | метод |
| `положитьДроп` | `placedDrop` | метод |
| `положитьРуду` | `placedOre` | метод |
| `положитьРядом` | `placedNearby` | метод |
| `ПОЛОСА` | `STRIPE` | поле |
| `полоса` | `stripe` | метод |
| `ПОЛОСА_НИЗ` | `STRIPE_LOWER` | поле |
| `ПОЛОСКА` | `STRIPE` | поле |
| `ПОЛОСЫ_Y1` | `STRIPE_Y1` | поле |
| `ПОЛОСЫ_Y2` | `STRIPE_Y2` | поле |
| `полосыВыхода` | `stripeExit` | метод |
| `полПровалится` | `floorWillFall` | метод |
| `полС` | `floorWith` | поле |
| `полСтавилВ` | `floorPlacesIn` | поле |
| `ПОЛУ_ВРЫТЫЙ` | `SEMI_BURIED` | константа |
| `полуврытый` | `semi` | метод |
| `ПОЛУРАСПАД` | `SEMI` | поле |
| `получено` | `received` | метод, поле |
| `полы` | `floor2` | поле |
| `полёт` | `flight` | метод, поле |
| `ПОЛЁТ` | `FLIGHT` | поле |
| `ПОМЕХ` | `INTERFERENCE` | поле |
| `помех` | `interference` | поле |
| `помеха` | `interference` | метод |
| `ПОМНИТ` | `REMEMBERS` | поле |
| `помнит` | `remembers` | метод |
| `ПОМНИТ_ВЫКОПАЛ` | `REMEMBERS_DIGGING_OUT` | поле |
| `ПОМНИТ_НЕ_ВИДЯ` | `REMEMBERS_NOT_SAW` | поле |
| `ПОМНИТ_ПОДОБРАННОГО` | `REMEMBERS_PICKS_UP` | поле |
| `ПОМНИТ_ПОКАЗ` | `REMEMBERS_SHOW` | поле |
| `ПОМНИТ_СВЕЖЕЕ` | `REMEMBERS_FRESH` | поле |
| `ПОМНИТ_ТИКОВ` | `REMEMBERS_TICK` | поле |
| `ПОМОГИ_ГРЯДКИ` | `HELP_BED` | поле |
| `ПОМОГИ_ЗВЕРИ` | `HELP_BEAST` | поле |
| `помочь` | `help` | метод |
| `помочьПоКнопке` | `helpAlongButton` | метод |
| `помощь` | `help` | метод, поле |
| `ПОМОЩЬ` | `HELP` | поле |
| `ПОМОЩЬ_БЕЗ_СЧЁТА` | `HELP_WITHOUT_COUNTS` | поле |
| `помощьНеНадо` | `helpNotMust` | метод, поле |
| `поНавыку` | `alongSkill` | метод |
| `поНему` | `alongHim` | метод |
| `ПОНОЖИ` | `LEGGINGS` | константа |
| `поп` | `pop` | метод |
| `поперёк` | `across` | метод |
| `попробовать` | `tryName` | метод |
| `ПОПРОБОВАТЬ_СНОВА` | `TRY_AGAIN` | поле |
| `попросил` | `asked` | метод |
| `попросилДерево` | `askedTree` | метод |
| `попросилКамень` | `askedStone` | метод |
| `попросился` | `asked` | метод |
| `попросилсяНочью` | `askedNights` | метод |
| `ПОПРОСИТЬ` | `ASKED` | поле |
| `попросить` | `asked` | метод |
| `попроситьГрядки` | `askedBed` | метод |
| `попроситьЗверей` | `askedBeast` | метод |
| `поПросьбе` | `alongRequestWord` | метод |
| `попутно` | `alongTheWay` | метод |
| `ПОПЫТОК` | `ATTEMPTS` | поле |
| `попыток` | `attempts` | поле |
| `пора` | `timeTo` | метод |
| `пораБросить` | `timeToThrow` | метод |
| `пораВШахту` | `timeToInMine` | метод |
| `пораДомой` | `timeToHome` | метод |
| `пораДраться` | `timeToBrawl` | метод |
| `пораДумать` | `timeToThinks` | метод |
| `пораИдти` | `timeToGo` | метод |
| `пораЛечь` | `timeToLieDown` | метод |
| `пораНаНебо` | `timeToOnPrepSky` | метод |
| `пораОтдать` | `timeToFromGive` | метод |
| `пораПоВремени` | `timeToAlongTime` | метод |
| `пораСажать` | `timeToPlanted` | метод |
| `пораСпать` | `timeToSleep` | метод |
| `пораУчиться` | `timeToLearns` | метод |
| `ПОРОГ` | `THRESHOLD` | поле |
| `ПОРОГ_ВЕЩИ` | `THRESHOLD_THING` | поле |
| `ПОРОГ_ПОЧТИ` | `THRESHOLD_ALMOST` | поле |
| `порогЗакрыть` | `thresholdCloses` | метод |
| `порода` | `species` | поле |
| `породы` | `species` | метод, поле |
| `порт` | `port` | метод, поле |
| `портал` | `portal` | метод |
| `ПОРТАЛ` | `PORTAL` | поле |
| `ПОРТАЛ_ВСТАТЬ` | `PORTAL_GETTING_UP` | поле |
| `порталВокругБори` | `portalAroundBorya` | метод |
| `порядок` | `orderly` | метод |
| `ПОРЯДОК` | `ORDERLY` | поле |
| `посадил` | `planted` | метод, поле |
| `посадить` | `planted` | метод |
| `ПОСАДИТЬ` | `PLANTED` | константа |
| `посажено` | `planted` | метод |
| `ПОСЕВ` | `SOWING` | поле |
| `посерединеПещеры` | `inTheMiddleCave` | метод |
| `поСилам` | `alongStrength` | метод |
| `послал` | `sentOff` | метод |
| `послалВ` | `sentOffIn` | поле |
| `послалКуда` | `sentOffWhereTo` | поле |
| `послан` | `sentOff` | поле |
| `ПОСЛАНО` | `SENT_OFF` | поле |
| `послать` | `sentOff2` | метод |
| `послатьМир` | `sentOffWorld` | метод |
| `послатьОкно` | `sentOffWindow` | метод |
| `после` | `after` | метод |
| `ПОСЛЕ` | `AFTER` | поле |
| `ПОСЛЕ_БРОСИЛ` | `AFTER_THROW` | поле |
| `ПОСЛЕ_ВЗГЛЯДА` | `AFTER_GAZE` | поле |
| `ПОСЛЕ_ВЗРЫВА` | `AFTER_BLAST` | константа |
| `ПОСЛЕ_ДРАКИ_ГЛЯДИТ` | `AFTER_BRAWL_LOOK` | поле |
| `ПОСЛЕ_ДРАКИ_НЕ_ДОЛЬШЕ` | `AFTER_BRAWL_NOT_LONG` | поле |
| `ПОСЛЕ_ЗАГРУЗКИ` | `AFTER_LOADED` | поле |
| `ПОСЛЕ_К_ТЕБЕ` | `AFTER_TOWARD_YOU_DAT` | константа |
| `ПОСЛЕ_ПЕРЕНОСА_ИДЁТ` | `AFTER_TRANSFER_GO` | поле |
| `ПОСЛЕ_ПРЕДЫДУЩЕГО` | `AFTER_PREVIOUS` | поле |
| `ПОСЛЕ_РЕЧИ` | `AFTER_SPEECH` | поле |
| `ПОСЛЕ_СМОТРИТ` | `AFTER_LOOK` | поле |
| `ПОСЛЕ_УДАРА` | `AFTER_HIT` | поле |
| `ПОСЛЕ_ФИТИЛЯ` | `AFTER_FUSE` | поле |
| `ПОСЛЕ_ФРАЗЫ` | `AFTER_PHRASE` | поле |
| `последнее` | `last` | поле |
| `последние` | `last` | метод, поле |
| `ПОСЛЕДНИЙ` | `LAST` | поле |
| `последний` | `last` | метод, поле |
| `последнийГде` | `lastWhere` | поле |
| `последнийРаз` | `lastTimeN` | поле |
| `последнийУгол` | `lastCorner` | поле |
| `последняя` | `last2` | метод, поле |
| `последняяЛаваПод` | `lastLavaUnder` | поле |
| `последняяПодсказка` | `lastHintText` | поле |
| `последняяФраза` | `lastPhrase` | метод, поле |
| `послеДождя` | `afterRain` | метод |
| `послеДождяПроверить` | `afterRainCheck` | метод |
| `послеДождяС` | `afterRainWith` | поле |
| `послеДождяЧей` | `afterRainWhose` | поле |
| `послеДраки` | `afterBrawl` | метод |
| `послеДракиГлядит` | `afterBrawlLook` | метод |
| `послеДракиДоехал` | `afterBrawlArrived` | поле |
| `послеДракиКто` | `afterBrawlWho` | поле |
| `послеДракиС` | `afterBrawlWith` | поле |
| `послеДракиСказать` | `afterBrawlSay` | поле |
| `послеЗагрузки` | `afterLoaded` | поле |
| `послеКнопки` | `afterButton` | метод |
| `послеКрафта` | `afterCraft` | метод, поле |
| `послеОкна` | `afterWindow` | метод |
| `послеОпасности` | `afterDanger` | метод |
| `послеОсмотра` | `afterInspects` | метод |
| `послеПоследней` | `afterLast` | метод |
| `послеСмерти` | `afterDeaths` | метод |
| `послеСмертиПроверить` | `afterDeathsCheck` | метод |
| `послеУдараДома` | `afterHitHome` | метод |
| `послеЭффекта` | `afterEffect` | метод |
| `послышалось` | `wasHeard` | метод |
| `ПОСМОТРЕЛ` | `ALONG_LOOK` | поле |
| `поставил` | `setDown` | метод |
| `поставить` | `setDown2` | метод |
| `ПОСТАВИТЬ` | `SET_DOWN` | константа |
| `поставитьВерстак` | `setDownCraftingTable` | метод |
| `поставитьДляПроверки` | `setDownForCheck` | метод |
| `поставитьКровать` | `setDownBed` | метод |
| `поставитьСтупень` | `setDownTier` | метод |
| `поставлено` | `setDown` | поле |
| `постоять` | `standAWhile` | метод |
| `постоятьНаСтенде` | `standAWhileOnPrepWall` | поле |
| `пострадалВ` | `sufferedIn` | поле |
| `построить` | `building` | метод |
| `постройка` | `building2` | метод, поле |
| `ПОСТРОЙКА` | `BUILDING` | константа |
| `постройки` | `building2` | метод, поле |
| `постройку` | `building` | метод |
| `посчитано` | `alongCounted` | поле |
| `посчитать` | `countUp` | метод |
| `посылка` | `parcel` | поле |
| `потерял` | `lost` | метод |
| `ПОТОЛОК` | `CEILING` | поле |
| `ПОТОМ` | `THEN` | поле |
| `потом` | `then` | метод, поле |
| `ПОТОМ_РАЗ_ИЗ` | `THEN_TIME_N_FROM` | поле |
| `поТочкам` | `alongPoint` | метод |
| `поУглам` | `alongCorner` | метод |
| `поход` | `trip` | метод, поле |
| `ПОХОД` | `TRIP` | константа |
| `ПОХОД_НЕ_ДОЛЬШЕ` | `TRIP_NOT_LONG` | поле |
| `поЧасовой` | `alongHourly` | поле |
| `почему` | `whySo` | поле |
| `почемуНеВплотную` | `whySoNotClose` | метод |
| `почемуНеСтережёт` | `whySoNotGuards` | метод |
| `почемуНеСтеречь` | `whySoNotGuards` | метод |
| `почемуНет` | `whySoNo` | метод, поле |
| `почемуОстался` | `whySoRemained` | метод |
| `почемуОсталсяБлок` | `whySoRemainedBlock` | метод |
| `ПОЧТИ` | `ALMOST` | поле, константа |
| `почти` | `almost` | метод |
| `ПОЧТИ_ДОМ` | `ALMOST_HOME` | поле, константа |
| `ПОЧТИ_ДОШЁЛ` | `ALMOST_STEPPED_TO` | поле |
| `почтиСломан` | `almostBroke` | метод |
| `почтиСломана` | `almostBroke` | метод |
| `пошёл` | `iWillGo` | метод |
| `появиться` | `appeared` | метод |
| `ПОЯВЛ_МС` | `APPEARED_MS` | поле |
| `появление` | `appeared` | поле |
| `пояс` | `belt` | метод |
| `ПОЯСОВ` | `BELT` | поле |
| `правой` | `rightSide` | поле |
| `праздник` | `holiday` | метод |
| `ПРЕДЕЛ` | `BOUND` | поле |
| `предел` | `bound` | поле |
| `ПРЕДЕЛ_ГОЛОВЫ` | `BOUND_HEAD` | поле |
| `ПРЕДЕЛ_ДОМА` | `BOUND_HOME` | поле |
| `ПРЕДЕЛ_НАКЛОНА` | `BOUND_TILT` | поле |
| `ПРЕДЕЛ_РЯДОМ` | `BOUND_NEARBY` | поле |
| `пределВверх` | `boundUp` | метод |
| `пределВниз` | `boundDown` | метод |
| `пределНаклона` | `boundTilt` | метод |
| `предложить` | `offer` | метод |
| `предмет` | `object` | метод |
| `предок` | `ancestor` | метод |
| `предупредил` | `warned` | поле |
| `предупредилВ` | `warnedIn` | поле |
| `предупредить` | `warned2` | метод |
| `предупреждение` | `warned` | поле |
| `предыдущий` | `previous` | метод |
| `прежнее` | `former` | метод |
| `ПРЕЖНЯЯ` | `FORMER` | константа |
| `прежняяШахта` | `formerMine` | метод |
| `прервана` | `interrupted` | метод |
| `прерванВПещере` | `interruptedInCave` | поле |
| `прерванГде` | `interruptedWhere` | поле |
| `прерванЭтаж` | `interruptedStorey` | поле |
| `прервать` | `interrupted` | метод |
| `прерываю` | `interrupted` | метод |
| `ПРИ_ВСТРЕЧЕ` | `AT_MET` | константа |
| `ПРИ_ВСТРЕЧЕ_ДАЛЬ` | `AT_MET_FAR` | поле |
| `прибрать` | `atTake` | метод |
| `приВстрече` | `atMet` | поле |
| `приВстречеДля` | `atMetFor` | поле |
| `приготовить` | `atReady` | метод |
| `приехалиКогда` | `arrivalWhen` | поле |
| `ПРИЖАЛ` | `PRESSED_TO` | поле |
| `признаки` | `features` | метод, поле |
| `ПРИКАЗ` | `COMMAND_ORDER` | поле |
| `применено` | `applied` | поле |
| `применить` | `applied` | метод |
| `применитьДо` | `appliedTo` | метод |
| `применитьПакет` | `appliedPacket` | метод |
| `ПРИМЕРИТЬ` | `TRY_ON` | поле |
| `ПРИМЕТ_ВИДА` | `WILL_NOTICE_KIND` | поле |
| `примета` | `landmark` | метод |
| `ПРИМЕТА_РАЗ_В` | `LANDMARK_TIME_N_IN` | поле |
| `приметаВ` | `landmarkIn` | поле |
| `приметное` | `landmark2` | метод |
| `ПРИМЕТНОЕ_ДО` | `LANDMARK_TO` | поле |
| `ПРИМЕТНОЕ_ОТ` | `LANDMARK_OFF_FROM` | поле |
| `ПРИМЕТЫ` | `LANDMARK` | поле |
| `приметы` | `landmark2` | метод, поле |
| `приняла` | `accepted` | поле |
| `принять` | `accepted2` | метод |
| `ПРИОРИТЕТ` | `PRIORITY` | поле |
| `приоритет` | `priority` | метод |
| `ПРИОРИТЕТ_СТРОКА` | `PRIORITY_LINES` | поле |
| `природа` | `nature` | метод |
| `ПРИРОДНЫЕ` | `NATURE` | поле |
| `природные` | `nature` | поле |
| `присев` | `crouch` | метод, поле |
| `присел` | `crouch` | метод, поле |
| `присесть` | `crouch` | метод |
| `ПРИСМАТРИВАЕТ` | `WATCHES_OVER` | поле |
| `присмотр` | `atLook` | метод |
| `приТебе` | `atYouDat` | поле |
| `притянуть` | `pull` | метод |
| `прицел` | `sight` | поле |
| `ПРИЦЕЛ` | `SIGHT` | поле |
| `ПРИШЁЛ` | `ARRIVED_HE` | поле |
| `пришёл` | `arrivedHe` | поле |
| `прищ` | `pinch` | поле |
| `ПРИЩУР` | `PINCH` | поле |
| `ПРИЩУР_ВЕРХУ` | `PINCH_TOP` | поле |
| `ПРИЩУР_ДОЛЯ` | `PINCH_SHARE` | поле |
| `ПРИЩУР_СЕКУНД` | `PINCH_SECONDS` | поле |
| `прищуриться` | `pinch` | метод |
| `ПРО` | `ABOUT_IT` | поле |
| `про` | `aboutIt` | метод, поле |
| `ПРО_ПОГОДУ` | `ABOUT_IT_WEATHER` | поле |
| `пробил` | `tryName` | поле |
| `пробита` | `pierced` | метод |
| `пробовалЗа` | `tryBehind` | поле |
| `пробовать` | `tryName` | метод |
| `пробуем` | `tryName2` | поле |
| `проверить` | `check` | метод |
| `ПРОВЕРЯТЬ` | `CHECK` | поле |
| `проВидРано` | `aboutItKindEarly` | метод |
| `проВидСказал` | `aboutItKindWillSay` | метод |
| `проводить` | `conduct` | метод, поле |
| `проводы` | `conduct` | метод |
| `ПРОВОДЫ_БЕГОМ` | `CONDUCT_RUN` | поле |
| `ПРОВОДЫ_ЗЛОЙ` | `CONDUCT_ANGRY` | поле |
| `ПРОВОДЫ_ОТВЕТЬ` | `CONDUCT_ANSWER` | поле |
| `проводыЗлой` | `conductAngry` | метод |
| `проводыКончились` | `conductEnded` | метод |
| `проводыНачались` | `conductBegan` | метод |
| `проводыС` | `conductWith` | поле |
| `провожаешь` | `conduct` | метод |
| `провожают` | `conduct2` | метод |
| `ПРОВОЖАЮТ` | `CONDUCT` | константа |
| `ПРОВОЖУ` | `CONDUCT` | поле |
| `провожуБыл` | `conductWas` | поле |
| `провожуБылВ` | `conductWasIn` | поле |
| `провожуШёл` | `conductWent` | поле |
| `прогон` | `runThrough` | метод |
| `прогрузить` | `loadThrough` | метод |
| `продлить` | `extend` | метод |
| `продлитьРеплики` | `extendLineSpoken` | метод |
| `проект` | `project` | метод |
| `прожито` | `livedThrough` | поле |
| `прозвучали` | `sounded2` | метод, поле |
| `прозр` | `opacity` | поле |
| `прозрачное` | `opacity` | метод |
| `пройти` | `passed` | метод |
| `пролезет` | `willFitThrough` | метод |
| `ПРОМАХ_БЕЗ_ПРЫЖКА` | `MISS_WITHOUT_JUMP` | поле |
| `промахов` | `miss` | поле |
| `промежуток` | `gap` | метод |
| `промок` | `aboutWet` | поле |
| `ПРОМОК_ВО_СНЕ` | `ABOUT_WET_IN_SLEEP` | поле |
| `промолчал` | `keptQuiet` | метод |
| `пронесло` | `blewPast` | метод |
| `пронеслоСказать` | `blewPastSay` | поле |
| `ПРОПАДУТ` | `WILL_VANISH` | поле |
| `пропущено` | `skipped` | поле |
| `проРыбу` | `aboutItFish` | метод |
| `просил` | `asked2` | метод, поле |
| `просилБроню` | `askedArmor` | поле |
| `просилБыКусочек` | `askedWouldPiece` | метод |
| `просилВ` | `askedIn` | поле |
| `просилВернуть` | `askedReturn` | поле |
| `просилДерево` | `askedTree2` | метод, поле |
| `просилЗаСпуск` | `askedBehindDescent` | поле |
| `просилКамень` | `askedStone2` | метод, поле |
| `просилМеч` | `askedSword` | поле |
| `просилНужно` | `askedNeed` | поле |
| `просилТик` | `askedTick` | поле |
| `просилТопор` | `askedAxe` | поле |
| `ПРОСИТ` | `ASKED` | поле, константа |
| `просит` | `asked3` | метод, поле |
| `ПРОСИТ_БЛИЖЕ` | `ASKED_NEAREST` | поле |
| `ПРОСИТ_БЫСТРО` | `ASKED_FAST` | поле |
| `ПРОСИТ_БЫСТРО_ТИКОВ` | `ASKED_FAST_TICK` | поле |
| `ПРОСИТ_НЕ_ЧАЩЕ` | `ASKED_NOT_OFTEN` | поле |
| `ПРОСИТ_ЧЕРЕЗ` | `ASKED_ACROSS_PREP` | поле |
| `проситДело` | `askedTask` | метод |
| `проситКамень` | `askedStone` | метод |
| `просится` | `asked2` | метод, поле |
| `проситсяВШахту` | `askedInMine` | метод |
| `проситсяДнём` | `askedDay` | метод |
| `проситсяДраться` | `askedBrawl` | метод, поле |
| `проситсяНочью` | `askedNights` | метод |
| `просить` | `asked2` | метод |
| `ПРОСИТЬ` | `ASKED` | константа |
| `проситьКирку` | `askedPickaxe` | метод |
| `проситьНочьюСнова` | `askedNightsAgain` | метод |
| `проситьСнова` | `askedAgain` | метод, поле |
| `проснулсяВ` | `wokeIn` | поле |
| `проснулсяВШахте` | `wokeInMine` | метод |
| `проСпавнер` | `aboutItSpawner` | метод |
| `простил` | `forgave` | метод |
| `ПРОСТОЕ` | `SIMPLE` | поле |
| `простор` | `space` | метод |
| `ПРОСТОР` | `SPACE` | поле |
| `ПРОСЬБА` | `REQUEST_WORD` | поле, константа |
| `просьба` | `requestWord` | метод, поле |
| `ПРОСЬБА_ЖИВЁТ` | `REQUEST_WORD_ALIVE` | поле |
| `просьбаГрядкиДо` | `requestWordBedTo` | поле |
| `просьбаДо` | `requestWordTo` | поле |
| `просьбаЗверейДо` | `requestWordBeastTo` | поле |
| `ПРОСЬБЫ_ПОСЛЕ` | `REQUEST_WORD_AFTER` | поле |
| `ПРОСЬБЫ_РАНО` | `REQUEST_WORD_EARLY` | поле |
| `просятГрядки` | `askedBed2` | метод |
| `просятЗверей` | `askedBeast2` | метод |
| `протяжка` | `drag` | метод, поле |
| `профиль` | `profile` | поле |
| `ПРОХОД` | `PASSAGE_WAY` | поле, константа |
| `проход` | `passageWay` | метод, поле |
| `проходимо` | `passageWay` | метод |
| `ПРОХОДОВ` | `PASSAGE_WAY` | поле |
| `процент` | `percent` | поле |
| `ПРОЧЕЕ` | `OTHER_STUFF` | поле, константа |
| `прочитать` | `readIt` | метод |
| `прочитатьИз` | `readItFrom` | метод |
| `прочитатьСвои` | `readItOwn` | метод |
| `прочь` | `away` | метод |
| `ПРОЧЬ` | `AWAY` | поле, константа |
| `ПРОЧЬ_ВЕЕР` | `AWAY_FAN` | поле |
| `ПРОЧЬ_ВЫСОТА` | `AWAY_HEIGHT` | поле |
| `ПРОЧЬ_ДУМАЕТ` | `AWAY_THINKS` | поле |
| `ПРОЧЬ_ДУМАЕТ_ДО` | `AWAY_THINKS_TO` | поле |
| `прочьВ` | `awayIn` | поле |
| `прочьОт` | `awayOffFrom` | метод |
| `прочьСдвиг` | `awayShift` | поле |
| `прошлая` | `pastTense` | метод, поле |
| `прошлГолова` | `pastTenseHead` | поле |
| `прошлНаклон` | `pastTenseTilt` | поле |
| `прошло` | `pastTense` | поле |
| `прошлоеНаправление` | `pastTenseDirection` | поле |
| `прошлойНочьюДрались` | `pastTenseNightsBrawl` | метод |
| `прошлТело` | `pastTenseBody` | поле |
| `прошлыеЧувства` | `pastTenseFeelings` | поле |
| `ПРОШЛЫЙ` | `PAST_TENSE` | поле |
| `прошёл` | `pastTense` | метод |
| `ПРОЩАЙ_ДОЛЬШЕ` | `GOODBYE_LONG` | поле |
| `ПРОЁМ` | `OPENING` | константа |
| `проёмК` | `openingToward` | метод |
| `проёмы` | `opening` | метод, поле |
| `ПРУД` | `POND` | поле |
| `пруд` | `pond` | метод, поле |
| `ПРУД_БОРЯ` | `POND_BORYA` | поле |
| `ПРУД_ДАЛЕКО` | `POND_FAR` | поле |
| `ПРУД_ДРАКА` | `POND_BRAWL` | поле |
| `ПРУД_ЗОМБИ` | `POND_ZOMBIE` | поле |
| `ПРУД_РЯДОМ` | `POND_NEARBY` | поле |
| `ПРУД_У_ТЕБЯ` | `POND_BY_YOU_DAT` | поле |
| `прудX` | `pondX` | метод |
| `ПРУДЫ` | `POND` | поле |
| `прыгнулВ` | `jumpIn` | поле |
| `прыгнулНа` | `jumpOnPrep` | поле |
| `прыгнулС` | `jumpWith` | поле |
| `прыгнуть` | `jump` | метод |
| `прыгнутьДо` | `jumpTo` | поле |
| `прыжков` | `jump` | поле |
| `прыжок` | `jump` | метод |
| `ПРЫЖОК` | `JUMP` | поле |
| `ПРЫЖОК_БЕЗ_ПОЛЁТА` | `JUMP_WITHOUT_FLIGHT` | поле |
| `ПРЫЖОК_БОРЯ` | `JUMP_BORYA` | поле |
| `ПРЫЖОК_ВВЕРХ` | `JUMP_UP` | поле |
| `ПРЫЖОК_ДАЛЬ` | `JUMP_FAR` | поле |
| `ПРЫЖОК_ДО_ЗЕМЛИ` | `JUMP_TO_GROUND` | поле |
| `ПРЫЖОК_ДО_СПУСКА` | `JUMP_TO_DESCENT` | поле |
| `ПРЫЖОК_ЗАПАС` | `JUMP_STOCK` | поле |
| `ПРЫЖОК_ПРОЧЬ` | `JUMP_AWAY` | поле |
| `ПРЫЖОК_ТИКОВ` | `JUMP_TICK` | поле |
| `прыжокНаСтенде` | `jumpOnPrepWall` | поле |
| `прямо` | `straight` | метод |
| `ПРЯМО` | `STRAIGHT` | поле |
| `прямоПередСобой` | `straightBeforeSelf` | метод |
| `прятался` | `hid` | поле |
| `ПРЯТАТЬСЯ` | `HID` | константа |
| `прятаться` | `hid` | метод |
| `ПРЯЧЕТСЯ` | `HID` | поле |
| `прячется` | `hid` | метод |
| `ПРЯЧЕТСЯ_БЕЖИТ` | `HID_RUN` | константа |
| `ПРЯЧЕТСЯ_НАШЁЛ` | `HID_FOUND` | константа |
| `ПРЯЧЕТСЯ_СИДИТ` | `HID_SID` | поле, константа |
| `прячетсяЗа` | `hidBehind` | метод |
| `пузырь` | `bubble` | поле |
| `ПУЗЫРЬ_МОКРО` | `BUBBLE_WET` | поле |
| `пузырьМокро` | `bubbleWet` | поле |
| `пузырьТут` | `bubbleThere` | метод |
| `ПУЛЬС` | `PULSE` | поле |
| `пульс` | `pulse` | поле |
| `пункт` | `entry` | метод, поле |
| `ПУНКТ_22` | `ENTRY_22` | поле |
| `ПУНКТ_23` | `ENTRY_23` | поле |
| `ПУНКТ_49_50` | `ENTRY_49_50` | поле |
| `ПУНКТ_52` | `ENTRY_52` | поле |
| `пунктВторой` | `entrySecond` | метод |
| `пунктПервый` | `entryFirst` | метод |
| `пунктТретий` | `entryThird` | метод |
| `ПУНКТЫ` | `ITEM` | поле |
| `пункты` | `item` | метод |
| `пуск` | `start` | метод |
| `пуст` | `empty` | метод |
| `пустить` | `empty` | метод, поле |
| `ПУСТО` | `EMPTY` | поле, константа |
| `пусто` | `empty` | метод |
| `ПУСТО_ИДТИ_ДОЛЬШЕ` | `EMPTY_GO_LONG` | поле |
| `ПУСТО_К_ТЕБЕ` | `EMPTY_TOWARD_YOU_DAT` | поле |
| `ПУСТО_НА_ЭТАЖЕ` | `EMPTY_ON_PREP_FLOOR_N` | поле |
| `пустоИдётС` | `emptyGoWith` | поле |
| `пустоКТебе` | `emptyTowardYou` | метод |
| `пустых` | `empty` | поле |
| `ПУСТЬ` | `LET` | поле |
| `ПУТЕЙ` | `PATH` | поле |
| `путей` | `path` | метод, поле |
| `пути` | `path` | поле |
| `путь` | `path` | метод, поле |
| `ПУТЬ` | `PATH` | константа |
| `путьМимо` | `pathPast` | метод |
| `пчела` | `bee` | метод |
| `пчелаПослеОкна` | `beeAfterWindow` | метод |
| `ПШЕНИЦА` | `WHEAT` | поле |
| `ПЫЛЬ_ОТ` | `DUST_OFF_FROM` | поле |
| `ПЫШНАЯ` | `LUSH` | поле |
| `пышная` | `lush` | метод |
| `ПЫШНАЯ_БОРЯ` | `LUSH_BORYA` | поле |
| `ПЫШНАЯ_ЛОЗА` | `LUSH_VINE` | поле |
| `пятится` | `backsAway` | метод |
| `ПЯТИТСЯ` | `BACKS_AWAY` | поле, константа |
| `ПЯТИТСЯ_ДО` | `BACKS_AWAY_TO` | поле |
| `ПЯТИТСЯ_ТИКОВ` | `BACKS_AWAY_TICK` | поле |
| `пятитсяЗаТобой` | `backsAwayBehindByYou` | поле |
| `пятиться` | `backsAway2` | метод |
| `ПЯТИТЬСЯ_ДО` | `BACKS_AWAY_TO` | поле |
| `ПЯТИТЬСЯ_ТИКОВ` | `BACKS_AWAY_TICK` | поле |
| `ПЯТИТЬСЯ_ХОД` | `BACKS_AWAY_MOVE` | поле |
| `пятно` | `spot` | метод |
| `р` | `r` | поле |
| `Р_МАКС` | `R_MAX` | поле |
| `Р_МИН` | `R_MIN` | поле |
| `РАБОТА_ДАЛЬШЕ` | `WORK_FAR` | поле |
| `РАБОТА_ДО_УПОРА` | `WORK_TO_SUPPORT_N` | поле |
| `РАБОТА_КУСОК` | `WORK_PIECE` | поле |
| `РАБОТА_СРАЗУ` | `WORK_AT_ONCE_NOW` | поле |
| `РАБОТАЮ` | `WORK` | константа |
| `рабочий` | `work` | метод |
| `равны` | `equal` | метод |
| `рад` | `glad` | поле |
| `РАДИУС` | `RADIUS` | поле |
| `радиус` | `radius` | поле |
| `РАДИУС_С` | `RADIUS_WITH` | поле |
| `радиусПоверху` | `radiusAlongTop` | поле |
| `радиусПоиска` | `radiusSearching` | метод |
| `радоватьсяПобеде` | `gladVictory` | метод |
| `РАДОСТЬ` | `GLAD` | поле |
| `раз` | `timeN` | метод, поле |
| `РАЗ_В` | `TIME_N_IN` | поле |
| `РАЗ_ДО` | `TIME_N_TO` | поле |
| `РАЗ_ОТ` | `TIME_N_OFF_FROM` | поле |
| `РАЗБЕГ` | `RUN_UP` | поле |
| `РАЗБИРАЕТ` | `TAKES_APART` | константа |
| `разбит` | `smashed` | поле |
| `разбить` | `smashed` | метод |
| `разбойник` | `bandit` | метод |
| `разброс` | `scatter` | метод |
| `РАЗБРОС_БЛОКОВ` | `SCATTER_BLOCK` | поле |
| `РАЗБРОС_ГРАДУСОВ` | `SCATTER_DEGREES` | поле |
| `РАЗБУДИЛ` | `WOKE_HIM` | поле |
| `РАЗБУДИЛИ` | `WOKE_HIM` | поле |
| `разбудили` | `wokeHim` | метод |
| `РАЗБУДИЛИ_БЕЗ_СИЛ` | `WOKE_HIM_WITHOUT_STRENGTH` | поле |
| `разбудилиБезСил` | `wokeHimWithoutStrength` | метод, поле |
| `разбудилиВ` | `wokeHimIn` | метод, поле |
| `разбудилиДоУтра` | `wokeHimToMorning` | метод, поле |
| `разбудилиЗабыть` | `wokeHimForgets` | метод |
| `РАЗБУДИТЬ` | `WOKE_HIM` | поле |
| `разбудить` | `wokeHim` | метод |
| `РАЗБУДИТЬ_РЯДОМ` | `WOKE_HIM_NEARBY` | поле |
| `разВ` | `timeNIn` | поле |
| `разглядеть` | `lookOver` | метод |
| `разглядывать` | `lookOver` | метод |
| `РАЗГЛЯДЫВАТЬ` | `LOOK_OVER` | поле |
| `РАЗГОН` | `ACCELERATION` | поле |
| `разгрузился` | `unloaded` | метод |
| `разделены` | `divided` | метод |
| `разложить` | `layOut` | метод |
| `разлука` | `parting` | метод, поле |
| `РАЗМАХ` | `SPAN` | поле |
| `размах` | `span` | метод, поле |
| `размахНаСтенде` | `spanOnPrepWall` | поле |
| `размер` | `size` | метод |
| `размерБлеска` | `sizeShine` | поле |
| `размерБлика` | `sizeShine` | метод |
| `размерЗаведён` | `sizeWound` | поле |
| `размерКогда` | `sizeWhen` | поле |
| `размерОкна` | `sizeWindow` | метод |
| `разобрать` | `takesApart` | метод |
| `разобратьЛицо` | `takesApartFaceSkin` | метод |
| `разобратьСЗемли` | `takesApartWithGround` | метод |
| `разом` | `atOnce` | поле |
| `разомС` | `atOnceWith` | поле |
| `РАЙЗЕР` | `RISER` | поле |
| `рамка` | `frameBox` | метод, поле |
| `РАМКА` | `FRAME_BOX` | поле |
| `РАМКА_В` | `FRAME_BOX_IN` | поле |
| `РАМКА_ВСТАТЬ` | `FRAME_BOX_GETTING_UP` | поле |
| `РАМКА_Ш` | `FRAME_BOX_SH` | поле |
| `РАМКА_ШИРЕ` | `FRAME_BOX_WIDTH` | поле |
| `рамки` | `frameBox` | поле |
| `РАМКИ` | `FRAME_BOX` | поле |
| `рамкиПусты` | `frameBoxEmpty` | метод |
| `ранг` | `rank` | метод |
| `ранен` | `wounded` | метод |
| `раненНаТебе` | `woundedOnPrepYouDat` | метод |
| `ранит` | `wounded` | метод |
| `рано` | `early` | метод |
| `РАНЬШЕ_ЗЛОГО` | `EARLY_ANGRY` | поле |
| `расклад` | `spread` | метод, поле |
| `раскладВ` | `spreadIn` | поле |
| `раскладка` | `arrangement` | метод |
| `РАССАДНИК` | `SEEDBED` | поле |
| `рассадник` | `seedbed` | метод |
| `расставитьПапку` | `arrangeFolder` | метод |
| `расчистить` | `clearOut` | метод |
| `расчёт` | `calculation` | метод |
| `рванул` | `dashed` | метод |
| `рванулЗадело` | `dashedGrazes` | метод |
| `рванёт` | `dashed` | метод |
| `рвать` | `dashed` | метод |
| `РВЁТ` | `DASHED` | константа |
| `РЕАКЦИЯ` | `REACTION` | поле |
| `реакцияСадаОткрыт` | `reactionGardenOpens` | поле |
| `реакцияСадаСтупень` | `reactionGardenTier` | поле |
| `реакцияСтадаОткрыт` | `reactionHerdOpens` | поле |
| `реакцияСтадаСтупень` | `reactionHerdTier` | поле |
| `РЕБРО` | `RIB` | поле |
| `ребёнок` | `kids` | поле |
| `реестры` | `registries` | поле |
| `режим` | `mode` | поле |
| `РЕЗАТЬ_НЕ_БЛИЖЕ` | `CUT_NOT_NEAREST` | поле |
| `резкий` | `sharp` | поле |
| `резкийПеревод` | `sharpTranslation` | метод |
| `РЕКА_ДАЛЬ` | `RIVER_FAR` | поле |
| `РЕЛЬЕФ` | `TERRAIN` | поле |
| `рельеф` | `terrain` | метод |
| `рельсы` | `rails` | метод, поле |
| `РЕЛЬСЫ_Л` | `RAILS_L` | поле |
| `РЕЛЬСЫ_ОТ_КРАЯ` | `RAILS_OFF_FROM_EDGE` | поле |
| `РЕЛЬСЫ_П` | `RAILS_P` | поле |
| `РЕЛЬСЫ_ПОЛЕ` | `RAILS_FLOOR` | поле |
| `РЕЛЬСЫ_СВЕРХУ` | `RAILS_WITH_TOP` | поле |
| `РЕЛЬСЫ_ТЕНЬ_ДХ` | `RAILS_SHADOW_DH` | поле |
| `рельсыВШапке` | `railsInHat` | метод |
| `реплика` | `line` | метод, поле |
| `РЕПЛИКИ` | `LINE_SPOKEN` | поле |
| `реплики` | `lineSpoken` | метод |
| `репликиЦветов` | `lineSpokenColor` | метод |
| `решено` | `decision` | поле |
| `решить` | `decision2` | метод |
| `РЕШИТЬ` | `DECISION` | константа |
| `решитьЖилу` | `decisionOreVein` | метод |
| `решитьСколько` | `decisionHowMany` | метод |
| `решёнЗапрос` | `decisionRequest` | поле |
| `рисовать` | `drawPic` | метод |
| `рисоватьВопрос` | `drawPicQuestion` | метод |
| `рисоватьКнопку` | `drawPicButton` | метод |
| `рисоватьЛинии` | `drawPicLine` | метод |
| `рисоватьФонари` | `drawPicLantern` | метод |
| `ровно` | `evenly` | метод |
| `РОВНО` | `EVENLY` | константа |
| `ровнять` | `evenly` | метод |
| `род` | `genus` | метод, поле |
| `родитель` | `parent` | поле |
| `роды` | `sort` | поле |
| `РОСТ` | `GROWTH` | поле |
| `рост` | `growth` | метод, поле |
| `РОСТ_ЗНАЧКА` | `GROWTH_ICON` | поле |
| `РОСТ_ПРИСЕВ` | `GROWTH_CROUCH` | поле |
| `роща` | `grove` | метод, поле |
| `РОЩА` | `GROVE` | поле |
| `РОЩА_ИДУ` | `GROVE_GO` | поле |
| `рубил` | `choppedWood` | метод |
| `РУБИТЬ` | `CHOPPED_WOOD` | константа |
| `рубить` | `choppedWood` | метод |
| `рубитьДальше` | `choppedWoodFar` | метод |
| `РУБИШЬ_СЕЙЧАС` | `CHOPPED_WOOD_NOW` | поле |
| `рубка` | `chop` | метод |
| `рубки` | `choppedWood` | поле |
| `РУБКИ` | `CHOPPED_WOOD` | поле |
| `рублю` | `choppedWood2` | поле |
| `РУД_НАДО` | `ORE_MUST` | поле |
| `руда` | `ore` | метод |
| `РУДА` | `ORE` | константа |
| `РУДА_НА_ПОЛУ` | `ORE_ON_PREP_SEMI` | поле |
| `РУДА_НЕ_БЛИЖЕ` | `ORE_NOT_NEAREST` | поле |
| `РУДА_ПОД_НОГАМИ` | `ORE_UNDER_FEET` | поле |
| `рудаВПолу` | `oreHalf` | метод |
| `рудаЛи` | `oreWhether` | метод |
| `рудаЛюбая` | `oreAny` | метод |
| `рудаНаХоду` | `oreOnPrepMove` | метод |
| `рудаНеВзял` | `oreNotTake` | поле |
| `рудаНижеНог` | `oreLowerFeet` | метод |
| `рудаПодЛавой` | `oreUnderLava` | метод |
| `рудное` | `ore2` | метод |
| `рудноеУНего` | `oreByHim` | метод |
| `рудуТебе` | `oreYouDat` | метод |
| `рудуТебеВ` | `oreYouDatIn` | поле |
| `рудуТебеКому` | `oreYouDatWhomDat` | поле |
| `руды` | `ore` | метод |
| `рудыУчёбы` | `oreLearns` | метод, поле |
| `рукX` | `handX` | поле |
| `рукY` | `handY` | поле |
| `РУКА` | `HAND` | поле, константа |
| `рука` | `hand` | метод, поле |
| `РУКА_X` | `HAND_X` | поле |
| `РУКА_Y` | `HAND_Y` | поле |
| `РУКА_ВПЕРЁД` | `HAND_AHEAD` | поле |
| `РУКА_ПРЕДЕЛ` | `HAND_BOUND` | поле |
| `РУКА_СТРОЯ` | `HAND_BUILDING` | поле |
| `РУКАМИ` | `HAND2` | поле |
| `руками` | `hand` | поле |
| `руки` | `hand` | поле |
| `РУКОЯТЬ_X` | `HANDLE_X` | поле |
| `РУКОЯТЬ_Y` | `HANDLE_Y` | поле |
| `РУЧЕЙ_ВЕРХ` | `STREAM_TOP` | поле |
| `РУЧЕЙ_НИЗ` | `STREAM_LOWER` | поле |
| `РУЧКА` | `HANDLE` | поле |
| `ручной` | `manual` | метод, поле |
| `рыба` | `fish` | метод, поле |
| `РЫБА_В_ДЕЛЕ` | `FISH_IN_DOES` | поле |
| `рывком` | `jerk` | метод |
| `РЯД` | `ROW` | поле |
| `ряд` | `row` | поле |
| `РЯДОВ` | `ROW` | поле |
| `РЯДОМ` | `NEARBY` | поле, константа |
| `рядом` | `nearby` | метод, поле |
| `РЯДОМ_ДОЛЯ` | `NEARBY_SHARE` | поле |
| `РЯДОМ_НИЧЬЯ` | `NEARBY_TIE` | поле |
| `РЯДОМ_ПО_ВЫСОТЕ` | `NEARBY_ALONG_HEIGHT` | поле |
| `РЯДОМ_С_ВЕРХОМ` | `NEARBY_WITH_TOP` | поле |
| `РЯДОМ_С_НЕУДАЧЕЙ` | `NEARBY_WITH_FAILURE` | поле |
| `РЯДОМ_С_ТОБОЙ` | `NEARBY_WITH_BY_YOU` | поле |
| `РЯДОМ_СКАЗАТЬ_СНОВА` | `NEARBY_SAY_AGAIN` | поле |
| `РЯДОМ_СОСЕД` | `NEARBY_NEIGHBOR` | поле |
| `рядомНаВиду` | `nearbyOnPrepKind` | метод |
| `рядомОпасно` | `nearbyDangerous` | метод |
| `рядомПриСпуске` | `nearbyAtDescent` | поле |
| `рядомПроверить` | `nearbyCheck` | метод |
| `рядомПросить` | `nearbyAsked` | поле |
| `рядомПусто` | `nearbyEmpty` | метод |
| `рядомПустоГде` | `nearbyEmptyWhere` | поле |
| `рядомС` | `nearbyWith` | поле |
| `рядомСказалВ` | `nearbyWillSayIn` | поле |
| `рядомСказать` | `nearbySay` | метод |
| `рядомСНизом` | `nearbyFromBelow` | метод |
| `рядомСтебель` | `nearbyStem` | метод |
| `рядомСТобой` | `nearbyWithYou` | метод |
| `рядомСШахтой` | `nearbyWithMine` | метод |
| `ряды` | `row` | поле |
| `РЯДЫ_МЕЖДУ` | `ROW_BETWEEN` | поле |
| `рёбра` | `rib` | поле |
| `с` | `with` | поле |
| `С_ЗАПАСОМ` | `WITH_STOCK` | поле |
| `С_ЗВЕРЯ` | `WITH_BEAST` | поле |
| `С_КНОПКОЙ` | `WITH_BUTTON` | поле |
| `С_НОМЕРОМ` | `WITH_NUMBER` | поле |
| `САД` | `GARDEN` | поле |
| `САД_ОТКРЫТ` | `GARDEN_OPENS` | поле |
| `САД_СТУПЕНЬ` | `GARDEN_TIER` | поле |
| `садовничество` | `garden` | метод |
| `САЖАЕТ` | `PLANTED` | поле |
| `сажал` | `planted2` | поле |
| `сажалка` | `planter` | поле |
| `САЖАТЬ` | `PLANTED` | константа |
| `саженец` | `sapling` | метод |
| `саженецКогда` | `saplingWhen` | поле |
| `саженецУбран` | `saplingCleared` | поле |
| `саженцы` | `sapling` | метод |
| `САЖЕНЦЫ_ИДУ` | `SAPLING_GO` | поле |
| `САЖЕНЦЫ_МНОГО` | `SAPLING_MANY` | поле |
| `САЖЕНЦЫ_СПАСИБО` | `SAPLING_THANKS` | поле |
| `саженцыЛежат` | `saplingLying` | метод |
| `сАльфой` | `withAlpha` | метод |
| `САМ` | `SELF` | поле |
| `сам` | `self` | метод, поле |
| `САМ_В_ШАХТУ_ИДУ` | `SELF_IN_MINE_GO` | поле |
| `САМ_В_ШАХТУ_ПОСЛЕ_ДОЖДЯ` | `SELF_IN_MINE_AFTER_RAIN` | поле |
| `САМ_В_ШАХТУ_ТЫ_ПРИШЁЛ` | `SELF_IN_MINE_YOU_ARRIVED_HE` | поле |
| `САМ_В_ШАХТУ_Я_С_ТОБОЙ` | `SELF_IN_MINE_I_WITH_BY_YOU` | поле |
| `самДомой` | `selfHome` | поле |
| `самЛог` | `selfLogBook` | поле |
| `самЛогВ` | `selfLogBookIn` | поле |
| `самОт` | `selfOffFrom` | поле |
| `САМОЦВЕТЫ` | `GEMS` | поле |
| `самСтоит` | `selfStands` | метод |
| `сбилВ` | `knockedIn` | поле |
| `сбилиВ` | `withBeatIn` | поле |
| `сбить` | `withBeat` | метод |
| `сБлеском` | `withShine` | метод |
| `СБОКУ` | `FROM_THE_SIDE` | поле |
| `сбоку` | `fromTheSide` | метод, поле |
| `СБОКУ_ДОЛЬШЕ` | `FROM_THE_SIDE_LONG` | поле |
| `сбокуДо` | `fromTheSideTo` | поле |
| `сборка` | `assembly` | метод |
| `сброс` | `reset` | метод |
| `СБРОС` | `RESET` | поле |
| `СБРОСИТЬ` | `RESET` | поле |
| `сбросить` | `reset2` | метод |
| `сброситьЦвет` | `resetColor` | метод |
| `сбросПросьбыГрядки` | `resetRequestWordBed` | метод |
| `сбросПросьбыЗверей` | `resetRequestWordBeast` | метод |
| `сброшено` | `withThrow` | поле |
| `свежие` | `fresh` | метод |
| `свежиеГде` | `freshWhere` | поле |
| `свежиеКогда` | `freshWhen` | поле |
| `сверитьДорогу` | `withBelievesRoad` | метод |
| `сверху` | `withTop` | метод |
| `сверхуМожно` | `withTopMay` | метод |
| `сВесом` | `withWeight` | метод |
| `свет` | `lightN` | метод, поле |
| `СВЕТ` | `LIGHT_N` | поле, константа |
| `СВЕТ_БОРИ` | `LIGHT_N_BORYA` | поле |
| `СВЕТ_ВЕЩЕЙ` | `LIGHT_N_THING` | поле |
| `СВЕТ_С` | `LIGHT_N_WITH` | поле |
| `СВЕТ_СУЩЕСТВ` | `LIGHT_N_BEING` | поле |
| `СВЕТЛЕЕТ_МС` | `LIGHT_N_MS` | поле |
| `свечи` | `candles` | поле |
| `свободен` | `free` | метод |
| `свободна` | `free` | метод |
| `свободнаяРядом` | `freeNearby` | метод |
| `свободно` | `free` | метод |
| `свод` | `summary` | метод |
| `СВОД_КАРМАН` | `SUMMARY_POCKET` | поле |
| `СВОД_РУДА` | `SUMMARY_ORE` | поле |
| `сводка` | `summary` | метод |
| `свои` | `own` | метод, поле |
| `СВОИ` | `OWN` | поле |
| `СВОИ_С` | `OWN_WITH` | поле |
| `своиВМешке` | `ownInSack` | метод |
| `своиДвери` | `ownDoor` | поле |
| `своих` | `own` | поле |
| `своихБрёвен` | `ownLog` | метод |
| `своихПалок` | `ownStick` | метод, поле |
| `свой` | `own` | метод |
| `СВОЙ` | `OWN` | поле |
| `СВОЙ_В_ДЕРЕВНЕ` | `OWN_IN_VILLAGE` | поле |
| `СВОЙ_ДВОР` | `OWN_YARD` | поле |
| `СВОЙ_ЗЛОЙ` | `OWN_ANGRY` | поле |
| `свойБоря` | `ownBorya` | метод |
| `свойВерстак` | `ownCraftingTable` | поле |
| `свойВзгляд` | `ownGaze` | метод |
| `свойХод` | `ownMove` | поле |
| `своюДверь` | `ownDoor` | метод |
| `своя` | `own2` | метод, поле |
| `СВОЯ` | `OWN` | поле |
| `свояДошла` | `ownSteppedTo` | поле |
| `свояШахта` | `ownMine` | метод, поле |
| `своё` | `own` | метод, поле |
| `СВОЁ_ВОЗВРАТ` | `OWN_RETURN` | поле |
| `СВОЁ_ВЫЕЗД` | `OWN_DEPARTURE` | поле |
| `своёДерево` | `ownTree` | метод |
| `связи` | `linkN` | метод |
| `связиВсе` | `linkNAll` | поле |
| `сглад` | `smoothOut` | метод |
| `СГЛАЖ` | `SMOOTH_OUT` | поле |
| `сдачи` | `changeDue` | метод |
| `СДАЧИ_ВИД` | `CHANGE_DUE_KIND` | поле |
| `СДАЧИ_ВСТАТЬ` | `CHANGE_DUE_GETTING_UP` | поле |
| `СДАЧИ_ДОГОНЯТЬ` | `CHANGE_DUE_CAUGHT_UP` | поле |
| `СДАЧИ_ДОГОНЯТЬ_ТИКОВ` | `CHANGE_DUE_CAUGHT_UP_TICK` | поле |
| `СДАЧИ_ДОСТАТЬ` | `CHANGE_DUE_TOOK_OUT` | поле |
| `СДАЧИ_ЖДАТЬ` | `CHANGE_DUE_WAIT` | поле |
| `СДАЧИ_УРОН` | `CHANGE_DUE_DAMAGE` | поле |
| `сдачиВ` | `changeDueIn` | поле |
| `сдачиДогоняет` | `changeDueCaughtUp` | метод |
| `сдачиДогоняетС` | `changeDueCaughtUpWith` | поле |
| `сдачиЖдут` | `changeDueWait` | метод |
| `сдачиКому` | `changeDueWhomDat` | метод, поле |
| `сдачиУдар` | `changeDueHit` | метод |
| `сдвиг` | `shift` | поле |
| `СДВИНУЛИ` | `SHIFT` | поле |
| `СДВИНУЛО_ХОДОВ` | `SHIFT_MOVE` | поле |
| `сделаетИз` | `madeFrom` | метод |
| `сделал` | `made` | поле |
| `сделанная` | `made2` | поле |
| `сделано` | `made` | поле |
| `СДЕЛАТЬ` | `WITH_DOES` | константа |
| `сделать` | `withDoes` | метод, поле |
| `сделатьВерстак` | `withDoesCraftingTable` | метод |
| `сДобычей` | `withMines` | метод |
| `себе` | `oneself` | метод, поле |
| `СЕБЕ_БЕЗ_ДОМА` | `ONESELF_WITHOUT_HOME` | поле |
| `СЕБЕ_ТЫ_ДАЛЕКО` | `ONESELF_YOU_FAR` | поле |
| `себеБросить` | `oneselfThrow` | метод |
| `себеВТвою` | `oneselfIntoYours` | метод |
| `себеНадо` | `oneselfMust` | поле |
| `себеПослеТвоих` | `oneselfAfterYour` | метод |
| `сейчас` | `now` | метод, поле |
| `СЕЙЧАС` | `NOW` | поле |
| `СЕЙЧАС_ПЕРВЫЙ` | `NOW_FIRST` | поле |
| `СЕЙЧАС_УХОД` | `NOW_DEPARTURE` | поле |
| `секунд` | `seconds` | метод, поле |
| `секция` | `section` | метод |
| `сел` | `sits` | метод, поле |
| `СЕМЕНА` | `SEEDS` | поле |
| `СЕМЕНА_ИЗ_СУНДУКА` | `SEEDS_FROM_CHEST` | константа |
| `сердца` | `heart` | поле |
| `сердцаИЗвёзды` | `heartAndStars` | метод |
| `сердцаКадр` | `heartFrame` | метод |
| `СЕРДЦЕ` | `HEART` | поле |
| `сердце` | `heart2` | метод |
| `середина` | `middle` | метод, поле |
| `СЕРЕДИНА` | `MIDDLE` | поле |
| `серединаДома` | `middleHome` | метод |
| `серии` | `series` | поле |
| `СЕРИИ` | `SERIES` | поле |
| `серия` | `series2` | метод |
| `серый` | `grey` | поле |
| `сессияКончилась` | `sessionEnded` | метод |
| `сети` | `net` | метод, поле |
| `СЕТКИ` | `GRID` | поле |
| `сечение` | `section` | метод |
| `СЖАТИЕ` | `SQUEEZE` | поле |
| `СЖАТО` | `SQUEEZE` | поле |
| `сжать` | `squeeze` | метод |
| `сЖителемРядом` | `withVillagerNearby` | метод |
| `сзади` | `behindUs` | метод |
| `СЗАДИ` | `BEHIND_US` | константа |
| `СЗАДИ_БЛИЖЕ` | `BEHIND_US_NEAREST` | поле |
| `СЗАДИ_УГОЛ` | `BEHIND_US_CORNER` | поле |
| `сзадиТебя` | `behindUsYouDat` | метод |
| `сЗемли` | `withGround` | поле |
| `сЗемлиБыло` | `withGroundWas` | поле |
| `сЗемлиТоплива` | `withGroundFuel` | поле |
| `сид` | `sid` | поле |
| `сидит` | `sid` | метод, поле |
| `сидитДома` | `sidHome` | метод |
| `СИЛ_НЕСТИ` | `STRENGTH_CARRY` | поле |
| `СИЛА` | `STRENGTH` | поле |
| `силаВигла` | `strengthWiggle` | поле |
| `силаМеча` | `strengthSword` | метод |
| `силаОхоты` | `strengthHunt` | метод |
| `СИЛУЭТ` | `STRENGTH` | поле |
| `СИЛУЭТ_БРОНИ` | `STRENGTH_ARMOR` | поле |
| `силы` | `strength` | метод, поле |
| `силыИз` | `strengthFrom` | поле |
| `сильнее` | `strength` | метод |
| `СИЛЬНЫЙ_ПРИЩУР` | `STRENGTH_PINCH` | поле |
| `СИЛЬНЫЙ_ПРИЩУР_ДОЛЯ` | `STRENGTH_PINCH_SHARE` | поле |
| `СИН` | `SYNC` | поле |
| `скажетВылез` | `willSayClimbedOut` | поле |
| `скажуКогдаПодойдёшь` | `willSayWhenYouWillCome` | метод |
| `сказал` | `willSay` | метод, поле |
| `СКАЗАЛ` | `WILL_SAY` | поле |
| `СКАЗАЛ_ЗВЕРЮ` | `WILL_SAY_BEAST` | поле |
| `СКАЗАЛ_ЗВЕРЮ_ИГРОКА` | `WILL_SAY_BEAST_PLAYER` | поле |
| `СКАЗАЛ_ПРО_ГРОХОТ` | `WILL_SAY_ABOUT_IT_THUNDER` | поле |
| `СКАЗАЛ_ПРО_НЕБО` | `WILL_SAY_ABOUT_IT_SKY` | поле |
| `сказалВБою` | `willSayBorya` | метод |
| `сказалЗа` | `willSayBehind` | поле |
| `сказалКонец` | `willSayEnd` | поле |
| `сказалНетВторой` | `willSayNoSecond` | поле |
| `сказалОтдаю` | `willSayGiving` | поле |
| `сказалПро` | `willSayAboutIt` | метод |
| `сказалРаз` | `willSayTimeN` | метод |
| `сказалСломал` | `willSayBroke` | поле |
| `сказалУПечки` | `willSayFurnace` | метод, поле |
| `сказалУход` | `willSayDeparture` | метод, поле |
| `сказалЧужой` | `willSayForeign` | поле |
| `сказан` | `willSay` | поле |
| `сказана` | `willSay` | поле |
| `сказанаРаз` | `willSayTimeN2` | метод |
| `СКАЗАННОЕ` | `WILL_SAY` | поле |
| `сказано` | `said` | метод, поле |
| `сказаноПоследним` | `saidLast` | метод |
| `сказаноРаз` | `saidTimeN` | поле |
| `сказать` | `say2` | метод |
| `СКАЗАТЬ` | `SAY` | поле |
| `СКАЗАТЬ_БЛИЖЕ` | `SAY_NEAREST` | поле |
| `СКАЗАТЬ_НЕ_ПОЗЖЕ` | `SAY_NOT_LATER` | поле |
| `СКАЗАТЬ_ПРОБУЕТ` | `SAY_TRY` | поле |
| `сказатьВ` | `sayIn` | поле |
| `сказатьВетка` | `sayBranch` | метод |
| `сказатьВставая` | `sayGettingUp` | метод |
| `сказатьВылез` | `sayClimbedOut` | метод |
| `сказатьДо` | `sayTo` | поле |
| `сказатьЖителю` | `sayVillager` | метод |
| `сказатьЗаметил` | `sayNoticed` | поле |
| `сказатьЗарылся` | `sayBurrowed` | поле |
| `сказатьКакДоехал` | `sayHowArrived` | метод |
| `сказатьМожно` | `sayMay` | метод |
| `сказатьНаБерегу` | `sayOnPrepShore` | метод |
| `сказатьНаВзгляд` | `sayOnPrepGaze` | метод |
| `сказатьНаХоду` | `sayOnPrepMove` | метод |
| `сказатьНетПосле` | `sayNoAfter` | поле |
| `сказатьНеХватает` | `sayNotGrip` | метод |
| `сказатьПередВодой` | `sayBeforeWater` | метод |
| `сказатьПримету` | `sayLandmark` | метод |
| `сказатьПро` | `sayAboutIt` | метод |
| `сказатьПроДерево` | `sayAboutItTree` | метод |
| `сказатьПроЗлого` | `sayAboutItAngry` | метод |
| `сказатьПроНебо` | `sayAboutItSky` | метод |
| `сказатьПроНовую` | `sayAboutItNew` | метод |
| `сказатьПроРыбу` | `sayAboutItFish` | метод |
| `сказатьПрощай` | `sayGoodbye` | метод |
| `сказатьСЛицом` | `sayWithFaceSkin` | метод |
| `сказатьТебе` | `sayYouDat` | метод |
| `сказатьЧтоВидит` | `sayWhatSaw` | метод |
| `сказатьШахта` | `sayMine` | метод |
| `скала` | `rock` | метод |
| `СКАЛА_X` | `ROCK_X` | поле |
| `СКАЛА_Z` | `ROCK_Z` | поле |
| `СКАЛА_ВЫСОТА` | `ROCK_HEIGHT` | поле |
| `скалк` | `rockShort` | поле |
| `СКАН` | `SCAN` | поле |
| `скан` | `scan` | поле |
| `СКАН_ДО` | `SCAN_TO` | поле |
| `СКАН_ОТ` | `SCAN_OFF_FROM` | поле |
| `СКАН_ТОЧЕК_ДО` | `SCAN_POINT_TO` | поле |
| `СКАН_ТОЧЕК_ОТ` | `SCAN_POINT_OFF_FROM` | поле |
| `СКАН_ШАГ_ДО` | `SCAN_STEP_TO` | поле |
| `СКАН_ШАГ_ОТ` | `SCAN_STEP_OFF_FROM` | поле |
| `скВбок` | `skAside` | поле |
| `сквозной` | `through` | метод |
| `сквозь` | `through` | метод |
| `СКВОЗЬ_СТЕКЛО` | `THROUGH_GLASS` | поле |
| `скелет` | `skeleton` | метод |
| `скелетУ` | `skeletonBy` | метод |
| `скелетыНаСтенде` | `skeletonOnPrepWall` | поле |
| `сКлеткиПодНогами` | `withCellUnderFeet` | метод |
| `СКЛОН` | `SLOPE` | поле |
| `скНакл` | `skTilt` | поле |
| `СКОБА` | `BRACKET` | поле |
| `СКОБА_БАЛКА` | `BRACKET_BEAM` | поле |
| `СКОБА_СТОЙКА` | `BRACKET_RACK` | поле |
| `скобы` | `bracket` | метод |
| `сколько` | `howMany` | метод, поле |
| `сколькоВМешке` | `howManyInSack` | метод |
| `сколькоНеБрёвен` | `howManyNotLog` | метод |
| `сколькоУНего` | `howManyByHim` | метод |
| `скоро` | `soon` | метод |
| `скорость` | `speed` | метод, поле |
| `СКОРОСТЬ_ВИГЛА` | `SPEED_WIGGLE` | поле |
| `СКОРОСТЬ_ГЛАЗ` | `SPEED_EYE` | поле |
| `СКОРОСТЬ_ГОЛОВЫ` | `SPEED_HEAD` | поле |
| `СКОРОСТЬ_ДА` | `SPEED_YES` | поле |
| `СКОРОСТЬ_НЕТ` | `SPEED_NO` | поле |
| `скоростьВбок` | `speedAside` | поле |
| `скоростьВигла` | `speedWiggle` | поле |
| `скоростьНаклона` | `speedTilt` | поле |
| `скоростьУдара` | `speedHit` | поле |
| `сКрипером` | `withCreeper` | метод |
| `скрыт` | `hidden` | метод |
| `скрыть` | `hidden` | метод |
| `сл` | `sl` | поле |
| `слабее` | `weaker` | метод |
| `СЛАТЬ_НЕ_ЧАЩЕ` | `SEND_NOT_OFTEN` | поле |
| `СЛЕД` | `TRACK` | поле |
| `следВниз` | `trackDown` | поле |
| `следит` | `track` | метод, поле |
| `следить` | `track` | метод |
| `следитьЗаТобой` | `trackBehindByYou` | метод |
| `следитьНаверху` | `trackUp` | метод |
| `следМорг` | `trackBlink` | поле |
| `следРаз` | `trackTimeN` | поле |
| `следСердце` | `trackHeart` | поле |
| `следующая` | `next` | метод |
| `следующаяФраза` | `nextPhrase` | метод |
| `следующаяЦель` | `nextGoals` | метод |
| `следующее` | `next` | метод |
| `следующееБревно` | `nextLog` | метод |
| `следующееДело` | `nextTask` | метод |
| `следующий` | `next` | метод, поле |
| `СЛЕДУЮЩИЙ_ПРИ_РАЗМАХЕ` | `NEXT_AT_SPAN` | поле |
| `следы` | `track` | поле |
| `слежкаМимо` | `trackPast` | поле |
| `слежу` | `track2` | поле |
| `слез` | `climbedDown` | метод |
| `СЛЕЗ_X` | `CLIMBED_DOWN_X` | поле |
| `СЛЕЗ_Z` | `CLIMBED_DOWN_Z` | поле |
| `слезает` | `climbedDown` | метод, поле |
| `СЛЕЗАЕТ` | `CLIMBED_DOWN` | константа |
| `слезтьИли` | `climbedDownOr` | метод |
| `СЛЕПОК` | `CAST` | поле |
| `слепокМира` | `castWorld` | метод |
| `слеш` | `slash` | метод, поле |
| `слизень` | `slime` | метод |
| `СЛИТКИ` | `INGOT` | константа |
| `слитков` | `ingot` | метод, поле |
| `слитковПодНеё` | `ingotUnderHerAcc` | поле |
| `слитковУНего` | `ingotByHim` | метод |
| `слиток` | `ingot` | метод |
| `слить` | `merge` | метод |
| `слова` | `word` | поле |
| `словами` | `word` | метод, поле |
| `слово` | `word` | метод, поле |
| `СЛОВО_ОТДАТЬ` | `WORD_FROM_GIVE` | поле |
| `словом` | `word` | метод |
| `сложить` | `stackUp` | метод |
| `слои` | `layer` | поле |
| `слой` | `layer` | метод, поле |
| `сломал` | `broke2` | метод, поле |
| `СЛОМАЛ` | `BROKE` | поле |
| `Сломал` | `broke` | метод, ещё и тип, см. выше |
| `сломалась` | `broke` | метод |
| `сломаласьВ` | `brokeIn` | поле |
| `сломалГде` | `brokeWhere` | метод, поле |
| `сломалЗаложенное` | `brokeFilledIn` | поле |
| `СЛОМАЛИ` | `BROKE` | поле |
| `сломалКогда` | `brokeWhen` | метод, поле |
| `сломалКто` | `brokeWho` | метод, поле |
| `сломалРядом` | `brokeNearby` | метод |
| `сломался` | `broke` | поле |
| `сломалсяКлиент` | `brokeClient` | поле |
| `сломан` | `broke` | поле |
| `сломана` | `broke` | метод, поле |
| `сломанаСвоя` | `brokeOwn` | поле |
| `сломануЗабыть` | `brokeForgets` | метод |
| `сломать` | `withBreaks` | метод |
| `сломаться` | `broke2` | метод |
| `СЛОТОВ_МЕШКА` | `SLOT_SACK` | поле |
| `слоёв` | `layer` | поле |
| `слух` | `hearing` | поле |
| `случ` | `rand` | метод |
| `случай` | `caseName` | метод, поле |
| `СЛУЧАЙ` | `CASE` | поле |
| `СЛУЧАЙНЫХ` | `RANDOM` | поле |
| `случайСна` | `caseSleep` | метод |
| `СЛУШАЕМ` | `LISTEN` | поле |
| `слушаем` | `listen` | метод |
| `слушает` | `listen` | метод |
| `СЛУШАЕТ_ДО` | `LISTEN_TO` | поле |
| `СЛУШАЕТ_ОТ` | `LISTEN_OFF_FROM` | поле |
| `слушаетДо` | `listenTo` | поле |
| `слушаетСам` | `listenSelf` | метод |
| `слушал` | `listen2` | поле |
| `слушалВ` | `listenIn` | поле |
| `слушать` | `listen` | метод |
| `СЛУШАТЬ_РАЗ_В` | `LISTEN_TIME_N_IN` | поле |
| `слышал` | `listen` | поле |
| `слышат` | `listen2` | метод |
| `слышен` | `listen3` | поле |
| `СЛЫШИТ` | `LISTEN` | поле |
| `слышит` | `listen` | метод |
| `СЛЫШИТ_НА_БЕГУ` | `LISTEN_ON_PREP_RUN` | поле |
| `СЛЫШНО` | `LISTEN2` | поле |
| `слышноНевидных` | `listenUnseen` | метод |
| `слышуНевидного` | `listenUnseen2` | метод |
| `смX` | `cmX` | поле |
| `смY` | `cmY` | поле |
| `смен` | `shiftN` | поле |
| `СМЕН` | `SHIFT_N` | поле |
| `СМЕНА_ВЫХОД` | `SHIFT_N_EXIT` | поле |
| `СМЕНА_УХОД` | `SHIFT_N_DEPARTURE` | поле |
| `СМЕНА_ЦЕЛИ` | `SHIFT_N_GOALS` | поле |
| `сменаВ` | `shiftNIn` | поле |
| `сменаЗа` | `shiftNBehind` | метод |
| `сменаНаХоду` | `shiftNOnPrepMove` | поле |
| `сменилась` | `shiftN` | поле |
| `сменился` | `shiftN` | метод |
| `сменилЦельВ` | `shiftNGoalsIn` | поле |
| `сменуДорогиСбросить` | `shiftNRoadReset` | метод |
| `смерил` | `measure` | поле |
| `смерить` | `measure2` | метод |
| `смерть` | `deaths` | поле |
| `сМетками` | `withMark` | метод |
| `сМеткой` | `withMark2` | метод |
| `сМечом` | `withSword` | метод |
| `сМечомВМешке` | `withSwordInSack` | метод |
| `смешать` | `mix` | метод |
| `смещение` | `offset` | поле |
| `смотрел` | `look2` | поле |
| `смотрелВ` | `lookIn` | поле |
| `смотрелНаТебя` | `lookOnPrepYouDat` | метод, поле |
| `смотрелНаТочку` | `lookOnPrepPoint` | метод, поле |
| `смотреть` | `look2` | метод, поле |
| `СМОТРЕТЬ` | `LOOK2` | поле |
| `СМОТРЕТЬ_ДО` | `LOOK_TO` | поле |
| `СМОТРЕТЬ_КАЖДЫЕ` | `LOOK_EVERY` | поле |
| `СМОТРЕТЬ_НА_ДЕРЕВО` | `LOOK_ON_PREP_TREE` | поле |
| `СМОТРЕТЬ_ОТ` | `LOOK_OFF_FROM` | поле |
| `смотретьДальше` | `lookFar` | метод |
| `смотретьНа` | `lookOnPrep` | метод |
| `смотретьНаВещь` | `lookOnPrepThing` | поле |
| `смотретьНаОбидчика` | `lookOnPrepHurt` | поле |
| `смотретьПокаГоворит` | `lookForNowSay` | метод |
| `смотрит` | `look3` | метод, поле |
| `СМОТРИТ` | `LOOK2` | константа |
| `СМОТРИТ_ДО` | `LOOK_TO` | поле |
| `СМОТРИТ_ОТ` | `LOOK_OFF_FROM` | поле |
| `смотритНа` | `lookOnPrep` | метод |
| `смотритНаВзрыв` | `lookOnPrepBlast` | метод |
| `смотритНаЗлого` | `lookOnPrepAngry` | метод |
| `смотритНаНебо` | `lookOnPrepSky` | метод |
| `смотритПодРеплику` | `lookUnderLineSpoken` | метод |
| `смотритПокаГоворит` | `lookForNowSay2` | метод |
| `смотритС` | `lookWith2` | поле |
| `смотрю` | `look` | поле |
| `смотрюЖдатьДо` | `lookWaitTo` | поле |
| `смотрюНа` | `lookOnPrep` | поле |
| `смотрюНачал` | `lookBegan` | поле |
| `смотрюЧья` | `lookWhose` | поле |
| `снаружи` | `outside` | метод |
| `снаружиВстать` | `outsideGettingUp` | метод |
| `снаружиДождь` | `outsideRain` | метод |
| `снаряжение` | `gear` | метод, поле |
| `снаряжён` | `gear` | метод |
| `сначала` | `withBegan` | метод |
| `сначалаНаружу` | `withBeganOutward` | метод |
| `СНЕГ` | `SNOW` | поле, константа |
| `снег` | `snow` | метод |
| `снегБыл` | `snowWas` | поле |
| `снегЖдёт` | `snowWait` | поле |
| `СНЕСЛО` | `SNOW` | поле |
| `снимки` | `snapshot` | поле |
| `снимок` | `snapshot` | метод |
| `снова` | `again` | метод, поле |
| `СНОВА` | `AGAIN` | поле |
| `СНОВА_ДОСТАЁТ` | `AGAIN_TOOK_OUT` | поле |
| `сНовым` | `withNew` | метод |
| `снять` | `tookOff` | метод |
| `снятьДляОкна` | `tookOffForWindow` | метод |
| `снятьЖивое` | `tookOffAlive` | метод |
| `снятьЗапретыПоМесту` | `tookOffBanAlongPlace` | метод |
| `снятьЗапрос` | `tookOffRequest` | метод |
| `снятьКостюм` | `tookOffCostume` | метод |
| `снятьПовышение` | `tookOffPromotion` | метод |
| `СОБИРАТЬ` | `GATHER` | поле, константа |
| `собирать` | `gather` | поле |
| `СОБИРАТЬ_ДОЛЬШЕ` | `GATHER_LONG` | поле |
| `собрал` | `withTake` | метод |
| `собрать` | `withTake` | метод |
| `СОБРАТЬ` | `WITH_TAKE` | поле, константа |
| `СОБРАТЬ_ПОСЛЕ` | `WITH_TAKE_AFTER` | поле |
| `собратьНабор` | `withTakeSet` | метод |
| `событие` | `event` | метод |
| `СОБЫТИЕ` | `EVENT` | поле |
| `событияДома` | `eventHome` | метод, поле |
| `СОВСЕМ` | `QUITE` | поле |
| `согнал` | `droveAway` | метод |
| `согнали` | `droveAway2` | поле |
| `СОГНАЛИ_ДОМОЙ` | `DROVE_AWAY_HOME` | поле |
| `СОГНАЛИ_РАЗ_В` | `DROVE_AWAY_TIME_N_IN` | поле |
| `согналиВ` | `droveAwayIn` | поле |
| `солнце` | `sun` | поле |
| `СОЛНЦЕ` | `SUN` | поле |
| `солнцеВидно` | `sunSaw` | метод |
| `солнцеВысоко` | `sunHeight` | метод |
| `сомкнуть` | `closeUp` | метод |
| `СОН_НЕТ_ВТОРОЙ` | `DREAM_NO_SECOND` | поле |
| `СОН_ОДИН_ДАЛЕКО` | `DREAM_ONE_FAR` | поле |
| `СОН_ТЫ_НЕДАЛЕКО` | `DREAM_YOU_NOT_FAR` | поле |
| `СОН_ТЫ_ПОСТАВИЛ` | `DREAM_YOU_SET_DOWN` | поле |
| `СОН_ТЫ_ТУТ` | `DREAM_YOU_THERE` | поле |
| `сонные` | `dream` | метод |
| `СОННЫЕ_ВЕКИ` | `DREAM_EYELID` | поле |
| `СОННЫЕ_С` | `DREAM_WITH` | поле |
| `сонныеВеки` | `dreamEyelid` | метод |
| `сонныеКлиент` | `dreamClient` | поле |
| `сонныйВерх` | `dreamTop` | метод |
| `сообщил` | `reported` | поле |
| `сорвался` | `brokeLoose` | метод |
| `соседи` | `neighbor` | метод |
| `СОСЕДИ_ТУТ` | `NEIGHBOR_THERE` | поле |
| `состоялась` | `tookPlace` | метод |
| `состояние` | `state` | метод, поле |
| `сОхоты` | `withHunt` | метод |
| `сохранить` | `saved` | метод |
| `СПАВНЕР_ПАУКОВ` | `SPAWNER_SPIDER` | поле |
| `СПАВНЕР_СЛИЗНЕЙ` | `SPAWNER_SLIME` | поле |
| `спавнерЗаСтеной` | `spawnerBehindWall` | метод |
| `спавнерНаМесте` | `spawnerOnPrepPlace` | метод |
| `спавнерПауков` | `spawnerSpider` | метод |
| `спавнерСломан` | `spawnerBroke` | метод |
| `спавнеры` | `spawner` | поле |
| `спал` | `sleep` | поле |
| `СПАСАЛСЯ` | `ESCAPED` | поле |
| `спасался` | `escaped` | поле |
| `СПАСИБО` | `THANKS` | константа |
| `спасся` | `escaped` | метод |
| `СПАТЬ_ПОД_ДОЖДЁМ` | `SLEEP_UNDER_RAIN` | поле |
| `спелыйУрожай` | `ripeHarvest` | метод |
| `сперваДомой` | `firstOfAllHome` | поле |
| `сперваНаверх` | `firstOfAllUp` | метод |
| `СПЕРЕДИ_ЗА_ЩИТОМ` | `AHEAD_BEHIND_SHIELD` | поле |
| `СПЕРЕДИ_СЧИТАЕТ` | `AHEAD_COUNTS` | поле |
| `СПЕРЕДИ_ТИКОВ` | `AHEAD_TICK` | поле |
| `СПЕРЕДИ_УГОЛ` | `AHEAD_CORNER` | поле |
| `спередиНеДо` | `aheadNotTo` | поле |
| `спередиС` | `aheadWith` | поле |
| `сПерелётом` | `withFlight` | метод |
| `список` | `list` | метод |
| `спит` | `sleep` | метод, поле |
| `СПИТ_ДОЛГО` | `SLEEP_LONG` | поле |
| `спитДолго` | `sleepLong` | метод |
| `спланировать` | `planIt` | метод |
| `СПЛЮ_ДНЁМ` | `SLEEP_DAY` | поле |
| `сПоказом` | `withShow` | метод |
| `СПОКОЕН_ДАЛЬШЕ` | `CALM_FAR` | поле |
| `СПОКОЙНО` | `CALM` | поле |
| `спокойно` | `calm` | метод |
| `СПОКОЙНО_УБИТ` | `CALM_KILLED` | поле |
| `СПОКОЙНОЙ_НОЧИ` | `CALM_NIGHTS` | поле |
| `спокойноС` | `calmWith` | метод, поле |
| `спокойный` | `calm` | метод |
| `СПОСОБ_ЗЛЫЕ` | `WAY_ANGRY` | поле |
| `справа` | `right` | метод |
| `спрайт` | `sprite` | метод, поле |
| `спрайтСлева` | `spriteFromTheLeft` | метод |
| `спросил` | `askedQuestion` | поле |
| `спросилВ` | `askedQuestionIn` | поле |
| `СПРОСИТЬ` | `ASKED_QUESTION` | константа |
| `спросить` | `askedQuestion` | метод |
| `СПРОСЬБОЙ` | `REQUEST_WORD` | поле |
| `СПРЯТАЛСЯ` | `HID2` | поле |
| `спрятался` | `hid2` | метод, поле |
| `спрятана` | `hid` | метод |
| `спугнули` | `scaredOff` | метод |
| `СПУСК` | `DESCENT` | константа |
| `спуск` | `descent` | метод |
| `спускайся` | `descent2` | метод |
| `спускПешком` | `descentOnFoot` | метод |
| `спускСадится` | `descentSits` | метод |
| `спускТормозит` | `descentBraking` | метод |
| `спустился` | `descent` | метод |
| `СПУСТИЛСЯ_ЧЕРЕЗ` | `DESCENT_ACROSS_PREP` | поле |
| `спустилсяВ` | `descentIn` | поле |
| `спустилсяВместе` | `descentInPlace` | метод |
| `сразу` | `atOnceNow` | метод |
| `сразуИдём` | `atOnceNowGo` | поле |
| `сразуПросит` | `atOnceNowAsked` | метод, поле |
| `средство` | `means` | поле |
| `срок` | `term` | метод, поле |
| `срочно` | `urgent` | поле |
| `СРОЧНО` | `URGENT` | поле |
| `СРУБ_X` | `LOG_HOUSE_X` | поле |
| `СРУБ_Z` | `LOG_HOUSE_Z` | поле |
| `срубил` | `logHouse` | метод |
| `срубленное` | `felled` | метод |
| `срубленные` | `logHouse2` | поле |
| `СРУБЛЕННЫХ` | `LOG_HOUSE` | поле |
| `срубленоДляПроверки` | `logHouseForCheck` | метод |
| `сРуки` | `withHand` | поле |
| `СРЫВОВ` | `BREAKDOWNS` | поле |
| `срывов` | `breakdowns` | поле |
| `ст` | `st` | поле |
| `ставит` | `places` | поле |
| `ставитГолову` | `placesHead` | метод, поле |
| `ставитКончил` | `placesEnded` | метод |
| `ставитНачал` | `placesBegan` | метод |
| `ставитПечку` | `placesFurnace` | поле |
| `СТАВИТЬ` | `PLACES` | поле |
| `СТАВИТЬ_ВПЛОТНУЮ` | `PLACES_CLOSE` | поле |
| `ставитьВ` | `placesIn` | поле |
| `ставитьЛицо` | `placesFaceSkin` | метод |
| `стадия` | `stage` | метод |
| `стадияТрещин` | `stageCracks` | метод |
| `СТАДО` | `HERD` | поле |
| `СТАДО_ОТКРЫТ` | `HERD_OPENS` | поле |
| `СТАДО_СТУПЕНЬ` | `HERD_TIER` | поле |
| `СТАК` | `STACK` | поле |
| `стаки` | `stack` | метод |
| `СТАЛ_ДОМ` | `BECAME_HOME` | поле |
| `сталактит` | `stalactite` | метод |
| `СТАЛАКТИТ_ВЫШЕ` | `STALACTITE_HIGHER` | поле |
| `сталактиты` | `stalactite` | метод |
| `стало` | `became` | поле |
| `сталУгрозой` | `becameThreat` | метод |
| `старая` | `old` | поле |
| `староеМесто` | `oldPlace` | метод |
| `старт` | `startN` | поле |
| `стартОтНог` | `startNOffFromFeet` | поле |
| `старые` | `old` | метод, поле |
| `СТАРЫЙ` | `OLD` | поле |
| `старыйЗначок` | `oldIcon` | метод |
| `старыйКруг` | `oldCircle` | метод |
| `стать` | `became` | метод, поле |
| `ствол` | `trunk` | метод |
| `стволы` | `trunk2` | поле |
| `створкаЗадевает` | `shutterGrazes` | метод |
| `створкуСДороги` | `shutterWithRoad` | метод |
| `СТЕКЛО` | `GLASS` | поле, константа |
| `стеклоФонаря` | `glassLantern` | метод |
| `сТекстом` | `withText` | метод |
| `стелитьВообще` | `spreadAtAll` | метод |
| `стена` | `wall` | метод, поле |
| `СТЕНА` | `WALL` | поле, константа |
| `СТЕНА_БЛИЖЕ` | `WALL_NEAREST` | поле |
| `СТЕНА_ДО` | `WALL_TO` | поле |
| `СТЕНА_НЕ_БОЛЬШЕ` | `WALL_NOT_MORE` | поле |
| `СТЕНА_ОТ` | `WALL_OFF_FROM` | поле |
| `СТЕНД` | `WALL` | поле |
| `стенка` | `wall` | метод |
| `стенкаОткрыта` | `wallOpens` | метод |
| `стенки` | `wall` | метод |
| `стенкиПоказаны` | `wallShow` | поле |
| `стенкиШахтыПоказаны` | `wallMineShow` | поле |
| `стены` | `wall2` | метод, поле |
| `СТЕНЫ` | `WALL` | константа |
| `стережёт` | `guards` | метод, поле |
| `стеречь` | `guards2` | метод |
| `СТЕРЕЧЬ` | `GUARDS` | поле |
| `СТЕРЕЧЬ_ДРУГОГО` | `GUARDS_OTHER` | поле |
| `стеречьГлазами` | `guardsEye` | метод |
| `стеречьМожно` | `guardsMay` | метод |
| `СТЕРЖЕНЬ` | `ROD` | поле |
| `стихнуть` | `quietDown` | метод |
| `СТОБОЙ_УКРЫТИЕ` | `WITH_YOU_SHELTERED` | поле |
| `сТобойПрячется` | `withByYouHid` | метод |
| `стоим` | `stands` | метод, поле |
| `стоит` | `stands` | метод, поле |
| `стоитВВоде` | `standsInWater` | метод |
| `стоитГде` | `standsWhere` | поле |
| `стоитГлядя` | `standsLook` | метод |
| `стоитДо` | `standsTo` | поле |
| `стоитЗаТобой` | `standsBehindByYou` | метод |
| `стоитНаЗвук` | `standsOnPrepSound` | метод |
| `стоитНаЗвукДо` | `standsOnPrepSoundTo` | поле |
| `стоитНаМесте` | `standsOnPrepPlace` | метод |
| `стоитНаНельзя` | `standsOnPrepCannot` | метод |
| `стоитРядом` | `standsNearby` | метод |
| `стоитС` | `standsWith` | поле |
| `стоитСейчас` | `standsNow` | поле |
| `стоитСТобой` | `standsWithYou` | метод |
| `стоитТик` | `standsTick` | поле |
| `СТОИШЬ_РЯДОМ` | `STANDS_NEARBY` | поле |
| `столб` | `pillar` | метод, поле |
| `СТОЛБ` | `PILLAR` | поле, константа |
| `СТОЛБ_X` | `PILLAR_X` | поле |
| `СТОЛБ_Z` | `PILLAR_Z` | поле |
| `СТОЛБ_ВВЕРХ` | `PILLAR_UP` | поле |
| `СТОЛБ_ВНИЗ` | `PILLAR_DOWN` | поле |
| `СТОЛБ_ДО` | `PILLAR_TO` | поле |
| `СТОЛБ_МАКС` | `PILLAR_MAX` | поле |
| `СТОЛБ_ОТРЫВ` | `PILLAR_BREAKAWAY` | поле |
| `столбБыл` | `pillarWas` | поле |
| `столбГоден` | `pillarFit` | метод |
| `СТОЛБИК_РУДА` | `PILLAR_ORE` | поле |
| `столбКТебе` | `pillarTowardYou` | метод, поле |
| `столбов` | `pillar` | метод, поле |
| `столбцы` | `pillar` | поле |
| `столбыЗабора` | `pillarFence` | метод |
| `столкнул` | `pushed` | поле |
| `СТОЛКНУЛ_ТИКОВ` | `PUSHED_TICK` | поле |
| `СТОН_УГОЛ` | `MOAN_CORNER` | поле |
| `стонать` | `moan` | метод |
| `стонБыл` | `moanWas` | поле |
| `стонВ` | `moanIn` | метод, поле |
| `стонГде` | `moanWhere` | поле |
| `стонПосле` | `moanAfter` | метод |
| `СТОНУТ` | `MOAN` | поле |
| `стоп` | `stop` | метод |
| `сТопором` | `withAxe` | метод, поле |
| `сТорговцем` | `withTrader` | метод |
| `сторож` | `guards` | метод |
| `СТОРОН` | `SIDES` | поле |
| `СТОРОНА` | `SIDES` | поле |
| `сторона` | `sides` | метод |
| `сторонаВНоре` | `sidesInBurrow` | поле |
| `сторонаВНореДо` | `sidesInBurrowTo` | поле |
| `сторонился` | `sides` | метод, поле |
| `сторонится` | `sides2` | метод |
| `СТОРОНИТСЯ_НЕ_ЧАЩЕ` | `SIDES_NOT_OFTEN` | поле |
| `СТОРОНЫ` | `SIDES` | поле |
| `стороны` | `sides` | метод, поле |
| `стоя` | `stands` | метод |
| `СТОЯ` | `STANDS` | константа |
| `СТОЯЛ` | `STANDS` | поле |
| `стоялВ` | `standsIn` | поле |
| `СТОЯЛИ` | `STANDS` | поле |
| `стояло` | `stands` | поле |
| `стоялТиков` | `standsTick` | поле |
| `стоять` | `stands2` | метод, поле |
| `СТОЯТЬ` | `STANDS` | константа |
| `СТОЯТЬ_ДО` | `STANDS_TO` | поле |
| `СТОЯТЬ_ОТ` | `STANDS_OFF_FROM` | поле |
| `стоятьМожно` | `standsMay` | метод |
| `стоятьНаЗвук` | `standsOnPrepSound2` | метод |
| `стоятьУ` | `standsBy` | метод |
| `страница` | `page` | метод |
| `страницаПовышения` | `pagePromotion` | метод |
| `СТРАХ` | `FEAR_N` | поле |
| `СТРАХ_ЩЕЛЬ` | `FEAR_N_GAP_N` | поле |
| `страшный` | `fearN` | метод, поле |
| `стрела` | `arrow` | метод |
| `СТРЕЛА_X` | `ARROW_X` | поле |
| `СТРЕЛА_Z` | `ARROW_Z` | поле |
| `СТРЕЛА_ДО_ТЕБЯ` | `ARROW_TO_YOU_DAT` | поле |
| `стрелаНаБегу` | `arrowOnPrepRun` | метод |
| `стрелаПопала` | `arrowHitIt` | метод |
| `стрелкиВСчёте` | `arrowOnAccount` | метод |
| `стрелок` | `arrow2` | метод, поле |
| `СТРЕЛЫ` | `ARROW` | поле |
| `стрелыВНего` | `arrowInHim` | поле |
| `СТРЕЛЬНУТЬ` | `ARROW` | поле |
| `СТРИЧЬ` | `HAIRCUT` | константа |
| `СТРОИТ` | `BUILDING` | константа |
| `строитель` | `building2` | метод |
| `строитКоробку` | `buildingBox` | метод |
| `строитСтолб` | `buildingPillar` | метод |
| `СТРОИТЬ` | `BUILDING` | поле |
| `строить` | `building3` | метод, поле |
| `СТРОИТЬ_НС` | `BUILDING_NS` | поле |
| `строитьЕслиНет` | `buildingIfNo` | метод, поле |
| `строишьРядом` | `buildingNearby` | метод |
| `стройДомик` | `buildingHome` | метод |
| `стройка` | `building` | метод |
| `СТРОК` | `LINES` | поле |
| `строка` | `lines` | метод, поле |
| `СТРОКА` | `LINES` | поле |
| `строки` | `lines` | метод |
| `строкиВопроса` | `linesQuestion` | поле |
| `строкиЦветка` | `linesFlower` | метод |
| `строкКлиента` | `linesClient` | поле |
| `строю` | `building` | поле |
| `строя` | `building` | поле |
| `СТРУЙКА_X` | `TRICKLE_X` | поле |
| `СТРУЙКА_Z` | `TRICKLE_Z` | поле |
| `струя` | `trickle` | метод |
| `СТУК` | `KNOCK` | поле |
| `СТУКОВ` | `KNOCK` | поле |
| `стуков` | `knock` | поле |
| `СТУП_МЕЖДУ` | `STEP_BETWEEN` | поле |
| `СТУП_МС` | `STEP_MS` | поле |
| `СТУП_С` | `STEP_WITH` | поле |
| `ступеней` | `step` | поле |
| `ступени` | `step` | метод, поле |
| `СТУПЕНИ` | `STEP` | поле |
| `СТУПЕНЬ` | `TIER` | поле |
| `ступень` | `tier` | метод, поле |
| `ступеньБориПоказана` | `tierBoryaShow` | поле |
| `ступеньБояПоказана` | `tierFearShow` | поле |
| `ступеньБрони` | `tierArmor` | метод |
| `ступеньВетки` | `tierBranch` | метод |
| `СТУПЕНЬКА` | `STAIR` | константа |
| `ступенька` | `stair` | метод |
| `ступенькаВпереди` | `stairAhead` | метод |
| `ступеньКирки` | `tierPickaxe` | метод |
| `ступенькой` | `step` | метод |
| `ступеньМеча` | `tierSword` | метод |
| `ступеньСадаПоказана` | `tierGardenShow` | поле |
| `ступеньСтадаПоказана` | `tierHerdShow` | поле |
| `ступеньСтенда` | `tierWall` | метод |
| `ступеньУ` | `tierBy` | метод |
| `ступеньШахтыПоказана` | `tierMineShow` | поле |
| `СТУЧАТЬ` | `KNOCK` | константа |
| `суд` | `judgment` | поле |
| `судил` | `judgment` | метод |
| `судилВ` | `judgmentIn` | поле |
| `судилПодарок` | `judgmentGift` | метод |
| `судить` | `judgment2` | метод |
| `судитьКамень` | `judgmentStone` | метод |
| `сумма` | `sum` | метод |
| `СУНДУК` | `CHEST` | поле, константа |
| `сундук` | `chest` | метод, поле |
| `СУНДУК_НЕ_НУЖЕН` | `CHEST_NOT_NEED` | поле |
| `сундукВДоме` | `chestInHome` | метод |
| `сундукДома` | `chestHome` | метод |
| `сундуки` | `chest2` | метод |
| `СУНДУКИ` | `CHEST` | константа |
| `СУНДУКИ_ДО` | `CHEST_TO` | поле |
| `сундукиДома` | `chestHome` | метод |
| `сундукКуда` | `chestWhereTo` | метод, поле |
| `СУНДУКОВ` | `CHEST` | поле |
| `сундуков` | `chest2` | поле |
| `сундукС` | `chestWith` | метод |
| `сундукСБрёвнами` | `chestWithLogs` | метод |
| `сундукСЕдой` | `chestGreyHaired` | метод |
| `сундукСМестом` | `chestWithPlace` | метод |
| `сундукССаженцами` | `chestSapling` | метод |
| `сундукШаг` | `chestStep` | поле |
| `СУТКИ` | `DAY_LENGTH` | поле |
| `сухихВокруг` | `dryAround` | метод |
| `сухо` | `dry` | метод |
| `СУХО` | `DRY` | константа |
| `СУХО_ВОКРУГ` | `DRY_AROUND` | поле |
| `сухоТиков` | `dryTick` | поле |
| `сухоТут` | `dryThere` | метод |
| `сухоУТебя` | `dryTowardYou` | метод |
| `суша` | `dry` | метод |
| `СУША_X` | `DRY_X` | поле |
| `СУША_Z` | `DRY_Z` | поле |
| `сходов` | `descents` | поле |
| `сцен` | `scene` | поле |
| `сцена` | `scene` | метод, поле |
| `сценка` | `scene` | метод, поле |
| `СЧИТАЕТ` | `COUNTS` | поле |
| `считать` | `counts` | метод |
| `СЧИТАТЬ` | `COUNTS` | поле |
| `считатьДелатьРядом` | `countsDoesNearby` | метод |
| `считатьЗаСпиной` | `countsBehindBackN` | метод |
| `считатьКамняРядом` | `countsStoneNearby` | метод |
| `считатьРядом` | `countsNearby` | метод |
| `считатьСкорость` | `countsSpeed` | метод |
| `считатьТут` | `countsThere` | метод |
| `считатьУВхода` | `countsEntrance` | метод |
| `счёт` | `tally` | метод, поле |
| `СЧЁТ_ПОМНИТ` | `TALLY_REMEMBERS` | поле |
| `съедено` | `ate` | поле |
| `СЪЕДОБНАЯ_ЕДА` | `ATE_FOOD` | поле |
| `съел` | `ate2` | поле |
| `сыплетсяСверху` | `spillsWithTop` | метод |
| `сыпучее` | `spills` | метод |
| `СЫРОЕ` | `RAW` | поле |
| `сырой` | `raw` | поле |
| `сырые` | `raw` | поле |
| `сырья` | `raw` | поле |
| `сырьяУНего` | `rawByHim` | метод |
| `сырьё` | `raw` | метод |
| `сытость` | `satiety` | метод, поле |
| `СЫТОСТЬ` | `SATIETY` | поле |
| `сытостьИз` | `satietyFrom` | поле |
| `т` | `tr` | метод, поле |
| `ТА_ЖЕ` | `THAT_SAME` | поле |
| `ТА_ЖЕ_ТОЧКА` | `THAT_SAME_POINT` | поле |
| `ТАБЛ` | `TABLE` | поле |
| `ТАБЛ_X` | `TABLE_X` | поле |
| `ТАБЛ_БУКВЫ` | `TABLE_LETTERS` | поле |
| `ТАБЛ_В` | `TABLE_IN` | поле |
| `ТАБЛ_МС` | `TABLE_MS` | поле |
| `ТАБЛ_С` | `TABLE_WITH` | поле |
| `ТАБЛ_ТЕНЬ` | `TABLE_SHADOW` | поле |
| `ТАБЛ_Ш` | `TABLE_SH` | поле |
| `ТАБЛИЦА` | `TABLE` | поле |
| `ТАБЛИЧКА` | `TABLE` | поле |
| `табличка` | `table` | метод |
| `тает` | `melts` | метод |
| `тамЖе` | `thereSame` | метод |
| `ТАРАН` | `RAM` | поле |
| `твоей` | `your` | метод |
| `твоихСмертей` | `yourDeaths` | поле |
| `твой` | `your` | метод, поле |
| `ТВОЙ_УРОН` | `YOUR_DAMAGE` | поле |
| `твойБлок` | `yourBlock` | метод |
| `твойСундук` | `yourChest` | метод, поле |
| `ТВОЯ` | `YOUR` | поле, константа |
| `твоя` | `your2` | поле |
| `ТВОЯ_ЗАНЯТА` | `YOUR_OCCUPIED` | константа |
| `ТВОЁ` | `YOUR` | поле |
| `твоё` | `your` | поле |
| `ТВОЁ_ВБОК` | `YOUR_ASIDE` | поле |
| `ТВОЁ_ВВЕРХ` | `YOUR_UP` | поле |
| `твоёБрёвна` | `yourLog` | поле |
| `твоёИлиНужное` | `yourOrNeed` | метод |
| `твоёНаКроне` | `yourOnPrepCrown` | метод |
| `твоёРядом` | `yourNearby` | метод |
| `твоёСейчас` | `yourNow` | метод |
| `твоёСтоит` | `yourStands` | метод |
| `твёрдое` | `hard` | метод |
| `твёрдый` | `hard` | метод |
| `ТЕБЕ` | `YOU_DAT` | поле |
| `тебе` | `youDat` | метод, поле |
| `ТЕБЕ_ЖДАТЬ` | `YOU_DAT_WAIT` | поле |
| `ТЕБЕ_РЯДОМ` | `YOU_DAT_NEARBY` | поле |
| `ТЕБЕ_СЛЫШНО` | `YOU_DAT_LISTEN` | поле |
| `тебеБрёвна` | `youDatLog` | метод |
| `тебеВРуку` | `youDatIntoHand` | метод |
| `тебеВСоседнюю` | `youDatIntoNext` | метод |
| `тебеВЧат` | `youDatInChat` | метод |
| `тебеГлядит` | `youDatLook` | метод |
| `тебеДоехал` | `youDatArrived` | поле |
| `тебеЖдёт` | `youDatWait` | поле |
| `тебеЖдётДо` | `youDatWaitTo` | поле |
| `тебеЗазвучала` | `youDatSounded` | метод |
| `тебеКто` | `youDatWho` | поле |
| `тебеС` | `youDatWith` | поле |
| `тебеСаженцы` | `youDatSapling` | метод |
| `тебеФраза` | `youDatPhrase` | поле |
| `тебяНеВидит` | `youDatNotSaw` | метод |
| `ТЕГ` | `TAG` | поле |
| `текст` | `text` | метод, поле |
| `текстДля` | `textFor` | метод |
| `текстДляКлиента` | `textForClient` | метод |
| `текстура` | `texture2` | метод, поле |
| `Текстура` | `texture` | метод, ещё и тип, см. выше |
| `текстураБлеска` | `textureShine` | поле |
| `текстуры` | `texture3` | поле |
| `тексты` | `text` | метод |
| `тележка` | `minecart` | метод |
| `ТЕЛЕЖКА` | `MINECART` | поле |
| `ТЕЛЕЖКА_2` | `MINECART_2` | поле |
| `ТЕЛЕЖКА_ВСТАТЬ` | `MINECART_GETTING_UP` | поле |
| `тело` | `body` | метод, поле |
| `ТЕЛО_У_НОГ` | `BODY_BY_FEET` | поле |
| `телом` | `body` | метод |
| `телоСейчас` | `bodyNow` | поле |
| `ТЕМНЕЕ` | `DARKER` | поле |
| `ТЕМНИЦА` | `DUNGEON` | поле |
| `темница` | `dungeon` | метод |
| `ТЕМНИЦА_ВСТАТЬ` | `DUNGEON_GETTING_UP` | поле |
| `темницаЧиста` | `dungeonClean` | метод |
| `темницы` | `dungeon` | поле |
| `темничный` | `dungeon2` | метод |
| `ТЕМНО` | `DARK` | поле |
| `темно` | `dark` | метод |
| `темноВ` | `darkIn` | метод |
| `ТЕМНОТА_БЛИЖЕ` | `DARK_NEAREST` | поле |
| `ТЕМНОТА_ПОМНИТ` | `DARK_REMEMBERS` | поле |
| `ТЕМНОТА_РАЗ_В` | `DARK_TIME_N_IN` | поле |
| `темнотаБлиже` | `darkNearest` | метод |
| `темнотаВид` | `darkKind` | поле |
| `темнотаПро` | `darkAboutIt` | поле |
| `ТЕНЬ_В` | `SHADOW_IN` | поле |
| `ТЕНЬ_КРУЖКА` | `SHADOW_MUG` | поле |
| `ТЕНЬ_ОКНА` | `SHADOW_WINDOW` | поле |
| `ТЕНЬ_РЕЛЬСОВ_Л` | `SHADOW_RAILS_L` | поле |
| `ТЕНЬ_РЕЛЬСОВ_П` | `SHADOW_RAILS_P` | поле |
| `ТЕНЬ_Ш` | `SHADOW_SH` | поле |
| `ТЕРПЕНИЕ` | `PATIENCE` | поле |
| `терпит` | `patience` | метод |
| `ТЕРЯЕТ_КАЖДЫЕ` | `LOSES_EVERY` | поле |
| `тесно` | `cramped` | метод |
| `ТЕСНО` | `CRAMPED` | константа |
| `ТЕСНО_ДО` | `CRAMPED_TO` | поле |
| `теснотаДо` | `crampedTo` | поле |
| `ТЕЧЕНИЕ_ВДОЛЬ_ХОДА` | `FLOW_ALONG_MOVE` | поле |
| `тик` | `tick` | метод, поле |
| `тик0` | `tick0` | поле |
| `тикЖдёт` | `tickWait` | метод |
| `тики` | `tick2` | поле |
| `тикКлиента` | `tickClient` | метод |
| `тикКогда` | `tickWhen` | поле |
| `тикКормления` | `tickFodder` | метод |
| `тикНаведения` | `tickAim` | метод |
| `тиков` | `tick2` | поле |
| `ТИКОВ_НА_ШТУКУ` | `TICK_ON_PREP_ITEM_PIECE` | поле |
| `тиковВВоздухе` | `tickAir` | метод |
| `тиковВедём` | `tickLead` | поле |
| `тиковГлазам` | `tickEye` | метод |
| `тикПоказа` | `tickShow` | метод |
| `тикРеакции` | `tickReaction` | метод |
| `тикСтрижки` | `tickHaircut` | метод |
| `ТИП` | `TYPE` | поле |
| `тип` | `type` | поле |
| `тихо` | `quiet` | метод |
| `ТИХО` | `QUIET` | поле |
| `ТИХО_ВЫЙТИ` | `QUIET_EXIT` | поле |
| `тихоИдёт` | `quietGo` | метод |
| `тихоРядом` | `quietNearby` | метод |
| `тихоУНоры` | `quietByBurrow` | метод |
| `тише` | `quiet` | метод |
| `ТИШИНА` | `QUIET` | поле |
| `тоЖе` | `thatSame` | метод |
| `толкнул` | `pushed` | метод, поле |
| `толкнулВ` | `pushedIn` | поле |
| `толкнули` | `pushed2` | метод |
| `толкнулКто` | `pushedWho` | поле |
| `толкнутьВ` | `pushedIn` | поле |
| `ТОЛПА` | `CROWD` | поле |
| `ТОЛПА_ДВИЖЕТСЯ` | `CROWD_MOVED` | поле |
| `ТОЛПА_ДЕРЖИТ` | `CROWD_HOLD` | поле |
| `ТОЛПА_ЖДЁТ` | `CROWD_WAIT` | поле |
| `ТОЛПА_СЧИТАЕТ` | `CROWD_COUNTS` | поле |
| `толпаЖдётС` | `crowdWaitWith` | поле |
| `толчок` | `pushed` | метод |
| `толчокТечения` | `pushedFlow` | метод |
| `ТОЛЬКО_ПОЯВИЛСЯ` | `ONLY_APPEARED` | поле |
| `толькоНуВот` | `onlyWellThenHere` | метод |
| `толькоОй` | `onlyOh` | метод |
| `толькоСтенка` | `onlyWall` | метод |
| `тон` | `tone` | метод |
| `тонДоДраки` | `toneToBrawl` | метод |
| `ТОНКО` | `THIN` | поле |
| `тоннель` | `tunnel` | метод |
| `ТОННЕЛЬ_БЛИЖЕ` | `TUNNEL_NEAREST` | поле |
| `ТОННЕЛЬ_ДАЛЬ` | `TUNNEL_FAR` | поле |
| `ТОННЕЛЬ_КОЛЬЦО` | `TUNNEL_RING_SHAPE` | поле |
| `ТОННЕЛЬ_ОТ` | `TUNNEL_OFF_FROM` | поле |
| `тоннельПросьба` | `tunnelRequestWord` | метод |
| `тоннельУОгня` | `tunnelByFire` | метод |
| `тонОтказа` | `toneRefusal` | метод |
| `топить` | `heatIt` | метод |
| `топливаЗабрали` | `fuelTookAway` | метод, поле |
| `топливо` | `fuel` | метод, поле |
| `ТОПЛИВО` | `FUEL` | поле, константа |
| `топливоКто` | `fuelWho` | поле |
| `топливоПодложил` | `fuelSlippedUnder` | метод |
| `ТОПОР` | `AXE` | поле, константа |
| `топор` | `axe` | метод, поле |
| `ТОПОР_X` | `AXE_X` | поле |
| `ТОПОР_Z` | `AXE_Z` | поле |
| `ТОПОР_И_СОН` | `AXE_AND_DREAM` | поле |
| `топорВДеле` | `axeInDoes` | метод |
| `топорСейчас` | `axeNow` | метод |
| `ТОРГОВЕЦ` | `TRADER` | поле |
| `торможениеСейчас` | `brakingNow` | поле |
| `тот` | `thatOne` | метод |
| `ТОТ_ЖЕ` | `THAT_ONE_SAME` | поле |
| `точка` | `point` | метод, поле |
| `точкаБыло` | `pointWas` | поле |
| `точкаКуда` | `pointWhereTo` | поле |
| `точкаПровер` | `pointCheck` | поле |
| `точкаС` | `pointWith` | поле |
| `точки` | `point` | метод, поле |
| `ТОЧКИ_ГРАНИ` | `POINT_FACES` | поле |
| `точкиКадра` | `pointFrame` | метод |
| `точкиПути` | `pointPath` | метод |
| `точкиФонаря` | `pointLantern` | метод |
| `точно` | `exactly` | поле |
| `тратитьРасходник` | `spendConsumable` | метод |
| `ТРЕВОГА` | `ALARM_N` | поле |
| `тренировочнаяНочь` | `trainingNights` | метод |
| `ТРЕСК_МС` | `CRACKLE_MS` | поле |
| `трескаВРуку` | `crackleIntoHand` | метод |
| `ТРЕТИЙ` | `THIRD` | константа |
| `трещалаСказал` | `crackleWillSay` | поле |
| `трещины` | `cracks` | метод, поле |
| `трещиныЗначка` | `cracksIcon` | метод |
| `трещиныКлюч` | `cracksKey` | поле |
| `трещиныКруга` | `cracksCircle` | метод, поле |
| `трещиныПрочь` | `cracksAway` | метод |
| `ТРЕЩИТ` | `CRACKLE` | поле |
| `триЗомби` | `threeZombie` | метод |
| `ТРОГАЕТ_РАЗ` | `TOUCHES_IT_TIME_N` | поле |
| `трогал` | `touchesIt` | поле |
| `ТРОЛЛЬ` | `TROLL` | поле |
| `тронетВ` | `touchesItIn` | поле |
| `ТРОНУТЫ` | `TOUCHES_IT` | поле |
| `ТРОСТНИК` | `REEDS` | константа |
| `труднее` | `harder` | поле |
| `тряска` | `shake` | метод, поле |
| `ТРЯСКА_МС` | `SHAKE_MS` | поле |
| `ТРЯСКА_СИЛА` | `SHAKE_STRENGTH` | поле |
| `ТРЯСКА_УЗЛА` | `SHAKE_NODE` | поле |
| `тряскаДо` | `shakeTo` | поле |
| `туда` | `thereTo` | метод |
| `ТУДА_ЖЕ` | `THERE_TO_SAME` | поле |
| `ТУДА_ЖЕ_КАЖДЫЕ` | `THERE_TO_SAME_EVERY` | поле |
| `ТУДА_И_ОБРАТНО` | `THERE_TO_AND_BACK` | поле |
| `тудаЖе` | `thereToSame` | метод |
| `ТУМАН_ДО` | `FOG_TO` | поле |
| `ТУМАН_ОТ` | `FOG_OFF_FROM` | поле |
| `тупик` | `deadEnd` | метод |
| `тусклее` | `dimmer` | метод |
| `тусклость` | `dimmer` | метод |
| `тусклые` | `dimmer` | поле |
| `тут` | `there` | метод, поле |
| `ТУТ` | `THERE` | константа |
| `ТУТ_ЖДЁТ` | `THERE_WAIT` | поле |
| `ТУТ_МЕЖДУ` | `THERE_BETWEEN` | поле |
| `ТУТ_НЕДАВНО` | `THERE_RECENTLY` | поле |
| `тутВ` | `thereIn` | поле |
| `тутГде` | `thereWhere` | метод, поле |
| `тутИскалВ` | `thereSearchIn` | поле |
| `тутПусто` | `thereEmpty` | метод |
| `тутПустоГде` | `thereEmptyWhere` | поле |
| `ты` | `you` | метод, поле |
| `ТЫ` | `YOU` | поле |
| `ТЫ_БЕЖИШЬ` | `YOU_RUN` | поле |
| `ТЫ_БЕЖИШЬ_ШАГ` | `YOU_RUN_STEP` | поле |
| `ТЫ_БЛИЖЕ` | `YOU_NEAREST` | поле |
| `ТЫ_БЫЛ` | `YOU_WAS` | поле |
| `ТЫ_ВНЕ_ДЛЯ_СТЕНДА` | `YOU_OUTSIDE_FOR_WALL` | поле |
| `ТЫ_ВСКРЫЛ_ЖДЁТ` | `YOU_OPENED_WAIT` | поле |
| `ТЫ_ВСТАЛ` | `YOU_GETTING_UP` | поле |
| `ТЫ_ДАЛЕКО` | `YOU_FAR` | поле |
| `ТЫ_ДАЛЬ` | `YOU_FAR` | поле |
| `ТЫ_ДАЛЬШЕ` | `YOU_FAR` | поле |
| `ТЫ_И_ОН` | `YOU_AND_HE` | константа |
| `ТЫ_ИДЁШЬ` | `YOU_GO` | поле |
| `ТЫ_КАЖДЫЕ` | `YOU_EVERY` | поле |
| `ТЫ_ЛЁГ` | `YOU_LAY_DOWN` | поле |
| `ТЫ_НА_НЁМ` | `YOU_ON_PREP_HIM_LOC` | поле |
| `ТЫ_НЕ_УБЕЖАЛ` | `YOU_NOT_BY_RUN` | поле |
| `ТЫ_ПОШЁЛ` | `YOU_I_WILL_GO` | поле |
| `ТЫ_ПРОПАЛ` | `YOU_WILL_VANISH` | поле |
| `ТЫ_РЯДОМ` | `YOU_NEARBY` | поле |
| `ТЫ_СДВИНУЛСЯ` | `YOU_SHIFT` | поле |
| `ТЫ_СТОИШЬ` | `YOU_STANDS` | поле |
| `ТЫ_ТУТ` | `YOU_THERE` | поле |
| `ТЫ_У_ДВЕРИ` | `YOU_BY_DOOR` | поле |
| `ТЫ_УСТАВИЛСЯ` | `YOU_STARED` | поле |
| `ТЫ_УШЁЛ` | `YOU_LEAVE` | поле |
| `ТЫ_ШЁЛ_НЕДАВНО` | `YOU_WENT_RECENTLY` | поле |
| `тыБежишь` | `youRun` | метод |
| `тыБежишьС` | `youRunWith` | поле |
| `тыБил` | `youBeat` | поле |
| `тыБлизко` | `youNearest` | метод, поле |
| `тыБрал` | `youTake` | метод |
| `тыБыл` | `youWas` | поле |
| `тыБылВ` | `youWasIn` | поле |
| `тыБылВТоннеле` | `youWasInTunnel` | поле |
| `тыБылЗаписать` | `youWasWritten` | метод |
| `тыБылКто` | `youWasWho` | поле |
| `тыБылТик` | `youWasTick` | поле |
| `тыБылТут` | `youWasThere` | поле |
| `тыВДоме` | `youInHome` | метод |
| `тыВернулся` | `youReturn` | поле |
| `тыВпереди` | `youAhead` | метод |
| `тыВскрылНедавно` | `youOpenedRecently` | метод |
| `тыВТоннель` | `youInTunnel` | метод |
| `тыВыкопал` | `youDiggingOut` | метод |
| `тыВысота` | `youHeight` | метод |
| `тыГде` | `youWhere` | поле |
| `тыГдеБросил` | `youWhereThrow` | поле |
| `тыДалеко` | `youFar` | метод |
| `тыДляРуды` | `youForOre` | метод |
| `тыДобыл` | `youMines` | метод |
| `тыДрался` | `youBrawl` | метод, поле |
| `тыЕшь` | `youFood` | метод |
| `тыИдёшьК` | `youGoToward` | метод |
| `тыЛомаешь` | `youBreaks` | метод |
| `тыЛомал` | `youBreaks2` | поле |
| `тыЛомалЖилу` | `youBreaksOreVein` | метод |
| `тыЛёг` | `youLayDown` | метод |
| `тыЛёгРядом` | `youLayDownNearby` | метод |
| `тыНаверхуС` | `youUpWith` | поле |
| `тыНаВоде` | `youOnPrepWater` | поле |
| `тыНедоступен` | `youUnreachable` | метод |
| `тыОстановился` | `youStopped` | метод |
| `тыПерешёл` | `youCrossed` | метод |
| `тыПодЗемлёй` | `youUnderGround` | поле |
| `тыПоставил` | `youSetDown` | поле |
| `тыПоставилКровать` | `youSetDownBed` | метод |
| `тыПошёл` | `youIWillGo` | метод |
| `тыПошёлВ` | `youIWillGoIn` | поле |
| `тыПришёл` | `youArrivedHe` | метод |
| `тыРядом` | `youNearby` | метод |
| `тыСломал` | `youBroke` | метод, поле |
| `тыСломалБлок` | `youBrokeBlock` | метод |
| `тыСмотришь` | `youLook` | поле |
| `тыСмотришьТиков` | `youLookTick` | поле |
| `тыСтоишь` | `youStands` | метод, поле |
| `тыСтоишьС` | `youStandsWith` | поле |
| `тыСтоял` | `youStands` | поле |
| `тыУ` | `youBy` | метод |
| `тыУбегаешь` | `youByRun` | метод |
| `тыУЖеоды` | `youByGeode` | метод |
| `тыУПостройки` | `youAtBuilding` | метод |
| `тыУшёл` | `youLeave` | метод |
| `тыШёл` | `youWent` | поле |
| `тыШёлТик` | `youWentTick` | поле |
| `тьма` | `darkness` | метод, поле |
| `ТЬМА` | `DARKNESS` | поле |
| `ТЯЖЕСТЬ` | `WEIGHT_N` | поле |
| `тянем` | `pulls` | поле |
| `тянет` | `pulls` | поле |
| `тянут` | `pulls` | поле |
| `тянутоВбок` | `pullsAside` | поле |
| `тянутоВверх` | `pullsUp` | поле |
| `тянуть` | `pulls2` | метод |
| `ТЁМНЫЙ` | `DARKER` | поле |
| `тёмный` | `darker` | метод |
| `тёмныйЗначок` | `darkerIcon` | метод |
| `тёмныйРядом` | `darkerNearby` | метод |
| `у` | `by` | метод |
| `У_БЕРЕГА` | `BY_SHORE` | поле |
| `У_БОРИ` | `BY_BORYA` | поле |
| `У_ВЕРНУТЬ_ПО_УМОЛЧАНИЮ` | `BY_RETURN_ALONG_DEFAULT` | поле |
| `У_ВЕРНУТЬ_ПОЛ` | `BY_RETURN_FLOOR` | поле |
| `У_ДВЕРИ` | `BY_DOOR` | поле |
| `У_ДВЕРИ_ПОЧТИ` | `BY_DOOR_ALMOST` | поле |
| `У_ДЕРЕВНИ` | `BY_VILLAGE` | поле |
| `У_ДОМА` | `BY_HOME` | поле |
| `У_ЖЕОДЫ` | `BY_GEODE` | поле |
| `У_ЗАКРЫТО` | `BY_CLOSES` | поле |
| `У_ЗАКРЫТЬ` | `BY_CLOSES2` | поле |
| `у_клиента` | `byClient` | поле |
| `У_КОРОБКИ` | `BY_BOX` | поле |
| `У_КРОВАТИ` | `BY_BED` | константа |
| `У_МОРЯ_X` | `BY_SEA_X` | поле |
| `У_МОРЯ_Z` | `BY_SEA_Z` | поле |
| `У_ПОСТРОЙКИ` | `BY_BUILDING` | поле |
| `У_РАСПАХ` | `BY_FLUNG_OPEN` | поле |
| `У_РАСПАХНУТЬ` | `BY_FLUNG_OPEN2` | поле |
| `У_РОЩИ_X` | `BY_GROVE_X` | поле |
| `У_РОЩИ_Z` | `BY_GROVE_Z` | поле |
| `У_СЕРЕДИНЫ` | `BY_MIDDLE` | поле |
| `У_СТОЛБА` | `BY_PILLAR` | поле |
| `У_СУНДУКА` | `BY_CHEST` | поле |
| `У_ТЕБЯ` | `BY_YOU_DAT` | поле, константа |
| `убегает` | `byRun` | метод, поле |
| `убегать` | `runAway` | метод |
| `убежал` | `byRun` | поле |
| `уБерегаС` | `byShoreWith` | поле |
| `убилиПоследнего` | `killedLast` | метод |
| `убит` | `killed` | поле |
| `убранные` | `cleared` | поле |
| `убрать` | `byTake` | метод, поле |
| `УБРАТЬ_ПОСЛЕ` | `BY_TAKE_AFTER` | поле |
| `убратьИзРуки` | `byTakeFromHand` | метод |
| `убратьЛук` | `byTakeBow` | метод |
| `убратьМоё` | `byTakeMy` | метод |
| `убратьПоказ` | `byTakeShow` | метод |
| `убратьТвоё` | `byTakeYour` | метод |
| `убратьТопор` | `byTakeAxe` | метод, поле |
| `убыло` | `byWas` | метод |
| `УВЕРЕННЫЙ_ОТ` | `CONFIDENCE_OFF_FROM` | поле |
| `увидел` | `bySaw` | метод |
| `увиделСзади` | `bySawBehindUs` | поле |
| `увлажненоИУместно` | `moistenedAndProper` | метод |
| `уВоды` | `byWater` | метод |
| `уВхода` | `byEntrance` | метод, поле |
| `углы` | `corner` | метод, поле |
| `углыX` | `cornerX` | поле |
| `углыZ` | `cornerZ` | поле |
| `углыОтГлаз` | `cornerOffFromEye` | метод |
| `углыФонаря` | `cornerLantern` | метод |
| `угляНа` | `cornerOnPrep` | метод |
| `угляУНего` | `cornerByHim` | метод |
| `угол` | `corner` | метод, поле |
| `УГОЛ` | `CORNER` | константа |
| `УГОЛ_ДА` | `CORNER_YES` | поле |
| `УГОЛ_НЕТ` | `CORNER_NO` | поле |
| `УГОЛ_НИША` | `CORNER_NICHE` | поле |
| `УГОЛКИ` | `CORNER` | поле |
| `УГОЛКИ_МС` | `CORNER_MS` | поле |
| `уголКирки` | `cornerPickaxe` | поле |
| `УГОЛОК` | `CORNER2` | поле |
| `уголок` | `corner` | метод |
| `уголУдара` | `cornerHit` | метод |
| `УГОЛЬ` | `COAL` | константа |
| `уголь` | `coal` | метод |
| `УГОЛЬ_ГОРИТ` | `COAL_BURNS` | поле |
| `УГОЛЬ_РАЗ_В` | `COAL_TIME_N_IN` | поле |
| `угольКак` | `coalHow` | метод |
| `угольУЯмки` | `coalAtPit` | метод |
| `угроза` | `threat` | метод |
| `УГРОЗА_БЛИЖЕ` | `THREAT_NEAREST` | поле |
| `УГРОЗА_КАЖДЫЕ` | `THREAT_EVERY` | поле |
| `удалитьМирУхода` | `deleteWorldLeave` | метод |
| `удалитьУход` | `deleteDeparture` | поле |
| `удалитьЧерез` | `deleteAcrossPrep` | поле |
| `УДАР` | `HIT` | поле |
| `удар` | `hit` | метод, поле |
| `УДАР_КАЖДЫЕ` | `HIT_EVERY` | поле |
| `УДАР_МС` | `HIT_MS` | поле |
| `УДАР_НЕ_СБИВАЕТ_ДОМОЙ` | `HIT_NOT_KNOCKS_OFF_HOME` | поле |
| `ударБыл` | `hitWas` | поле |
| `ударВоСне` | `hitInSleep` | метод |
| `ударенДома` | `hitHome` | поле |
| `ударенДомаВ` | `hitHomeIn` | поле |
| `ударили` | `hit` | метод |
| `УДАРИЛИ_СОННОГО` | `HIT_DREAM` | поле |
| `ударить` | `hit` | метод |
| `ударМеча` | `hitSword` | метод |
| `ударНачало` | `hitBegan` | поле |
| `ударНеСбивает` | `hitNotKnocksOff` | метод |
| `ударНеСбиваетДорогуДомой` | `hitNotKnocksOffRoadHome` | метод |
| `ударов` | `hit2` | поле |
| `ударовВоСне` | `hitInSleep2` | поле |
| `ударовСердца` | `hitHeart` | поле |
| `ударПоЗамку` | `hitAlongLock` | метод |
| `удары` | `hit` | поле |
| `УДАРЫ_ОКНО` | `HIT_WINDOW` | поле |
| `ударыВоСнеЗабыть` | `hitInSleepForgets` | метод |
| `ударыВоСнеС` | `hitInSleepWith` | поле |
| `удача` | `luck` | метод |
| `УДАЧА` | `LUCK` | поле |
| `уДвери` | `byDoor` | метод, поле |
| `уДеревни` | `byVillage` | метод |
| `удив` | `surprise` | поле |
| `удивился` | `surprise` | поле |
| `УДИВИЛСЯ` | `SURPRISE` | поле |
| `УДИВЛЕНИЕ` | `SURPRISE` | поле |
| `удирает` | `runsAway` | метод, поле |
| `удираетСейчас` | `runsAwayNow` | метод |
| `уДома` | `byHome` | метод, поле |
| `уДомаПроверить` | `byHomeCheck` | метод |
| `уДомика` | `byHome` | метод |
| `УДОЧКА` | `ROD_N` | константа |
| `уДыры` | `byHole` | метод |
| `ужеГоворил` | `alreadySay` | поле |
| `ужеДальше` | `alreadyFar` | метод |
| `ужеНеМоя` | `alreadyNotMy` | метод |
| `ужеПросил` | `alreadyAsked` | метод |
| `уЗалитого` | `byFlood` | метод |
| `узел` | `node` | метод |
| `узко` | `narrow` | метод |
| `УЗЛОВ` | `NODE` | поле |
| `узлов` | `node` | метод, поле |
| `УЗЛЫ` | `NODE` | поле |
| `узлы` | `node` | поле |
| `УЗЛЫ_С` | `NODE_WITH` | поле |
| `УЗЛЫ_САДА` | `NODE_GARDEN` | поле |
| `УЗЛЫ_СТАДА` | `NODE_HERD` | поле |
| `узлыПоказаны` | `nodeShow` | поле |
| `узлыШахтыПоказаны` | `nodeMineShow` | поле |
| `узнал` | `byKnow` | метод |
| `УЗНАЛ_ЗЛЫХ` | `BY_KNOW_ANGRY` | поле |
| `узором` | `pattern` | метод |
| `уйти` | `leave` | метод |
| `уклоняется` | `dodges` | метод |
| `уКолючки` | `byThorns` | метод |
| `уКомнаты` | `byRoom` | метод |
| `укрылся` | `sheltered` | метод |
| `УКРЫТ` | `SHELTERED` | константа |
| `укрытие` | `sheltered2` | метод, поле |
| `УКРЫТИЕ` | `SHELTERED` | константа |
| `УКРЫТИЕ_ИЩЕТ` | `SHELTERED_SEARCH` | поле |
| `уЛавы` | `byLava` | метод |
| `УЛЕЙ` | `HIVE` | поле |
| `улейРядом` | `hiveNearby` | метод |
| `улики` | `clue` | метод, поле |
| `УЛИЦА` | `STREET` | поле, константа |
| `улица` | `street` | метод |
| `улицаСейчас` | `streetNow` | метод |
| `уличная` | `street` | метод, поле |
| `УЛИЧНАЯ` | `STREET` | константа |
| `уличнаяПечка` | `streetFurnace` | метод |
| `уличный` | `street` | метод |
| `УЛИЧНЫЙ` | `STREET2` | константа |
| `уличныйВерстак` | `streetCraftingTable` | метод, поле |
| `уложить` | `layHim` | метод |
| `умеет` | `can` | метод |
| `умеетБроню` | `canArmor` | метод |
| `умеетБронюДо` | `canArmorTo` | метод |
| `умеетЖелезной` | `canIron` | метод |
| `умеетЖелезнуюБроню` | `canIronArmor` | метод |
| `умеетКаменной` | `canStone` | метод |
| `умеетЛук` | `canBow` | метод |
| `умеетМеч` | `canSword` | метод |
| `умеетМечДо` | `canSwordTo` | метод |
| `умеетМечом` | `canSword2` | метод |
| `умеетНаСтенде` | `canOnPrepWall` | поле |
| `умеетПрыжок` | `canJump` | метод |
| `умеетРазмах` | `canSpan` | метод |
| `умеетЩит` | `canShield` | метод |
| `умер` | `died` | поле |
| `унести` | `byCarry` | метод |
| `уНеудачи` | `byFailure` | метод |
| `уНог` | `byFeet` | метод |
| `уНоры` | `byBurrow` | метод |
| `уОзера` | `byLake` | метод |
| `уОстатка` | `byRemainder` | поле |
| `уп` | `upShort` | поле |
| `упавшая` | `fallen` | метод |
| `упавшееСДерева` | `fallenWithTree` | метод |
| `УПАЛ` | `FALLEN` | поле |
| `УПАЛА` | `FALLEN` | поле |
| `упала` | `fallen` | поле |
| `УПАЛА_ДА` | `FALLEN_YES` | поле |
| `УПАЛА_НЕТ` | `FALLEN_NO` | поле |
| `упасть` | `fallen` | метод |
| `уПостройки` | `byBuilding` | метод |
| `упруго` | `springy` | метод |
| `УПРУГОСТЬ` | `SPRINGY` | поле |
| `упёрлась` | `springy` | поле |
| `упёрся` | `springy2` | метод |
| `УПЁРСЯ_ЖДАТЬ` | `SPRINGY_WAIT` | поле |
| `УПЁРСЯ_ТИКОВ` | `SPRINGY_TICK` | поле |
| `упёрсяВверх` | `springyUp` | метод |
| `уРеки` | `byRiver` | метод |
| `уровень` | `levelN` | метод, поле |
| `уровеньБоя` | `levelNFear` | поле |
| `уровеньПоказанДо` | `levelNShowTo` | поле |
| `уровеньШахты` | `levelNMine` | поле |
| `УРОВНЕЙ` | `LEVEL_N` | поле |
| `уровней` | `levelN` | метод |
| `уровни` | `levelN` | метод |
| `уровниШахты` | `levelNMine` | метод |
| `УРОЖАЙ` | `HARVEST` | поле |
| `урожай` | `harvest` | метод, поле |
| `УРОН` | `DAMAGE` | поле |
| `урон` | `damage` | метод |
| `уронБезЧар` | `damageWithoutEnchant` | метод |
| `уронОтБлока` | `damageOffFromBlock` | метод |
| `уРощи` | `byGrove` | метод |
| `уРуды` | `byOre` | метод |
| `уРудыТут` | `byOreThere` | метод |
| `уСвода` | `bySummary` | метод |
| `уСвоегоДома` | `byOwnHome` | метод |
| `уСебя` | `byOneself` | метод |
| `условие` | `condition` | поле |
| `УСЛОВИЯ` | `CONDITION` | поле |
| `условия` | `condition` | поле |
| `услышал` | `heard` | метод |
| `услышан` | `heard` | метод |
| `уСпавнера` | `bySpawner` | метод |
| `успеет` | `willManage` | метод |
| `УСТАВИЛСЯ` | `STARED` | поле |
| `УСТАВИЛСЯ_ГОВОРИТ` | `STARED_SAY` | поле |
| `УСТАВИЛСЯ_ДО` | `STARED_TO` | поле |
| `УСТАВИЛСЯ_ОТ` | `STARED_OFF_FROM` | поле |
| `УСТАВШИЙ` | `TIRED` | поле |
| `устал` | `tired` | метод |
| `УСТАЛ` | `TIRED2` | поле |
| `УСТАЛ_ГОЛОВА` | `TIRED_HEAD` | поле |
| `УСТАЛ_ЗА_ТОБОЙ` | `TIRED_BEHIND_BY_YOU` | поле |
| `УСТАЛ_ПРЕДЕЛ` | `TIRED_BOUND` | поле |
| `усталость` | `tired` | метод, поле |
| `установить` | `install` | метод |
| `уСтеныСКирками` | `byWallWithPickaxes` | метод |
| `УСТУП` | `LEDGE_STEP` | поле |
| `уступ` | `ledgeStep` | метод |
| `УСТУП_X` | `LEDGE_STEP_X` | поле |
| `УСТУП_Z` | `LEDGE_STEP_Z` | поле |
| `уступает` | `yields` | поле |
| `уступаетКому` | `yieldsWhomDat` | поле |
| `УСТУПИЛ` | `YIELDS` | поле |
| `уступил` | `yields2` | метод, поле |
| `УСТУПИЛ_ЖДАТЬ` | `YIELDS_WAIT` | поле |
| `уступилДо` | `yieldsTo` | поле |
| `уступилИдти` | `yieldsGo` | метод |
| `уступилКому` | `yieldsWhomDat2` | поле |
| `уступилСказал` | `yieldsWillSay` | поле |
| `УСТУПИТЬ` | `YIELDS` | поле |
| `уступить` | `yields3` | метод |
| `уступлена` | `yields2` | метод |
| `уСундука` | `byChest` | метод, поле |
| `уТвоихНог` | `byYourFeet` | поле |
| `уТебя` | `byYouDat` | метод, поле |
| `уТоннеля` | `byTunnel` | метод |
| `утопленник` | `drowned` | метод |
| `УТРО` | `MORNING` | поле |
| `утроВ` | `morningIn` | поле |
| `утроВид` | `morningKind` | поле |
| `утром` | `morning` | метод |
| `УТРОМ_РАЗБРОС` | `MORNING_SCATTER` | поле |
| `УТРОМ_ЧЕРЕЗ` | `MORNING_ACROSS_PREP` | поле |
| `утроСказать` | `morningSay` | метод |
| `УХОД` | `DEPARTURE` | поле |
| `уход` | `departure` | поле |
| `УХОД_МС` | `DEPARTURE_MS` | поле |
| `уходилСКнопки` | `leaveWithButton` | поле |
| `уходит` | `leave2` | метод, поле |
| `УХОДИТ` | `LEAVE` | константа |
| `УХОДИТ_ДАЛЕКО` | `LEAVE_FAR` | поле |
| `уходитКому` | `leaveWhomDat` | поле |
| `уходитС` | `leaveWith` | поле |
| `уходить` | `leave3` | метод |
| `уходят` | `leave3` | поле |
| `ухожу` | `leave` | метод |
| `учесть` | `accountFor` | метод |
| `учестьКрафт` | `accountForCraft` | метод |
| `учестьХод` | `accountForMove` | метод |
| `уши` | `ears` | метод, поле |
| `ушёл` | `leave2` | метод, поле |
| `УШЁЛ` | `LEAVE` | поле |
| `УШЁЛ_ОТ_НОРЫ` | `LEAVE_OFF_FROM_BURROW` | поле |
| `ушёлОтРубки` | `leaveOffFromChoppedWood` | метод |
| `ушёлСКнопки` | `leaveWithButton` | метод, поле |
| `УЩЕЛЬЕ` | `GORGE` | поле |
| `ф` | `f` | поле |
| `фаза` | `phase` | поле |
| `фаза2` | `phase2` | поле |
| `файл` | `file` | метод, поле |
| `файлНавыков` | `fileSkill` | метод |
| `факел` | `torch` | метод |
| `фигура` | `figure` | метод |
| `ФИТИЛЬ` | `FUSE` | поле |
| `фитиль` | `fuse` | метод |
| `ФИТИЛЬ_БЕЖИТ` | `FUSE_RUN` | константа |
| `ФИТИЛЬ_ДАЛЬ` | `FUSE_FAR` | поле |
| `ФИТИЛЬ_ЖДЁТ` | `FUSE_WAIT` | константа |
| `ФИТИЛЬ_ЗА_СТЕНОЙ` | `FUSE_BEHIND_WALL` | константа |
| `ФИТИЛЬ_ЗАМЕТИЛ` | `FUSE_NOTICED` | константа |
| `ФИТИЛЬ_СЛЫШИТ` | `FUSE_LISTEN` | константа |
| `ФЛАГИ` | `FLAGS` | поле |
| `флаги` | `flags` | поле |
| `ФОН` | `BACKGROUND` | поле |
| `фон` | `background` | метод |
| `ФОН_МС` | `BACKGROUND_MS` | поле |
| `фонари` | `lantern` | поле |
| `фонариT` | `lanternT` | поле |
| `фонариШаг` | `lanternStep` | метод |
| `фонарь` | `lantern` | поле |
| `ФОНАРЬ` | `LANTERN` | поле |
| `ФОНАРЬ_G` | `LANTERN_G` | поле |
| `ФОНАРЬ_ЗАТУХ` | `LANTERN_DIED_OUT` | поле |
| `ФОНАРЬ_ОТ_ОКНА` | `LANTERN_OFF_FROM_WINDOW` | поле |
| `ФОНАРЬ_ПРОХОДОВ` | `LANTERN_PASSAGE_WAY` | поле |
| `ФОНАРЬ_У_УГЛА` | `LANTERN_BY_CORNER` | поле |
| `фонарьПодМышью` | `lanternUnderMouse` | метод |
| `форма` | `form` | метод |
| `фраз` | `phrase` | метод, поле |
| `фраза` | `phrase` | метод, поле |
| `ФРАЗА_ЖДЁТ` | `PHRASE_WAIT` | поле |
| `ФРАЗА_КАЖДЫЕ` | `PHRASE_EVERY` | поле |
| `ФРАЗА_НЕ_ЧАЩЕ` | `PHRASE_NOT_OFTEN` | поле |
| `ФРАЗА_РАЗ_В` | `PHRASE_TIME_N_IN` | поле |
| `ФРАЗА_ЧЕРЕЗ` | `PHRASE_ACROSS_PREP` | поле |
| `фразаВ` | `phraseIn` | поле |
| `фразаВерни` | `phraseReturn` | метод |
| `фразаДракиВ` | `phraseBrawlIn` | поле |
| `фразаСейчас` | `phraseNow` | метод, поле |
| `фразаТебе` | `phraseYouDat` | метод |
| `фразуЖдёт` | `phraseWait` | поле |
| `фразуПрочь` | `phraseAway` | метод |
| `ФРАЗЫ_ЦВЕТОВ` | `PHRASE_COLOR` | поле |
| `хват` | `grip` | поле |
| `хватает` | `grip` | метод |
| `хватЗа` | `gripBehind` | поле |
| `ХВАТИТ` | `GRIP` | поле |
| `хватит` | `grip` | метод |
| `хвост` | `tail` | поле |
| `ХВОСТ` | `TAIL` | поле |
| `хвост2` | `tail2` | поле |
| `хвост2А` | `tail2A` | поле |
| `ХВОСТ_ЗАТУХ` | `TAIL_DIED_OUT` | поле |
| `ХВОСТ_МС` | `TAIL_MS` | поле |
| `ХВОСТ_ОТ` | `TAIL_OFF_FROM` | поле |
| `ХВОСТ_ШАГОВ` | `TAIL_STEP` | поле |
| `хвостА` | `tailA` | поле |
| `хвостЗа` | `tailBehind` | поле |
| `хвостом` | `tail2` | метод |
| `хвостС` | `tailWith` | поле |
| `ход` | `move2` | метод, поле |
| `Ход` | `move` | метод, ещё и тип, см. выше |
| `ХОД` | `MOVE` | поле |
| `ХОД_ДЛИНА` | `MOVE_LENGTH` | поле |
| `ХОД_ЗА_ТИК` | `MOVE_BEHIND_TICK` | поле |
| `ХОД_ОТ` | `MOVE_OFF_FROM` | поле |
| `ХОД_ТИКОВ` | `MOVE_TICK` | поле |
| `ходЗлых` | `moveAngry` | метод |
| `ходЗрачков` | `movePupil` | метод |
| `ХОДИШЬ` | `MOVE` | поле |
| `ходМаршрута` | `moveRoute` | метод |
| `ходов` | `move` | поле |
| `ходовДоПередышки` | `moveToBreather` | метод |
| `ХОДОК` | `MOVE` | поле |
| `ходом` | `move` | метод |
| `ходы` | `move2` | метод, поле |
| `ХОДЫ` | `MOVE` | поле |
| `ходыВ` | `moveIn` | поле |
| `ходыЕсть` | `moveExists` | метод |
| `хозяин` | `masterN` | метод, поле |
| `хозяйкинаВДеле` | `masterNInDoes` | метод |
| `хозяйкинаНеБерёт` | `masterNNotTake` | метод |
| `хозяйство` | `household` | метод |
| `холм` | `hill` | метод |
| `ХОЛМЫ` | `HILL` | поле |
| `холмы` | `hill` | метод |
| `ХОЛМЫ_ДО` | `HILL_TO` | поле |
| `хотелДраться` | `wantedBrawl` | метод |
| `ХОТЬ_ДО` | `WANTED_TO` | поле |
| `ХОТЬ_НА` | `WANTED_ON_PREP` | поле |
| `ХОТЬ_ПОДАЛЬШЕ` | `WANTED_ALONG_FAR` | поле |
| `хочет` | `wants` | поле |
| `хочетВШахту` | `wantsInMine` | метод, поле |
| `хочетДраться` | `wantsBrawl` | поле |
| `хочетПоднять` | `wantsLifts` | метод |
| `ХОЧУ` | `WANTED` | поле |
| `хочу` | `wanted` | метод |
| `хочуСказать` | `wantedSay` | поле |
| `хочуУпавшее` | `wantedFallen` | метод |
| `хп` | `hp` | поле |
| `ХРАБРИТСЯ` | `ACTS_BRAVE` | поле |
| `храбрится` | `actsBrave` | метод |
| `ХРАБРИТСЯ_К_ТЕБЕ` | `ACTS_BRAVE_TOWARD_YOU_DAT` | константа |
| `ХРАБРИТСЯ_МОЛЧИТ` | `ACTS_BRAVE_SILENT` | поле |
| `ХРАБРИТСЯ_СМОТРИТ` | `ACTS_BRAVE_LOOK` | поле, константа |
| `храм` | `temple` | метод |
| `хранилища` | `storage` | поле |
| `ХРАНИЛИЩЕ_ВСТАТЬ` | `STORAGE_GETTING_UP` | поле |
| `ХРАНИТЬ` | `STORAGE` | поле |
| `хуже` | `worse` | метод |
| `хужеДеревянной` | `worseWooden` | метод |
| `ЦX` | `CX` | поле |
| `ЦY` | `CY` | поле |
| `цв` | `cv` | поле |
| `цвет` | `color` | метод, поле |
| `ЦВЕТ` | `COLOR` | поле |
| `цветБирки` | `colorTag` | метод |
| `цветКолокольчика` | `colorBell` | метод |
| `цветок` | `flower` | метод, поле |
| `ЦВЕТОК` | `FLOWER` | константа |
| `цветокМусор` | `flowerTrash` | метод |
| `ЦВЕТЫ` | `FLOWERS` | поле |
| `цветы` | `flowers` | метод, поле |
| `ЦВЕТЫ_НА_ХОДУ` | `FLOWERS_ON_PREP_MOVE` | поле |
| `ЦВЕТЫ_ОБЫЧНЫЕ` | `FLOWERS_USUALLY` | поле |
| `ЦВЕТЫ_ОСОБЫЕ` | `FLOWERS_SPECIAL` | поле |
| `ЦВЕТЫ_РАЗНЫЕ` | `FLOWERS_VARIOUS` | поле |
| `цветёт` | `color` | метод |
| `цел` | `whole` | метод |
| `целаВидел` | `wholeSaw` | поле |
| `ЦЕЛЕЙ` | `GOALS` | поле |
| `цели` | `goals` | метод, поле |
| `ЦЕЛИ_ДАЛЬ` | `GOALS_FAR` | поле |
| `целиВПещере` | `goalsInCave` | метод |
| `целиком` | `goals` | метод, поле |
| `целился` | `aimed` | поле |
| `целится` | `aimed` | метод |
| `целишьсяВ` | `aimedIn` | метод, поле |
| `целишьсяКогда` | `aimedWhen` | метод, поле |
| `целое` | `whole` | метод |
| `цель` | `goals2` | метод, поле |
| `цельY` | `goalsY` | поле |
| `цельАктуальна` | `goalsCurrent` | метод |
| `цельКто` | `goalsWho` | метод, поле |
| `цельРуки` | `goalsHand` | метод |
| `цельХода` | `goalsMove` | метод |
| `цена` | `price` | метод, поле |
| `ценаВнизу` | `priceDown` | метод |
| `ценаОпасности` | `priceDanger` | метод |
| `ЦЕННОЕ` | `VALUABLE` | поле |
| `ценное` | `valuable` | метод |
| `ценности` | `valuable` | метод, поле |
| `центр` | `center` | метод, поле |
| `центрH` | `centerH` | поле |
| `центрW` | `centerW` | поле |
| `ЦЕНЫ` | `PRICE` | поле |
| `ЦЕПЬ` | `CHAIN` | поле |
| `цепь` | `chain` | поле |
| `ЦЕПЬ_ПЕРИОД` | `CHAIN_PERIOD` | поле |
| `ЦЕПЬ_ПОДНЯТА` | `CHAIN_LIFTS` | поле |
| `ЦЕПЬ_РАЗГОН` | `CHAIN_ACCELERATION` | поле |
| `ЦЕПЬ_УПРУГОСТЬ` | `CHAIN_SPRINGY` | поле |
| `цепьХод` | `chainMove` | метод |
| `цу` | `tsu` | метод |
| `цх` | `ch` | метод |
| `ч` | `ch` | поле |
| `чары` | `enchant` | метод |
| `ЧАРЫ_18` | `ENCHANT_18` | поле |
| `ЧАСТЕЙ` | `PARTS` | поле |
| `части` | `parts` | поле |
| `ЧАСТИЦ` | `PARTICLE` | поле |
| `частицаИгры` | `particleGame` | метод |
| `частицы` | `particle` | метод, поле |
| `ЧАСТИЦЫ_КАЖДЫЕ` | `PARTICLE_EVERY` | поле |
| `частицыКадр` | `particleFrame` | метод |
| `ЧАСТО` | `OFTEN` | поле |
| `часть` | `parts` | метод, поле |
| `ЧАСТЬ` | `PARTS2` | поле |
| `часы` | `clock` | метод |
| `ЧАСЫ` | `CLOCK` | поле |
| `ЧАСЫ_МС` | `CLOCK_MS` | поле |
| `часыБыли` | `clockWas` | поле |
| `часыБыло` | `clockWas` | поле |
| `часыНано` | `clockNano` | поле |
| `часыСдвинули` | `clockShift` | метод |
| `часыТик` | `clockTick` | поле |
| `чего` | `ofWhat` | поле |
| `чегоБольше` | `ofWhatMore` | метод |
| `чей` | `whose` | метод, поле |
| `чейСпавнер` | `whoseSpawner` | метод |
| `чем` | `than` | поле |
| `ЧЕМ` | `THAN` | поле |
| `чемСтавить` | `thanPlaces` | метод |
| `через` | `acrossPrep` | метод, поле |
| `черезНего` | `acrossPrepHim` | поле |
| `черезПлечо` | `acrossPrepShoulder` | метод |
| `чешуйница` | `silverfish` | метод |
| `ЧЕШУЙНИЦА` | `SILVERFISH` | поле |
| `ЧЕШУЙНИЦА_ВСТАТЬ` | `SILVERFISH_GETTING_UP` | поле |
| `чинить` | `repairs` | метод |
| `чинитьПол` | `repairsFloor` | метод |
| `чиню` | `repairs2` | поле |
| `ЧИСЕЛ` | `NUMBERS` | поле |
| `числа` | `numbers` | метод, поле |
| `число` | `numbers2` | метод |
| `ЧИСТИТЬ` | `CLEAN` | поле |
| `чисто` | `clean` | метод |
| `ЧИТАТЬ` | `READ_BOOK` | поле |
| `чпок` | `popSound` | поле |
| `что` | `what` | метод, поле |
| `ЧТО_2Б` | `WHAT_2_B` | поле |
| `ЧТО_НИБУДЬ` | `WHAT_SOME` | поле |
| `чтоДома` | `whatHome` | метод |
| `чтоЛомать` | `whatBreaks` | метод |
| `чтоСказать` | `whatSay` | метод |
| `чтоЭто` | `whatThis` | метод |
| `чувства` | `feelings` | метод |
| `чужая` | `foreign` | поле |
| `ЧУЖАЯ` | `FOREIGN` | поле |
| `чужаяЦелаВидел` | `foreignWholeSaw` | поле |
| `чужие` | `foreign` | поле |
| `чужиеНедостать` | `foreignCannotReach` | поле |
| `чужого` | `foreign` | поле |
| `чужое` | `foreign` | метод, поле |
| `чужой` | `foreign` | поле |
| `ЧУЖОЙ` | `FOREIGN` | константа |
| `чужойС` | `foreignWith` | поле |
| `чья` | `whose` | метод, поле |
| `ш` | `sh` | поле |
| `Ш93_МЕСТО` | `SH_93_PLACE` | поле |
| `шаг` | `step2` | метод, поле |
| `ШАГ` | `STEP2` | поле |
| `ШАГ_РИСУНКА` | `STEP_DRAW_PIC` | поле |
| `ШАГ_СКОРОСТЬ` | `STEP_SPEED` | поле |
| `ШАГ_ТЕЛА` | `STEP_BODY` | поле |
| `шагает` | `step` | метод |
| `шаги` | `step` | поле |
| `шагКБоре` | `stepTowardShore` | метод |
| `шагКуда` | `stepWhereTo` | поле |
| `шагНаведения` | `stepAim` | метод |
| `шагНазад` | `stepBack` | метод |
| `шагнуть` | `step2` | метод |
| `шагов` | `step2` | метод, поле |
| `ШАГОВ` | `STEP` | поле |
| `ШАГОВ_ОТСТАЛ` | `STEP_LAGGED` | поле |
| `шагом` | `step` | метод |
| `шагОт` | `stepOffFrom` | поле |
| `шагС` | `stepWith` | поле |
| `шагТик` | `stepTick` | поле |
| `шагТиков` | `stepTick2` | поле |
| `шансСберечьСемя` | `chanceNSaveItSeeds` | метод |
| `шапка` | `hat` | метод |
| `ШАПКА` | `HAT` | поле |
| `ШАХТА` | `MINE` | поле, константа |
| `шахта` | `mine` | метод, поле |
| `ШАХТА_БЕЗ_СИЛ` | `MINE_WITHOUT_STRENGTH` | поле |
| `ШАХТА_БИБЛИОТЕКА` | `MINE_LIBRARY` | поле |
| `ШАХТА_БРИЗ` | `MINE_BREEZE` | поле |
| `ШАХТА_ВАРДЕН` | `MINE_WARDEN` | поле |
| `ШАХТА_ВЕРНУЛСЯ` | `MINE_RETURN` | поле |
| `ШАХТА_ВПЕРВЫЕ` | `MINE_FIRST_TIME` | поле |
| `ШАХТА_ВСКРЫЛ` | `MINE_OPENED` | поле |
| `ШАХТА_ВСПОМНИЛ` | `MINE_RECALL` | поле |
| `ШАХТА_ВЫШЕЛ` | `MINE_LEFT_PLACE` | поле |
| `ШАХТА_ГЛУБЖЕ` | `MINE_DEEPER` | поле |
| `ШАХТА_ГОРОД` | `MINE_CITY` | поле |
| `ШАХТА_ДАЙ_КИРКУ` | `MINE_GIVE_PICKAXE` | поле |
| `ШАХТА_ДНЁМ_НЕТ` | `MINE_DAY_NO` | поле |
| `ШАХТА_ДНЁМ_ПОШЛИ` | `MINE_DAY_I_WILL_GO` | поле |
| `ШАХТА_ДНЁМ_ПРОСИТСЯ` | `MINE_DAY_ASKED` | поле |
| `ШАХТА_ДОМОЙ` | `MINE_HOME` | поле |
| `ШАХТА_ДРАКОН` | `MINE_DRAGON` | поле |
| `ШАХТА_ЖЕОДА` | `MINE_GEODE` | поле |
| `ШАХТА_ЖЕОДА_ИГРАЕТ` | `MINE_GEODE_PLAYS` | поле |
| `ШАХТА_ЗАБРОШЕННАЯ` | `MINE_ABANDONED` | поле |
| `ШАХТА_ЗАЛЫ` | `MINE_HALL` | поле |
| `ШАХТА_ЗАМЕТИЛ` | `MINE_NOTICED` | поле |
| `ШАХТА_ЗАПЕРТА` | `MINE_LOCKED` | поле |
| `ШАХТА_ИСПЫТАНИЕ` | `MINE_TRIAL` | поле |
| `ШАХТА_КАНЬОН` | `MINE_CANYON` | поле |
| `ШАХТА_КАНЬОН_ЛАВА` | `MINE_CANYON_LAVA` | поле |
| `ШАХТА_КАРСТОВАЯ` | `MINE_KARST` | поле |
| `ШАХТА_КИРКА_ВСЁ` | `MINE_PICKAXE_ALL` | поле |
| `ШАХТА_КИРКА_ТРЕЩИТ` | `MINE_PICKAXE_CRACKLE` | поле |
| `ШАХТА_КИРКА_ХОЗЯЙКИ_ВСЁ` | `MINE_PICKAXE_OWNER_ALL` | поле |
| `ШАХТА_КОСТИ` | `MINE_BONES` | поле |
| `ШАХТА_КРЕПОСТЬ` | `MINE_STRONG` | поле |
| `ШАХТА_КРИКУН` | `MINE_SCREAMER` | поле |
| `ШАХТА_КРЫША` | `MINE_ROOF` | поле |
| `ШАХТА_ЛАВА_ЗА` | `MINE_LAVA_BEHIND` | поле |
| `ШАХТА_ЛАВА_У` | `MINE_LAVA_BY` | поле |
| `ШАХТА_МЕСТА` | `MINE_PLACE` | поле |
| `ШАХТА_НАУЧИЛСЯ` | `MINE_LEARNED` | поле |
| `ШАХТА_НЕ_ВЗЯЛ` | `MINE_NOT_TAKE` | поле |
| `ШАХТА_НЕ_ВЗЯТЬ` | `MINE_NOT_TAKE2` | поле |
| `ШАХТА_НЕ_ПОЛЕЗУ` | `MINE_NOT_USEFUL` | поле |
| `ШАХТА_НЕТ` | `MINE_NO` | поле |
| `ШАХТА_ОГРОМНАЯ` | `MINE_HUGE` | поле |
| `ШАХТА_ОСТАВИЛ_СЕБЕ` | `MINE_LEFT_BEHIND_ONESELF` | поле |
| `ШАХТА_ОТДАЛ_РУДУ` | `MINE_FROM_GAVE_ORE` | поле |
| `ШАХТА_ОТДАЮ` | `MINE_GIVING` | поле |
| `ШАХТА_ПАУТИНА` | `MINE_SPIDER` | поле |
| `ШАХТА_ПЕРВАЯ_КРАСНАЯ` | `MINE_FIRST_RED` | поле |
| `ШАХТА_ПЕРВОЕ_ЖЕЛЕЗО` | `MINE_FIRST_IRON` | поле |
| `ШАХТА_ПЕРВОЕ_ЗОЛОТО` | `MINE_FIRST_GOLD` | поле |
| `ШАХТА_ПЕРВЫЙ_АЛМАЗ` | `MINE_FIRST_DIAMOND` | поле |
| `ШАХТА_ПЕРВЫЙ_ИЗУМРУД` | `MINE_FIRST_EMERALD` | поле |
| `ШАХТА_ПЕРВЫЙ_ЛАЗУРИТ` | `MINE_FIRST_LAPIS` | поле |
| `ШАХТА_ПЕРВЫЙ_УГОЛЬ` | `MINE_FIRST_COAL` | поле |
| `ШАХТА_ПОРТАЛ_АД` | `MINE_PORTAL_HELL` | поле |
| `ШАХТА_ПОРТАЛ_КРАЙ` | `MINE_PORTAL_EDGE` | поле |
| `ШАХТА_ПОШЛИ` | `MINE_I_WILL_GO` | поле |
| `ШАХТА_ПРИМЕТА` | `MINE_LANDMARK` | поле |
| `ШАХТА_ПРОСИТСЯ` | `MINE_ASKED` | поле |
| `ШАХТА_ПЫШНАЯ` | `MINE_LUSH` | поле |
| `ШАХТА_РАЗРУШЕННЫЙ_ПОРТАЛ` | `MINE_RUINED_PORTAL` | поле |
| `ШАХТА_РАМКА` | `MINE_FRAME_BOX` | поле |
| `ШАХТА_РЕЛЬСЫ` | `MINE_RAILS` | поле |
| `ШАХТА_СЛИЗЕНЬ` | `MINE_SLIME` | поле |
| `ШАХТА_СЛЫШУ_БОЮСЬ` | `MINE_LISTEN_AFRAID` | поле |
| `ШАХТА_СЛЫШУ_НЕ_БОЮСЬ` | `MINE_LISTEN_NOT_AFRAID` | поле |
| `ШАХТА_СПАВНЕР` | `MINE_SPAWNER` | поле |
| `ШАХТА_СПАВНЕР_ПАУКОВ` | `MINE_SPAWNER_SPIDER` | поле |
| `ШАХТА_СПАВНЕР_СЛОМАН` | `MINE_SPAWNER_BROKE` | поле |
| `ШАХТА_ТЕЛЕЖКА` | `MINE_MINECART` | поле |
| `ШАХТА_ТЕМНИЦА` | `MINE_DUNGEON` | поле |
| `ШАХТА_ТЬМА` | `MINE_DARKNESS` | поле |
| `ШАХТА_УСТАЛ` | `MINE_TIRED` | поле |
| `ШАХТА_ФАКЕЛ` | `MINE_TORCH` | поле |
| `ШАХТА_ХРАНИЛИЩЕ` | `MINE_STORAGE` | поле |
| `ШАХТА_ЧЕШУЙНИЦА` | `MINE_SILVERFISH` | поле |
| `ШАХТА_ЯГОДЫ_СЪЕЛ` | `MINE_BERRY_ATE` | поле |
| `ШАХТА_ЯГОДЫ_ЧТО` | `MINE_BERRY_WHAT` | поле |
| `шахтаГде` | `mineWhere` | поле |
| `шахтаПауза` | `minePause` | поле |
| `шахтаУБори` | `mineByBorya` | метод |
| `шахтаШаг` | `mineStep` | поле |
| `шахтуЕслиМожно` | `mineIfMay` | метод |
| `шахтуСразу` | `mineAtOnceNow` | поле |
| `шейдер` | `shader` | поле |
| `ШЕРСТЬ` | `WOOL` | поле |
| `шипит` | `hisses` | метод |
| `шипитС` | `hissesWith` | поле |
| `шир` | `width` | поле |
| `ШИР` | `WIDTH` | поле |
| `ШИРЕ` | `WIDTH` | поле |
| `шире` | `width` | поле |
| `шире2` | `wider2` | поле |
| `ШИРИНА` | `WIDTH` | поле |
| `ширина` | `width` | метод, поле |
| `ширинаЗрачка` | `widthPupil` | метод |
| `ширинаСейчас` | `widthNow` | поле |
| `ШИРОКО_БЛИЖЕ` | `WIDTH_NEAREST` | поле |
| `ШИРОКО_БОРЯ` | `WIDTH_BORYA` | поле |
| `ШИРОКО_ДО` | `WIDTH_TO` | поле |
| `ШИРОКО_ОТ` | `WIDTH_OFF_FROM` | поле |
| `ШИРОКО_ТЫ` | `WIDTH_YOU` | поле |
| `ШИРЬ` | `WIDTH` | поле |
| `ШЛЕМ` | `HELMET` | константа |
| `шлоВ` | `wentIn` | поле |
| `шлюВ` | `sendIIn` | поле |
| `ШОВ` | `SEAM` | поле |
| `ШП` | `SHP` | поле |
| `шум` | `noise` | метод |
| `шутка` | `joke` | метод, поле |
| `шёл` | `went` | поле |
| `шёлКБоре` | `wentTowardShore` | метод |
| `шёлПешком` | `wentOnFoot` | поле |
| `щелчок` | `click` | метод |
| `ЩЕЛЬ` | `GAP_N` | поле |
| `ЩЕЛЬ_В` | `GAP_N_IN` | поле |
| `ЩЕЛЬ_НЕ_УЖЕ` | `GAP_N_NOT_ALREADY` | поле |
| `ЩЕЛЬ_Ш` | `GAP_N_SH` | поле |
| `ЩИТ` | `SHIELD` | поле, константа |
| `щит` | `shield` | поле |
| `ЩИТ_X` | `SHIELD_X` | поле |
| `ЩИТ_ВБЛИЗИ` | `SHIELD_NEARBY` | поле |
| `ЩИТ_МЕДЛЕННО` | `SHIELD_SLOW` | поле |
| `ЩИТ_ОТ_КРИПЕРА` | `SHIELD_OFF_FROM_CREEPER` | поле |
| `щитВзялВ` | `shieldTakeIn` | поле |
| `щитГде` | `shieldWhere` | метод, поле |
| `щитЗамедляет` | `shieldSlows` | метод |
| `щитМожно` | `shieldMay` | метод |
| `щитНаСтенде` | `shieldOnPrepWall` | поле |
| `щитНельзяДо` | `shieldCannotTo` | поле |
| `щитОпущенВ` | `shieldLowerItIn` | поле |
| `щитОтКрипера` | `shieldOffFromCreeper` | метод |
| `щитПоднят` | `shieldLifts` | метод |
| `щитС` | `shieldWith` | поле |
| `щитСказанПро` | `shieldWillSayAboutIt` | поле |
| `щитТолькоВзял` | `shieldOnlyTake` | метод |
| `ЩУРИТСЯ` | `SQUINTS` | поле |
| `щурится` | `squints` | поле |
| `щёлк` | `click` | поле |
| `эh` | `eh` | поле |
| `эw` | `ew` | поле |
| `эx` | `ex` | поле |
| `эy` | `ey` | поле |
| `ЭКРАН` | `SCREEN_N` | поле |
| `ЭНЕРГИЯ` | `ENERGY` | поле |
| `ЭНЕРГИЯ_МЕТКИ` | `ENERGY_MARK` | поле |
| `этаж` | `storey` | метод |
| `ЭТАЖ_ШАГ` | `STOREY_STEP` | поле |
| `этажГде` | `storeyWhere` | метод |
| `ЭТАЖИ` | `FLOOR_N` | поле |
| `этажи` | `floorN` | поле |
| `этажКлетки` | `storeyCell` | метод |
| `этажПройден` | `storeyPassed` | поле |
| `эталон` | `reference` | метод |
| `это` | `thisName` | метод |
| `ЭТО_МОТЫГА` | `THIS_HOE` | поле |
| `ЭТО_НОЖНИЦЫ` | `THIS_SHEARS` | поле |
| `ЭТО_СЕМЯ` | `THIS_SEEDS` | поле |
| `ЭТО_ТЕБЕ` | `THIS_YOU_DAT` | поле |
| `этоОна` | `thisShe` | метод |
| `этоТебе` | `thisYouDat` | метод |
| `эффект` | `effect` | метод, поле |
| `эффективность` | `efficiency` | метод |
| `эффектКадр` | `effectFrame` | поле |
| `эффектКлипа` | `effectClip` | метод |
| `эффектов` | `effect` | поле |
| `ЯБЛОКО` | `APPLE` | поле |
| `ягодаВнизу` | `berryDown` | поле |
| `ягоды` | `berry` | метод |
| `ягодыВысоко` | `berryHeight` | метод |
| `ЯДРО` | `CORE` | поле |
| `язык` | `language` | поле |
| `ЯЗЫКИ` | `LANGUAGE` | поле |
| `ЯКОРЕЙ` | `ANCHOR` | поле |
| `якорь` | `anchor` | метод |
| `ЯКОРЯ` | `ANCHOR` | поле |
| `яма` | `pit` | метод, поле |
| `ЯМА` | `PIT` | поле |
| `ЯМА_X` | `PIT_X` | поле |
| `ЯМА_Z` | `PIT_Z` | поле |
| `ЯМА_БЛОК` | `PIT_BLOCK` | поле |
| `ЯМА_ВЫШЕ` | `PIT_HIGHER` | поле |
| `ЯМА_ДАЛЬ` | `PIT_FAR` | поле |
| `ЯМА_КОЛОДЕЦ` | `PIT_WELL` | поле |
| `ЯМА_СМОТРИТ` | `PIT_LOOK` | поле |
| `ЯМА_СТОРОН` | `PIT_SIDES` | поле |
| `ямаУ` | `pitBy` | метод |
| `ямаУВхода` | `pitEntrance` | метод, поле |
| `ямкаЛавы` | `pitLava` | метод |
| `ямкаУГлубокой` | `pitByDeeper` | метод |
| `ямки` | `pit` | поле |
| `ямуСказал` | `pitWillSay` | поле |
| `ЯРКО` | `BRIGHT` | поле |
| `ярлык` | `label` | метод, поле |
| `ЯСНО` | `CLEARLY` | поле, константа |
| `ячейка` | `cellN` | метод, поле |
| `ЯЧЕЙКИ` | `CELL_N` | поле |
| `ящик` | `boxN` | метод |


## Что нельзя переименовывать без миграции

Это строковые литералы, не идентификаторы Java. Смена идентификатора их не
трогает, но и править их в том же переименовании нельзя: у игрока пропадут
сохранения, пакеты, конфиг или перевод. Если ключ всё же меняется, читается и
старый, и новый.

Списки ниже собраны по `common/`, `loaders/*-1.21.1`, `versions/forge-1.20.1`
и `versions/1.16.5`. Ключ, который есть только в одной копии, тоже заморожен.

### Имена сохранений, билеты чанков и метки

Имя `SavedData`, тип билета чанка, метка scoreboard или NBT-тег предмета.
Строка `mcfriend_` без хвоста в списке — это префикс, который код ищет внутри
других ключей; её тоже не укорачивают.

- `mcfriend_`
- `mcfriend_borya`
- `mcfriend_borya_appeared`
- `mcfriend_borya_left`
- `mcfriend_borya_wake`
- `mcfriend_chops`
- `mcfriend_icon`
- `mcfriend_kirka_hozyaiki`
- `mcfriend_own_loading`
- `mcfriend_placed`
- `mcfriend_povtor`
- `mcfriend_presence`
- `mcfriend_scene_mine`
- `mcfriend_skills`
- `mcfriend_другой_мир`
- `mcfriend_места`
- `mcfriend_постройки`
- `mcfriend_сцена_злой`
- `mcfriend.proba_podarka` (метка scoreboard)
- `mcfriend.без_драки` (метка scoreboard)
- `голод_без_жребия` (метка scoreboard)
- `голод_без_обхода` (метка scoreboard)
- `голод_ждал_быстро` (метка scoreboard)
- `голод_просит_быстро` (метка scoreboard)
- `проверка_свой` (метка scoreboard)

### Ключи NBT

Строки, которые код передаёт в `put*` / `get*` / `hasUUID` у `CompoundTag`
(на 1.16.5 — `NbtCompound`) и в `contains`, если аргумент без пробелов и с
кириллицей или префиксом `mcfriend`.

```text
Bag
BurnTime
ExplosionRadius
Fuse
Size
SpawnData
Unbreakable
X0
X1
Y0
Y1
Z0
Z1
along
already
answer
asked
borya
branch
branchClosed
branchesUpTo
bridge
button
cells
chest
chosen
closed
crumbs
danger
die
display
entity
entry
far
floor
follow
from
goal
got
grown
guest
hands
have
help
helpFarSaid
helpStarted
helpYouLeft
helpYouRan
holes
id
inChest
kinds
landing
length
line
makeAxe
mcfriend.blocks.stand
mcfriend.grove.stand
mcfriend.proba_podarka
mcfriend.без_драки
mcfriend_kirka_hozyaiki
mcfriend_povtor
mcfriend_другой_мир
mcfriend_постройки
mcfriend_сцена_злой
mine
n
no
notBefore
ownLogs
ownSticks
owner
pastYou
pillar
pillarToYou
player
players
question
quit
quota
rainOwner
rainSince
scared
seconds
self
selfNeed
share
slept
start
step
steps
ticks
tr
tree
treeGiant
treeLogs
treeYours
trip
until
upself
waitDown
waitedDown
walls
want
who
x
yourShare
yours
z
БлокиВерх
БлокиМесто
БлокиНужда
БлокиОтпущен
БлокиПереехало
БлокиРадиус
БлокиСказалУход
БылРядом
ВРоще
Времянка
Встречи
ВыкинулФраза
Выключатели
ГолодБезТебяС
ГолодЖдалТебя
ГолодПросилВ
ГолодСообщил
ДеревоНетДо
ДеревоПросил
ДеревоУличныйВерстак
ДолгийБег
ДолгийБегВторой
ДолгийБегСтоим
Дом
ДомДень
ДомДругойX
ДомДругойZ
ДомНочей
ДомРучной
ДомСпросилX
ДомСпросилZ
ДомойПоКнопке
ДомойРазошлись
Дрова
ДроваОтказ
ДуетсяДо
ДуетсяНа
ЖелезоДолг
ЖелезоДолгВещь
ЖелезоДолгКто
ЖелезоДолгЧто
ЖелезоЗабрал
ЖелезоПечка
ЖелезоПечкаНаУлице
ЖелезоПлавит
ЖелезоПоложил
ЖелезоПросил
ЖелезоПросилКамень
ЖелезоПросилНужно
ЖелезоСЗемли
ЖелезоСЗемлиТоплива
ЖелезоСказалУПечки
ЖелезоСломалКто
ЖелезоСломана
ЖелезоСломанаСвоя
ЖелезоТопливо
ЖелезоЧужого
Журнал
ЗаМнойДалеко
ЗаМнойМесто
ЗаМнойС
Заметки
Замуровал
ЗамуровалКто
Заходов
Инвентарь
Инструменты
КаменьЛесенка
КаменьЛесенкаГлубже
КаменьЛесенкаКуда
КаменьНетДо
КаменьПросил
КиркаКроватьСна
КиркаНесётКровать
КиркаОкноЖдёт
КиркаПоказал
КиркаПросил
КиркаПроснулся
КиркаСвояРуда
КиркаСломалась
КиркаТрещала
КиркаТыБылТут
Когда
Кровать
Места
Место
Мешок
Молчание
НайдиЕды
НайдиЕдыЗаМной
НайдиЕдыС
НеДошёлДо
Некуда
Низ
НораВход
НораОткрыть
НораСтоя
ОбидаЗаСтену
ОбиделсяДо
Обморок
Особые
ПешкомПослеСмерти
Погиб
Поздороваться
Показатели
Постройка
Предупредил
Проводы
ПроводыБросили
ПроводыОтказ
ПросилБроню
ПросилМеч
РазбудилиБезСил
РазбудилиВ
РазбудилиДоУтра
РазлукаВрозь
Режим
РощаВерх
РощаДосадить
РощаСажал
РощаСрубленные
РощаУгол
РыбаДо
СамДеньВШахте
СамДеньЖребия
СамНочьДраки
СамНочьЖребия
СамНочьПросьбы
СамХочетВШахту
СамХочетДраться
СвояШахта
Сказано
СобытияДома
СтарыеДома
ТвоихСмертей
УДома
УдаровВоСне
УдарыВоСнеС
Фраза
ФразаВ
Цветы
ШахтаВместе
ШахтаВнизу
ШахтаВспомнить
ШахтаВстретитьДо
ШахтаВход
ШахтаЖдатьДо
ШахтаЖдётОтвета
ШахтаЗанятПриСпуске
ШахтаНеПроситьДо
ШахтаПросится
ШахтаПрыгнутьДо
ШахтаРядомПриСпуске
ШахтаСпустилсяВ
ШахтаТвояРуда
ШахтаТемнота
бликВторой
бликОт
бликРазмер
бликУ
бликХ
ведьма
векиЗа
вена
вероятность
верх
вещь
видел
вместеВШахте
во_сколько
ворует
впервые
вперёд
вылет
вылетВысота
выступ
выходка
выходкаДержит
выходкаНомер
выше
гв
где
голод_без_жребия
голод_без_обхода
голод_ждал_быстро
голод_просит_быстро
гш
даль
дело
деревня
держи
держу
домойПешком
драконПобеждён
жеодуВидел
живая
з
замокБояСломан
запас
заработаноСада
заработаноСтада
заход
зв
зерно
знаки
зу
зх
зш
имя
к
кадров
как
киркаШахтыПоказана
когда
колода
кому
крипер
кто
куда
куски
лвв
лвн
лнв
лнн
мелочи
места
метки
мир
много
моргание
н
назначена
несу
низ
номер
ночует
обратно
объявлено
один раз
опытБоя
опытШахты
осмотрено
отдыхает
отказалЗаМной
открытые
откуда
отложено
отнялГолод
отпускатьЗа
очкиБориВзято
очкиБориПоказано
очкиБоя
очкиШахты
очкоСадаПосле
очкоСтадаПосле
пвв
пвн
первоеЖелезо
первоеКопаниеЖдёт
первой
первыеРуды
первыйДосказан
первыйЛазурит
первыйУголь
плавЖдёт
плавНаЖивом
плавПауза
плавРазмах
плавРовно
плавСкорость
пнв
пнн
поЗрачку
под
положен
полоса
порода
последнее
почему
почти
проверка_свой
прожито
промежуток
прошлая
прячется
пятится
размах
размерЗа
реакцияСадаОткрыт
реакцияСадаСтупень
реакцияСтадаОткрыт
реакцияСтадаСтупень
решено
рубки
руда
рудыУчёбы
рядом
с
серии
сказан
сказано
скелет
сколько
скоростьЗрачка
смотрит
сонные
состояние
спавнеры
стенкиПоказаны
стенкиШахтыПоказаны
ступень
ступеньБориПоказана
ступеньБояПоказана
ступеньСадаПоказана
ступеньСтадаПоказана
ступеньШахтыПоказана
сытость
т
те
тебе
темницы
толщина
топор
торецЗрачком
торецЦеликом
тыВернулся
у
углыX
углыZ
удар
узлыПоказаны
узлыШахтыПоказаны
уровеньБоя
уровеньШахты
утопленник
ушёл
х
храбрится
целимся
цз
цу
цх
часыБыли
чей
что
чьё
ширина
энергия
эффекты
```

### Сеть

Канал Forge/NeoForge: `mcfriend:main`. Слой HUD: `mcfriend:hud`.
Идентификаторы полезной нагрузки (`TYPE` / `ID`, пространство имён `mcfriend`):

- `mcfriend:borya_beds`
- `mcfriend:borya_window_beings`
- `mcfriend:borya_window_figure`
- `mcfriend:borya_window_open`
- `mcfriend:borya_window_state`
- `mcfriend:borya_window_world`
- `mcfriend:box`
- `mcfriend:chisel_mode`
- `mcfriend:hold_keys`
- `mcfriend:home_zones`
- `mcfriend:mine_window_open`
- `mcfriend:paths`
- `mcfriend:placed_ask`
- `mcfriend:placed_marks`
- `mcfriend:player_language`
- `mcfriend:route`
- `mcfriend:skills_edit`
- `mcfriend:skills_snapshot`
- `mcfriend:table_show`
- `mcfriend:trace_mode`
- `mcfriend:track`
- `mcfriend:wheel_ask`
- `mcfriend:wheel_pick`
- `mcfriend:wheel_show`
- `mcfriend:world_loaded`

### Идентификаторы ресурсов

Всё, что собирается как `mcfriend:<путь>`: `McFriend.id`, `ResourceLocation` /
`Identifier`, включая звуки реплик, предметы, сущности и пакеты из раздела выше.
Менять путь нельзя отдельно от регистрации.

```text
mcfriend:angry_refuse
mcfriend:ask_bed_wanted
mcfriend:ask_fight_night
mcfriend:ask_mine_day
mcfriend:ask_mine_day_no
mcfriend:ask_mine_day_yes
mcfriend:bed_broken
mcfriend:bed_carry
mcfriend:bed_carry_follow
mcfriend:bed_changed_here
mcfriend:bed_changed_way
mcfriend:bed_double
mcfriend:bed_follow_up
mcfriend:bed_go
mcfriend:bed_new
mcfriend:bed_taken
mcfriend:bed_unreachable
mcfriend:bed_villager
mcfriend:bed_villager_other
mcfriend:bed_wet
mcfriend:bed_wet_tired
mcfriend:bed_yield
mcfriend:blocks_ask
mcfriend:blocks_dig_near
mcfriend:blocks_go
mcfriend:blocks_ran_off
mcfriend:blocks_spot_moved
mcfriend:blocks_thanks
mcfriend:blocks_too_many
mcfriend:boom
mcfriend:borya
mcfriend:borya_bag
mcfriend:borya_beds
mcfriend:borya_hit
mcfriend:borya_window
mcfriend:borya_window_beings
mcfriend:borya_window_figure
mcfriend:borya_window_open
mcfriend:borya_window_state
mcfriend:borya_window_world
mcfriend:box
mcfriend:breed_help
mcfriend:breed_need
mcfriend:call
mcfriend:chisel
mcfriend:chisel_mode
mcfriend:container/cartography_table/locked
mcfriend:exit
mcfriend:faint_fall
mcfriend:farm_help
mcfriend:farm_need
mcfriend:fight_arrows_out
mcfriend:fight_creeper_hop
mcfriend:fight_creeper_hurt
mcfriend:fight_creeper_pit
mcfriend:fight_creeper_safe
mcfriend:fight_dodge
mcfriend:fight_gear_ask
mcfriend:fight_gear_broke
mcfriend:fight_gear_fists
mcfriend:fight_gear_got
mcfriend:fight_gear_more
mcfriend:fight_gear_too_good
mcfriend:fight_help
mcfriend:fight_quit
mcfriend:fight_shield_arrow
mcfriend:fight_sorry
mcfriend:fight_start
mcfriend:fight_won
mcfriend:first_meet
mcfriend:fish_in
mcfriend:flower_
mcfriend:flower_many
mcfriend:foe_arrows
mcfriend:foe_behind
mcfriend:foe_box
mcfriend:foe_burrow
mcfriend:foe_burrow_dontgo
mcfriend:foe_burrow_here
mcfriend:foe_burrow_out
mcfriend:foe_burrow_self
mcfriend:foe_burrow_still
mcfriend:foe_cheer
mcfriend:foe_creeper
mcfriend:foe_escort
mcfriend:foe_escort_again
mcfriend:foe_escort_home
mcfriend:foe_escort_left
mcfriend:foe_escort_morning
mcfriend:foe_escort_no
mcfriend:foe_escort_self
mcfriend:foe_escort_talk
mcfriend:foe_escort_wrong
mcfriend:foe_escort_yes
mcfriend:foe_home
mcfriend:foe_hurt
mcfriend:foe_in_house
mcfriend:foe_no_sleep
mcfriend:foe_pillar
mcfriend:foe_refuse
mcfriend:foe_safe
mcfriend:foe_seen
mcfriend:foe_to_you
mcfriend:foe_warn
mcfriend:foe_with_you
mcfriend:foe_with_you_again
mcfriend:follow_long_way
mcfriend:follow_me
mcfriend:follow_mine_home
mcfriend:follow_mine_out
mcfriend:follow_mine_stop
mcfriend:follow_release
mcfriend:follow_run_long
mcfriend:frame
mcfriend:friend
mcfriend:furnace_anywhere
mcfriend:furnace_broken
mcfriend:furnace_fuel_taken
mcfriend:furnace_give_fuel
mcfriend:furnace_give_ingots
mcfriend:furnace_give_ore
mcfriend:furnace_placed
mcfriend:furnace_refuse
mcfriend:furnace_returned
mcfriend:furnace_show
mcfriend:furnace_stone_ask
mcfriend:furnace_stone_few
mcfriend:furnace_stone_thanks
mcfriend:furnace_wait
mcfriend:furnace_where
mcfriend:furnace_wood_refuse
mcfriend:fuse
mcfriend:fuse_after
mcfriend:game_event
mcfriend:garden_perk
mcfriend:garden_unlock
mcfriend:gauge
mcfriend:gaze
mcfriend:gift_
mcfriend:gift_busy
mcfriend:gift_full
mcfriend:gift_many
mcfriend:gift_rod
mcfriend:gift_sapling
mcfriend:gift_sapling_many
mcfriend:gift_valuable
mcfriend:gift_worn
mcfriend:go_home
mcfriend:go_home_angry
mcfriend:go_home_tired
mcfriend:goodnight
mcfriend:grove_go
mcfriend:herd_perk
mcfriend:herd_unlock
mcfriend:hit_back
mcfriend:hit_back_missed
mcfriend:hold_keys
mcfriend:home_almost
mcfriend:home_done
mcfriend:home_start
mcfriend:home_zones
mcfriend:hud
mcfriend:hunger_animal_water
mcfriend:hunger_around_empty
mcfriend:hunger_ask
mcfriend:hunger_back
mcfriend:hunger_came_to_you
mcfriend:hunger_cant_reach_chicken
mcfriend:hunger_cant_reach_cow
mcfriend:hunger_cant_reach_pig
mcfriend:hunger_cant_reach_sheep
mcfriend:hunger_escaped
mcfriend:hunger_fetch_eat_own
mcfriend:hunger_fetch_follow_empty
mcfriend:hunger_fetch_follow_give
mcfriend:hunger_fetch_found_you
mcfriend:hunger_fetch_full
mcfriend:hunger_fetch_give
mcfriend:hunger_fetch_none
mcfriend:hunger_fetch_ok
mcfriend:hunger_fetch_rain
mcfriend:hunger_fetch_refuse_furnace
mcfriend:hunger_fetch_refuse_hit
mcfriend:hunger_fetch_refuse_loot
mcfriend:hunger_fetch_refuse_push
mcfriend:hunger_fetch_refuse_wall
mcfriend:hunger_fetch_tired
mcfriend:hunger_fetch_underground
mcfriend:hunger_follow_grumble
mcfriend:hunger_give_own
mcfriend:hunger_go
mcfriend:hunger_go_home
mcfriend:hunger_golden_eaten
mcfriend:hunger_golden_given
mcfriend:hunger_golden_instead
mcfriend:hunger_got
mcfriend:hunger_hunt
mcfriend:hunger_hunt_fail
mcfriend:hunger_lazy_ask
mcfriend:hunger_long_waited
mcfriend:hunger_meat_water
mcfriend:hunger_mine
mcfriend:hunger_mine_no
mcfriend:hunger_mine_refuse
mcfriend:hunger_mine_thanks
mcfriend:hunger_mine_wood_refuse
mcfriend:hunger_never_mind
mcfriend:hunger_not_food
mcfriend:hunger_raw
mcfriend:hunger_remind
mcfriend:hunger_spotted
mcfriend:hunger_thanks
mcfriend:hunger_unasked_plenty
mcfriend:hunger_unasked_thanks
mcfriend:hunger_village_house
mcfriend:hunger_you_eat
mcfriend:hurt_berry_bush
mcfriend:hurt_cactus
mcfriend:hurt_drown
mcfriend:hurt_fall
mcfriend:hurt_freeze
mcfriend:hurt_magma
mcfriend:hurt_starve
mcfriend:hurt_suffocate
mcfriend:inv_drop
mcfriend:inv_follow_full
mcfriend:inv_follow_unload
mcfriend:inv_go_unload
mcfriend:iron_ask
mcfriend:iron_made
mcfriend:iron_thanks
mcfriend:iron_thanks_unasked
mcfriend:item/empty_slot_arrows
mcfriend:item/empty_slot_blocks
mcfriend:item/empty_slot_bow
mcfriend:left_behind
mcfriend:lightning
mcfriend:lightning_bed
mcfriend:lightning_hid
mcfriend:lupoglazych
mcfriend:main
mcfriend:marker
mcfriend:mine_ancient_city_first
mcfriend:mine_ask_along
mcfriend:mine_ask_no
mcfriend:mine_ask_yes
mcfriend:mine_berries_ask
mcfriend:mine_berries_ate
mcfriend:mine_breeze_first
mcfriend:mine_canyon_first
mcfriend:mine_canyon_lava
mcfriend:mine_cart_chest
mcfriend:mine_danger_signs
mcfriend:mine_deep_dark_first
mcfriend:mine_dripstone_first
mcfriend:mine_dungeon_after
mcfriend:mine_dungeon_spawner
mcfriend:mine_end_dragon_won
mcfriend:mine_end_portal_open
mcfriend:mine_end_portal_room
mcfriend:mine_exhausted_home
mcfriend:mine_first_coal
mcfriend:mine_first_diamond
mcfriend:mine_first_emerald
mcfriend:mine_first_gold
mcfriend:mine_first_iron
mcfriend:mine_first_lapis
mcfriend:mine_first_meet_recall
mcfriend:mine_first_redstone
mcfriend:mine_fossil_first
mcfriend:mine_geode_first
mcfriend:mine_geode_play
mcfriend:mine_heard_brave
mcfriend:mine_heard_scared
mcfriend:mine_huge_cave_first
mcfriend:mine_library
mcfriend:mine_lush_first
mcfriend:mine_mineshaft_first
mcfriend:mine_nether_portal_lit
mcfriend:mine_nether_return
mcfriend:mine_old_pickaxe_broke
mcfriend:mine_old_pickaxe_worn
mcfriend:mine_ore_cant_pickaxe
mcfriend:mine_ore_give
mcfriend:mine_ore_keep
mcfriend:mine_ore_lava_behind
mcfriend:mine_ore_lava_near
mcfriend:mine_ore_opened
mcfriend:mine_ore_return
mcfriend:mine_ore_seen
mcfriend:mine_pickaxe_ask
mcfriend:mine_pickaxe_broke
mcfriend:mine_pickaxe_learned
mcfriend:mine_rails
mcfriend:mine_ruined_portal
mcfriend:mine_shrieker
mcfriend:mine_silverfish
mcfriend:mine_slime_first
mcfriend:mine_solo_go
mcfriend:mine_solo_guest
mcfriend:mine_solo_rain
mcfriend:mine_solo_with_you
mcfriend:mine_spawner_broken
mcfriend:mine_spawner_spiders
mcfriend:mine_spawner_torch
mcfriend:mine_stronghold_first
mcfriend:mine_tired_stop
mcfriend:mine_trial_first
mcfriend:mine_trial_start
mcfriend:mine_vault_open
mcfriend:mine_warden
mcfriend:mine_web_stuck
mcfriend:mine_window_open
mcfriend:moon
mcfriend:morning
mcfriend:no_bed
mcfriend:no_home
mcfriend:no_strength
mcfriend:okno/energy
mcfriend:okno_mir
mcfriend:on_fire
mcfriend:paths
mcfriend:placed_ask
mcfriend:placed_marks
mcfriend:player_language
mcfriend:probe
mcfriend:push_refuse
mcfriend:push_water
mcfriend:push_wood_refuse
mcfriend:rain_end
mcfriend:rain_hid
mcfriend:rain_home
mcfriend:rain_none
mcfriend:rain_run
mcfriend:rain_start
mcfriend:rain_wait
mcfriend:recorder
mcfriend:refuse_order
mcfriend:route
mcfriend:sapling_go
mcfriend:shaders/post/blur.json
mcfriend:shield_slow
mcfriend:shovel_too_good
mcfriend:skills.amethyst
mcfriend:skills.purr
mcfriend:skills.riser
mcfriend:skills.stone_hit
mcfriend:skills/
mcfriend:skills/branch_empty_
mcfriend:skills/branch_gold_
mcfriend:skills/branch_shadow
mcfriend:skills/clip.json
mcfriend:skills/fight/ring_
mcfriend:skills/glow
mcfriend:skills/plus
mcfriend:skills/shadow
mcfriend:skills_edit
mcfriend:skills_snapshot
mcfriend:sleep_bed_you_placed
mcfriend:sleep_day
mcfriend:sleep_no_bed_near_you
mcfriend:sleep_rain
mcfriend:sleep_storm
mcfriend:sleep_woke_alone_far
mcfriend:sleep_woke_you_here
mcfriend:sleep_woke_you_near
mcfriend:snow
mcfriend:stamp
mcfriend:stare
mcfriend:stone_ask
mcfriend:stone_dig_near
mcfriend:stone_go
mcfriend:stone_made
mcfriend:stone_pickaxe_here
mcfriend:stone_ran_off
mcfriend:stone_thanks
mcfriend:sun
mcfriend:table_anywhere
mcfriend:table_placed
mcfriend:table_show
mcfriend:table_where
mcfriend:textures/
mcfriend:textures/block/borya_paw.png
mcfriend:textures/entity/borya2.png
mcfriend:textures/entity/peeper_eyes.png
mcfriend:textures/entity/vein.png
mcfriend:textures/gui/borya_tab.png
mcfriend:textures/gui/glow/arrow_down.png
mcfriend:textures/gui/glow/arrow_up.png
mcfriend:textures/gui/glow/bar.png
mcfriend:textures/gui/glow/dot_0.png
mcfriend:textures/gui/glow/dot_1.png
mcfriend:textures/gui/glow/dot_2.png
mcfriend:textures/gui/glow/dot_3.png
mcfriend:textures/gui/okno/borya_window_frame.png
mcfriend:textures/gui/okno/borya_window_plaque.png
mcfriend:textures/gui/skills/branch_borya.png
mcfriend:textures/gui/skills/cube_
mcfriend:textures/gui/skills/fight/
mcfriend:textures/gui/skills/mine/
mcfriend:textures/gui/skills/slash_
mcfriend:textures/gui/sprites/okno/energy.png
mcfriend:textures/gui/sprites/skills/
mcfriend:thought
mcfriend:tired
mcfriend:tired_follow
mcfriend:tired_wait
mcfriend:tnt_placed
mcfriend:tools_axe_forest
mcfriend:tools_axe_myself
mcfriend:tools_go
mcfriend:tools_made
mcfriend:tools_no_trees
mcfriend:tools_thanks
mcfriend:trace_mode
mcfriend:track
mcfriend:walker
mcfriend:walled_break
mcfriend:walled_leave
mcfriend:walled_refuse
mcfriend:walled_shelter
mcfriend:walled_warn
mcfriend:walled_why
mcfriend:walled_wood_refuse
mcfriend:wand
mcfriend:water_before
mcfriend:water_in
mcfriend:water_out
mcfriend:water_weak
mcfriend:wheel_ask
mcfriend:wheel_pick
mcfriend:wheel_show
mcfriend:woke_by_you
mcfriend:woke_faint
mcfriend:woke_hit
mcfriend:woke_tired
mcfriend:woke_wet
mcfriend:wood_already
mcfriend:wood_angry
mcfriend:wood_apple
mcfriend:wood_ask_no
mcfriend:wood_ask_yes
mcfriend:wood_ask_yours
mcfriend:wood_axe_broke
mcfriend:wood_axe_got
mcfriend:wood_axe_too_good
mcfriend:wood_bag_free
mcfriend:wood_bag_full
mcfriend:wood_by_hand
mcfriend:wood_chest_taken
mcfriend:wood_come_down
mcfriend:wood_enough
mcfriend:wood_from_chest
mcfriend:wood_give
mcfriend:wood_give_again
mcfriend:wood_help_already
mcfriend:wood_help_far
mcfriend:wood_help_follow_empty
mcfriend:wood_help_follow_give
mcfriend:wood_help_give
mcfriend:wood_help_no_trees
mcfriend:wood_help_offer
mcfriend:wood_help_ran_off
mcfriend:wood_help_start
mcfriend:wood_help_wait
mcfriend:wood_in_chest
mcfriend:wood_met_give
mcfriend:wood_more_chest
mcfriend:wood_night
mcfriend:wood_no_axe
mcfriend:wood_none
mcfriend:wood_other_kind
mcfriend:wood_rain_hide
mcfriend:wood_rain_near_give
mcfriend:wood_rain_refuse
mcfriend:wood_rain_shelter_give
mcfriend:wood_rain_stop
mcfriend:wood_ran_out
mcfriend:wood_rested_give
mcfriend:wood_resume
mcfriend:wood_search_far
mcfriend:wood_start
mcfriend:wood_thanks_more
mcfriend:wood_tired_refuse
mcfriend:wood_tired_stop
mcfriend:wood_toss_from
mcfriend:wood_toss_level
mcfriend:world_loaded
```

Регистрация предметов, сущностей и меню (те же пути):

- `mcfriend:borya`
- `mcfriend:borya_bag`
- `mcfriend:borya_window`
- `mcfriend:call`
- `mcfriend:chisel`
- `mcfriend:exit`
- `mcfriend:frame`
- `mcfriend:friend`
- `mcfriend:gauge`
- `mcfriend:gaze`
- `mcfriend:lupoglazych`
- `mcfriend:marker`
- `mcfriend:recorder`
- `mcfriend:stamp`
- `mcfriend:walker`
- `mcfriend:wand`

### Ключи переводов

Ключи `lang/en_us.json` и `lang/ru_ru.json` (набор один и тот же, 92 ключа).
Их же код передаёт в `Component.translatable`, `Component.keybind` и `KeyMapping`.

```text
category.mcfriend
death.attack.mcfriend.borya_hit
entity.mcfriend.borya
entity.mcfriend.friend
entity.mcfriend.lupoglazych
entity.mcfriend.walker
item.mcfriend.call
item.mcfriend.chisel
item.mcfriend.exit
item.mcfriend.former_owner_pickaxe
item.mcfriend.former_owner_pickaxe.lore
item.mcfriend.frame
item.mcfriend.gauge
item.mcfriend.gaze
item.mcfriend.marker
item.mcfriend.recorder
item.mcfriend.stamp
item.mcfriend.wand
key.mcfriend.borya_window
key.mcfriend.check
key.mcfriend.mark
key.mcfriend.skills
key.mcfriend.toggle_eyes
key.mcfriend.toggle_paths
key.mcfriend.toggle_placed
key.mcfriend.toggle_route
key.mcfriend.wheel
mcfriend.ask.fight.1
mcfriend.ask.fight.2
mcfriend.ask.fight.3
mcfriend.ask.fight.4
mcfriend.ask.fight.5
mcfriend.ask.fight.6
mcfriend.ask.mine.1
mcfriend.ask.mine.2
mcfriend.ask.mine.3
mcfriend.ask.mine.4
mcfriend.ask.mine.5
mcfriend.ask.mine.6
mcfriend.borya.point
mcfriend.borya.point_chat
mcfriend.box.hid
mcfriend.burrow.hid
mcfriend.escort.lost
mcfriend.faint
mcfriend.faint.water
mcfriend.fell
mcfriend.fight.level
mcfriend.fight.level_chat
mcfriend.fight.points
mcfriend.follow.mine
mcfriend.follow.mine.wood
mcfriend.follow.released
mcfriend.follow.tired
mcfriend.furnace.cant
mcfriend.furnace.jerk
mcfriend.furnace.show
mcfriend.furnace.shown
mcfriend.garden.point
mcfriend.garden.point_chat
mcfriend.gear.no_armor
mcfriend.gear.no_axe
mcfriend.gear.no_bow
mcfriend.gear.no_hoe
mcfriend.gear.no_pickaxe
mcfriend.gear.no_pickaxe_branch
mcfriend.gear.no_pickaxe_learn
mcfriend.gear.no_shield
mcfriend.gear.no_shovel
mcfriend.gear.no_sword
mcfriend.herd.point
mcfriend.herd.point_chat
mcfriend.hungry
mcfriend.mark.hint
mcfriend.mark.save
mcfriend.mark.saved
mcfriend.mark.title
mcfriend.mine.learned
mcfriend.mine.level
mcfriend.sleep.borya_angry
mcfriend.sleep.borya_falling_asleep
mcfriend.sleep.borya_going
mcfriend.sleep.borya_no_bed
mcfriend.subtitle.calm
mcfriend.subtitle.mad
mcfriend.table.cant
mcfriend.table.show
mcfriend.table.shown
mcfriend.walled.left
mcfriend.walled.warn
mcfriend.wheel.waiting
screen.mcfriend.skills
```

Ключи `lang/ui_*.json` — это русские строки из кода, не идентификаторы. Их не
меняют при переименовании: перевод ищется по буквальному тексту. То же с
`lines/` и `lines_<код>/`: номер и текст реплики остаются, служебные строки
файла (`взгляд`, `голос`, `приоритет`) тоже.

### Конфиг

Файлы: `config/mcfriend.json` (Gson по полям `Settings`) и `config/borya-glow.json`.
Ключи glow: `glow`, `marker`. Поля `Settings`, они же ключи JSON:

- `url`
- `model`
- `temperature`
- `maxTokens`
- `timeoutSeconds`
- `enabled`
- `hearingRange`
- `explain`
- `showPaths`
- `lay`
- `layPause`
- `ownLoading`
- `satietyPerMinute`
- `attentionPerMinute`
- `energyPerMinute`
- `eatPause`
- `talkPause`
- `pickupReach`
- `panelOpen`
- `idleStandMinSeconds`
- `idleStandMaxSeconds`
- `idleStandAgainChance`
- `idleShortWalkChance`
- `idleLookAroundMinSeconds`
- `idleLookAroundMaxSeconds`
- `idleStepAsideChance`

### Ключи JSON-ассетов

`assets/mcfriend/faces.json`: `лица`, у элемента — `ч`.
`assets/mcfriend/skills/clip.json`: `fps`, `кадров`, `удар`, `меч`, `эффекты`,
внутри эффектов `x`, `y`, `w`, `h`, `кадры`, `под`.
Слепок штампа (`Stamp`): `мир`, `блоки`, `м`, `поиск`, `состояние`, `id`.

### Команды

Литералы `Commands.literal`: корень `mcfriend` (`answer`, `talk`) и отладочные команды.

- `answer`
- `away`
- `behind`
- `behind_you`
- `borya`
- `build`
- `calibration`
- `camera`
- `caves`
- `gardening`
- `helmet`
- `home`
- `husbandry`
- `labels`
- `level`
- `mcfriend`
- `mine`
- `mob`
- `near`
- `pause`
- `point`
- `record`
- `replay`
- `reset`
- `result`
- `skills`
- `speed`
- `stop`
- `structure`
- `talk`
- `tick`
- `tier`
- `trouble`
- `unlock`
- `villager`
- `wakeup`
- `xp`

