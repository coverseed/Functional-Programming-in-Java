# 第 9 章：使用 lambda 表达式组合函数

> 原书章节：Chapter 9 - Composing Functions with Lambda Expressions  
> 译者注：本章译文由 Claude Code 辅助生成，已校对专业术语。

---

## 本章概览

本章讨论如何使用 lambda 表达式进行函数组合（function composition）。Java 同时拥有面向对象方法和函数式风格这两种强大工具，它们并不互斥，反而可以互相配合。传统面向对象代码常常通过修改对象状态来推进计算，而函数式风格更倾向于让轻量对象依次通过一组内聚函数，并在每一步转换成新的对象。

本章先说明对象转换与函数组合的思路，然后用股票价格示例展示如何把多个操作组织成流式处理链。随后介绍 MapReduce 模式：对集合中每个元素执行独立计算，再把结果归约为最终答案。最后，本章展示在保持不可变性、避免副作用的前提下，如何几乎不改业务逻辑就把顺序流切换为并行流，从而利用多核处理器提升执行速度。

---

## 使用 lambda 表达式组合函数（对应原书：Composing Functions with Lambda Expressions）

在 Java 中，我们有两个强大的工具：面向对象方法和函数式风格。它们并不是互斥的；相反，它们可以为了更好的结果协同工作。

在面向对象编程中，我们经常修改状态。如果把面向对象与函数式风格结合起来，就可以改为让轻量对象通过一系列内聚函数完成转换。这可以帮助我们创建更容易扩展的代码：如果想得到不同结果，只需要改变函数的组合方式。除了对象之外，函数本身也可以成为我们编程时使用的组件。

本章将研究函数组合。然后，我们会用它创建一个实用示例，展示常见的 MapReduce 模式：分散执行独立计算，再收集结果得到最终答案。最后一步，借助无处不在的 JDK 库，我们会几乎不费力地把这些计算并行化。

---

## 使用函数组合（对应原书：Using Function Composition）

面向对象范式帮助我们实现抽象、封装和多态；而继承则是这个范式中最薄弱的一环。使用函数式风格编程时，我们会组合高阶函数，并尽可能推崇不可变性和函数。我们可以利用已有的面向对象经验，同时在 Java 中混合使用优雅的函数式风格。

先通过对象转换获得一些直观感受。假设我们需要零钱，于是请朋友把一张 10 美元纸币换开。我们并不希望朋友把纸币撕碎再把碎片还给我们。相反，我们希望这张纸币消失在朋友口袋里，然后出现几张小面额纸币。混合面向对象和函数式风格也类似：我们把轻量对象交给函数，并期待得到其他对象。

在这种组合方法中，为了完成任务，我们会串联一系列合适的函数。当对象通过这组函数时，它们会转换成新的对象，最终产生期望结果。纯面向对象风格与混合的面向对象—函数式风格之间的差异可以这样理解：在纯面向对象风格中，至少在 Java 的常见用法里，对象状态会随时间发生变化；而在组合方法中，我们看到的是轻量对象转换为其他对象，而不是同一个对象的状态不断转移。

下面通过一个示例进一步理解这一点。我们从一组股票代码开始，创建一个排序后的列表，其中每一项对应的股票价格都超过 100 美元。按照习惯做法，我们会使用外部迭代器遍历列表，并更新一个可变集合。这里我们不这样做，而是转换对象。我们会把股票代码列表过滤为价格超过 100 美元的代码列表，然后排序，最后输出结果。

我们需要一个示例股票代码列表，先从这里开始。

`applying/fpij/Tickers.java`

```java
public class Tickers {
  public static final List<String> symbols = Arrays.asList(
    "AMD", "HPQ", "IBM", "TXN", "VMW", "XRX", "AAPL", "ADBE",
    "AMZN", "CRAY", "CSCO", "SNE", "GOOG", "INTC", "INTU",
    "MSFT", "ORCL", "TIBX", "VRSN", "RIVN");
}
```

这个示例列表中有大约 20 个股票代码。我们需要确定每只股票的价格。在前文“与 Web 服务集成”中，我们已经见过从 Web 服务获取最新价格的代码。使用硬编码的 `api_token` 时，那个服务只适用于少数几个股票代码。如果想用该服务获取任意股票代码的价格，就必须获取自己的 token。为了避免这些额外工作，本章会创建一个函数，为股票代码返回一些模拟价格。代码如下：

`applying/fpij/FinanceData.java`

```java
public class FinanceData {
  public static BigDecimal getPrice(final String ticker) {
    Map<String, String> fakePrices = new HashMap<>() {
      {
        put("AMD", "81"); put("HPQ", "33"); put("IBM", "135");
        put("TXN", "150"); put("VMW", "116"); put("XRX", "15");
        put("AAPL", "131"); put("ADBE", "360"); put("AMZN", "106");
        put("CRAY", "130"); put("CSCO", "43"); put("SNE", "72");
        put("GOOG", "2157"); put("INTC", "36"); put("INTU", "369");
        put("MSFT", "247"); put("ORCL", "67"); put("TIBX", "24");
        put("VRSN", "157"); put("RIVN", "26");
      }
    };

    try { Thread.sleep(200); } catch(Exception ex) {} // 模拟调用延迟

    return new BigDecimal(fakePrices.get(ticker));
  }
}
```

`getPrice` 方法为给定股票代码返回一个模拟价格。由于我们只寻找价格超过 100 美元的股票，可以使用 `Stream` 的 `filter` 方法缩小列表。一旦得到较短的列表，就可以使用 `Stream` 的 `sorted` 方法轻松排序。最后，可以拼接这些股票代码并打印。这些都是前文已经见过的操作，在这里组合起来帮助我们完成任务。来看代码。

`applying/fpij/Stocks100.java`

```java
final BigDecimal HUNDRED = new BigDecimal("100");

System.out.println("Stocks priced over $100 are:");

System.out.println(
  Tickers.symbols
         .stream()
         .filter(
           symbol -> FinanceData.getPrice(symbol).compareTo(HUNDRED) > 0)
         .sorted()
         .collect(joining(", ")));
```

这一系列操作在链中自然流动。操作是可组合的：股票代码流被过滤、排序并拼接。随着我们穿过这些组合函数，原始股票代码列表保持不变；我们先从中创建一个过滤后的股票代码流，再创建一个排序后的股票代码流，最后把这个流中的代码连接起来用于打印。如果我们不想排序，而是想挑选某个特定代码，例如第一个代码，只需要稍微修改这条链；大部分函数都可以复用。下面访问一下这个模拟股票市场，看看列表中哪些股票价格超过 100 美元。

```text
Stocks priced over $100 are:
AAPL, ADBE, AMZN, CRAY, GOOG, IBM, INTU, MSFT, TXN, VMW, VRSN
```

把函数组合成操作链的能力非常强大，也有几个好处。它让代码更容易理解。缺少可变性会降低出错概率，并让代码更容易并行化。我们可以改变链中的少数几个环节，也可以轻松改变处理过程中的行为。接下来的示例会让这些好处变得更具体。

---

## 使用 MapReduce（对应原书：Using MapReduce）

在 MapReduce 模式中，我们表达两组操作：一组操作作用于集合中的每个元素，另一组操作把这些结果组合起来，得到最终结果。由于这个模式简单，并且能够发挥多核处理器的能力，它正受到越来越多关注。

JVM 已经准备好利用多核处理器。为了充分受益于 JVM 和多核处理器的真正能力，我们必须改变编码方式。本节会通过示例探索 MapReduce 模式，下一节则会在该示例基础上把它并行化。

继续使用前面的示例。给定一个股票代码列表，我们要挑选价格低于 500 美元的股票中价格最高的一只。先用命令式风格实现这个示例，然后快速演进到函数式风格。这样可以帮助我们看到两种风格的差异，并理解如何在更接近真实世界的场景中，从熟悉的风格迁移到函数式风格。

### 准备计算（对应原书：Preparing the Computations）

首先，我们需要一些工具函数来获取价格、比较价格，等等。先处理这些准备工作。

为了更方便地处理股票名称和价格，我们创建一个包含不可变字段的类。

`applying/fpij/StockInfo.java`

```java
public class StockInfo {
  public final String ticker;
  public final BigDecimal price;

  public StockInfo(final String symbol, final BigDecimal thePrice) {
    ticker = symbol;
    price = thePrice;
  }

  public String toString() {
    return String.format("ticker: %s price: %g", ticker, price);
  }
}
```

`StockInfo` 只是一个值对象；它保存股票代码及其价格。给定一个股票代码，我们需要一个函数创建 `StockInfo` 实例，并填入价格信息。这个函数的实现会复用模拟 `FinanceData` 的 `getPrice` 方法。

`applying/fpij/StockUtil.java`

```java
public class StockUtil {
  public static StockInfo getPrice(final String ticker) {
    return new StockInfo(ticker, FinanceData.getPrice(ticker));
  }

  // ……
}
```

`getPrice` 方法只是一个包装器，是为了使用方便而提供的方法。

我们还需要一个方法判断价格是否低于期望金额，所以创建如下方法。

`applying/fpij/StockUtil.java`

```java
public static Predicate<StockInfo> isPriceLessThan(final int price) {
  return
    stockInfo -> stockInfo.price.compareTo(BigDecimal.valueOf(price)) < 0;
}
```

这是一个高阶方法。它接收一个价格值，并返回一个 `Predicate`。这个 `Predicate` 可以稍后求值，用来检查给定的 `StockInfo` 实例价格是否低于 lambda 表达式中缓存的价格值。

最后一个便利方法会帮助我们从一对股票中挑出价格较高的那只。

`applying/fpij/StockUtil.java`

```java
public static StockInfo pickHigh(
  final StockInfo stock1, final StockInfo stock2) {
  return stock1.price.compareTo(stock2.price) > 0 ? stock1 : stock2;
}
```

`pickHigh` 会从给定的两个 `StockInfo` 实例中返回价格较高的那个实例。现在，我们已经创建了所需函数，可以把它们投入使用了。接下来先创建命令式版本的代码，用来获取指定范围内价格最高的股票。

### 从命令式风格开始（对应原书：Moving from the Imperative Style...）

我们已经习惯命令式编程，但这里会看到，它可能需要不少工作。

`applying/fpij/PickStockImperative.java`

```java
final List<StockInfo> stocks = new ArrayList<>();

for(String symbol : Tickers.symbols) {
  stocks.add(StockUtil.getPrice(symbol));
}

final Predicate<StockInfo> isPriceLessThan500 =
  StockUtil.isPriceLessThan(500);
final List<StockInfo> stocksPricedUnder500 = new ArrayList<>();

for(StockInfo stock : stocks) {
  if(isPriceLessThan500.test(stock))
    stocksPricedUnder500.add(stock);
}

StockInfo highPriced = new StockInfo("", BigDecimal.ZERO);

for(StockInfo stock : stocksPricedUnder500) {
  highPriced = StockUtil.pickHigh(highPriced, stock);
}

System.out.println("High priced under $500 is " + highPriced);
```

我们创建了三个循环。第一个循环为每个股票代码创建带价格的 `StockInfo` 列表。第二个循环创建缩小后的股票信息列表，只保留价格低于 500 美元的股票。最后一个循环从候选股票中挑出价格最高的一只。看看最终选中了哪只股票。

```text
High priced under $500 is ticker: INTU price: 369.000
```

在这段代码中，可以看到三个明确步骤：从股票代码到股票信息，然后到被选中的股票信息，最后从被选中的股票中得到价格最高的股票。如果愿意，也可以把这些操作合并到一个循环中。下面是合并后的命令式版本：

`applying/fpij/PickStockImperativeClubbed.java`

```java
StockInfo highPriced = new StockInfo("", BigDecimal.ZERO);

final Predicate<StockInfo> isPriceLessThan500 =
  StockUtil.isPriceLessThan(500);

for(String symbol : Tickers.symbols) {
  StockInfo stockInfo = StockUtil.getPrice(symbol);

  if(isPriceLessThan500.test(stockInfo))
    highPriced = StockUtil.pickHigh(highPriced, stockInfo);
}

System.out.println("High priced under $500 is " + highPriced);
```

这一步有得也有失。我们减少了代码，也去掉了几个循环；更少的代码通常更好。但我们仍然在使用命令式风格，并修改变量。此外，如果想改变逻辑——比如改为挑选价格低于 1000 美元的最高价股票——就必须修改这段代码。它没有哪个部分是可复用的。回到三步版本的代码，我们可以把每一部分模块化为函数以便复用。与其合并这些步骤，不如让它们保持为独立步骤，这样就可以很容易地把它们从命令式风格转换为函数式风格，下面就来看看。

### 走向函数式风格（对应原书：...To the Functional Style）

在命令式版本中，我们使用了三个不同的循环；但 JDK 为其中每一步都提供了专门的函数式风格方法。我们可以轻松使用这些便利方法，而无需手动创建内部迭代器来按函数式风格编写逻辑。下面把代码重构为函数式风格；这个版本是声明式的，保持不可变性，简洁，并且使用函数组合。

`applying/fpij/PickStockFunctional.java`

```java
public static void findHighPriced(final Stream<String> symbols) {
  final StockInfo highPriced =
    symbols.map(StockUtil::getPrice)
           .filter(StockUtil.isPriceLessThan(500))
           .reduce(StockUtil::pickHigh)
           .get();

  System.out.println("High priced under $500 is " + highPriced);
}
```

在 `findHighPriced` 方法中，我们使用方法链并转换对象。我们从一个股票代码 `Stream` 开始，并流向股票信息流。首先，我们把股票代码映射为填好价格的股票信息。完成 `map` 操作之后，我们缩小列表范围，并将其归约为单个值。`reduce` 函数给了我们一些额外控制；如果只是想挑选最大值，也可以改用 `Stream` 上的 `max` 方法。

这个版本的行数大约只有多步骤命令式版本的一半。它的行数与合并后的命令式版本大致相同。除了简洁之外，这段代码还有几个好处。最大的收益是：并行化这段代码几乎是免费的，下一节会看到这一点。我们通过使用函数组合和高阶函数，并避免可变性，得到了这个收益。这个版本也更容易理解：股票代码被映射为 `StockInfo`，然后被过滤到期望范围，最后被归约为一个对象，其中包含最高价格和对应股票代码。

调用 `findHighPriced` 方法之前，需要把 `Tickers` 中的股票代码 `List` 转换为股票代码 `Stream`。

`applying/fpij/PickStockFunctional.java`

```java
findHighPriced(Tickers.symbols.stream());
```

运行代码，确认结果与命令式版本相同。

```text
High priced under $500 is ticker: INTU price: 369.000
```

代码很简洁，而且这个版本选出的股票与前一个版本相同，价格也相同。

在这个示例中，我们执行的操作可以这样理解：`map` 操作会把获取股票价格的函数应用到 `symbols` 集合中的每个元素上。这样得到 `StockInfo` 实例流，然后通过 `filter` 选择股票，最后应用 `reduce` 操作，把结果提炼成一个 `StockInfo` 对象。这些操作的布局也展示了并行化的潜力。接下来深入讨论这一点。

---

## 大步迈向并行化（对应原书：Taking a Leap to Parallelize）

在前一个示例中，我们为许多股票代码获取价格。无论是像示例中那样使用模拟时间延迟生成假数据，还是调用网络服务获取真实数据，为每个股票代码获取数据都需要一段不可忽略的时间。处理的股票代码越多，顺序运行代码所需时间就越长。虽然前一个图示中的获取价格函数是顺序执行的，但我们把这些调用纵向堆叠起来，是为了帮助可视化：这些函数并不一定非要一个接一个运行，也可以并行运行。也就是说，我们不必等某个股票代码的价格获取完成后，才开始获取列表中下一个股票代码的价格。并行运行这些获取价格的函数会大幅减少执行时间。多亏了 Java 的函数式编程能力和 Stream API，我们可以轻松并行化前一个示例，从而加快执行。

在做任何修改之前，先更仔细地看看代码。我们把股票代码发送给 `map` 方法，它会顺序调用附加的函数，从模拟服务获取价格。当所有价格到达后，我们顺序把列表裁剪到期望价格范围内的股票。在最后一步，同样是顺序地，从中挑出价格最高的股票。

在这三个操作中，第一个最慢。它涉及 Web 服务调用，会产生网络延迟，并且必须执行 20 次——每个股票代码一次。其余操作只涉及轻量算术，几乎不耗时。幸运的是，在这个问题中，最慢的部分彼此独立，可以同时执行。

我们不必等模拟 Web 服务返回某个股票代码的价格，才发送下一个请求。Web 服务通常能够并发处理多个请求，除非特定供应商为了区分免费或基础服务与付费高级服务而施加限制。

再运行一次前一个版本，看看挑选价格低于 500 美元的最高价股票需要多长时间。下面输出是使用基于 UNIX 的 `time` 工具运行程序得到的。

```text
High priced under $500 is ticker: INTU price: 369.000

real 0m4.147s
user 0m0.058s
sys 0m0.019s
```

如果使用真实 Web 服务获取股票价格，运行时间会变化，取决于网络连接质量和服务响应时间。由于这个示例使用模拟服务，我们只会遇到模拟延迟。这个函数式顺序版本大约花了 4 秒来挑选合适股票。下面把代码并行化，看看表现如何。

让代码并发执行是一个很大的主题——从哪里开始，又该如何推进？我们必须把任务分配到多个线程上，然后收集结果，再进入后续的顺序步骤。同时，还必须确保没有竞态条件；我们不希望线程与其他线程的更新发生冲突并破坏数据。

这里有两个关注点：一个是如何做到，另一个是如何正确做到。对于第一个关注点，可以借助库来管理线程。至于正确性，则由我们负责。竞态条件很大程度上来自共享可变性。如果多个线程试图同时更新同一个对象或变量，就必须确保线程安全性。如果遵循良好的函数式风格并尊重不可变性，这个问题就会消失。

令人惊讶的是，凭借已经创建好的设计，代码距离并行运行而不是顺序运行只差一步。我们只需要把一个调用从：

```java
findHighPriced(Tickers.symbols.stream());
```

切换为：

```java
findHighPriced(Tickers.symbols.parallelStream());
```

`stream` 和 `parallelStream` 的返回类型相同，但返回的实例不同。`parallelStream` 返回的实例会在底层由线程池管理的多个线程中并行运行 `map` 和 `filter` 这类方法。好处是，我们可以轻松在顺序版本和并发版本之间切换，而 `findHighPriced` 这样的方法可以完全不关心并行性。

运行并行化版本，看看它所需的运行时间。下面同样是使用 `time` 工具得到的输出。

```text
High priced under $500 is ticker: INTU price: 369.000

real 0m0.470s
user 0m0.076s
sys 0m0.023s
```

第一个好消息是，这个版本选中了与顺序版本相同的股票。毕竟，运行得再快，如果结果错误也毫无意义。第二个好消息是执行速度。并行化版本大约花了 0.4 秒，远少于顺序版本所需时间。

决定调用 `stream` 还是 `parallelStream` 时，需要考虑几个问题。第一，我们是否希望并发运行这些 lambda 表达式？第二，代码应该能够独立运行，不造成任何副作用或竞态条件。第三，解决方案的正确性不应该依赖这些被调度为并发运行的 lambda 表达式的执行顺序。例如，把对 `forEach` 方法的调用并行化，并在提供的 lambda 表达式内部打印结果，就不太合理。由于执行顺序不可预测，输出顺序可能令人困惑。另一方面，像 `map` 和 `filter` 这样执行计算并把结果传递给后续处理的方法，通常是不错的候选者。

> **Joe 问：应该选择并行流吗？**  
> 库让并行化变得容易，但有时这并不是正确选择。这取决于数据和计算。有时，并行计算可能比对应的顺序计算更慢。  
>  
> 我们常常期待通过并发加快执行速度。但让任务并发也有成本——同样体现在执行时间上。我们必须评估节省的时间是否远远超过使用并发带来的成本。  
>  
> 对于小集合，如果每个元素上的任务都很短、很快，那么顺序执行可能胜过任何并发方案。只有当任务耗时，并且集合相当大时，并发的收益才会显现出来。  
>  
> 即便 Java 中的并行流让代码并发化非常容易，我们仍然必须评估手头问题和数据规模，判断执行时间是否真的会节省。

从顺序切换到并行很轻松，但为了让这件事成为可能，我们做了不少准备。首先，我们避免可变性，并保持函数纯净、没有副作用。我们避免了竞态条件和线程安全性问题，这对于正确性至关重要——速度快但结果错误没有意义。我们应该格外谨慎，确保传给流操作的 lambda 表达式没有副作用。

其次，函数组合方式也提供了帮助。决定顺序运行还是并行运行，是在上游把 `List` 转换为 `Stream` 时做出的。`findHighPriced` 方法中其余代码无需改变；两个版本共享同一段逻辑。从顺序切换到并行就像切换一个开关一样简单。

---

## 代码示例汇总

### 股票代码列表

```java
public class Tickers {
  public static final List<String> symbols = Arrays.asList(
    "AMD", "HPQ", "IBM", "TXN", "VMW", "XRX", "AAPL", "ADBE",
    "AMZN", "CRAY", "CSCO", "SNE", "GOOG", "INTC", "INTU",
    "MSFT", "ORCL", "TIBX", "VRSN", "RIVN");
}
```

### 模拟股票价格数据

```java
public class FinanceData {
  public static BigDecimal getPrice(final String ticker) {
    Map<String, String> fakePrices = new HashMap<>() {
      {
        put("AMD", "81"); put("HPQ", "33"); put("IBM", "135");
        put("TXN", "150"); put("VMW", "116"); put("XRX", "15");
        put("AAPL", "131"); put("ADBE", "360"); put("AMZN", "106");
        put("CRAY", "130"); put("CSCO", "43"); put("SNE", "72");
        put("GOOG", "2157"); put("INTC", "36"); put("INTU", "369");
        put("MSFT", "247"); put("ORCL", "67"); put("TIBX", "24");
        put("VRSN", "157"); put("RIVN", "26");
      }
    };

    try { Thread.sleep(200); } catch(Exception ex) {} // 模拟调用延迟

    return new BigDecimal(fakePrices.get(ticker));
  }
}
```

### 找出价格超过 100 美元的股票

```java
final BigDecimal HUNDRED = new BigDecimal("100");

System.out.println("Stocks priced over $100 are:");

System.out.println(
  Tickers.symbols
         .stream()
         .filter(
           symbol -> FinanceData.getPrice(symbol).compareTo(HUNDRED) > 0)
         .sorted()
         .collect(joining(", ")));
```

### 股票信息值对象

```java
public class StockInfo {
  public final String ticker;
  public final BigDecimal price;

  public StockInfo(final String symbol, final BigDecimal thePrice) {
    ticker = symbol;
    price = thePrice;
  }

  public String toString() {
    return String.format("ticker: %s price: %g", ticker, price);
  }
}
```

### 股票工具函数

```java
public class StockUtil {
  public static StockInfo getPrice(final String ticker) {
    return new StockInfo(ticker, FinanceData.getPrice(ticker));
  }

  public static Predicate<StockInfo> isPriceLessThan(final int price) {
    return
      stockInfo -> stockInfo.price.compareTo(BigDecimal.valueOf(price)) < 0;
  }

  public static StockInfo pickHigh(
    final StockInfo stock1, final StockInfo stock2) {
    return stock1.price.compareTo(stock2.price) > 0 ? stock1 : stock2;
  }
}
```

### 命令式三循环版本

```java
final List<StockInfo> stocks = new ArrayList<>();

for(String symbol : Tickers.symbols) {
  stocks.add(StockUtil.getPrice(symbol));
}

final Predicate<StockInfo> isPriceLessThan500 =
  StockUtil.isPriceLessThan(500);
final List<StockInfo> stocksPricedUnder500 = new ArrayList<>();

for(StockInfo stock : stocks) {
  if(isPriceLessThan500.test(stock))
    stocksPricedUnder500.add(stock);
}

StockInfo highPriced = new StockInfo("", BigDecimal.ZERO);

for(StockInfo stock : stocksPricedUnder500) {
  highPriced = StockUtil.pickHigh(highPriced, stock);
}

System.out.println("High priced under $500 is " + highPriced);
```

### 合并循环的命令式版本

```java
StockInfo highPriced = new StockInfo("", BigDecimal.ZERO);

final Predicate<StockInfo> isPriceLessThan500 =
  StockUtil.isPriceLessThan(500);

for(String symbol : Tickers.symbols) {
  StockInfo stockInfo = StockUtil.getPrice(symbol);

  if(isPriceLessThan500.test(stockInfo))
    highPriced = StockUtil.pickHigh(highPriced, stockInfo);
}

System.out.println("High priced under $500 is " + highPriced);
```

### 函数式 MapReduce 版本

```java
public static void findHighPriced(final Stream<String> symbols) {
  final StockInfo highPriced =
    symbols.map(StockUtil::getPrice)
           .filter(StockUtil.isPriceLessThan(500))
           .reduce(StockUtil::pickHigh)
           .get();

  System.out.println("High priced under $500 is " + highPriced);
}
```

### 使用顺序流调用

```java
findHighPriced(Tickers.symbols.stream());
```

### 使用并行流调用

```java
findHighPriced(Tickers.symbols.parallelStream());
```

---

## 本章小结

lambda 表达式可以帮助我们把函数组合成操作链，从而把问题组织为一系列可组合的对象转换。与修改对象状态相比，这种方式更容易理解，也更容易扩展：只要调整链中的函数，就能改变行为。

本章还展示了如何用 MapReduce 思路处理集合：先把元素映射为中间结果，再过滤并归约为最终答案。通过保持不可变性、避免副作用，并让每个元素上的计算相互独立，我们可以轻松把部分操作并行化，从而获得速度提升。下一章将讨论一个不那么轻松的话题：错误处理。

---

## 术语对照表

| 英文术语 | 中文译法 | 说明 |
|---|---|---|
| function composition | 函数组合 | 把多个函数连接成一条处理链，让一个函数的输出成为后续函数的输入 |
| compose functions | 组合函数 | 按一定顺序连接函数以形成更大行为 |
| object transformation | 对象转换 | 让对象通过函数后产生新对象，而不是修改原对象状态 |
| lightweight object | 轻量对象 | 用于承载数据并在函数间传递的简单对象 |
| higher-order function | 高阶函数 | 接收函数作为参数或返回函数的函数 |
| immutability | 不可变性 | 对象创建后状态不再改变的性质 |
| side effect | 副作用 | 函数执行时除返回结果外还修改外部状态或产生外部影响 |
| MapReduce | MapReduce | 先对每个元素执行映射计算，再把结果归约为最终结果的处理模式 |
| map | 映射 | 将集合或流中的每个元素转换为另一个值 |
| filter | 过滤 | 根据谓词保留满足条件的元素 |
| reduce | 归约 | 把多个元素组合为一个结果 |
| stream | 流 | 表示一系列可进行函数式处理的数据元素 |
| parallel stream | 并行流 | 可在多个线程中并行执行流操作的流 |
| parallelize | 并行化 | 把可独立执行的任务改为并发执行以提升速度 |
| parallel-friendly | 易于并行化的 | 由于无共享可变状态、无副作用等特性而适合并行执行 |
| concurrency | 并发 | 多个任务在重叠时间段内执行的能力 |
| concurrent | 并发的 | 可同时或交错执行的 |
| thread pool | 线程池 | 复用多个线程执行任务的管理机制 |
| race condition | 竞态条件 | 程序结果依赖线程执行时序而可能出错的情况 |
| thread-safety | 线程安全性 | 多线程访问时仍能保持正确行为的性质 |
| shared mutability | 共享可变性 | 多个执行单元共享并修改同一状态的情况 |
| declarative style | 声明式风格 | 描述要做什么，而不是详细描述如何一步步执行 |
| imperative style | 命令式风格 | 通过显式步骤、循环和状态修改描述程序执行过程 |

---

## Java API 列表

| API | 所属包 / 类型 | 本章用途 |
|---|---|---|
| `List<T>` | `java.util.List` | 保存股票代码和股票信息集合 |
| `Arrays.asList` | `java.util.Arrays` | 创建示例股票代码列表 |
| `ArrayList<T>` | `java.util.ArrayList` | 命令式版本中保存中间结果 |
| `Map<K, V>` | `java.util.Map` | 保存模拟股票价格数据 |
| `HashMap<K, V>` | `java.util.HashMap` | 构造模拟股票价格表 |
| `BigDecimal` | `java.math.BigDecimal` | 表示股票价格并进行精确比较 |
| `BigDecimal.valueOf` | `java.math.BigDecimal` | 从整数价格创建 `BigDecimal` |
| `BigDecimal.compareTo` | `java.math.BigDecimal` | 比较股票价格大小 |
| `Predicate<T>` | `java.util.function.Predicate` | 表示价格是否低于指定值的条件 |
| `Predicate.test` | 接口方法 | 执行谓词判断 |
| `Stream<T>` | `java.util.stream.Stream` | 承载股票代码和股票信息处理链 |
| `Collection.stream` | 集合默认方法 | 创建顺序流 |
| `Collection.parallelStream` | 集合默认方法 | 创建并行流 |
| `Stream.map` | Stream 中间操作 | 把股票代码映射为 `StockInfo` |
| `Stream.filter` | Stream 中间操作 | 保留满足价格条件的股票 |
| `Stream.sorted` | Stream 中间操作 | 对股票代码排序 |
| `Stream.reduce` | Stream 终止操作 | 归约得到价格最高的股票 |
| `Stream.max` | Stream 终止操作 | 可替代 `reduce` 获取最大值 |
| `Optional.get` | `java.util.Optional` | 从 `reduce` 结果中取得值 |
| `Collectors.joining` | `java.util.stream.Collectors` | 拼接字符串输出 |
| `Thread.sleep` | `java.lang.Thread` | 模拟外部服务调用延迟 |
| `String.format` | `java.lang.String` | 格式化 `StockInfo` 的字符串表示 |

---

## 关键概念简要解释

### 1. 函数组合让对象通过处理链转换

函数式风格不鼓励反复修改同一个对象的状态，而是让对象依次通过多个函数，并在每一步得到新的表示。这样可以把程序理解为一条清晰的数据转换管道。

### 2. 保持不可变性可以降低错误概率

当原始集合和中间对象不被修改时，代码更容易推理，也更不容易因为状态变化产生隐藏错误。这也是函数式风格更适合并行化的重要原因。

### 3. MapReduce 是映射与归约的组合

MapReduce 先对集合中的每个元素执行独立计算，例如把股票代码映射为带价格的 `StockInfo`；然后再把这些结果过滤、归约，得到最终答案，例如价格低于 500 美元的最高价股票。

### 4. 命令式代码容易引入可变中间状态

命令式版本通常需要显式循环和可变变量来保存中间结果。虽然可以把多个循环合并为一个循环，但这往往会降低可复用性，也让修改逻辑变得更困难。

### 5. 函数式链式代码更声明式

`map`、`filter`、`reduce` 把“做什么”表达得很清楚：先转换，再筛选，最后归约。读者可以直接看到业务意图，而不必追踪多个可变集合和循环变量的变化。

### 6. 并行流依赖无副作用函数

`parallelStream` 让并行化变得很容易，但前提是传给流操作的 lambda 表达式应该独立、无副作用，并且不依赖执行顺序。否则，并行执行可能导致竞态条件或不可预测结果。

### 7. 并行不一定总是更快

并发本身有调度和协调成本。对于小集合或每个元素处理很快的任务，顺序执行可能更快。只有当任务足够耗时、数据量足够大，并且计算可以安全独立执行时，并行流才更可能带来收益。

### 8. 并行性可以作为上游决策

本章示例中，`findHighPriced` 方法不需要知道自己处理的是顺序流还是并行流。顺序或并行的决策发生在调用方把 `List` 转换为 `stream()` 或 `parallelStream()` 的那一刻。这让核心业务逻辑可以复用，同时保留执行策略的灵活性。
