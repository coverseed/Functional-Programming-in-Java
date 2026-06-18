package com.coverseed.designing;

import java.awt.*;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;

/**
 * 使用 lambda 表达式进行装饰
 */
@SuppressWarnings("unchecked")
public class Camera {

    private Function<Color, Color> filter;

    public Color capture(final Color inputColor) {
        final Color processedColor = filter.apply(inputColor);
        // ... 对颜色进行更多处理...
        return processedColor;
    }

    //... 其他使用滤镜的功能函数 ...

    public void setFilters(final Function<Color, Color>... filters) {
//        filter = Stream.of(filters)
//                .reduce((filter, next) -> filter.andThen(next))
//                .orElse(color -> color);

        filter =
                Stream.of(filters)
                        .reduce((filter, next) -> filter.andThen(next))
                        .orElseGet(Function::identity);
    }

    public Camera() {
        setFilters();
    }

    public static void main(final String[] args) {
        final Camera camera = new Camera();
        final Consumer<String> printCaptured = (filterInfo) ->
                System.out.println(String.format("使用 %s: %s", filterInfo,
                        camera.capture(new Color(200, 100, 200))));

        System.out.println("//" + "开始:无滤镜输出");
        printCaptured.accept("无滤镜");
        System.out.println("//" + "结束:无滤镜输出");

        System.out.println("//" + "开始:变亮滤镜输出");
        camera.setFilters(Color::brighter);
        printCaptured.accept("变亮滤镜");
        System.out.println("//" + "结束:变亮滤镜输出");

        System.out.println("//" + "开始:变暗滤镜输出");
        camera.setFilters(Color::darker);
        printCaptured.accept("变暗滤镜");
        System.out.println("//" + "结束:变暗滤镜输出");

        System.out.println("//" + "开始:组合滤镜输出");
        camera.setFilters(Color::brighter, Color::darker);
        printCaptured.accept("组合滤镜");
        System.out.println("//" + "结束:组合滤镜输出");
    }

}
