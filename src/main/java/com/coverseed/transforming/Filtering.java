package com.coverseed.transforming;

import static com.coverseed.transforming.Person.SAMPLE_DATA;
import static java.util.stream.Collectors.*;

public class Filtering {

    public static void main(String[] args) {
        var lastNamesAndEmailAddressesFiltered =
                SAMPLE_DATA.stream()
                        .collect(
                                groupingBy(Person::lastName,
                                        flatMapping(person -> person.emailAddresses().stream(),
                                                filtering(address -> address.endsWith(".com"), toList()))));

        System.out.println(lastNamesAndEmailAddressesFiltered);
    }

}
