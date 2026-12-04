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

## B хэсэг — Шилжилтийн тест

[JUnit тестийн файл](src/test/java/mn/edu/must/sqat/GumballMachineTest.java)

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
|---:|---|---|---|---|---|
| 1 | — | `new GumballMachine(n)` | `n > 0` | `IDLE` | `constructorWithPositiveStockStartsInIdle` |
| 2 | — | `new GumballMachine(n)` | `n == 0` | `SOLD_OUT` | `constructorWithZeroStockStartsInSoldOut` |
| 3 | `IDLE` | `insertCoin` | — | `READY` | `idleAcceptsCoinAndMovesToReady` |
| 4 | `IDLE` | `ejectCoin` | — | `IDLE` | `idleRejectsEjectAndStaysIdle` |
| 5 | `IDLE` | `turnCrank` | — | `IDLE` | `idleRejectsCrankAndStaysIdle` |
| 6 | `IDLE` | `refill(n)` | `n > 0` | `IDLE` | `idleRefillAddsStockAndStaysIdle` |
| 7 | `READY` | `insertCoin` | — | `READY` | `readyRejectsExtraCoinAndStaysReady` |
| 8 | `READY` | `ejectCoin` | — | `IDLE` | `readyEjectsCoinAndMovesToIdle` |
| 9 | `READY` | `turnCrank` | `gumballs > 1` | `IDLE` | `readyCrankWithMoreThanOneGumballMovesToIdle` |
| 10 | `READY` | `turnCrank` | `gumballs == 1` | `SOLD_OUT` | `readyCrankWithOneGumballMovesToSoldOut` |
| 11 | `READY` | `refill(n)` | `n > 0` | `READY` | `readyRefillAddsStockAndStaysReady` |
| 12 | `SOLD_OUT` | `insertCoin` | — | `SOLD_OUT` | `soldOutRejectsCoinAndStaysSoldOut` |
| 13 | `SOLD_OUT` | `ejectCoin` | — | `SOLD_OUT` | `soldOutRejectsEjectAndStaysSoldOut` |
| 14 | `SOLD_OUT` | `turnCrank` | — | `SOLD_OUT` | `soldOutRejectsCrankAndStaysSoldOut` |
| 15 | `SOLD_OUT` | `refill(n)` | `n > 0` | `IDLE` | `soldOutRefillRestoresStockAndMovesToIdle` |
| 16 | Дурын | `refill(n)` | `n <= 0` | Эх төлөв | `nonPositiveRefillIsRejectedInEveryState` |

13 үндсэн шилжилт бүгд хамрагдсан (13/13), мөн 2 эхлэлийн шилжилт болон хүчингүй `refill`-ийн дүрмийг шалгасан. Нийт **16 тест давсан** бөгөөд шалгасан тохиолдол бүрд буцаах утга, очих төлөв, үлдэгдэл, гаргасан бохины тоо загвартай таарсан. Сүүлийн бохь гаргах тест `hasCoin()`-ийг шалгаагүй тул `SOLD_OUT` төлөвт зоосны төлөв цэвэрлэгдэхгүй үлдэх алдааг илрүүлээгүй. [B хэсгийн тестийн лог](results/mvn-test-B.txt)

## C хэсэг — Хязгаарлагдмал гүнтэй model checker

[`ExplorerTest`](src/test/java/mn/edu/must/sqat/ExplorerTest.java) нь `insertCoin`, `ejectCoin`, `turnCrank`, `refill(2)` үйлдлээр үүсэх 0–5 урттай бүх дарааллыг уртаар нь өсгөж шалгасан. Дараалал бүрийг эхний үлдэгдэл 0, 1, 3 бүхий шинэ машин дээр ажиллуулсан. Хоосон дарааллыг оролцуулаад `3 × (4⁰ + 4¹ + 4² + 4³ + 4⁴ + 4⁵) = 4095` гүйцэтгэл болсон.

| Инвариант | Нөхцөл |
|---|---|
| I1 | `getGumballs() >= 0` |
| I2 | `getState() == SOLD_OUT` ⇔ `getGumballs() == 0` |
| I3 | `hasCoin() == true` ⇔ `getState() == READY` |

Checker инвариантуудыг эхний төлөвт болон үйлдэл бүрийн дараа шалгасан. Аль нэг алхамд зөрчилтэй дарааллыг нэг удаа тоолж, бүх дарааллыг гүйцэтгэсний дараа тэг зөрчилтэй байх нөхцөлийг JUnit-ээр шалгасан. Starter дээр **4095 дарааллаас 210-д нь зөрчил илэрсэн**. [Checker-ийн унасан лог](results/checker-bug.txt)

Хамгийн богино эсрэг жишээ нь **эхний үлдэгдэл 1, дараалал `insertCoin → turnCrank`, урт 2**. Сүүлийн бохь гарсны дараа үлдэгдэл 0 болж, машин `SOLD_OUT` төлөвт орсон ч `hasCoin=true` хэвээр үлдсэн тул I3 зөрчигдсөн. B хэсэгт энэ шилжилтийн буцаах утга, төлөв, үлдэгдэл, гаргасан бохины тоо бүгд зөв байсан.

## D хэсэг — Regression тест, засвар ба дахин шалгалт

**D1.** `dispensingLastGumballConsumesCoin` тест хамгийн богино эсрэг жишээг давтаж, сүүлийн бохь гарсны дараа `hasCoin()` нь `false` болохыг шалгасан. Засварын өмнөх бүтэн `mvn test` ажиллуулалтаар **18 тестээс 2 нь унасан**. Regression тестэд `expected: <false> but was: <true>` гарсан, checker 210 зөрчилтэй дараалал бүртгэсэн. [D1-ийн бүтэн лог](results/mvn-test-regression-red.txt)

**D2.** `turnCrank()` арга бохь амжилттай гаргасны дараа, үлдэгдлээр төлөв сонгохоос өмнө зоосны төлөвийг цэвэрлэдэг болсон. [Засварын commit](https://github.com/IrmuunSolo/lab12-SW-QA-test/commit/117015d)

```diff
         if (state != State.READY) return false;
+
         gumballs--;
         dispensed++;
+        hasCoin = false;
+
         if (gumballs > 0) {
-            hasCoin = false;
             state = State.IDLE;
```

| Шалгалт | Засварын дараах үр дүн | Лог |
|---|---|---|
| `mvn -B -Dstyle.color=never -Dtest=ExplorerTest test` | 4095 дараалал, 0 зөрчил. Checker тест давсан. | [checker-clean.txt](results/checker-clean.txt) |
| `mvn -B -Dstyle.color=never clean verify` | Regression тестийг оролцуулан 18 тест давсан. Failure, error, skipped бүгд 0. | [mvn-test-final.txt](results/mvn-test-final.txt) |

Гүн 5 хүртэл зөрчилгүй гарсан үр дүн нь дөрвөн сонгосон үйлдэл, гурван эхний үлдэгдэл, гурван инвариантын хүрээнд хүчинтэй. Илүү урт дараалал, өөр параметр эсвэл энд тодорхойлоогүй шинж чанарт алдаа байх боломжтой.

## Дүгнэлт

**Загвараас тест гаргах.** FSM загвараас гаргасан 16 тест бүгд давж, 13 үндсэн шилжилт, 2 эхлэлийн шилжилт, хүчингүй `refill`-ийн дүрмийг шалгасан. Тестүүд шилжилт бүрийн очих төлөв, буцаах утга, бохины үлдэгдэл, гаргасан бохины тоог баталгаажуулсан боловч сүүлийн бохь гарсны дараах `hasCoin` утгыг шалгаагүй.

**Инвариант шалгах.** Mini model checker нь үйлдлийн дараалал бүрийн эхэнд болон алхам бүрийн дараа I1–I3 инвариантыг шалгаж, засварын өмнө 4095 дарааллаас 210-д нь зөрчил илрүүлсэн. Хамгийн богино эсрэг жишээ нь 1 бохьтой машинаас эхэлсэн `insertCoin → turnCrank` дараалал бөгөөд `SOLD_OUT` төлөвт `hasCoin=true` үлдсэнээр I3 зөрчигдсөн. Засварын дараа 4095 дараалалд зөрчил илрээгүй, regression тестийг оролцуулан нийт 18 тест давсан.

**TLA+ ба шалгалтын хүрээ.** TLA+ болон TLC нь энэ лабын инвариант шалгах хэсгийг өргөжүүлж, төлөв ба үйлдлийг тусгайлан загварчлан, төгсгөлөг загварын хүрч болох төлөвүүдэд инвариантуудыг системтэй шалгах боломж олгодог. Энэ лабын 0 зөрчилтэй үр дүн нь сонгосон үйлдлүүд, эхний үлдэгдлүүд болон 5 алхмын хязгаарт хүчинтэй.
