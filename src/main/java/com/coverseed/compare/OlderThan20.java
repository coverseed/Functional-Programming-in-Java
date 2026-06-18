package com.coverseed.compare;

import java.util.*;
import java.util.function.BinaryOperator;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.*;

public class OlderThan20 {

    public static void main(String[] args) {
        final List<Person> people = Arrays.asList(
                new Person("John", 20),
                new Person("Sara", 21),
                new Person("Jane", 21),
                new Person("Greg", 35));


        System.out.println("//" + "START:GROUP_BY_AGE_NAME_OUTPUT");
        Map<Integer, List<String>> nameOfPeopleByAge =
                people.stream()
                        .collect(
                                groupingBy(Person::getAge, mapping(Person::getName, toList())));
        System.out.println("People grouped by age: " + nameOfPeopleByAge);
        System.out.println("//" + "END:GROUP_BY_AGE_NAME_OUTPUT");

        // 按姓名的首字符对姓名分组，然后获取每个分组中年龄最大的人
        System.out.println("//" + "START:OLDEST_IN_EACH_LETTER_OUTPUT");
        Comparator<Person> byAge = Comparator.comparing(Person::getAge);
        Map<Character, Optional<Person>> oldestPersonOfEachLetter =
                people.stream()
                        .collect(groupingBy(person -> person.getName().charAt(0),
                                reducing(BinaryOperator.maxBy(byAge))));
        System.out.println("Oldest person of each letter:");
        System.out.println(oldestPersonOfEachLetter);
        System.out.println("//" + "END:OLDEST_IN_EACH_LETTER_OUTPUT");
    }
}
