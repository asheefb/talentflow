package com.asheef.talentflow.utils;

import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Order;

import java.util.ArrayList;
import java.util.List;

public class SortUtil {

    public static List<Order> getSortValues(String[] sort) {
        List<Order> orders = new ArrayList<>();

        try {
            if (sort[0].contains(",")) {
                for (String sortOrder : sort) {
                    String[] _sort = sortOrder.split(",");

                    orders.add(new Order(getSortDirection(_sort[1]), _sort[0]));
                }
            } else
                orders.add(new Order(getSortDirection(sort[1]), sort[0]));
        } catch (Exception ex) {
            return orders;
        }

        return orders;
    }

    private static Sort.Direction getSortDirection(String direction) {
        if (direction.equals("asc"))
            return Sort.Direction.ASC;
        else if (direction.equals("desc"))
            return Sort.Direction.DESC;

        return Sort.Direction.ASC;
    }
}
