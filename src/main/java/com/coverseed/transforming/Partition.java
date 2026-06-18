package com.coverseed.transforming;

import java.util.List;
import java.util.Map;

import static com.coverseed.transforming.Person.SAMPLE_DATA;
import static java.util.stream.Collectors.partitioningBy;

public class Partition {

    public static void main(String[] args) {
        Map<Boolean, List<Person>> thoseWithAndWithoutMultipleEmails =
                SAMPLE_DATA.stream()
                        .collect(partitioningBy(person -> person.emailAddresses().size() > 1));

        System.out.println("Number of people with at most one email address: " +
                thoseWithAndWithoutMultipleEmails.get(false).size());

        System.out.println("Number of people with multiple email addresses: " +
                thoseWithAndWithoutMultipleEmails.get(true).size());
    }

}
