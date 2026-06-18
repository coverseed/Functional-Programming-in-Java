package com.coverseed.transforming;

import java.util.List;

import static com.coverseed.transforming.Person.SAMPLE_DATA;
import static java.util.stream.Collectors.averagingDouble;

public class AverageNumberOfEmailAddresses {

    public static void main(String[] args) {
        System.out.println("Average number of email addresses: " +
                SAMPLE_DATA.stream()
                        .map(Person::emailAddresses)
                        .mapToDouble(List::size)
                        .average()
                        .orElse(0));

        System.out.println("Average number of email addresses: " +
                SAMPLE_DATA.stream()
                        .mapToDouble(person -> person.emailAddresses().size())
                        .average()
                        .orElse(0));

        System.out.println("Average number of email addresses: " +
                SAMPLE_DATA.stream()
                        .collect(averagingDouble(person -> person.emailAddresses().size())));
    }

}
