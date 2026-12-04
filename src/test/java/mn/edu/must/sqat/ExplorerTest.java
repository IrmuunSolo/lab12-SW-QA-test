package mn.edu.must.sqat;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

import static mn.edu.must.sqat.GumballMachine.State.READY;
import static mn.edu.must.sqat.GumballMachine.State.SOLD_OUT;
import static org.junit.jupiter.api.Assertions.assertEquals;

class ExplorerTest {

    private enum Event {
        INSERT_COIN("insertCoin"),
        EJECT_COIN("ejectCoin"),
        TURN_CRANK("turnCrank"),
        REFILL_TWO("refill(2)");

        private final String label;

        Event(String label) {
            this.label = label;
        }

        void applyTo(GumballMachine machine) {
            switch (this) {
                case INSERT_COIN -> machine.insertCoin();
                case EJECT_COIN -> machine.ejectCoin();
                case TURN_CRANK -> machine.turnCrank();
                case REFILL_TWO -> machine.refill(2);
            }
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private record Counterexample(
            int initialStock,
            List<Event> events,
            List<String> violations,
            GumballMachine.State state,
            int stock,
            boolean hasCoin) {
    }

    private static class Exploration {
        int checkedSequences;
        int violatingSequences;
        Counterexample shortest;
    }

    @Test
    void allSequencesUpToLengthFivePreserveInvariants() {
        Exploration result = new Exploration();

        for (int length = 0; length <= 5; length++) {
            for (int initialStock : new int[]{0, 1, 3}) {
                enumerate(initialStock, length, new ArrayList<>(), result);
            }
        }

        System.out.println("Checked sequences: " + result.checkedSequences);
        System.out.println("Violating sequences: " + result.violatingSequences);

        Counterexample shortest = result.shortest;
        if (shortest != null) {
            System.out.printf(
                    "Shortest counterexample: initialStock=%d, length=%d, "
                            + "events=%s, violations=%s, state=%s, stock=%d, hasCoin=%s%n",
                    shortest.initialStock(), shortest.events().size(),
                    shortest.events(), shortest.violations(), shortest.state(),
                    shortest.stock(), shortest.hasCoin());
        }

        assertEquals(4095, result.checkedSequences, "Explored sequence count");
        assertEquals(0, result.violatingSequences, "Invariant violations found");
    }

    private static void enumerate(
            int initialStock, int remaining, List<Event> events, Exploration result) {
        if (remaining == 0) {
            checkSequence(initialStock, events, result);
            return;
        }

        for (Event event : Event.values()) {
            events.add(event);
            enumerate(initialStock, remaining - 1, events, result);
            events.remove(events.size() - 1);
        }
    }

    private static void checkSequence(
            int initialStock, List<Event> events, Exploration result) {
        GumballMachine machine = new GumballMachine(initialStock);
        result.checkedSequences++;

        boolean sequenceViolates = checkInvariants(
                machine, initialStock, events, 0, result);

        for (int i = 0; i < events.size(); i++) {
            events.get(i).applyTo(machine);
            if (checkInvariants(machine, initialStock, events, i + 1, result)) {
                sequenceViolates = true;
            }
        }

        if (sequenceViolates) {
            result.violatingSequences++;
        }
    }

    private static boolean checkInvariants(
            GumballMachine machine, int initialStock, List<Event> events,
            int prefixLength, Exploration result) {
        List<String> violations = new ArrayList<>();
        GumballMachine.State state = machine.getState();
        int stock = machine.getGumballs();
        boolean hasCoin = machine.hasCoin();

        if (stock < 0) {
            violations.add("I1");
        }
        if ((state == SOLD_OUT) != (stock == 0)) {
            violations.add("I2");
        }
        if (hasCoin != (state == READY)) {
            violations.add("I3");
        }

        if (violations.isEmpty()) {
            return false;
        }

        if (result.shortest == null || prefixLength < result.shortest.events().size()) {
            result.shortest = new Counterexample(
                    initialStock, List.copyOf(events.subList(0, prefixLength)),
                    List.copyOf(violations), state, stock, hasCoin);
        }

        return true;
    }
}