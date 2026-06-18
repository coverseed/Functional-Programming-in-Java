package com.coverseed.transforming;

import java.util.Map;

import static com.coverseed.transforming.Person.SAMPLE_DATA;
import static java.util.stream.Collectors.counting;
import static java.util.stream.Collectors.groupingBy;

public class GroupingBy {

    public static void main(String[] args) {
        Map<String, Long> namesCount =
                SAMPLE_DATA.stream()
                        .collect(groupingBy(Person::firstName, counting()));

        System.out.println(namesCount);
    }

}
