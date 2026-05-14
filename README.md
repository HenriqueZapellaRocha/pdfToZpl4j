# pdfToZpl4j

Biblioteca Java para converter PDF em ZPL com duas strategies de configuração:

- `DumbConfigConversionMode` (simples/rápido)
- `LowLeveConfigConversionMode` (controle fino)

## Pré-requisitos

- JDK 17+
- Gradle Wrapper (`./gradlew`)

## Build e testes

```bash
./gradlew classes
./gradlew test
```

## Estrutura da API

Entrada:

- `from(byte[] pdfBytes)`
- `from(Path pdfPath)`
- `from(InputStream inputStream)`

Saída:

- `toZplByPage()` retorna `List<String>` (um ZPL por página)
- `toZpl()` retorna `String` única (join por quebra de linha)

Facade:

- `PdfToZpl.config(...)` (preferido)
- `PdfToZpl.Config(...)` (alias)

---

## Exemplo completo 1: `DumbConfigConversionMode`

```java
import java.nio.file.Path;
import pdftozpl4j.PdfToZpl;
import pdftozpl4j.config.DitheringKind;
import pdftozpl4j.config.ZplDataFormat;
import pdftozpl4j.config.strategies.DumbConfigConversionMode;

Path pdfPath = Path.of("/caminho/arquivo.pdf");

String zpl = PdfToZpl.config(
    DumbConfigConversionMode.create()
        .dpi(203)                          // > 0
        .page(1)                           // 1-based; omita para todas
        .dataFormat(ZplDataFormat.HEX)     // HEX | HEX_COMPRESSED | B64 | Z64
        .dithering(DitheringKind.NONE)     // NONE | FLOYD_STEINBERG | ATKINSON
        .graphicFieldOnly(false)           // true = só ^GFA (sem ^XA/^XZ)
        .printQuantity(3)                  // ^PQ (clamp em 99_999_999)
        .labelTop(10)                      // ^LT (faixa efetiva: -120..120)
        .labelShift(-12)                   // ^LS (faixa efetiva: -9999..9999)
        .from(pdfPath)
).toZpl();
```

Observações do `Dumb`:

- threshold é fixo em `128`
- default de `dithering` é `NONE`

---

## Exemplo completo 2: `LowLeveConfigConversionMode` (controle total)

```java
import java.nio.file.Path;
import java.util.List;
import pdftozpl4j.PdfToZpl;
import pdftozpl4j.config.DitheringKind;
import pdftozpl4j.config.ZplDataFormat;
import pdftozpl4j.config.strategies.LowLeveConfigConversionMode;

Path pdfPath = Path.of("/caminho/arquivo.pdf");

List<String> zplPages = PdfToZpl.config(
    LowLeveConfigConversionMode.create()
        .dpi(300)                               // > 0
        .page(2)                                // 1-based; omita para todas
        .origin(8, 12)                          // ^FOx,y
        .includePrintWidth(true)                // inclui ^PW
        .includeLabelLength(true)               // inclui ^LL
        .graphicFieldOnly(false)                // true = só ^GFA
        .printQuantity(10)                      // ^PQ
        .labelTop(6)                            // ^LT
        .labelShift(-5)                         // ^LS ... ^LS0
        .dithering(DitheringKind.ATKINSON)      // NONE | FLOYD_STEINBERG | ATKINSON
        .globalThreshold(170)                   // 0..255
        .dataFormat(ZplDataFormat.HEX_COMPRESSED)
        .from(pdfPath)
).toZplByPage();

String primeiraSaida = zplPages.get(0);
```

---

## Exemplo completo 3: `from(byte[])` e `from(InputStream)`

```java
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import pdftozpl4j.PdfToZpl;
import pdftozpl4j.config.strategies.LowLeveConfigConversionMode;

Path pdfPath = Path.of("/caminho/arquivo.pdf");

// from(byte[])
byte[] pdfBytes = Files.readAllBytes(pdfPath);
String zpl1 = PdfToZpl.config(
    LowLeveConfigConversionMode.create()
        .dpi(203)
        .globalThreshold(180)
        .from(pdfBytes)
).toZpl();

// from(InputStream)
try (InputStream in = Files.newInputStream(pdfPath)) {
    String zpl2 = PdfToZpl.config(
        LowLeveConfigConversionMode.create()
            .dpi(203)
            .from(in)
    ).toZpl();
}
```

---

## Presets prontos (uso recomendado)

### 1) Documento texto/linhas (menos pontilhado em bordas)

```java
LowLeveConfigConversionMode.create()
    .dpi(203)                         // ou 300 se a impressora for 300 dpi
    .dithering(DitheringKind.NONE)
    .globalThreshold(180)
    .dataFormat(ZplDataFormat.HEX_COMPRESSED);
```

### 2) Logo com tons intermediários

```java
LowLeveConfigConversionMode.create()
    .dpi(203)
    .dithering(DitheringKind.ATKINSON)
    .globalThreshold(160)
    .dataFormat(ZplDataFormat.HEX_COMPRESSED);
```

### 3) Foto/arte com mais nuance

```java
LowLeveConfigConversionMode.create()
    .dpi(300)
    .dithering(DitheringKind.FLOYD_STEINBERG)
    .globalThreshold(140)
    .dataFormat(ZplDataFormat.Z64);
```

---

## Tabela de opções por strategy

### `DumbConfigConversionMode`

| Método | Default | Regra |
|---|---:|---|
| `dpi(int)` | `203` | `> 0` |
| `page(int)` | `0` | `> 0`; `0` = todas as páginas |
| `dataFormat(ZplDataFormat)` | `HEX` | não nulo |
| `dithering(DitheringKind)` | `NONE` | não nulo |
| `graphicFieldOnly(boolean)` | `false` | sem validação |
| `printQuantity(long)` | `0` | `>0` gera `^PQ`; clamp em `99_999_999` |
| `labelTop(int)` | `0` | só aplica se `-120..120` e `!=0` |
| `labelShift(int)` | `0` | só aplica se `-9999..9999` e `!=0` |

### `LowLeveConfigConversionMode`

Todos os itens do `Dumb`, mais:

| Método | Default | Regra |
|---|---:|---|
| `origin(int x, int y)` | `(0,0)` | sem validação |
| `includePrintWidth(boolean)` | `true` | controla `^PW` |
| `includeLabelLength(boolean)` | `true` | controla `^LL` |
| `globalThreshold(int)` | `128` | `0..255` |

---

## Comportamentos importantes

- `page(n)` é 1-based.
- Se pedir `page(n)` acima do total do PDF, lança exceção.
- `graphicFieldOnly(true)` retorna apenas `^GFA,...` (sem `^XA`, `^FO`, `^FS`, `^XZ`).
- Se `labelShift` for aplicado, o formatter encerra com `^LS0` para reset.

---

## Execução via `Main`

```bash
./gradlew run --args="/caminho/arquivo.pdf"
./gradlew run --args="/caminho/arquivo.pdf 1"
```

Formato:

```text
java pdftozpl4j.Main <caminho-do-pdf> [pagina]
```

Saída: arquivos `-dumb.zpl` e `-lowlevel.zpl` ao lado do PDF.
