# 第 5 章：使用 lambda 表达式进行设计

> 原书章节：Chapter 5 - Designing with Lambda Expressions  
> 译者注：本章译文由 Claude Code 辅助生成，已校对专业术语。

---

## 本章概览

本章讨论 lambda 表达式（lambda expression）在设计层面的价值。Java 中的面向对象编程（OOP）与函数式风格并不冲突；相反，它们可以相互补充。借助 lambda 表达式、方法引用和 JDK 内置函数式接口，我们可以减少接口、类层次结构和匿名内部类的样板代码，构建更轻量、更灵活、更易扩展的设计。

本章将依次展示如何使用 lambda 表达式分离关注点（separation of concerns）、实现轻量级策略模式（strategy pattern）、通过委托（delegation）解耦类职责、用函数组合实现装饰器模式（decorator pattern），并进一步借助 lambda 表达式设计更直观的流畅接口（fluent interface）。

---

## 使用 lambda 表达式分离关注点（对应原书：Separating Concerns Using Lambda Expressions）

我们经常创建类来复用代码；这种出发点很好，但它并不总是最合适的选择。通过使用高阶函数（higher-order function），我们可以达成相同目标，而不必创建一整套类层次结构。

### 探索设计关注点（对应原书：Exploring Design Concerns）

先从一个对资产价值求和的例子开始，以此说明“分离关注点”的设计思想。我们会逐步构建这个例子。最开始的设计会把多个关注点混在一个方法里，随后再快速重构代码，让方法变得更内聚。先创建一个 `Asset` 类：

`designing/fpij/Asset.java`

```java
package fpij;

public class Asset {
  public enum AssetType { BOND, STOCK }

  private final AssetType type;
  private final int value;

  public Asset(final AssetType assetType, final int assetValue) {
    type = assetType;
    value = assetValue;
  }

  public AssetType getType() { return type; }

  public int getValue() { return value; }
}
```

`Asset` 是一个简单的 JavaBean，包含两个属性：`type` 和 `value`。假设现在要求我们对给定的所有资产价值求和，可以在 `AssetUtil` 类中编写一个方法：

`designing/fpij/AssetUtil.java`

```java
public static int totalAssetValues(final List<Asset> assets) {
  return assets.stream()
               .mapToInt(Asset::getValue)
               .sum();
}
```

这个函数中使用了 lambda 表达式带来的便利。我们把 `Asset` 列表转换成 `Stream`，然后使用 `mapToInt` 方法把它映射为资产价值组成的整数流。最后，使用 `sum` 方法把这个流中的值归约为单个结果。

下面定义一些资产来试运行代码：

```java
final List<Asset> assets = Arrays.asList(
  new Asset(Asset.AssetType.BOND, 1000),
  new Asset(Asset.AssetType.BOND, 2000),
  new Asset(Asset.AssetType.STOCK, 3000),
  new Asset(Asset.AssetType.STOCK, 4000)
);
```

调用 `totalAssetValues`：

```java
System.out.println("Total of all assets: " + totalAssetValues(assets));
```

输出如下：

```text
Total of all assets: 10000
```

在 `totalAssetValues` 方法中使用 lambda 表达式是好事：我们使用了流畅的内部迭代器，并偏向不可变性（immutability）。不过现在先把注意力转向方法本身的设计。这个方法里纠缠了三个关注点：如何迭代、对什么求和，以及如何求和。这种逻辑纠缠会导致复用性变差。下面看看原因。

### 与关注点纠缠在一起（对应原书：Getting Entangled with the Concerns）

假设现在又要求我们只统计债券资产的总价值。快速看一眼 `totalAssetValues` 方法后，会发现它几乎完成了所有需要的工作。为什么不复制粘贴一份代码呢？毕竟集成开发环境专门为复制粘贴提供了快捷键，对吧？

先保留 `totalAssetValues` 不变，复制一份并修改为下面这样：

`designing/fpij/AssetUtil.java`

```java
public static int totalBondValues(final List<Asset> assets) {
  return assets.stream()
               .mapToInt(asset ->
                 asset.getType() == AssetType.BOND ? asset.getValue() : 0)
               .sum();
}
```

除了名称不同，`totalBondValues` 与 `totalAssetValues` 的唯一差别在于传给 `mapToInt` 的 lambda 表达式。在这个新方法中，如果资产是债券，就取它的价值；否则把价值视为 `0`。我们也可以使用 `filter` 方法先提取债券，再沿用从 `totalAssetValues` 复制而来的 `mapToInt` 逻辑，这样就不必把条件逻辑挤进一个 lambda 表达式中。

调用这个方法确认它能工作：

```java
System.out.println("Total of bonds: " + totalBondValues(assets));
```

输出应只报告债券价格总和：

```text
Total of bonds: 3000
```

命运往往如此：现在又要求我们只统计股票。我们知道再次复制粘贴在道德上不太光彩，但反正没人看见。

`designing/fpij/AssetUtil.java`

```java
public static int totalStockValues(final List<Asset> assets) {
  return assets.stream()
               .mapToInt(asset ->
                 asset.getType() == AssetType.STOCK ? asset.getValue() : 0)
               .sum();
}
```

再调用这个版本：

```java
System.out.println("Total of stocks: " + totalStockValues(assets));
```

输出如下：

```text
Total of stocks: 7000
```

它确实能工作，而且还用上了 lambda 表达式。是不是可以收工庆祝了？

还不行。如果技术同伴发现这些重复代码，他们大概就不愿意继续和我们一起玩了。我们需要一个更好的设计：一个符合 DRY（Don't Repeat Yourself，不要重复自己）原则的设计，一个足以让人骄傲的设计。

### 重构以分离关键关注点（对应原书：Refactoring to Separate a Key Concern）

重新审视前面三个方法。它们共享前面提到的三个关注点中的两个：迭代方式相同，求和方式相同。不同的是“对什么求和”这个关注点，因此它很适合从这些方法中分离出来。

这里看起来很适合使用策略模式（strategy pattern）。在 Java 中，我们通常会创建接口和类来实现这个模式，但在这个例子中，lambda 表达式能让设计更轻量。

把前面三个方法重构为一个接收函数式接口参数的方法：

`designing/fpij/AssetUtilRefactored.java`

```java
public static int totalAssetValues(final List<Asset> assets,
  final Predicate<Asset> assetSelector) {

  return assets.stream()
               .filter(assetSelector)
               .mapToInt(Asset::getValue)
               .sum();
}
```

这个重构后的 `totalAssetValues` 接收两个参数：资产列表，以及一个用于判断某个资产是否应纳入统计的 `Predicate`。

乍看之下，这可能像是我们一直以来在 Java 中会做的事，但它有几个不同点。我们没有创建自己的接口，而是复用了 JDK 中的 `java.util.function.Predicate` 接口。并且，我们不需要创建类或匿名内部类，而是可以把 lambda 表达式传给重构后的 `totalAssetValues` 方法。

进一步看这个重构版本：我们先使用 `filter` 方法根据传入的 `Predicate` 过滤资产，然后使用 `mapToInt` 把资产映射为价格，再求和。我们只是把收到的 `Predicate` 原样传给 `filter` 方法，并为 `mapToInt` 的参数使用了方法引用。`filter` 方法负责挑出我们关心的资产。在底层，它会调用给定 `Predicate` 的 `test` 方法来做出判断。如果选择器接受某个资产，那么这个资产的价值就会进入后续求和链条。

通过这次重构，我们把三个普通方法变成了一个高阶函数。这个函数依赖一个轻量级策略来处理可配置的关注点。

下面使用重构后的 `totalAssetValues` 统计所有资产的价值：

```java
System.out.println("Total of all assets: " +
  totalAssetValues(assets, asset -> true));
```

我们调用 `totalAssetValues` 函数，把资产列表作为第一个参数，把简洁的 lambda 表达式作为第二个参数。函数遍历资产时，会为每个资产调用这个 lambda 表达式，询问该资产的价值是否应该纳入总和。由于这里希望统计所有资产，所以直接返回布尔值 `true`。

这个重构设计使用了开闭原则（open/closed principle）：我们可以在不修改方法本身的情况下轻松改变选择条件。

下面复用同一个函数，分别计算债券总额与股票总额。只需要把不同的 lambda 表达式作为第二个参数传给 `totalAssetValues`：

```java
System.out.println("Total of bonds: " +
  totalAssetValues(assets, asset -> asset.getType() == AssetType.BOND));

System.out.println("Total of stocks: " +
  totalAssetValues(assets, asset -> asset.getType() == AssetType.STOCK));
```

运行这三次调用，确认输出与前一个版本相同：

```text
Total of all assets: 10000
Total of bonds: 3000
Total of stocks: 7000
```

我们使用 lambda 表达式把关注点从方法中分离了出来。这是策略模式的一种简单用法，却没有创建额外类的负担。当然，这种模式也对高阶函数的使用者提出了一点要求：他们必须选择具体的选择逻辑。如果愿意，他们也可以把这些 lambda 表达式保存到变量中并复用。

这一节关注的是方法级别的关注点分离。接下来，把同样的技巧应用到类级别。

---

## 使用 lambda 表达式进行委托（对应原书：Delegating Using Lambda Expressions）

我们使用 lambda 表达式和策略模式，从方法中分离出一个关注点。也可以用同样的方式，从类中分离出一个关注点。从复用角度看，委托（delegation）通常比继承更好。使用委托时，更容易改变所依赖的实现，也更容易动态插入不同的行为。这能让类的行为与其依赖部分的行为相互独立，从而在不制造深层类继承结构的情况下，让设计更加灵活。

### 创建委托（对应原书：Creating a Delegate）

与其把一部分职责委托给另一个类，不如把它委托给 lambda 表达式和方法引用。这可以进一步减少类的膨胀。下面通过一个例子探索这个思路：从一个 `CalculateNAV` 类开始，它使用来自 Web 服务的数据执行财务计算。

`designing/fpij/CalculateNAV.java`

```java
public class CalculateNAV {
  private Function<String, BigDecimal> priceFinder;

  public BigDecimal computeStockWorth(
    final String ticker, final int shares) {

    return priceFinder.apply(ticker).multiply(BigDecimal.valueOf(shares));
  }

  // 其他使用 priceFinder 的方法……
}
```

在 `computeStockWorth` 方法中，我们从一个尚未定义的 `priceFinder` 请求某个股票代码的价格，然后根据股票数量计算净值。`CalculateNAV` 可能还有其他方法，会使用 `priceFinder` 返回的价格执行其他计算，例如收益率。这就是为什么 `priceFinder` 应该成为类字段，而不是某一个 `CalculateNAV` 方法的参数。

现在需要确定 `priceFinder` 是什么类型的对象。我们希望传入一个股票代码，然后得到一个价格，这个价格最好来自某个 Web 服务。`java.util.function.Function<T, R>` 函数式接口看起来非常适合这个需求。它的抽象方法可以接收一个值，并返回另一个值，返回类型可以不同于输入类型。因此可以用它定义字段：

```java
private Function<String, BigDecimal> priceFinder;
```

在 `computeStockWorth` 方法中，我们已经在使用 `Function` 接口的 `apply` 方法。接下来通过构造器注入（constructor injection）初始化这个字段，而不是在类中直接耦合到某个具体实现。实际上，这里使用了依赖注入（dependency injection）和依赖倒置原则（dependency inversion principle）。我们不是嵌入具体实现，而是分离关注点并依赖抽象。这样可以让代码更容易扩展，也能缩短编码与测试时间。

构造器如下：

`designing/fpij/CalculateNAV.java`

```java
public CalculateNAV(final Function<String, BigDecimal> aPriceFinder) {
  priceFinder = aPriceFinder;
}
```

现在已经可以使用 `CalculateNAV` 了，但还需要实现对 Web 服务的调用。下面先看测试时如何替代这个调用。

### 对 Web 服务打桩（对应原书：Stubbing the Web Service）

当前关注的是 `CalculateNAV` 的设计；我们希望快速运行它并获得反馈。在使用单元测试驱动这个类的设计时，不希望依赖外部服务，因为那会让测试变脆弱。因此需要为 Web 服务打桩（stub）。

通常，在 Java 中创建桩或 mock 可能比较繁琐，而且经常需要依赖库。得益于 lambda 表达式及其流畅性，这件事现在变简单了。下面创建一个单元测试，尝试 `computeStockWorth` 方法，并替代 `apply` 方法的实现。

`designing/fpij/CalculateNAVTest.java`

```java
public class CalculateNAVTest {
  @Test
  public void computeStockWorth() {
    final CalculateNAV calculateNAV =
      new CalculateNAV(ticker -> new BigDecimal("6.01"));

    BigDecimal expected = new BigDecimal("6010.00");
    BigDecimal actual = calculateNAV.computeStockWorth("GOOG", 1000);
    BigDecimal delta = actual.subtract(expected);

    assertEquals(0, delta.doubleValue(), 0.001);
  }

  // ……
}
```

创建这个测试几乎毫不费力。我们把 lambda 表达式传给 `CalculateNAV` 构造器——这就是一种轻量级的 Web 服务打桩方式。在 lambda 表达式中，针对调用返回一个人为构造的价格值。然后在测试中断言：对于给定股票代码和股票数量，`computeStockWorth` 返回的结果在 `0.001` 的容差范围内符合预期。

还可以断言传给 lambda 表达式的股票代码是否正确。也可以很容易添加其他测试，例如异常测试，用来确保代码能正确处理 Web 服务失败。所有这些都不需要先花时间编写真实调用 Web 服务的代码；只需要替代掉具体实现即可。

运行测试，确认 JUnit 报告通过：

```text
...
Test run finished after 53 ms
[     3 containers found      ]
[     0 containers skipped    ]
[     3 containers started    ]
[     0 containers aborted    ]
[     3 containers successful ]
[     0 containers failed     ]
[     1 tests found           ]
[     0 tests skipped         ]
[     1 tests started         ]
[     0 tests aborted         ]
[     1 tests successful      ]
[     0 tests failed          ]
```

测试很快完成；我们轻松替代了对 Web 服务的依赖，从而快速开发并测试计算方法。但在使用真实 Web 服务运行之前，还不能算完成。下面进入下一步。

### 与 Web 服务集成（对应原书：Integrating with a Web Service）

先在 `CalculateNAV` 实例上调用 `computeStockWorth`：

`designing/fpij/CalculateNAV.java`

```java
final CalculateNAV calculateNav = new CalculateNAV(FinanceData::getPrice);

System.out.println(String.format("100 shares of Apple worth: $%.2f",
  calculateNav.computeStockWorth("AAPL", 100)));
```

这里没有替代实现，而是传入了对 `FinanceData` 的 `getPrice` 方法的方法引用。为了完成这个任务，需要实现该方法。

如果能找到提供当前股票价格的服务，那么调用真实 Web 服务并不困难。这个例子使用 Unicorn Data Services 的试用 URL 获取某个股票代码的股价。下面代码中硬编码的 `api_token` 值只适用于部分股票代码。如果希望为不同股票代码试运行示例，可以注册该站点获取自己的 `api_token`，或者使用你喜欢的其他服务。

`designing/fpij/FinanceData.java`

```java
public class FinanceData {
  public static BigDecimal getPrice(final String ticker) {
    try {
      final String URL =
        "https://eodhistoricaldata.com/api/eod/%s.US?%s&%s&%s";

      final URL url = new URI(String.format(URL,
        ticker,
        "fmt=json",
        "filter=last_close",
        "api_token=OeAFFmMliFG5orCUuwAKQ8l4WWFQ67YX")).toURL();

      try (Scanner scanner = new Scanner(url.openStream())) {
        return new BigDecimal(scanner.nextLine());
      }
    } catch (Exception ex) {
      throw new RuntimeException(ex);
    }
  }
}
```

在 `getPrice` 方法中，我们向 Web 服务发送请求，只获取最近一次收盘价。服务返回字符串数据后，我们把它转换为 `BigDecimal` 并返回。现在执行前面写好的 `computeStockWorth` 调用：

```text
100 shares of Apple worth: $14264.00
```

输出显示了本书写作时 100 股 Apple 股票的价值。如果现在运行代码，这个值可能已经高得离谱——希望如此。

接下来必须处理调用 Web 服务时可能出现的异常。用空 `catch` 块吞掉异常，或者在随意的位置打印异常，都是非常糟糕的做法。与其在 lambda 表达式内部处理异常，不如找到合适的位置来处理它们。这要求我们重新抛出异常，让上层代码处理。

lambda 表达式和方法引用只有在其所代表的函数式接口抽象方法通过 `throws` 子句声明了相应异常时，才能抛出 checked exception。由于 `Function` 接口的 `apply` 方法没有声明任何预期异常，所以在这个例子中不能直接抛出 checked exception。作为变通方案，我们把异常包装进 unchecked `RuntimeException`。这样 lambda 表达式只是把异常传递出去，后续必须在上层代码中处理。当然，任何未处理的运行时异常都会突然终止应用程序。

在这个示例中，我们把类的一部分职责委托给了 lambda 表达式和方法引用。

这种做法把 Web 服务调用的实现与使用该服务数据的方法解耦了。它也让我们能够轻松为服务打桩，从而快速测试计算方法。接下来，将使用 lambda 表达式组合多个行为。

---

## 使用 lambda 表达式进行装饰（对应原书：Decorating Using Lambda Expressions）

到目前为止，我们避免了为委托接口创建实现类。由于只需要这些接口的简单实现，这种做法效果相当不错。现在提高对这些实现的要求，让它们与多个委托交互，看看 lambda 表达式如何处理。

委托已经很有用，但如果能把多个委托串联起来以添加行为，它会更进一步。这样我们就可以创建离散的行为风味，并像在冰淇淋店添加配料一样，把它们撒到类上。

装饰器模式（decorator pattern）很强大，但程序员常常因为它需要笨重的类和接口层次而犹豫是否使用；JDK 中用于实现该模式的 `FilterInputStream` 和 `FilterOutputStream` 就是例子。现在，在 Java 中可以用更少的工作实现这个模式。

接下来的示例会用 lambda 表达式串联委托，从而实现装饰器模式。这能帮助我们看到，如何只用几行代码创建灵活、可扩展的轻量级设计。

### 设计过滤器（对应原书：Designing Filters）

给相机添加滤镜是串联行为或职责的好例子。开始时可能没有任何滤镜，然后添加一个滤镜，再添加更多滤镜。我们希望设计足够灵活，不关心到底有多少滤镜。下面创建一个 `Camera` 示例，用滤镜处理捕获到的颜色。

`designing/fpij/Camera.java`

```java
@SuppressWarnings("unchecked")
public class Camera {
  private Function<Color, Color> filter;

  public Color capture(final Color inputColor) {
    final Color processedColor = filter.apply(inputColor);
    // ……对颜色进行更多处理……
    return processedColor;
  }

  // ……其他使用 filter 的函数……
}
```

`Camera` 有一个 `filter` 字段，它引用一个 `Function` 实例，很像前面委托示例中的做法。这个过滤函数接收一个 `Color`，并返回处理后的 `Color`。目前看起来这个类只使用一个滤镜，但通过一个设计调整，就可以让它支持多个滤镜。

为了获得这种灵活性，将使用一种特殊方法：默认方法（default method）。除了抽象方法，接口还可以拥有带实现的方法，这些方法用 `default` 标记。它们会自动添加到实现该接口的类中。这是 Java 为增强已有类而采用的一种技巧：可以向接口添加新方法，而不必修改每一个实现类。此外，接口还可以包含静态方法。

除了抽象方法 `apply`，`Function` 接口还有一个默认方法 `andThen`，用于组合或串联多个 `Function`。在代表 `Function` 参数的 lambda 表达式内部，我们可以直接使用这个方法。

`andThen` 方法可以组合或串联两个 `Function`。组合函数后，对 `apply` 的调用会依次经过串联起来的各个 `Function`。快速看看它如何工作。假设把两个 `Function` —— `target` 和 `next` ——组合起来：

```java
wrapper = target.andThen(next);
```

现在调用结果对象 `wrapper` 的 `apply` 方法：

```java
wrapper.apply(input);
```

这个调用的结果等价于：

```java
temp = target.apply(input);
return next.apply(temp);
```

去掉临时变量后，等价于：

```java
return next.apply(target.apply(input));
```

下面编写一个 `setFilters` 方法，它接收 `Function` 的可变参数；这样可以向这个方法传入零个或多个滤镜。同时创建 `Camera` 构造器。

`designing/fpij/Camera.java`

```java
public void setFilters(final Function<Color, Color>... filters) {
  filter =
    Stream.of(filters)
          .reduce((filter, next) -> filter.andThen(next))
          .orElse(color -> color);
}

public Camera() { setFilters(); }
```

在 `setFilters` 方法中，我们遍历滤镜，并使用 `andThen` 方法把它们组合成一条链。如果没有给定任何滤镜，那么 `reduce` 方法会返回空的 `Optional`。在这种情况下，我们向 `orElse` 方法提供一个虚拟滤镜，它只是返回收到的颜色。如果给 `setFilters` 方法提供了滤镜，`filter` 字段就会引用第一个滤镜，也就是滤镜链头部的 `Function<Color, Color>` 实例。

我们向 `reduce` 方法返回的 `Optional` 的 `orElse` 方法传入了一个 lambda 表达式。实际上，`Function` 接口有一个静态方法 `identity`，执行的正是这个 lambda 表达式所做的操作。因此，不必创建自己的 lambda 表达式，可以引用这个方法。也就是说，可以把下面代码：

```java
.orElse(color -> color);
```

改为：

```java
.orElseGet(Function::identity);
```

除了 `setFilters` 方法，还有一个构造器，它只是把滤镜设置为前面提到的虚拟滤镜。

相机滤镜设计已经完成，下面试用它。先不使用任何滤镜，但需要一个 `Camera` 实例：

`designing/fpij/Camera.java`

```java
final Camera camera = new Camera();

final Consumer<String> printCaptured = (filterInfo) ->
  System.out.println(String.format("with %s: %s", filterInfo,
    camera.capture(new Color(200, 100, 200))));
```

为了观察相机的行为，需要一个便捷函数打印 `capture` 方法的结果。这里没有创建独立的静态方法，而是在 `main` 方法内部创建了一个 lambda 表达式，让它代表 `Consumer` 函数式接口的实例。之所以选择 `Consumer`，是因为打印会消费一个值，但不会产生结果。这个函数会用红、绿、蓝分量分别为 `200`、`100`、`200` 的颜色调用 `capture`，并打印过滤或处理后的输出。

让相机捕获给定颜色：

```java
printCaptured.accept("no filter");
```

由于没有给定滤镜，捕获到的颜色应与输入相同。输出验证了这一点：

```text
with no filter: java.awt.Color[r=200,g=100,b=200]
```

### 添加一个滤镜（对应原书：Adding a Filter）

添加滤镜非常轻松，只需要把滤镜传给 `setFilters` 方法。滤镜可以是简单的 lambda 表达式，也可以是方法引用。可以把 `java.awt.Color` 类上的 `brighter` 方法当作滤镜，因此只需要把这个方法引用传给 `setFilters`：

```java
camera.setFilters(Color::brighter);
printCaptured.accept("brighter filter");
```

看看这个滤镜生效后的捕获结果：

```text
with brighter filter: java.awt.Color[r=255,g=142,b=255]
```

输入颜色已经变亮。可以看到，输出中的 RGB 值高于输入中对应的值。

接着把滤镜快速改成更暗的色调：

```java
camera.setFilters(Color::darker);
printCaptured.accept("darker filter");
```

输出显示输入亮度降低了：

```text
with darker filter: java.awt.Color[r=140,g=70,b=140]
```

### 添加多个滤镜（对应原书：Adding Multiple Filters）

目前设计不错。现在混合两个滤镜——一个变亮，一个变暗——看看串联效果：

```java
camera.setFilters(Color::brighter, Color::darker);
printCaptured.accept("brighter & darker filter");
```

我们向 `setFilters` 方法传入了两个方法引用——只有本质，没有仪式感。当然，也可以传入 lambda 表达式，而不是方法引用。现在这两个滤镜已经被串联起来，`Camera` 实例中的 `filter` 引用指向链条头部。调用 `capture` 方法时，颜色处理会依次流经每个滤镜。

使用这个滤镜组合时，输入颜色会经过一系列转换或过滤。首先通过变亮滤镜，使色调更亮；然后再通过变暗滤镜，让颜色再次变暗。输出如下：

```text
with brighter & darker filter: java.awt.Color[r=178,g=99,b=178]
```

添加两个以上滤镜没有任何不同；只需要传入更多逗号分隔的滤镜即可，它们既可以是方法引用，也可以是 lambda 表达式。

我们设计了对象链，并且不必创建类层次结构就实现了装饰器模式。真正的魔法只发生在 `setFilters` 方法中的几行代码里。这里很好地利用了 JDK 的 `Function` 接口，也展示了 lambda 表达式和方法引用在这种场景中的优势。

这一节还遇到了另一个 Java 特性：默认方法。下面进一步观察它们。

---

## 初探 default 方法（对应原书：A Peek into the default Methods）

在上一节探索的设计中，我们使用了默认方法。默认方法本身并不与 lambda 表达式或函数式编程风格天然绑定。但是，如果没有默认方法，集合中的许多便利方法就不可能出现。

接口演进（interface evolution）是默认方法背后的关键动机。早期定义的 API 在当时是好主意，但平台要保持生命力，就必须演进。默认方法提供了一条非破坏性的路径。向前看，当我们使用接口进行设计时，很可能会使用默认方法。下面研究它们的行为，以及它们如何与类混合使用。

Java 编译器按照几条简单规则解析默认方法：

1. 子类型会自动继承其父类型中的默认方法。
2. 对于贡献了默认方法的接口，子类型中的实现优先于父类型中的实现。
3. 类中的实现，包括抽象声明，优先于所有接口默认方法。
4. 如果两个或多个默认方法实现之间存在冲突，或者两个接口之间存在默认方法与抽象方法冲突，那么继承类必须消除歧义。

为了更好理解这些规则，创建一个包含默认方法的例子：

```java
public interface Fly {
  default void takeOff() { System.out.println("Fly::takeOff"); }
  default void land() { System.out.println("Fly::land"); }
  default void turn() { System.out.println("Fly::turn"); }
  default void cruise() { System.out.println("Fly::cruise"); }
}

public interface FastFly extends Fly {
  default void takeOff() { System.out.println("FastFly::takeOff"); }
}

public interface Sail {
  default void cruise() { System.out.println("Sail::cruise"); }
  default void turn() { System.out.println("Sail::turn"); }
}

public class Vehicle {
  public void turn() { System.out.println("Vehicle::turn"); }
}
```

这个例子中的所有接口都有默认方法。`FastFly` 接口扩展自 `Fly` 接口，并覆盖了 `takeOff` 方法，提供了自己的默认实现。`FastFly` 还继承了 `Fly` 接口中的另外三个方法（规则 1）。任何从 `FastFly` 继承的类或接口都会看到 `FastFly` 中的 `takeOff` 实现，而不是 `Fly` 中的实现（规则 2）。

三个接口中都有 `cruise` 和 `turn` 方法的实现。此外，`Vehicle` 类也实现了 `turn` 方法。

下面创建一个继承这些类型的类：

```java
public class SeaPlane extends Vehicle implements FastFly, Sail {
  private int altitude;

  // ……

  public void cruise() {
    System.out.print("SeaPlane::cruise currently cruise like: ");
    if (altitude > 0)
      FastFly.super.cruise();
    else
      Sail.super.cruise();
  }
}
```

`SeaPlane` 继承 `Vehicle`，并实现 `FastFly` 和 `Sail` 接口。下面仔细看这个类的实现。

`turn` 方法似乎存在冲突，但实际上没有。虽然接口中也存在 `turn` 方法，但超类 `Vehicle` 中的实现会优先（规则 3），因此无需解决冲突。

但是，Java 编译器会强制我们在 `SeaPlane` 类中实现 `cruise` 方法，因为 `FastFly`（来自 `Fly`）和 `Sail` 接口中的默认实现发生了冲突（规则 4）。

在覆盖方法内部，可以回调相应的默认方法。例如，在 `cruise` 方法内部，可以看到如何调用 `FastFly` 和 `Sail` 接口中的默认方法。

这也说明了为什么在覆盖方法中调用默认方法时，需要指定接口名称，例如 `FastFly` 或 `Sail`。乍看之下，`super` 的使用似乎有些多余，但它是必需的。Java 编译器正是通过 `super` 判断我们引用的是默认方法，还是接口中的静态方法。在 Java 中，接口可以同时拥有默认方法和静态方法，而且它们甚至可能同名。

为了观察默认方法的实际行为，创建一个 `SeaPlane` 实例，并调用它的方法：

```java
SeaPlane seaPlane = new SeaPlane();
seaPlane.takeOff();
seaPlane.turn();
seaPlane.cruise();
seaPlane.land();
```

在电脑上运行代码之前，先在脑中执行一遍，确认已经理解这些规则。

对 `takeOff` 方法的调用应落到 `FastFly` 接口中的实现上（规则 1 和规则 2）。对 `SeaPlane` 调用 `turn` 时，应选择 `Vehicle` 中的实现，即使接口中也有这些实现（规则 3）。由于我们被迫在 `SeaPlane` 中实现了 `cruise` 方法，因此调用 `cruise` 时应调用这个具体实现（规则 4）。最后，对 `land` 方法的调用会落到 `Fly` 接口中的实现上（规则 1）。

现在把脑中运行得到的结果与实际运行输出对比：

```text
FastFly::takeOff
Vehicle::turn
SeaPlane::cruise currently cruise like: Sail::cruise
Fly::land
```

过去，接口只能拥有抽象方法；而这里我们在接口中使用了默认方法。看到这一点，可能会觉得接口已经演变成了抽象类，但事实并非如此。抽象类可以拥有状态，而接口不能——这消除了多重继承中“菱形问题”（diamond problem）引发的状态冲突。此外，一个类可以实现多个接口，但最多只能继承一个抽象类。尽可能优先选择接口而不是抽象类，这条老建议仍然很有价值。现在，由于接口可以拥有默认方法，它们比以前更具吸引力，也更强大。

理解默认方法的行为后，再把注意力转回 lambda 表达式。到目前为止，本章已经看到 lambda 表达式可以采取的不同形式，也看到了用它们达成的多个设计目标。接下来，将讨论它们如何影响类的接口。

---

## 使用 lambda 表达式创建流畅接口（对应原书：Creating Fluent Interfaces Using Lambda Expressions）

本章前面一直在观察方法和类的内部。现在把焦点转向另一个方向：lambda 表达式如何帮助塑造类的外观或接口。我们可以使用这些技巧来组织类的 API，让程序员使用起来更直观、更流畅。

### 从设计开始（对应原书：Starting with a Design）

先从一个简单的 `Mailer` 类开始，然后逐步演进它的接口设计。

`designing/fpij/Mailer.java`

```java
public class Mailer {
  public void from(final String address) { /* …… */ }
  public void to(final String address) { /* …… */ }
  public void subject(final String line) { /* …… */ }
  public void body(final String message) { /* …… */ }
  public void send() { System.out.println("sending..."); }

  // ……
}
```

这个类看起来很普通：一组 `void` 方法。下面使用它配置并发送电子邮件：

`designing/fpij/Mailer.java`

```java
Mailer mailer = new Mailer();
mailer.from("build@agiledeveloper.com");
mailer.to("venkats@agiledeveloper.com");
mailer.subject("build notification");
mailer.body("...your code sucks...");
mailer.send();
```

这样的代码我们都见过，但它有几个坏味道。第一，它很吵：我们不得不反复写 `mailer`。第二，调用结束后，这个 `mailer` 实例该怎么办？能否复用它执行另一组调用？还是它应该被丢弃？我们如何知道？

一种回答可能是“去读文档”，但这对那些“把 README 放一边，先动手试试”的人并没有帮助。让我们把这个 API 设计得更直观、更流畅。

### 使用方法链（对应原书：Using Method Chaining）

刚才提到了两个坏味道：重复使用 `mailer` 引用，以及对象生命周期不清晰。先解决第一个坏味道。

与其重复引用，不如在上下文对象上延续一种对话式状态。可以使用简单的方法链（method chaining）或级联方法（cascade method）模式实现这一点。在这个模式中，方法不再返回 `void`，而是返回一个实例。返回对象通常是 `this`，也就是调用方法的对象。然后使用这个返回对象构建后续调用或把后续调用串起来。下面把 `Mailer` 演进为这种设计，新版本称为 `MailBuilder`。除了 `send` 这类终止方法之外，类中的每个方法都返回引用，而不是 `void`。

`designing/fpij/MailBuilder.java`

```java
public class MailBuilder {
  public MailBuilder from(final String address) { /* …… */; return this; }
  public MailBuilder to(final String address) { /* …… */; return this; }
  public MailBuilder subject(final String line) { /* …… */; return this; }
  public MailBuilder body(final String message) { /* …… */; return this; }
  public void send() { System.out.println("sending..."); }

  // ……
}
```

新接口使用起来噪声更少；我们摆脱了重复变量名，并能漂亮地把调用串起来：

`designing/fpij/MailBuilder.java`

```java
new MailBuilder()
  .from("build@agiledeveloper.com")
  .to("venkats@agiledeveloper.com")
  .subject("build notification")
  .body("...it sucks less...")
  .send();
```

我们从一个 `MailBuilder` 实例开始，依次在前一次调用返回的实例上串联函数调用。方法链——有些人也称它为“火车残骸”（train wreck）——会随着链条推进，把状态从一个调用传给下一个调用。终止方法，也就是这个例子中的 `send`，结束整个序列。

尽管这个设计减少了噪声，它仍然有一些缺点。`new` 关键字很突兀，会降低 API 的流畅性和可读性。这个设计也不能阻止某人保存 `new` 返回的引用，然后从这个引用继续串联调用。在后一种情况下，仍然存在前面提到的第二个坏味道：对象生命周期不清晰。此外，还有很多边界情况，例如必须确保 `from` 这类方法恰好调用一次。

我们需要进一步改进设计，让它更直观、更流畅。现在请 lambda 表达式来帮忙。

### 让 API 直观且流畅（对应原书：Making the API Intuitive and Fluent）

继续演进设计。这一次，把方法链方式与 lambda 表达式结合起来。把这个 mailer 的版本称为 `FluentMailer`。

`designing/fpij/FluentMailer.java`

```java
public class FluentMailer {
  private FluentMailer() {}

  public FluentMailer from(final String address) { /* …… */; return this; }
  public FluentMailer to(final String address) { /* …… */; return this; }
  public FluentMailer subject(final String line) { /* …… */; return this; }
  public FluentMailer body(final String message) { /* …… */; return this; }

  public static void send(final Consumer<FluentMailer> block) {
    final FluentMailer mailer = new FluentMailer();
    block.accept(mailer);
    System.out.println("sending...");
  }

  // ……
}
```

与方法链版本一样，所有非终止方法都会返回实例。此外，在这个版本中，我们把构造器设为 `private`，禁止直接创建对象。还把终止方法 `send` 设为静态方法，并让它接收一个 `Consumer` 参数。

现在，用户不会再创建实例，而是调用 `send` 并传入一段代码块。`send` 方法会创建实例，把它交给代码块；代码块返回后，`send` 再完成任何必要校验，并执行最终的发送操作。

这可能看起来有点绕，但它移除了前面讨论的坏味道。对象作用域被限制在代码块内部；从 `send` 方法返回后，引用就消失了。我们还可以在代码块内部享受流畅的方法链，而不必让刺眼的 `new` 关键字暴露出来。

下面使用这个新 API：

`designing/fpij/FluentMailer.java`

```java
FluentMailer.send(mailer ->
  mailer.from("build@agiledeveloper.com")
        .to("venkats@agiledeveloper.com")
        .subject("build notification")
        .body("...much better..."));
```

我们调用 `send` 方法，并向它传入一个 lambda 表达式。在 lambda 表达式中，会收到一个 mailer 实例，并在它上面调用期望的方法链。

这个实例的作用域非常容易看清楚：拿到它，使用它，然后返回。也正因为如此，这种方式也被称为 loan pattern（借贷模式）。

我们把一个平凡、重复的接口演进成了支持流畅接口的设计。这种设计在应用程序的许多场景中都很有用。例如，可以用它配置邮件发送器、指定数据库连接参数，或者在任何需要以受控方式在实例上构建一系列状态的地方使用它。

---

## 代码示例汇总

### 使用 `Predicate` 分离选择逻辑

```java
public static int totalAssetValues(final List<Asset> assets,
  final Predicate<Asset> assetSelector) {

  return assets.stream()
               .filter(assetSelector)
               .mapToInt(Asset::getValue)
               .sum();
}
```

### 用不同 lambda 表达式复用同一个高阶函数

```java
System.out.println("Total of all assets: " +
  totalAssetValues(assets, asset -> true));

System.out.println("Total of bonds: " +
  totalAssetValues(assets, asset -> asset.getType() == AssetType.BOND));

System.out.println("Total of stocks: " +
  totalAssetValues(assets, asset -> asset.getType() == AssetType.STOCK));
```

### 使用 `Function` 作为委托

```java
public class CalculateNAV {
  private Function<String, BigDecimal> priceFinder;

  public CalculateNAV(final Function<String, BigDecimal> aPriceFinder) {
    priceFinder = aPriceFinder;
  }

  public BigDecimal computeStockWorth(
    final String ticker, final int shares) {

    return priceFinder.apply(ticker).multiply(BigDecimal.valueOf(shares));
  }
}
```

### 使用 lambda 表达式进行轻量级打桩

```java
final CalculateNAV calculateNAV =
  new CalculateNAV(ticker -> new BigDecimal("6.01"));

BigDecimal expected = new BigDecimal("6010.00");
BigDecimal actual = calculateNAV.computeStockWorth("GOOG", 1000);
```

### 用方法引用接入真实服务

```java
final CalculateNAV calculateNav = new CalculateNAV(FinanceData::getPrice);

System.out.println(String.format("100 shares of Apple worth: $%.2f",
  calculateNav.computeStockWorth("AAPL", 100)));
```

### 使用 `andThen` 串联多个函数

```java
public void setFilters(final Function<Color, Color>... filters) {
  filter =
    Stream.of(filters)
          .reduce((filter, next) -> filter.andThen(next))
          .orElseGet(Function::identity);
}
```

### 默认方法冲突解析

```java
public class SeaPlane extends Vehicle implements FastFly, Sail {
  private int altitude;

  public void cruise() {
    System.out.print("SeaPlane::cruise currently cruise like: ");
    if (altitude > 0)
      FastFly.super.cruise();
    else
      Sail.super.cruise();
  }
}
```

### 使用 lambda 表达式创建流畅接口

```java
public static void send(final Consumer<FluentMailer> block) {
  final FluentMailer mailer = new FluentMailer();
  block.accept(mailer);
  System.out.println("sending...");
}
```

```java
FluentMailer.send(mailer ->
  mailer.from("build@agiledeveloper.com")
        .to("venkats@agiledeveloper.com")
        .subject("build notification")
        .body("...much better..."));
```

---

## 本章小结

lambda 表达式不只是一个语言特性；它们可以成为强大而轻量的设计工具。我们不必总是费力创建接口和类层次结构，而是可以在合适场景中复用函数式接口，并传递 lambda 表达式或方法引用。

这种技术可以帮助我们轻松创建委托，并在方法级别和类级别快速实现策略模式。还可以使用 lambda 表达式实现装饰器模式。通过把 lambda 表达式变成可控的工作单元，我们也能在代码中创建易读的流畅接口和配置方式。

下一章将探索 loan pattern 的一个变体：使用 lambda 表达式在管理对象生命周期时施加更强控制。

---

## 术语对照表

| 英文术语 | 中文译法 | 说明 |
|---|---|---|
| lambda expression | lambda 表达式 | 可作为函数式接口实例传递的代码块 |
| functional interface | 函数式接口 | 只包含一个抽象方法的接口 |
| method reference | 方法引用 | 对已有方法的简洁引用形式 |
| higher-order function | 高阶函数 | 接收函数作为参数或返回函数的函数 |
| separation of concerns | 关注点分离 | 把不同变化原因的逻辑拆开 |
| strategy pattern | 策略模式 | 把可变算法封装为可替换策略 |
| delegation | 委托 | 把部分职责交给另一个对象或函数完成 |
| dependency injection | 依赖注入 | 从外部提供依赖，而不是在内部创建依赖 |
| dependency inversion principle | 依赖倒置原则 | 依赖抽象而非具体实现 |
| decorator pattern | 装饰器模式 | 通过包装或组合动态添加行为 |
| default method | 默认方法 | 接口中带有实现的方法 |
| interface evolution | 接口演进 | 在不破坏既有实现的前提下扩展接口能力 |
| method chaining | 方法链 | 每次调用返回对象本身或上下文，以便继续调用 |
| fluent interface | 流畅接口 | 读起来接近自然语言、调用体验顺滑的 API |
| loan pattern | 借贷模式 | API 临时借出对象给调用方使用，并控制其生命周期 |
| DRY | 不要重复自己 | Don't Repeat Yourself，避免重复逻辑 |
| open/closed principle | 开闭原则 | 对扩展开放，对修改关闭 |
| checked exception | 受检异常 | 编译期要求声明或捕获的异常 |
| unchecked exception | 非受检异常 | 不强制声明或捕获的运行时异常 |

---

## Java API 列表

| API | 所属包 / 类型 | 本章用途 |
|---|---|---|
| `java.util.function.Predicate<T>` | 函数式接口 | 表示接收一个值并返回布尔结果的选择条件 |
| `Predicate.test(T)` | 抽象方法 | 判断元素是否满足条件 |
| `java.util.function.Function<T, R>` | 函数式接口 | 表示从输入值到输出值的转换或委托 |
| `Function.apply(T)` | 抽象方法 | 执行函数逻辑 |
| `Function.andThen(Function)` | 默认方法 | 把当前函数与后续函数串联起来 |
| `Function.identity()` | 静态方法 | 返回输入本身的恒等函数 |
| `java.util.function.Consumer<T>` | 函数式接口 | 表示消费一个值但不返回结果的操作 |
| `Consumer.accept(T)` | 抽象方法 | 执行消费操作 |
| `Stream.of(...)` | `java.util.stream.Stream` | 从可变参数创建流 |
| `Stream.reduce(...)` | `java.util.stream.Stream` | 把多个函数归约为组合后的单个函数 |
| `Stream.filter(...)` | `java.util.stream.Stream` | 使用 `Predicate` 过滤元素 |
| `Stream.mapToInt(...)` | `java.util.stream.Stream` | 把元素映射为整数流 |
| `IntStream.sum()` | `java.util.stream.IntStream` | 对整数流求和 |
| `Optional.orElse(...)` | `java.util.Optional` | 在归约结果为空时提供默认值 |
| `Optional.orElseGet(...)` | `java.util.Optional` | 在归约结果为空时延迟提供默认值 |
| `BigDecimal` | `java.math.BigDecimal` | 表示精确金融数值 |
| `Color.brighter()` | `java.awt.Color` | 示例中的变亮滤镜 |
| `Color.darker()` | `java.awt.Color` | 示例中的变暗滤镜 |
| `Scanner` | `java.util.Scanner` | 从 Web 服务响应流读取数据 |
| `URI.toURL()` | `java.net.URI` | 将 URI 转换为 URL 以打开网络流 |
| `RuntimeException` | `java.lang.RuntimeException` | 包装 checked exception 并向上层传播 |

---

## 关键概念简要解释

### 1. lambda 表达式是设计工具，而不只是语法糖

本章强调，lambda 表达式不仅可以减少代码行数，还能改变设计方式。它让策略、委托、装饰、配置等设计意图可以通过轻量函数表达，而不必总是依赖类层次结构。

### 2. 高阶函数可以分离变化点

`totalAssetValues` 的重构展示了高阶函数的典型价值：稳定逻辑保留在方法内部，可变逻辑通过 `Predicate` 参数传入。这样方法本身无需修改，就能支持“统计全部资产”“只统计债券”“只统计股票”等不同需求。

### 3. 函数式接口可以替代许多小接口

过去为了实现策略模式或委托，常常要定义新接口、实现类或匿名内部类。本章示例中直接复用 `Predicate`、`Function`、`Consumer` 等 JDK 函数式接口，减少了样板代码，也让意图更加直接。

### 4. 委托优于继承的场景更多

`CalculateNAV` 把价格查询逻辑委托给 `Function<String, BigDecimal>`。这让类不依赖具体 Web 服务实现，也让单元测试可以轻松传入 lambda 表达式进行打桩。相比继承，委托更灵活，也更容易替换行为。

### 5. `Function.andThen` 支持轻量级装饰器

相机滤镜示例展示了如何用 `andThen` 串联多个 `Function<Color, Color>`。每个滤镜都是一个独立函数，组合后形成处理链。这相当于用函数组合实现装饰器模式，避免了传统装饰器模式中大量类和接口的开销。

### 6. default 方法支撑接口演进

默认方法允许接口添加带实现的方法，而不破坏已有实现类。Java 编译器通过明确规则解析默认方法冲突：类优先于接口，子类型优先于父类型，冲突时由实现类显式消歧。

### 7. lambda 表达式可以改善 API 使用体验

`FluentMailer` 示例把对象创建和生命周期控制封装在 `send` 方法中，调用方只需提供一个 lambda 表达式配置邮件内容。这样既保留了方法链的流畅性，又避免了对象引用泄漏和生命周期不清晰的问题。

### 8. loan pattern 控制对象生命周期

loan pattern 的核心是：API 创建并“借出”一个对象给调用方使用，调用方在代码块中完成配置或操作，随后控制权回到 API，由 API 负责后续校验、发送或清理。这种模式在资源管理、配置构建和受控状态修改中都很有用。
