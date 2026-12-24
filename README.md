# Instagram — клон с акцентом на российский триколор

Полнофункциональный клон Instagram (оригинальная реализация) на **Kotlin + Jetpack Compose**.
Дизайн повторяет актуальный Instagram, но с фирменным акцентом на **российский триколор**
(белый–синий–красный) и интерфейсом **«жидкое стекло» (Liquid Glass)** — полупрозрачным
нижним баром и стеклянными поверхностями.

> Это самостоятельная реализация с нуля, а не копия закрытого кода Instagram.

## Функции

- **Лента** — stories (кольца с градиентом триколора), посты (фото/карусель), reels, лайки, сохранения.
- **Explore / Поиск** — сетка публикаций и поиск по пользователям.
- **Reels** — вертикальная лента полноэкранных видео.
- **Создание** — новый пост с выбором градиента и подписью.
- **Профиль** — статистика, сетка постов, подписка/отписка, выход.
- **Direct** — список диалогов и чат.
- **Уведомления** — лайки, комментарии, подписки.
- **Stories** — полноэкранный просмотр с прогресс-барами.
- **Просмотр поста** — детальный экран с комментариями.
- **Авторизация** — вход / регистрация, сессия сохраняется через DataStore.

## Стек

- Kotlin 2.2, Jetpack Compose (Material 3), Compose Navigation
- AGP 9.2, Gradle 9.4, compileSdk 37, minSdk 24 (Android 7.0+)
- DataStore Preferences, Coroutines/Flow
- **Room (SQLite)** — таблицы users, posts, stories, comments, messages, notifications (KSP)

## Сборка

```bash
./gradlew assembleDebug
```

APK: `app/build/outputs/apk/debug/app-debug.apk`

## Структура

```
app/src/main/java/com/example/insta/
├── data/            # модели, репозиторий, сид-данные, контейнер DI
└── ui/
    ├── theme/       # триколор + стекло
    ├── components/  # Avatar, StoryRing, стекло
    ├── navigation/  # маршруты, нижний бар
    └── screens/     # auth, home, explore, reels, create, profile,
                     # direct, notifications, story, post
```

## Roadmap (улучшения)

- [x] Room для локального хранения (SQLite)
- [ ] Реальный бэкенд (Ktor/Firebase) и загрузка фото
- [ ] Редактирование профиля, сохранённые, настройки
- [ ] Push-уведомления, live-чат
