# Демонстрационный стенд

Запускает консоль без сервера 1С: соединение с RAS подменяется классом `DemoConnection`, который отдаёт два
кластера с базами и сеансами (прод и тест). Нужен для проверки интерфейса, тестов и скриншотов в README.

```
powershell -ExecutionPolicy Bypass -File build.ps1
powershell -ExecutionPolicy Bypass -File demo/build.ps1
```

Запуск (профиль — в `demo/profile`, рабочий профиль пользователя не затрагивается):

```
powershell -ExecutionPolicy Bypass -File demo/run.ps1 -Scene filters
```

Сценарии (`-Scene`):

| Сценарий | Что показывает |
|---|---|
| `sessions` | раздел «Сеансы» кластера «Прод» |
| `filters` | два условия отбора: долгий вызов и «не Сидоров» |
| `filterDialog` | диалог условия с заполненными полями |
| `allservers` | окно «Сеансы на всех серверах» (прод и тест) |

Проверка логики без интерфейса:

```
powershell -ExecutionPolicy Bypass -File demo/test.ps1
```

Тесты: `demo.FilterTest` (условия отбора) и `demo.ScanTest` (сбор сеансов с двух серверов, завершение, ошибки).
