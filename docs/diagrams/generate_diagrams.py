"""Generate PNG diagrams for Elysium diploma (Use Case, ERD, DFD)."""
from pathlib import Path

try:
    from PIL import Image, ImageDraw, ImageFont
except ImportError:
    raise SystemExit("Install Pillow: pip install pillow")

OUT = Path(__file__).parent
W, H = 1400, 1000
BG = (255, 255, 255)
BLACK = (20, 20, 20)
GRAY = (80, 80, 80)
BLUE = (30, 90, 160)
LIGHT = (235, 245, 255)
STORE = (255, 248, 220)


def font(size: int, bold: bool = False):
    names = [
        "C:/Windows/Fonts/arial.ttf",
        "C:/Windows/Fonts/segoeui.ttf",
        "arial.ttf",
    ]
    for name in names:
        try:
            return ImageFont.truetype(name, size)
        except OSError:
            continue
    return ImageFont.load_default()


def center_text(draw, xy, text, fnt, fill=BLACK):
    x, y = xy
    bbox = draw.textbbox((0, 0), text, font=fnt)
    tw, th = bbox[2] - bbox[0], bbox[3] - bbox[1]
    draw.text((x - tw // 2, y - th // 2), text, font=fnt, fill=fill)


def wrap_text(draw, text, fnt, max_w):
    words = text.split()
    lines, cur = [], []
    for w in words:
        test = " ".join(cur + [w])
        if draw.textlength(test, font=fnt) <= max_w:
            cur.append(w)
        else:
            if cur:
                lines.append(" ".join(cur))
            cur = [w]
    if cur:
        lines.append(" ".join(cur))
    return lines or [text]


def draw_arrow(draw, x1, y1, x2, y2, fill=GRAY, width=2):
    draw.line((x1, y1, x2, y2), fill=fill, width=width)
    import math

    ang = math.atan2(y2 - y1, x2 - x1)
    size = 10
    a1, a2 = ang + math.pi * 0.85, ang - math.pi * 0.85
    draw.polygon(
        [
            (x2, y2),
            (x2 + size * math.cos(a1), y2 + size * math.sin(a1)),
            (x2 + size * math.cos(a2), y2 + size * math.sin(a2)),
        ],
        fill=fill,
    )


def draw_use_case():
    img = Image.new("RGB", (W, H), BG)
    d = ImageDraw.Draw(img)
    f_title = font(28, True)
    f_norm = font(18)
    f_small = font(14)

    center_text(d, (W // 2, 40), "Диаграмма вариантов использования — Elysium", f_title)

    # Actor
    ax, ay = 120, 420
    d.ellipse((ax - 25, ay - 90, ax + 25, ay - 40), outline=BLACK, width=2)
    d.line((ax, ay - 40, ax, ay + 40), fill=BLACK, width=2)
    d.line((ax - 50, ay - 10, ax + 50, ay - 10), fill=BLACK, width=2)
    d.line((ax, ay + 40, ax - 40, ay + 110), fill=BLACK, width=2)
    d.line((ax, ay + 40, ax + 40, ay + 110), fill=BLACK, width=2)
    center_text(d, (ax, ay + 150), "Покупатель", f_norm)

    # System boundary
    sx, sy, sw, sh = 280, 100, 1060, 820
    d.rounded_rectangle((sx, sy, sx + sw, sy + sh), radius=12, outline=BLUE, width=3)
    center_text(d, (sx + sw // 2, sy + 28), "Мобильное приложение Elysium", f_norm, BLUE)

    cases = [
        (420, 160, "Выбрать регистрацию\nили вход"),
        (620, 160, "Зарегистрироваться"),
        (820, 160, "Войти в систему"),
        (1020, 160, "Восстановить пароль\n(заглушка)"),
        (520, 300, "Заполнить профиль\n(первый вход)"),
        (760, 300, "Редактировать профиль"),
        (1000, 300, "Просмотреть каталог"),
        (420, 440, "Просмотреть товары\nкатегории"),
        (620, 440, "Добавить товар\nв корзину"),
        (820, 440, "Управлять корзиной"),
        (1020, 440, "Оформить заказ"),
        (520, 580, "Указать адрес\nдоставки"),
        (760, 580, "Подтвердить оплату"),
        (1000, 580, "Просмотреть успех\nпокупки"),
        (620, 720, "Переключить разделы\n(Главная / Каталог / Профиль)"),
    ]

    for cx, cy, label in cases:
        lines = label.split("\n")
        ew = max(d.textlength(ln, font=f_small) for ln in lines) + 36
        eh = len(lines) * 22 + 24
        d.ellipse((cx - ew // 2, cy - eh // 2, cx + ew // 2, cy + eh // 2), outline=BLACK, width=2)
        for i, ln in enumerate(lines):
            center_text(d, (cx, cy - eh // 2 + 20 + i * 22), ln, f_small)
        draw_arrow(d, ax + 50, ay, cx - ew // 2, cy, width=1)

    # API box
    api_x, api_y = 1180, 780
    d.rounded_rectangle((api_x - 120, api_y - 50, api_x + 120, api_y + 50), radius=8, outline=GRAY, width=2, fill=LIGHT)
    center_text(d, (api_x, api_y - 15), "REST API", f_norm, BLUE)
    center_text(d, (api_x, api_y + 15), "Spring Boot", f_small, GRAY)
    draw_arrow(d, 900, 200, api_x - 120, api_y - 20, width=2)
    draw_arrow(d, 900, 320, api_x - 120, api_y, width=2)
    d.text((950, 175), "POST /api/users", font=f_small, fill=GRAY)
    d.text((950, 295), "login, GET, PUT", font=f_small, fill=GRAY)

    # include note
    d.text((300, 920), "«include»: Вход → проверка профиля на сервере; Оформление → корзина не пуста", font=f_small, fill=GRAY)
    d.text((300, 945), "Корзина и заказы — только на клиенте (без записи в PostgreSQL)", font=f_small, fill=GRAY)

    img.save(OUT / "UseCase_Elysium.png", "PNG")


def draw_erd():
    img = Image.new("RGB", (W, 900), BG)
    d = ImageDraw.Draw(img)
    f_title = font(28, True)
    f_norm = font(18)
    f_small = font(14)
    f_attr = font(16)

    center_text(d, (W // 2, 40), "ERD — логическая модель данных (PostgreSQL)", f_title)
    center_text(d, (W // 2, 75), 'Схема "Elysium", таблица users', f_small, GRAY)

    # Main entity
    ex, ey, ew, eh = 480, 180, 440, 380
    d.rectangle((ex, ey, ex + ew, ey + eh), outline=BLUE, width=3)
    d.rectangle((ex, ey, ex + ew, ey + 50), fill=BLUE)
    center_text(d, (ex + ew // 2, ey + 25), "USERS", font(20, True), (255, 255, 255))

    attrs = [
        ("PK", "id", "INTEGER, AUTO_INCREMENT"),
        ("", "email", "VARCHAR, UNIQUE"),
        ("", "password_hash", "VARCHAR (BCrypt)"),
        ("", "name", "VARCHAR"),
        ("", "surname", "VARCHAR, NULL"),
        ("", "phone", "VARCHAR, NULL"),
        ("", "birth_date", "VARCHAR, NULL"),
    ]
    y = ey + 70
    for key, name, typ in attrs:
        d.text((ex + 20, y), key, font=f_small, fill=BLUE if key == "PK" else GRAY)
        d.text((ex + 60, y), name, font=f_attr)
        d.text((ex + 220, y), typ, font=f_small, fill=GRAY)
        d.line((ex + 15, y + 28, ex + ew - 15, y + 28), fill=(220, 220, 220))
        y += 42

    # Client-only (dashed)
    cx, cy, cw, ch = 80, 520, 320, 200
    for x1, y1, x2, y2 in [(cx, cy, cx + cw, cy), (cx, cy + ch, cx + cw, cy + ch)]:
        for i in range(0, int(x2 - x1), 12):
            d.line((x1 + i, y1, min(x1 + i + 6, x2), y2), fill=GRAY, width=2)
    for y1, y2 in [(cy, cy + ch)]:
        for i in range(0, ch, 12):
            d.line((cx, cy + i, cx, min(cy + i + 6, cy + ch)), fill=GRAY, width=2)
            d.line((cx + cw, cy + i, cx + cw, min(cy + i + 6, cy + ch)), fill=GRAY, width=2)

    center_text(d, (cx + cw // 2, cy + 25), "Только клиент (не в БД)", f_norm, GRAY)

    client_entities = [
        (cx + 20, cy + 60, "D_local: Сессия (SharedPreferences)", "user_id, email, profile_completed"),
        (cx + 20, cy + 115, "D_local: Корзина (CartRepository)", "name, price, quantity"),
        (cx + 20, cy + 170, "Справочник товаров", "захардкожено в Activity"),
    ]
    for x, y, title, sub in client_entities:
        d.text((x, y), title, font=f_small, fill=BLACK)
        d.text((x, y + 18), sub, font=font(12), fill=GRAY)

    # Legend
    lx, ly = 980, 520
    d.rectangle((lx, ly, lx + 360, ly + 200), outline=(200, 200, 200))
    center_text(d, (lx + 180, ly + 25), "Условные обозначения", f_norm)
    d.rectangle((lx + 20, ly + 55, lx + 70, ly + 95), outline=BLUE, width=2)
    d.text((lx + 85, ly + 68), "Таблица в PostgreSQL", font=f_small)
    d.line((lx + 20, ly + 120, lx + 70, ly + 120), fill=GRAY, width=2)
    d.text((lx + 85, ly + 112), "Локальные данные (пунктир)", font=f_small)
    d.text((lx + 20, ly + 155), "Связей FK между таблицами нет", font=f_small, fill=GRAY)
    d.text((lx + 20, ly + 178), "(одна сущность в БД)", font=f_small, fill=GRAY)

    img.save(OUT / "ERD_Elysium.png", "PNG")


def draw_dfd():
    img = Image.new("RGB", (W, H), BG)
    d = ImageDraw.Draw(img)
    f_title = font(28, True)
    f_norm = font(17)
    f_small = font(13)

    center_text(d, (W // 2, 35), "DFD уровень 1 — ИС «Elysium»", f_title)

    def process(cx, cy, num, name):
        r = 70
        d.ellipse((cx - r, cy - r, cx + r, cy + r), outline=BLUE, width=3, fill=LIGHT)
        center_text(d, (cx, cy - 18), num, font(16, True), BLUE)
        lines = wrap_text(d, name, f_small, 120)
        for i, ln in enumerate(lines):
            center_text(d, (cx, cy + 8 + i * 16), ln, f_small)

    def store(sx, sy, label):
        d.line((sx, sy, sx + 180, sy), fill=BLACK, width=2)
        d.line((sx, sy + 50, sx + 180, sy + 50), fill=BLACK, width=2)
        d.line((sx, sy, sx, sy + 50), fill=BLACK, width=3)
        center_text(d, (sx + 100, sy + 25), label, f_small)

    def entity(x, y, w, h, label):
        d.rectangle((x, y, x + w, y + h), outline=BLACK, width=2)
        center_text(d, (x + w // 2, y + h // 2), label, f_norm)

    # E1
    entity(40, 380, 140, 70, "E1\nПокупатель")

    process(320, 200, "1.0", "Регистрация и аутентификация")
    process(560, 200, "2.0", "Управление профилем")
    process(800, 200, "3.0", "Просмотр каталога")
    process(560, 480, "4.0", "Управление корзиной")
    process(800, 480, "5.0", "Оформление заказа")

    store(250, 60, "D1 Пользователи\n(PostgreSQL)")
    store(480, 620, "D2 Корзина\n(память)")
    store(250, 620, "D3 Сессия\n(SharedPreferences)")

    # flows from E1
    draw_arrow(d, 180, 400, 250, 220)
    d.text((185, 300), "email, пароль", font=f_small, fill=GRAY)
    draw_arrow(d, 180, 420, 490, 220)
    d.text((200, 350), "данные профиля", font=f_small, fill=GRAY)
    draw_arrow(d, 180, 440, 730, 220)
    d.text((350, 400), "выбор категории", font=f_small, fill=GRAY)
    draw_arrow(d, 520, 520, 180, 460)
    d.text((300, 540), "корзина, адрес", font=f_small, fill=GRAY)

    draw_arrow(d, 390, 160, 330, 100)
    draw_arrow(d, 330, 100, 390, 160)
    draw_arrow(d, 390, 240, 330, 650)
    draw_arrow(d, 630, 240, 330, 650)
    draw_arrow(d, 870, 270, 630, 500)
    draw_arrow(d, 630, 500, 870, 450)
    draw_arrow(d, 870, 520, 1020, 520)
    draw_arrow(d, 870, 550, 560, 650)

    d.text((350, 130), "INSERT/SELECT login", font=font(12), fill=GRAY)
    d.text((400, 600), "user_id", font=font(12), fill=GRAY)
    d.text((700, 380), "позиция товара", font=font(12), fill=GRAY)
    d.text((750, 500), "сумма заказа", font=font(12), fill=GRAY)
    d.text((900, 600), "очистка корзины", font=font(12), fill=GRAY)

    d.text((40, 900), "Заказ и адрес доставки не сохраняются в D1. Восстановление пароля — без обращения к БД.", font=f_small, fill=GRAY)

    img.save(OUT / "DFD_Elysium.png", "PNG")


if __name__ == "__main__":
    draw_use_case()
    draw_erd()
    draw_dfd()
    print("Saved to", OUT)
