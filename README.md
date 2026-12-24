# GraphEditor

Графический редактор на JavaFX, объединяющий растровое рисование, векторные полигоны с динамическим оформлением (паттерн Декоратор), историю снимков (`Memento` для `Undo / Redo`), пользовательские настройки и сохранение через Java-сериализацию (`.ser`) и экспорт в `PNG`.

## Назначение

Программа предназначена для:
- создания растровых примитивов движением мыши (`Point`, `Circle`, `Square`);
- построения векторных полигонов (от 3 вершин) с наложением визуальных декораторов;
- выбора, перетаскивания мышью, перемещения и удаления объектов на едином холсте;
- сохранения и восстановления рисунков (`.ser`) с сохранением всей геометрии и цепочек декораторов, а также экспорта в `.png`.

## Возможности

### Инкремент 1 — Растровый редактор
- Общий интерфейс `GraphicElement` и абстрактный класс `Pixel`: `Point`, `Circle` (с толщиной контура `lineWidth`), `Square` (со скруглением углов `arcSize` и углом поворота `rotationAngle`).
- Фабрика `PixelFactory` и иерархия инструментов `Tool` (`PointTool`, `CircleTool`, `SquareTool`).
- Настройка цвета, размера и параметров кисти, очистка холста.

### Инкремент 2 — Векторный редактор и Декоратор
- Интерфейс `Shape` и полигон `Polygon` (минимум 3 вершины; ЛКМ — вершины, ПКМ / двойной клик / кнопка — замыкание).
- Паттерн **Decorator** (`ShapeDecorator`) с прямым оборачиванием выбранной фигуры кнопками (любой декоратор можно применять к одному объекту многократно):
  - `FillDecorator` — заливка внутренней области;
  - `BorderDecorator` — цвет и толщина контура;
  - кнопка **«Заливка + Контур»** — одновременное применение `FillDecorator` и `BorderDecorator`;
  - `ShadowDecorator` — тень с настраиваемым смещением и цветом;
  - `TransparencyDecorator` — полупрозрачность.
- Всплывающие подсказки (`Tooltip`) у всех элементов интерфейса.

### Инкремент 3 — Рисунок, Memento (Undo/Redo), настройки и сохранение
- Контейнер `Drawing`, объединяющий растровые (`Pixel`) и векторные (`Shape`) объекты.
- Выбор объекта на холсте (`SelectTool`), перетаскивание мышью, сдвиг и удаление (`Delete`).
- Паттерн **Memento** (`Memento`, `MementoHistory`) для `Undo / Redo`.
- Централизованный объект настроек `Settings`.
- Подсистема `DrawingStorage`: Java-сериализация (`.ser`) и экспорт холста в `.png` с обработкой ошибок чтения/записи.

## Требования

- **JDK 21** (или выше)
- **Apache Maven** (в проект включён Maven Wrapper: `mvnw` / `mvnw.cmd`)
- Зависимости (`pom.xml`): JavaFX (`javafx-controls`, `javafx-graphics` 21.0.2), JUnit 5 (`5.10.2`, scope `test`).

## Сборка, запуск и тестирование

Запуск всех тестов:

```powershell
.\mvnw.cmd clean test
```

Запуск графического приложения:

```powershell
.\mvnw.cmd javafx:run
```

## Поддерживаемые форматы и сохранение/открытие

| Формат | Расширение | Назначение |
|---|---|---|
| Сериализованный рисунок | `.ser` | Сохранение и последующее открытие для продолжения редактирования (включая все слои декораторов) |
| Изображение PNG | `.png` | Экспорт растрового снимка холста |

### Инструкция по сохранению и открытию
1. Нажмите **«Сохранить (.ser)...»**, укажите имя файла — весь объект `Drawing` сериализуется через `ObjectOutputStream`.
2. Для продолжения работы над рисунком нажмите **«Открыть (.ser)...»** — объекты и все цепочки декораторов восстанавливаются полностью.
3. При попытке открыть повреждённый или отсутствующий файл выводится диалоговое окно ошибки, и программа продолжает работу.
4. Для сохранения картинки используйте **«Экспорт PNG...»**.

## Undo / Redo (Memento)

- **Отменить (`Ctrl+Z` / кнопка «Отменить»):** сохраняет текущее состояние в `redoStack` и восстанавливает предыдущий снимок `Memento` из `undoStack`.
- **Повторить (`Ctrl+Y` / кнопка «Повторить»):** восстанавливает отменённое состояние из `redoStack`. При новом действии `redoStack` очищается.

## Настройки

Класс `model.Settings` хранит пользовательские параметры редактора (`backgroundColor`, `primaryColor`, `defaultBrushSize`, `circleLineWidth`, `squareArcSize`, `squareRotationAngle`, `borderColor`, `borderWidth`, `shadowOffsetX`, `shadowOffsetY`, `shadowColor`, `opacity`).

## Структура проекта

```text
graph-editor/
├── src/
│   ├── main/java/
│   │   ├── decorator/    # ShapeDecorator и декораторы (Fill, Border, Shadow, Transparency)
│   │   ├── factory/      # PixelFactory
│   │   ├── memento/      # Memento и MementoHistory (Undo/Redo)
│   │   ├── model/        # GraphicElement, Pixel, Point, Circle, Square, SerializableColor, Drawing, Settings, vector/Shape, Polygon
│   │   ├── storage/      # DrawingStorage (.ser и .png)
│   │   ├── tool/         # Tool, ToolContext, RasterTool, PointTool, CircleTool, SquareTool, PolygonTool, SelectTool
│   │   └── ui/           # GraphEditorApp, Main
│   └── test/java/        # EditorTests, Increment2Tests, Increment3Tests
├── docs/                 # UML-диаграммы (PlantUML)
├── pom.xml
├── README.md
└── CHANGELOG.md
```

## Документация

- [Диаграмма классов инкремента 1](docs/diagram_inc1_class.puml)
- [Диаграмма классов инкремента 2](docs/diagram_inc2_class.puml)
- [Диаграмма последовательностей инкремента 2](docs/diagram_inc2_sequence.puml)
- [Архитектурная диаграмма инкремента 3 (Memento, Decorator, Storage)](docs/diagram_inc3.puml)

## История изменений

Подробный список изменений приведён в [CHANGELOG.md](CHANGELOG.md).
