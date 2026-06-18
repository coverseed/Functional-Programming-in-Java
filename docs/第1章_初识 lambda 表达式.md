# 第 1 章：初识 lambda 表达式！

> 原书章节：Chapter 1 - Hello, Lambda Expressions!  
> 译者注：本章译文由 Claude Code 辅助生成，已校对专业术语。

---

## 本章概览

本章介绍 Java 中函数式风格（functional style）的基本思想，并通过命令式风格（imperative style）与声明式风格（declarative style）的对比，说明 lambda 表达式（lambda expression）如何让代码更简洁、更易读、更容易并行化。作者还概述了函数式风格在迭代、策略封装、并发、测试和延迟求值等场景中的价值。章末简要说明了函数式接口（functional interface）与 lambda 表达式之间的关系，为后续学习 Stream 与集合处理奠定基础。

---

## 初识 lambda 表达式！（对应原书：Hello, Lambda Expressions!）

近些年来，Java 一直在快速演进，Java 8 已经成为许多组织采用的基线版本。在 Java 中，我们可以用命令式风格（imperative style）编写面向对象代码，也可以用函数式风格（functional style）编写代码，甚至可以在同一个应用中按需混合使用这两种风格。

命令式风格一直是 Java 中最流行、最常见的编码方式。虽然这种风格对开发者来说最熟悉，但它充满了偶然复杂性（accidental complexity）。越来越多的开发者正在转向 Java 中的函数式编程风格。其中一些主要原因是：一旦开发者熟悉了相关语法和范式，函数式风格代码（functional-style code）的复杂度更低，也更容易阅读和理解。

采用函数式风格后，我们日常执行的任务会变得更简单、更容易，也更有表达力。我们可以快速写出简洁、优雅、表达力强的代码，代码行数更少，错误也更少。我们不必费力弄清代码在做什么，因为它会变得显而易见、易于理解。其好处在于，我们可以专注于领域（domain）以及应用本身的固有能力，而不是试图解读代码到底做了什么。我们也可以更容易地执行策略并实现常见设计模式，而不会被冗长啰嗦的代码淹没。最终结果是，我们可以更高效地创建和交付应用。

在本书中，我们将通过程序员日常任务中的直接示例来探索函数式编程风格。在迈向这种更优雅、更适合设计与编程的风格之前，先来讨论一下为什么要从熟悉的命令式风格转变过来。

---

## 改变思考方式（对应原书：Change the Way You Think）

命令式风格是 Java 自诞生以来提供给我们的方式。在这种风格中，我们告诉 Java 希望它执行的每一个步骤，然后看着它忠实地执行这些步骤。这种方式一直能正常工作，但它有些低层次。代码往往变得冗长，我们也常常希望语言能更“聪明”一点：我们可以用声明式方式告诉它我们想要什么，而不是深入描述该如何完成。幸好，Java 现在可以帮助我们做到这一点。下面通过几个示例看看这些收益以及不同风格之间的差异。

### 习惯的写法

先从熟悉的地方开始，看看两种范式如何发挥作用。下面是一种命令式写法，用于判断给定城市集合中是否包含 Chicago。请记住，本书中的代码清单只包含代码片段（参见“如何阅读代码示例”）。

`introduction/fpij/Cities.java`

```java
boolean found = false;
for (String city : cities) {
  if (city.equals("Chicago")) {
    found = true;
    break;
  }
}

System.out.println("Found chicago?:" + found);
```

这个命令式版本充满噪声，层次也很低；它包含多个移动部件。我们先初始化一个有异味的 `boolean` 标志变量 `found`，然后遍历集合中的每个元素。如果找到目标城市，就设置这个标志并跳出循环。最后，我们打印查找结果。

### 更好的方式

作为敏锐的 Java 程序员，我们一看到这段代码，很快就会把它改写成更简洁、更易读的形式：

`introduction/fpij/Cities.java`

```java
System.out.println("Found chicago?:" + cities.contains("Chicago"));
```

这是声明式风格（declarative style）的一个示例：`contains` 方法帮助我们直接表达业务意图。

### 切实可见的改进

这个修改从几个方面改进了代码：

- 不再和可变变量（mutable variable）纠缠。
- 迭代步骤被封装在底层实现中。
- 杂乱更少。
- 更清晰，能让我们保持关注重点。
- 阻抗更小，代码更贴近业务意图（business intent）。
- 更不易出错。
- 更容易理解和维护。

### 不只是简单场景

这个例子很简单：用于检查集合中是否存在某个元素的声明式函数，在 Java 中已经存在很久了。现在想象一下，对于更高级的操作，例如解析文件、操作数据库、调用 Web 服务、编写并发程序等，我们也不必编写命令式代码。Java 如今让我们不仅能在简单场景中，而且能在整个应用中编写简洁、优雅、更不易出错的代码。

### 旧方式

再来看另一个例子。我们先定义一个价格集合，然后尝试用几种方式计算折扣后的总价。

```java
final List<Integer> prices = Arrays.asList(10, 30, 17, 20, 18, 45, 12);
```

假设我们需要对所有大于 20 美元的价格打 9 折，然后求和。先用习惯中的 Java 写法完成这个任务。

`introduction/fpij/DiscountImperative.java`

```java
double totalOfDiscountedPrices = 0.0;

for (int price : prices) {
  if (price > 20) {
    totalOfDiscountedPrices += price * 0.9;
  }
}
System.out.println("Total of discounted prices: " + totalOfDiscountedPrices);
```

这是一段熟悉的代码：我们从一个可变变量开始，用它保存折扣价格总和。然后遍历价格，选出每个大于 20 美元的价格，计算每一项的折后值，并将其加入总和。最后，打印折扣价格总和。

代码输出如下：

```text
Total of discounted prices: 67.5
```

它确实能工作，但写起来感觉并不干净。这不是我们的错；我们只是使用了当时可用的工具。但这段代码层次相当低，它遭受“基本类型偏执（primitive obsession）”之苦，也违背了单一职责原则（single-responsibility principle, SRP）。此外，它还违反了单一抽象层级原则（single level of abstraction principle, SLAP），因为它深入到了多个嵌套的细节层级。它先处理价格集合，然后对每个价格检查其值，再对每个被选中的值（嵌套三层之后）计算乘积并求和。除了不得不面对糟糕设计之外，我们这些在家办公的人还必须让这段代码远离那些有志成为程序员的孩子，否则他们可能会沮丧地叹气：“这就是你们谋生的工作？”

### 再次采用更好的方式

我们可以做得更好，而且好得多。我们的代码可以更接近需求规格（requirement specification）。这有助于缩小业务需求和实现代码之间的差距，从而进一步降低误解需求的可能性。

与其告诉 Java 创建一个可变变量并反复给它赋值，不如在更高的抽象层级（level of abstraction）上与它交流，如下面的代码所示。

`introduction/fpij/DiscountFunctional.java`

```java
final double totalOfDiscountedPrices =
  prices.stream()
        .filter(price -> price > 20)
        .mapToDouble(price -> price * 0.9)
        .sum();

System.out.println("Total of discounted prices: " + totalOfDiscountedPrices);
```

让我们把这段代码读出来：过滤出大于 20 美元的价格，将这些价格映射为折后值，然后求和。代码的流动方式与我们描述需求的逻辑一致。按照 Java 中的惯例，我们会对过长的代码行换行，并像前面的示例那样，将点号垂直对齐到方法名前。

这段代码很简洁，但我们使用了现代 Java 中的一些新事物。首先，我们在 `prices` 列表上调用了 `stream` 方法。这打开了一扇门，通向一种特殊的迭代器，它提供了大量便捷函数，后面我们会详细讨论。我们没有显式遍历 `prices` 列表，而是使用了几个特殊方法，例如 `filter` 和 `map`。不同于旧版 Java 和 Java 开发工具包（Java Development Kit, JDK）中我们习惯使用的方法，这些方法会在圆括号 `()` 内接收一个匿名函数（anonymous function），也就是一个 lambda 表达式作为参数。（我们很快会进一步探索这一点。）我们调用 `sum` 方法来计算 `mapToDouble` 结果的总和；`sum` 是一种特殊形式的 `reduce` 操作，而 `mapToDouble` 是一种特殊形式的 `map` 方法。

循环被隐藏起来了，就像它被隐藏在 `contains` 方法之下一样。不过，`map` 方法（以及 `filter` 方法）更加复杂。对于 `prices` 列表中每个通过过滤器的价格，`mapToDouble` 方法都会调用所提供的 lambda 表达式，将给定价格转换为折后价格。`sum` 方法作为一个 `reduce` 操作，会把转换后的值相加并给出最终结果。

这个版本的输出如下：

```text
Total of discounted prices: 67.5
```

### 改进之处

与习惯写法相比，你可以看到几个改进：

- 组合得很好，不杂乱。
- 摆脱了低层次操作。
- 更容易增强或修改逻辑。
- 迭代由方法库控制。
- 更高效；循环具备惰性求值（lazy evaluation）特性。
- 在需要时更容易并行化。

后面我们会讨论 Java 如何提供这些改进。

### lambda 前来救援

lambda 是匿名函数，它是让我们摆脱命令式编程麻烦的函数式关键。不同于属于某个类的方法，lambda 是独立函数（free-standing function），可以在方法内部创建。通过改变编程方式并使用 lambda，我们可以写出不仅优雅、简洁，而且更不易出错的代码；这样的代码也更高效，更容易优化、增强和并行化。

---

## 函数式风格代码的巨大收益（对应原书：The Big Gains of Functional-Style Code）

函数式风格代码拥有更高的信噪比（signal-to-noise ratio）：我们写的代码行数更少，但每一行或每个表达式都完成了更多事情。与命令式风格版本相比，函数式风格版本为我们带来了很多收益：

- 我们避免了变量的显式修改（explicit mutation）或重新赋值（reassignment）。这些操作经常是 bug 的来源，也会让代码难以并发化。在命令式版本中，我们在循环内反复设置 `totalOfDiscountedPrices` 变量；而在函数式风格版本中，我们的代码没有显式修改。修改越少，代码中的错误就越少。

- 函数式版本可以很容易地并行化。如果计算非常耗时，我们可以轻松地对列表中的每个元素并发执行计算。如果并行化命令式版本，就必须担心对 `totalOfDiscountedPrices` 变量的并发修改。而在函数式版本中，我们只有在变量“完全烘焙成熟”之后才访问它，这就消除了线程安全方面的顾虑。

- 代码更有表达力。我们不再通过多个步骤来传达意图——创建一个初始哑值、遍历价格、把折后值加入变量，等等。相反，我们只是要求列表的 `map` 方法返回另一个包含折后值的列表，并对它们求和。

- 函数式风格版本更简洁；它用更少的代码行完成了同样的结果。更简洁的代码意味着要写的代码更少、要读的代码更少、要维护的代码也更少——参见“简洁是否只是意味着代码更少？”。

- 函数式风格版本更直观：代码读起来更像我们陈述问题的方式；一旦熟悉语法，它也更容易理解。`map` 方法会将给定函数（用于计算折扣）应用到集合中的每个元素，并生成结果集合，正如原书随后的图示所示。

有了 lambda 表达式的支持，我们就能在 Java 中充分运用函数式编程风格的力量。如果拥抱这种风格，我们就能写出更有表达力、更简洁、可变性更少、错误也更少的代码。

Java 的关键优势之一一直是它对面向对象范式（object-oriented paradigm）的支持。函数式风格并不反对面向对象编程（object-oriented programming, OOP）。真正的范式转变（paradigm shift）是从命令式编程转向声明式编程。借助现代 Java，我们现在可以非常有效地混合使用函数式和 OO 编程风格。我们可以继续使用 OOP 风格来建模领域实体、实体状态以及它们之间的关系。同时，我们还可以把行为或状态转换、业务工作流以及数据处理建模为一系列函数，并形成函数组合（function composition）。

> 💡 **Joe 问：简洁是否只是意味着代码更少？**  
> 简洁意味着短小、没有噪声，并且被提炼到能有效传达意图的本质。它的收益非常深远。  
> 编写代码就像把食材放在一起；让代码变得简洁，就像把这些食材熬成酱汁。写出简洁代码往往需要更多努力。需要阅读的代码更少，但有效的代码应该是一目了然的。一个短小却难以理解或隐藏细节的代码清单，只是晦涩简短，而不是简洁。  
> 简洁代码有助于设计敏捷性（design agility），也更少繁文缛节。这意味着我们可以快速尝试设计想法；如果想法可行就继续推进，如果变糟就及时转向。

---

## 为什么要用函数式风格编写代码？（对应原书：Why Code in the Functional Style?）

我们已经看到了函数式编程风格的一般收益，但这种新风格值得学习吗？我们应该期待边际改进，还是会出现根本性的改变？在投入时间和精力之前，这些都是需要回答的真实问题。

编写 Java 代码并不难；语法很简单。我们已经非常熟悉并习惯了各种库及其 API。真正让我们吃力的，是编写和维护典型 Java 企业应用所需的工作量。

我们必须确保团队中的程序员在正确的时机关闭数据库连接，确保他们没有持有事务超过必要时间，确保他们在合适的层级妥善处理异常，确保他们正确地获取和释放锁……这样的清单还可以继续列下去。

这些事情单独看起来也许都不算什么大问题。但当它们与领域的固有复杂性（inherent complexity）结合在一起时，事情就会变得令人不堪重负、费时费力，而且难以维护。

如果我们可以把每一项决策都封装到能很好管理这些约束的小段代码中，会怎么样？那样我们就不必持续花费时间、精力和能量来执行策略。这将是巨大的收益，也会带来更低的认知负担（cognitive load）。下面看看函数式风格如何帮上忙。

### 强化版迭代

我们经常编写迭代来处理对象列表，以及处理集合和映射。Java 中我们习惯使用的迭代器虽然熟悉、原始，但并不简单。使用它们不仅需要写好几行代码，而且还很难组合。

我们如何遍历集合并打印每个元素？可以使用 `for` 循环。如何从集合中选择某些元素？还是用同一个 `for` 循环，不过还得引入一些额外的可变变量来支持这个操作。选出这些值之后，又如何把结果归约为单个值，例如最小值、最大值或平均值？更多循环，更多可变变量。

这就像是“万事通式的迭代”，却样样都不精。Java 如今为各种操作提供了专门的内部迭代器（internal iterator）：一个用于简单循环，一个用于映射数据值，一个用于过滤出选定值，一个用于归约，还有若干便捷函数用于选取最小值、最大值、平均值等。此外，这些操作很容易组合，因此我们可以组合多种操作，用更少的代码、更轻松地实现业务逻辑。完成之后，代码也更容易理解，因为它会按照问题描述中的顺序自然流动。我们将在第 2 章“使用集合”以及全书后续内容中看到多个示例。

### 执行策略

策略主导着企业应用。例如，我们可能必须确保某个操作具备适当的安全凭据；也可能必须确保事务快速运行并正确更新审计跟踪。这些任务通常会变成普通的服务层代码，如下面的伪代码形式所示：

```java
Transaction transaction = getFromTransactionFactory();

//... 在事务中运行的操作 ...

checkProgressAndCommitOrRollbackTransaction();
UpdateAuditTrail();
```

这种方式有两个问题。首先，它通常会导致重复劳动，进而增加维护成本。其次，很容易忘记应用代码中可能抛出的异常，从而危及事务生命周期以及审计跟踪的更新。我们可以实现一个正确的 `try` 和 `finally` 块，但每当有人触碰这段代码时，我们都必须重新确认它没有被破坏。

另一种做法是去掉工厂，并把代码反转过来。我们不再接收一个事务，而是把处理代码发送给一个管理良好的函数，如下所示（伪代码）：

```java
runWithinTransaction((Transaction transaction) -> {
  //... 在事务中运行的操作 ...
});
```

这是一个很小的步骤，却能带来巨大的节省。检查状态和更新审计跟踪的策略，被抽象并封装在 `runWithinTransaction` 方法中。我们向这个方法发送一段需要在事务上下文中运行的代码。我们不再需要担心忘记执行这些步骤，也不必担心异常是否被妥善处理。负责执行策略的函数会处理这一切。

我们将在第 6 章“处理资源”中介绍如何使用 lambda 表达式执行这类策略。

### 扩展策略

策略似乎总是在我们周围不断增长。除了执行策略之外，企业应用还需要能够扩展策略。基于某些配置信息，我们可能必须添加或移除一系列操作，而这些操作又可能需要在某个模块的核心逻辑执行之前进行处理。这是 Java 中的常见任务，但它需要大量预先思考和设计。

可扩展性的机制通常是一个或多个接口。我们可以仔细设计这些接口以及实现它们的类层次结构。结果也许有效，但这项工作可能会留下许多需要维护的接口和类。设计很容易变得重量级且难以维护，从而危及我们最初追求的可扩展性目标。

还有一种替代方案：函数式接口和 lambda 表达式。它们让我们可以设计可扩展的策略。这样，我们不会被迫创建额外接口，也不必遵循某个方法名；相反，我们可以专注于希望提供的核心行为，正如后文“使用 lambda 表达式进行装饰”中将看到的那样。

### 无忧并发

一个大型应用即将到达交付里程碑时，突然暴露出严重的性能问题。团队很快发现，瓶颈出现在应用中那个巨大的模块里，该模块涉及处理大量数据。团队中有人建议，如果能更有效地利用可用的多核处理器，就可以提升性能。但如果这个巨型模块像典型的旧式 Java 代码那样，这个建议带来的兴奋很可能很快消退。

团队很快意识到，把这个巨型模块的代码从顺序版本转换为并发版本，需要付出大量努力，会制造额外复杂性，并为许多多线程相关 bug 打开大门。有没有更简单的方式获得更好性能？

如果顺序代码和并发代码之间没有差异，而顺序运行还是并发运行的区别，只是清楚表达我们意图时拨动的一个开关，那会怎么样？

这听起来也许只有在纳尼亚才可能发生，但如果我们以函数式纯度（functional purity）开发模块，它就是真实可行的。内部迭代器和函数式风格移除了轻松并行化的最后一道障碍。JDK 库的设计使得串行执行与并行执行之间的切换，只需要做一个很小、明确且不突兀的代码修改。我们将在“迈向并行化”中看到这一点。

### 讲述故事

业务想要什么与代码如何实现它之间的转换，会丢失太多信息。差距越大，出错机会就越高，维护成本也越高。如果代码读起来更像业务描述问题的方式，它就更容易阅读，更容易与业务人员讨论，也更容易演进以满足不断变化的需求。

例如，你听到业务这样说：“获取所有股票代码的价格，找出价格低于 500 美元的那些，然后只对符合条件的股票计算资产净值总和。”利用现有的新设施，我们可以写出类似下面的代码：

```java
tickers.stream()
  .map(StockUtil::getprice)
  .filter(StockUtil::priceIsLessThan500)
  .sum()
```

这里几乎没有什么会在转换中丢失，因为需要转换的内容并不多。这就是函数组合在发挥作用。我们将在本书中看到更多相关内容，尤其是在第 9 章“使用 lambda 表达式组合函数”中。

### 分离关注点

应用中的一个常见需求，是将核心计算与这些计算所依赖的细粒度逻辑分离开来。例如，一个订单处理系统可能希望根据交易来源应用不同的税费计算。把税费计算逻辑与其余处理逻辑分离，有助于我们创建更可复用、更可扩展的代码。

在 OOP 中，我们称之为关注点分离（separation of concerns），并且通常使用策略模式来解决。这个工作通常涉及创建一个或多个接口，以及一组实现这些接口的类。

现在，我们可以用少得多的代码实现同样的目标。我们也可以非常快速地尝试设计想法，而不会被必须先铺设好的代码层次结构拖住。我们将在“使用 lambda 表达式分离关注点”中介绍如何创建这种模式，并使用轻量级函数分离关注点。

### 延迟求值

创建企业应用时，我们可能必须与 Web 服务交互、调用数据库、处理 XML……这样的清单还很长。有许多操作我们必须执行，但并非所有操作在所有时候都是必要的。避免某些操作，或者至少推迟那些尚不必执行的操作，是提升性能以及应用启动时间或响应时间的最简单方法之一。

这是一个简单的目标，但如果使用纯 OOP 方法，实现起来可能很困难。例如，为了推迟重量级对象的初始化，我们不得不处理对象引用和 `null` 检查。

另一种做法是使用新的 `Optional` 类及其提供的函数式风格 API，从而尽量减少我们的工作量，并让意图更明确。我们将在“延迟初始化”中看到这一点。

### 提高可测试性

移动部件较少的代码，出问题的地方通常也更少。函数式风格代码本质上更能抵御变化，所需测试工作量也相对更少。

此外，正如我们将在第 5 章“使用 lambda 表达式进行设计”和第 6 章“处理资源”中看到的那样，lambda 表达式可以充当轻量级 mock 或 stub，也可以帮助创建表达力很强的异常测试。lambda 表达式还可以成为极好的测试辅助工具。一组通用测试用例可以接收并执行 lambda 表达式。测试可以捕获需要回归测试的行为本质。同时，传入的 lambda 表达式可以作为需要执行的不同实现变体。

JDK 自身包含的自动化测试就是很好的示例。这些测试展示了 lambda 表达式如何帮助参数化测试用例中的关键行为；例如，它们有助于将测试组合成“为结果创建一个容器”，然后“断言一些参数化的后置条件”。

我们已经讨论了函数式风格如何帮助我们写出质量更好的代码，也讨论了它如何优雅地解决许多常见应用开发挑战。这意味着，只要遵循一些准则，我们就能以更少的工作量、更少的错误，更快地创建应用。下面将讨论这些准则。

---

## 演进，而非革命（对应原书：Evolution, Not Revolution）

要获得函数式风格的收益，我们不必切换到另一门语言；只需要改变使用 Java 的方式。

C++、Java 和 C# 这类语言起初都支持命令式编程和面向对象编程。现在，这些语言也都拥抱了函数式编程风格。我们已经看过这两种风格的示例，并讨论了从函数式风格中获得的收益。接下来看看一些关键概念和实践，它们会帮助我们采用这种新风格。

Java 语言团队投入了大量时间和精力，将函数式能力（functional capabilities）带入语言和 JDK。为了获得这些收益，我们必须掌握几个新概念。如果遵循一些准则，就能改进我们的代码：

- 采用声明式风格。
- 推崇不可变性（immutability）。
- 避免副作用（side effect）。
- 优先使用表达式而不是语句。
- 使用高阶函数（higher-order function）进行设计。

下面快速看看这些实践。

### 采用声明式风格

我们熟悉的命令式风格，其核心是可变性（mutability）和命令驱动式编程。我们创建变量或对象，并在过程中修改它们的状态。我们还提供要执行的详细命令或指令，例如创建循环索引、递增其值、检查是否已经到达末尾、更新数组的第 n 个元素等。过去，由于工具性质和硬件限制，以这种方式编程是合理的。

前面我们看到，在集合上以声明式方式使用 `contains` 方法，比命令式风格容易得多。所有辛苦工作和较低层次的细节都被移入库函数中，我们不必再处理它们。如果一切都能这么简单，我们当然更愿意用这种方式完成。不可变性和声明式编程是函数式编程风格的本质，而 Java 如今已经让它们变得相当易于采用。

### 推崇不可变性

可变代码有许多移动部件。变化的东西越多，组件就越容易损坏，错误也越容易潜入。多个变量不断变化的代码难以理解，也难以并行化。不可变性从根本上消除了这些问题。

Java 支持不可变性，但不会强制它——不过我们可以强制自己做到。我们需要改变修改对象状态的旧习惯。只要可能，就必须使用不可变对象。

在声明变量、字段和参数时，应倾向于将它们声明为 `final`，遵循 Joshua Bloch 在《Effective Java》[Blo18] 中的明智建议：“把对象视为不可变对象。”

创建对象时，应推崇不可变对象，例如 `String` 类。处理集合时，可以使用 `List.of()` 这样的函数，或者使用 `Collections` 类的 `unmodifiableList` 方法，创建不可变或不可修改的集合。

通过避免可变性，我们可以创建纯函数（pure function），也就是没有副作用的函数。

### 避免副作用

设想编写一段代码，到 Web 上获取股票价格，然后更新一个共享变量。如果有许多价格需要获取，我们就被迫顺序运行这些耗时操作。如果转而使用多线程，就必须承担线程和同步问题，以防止竞态条件。最终结果要么是应用性能糟糕，要么是为了管理多个线程而睡不好觉。只要移除副作用，我们就可以彻底消除这些问题。

没有副作用的函数遵守不可变性，不会修改其输入，也不会修改它能触及的任何东西。这些函数更容易理解，错误更少，也更容易优化。没有副作用也就消除了竞态条件或同时更新方面的顾虑。因此，我们还可以轻松并行化这类函数的执行，正如将在“迈向并行化”中看到的那样。

### 优先使用表达式而不是语句

语句很固执，会迫使我们进行修改。表达式则推崇不可变性和函数组合。例如，我们最初使用 `for` 语句来计算折扣价格总和。这个版本鼓励修改，也导致代码冗长。当切换到使用 `map` 和 `sum` 方法的、更有表达力的声明式版本后，由于这些方法是表达式，我们避免了修改，并且能够链接或组合函数。

最好在代码中更多地使用表达式进行设计，而不是依赖语句。这会让代码更简洁，也更容易理解。代码会按逻辑流动，顺序与我们陈述问题的顺序一致。如果问题发生变化，简洁版本也更容易修改。

### 使用高阶函数进行设计

不同于 Haskell 等强制不可变性的函数式编程语言，Java 允许我们随意修改变量。从这个角度看，Java 不是、也永远不会是一门纯函数式编程语言。不过，我们可以通过使用高阶函数（higher-order function），在 Java 中编写函数式风格代码。

高阶函数把复用概念提升到下一个层级。我们不再只依赖对象和类来促进复用；借助高阶函数，我们可以轻松复用小型、聚焦、内聚且编写良好的函数。

在 OOP 中，我们习惯于把对象传给方法，在方法内创建对象，并从方法中返回对象。高阶函数之于函数，就像方法之于对象。借助高阶函数，我们可以做到以下几点：

- 将函数传给函数。
- 在函数中创建函数。
- 从函数中返回函数。

我们已经看到了把一个函数传给另一个函数的示例，后面还会看到创建和返回函数的示例。现在再看一次“把函数传给函数”的例子。

```java
prices.stream()
      .filter(price -> price > 20)
      .mapToDouble(price -> price * 0.9)
      .sum();
```

在这个例子中，我们把函数 `price -> price * 0.9` 作为参数发送给 `mapToDouble`。被传递的函数是在调用高阶函数 `mapToDouble` 的位置即时创建的。通常，一个函数包含函数体、名称、参数列表和返回类型。这里即时创建的函数包含一个参数列表，后跟一个箭头（`->`），再后面是一个短函数体。这里的参数类型可以由 Java 编译器推断，返回类型也是隐式的。这个函数是匿名的；它没有名称。与其称它们为匿名函数，我们称它们为 lambda 表达式。

传递匿名函数在 Java 中并不是一个完全陌生的概念；我们已经习惯传递匿名类实例。如果匿名类只有一个方法，我们过去仍然必须经历创建一个类（尽管是匿名的）并实例化它的繁文缛节。现在，借助 lambda 表达式，我们可以在 Java 中享受轻量级语法。此外，我们已经习惯用对象抽象概念；现在，可以把它与使用 lambda 表达式抽象行为结合起来。

使用这种编程风格设计应用需要重新思考。我们必须调整已经被命令式思维深深影响的大脑，转而以函数式方式思考。一开始这可能显得有些困难，但我们很快就会习惯，并且可以在继续前进时把那些“不函数式”的 API 远远甩在身后。

现在切换一下视角，看看 Java 如何处理 lambda 表达式。我们习惯于把对象传给方法，但现在可以存储函数并传递它们。下面看看 Java 接受函数作为参数背后的魔法。

---

## 加一点语法糖（对应原书：A Little Sugar to Sweeten）

我们本可以用 Java 中已有的机制实现所有这些思想，但 lambda 表达式移除了繁文缛节，并通过增加一点语法糖（syntax sugar）让我们的工作更轻松。这很快会转化为更快创建的代码，也让我们更容易表达自己的想法。

过去，我们使用过许多只有单个方法的接口：`Runnable`、`Callable`、`Comparable` 等。这些接口在 JDK 库中很常见，而且经常出现在只期望一个函数的地方。由于函数式接口提供了巧妙的语法糖，所有这些期望单方法接口的现有库方法，现在都可以接受轻量级函数。

函数式接口是只有一个抽象的、未实现方法的接口。再想想 `Runnable`、`Callable`、`Comparable` 等单方法接口，它们都符合这个定义。现代 JDK 中有更多这种类型的接口：`Function`、`Predicate`、`Consumer`、`Supplier` 等（函数式接口入门集的摘要参见附录 1）。函数式接口还可以拥有零个或多个静态方法（static method）和 default 方法（default method），这些方法直接在接口中实现。

我们可以用 `@FunctionalInterface` 注解标记函数式接口。编译器并不要求这个注解，但它有助于明确表达接口的用途。此外，如果用这个注解标记某个接口，编译器就会强制检查该接口是否符合函数式接口的规则。

如果一个方法接受函数式接口作为参数，那么我们可以传入以下任意一种内容：

- 一个匿名内部类，这是旧式写法（但为什么还要这么做呢？）。
- 一个 lambda 表达式，就像前面调用 `map` 方法时那样。
- 一个方法引用（method reference）或构造器引用（constructor reference）（后面会看到）。

如果某个方法的对应参数是对函数式接口的引用，那么编译器会欣然接受 lambda 表达式或方法/构造器引用作为实参。

当我们把 lambda 表达式传给方法时，编译器会把这个 lambda 表达式转换成适当函数式接口的实例。这种转换并不只是就地生成一个内部类。该实例的合成方法会符合与参数对应的函数式接口的抽象方法。例如，`map` 方法接受函数式接口 `Function<T, R>` 作为参数。在调用 `map` 方法时，Java 编译器会合成它，正如原书中的图示所示。

lambda 表达式的参数必须与接口抽象方法的参数匹配。这个合成方法会返回 lambda 表达式的结果。如果返回类型与抽象方法的返回类型不直接匹配，合成方法可能会把返回值转换为合适的可赋值类型。

我们快速了解了 lambda 表达式如何作为参数传递给方法。下面简要回顾本章内容，然后继续探索 lambda 表达式。

---

## 代码示例

本章代码示例已在对应上下文中保留。为便于查阅，下面按出现顺序汇总。

`introduction/fpij/Cities.java`

```java
boolean found = false;
for (String city : cities) {
  if (city.equals("Chicago")) {
    found = true;
    break;
  }
}

System.out.println("Found chicago?:" + found);
```

`introduction/fpij/Cities.java`

```java
System.out.println("Found chicago?:" + cities.contains("Chicago"));
```

```java
final List<Integer> prices = Arrays.asList(10, 30, 17, 20, 18, 45, 12);
```

`introduction/fpij/DiscountImperative.java`

```java
double totalOfDiscountedPrices = 0.0;

for (int price : prices) {
  if (price > 20) {
    totalOfDiscountedPrices += price * 0.9;
  }
}
System.out.println("Total of discounted prices: " + totalOfDiscountedPrices);
```

```text
Total of discounted prices: 67.5
```

`introduction/fpij/DiscountFunctional.java`

```java
final double totalOfDiscountedPrices =
  prices.stream()
        .filter(price -> price > 20)
        .mapToDouble(price -> price * 0.9)
        .sum();

System.out.println("Total of discounted prices: " + totalOfDiscountedPrices);
```

```text
Total of discounted prices: 67.5
```

```java
Transaction transaction = getFromTransactionFactory();

//... 在事务中运行的操作 ...

checkProgressAndCommitOrRollbackTransaction();
UpdateAuditTrail();
```

```java
runWithinTransaction((Transaction transaction) -> {
  //... 在事务中运行的操作 ...
});
```

```java
tickers.stream()
  .map(StockUtil::getprice)
  .filter(StockUtil::priceIsLessThan500)
  .sum()
```

```java
prices.stream()
      .filter(price -> price > 20)
      .mapToDouble(price -> price * 0.9)
      .sum();
```

---

## 本章小结

现代 Java 是一个全新的世界。现在，我们可以使用高阶函数，以优雅、流畅的函数式风格编程。这可以带来更简洁的代码，错误更少，也更容易理解、维护和并行化。Java 编译器会施展它的魔法，让我们能够在期望函数式接口的地方传入 lambda 表达式或方法引用。

现在，我们已经准备好深入探索 lambda 表达式以及经过精心调整、能够与 lambda 表达式协同工作的 JDK 库。下一章将从最基础的编程任务之一开始：使用集合。

---

## 术语对照表

| 英文术语 | 中文译名 | 说明 |
|---------|---------|------|
| lambda expression | lambda 表达式 | Java 中表示匿名函数的轻量级语法 |
| functional style | 函数式风格 | 强调声明式表达、不可变性和函数组合的编程风格 |
| imperative style | 命令式风格 | 通过逐步指令和状态修改描述计算过程的传统风格 |
| declarative style | 声明式风格 | 描述“要什么”而非“怎么做”的编码方式 |
| functional-style code | 函数式风格代码 | 采用函数式风格编写的代码 |
| accidental complexity | 偶然复杂性 | 由实现方式或工具限制引入的非业务本质复杂性 |
| mutable variable | 可变变量 | 值会在程序执行过程中改变的变量 |
| primitive obsession | 基本类型偏执 | 过度依赖基本类型表达领域概念的设计异味 |
| single-responsibility principle | 单一职责原则 | 一个模块或代码单元应只承担一种职责 |
| single level of abstraction principle | 单一抽象层级原则 | 同一段代码应保持一致的抽象层级 |
| lazy evaluation | 惰性求值 | 推迟计算直到真正需要结果时再执行 |
| signal-to-noise ratio | 信噪比 | 代码中有效意图与语法噪声的比例 |
| object-oriented programming | 面向对象编程 | 以对象、状态和关系建模系统的编程方式 |
| paradigm shift | 范式转变 | 从一种编程思维方式切换到另一种 |
| function composition | 函数组合 | 将多个函数连接起来形成处理流程 |
| internal iterator | 内部迭代器 | 由库控制迭代过程的迭代机制 |
| policy | 策略 | 企业应用中需要统一执行或扩展的规则与约束 |
| functional interface | 函数式接口 | 只有一个抽象方法的接口，可作为 lambda 表达式目标类型 |
| functional purity | 函数式纯度 | 避免副作用、便于推理和并行化的函数式特性 |
| separation of concerns | 关注点分离 | 将不同职责或变化点拆分开来的设计原则 |
| immutability | 不可变性 | 对象或数据创建后不再被修改的性质 |
| side effect | 副作用 | 函数除返回值外对外部状态产生的影响 |
| pure function | 纯函数 | 没有副作用、相同输入总产生相同输出的函数 |
| higher-order function | 高阶函数 | 接收函数作为参数、创建函数或返回函数的函数 |
| method reference | 方法引用 | 使用 `ClassName::methodName` 等形式引用已有方法 |
| constructor reference | 构造器引用 | 使用引用语法指向构造器的表达方式 |
| syntax sugar | 语法糖 | 不增加本质能力但让代码更简洁易写的语法 |
| default method | default 方法 | Java 接口中带默认实现的方法 |

---

## 本章涉及的 Java API

- [`java.util.List`](https://docs.oracle.com/en/java/javase/18/docs/api/java.base/java/util/List.html)
- [`java.util.Arrays`](https://docs.oracle.com/en/java/javase/18/docs/api/java.base/java/util/Arrays.html)
- [`java.util.Collection`](https://docs.oracle.com/en/java/javase/18/docs/api/java.base/java/util/Collection.html)
- [`java.util.Collections`](https://docs.oracle.com/en/java/javase/18/docs/api/java.base/java/util/Collections.html)
- [`java.util.Optional`](https://docs.oracle.com/en/java/javase/18/docs/api/java.base/java/util/Optional.html)
- [`java.util.stream.Stream`](https://docs.oracle.com/en/java/javase/18/docs/api/java.base/java/util/stream/Stream.html)
- [`java.lang.String`](https://docs.oracle.com/en/java/javase/18/docs/api/java.base/java/lang/String.html)
- [`java.lang.Runnable`](https://docs.oracle.com/en/java/javase/18/docs/api/java.base/java/lang/Runnable.html)
- [`java.util.concurrent.Callable`](https://docs.oracle.com/en/java/javase/18/docs/api/java.base/java/util/concurrent/Callable.html)
- [`java.lang.Comparable`](https://docs.oracle.com/en/java/javase/18/docs/api/java.base/java/lang/Comparable.html)
- [`java.util.function.Function`](https://docs.oracle.com/en/java/javase/18/docs/api/java.base/java/util/function/Function.html)
- [`java.util.function.Predicate`](https://docs.oracle.com/en/java/javase/18/docs/api/java.base/java/util/function/Predicate.html)
- [`java.util.function.Consumer`](https://docs.oracle.com/en/java/javase/18/docs/api/java.base/java/util/function/Consumer.html)
- [`java.util.function.Supplier`](https://docs.oracle.com/en/java/javase/18/docs/api/java.base/java/util/function/Supplier.html)
- [`java.lang.FunctionalInterface`](https://docs.oracle.com/en/java/javase/18/docs/api/java.base/java/lang/FunctionalInterface.html)

---

## 本章关键概念简要解释

- **lambda 表达式**：Java 中用于表示匿名函数的轻量级语法，可作为函数式接口的实例传递。
- **函数式风格**：用声明式表达、不可变数据、无副作用函数和函数组合来降低复杂度。
- **高阶函数**：能够接收函数、创建函数或返回函数的函数，是函数式复用和抽象行为的核心机制。
