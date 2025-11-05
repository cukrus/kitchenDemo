package net.cukrus.demo.kitchen.e2e;

import net.cukrus.demo.kitchen.model.KitchenAction;
import net.cukrus.demo.kitchen.model.OrderAction;
import net.cukrus.demo.kitchen.model.OrderDto;
import net.cukrus.demo.kitchen.model.StorageTarget;
import net.cukrus.demo.kitchen.model.Temperature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * End-to-end integration test for order flow: place -> pickup -> audit verification.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class OrderProcessingE2ETest {
    private static final long SLEEP_RATE = 25;
    private static final ParameterizedTypeReference<List<OrderAction>> ACTION_LIST_TYPE_REF = new ParameterizedTypeReference<>() {};

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    private String baseUrl() {
        return "http://localhost:" + port;
    }

    private String baseUrlAppend(String append) {
        return baseUrl() + append;
    }

    @Test
    @DisplayName("Place and pickup orders successfully and verify audit actions via REST api")
    void placeAndPickupOrders() {
        List<TestableOrderAction> expectedLedger = new ArrayList<>();
        OrderDto[] cold = generateOrders(10, "cold", Temperature.COLD);
        OrderDto[] hot = generateOrders(10, "hot", Temperature.HOT);
        OrderDto[] room = generateOrders(10, "room", Temperature.ROOM);

        // place 8 cold orders
        IntStream.range(0, 6).forEach(i -> {
            placeOrderAndAssertOkResponse(cold[i], expectedLedger, StorageTarget.COOLER);
            sleep();
        });
        IntStream.range(6, 8).forEach(i -> {
            placeOrderAndAssertOkResponse(cold[i], expectedLedger, StorageTarget.SHELF);
            sleep();
        });
        // now coldStore[cold1...6](6/6), hotStore[](0/6) and roomStore[cold7, cold8](2/12)

        // place 8 hot orders
        IntStream.range(0, 6).forEach(i -> {
            placeOrderAndAssertOkResponse(hot[i], expectedLedger, StorageTarget.HEATER);
            sleep();
        });
        IntStream.range(6, 8).forEach(i -> {
            placeOrderAndAssertOkResponse(hot[i], expectedLedger, StorageTarget.SHELF);
            sleep();
        });
        // now coldStore[cold1...6](6/6), hotStore[hot1...6](6/6) and roomStore[cold7...8, hot7...8](4/12)

        // place 8 room orders
        IntStream.range(0, 8).forEach(i -> {
            placeOrderAndAssertOkResponse(room[i], expectedLedger, StorageTarget.SHELF);
            sleep();
        });
        // now coldStore[cold1...6](6/6), hotStore[hot1...6](6/6) and roomStore[cold7...8, hot7...8, room1...8](12/12)

        executeJoining(this::sleep,
                // pickup cold6
                () -> pickupOrderAndAssertOkResponse(cold[5], expectedLedger, StorageTarget.COOLER),
                // now coldStore[cold1...5](5/6), hotStore[hot1...6](6/6) and roomStore[cold7...8, hot7...8, room1...8](12/12)

                // place cold9
                () -> placeOrderAndAssertOkResponse(cold[8], expectedLedger, StorageTarget.COOLER),
                // now coldStore[cold1...5, cold9](6/6), hotStore[hot1...6](6/6) and roomStore[cold7...8, hot7...8, room1...8](12/12)

                // place room9
                () -> placeOrderAndAssertOkResponse(room[8], expectedLedger, StorageTarget.SHELF,
                        new TestableOrderAction(cold[6].id(), KitchenAction.DISCARD, StorageTarget.SHELF)),
                // should have discarded cold7
                // now coldStore[cold1...5, cold9](6/6), hotStore[hot1...6](6/6) and roomStore[cold8, hot7...8, room1...9](12/12)

                // pickup hot1
                () -> pickupOrderAndAssertOkResponse(hot[0], expectedLedger, StorageTarget.HEATER),
                // now coldStore[cold1...5, cold9](6/6), hotStore[hot2...6](5/6) and roomStore[cold8, hot7...8, room1...9](12/12)

                // place hot9
                () -> placeOrderAndAssertOkResponse(hot[8], expectedLedger, StorageTarget.HEATER),
                // now coldStore[cold1...5, cold9](6/6), hotStore[hot2...6, hot9](6/6) and roomStore[cold8, hot7...8, room1...9](12/12)

                // place room10
                () -> placeOrderAndAssertOkResponse(room[9], expectedLedger, StorageTarget.SHELF,
                        new TestableOrderAction(cold[7].id(), KitchenAction.DISCARD, StorageTarget.SHELF)),
                // should have discarded cold8
                // now coldStore[cold1...5, cold9](6/6), hotStore[hot2...6, hot9](6/6) and roomStore[hot7...8, room1...10](12/12)

                // pickup hot9
                () -> pickupOrderAndAssertOkResponse(hot[8], expectedLedger, StorageTarget.HEATER),
                // now coldStore[cold1...5, cold9](6/6), hotStore[hot2...6](5/6) and roomStore[hot7...8, room1...10](12/12)

                // place cold10
                () -> placeOrderAndAssertOkResponse(cold[9], expectedLedger, StorageTarget.SHELF,
                        new TestableOrderAction(hot[6].id(), KitchenAction.MOVE, StorageTarget.HEATER))
                // should have moved hot7
                // now coldStore[cold1...5, cold9](6/6), hotStore[hot2...7](6/6) and roomStore[hot8, room1...10, cold10](12/12)
        );
        sleep();

        List<TestableOrderAction> actualLedger = fetchAndClearOrderActionLedgerAndAssertOkResponse().stream().map(TestableOrderAction::fromOrderAction).toList();
        assertThat(actualLedger).isNotNull().isNotEmpty().containsExactlyElementsOf(expectedLedger);
    }

    private void placeOrderAndAssertOkResponse(OrderDto dto, List<TestableOrderAction> expectedLedger, StorageTarget expectedTarget, TestableOrderAction... expectedPreActions) {
        Optional.ofNullable(expectedPreActions).ifPresent(pre -> Collections.addAll(expectedLedger, pre));
        ResponseEntity<Void> response = restTemplate.postForEntity(baseUrlAppend("/order/place"), dto, Void.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        expectedLedger.add(new TestableOrderAction(dto.id(), KitchenAction.PLACE, expectedTarget));
    }

    private void pickupOrderAndAssertOkResponse(OrderDto dto, List<TestableOrderAction> expectedLedger, StorageTarget expectedTarget, TestableOrderAction... expectedPreActions) {
        Optional.ofNullable(expectedPreActions).ifPresent(pre -> Collections.addAll(expectedLedger, pre));
        ResponseEntity<Void> response = restTemplate.exchange(baseUrlAppend("/order/pickup/" + dto.id()), HttpMethod.DELETE, null, Void.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        expectedLedger.add(new TestableOrderAction(dto.id(), KitchenAction.PICKUP, expectedTarget));
    }

    private List<OrderAction> fetchAndClearOrderActionLedgerAndAssertOkResponse() {
        ResponseEntity<List<OrderAction>> response = restTemplate.exchange(baseUrlAppend("/audit/ledger"), HttpMethod.GET, null, ACTION_LIST_TYPE_REF);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        return response.getBody();
    }

    private OrderDto createOrder(String id, Temperature temp) {
        return createOrder(id, temp, 10L);
    }

    private OrderDto createOrder(String id, Temperature temp, Long freshness) {
        return new OrderDto(id, String.join("_", id, temp.toString(), freshness.toString()), temp, 5, freshness);
    }

    private OrderDto[] generateOrders(int count, String idSeed, Temperature temp) {
        return IntStream.rangeClosed(1, count)
                .mapToObj(i -> createOrder(idSeed + i, temp))
                .toArray(OrderDto[]::new);
    }

    /**
     * Execute {@link Runnable}s in order and between {@link Runnable} in between them,
     * similar as {@link String#join(CharSequence, CharSequence...)}
     */
    private void executeJoining(Runnable between, Runnable... runnables) {
        for (int i = 0; i < runnables.length; i++) {
            runnables[i].run();
            if (i < runnables.length - 1) {
                between.run();
            }
        }
    }

    private void sleep() {
        sleep(SLEEP_RATE);
    }

    private void sleep(long sleepFor) {
        try {
            Thread.sleep(sleepFor);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }
    }
}
