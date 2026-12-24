# Changelog

## [1.0.0] - Инкремент 3: Рисунок, Memento (Undo/Redo), сериализация и чистое ООП
### Added
- Единый полиморфный интерфейс `GraphicElement` для растровых (`Pixel`) и векторных (`Shape`) объектов (полный отказ от `instanceof` и `if-else` ветвлений).
- Контейнер `Drawing` с поддержкой выбора и замены объектов.
- Паттерн **Memento** (`Memento`, `MementoHistory`) для `Undo / Redo` через сериализованные снимки состояния.
- Иерархия инструментов рисования `tool` (`Tool`, `ToolContext`, `RasterTool`, `PointTool`, `CircleTool`, `SquareTool`, `PolygonTool`, `SelectTool`) с перетаскиванием объектов мышью.
- Прямые кнопки наложения декораторов в `GraphEditorApp` (включая многократное применение одного типа декоратора и общую кнопку «Заливка + Контур»).
- Сериализуемый `SerializableColor` и подсистема `DrawingStorage` для сохранения/открытия рисунка в `.ser` и экспорта холста в `.png`.
- Централизованный класс настроек `Settings`.
- Модульные, интеграционные и регрессионные тесты `EditorTests`, `Increment2Tests`, `Increment3Tests` в `src/test/java/` (JUnit 5).
- Документация `README.md` и UML-диаграммы в `docs/`.

## [0.2.0] - Инкремент 2: Векторный редактор и Декоратор
### Added
- Интерфейс `Shape` и класс многоугольника `Polygon` (от 3 вершин).
- Паттерн **Decorator**: `ShapeDecorator`, `FillDecorator`, `BorderDecorator`, `ShadowDecorator`, `TransparencyDecorator`.
- Всплывающие подсказки (`Tooltip`) для всех элементов интерфейса.

## [0.1.0] - Инкремент 1: Растровый редактор
### Added
- Базовый абстрактный класс `Pixel` и наследники `Point`, `Circle` (`lineWidth`), `Square` (`arcSize`, `rotationAngle`).
- Фабрика `PixelFactory` для создания растровых элементов.
- Регулировка размера кисти и выбор цвета.
