# Визуализатор алгоритмов сортировки — тема №16
Муслимов Т. А. Продолжение ПР №3, ПР №4–5.

## Демонстрация работы приложения

![Демонстрация сортировок Bubble Sort, Quick Sort и Merge Sort](demo/sorting-demo.gif)

Анимация создана из фактических кадров графической панели Java Swing при запуске демонстрационного JAR: один массив из 32 элементов сортируется каждым алгоритмом. Показаны старт, пауза, продолжение и завершение. Кадры отрисованы в headless-режиме; это не запись рабочего стола. [Результаты демонстрационной проверки](demo/demo-results.txt).

**Проверка ПР №4 и №5:** [GitHub Actions — все этапы успешно завершены](https://github.com/tamerlanmuslimov18-blip/3practice/actions/runs/50251802504).

## Сборка и запуск
Требуется JDK 17+ и Maven. GUI Swing: обычная графическая среда.
```bash
mvn clean test
mvn clean verify
java -jar target/sort-visualizer-1.0.0.jar
java -jar target/sort-visualizer-1.0.0.jar --self-test
java -jar target/sort-visualizer-1.0.0.jar --demo MERGE 4 1 3 2
```
Доступны BUBBLE, QUICK, MERGE; без чисел используется [4,1,3,2].
В GUI кнопка «Новый массив» создаёт 32 числа; «Старт» сортирует исходный массив, «Пауза»/«Продолжить» управляет кадрами. Ползунок меняет задержку 1–1000 мс.
Внешние библиотеки: JUnit Jupiter 5.11.4 (только тесты); в отличие от описания ПР №3, копирование выполняется стандартным int[].clone(), поэтому Commons Lang не требуется.
Тесты расположены в src/test/java. Maven Surefire запускает их в headless-режиме. JaCoCo создаёт отчёт target/site/jacoco/index.html после mvn clean verify. Дополнение к ТЗ: SRS-tests.md.
Дополнительная проверка без JUnit: после Maven-сборки можно скомпилировать scripts/SmokeCheck.java с classpath target/classes и запустить класс ru.sortviz.app.SmokeCheck.

## Docker
Требуется запущенный Docker Engine или Docker Desktop.
```bash
docker build --target test -t sortviz-test:1.0 .
docker run --rm sortviz-test:1.0
docker build -t sortviz:1.0 .
docker run --rm sortviz:1.0
docker run --rm sortviz:1.0 --demo QUICK 4 1 3 2
docker run --rm sortviz:1.0 --self-test
docker image ls sortviz
```
Стадия build содержит JDK и Maven, компилирует проект, запускает JUnit, собирает JAR.
Стадия test позволяет повторить JUnit в контейнере; runtime — только JRE и JAR приложения, без исходников или Maven-кэша.
Контейнер по умолчанию выводит кадры визуализации в консоль, без X11. Для GUI используйте JAR на компьютере с графической средой; режим --gui в контейнере потребует отдельно настроенного графического окружения.

## Статус проверки
Исходный GitHub-репозиторий: https://github.com/tamerlanmuslimov18-blip/3practice (адрес из отчёта ПР №3). При первоначальной подготовке использовалась восстановленная копия проекта по отчёту ПР №3; проект КР3 хранится отдельно от исходной практической №3. Повторно проверен демонстрационный JAR: --self-test, CLI-демонстрации трёх алгоритмов и --help (см. VALIDATION.txt). JUnit-тесты, сборка Maven и Docker-контейнер успешно проверены в GitHub Actions. 

В .github/workflows/ci.yml предусмотрен автоматический запуск сборки и Docker-проверок при push/pull request. В корне репозитория настроен рабочий процесс kr3-ci.yml для запуска проверок папки KR3.

В demo/ находится дополнительный JAR, собранный напрямую компилятором JDK 21 с целевой версией 17 (не Maven-артефакт), и визуализация Swing-панели, полученная при отрисовке без дисплея. Для быстрой демонстрации: java -jar demo/sort-visualizer-1.0.0.jar --demo.
