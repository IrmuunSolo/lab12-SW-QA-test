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