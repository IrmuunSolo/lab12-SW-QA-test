# Лаборатори №12 — Загварт суурилсан тест ба мини model checker

- Хичээл: F.CSA313 — Программ хангамжийн чанарын баталгаа ба туршилт
- Оюутан: Л. Ирмүүн
- Оюутны код: B232270021
- Үйлдлийн систем: Ubuntu Linux
- IDE: Visual Studio Code

## Ажлын орчин

`java -version`

```text
openjdk version "21.0.13.1" 2026-11-17
OpenJDK Runtime Environment (build 21.0.13.1+2-1-24.04.1-Ubuntu)
OpenJDK 64-Bit Server VM (build 21.0.13.1+2-1-24.04.1-Ubuntu, mixed mode, sharing)
```

`mvn -version`

```text
Apache Maven 3.8.7
Maven home: /usr/share/maven
Java version: 21.0.13.1, vendor: Ubuntu, runtime: /usr/lib/jvm/java-21-openjdk-amd64
Default locale: en_US, platform encoding: UTF-8
OS name: "linux", version: "7.0.0-44-generic", arch: "amd64", family: "unix"
```

## А хэсэг — Бохь зарагч машины төлөвийн загвар

`IDLE` нь бохьтой, зоосгүй төлөв. `READY` нь зоос хүлээж авсан
төлөв. `SOLD_OUT` нь бохь дууссан төлөв.

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0]
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0]

    IDLE --> READY : insertCoin / зоос хүлээн авна (true)
    IDLE --> IDLE : ejectCoin / үл тоомсорлоно (false)
    IDLE --> IDLE : turnCrank / үл тоомсорлоно (false)
    IDLE --> IDLE : refill(n) [n > 0] / үлдэгдэл нэмнэ (true)

    READY --> READY : insertCoin / илүү зоосыг буцаана (false)
    READY --> IDLE : ejectCoin / зоосыг буцаана (true)
    READY --> IDLE : turnCrank [gumballs > 1] / бохь гаргаж, зоос зарцуулна (true)
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / сүүлийн бохь гаргаж, зоос зарцуулна (true)
    READY --> READY : refill(n) [n > 0] / үлдэгдэл нэмнэ (true)

    SOLD_OUT --> SOLD_OUT : insertCoin / зоосыг шууд буцаана (false)
    SOLD_OUT --> SOLD_OUT : ejectCoin / үл тоомсорлоно (false)
    SOLD_OUT --> SOLD_OUT : turnCrank / үл тоомсорлоно (false)
    SOLD_OUT --> IDLE : refill(n) [n > 0] / үлдэгдэл нэмнэ (true)

    note right of SOLD_OUT
        refill(n) [n <= 0] нь дурын төлөвт false буцааж,
        төлөв болон үлдэгдлийг хэвээр хадгална.
    end note
```

Диаграмд **13 үндсэн шилжилт** (`IDLE`-аас 4, `READY`-аас 5,
`SOLD_OUT`-аас 4) болон **2 эхлэлийн шилжилт** орсон.
`turnCrank`-ийн guard нь үйлдэл хийхийн **өмнөх** бохины үлдэгдлийг
шалгана. `refill(n <= 0)`-ийн дүрэм гурван төлөвт адил үйлчилнэ.

## Туршилтын үр дүн

| Шат | Үр дүн | Лог |
|---|---|---|
| B — FSM шилжилтийн тест | 13 үндсэн шилжилт, 2 эхлэлийн шилжилт, хүчингүй `refill` дүрмийг шалгасан 16 тест давсан. | [mvn-test-B.txt](results/mvn-test-B.txt) |
| C — Starter дээрх checker | 4095 дарааллаас 210-д нь инвариант зөрчигдсөн. | [checker-bug.txt](results/checker-bug.txt) |
| D1 — Regression тест | 1 тест унасан. Хүлээсэн `hasCoin=false`, бодит утга `true`. | [mvn-test-regression-red.txt](results/mvn-test-regression-red.txt) |
| D2 — Засварын дараах checker | 4095 дараалалд 0 зөрчил илэрсэн. | [checker-clean.txt](results/checker-clean.txt) |
| D2 — Эцсийн шалгалт | `mvn clean verify` амжилттай, нийт 18 тест давсан. | [mvn-test-final.txt](results/mvn-test-final.txt) |

Checker нь `insertCoin`, `ejectCoin`, `turnCrank`, `refill(2)` үйлдлээр үүсэх
0–5 урттай бүх дарааллыг эхний үлдэгдэл `0`, `1`, `3` үед шалгасан.
Инвариантууд нь I1 — үлдэгдэл сөрөггүй, I2 — `SOLD_OUT` ⇔ үлдэгдэл `0`,
I3 — `hasCoin` ⇔ төлөв `READY`.

## Дүгнэлт

FSM-д суурилсан тест бүр нэг шилжилтийн буцаах утга, дараагийн төлөв,
бохины үлдэгдэл, гаргасан бохины тоог шалгасан.
Mini model checker дараалал бүрийн эхэнд болон үйлдэл бүрийн дараа гурван
инвариантыг шалгасан.
Хамгийн богино эсрэг жишээ нь 1 бохьтой машинаас эхэлсэн `insertCoin → turnCrank`
бөгөөд машин `SOLD_OUT` төлөвт орсон ч `hasCoin=true` байснаар I3 зөрчигдсөн.
Энэ дарааллыг тусдаа regression тест болгож, starter код дээр алдааг давтан илрүүлсэн.
`turnCrank()` амжилттай ажиллах бүрд зоосны төлөвийг цэвэрлэдэг болгосны дараа
4095 дараалалд зөрчил гараагүй, нийт 18 тест давсан.
Checker-ийн үр дүн сонгосон үйлдэл, эхний үлдэгдэл болон 5 алхмын хязгаарт хамаарна.
TLA+ ашиглавал төлөв, үйлдэл, инвариантуудыг Java хэрэгжүүлэлтээс тусад нь
загварчилж, TLC-ээр тодорхойлсон загварын хүрч болох төлөвүүдийг шалгаж болно.