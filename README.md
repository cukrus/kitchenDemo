# Backend Engineering Challenge
Build a real-time system for fulfillment of food orders in a delivery-only kitchen. Your system
should allow orders to be received, stored and eventually picked up. All of these events can
happen concurrently.

## Order fulfillment
Food orders have the following attributes:
- ID . A short identifier (e.g., e6bc2 ) used to identify the correct order at pick up.
- Name . The name of food (e.g., Cheese Pizza ).
- Temperature . Ideal storage temperature: hot , cold or room .
- Price . Order price in dollars.
- Freshness . Duration (in seconds) the food remains fresh at its ideal temperature.
An order not stored at its ideal temperature degrades twice as quickly.

## Placing orders
When a new order is received, the system instantly cooks the order and stores it until pick up.
The following options are available for storage:
- Cooler . Holds up to 6 cold orders at cold temperature.
- Heater . Holds up to 6 hot orders at hot temperature.
- Shelf . Holds up to 12 orders at room temperature.
To ensure the food remains as fresh as possible, the system should try to store a cooked order
at its ideal temperature. If the ideal option is full, the order must be placed on the shelf. If the
shelf is also full, the system should first move an existing, cold or hot order on the shelf to either
the cooler or heater, respectively, if there is room. If no such move is possible, an order stored
on the shelf must be selected – thoughtfully using a criteria of your choice – and discarded first
to make room for the new order.

## Removing orders
When an order is picked up, it must be removed quickly without moving other orders around. No
action is taken by the kitchen if the order is not present.
If an order has exceeded its freshness duration at the time of pickup, it must be discarded
instead.

## Capturing kitchen actions
The system should capture the sequence of kitchen actions along with at least timestamp, order
id and target (heater, cooler or shelf). The actions are:
- place: a new order is stored per the placement logic after making room, if needed
- move: an order is moved from the shelf to the cooler or heater as appropriate
- pickup: an order is picked up
- discard: an order is discarded
The sequence of actions forms a ledger of how orders are managed. The first action for any
order is always place and the last is either pickup or discard. The actions should be output
to console in a human-readable form with adequate information to follow along in real time.

## How to build
```
$ ./mvnw clean package
```

## How to run
If java `21` or later is installed locally, run the program directly, for convenience:
```
$ java -jar ./target/kitchen-0.0.1-SNAPSHOT.jar
```
