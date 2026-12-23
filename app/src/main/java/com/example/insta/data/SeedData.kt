package com.example.insta.data

import com.example.insta.data.model.Comment
import com.example.insta.data.model.Message
import com.example.insta.data.model.NotificationItem
import com.example.insta.data.model.NotificationType
import com.example.insta.data.model.Post
import com.example.insta.data.model.PostType
import com.example.insta.data.model.Story
import com.example.insta.data.model.User

private const val HOUR = 1000L * 60 * 60
private fun ago(hours: Long) = System.currentTimeMillis() - HOUR * hours

object SeedData {

    val users: List<User> = listOf(
        User(
            id = "u_self", username = "you", displayName = "Ты",
            bio = "Мой клон Instagram • Триколор 🇷🇺", gradientIndex = 0,
            isVerified = true, isSelf = true,
            followersCount = 1254, followingCount = 482, postsCount = 6,
        ),
        User(
            id = "u1", username = "moscow_life", displayName = "Москва",
            bio = "Город, который не спит 🏙", gradientIndex = 1,
            isVerified = true, isFollowing = true,
            followersCount = 84300, followingCount = 512, postsCount = 2,
        ),
        User(
            id = "u2", username = "nevsky_photo", displayName = "Невский Фотограф",
            bio = "Питер в объективе 📷", gradientIndex = 2,
            isVerified = false, isFollowing = true,
            followersCount = 12700, followingCount = 890, postsCount = 2,
        ),
        User(
            id = "u3", username = "taiga_travel", displayName = "Тайга Трэвел",
            bio = "Дикая природа России 🌲", gradientIndex = 3,
            isFollowing = true, followersCount = 45100, followingCount = 130, postsCount = 1,
        ),
        User(
            id = "u4", username = "kremlin_food", displayName = "Кремлёвская Кухня",
            bio = "Рецепты со всей страны 🥘", gradientIndex = 4,
            followersCount = 19800, followingCount = 760, postsCount = 1,
        ),
        User(
            id = "u5", username = "spb_art", displayName = "Питерский Арт",
            bio = "Стрит-арт и галереи 🎨", gradientIndex = 5,
            isVerified = true, followersCount = 90200, followingCount = 240, postsCount = 1,
        ),
        User(
            id = "u6", username = "ural_rocks", displayName = "Уральские Скалы",
            bio = "Горы и походы ⛰", gradientIndex = 6,
            followersCount = 7600, followingCount = 390, postsCount = 1,
        ),
        User(
            id = "u7", username = "sochi_sun", displayName = "Сочи Солнце",
            bio = "Море, пальмы, закаты 🌅", gradientIndex = 7,
            isFollowing = true, followersCount = 33100, followingCount = 610, postsCount = 1,
        ),
        User(
            id = "u8", username = "volgograd_fit", displayName = "Волгоград Фит",
            bio = "Спорт и дисциплина 💪", gradientIndex = 8,
            followersCount = 15400, followingCount = 290, postsCount = 1,
        ),
        User(
            id = "u9", username = "siberia_wild", displayName = "Сибирь",
            bio = "Бескрайние просторы ❄", gradientIndex = 9,
            isFollowing = true, followersCount = 60800, followingCount = 95, postsCount = 0,
        ),
        User(
            id = "u10", username = "kazan_style", displayName = "Казань Стайл",
            bio = "Мода и стиль ✨", gradientIndex = 10,
            followersCount = 26800, followingCount = 720, postsCount = 0,
        ),
        User(
            id = "u11", username = "russian_tech", displayName = "Русский Тех",
            bio = "Технологии и гаджеты 🚀", gradientIndex = 11,
            isVerified = true, followersCount = 152000, followingCount = 180, postsCount = 0,
        ),
    )

    val posts: List<Post> = listOf(
        Post(
            id = "p1", userId = "u_self", type = PostType.POST, gradientIndex = 0,
            caption = "Мой первый пост в новом клоне! Триколор в сердце 🇷🇺 #триколор #instagram",
            location = "Москва", likeCount = 128, commentCount = 2, createdAt = ago(2),
        ),
        Post(
            id = "p2", userId = "u_self", type = PostType.POST, gradientIndex = 1,
            caption = "Вечерний город. Красота в деталях ✨", location = "Москва-Сити",
            likeCount = 96, commentCount = 1, createdAt = ago(5),
        ),
        Post(
            id = "p3", userId = "u_self", type = PostType.POST, gradientIndex = 2,
            caption = "Снег, кофе и немного магии ❄️☕", likeCount = 201, commentCount = 1, createdAt = ago(9),
        ),
        Post(
            id = "p4", userId = "u_self", type = PostType.REEL, gradientIndex = 3,
            caption = "Минутка релакса под шум дождя 🌧 #reels", likeCount = 340, commentCount = 0, createdAt = ago(13),
        ),
        Post(
            id = "p5", userId = "u_self", type = PostType.POST, gradientIndex = 4,
            caption = "Новый день — новые идеи. Поехали! 🚀", likeCount = 155, commentCount = 0, createdAt = ago(20),
        ),
        Post(
            id = "p6", userId = "u_self", type = PostType.POST, gradientIndex = 5,
            caption = "Настроение — лето ☀️", location = "Сочи", likeCount = 87, commentCount = 0, createdAt = ago(30),
        ),
        Post(
            id = "p7", userId = "u1", type = PostType.POST, gradientIndex = 1,
            caption = "Красная площадь на рассвете 🌅 #москва", location = "Москва",
            likeCount = 12400, commentCount = 2, createdAt = ago(3),
        ),
        Post(
            id = "p8", userId = "u1", type = PostType.REEL, gradientIndex = 7,
            caption = "Ночная Москва за 30 секунд 🏙 #reels", likeCount = 8900, commentCount = 1, createdAt = ago(16),
        ),
        Post(
            id = "p9", userId = "u2", type = PostType.POST, gradientIndex = 2,
            caption = "Дворы Петербурга — отдельная вселенная 📷", location = "Санкт-Петербург",
            likeCount = 4300, commentCount = 1, createdAt = ago(4),
        ),
        Post(
            id = "p10", userId = "u2", type = PostType.POST, gradientIndex = 5,
            caption = "Разводные мосты. Магия белых ночей ✨", location = "Санкт-Петербург",
            likeCount = 5100, commentCount = 1, createdAt = ago(22),
        ),
        Post(
            id = "p11", userId = "u3", type = PostType.POST, gradientIndex = 3,
            caption = "Байкал. Тишина, которую слышно 🌲", location = "Байкал",
            likeCount = 7600, commentCount = 1, createdAt = ago(6),
        ),
        Post(
            id = "p12", userId = "u4", type = PostType.POST, gradientIndex = 4,
            caption = "Борщ по семейному рецепту 🥘 #еда", likeCount = 2800, commentCount = 1, createdAt = ago(8),
        ),
        Post(
            id = "p13", userId = "u5", type = PostType.POST, gradientIndex = 6,
            caption = "Новый мурал на Лиговском 🎨", location = "Санкт-Петербург",
            likeCount = 6700, commentCount = 1, createdAt = ago(11),
        ),
        Post(
            id = "p14", userId = "u6", type = PostType.REEL, gradientIndex = 6,
            caption = "Восхождение на Маньпупунёр ⛰ #reels", likeCount = 3900, commentCount = 0, createdAt = ago(14),
        ),
        Post(
            id = "p15", userId = "u7", type = PostType.POST, gradientIndex = 7,
            caption = "Закат на набережной 🌅", location = "Сочи", likeCount = 2100, commentCount = 1, createdAt = ago(18),
        ),
        Post(
            id = "p16", userId = "u8", type = PostType.REEL, gradientIndex = 8,
            caption = "Утренняя тренировка за 60 секунд 💪 #спорт", likeCount = 1500, commentCount = 0, createdAt = ago(24),
        ),
    )

    val stories: List<Story> = listOf(
        Story(id = "s1", userId = "u1", gradientIndex = 1, caption = "Рассвет", createdAt = ago(1)),
        Story(id = "s2", userId = "u2", gradientIndex = 2, caption = "Питер", createdAt = ago(1)),
        Story(id = "s3", userId = "u3", gradientIndex = 3, caption = "Тайга", createdAt = ago(2)),
        Story(id = "s4", userId = "u4", gradientIndex = 4, caption = "Обед", createdAt = ago(2)),
        Story(id = "s5", userId = "u5", gradientIndex = 5, caption = "Арт", createdAt = ago(3)),
        Story(id = "s6", userId = "u7", gradientIndex = 7, caption = "Море", createdAt = ago(3)),
        Story(id = "s7", userId = "u9", gradientIndex = 9, caption = "Сибирь", createdAt = ago(4)),
        Story(id = "s8", userId = "u11", gradientIndex = 11, caption = "Тех", createdAt = ago(4)),
        Story(id = "s9", userId = "u6", gradientIndex = 6, caption = "Горы", createdAt = ago(5)),
        Story(id = "s10", userId = "u10", gradientIndex = 10, caption = "Стиль", createdAt = ago(5)),
    )

    val comments: List<Comment> = listOf(
        Comment(id = "c1", postId = "p1", userId = "u1", text = "Красиво! 🔥", likeCount = 12, createdAt = ago(1)),
        Comment(id = "c2", postId = "p1", userId = "u4", text = "Поддерживаю! 🇷🇺", likeCount = 5, createdAt = ago(1)),
        Comment(id = "c3", postId = "p2", userId = "u2", text = "Атмосфера огонь ✨", likeCount = 8, createdAt = ago(4)),
        Comment(id = "c4", postId = "p3", userId = "u3", text = "Зимняя сказка ❄️", likeCount = 3, createdAt = ago(8)),
        Comment(id = "c5", postId = "p7", userId = "u5", text = "Москва прекрасна!", likeCount = 40, createdAt = ago(2)),
        Comment(id = "c6", postId = "p7", userId = "u8", text = "Вау, какой кадр 😍", likeCount = 18, createdAt = ago(2)),
        Comment(id = "c7", postId = "p8", userId = "u9", text = "Лучший город 🏙", likeCount = 25, createdAt = ago(12)),
        Comment(id = "c8", postId = "p9", userId = "u1", text = "Питер всегда в сердце", likeCount = 9, createdAt = ago(3)),
        Comment(id = "c9", postId = "p10", userId = "u5", text = "Белые ночи — это чудо", likeCount = 14, createdAt = ago(20)),
        Comment(id = "c10", postId = "p11", userId = "u6", text = "Байкал — сила!", likeCount = 30, createdAt = ago(5)),
        Comment(id = "c11", postId = "p12", userId = "u7", text = "Срочно хочу борщ 😋", likeCount = 11, createdAt = ago(7)),
        Comment(id = "c12", postId = "p13", userId = "u2", text = "Искусство на высоте 🎨", likeCount = 6, createdAt = ago(10)),
        Comment(id = "c13", postId = "p15", userId = "u10", text = "Сочи — это любовь 🌊", likeCount = 4, createdAt = ago(16)),
        Comment(id = "c14", postId = "p1", userId = "u7", text = "Жду продолжения!", likeCount = 2, createdAt = ago(0)),
    )

    val messages: List<Message> = listOf(
        Message(id = "m1", threadUserId = "u1", fromMe = false, text = "Привет! Как дела?", createdAt = ago(3)),
        Message(id = "m2", threadUserId = "u1", fromMe = true, text = "Привет! Всё отлично 😊", createdAt = ago(2)),
        Message(id = "m3", threadUserId = "u1", fromMe = false, text = "Видел твой новый пост — огонь 🔥", createdAt = ago(2)),
        Message(id = "m4", threadUserId = "u2", fromMe = true, text = "Скинь тот кадр с набережной", createdAt = ago(5)),
        Message(id = "m5", threadUserId = "u2", fromMe = false, text = "Конечно, сейчас скину 📷", createdAt = ago(4)),
        Message(id = "m6", threadUserId = "u2", fromMe = false, text = "Вот он", createdAt = ago(4)),
        Message(id = "m7", threadUserId = "u3", fromMe = false, text = "Собираемся в поход, ты с нами?", createdAt = ago(10)),
        Message(id = "m8", threadUserId = "u3", fromMe = true, text = "Да, я в деле! ⛰", createdAt = ago(9)),
        Message(id = "m9", threadUserId = "u3", fromMe = true, text = "Во сколько выезжаем?", createdAt = ago(9)),
        Message(id = "m10", threadUserId = "u3", fromMe = false, text = "В субботу в 7 утра", createdAt = ago(8)),
    )

    val notifications: List<NotificationItem> = listOf(
        NotificationItem(id = "n1", type = NotificationType.LIKE, actorUserId = "u1", postId = "p1", text = "понравилось ваше фото.", createdAt = ago(1)),
        NotificationItem(id = "n2", type = NotificationType.COMMENT, actorUserId = "u7", postId = "p1", text = "оставил(а) комментарий: «Жду продолжения!»", createdAt = ago(0)),
        NotificationItem(id = "n3", type = NotificationType.FOLLOW, actorUserId = "u11", text = "подписался(лась) на вас.", createdAt = ago(2)),
        NotificationItem(id = "n4", type = NotificationType.LIKE, actorUserId = "u3", postId = "p3", text = "понравилось ваше фото.", createdAt = ago(6)),
        NotificationItem(id = "n5", type = NotificationType.COMMENT, actorUserId = "u2", postId = "p2", text = "оставил(а) комментарий: «Атмосфера огонь ✨»", createdAt = ago(7)),
        NotificationItem(id = "n6", type = NotificationType.FOLLOW, actorUserId = "u9", text = "подписался(лась) на вас.", createdAt = ago(9)),
        NotificationItem(id = "n7", type = NotificationType.LIKE, actorUserId = "u5", postId = "p4", text = "понравилось ваше видео.", createdAt = ago(12)),
        NotificationItem(id = "n8", type = NotificationType.COMMENT, actorUserId = "u1", postId = "p5", text = "оставил(а) комментарий: «Красота!»", createdAt = ago(15)),
    )
}
